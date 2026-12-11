/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.pathfinder.WalkNodeProcessor;

public class EntityAIControlledByPlayer
extends EntityAIBase {
    private final EntityLiving thisEntity;
    private final float maxSpeed;
    private float currentSpeed;
    private boolean speedBoosted;
    private int speedBoostTime;
    private int maxSpeedBoostTime;

    public EntityAIControlledByPlayer(EntityLiving entityLiving, float f) {
        this.thisEntity = entityLiving;
        this.maxSpeed = f;
        this.setMutexBits(7);
    }

    @Override
    public void startExecuting() {
        this.currentSpeed = 0.0f;
    }

    @Override
    public void resetTask() {
        this.speedBoosted = false;
        this.currentSpeed = 0.0f;
    }

    @Override
    public boolean shouldExecute() {
        return this.thisEntity.isEntityAlive() && this.thisEntity.riddenByEntity != null && this.thisEntity.riddenByEntity instanceof EntityPlayer && (this.speedBoosted || this.thisEntity.canBeSteered());
    }

    @Override
    public void updateTask() {
        EntityPlayer entityPlayer = (EntityPlayer)this.thisEntity.riddenByEntity;
        EntityCreature \u26032 = (EntityCreature)this.thisEntity;
        float \u26033 = MathHelper.wrapAngleTo180_float(entityPlayer.rotationYaw - this.thisEntity.rotationYaw) * 0.5f;
        if (\u26033 > 5.0f) {
            \u26033 = 5.0f;
        }
        if (\u26033 < -5.0f) {
            \u26033 = -5.0f;
        }
        this.thisEntity.rotationYaw = MathHelper.wrapAngleTo180_float(this.thisEntity.rotationYaw + \u26033);
        if (this.currentSpeed < this.maxSpeed) {
            this.currentSpeed += (this.maxSpeed - this.currentSpeed) * 0.01f;
        }
        if (this.currentSpeed > this.maxSpeed) {
            this.currentSpeed = this.maxSpeed;
        }
        int \u26034 = MathHelper.floor_double(this.thisEntity.posX);
        int \u26035 = MathHelper.floor_double(this.thisEntity.posY);
        int \u26036 = MathHelper.floor_double(this.thisEntity.posZ);
        float \u26037 = this.currentSpeed;
        if (this.speedBoosted) {
            if (this.speedBoostTime++ > this.maxSpeedBoostTime) {
                this.speedBoosted = false;
            }
            \u26037 += \u26037 * 1.15f * MathHelper.sin((float)this.speedBoostTime / (float)this.maxSpeedBoostTime * (float)Math.PI);
        }
        float \u26038 = 0.91f;
        if (this.thisEntity.onGround) {
            \u26038 = this.thisEntity.worldObj.getBlockState((BlockPos)new BlockPos((int)MathHelper.floor_float((float)((float)\u26034)), (int)(MathHelper.floor_float((float)((float)\u26035)) - 1), (int)MathHelper.floor_float((float)((float)\u26036)))).getBlock().slipperiness * 0.91f;
        }
        float \u26039 = 0.16277136f / (\u26038 * \u26038 * \u26038);
        float \u260310 = MathHelper.sin(\u26032.rotationYaw * (float)Math.PI / 180.0f);
        float \u260311 = MathHelper.cos(\u26032.rotationYaw * (float)Math.PI / 180.0f);
        float \u260312 = \u26032.getAIMoveSpeed() * \u26039;
        float \u260313 = Math.max(\u26037, 1.0f);
        \u260313 = \u260312 / \u260313;
        float \u260314 = \u26037 * \u260313;
        float \u260315 = -(\u260314 * \u260310);
        float \u260316 = \u260314 * \u260311;
        if (MathHelper.abs(\u260315) > MathHelper.abs(\u260316)) {
            if (\u260315 < 0.0f) {
                \u260315 -= this.thisEntity.width / 2.0f;
            }
            if (\u260315 > 0.0f) {
                \u260315 += this.thisEntity.width / 2.0f;
            }
            \u260316 = 0.0f;
        } else {
            \u260315 = 0.0f;
            if (\u260316 < 0.0f) {
                \u260316 -= this.thisEntity.width / 2.0f;
            }
            if (\u260316 > 0.0f) {
                \u260316 += this.thisEntity.width / 2.0f;
            }
        }
        int \u260317 = MathHelper.floor_double(this.thisEntity.posX + (double)\u260315);
        int \u260318 = MathHelper.floor_double(this.thisEntity.posZ + (double)\u260316);
        int \u260319 = MathHelper.floor_float(this.thisEntity.width + 1.0f);
        int \u260320 = MathHelper.floor_float(this.thisEntity.height + entityPlayer.height + 1.0f);
        int \u260321 = MathHelper.floor_float(this.thisEntity.width + 1.0f);
        if (\u26034 != \u260317 || \u26036 != \u260318) {
            Object object = this.thisEntity.worldObj.getBlockState(new BlockPos(\u26034, \u26035, \u26036)).getBlock();
            boolean bl = \u2603 = !this.isStairOrSlab((Block)object) && (((Block)object).getMaterial() != Material.air || !this.isStairOrSlab(this.thisEntity.worldObj.getBlockState(new BlockPos(\u26034, \u26035 - 1, \u26036)).getBlock()));
            if (\u2603 && 0 == WalkNodeProcessor.func_176170_a(this.thisEntity.worldObj, this.thisEntity, \u260317, \u26035, \u260318, \u260319, \u260320, \u260321, false, false, true) && 1 == WalkNodeProcessor.func_176170_a(this.thisEntity.worldObj, this.thisEntity, \u26034, \u26035 + 1, \u26036, \u260319, \u260320, \u260321, false, false, true) && 1 == WalkNodeProcessor.func_176170_a(this.thisEntity.worldObj, this.thisEntity, \u260317, \u26035 + 1, \u260318, \u260319, \u260320, \u260321, false, false, true)) {
                \u26032.getJumpHelper().setJumping();
            }
        }
        if (!entityPlayer.capabilities.isCreativeMode && this.currentSpeed >= this.maxSpeed * 0.5f && this.thisEntity.getRNG().nextFloat() < 0.006f && !this.speedBoosted && (object = entityPlayer.getHeldItem()) != null && ((ItemStack)object).getItem() == Items.carrot_on_a_stick) {
            ((ItemStack)object).damageItem(1, entityPlayer);
            if (((ItemStack)object).stackSize == 0) {
                ItemStack itemStack = new ItemStack(Items.fishing_rod);
                itemStack.setTagCompound(((ItemStack)object).getTagCompound());
                entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = itemStack;
            }
        }
        this.thisEntity.moveEntityWithHeading(0.0f, \u26037);
    }

    private boolean isStairOrSlab(Block block) {
        return block instanceof BlockStairs || block instanceof BlockSlab;
    }

    public boolean isSpeedBoosted() {
        return this.speedBoosted;
    }

    public void boostSpeed() {
        this.speedBoosted = true;
        this.speedBoostTime = 0;
        this.maxSpeedBoostTime = this.thisEntity.getRNG().nextInt(841) + 140;
    }

    public boolean isControlledByPlayer() {
        return !this.isSpeedBoosted() && this.currentSpeed > this.maxSpeed * 0.3f;
    }
}

