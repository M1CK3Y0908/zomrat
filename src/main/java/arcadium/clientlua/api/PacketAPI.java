package arcadium.clientlua.api;

import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class PacketAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("send", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaValue packetVal = LuaArgHelper.getArg(args, 1);
                if (mc.getNetHandler() != null && packetVal.isuserdata()) {
                    Object obj = packetVal.touserdata();
                    if (obj instanceof Packet<?>) {
                        mc.getNetHandler().addToSendQueue((Packet<?>) obj);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendPosition", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null && LuaArgHelper.getArgCount(args) >= 4) {
                    double x = LuaArgHelper.optDouble(args, 1, 0);
                    double y = LuaArgHelper.optDouble(args, 2, 0);
                    double z = LuaArgHelper.optDouble(args, 3, 0);
                    boolean ground = LuaArgHelper.optBoolean(args, 4, true);
                    mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, ground));
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendRotation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null && LuaArgHelper.getArgCount(args) >= 3) {
                    float yaw = LuaArgHelper.optFloat(args, 1, 0);
                    float pitch = LuaArgHelper.optFloat(args, 2, 0);
                    boolean ground = LuaArgHelper.optBoolean(args, 3, true);
                    mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C05PacketPlayerLook(yaw, pitch, ground));
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendPositionRotation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null && LuaArgHelper.getArgCount(args) >= 5) {
                    double x = LuaArgHelper.optDouble(args, 1, 0);
                    double y = LuaArgHelper.optDouble(args, 2, 0);
                    double z = LuaArgHelper.optDouble(args, 3, 0);
                    float yaw = LuaArgHelper.optFloat(args, 4, 0);
                    float pitch = LuaArgHelper.optFloat(args, 5, 0);
                    boolean ground = LuaArgHelper.optBoolean(args, 6, true);
                    mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C06PacketPlayerPosLook(x, y, z, yaw, pitch, ground));
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendAnimation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null) {
                    mc.getNetHandler().addToSendQueue(new C0APacketAnimation());
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendHeldItemChange", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null && LuaArgHelper.getArgCount(args) >= 1) {
                    int slot = LuaArgHelper.optInt(args, 1, 0);
                    mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(slot));
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendChatMessage", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null && LuaArgHelper.getArgCount(args) >= 1) {
                    String msg = LuaArgHelper.optString(args, 1, "");
                    mc.getNetHandler().addToSendQueue(new C01PacketChatMessage(msg));
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendEntityAction", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null && mc.thePlayer != null && LuaArgHelper.getArgCount(args) >= 1) {
                    String actionName = LuaArgHelper.optString(args, 1, "").toUpperCase();
                    try {
                        C0BPacketEntityAction.Action action = C0BPacketEntityAction.Action.valueOf(actionName);
                        mc.getNetHandler().addToSendQueue(new C0BPacketEntityAction(mc.thePlayer, action));
                    } catch (Exception ignored) {}
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendCloseWindow", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getNetHandler() != null && LuaArgHelper.getArgCount(args) >= 1) {
                    int windowId = LuaArgHelper.optInt(args, 1, 0);
                    mc.getNetHandler().addToSendQueue(new C0DPacketCloseWindow(windowId));
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

