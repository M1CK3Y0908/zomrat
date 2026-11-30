package zomrat.clientlua.api;

import net.minecraft.block.BlockAir;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.Potion;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class MovementAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("getDirection", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer == null) return LuaValue.valueOf(0);
                float rotationYaw = LuaArgHelper.optFloat(a, 1, mc.thePlayer.rotationYaw);
                float forward = mc.thePlayer.moveForward;
                float strafe = mc.thePlayer.moveStrafing;

                if (forward == 0.0F && strafe == 0.0F) return LuaValue.valueOf(Math.toRadians(rotationYaw));

                boolean reversed = forward < 0.0F;
                float strafingYaw = 90.0F * (forward > 0.0F ? 0.5F : (reversed ? -0.5F : 1.0F));

                if (reversed) rotationYaw += 180.0F;
                if (strafe > 0.0F) rotationYaw -= strafingYaw;
                else if (strafe < 0.0F) rotationYaw += strafingYaw;

                return LuaValue.valueOf(Math.toRadians(rotationYaw));
            }
        });

        table.set("getBaseMoveSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                double baseSpeed = 0.2873D;
                if (mc.thePlayer != null) {
                    if (mc.thePlayer.isPotionActive(Potion.moveSpeed)) {
                        int amp = mc.thePlayer.getActivePotionEffect(Potion.moveSpeed).getAmplifier();
                        baseSpeed *= (1.0D + 0.2D * (amp + 1));
                    }
                    if (mc.thePlayer.isPotionActive(Potion.moveSlowdown)) {
                        int amp = mc.thePlayer.getActivePotionEffect(Potion.moveSlowdown).getAmplifier();
                        baseSpeed *= (1.0D - 0.15D * (amp + 1));
                    }
                }
                return LuaValue.valueOf(baseSpeed);
            }
        });

        table.set("getJumpMotion", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                float motion = 0.42F;
                if (mc.thePlayer != null && mc.thePlayer.isPotionActive(Potion.jump)) {
                    motion += (mc.thePlayer.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
                }
                return LuaValue.valueOf(motion);
            }
        });

        table.set("getSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null) {
                    return LuaValue.valueOf(Math.hypot(mc.thePlayer.motionX, mc.thePlayer.motionZ));
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("isOverVoid", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer == null || mc.theWorld == null) return LuaValue.FALSE;
                double x = LuaArgHelper.optDouble(a, 1, mc.thePlayer.posX);
                double y = LuaArgHelper.optDouble(a, 2, mc.thePlayer.posY);
                double z = LuaArgHelper.optDouble(a, 3, mc.thePlayer.posZ);

                for (int currentY = (int) y; currentY >= 0; currentY--) {
                    BlockPos pos = new BlockPos(x, currentY, z);
                    if (!(mc.theWorld.getBlockState(pos).getBlock() instanceof BlockAir)) {
                        return LuaValue.FALSE;
                    }
                }
                return LuaValue.TRUE;
            }
        });

        table.set("getDistanceToGround", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer == null || mc.theWorld == null) return LuaValue.valueOf(0);
                double x = mc.thePlayer.posX;
                double y = mc.thePlayer.posY;
                double z = mc.thePlayer.posZ;

                for (int currentY = (int) y; currentY >= 0; currentY--) {
                    BlockPos pos = new BlockPos(x, currentY, z);
                    if (mc.theWorld.getBlockState(pos).getBlock().isCollidable()) {
                        return LuaValue.valueOf(y - (currentY + 1.0));
                    }
                }
                return LuaValue.valueOf(y);
            }
        });

        table.set("getFallDistance", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.fallDistance : 0);
            }
        });

        table.set("setFallDistance", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null) {
                    mc.thePlayer.fallDistance = LuaArgHelper.optFloat(a, 1, 0);
                }
                return LuaValue.NIL;
            }
        });

        table.set("isInLiquid", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.thePlayer != null && (mc.thePlayer.isInWater() || mc.thePlayer.isInLava()));
            }
        });

        table.set("isInWeb", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isWet());
            }
        });

        table.set("isCollidedHorizontally", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isCollidedHorizontally);
            }
        });

        table.set("isCollidedVertically", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isCollidedVertically);
            }
        });

        table.set("getStepHeight", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.stepHeight : 0.6f);
            }
        });

        table.set("setStepHeight", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null) {
                    mc.thePlayer.stepHeight = LuaArgHelper.optFloat(a, 1, 0.6f);
                }
                return LuaValue.NIL;
            }
        });

        table.set("stop", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null) {
                    mc.thePlayer.motionX = 0;
                    mc.thePlayer.motionZ = 0;
                }
                return LuaValue.NIL;
            }
        });

        table.set("forward", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null) {
                    double speed = LuaArgHelper.optDouble(a, 1, 0.2);
                    double rad = Math.toRadians(mc.thePlayer.rotationYaw);
                    mc.thePlayer.motionX = -Math.sin(rad) * speed;
                    mc.thePlayer.motionZ = Math.cos(rad) * speed;
                }
                return LuaValue.NIL;
            }
        });

        table.set("strafe", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null) {
                    double speed = LuaArgHelper.optDouble(a, 1, 0.2);
                    if (mc.thePlayer.moveForward != 0 || mc.thePlayer.moveStrafing != 0) {
                        float forward = mc.thePlayer.moveForward;
                        float strafe = mc.thePlayer.moveStrafing;
                        float yaw = mc.thePlayer.rotationYaw;
                        if (forward < 0.0F) yaw += 180.0F;
                        if (strafe > 0.0F) yaw -= 90.0F * (forward > 0.0F ? 0.5F : (forward < 0.0F ? -0.5F : 1.0F));
                        else if (strafe < 0.0F) yaw += 90.0F * (forward > 0.0F ? 0.5F : (forward < 0.0F ? -0.5F : 1.0F));
                        double rad = Math.toRadians(yaw);
                        mc.thePlayer.motionX = -Math.sin(rad) * speed;
                        mc.thePlayer.motionZ = Math.cos(rad) * speed;
                    }
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}
