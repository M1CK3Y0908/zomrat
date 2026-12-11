/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDoor
extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public static final PropertyBool OPEN = PropertyBool.create("open");
    public static final PropertyEnum<EnumHingePosition> HINGE = PropertyEnum.create("hinge", EnumHingePosition.class);
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    public static final PropertyEnum<EnumDoorHalf> HALF = PropertyEnum.create("half", EnumDoorHalf.class);

    protected BlockDoor(Material material) {
        super(material);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(OPEN, false).withProperty(HINGE, EnumHingePosition.LEFT).withProperty(POWERED, false).withProperty(HALF, EnumDoorHalf.LOWER));
    }

    @Override
    public String getLocalizedName() {
        return StatCollector.translateToLocal((this.getUnlocalizedName() + ".name").replaceAll("tile", "item"));
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BlockDoor.isOpen(BlockDoor.combineMetadata(iBlockAccess, blockPos));
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        return super.getSelectedBoundingBox(world, blockPos);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        return super.getCollisionBoundingBox(world, blockPos, iBlockState);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        this.setBoundBasedOnMeta(BlockDoor.combineMetadata(iBlockAccess, blockPos));
    }

    private void setBoundBasedOnMeta(int n) {
        float f = 0.1875f;
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 2.0f, 1.0f);
        EnumFacing \u26032 = BlockDoor.getFacing(n);
        boolean \u26033 = BlockDoor.isOpen(n);
        boolean \u26034 = BlockDoor.isHingeLeft(n);
        if (\u26033) {
            if (\u26032 == EnumFacing.EAST) {
                if (!\u26034) {
                    this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, f);
                } else {
                    this.setBlockBounds(0.0f, 0.0f, 1.0f - f, 1.0f, 1.0f, 1.0f);
                }
            } else if (\u26032 == EnumFacing.SOUTH) {
                if (!\u26034) {
                    this.setBlockBounds(1.0f - f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
                } else {
                    this.setBlockBounds(0.0f, 0.0f, 0.0f, f, 1.0f, 1.0f);
                }
            } else if (\u26032 == EnumFacing.WEST) {
                if (!\u26034) {
                    this.setBlockBounds(0.0f, 0.0f, 1.0f - f, 1.0f, 1.0f, 1.0f);
                } else {
                    this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, f);
                }
            } else if (\u26032 == EnumFacing.NORTH) {
                if (!\u26034) {
                    this.setBlockBounds(0.0f, 0.0f, 0.0f, f, 1.0f, 1.0f);
                } else {
                    this.setBlockBounds(1.0f - f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
                }
            }
        } else if (\u26032 == EnumFacing.EAST) {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, f, 1.0f, 1.0f);
        } else if (\u26032 == EnumFacing.SOUTH) {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, f);
        } else if (\u26032 == EnumFacing.WEST) {
            this.setBlockBounds(1.0f - f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
        } else if (\u26032 == EnumFacing.NORTH) {
            this.setBlockBounds(0.0f, 0.0f, 1.0f - f, 1.0f, 1.0f, 1.0f);
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState \u260322, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        if (this.blockMaterial == Material.iron) {
            return true;
        }
        BlockPos blockPos2 = \u260322.getValue(HALF) == EnumDoorHalf.LOWER ? blockPos : blockPos.down();
        IBlockState iBlockState = \u2603 = blockPos.equals(blockPos2) ? \u260322 : world.getBlockState(blockPos2);
        if (\u2603.getBlock() != this) {
            return false;
        }
        IBlockState \u260322 = \u2603.cycleProperty(OPEN);
        world.setBlockState(blockPos2, \u260322, 2);
        world.markBlockRangeForRenderUpdate(blockPos2, blockPos);
        world.playAuxSFXAtEntity(entityPlayer, \u260322.getValue(OPEN) != false ? 1003 : 1006, blockPos, 0);
        return true;
    }

    public void toggleDoor(World world, BlockPos blockPos, boolean bl) {
        IBlockState iBlockState = world.getBlockState(blockPos);
        if (iBlockState.getBlock() != this) {
            return;
        }
        BlockPos \u26032 = iBlockState.getValue(HALF) == EnumDoorHalf.LOWER ? blockPos : blockPos.down();
        IBlockState iBlockState2 = \u2603 = blockPos == \u26032 ? iBlockState : world.getBlockState(\u26032);
        if (\u2603.getBlock() == this && \u2603.getValue(OPEN) != bl) {
            world.setBlockState(\u26032, \u2603.withProperty(OPEN, bl), 2);
            world.markBlockRangeForRenderUpdate(\u26032, blockPos);
            world.playAuxSFXAtEntity(null, bl ? 1003 : 1006, blockPos, 0);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (iBlockState.getValue(HALF) == EnumDoorHalf.UPPER) {
            BlockPos blockPos2 = blockPos.down();
            IBlockState \u26032 = world.getBlockState(blockPos2);
            if (\u26032.getBlock() != this) {
                world.setBlockToAir(blockPos);
            } else if (block != this) {
                this.onNeighborBlockChange(world, blockPos2, \u26032, block);
            }
        } else {
            boolean \u26033 = false;
            \u2603 = blockPos.up();
            IBlockState \u26034 = world.getBlockState(\u2603);
            if (\u26034.getBlock() != this) {
                world.setBlockToAir(blockPos);
                \u26033 = true;
            }
            if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down())) {
                world.setBlockToAir(blockPos);
                \u26033 = true;
                if (\u26034.getBlock() == this) {
                    world.setBlockToAir(\u2603);
                }
            }
            if (\u26033) {
                if (!world.isRemote) {
                    this.dropBlockAsItem(world, blockPos, iBlockState, 0);
                }
            } else {
                boolean bl = \u2603 = world.isBlockPowered(blockPos) || world.isBlockPowered(\u2603);
                if ((\u2603 || block.canProvidePower()) && block != this && \u2603 != \u26034.getValue(POWERED)) {
                    world.setBlockState(\u2603, \u26034.withProperty(POWERED, \u2603), 2);
                    if (\u2603 != iBlockState.getValue(OPEN)) {
                        world.setBlockState(blockPos, iBlockState.withProperty(OPEN, \u2603), 2);
                        world.markBlockRangeForRenderUpdate(blockPos, blockPos);
                        world.playAuxSFXAtEntity(null, \u2603 ? 1003 : 1006, blockPos, 0);
                    }
                }
            }
        }
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        if (iBlockState.getValue(HALF) == EnumDoorHalf.UPPER) {
            return null;
        }
        return this.getItem();
    }

    @Override
    public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3 vec3, Vec3 vec32) {
        this.setBlockBoundsBasedOnState(world, blockPos);
        return super.collisionRayTrace(world, blockPos, vec3, vec32);
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        if (blockPos.getY() >= 255) {
            return false;
        }
        return World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && super.canPlaceBlockAt(world, blockPos) && super.canPlaceBlockAt(world, blockPos.up());
    }

    @Override
    public int getMobilityFlag() {
        return 1;
    }

    public static int combineMetadata(IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        int \u26032 = iBlockState.getBlock().getMetaFromState(iBlockState);
        boolean \u26033 = BlockDoor.isTop(\u26032);
        \u2603 = iBlockAccess.getBlockState(blockPos.down());
        int \u26034 = \u2603.getBlock().getMetaFromState(\u2603);
        int \u26035 = \u26033 ? \u26034 : \u26032;
        \u2603 = iBlockAccess.getBlockState(blockPos.up());
        int \u26036 = \u2603.getBlock().getMetaFromState(\u2603);
        int \u26037 = \u26033 ? \u26032 : \u26036;
        boolean \u26038 = (\u26037 & 1) != 0;
        boolean \u26039 = (\u26037 & 2) != 0;
        return BlockDoor.removeHalfBit(\u26035) | (\u26033 ? 8 : 0) | (\u26038 ? 16 : 0) | (\u26039 ? 32 : 0);
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return this.getItem();
    }

    private Item getItem() {
        if (this == Blocks.iron_door) {
            return Items.iron_door;
        }
        if (this == Blocks.spruce_door) {
            return Items.spruce_door;
        }
        if (this == Blocks.birch_door) {
            return Items.birch_door;
        }
        if (this == Blocks.jungle_door) {
            return Items.jungle_door;
        }
        if (this == Blocks.acacia_door) {
            return Items.acacia_door;
        }
        if (this == Blocks.dark_oak_door) {
            return Items.dark_oak_door;
        }
        return Items.oak_door;
    }

    @Override
    public void onBlockHarvested(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer) {
        BlockPos blockPos2 = blockPos.down();
        if (entityPlayer.capabilities.isCreativeMode && iBlockState.getValue(HALF) == EnumDoorHalf.UPPER && world.getBlockState(blockPos2).getBlock() == this) {
            world.setBlockToAir(blockPos2);
        }
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState2, IBlockAccess iBlockAccess2, BlockPos blockPos) {
        IBlockState iBlockState2;
        if (iBlockState2.getValue(HALF) == EnumDoorHalf.LOWER) {
            IBlockState iBlockState3 = iBlockAccess2.getBlockState(blockPos.up());
            if (iBlockState3.getBlock() == this) {
                iBlockState2 = iBlockState2.withProperty(HINGE, iBlockState3.getValue(HINGE)).withProperty(POWERED, iBlockState3.getValue(POWERED));
            }
        } else {
            IBlockAccess iBlockAccess2;
            IBlockState \u26032 = iBlockAccess2.getBlockState(blockPos.down());
            if (\u26032.getBlock() == this) {
                iBlockState2 = iBlockState2.withProperty(FACING, \u26032.getValue(FACING)).withProperty(OPEN, \u26032.getValue(OPEN));
            }
        }
        return iBlockState2;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        if ((n & 8) > 0) {
            return this.getDefaultState().withProperty(HALF, EnumDoorHalf.UPPER).withProperty(HINGE, (n & 1) > 0 ? EnumHingePosition.RIGHT : EnumHingePosition.LEFT).withProperty(POWERED, (n & 2) > 0);
        }
        return this.getDefaultState().withProperty(HALF, EnumDoorHalf.LOWER).withProperty(FACING, EnumFacing.getHorizontal(n & 3).rotateYCCW()).withProperty(OPEN, (n & 4) > 0);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        if (iBlockState.getValue(HALF) == EnumDoorHalf.UPPER) {
            n |= 8;
            if (iBlockState.getValue(HINGE) == EnumHingePosition.RIGHT) {
                n |= 1;
            }
            if (iBlockState.getValue(POWERED).booleanValue()) {
                n |= 2;
            }
        } else {
            n |= iBlockState.getValue(FACING).rotateY().getHorizontalIndex();
            if (iBlockState.getValue(OPEN).booleanValue()) {
                n |= 4;
            }
        }
        return n;
    }

    protected static int removeHalfBit(int n) {
        return n & 7;
    }

    public static boolean isOpen(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BlockDoor.isOpen(BlockDoor.combineMetadata(iBlockAccess, blockPos));
    }

    public static EnumFacing getFacing(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return BlockDoor.getFacing(BlockDoor.combineMetadata(iBlockAccess, blockPos));
    }

    public static EnumFacing getFacing(int n) {
        return EnumFacing.getHorizontal(n & 3).rotateYCCW();
    }

    protected static boolean isOpen(int n) {
        return (n & 4) != 0;
    }

    protected static boolean isTop(int n) {
        return (n & 8) != 0;
    }

    protected static boolean isHingeLeft(int n) {
        return (n & 0x10) != 0;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, HALF, FACING, OPEN, HINGE, POWERED);
    }

    public static enum EnumHingePosition implements IStringSerializable
    {
        LEFT,
        RIGHT;


        public String toString() {
            return this.getName();
        }

        @Override
        public String getName() {
            return this == LEFT ? "left" : "right";
        }
    }

    public static enum EnumDoorHalf implements IStringSerializable
    {
        UPPER,
        LOWER;


        public String toString() {
            return this.getName();
        }

        @Override
        public String getName() {
            return this == UPPER ? "upper" : "lower";
        }
    }
}

