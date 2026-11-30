package zomrat.clientlua.event;

import zomrat.clientlua.api.LuaArgHelper;
import zomrat.clientmisc.event.events.callables.EventCancellable;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaEventWrapper {

    public static LuaTable wrapGeneric(Object event, String eventName) {
        LuaTable table = new LuaTable();
        table.set("eventName", LuaValue.valueOf(eventName));

        if (event instanceof EventCancellable) {
            EventCancellable ec = (EventCancellable) event;
            table.set("isCancelled", new VarArgFunction() {
                @Override public Varargs invoke(Varargs args) {
                    return LuaValue.valueOf(ec.isCancelled());
                }
            });
            table.set("cancel", new VarArgFunction() {
                @Override public Varargs invoke(Varargs args) {
                    ec.setCancelled(true);
                    return LuaValue.NIL;
                }
            });
            table.set("setCancelled", new VarArgFunction() {
                @Override public Varargs invoke(Varargs args) {
                    boolean val = LuaArgHelper.optBoolean(args, 1, true);
                    ec.setCancelled(val);
                    return LuaValue.NIL;
                }
            });
        }

        return table;
    }
}

