/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.management;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;

public class ItemInWorldManager {
    public World theWorld;
    public EntityPlayerMP thisPlayerMP;
    private WorldSettings.GameType gameType = WorldSettings.GameType.NOT_SET;
    private boolean isDestroyingBlock;
    private int initialDamage;
    private BlockPos field_180240_f = BlockPos.ORIGIN;
    private int curblockDamage;
    private boolean receivedFinishDiggingPacket;
    private BlockPos field_180241_i = BlockPos.ORIGIN;
    private int initialBlockDamage;
    private int durabilityRemainingOnBlock = -1;

    public ItemInWorldManager(World world) {
        this.theWorld = world;
    }

    public void setGameType(WorldSettings.GameType gameType) {
        this.gameType = gameType;
        gameType.configurePlayerCapabilities(this.thisPlayerMP.capabilities);
        this.thisPlayerMP.sendPlayerAbilities();
        this.thisPlayerMP.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.UPDATE_GAME_MODE, this.thisPlayerMP));
    }

    public WorldSettings.GameType getGameType() {
        return this.gameType;
    }

    public boolean survivalOrAdventure() {
        return this.gameType.isSurvivalOrAdventure();
    }

    public boolean isCreative() {
        return this.gameType.isCreative();
    }

    public void initializeGameType(WorldSettings.GameType gameType) {
        if (this.gameType == WorldSettings.GameType.NOT_SET) {
            this.gameType = gameType;
        }
        this.setGameType(this.gameType);
    }

    public void updateBlockRemoving() {
        ++this.curblockDamage;
        if (this.receivedFinishDiggingPacket) {
            int n = this.curblockDamage - this.initialBlockDamage;
            Block \u26032 = this.theWorld.getBlockState(this.field_180241_i).getBlock();
            if (\u26032.getMaterial() == Material.air) {
                this.receivedFinishDiggingPacket = false;
            } else {
                float f = \u26032.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.field_180241_i) * (float)(n + 1);
                int \u26033 = (int)(f * 10.0f);
                if (\u26033 != this.durabilityRemainingOnBlock) {
                    this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.field_180241_i, \u26033);
                    this.durabilityRemainingOnBlock = \u26033;
                }
                if (f >= 1.0f) {
                    this.receivedFinishDiggingPacket = false;
                    this.tryHarvestBlock(this.field_180241_i);
                }
            }
        } else if (this.isDestroyingBlock) {
            Block block = this.theWorld.getBlockState(this.field_180240_f).getBlock();
            if (block.getMaterial() == Material.air) {
                this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.field_180240_f, -1);
                this.durabilityRemainingOnBlock = -1;
                this.isDestroyingBlock = false;
            } else {
                int n = this.curblockDamage - this.initialDamage;
                float \u26034 = block.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.field_180241_i) * (float)(n + 1);
                \u2603 = (int)(\u26034 * 10.0f);
                if (\u2603 != this.durabilityRemainingOnBlock) {
                    this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.field_180240_f, \u2603);
                    this.durabilityRemainingOnBlock = \u2603;
                }
            }
        }
    }

    public void onBlockClicked(BlockPos blockPos2, EnumFacing enumFacing) {
        BlockPos blockPos2;
        if (this.isCreative()) {
            if (!this.theWorld.extinguishFire(null, blockPos2, enumFacing)) {
                this.tryHarvestBlock(blockPos2);
            }
            return;
        }
        Block block = this.theWorld.getBlockState(blockPos2).getBlock();
        if (this.gameType.isAdventure()) {
            if (this.gameType == WorldSettings.GameType.SPECTATOR) {
                return;
            }
            if (!this.thisPlayerMP.isAllowEdit()) {
                ItemStack itemStack = this.thisPlayerMP.getCurrentEquippedItem();
                if (itemStack == null) {
                    return;
                }
                if (!itemStack.canDestroy(block)) {
                    return;
                }
            }
        }
        this.theWorld.extinguishFire(null, blockPos2, enumFacing);
        this.initialDamage = this.curblockDamage;
        float \u26032 = 1.0f;
        if (block.getMaterial() != Material.air) {
            block.onBlockClicked(this.theWorld, blockPos2, this.thisPlayerMP);
            \u26032 = block.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, blockPos2);
        }
        if (block.getMaterial() != Material.air && \u26032 >= 1.0f) {
            this.tryHarvestBlock(blockPos2);
        } else {
            this.isDestroyingBlock = true;
            this.field_180240_f = blockPos2;
            int n = (int)(\u26032 * 10.0f);
            this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), blockPos2, n);
            this.durabilityRemainingOnBlock = n;
        }
    }

    public void blockRemoving(BlockPos blockPos) {
        if (blockPos.equals(this.field_180240_f)) {
            int n = this.curblockDamage - this.initialDamage;
            Block \u26032 = this.theWorld.getBlockState(blockPos).getBlock();
            if (\u26032.getMaterial() != Material.air) {
                float f = \u26032.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, blockPos) * (float)(n + 1);
                if (f >= 0.7f) {
                    this.isDestroyingBlock = false;
                    this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), blockPos, -1);
                    this.tryHarvestBlock(blockPos);
                } else if (!this.receivedFinishDiggingPacket) {
                    this.isDestroyingBlock = false;
                    this.receivedFinishDiggingPacket = true;
                    this.field_180241_i = blockPos;
                    this.initialBlockDamage = this.initialDamage;
                }
            }
        }
    }

    public void cancelDestroyingBlock() {
        this.isDestroyingBlock = false;
        this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.field_180240_f, -1);
    }

    private boolean removeBlock(BlockPos blockPos) {
        IBlockState iBlockState = this.theWorld.getBlockState(blockPos);
        iBlockState.getBlock().onBlockHarvested(this.theWorld, blockPos, iBlockState, this.thisPlayerMP);
        boolean \u26032 = this.theWorld.setBlockToAir(blockPos);
        if (\u26032) {
            iBlockState.getBlock().onBlockDestroyedByPlayer(this.theWorld, blockPos, iBlockState);
        }
        return \u26032;
    }

    public boolean tryHarvestBlock(BlockPos blockPos2) {
        BlockPos blockPos2;
        if (this.gameType.isCreative() && this.thisPlayerMP.getHeldItem() != null && this.thisPlayerMP.getHeldItem().getItem() instanceof ItemSword) {
            return false;
        }
        IBlockState iBlockState = this.theWorld.getBlockState(blockPos2);
        TileEntity \u26032 = this.theWorld.getTileEntity(blockPos2);
        if (this.gameType.isAdventure()) {
            if (this.gameType == WorldSettings.GameType.SPECTATOR) {
                return false;
            }
            if (!this.thisPlayerMP.isAllowEdit()) {
                ItemStack itemStack = this.thisPlayerMP.getCurrentEquippedItem();
                if (itemStack == null) {
                    return false;
                }
                if (!itemStack.canDestroy(iBlockState.getBlock())) {
                    return false;
                }
            }
        }
        this.theWorld.playAuxSFXAtEntity(this.thisPlayerMP, 2001, blockPos2, Block.getStateId(iBlockState));
        boolean \u26033 = this.removeBlock(blockPos2);
        if (this.isCreative()) {
            this.thisPlayerMP.playerNetServerHandler.sendPacket(new S23PacketBlockChange(this.theWorld, blockPos2));
        } else {
            ItemStack itemStack = this.thisPlayerMP.getCurrentEquippedItem();
            boolean \u26034 = this.thisPlayerMP.canHarvestBlock(iBlockState.getBlock());
            if (itemStack != null) {
                itemStack.onBlockDestroyed(this.theWorld, iBlockState.getBlock(), blockPos2, this.thisPlayerMP);
                if (itemStack.stackSize == 0) {
                    this.thisPlayerMP.destroyCurrentEquippedItem();
                }
            }
            if (\u26033 && \u26034) {
                iBlockState.getBlock().harvestBlock(this.theWorld, this.thisPlayerMP, blockPos2, iBlockState, \u26032);
            }
        }
        return \u26033;
    }

    public boolean tryUseItem(EntityPlayer entityPlayer, World world, ItemStack itemStack) {
        if (this.gameType == WorldSettings.GameType.SPECTATOR) {
            return false;
        }
        int n = itemStack.stackSize;
        \u2603 = itemStack.getMetadata();
        ItemStack \u26032 = itemStack.useItemRightClick(world, entityPlayer);
        if (\u26032 != itemStack || \u26032 != null && (\u26032.stackSize != n || \u26032.getMaxItemUseDuration() > 0 || \u26032.getMetadata() != \u2603)) {
            entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = \u26032;
            if (this.isCreative()) {
                \u26032.stackSize = n;
                if (\u26032.isItemStackDamageable()) {
                    \u26032.setItemDamage(\u2603);
                }
            }
            if (\u26032.stackSize == 0) {
                entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = null;
            }
            if (!entityPlayer.isUsingItem()) {
                ((EntityPlayerMP)entityPlayer).sendContainerToPlayer(entityPlayer.inventoryContainer);
            }
            return true;
        }
        return false;
    }

    public boolean activateBlockOrUseItem(EntityPlayer entityPlayer, World world, ItemStack itemStack, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
        if (this.gameType == WorldSettings.GameType.SPECTATOR) {
            TileEntity tileEntity = world.getTileEntity(blockPos);
            if (tileEntity instanceof ILockableContainer) {
                Block block = world.getBlockState(blockPos).getBlock();
                ILockableContainer \u26032 = (ILockableContainer)((Object)tileEntity);
                if (\u26032 instanceof TileEntityChest && block instanceof BlockChest) {
                    \u26032 = ((BlockChest)block).getLockableContainer(world, blockPos);
                }
                if (\u26032 != null) {
                    entityPlayer.displayGUIChest(\u26032);
                    return true;
                }
            } else if (tileEntity instanceof IInventory) {
                entityPlayer.displayGUIChest((IInventory)((Object)tileEntity));
                return true;
            }
            return false;
        }
        if ((!entityPlayer.isSneaking() || entityPlayer.getHeldItem() == null) && (\u2603 = world.getBlockState(blockPos)).getBlock().onBlockActivated(world, blockPos, \u2603, entityPlayer, enumFacing, f, f2, f3)) {
            return true;
        }
        if (itemStack == null) {
            return false;
        }
        if (this.isCreative()) {
            int n = itemStack.getMetadata();
            \u2603 = itemStack.stackSize;
            boolean \u26033 = itemStack.onItemUse(entityPlayer, world, blockPos, enumFacing, f, f2, f3);
            itemStack.setItemDamage(n);
            itemStack.stackSize = \u2603;
            return \u26033;
        }
        return itemStack.onItemUse(entityPlayer, world, blockPos, enumFacing, f, f2, f3);
    }

    public void setWorld(WorldServer worldServer) {
        this.theWorld = worldServer;
    }
}

