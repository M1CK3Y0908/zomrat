package arcadium.clientlua;

import arcadium.clientlua.api.HudAPI;
import arcadium.clientlua.event.LuaEventBridge;
import arcadium.clientmisc.event.EventManager;
import net.minecraft.client.Minecraft;
import org.luaj.vm2.LuaValue;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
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
        Minecraft mc = Minecraft.getMinecraft();
        File baseDir = mc.mcDataDir != null ? mc.mcDataDir : new File(".");
        this.scriptsDir = new File(baseDir, "arcadium/scripts");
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

        // Generate example script if directory is empty
        File exampleFile = new File(scriptsDir, "example.lua");
        if (!exampleFile.exists()) {
            createExampleScript(exampleFile);
        }

        scanScripts();
        EventManager.register(eventBridge);
        System.out.println("[Arcadium-Lua] ScriptManager initialized. Loaded " + scripts.size() + " scripts.");
    }

    public synchronized void scanScripts() {
        if (!scriptsDir.exists()) return;

        File[] files = scriptsDir.listFiles((dir, name) -> name.endsWith(".lua"));
        List<File> currentFiles = files != null ? java.util.Arrays.asList(files) : java.util.Collections.emptyList();

        // 1. Remove scripts that no longer exist on disk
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

        // 2. Add new scripts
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
            try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(content);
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
        String exampleCode = "-- ========================================================\n"
                + "-- OpenArcadium Comprehensive Lua Script Example\n"
                + "-- ========================================================\n\n"
                + "script.name = \"ExampleScript\"\n"
                + "script.author = \"ArcadiumDev\"\n"
                + "script.version = \"1.0.0\"\n"
                + "script.description = \"Demonstrates full-control Lua API, HD font HUD indicators, and 3D ESP\"\n\n"
                + "-- 1. 一行代码注册 HUD 指示器 (字体与大小与客户端100%跟随保持一致)\n"
                + "hud:addIndicator(\"Lua Script Ready\")\n"
                + "hud:addIndicator(\"BPS\", function() return string.format(\"BPS: %.2f\", player:getBPS()) end, 0x55FF55)\n"
                + "hud:addIndicator(\"Speed\", function() return string.format(\"Speed: %.3f\", player:getSpeed()) end, 0x55FFFF)\n\n"
                + "-- 2. 注册 ClickGUI 动态配置项 (可在界面中交互调节)\n"
                + "local enableESP = script:addBoolean(\"3D ESP\", true)\n"
                + "local enableTracers = script:addBoolean(\"Tracers\", false)\n"
                + "local espColor = script:addColor(\"ESP Color\", 0xFF00FF)\n"
                + "local strafeSpeed = script:addSlider(\"Strafe Speed\", 0.28, 0.1, 1.0)\n"
                + "local targetMode = script:addMode(\"Mode\", {\"Nearest\", \"All\", \"PlayersOnly\"}, \"Nearest\")\n\n"
                + "-- 3. 监听 2D 渲染事件 (使用客户端高清字体渲染自定义 HUD 模块)\n"
                + "script:on(\"render2d\", function(event)\n"
                + "    render:drawRoundedRect(10, 200, 140, 40, 6, 0xCC1E1E24)\n"
                + "    render:drawString(\"FPS: \" .. client:getFPS(), 18, 208, 0xFFFFFF)\n"
                + "    render:drawString(\"Health: \" .. math.floor(player:getHealth() + 0.5), 18, 222, 0xFF5555)\n"
                + "end)\n\n"
                + "-- 4. 监听 3D 渲染事件 (绘制实体 ESP 与 Tracer 连线)\n"
                + "script:on(\"render3d\", function(event)\n"
                + "    if not enableESP:get() then return end\n"
                + "    local entities = world:getEntities()\n"
                + "    for i = 1, #entities do\n"
                + "        local e = entities[i]\n"
                + "        if e:isAlive() and e:getDistanceToPlayer() < 30 and e:getDistanceToPlayer() > 0.5 then\n"
                + "            render:drawEntityESP(e, espColor:get(), 0.2, 0.8)\n"
                + "            if enableTracers:get() then\n"
                + "                render:drawTracer(e, 1.5, espColor:get())\n"
                + "            end\n"
                + "        end\n"
                + "    end\n"
                + "end)\n\n"
                + "-- 5. 监听玩家游戏刻 Update 事件\n"
                + "script:on(\"update\", function(event)\n"
                + "    if player:isMoving() and player:isOnGround() then\n"
                + "        -- 可以调用 player:strafe(strafeSpeed:get()) 进行加速\n"
                + "    end\n"
                + "end)\n\n"
                + "-- 6. 监听数据包事件 (支持拦截与篡改包)\n"
                + "script:on(\"packet\", function(event)\n"
                + "    -- if event:isSent() and event:getPacketName() == \"C0APacketAnimation\" then\n"
                + "    --     event:cancel() -- 拦截手臂摆动包\n"
                + "    -- end\n"
                + "end)\n\n"
                + "print(\"[ExampleScript] Loaded successfully with HD font rendering!\")\n";

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            writer.write(exampleCode);
        } catch (Exception ignored) {}
    }
}

