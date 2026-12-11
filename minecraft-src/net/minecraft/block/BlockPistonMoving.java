/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonMoving
extends BlockContainer {
    public static final PropertyDirection FACING = BlockPistonExtension.FACING;
    public static final PropertyEnum<BlockPistonExtension.EnumPistonType> TYPE = BlockPistonExtension.TYPE;

    public BlockPistonMoving() {
        super(Material.piston);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(TYPE, BlockPistonExtension.EnumPistonType.DEFAULT));
        this.setHardness(-1.0f);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int n) {
        return null;
    }

    public static TileEntity newTileEntity(IBlockState iBlockState, EnumFacing enumFacing, boolean bl, boolean bl2) {
        return new TileEntityPiston(iBlockState, enumFacing, bl, bl2);
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        TileEntity tileEntity = world.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityPiston) {
            ((TileEntityPiston)tileEntity).clearPistonTileEntity();
        } else {
            super.breakBlock(world, blockPos, iBlockState);
        }
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
        return false;
    }

    @Override
    public void onBlockDestroyedByPlayer(World world, BlockPos blockPos, IBlockState iBlockState) {
        BlockPos blockPos2 = blockPos.offset(iBlockState.getValue(FACING).getOpposite());
        IBlockState \u26032 = world.getBlockState(blockPos2);
        if (\u26032.getBlock() instanceof BlockPistonBase && \u26032.getValue(BlockPistonBase.EXTENDED).booleanValue()) {
            world.setBlockToAir(blockPos2);
        }
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (!world.isRemote && world.getTileEntity(blockPos) == null) {
            world.setBlockToAir(blockPos);
            return true;
        }
        return false;
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return null;
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        if (world.isRemote) {
            return;
        }
        TileEntityPiston tileEntityPiston = this.getTileEntity(world, blockPos);
        if (tileEntityPiston == null) {
            return;
        }
        IBlockState \u26032 = tileEntityPiston.getPistonState();
        \u26032.getBlock().dropBlockAsItem(world, blockPos, \u26032, 0);
    }

    @Override
    public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3 vec3, Vec3 vec32) {
        return null;
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!world.isRemote) {
            world.getTileEntity(blockPos);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        TileEntityPiston tileEntityPiston = this.getTileEntity(world, blockPos);
        if (tileEntityPiston == null) {
            return null;
        }
        float \u26032 = tileEntityPiston.getProgress(0.0f);
        if (tileEntityPiston.isExtending()) {
            \u26032 = 1.0f - \u26032;
        }
        return this.getBoundingBox(world, blockPos, tileEntityPiston.getPistonState(), \u26032, tileEntityPiston.getFacing());
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        TileEntityPiston tileEntityPiston = this.getTileEntity(iBlockAccess, blockPos);
        if (tileEntityPiston != null) {
            IBlockState iBlockState = tileEntityPiston.getPistonState();
            Block \u26032 = iBlockState.getBlock();
            if (\u26032 == this || \u26032.getMaterial() == Material.air) {
                return;
            }
            float \u26033 = tileEntityPiston.getProgress(0.0f);
            if (tileEntityPiston.isExtending()) {
                \u26033 = 1.0f - \u26033;
            }
            \u26032.setBlockBoundsBasedOnState(iBlockAccess, blockPos);
            if (\u26032 == Blocks.piston || \u26032 == Blocks.sticky_piston) {
                \u26033 = 0.0f;
            }
            EnumFacing \u26034 = tileEntityPiston.getFacing();
            this.minX = \u26032.getBlockBoundsMinX() - (double)((float)\u26034.getFrontOffsetX() * \u26033);
            this.minY = \u26032.getBlockBoundsMinY() - (double)((float)\u26034.getFrontOffsetY() * \u26033);
            this.minZ = \u26032.getBlockBoundsMinZ() - (double)((float)\u26034.getFrontOffsetZ() * \u26033);
            this.maxX = \u26032.getBlockBoundsMaxX() - (double)((float)\u26034.getFrontOffsetX() * \u26033);
            this.maxY = \u26032.getBlockBoundsMaxY() - (double)((float)\u26034.getFrontOffsetY() * \u26033);
            this.maxZ = \u26032.getBlockBoundsMaxZ() - (double)((float)\u26034.getFrontOffsetZ() * \u26033);
        }
    }

    public AxisAlignedBB getBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState, float f, EnumFacing enumFacing) {
        if (iBlockState.getBlock() == this || iBlockState.getBlock().getMaterial() == Material.air) {
            return null;
        }
        AxisAlignedBB axisAlignedBB = iBlockState.getBlock().getCollisionBoundingBox(world, blockPos, iBlockState);
        if (axisAlignedBB == null) {
            return null;
        }
        double \u26032 = axisAlignedBB.minX;
        double \u26033 = axisAlignedBB.minY;
        double \u26034 = axisAlignedBB.minZ;
        double \u26035 = axisAlignedBB.maxX;
        double \u26036 = axisAlignedBB.maxY;
        double \u26037 = axisAlignedBB.maxZ;
        if (enumFacing.getFrontOffsetX() < 0) {
            \u26032 -= (double)((float)enumFacing.getFrontOffsetX() * f);
        } else {
            \u26035 -= (double)((float)enumFacing.getFrontOffsetX() * f);
        }
        if (enumFacing.getFrontOffsetY() < 0) {
            \u26033 -= (double)((float)enumFacing.getFrontOffsetY() * f);
        } else {
            \u26036 -= (double)((float)enumFacing.getFrontOffsetY() * f);
        }
        if (enumFacing.getFrontOffsetZ() < 0) {
            \u26034 -= (double)((float)enumFacing.getFrontOffsetZ() * f);
        } else {
            \u26037 -= (double)((float)enumFacing.getFrontOffsetZ() * f);
        }
        return new AxisAlignedBB(\u26032, \u26033, \u26034, \u26035, \u26036, \u26037);
    }

    private TileEntityPiston getTileEntity(IBlockAccess iBlockAccess, BlockPos blockPos) {
        TileEntity tileEntity = iBlockAccess.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityPiston) {
            return (TileEntityPiston)tileEntity;
        }
        return null;
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return null;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(FACING, BlockPistonExtension.getFacing(n)).withProperty(TYPE, (n & 8) > 0 ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(FACING).getIndex();
        if (iBlockState.getValue(TYPE) == BlockPistonExtension.EnumPistonType.STICKY) {
            n |= 8;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, TYPE);
    }
}

