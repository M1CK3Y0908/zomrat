package zomrat.clientlua.engine;

import zomrat.clientlua.LuaScript;
import zomrat.clientlua.api.*;
import org.luaj.vm2.Globals;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;
import org.luaj.vm2.lib.jse.JsePlatform;

public class LuaEngineFactory {

    public static Globals createGlobals(LuaScript script) {
        Globals globals = JsePlatform.standardGlobals();

        // 1. Security Sandboxing: Remove reflection & arbitrary file/JVM execution
        globals.set("luajava", LuaValue.NIL);
        globals.set("io", LuaValue.NIL);
        globals.set("dofile", LuaValue.NIL);
        globals.set("loadfile", LuaValue.NIL);

        // Sanitize package table
        LuaValue pkg = globals.get("package");
        if (pkg != null && pkg.istable()) {
            pkg.set("loadlib", LuaValue.NIL);
        }

        // Sanitize OS library: retain safe time & clock functions, remove dangerous OS operations
        LuaValue os = globals.get("os");
        if (os != null && os.istable()) {
            os.set("execute", LuaValue.NIL);
            os.set("exit", LuaValue.NIL);
            os.set("getenv", LuaValue.NIL);
            os.set("remove", LuaValue.NIL);
            os.set("rename", LuaValue.NIL);
            os.set("setlocale", LuaValue.NIL);
            os.set("tmpname", LuaValue.NIL);
        }

        // 2. Custom Logger Print Implementation
        globals.set("print", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                StringBuilder sb = new StringBuilder();
                int n = args.narg();
                for (int i = 1; i <= n; i++) {
                    sb.append(args.arg(i).tojstring());
                    if (i < n) sb.append(" ");
                }
                script.getLogger().log(sb.toString());
                return LuaValue.NIL;
            }
        });

        // 3. Inject Core Zomrat APIs (Full Low-Level Access)
        globals.set("lua", new LuaTable());
        globals.set("gl", GLAPI.create());
        globals.set("font", FontAPI.create());
        globals.set("camera", CameraAPI.create());
        globals.set("timer", TimerAPI.create());
        globals.set("network", NetworkAPI.create());
        globals.set("combat", CombatAPI.create());
        globals.set("movement", MovementAPI.create());
        globals.set("pathfinding", PathfindingAPI.create());
        globals.set("input", InputAPI.create());
        globals.set("sound", SoundAPI.create());
        globals.set("vec", VecAPI.create());
        globals.set("math", MathAPI.create(globals.get("math")));
        globals.set("ipc", IpcAPI.create());
        globals.set("player", PlayerAPI.create());
        globals.set("world", WorldAPI.create());
        globals.set("render", RenderAPI.create());
        globals.set("packet", PacketAPI.create());
        globals.set("client", ClientAPI.create());
        globals.set("inventory", InventoryAPI.create());
        globals.set("hud", HudAPI.create(script));
        globals.set("zombies", ZombiesAPI.create());
        globals.set("http", HttpAPI.create());
        globals.set("storage", new StorageAPI(new java.io.File(zomrat.clientlua.ScriptManager.getInstance().getScriptsDir(), "data"), script.getName()).createTable());

        return globals;
    }
}

