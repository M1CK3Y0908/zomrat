package zomrat.clientlua.api;

import zomrat.clientother.util.SoundUtil;
import net.minecraft.client.Minecraft;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class SoundAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("play", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                String name = LuaArgHelper.optString(a, 1, "");
                float volume = LuaArgHelper.optFloat(a, 2, 1.0f);
                float pitch = LuaArgHelper.optFloat(a, 3, 1.0f);
                if (!name.isEmpty() && mc.thePlayer != null) {
                    mc.thePlayer.playSound(name, volume, pitch);
                }
                return LuaValue.NIL;
            }
        });

        table.set("stopAll", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.getSoundHandler() != null) {
                    mc.getSoundHandler().stopSounds();
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}
