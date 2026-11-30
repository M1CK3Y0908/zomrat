package zomrat.clientlua.api;

import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class CombatAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        // 1. GCD Mouse Sensitivity Step Calculation
        table.set("applyGCD", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                float targetYaw = LuaArgHelper.optFloat(a, 1, mc.thePlayer != null ? mc.thePlayer.rotationYaw : 0);
                float targetPitch = LuaArgHelper.optFloat(a, 2, mc.thePlayer != null ? mc.thePlayer.rotationPitch : 0);
                if (mc.thePlayer != null && mc.gameSettings != null) {
                    float f = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
                    float gcd = f * f * f * 1.2F;
                    float yawDelta = Math.round((targetYaw - mc.thePlayer.rotationYaw) / gcd) * gcd;
                    float pitchDelta = Math.round((targetPitch - mc.thePlayer.rotationPitch) / gcd) * gcd;
                    float fixedYaw = mc.thePlayer.rotationYaw + yawDelta;
                    float fixedPitch = MathHelper.clamp_float(mc.thePlayer.rotationPitch + pitchDelta, -90.0F, 90.0F);

                    LuaTable res = new LuaTable();
                    res.set("yaw", LuaValue.valueOf(fixedYaw));
                    res.set("pitch", LuaValue.valueOf(fixedPitch));
                    return res;
                }
                LuaTable res = new LuaTable();
                res.set("yaw", LuaValue.valueOf(targetYaw));
                res.set("pitch", LuaValue.valueOf(targetPitch));
                return res;
            }
        });

        table.set("getGCDSensitivity", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.gameSettings != null) {
                    float f = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
                    return LuaValue.valueOf(f * f * f * 1.2F);
                }
                return LuaValue.valueOf(0.005f);
            }
        });

        // 2. Best Hit Vector on AABB
        table.set("getBestHitVector", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaValue entVal = LuaArgHelper.getArg(a, 1);
                Entity entity = extractEntity(entVal);
                if (entity != null && mc.thePlayer != null) {
                    AxisAlignedBB bb = entity.getEntityBoundingBox();
                    Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
                    double x = MathHelper.clamp_double(eyes.xCoord, bb.minX, bb.maxX);
                    double y = MathHelper.clamp_double(eyes.yCoord, bb.minY, bb.maxY);
                    double z = MathHelper.clamp_double(eyes.zCoord, bb.minZ, bb.maxZ);

                    LuaTable res = new LuaTable();
                    res.set("x", LuaValue.valueOf(x));
                    res.set("y", LuaValue.valueOf(y));
                    res.set("z", LuaValue.valueOf(z));
                    return res;
                }
                return LuaValue.NIL;
            }
        });

        // 3. Multi-point Hitbox Generation
        table.set("getHitboxPoints", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaValue entVal = LuaArgHelper.getArg(a, 1);
                Entity entity = extractEntity(entVal);
                LuaTable points = new LuaTable();
                if (entity != null) {
                    AxisAlignedBB bb = entity.getEntityBoundingBox();
                    int idx = 1;
                    // Head, Chest, Feet, Corners
                    double[] ys = {bb.maxY - 0.2, (bb.minY + bb.maxY) / 2.0, bb.minY + 0.2};
                    double[] xs = {bb.minX + 0.1, (bb.minX + bb.maxX) / 2.0, bb.maxX - 0.1};
                    double[] zs = {bb.minZ + 0.1, (bb.minZ + bb.maxZ) / 2.0, bb.maxZ - 0.1};

                    for (double py : ys) {
                        for (double px : xs) {
                            for (double pz : zs) {
                                LuaTable pt = new LuaTable();
                                pt.set("x", LuaValue.valueOf(px));
                                pt.set("y", LuaValue.valueOf(py));
                                pt.set("z", LuaValue.valueOf(pz));
                                points.set(idx++, pt);
                            }
                        }
                    }
                }
                return points;
            }
        });

        // 4. Damage & Armor Reduction Calculation
        table.set("getWeaponDamage", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaValue stackVal = LuaArgHelper.getArg(a, 1);
                ItemStack stack = extractItemStack(stackVal);
                float damage = 1.0F;
                if (stack != null) {
                    if (stack.getItem() instanceof ItemSword) {
                        damage += ((ItemSword) stack.getItem()).getDamageVsEntity();
                    } else if (stack.getItem() instanceof ItemTool) {
                        damage += ((ItemTool) stack.getItem()).getToolMaterial().getDamageVsEntity();
                    }
                    damage += EnchantmentHelper.getModifierForCreature(stack, EnumCreatureAttribute.UNDEFINED);
                }
                return LuaValue.valueOf(damage);
            }
        });

        table.set("getArmorReduction", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaValue entVal = LuaArgHelper.getArg(a, 1);
                Entity entity = extractEntity(entVal);
                float rawDamage = LuaArgHelper.optFloat(a, 2, 1.0f);
                if (entity instanceof EntityLivingBase) {
                    EntityLivingBase base = (EntityLivingBase) entity;
                    int armor = base.getTotalArmorValue();
                    int prot = EnchantmentHelper.getEnchantmentModifierDamage(base.getInventory(), DamageSource.causePlayerDamage(mc.thePlayer));
                    float damage = rawDamage * (1.0F - Math.min(20.0F, (float) armor) / 25.0F);
                    damage = damage * (1.0F - Math.min(20.0F, (float) prot) / 25.0F);
                    if (base.isPotionActive(Potion.resistance)) {
                        int res = base.getActivePotionEffect(Potion.resistance).getAmplifier() + 1;
                        damage = damage * (1.0F - Math.min(25.0F, res * 5.0F) / 25.0F);
                    }
                    return LuaValue.valueOf(Math.max(0.0F, damage));
                }
                return LuaValue.valueOf(rawDamage);
            }
        });

        // 5. Position Prediction
        table.set("predictPosition", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaValue entVal = LuaArgHelper.getArg(a, 1);
                Entity entity = extractEntity(entVal);
                int ticks = LuaArgHelper.optInt(a, 2, 1);
                if (entity != null) {
                    double px = entity.posX + (entity.posX - entity.prevPosX) * ticks;
                    double py = entity.posY + (entity.posY - entity.prevPosY) * ticks;
                    double pz = entity.posZ + (entity.posZ - entity.prevPosZ) * ticks;
                    if (!entity.onGround) {
                        py -= 0.08 * ticks * ticks * 0.5; // Gravity acceleration approx
                    }
                    LuaTable res = new LuaTable();
                    res.set("x", LuaValue.valueOf(px));
                    res.set("y", LuaValue.valueOf(py));
                    res.set("z", LuaValue.valueOf(pz));
                    return res;
                }
                return LuaValue.NIL;
            }
        });

        // 6. Raycast & Reach Crosshair Check
        table.set("isLookingAt", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaValue entVal = LuaArgHelper.getArg(a, 1);
                Entity target = extractEntity(entVal);
                double reach = LuaArgHelper.optDouble(a, 2, 3.0);
                double expand = LuaArgHelper.optDouble(a, 3, 0.1);
                if (target != null && mc.thePlayer != null) {
                    Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
                    Vec3 look = mc.thePlayer.getLook(1.0F);
                    Vec3 reachVec = eyes.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
                    AxisAlignedBB bb = target.getEntityBoundingBox().expand(expand, expand, expand);
                    MovingObjectPosition mop = bb.calculateIntercept(eyes, reachVec);
                    return LuaValue.valueOf(mop != null);
                }
                return LuaValue.FALSE;
            }
        });

        table.set("canAttack", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                LuaValue entVal = LuaArgHelper.getArg(a, 1);
                Entity target = extractEntity(entVal);
                double reach = LuaArgHelper.optDouble(a, 2, 3.0);
                if (target != null && mc.thePlayer != null) {
                    if (target.isDead || (target instanceof EntityLivingBase && ((EntityLivingBase) target).getHealth() <= 0)) return LuaValue.FALSE;
                    return LuaValue.valueOf(mc.thePlayer.getDistanceToEntity(target) <= reach);
                }
                return LuaValue.FALSE;
            }
        });

        return table;
    }

    private static Entity extractEntity(LuaValue val) {
        if (val == null || val.isnil()) return null;
        if (val.istable() && val.get("getRawEntity").isfunction()) {
            Object obj = val.get("getRawEntity").call().touserdata();
            if (obj instanceof Entity) return (Entity) obj;
        }
        if (val.isuserdata()) {
            Object obj = val.touserdata();
            if (obj instanceof Entity) return (Entity) obj;
        }
        return null;
    }

    private static ItemStack extractItemStack(LuaValue val) {
        if (val == null || val.isnil()) return null;
        if (val.istable() && val.get("getRawStack").isfunction()) {
            Object obj = val.get("getRawStack").call().touserdata();
            if (obj instanceof ItemStack) return (ItemStack) obj;
        }
        if (val.isuserdata()) {
            Object obj = val.touserdata();
            if (obj instanceof ItemStack) return (ItemStack) obj;
        }
        return null;
    }
}
