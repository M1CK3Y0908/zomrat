package zomrat.clientlua.api;

import zomrat.clientmain.mixin.IAccessorMinecraft;
import net.minecraft.client.Minecraft;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class TimerAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("getSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc instanceof IAccessorMinecraft) {
                    return LuaValue.valueOf(((IAccessorMinecraft) mc).getTimer().timerSpeed);
                }
                return LuaValue.valueOf(1.0f);
            }
        });

        table.set("setSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                float speed = LuaArgHelper.optFloat(a, 1, 1.0f);
                if (mc instanceof IAccessorMinecraft) {
                    ((IAccessorMinecraft) mc).getTimer().timerSpeed = speed;
                }
                return LuaValue.NIL;
            }
        });

        table.set("reset", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc instanceof IAccessorMinecraft) {
                    ((IAccessorMinecraft) mc).getTimer().timerSpeed = 1.0f;
                }
                return LuaValue.NIL;
            }
        });

        table.set("getElapsedPartialTicks", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc instanceof IAccessorMinecraft) {
                    return LuaValue.valueOf(((IAccessorMinecraft) mc).getTimer().elapsedPartialTicks);
                }
                return LuaValue.valueOf(0.0f);
            }
        });

        return table;
    }
}
