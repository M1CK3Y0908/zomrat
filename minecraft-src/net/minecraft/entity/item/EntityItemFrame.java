/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

public class EntityItemFrame
extends EntityHanging {
    private float itemDropChance = 1.0f;

    public EntityItemFrame(World world) {
        super(world);
    }

    public EntityItemFrame(World world, BlockPos blockPos, EnumFacing enumFacing) {
        super(world, blockPos);
        this.updateFacingWithBoundingBox(enumFacing);
    }

    @Override
    protected void entityInit() {
        this.getDataWatcher().addObjectByDataType(8, 5);
        this.getDataWatcher().addObject(9, (byte)0);
    }

    @Override
    public float getCollisionBorderSize() {
        return 0.0f;
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float f) {
        if (this.isEntityInvulnerable(damageSource)) {
            return false;
        }
        if (!damageSource.isExplosion() && this.getDisplayedItem() != null) {
            if (!this.worldObj.isRemote) {
                this.dropItemOrSelf(damageSource.getEntity(), false);
                this.setDisplayedItem(null);
            }
            return true;
        }
        return super.attackEntityFrom(damageSource, f);
    }

    @Override
    public int getWidthPixels() {
        return 12;
    }

    @Override
    public int getHeightPixels() {
        return 12;
    }

    @Override
    public boolean isInRangeToRenderDist(double d) {
        \u2603 = 16.0;
        return d < (\u2603 *= 64.0 * this.renderDistanceWeight) * \u2603;
    }

    @Override
    public void onBroken(Entity entity) {
        this.dropItemOrSelf(entity, true);
    }

    public void dropItemOrSelf(Entity entity, boolean bl2) {
        boolean bl2;
        if (!this.worldObj.getGameRules().getBoolean("doEntityDrops")) {
            return;
        }
        ItemStack itemStack = this.getDisplayedItem();
        if (entity instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            if (entityPlayer.capabilities.isCreativeMode) {
                this.removeFrameFromMap(itemStack);
                return;
            }
        }
        if (bl2) {
            this.entityDropItem(new ItemStack(Items.item_frame), 0.0f);
        }
        if (itemStack != null && this.rand.nextFloat() < this.itemDropChance) {
            itemStack = itemStack.copy();
            this.removeFrameFromMap(itemStack);
            this.entityDropItem(itemStack, 0.0f);
        }
    }

    private void removeFrameFromMap(ItemStack itemStack2) {
        ItemStack itemStack2;
        if (itemStack2 == null) {
            return;
        }
        if (itemStack2.getItem() == Items.filled_map) {
            MapData mapData = ((ItemMap)itemStack2.getItem()).getMapData(itemStack2, this.worldObj);
            mapData.mapDecorations.remove("frame-" + this.getEntityId());
        }
        itemStack2.setItemFrame(null);
    }

    public ItemStack getDisplayedItem() {
        return this.getDataWatcher().getWatchableObjectItemStack(8);
    }

    public void setDisplayedItem(ItemStack itemStack) {
        this.setDisplayedItemWithUpdate(itemStack, true);
    }

    private void setDisplayedItemWithUpdate(ItemStack itemStack2, boolean bl) {
        ItemStack itemStack2;
        if (itemStack2 != null) {
            itemStack2 = itemStack2.copy();
            itemStack2.stackSize = 1;
            itemStack2.setItemFrame(this);
        }
        this.getDataWatcher().updateObject(8, itemStack2);
        this.getDataWatcher().setObjectWatched(8);
        if (bl && this.hangingPosition != null) {
            this.worldObj.updateComparatorOutputLevel(this.hangingPosition, Blocks.air);
        }
    }

    public int getRotation() {
        return this.getDataWatcher().getWatchableObjectByte(9);
    }

    public void setItemRotation(int n) {
        this.func_174865_a(n, true);
    }

    private void func_174865_a(int n, boolean bl) {
        this.getDataWatcher().updateObject(9, (byte)(n % 8));
        if (bl && this.hangingPosition != null) {
            this.worldObj.updateComparatorOutputLevel(this.hangingPosition, Blocks.air);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
        if (this.getDisplayedItem() != null) {
            nBTTagCompound.setTag("Item", this.getDisplayedItem().writeToNBT(new NBTTagCompound()));
            nBTTagCompound.setByte("ItemRotation", (byte)this.getRotation());
            nBTTagCompound.setFloat("ItemDropChance", this.itemDropChance);
        }
        super.writeEntityToNBT(nBTTagCompound);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
        \u2603 = nBTTagCompound.getCompoundTag("Item");
        if (\u2603 != null && !\u2603.hasNoTags()) {
            this.setDisplayedItemWithUpdate(ItemStack.loadItemStackFromNBT(\u2603), false);
            this.func_174865_a(nBTTagCompound.getByte("ItemRotation"), false);
            if (nBTTagCompound.hasKey("ItemDropChance", 99)) {
                this.itemDropChance = nBTTagCompound.getFloat("ItemDropChance");
            }
            if (nBTTagCompound.hasKey("Direction")) {
                this.func_174865_a(this.getRotation() * 2, false);
            }
        }
        super.readEntityFromNBT(nBTTagCompound);
    }

    @Override
    public boolean interactFirst(EntityPlayer entityPlayer) {
        if (this.getDisplayedItem() == null) {
            ItemStack itemStack = entityPlayer.getHeldItem();
            if (itemStack != null && !this.worldObj.isRemote) {
                this.setDisplayedItem(itemStack);
                if (!entityPlayer.capabilities.isCreativeMode && --itemStack.stackSize <= 0) {
                    entityPlayer.inventory.setInventorySlotContents(entityPlayer.inventory.currentItem, null);
                }
            }
        } else if (!this.worldObj.isRemote) {
            this.setItemRotation(this.getRotation() + 1);
        }
        return true;
    }

    public int func_174866_q() {
        if (this.getDisplayedItem() == null) {
            return 0;
        }
        return this.getRotation() % 8 + 1;
    }
}

