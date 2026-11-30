package zomrat.clientlua.event;

import zomrat.clientlua.api.LuaArgHelper;
import zomrat.clientlua.packet.LuaPacketWrapper;
import zomrat.clientmisc.event.impl.PacketEvent;
import zomrat.clientmisc.event.types.EventType;
import net.minecraft.network.Packet;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.lang.reflect.Field;

public class PacketEventWrapper {

    public static LuaTable wrap(PacketEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "packet");
        Packet<?> packet = event.getPacket();
        LuaTable wrappedPacket = LuaPacketWrapper.wrap(packet, event);

        table.set("packet", wrappedPacket);

        table.set("isSent", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(event.getType() == EventType.SEND);
            }
        });

        table.set("isReceived", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(event.getType() == EventType.RECEIVE);
            }
        });

        table.set("getPacketName", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(packet != null ? packet.getClass().getSimpleName() : "None");
            }
        });

        table.set("getPacket", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return wrappedPacket;
            }
        });

        table.set("getPacketData", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (packet == null) return LuaValue.NIL;
                String fieldName = LuaArgHelper.optString(args, 1, "");
                if (fieldName.isEmpty()) return LuaValue.NIL;
                try {
                    Field f = packet.getClass().getDeclaredField(fieldName);
                    f.setAccessible(true);
                    Object val = f.get(packet);
                    if (val instanceof Boolean) return LuaValue.valueOf((Boolean) val);
                    if (val instanceof Integer) return LuaValue.valueOf((Integer) val);
                    if (val instanceof Float) return LuaValue.valueOf((Float) val);
                    if (val instanceof Double) return LuaValue.valueOf((Double) val);
                    if (val instanceof String) return LuaValue.valueOf((String) val);
                } catch (Exception ignored) {}
                return LuaValue.NIL;
            }
        });

        table.set("setPacketData", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (packet == null || LuaArgHelper.getArgCount(args) < 2) return LuaValue.NIL;
                String fieldName = LuaArgHelper.optString(args, 1, "");
                LuaValue val = LuaArgHelper.getArg(args, 2);
                if (fieldName.isEmpty() || val == null) return LuaValue.NIL;
                try {
                    Field f = packet.getClass().getDeclaredField(fieldName);
                    f.setAccessible(true);
                    if (val.isboolean()) f.set(packet, val.toboolean());
                    else if (val.isint()) f.set(packet, val.toint());
                    else if (val.isnumber()) {
                        if (f.getType() == float.class || f.getType() == Float.class) {
                            f.set(packet, (float) val.todouble());
                        } else {
                            f.set(packet, val.todouble());
                        }
                    } else if (val.isstring()) f.set(packet, val.tojstring());
                } catch (Exception ignored) {}
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

