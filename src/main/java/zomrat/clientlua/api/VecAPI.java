package zomrat.clientlua.api;

import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class VecAPI {

    public static LuaTable wrapVec2d(double x, double y) {
        LuaTable table = new LuaTable();
        final double[] data = new double[]{x, y};

        table.set("x", LuaValue.valueOf(data[0]));
        table.set("y", LuaValue.valueOf(data[1]));

        table.set("add", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double ox = LuaArgHelper.optDouble(a, 1, 0);
                double oy = LuaArgHelper.optDouble(a, 2, 0);
                return wrapVec2d(data[0] + ox, data[1] + oy);
            }
        });
        table.set("sub", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double ox = LuaArgHelper.optDouble(a, 1, 0);
                double oy = LuaArgHelper.optDouble(a, 2, 0);
                return wrapVec2d(data[0] - ox, data[1] - oy);
            }
        });
        table.set("mul", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double factor = LuaArgHelper.optDouble(a, 1, 1);
                return wrapVec2d(data[0] * factor, data[1] * factor);
            }
        });
        table.set("div", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double factor = LuaArgHelper.optDouble(a, 1, 1);
                return wrapVec2d(data[0] / factor, data[1] / factor);
            }
        });
        table.set("length", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(Math.hypot(data[0], data[1]));
            }
        });
        table.set("distanceTo", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double ox = LuaArgHelper.optDouble(a, 1, 0);
                double oy = LuaArgHelper.optDouble(a, 2, 0);
                return LuaValue.valueOf(Math.hypot(data[0] - ox, data[1] - oy));
            }
        });
        return table;
    }

    public static LuaTable wrapVec3d(double x, double y, double z) {
        LuaTable table = new LuaTable();
        final double[] data = new double[]{x, y, z};

        table.set("x", LuaValue.valueOf(data[0]));
        table.set("y", LuaValue.valueOf(data[1]));
        table.set("z", LuaValue.valueOf(data[2]));

        table.set("add", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double ox = LuaArgHelper.optDouble(a, 1, 0);
                double oy = LuaArgHelper.optDouble(a, 2, 0);
                double oz = LuaArgHelper.optDouble(a, 3, 0);
                return wrapVec3d(data[0] + ox, data[1] + oy, data[2] + oz);
            }
        });
        table.set("sub", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double ox = LuaArgHelper.optDouble(a, 1, 0);
                double oy = LuaArgHelper.optDouble(a, 2, 0);
                double oz = LuaArgHelper.optDouble(a, 3, 0);
                return wrapVec3d(data[0] - ox, data[1] - oy, data[2] - oz);
            }
        });
        table.set("mul", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double factor = LuaArgHelper.optDouble(a, 1, 1);
                return wrapVec3d(data[0] * factor, data[1] * factor, data[2] * factor);
            }
        });
        table.set("div", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double factor = LuaArgHelper.optDouble(a, 1, 1);
                return wrapVec3d(data[0] / factor, data[1] / factor, data[2] / factor);
            }
        });
        table.set("length", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(Math.sqrt(data[0] * data[0] + data[1] * data[1] + data[2] * data[2]));
            }
        });
        table.set("distanceTo", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double ox = LuaArgHelper.optDouble(a, 1, 0);
                double oy = LuaArgHelper.optDouble(a, 2, 0);
                double oz = LuaArgHelper.optDouble(a, 3, 0);
                double dx = data[0] - ox;
                double dy = data[1] - oy;
                double dz = data[2] - oz;
                return LuaValue.valueOf(Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
        });
        table.set("normalize", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double len = Math.sqrt(data[0] * data[0] + data[1] * data[1] + data[2] * data[2]);
                if (len != 0) return wrapVec3d(data[0] / len, data[1] / len, data[2] / len);
                return wrapVec3d(0, 0, 0);
            }
        });

        return table;
    }

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("create2d", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double x = LuaArgHelper.optDouble(a, 1, 0);
                double y = LuaArgHelper.optDouble(a, 2, 0);
                return wrapVec2d(x, y);
            }
        });

        table.set("create3d", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double x = LuaArgHelper.optDouble(a, 1, 0);
                double y = LuaArgHelper.optDouble(a, 2, 0);
                double z = LuaArgHelper.optDouble(a, 3, 0);
                return wrapVec3d(x, y, z);
            }
        });

        return table;
    }
}
