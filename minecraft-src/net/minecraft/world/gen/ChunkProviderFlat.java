/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.Vec3i;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraft.world.gen.structure.StructureOceanMonument;

public class ChunkProviderFlat
implements IChunkProvider {
    private World worldObj;
    private Random random;
    private final IBlockState[] cachedBlockIDs = new IBlockState[256];
    private final FlatGeneratorInfo flatWorldGenInfo;
    private final List<MapGenStructure> structureGenerators = Lists.newArrayList();
    private final boolean hasDecoration;
    private final boolean hasDungeons;
    private WorldGenLakes waterLakeGenerator;
    private WorldGenLakes lavaLakeGenerator;

    public ChunkProviderFlat(World world, long l, boolean bl, String string) {
        this.worldObj = world;
        this.random = new Random(l);
        this.flatWorldGenInfo = FlatGeneratorInfo.createFlatGeneratorFromString(string);
        if (bl) {
            Map<String, Map<String, String>> map = this.flatWorldGenInfo.getWorldFeatures();
            if (map.containsKey("village")) {
                Map<String, String> map2 = map.get("village");
                if (!map2.containsKey("size")) {
                    map2.put("size", "1");
                }
                this.structureGenerators.add(new MapGenVillage(map2));
            }
            if (map.containsKey("biome_1")) {
                this.structureGenerators.add(new MapGenScatteredFeature(map.get("biome_1")));
            }
            if (map.containsKey("mineshaft")) {
                this.structureGenerators.add(new MapGenMineshaft(map.get("mineshaft")));
            }
            if (map.containsKey("stronghold")) {
                this.structureGenerators.add(new MapGenStronghold(map.get("stronghold")));
            }
            if (map.containsKey("oceanmonument")) {
                this.structureGenerators.add(new StructureOceanMonument(map.get("oceanmonument")));
            }
        }
        if (this.flatWorldGenInfo.getWorldFeatures().containsKey("lake")) {
            this.waterLakeGenerator = new WorldGenLakes(Blocks.water);
        }
        if (this.flatWorldGenInfo.getWorldFeatures().containsKey("lava_lake")) {
            this.lavaLakeGenerator = new WorldGenLakes(Blocks.lava);
        }
        this.hasDungeons = this.flatWorldGenInfo.getWorldFeatures().containsKey("dungeon");
        int n = 0;
        \u26033 = 0;
        boolean \u26032 = true;
        for (FlatLayerInfo flatLayerInfo2 : this.flatWorldGenInfo.getFlatLayers()) {
            FlatLayerInfo flatLayerInfo2;
            for (int i = flatLayerInfo2.getMinY(); i < flatLayerInfo2.getMinY() + flatLayerInfo2.getLayerCount(); ++i) {
                IBlockState iBlockState = flatLayerInfo2.getLayerMaterial();
                if (iBlockState.getBlock() == Blocks.air) continue;
                \u26032 = false;
                this.cachedBlockIDs[i] = iBlockState;
            }
            if (flatLayerInfo2.getLayerMaterial().getBlock() == Blocks.air) {
                \u26033 += flatLayerInfo2.getLayerCount();
                continue;
            }
            n += flatLayerInfo2.getLayerCount() + \u26033;
            int \u26033 = 0;
        }
        world.setSeaLevel(n);
        this.hasDecoration = \u26032 ? false : this.flatWorldGenInfo.getWorldFeatures().containsKey("decoration");
    }

    @Override
    public Chunk provideChunk(int n, int n2) {
        ChunkPrimer chunkPrimer = new ChunkPrimer();
        for (int i = 0; i < this.cachedBlockIDs.length; ++i) {
            IBlockState iBlockState = this.cachedBlockIDs[i];
            if (iBlockState == null) continue;
            for (int j = 0; j < 16; ++j) {
                for (i = 0; i < 16; ++i) {
                    chunkPrimer.setBlockState(j, i, i, iBlockState);
                }
            }
        }
        for (MapGenBase mapGenBase : this.structureGenerators) {
            mapGenBase.generate(this, this.worldObj, n, n2, chunkPrimer);
        }
        Chunk chunk = new Chunk(this.worldObj, chunkPrimer, n, n2);
        BiomeGenBase[] biomeGenBaseArray = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(null, n * 16, n2 * 16, 16, 16);
        byte[] \u26034 = chunk.getBiomeArray();
        for (int i = 0; i < \u26034.length; ++i) {
            \u26034[i] = (byte)biomeGenBaseArray[i].biomeID;
        }
        chunk.generateSkylightMap();
        return chunk;
    }

    @Override
    public boolean chunkExists(int n, int n2) {
        return true;
    }

    @Override
    public void populate(IChunkProvider iChunkProvider, int n, int n2) {
        \u2603 = n * 16;
        \u2603 = n2 * 16;
        BlockPos blockPos = new BlockPos(\u2603, 0, \u2603);
        BiomeGenBase \u26032 = this.worldObj.getBiomeGenForCoords(new BlockPos(\u2603 + 16, 0, \u2603 + 16));
        boolean \u26033 = false;
        this.random.setSeed(this.worldObj.getSeed());
        long \u26034 = this.random.nextLong() / 2L * 2L + 1L;
        long \u26035 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed((long)n * \u26034 + (long)n2 * \u26035 ^ this.worldObj.getSeed());
        ChunkCoordIntPair \u26036 = new ChunkCoordIntPair(n, n2);
        Object \u26037 = this.structureGenerators.iterator();
        while (\u26037.hasNext()) {
            MapGenStructure mapGenStructure = \u26037.next();
            boolean \u26038 = mapGenStructure.generateStructure(this.worldObj, this.random, \u26036);
            if (!(mapGenStructure instanceof MapGenVillage)) continue;
            \u26033 |= \u26038;
        }
        if (this.waterLakeGenerator != null && !\u26033 && this.random.nextInt(4) == 0) {
            this.waterLakeGenerator.generate(this.worldObj, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
        }
        if (!(this.lavaLakeGenerator == null || \u26033 || this.random.nextInt(8) != 0 || ((Vec3i)(\u26037 = blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(this.random.nextInt(248) + 8), this.random.nextInt(16) + 8))).getY() >= this.worldObj.getSeaLevel() && this.random.nextInt(10) != 0)) {
            this.lavaLakeGenerator.generate(this.worldObj, this.random, (BlockPos)\u26037);
        }
        if (this.hasDungeons) {
            for (int i = 0; i < 8; ++i) {
                new WorldGenDungeons().generate(this.worldObj, this.random, blockPos.add(this.random.nextInt(16) + 8, this.random.nextInt(256), this.random.nextInt(16) + 8));
            }
        }
        if (this.hasDecoration) {
            \u26032.decorate(this.worldObj, this.random, blockPos);
        }
    }

    @Override
    public boolean populateChunk(IChunkProvider iChunkProvider, Chunk chunk, int n, int n2) {
        return false;
    }

    @Override
    public boolean saveChunks(boolean bl, IProgressUpdate iProgressUpdate) {
        return true;
    }

    @Override
    public void saveExtraData() {
    }

    @Override
    public boolean unloadQueuedChunks() {
        return false;
    }

    @Override
    public boolean canSave() {
        return true;
    }

    @Override
    public String makeString() {
        return "FlatLevelSource";
    }

    @Override
    public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
        BiomeGenBase biomeGenBase = this.worldObj.getBiomeGenForCoords(blockPos);
        return biomeGenBase.getSpawnableList(enumCreatureType);
    }

    @Override
    public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
        if ("Stronghold".equals(string)) {
            for (MapGenStructure mapGenStructure : this.structureGenerators) {
                if (!(mapGenStructure instanceof MapGenStronghold)) continue;
                return mapGenStructure.getClosestStrongholdPos(world, blockPos);
            }
        }
        return null;
    }

    @Override
    public int getLoadedChunkCount() {
        return 0;
    }

    @Override
    public void recreateStructures(Chunk chunk, int n, int n2) {
        for (MapGenStructure mapGenStructure : this.structureGenerators) {
            mapGenStructure.generate(this, this.worldObj, n, n2, null);
        }
    }

    @Override
    public Chunk provideChunk(BlockPos blockPos) {
        return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

