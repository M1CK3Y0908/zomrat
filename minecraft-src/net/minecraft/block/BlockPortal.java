/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.cache.LoadingCache
 */
package net.minecraft.block;

import com.google.common.cache.LoadingCache;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBreakable;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockWorldState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockPattern;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPortal
extends BlockBreakable {
    public static final PropertyEnum<EnumFacing.Axis> AXIS = PropertyEnum.create((String)"axis", EnumFacing.Axis.class, (Enum[])new EnumFacing.Axis[]{EnumFacing.Axis.X, EnumFacing.Axis.Z});

    public BlockPortal() {
        super(Material.portal, false);
        this.setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.X));
        this.setTickRandomly(true);
    }

    @Override
    public void updateTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        super.updateTick(world, blockPos, iBlockState, random);
        if (world.provider.isSurfaceWorld() && world.getGameRules().getBoolean("doMobSpawning") && random.nextInt(2000) < world.getDifficulty().getDifficultyId()) {
            int n = blockPos.getY();
            BlockPos \u26032 = blockPos;
            while (!World.doesBlockHaveSolidTopSurface(world, \u26032) && \u26032.getY() > 0) {
                \u26032 = \u26032.down();
            }
            if (n > 0 && !world.getBlockState(\u26032.up()).getBlock().isNormalCube() && (\u2603 = ItemMonsterPlacer.spawnCreature(world, 57, (double)\u26032.getX() + 0.5, (double)\u26032.getY() + 1.1, (double)\u26032.getZ() + 0.5)) != null) {
                \u2603.timeUntilPortal = \u2603.getPortalCooldown();
            }
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        return null;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess iBlockAccess, BlockPos blockPos) {
        EnumFacing.Axis axis = iBlockAccess.getBlockState(blockPos).getValue(AXIS);
        float \u26032 = 0.125f;
        float \u26033 = 0.125f;
        if (axis == EnumFacing.Axis.X) {
            \u26032 = 0.5f;
        }
        if (axis == EnumFacing.Axis.Z) {
            \u26033 = 0.5f;
        }
        this.setBlockBounds(0.5f - \u26032, 0.0f, 0.5f - \u26033, 0.5f + \u26032, 1.0f, 0.5f + \u26033);
    }

    public static int getMetaForAxis(EnumFacing.Axis axis) {
        if (axis == EnumFacing.Axis.X) {
            return 1;
        }
        if (axis == EnumFacing.Axis.Z) {
            return 2;
        }
        return 0;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    public boolean func_176548_d(World world, BlockPos blockPos) {
        Size size = new Size(world, blockPos, EnumFacing.Axis.X);
        if (size.func_150860_b() && size.field_150864_e == 0) {
            size.func_150859_c();
            return true;
        }
        \u2603 = new Size(world, blockPos, EnumFacing.Axis.Z);
        if (\u2603.func_150860_b() && \u2603.field_150864_e == 0) {
            \u2603.func_150859_c();
            return true;
        }
        return false;
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        EnumFacing.Axis axis = iBlockState.getValue(AXIS);
        if (axis == EnumFacing.Axis.X) {
            Size size = new Size(world, blockPos, EnumFacing.Axis.X);
            if (!size.func_150860_b() || size.field_150864_e < size.field_150868_h * size.field_150862_g) {
                world.setBlockState(blockPos, Blocks.air.getDefaultState());
            }
        } else if (!(axis != EnumFacing.Axis.Z || (\u2603 = new Size(world, blockPos, EnumFacing.Axis.Z)).func_150860_b() && \u2603.field_150864_e >= \u2603.field_150868_h * \u2603.field_150862_g)) {
            world.setBlockState(blockPos, Blocks.air.getDefaultState());
        }
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        EnumFacing.Axis axis = null;
        IBlockState \u26032 = iBlockAccess.getBlockState(blockPos);
        if (iBlockAccess.getBlockState(blockPos).getBlock() == this) {
            axis = \u26032.getValue(AXIS);
            if (axis == null) {
                return false;
            }
            if (axis == EnumFacing.Axis.Z && enumFacing != EnumFacing.EAST && enumFacing != EnumFacing.WEST) {
                return false;
            }
            if (axis == EnumFacing.Axis.X && enumFacing != EnumFacing.SOUTH && enumFacing != EnumFacing.NORTH) {
                return false;
            }
        }
        boolean \u26033 = iBlockAccess.getBlockState(blockPos.west()).getBlock() == this && iBlockAccess.getBlockState(blockPos.west(2)).getBlock() != this;
        boolean \u26034 = iBlockAccess.getBlockState(blockPos.east()).getBlock() == this && iBlockAccess.getBlockState(blockPos.east(2)).getBlock() != this;
        boolean \u26035 = iBlockAccess.getBlockState(blockPos.north()).getBlock() == this && iBlockAccess.getBlockState(blockPos.north(2)).getBlock() != this;
        boolean \u26036 = iBlockAccess.getBlockState(blockPos.south()).getBlock() == this && iBlockAccess.getBlockState(blockPos.south(2)).getBlock() != this;
        boolean \u26037 = \u26033 || \u26034 || axis == EnumFacing.Axis.X;
        boolean bl = \u2603 = \u26035 || \u26036 || axis == EnumFacing.Axis.Z;
        if (\u26037 && enumFacing == EnumFacing.WEST) {
            return true;
        }
        if (\u26037 && enumFacing == EnumFacing.EAST) {
            return true;
        }
        if (\u2603 && enumFacing == EnumFacing.NORTH) {
            return true;
        }
        return \u2603 && enumFacing == EnumFacing.SOUTH;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.TRANSLUCENT;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, BlockPos blockPos, IBlockState iBlockState, Entity entity) {
        if (entity.ridingEntity == null && entity.riddenByEntity == null) {
            entity.setPortal(blockPos);
        }
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (random.nextInt(100) == 0) {
            world.playSound((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, "portal.portal", 0.5f, random.nextFloat() * 0.4f + 0.8f, false);
        }
        for (int i = 0; i < 4; ++i) {
            double d = (float)blockPos.getX() + random.nextFloat();
            \u2603 = (float)blockPos.getY() + random.nextFloat();
            \u2603 = (float)blockPos.getZ() + random.nextFloat();
            \u2603 = ((double)random.nextFloat() - 0.5) * 0.5;
            \u2603 = ((double)random.nextFloat() - 0.5) * 0.5;
            \u2603 = ((double)random.nextFloat() - 0.5) * 0.5;
            int \u26032 = random.nextInt(2) * 2 - 1;
            if (world.getBlockState(blockPos.west()).getBlock() == this || world.getBlockState(blockPos.east()).getBlock() == this) {
                \u2603 = (double)blockPos.getZ() + 0.5 + 0.25 * (double)\u26032;
                \u2603 = random.nextFloat() * 2.0f * (float)\u26032;
            } else {
                d = (double)blockPos.getX() + 0.5 + 0.25 * (double)\u26032;
                \u2603 = random.nextFloat() * 2.0f * (float)\u26032;
            }
            world.spawnParticle(EnumParticleTypes.PORTAL, d, \u2603, \u2603, \u2603, \u2603, \u2603, new int[0]);
        }
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return null;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(AXIS, (n & 3) == 2 ? EnumFacing.Axis.Z : EnumFacing.Axis.X);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return BlockPortal.getMetaForAxis(iBlockState.getValue(AXIS));
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, AXIS);
    }

    /*
     * WARNING - void declaration
     */
    public BlockPattern.PatternHelper func_181089_f(World world, BlockPos blockPos) {
        void var9_11;
        EnumFacing.Axis axis = EnumFacing.Axis.Z;
        Size \u26032 = new Size(world, blockPos, EnumFacing.Axis.X);
        LoadingCache<BlockPos, BlockWorldState> \u26033 = BlockPattern.func_181627_a(world, true);
        if (!\u26032.func_150860_b()) {
            axis = EnumFacing.Axis.X;
            \u26032 = new Size(world, blockPos, EnumFacing.Axis.Z);
        }
        if (!\u26032.func_150860_b()) {
            return new BlockPattern.PatternHelper(blockPos, EnumFacing.NORTH, EnumFacing.UP, \u26033, 1, 1, 1);
        }
        int[] \u26034 = new int[EnumFacing.AxisDirection.values().length];
        EnumFacing \u26035 = \u26032.field_150866_c.rotateYCCW();
        BlockPos \u26036 = \u26032.field_150861_f.up(\u26032.func_181100_a() - 1);
        for (EnumFacing.AxisDirection axisDirection : EnumFacing.AxisDirection.values()) {
            BlockPattern.PatternHelper patternHelper = new BlockPattern.PatternHelper(\u26035.getAxisDirection() == axisDirection ? \u26036 : \u26036.offset(\u26032.field_150866_c, \u26032.func_181101_b() - 1), EnumFacing.getFacingFromAxis(axisDirection, axis), EnumFacing.UP, \u26033, \u26032.func_181101_b(), \u26032.func_181100_a(), 1);
            for (int i = 0; i < \u26032.func_181101_b(); ++i) {
                for (int j = 0; j < \u26032.func_181100_a(); ++j) {
                    BlockWorldState blockWorldState = patternHelper.translateOffset(i, j, 1);
                    if (blockWorldState.getBlockState() == null || blockWorldState.getBlockState().getBlock().getMaterial() == Material.air) continue;
                    int n = axisDirection.ordinal();
                    \u26034[n] = \u26034[n] + 1;
                }
            }
        }
        EnumFacing.AxisDirection axisDirection = EnumFacing.AxisDirection.POSITIVE;
        for (EnumFacing.AxisDirection object2 : EnumFacing.AxisDirection.values()) {
            if (\u26034[object2.ordinal()] >= \u26034[var9_11.ordinal()]) continue;
            EnumFacing.AxisDirection axisDirection2 = object2;
        }
        return new BlockPattern.PatternHelper(\u26035.getAxisDirection() == var9_11 ? \u26036 : \u26036.offset(\u26032.field_150866_c, \u26032.func_181101_b() - 1), EnumFacing.getFacingFromAxis((EnumFacing.AxisDirection)var9_11, axis), EnumFacing.UP, \u26033, \u26032.func_181101_b(), \u26032.func_181100_a(), 1);
    }

    public static class Size {
        private final World world;
        private final EnumFacing.Axis axis;
        private final EnumFacing field_150866_c;
        private final EnumFacing field_150863_d;
        private int field_150864_e = 0;
        private BlockPos field_150861_f;
        private int field_150862_g;
        private int field_150868_h;

        public Size(World world, BlockPos blockPos, EnumFacing.Axis axis) {
            this.world = world;
            this.axis = axis;
            if (axis == EnumFacing.Axis.X) {
                this.field_150863_d = EnumFacing.EAST;
                this.field_150866_c = EnumFacing.WEST;
            } else {
                this.field_150863_d = EnumFacing.NORTH;
                this.field_150866_c = EnumFacing.SOUTH;
            }
            BlockPos blockPos2 = blockPos;
            while (blockPos.getY() > blockPos2.getY() - 21 && blockPos.getY() > 0 && this.func_150857_a(world.getBlockState(blockPos.down()).getBlock())) {
                blockPos = blockPos.down();
            }
            int \u26032 = this.func_180120_a(blockPos, this.field_150863_d) - 1;
            if (\u26032 >= 0) {
                this.field_150861_f = blockPos.offset(this.field_150863_d, \u26032);
                this.field_150868_h = this.func_180120_a(this.field_150861_f, this.field_150866_c);
                if (this.field_150868_h < 2 || this.field_150868_h > 21) {
                    this.field_150861_f = null;
                    this.field_150868_h = 0;
                }
            }
            if (this.field_150861_f != null) {
                this.field_150862_g = this.func_150858_a();
            }
        }

        protected int func_180120_a(BlockPos blockPos2, EnumFacing enumFacing) {
            BlockPos blockPos2;
            for (int i = 0; i < 22 && this.func_150857_a(this.world.getBlockState((BlockPos)(\u26032 = blockPos2.offset(enumFacing, i))).getBlock()) && this.world.getBlockState(((BlockPos)\u26032).down()).getBlock() == Blocks.obsidian; ++i) {
            }
            Object \u26032 = this.world.getBlockState(blockPos2.offset(enumFacing, i)).getBlock();
            if (\u26032 == Blocks.obsidian) {
                return i;
            }
            return 0;
        }

        public int func_181100_a() {
            return this.field_150862_g;
        }

        public int func_181101_b() {
            return this.field_150868_h;
        }

        protected int func_150858_a() {
            int n;
            this.field_150862_g = 0;
            block0: while (this.field_150862_g < 21) {
                for (n = 0; n < this.field_150868_h; ++n) {
                    BlockPos blockPos = this.field_150861_f.offset(this.field_150866_c, n).up(this.field_150862_g);
                    Block \u26032 = this.world.getBlockState(blockPos).getBlock();
                    if (!this.func_150857_a(\u26032)) break block0;
                    if (\u26032 == Blocks.portal) {
                        ++this.field_150864_e;
                    }
                    if (n == 0 ? (\u26032 = this.world.getBlockState(blockPos.offset(this.field_150863_d)).getBlock()) != Blocks.obsidian : n == this.field_150868_h - 1 && (\u26032 = this.world.getBlockState(blockPos.offset(this.field_150866_c)).getBlock()) != Blocks.obsidian) break block0;
                }
                ++this.field_150862_g;
            }
            for (n = 0; n < this.field_150868_h; ++n) {
                if (this.world.getBlockState(this.field_150861_f.offset(this.field_150866_c, n).up(this.field_150862_g)).getBlock() == Blocks.obsidian) continue;
                this.field_150862_g = 0;
                break;
            }
            if (this.field_150862_g > 21 || this.field_150862_g < 3) {
                this.field_150861_f = null;
                this.field_150868_h = 0;
                this.field_150862_g = 0;
                return 0;
            }
            return this.field_150862_g;
        }

        protected boolean func_150857_a(Block block) {
            return block.blockMaterial == Material.air || block == Blocks.fire || block == Blocks.portal;
        }

        public boolean func_150860_b() {
            return this.field_150861_f != null && this.field_150868_h >= 2 && this.field_150868_h <= 21 && this.field_150862_g >= 3 && this.field_150862_g <= 21;
        }

        public void func_150859_c() {
            for (int i = 0; i < this.field_150868_h; ++i) {
                BlockPos blockPos = this.field_150861_f.offset(this.field_150866_c, i);
                for (int j = 0; j < this.field_150862_g; ++j) {
                    this.world.setBlockState(blockPos.up(j), Blocks.portal.getDefaultState().withProperty(AXIS, this.axis), 2);
                }
            }
        }
    }
}

