/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderDebug;
import net.minecraft.world.gen.ChunkProviderFlat;
import net.minecraft.world.gen.ChunkProviderGenerate;
import net.minecraft.world.gen.FlatGeneratorInfo;

public abstract class WorldProvider {
    public static final float[] moonPhaseFactors = new float[]{1.0f, 0.75f, 0.5f, 0.25f, 0.0f, 0.25f, 0.5f, 0.75f};
    protected World worldObj;
    private WorldType terrainType;
    private String generatorSettings;
    protected WorldChunkManager worldChunkMgr;
    protected boolean isHellWorld;
    protected boolean hasNoSky;
    protected final float[] lightBrightnessTable = new float[16];
    protected int dimensionId;
    private final float[] colorsSunriseSunset = new float[4];

    public final void registerWorld(World world) {
        this.worldObj = world;
        this.terrainType = world.getWorldInfo().getTerrainType();
        this.generatorSettings = world.getWorldInfo().getGeneratorOptions();
        this.registerWorldChunkManager();
        this.generateLightBrightnessTable();
    }

    protected void generateLightBrightnessTable() {
        float f = 0.0f;
        for (int i = 0; i <= 15; ++i) {
            float f2 = 1.0f - (float)i / 15.0f;
            this.lightBrightnessTable[i] = (1.0f - f2) / (f2 * 3.0f + 1.0f) * (1.0f - f) + f;
        }
    }

    protected void registerWorldChunkManager() {
        WorldType worldType = this.worldObj.getWorldInfo().getTerrainType();
        if (worldType == WorldType.FLAT) {
            FlatGeneratorInfo flatGeneratorInfo = FlatGeneratorInfo.createFlatGeneratorFromString(this.worldObj.getWorldInfo().getGeneratorOptions());
            this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenBase.getBiomeFromBiomeList(flatGeneratorInfo.getBiome(), BiomeGenBase.field_180279_ad), 0.5f);
        } else {
            this.worldChunkMgr = worldType == WorldType.DEBUG_WORLD ? new WorldChunkManagerHell(BiomeGenBase.plains, 0.0f) : new WorldChunkManager(this.worldObj);
        }
    }

    public IChunkProvider createChunkGenerator() {
        if (this.terrainType == WorldType.FLAT) {
            return new ChunkProviderFlat(this.worldObj, this.worldObj.getSeed(), this.worldObj.getWorldInfo().isMapFeaturesEnabled(), this.generatorSettings);
        }
        if (this.terrainType == WorldType.DEBUG_WORLD) {
            return new ChunkProviderDebug(this.worldObj);
        }
        if (this.terrainType == WorldType.CUSTOMIZED) {
            return new ChunkProviderGenerate(this.worldObj, this.worldObj.getSeed(), this.worldObj.getWorldInfo().isMapFeaturesEnabled(), this.generatorSettings);
        }
        return new ChunkProviderGenerate(this.worldObj, this.worldObj.getSeed(), this.worldObj.getWorldInfo().isMapFeaturesEnabled(), this.generatorSettings);
    }

    public boolean canCoordinateBeSpawn(int n, int n2) {
        return this.worldObj.getGroundAboveSeaLevel(new BlockPos(n, 0, n2)) == Blocks.grass;
    }

    public float calculateCelestialAngle(long l, float f) {
        int n = (int)(l % 24000L);
        float \u26032 = ((float)n + f) / 24000.0f - 0.25f;
        if (\u26032 < 0.0f) {
            \u26032 += 1.0f;
        }
        if (\u26032 > 1.0f) {
            \u26032 -= 1.0f;
        }
        float \u26033 = \u26032;
        \u26032 = 1.0f - (float)((Math.cos((double)\u26032 * Math.PI) + 1.0) / 2.0);
        \u26032 = \u26033 + (\u26032 - \u26033) / 3.0f;
        return \u26032;
    }

    public int getMoonPhase(long l) {
        return (int)(l / 24000L % 8L + 8L) % 8;
    }

    public boolean isSurfaceWorld() {
        return true;
    }

    public float[] calcSunriseSunsetColors(float f, float f2) {
        \u2603 = 0.4f;
        \u2603 = MathHelper.cos(f * (float)Math.PI * 2.0f) - 0.0f;
        if (\u2603 >= (\u2603 = -0.0f) - \u2603 && \u2603 <= \u2603 + \u2603) {
            \u2603 = (\u2603 - \u2603) / \u2603 * 0.5f + 0.5f;
            \u2603 = 1.0f - (1.0f - MathHelper.sin(\u2603 * (float)Math.PI)) * 0.99f;
            \u2603 *= \u2603;
            this.colorsSunriseSunset[0] = \u2603 * 0.3f + 0.7f;
            this.colorsSunriseSunset[1] = \u2603 * \u2603 * 0.7f + 0.2f;
            this.colorsSunriseSunset[2] = \u2603 * \u2603 * 0.0f + 0.2f;
            this.colorsSunriseSunset[3] = \u2603;
            return this.colorsSunriseSunset;
        }
        return null;
    }

    public Vec3 getFogColor(float f, float f2) {
        \u2603 = MathHelper.cos(f * (float)Math.PI * 2.0f) * 2.0f + 0.5f;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 = 0.7529412f;
        \u2603 = 0.84705883f;
        \u2603 = 1.0f;
        return new Vec3(\u2603 *= \u2603 * 0.94f + 0.06f, \u2603 *= \u2603 * 0.94f + 0.06f, \u2603 *= \u2603 * 0.91f + 0.09f);
    }

    public boolean canRespawnHere() {
        return true;
    }

    public static WorldProvider getProviderForDimension(int n) {
        if (n == -1) {
            return new WorldProviderHell();
        }
        if (n == 0) {
            return new WorldProviderSurface();
        }
        if (n == 1) {
            return new WorldProviderEnd();
        }
        return null;
    }

    public float getCloudHeight() {
        return 128.0f;
    }

    public boolean isSkyColored() {
        return true;
    }

    public BlockPos getSpawnCoordinate() {
        return null;
    }

    public int getAverageGroundLevel() {
        if (this.terrainType == WorldType.FLAT) {
            return 4;
        }
        return this.worldObj.getSeaLevel() + 1;
    }

    public double getVoidFogYFactor() {
        if (this.terrainType == WorldType.FLAT) {
            return 1.0;
        }
        return 0.03125;
    }

    public boolean doesXZShowFog(int n, int n2) {
        return false;
    }

    public abstract String getDimensionName();

    public abstract String getInternalNameSuffix();

    public WorldChunkManager getWorldChunkManager() {
        return this.worldChunkMgr;
    }

    public boolean doesWaterVaporize() {
        return this.isHellWorld;
    }

    public boolean getHasNoSky() {
        return this.hasNoSky;
    }

    public float[] getLightBrightnessTable() {
        return this.lightBrightnessTable;
    }

    public int getDimensionId() {
        return this.dimensionId;
    }

    public WorldBorder getWorldBorder() {
        return new WorldBorder();
    }
}

