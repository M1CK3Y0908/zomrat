/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.ComponentScatteredFeaturePieces;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;

public class MapGenScatteredFeature
extends MapGenStructure {
    private static final List<BiomeGenBase> biomelist = Arrays.asList(BiomeGenBase.desert, BiomeGenBase.desertHills, BiomeGenBase.jungle, BiomeGenBase.jungleHills, BiomeGenBase.swampland);
    private List<BiomeGenBase.SpawnListEntry> scatteredFeatureSpawnList = Lists.newArrayList();
    private int maxDistanceBetweenScatteredFeatures = 32;
    private int minDistanceBetweenScatteredFeatures = 8;

    public MapGenScatteredFeature() {
        this.scatteredFeatureSpawnList.add(new BiomeGenBase.SpawnListEntry(EntityWitch.class, 1, 1, 1));
    }

    public MapGenScatteredFeature(Map<String, String> map) {
        this();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (!entry.getKey().equals("distance")) continue;
            this.maxDistanceBetweenScatteredFeatures = MathHelper.parseIntWithDefaultAndMax(entry.getValue(), this.maxDistanceBetweenScatteredFeatures, this.minDistanceBetweenScatteredFeatures + 1);
        }
    }

    @Override
    public String getStructureName() {
        return "Temple";
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int \u260322, int n) {
        int n2;
        \u2603 = \u260322;
        n2 = n;
        if (\u260322 < 0) {
            \u260322 -= this.maxDistanceBetweenScatteredFeatures - 1;
        }
        if (n < 0) {
            n -= this.maxDistanceBetweenScatteredFeatures - 1;
        }
        \u2603 = \u260322 / this.maxDistanceBetweenScatteredFeatures;
        \u2603 = n / this.maxDistanceBetweenScatteredFeatures;
        Random random = this.worldObj.setRandomSeed(\u2603, \u2603, 14357617);
        \u2603 *= this.maxDistanceBetweenScatteredFeatures;
        \u2603 *= this.maxDistanceBetweenScatteredFeatures;
        int \u260322 = \u2603;
        n = n2;
        if (\u260322 == (\u2603 += random.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures)) && n == (\u2603 += random.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures))) {
            BiomeGenBase biomeGenBase = this.worldObj.getWorldChunkManager().getBiomeGenerator(new BlockPos(\u260322 * 16 + 8, 0, n * 16 + 8));
            if (biomeGenBase == null) {
                return false;
            }
            for (BiomeGenBase biomeGenBase2 : biomelist) {
                if (biomeGenBase != biomeGenBase2) continue;
                return true;
            }
        }
        return false;
    }

    @Override
    protected StructureStart getStructureStart(int n, int n2) {
        return new Start(this.worldObj, this.rand, n, n2);
    }

    public boolean func_175798_a(BlockPos blockPos) {
        StructureStart structureStart = this.func_175797_c(blockPos);
        if (structureStart == null || !(structureStart instanceof Start) || structureStart.components.isEmpty()) {
            return false;
        }
        StructureComponent \u26032 = structureStart.components.getFirst();
        return \u26032 instanceof ComponentScatteredFeaturePieces.SwampHut;
    }

    public List<BiomeGenBase.SpawnListEntry> getScatteredFeatureSpawnList() {
        return this.scatteredFeatureSpawnList;
    }

    public static class Start
    extends StructureStart {
        public Start() {
        }

        public Start(World world, Random random, int n, int n2) {
            super(n, n2);
            BiomeGenBase biomeGenBase = world.getBiomeGenForCoords(new BlockPos(n * 16 + 8, 0, n2 * 16 + 8));
            if (biomeGenBase == BiomeGenBase.jungle || biomeGenBase == BiomeGenBase.jungleHills) {
                ComponentScatteredFeaturePieces.JunglePyramid junglePyramid = new ComponentScatteredFeaturePieces.JunglePyramid(random, n * 16, n2 * 16);
                this.components.add(junglePyramid);
            } else if (biomeGenBase == BiomeGenBase.swampland) {
                ComponentScatteredFeaturePieces.SwampHut swampHut = new ComponentScatteredFeaturePieces.SwampHut(random, n * 16, n2 * 16);
                this.components.add(swampHut);
            } else if (biomeGenBase == BiomeGenBase.desert || biomeGenBase == BiomeGenBase.desertHills) {
                ComponentScatteredFeaturePieces.DesertPyramid desertPyramid = new ComponentScatteredFeaturePieces.DesertPyramid(random, n * 16, n2 * 16);
                this.components.add(desertPyramid);
            }
            this.updateBoundingBox();
        }
    }
}

