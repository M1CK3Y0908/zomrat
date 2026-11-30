package zomrat.clientlua.api;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

public class LuaArgHelper {

    /**
     * Determines whether args includes self (the API table) as the first argument.
     * e.g.
     *   render:drawString("text", 10, 20) -> args: [table, "text", 10, 20], offset = 1
     *   render.drawString("text", 10, 20) -> args: ["text", 10, 20],        offset = 0
     */
    public static int getOffset(Varargs args) {
        if (args.narg() > 0 && args.arg(1).istable()) {
            return 1;
        }
        return 0;
    }

    public static LuaValue getArg(Varargs args, int index) {
        int offset = getOffset(args);
        int realIndex = index + offset;
        return realIndex <= args.narg() ? args.arg(realIndex) : LuaValue.NIL;
    }

    public static int getArgCount(Varargs args) {
        return Math.max(0, args.narg() - getOffset(args));
    }

    public static String optString(Varargs args, int index, String def) {
        LuaValue val = getArg(args, index);
        return (val != null && !val.isnil()) ? val.tojstring() : def;
    }

    public static int optInt(Varargs args, int index, int def) {
        LuaValue val = getArg(args, index);
        return (val != null && !val.isnil()) ? val.toint() : def;
    }

    public static double optDouble(Varargs args, int index, double def) {
        LuaValue val = getArg(args, index);
        return (val != null && !val.isnil()) ? val.todouble() : def;
    }

    public static float optFloat(Varargs args, int index, float def) {
        LuaValue val = getArg(args, index);
        return (val != null && !val.isnil()) ? (float) val.todouble() : def;
    }

    public static boolean optBoolean(Varargs args, int index, boolean def) {
        LuaValue val = getArg(args, index);
        return (val != null && !val.isnil()) ? val.toboolean() : def;
    }
}

