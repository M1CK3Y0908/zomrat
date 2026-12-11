/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.block.BlockFlower;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMutated;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCanopyTree;
import net.minecraft.world.gen.feature.WorldGenForest;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeGenForest
extends BiomeGenBase {
    private int field_150632_aF;
    protected static final WorldGenForest field_150629_aC = new WorldGenForest(false, true);
    protected static final WorldGenForest field_150630_aD = new WorldGenForest(false, false);
    protected static final WorldGenCanopyTree field_150631_aE = new WorldGenCanopyTree(false);

    public BiomeGenForest(int n, int n2) {
        super(n);
        this.field_150632_aF = n2;
        this.theBiomeDecorator.treesPerChunk = 10;
        this.theBiomeDecorator.grassPerChunk = 2;
        if (this.field_150632_aF == 1) {
            this.theBiomeDecorator.treesPerChunk = 6;
            this.theBiomeDecorator.flowersPerChunk = 100;
            this.theBiomeDecorator.grassPerChunk = 1;
        }
        this.setFillerBlockMetadata(5159473);
        this.setTemperatureRainfall(0.7f, 0.8f);
        if (this.field_150632_aF == 2) {
            this.field_150609_ah = 353825;
            this.color = 3175492;
            this.setTemperatureRainfall(0.6f, 0.6f);
        }
        if (this.field_150632_aF == 0) {
            this.spawnableCreatureList.add(new BiomeGenBase.SpawnListEntry(EntityWolf.class, 5, 4, 4));
        }
        if (this.field_150632_aF == 3) {
            this.theBiomeDecorator.treesPerChunk = -999;
        }
    }

    @Override
    protected BiomeGenBase func_150557_a(int n, boolean bl) {
        if (this.field_150632_aF == 2) {
            this.field_150609_ah = 353825;
            this.color = n;
            if (bl) {
                this.field_150609_ah = (this.field_150609_ah & 0xFEFEFE) >> 1;
            }
            return this;
        }
        return super.func_150557_a(n, bl);
    }

    @Override
    public WorldGenAbstractTree genBigTreeChance(Random random) {
        if (this.field_150632_aF == 3 && random.nextInt(3) > 0) {
            return field_150631_aE;
        }
        if (this.field_150632_aF == 2 || random.nextInt(5) == 0) {
            return field_150630_aD;
        }
        return this.worldGeneratorTrees;
    }

    @Override
    public BlockFlower.EnumFlowerType pickRandomFlower(Random random, BlockPos blockPos) {
        if (this.field_150632_aF == 1) {
            double d = MathHelper.clamp_double((1.0 + GRASS_COLOR_NOISE.func_151601_a((double)blockPos.getX() / 48.0, (double)blockPos.getZ() / 48.0)) / 2.0, 0.0, 0.9999);
            BlockFlower.EnumFlowerType \u26032 = BlockFlower.EnumFlowerType.values()[(int)(d * (double)BlockFlower.EnumFlowerType.values().length)];
            if (\u26032 == BlockFlower.EnumFlowerType.BLUE_ORCHID) {
                return BlockFlower.EnumFlowerType.POPPY;
            }
            return \u26032;
        }
        return super.pickRandomFlower(random, blockPos);
    }

    @Override
    public void decorate(World world, Random random2, BlockPos blockPos) {
        int n;
        if (this.field_150632_aF == 3) {
            for (n = 0; n < 4; ++n) {
                for (\u2603 = 0; \u2603 < 4; ++\u2603) {
                    Random random2;
                    WorldGenerator \u26032;
                    \u2603 = n * 4 + 1 + 8 + random2.nextInt(3);
                    \u2603 = \u2603 * 4 + 1 + 8 + random2.nextInt(3);
                    BlockPos blockPos2 = world.getHeight(blockPos.add(\u2603, 0, \u2603));
                    if (random2.nextInt(20) == 0) {
                        \u26032 = new WorldGenBigMushroom();
                        ((WorldGenBigMushroom)\u26032).generate(world, random2, blockPos2);
                        continue;
                    }
                    \u26032 = this.genBigTreeChance(random2);
                    \u26032.func_175904_e();
                    if (!\u26032.generate(world, random2, blockPos2)) continue;
                    ((WorldGenAbstractTree)\u26032).func_180711_a(world, random2, blockPos2);
                }
            }
        }
        n = random2.nextInt(5) - 3;
        if (this.field_150632_aF == 1) {
            n += 2;
        }
        block2: for (\u2603 = 0; \u2603 < n; ++\u2603) {
            \u2603 = random2.nextInt(3);
            if (\u2603 == 0) {
                DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.SYRINGA);
            } else if (\u2603 == 1) {
                DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.ROSE);
            } else if (\u2603 == 2) {
                DOUBLE_PLANT_GENERATOR.setPlantType(BlockDoublePlant.EnumPlantType.PAEONIA);
            }
            for (\u2603 = 0; \u2603 < 5; ++\u2603) {
                \u2603 = random2.nextInt(16) + 8;
                \u2603 = random2.nextInt(16) + 8;
                \u2603 = random2.nextInt(world.getHeight(blockPos.add(\u2603, 0, \u2603)).getY() + 32);
                if (DOUBLE_PLANT_GENERATOR.generate(world, random2, new BlockPos(blockPos.getX() + \u2603, \u2603, blockPos.getZ() + \u2603))) continue block2;
            }
        }
        super.decorate(world, random2, blockPos);
    }

    @Override
    public int getGrassColorAtPos(BlockPos blockPos) {
        int n = super.getGrassColorAtPos(blockPos);
        if (this.field_150632_aF == 3) {
            return (n & 0xFEFEFE) + 2634762 >> 1;
        }
        return n;
    }

    @Override
    protected BiomeGenBase createMutatedBiome(int n2) {
        int n2;
        if (this.biomeID == BiomeGenBase.forest.biomeID) {
            BiomeGenForest biomeGenForest = new BiomeGenForest(n2, 1);
            biomeGenForest.setHeight(new BiomeGenBase.Height(this.minHeight, this.maxHeight + 0.2f));
            biomeGenForest.setBiomeName("Flower Forest");
            biomeGenForest.func_150557_a(6976549, true);
            biomeGenForest.setFillerBlockMetadata(8233509);
            return biomeGenForest;
        }
        if (this.biomeID == BiomeGenBase.birchForest.biomeID || this.biomeID == BiomeGenBase.birchForestHills.biomeID) {
            return new BiomeGenMutated(n2, this){

                @Override
                public WorldGenAbstractTree genBigTreeChance(Random random) {
                    if (random.nextBoolean()) {
                        return field_150629_aC;
                    }
                    return field_150630_aD;
                }
            };
        }
        return new BiomeGenMutated(n2, this){

            @Override
            public void decorate(World world, Random random, BlockPos blockPos) {
                this.baseBiome.decorate(world, random, blockPos);
            }
        };
    }
}

