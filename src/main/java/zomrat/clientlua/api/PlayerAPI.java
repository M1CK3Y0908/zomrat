package zomrat.clientlua.api;

import zomrat.Zomrat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class PlayerAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        // 1. Coordinates & Position
        table.set("getX", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.posX : 0);
            }
        });
        table.set("getY", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.posY : 0);
            }
        });
        table.set("getZ", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.posZ : 0);
            }
        });
        table.set("getPrevX", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.prevPosX : 0);
            }
        });
        table.set("getPrevY", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.prevPosY : 0);
            }
        });
        table.set("getPrevZ", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.prevPosZ : 0);
            }
        });
        table.set("setPosition", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && LuaArgHelper.getArgCount(args) >= 3) {
                    double x = LuaArgHelper.optDouble(args, 1, mc.thePlayer.posX);
                    double y = LuaArgHelper.optDouble(args, 2, mc.thePlayer.posY);
                    double z = LuaArgHelper.optDouble(args, 3, mc.thePlayer.posZ);
                    mc.thePlayer.setPosition(x, y, z);
                }
                return LuaValue.NIL;
            }
        });
        table.set("setPos", table.get("setPosition"));

        // 2. Motion & Velocity
        table.set("getMotionX", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.motionX : 0);
            }
        });
        table.set("getMotionY", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.motionY : 0);
            }
        });
        table.set("getMotionZ", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.motionZ : 0);
            }
        });
        table.set("setMotionX", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.motionX = LuaArgHelper.optDouble(args, 1, 0);
                return LuaValue.NIL;
            }
        });
        table.set("setMotionY", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.motionY = LuaArgHelper.optDouble(args, 1, 0);
                return LuaValue.NIL;
            }
        });
        table.set("setMotionZ", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.motionZ = LuaArgHelper.optDouble(args, 1, 0);
                return LuaValue.NIL;
            }
        });
        table.set("setMotion", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && LuaArgHelper.getArgCount(args) >= 3) {
                    mc.thePlayer.motionX = LuaArgHelper.optDouble(args, 1, mc.thePlayer.motionX);
                    mc.thePlayer.motionY = LuaArgHelper.optDouble(args, 2, mc.thePlayer.motionY);
                    mc.thePlayer.motionZ = LuaArgHelper.optDouble(args, 3, mc.thePlayer.motionZ);
                }
                return LuaValue.NIL;
            }
        });

        // 3. Speed & Strafe
        table.set("getSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.valueOf(0);
                return LuaValue.valueOf(Math.hypot(mc.thePlayer.motionX, mc.thePlayer.motionZ));
            }
        });
        table.set("getBPS", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.valueOf(0);
                double bps = Math.hypot(mc.thePlayer.posX - mc.thePlayer.prevPosX, mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * 20.0;
                return LuaValue.valueOf(bps);
            }
        });
        table.set("setSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.NIL;
                double speed = LuaArgHelper.optDouble(args, 1, 0.28);
                double forward = mc.thePlayer.movementInput.moveForward;
                double strafe = mc.thePlayer.movementInput.moveStrafe;
                float yaw = mc.thePlayer.rotationYaw;
                if (forward == 0.0 && strafe == 0.0) {
                    mc.thePlayer.motionX = 0.0;
                    mc.thePlayer.motionZ = 0.0;
                } else {
                    if (forward != 0.0) {
                        if (strafe > 0.0) {
                            yaw += (float)(forward > 0.0 ? -45 : 45);
                        } else if (strafe < 0.0) {
                            yaw += (float)(forward > 0.0 ? 45 : -45);
                        }
                        strafe = 0.0;
                        if (forward > 0.0) forward = 1.0;
                        else if (forward < 0.0) forward = -1.0;
                    }
                    double cos = Math.cos(Math.toRadians(yaw + 90.0f));
                    double sin = Math.sin(Math.toRadians(yaw + 90.0f));
                    mc.thePlayer.motionX = forward * speed * cos + strafe * speed * sin;
                    mc.thePlayer.motionZ = forward * speed * sin - strafe * speed * cos;
                }
                return LuaValue.NIL;
            }
        });
        table.set("strafe", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.NIL;
                double speed = LuaArgHelper.optDouble(args, 1, 0.28);
                float yaw = LuaArgHelper.getArgCount(args) >= 2 ? LuaArgHelper.optFloat(args, 2, mc.thePlayer.rotationYaw) : mc.thePlayer.rotationYaw;
                double forward = mc.thePlayer.movementInput.moveForward;
                double strafe = mc.thePlayer.movementInput.moveStrafe;
                if (forward == 0.0 && strafe == 0.0) {
                    mc.thePlayer.motionX = 0.0;
                    mc.thePlayer.motionZ = 0.0;
                } else {
                    if (forward != 0.0) {
                        if (strafe > 0.0) yaw += (float)(forward > 0.0 ? -45 : 45);
                        else if (strafe < 0.0) yaw += (float)(forward > 0.0 ? 45 : -45);
                        strafe = 0.0;
                        if (forward > 0.0) forward = 1.0;
                        else if (forward < 0.0) forward = -1.0;
                    }
                    double cos = Math.cos(Math.toRadians(yaw + 90.0f));
                    double sin = Math.sin(Math.toRadians(yaw + 90.0f));
                    mc.thePlayer.motionX = forward * speed * cos + strafe * speed * sin;
                    mc.thePlayer.motionZ = forward * speed * sin - strafe * speed * cos;
                }
                return LuaValue.NIL;
            }
        });

        // 4. Movement States & Attributes
        table.set("jump", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.jump();
                return LuaValue.NIL;
            }
        });
        table.set("isOnGround", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.onGround);
            }
        });
        table.set("setOnGround", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.onGround = LuaArgHelper.optBoolean(args, 1, true);
                return LuaValue.NIL;
            }
        });
        table.set("isCollidedHorizontally", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isCollidedHorizontally);
            }
        });
        table.set("isCollidedVertically", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isCollidedVertically);
            }
        });
        table.set("getFallDistance", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.fallDistance : 0);
            }
        });
        table.set("setFallDistance", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.fallDistance = LuaArgHelper.optFloat(args, 1, 0);
                return LuaValue.NIL;
            }
        });
        table.set("getStepHeight", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.stepHeight : 0);
            }
        });
        table.set("setStepHeight", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.stepHeight = LuaArgHelper.optFloat(args, 1, 0.6f);
                return LuaValue.NIL;
            }
        });
        table.set("isInWater", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isInWater());
            }
        });
        table.set("isInLava", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isInLava());
            }
        });
        table.set("isMoving", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.FALSE;
                return LuaValue.valueOf(mc.thePlayer.movementInput.moveForward != 0.0f || mc.thePlayer.movementInput.moveStrafe != 0.0f);
            }
        });

        // 5. Rotations & Aim
        table.set("getYaw", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.rotationYaw : 0);
            }
        });
        table.set("getPitch", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.rotationPitch : 0);
            }
        });
        table.set("setYaw", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.rotationYaw = LuaArgHelper.optFloat(args, 1, 0);
                return LuaValue.NIL;
            }
        });
        table.set("setPitch", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.rotationPitch = LuaArgHelper.optFloat(args, 1, 0);
                return LuaValue.NIL;
            }
        });
        table.set("setRotation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && LuaArgHelper.getArgCount(args) >= 2) {
                    mc.thePlayer.rotationYaw = LuaArgHelper.optFloat(args, 1, mc.thePlayer.rotationYaw);
                    mc.thePlayer.rotationPitch = LuaArgHelper.optFloat(args, 2, mc.thePlayer.rotationPitch);
                }
                return LuaValue.NIL;
            }
        });
        table.set("setSilentRotation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && Zomrat.rotationManager != null && LuaArgHelper.getArgCount(args) >= 2) {
                    float yaw = LuaArgHelper.optFloat(args, 1, mc.thePlayer.rotationYaw);
                    float pitch = LuaArgHelper.optFloat(args, 2, mc.thePlayer.rotationPitch);
                    int priority = LuaArgHelper.optInt(args, 3, 100);
                    Zomrat.rotationManager.setRotation(yaw, pitch, priority, true);
                }
                return LuaValue.NIL;
            }
        });
        table.set("getRotationsTo", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null || LuaArgHelper.getArgCount(args) < 3) return LuaValue.varargsOf(LuaValue.valueOf(0), LuaValue.valueOf(0));
                double x = LuaArgHelper.optDouble(args, 1, 0) - mc.thePlayer.posX;
                double y = LuaArgHelper.optDouble(args, 2, 0) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
                double z = LuaArgHelper.optDouble(args, 3, 0) - mc.thePlayer.posZ;
                double dist = MathHelper.sqrt_double(x * x + z * z);
                float yaw = (float) (Math.atan2(z, x) * 180.0D / Math.PI) - 90.0F;
                float pitch = (float) -(Math.atan2(y, dist) * 180.0D / Math.PI);
                return LuaValue.varargsOf(LuaValue.valueOf(yaw), LuaValue.valueOf(pitch));
            }
        });

        // 6. Combat & Actions
        table.set("attack", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null || mc.playerController == null) return LuaValue.NIL;
                LuaValue entityVal = LuaArgHelper.getArg(args, 1);
                if (entityVal.istable() && entityVal.get("getId").isfunction()) {
                    int id = entityVal.get("getId").call(entityVal).toint();
                    Entity target = mc.theWorld != null ? mc.theWorld.getEntityByID(id) : null;
                    if (target != null) {
                        mc.playerController.attackEntity(mc.thePlayer, target);
                        mc.thePlayer.swingItem();
                    }
                }
                return LuaValue.NIL;
            }
        });
        table.set("swingItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.swingItem();
                return LuaValue.NIL;
            }
        });
        table.set("leftClick", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc instanceof zomrat.clientmain.mixin.IAccessorMinecraft) {
                    ((zomrat.clientmain.mixin.IAccessorMinecraft) mc).callClickMouse();
                }
                return LuaValue.NIL;
            }
        });
        table.set("rightClick", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc instanceof zomrat.clientmain.mixin.IAccessorMinecraft) {
                    ((zomrat.clientmain.mixin.IAccessorMinecraft) mc).callRightClickMouse();
                }
                return LuaValue.NIL;
            }
        });

        // 7. Inventory & Hotbar
        table.set("getHeldSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.inventory.currentItem : 0);
            }
        });
        table.set("setHeldSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    int s = LuaArgHelper.optInt(args, 1, 0);
                    if (s >= 0 && s <= 8) mc.thePlayer.inventory.currentItem = s;
                }
                return LuaValue.NIL;
            }
        });
        table.set("getHeldItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    return ItemStackWrapper.wrap(mc.thePlayer.getHeldItem());
                }
                return LuaValue.NIL;
            }
        });
        table.set("getInventoryItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    int s = LuaArgHelper.optInt(args, 1, 0);
                    if (s >= 0 && s < mc.thePlayer.inventory.mainInventory.length) {
                        return ItemStackWrapper.wrap(mc.thePlayer.inventory.mainInventory[s]);
                    }
                }
                return LuaValue.NIL;
            }
        });
        table.set("clickWindow", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.playerController != null && LuaArgHelper.getArgCount(args) >= 4) {
                    int windowId = LuaArgHelper.optInt(args, 1, 0);
                    int slotId = LuaArgHelper.optInt(args, 2, 0);
                    int mouseButtonClicked = LuaArgHelper.optInt(args, 3, 0);
                    int mode = LuaArgHelper.optInt(args, 4, 0);
                    mc.playerController.windowClick(windowId, slotId, mouseButtonClicked, mode, mc.thePlayer);
                }
                return LuaValue.NIL;
            }
        });
        table.set("swapSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.playerController != null && LuaArgHelper.getArgCount(args) >= 2) {
                    int from = LuaArgHelper.optInt(args, 1, 0);
                    int to = LuaArgHelper.optInt(args, 2, 0);
                    mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, from, to, 2, mc.thePlayer);
                }
                return LuaValue.NIL;
            }
        });
        table.set("isInventoryOpen", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.currentScreen instanceof GuiInventory);
            }
        });
        table.set("closeInventory", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.closeScreen();
                return LuaValue.NIL;
            }
        });

        // 8. Health, Hunger, Status
        table.set("getId", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.getEntityId() : 0);
            }
        });
        table.set("getEntityId", table.get("getId"));

        table.set("getHealth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.getHealth() : 0);
            }
        });
        table.set("getMaxHealth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.getMaxHealth() : 0);
            }
        });
        table.set("getAbsorption", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.getAbsorptionAmount() : 0);
            }
        });
        table.set("getFoodLevel", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.getFoodStats().getFoodLevel() : 0);
            }
        });
        table.set("getHurtTime", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.hurtTime : 0);
            }
        });
        table.set("isBurning", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isBurning());
            }
        });
        table.set("isSneaking", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isSneaking());
            }
        });
        table.set("isSprinting", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null && mc.thePlayer.isSprinting());
            }
        });
        table.set("setSneaking", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.setSneaking(LuaArgHelper.optBoolean(args, 1, false));
                return LuaValue.NIL;
            }
        });
        table.set("setSprinting", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.setSprinting(LuaArgHelper.optBoolean(args, 1, false));
                return LuaValue.NIL;
            }
        });
        table.set("jump", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.jump();
                return LuaValue.NIL;
            }
        });

        table.set("swing", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) mc.thePlayer.swingItem();
                return LuaValue.NIL;
            }
        });

        table.set("isMoving", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.FALSE;
                return LuaValue.valueOf(mc.thePlayer.movementInput != null && (mc.thePlayer.movementInput.moveForward != 0 || mc.thePlayer.movementInput.moveStrafe != 0));
            }
        });

        table.set("setSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.NIL;
                double speed = LuaArgHelper.optDouble(args, 1, 0.2);
                float yaw = mc.thePlayer.rotationYaw;
                if (mc.thePlayer.movementInput != null) {
                    float forward = mc.thePlayer.movementInput.moveForward;
                    float strafe = mc.thePlayer.movementInput.moveStrafe;
                    if (forward != 0 || strafe != 0) {
                        if (forward != 0) {
                            if (strafe > 0) yaw += (forward > 0 ? -45 : 45);
                            else if (strafe < 0) yaw += (forward > 0 ? 45 : -45);
                            strafe = 0;
                            if (forward > 0) forward = 1;
                            else if (forward < 0) forward = -1;
                        }
                        double rad = Math.toRadians(yaw + 90);
                        mc.thePlayer.motionX = Math.cos(rad) * speed;
                        mc.thePlayer.motionZ = Math.sin(rad) * speed;
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("getRotationsToEntity", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null) return LuaValue.NIL;
                LuaValue target = LuaArgHelper.getArg(args, 1);
                Entity entity = null;
                if (target.istable() && target.get("getEntity").isfunction()) {
                    Object obj = target.get("getEntity").call().touserdata();
                    if (obj instanceof Entity) entity = (Entity) obj;
                }
                if (entity != null) {
                    double x = entity.posX - mc.thePlayer.posX;
                    double y = (entity.posY + entity.getEyeHeight() * 0.75) - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
                    double z = entity.posZ - mc.thePlayer.posZ;
                    double dist = MathHelper.sqrt_double(x * x + z * z);
                    float yaw = (float) (MathHelper.atan2(z, x) * 180.0D / Math.PI) - 90.0F;
                    float pitch = (float) (-(MathHelper.atan2(y, dist) * 180.0D / Math.PI));
                    LuaTable res = new LuaTable();
                    res.set("yaw", LuaValue.valueOf(yaw));
                    res.set("pitch", LuaValue.valueOf(pitch));
                    return res;
                }
                return LuaValue.NIL;
            }
        });

        table.set("getRotationsToBlock", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null || LuaArgHelper.getArgCount(args) < 3) return LuaValue.NIL;
                double bx = LuaArgHelper.optDouble(args, 1, 0) + 0.5;
                double by = LuaArgHelper.optDouble(args, 2, 0) + 0.5;
                double bz = LuaArgHelper.optDouble(args, 3, 0) + 0.5;
                double x = bx - mc.thePlayer.posX;
                double y = by - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
                double z = bz - mc.thePlayer.posZ;
                double dist = MathHelper.sqrt_double(x * x + z * z);
                float yaw = (float) (MathHelper.atan2(z, x) * 180.0D / Math.PI) - 90.0F;
                float pitch = (float) (-(MathHelper.atan2(y, dist) * 180.0D / Math.PI));
                LuaTable res = new LuaTable();
                res.set("yaw", LuaValue.valueOf(yaw));
                res.set("pitch", LuaValue.valueOf(pitch));
                return res;
            }
        });

        table.set("dropItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                boolean dropStack = LuaArgHelper.optBoolean(args, 1, false);
                if (mc.thePlayer != null) mc.thePlayer.dropOneItem(dropStack);
                return LuaValue.NIL;
            }
        });

        table.set("attack", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer == null || mc.playerController == null) return LuaValue.NIL;
                LuaValue target = LuaArgHelper.getArg(args, 1);
                Entity entity = null;
                if (target.istable() && target.get("getEntity").isfunction()) {
                    Object obj = target.get("getEntity").call().touserdata();
                    if (obj instanceof Entity) entity = (Entity) obj;
                }
                if (entity != null) {
                    mc.playerController.attackEntity(mc.thePlayer, entity);
                    mc.thePlayer.swingItem();
                }
                return LuaValue.NIL;
            }
        });

        table.set("spoofSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int slot = LuaArgHelper.optInt(args, 1, 0);
                zomrat.clientother.component.SlotSpoofComponent.setSpoofedSlot(slot);
                return LuaValue.NIL;
            }
        });

        table.set("resetSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                zomrat.clientother.component.SlotSpoofComponent.resetSlot();
                return LuaValue.NIL;
            }
        });

        table.set("getServerSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientother.component.SlotSpoofComponent.getServerSlot());
            }
        });

        table.set("isSlotSpoofed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientother.component.SlotSpoofComponent.isSpoofed());
            }
        });

        // ---------------------------------------------------------
        // Potion Effects & Attributes
        // ---------------------------------------------------------
        table.set("getActivePotionEffects", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable effects = new LuaTable();
                if (mc.thePlayer != null) {
                    int idx = 1;
                    for (net.minecraft.potion.PotionEffect effect : mc.thePlayer.getActivePotionEffects()) {
                        LuaTable eff = new LuaTable();
                        eff.set("id", LuaValue.valueOf(effect.getPotionID()));
                        eff.set("name", LuaValue.valueOf(effect.getEffectName()));
                        eff.set("durationTicks", LuaValue.valueOf(effect.getDuration()));
                        eff.set("duration", LuaValue.valueOf(effect.getDuration() / 20.0f));
                        eff.set("amplifier", LuaValue.valueOf(effect.getAmplifier()));
                        eff.set("isAmbient", LuaValue.valueOf(effect.getIsAmbient()));
                        effects.set(idx++, eff);
                    }
                }
                return effects;
            }
        });

        table.set("hasPotionEffect", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int id = LuaArgHelper.optInt(args, 1, 0);
                if (mc.thePlayer != null && id > 0 && id < net.minecraft.potion.Potion.potionTypes.length) {
                    return LuaValue.valueOf(mc.thePlayer.isPotionActive(id));
                }
                return LuaValue.FALSE;
            }
        });

        table.set("getPotionDuration", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int id = LuaArgHelper.optInt(args, 1, 0);
                if (mc.thePlayer != null && id > 0 && id < net.minecraft.potion.Potion.potionTypes.length) {
                    net.minecraft.potion.PotionEffect eff = mc.thePlayer.getActivePotionEffect(net.minecraft.potion.Potion.potionTypes[id]);
                    if (eff != null) return LuaValue.valueOf(eff.getDuration() / 20.0f);
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("getPotionAmplifier", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int id = LuaArgHelper.optInt(args, 1, 0);
                if (mc.thePlayer != null && id > 0 && id < net.minecraft.potion.Potion.potionTypes.length) {
                    net.minecraft.potion.PotionEffect eff = mc.thePlayer.getActivePotionEffect(net.minecraft.potion.Potion.potionTypes[id]);
                    if (eff != null) return LuaValue.valueOf(eff.getAmplifier());
                }
                return LuaValue.valueOf(0);
            }
        });

        return table;
    }
}

