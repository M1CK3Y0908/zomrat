/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.tileentity;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntityLockable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ITickable;

public class TileEntityBeacon
extends TileEntityLockable
implements ITickable,
IInventory {
    public static final Potion[][] effectsList = new Potion[][]{{Potion.moveSpeed, Potion.digSpeed}, {Potion.resistance, Potion.jump}, {Potion.damageBoost}, {Potion.regeneration}};
    private final List<BeamSegment> beamSegments = Lists.newArrayList();
    private long beamRenderCounter;
    private float field_146014_j;
    private boolean isComplete;
    private int levels = -1;
    private int primaryEffect;
    private int secondaryEffect;
    private ItemStack payment;
    private String customName;

    @Override
    public void update() {
        if (this.worldObj.getTotalWorldTime() % 80L == 0L) {
            this.updateBeacon();
        }
    }

    public void updateBeacon() {
        this.updateSegmentColors();
        this.addEffectsToPlayers();
    }

    private void addEffectsToPlayers() {
        if (this.isComplete && this.levels > 0 && !this.worldObj.isRemote && this.primaryEffect > 0) {
            double d = this.levels * 10 + 10;
            int \u26032 = 0;
            if (this.levels >= 4 && this.primaryEffect == this.secondaryEffect) {
                \u26032 = 1;
            }
            int \u26033 = this.pos.getX();
            int \u26034 = this.pos.getY();
            int \u26035 = this.pos.getZ();
            AxisAlignedBB \u26036 = new AxisAlignedBB(\u26033, \u26034, \u26035, \u26033 + 1, \u26034 + 1, \u26035 + 1).expand(d, d, d).addCoord(0.0, this.worldObj.getHeight(), 0.0);
            List<EntityPlayer> \u26037 = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, \u26036);
            for (EntityPlayer entityPlayer : \u26037) {
                entityPlayer.addPotionEffect(new PotionEffect(this.primaryEffect, 180, \u26032, true, true));
            }
            if (this.levels >= 4 && this.primaryEffect != this.secondaryEffect && this.secondaryEffect > 0) {
                for (EntityPlayer entityPlayer : \u26037) {
                    entityPlayer.addPotionEffect(new PotionEffect(this.secondaryEffect, 180, 0, true, true));
                }
            }
        }
    }

    private void updateSegmentColors() {
        int n = this.levels;
        int n2 = this.pos.getX();
        \u2603 = this.pos.getY();
        \u2603 = this.pos.getZ();
        this.levels = 0;
        this.beamSegments.clear();
        this.isComplete = true;
        BeamSegment \u26032 = new BeamSegment(EntitySheep.getDyeRgb(EnumDyeColor.WHITE));
        this.beamSegments.add(\u26032);
        boolean \u26033 = true;
        BlockPos.MutableBlockPos \u26034 = new BlockPos.MutableBlockPos();
        for (int n22 = \u2603 + 1; n22 < 256; ++n22) {
            float[] fArray;
            IBlockState iBlockState = this.worldObj.getBlockState(\u26034.set(n2, n22, \u2603));
            if (iBlockState.getBlock() == Blocks.stained_glass) {
                float[] fArray2 = EntitySheep.getDyeRgb(iBlockState.getValue(BlockStainedGlass.COLOR));
            } else if (iBlockState.getBlock() == Blocks.stained_glass_pane) {
                fArray = EntitySheep.getDyeRgb(iBlockState.getValue(BlockStainedGlassPane.COLOR));
            } else {
                if (iBlockState.getBlock().getLightOpacity() < 15 || iBlockState.getBlock() == Blocks.bedrock) {
                    \u26032.incrementHeight();
                    continue;
                }
                this.isComplete = false;
                this.beamSegments.clear();
                break;
            }
            if (!\u26033) {
                fArray = new float[]{(\u26032.getColors()[0] + fArray[0]) / 2.0f, (\u26032.getColors()[1] + fArray[1]) / 2.0f, (\u26032.getColors()[2] + fArray[2]) / 2.0f};
            }
            if (Arrays.equals(fArray, \u26032.getColors())) {
                \u26032.incrementHeight();
            } else {
                \u26032 = new BeamSegment(fArray);
                this.beamSegments.add(\u26032);
            }
            \u26033 = false;
        }
        if (this.isComplete) {
            int n3;
            int n4 = 1;
            while (n4 <= 4 && (n3 = \u2603 - n4) >= 0) {
                boolean \u26035 = true;
                block2: for (int i = n2 - n4; i <= n2 + n4 && \u26035; ++i) {
                    for (\u2603 = \u2603 - n4; \u2603 <= \u2603 + n4; ++\u2603) {
                        Block block = this.worldObj.getBlockState(new BlockPos(i, n3, \u2603)).getBlock();
                        if (block == Blocks.emerald_block || block == Blocks.gold_block || block == Blocks.diamond_block || block == Blocks.iron_block) continue;
                        \u26035 = false;
                        continue block2;
                    }
                }
                if (!\u26035) break;
                this.levels = n4++;
            }
            if (this.levels == 0) {
                this.isComplete = false;
            }
        }
        if (!this.worldObj.isRemote && this.levels == 4 && n < this.levels) {
            for (EntityPlayer entityPlayer : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(n2, \u2603, \u2603, n2, \u2603 - 4, \u2603).expand(10.0, 5.0, 10.0))) {
                entityPlayer.triggerAchievement(AchievementList.fullBeacon);
            }
        }
    }

    public List<BeamSegment> getBeamSegments() {
        return this.beamSegments;
    }

    public float shouldBeamRender() {
        if (!this.isComplete) {
            return 0.0f;
        }
        int n = (int)(this.worldObj.getTotalWorldTime() - this.beamRenderCounter);
        this.beamRenderCounter = this.worldObj.getTotalWorldTime();
        if (n > 1) {
            this.field_146014_j -= (float)n / 40.0f;
            if (this.field_146014_j < 0.0f) {
                this.field_146014_j = 0.0f;
            }
        }
        this.field_146014_j += 0.025f;
        if (this.field_146014_j > 1.0f) {
            this.field_146014_j = 1.0f;
        }
        return this.field_146014_j;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        this.writeToNBT(nBTTagCompound);
        return new S35PacketUpdateTileEntity(this.pos, 3, nBTTagCompound);
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 65536.0;
    }

    private int func_183001_h(int n) {
        if (n < 0 || n >= Potion.potionTypes.length || Potion.potionTypes[n] == null) {
            return 0;
        }
        Potion potion = Potion.potionTypes[n];
        if (potion != Potion.moveSpeed && potion != Potion.digSpeed && potion != Potion.resistance && potion != Potion.jump && potion != Potion.damageBoost && potion != Potion.regeneration) {
            return 0;
        }
        return n;
    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        super.readFromNBT(nBTTagCompound);
        this.primaryEffect = this.func_183001_h(nBTTagCompound.getInteger("Primary"));
        this.secondaryEffect = this.func_183001_h(nBTTagCompound.getInteger("Secondary"));
        this.levels = nBTTagCompound.getInteger("Levels");
    }

    @Override
    public void writeToNBT(NBTTagCompound nBTTagCompound) {
        super.writeToNBT(nBTTagCompound);
        nBTTagCompound.setInteger("Primary", this.primaryEffect);
        nBTTagCompound.setInteger("Secondary", this.secondaryEffect);
        nBTTagCompound.setInteger("Levels", this.levels);
    }

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int n) {
        if (n == 0) {
            return this.payment;
        }
        return null;
    }

    @Override
    public ItemStack decrStackSize(int n, int n22) {
        if (n == 0 && this.payment != null) {
            int n22;
            if (n22 >= this.payment.stackSize) {
                ItemStack itemStack = this.payment;
                this.payment = null;
                return itemStack;
            }
            this.payment.stackSize -= n22;
            return new ItemStack(this.payment.getItem(), n22, this.payment.getMetadata());
        }
        return null;
    }

    @Override
    public ItemStack removeStackFromSlot(int n) {
        if (n == 0 && this.payment != null) {
            ItemStack itemStack = this.payment;
            this.payment = null;
            return itemStack;
        }
        return null;
    }

    @Override
    public void setInventorySlotContents(int n, ItemStack itemStack) {
        if (n == 0) {
            this.payment = itemStack;
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.beacon";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setName(String string) {
        this.customName = string;
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer entityPlayer) {
        if (this.worldObj.getTileEntity(this.pos) != this) {
            return false;
        }
        return !(entityPlayer.getDistanceSq((double)this.pos.getX() + 0.5, (double)this.pos.getY() + 0.5, (double)this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void openInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public void closeInventory(EntityPlayer entityPlayer) {
    }

    @Override
    public boolean isItemValidForSlot(int n, ItemStack itemStack) {
        return itemStack.getItem() == Items.emerald || itemStack.getItem() == Items.diamond || itemStack.getItem() == Items.gold_ingot || itemStack.getItem() == Items.iron_ingot;
    }

    @Override
    public String getGuiID() {
        return "minecraft:beacon";
    }

    @Override
    public Container createContainer(InventoryPlayer inventoryPlayer, EntityPlayer entityPlayer) {
        return new ContainerBeacon(inventoryPlayer, this);
    }

    @Override
    public int getField(int n) {
        switch (n) {
            case 0: {
                return this.levels;
            }
            case 1: {
                return this.primaryEffect;
            }
            case 2: {
                return this.secondaryEffect;
            }
        }
        return 0;
    }

    @Override
    public void setField(int n, int n2) {
        switch (n) {
            case 0: {
                this.levels = n2;
                break;
            }
            case 1: {
                this.primaryEffect = this.func_183001_h(n2);
                break;
            }
            case 2: {
                this.secondaryEffect = this.func_183001_h(n2);
            }
        }
    }

    @Override
    public int getFieldCount() {
        return 3;
    }

    @Override
    public void clear() {
        this.payment = null;
    }

    @Override
    public boolean receiveClientEvent(int n, int n2) {
        if (n == 1) {
            this.updateBeacon();
            return true;
        }
        return super.receiveClientEvent(n, n2);
    }

    public static class BeamSegment {
        private final float[] colors;
        private int height;

        public BeamSegment(float[] fArray) {
            this.colors = fArray;
            this.height = 1;
        }

        protected void incrementHeight() {
            ++this.height;
        }

        public float[] getColors() {
            return this.colors;
        }

        public int getHeight() {
            return this.height;
        }
    }
}

