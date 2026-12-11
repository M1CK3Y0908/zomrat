/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockButton
extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing");
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    private final boolean wooden;

    protected BlockButton(boolean bl) {
        super(Material.circuits);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(POWERED, false));
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabRedstone);
        this.wooden = bl;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        return null;
    }

    @Override
    public int tickRate(World world) {
        return this.wooden ? 30 : 20;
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
    public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
        return BlockButton.func_181088_a(world, blockPos, enumFacing.getOpposite());
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        for (EnumFacing enumFacing : EnumFacing.values()) {
            if (!BlockButton.func_181088_a(world, blockPos, enumFacing)) continue;
            return true;
        }
        return false;
    }

    protected static boolean func_181088_a(World world, BlockPos blockPos, EnumFacing enumFacing) {
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        if (enumFacing == EnumFacing.DOWN) {
            return World.doesBlockHaveSolidTopSurface(world, blockPos2);
        }
        return world.getBlockState(blockPos2).getBlock().isNormalCube();
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        if (BlockButton.func_181088_a(world, blockPos, enumFacing.getOpposite())) {
            return this.getDefaultState().withProperty(FACING, enumFacing).withProperty(POWERED, false);
        }
        return this.getDefaultState().withProperty(FACING, EnumFacing.DOWN).withProperty(POWERED, false);
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (this.checkForDrop(world, blockPos, iBlockState) && !BlockButton.func_181088_a(world, blockPos, iBlockState.getValue(FACING).getOpposite())) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
        }
    }

    private boolean checkForDrop(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.canPlaceBlockAt(world, blockPos)) {
            return true;
        }
        this.dropBlockAsItem(world, blockPos, iBlockState, 0);
        world.setBlockToAir(blockPos);
        return false;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        this.updateBlockBounds(iBlockAccess.getBlockState(blockPos));
    }

    private void updateBlockBounds(IBlockState iBlockState) {
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        boolean \u26032 = iBlockState.getValue(POWERED);
        float \u26033 = 0.25f;
        float \u26034 = 0.375f;
        float \u26035 = (float)(\u26032 ? 1 : 2) / 16.0f;
        float \u26036 = 0.125f;
        float \u26037 = 0.1875f;
        switch (enumFacing) {
            case EAST: {
                this.setBlockBounds(0.0f, 0.375f, 0.3125f, \u26035, 0.625f, 0.6875f);
                break;
            }
            case WEST: {
                this.setBlockBounds(1.0f - \u26035, 0.375f, 0.3125f, 1.0f, 0.625f, 0.6875f);
                break;
            }
            case SOUTH: {
                this.setBlockBounds(0.3125f, 0.375f, 0.0f, 0.6875f, 0.625f, \u26035);
                break;
            }
            case NORTH: {
                this.setBlockBounds(0.3125f, 0.375f, 1.0f - \u26035, 0.6875f, 0.625f, 1.0f);
                break;
            }
            case UP: {
                this.setBlockBounds(0.3125f, 0.0f, 0.375f, 0.6875f, 0.0f + \u26035, 0.625f);
                break;
            }
            case DOWN: {
                this.setBlockBounds(0.3125f, 1.0f - \u26035, 0.375f, 0.6875f, 1.0f, 0.625f);
            }
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (iBlockState.getValue(POWERED).booleanValue()) {
            return true;
        }
        world.setBlockState(blockPos, iBlockState.withProperty(POWERED, true), 3);
        world.markBlockRangeForRenderUpdate(blockPos, blockPos);
        world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, "random.click", 0.3f, 0.6f);
        this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
        world.scheduleUpdate(blockPos, this, this.tickRate(world));
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (iBlockState.getValue(POWERED).booleanValue()) {
            this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
        }
        super.breakBlock(world, blockPos, iBlockState);
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        return iBlockState.getValue(POWERED) != false ? 15 : 0;
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (!iBlockState.getValue(POWERED).booleanValue()) {
            return 0;
        }
        if (iBlockState.getValue(FACING) == enumFacing) {
            return 15;
        }
        return 0;
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (world.isRemote) {
            return;
        }
        if (!iBlockState.getValue(POWERED).booleanValue()) {
            return;
        }
        if (this.wooden) {
            this.checkForArrows(world, blockPos, iBlockState);
        } else {
            world.setBlockState(blockPos, iBlockState.withProperty(POWERED, false));
            this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, "random.click", 0.3f, 0.5f);
            world.markBlockRangeForRenderUpdate(blockPos, blockPos);
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        float f = 0.1875f;
        \u2603 = 0.125f;
        \u2603 = 0.125f;
        this.setBlockBounds(0.5f - f, 0.5f - \u2603, 0.5f - \u2603, 0.5f + f, 0.5f + \u2603, 0.5f + \u2603);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
        if (world.isRemote) {
            return;
        }
        if (!this.wooden) {
            return;
        }
        if (iBlockState.getValue(POWERED).booleanValue()) {
            return;
        }
        this.checkForArrows(world, blockPos, iBlockState);
    }

    private void checkForArrows(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.updateBlockBounds(iBlockState);
        List<EntityArrow> list = world.getEntitiesWithinAABB(EntityArrow.class, new AxisAlignedBB((double)blockPos.getX() + this.minX, (double)blockPos.getY() + this.minY, (double)blockPos.getZ() + this.minZ, (double)blockPos.getX() + this.maxX, (double)blockPos.getY() + this.maxY, (double)blockPos.getZ() + this.maxZ));
        boolean \u26032 = !list.isEmpty();
        boolean \u26033 = iBlockState.getValue(POWERED);
        if (\u26032 && !\u26033) {
            world.setBlockState(blockPos, iBlockState.withProperty(POWERED, true));
            this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
            world.markBlockRangeForRenderUpdate(blockPos, blockPos);
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, "random.click", 0.3f, 0.6f);
        }
        if (!\u26032 && \u26033) {
            world.setBlockState(blockPos, iBlockState.withProperty(POWERED, false));
            this.notifyNeighbors(world, blockPos, iBlockState.getValue(FACING));
            world.markBlockRangeForRenderUpdate(blockPos, blockPos);
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, "random.click", 0.3f, 0.5f);
        }
        if (\u26032) {
            world.scheduleUpdate(blockPos, this, this.tickRate(world));
        }
    }

    private void notifyNeighbors(World world, BlockPos blockPos, EnumFacing enumFacing) {
        world.notifyNeighborsOfStateChange(blockPos, this);
        world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing.getOpposite()), this);
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        EnumFacing enumFacing;
        switch (n & 7) {
            case 0: {
                enumFacing = EnumFacing.DOWN;
                break;
            }
            case 1: {
                enumFacing = EnumFacing.EAST;
                break;
            }
            case 2: {
                enumFacing = EnumFacing.WEST;
                break;
            }
            case 3: {
                enumFacing = EnumFacing.SOUTH;
                break;
            }
            case 4: {
                enumFacing = EnumFacing.NORTH;
                break;
            }
            default: {
                enumFacing = EnumFacing.UP;
            }
        }
        return this.getDefaultState().withProperty(FACING, enumFacing).withProperty(POWERED, (n & 8) > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState2) {
        IBlockState iBlockState2;
        switch (iBlockState2.getValue(FACING)) {
            case DOWN: {
                int n = 0;
                break;
            }
            case EAST: {
                int n = 1;
                break;
            }
            case WEST: {
                int n = 2;
                break;
            }
            case SOUTH: {
                int n = 3;
                break;
            }
            case NORTH: {
                int n = 4;
                break;
            }
            default: {
                int n = 5;
            }
        }
        if (iBlockState2.getValue(POWERED).booleanValue()) {
            n |= 8;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, POWERED);
    }
}

