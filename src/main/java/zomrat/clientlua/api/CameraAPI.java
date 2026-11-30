package zomrat.clientlua.api;

import zomrat.clientmain.mixin.IAccessorRenderManager;
import net.minecraft.client.Minecraft;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class CameraAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("getFov", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.gameSettings != null ? mc.gameSettings.fovSetting : 70.0f);
            }
        });

        table.set("setFov", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.gameSettings != null) {
                    mc.gameSettings.fovSetting = LuaArgHelper.optFloat(a, 1, 70.0f);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getThirdPersonView", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.gameSettings != null ? mc.gameSettings.thirdPersonView : 0);
            }
        });

        table.set("setThirdPersonView", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.gameSettings != null) {
                    mc.gameSettings.thirdPersonView = LuaArgHelper.optInt(a, 1, 0);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getGamma", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.gameSettings != null ? mc.gameSettings.gammaSetting : 1.0f);
            }
        });

        table.set("setGamma", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.gameSettings != null) {
                    mc.gameSettings.gammaSetting = LuaArgHelper.optFloat(a, 1, 1.0f);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getRenderPos", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaTable pos = new LuaTable();
                if (mc.getRenderManager() != null) {
                    IAccessorRenderManager rm = (IAccessorRenderManager) mc.getRenderManager();
                    pos.set("x", LuaValue.valueOf(rm.getRenderPosX()));
                    pos.set("y", LuaValue.valueOf(rm.getRenderPosY()));
                    pos.set("z", LuaValue.valueOf(rm.getRenderPosZ()));
                }
                return pos;
            }
        });

        return table;
    }
}
