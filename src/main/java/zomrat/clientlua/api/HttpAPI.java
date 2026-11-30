package zomrat.clientlua.api;

import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

/** Lua HTTP API disabled for offline builds. */
public final class HttpAPI {
    private HttpAPI() {}
    public static LuaTable create() {
        LuaTable table = new LuaTable();
        table.set("get", new OfflineRequest());
        table.set("post", new OfflineRequest());
        return table;
    }
    private static final class OfflineRequest extends VarArgFunction {
        @Override public Varargs invoke(Varargs args) {
            LuaFunction callback = null;
            int count = LuaArgHelper.getArgCount(args);
            for (int i = 2; i <= count; i++) {
                LuaValue value = LuaArgHelper.getArg(args, i);
                if (value.isfunction()) { callback = (LuaFunction) value; break; }
            }
            if (callback != null) {
                callback.call(LuaValue.valueOf(-1), LuaValue.NIL, LuaValue.valueOf("network disabled in offline mode"));
            }
            return LuaValue.NIL;
        }
    }
}
