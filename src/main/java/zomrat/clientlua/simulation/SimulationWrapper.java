package zomrat.clientlua.simulation;

import zomrat.clientlua.api.LuaArgHelper;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class SimulationWrapper {

    public static LuaTable wrap(SimulatedPlayer sim) {
        if (sim == null) return new LuaTable();

        LuaTable table = new LuaTable();

        table.set("tick", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.optInt(args, 1, 1);
                for (int i = 0; i < count; i++) {
                    sim.tick();
                }
                return LuaValue.NIL;
            }
        });

        table.set("getX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.posX); } });
        table.set("getY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.posY); } });
        table.set("getZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.posZ); } });

        table.set("getMotionX", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.motionX); } });
        table.set("getMotionY", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.motionY); } });
        table.set("getMotionZ", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.motionZ); } });

        table.set("setMotion", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.motionX = LuaArgHelper.optDouble(args, 1, sim.motionX);
                sim.motionY = LuaArgHelper.optDouble(args, 2, sim.motionY);
                sim.motionZ = LuaArgHelper.optDouble(args, 3, sim.motionZ);
                return LuaValue.NIL;
            }
        });

        table.set("setForward", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.moveForward = LuaArgHelper.optFloat(args, 1, 0.0f);
                return LuaValue.NIL;
            }
        });

        table.set("setStrafe", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.moveStrafe = LuaArgHelper.optFloat(args, 1, 0.0f);
                return LuaValue.NIL;
            }
        });

        table.set("setJump", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.jump = LuaArgHelper.optBoolean(args, 1, true);
                return LuaValue.NIL;
            }
        });

        table.set("setSneak", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.sneak = LuaArgHelper.optBoolean(args, 1, true);
                return LuaValue.NIL;
            }
        });

        table.set("setYaw", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.rotationYaw = LuaArgHelper.optFloat(args, 1, sim.rotationYaw);
                return LuaValue.NIL;
            }
        });

        table.set("setPitch", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.rotationPitch = LuaArgHelper.optFloat(args, 1, sim.rotationPitch);
                return LuaValue.NIL;
            }
        });

        table.set("setSprinting", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                sim.sprinting = LuaArgHelper.optBoolean(args, 1, true);
                return LuaValue.NIL;
            }
        });

        table.set("isOnGround", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.onGround); } });
        table.set("isCollidedHorizontally", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.isCollidedHorizontally); } });
        table.set("isCollidedVertically", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(sim.isCollidedVertically); } });

        return table;
    }
}
