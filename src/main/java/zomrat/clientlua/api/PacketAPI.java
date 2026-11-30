package zomrat.clientlua.api;

import zomrat.clientlua.packet.LuaPacketWrapper;
import zomrat.clientother.util.network.PacketUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.*;
import net.minecraft.network.play.server.*;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class PacketAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        // 1. Packet Transmission
        table.set("send", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                Packet<?> p = extractPacket(args.arg1());
                if (p != null && mc.getNetHandler() != null) {
                    mc.getNetHandler().addToSendQueue(p);
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendPacket", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                Packet<?> p = extractPacket(args.arg1());
                if (p != null && mc.getNetHandler() != null) {
                    PacketUtil.sendPacket(p);
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendPacketNoEvent", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                Packet<?> p = extractPacket(args.arg1());
                if (p != null && mc.getNetHandler() != null) {
                    PacketUtil.sendPacketNoEvent(p);
                }
                return LuaValue.NIL;
            }
        });

        table.set("receivePacket", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                Packet<?> p = extractPacket(args.arg1());
                if (p != null && mc.getNetHandler() != null) {
                    try {
                        ((Packet<net.minecraft.network.play.INetHandlerPlayClient>) p).processPacket(mc.getNetHandler());
                    } catch (Exception ignored) {}
                }
                return LuaValue.NIL;
            }
        });

        // 2. Convenience Helpers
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

        // 3. Packet Factory Constructors (Returns Wrapped Packet Table)
        table.set("createC03", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                boolean onGround = LuaArgHelper.optBoolean(args, 1, true);
                return LuaPacketWrapper.wrap(new C03PacketPlayer(onGround), null);
            }
        });

        table.set("createC04", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                double x = LuaArgHelper.optDouble(args, 1, 0);
                double y = LuaArgHelper.optDouble(args, 2, 0);
                double z = LuaArgHelper.optDouble(args, 3, 0);
                boolean onGround = LuaArgHelper.optBoolean(args, 4, true);
                return LuaPacketWrapper.wrap(new C03PacketPlayer.C04PacketPlayerPosition(x, y, z, onGround), null);
            }
        });

        table.set("createC05", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                float yaw = LuaArgHelper.optFloat(args, 1, 0);
                float pitch = LuaArgHelper.optFloat(args, 2, 0);
                boolean onGround = LuaArgHelper.optBoolean(args, 3, true);
                return LuaPacketWrapper.wrap(new C03PacketPlayer.C05PacketPlayerLook(yaw, pitch, onGround), null);
            }
        });

        table.set("createC06", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                double x = LuaArgHelper.optDouble(args, 1, 0);
                double y = LuaArgHelper.optDouble(args, 2, 0);
                double z = LuaArgHelper.optDouble(args, 3, 0);
                float yaw = LuaArgHelper.optFloat(args, 4, 0);
                float pitch = LuaArgHelper.optFloat(args, 5, 0);
                boolean onGround = LuaArgHelper.optBoolean(args, 6, true);
                return LuaPacketWrapper.wrap(new C03PacketPlayer.C06PacketPlayerPosLook(x, y, z, yaw, pitch, onGround), null);
            }
        });

        table.set("createC0A", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaPacketWrapper.wrap(new C0APacketAnimation(), null);
            }
        });

        table.set("createC02", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int entityId = LuaArgHelper.optInt(args, 1, 0);
                String actionName = LuaArgHelper.optString(args, 2, "ATTACK").toUpperCase();
                C02PacketUseEntity.Action action = C02PacketUseEntity.Action.ATTACK;
                try {
                    action = C02PacketUseEntity.Action.valueOf(actionName);
                } catch (Exception ignored) {}
                net.minecraft.entity.Entity entity = mc.theWorld != null ? mc.theWorld.getEntityByID(entityId) : null;
                if (entity != null) {
                    return LuaPacketWrapper.wrap(new C02PacketUseEntity(entity, action), null);
                }
                return LuaValue.NIL;
            }
        });

        table.set("createC08", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int x = LuaArgHelper.optInt(args, 1, 0);
                int y = LuaArgHelper.optInt(args, 2, 0);
                int z = LuaArgHelper.optInt(args, 3, 0);
                int direction = LuaArgHelper.optInt(args, 4, 255);
                ItemStack stack = mc.thePlayer != null ? mc.thePlayer.getHeldItem() : null;
                float fx = LuaArgHelper.optFloat(args, 5, 0.0f);
                float fy = LuaArgHelper.optFloat(args, 6, 0.0f);
                float fz = LuaArgHelper.optFloat(args, 7, 0.0f);
                return LuaPacketWrapper.wrap(new C08PacketPlayerBlockPlacement(new BlockPos(x, y, z), direction, stack, fx, fy, fz), null);
            }
        });

        table.set("createC07", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String statusStr = LuaArgHelper.optString(args, 1, "START_DESTROY_BLOCK");
                int x = LuaArgHelper.optInt(args, 2, 0);
                int y = LuaArgHelper.optInt(args, 3, 0);
                int z = LuaArgHelper.optInt(args, 4, 0);
                String facingStr = LuaArgHelper.optString(args, 5, "UP");
                C07PacketPlayerDigging.Action status = C07PacketPlayerDigging.Action.START_DESTROY_BLOCK;
                try { status = C07PacketPlayerDigging.Action.valueOf(statusStr.toUpperCase()); } catch (Exception ignored) {}
                EnumFacing facing = EnumFacing.UP;
                try { facing = EnumFacing.valueOf(facingStr.toUpperCase()); } catch (Exception ignored) {}
                return LuaPacketWrapper.wrap(new C07PacketPlayerDigging(status, new BlockPos(x, y, z), facing), null);
            }
        });

        table.set("createC09", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int slot = LuaArgHelper.optInt(args, 1, 0);
                return LuaPacketWrapper.wrap(new C09PacketHeldItemChange(slot), null);
            }
        });

        table.set("createC01", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String message = LuaArgHelper.optString(args, 1, "");
                return LuaPacketWrapper.wrap(new C01PacketChatMessage(message), null);
            }
        });

        table.set("createS12", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int entityId = LuaArgHelper.optInt(args, 1, mc.thePlayer != null ? mc.thePlayer.getEntityId() : 0);
                double mx = LuaArgHelper.optDouble(args, 2, 0);
                double my = LuaArgHelper.optDouble(args, 3, 0);
                double mz = LuaArgHelper.optDouble(args, 4, 0);
                return LuaPacketWrapper.wrap(new S12PacketEntityVelocity(entityId, mx, my, mz), null);
            }
        });

        return table;
    }

    private static Packet<?> extractPacket(LuaValue value) {
        if (value == null || value.isnil()) return null;
        if (value.isuserdata()) {
            Object obj = value.touserdata();
            if (obj instanceof Packet<?>) return (Packet<?>) obj;
        }
        if (value.istable()) {
            LuaValue pktVal = value.get("getPacket");
            if (pktVal.isfunction()) {
                LuaValue result = pktVal.call();
                if (result.isuserdata()) {
                    Object obj = result.touserdata();
                    if (obj instanceof Packet<?>) return (Packet<?>) obj;
                }
            }
        }
        return null;
    }
}
