package arcadium.clientlua;

import arcadium.clientlua.api.HudAPI;
import arcadium.clientlua.event.LuaEventBridge;
import arcadium.clientmisc.backend.WebClient;
import arcadium.clientmisc.event.EventManager;
import net.minecraft.client.Minecraft;
import org.luaj.vm2.LuaValue;

import java.awt.Desktop;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ScriptManager {
    private static final ScriptManager INSTANCE = new ScriptManager();
    private final List<LuaScript> scripts = new CopyOnWriteArrayList<>();
    private final File scriptsDir;
    private final LuaEventBridge eventBridge = new LuaEventBridge();
    private boolean initialized = false;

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

    public static String generateSignatureHeader() {
        String username = WebClient.currentUsername != null && !WebClient.currentUsername.isEmpty() 
                ? WebClient.currentUsername : "ArcadiumUser";
        int uid = WebClient.currentUid;
        long timestamp = System.currentTimeMillis();
        String rawData = username + ":" + uid + ":" + timestamp;
        String hash = sha256Hex(rawData);
        return "-- @ArcadiumAuth: " + username + ":" + uid + ":" + timestamp + ":" + hash + "\n"
                + "-- Encrypted Creation Signature by Arcadium Client\n";
    }

    public static boolean verifyScript(File file) {
        if (file == null || !file.exists() || !file.isFile()) return false;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int linesRead = 0;
            while ((line = reader.readLine()) != null && linesRead++ < 30) {
                line = line.trim();
                if (line.startsWith("-- @ArcadiumAuth:")) {
                    String authData = line.substring("-- @ArcadiumAuth:".length()).trim();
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

        scanScripts();
        EventManager.register(eventBridge);
        System.out.println("[Arcadium-Lua] ScriptManager initialized at " + scriptsDir.getAbsolutePath() + ". Loaded " + scripts.size() + " authenticated scripts.");
    }

    public synchronized void scanScripts() {
        if (!scriptsDir.exists()) return;

        File[] files = scriptsDir.listFiles((dir, name) -> name.endsWith(".lua"));
        List<File> currentFiles = new ArrayList<>();
        if (files != null) {
            for (File f : files) {
                // Security Check: Only load & display verified scripts signed by client
                if (verifyScript(f)) {
                    currentFiles.add(f);
                }
            }
        }

        // 1. Remove scripts that no longer exist or are invalid
        List<LuaScript> toRemove = new ArrayList<>();
        for (LuaScript script : scripts) {
            if (script.getFile() == null) continue;
            boolean exists = false;
            for (File f : currentFiles) {
                if (f.getAbsolutePath().equals(script.getFile().getAbsolutePath())) {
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

        // 2. Add new verified scripts
        for (File file : currentFiles) {
            boolean alreadyLoaded = false;
            for (LuaScript script : scripts) {
                if (script.getFile() != null && script.getFile().getAbsolutePath().equals(file.getAbsolutePath())) {
                    alreadyLoaded = true;
                    break;
                }
            }
            if (!alreadyLoaded) {
                LuaScript script = new LuaScript(file);
                script.load();
                scripts.add(script);
            }
        }
    }

    public void reloadScript(LuaScript script) {
        if (script != null) {
            script.reload();
        }
    }

    public void reloadAll() {
        for (LuaScript script : scripts) {
            script.reload();
        }
        scanScripts();
    }

    public synchronized void createScript(String name, String content) {
        try {
            if (!name.endsWith(".lua")) name += ".lua";
            File file = new File(scriptsDir, name);
            String fullContent = generateSignatureHeader() + "\n" + content;
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(fullContent);
            }
            LuaScript script = new LuaScript(file);
            script.load();
            scripts.add(script);
        } catch (Exception e) {
            e.printStackTrace();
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
        String exampleCode = generateSignatureHeader() + "\n"
                + "-- ========================================================\n"
                + "-- OpenArcadium Authenticated Lua Script Example\n"
                + "-- ========================================================\n\n"
                + "script.name = \"ExampleScript\"\n"
                + "script.author = \"" + (WebClient.currentUsername != null ? WebClient.currentUsername : "ArcadiumUser") + "\"\n"
                + "script.version = \"1.0.0\"\n"
                + "script.description = \"Demonstrates full-control Lua API, HD font HUD indicators, and 3D ESP\"\n\n"
                + "-- 1. 一行代码注册 HUD 指示器\n"
                + "hud:addIndicator(\"Lua Script Ready\")\n"
                + "hud:addIndicator(\"Speed\", function() return string.format(\"Speed: %.3f\", movement.getSpeed()) end, 0x55FFFF)\n\n"
                + "-- 2. 注册 ClickGUI 动态配置项 (可在界面中交互调节)\n"
                + "local enableESP = script:addBoolean(\"3D ESP\", true)\n"
                + "local espColor = script:addColor(\"ESP Color\", render.rgb(255, 60, 60))\n"
                + "local reach = script:addSlider(\"Reach\", 4.2, 3.0, 6.0)\n\n"
                + "-- 3. 监听 2D 渲染事件 (使用客户端矢量字体渲染)\n"
                + "script:on(\"render2d\", function(event)\n"
                + "    render.drawRoundedRect(10, 200, 140, 40, 6, render.rgba(30, 30, 36, 200))\n"
                + "    render.drawText(\"FPS: \" .. client.getFPS(), 18, 208, -1)\n"
                + "    render.drawText(\"Health: \" .. math.floor(player.getHealth() + 0.5), 18, 222, render.rgb(255, 80, 80))\n"
                + "end)\n\n"
                + "-- 4. 监听玩家游戏刻 Update 事件 (GCD 修复自瞄示例)\n"
                + "script:on(\"update\", function(event)\n"
                + "    local target = world.getNearestEntity(reach:get(), \"player\")\n"
                + "    if target and target:getId() ~= player.getId() then\n"
                + "        local rot = player.getRotationsToEntity(target)\n"
                + "        if rot then\n"
                + "            local fixedRot = combat.applyGCD(rot.yaw, rot.pitch)\n"
                + "            event:setRotation(fixedRot.yaw, fixedRot.pitch, 100)\n"
                + "        end\n"
                + "    end\n"
                + "end)\n\n"
                + "print(\"[ExampleScript] Loaded authenticated script successfully!\")\n";

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(exampleCode);
        } catch (Exception ignored) {}
    }
}
