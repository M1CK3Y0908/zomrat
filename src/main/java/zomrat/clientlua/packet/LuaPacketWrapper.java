package zomrat.clientlua.packet;

import zomrat.clientlua.api.ItemStackWrapper;
import zomrat.clientlua.api.LuaArgHelper;
import zomrat.clientmisc.event.events.callables.EventCancellable;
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

import java.lang.reflect.Field;

public class LuaPacketWrapper {

    public static LuaTable wrap(Packet<?> packet, EventCancellable cancellableEvent) {
        if (packet == null) return new LuaTable();

        LuaTable table = new LuaTable();

        // 1. Base Metadata
        table.set("getPacketName", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(packet.getClass().getSimpleName());
            }
        });

        table.set("getPacket", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.userdataOf(packet);
            }
        });

        table.set("isServerbound", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(packet.getClass().getSimpleName().startsWith("C"));
            }
        });

        table.set("isClientbound", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(packet.getClass().getSimpleName().startsWith("S"));
            }
        });

        table.set("cancel", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (cancellableEvent != null) {
                    cancellableEvent.setCancelled(true);
                }
                return LuaValue.NIL;
            }
        });

        table.set("isCancelled", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(cancellableEvent != null && cancellableEvent.isCancelled());
            }
        });

        // 2. Specialized Accessors based on Packet Type
        if (packet instanceof S08PacketPlayerPosLook) {
            S08PacketPlayerPosLook s08 = (S08PacketPlayerPosLook) packet;
            table.set("getX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s08.getX()); } });
            table.set("getY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s08.getY()); } });
            table.set("getZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s08.getZ()); } });
            table.set("getYaw", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s08.getYaw()); } });
            table.set("getPitch", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s08.getPitch()); } });
            table.set("setX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s08, "x", "field_148940_a", args.checkdouble(1)); return LuaValue.NIL; } });
            table.set("setY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s08, "y", "field_148938_b", args.checkdouble(1)); return LuaValue.NIL; } });
            table.set("setZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s08, "z", "field_148939_c", args.checkdouble(1)); return LuaValue.NIL; } });
            table.set("setYaw", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s08, "yaw", "field_148936_d", (float) args.checkdouble(1)); return LuaValue.NIL; } });
            table.set("setPitch", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s08, "pitch", "field_148937_e", (float) args.checkdouble(1)); return LuaValue.NIL; } });
        }
        else if (packet instanceof S12PacketEntityVelocity) {
            S12PacketEntityVelocity s12 = (S12PacketEntityVelocity) packet;
            table.set("getEntityId", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s12.getEntityID()); } });
            table.set("getMotionX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s12.getMotionX() / 8000.0); } });
            table.set("getMotionY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s12.getMotionY() / 8000.0); } });
            table.set("getMotionZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s12.getMotionZ() / 8000.0); } });
            table.set("setMotionX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s12, "motionX", "field_149415_b", (int) (args.checkdouble(1) * 8000.0)); return LuaValue.NIL; } });
            table.set("setMotionY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s12, "motionY", "field_149416_c", (int) (args.checkdouble(1) * 8000.0)); return LuaValue.NIL; } });
            table.set("setMotionZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s12, "motionZ", "field_149414_d", (int) (args.checkdouble(1) * 8000.0)); return LuaValue.NIL; } });
        }
        else if (packet instanceof S02PacketChat) {
            S02PacketChat s02 = (S02PacketChat) packet;
            table.set("getMessage", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s02.getChatComponent().getUnformattedText()); } });
            table.set("getFormattedMessage", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s02.getChatComponent().getFormattedText()); } });
            table.set("getType", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s02.getType()); } });
        }
        else if (packet instanceof S27PacketExplosion) {
            S27PacketExplosion s27 = (S27PacketExplosion) packet;
            table.set("getX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s27.getX()); } });
            table.set("getY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s27.getY()); } });
            table.set("getZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s27.getZ()); } });
            table.set("getStrength", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s27.getStrength()); } });
            table.set("getMotionX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s27.func_149149_c()); } });
            table.set("getMotionY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s27.func_149144_d()); } });
            table.set("getMotionZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(s27.func_149147_e()); } });
            table.set("setMotionX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s27, "field_149152_f", "field_149152_f", (float) args.checkdouble(1)); return LuaValue.NIL; } });
            table.set("setMotionY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s27, "field_149153_g", "field_149153_g", (float) args.checkdouble(1)); return LuaValue.NIL; } });
            table.set("setMotionZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(s27, "field_149159_h", "field_149159_h", (float) args.checkdouble(1)); return LuaValue.NIL; } });
        }
        else if (packet instanceof C03PacketPlayer) {
            C03PacketPlayer c03 = (C03PacketPlayer) packet;
            table.set("getX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.getPositionX()); } });
            table.set("getY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.getPositionY()); } });
            table.set("getZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.getPositionZ()); } });
            table.set("getYaw", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.getYaw()); } });
            table.set("getPitch", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.getPitch()); } });
            table.set("isOnGround", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.isOnGround()); } });
            table.set("isMoving", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.isMoving()); } });
            table.set("isRotating", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c03.getRotating()); } });

            table.set("setX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c03, "x", "field_149479_a", args.checkdouble(1)); setField(c03, "moving", "field_149480_h", true); return LuaValue.NIL; } });
            table.set("setY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c03, "y", "field_149477_b", args.checkdouble(1)); setField(c03, "moving", "field_149480_h", true); return LuaValue.NIL; } });
            table.set("setZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c03, "z", "field_149478_c", args.checkdouble(1)); setField(c03, "moving", "field_149480_h", true); return LuaValue.NIL; } });
            table.set("setYaw", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c03, "yaw", "field_149476_e", (float) args.checkdouble(1)); setField(c03, "rotating", "field_149481_i", true); return LuaValue.NIL; } });
            table.set("setPitch", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c03, "pitch", "field_149473_f", (float) args.checkdouble(1)); setField(c03, "rotating", "field_149481_i", true); return LuaValue.NIL; } });
            table.set("setOnGround", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c03, "onGround", "field_149474_g", args.checkboolean(1)); return LuaValue.NIL; } });
        }
        else if (packet instanceof C01PacketChatMessage) {
            C01PacketChatMessage c01 = (C01PacketChatMessage) packet;
            table.set("getMessage", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c01.getMessage()); } });
            table.set("setMessage", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c01, "message", "field_149440_a", args.checkjstring(1)); return LuaValue.NIL; } });
        }
        else if (packet instanceof C09PacketHeldItemChange) {
            C09PacketHeldItemChange c09 = (C09PacketHeldItemChange) packet;
            table.set("getSlot", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c09.getSlotId()); } });
            table.set("setSlot", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { setField(c09, "slotId", "field_149615_a", args.checkint(1)); return LuaValue.NIL; } });
        }
        else if (packet instanceof C02PacketUseEntity) {
            C02PacketUseEntity c02 = (C02PacketUseEntity) packet;
            table.set("getAction", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c02.getAction() != null ? c02.getAction().name() : "ATTACK"); } });
            table.set("getHitVec", new VarArgFunction() {
                @Override public Varargs invoke(Varargs args) {
                    Vec3 v = c02.getHitVec();
                    if (v == null) return LuaValue.NIL;
                    LuaTable vt = new LuaTable();
                    vt.set("x", LuaValue.valueOf(v.xCoord));
                    vt.set("y", LuaValue.valueOf(v.yCoord));
                    vt.set("z", LuaValue.valueOf(v.zCoord));
                    return vt;
                }
            });
        }
        else if (packet instanceof C08PacketPlayerBlockPlacement) {
            C08PacketPlayerBlockPlacement c08 = (C08PacketPlayerBlockPlacement) packet;
            table.set("getPosition", new VarArgFunction() {
                @Override public Varargs invoke(Varargs args) {
                    BlockPos p = c08.getPosition();
                    if (p == null) return LuaValue.NIL;
                    LuaTable pt = new LuaTable();
                    pt.set("x", LuaValue.valueOf(p.getX()));
                    pt.set("y", LuaValue.valueOf(p.getY()));
                    pt.set("z", LuaValue.valueOf(p.getZ()));
                    return pt;
                }
            });
            table.set("getPlacedBlockDirection", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c08.getPlacedBlockDirection()); } });
            table.set("getFacingX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c08.getPlacedBlockOffsetX()); } });
            table.set("getFacingY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c08.getPlacedBlockOffsetY()); } });
            table.set("getFacingZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c08.getPlacedBlockOffsetZ()); } });
            table.set("getStack", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return ItemStackWrapper.wrap(c08.getStack()); } });
        }
        else if (packet instanceof C07PacketPlayerDigging) {
            C07PacketPlayerDigging c07 = (C07PacketPlayerDigging) packet;
            table.set("getStatus", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c07.getStatus() != null ? c07.getStatus().name() : ""); } });
            table.set("getFacing", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c07.getFacing() != null ? c07.getFacing().getName() : ""); } });
            table.set("getPosition", new VarArgFunction() {
                @Override public Varargs invoke(Varargs args) {
                    BlockPos p = c07.getPosition();
                    if (p == null) return LuaValue.NIL;
                    LuaTable pt = new LuaTable();
                    pt.set("x", LuaValue.valueOf(p.getX()));
                    pt.set("y", LuaValue.valueOf(p.getY()));
                    pt.set("z", LuaValue.valueOf(p.getZ()));
                    return pt;
                }
            });
        }
        else if (packet instanceof C0BPacketEntityAction) {
            C0BPacketEntityAction c0b = (C0BPacketEntityAction) packet;
            table.set("getAction", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c0b.getAction() != null ? c0b.getAction().name() : ""); } });
            table.set("getAuxData", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(c0b.getAuxData()); } });
        }

        // 3. Generic Reflection Fallback
        table.set("getField", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (name.isEmpty()) return LuaValue.NIL;
                try {
                    Field f = packet.getClass().getDeclaredField(name);
                    f.setAccessible(true);
                    Object val = f.get(packet);
                    if (val instanceof Boolean) return LuaValue.valueOf((Boolean) val);
                    if (val instanceof Integer) return LuaValue.valueOf((Integer) val);
                    if (val instanceof Long) return LuaValue.valueOf((Long) val);
                    if (val instanceof Float) return LuaValue.valueOf((Float) val);
                    if (val instanceof Double) return LuaValue.valueOf((Double) val);
                    if (val instanceof String) return LuaValue.valueOf((String) val);
                } catch (Exception ignored) {}
                return LuaValue.NIL;
            }
        });

        table.set("setField", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                LuaValue val = LuaArgHelper.getArg(args, 2);
                if (!name.isEmpty() && !val.isnil()) {
                    try {
                        Field f = packet.getClass().getDeclaredField(name);
                        f.setAccessible(true);
                        if (val.isboolean()) f.set(packet, val.toboolean());
                        else if (val.isint()) f.set(packet, val.toint());
                        else if (val.isnumber()) f.set(packet, val.todouble());
                        else if (val.isstring()) f.set(packet, val.tojstring());
                    } catch (Exception ignored) {}
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }

    private static void setField(Object obj, String fieldName, String srgName, Object value) {
        try {
            Field f = null;
            try {
                f = obj.getClass().getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                f = obj.getClass().getDeclaredField(srgName);
            }
            f.setAccessible(true);
            f.set(obj, value);
        } catch (Exception ignored) {}
    }
}
