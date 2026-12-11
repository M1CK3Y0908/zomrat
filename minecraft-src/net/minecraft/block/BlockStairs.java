/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStairs
extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public static final PropertyEnum<EnumHalf> HALF = PropertyEnum.create("half", EnumHalf.class);
    public static final PropertyEnum<EnumShape> SHAPE = PropertyEnum.create("shape", EnumShape.class);
    private static final int[][] field_150150_a = new int[][]{{4, 5}, {5, 7}, {6, 7}, {4, 6}, {0, 1}, {1, 3}, {2, 3}, {0, 2}};
    private final Block modelBlock;
    private final IBlockState modelState;
    private boolean hasRaytraced;
    private int rayTracePass;

    protected BlockStairs(IBlockState iBlockState) {
        super(iBlockState.getBlock().blockMaterial);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(HALF, EnumHalf.BOTTOM).withProperty(SHAPE, EnumShape.STRAIGHT));
        this.modelBlock = iBlockState.getBlock();
        this.modelState = iBlockState;
        this.setHardness(this.modelBlock.blockHardness);
        this.setResistance(this.modelBlock.blockResistance / 3.0f);
        this.setStepSound(this.modelBlock.stepSound);
        this.setLightOpacity(255);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        if (this.hasRaytraced) {
            this.setBlockBounds(0.5f * (float)(this.rayTracePass % 2), 0.5f * (float)(this.rayTracePass / 4 % 2), 0.5f * (float)(this.rayTracePass / 2 % 2), 0.5f + 0.5f * (float)(this.rayTracePass % 2), 0.5f + 0.5f * (float)(this.rayTracePass / 4 % 2), 0.5f + 0.5f * (float)(this.rayTracePass / 2 % 2));
        } else {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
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

    public void setBaseCollisionBounds(IBlockAccess iBlockAccess, BlockPos blockPos) {
        if (iBlockAccess.getBlockState(blockPos).getValue(HALF) == EnumHalf.TOP) {
            this.setBlockBounds(0.0f, 0.5f, 0.0f, 1.0f, 1.0f, 1.0f);
        } else {
            this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 0.5f, 1.0f);
        }
    }

    public static boolean isBlockStairs(Block block) {
        return block instanceof BlockStairs;
    }

    public static boolean isSameStair(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState) {
        \u2603 = iBlockAccess.getBlockState(blockPos);
        Block block = \u2603.getBlock();
        return BlockStairs.isBlockStairs(block) && \u2603.getValue(HALF) == iBlockState.getValue(HALF) && \u2603.getValue(FACING) == iBlockState.getValue(FACING);
    }

    public int func_176307_f(IBlockAccess iBlockAccess2, BlockPos blockPos) {
        Block block;
        IBlockAccess iBlockAccess2;
        IBlockState iBlockState = iBlockAccess2.getBlockState(blockPos);
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        EnumHalf \u26033 = iBlockState.getValue(HALF);
        boolean bl = \u2603 = \u26033 == EnumHalf.TOP;
        if (\u26032 == EnumFacing.EAST) {
            \u2603 = iBlockAccess2.getBlockState(blockPos.east());
            Block block2 = \u2603.getBlock();
            if (BlockStairs.isBlockStairs(block2) && \u26033 == \u2603.getValue(HALF)) {
                EnumFacing enumFacing = \u2603.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    return \u2603 ? 1 : 2;
                }
                if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    return \u2603 ? 2 : 1;
                }
            }
        } else if (\u26032 == EnumFacing.WEST) {
            IBlockState \u26034 = iBlockAccess2.getBlockState(blockPos.west());
            Block \u26035 = \u26034.getBlock();
            if (BlockStairs.isBlockStairs(\u26035) && \u26033 == \u26034.getValue(HALF)) {
                EnumFacing enumFacing = \u26034.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    return \u2603 ? 2 : 1;
                }
                if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    return \u2603 ? 1 : 2;
                }
            }
        } else if (\u26032 == EnumFacing.SOUTH) {
            IBlockState \u26036 = iBlockAccess2.getBlockState(blockPos.south());
            Block \u26037 = \u26036.getBlock();
            if (BlockStairs.isBlockStairs(\u26037) && \u26033 == \u26036.getValue(HALF)) {
                EnumFacing enumFacing = \u26036.getValue(FACING);
                if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                    return \u2603 ? 2 : 1;
                }
                if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                    return \u2603 ? 1 : 2;
                }
            }
        } else if (\u26032 == EnumFacing.NORTH && BlockStairs.isBlockStairs(block = (\u2603 = iBlockAccess2.getBlockState(blockPos.north())).getBlock()) && \u26033 == \u2603.getValue(HALF)) {
            EnumFacing enumFacing = \u2603.getValue(FACING);
            if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                return \u2603 ? 1 : 2;
            }
            if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                return \u2603 ? 2 : 1;
            }
        }
        return 0;
    }

    public int func_176305_g(IBlockAccess iBlockAccess2, BlockPos blockPos) {
        Block block;
        IBlockAccess iBlockAccess2;
        IBlockState iBlockState = iBlockAccess2.getBlockState(blockPos);
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        EnumHalf \u26033 = iBlockState.getValue(HALF);
        boolean bl = \u2603 = \u26033 == EnumHalf.TOP;
        if (\u26032 == EnumFacing.EAST) {
            \u2603 = iBlockAccess2.getBlockState(blockPos.west());
            Block block2 = \u2603.getBlock();
            if (BlockStairs.isBlockStairs(block2) && \u26033 == \u2603.getValue(HALF)) {
                EnumFacing enumFacing = \u2603.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    return \u2603 ? 1 : 2;
                }
                if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    return \u2603 ? 2 : 1;
                }
            }
        } else if (\u26032 == EnumFacing.WEST) {
            IBlockState \u26034 = iBlockAccess2.getBlockState(blockPos.east());
            Block \u26035 = \u26034.getBlock();
            if (BlockStairs.isBlockStairs(\u26035) && \u26033 == \u26034.getValue(HALF)) {
                EnumFacing enumFacing = \u26034.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    return \u2603 ? 2 : 1;
                }
                if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    return \u2603 ? 1 : 2;
                }
            }
        } else if (\u26032 == EnumFacing.SOUTH) {
            IBlockState \u26036 = iBlockAccess2.getBlockState(blockPos.north());
            Block \u26037 = \u26036.getBlock();
            if (BlockStairs.isBlockStairs(\u26037) && \u26033 == \u26036.getValue(HALF)) {
                EnumFacing enumFacing = \u26036.getValue(FACING);
                if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                    return \u2603 ? 2 : 1;
                }
                if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                    return \u2603 ? 1 : 2;
                }
            }
        } else if (\u26032 == EnumFacing.NORTH && BlockStairs.isBlockStairs(block = (\u2603 = iBlockAccess2.getBlockState(blockPos.south())).getBlock()) && \u26033 == \u2603.getValue(HALF)) {
            EnumFacing enumFacing = \u2603.getValue(FACING);
            if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                return \u2603 ? 1 : 2;
            }
            if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                return \u2603 ? 2 : 1;
            }
        }
        return 0;
    }

    public boolean func_176306_h(IBlockAccess iBlockAccess2, BlockPos blockPos) {
        Block block;
        IBlockAccess iBlockAccess2;
        IBlockState iBlockState = iBlockAccess2.getBlockState(blockPos);
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        EnumHalf \u26033 = iBlockState.getValue(HALF);
        boolean \u26034 = \u26033 == EnumHalf.TOP;
        float \u26035 = 0.5f;
        float \u26036 = 1.0f;
        if (\u26034) {
            \u26035 = 0.0f;
            \u26036 = 0.5f;
        }
        float \u26037 = 0.0f;
        float \u26038 = 1.0f;
        float \u26039 = 0.0f;
        float \u260310 = 0.5f;
        boolean \u260311 = true;
        if (\u26032 == EnumFacing.EAST) {
            \u26037 = 0.5f;
            \u260310 = 1.0f;
            \u2603 = iBlockAccess2.getBlockState(blockPos.east());
            Block block2 = \u2603.getBlock();
            if (BlockStairs.isBlockStairs(block2) && \u26033 == \u2603.getValue(HALF)) {
                EnumFacing enumFacing = \u2603.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    \u260310 = 0.5f;
                    \u260311 = false;
                } else if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    \u26039 = 0.5f;
                    \u260311 = false;
                }
            }
        } else if (\u26032 == EnumFacing.WEST) {
            \u26038 = 0.5f;
            \u260310 = 1.0f;
            IBlockState \u260312 = iBlockAccess2.getBlockState(blockPos.west());
            Block \u260313 = \u260312.getBlock();
            if (BlockStairs.isBlockStairs(\u260313) && \u26033 == \u260312.getValue(HALF)) {
                EnumFacing enumFacing = \u260312.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    \u260310 = 0.5f;
                    \u260311 = false;
                } else if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    \u26039 = 0.5f;
                    \u260311 = false;
                }
            }
        } else if (\u26032 == EnumFacing.SOUTH) {
            \u26039 = 0.5f;
            \u260310 = 1.0f;
            IBlockState \u260314 = iBlockAccess2.getBlockState(blockPos.south());
            Block \u260315 = \u260314.getBlock();
            if (BlockStairs.isBlockStairs(\u260315) && \u26033 == \u260314.getValue(HALF)) {
                EnumFacing enumFacing = \u260314.getValue(FACING);
                if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                    \u26038 = 0.5f;
                    \u260311 = false;
                } else if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                    \u26037 = 0.5f;
                    \u260311 = false;
                }
            }
        } else if (\u26032 == EnumFacing.NORTH && BlockStairs.isBlockStairs(block = (\u2603 = iBlockAccess2.getBlockState(blockPos.north())).getBlock()) && \u26033 == \u2603.getValue(HALF)) {
            EnumFacing enumFacing = \u2603.getValue(FACING);
            if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                \u26038 = 0.5f;
                \u260311 = false;
            } else if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                \u26037 = 0.5f;
                \u260311 = false;
            }
        }
        this.setBlockBounds(\u26037, \u26035, \u26039, \u26038, \u26036, \u260310);
        return \u260311;
    }

    public boolean func_176304_i(IBlockAccess iBlockAccess2, BlockPos blockPos) {
        Block block;
        IBlockAccess iBlockAccess2;
        IBlockState iBlockState = iBlockAccess2.getBlockState(blockPos);
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        EnumHalf \u26033 = iBlockState.getValue(HALF);
        boolean \u26034 = \u26033 == EnumHalf.TOP;
        float \u26035 = 0.5f;
        float \u26036 = 1.0f;
        if (\u26034) {
            \u26035 = 0.0f;
            \u26036 = 0.5f;
        }
        float \u26037 = 0.0f;
        float \u26038 = 0.5f;
        float \u26039 = 0.5f;
        float \u260310 = 1.0f;
        boolean \u260311 = false;
        if (\u26032 == EnumFacing.EAST) {
            \u2603 = iBlockAccess2.getBlockState(blockPos.west());
            Block block2 = \u2603.getBlock();
            if (BlockStairs.isBlockStairs(block2) && \u26033 == \u2603.getValue(HALF)) {
                EnumFacing enumFacing = \u2603.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    \u26039 = 0.0f;
                    \u260310 = 0.5f;
                    \u260311 = true;
                } else if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    \u26039 = 0.5f;
                    \u260310 = 1.0f;
                    \u260311 = true;
                }
            }
        } else if (\u26032 == EnumFacing.WEST) {
            IBlockState \u260312 = iBlockAccess2.getBlockState(blockPos.east());
            Block \u260313 = \u260312.getBlock();
            if (BlockStairs.isBlockStairs(\u260313) && \u26033 == \u260312.getValue(HALF)) {
                \u26037 = 0.5f;
                \u26038 = 1.0f;
                EnumFacing enumFacing = \u260312.getValue(FACING);
                if (enumFacing == EnumFacing.NORTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.north(), iBlockState)) {
                    \u26039 = 0.0f;
                    \u260310 = 0.5f;
                    \u260311 = true;
                } else if (enumFacing == EnumFacing.SOUTH && !BlockStairs.isSameStair(iBlockAccess2, blockPos.south(), iBlockState)) {
                    \u26039 = 0.5f;
                    \u260310 = 1.0f;
                    \u260311 = true;
                }
            }
        } else if (\u26032 == EnumFacing.SOUTH) {
            IBlockState \u260314 = iBlockAccess2.getBlockState(blockPos.north());
            Block \u260315 = \u260314.getBlock();
            if (BlockStairs.isBlockStairs(\u260315) && \u26033 == \u260314.getValue(HALF)) {
                \u26039 = 0.0f;
                \u260310 = 0.5f;
                EnumFacing enumFacing = \u260314.getValue(FACING);
                if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                    \u260311 = true;
                } else if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                    \u26037 = 0.5f;
                    \u26038 = 1.0f;
                    \u260311 = true;
                }
            }
        } else if (\u26032 == EnumFacing.NORTH && BlockStairs.isBlockStairs(block = (\u2603 = iBlockAccess2.getBlockState(blockPos.south())).getBlock()) && \u26033 == \u2603.getValue(HALF)) {
            EnumFacing enumFacing = \u2603.getValue(FACING);
            if (enumFacing == EnumFacing.WEST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.west(), iBlockState)) {
                \u260311 = true;
            } else if (enumFacing == EnumFacing.EAST && !BlockStairs.isSameStair(iBlockAccess2, blockPos.east(), iBlockState)) {
                \u26037 = 0.5f;
                \u26038 = 1.0f;
                \u260311 = true;
            }
        }
        if (\u260311) {
            this.setBlockBounds(\u26037, \u26035, \u26039, \u26038, \u26036, \u260310);
        }
        return \u260311;
    }

    @Override
    public void addCollisionBoxesToList(World world, BlockPos blockPos, IBlockState iBlockState, AxisAlignedBB axisAlignedBB, List<AxisAlignedBB> list, Entity entity) {
        this.setBaseCollisionBounds(world, blockPos);
        super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        boolean bl = this.func_176306_h(world, blockPos);
        super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        if (bl && this.func_176304_i(world, blockPos)) {
            super.addCollisionBoxesToList(world, blockPos, iBlockState, axisAlignedBB, list, entity);
        }
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        this.modelBlock.randomDisplayTick(world, blockPos, iBlockState, random);
    }

    @Override
    public void onBlockClicked(World world, BlockPos blockPos, EntityPlayer entityPlayer) {
        this.modelBlock.onBlockClicked(world, blockPos, entityPlayer);
    }

    @Override
    public void onBlockDestroyedByPlayer(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.modelBlock.onBlockDestroyedByPlayer(world, blockPos, iBlockState);
    }

    @Override
    public int getMixedBrightnessForBlock(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return this.modelBlock.getMixedBrightnessForBlock(iBlockAccess, blockPos);
    }

    @Override
    public float getExplosionResistance(Entity entity) {
        return this.modelBlock.getExplosionResistance(entity);
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return this.modelBlock.getBlockLayer();
    }

    @Override
    public int tickRate(World world) {
        return this.modelBlock.tickRate(world);
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos blockPos) {
        return this.modelBlock.getSelectedBoundingBox(world, blockPos);
    }

    @Override
    public Vec3 modifyAcceleration(World world, BlockPos blockPos, Entity entity, Vec3 vec3) {
        return this.modelBlock.modifyAcceleration(world, blockPos, entity, vec3);
    }

    @Override
    public boolean isCollidable() {
        return this.modelBlock.isCollidable();
    }

    @Override
    public boolean canCollideCheck(IBlockState iBlockState, boolean bl) {
        return this.modelBlock.canCollideCheck(iBlockState, bl);
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return this.modelBlock.canPlaceBlockAt(world, blockPos);
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.onNeighborBlockChange(world, blockPos, this.modelState, Blocks.air);
        this.modelBlock.onBlockAdded(world, blockPos, this.modelState);
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.modelBlock.breakBlock(world, blockPos, this.modelState);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, BlockPos blockPos, Entity entity) {
        this.modelBlock.onEntityCollidedWithBlock(world, blockPos, entity);
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        this.modelBlock.updateTick(world, blockPos, iBlockState, random);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos blockPos, IBlockState iBlockState, EntityPlayer entityPlayer, EnumFacing enumFacing, float f, float f2, float f3) {
        return this.modelBlock.onBlockActivated(world, blockPos, this.modelState, entityPlayer, EnumFacing.DOWN, 0.0f, 0.0f, 0.0f);
    }

    @Override
    public void onBlockDestroyedByExplosion(World world, BlockPos blockPos, Explosion explosion) {
        this.modelBlock.onBlockDestroyedByExplosion(world, blockPos, explosion);
    }

    @Override
    public MapColor getMapColor(IBlockState iBlockState) {
        return this.modelBlock.getMapColor(this.modelState);
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3, int n, EntityLivingBase entityLivingBase) {
        IBlockState iBlockState = super.onBlockPlaced(world, blockPos, enumFacing, f, f2, f3, n, entityLivingBase);
        iBlockState = iBlockState.withProperty(FACING, entityLivingBase.getHorizontalFacing()).withProperty(SHAPE, EnumShape.STRAIGHT);
        if (enumFacing == EnumFacing.DOWN || enumFacing != EnumFacing.UP && (double)f2 > 0.5) {
            return iBlockState.withProperty(HALF, EnumHalf.TOP);
        }
        return iBlockState.withProperty(HALF, EnumHalf.BOTTOM);
    }

    /*
     * WARNING - void declaration
     */
    @Override
    public MovingObjectPosition collisionRayTrace(World world, BlockPos blockPos, Vec3 vec3, Vec3 vec32) {
        void var10_14;
        void var10_11;
        MovingObjectPosition[] movingObjectPositionArray = new MovingObjectPosition[8];
        IBlockState \u26032 = world.getBlockState(blockPos);
        int \u26033 = \u26032.getValue(FACING).getHorizontalIndex();
        boolean \u26034 = \u26032.getValue(HALF) == EnumHalf.TOP;
        int[] \u26035 = field_150150_a[\u26033 + (\u26034 ? 4 : 0)];
        this.hasRaytraced = true;
        boolean bl = false;
        while (var10_11 < 8) {
            this.rayTracePass = var10_11;
            if (Arrays.binarySearch(\u26035, (int)var10_11) < 0) {
                movingObjectPositionArray[var10_11] = super.collisionRayTrace(world, blockPos, vec3, vec32);
            }
            ++var10_11;
        }
        for (int n : \u26035) {
            movingObjectPositionArray[n] = null;
        }
        Object var10_13 = null;
        double \u26036 = 0.0;
        for (MovingObjectPosition movingObjectPosition : movingObjectPositionArray) {
            double d;
            if (movingObjectPosition == null || !((d = movingObjectPosition.hitVec.squareDistanceTo(vec32)) > \u26036)) continue;
            MovingObjectPosition movingObjectPosition2 = movingObjectPosition;
            \u26036 = d;
        }
        return var10_14;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        IBlockState iBlockState = this.getDefaultState().withProperty(HALF, (n & 4) > 0 ? EnumHalf.TOP : EnumHalf.BOTTOM);
        iBlockState = iBlockState.withProperty(FACING, EnumFacing.getFront(5 - (n & 3)));
        return iBlockState;
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        int n = 0;
        if (iBlockState.getValue(HALF) == EnumHalf.TOP) {
            n |= 4;
        }
        return n |= 5 - iBlockState.getValue(FACING).getIndex();
    }

    @Override
    public IBlockState getActualState(IBlockState iBlockState2, IBlockAccess iBlockAccess2, BlockPos blockPos) {
        IBlockState iBlockState2;
        if (this.func_176306_h(iBlockAccess2, blockPos)) {
            switch (this.func_176305_g(iBlockAccess2, blockPos)) {
                case 0: {
                    iBlockState2 = iBlockState2.withProperty(SHAPE, EnumShape.STRAIGHT);
                    break;
                }
                case 1: {
                    iBlockState2 = iBlockState2.withProperty(SHAPE, EnumShape.INNER_RIGHT);
                    break;
                }
                case 2: {
                    iBlockState2 = iBlockState2.withProperty(SHAPE, EnumShape.INNER_LEFT);
                }
            }
        } else {
            IBlockAccess iBlockAccess2;
            switch (this.func_176307_f(iBlockAccess2, blockPos)) {
                case 0: {
                    iBlockState2 = iBlockState2.withProperty(SHAPE, EnumShape.STRAIGHT);
                    break;
                }
                case 1: {
                    iBlockState2 = iBlockState2.withProperty(SHAPE, EnumShape.OUTER_RIGHT);
                    break;
                }
                case 2: {
                    iBlockState2 = iBlockState2.withProperty(SHAPE, EnumShape.OUTER_LEFT);
                }
            }
        }
        return iBlockState2;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, FACING, HALF, SHAPE);
    }

    public static enum EnumShape implements IStringSerializable
    {
        STRAIGHT("straight"),
        INNER_LEFT("inner_left"),
        INNER_RIGHT("inner_right"),
        OUTER_LEFT("outer_left"),
        OUTER_RIGHT("outer_right");

        private final String name;

        private EnumShape(String string2) {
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

    public static enum EnumHalf implements IStringSerializable
    {
        TOP("top"),
        BOTTOM("bottom");

        private final String name;

        private EnumHalf(String string2) {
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

