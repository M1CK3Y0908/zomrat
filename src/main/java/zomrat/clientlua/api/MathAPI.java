package zomrat.clientlua.api;

import net.minecraft.util.MathHelper;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.util.concurrent.ThreadLocalRandom;

public class MathAPI {

    public static LuaTable create(LuaValue existingMath) {
        LuaTable table = (existingMath != null && existingMath.istable()) ? (LuaTable) existingMath : new LuaTable();

        table.set("interpolate", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double current = LuaArgHelper.optDouble(a, 1, 0);
                double target = LuaArgHelper.optDouble(a, 2, 0);
                double speed = LuaArgHelper.optDouble(a, 3, 0.1);
                return LuaValue.valueOf(current + (target - current) * speed);
            }
        });
        table.set("lerp", table.get("interpolate"));

        table.set("clamp", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double val = LuaArgHelper.optDouble(a, 1, 0);
                double min = LuaArgHelper.optDouble(a, 2, 0);
                double max = LuaArgHelper.optDouble(a, 3, 1);
                return LuaValue.valueOf(Math.max(min, Math.min(max, val)));
            }
        });

        table.set("wrapAngle180", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                float angle = LuaArgHelper.optFloat(a, 1, 0);
                return LuaValue.valueOf(MathHelper.wrapAngleTo180_float(angle));
            }
        });

        table.set("round", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double val = LuaArgHelper.optDouble(a, 1, 0);
                int places = LuaArgHelper.optInt(a, 2, 2);
                double scale = Math.pow(10, places);
                return LuaValue.valueOf(Math.round(val * scale) / scale);
            }
        });

        table.set("randomFloat", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double min = LuaArgHelper.optDouble(a, 1, 0);
                double max = LuaArgHelper.optDouble(a, 2, 1);
                return LuaValue.valueOf(ThreadLocalRandom.current().nextDouble(min, max));
            }
        });

        table.set("randomInt", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int min = LuaArgHelper.optInt(a, 1, 0);
                int max = LuaArgHelper.optInt(a, 2, 100);
                return LuaValue.valueOf(ThreadLocalRandom.current().nextInt(min, max + 1));
            }
        });

        table.set("dist", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double x1 = LuaArgHelper.optDouble(a, 1, 0);
                double y1 = LuaArgHelper.optDouble(a, 2, 0);
                double x2 = LuaArgHelper.optDouble(a, 3, 0);
                double y2 = LuaArgHelper.optDouble(a, 4, 0);
                return LuaValue.valueOf(Math.hypot(x2 - x1, y2 - y1));
            }
        });

        table.set("dist3d", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double x1 = LuaArgHelper.optDouble(a, 1, 0);
                double y1 = LuaArgHelper.optDouble(a, 2, 0);
                double z1 = LuaArgHelper.optDouble(a, 3, 0);
                double x2 = LuaArgHelper.optDouble(a, 4, 0);
                double y2 = LuaArgHelper.optDouble(a, 5, 0);
                double z2 = LuaArgHelper.optDouble(a, 6, 0);
                double dx = x2 - x1;
                double dy = y2 - y1;
                double dz = z2 - z1;
                return LuaValue.valueOf(Math.sqrt(dx * dx + dy * dy + dz * dz));
            }
        });

        return table;
    }
}
