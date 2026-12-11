/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenLakes
extends WorldGenerator {
    private Block block;

    public WorldGenLakes(Block block) {
        this.block = block;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        Object object;
        int n;
        blockPos = blockPos.add(-8, 0, -8);
        while (blockPos.getY() > 5 && world.isAirBlock(blockPos)) {
            blockPos = blockPos.down();
        }
        if (blockPos.getY() <= 4) {
            return false;
        }
        blockPos = blockPos.down(4);
        boolean[] blArray = new boolean[2048];
        int \u26032 = random.nextInt(4) + 4;
        for (n = 0; n < \u26032; ++n) {
            double d = random.nextDouble() * 6.0 + 3.0;
            \u2603 = random.nextDouble() * 4.0 + 2.0;
            \u2603 = random.nextDouble() * 6.0 + 3.0;
            \u2603 = random.nextDouble() * (16.0 - d - 2.0) + 1.0 + d / 2.0;
            \u2603 = random.nextDouble() * (8.0 - \u2603 - 4.0) + 2.0 + \u2603 / 2.0;
            \u2603 = random.nextDouble() * (16.0 - \u2603 - 2.0) + 1.0 + \u2603 / 2.0;
            for (int i = 1; i < 15; ++i) {
                for (\u2603 = 1; \u2603 < 15; ++\u2603) {
                    for (\u2603 = 1; \u2603 < 7; ++\u2603) {
                        double d2 = ((double)i - \u2603) / (d / 2.0);
                        \u2603 = ((double)\u2603 - \u2603) / (\u2603 / 2.0);
                        \u2603 = ((double)\u2603 - \u2603) / (\u2603 / 2.0);
                        \u2603 = d2 * d2 + \u2603 * \u2603 + \u2603 * \u2603;
                        if (!(\u2603 < 1.0)) continue;
                        blArray[(i * 16 + \u2603) * 8 + \u2603] = true;
                    }
                }
            }
        }
        for (n = 0; n < 16; ++n) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                for (\u2603 = 0; \u2603 < 8; ++\u2603) {
                    boolean bl = \u2603 = !blArray[(n * 16 + \u2603) * 8 + \u2603] && (n < 15 && blArray[((n + 1) * 16 + \u2603) * 8 + \u2603] || n > 0 && blArray[((n - 1) * 16 + \u2603) * 8 + \u2603] || \u2603 < 15 && blArray[(n * 16 + (\u2603 + 1)) * 8 + \u2603] || \u2603 > 0 && blArray[(n * 16 + (\u2603 - 1)) * 8 + \u2603] || \u2603 < 7 && blArray[(n * 16 + \u2603) * 8 + (\u2603 + 1)] || \u2603 > 0 && blArray[(n * 16 + \u2603) * 8 + (\u2603 - 1)]);
                    if (!\u2603) continue;
                    object = world.getBlockState(blockPos.add(n, \u2603, \u2603)).getBlock().getMaterial();
                    if (\u2603 >= 4 && ((Material)object).isLiquid()) {
                        return false;
                    }
                    if (\u2603 >= 4 || ((Material)object).isSolid() || world.getBlockState(blockPos.add(n, \u2603, \u2603)).getBlock() == this.block) continue;
                    return false;
                }
            }
        }
        for (n = 0; n < 16; ++n) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                for (\u2603 = 0; \u2603 < 8; ++\u2603) {
                    if (!blArray[(n * 16 + \u2603) * 8 + \u2603]) continue;
                    world.setBlockState(blockPos.add(n, \u2603, \u2603), \u2603 >= 4 ? Blocks.air.getDefaultState() : this.block.getDefaultState(), 2);
                }
            }
        }
        for (n = 0; n < 16; ++n) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                for (\u2603 = 4; \u2603 < 8; ++\u2603) {
                    if (!blArray[(n * 16 + \u2603) * 8 + \u2603] || world.getBlockState(\u2603 = blockPos.add(n, \u2603 - 1, \u2603)).getBlock() != Blocks.dirt || world.getLightFor(EnumSkyBlock.SKY, blockPos.add(n, \u2603, \u2603)) <= 0) continue;
                    object = world.getBiomeGenForCoords(\u2603);
                    if (((BiomeGenBase)object).topBlock.getBlock() == Blocks.mycelium) {
                        world.setBlockState(\u2603, Blocks.mycelium.getDefaultState(), 2);
                        continue;
                    }
                    world.setBlockState(\u2603, Blocks.grass.getDefaultState(), 2);
                }
            }
        }
        if (this.block.getMaterial() == Material.lava) {
            for (n = 0; n < 16; ++n) {
                for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                    for (\u2603 = 0; \u2603 < 8; ++\u2603) {
                        boolean bl = \u2603 = !blArray[(n * 16 + \u2603) * 8 + \u2603] && (n < 15 && blArray[((n + 1) * 16 + \u2603) * 8 + \u2603] || n > 0 && blArray[((n - 1) * 16 + \u2603) * 8 + \u2603] || \u2603 < 15 && blArray[(n * 16 + (\u2603 + 1)) * 8 + \u2603] || \u2603 > 0 && blArray[(n * 16 + (\u2603 - 1)) * 8 + \u2603] || \u2603 < 7 && blArray[(n * 16 + \u2603) * 8 + (\u2603 + 1)] || \u2603 > 0 && blArray[(n * 16 + \u2603) * 8 + (\u2603 - 1)]);
                        if (!\u2603 || \u2603 >= 4 && random.nextInt(2) == 0 || !world.getBlockState(blockPos.add(n, \u2603, \u2603)).getBlock().getMaterial().isSolid()) continue;
                        world.setBlockState(blockPos.add(n, \u2603, \u2603), Blocks.stone.getDefaultState(), 2);
                    }
                }
            }
        }
        if (this.block.getMaterial() == Material.water) {
            for (n = 0; n < 16; ++n) {
                for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                    \u2603 = 4;
                    if (!world.canBlockFreezeWater(blockPos.add(n, \u2603, \u2603))) continue;
                    world.setBlockState(blockPos.add(n, \u2603, \u2603), Blocks.ice.getDefaultState(), 2);
                }
            }
        }
        return true;
    }
}

