/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.util;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.CombatEntry;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;

public class CombatTracker {
    private final List<CombatEntry> combatEntries = Lists.newArrayList();
    private final EntityLivingBase fighter;
    private int field_94555_c;
    private int field_152775_d;
    private int field_152776_e;
    private boolean field_94552_d;
    private boolean field_94553_e;
    private String field_94551_f;

    public CombatTracker(EntityLivingBase entityLivingBase) {
        this.fighter = entityLivingBase;
    }

    public void func_94545_a() {
        this.func_94542_g();
        if (this.fighter.isOnLadder()) {
            Block block = this.fighter.worldObj.getBlockState(new BlockPos(this.fighter.posX, this.fighter.getEntityBoundingBox().minY, this.fighter.posZ)).getBlock();
            if (block == Blocks.ladder) {
                this.field_94551_f = "ladder";
            } else if (block == Blocks.vine) {
                this.field_94551_f = "vines";
            }
        } else if (this.fighter.isInWater()) {
            this.field_94551_f = "water";
        }
    }

    public void trackDamage(DamageSource damageSource, float f, float f2) {
        this.reset();
        this.func_94545_a();
        CombatEntry combatEntry = new CombatEntry(damageSource, this.fighter.ticksExisted, f, f2, this.field_94551_f, this.fighter.fallDistance);
        this.combatEntries.add(combatEntry);
        this.field_94555_c = this.fighter.ticksExisted;
        this.field_94553_e = true;
        if (combatEntry.isLivingDamageSrc() && !this.field_94552_d && this.fighter.isEntityAlive()) {
            this.field_94552_d = true;
            this.field_152776_e = this.field_152775_d = this.fighter.ticksExisted;
            this.fighter.sendEnterCombat();
        }
    }

    public IChatComponent getDeathMessage() {
        IChatComponent \u26034;
        if (this.combatEntries.size() == 0) {
            return new ChatComponentTranslation("death.attack.generic", this.fighter.getDisplayName());
        }
        CombatEntry combatEntry = this.func_94544_f();
        \u2603 = this.combatEntries.get(this.combatEntries.size() - 1);
        IChatComponent \u26032 = \u2603.getDamageSrcDisplayName();
        Entity \u26033 = \u2603.getDamageSrc().getEntity();
        if (combatEntry != null && \u2603.getDamageSrc() == DamageSource.fall) {
            IChatComponent iChatComponent = combatEntry.getDamageSrcDisplayName();
            if (combatEntry.getDamageSrc() == DamageSource.fall || combatEntry.getDamageSrc() == DamageSource.outOfWorld) {
                \u26034 = new ChatComponentTranslation("death.fell.accident." + this.func_94548_b(combatEntry), this.fighter.getDisplayName());
            } else if (!(iChatComponent == null || \u26032 != null && iChatComponent.equals(\u26032))) {
                Entity entity = combatEntry.getDamageSrc().getEntity();
                ItemStack itemStack = \u2603 = entity instanceof EntityLivingBase ? ((EntityLivingBase)entity).getHeldItem() : null;
                \u26034 = \u2603 != null && \u2603.hasDisplayName() ? new ChatComponentTranslation("death.fell.assist.item", this.fighter.getDisplayName(), iChatComponent, \u2603.getChatComponent()) : new ChatComponentTranslation("death.fell.assist", this.fighter.getDisplayName(), iChatComponent);
            } else if (\u26032 != null) {
                ItemStack itemStack = \u2603 = \u26033 instanceof EntityLivingBase ? ((EntityLivingBase)\u26033).getHeldItem() : null;
                \u26034 = \u2603 != null && \u2603.hasDisplayName() ? new ChatComponentTranslation("death.fell.finish.item", this.fighter.getDisplayName(), \u26032, \u2603.getChatComponent()) : new ChatComponentTranslation("death.fell.finish", this.fighter.getDisplayName(), \u26032);
            } else {
                \u26034 = new ChatComponentTranslation("death.fell.killer", this.fighter.getDisplayName());
            }
        } else {
            \u26034 = \u2603.getDamageSrc().getDeathMessage(this.fighter);
        }
        return \u26034;
    }

    public EntityLivingBase func_94550_c() {
        EntityLivingBase entityLivingBase = null;
        EntityPlayer \u26032 = null;
        float \u26033 = 0.0f;
        float \u26034 = 0.0f;
        for (CombatEntry combatEntry : this.combatEntries) {
            if (combatEntry.getDamageSrc().getEntity() instanceof EntityPlayer && (\u26032 == null || combatEntry.func_94563_c() > \u26034)) {
                \u26034 = combatEntry.func_94563_c();
                \u26032 = (EntityPlayer)combatEntry.getDamageSrc().getEntity();
            }
            if (!(combatEntry.getDamageSrc().getEntity() instanceof EntityLivingBase) || entityLivingBase != null && !(combatEntry.func_94563_c() > \u26033)) continue;
            \u26033 = combatEntry.func_94563_c();
            entityLivingBase = (EntityLivingBase)combatEntry.getDamageSrc().getEntity();
        }
        if (\u26032 != null && \u26034 >= \u26033 / 3.0f) {
            return \u26032;
        }
        return entityLivingBase;
    }

    private CombatEntry func_94544_f() {
        CombatEntry combatEntry = null;
        \u2603 = null;
        int \u26032 = 0;
        float \u26033 = 0.0f;
        for (int i = 0; i < this.combatEntries.size(); ++i) {
            CombatEntry combatEntry2 = this.combatEntries.get(i);
            CombatEntry combatEntry3 = \u2603 = i > 0 ? this.combatEntries.get(i - 1) : null;
            if ((combatEntry2.getDamageSrc() == DamageSource.fall || combatEntry2.getDamageSrc() == DamageSource.outOfWorld) && combatEntry2.getDamageAmount() > 0.0f && (combatEntry == null || combatEntry2.getDamageAmount() > \u26033)) {
                combatEntry = i > 0 ? \u2603 : combatEntry2;
                \u26033 = combatEntry2.getDamageAmount();
            }
            if (combatEntry2.func_94562_g() == null || \u2603 != null && !(combatEntry2.func_94563_c() > (float)\u26032)) continue;
            \u2603 = combatEntry2;
        }
        if (\u26033 > 5.0f && combatEntry != null) {
            return combatEntry;
        }
        if (\u26032 > 5 && \u2603 != null) {
            return \u2603;
        }
        return null;
    }

    private String func_94548_b(CombatEntry combatEntry) {
        return combatEntry.func_94562_g() == null ? "generic" : combatEntry.func_94562_g();
    }

    public int func_180134_f() {
        if (this.field_94552_d) {
            return this.fighter.ticksExisted - this.field_152775_d;
        }
        return this.field_152776_e - this.field_152775_d;
    }

    private void func_94542_g() {
        this.field_94551_f = null;
    }

    public void reset() {
        int n;
        int n2 = n = this.field_94552_d ? 300 : 100;
        if (this.field_94553_e && (!this.fighter.isEntityAlive() || this.fighter.ticksExisted - this.field_94555_c > n)) {
            boolean bl = this.field_94552_d;
            this.field_94553_e = false;
            this.field_94552_d = false;
            this.field_152776_e = this.fighter.ticksExisted;
            if (bl) {
                this.fighter.sendEndCombat();
            }
            this.combatEntries.clear();
        }
    }

    public EntityLivingBase getFighter() {
        return this.fighter;
    }
}

