package zomrat.clientlua.api;

import zomrat.clientlua.packet.LuaPacketWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Packet;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class NetworkAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("send", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null && mc.getNetHandler() != null) {
                    LuaValue packetVal = LuaArgHelper.getArg(a, 1);
                    Packet<?> rawPacket = extractPacket(packetVal);
                    if (rawPacket != null) {
                        mc.thePlayer.sendQueue.addToSendQueue(rawPacket);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("sendNoEvent", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null && mc.getNetHandler() != null && mc.getNetHandler().getNetworkManager() != null) {
                    LuaValue packetVal = LuaArgHelper.getArg(a, 1);
                    Packet<?> rawPacket = extractPacket(packetVal);
                    if (rawPacket != null) {
                        mc.getNetHandler().getNetworkManager().sendPacket(rawPacket);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("receive", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.getNetHandler() != null) {
                    LuaValue packetVal = LuaArgHelper.getArg(a, 1);
                    Packet rawPacket = extractPacket(packetVal);
                    if (rawPacket != null) {
                        try {
                            rawPacket.processPacket(mc.getNetHandler());
                        } catch (Exception ignored) {}
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("getPing", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null && mc.getNetHandler() != null) {
                    net.minecraft.client.network.NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
                    if (info != null) return LuaValue.valueOf(info.getResponseTime());
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("getServerIP", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.getCurrentServerData() != null) {
                    return LuaValue.valueOf(mc.getCurrentServerData().serverIP);
                }
                return LuaValue.valueOf("Singleplayer");
            }
        });

        return table;
    }

    private static Packet<?> extractPacket(LuaValue val) {
        if (val == null || val.isnil()) return null;
        if (val.istable() && val.get("getRawPacket").isfunction()) {
            Object obj = val.get("getRawPacket").call().touserdata();
            if (obj instanceof Packet) return (Packet<?>) obj;
        }
        if (val.isuserdata()) {
            Object obj = val.touserdata();
            if (obj instanceof Packet) return (Packet<?>) obj;
        }
        return null;
    }
}
