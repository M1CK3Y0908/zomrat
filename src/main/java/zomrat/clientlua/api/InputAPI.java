package zomrat.clientlua.api;

import zomrat.clientother.util.KeyBindUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class InputAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("isKeyDown", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int key = LuaArgHelper.optInt(a, 1, 0);
                if (key > 0 && key < Keyboard.KEYBOARD_SIZE) {
                    return LuaValue.valueOf(Keyboard.isKeyDown(key));
                }
                return LuaValue.FALSE;
            }
        });

        table.set("isMouseButtonDown", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int btn = LuaArgHelper.optInt(a, 1, 0);
                return LuaValue.valueOf(Mouse.isButtonDown(btn));
            }
        });

        table.set("getMouseX", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(Mouse.getX()); } });
        table.set("getMouseY", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(Mouse.getY()); } });
        table.set("getMouseDX", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(Mouse.getDX()); } });
        table.set("getMouseDY", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(Mouse.getDY()); } });
        table.set("getDWheel", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(Mouse.getDWheel()); } });

        table.set("pressKey", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int key = LuaArgHelper.optInt(a, 1, 0);
                if (key > 0) {
                    KeyBinding.setKeyBindState(key, true);
                    KeyBinding.onTick(key);
                }
                return LuaValue.NIL;
            }
        });

        table.set("releaseKey", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int key = LuaArgHelper.optInt(a, 1, 0);
                if (key > 0) {
                    KeyBinding.setKeyBindState(key, false);
                }
                return LuaValue.NIL;
            }
        });

        table.set("clickMouse", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int btn = LuaArgHelper.optInt(a, 1, 0);
                if (btn == 0) {
                    mc.addScheduledTask(() -> {
                        if (mc.thePlayer != null) mc.thePlayer.swingItem();
                    });
                }
                return LuaValue.NIL;
            }
        });

        table.set("setLeftClicking", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                boolean state = LuaArgHelper.optBoolean(a, 1, true);
                if (mc.gameSettings != null) {
                    KeyBinding.setKeyBindState(mc.gameSettings.keyBindAttack.getKeyCode(), state);
                }
                return LuaValue.NIL;
            }
        });

        table.set("setRightClicking", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                boolean state = LuaArgHelper.optBoolean(a, 1, true);
                if (mc.gameSettings != null) {
                    KeyBinding.setKeyBindState(mc.gameSettings.keyBindUseItem.getKeyCode(), state);
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}
