/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockStone;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.ChunkProviderSettings;
import net.minecraft.world.gen.GeneratorBushFeature;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;
import net.minecraft.world.gen.feature.WorldGenCactus;
import net.minecraft.world.gen.feature.WorldGenClay;
import net.minecraft.world.gen.feature.WorldGenDeadBush;
import net.minecraft.world.gen.feature.WorldGenFlowers;
import net.minecraft.world.gen.feature.WorldGenLiquids;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenPumpkin;
import net.minecraft.world.gen.feature.WorldGenReed;
import net.minecraft.world.gen.feature.WorldGenSand;
import net.minecraft.world.gen.feature.WorldGenWaterlily;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BiomeDecorator {
    protected World currentWorld;
    protected Random randomGenerator;
    protected BlockPos field_180294_c;
    protected ChunkProviderSettings chunkProviderSettings;
    protected WorldGenerator clayGen = new WorldGenClay(4);
    protected WorldGenerator sandGen = new WorldGenSand(Blocks.sand, 7);
    protected WorldGenerator gravelAsSandGen = new WorldGenSand(Blocks.gravel, 6);
    protected WorldGenerator dirtGen;
    protected WorldGenerator gravelGen;
    protected WorldGenerator graniteGen;
    protected WorldGenerator dioriteGen;
    protected WorldGenerator andesiteGen;
    protected WorldGenerator coalGen;
    protected WorldGenerator ironGen;
    protected WorldGenerator goldGen;
    protected WorldGenerator redstoneGen;
    protected WorldGenerator diamondGen;
    protected WorldGenerator lapisGen;
    protected WorldGenFlowers yellowFlowerGen = new WorldGenFlowers(Blocks.yellow_flower, BlockFlower.EnumFlowerType.DANDELION);
    protected WorldGenerator mushroomBrownGen = new GeneratorBushFeature(Blocks.brown_mushroom);
    protected WorldGenerator mushroomRedGen = new GeneratorBushFeature(Blocks.red_mushroom);
    protected WorldGenerator bigMushroomGen = new WorldGenBigMushroom();
    protected WorldGenerator reedGen = new WorldGenReed();
    protected WorldGenerator cactusGen = new WorldGenCactus();
    protected WorldGenerator waterlilyGen = new WorldGenWaterlily();
    protected int waterlilyPerChunk;
    protected int treesPerChunk;
    protected int flowersPerChunk = 2;
    protected int grassPerChunk = 1;
    protected int deadBushPerChunk;
    protected int mushroomsPerChunk;
    protected int reedsPerChunk;
    protected int cactiPerChunk;
    protected int sandPerChunk = 1;
    protected int sandPerChunk2 = 3;
    protected int clayPerChunk = 1;
    protected int bigMushroomsPerChunk;
    public boolean generateLakes = true;

    public void decorate(World world, Random random, BiomeGenBase biomeGenBase, BlockPos blockPos) {
        if (this.currentWorld != null) {
            throw new RuntimeException("Already decorating");
        }
        this.currentWorld = world;
        String string = world.getWorldInfo().getGeneratorOptions();
        this.chunkProviderSettings = string != null ? ChunkProviderSettings.Factory.jsonToFactory(string).func_177864_b() : ChunkProviderSettings.Factory.jsonToFactory("").func_177864_b();
        this.randomGenerator = random;
        this.field_180294_c = blockPos;
        this.dirtGen = new WorldGenMinable(Blocks.dirt.getDefaultState(), this.chunkProviderSettings.dirtSize);
        this.gravelGen = new WorldGenMinable(Blocks.gravel.getDefaultState(), this.chunkProviderSettings.gravelSize);
        this.graniteGen = new WorldGenMinable(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.GRANITE), this.chunkProviderSettings.graniteSize);
        this.dioriteGen = new WorldGenMinable(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.DIORITE), this.chunkProviderSettings.dioriteSize);
        this.andesiteGen = new WorldGenMinable(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.ANDESITE), this.chunkProviderSettings.andesiteSize);
        this.coalGen = new WorldGenMinable(Blocks.coal_ore.getDefaultState(), this.chunkProviderSettings.coalSize);
        this.ironGen = new WorldGenMinable(Blocks.iron_ore.getDefaultState(), this.chunkProviderSettings.ironSize);
        this.goldGen = new WorldGenMinable(Blocks.gold_ore.getDefaultState(), this.chunkProviderSettings.goldSize);
        this.redstoneGen = new WorldGenMinable(Blocks.redstone_ore.getDefaultState(), this.chunkProviderSettings.redstoneSize);
        this.diamondGen = new WorldGenMinable(Blocks.diamond_ore.getDefaultState(), this.chunkProviderSettings.diamondSize);
        this.lapisGen = new WorldGenMinable(Blocks.lapis_ore.getDefaultState(), this.chunkProviderSettings.lapisSize);
        this.genDecorations(biomeGenBase);
        this.currentWorld = null;
        this.randomGenerator = null;
    }

    protected void genDecorations(BiomeGenBase biomeGenBase) {
        Object \u26033;
        int n;
        int n2;
        this.generateOres();
        for (n2 = 0; n2 < this.sandPerChunk2; ++n2) {
            n = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            this.sandGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.field_180294_c.add(n, 0, \u2603)));
        }
        for (n2 = 0; n2 < this.clayPerChunk; ++n2) {
            n = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            this.clayGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.field_180294_c.add(n, 0, \u2603)));
        }
        for (n2 = 0; n2 < this.sandPerChunk; ++n2) {
            n = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            this.gravelAsSandGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getTopSolidOrLiquidBlock(this.field_180294_c.add(n, 0, \u2603)));
        }
        n2 = this.treesPerChunk;
        if (this.randomGenerator.nextInt(10) == 0) {
            ++n2;
        }
        for (n = 0; n < n2; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            WorldGenAbstractTree worldGenAbstractTree = biomeGenBase.genBigTreeChance(this.randomGenerator);
            worldGenAbstractTree.func_175904_e();
            BlockPos \u26032 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603));
            if (!worldGenAbstractTree.generate(this.currentWorld, this.randomGenerator, \u26032)) continue;
            worldGenAbstractTree.func_180711_a(this.currentWorld, this.randomGenerator, \u26032);
        }
        for (n = 0; n < this.bigMushroomsPerChunk; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            this.bigMushroomGen.generate(this.currentWorld, this.randomGenerator, this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603)));
        }
        for (n = 0; n < this.flowersPerChunk; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() + 32;
            if (\u2603 <= 0 || (\u2603 = ((BlockFlower.EnumFlowerType)(\u2603 = biomeGenBase.pickRandomFlower(this.randomGenerator, (BlockPos)(\u26033 = this.field_180294_c.add(\u2603, \u2603 = this.randomGenerator.nextInt(\u2603), \u2603))))).getBlockType().getBlock()).getMaterial() == Material.air) continue;
            this.yellowFlowerGen.setGeneratedBlock(\u2603, (BlockFlower.EnumFlowerType)\u2603);
            this.yellowFlowerGen.generate(this.currentWorld, this.randomGenerator, (BlockPos)\u26033);
        }
        for (n = 0; n < this.grassPerChunk; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2;
            if (\u2603 <= 0) continue;
            \u2603 = this.randomGenerator.nextInt(\u2603);
            biomeGenBase.getRandomWorldGenForGrass(this.randomGenerator).generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(\u2603, \u2603, \u2603));
        }
        for (n = 0; n < this.deadBushPerChunk; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2;
            if (\u2603 <= 0) continue;
            \u2603 = this.randomGenerator.nextInt(\u2603);
            new WorldGenDeadBush().generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(\u2603, \u2603, \u2603));
        }
        for (n = 0; n < this.waterlilyPerChunk; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2;
            if (\u2603 <= 0) continue;
            \u2603 = this.randomGenerator.nextInt(\u2603);
            \u26033 = this.field_180294_c.add(\u2603, \u2603, \u2603);
            while (((Vec3i)\u26033).getY() > 0 && this.currentWorld.isAirBlock((BlockPos)(\u2603 = ((BlockPos)\u26033).down()))) {
                \u26033 = \u2603;
            }
            this.waterlilyGen.generate(this.currentWorld, this.randomGenerator, (BlockPos)\u26033);
        }
        for (n = 0; n < this.mushroomsPerChunk; ++n) {
            int n3;
            if (this.randomGenerator.nextInt(4) == 0) {
                \u2603 = this.randomGenerator.nextInt(16) + 8;
                \u2603 = this.randomGenerator.nextInt(16) + 8;
                BlockPos blockPos = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603));
                this.mushroomBrownGen.generate(this.currentWorld, this.randomGenerator, blockPos);
            }
            if (this.randomGenerator.nextInt(8) != 0 || (n3 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603 = this.randomGenerator.nextInt(16) + 8, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2) <= 0) continue;
            \u2603 = this.randomGenerator.nextInt(n3);
            \u26033 = this.field_180294_c.add(\u2603, \u2603, \u2603);
            this.mushroomRedGen.generate(this.currentWorld, this.randomGenerator, (BlockPos)\u26033);
        }
        if (this.randomGenerator.nextInt(4) == 0 && (\u2603 = this.currentWorld.getHeight(this.field_180294_c.add(n = this.randomGenerator.nextInt(16) + 8, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2) > 0) {
            \u2603 = this.randomGenerator.nextInt(\u2603);
            this.mushroomBrownGen.generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(n, \u2603, \u2603));
        }
        if (this.randomGenerator.nextInt(8) == 0 && (\u2603 = this.currentWorld.getHeight(this.field_180294_c.add(n = this.randomGenerator.nextInt(16) + 8, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2) > 0) {
            \u2603 = this.randomGenerator.nextInt(\u2603);
            this.mushroomRedGen.generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(n, \u2603, \u2603));
        }
        for (n = 0; n < this.reedsPerChunk; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2;
            if (\u2603 <= 0) continue;
            \u2603 = this.randomGenerator.nextInt(\u2603);
            this.reedGen.generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(\u2603, \u2603, \u2603));
        }
        for (n = 0; n < 10; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2;
            if (\u2603 <= 0) continue;
            \u2603 = this.randomGenerator.nextInt(\u2603);
            this.reedGen.generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(\u2603, \u2603, \u2603));
        }
        if (this.randomGenerator.nextInt(32) == 0 && (\u2603 = this.currentWorld.getHeight(this.field_180294_c.add(n = this.randomGenerator.nextInt(16) + 8, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2) > 0) {
            \u2603 = this.randomGenerator.nextInt(\u2603);
            new WorldGenPumpkin().generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(n, \u2603, \u2603));
        }
        for (n = 0; n < this.cactiPerChunk; ++n) {
            \u2603 = this.randomGenerator.nextInt(16) + 8;
            \u2603 = this.currentWorld.getHeight(this.field_180294_c.add(\u2603, 0, \u2603 = this.randomGenerator.nextInt(16) + 8)).getY() * 2;
            if (\u2603 <= 0) continue;
            \u2603 = this.randomGenerator.nextInt(\u2603);
            this.cactusGen.generate(this.currentWorld, this.randomGenerator, this.field_180294_c.add(\u2603, \u2603, \u2603));
        }
        if (this.generateLakes) {
            for (n = 0; n < 50; ++n) {
                \u2603 = this.randomGenerator.nextInt(16) + 8;
                \u2603 = this.randomGenerator.nextInt(16) + 8;
                \u2603 = this.randomGenerator.nextInt(248) + 8;
                if (\u2603 <= 0) continue;
                \u2603 = this.randomGenerator.nextInt(\u2603);
                \u26033 = this.field_180294_c.add(\u2603, \u2603, \u2603);
                new WorldGenLiquids(Blocks.flowing_water).generate(this.currentWorld, this.randomGenerator, (BlockPos)\u26033);
            }
            for (n = 0; n < 20; ++n) {
                \u2603 = this.randomGenerator.nextInt(16) + 8;
                \u2603 = this.randomGenerator.nextInt(16) + 8;
                \u2603 = this.randomGenerator.nextInt(this.randomGenerator.nextInt(this.randomGenerator.nextInt(240) + 8) + 8);
                BlockPos blockPos = this.field_180294_c.add(\u2603, \u2603, \u2603);
                new WorldGenLiquids(Blocks.flowing_lava).generate(this.currentWorld, this.randomGenerator, blockPos);
            }
        }
    }

    protected void genStandardOre1(int n, WorldGenerator worldGenerator, int n2, int n3) {
        if (n3 < n2) {
            \u2603 = n2;
            n2 = n3;
            n3 = \u2603;
        } else if (n3 == n2) {
            if (n2 < 255) {
                ++n3;
            } else {
                --n2;
            }
        }
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            BlockPos blockPos = this.field_180294_c.add(this.randomGenerator.nextInt(16), this.randomGenerator.nextInt(n3 - n2) + n2, this.randomGenerator.nextInt(16));
            worldGenerator.generate(this.currentWorld, this.randomGenerator, blockPos);
        }
    }

    protected void genStandardOre2(int n, WorldGenerator worldGenerator, int n2, int n3) {
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            BlockPos blockPos = this.field_180294_c.add(this.randomGenerator.nextInt(16), this.randomGenerator.nextInt(n3) + this.randomGenerator.nextInt(n3) + n2 - n3, this.randomGenerator.nextInt(16));
            worldGenerator.generate(this.currentWorld, this.randomGenerator, blockPos);
        }
    }

    protected void generateOres() {
        this.genStandardOre1(this.chunkProviderSettings.dirtCount, this.dirtGen, this.chunkProviderSettings.dirtMinHeight, this.chunkProviderSettings.dirtMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.gravelCount, this.gravelGen, this.chunkProviderSettings.gravelMinHeight, this.chunkProviderSettings.gravelMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.dioriteCount, this.dioriteGen, this.chunkProviderSettings.dioriteMinHeight, this.chunkProviderSettings.dioriteMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.graniteCount, this.graniteGen, this.chunkProviderSettings.graniteMinHeight, this.chunkProviderSettings.graniteMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.andesiteCount, this.andesiteGen, this.chunkProviderSettings.andesiteMinHeight, this.chunkProviderSettings.andesiteMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.coalCount, this.coalGen, this.chunkProviderSettings.coalMinHeight, this.chunkProviderSettings.coalMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.ironCount, this.ironGen, this.chunkProviderSettings.ironMinHeight, this.chunkProviderSettings.ironMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.goldCount, this.goldGen, this.chunkProviderSettings.goldMinHeight, this.chunkProviderSettings.goldMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.redstoneCount, this.redstoneGen, this.chunkProviderSettings.redstoneMinHeight, this.chunkProviderSettings.redstoneMaxHeight);
        this.genStandardOre1(this.chunkProviderSettings.diamondCount, this.diamondGen, this.chunkProviderSettings.diamondMinHeight, this.chunkProviderSettings.diamondMaxHeight);
        this.genStandardOre2(this.chunkProviderSettings.lapisCount, this.lapisGen, this.chunkProviderSettings.lapisCenterHeight, this.chunkProviderSettings.lapisSpread);
    }
}

