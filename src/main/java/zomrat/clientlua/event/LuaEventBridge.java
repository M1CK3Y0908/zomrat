package zomrat.clientlua.event;

import zomrat.clientlua.ScriptManager;
import zomrat.clientlua.api.EntityWrapper;
import zomrat.clientlua.api.LuaArgHelper;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.*;
import zomrat.clientmisc.event.types.EventType;
import zomrat.clientother.util.KeyBindUtil;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaEventBridge {

    @EventTarget
    public void onTick(TickEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "tick");
        table.set("isPre", LuaValue.valueOf(event.getType() == EventType.PRE));
        table.set("isPost", LuaValue.valueOf(event.getType() == EventType.POST));
        ScriptManager.getInstance().dispatchToAll("tick", table);
    }

    @EventTarget
    public void onUpdate(UpdateEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "update");
        table.set("isPre", LuaValue.valueOf(event.getType() == EventType.PRE));
        table.set("isPost", LuaValue.valueOf(event.getType() == EventType.POST));
        table.set("getYaw", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getYaw()); }
        });
        table.set("getPitch", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getPitch()); }
        });
        table.set("setRotation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 2) {
                    float yaw = LuaArgHelper.optFloat(args, 1, event.getYaw());
                    float pitch = LuaArgHelper.optFloat(args, 2, event.getPitch());
                    int prio = LuaArgHelper.optInt(args, 3, 100);
                    event.setRotation(yaw, pitch, prio);
                }
                return LuaValue.NIL;
            }
        });
        ScriptManager.getInstance().dispatchToAll("update", table);
    }

    @EventTarget
    public void onPlayerUpdate(PlayerUpdateEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "playerUpdate");
        ScriptManager.getInstance().dispatchToAll("playerUpdate", table);
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "render2d");
        table.set("getPartialTicks", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getPartialTicks()); }
        });
        ScriptManager.getInstance().dispatchToAll("render2d", table);
    }

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "render3d");
        table.set("getPartialTicks", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getPartialTicks()); }
        });
        ScriptManager.getInstance().dispatchToAll("render3d", table);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        LuaTable table = PacketEventWrapper.wrap(event);
        ScriptManager.getInstance().dispatchToAll("packet", table);
        if (event.getType() == EventType.SEND) {
            ScriptManager.getInstance().dispatchToAll("packetSent", table);
        } else if (event.getType() == EventType.RECEIVE) {
            ScriptManager.getInstance().dispatchToAll("packetReceived", table);
        }
    }

    @EventTarget
    public void onKey(KeyEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "key");
        table.set("getKey", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getKey()); }
        });
        table.set("getKeyName", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(KeyBindUtil.getKeyName(event.getKey())); }
        });
        ScriptManager.getInstance().dispatchToAll("key", table);
    }

    @EventTarget
    public void onAttack(AttackEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "attack");
        table.set("getTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return EntityWrapper.wrap(event.getTarget());
            }
        });
        table.set("cancel", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                event.setCancelled(true);
                return LuaValue.NIL;
            }
        });
        ScriptManager.getInstance().dispatchToAll("attack", table);
    }

    @EventTarget
    public void onStrafe(StrafeEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "strafe");
        table.set("getStrafe", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getStrafe()); }
        });
        table.set("getForward", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getForward()); }
        });
        table.set("getFriction", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getFriction()); }
        });
        table.set("setStrafe", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                event.setStrafe(LuaArgHelper.optFloat(args, 1, 0));
                return LuaValue.NIL;
            }
        });
        table.set("setForward", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                event.setForward(LuaArgHelper.optFloat(args, 1, 0));
                return LuaValue.NIL;
            }
        });
        table.set("setFriction", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                event.setFriction(LuaArgHelper.optFloat(args, 1, 0));
                return LuaValue.NIL;
            }
        });
        ScriptManager.getInstance().dispatchToAll("strafe", table);
    }

    @EventTarget
    public void onKnockback(KnockbackEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "knockback");
        table.set("getX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getX()); } });
        table.set("getY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getY()); } });
        table.set("getZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.getZ()); } });
        table.set("setX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { event.setX(LuaArgHelper.optDouble(args, 1, event.getX())); return LuaValue.NIL; } });
        table.set("setY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { event.setY(LuaArgHelper.optDouble(args, 1, event.getY())); return LuaValue.NIL; } });
        table.set("setZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { event.setZ(LuaArgHelper.optDouble(args, 1, event.getZ())); return LuaValue.NIL; } });
        table.set("cancel", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { event.setCancelled(true); return LuaValue.NIL; } });
        ScriptManager.getInstance().dispatchToAll("knockback", table);
    }

    @EventTarget
    public void onSafeWalk(SafeWalkEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "safeWalk");
        table.set("isSafeWalk", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(event.isSafeWalk()); }
        });
        table.set("setSafeWalk", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                event.setSafeWalk(LuaArgHelper.optBoolean(args, 1, true));
                return LuaValue.NIL;
            }
        });
        ScriptManager.getInstance().dispatchToAll("safeWalk", table);
    }

    @EventTarget
    public void onLivingUpdate(LivingUpdateEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "livingUpdate");
        ScriptManager.getInstance().dispatchToAll("livingUpdate", table);
    }

    @EventTarget
    public void onLoadWorld(LoadWorldEvent event) {
        LuaTable table = LuaEventWrapper.wrapGeneric(event, "loadWorld");
        ScriptManager.getInstance().dispatchToAll("loadWorld", table);
    }
}

