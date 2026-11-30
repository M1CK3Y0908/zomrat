package zomrat.clientlua;

import zomrat.clientlua.api.HudAPI;
import zomrat.clientlua.event.LuaEventBridge;
import zomrat.clientmisc.backend.WebClient;
import zomrat.clientmisc.event.EventManager;
import net.minecraft.client.Minecraft;
import org.luaj.vm2.LuaValue;

import java.awt.Desktop;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScriptManager {
    private static final ScriptManager INSTANCE = new ScriptManager();
    private final List<LuaScript> scripts = new CopyOnWriteArrayList<>();
    private final File scriptsDir;
    private final LuaEventBridge eventBridge = new LuaEventBridge();
    private boolean initialized = false;

    private static final Pattern LUA_VERIFY_PATTERN = Pattern.compile("lua\\.verify\\s*=\\s*[\"']([^\"']+)[\"']");

    private ScriptManager() {
        File dir;
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            dir = new File("C:\\arc.yuzaki.xyz\\Lua");
        } else {
            dir = new File(System.getProperty("user.home"), "arc.yuzaki.xyz/Lua");
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.scriptsDir = dir;
    }

    public static ScriptManager getInstance() {
        return INSTANCE;
    }

    public File getScriptsDir() {
        return scriptsDir;
    }

    public List<LuaScript> getScripts() {
        return scripts;
    }

    public static String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String generateVerifyStatement() {
        String username = WebClient.currentUsername != null && !WebClient.currentUsername.isEmpty() 
                ? WebClient.currentUsername : "ZomratUser";
        int uid = WebClient.currentUid;
        long timestamp = System.currentTimeMillis();
        String rawData = username + ":" + uid + ":" + timestamp;
        String hash = sha256Hex(rawData);
        String verifyPayload = username + ":" + uid + ":" + timestamp + ":" + hash;
        return "lua = lua or {}\n"
                + "lua.verify = \"" + verifyPayload + "\"\n";
    }

    public static boolean verifyScript(File file) {
        if (file == null || !file.exists() || !file.isFile()) return false;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int linesRead = 0;
            while ((line = reader.readLine()) != null && linesRead++ < 50) {
                line = line.trim();

                // 1. Check for lua.verify = "..."
                Matcher matcher = LUA_VERIFY_PATTERN.matcher(line);
                if (matcher.find()) {
                    String verifyData = matcher.group(1).trim();
                    String[] parts = verifyData.split(":");
                    if (parts.length >= 4) {
                        String username = parts[0];
                        int uid = Integer.parseInt(parts[1]);
                        long timestamp = Long.parseLong(parts[2]);
                        String hash = parts[3];

                        String expected = sha256Hex(username + ":" + uid + ":" + timestamp);
                        if (expected.equalsIgnoreCase(hash)) {
                            return true;
                        }
                    }
                }

                // 2. Fallback check for comment header
                if (line.startsWith("-- @ZomratAuth:")) {
                    String authData = line.substring("-- @ZomratAuth:".length()).trim();
                    String[] parts = authData.split(":");
                    if (parts.length >= 4) {
                        String username = parts[0];
                        int uid = Integer.parseInt(parts[1]);
                        long timestamp = Long.parseLong(parts[2]);
                        String hash = parts[3];

                        String expected = sha256Hex(username + ":" + uid + ":" + timestamp);
                        if (expected.equalsIgnoreCase(hash)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    public synchronized void init() {
        if (initialized) return;
        initialized = true;

        if (!scriptsDir.exists()) {
            scriptsDir.mkdirs();
        }
        File dataDir = new File(scriptsDir, "data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // Generate verified example script if directory is empty
        File exampleFile = new File(scriptsDir, "example.lua");
        if (!exampleFile.exists()) {
            createExampleScript(exampleFile);
        }

        // Generate definitions file for IDE autocompletion
        File defDir = new File(scriptsDir, "definitions");
        if (!defDir.exists()) {
            defDir.mkdirs();
        }
        File defFile = new File(defDir, "zomrat.d.lua");
        if (!defFile.exists()) {
            createDefinitionsFile(defFile);
        }

        scanScripts();
        EventManager.register(eventBridge);
        System.out.println("[Zomrat-Lua] ScriptManager initialized at " + scriptsDir.getAbsolutePath() + ". Loaded " + scripts.size() + " authenticated scripts.");
    }

    public synchronized void scanScripts() {
        if (!scriptsDir.exists()) return;

        File[] files = scriptsDir.listFiles((dir, name) -> name.endsWith(".lua"));
        List<File> currentFiles = new ArrayList<>();
        if (files != null) {
            for (File f : files) {
                if (f.isFile()) {
                    currentFiles.add(f);
                }
            }
        }

        // 1. Remove scripts that no longer exist
        List<LuaScript> toRemove = new ArrayList<>();
        for (LuaScript script : scripts) {
            if (script.getFile() == null) continue;
            boolean exists = false;
            for (File f : currentFiles) {
                if (f.getAbsolutePath().equalsIgnoreCase(script.getFile().getAbsolutePath())) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                script.unload();
                HudAPI.removeAllForScript(script);
                toRemove.add(script);
            }
        }
        scripts.removeAll(toRemove);

        // 2. Add or update scripts
        for (File file : currentFiles) {
            boolean isVerified = verifyScript(file);
            LuaScript existingScript = null;
            for (LuaScript script : scripts) {
                if (script.getFile() != null && script.getFile().getAbsolutePath().equalsIgnoreCase(file.getAbsolutePath())) {
                    existingScript = script;
                    break;
                }
            }

            if (existingScript == null) {
                LuaScript script = new LuaScript(file);
                script.setUnsigned(!isVerified);
                script.load();
                scripts.add(script);
            } else {
                existingScript.setUnsigned(!isVerified);
            }
        }
    }

    public void reloadScript(LuaScript script) {
        if (script != null) {
            if (script.getFile() != null) {
                script.setUnsigned(!verifyScript(script.getFile()));
            }
            script.reload();
        }
    }

    public void reloadAll() {
        for (LuaScript script : scripts) {
            if (script.getFile() != null) {
                script.setUnsigned(!verifyScript(script.getFile()));
            }
            script.reload();
        }
        scanScripts();
    }

    public synchronized LuaScript createScript(String name, String content) {
        try {
            if (name == null || name.trim().isEmpty()) name = "myscript";
            name = name.trim().replaceAll("[\\\\/:*?\"<>|]", "_");
            if (!name.endsWith(".lua")) name += ".lua";

            File file = new File(scriptsDir, name);
            String fullContent = generateVerifyStatement() + "\n" + content;
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(fullContent);
            }

            // Check if already in list
            for (LuaScript script : scripts) {
                if (script.getFile() != null && script.getFile().getAbsolutePath().equalsIgnoreCase(file.getAbsolutePath())) {
                    script.setUnsigned(false);
                    script.load();
                    return script;
                }
            }

            LuaScript script = new LuaScript(file);
            script.setUnsigned(false);
            script.load();
            scripts.add(script);
            return script;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public synchronized boolean signScript(LuaScript script) {
        if (script == null || script.getFile() == null || !script.getFile().exists()) return false;
        try {
            File file = script.getFile();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                boolean skippedHeader = false;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.startsWith("lua = lua or") || trimmed.startsWith("lua.verify =") || trimmed.startsWith("-- @ZomratAuth:")) {
                        skippedHeader = true;
                        continue;
                    }
                    sb.append(line).append("\n");
                }
            }
            String newContent = generateVerifyStatement() + "\n" + sb.toString().trim() + "\n";
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(newContent);
            }
            script.setUnsigned(false);
            script.reload();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public synchronized void deleteScript(LuaScript script) {
        if (script == null) return;
        script.setEnabled(false);
        script.unload();
        HudAPI.removeAllForScript(script);
        scripts.remove(script);
        if (script.getFile() != null && script.getFile().exists()) {
            script.getFile().delete();
        }
    }

    public void openFolder() {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(scriptsDir);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void dispatchToAll(String eventName, LuaValue eventArg) {
        for (LuaScript script : scripts) {
            if (script.isEnabled()) {
                script.dispatch(eventName, eventArg);
            }
        }
    }

    private void createExampleScript(File file) {
        String exampleCode = generateVerifyStatement() + "\n"
                + "-- ========================================================\n"
                + "-- OpenZomrat Authenticated Lua Script Example\n"
                + "-- ========================================================\n\n"
                + "script.name = \"ExampleScript\"\n"
                + "script.author = \"" + (WebClient.currentUsername != null ? WebClient.currentUsername : "ZomratUser") + "\"\n"
                + "script.version = \"1.0.0\"\n"
                + "script.description = \"Demonstrates authenticated script system and full-control API\"\n\n"
                + "-- 1. 一行代码注册 HUD 指示器\n"
                + "hud:addIndicator(\"Lua Script Authenticated\")\n"
                + "hud:addIndicator(\"Speed\", function() return string.format(\"Speed: %.3f\", movement.getSpeed()) end, 0x55FFFF)\n\n"
                + "-- 2. 注册 ClickGUI 动态配置项\n"
                + "local enableESP = script:addBoolean(\"3D ESP\", true)\n"
                + "local reach = script:addSlider(\"Reach\", 4.2, 3.0, 6.0)\n\n"
                + "-- 3. 监听 2D 渲染事件\n"
                + "script:on(\"render2d\", function(event)\n"
                + "    render.drawRoundedRect(10, 200, 150, 40, 6, render.rgba(30, 30, 36, 200))\n"
                + "    render.drawText(\"Zomrat Script Auth OK\", 18, 208, -1)\n"
                + "end)\n\n"
                + "-- 4. 监听 Update 自瞄\n"
                + "script:on(\"update\", function(event)\n"
                + "    local target = world.getNearestEntity(reach:get(), \"player\")\n"
                + "    if target and target:getId() ~= player.getId() then\n"
                + "        local rot = player.getRotationsToEntity(target)\n"
                + "        if rot then\n"
                + "            local fixed = combat.applyGCD(rot.yaw, rot.pitch)\n"
                + "            event:setRotation(fixed.yaw, fixed.pitch, 100)\n"
                + "        end\n"
                + "    end\n"
                + "end)\n\n"
                + "print(\"[ExampleScript] Authenticated and loaded successfully!\")\n";

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(exampleCode);
        } catch (Exception ignored) {}
    }

    public static void createDefinitionsFile(File file) {
        // Reads from classpath or fallback if available, or writes the EmmyLua meta definitions
        try (InputStream in = ScriptManager.class.getResourceAsStream("/zomrat.d.lua")) {
            if (in != null) {
                try (FileOutputStream out = new FileOutputStream(file)) {
                    byte[] buffer = new byte[8192];
                    int len;
                    while ((len = in.read(buffer)) != -1) {
                        out.write(buffer, 0, len);
                    }
                    return;
                }
            }
        } catch (Exception ignored) {}
    }
}
