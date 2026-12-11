/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockVine
extends Block {
    public static final PropertyBool UP = PropertyBool.create("up");
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");
    public static final PropertyBool[] ALL_FACES = new PropertyBool[]{UP, NORTH, SOUTH, WEST, EAST};

    public BlockVine() {
        super(Material.vine);
        this.setDefaultState(this.blockState.getBaseState().withProperty(UP, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false));
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
        return iBlockState.withProperty(UP, iBlockAccess.getBlockState(blockPos.up()).getBlock().isBlockNormalCube());
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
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
    public boolean isReplaceable(World world, BlockPos blockPos) {
        return true;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        float f = 0.0625f;
        \u2603 = 1.0f;
        \u2603 = 1.0f;
        \u2603 = 1.0f;
        \u2603 = 0.0f;
        \u2603 = 0.0f;
        \u2603 = 0.0f;
        boolean \u26032 = false;
        if (iBlockAccess.getBlockState(blockPos).getValue(WEST).booleanValue()) {
            \u2603 = Math.max(\u2603, 0.0625f);
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u26032 = true;
        }
        if (iBlockAccess.getBlockState(blockPos).getValue(EAST).booleanValue()) {
            \u2603 = Math.min(\u2603, 0.9375f);
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u26032 = true;
        }
        if (iBlockAccess.getBlockState(blockPos).getValue(NORTH).booleanValue()) {
            \u2603 = Math.max(\u2603, 0.0625f);
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u26032 = true;
        }
        if (iBlockAccess.getBlockState(blockPos).getValue(SOUTH).booleanValue()) {
            \u2603 = Math.min(\u2603, 0.9375f);
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u26032 = true;
        }
        if (!\u26032 && this.canPlaceOn(iBlockAccess.getBlockState(blockPos.up()).getBlock())) {
            \u2603 = Math.min(\u2603, 0.9375f);
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
            \u2603 = 0.0f;
            \u2603 = 1.0f;
        }
        this.setBlockBounds(\u2603, \u2603, \u2603, \u2603, \u2603, \u2603);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        return null;
    }

    @Override
    public boolean canPlaceBlockOnSide(World world, BlockPos blockPos, EnumFacing enumFacing) {
        switch (enumFacing) {
            default: {
                return false;
            }
            case UP: {
                return this.canPlaceOn(world.getBlockState(blockPos.up()).getBlock());
            }
            case NORTH: 
            case SOUTH: 
            case EAST: 
            case WEST: 
        }
        return this.canPlaceOn(world.getBlockState(blockPos.offset(enumFacing.getOpposite())).getBlock());
    }

    private boolean canPlaceOn(Block block) {
        return block.isFullCube() && block.blockMaterial.blocksMovement();
    }

    private boolean recheckGrownSides(World world, BlockPos blockPos, IBlockState \u260322) {
        IBlockState \u260322;
        \u2603 = \u260322;
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            PropertyBool propertyBool = BlockVine.getPropertyFor(enumFacing);
            if (!\u260322.getValue(propertyBool).booleanValue() || this.canPlaceOn(world.getBlockState(blockPos.offset(enumFacing)).getBlock()) || (\u2603 = world.getBlockState(blockPos.up())).getBlock() == this && \u2603.getValue(propertyBool).booleanValue()) continue;
            \u260322 = \u260322.withProperty(propertyBool, false);
        }
        if (BlockVine.getNumGrownFaces(\u260322) == 0) {
            return false;
        }
        if (\u2603 != \u260322) {
            world.setBlockState(blockPos, \u260322, 2);
        }
        return true;
    }

    @Override
    public int getBlockColor() {
        return ColorizerFoliage.getFoliageColorBasic();
    }

    @Override
    public int getRenderColor(IBlockState iBlockState) {
        return ColorizerFoliage.getFoliageColorBasic();
    }

    @Override
    public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
        return iBlockAccess.getBiomeGenForCoords(blockPos).getFoliageColorAtPos(blockPos);
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!world.isRemote && !this.recheckGrownSides(world, blockPos, iBlockState)) {
            this.dropBlockAsItem(world, blockPos, iBlockState, 0);
            world.setBlockToAir(blockPos);
        }
    }

    @Override
    public void updateTick(World world2, BlockPos blockPos, IBlockState iBlockState2, Random random) {
        IBlockState iBlockState2;
        if (world2.isRemote) {
            return;
        }
        if (world2.rand.nextInt(4) != 0) {
            return;
        }
        int n = 4;
        \u2603 = 5;
        boolean \u26032 = false;
        block0: for (\u2603 = -n; \u2603 <= n; ++\u2603) {
            for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                    if (world2.getBlockState(blockPos.add(\u2603, \u2603, \u2603)).getBlock() != this || --\u2603 > 0) continue;
                    \u26032 = true;
                    break block0;
                }
            }
        }
        EnumFacing \u26033 = EnumFacing.random(random);
        BlockPos \u26034 = blockPos.up();
        if (\u26033 == EnumFacing.UP && blockPos.getY() < 255 && world2.isAirBlock(\u26034)) {
            if (\u26032) {
                return;
            }
            IBlockState iBlockState3 = iBlockState2;
            for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                if (!random.nextBoolean() && this.canPlaceOn(world2.getBlockState(\u26034.offset(enumFacing)).getBlock())) continue;
                iBlockState3 = iBlockState3.withProperty(BlockVine.getPropertyFor(enumFacing), false);
            }
            if (iBlockState3.getValue(NORTH).booleanValue() || iBlockState3.getValue(EAST).booleanValue() || iBlockState3.getValue(SOUTH).booleanValue() || iBlockState3.getValue(WEST).booleanValue()) {
                world2.setBlockState(\u26034, iBlockState3, 2);
            }
            return;
        }
        if (\u26033.getAxis().isHorizontal() && !iBlockState2.getValue(BlockVine.getPropertyFor(\u26033)).booleanValue()) {
            if (\u26032) {
                return;
            }
            BlockPos blockPos2 = blockPos.offset(\u26033);
            Block \u26035 = world2.getBlockState(blockPos2).getBlock();
            if (\u26035.blockMaterial == Material.air) {
                EnumFacing enumFacing = \u26033.rotateY();
                \u2603 = \u26033.rotateYCCW();
                boolean \u26036 = iBlockState2.getValue(BlockVine.getPropertyFor(enumFacing));
                boolean \u26037 = iBlockState2.getValue(BlockVine.getPropertyFor(\u2603));
                BlockPos \u26038 = blockPos2.offset(enumFacing);
                BlockPos \u26039 = blockPos2.offset(\u2603);
                if (\u26036 && this.canPlaceOn(world2.getBlockState(\u26038).getBlock())) {
                    world2.setBlockState(blockPos2, this.getDefaultState().withProperty(BlockVine.getPropertyFor(enumFacing), true), 2);
                } else if (\u26037 && this.canPlaceOn(world2.getBlockState(\u26039).getBlock())) {
                    world2.setBlockState(blockPos2, this.getDefaultState().withProperty(BlockVine.getPropertyFor(\u2603), true), 2);
                } else if (\u26036 && world2.isAirBlock(\u26038) && this.canPlaceOn(world2.getBlockState(blockPos.offset(enumFacing)).getBlock())) {
                    world2.setBlockState(\u26038, this.getDefaultState().withProperty(BlockVine.getPropertyFor(\u26033.getOpposite()), true), 2);
                } else if (\u26037 && world2.isAirBlock(\u26039) && this.canPlaceOn(world2.getBlockState(blockPos.offset(\u2603)).getBlock())) {
                    world2.setBlockState(\u26039, this.getDefaultState().withProperty(BlockVine.getPropertyFor(\u26033.getOpposite()), true), 2);
                } else if (this.canPlaceOn(world2.getBlockState(blockPos2.up()).getBlock())) {
                    world2.setBlockState(blockPos2, this.getDefaultState(), 2);
                }
            } else if (\u26035.blockMaterial.isOpaque() && \u26035.isFullCube()) {
                world2.setBlockState(blockPos, iBlockState2.withProperty(BlockVine.getPropertyFor(\u26033), true), 2);
            }
            return;
        }
        if (blockPos.getY() > 1) {
            BlockPos blockPos3 = blockPos.down();
            IBlockState \u260310 = world2.getBlockState(blockPos3);
            Block \u260311 = \u260310.getBlock();
            if (\u260311.blockMaterial == Material.air) {
                IBlockState iBlockState4 = iBlockState2;
                for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                    if (!random.nextBoolean()) continue;
                    iBlockState4 = iBlockState4.withProperty(BlockVine.getPropertyFor(enumFacing), false);
                }
                if (iBlockState4.getValue(NORTH).booleanValue() || iBlockState4.getValue(EAST).booleanValue() || iBlockState4.getValue(SOUTH).booleanValue() || iBlockState4.getValue(WEST).booleanValue()) {
                    world2.setBlockState(blockPos3, iBlockState4, 2);
                }
            } else if (\u260311 == this) {
                IBlockState \u260312 = \u260310;
                for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                    PropertyBool propertyBool = BlockVine.getPropertyFor(enumFacing);
                    if (!random.nextBoolean() || !iBlockState2.getValue(propertyBool).booleanValue()) continue;
                    \u260312 = \u260312.withProperty(propertyBool, true);
                }
                if (\u260312.getValue(NORTH).booleanValue() || \u260312.getValue(EAST).booleanValue() || \u260312.getValue(SOUTH).booleanValue() || \u260312.getValue(WEST).booleanValue()) {
                    World world2;
                    world2.setBlockState(blockPos3, \u260312, 2);
                }
            }
        }
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        IBlockState iBlockState = this.getDefaultState().withProperty(UP, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false);
        if (enumFacing.getAxis().isHorizontal()) {
            return iBlockState.withProperty(BlockVine.getPropertyFor(enumFacing.getOpposite()), true);
        }
        return iBlockState;
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return null;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer entityPlayer, BlockPos blockPos, IBlockState iBlockState, TileEntity tileEntity) {
        if (!world.isRemote && entityPlayer.getCurrentEquippedItem() != null && entityPlayer.getCurrentEquippedItem().getItem() == Items.shears) {
            entityPlayer.triggerAchievement(StatList.mineBlockStatArray[Block.getIdFromBlock(this)]);
            BlockVine.spawnAsEntity(world, blockPos, new ItemStack(Blocks.vine, 1, 0));
        } else {
            super.harvestBlock(world, entityPlayer, blockPos, iBlockState, tileEntity);
        }
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(SOUTH, (n & 1) > 0).withProperty(WEST, (n & 2) > 0).withProperty(NORTH, (n & 4) > 0).withProperty(EAST, (n & 8) > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        if (iBlockState.getValue(SOUTH).booleanValue()) {
            n |= 1;
        }
        if (iBlockState.getValue(WEST).booleanValue()) {
            n |= 2;
        }
        if (iBlockState.getValue(NORTH).booleanValue()) {
            n |= 4;
        }
        if (iBlockState.getValue(EAST).booleanValue()) {
            n |= 8;
        }
        return n;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, UP, NORTH, EAST, SOUTH, WEST);
    }

    public static PropertyBool getPropertyFor(EnumFacing enumFacing) {
        switch (enumFacing) {
            case UP: {
                return UP;
            }
            case NORTH: {
                return NORTH;
            }
            case SOUTH: {
                return SOUTH;
            }
            case WEST: {
                return WEST;
            }
            case EAST: {
                return EAST;
            }
        }
        throw new IllegalArgumentException(enumFacing + " is an invalid choice");
    }

    public static int getNumGrownFaces(IBlockState iBlockState) {
        int n = 0;
        for (PropertyBool propertyBool : ALL_FACES) {
            if (!iBlockState.getValue(propertyBool).booleanValue()) continue;
            ++n;
        }
        return n;
    }
}

