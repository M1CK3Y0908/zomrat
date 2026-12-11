/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityAgeable
extends EntityCreature {
    protected int growingAge;
    protected int field_175502_b;
    protected int field_175503_c;
    private float ageWidth = -1.0f;
    private float ageHeight;

    public EntityAgeable(World world) {
        super(world);
    }

    public abstract EntityAgeable createChild(EntityAgeable var1);

    @Override
    public boolean interact(EntityPlayer entityPlayer) {
        ItemStack itemStack = entityPlayer.inventory.getCurrentItem();
        if (itemStack != null && itemStack.getItem() == Items.spawn_egg) {
            if (!this.worldObj.isRemote && (\u2603 = EntityList.getClassFromID(itemStack.getMetadata())) != null && this.getClass() == \u2603 && (\u2603 = this.createChild(this)) != null) {
                \u2603.setGrowingAge(-24000);
                \u2603.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0f, 0.0f);
                this.worldObj.spawnEntityInWorld(\u2603);
                if (itemStack.hasDisplayName()) {
                    \u2603.setCustomNameTag(itemStack.getDisplayName());
                }
                if (!entityPlayer.capabilities.isCreativeMode) {
                    --itemStack.stackSize;
                    if (itemStack.stackSize <= 0) {
                        entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
                    }
                }
            }
            return true;
        }
        return false;
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(12, (byte)0);
    }

    public int getGrowingAge() {
        if (this.worldObj.isRemote) {
            return this.dataWatcher.getWatchableObjectByte(12);
        }
        return this.growingAge;
    }

    public void func_175501_a(int n, boolean bl) {
        int n2 = \u2603 = this.getGrowingAge();
        if ((\u2603 += n * 20) > 0) {
            \u2603 = 0;
            if (n2 < 0) {
                this.onGrowingAdult();
            }
        }
        \u2603 = \u2603 - n2;
        this.setGrowingAge(\u2603);
        if (bl) {
            this.field_175502_b += \u2603;
            if (this.field_175503_c == 0) {
                this.field_175503_c = 40;
            }
        }
        if (this.getGrowingAge() == 0) {
            this.setGrowingAge(this.field_175502_b);
        }
    }

    public void addGrowth(int n) {
        this.func_175501_a(n, false);
    }

    public void setGrowingAge(int n) {
        this.dataWatcher.updateObject(12, (byte)MathHelper.clamp_int(n, -1, 1));
        this.growingAge = n;
        this.setScaleForAge(this.isChild());
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        super.writeEntityToNBT(nBTTagCompound);
        nBTTagCompound.setInteger("Age", this.getGrowingAge());
        nBTTagCompound.setInteger("ForcedAge", this.field_175502_b);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        super.readEntityFromNBT(nBTTagCompound);
        this.setGrowingAge(nBTTagCompound.getInteger("Age"));
        this.field_175502_b = nBTTagCompound.getInteger("ForcedAge");
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.worldObj.isRemote) {
            if (this.field_175503_c > 0) {
                if (this.field_175503_c % 4 == 0) {
                    this.worldObj.spawnParticle(EnumParticleTypes.VILLAGER_HAPPY, this.posX + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, this.posY + 0.5 + (double)(this.rand.nextFloat() * this.height), this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0f) - (double)this.width, 0.0, 0.0, 0.0, new int[0]);
                }
                --this.field_175503_c;
            }
            this.setScaleForAge(this.isChild());
        } else {
            int n = this.getGrowingAge();
            if (n < 0) {
                this.setGrowingAge(++n);
                if (n == 0) {
                    this.onGrowingAdult();
                }
            } else if (n > 0) {
                this.setGrowingAge(--n);
            }
        }
    }

    protected void onGrowingAdult() {
    }

    @Override
    public boolean isChild() {
        return this.getGrowingAge() < 0;
    }

    public void setScaleForAge(boolean bl) {
        this.setScale(bl ? 0.5f : 1.0f);
    }

    @Override
    protected final void setSize(float f, float f2) {
        boolean bl = this.ageWidth > 0.0f;
        this.ageWidth = f;
        this.ageHeight = f2;
        if (!bl) {
            this.setScale(1.0f);
        }
    }

    protected final void setScale(float f) {
        super.setSize(this.ageWidth * f, this.ageHeight * f);
    }
}

