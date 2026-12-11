/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHugeMushroom;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenBigMushroom
extends WorldGenerator {
    private Block mushroomType;

    public WorldGenBigMushroom(Block block) {
        super(true);
        this.mushroomType = block;
    }

    public WorldGenBigMushroom() {
        super(false);
    }

    @Override
    public boolean generate(World world2, Random random, BlockPos blockPos) {
        int n;
        World world2;
        if (this.mushroomType == null) {
            this.mushroomType = random.nextBoolean() ? Blocks.brown_mushroom_block : Blocks.red_mushroom_block;
        }
        int n2 = random.nextInt(3) + 4;
        boolean \u26032 = true;
        if (blockPos.getY() < 1 || blockPos.getY() + n2 + 1 >= 256) {
            return false;
        }
        for (\u2603 = blockPos.getY(); \u2603 <= blockPos.getY() + 1 + n2; ++\u2603) {
            \u26034 = 3;
            if (\u2603 <= blockPos.getY() + 3) {
                \u26034 = 0;
            }
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = blockPos.getX() - \u26034; i <= blockPos.getX() + \u26034 && \u26032; ++i) {
                for (\u2603 = blockPos.getZ() - \u26034; \u2603 <= blockPos.getZ() + \u26034 && \u26032; ++\u2603) {
                    if (\u2603 >= 0 && \u2603 < 256) {
                        Block block = world2.getBlockState(mutableBlockPos.set(i, \u2603, \u2603)).getBlock();
                        if (block.getMaterial() == Material.air || block.getMaterial() == Material.leaves) continue;
                        \u26032 = false;
                        continue;
                    }
                    \u26032 = false;
                }
            }
        }
        if (!\u26032) {
            return false;
        }
        Block \u26033 = world2.getBlockState(blockPos.down()).getBlock();
        if (\u26033 != Blocks.dirt && \u26033 != Blocks.grass && \u26033 != Blocks.mycelium) {
            return false;
        }
        int \u26034 = blockPos.getY() + n2;
        if (this.mushroomType == Blocks.red_mushroom_block) {
            \u26034 = blockPos.getY() + n2 - 3;
        }
        for (n = \u26034; n <= blockPos.getY() + n2; ++n) {
            i = 1;
            if (n < blockPos.getY() + n2) {
                ++i;
            }
            if (this.mushroomType == Blocks.brown_mushroom_block) {
                i = 3;
            }
            \u2603 = blockPos.getX() - i;
            \u2603 = blockPos.getX() + i;
            \u2603 = blockPos.getZ() - i;
            \u2603 = blockPos.getZ() + i;
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    \u2603 = 5;
                    if (\u2603 == \u2603) {
                        --\u2603;
                    } else if (\u2603 == \u2603) {
                        ++\u2603;
                    }
                    if (\u2603 == \u2603) {
                        \u2603 -= 3;
                    } else if (\u2603 == \u2603) {
                        \u2603 += 3;
                    }
                    BlockHugeMushroom.EnumType enumType = BlockHugeMushroom.EnumType.byMetadata(\u2603);
                    if (this.mushroomType == Blocks.brown_mushroom_block || n < blockPos.getY() + n2) {
                        if ((\u2603 == \u2603 || \u2603 == \u2603) && (\u2603 == \u2603 || \u2603 == \u2603)) continue;
                        if (\u2603 == blockPos.getX() - (i - 1) && \u2603 == \u2603) {
                            enumType = BlockHugeMushroom.EnumType.NORTH_WEST;
                        }
                        if (\u2603 == \u2603 && \u2603 == blockPos.getZ() - (i - 1)) {
                            enumType = BlockHugeMushroom.EnumType.NORTH_WEST;
                        }
                        if (\u2603 == blockPos.getX() + (i - 1) && \u2603 == \u2603) {
                            enumType = BlockHugeMushroom.EnumType.NORTH_EAST;
                        }
                        if (\u2603 == \u2603 && \u2603 == blockPos.getZ() - (i - 1)) {
                            enumType = BlockHugeMushroom.EnumType.NORTH_EAST;
                        }
                        if (\u2603 == blockPos.getX() - (i - 1) && \u2603 == \u2603) {
                            enumType = BlockHugeMushroom.EnumType.SOUTH_WEST;
                        }
                        if (\u2603 == \u2603 && \u2603 == blockPos.getZ() + (i - 1)) {
                            enumType = BlockHugeMushroom.EnumType.SOUTH_WEST;
                        }
                        if (\u2603 == blockPos.getX() + (i - 1) && \u2603 == \u2603) {
                            enumType = BlockHugeMushroom.EnumType.SOUTH_EAST;
                        }
                        if (\u2603 == \u2603 && \u2603 == blockPos.getZ() + (i - 1)) {
                            enumType = BlockHugeMushroom.EnumType.SOUTH_EAST;
                        }
                    }
                    if (enumType == BlockHugeMushroom.EnumType.CENTER && n < blockPos.getY() + n2) {
                        enumType = BlockHugeMushroom.EnumType.ALL_INSIDE;
                    }
                    if (blockPos.getY() < blockPos.getY() + n2 - 1 && enumType == BlockHugeMushroom.EnumType.ALL_INSIDE || world2.getBlockState(\u2603 = new BlockPos(\u2603, n, \u2603)).getBlock().isFullBlock()) continue;
                    this.setBlockAndNotifyAdequately(world2, \u2603, this.mushroomType.getDefaultState().withProperty(BlockHugeMushroom.VARIANT, enumType));
                }
            }
        }
        for (n = 0; n < n2; ++n) {
            Block block = world2.getBlockState(blockPos.up(n)).getBlock();
            if (block.isFullBlock()) continue;
            this.setBlockAndNotifyAdequately(world2, blockPos.up(n), this.mushroomType.getDefaultState().withProperty(BlockHugeMushroom.VARIANT, BlockHugeMushroom.EnumType.STEM));
        }
        return true;
    }
}

