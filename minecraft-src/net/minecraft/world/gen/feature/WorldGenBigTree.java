/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

public class WorldGenBigTree
extends WorldGenAbstractTree {
    private Random rand;
    private World world;
    private BlockPos basePos = BlockPos.ORIGIN;
    int heightLimit;
    int height;
    double heightAttenuation = 0.618;
    double branchSlope = 0.381;
    double scaleWidth = 1.0;
    double leafDensity = 1.0;
    int trunkSize = 1;
    int heightLimitLimit = 12;
    int leafDistanceLimit = 4;
    List<FoliageCoordinates> field_175948_j;

    public WorldGenBigTree(boolean bl) {
        super(bl);
    }

    void generateLeafNodeList() {
        int n;
        this.height = (int)((double)this.heightLimit * this.heightAttenuation);
        if (this.height >= this.heightLimit) {
            this.height = this.heightLimit - 1;
        }
        if ((n = (int)(1.382 + Math.pow(this.leafDensity * (double)this.heightLimit / 13.0, 2.0))) < 1) {
            n = 1;
        }
        \u2603 = this.basePos.getY() + this.height;
        this.field_175948_j = Lists.newArrayList();
        this.field_175948_j.add(new FoliageCoordinates(this.basePos.up(\u2603), \u2603));
        for (\u2603 = this.heightLimit - this.leafDistanceLimit; \u2603 >= 0; --\u2603) {
            float f = this.layerSize(\u2603);
            if (f < 0.0f) continue;
            for (int i = 0; i < n; ++i) {
                double d = this.scaleWidth * (double)f * ((double)this.rand.nextFloat() + 0.328);
                \u2603 = d * Math.sin(\u2603 = (double)(this.rand.nextFloat() * 2.0f) * Math.PI) + 0.5;
                BlockPos \u26032 = this.basePos.add(\u2603, (double)(\u2603 - 1), \u2603 = d * Math.cos(\u2603) + 0.5);
                if (this.checkBlockLine(\u26032, \u2603 = \u26032.up(this.leafDistanceLimit)) != -1) continue;
                int \u26033 = this.basePos.getX() - \u26032.getX();
                int \u26034 = this.basePos.getZ() - \u26032.getZ();
                \u2603 = (double)\u26032.getY() - Math.sqrt(\u26033 * \u26033 + \u26034 * \u26034) * this.branchSlope;
                int \u26035 = \u2603 > (double)\u2603 ? \u2603 : (int)\u2603;
                BlockPos \u26036 = new BlockPos(this.basePos.getX(), \u26035, this.basePos.getZ());
                if (this.checkBlockLine(\u26036, \u26032) != -1) continue;
                this.field_175948_j.add(new FoliageCoordinates(\u26032, \u26036.getY()));
            }
        }
    }

    void func_181631_a(BlockPos blockPos, float f, IBlockState iBlockState) {
        int n = (int)((double)f + 0.618);
        for (\u2603 = -n; \u2603 <= n; ++\u2603) {
            for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                if (!(Math.pow((double)Math.abs(\u2603) + 0.5, 2.0) + Math.pow((double)Math.abs(\u2603) + 0.5, 2.0) <= (double)(f * f)) || (\u2603 = this.world.getBlockState(\u2603 = blockPos.add(\u2603, 0, \u2603)).getBlock().getMaterial()) != Material.air && \u2603 != Material.leaves) continue;
                this.setBlockAndNotifyAdequately(this.world, \u2603, iBlockState);
            }
        }
    }

    float layerSize(int n) {
        if ((float)n < (float)this.heightLimit * 0.3f) {
            return -1.0f;
        }
        float f = (float)this.heightLimit / 2.0f;
        \u2603 = f - (float)n;
        \u2603 = MathHelper.sqrt_float(f * f - \u2603 * \u2603);
        if (\u2603 == 0.0f) {
            \u2603 = f;
        } else if (Math.abs(\u2603) >= f) {
            return 0.0f;
        }
        return \u2603 * 0.5f;
    }

    float leafSize(int n) {
        if (n < 0 || n >= this.leafDistanceLimit) {
            return -1.0f;
        }
        if (n == 0 || n == this.leafDistanceLimit - 1) {
            return 2.0f;
        }
        return 3.0f;
    }

    void generateLeafNode(BlockPos blockPos) {
        for (int i = 0; i < this.leafDistanceLimit; ++i) {
            this.func_181631_a(blockPos.up(i), this.leafSize(i), Blocks.leaves.getDefaultState().withProperty(BlockLeaves.CHECK_DECAY, false));
        }
    }

    void func_175937_a(BlockPos blockPos, BlockPos blockPos2, Block block) {
        BlockPos blockPos3 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
        int \u26032 = this.getGreatestDistance(blockPos3);
        float \u26033 = (float)blockPos3.getX() / (float)\u26032;
        float \u26034 = (float)blockPos3.getY() / (float)\u26032;
        float \u26035 = (float)blockPos3.getZ() / (float)\u26032;
        for (int i = 0; i <= \u26032; ++i) {
            BlockPos blockPos4 = blockPos.add(0.5f + (float)i * \u26033, 0.5f + (float)i * \u26034, 0.5f + (float)i * \u26035);
            BlockLog.EnumAxis \u26036 = this.func_175938_b(blockPos, blockPos4);
            this.setBlockAndNotifyAdequately(this.world, blockPos4, block.getDefaultState().withProperty(BlockLog.LOG_AXIS, \u26036));
        }
    }

    private int getGreatestDistance(BlockPos blockPos) {
        int n = MathHelper.abs_int(blockPos.getX());
        \u2603 = MathHelper.abs_int(blockPos.getY());
        \u2603 = MathHelper.abs_int(blockPos.getZ());
        if (\u2603 > n && \u2603 > \u2603) {
            return \u2603;
        }
        if (\u2603 > n) {
            return \u2603;
        }
        return n;
    }

    private BlockLog.EnumAxis func_175938_b(BlockPos blockPos, BlockPos blockPos2) {
        BlockLog.EnumAxis enumAxis = BlockLog.EnumAxis.Y;
        int \u26032 = Math.abs(blockPos2.getX() - blockPos.getX());
        int \u26033 = Math.max(\u26032, \u2603 = Math.abs(blockPos2.getZ() - blockPos.getZ()));
        if (\u26033 > 0) {
            if (\u26032 == \u26033) {
                enumAxis = BlockLog.EnumAxis.X;
            } else if (\u2603 == \u26033) {
                enumAxis = BlockLog.EnumAxis.Z;
            }
        }
        return enumAxis;
    }

    void generateLeaves() {
        for (FoliageCoordinates foliageCoordinates : this.field_175948_j) {
            this.generateLeafNode(foliageCoordinates);
        }
    }

    boolean leafNodeNeedsBase(int n) {
        return (double)n >= (double)this.heightLimit * 0.2;
    }

    void generateTrunk() {
        BlockPos blockPos = this.basePos;
        \u2603 = this.basePos.up(this.height);
        Block \u26032 = Blocks.log;
        this.func_175937_a(blockPos, \u2603, \u26032);
        if (this.trunkSize == 2) {
            this.func_175937_a(blockPos.east(), \u2603.east(), \u26032);
            this.func_175937_a(blockPos.east().south(), \u2603.east().south(), \u26032);
            this.func_175937_a(blockPos.south(), \u2603.south(), \u26032);
        }
    }

    void generateLeafNodeBases() {
        for (FoliageCoordinates foliageCoordinates : this.field_175948_j) {
            int n = foliageCoordinates.func_177999_q();
            BlockPos \u26032 = new BlockPos(this.basePos.getX(), n, this.basePos.getZ());
            if (\u26032.equals(foliageCoordinates) || !this.leafNodeNeedsBase(n - this.basePos.getY())) continue;
            this.func_175937_a(\u26032, foliageCoordinates, Blocks.log);
        }
    }

    int checkBlockLine(BlockPos blockPos, BlockPos blockPos2) {
        \u2603 = blockPos2.add(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
        int n = this.getGreatestDistance(\u2603);
        float \u26032 = (float)\u2603.getX() / (float)n;
        float \u26033 = (float)\u2603.getY() / (float)n;
        float \u26034 = (float)\u2603.getZ() / (float)n;
        if (n == 0) {
            return -1;
        }
        for (\u2603 = 0; \u2603 <= n; ++\u2603) {
            BlockPos blockPos3 = blockPos.add(0.5f + (float)\u2603 * \u26032, 0.5f + (float)\u2603 * \u26033, 0.5f + (float)\u2603 * \u26034);
            if (this.func_150523_a(this.world.getBlockState(blockPos3).getBlock())) continue;
            return \u2603;
        }
        return -1;
    }

    @Override
    public void func_175904_e() {
        this.leafDistanceLimit = 5;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        this.world = world;
        this.basePos = blockPos;
        this.rand = new Random(random.nextLong());
        if (this.heightLimit == 0) {
            this.heightLimit = 5 + this.rand.nextInt(this.heightLimitLimit);
        }
        if (!this.validTreeLocation()) {
            return false;
        }
        this.generateLeafNodeList();
        this.generateLeaves();
        this.generateTrunk();
        this.generateLeafNodeBases();
        return true;
    }

    private boolean validTreeLocation() {
        Block block = this.world.getBlockState(this.basePos.down()).getBlock();
        if (block != Blocks.dirt && block != Blocks.grass && block != Blocks.farmland) {
            return false;
        }
        int \u26032 = this.checkBlockLine(this.basePos, this.basePos.up(this.heightLimit - 1));
        if (\u26032 == -1) {
            return true;
        }
        if (\u26032 < 6) {
            return false;
        }
        this.heightLimit = \u26032;
        return true;
    }

    static class FoliageCoordinates
    extends BlockPos {
        private final int field_178000_b;

        public FoliageCoordinates(BlockPos blockPos, int n) {
            super(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.field_178000_b = n;
        }

        public int func_177999_q() {
            return this.field_178000_b;
        }
    }
}

