package zomrat.clientlua.api;

import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class IpcAPI {
    private static final Map<String, List<LuaFunction>> channels = new ConcurrentHashMap<>();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("broadcast", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                String channel = LuaArgHelper.optString(a, 1, "default");
                LuaValue data = a.narg() >= 2 ? a.arg(2) : LuaValue.NIL;
                List<LuaFunction> list = channels.get(channel);
                if (list != null) {
                    for (LuaFunction fn : list) {
                        try {
                            fn.call(data);
                        } catch (Exception ignored) {}
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("on", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                String channel = LuaArgHelper.optString(a, 1, "default");
                LuaValue fnVal = LuaArgHelper.getArg(a, 2);
                if (fnVal.isfunction()) {
                    channels.computeIfAbsent(channel, k -> new CopyOnWriteArrayList<>()).add((LuaFunction) fnVal);
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}
