package zomrat.clientlua.api;

import zomrat.Zomrat;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class EntityWrapper {

    public static LuaTable wrap(Entity entity) {
        if (entity == null) return null;

        LuaTable table = new LuaTable();
        Minecraft mc = Minecraft.getMinecraft();

        table.set("getName", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.getName());
            }
        });

        table.set("getId", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.getEntityId());
            }
        });

        table.set("getUUID", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.getUniqueID().toString());
            }
        });

        table.set("getX", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.posX);
            }
        });

        table.set("getY", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.posY);
            }
        });

        table.set("getZ", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.posZ);
            }
        });

        table.set("getPrevX", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.prevPosX);
            }
        });

        table.set("getPrevY", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.prevPosY);
            }
        });

        table.set("getPrevZ", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.prevPosZ);
            }
        });

        table.set("getMotionX", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.motionX);
            }
        });

        table.set("getMotionY", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.motionY);
            }
        });

        table.set("getMotionZ", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.motionZ);
            }
        });

        table.set("getYaw", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.rotationYaw);
            }
        });

        table.set("getPitch", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.rotationPitch);
            }
        });

        table.set("getHealth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (entity instanceof EntityLivingBase) {
                    return LuaValue.valueOf(((EntityLivingBase) entity).getHealth());
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("getMaxHealth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (entity instanceof EntityLivingBase) {
                    return LuaValue.valueOf(((EntityLivingBase) entity).getMaxHealth());
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("getDistanceToPlayer", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    return LuaValue.valueOf(mc.thePlayer.getDistanceToEntity(entity));
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("getDistanceTo", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 3) {
                    double x = LuaArgHelper.optDouble(args, 1, 0);
                    double y = LuaArgHelper.optDouble(args, 2, 0);
                    double z = LuaArgHelper.optDouble(args, 3, 0);
                    return LuaValue.valueOf(entity.getDistance(x, y, z));
                } else if (count >= 1) {
                    LuaValue other = LuaArgHelper.getArg(args, 1);
                    if (other.istable() && other.get("getX").isfunction()) {
                        double ox = other.get("getX").call(other).todouble();
                        double oy = other.get("getY").call(other).todouble();
                        double oz = other.get("getZ").call(other).todouble();
                        return LuaValue.valueOf(entity.getDistance(ox, oy, oz));
                    }
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("isAlive", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.isEntityAlive());
            }
        });

        table.set("isDead", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.isDead);
            }
        });

        table.set("isSneaking", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.isSneaking());
            }
        });

        table.set("isSprinting", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.isSprinting());
            }
        });

        table.set("isSleeping", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (entity instanceof EntityPlayer) {
                    return LuaValue.valueOf(((EntityPlayer) entity).isPlayerSleeping());
                }
                return LuaValue.FALSE;
            }
        });

        table.set("isInvisible", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.isInvisible());
            }
        });

        table.set("isBurning", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity.isBurning());
            }
        });

        table.set("getHurtTime", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (entity instanceof EntityLivingBase) {
                    return LuaValue.valueOf(((EntityLivingBase) entity).hurtTime);
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("isPlayer", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity instanceof EntityPlayer);
            }
        });

        table.set("isMob", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity instanceof EntityMob);
            }
        });

        table.set("isAnimal", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity instanceof EntityAnimal);
            }
        });

        table.set("isItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(entity instanceof EntityItem);
            }
        });

        table.set("isFriend", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (Zomrat.friendManager != null) {
                    return LuaValue.valueOf(Zomrat.friendManager.isFriend(entity.getName()));
                }
                return LuaValue.FALSE;
            }
        });

        table.set("isTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (Zomrat.targetManager != null) {
                    return LuaValue.valueOf(Zomrat.targetManager.isFriend(entity.getName()));
                }
                return LuaValue.FALSE;
            }
        });

        table.set("getBoundingBox", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                AxisAlignedBB bb = entity.getEntityBoundingBox();
                if (bb == null) return LuaValue.NIL;
                LuaTable bbTable = new LuaTable();
                bbTable.set("minX", LuaValue.valueOf(bb.minX));
                bbTable.set("minY", LuaValue.valueOf(bb.minY));
                bbTable.set("minZ", LuaValue.valueOf(bb.minZ));
                bbTable.set("maxX", LuaValue.valueOf(bb.maxX));
                bbTable.set("maxY", LuaValue.valueOf(bb.maxY));
                bbTable.set("maxZ", LuaValue.valueOf(bb.maxZ));
                bbTable.set("width", LuaValue.valueOf(entity.width));
                bbTable.set("height", LuaValue.valueOf(entity.height));
                return bbTable;
            }
        });

        table.set("getHeldItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (entity instanceof EntityLivingBase) {
                    return ItemStackWrapper.wrap(((EntityLivingBase) entity).getHeldItem());
                }
                return LuaValue.NIL;
            }
        });

        table.set("getArmor", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (entity instanceof EntityLivingBase && LuaArgHelper.getArgCount(args) >= 1) {
                    int s = LuaArgHelper.optInt(args, 1, 0);
                    if (s >= 0 && s <= 3) {
                        return ItemStackWrapper.wrap(((EntityLivingBase) entity).getCurrentArmor(s));
                    }
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

