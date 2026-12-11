/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.entity.ai;

import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public class EntityAIVillagerInteract
extends EntityAIWatchClosest2 {
    private int interactionDelay;
    private EntityVillager villager;

    public EntityAIVillagerInteract(EntityVillager entityVillager) {
        super(entityVillager, EntityVillager.class, 3.0f, 0.02f);
        this.villager = entityVillager;
    }

    @Override
    public void startExecuting() {
        super.startExecuting();
        this.interactionDelay = this.villager.canAbondonItems() && this.closestEntity instanceof EntityVillager && ((EntityVillager)this.closestEntity).func_175557_cr() ? 10 : 0;
    }

    @Override
    public void updateTask() {
        super.updateTask();
        if (this.interactionDelay > 0) {
            --this.interactionDelay;
            if (this.interactionDelay == 0) {
                InventoryBasic inventoryBasic = this.villager.getVillagerInventory();
                for (int i = 0; i < inventoryBasic.getSizeInventory(); ++i) {
                    ItemStack \u26032;
                    ItemStack itemStack = inventoryBasic.getStackInSlot(i);
                    \u26032 = null;
                    if (itemStack != null) {
                        Item item = itemStack.getItem();
                        if ((item == Items.bread || item == Items.potato || item == Items.carrot) && itemStack.stackSize > 3) {
                            int n = itemStack.stackSize / 2;
                            itemStack.stackSize -= n;
                            \u26032 = new ItemStack(item, n, itemStack.getMetadata());
                        } else if (item == Items.wheat && itemStack.stackSize > 5) {
                            n = itemStack.stackSize / 2 / 3 * 3;
                            \u2603 = n / 3;
                            itemStack.stackSize -= n;
                            \u26032 = new ItemStack(Items.bread, \u2603, 0);
                        }
                        if (itemStack.stackSize <= 0) {
                            inventoryBasic.setInventorySlotContents(i, null);
                        }
                    }
                    if (\u26032 == null) continue;
                    double d = this.villager.posY - (double)0.3f + (double)this.villager.getEyeHeight();
                    EntityItem \u26033 = new EntityItem(this.villager.worldObj, this.villager.posX, d, this.villager.posZ, \u26032);
                    float \u26034 = 0.3f;
                    float \u26035 = this.villager.rotationYawHead;
                    float \u26036 = this.villager.rotationPitch;
                    \u26033.motionX = -MathHelper.sin(\u26035 / 180.0f * (float)Math.PI) * MathHelper.cos(\u26036 / 180.0f * (float)Math.PI) * \u26034;
                    \u26033.motionZ = MathHelper.cos(\u26035 / 180.0f * (float)Math.PI) * MathHelper.cos(\u26036 / 180.0f * (float)Math.PI) * \u26034;
                    \u26033.motionY = -MathHelper.sin(\u26036 / 180.0f * (float)Math.PI) * \u26034 + 0.1f;
                    \u26033.setDefaultPickupDelay();
                    this.villager.worldObj.spawnEntityInWorld(\u26033);
                    break;
                }
            }
        }
    }
}

