/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityAnimal
extends EntityAgeable
implements IAnimals {
    protected Block spawnableBlock = Blocks.grass;
    private int inLove;
    private EntityPlayer playerInLove;

    public EntityAnimal(World world) {
        super(world);
    }

    @Override
    protected void updateAITasks() {
        if (this.getGrowingAge() != 0) {
            this.inLove = 0;
        }
        super.updateAITasks();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.getGrowingAge() != 0) {
            this.inLove = 0;
        }
        if (this.inLove > 0) {
            --this.inLove;
            if (this.inLove % 10 == 0) {
                double d = this.rand.nextGaussian() * 0.02;
                \u2603 = this.rand.nextGaussian() * 0.02;
                \u2603 = this.rand.nextGaussian() * 0.02;
                this.worldObj.spawnParticle(EnumParticleTypes.HEART, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, this.posY + 0.5 + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, d, \u2603, \u2603, new int[0]);
            }
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        this.inLove = 0;
        return super.attackEntityFrom(damageSource, f);
    }

    @Override
    public float getBlockPathWeight(BlockPos blockPos) {
        if (this.worldObj.getBlockState(blockPos.down()).getBlock() == Blocks.grass) {
            return 10.0f;
        }
        return this.worldObj.getLightBrightness(blockPos) - 0.5f;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setInteger("InLove", this.inLove);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        this.inLove = nBTTagCompound.getInteger("InLove");
    }

    @Override
    public boolean getCanSpawnHere() {
        int n = MathHelper.floor_double(this.posX);
        BlockPos \u26032 = new BlockPos(n, \u2603 = MathHelper.floor_double(this.getEntityBoundingBox().minY), \u2603 = MathHelper.floor_double(this.posZ));
        return this.worldObj.getBlockState(\u26032.down()).getBlock() == this.spawnableBlock && this.worldObj.getLight(\u26032) > 8 && super.getCanSpawnHere();
    }

    @Override
    public int getTalkInterval() {
        return 120;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    protected int getExperiencePoints(EntityPlayer entityPlayer) {
        return 1 + this.worldObj.rand.nextInt(3);
    }

    public boolean isBreedingItem(ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }
        return itemStack.getItem() == Items.wheat;
    }

    @Override
    public boolean interact(EntityPlayer entityPlayer) {
        ItemStack itemStack = entityPlayer.inventory.getCurrentItem();
        if (itemStack != null) {
            if (this.isBreedingItem(itemStack) && this.getGrowingAge() == 0 && this.inLove <= 0) {
                this.consumeItemFromStack(entityPlayer, itemStack);
                this.setInLove(entityPlayer);
                return true;
            }
            if (this.isChild() && this.isBreedingItem(itemStack)) {
                this.consumeItemFromStack(entityPlayer, itemStack);
                this.func_175501_a((int)((float)(-this.getGrowingAge() / 20) * 0.1f), true);
                return true;
            }
        }
        return super.interact(entityPlayer);
    }

    protected void consumeItemFromStack(EntityPlayer entityPlayer, ItemStack itemStack) {
        if (!entityPlayer.capabilities.isCreativeMode) {
            --itemStack.stackSize;
            if (itemStack.stackSize <= 0) {
                entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
            }
        }
    }

    public void setInLove(EntityPlayer entityPlayer) {
        this.inLove = 600;
        this.playerInLove = entityPlayer;
        this.worldObj.setEntityState(this, (byte)18);
    }

    public EntityPlayer getPlayerInLove() {
        return this.playerInLove;
    }

    public boolean isInLove() {
        return this.inLove > 0;
    }

    public void resetInLove() {
        this.inLove = 0;
    }

    public boolean canMateWith(EntityAnimal entityAnimal) {
        if (entityAnimal == this) {
            return false;
        }
        if (entityAnimal.getClass() != this.getClass()) {
            return false;
        }
        return this.isInLove() && entityAnimal.isInLove();
    }

    @Override
    public void handleStatusUpdate(byte by2) {
        if (by2 == 18) {
            for (int i = 0; i < 7; ++i) {
                double d = this.rand.nextGaussian() * 0.02;
                \u2603 = this.rand.nextGaussian() * 0.02;
                \u2603 = this.rand.nextGaussian() * 0.02;
                this.worldObj.spawnParticle(EnumParticleTypes.HEART, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, this.posY + 0.5 + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, d, \u2603, \u2603, new int[0]);
            }
        } else {
            byte by2;
            super.handleStatusUpdate(by2);
        }
    }
}

