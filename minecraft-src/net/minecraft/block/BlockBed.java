/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class BlockBed
extends BlockDirectional {
    public static final PropertyEnum<EnumPartType> PART = PropertyEnum.create("part", EnumPartType.class);
    public static final PropertyBool OCCUPIED = PropertyBool.create("occupied");

    public BlockBed() {
        super(Material.cloth);
        this.setDefaultState(this.blockState.getBaseState().withProperty(PART, EnumPartType.FOOT).withProperty(OCCUPIED, false));
        this.setBedBounds();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState2, EntityPlayer entityPlayer2, EnumFacing enumFacing, float f, float f2, float f3) {
        Object object;
        IBlockState iBlockState2;
        if (world.isRemote) {
            return true;
        }
        if (iBlockState2.getValue(PART) != EnumPartType.HEAD && (iBlockState2 = world.getBlockState(blockPos = blockPos.offset(iBlockState2.getValue(FACING)))).getBlock() != this) {
            return true;
        }
        if (!world.provider.canRespawnHere() || world.getBiomeGenForCoords(blockPos) == BiomeGenBase.hell) {
            world.setBlockToAir(blockPos);
            BlockPos blockPos2 = blockPos.offset(iBlockState2.getValue(FACING).getOpposite());
            if (world.getBlockState(blockPos2).getBlock() == this) {
                world.setBlockToAir(blockPos2);
            }
            world.newExplosion(null, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, 5.0f, true, true);
            return true;
        }
        if (iBlockState2.getValue(OCCUPIED).booleanValue()) {
            object = this.getPlayerInBed(world, blockPos);
            if (object == null) {
                iBlockState2 = iBlockState2.withProperty(OCCUPIED, false);
                world.setBlockState(blockPos, iBlockState2, 4);
            } else {
                EntityPlayer entityPlayer2;
                entityPlayer2.addChatComponentMessage(new ChatComponentTranslation("tile.bed.occupied", new Object[0]));
                return true;
            }
        }
        if ((object = entityPlayer2.trySleep(blockPos)) == EntityPlayer.EnumStatus.OK) {
            iBlockState2 = iBlockState2.withProperty(OCCUPIED, true);
            world.setBlockState(blockPos, iBlockState2, 4);
            return true;
        }
        if (object == EntityPlayer.EnumStatus.NOT_POSSIBLE_NOW) {
            entityPlayer2.addChatComponentMessage(new ChatComponentTranslation("tile.bed.noSleep", new Object[0]));
        } else if (object == EntityPlayer.EnumStatus.NOT_SAFE) {
            entityPlayer2.addChatComponentMessage(new ChatComponentTranslation("tile.bed.notSafe", new Object[0]));
        }
        return true;
    }

    private EntityPlayer getPlayerInBed(World world, BlockPos blockPos) {
        for (EntityPlayer entityPlayer : world.playerEntities) {
            if (!entityPlayer.isPlayerSleeping() || !entityPlayer.playerLocation.equals(blockPos)) continue;
            return entityPlayer;
        }
        return null;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        this.setBedBounds();
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        if (iBlockState.getValue(PART) == EnumPartType.HEAD) {
            if (world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock() != this) {
                world.setBlockToAir(blockPos);
            }
        } else if (world.getBlockState(blockPos.offset(enumFacing)).getBlock() != this) {
            world.setBlockToAir(blockPos);
            if (!world.isRemote) {
                this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            }
        }
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        if (iBlockState.getValue(PART) == EnumPartType.HEAD) {
            return null;
        }
        return Items.bed;
    }

    private void setBedBounds() {
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.5625f, 1.0f);
    }

    public static BlockPos getSafeExitLocation(World world, BlockPos blockPos, int n) {
        EnumFacing enumFacing = world.getBlockState(blockPos).getValue(FACING);
        int \u26032 = blockPos.getX();
        int \u26033 = blockPos.getY();
        int \u26034 = blockPos.getZ();
        for (int i = 0; i <= 1; ++i) {
            \u2603 = \u26032 - enumFacing.getFrontOffsetX() * i - 1;
            \u2603 = \u26034 - enumFacing.getFrontOffsetZ() * i - 1;
            \u2603 = \u2603 + 2;
            \u2603 = \u2603 + 2;
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    BlockPos blockPos2 = new BlockPos(\u2603, \u26033, \u2603);
                    if (!BlockBed.hasRoomForPlayer(world, blockPos2)) continue;
                    if (n > 0) {
                        --n;
                        continue;
                    }
                    return blockPos2;
                }
            }
        }
        return null;
    }

    protected static boolean hasRoomForPlayer(World world, BlockPos blockPos) {
        return World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && !world.getBlockState(blockPos).getBlock().getMaterial().isSolid() && !world.getBlockState(blockPos.up()).getBlock().getMaterial().isSolid();
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        if (iBlockState.getValue(PART) == EnumPartType.FOOT) {
            super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, 0);
        }
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Items.bed;
    }

    @Override
    public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
        if (entityPlayer.capabilities.isCreativeMode && iBlockState.getValue(PART) == EnumPartType.HEAD && world.getBlockState(\u2603 = blockPos.offset(iBlockState.getValue(FACING).getOpposite())).getBlock() == this) {
            world.setBlockToAir(\u2603);
        }
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        EnumFacing enumFacing = EnumFacing.getHorizontal(n);
        if ((n & 8) > 0) {
            return this.getDefaultState().withProperty(PART, EnumPartType.HEAD).withProperty(FACING, enumFacing).withProperty(OCCUPIED, (n & 4) > 0);
        }
        return this.getDefaultState().withProperty(PART, EnumPartType.FOOT).withProperty(FACING, enumFacing);
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState2, IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState2;
        if (iBlockState2.getValue(PART) == EnumPartType.FOOT && (\u2603 = iBlockAccess.getBlockState(blockPos.offset(iBlockState2.getValue(FACING)))).getBlock() == this) {
            iBlockState2 = iBlockState2.withProperty(OCCUPIED, \u2603.getValue(OCCUPIED));
        }
        return iBlockState2;
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(FACING).getHorizontalIndex();
        if (iBlockState.getValue(PART) == EnumPartType.HEAD) {
            n |= 8;
            if (iBlockState.getValue(OCCUPIED).booleanValue()) {
                n |= 4;
            }
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, PART, OCCUPIED);
    }

    public static enum EnumPartType implements IStringSerializable
    {
        HEAD("head"),
        FOOT("foot");

        private final String name;

        private EnumPartType(String string2) {
            this.name = string2;
        }

        public String toString() {
            return this.name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }
}

