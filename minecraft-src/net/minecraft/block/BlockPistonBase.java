/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockPistonStructureHelper;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonBase
extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing");
    public static final PropertyBool EXTENDED = PropertyBool.create("extended");
    private final boolean isSticky;

    public BlockPistonBase(boolean bl) {
        super(Material.piston);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(EXTENDED, false));
        this.isSticky = bl;
        this.setStepSound(soundTypePiston);
        this.setHardness(0.5f);
        this.setCreativeTab(CreativeTabs.tabRedstone);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos blockPos, IBlockState iBlockState, EntityLivingBase entityLivingBase, ItemStack itemStack) {
        world.setBlockState(blockPos, iBlockState.withProperty(FACING, BlockPistonBase.getFacingFromEntity(world, blockPos, entityLivingBase)), 2);
        if (!world.isRemote) {
            this.checkForMove(world, blockPos, iBlockState);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!world.isRemote) {
            this.checkForMove(world, blockPos, iBlockState);
        }
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (!world.isRemote && world.getTileEntity(blockPos) == null) {
            this.checkForMove(world, blockPos, iBlockState);
        }
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        return this.getDefaultState().withProperty(FACING, BlockPistonBase.getFacingFromEntity(world, blockPos, entityLivingBase)).withProperty(EXTENDED, false);
    }

    private void checkForMove(World world, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        boolean \u26032 = this.shouldBeExtended(world, blockPos, enumFacing);
        if (\u26032 && !iBlockState.getValue(EXTENDED).booleanValue()) {
            if (new BlockPistonStructureHelper(world, blockPos, enumFacing, true).canMove()) {
                world.addBlockEvent(blockPos, this, 0, enumFacing.getIndex());
            }
        } else if (!\u26032 && iBlockState.getValue(EXTENDED).booleanValue()) {
            world.setBlockState(blockPos, iBlockState.withProperty(EXTENDED, false), 2);
            world.addBlockEvent(blockPos, this, 1, enumFacing.getIndex());
        }
    }

    private boolean shouldBeExtended(World world, BlockPos blockPos, EnumFacing enumFacing) {
        for (EnumFacing enumFacing2 : EnumFacing.values()) {
            if (enumFacing2 == enumFacing || !world.isSidePowered(blockPos.offset(enumFacing2), enumFacing2)) continue;
            return true;
        }
        if (world.isSidePowered(blockPos, EnumFacing.DOWN)) {
            return true;
        }
        BlockPos blockPos2 = blockPos.up();
        for (EnumFacing enumFacing3 : EnumFacing.values()) {
            if (enumFacing3 == EnumFacing.DOWN || !world.isSidePowered(blockPos2.offset(enumFacing3), enumFacing3)) continue;
            return true;
        }
        return false;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean onBlockEventReceived(World world, BlockPos blockPos, IBlockState iBlockState, int n3, int n2) {
        int n3;
        EnumFacing enumFacing = iBlockState.getValue(FACING);
        if (!world.isRemote) {
            boolean bl = this.shouldBeExtended(world, blockPos, enumFacing);
            if (bl && n3 == 1) {
                world.setBlockState(blockPos, iBlockState.withProperty(EXTENDED, true), 2);
                return false;
            }
            if (!bl && n3 == 0) {
                return false;
            }
        }
        if (n3 == 0) {
            if (!this.doMove(world, blockPos, enumFacing, true)) return false;
            world.setBlockState(blockPos, iBlockState.withProperty(EXTENDED, true), 2);
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, "tile.piston.out", 0.5f, world.rand.nextFloat() * 0.25f + 0.6f);
            return true;
        } else {
            if (n3 != 1) return true;
            TileEntity tileEntity = world.getTileEntity(blockPos.offset(enumFacing));
            if (tileEntity instanceof TileEntityPiston) {
                ((TileEntityPiston)tileEntity).clearPistonTileEntity();
            }
            world.setBlockState(blockPos, Blocks.piston_extension.getDefaultState().withProperty(BlockPistonMoving.FACING, enumFacing).withProperty(BlockPistonMoving.TYPE, this.isSticky ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT), 3);
            world.setTileEntity(blockPos, BlockPistonMoving.newTileEntity(this.getStateFromMeta(n2), enumFacing, false, true));
            if (this.isSticky) {
                BlockPos blockPos2 = blockPos.add(enumFacing.getFrontOffsetX() * 2, enumFacing.getFrontOffsetY() * 2, enumFacing.getFrontOffsetZ() * 2);
                Block \u26032 = world.getBlockState(blockPos2).getBlock();
                boolean \u26033 = false;
                if (\u26032 == Blocks.piston_extension && (\u2603 = world.getTileEntity(blockPos2)) instanceof TileEntityPiston && (\u2603 = (TileEntityPiston)\u2603).getFacing() == enumFacing && \u2603.isExtending()) {
                    \u2603.clearPistonTileEntity();
                    \u26033 = true;
                }
                if (!\u26033 && \u26032.getMaterial() != Material.air && BlockPistonBase.canPush(\u26032, world, blockPos2, enumFacing.getOpposite(), false) && (\u26032.getMobilityFlag() == 0 || \u26032 == Blocks.piston || \u26032 == Blocks.sticky_piston)) {
                    this.doMove(world, blockPos, enumFacing, false);
                }
            } else {
                world.setBlockToAir(blockPos.offset(enumFacing));
            }
            world.playSoundEffect((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, "tile.piston.in", 0.5f, world.rand.nextFloat() * 0.15f + 0.6f);
        }
        return true;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        if (iBlockState.getBlock() == this && iBlockState.getValue(EXTENDED).booleanValue()) {
            float f = 0.25f;
            EnumFacing \u26032 = iBlockState.getValue(FACING);
            if (\u26032 != null) {
                switch (\u26032) {
                    case DOWN: {
                        this.setBlockBounds(0.0f, 0.25f, 0.0f, 1.0f, 1.0f, 1.0f);
                        break;
                    }
                    case UP: {
                        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.75f, 1.0f);
                        break;
                    }
                    case NORTH: {
                        this.setBlockBounds(0.0f, 0.0f, 0.25f, 1.0f, 1.0f, 1.0f);
                        break;
                    }
                    case SOUTH: {
                        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.75f);
                        break;
                    }
                    case WEST: {
                        this.setBlockBounds(0.25f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
                        break;
                    }
                    case EAST: {
                        this.setBlockBounds(0.0f, 0.0f, 0.0f, 0.75f, 1.0f, 1.0f);
                    }
                }
            }
        } else {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
        super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        return super.getCollisionBoundingBox(world, blockPos, iBlockState);
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    public static EnumFacing getFacing(int n) {
        \u2603 = n & 7;
        if (\u2603 > 5) {
            return null;
        }
        return EnumFacing.getFront(\u2603);
    }

    public static EnumFacing getFacingFromEntity(World world, BlockPos blockPos, EntityLivingBase entityLivingBase2) {
        EntityLivingBase entityLivingBase2;
        if (MathHelper.abs((float)entityLivingBase2.posX - (float)blockPos.getX()) < 2.0f && MathHelper.abs((float)entityLivingBase2.posZ - (float)blockPos.getZ()) < 2.0f) {
            double d = entityLivingBase2.posY + (double)entityLivingBase2.getEyeHeight();
            if (d - (double)blockPos.getY() > 2.0) {
                return EnumFacing.UP;
            }
            if ((double)blockPos.getY() - d > 0.0) {
                return EnumFacing.DOWN;
            }
        }
        return entityLivingBase2.getHorizontalFacing().getOpposite();
    }

    public static boolean canPush(Block block, World world, BlockPos blockPos, EnumFacing enumFacing, boolean bl) {
        if (block == Blocks.obsidian) {
            return false;
        }
        if (!world.getWorldBorder().contains(blockPos)) {
            return false;
        }
        if (blockPos.getY() < 0 || enumFacing == EnumFacing.DOWN && blockPos.getY() == 0) {
            return false;
        }
        if (blockPos.getY() > world.getHeight() - 1 || enumFacing == EnumFacing.UP && blockPos.getY() == world.getHeight() - 1) {
            return false;
        }
        if (block == Blocks.piston || block == Blocks.sticky_piston) {
            if (world.getBlockState(blockPos).getValue(EXTENDED).booleanValue()) {
                return false;
            }
        } else {
            if (block.getBlockHardness(world, blockPos) == -1.0f) {
                return false;
            }
            if (block.getMobilityFlag() == 2) {
                return false;
            }
            if (block.getMobilityFlag() == 1) {
                return bl;
            }
        }
        return !(block instanceof ITileEntityProvider);
    }

    private boolean doMove(World world, BlockPos blockPos, EnumFacing enumFacing, boolean bl2) {
        boolean bl2;
        int n;
        Object object;
        int n2;
        if (!bl2) {
            world.setBlockToAir(blockPos.offset(enumFacing));
        }
        BlockPistonStructureHelper blockPistonStructureHelper = new BlockPistonStructureHelper(world, blockPos, enumFacing, bl2);
        List<BlockPos> \u26032 = blockPistonStructureHelper.getBlocksToMove();
        List<BlockPos> \u26033 = blockPistonStructureHelper.getBlocksToDestroy();
        if (!blockPistonStructureHelper.canMove()) {
            return false;
        }
        int \u26034 = \u26032.size() + \u26033.size();
        Block[] \u26035 = new Block[\u26034];
        EnumFacing \u26036 = bl2 ? enumFacing : enumFacing.getOpposite();
        for (n2 = \u26033.size() - 1; n2 >= 0; --n2) {
            object = \u26033.get(n2);
            \u2603 = world.getBlockState((BlockPos)object).getBlock();
            ((Block)\u2603).dropBlockAsItem(world, (BlockPos)object, world.getBlockState((BlockPos)object), 0);
            world.setBlockToAir((BlockPos)object);
            \u26035[--\u26034] = \u2603;
        }
        for (n2 = \u26032.size() - 1; n2 >= 0; --n2) {
            object = \u26032.get(n2);
            \u2603 = world.getBlockState((BlockPos)object);
            \u2603 = \u2603.getBlock();
            int \u26037 = ((Block)\u2603).getMetaFromState((IBlockState)\u2603);
            world.setBlockToAir((BlockPos)object);
            object = ((BlockPos)object).offset(\u26036);
            world.setBlockState((BlockPos)object, Blocks.piston_extension.getDefaultState().withProperty(FACING, enumFacing), 4);
            world.setTileEntity((BlockPos)object, BlockPistonMoving.newTileEntity((IBlockState)\u2603, enumFacing, bl2, false));
            \u26035[--\u26034] = \u2603;
        }
        BlockPos blockPos2 = blockPos.offset(enumFacing);
        if (bl2) {
            object = this.isSticky ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT;
            \u2603 = Blocks.piston_head.getDefaultState().withProperty(BlockPistonExtension.FACING, enumFacing).withProperty(BlockPistonExtension.TYPE, object);
            \u2603 = Blocks.piston_extension.getDefaultState().withProperty(BlockPistonMoving.FACING, enumFacing).withProperty(BlockPistonMoving.TYPE, this.isSticky ? BlockPistonExtension.EnumPistonType.STICKY : BlockPistonExtension.EnumPistonType.DEFAULT);
            world.setBlockState(blockPos2, (IBlockState)\u2603, 4);
            world.setTileEntity(blockPos2, BlockPistonMoving.newTileEntity((IBlockState)\u2603, enumFacing, true, false));
        }
        for (n = \u26033.size() - 1; n >= 0; --n) {
            world.notifyNeighborsOfStateChange(\u26033.get(n), \u26035[\u26034++]);
        }
        for (n = \u26032.size() - 1; n >= 0; --n) {
            world.notifyNeighborsOfStateChange(\u26032.get(n), \u26035[\u26034++]);
        }
        if (bl2) {
            world.notifyNeighborsOfStateChange(blockPos2, Blocks.piston_head);
            world.notifyNeighborsOfStateChange(blockPos, this);
        }
        return true;
    }

    @Override
    public IBlockState getStateForEntityRender(IBlockState iBlockState) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.UP);
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(FACING, BlockPistonBase.getFacing(n)).withProperty(EXTENDED, (n & 8) > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        n |= iBlockState.getValue(FACING).getIndex();
        if (iBlockState.getValue(EXTENDED).booleanValue()) {
            n |= 8;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, EXTENDED);
    }
}

