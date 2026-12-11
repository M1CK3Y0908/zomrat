/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderDebug
implements IChunkProvider {
    private static final List<IBlockState> field_177464_a = Lists.newArrayList();
    private static final int field_177462_b;
    private static final int field_181039_c;
    private final World world;

    public ChunkProviderDebug(World world) {
        this.world = world;
    }

    @Override
    public Chunk provideChunk(int n, int n2) {
        ChunkPrimer chunkPrimer = new ChunkPrimer();
        for (int i = 0; i < 16; ++i) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                \u2603 = n * 16 + i;
                i = n2 * 16 + \u2603;
                chunkPrimer.setBlockState(i, 60, \u2603, Blocks.barrier.getDefaultState());
                IBlockState iBlockState = ChunkProviderDebug.func_177461_b(\u2603, i);
                if (iBlockState == null) continue;
                chunkPrimer.setBlockState(i, 70, \u2603, iBlockState);
            }
        }
        Chunk \u26032 = new Chunk(this.world, chunkPrimer, n, n2);
        \u26032.generateSkylightMap();
        BiomeGenBase[] \u26033 = this.world.getWorldChunkManager().loadBlockGeneratorData(null, n * 16, n2 * 16, 16, 16);
        byte[] \u26034 = \u26032.getBiomeArray();
        for (int i = 0; i < \u26034.length; ++i) {
            \u26034[i] = (byte)\u26033[i].biomeID;
        }
        \u26032.generateSkylightMap();
        return \u26032;
    }

    public static IBlockState func_177461_b(int n, int n2) {
        IBlockState iBlockState = null;
        if (n > 0 && n2 > 0 && n % 2 != 0 && n2 % 2 != 0 && (n /= 2) <= field_177462_b && (n2 /= 2) <= field_181039_c && (\u2603 = MathHelper.abs_int(n * field_177462_b + n2)) < field_177464_a.size()) {
            iBlockState = field_177464_a.get(\u2603);
        }
        return iBlockState;
    }

    @Override
    public boolean chunkExists(int n, int n2) {
        return true;
    }

    @Override
    public void populate(IChunkProvider iChunkProvider, int n, int n2) {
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
        return "DebugLevelSource";
    }

    @Override
    public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType enumCreatureType, BlockPos blockPos) {
        BiomeGenBase biomeGenBase = this.world.getBiomeGenForCoords(blockPos);
        return biomeGenBase.getSpawnableList(enumCreatureType);
    }

    @Override
    public BlockPos getStrongholdGen(World world, String string, BlockPos blockPos) {
        return null;
    }

    @Override
    public int getLoadedChunkCount() {
        return 0;
    }

    @Override
    public void recreateStructures(Chunk chunk, int n, int n2) {
    }

    @Override
    public Chunk provideChunk(BlockPos blockPos) {
        return this.provideChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    static {
        for (Block block : Block.blockRegistry) {
            field_177464_a.addAll((Collection<IBlockState>)block.getBlockState().getValidStates());
        }
        field_177462_b = MathHelper.ceiling_float_int(MathHelper.sqrt_float(field_177464_a.size()));
        field_181039_c = MathHelper.ceiling_float_int((float)field_177464_a.size() / (float)field_177462_b);
    }
}

