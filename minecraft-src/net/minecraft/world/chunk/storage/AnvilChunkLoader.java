/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world.chunk.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.chunk.storage.RegionFileCache;
import net.minecraft.world.storage.IThreadedFileIO;
import net.minecraft.world.storage.ThreadedFileIOBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkLoader
implements IChunkLoader,
IThreadedFileIO {
    private static final Logger logger = LogManager.getLogger();
    private Map<ChunkCoordIntPair, NBTTagCompound> chunksToRemove = new ConcurrentHashMap<ChunkCoordIntPair, NBTTagCompound>();
    private Set<ChunkCoordIntPair> pendingAnvilChunksCoordinates = Collections.newSetFromMap(new ConcurrentHashMap());
    private final File chunkSaveLocation;
    private boolean field_183014_e = false;

    public AnvilChunkLoader(File file) {
        this.chunkSaveLocation = file;
    }

    @Override
    public Chunk loadChunk(World world2, int n, int n2) throws IOException {
        World world2;
        ChunkCoordIntPair chunkCoordIntPair = new ChunkCoordIntPair(n, n2);
        NBTTagCompound \u26032 = this.chunksToRemove.get(chunkCoordIntPair);
        if (\u26032 == null) {
            DataInputStream dataInputStream = RegionFileCache.getChunkInputStream(this.chunkSaveLocation, n, n2);
            if (dataInputStream != null) {
                \u26032 = CompressedStreamTools.read(dataInputStream);
            } else {
                return null;
            }
        }
        return this.checkedReadChunkFromNBT(world2, n, n2, \u26032);
    }

    protected Chunk checkedReadChunkFromNBT(World world, int n, int n2, NBTTagCompound nBTTagCompound) {
        if (!nBTTagCompound.hasKey("Level", 10)) {
            logger.error("Chunk file at " + n + "," + n2 + " is missing level data, skipping");
            return null;
        }
        \u2603 = nBTTagCompound.getCompoundTag("Level");
        if (!\u2603.hasKey("Sections", 9)) {
            logger.error("Chunk file at " + n + "," + n2 + " is missing block data, skipping");
            return null;
        }
        Chunk chunk = this.readChunkFromNBT(world, \u2603);
        if (!chunk.isAtLocation(n, n2)) {
            logger.error("Chunk file at " + n + "," + n2 + " is in the wrong location; relocating. (Expected " + n + ", " + n2 + ", got " + chunk.xPosition + ", " + chunk.zPosition + ")");
            \u2603.setInteger("xPos", n);
            \u2603.setInteger("zPos", n2);
            chunk = this.readChunkFromNBT(world, \u2603);
        }
        return chunk;
    }

    @Override
    public void saveChunk(World world, Chunk chunk) throws IOException, MinecraftException {
        world.checkSessionLock();
        try {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            \u2603 = new NBTTagCompound();
            nBTTagCompound.setTag("Level", \u2603);
            this.writeChunkToNBT(chunk, world, \u2603);
            this.addChunkToPending(chunk.getChunkCoordIntPair(), nBTTagCompound);
        }
        catch (Exception exception) {
            logger.error("Failed to save chunk", (Throwable)exception);
        }
    }

    protected void addChunkToPending(ChunkCoordIntPair chunkCoordIntPair, NBTTagCompound nBTTagCompound) {
        if (!this.pendingAnvilChunksCoordinates.contains(chunkCoordIntPair)) {
            this.chunksToRemove.put(chunkCoordIntPair, nBTTagCompound);
        }
        ThreadedFileIOBase.getThreadedIOInstance().queueIO(this);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean writeNextIO() {
        if (this.chunksToRemove.isEmpty()) {
            if (this.field_183014_e) {
                logger.info("ThreadedAnvilChunkStorage ({}): All chunks are saved", new Object[]{this.chunkSaveLocation.getName()});
            }
            return false;
        }
        ChunkCoordIntPair chunkCoordIntPair = this.chunksToRemove.keySet().iterator().next();
        try {
            this.pendingAnvilChunksCoordinates.add(chunkCoordIntPair);
            NBTTagCompound nBTTagCompound = this.chunksToRemove.remove(chunkCoordIntPair);
            if (nBTTagCompound != null) {
                try {
                    this.func_183013_b(chunkCoordIntPair, nBTTagCompound);
                }
                catch (Exception exception) {
                    logger.error("Failed to save chunk", (Throwable)exception);
                }
            }
            boolean bl = true;
            return bl;
        }
        finally {
            this.pendingAnvilChunksCoordinates.remove(chunkCoordIntPair);
        }
    }

    private void func_183013_b(ChunkCoordIntPair chunkCoordIntPair, NBTTagCompound nBTTagCompound) throws IOException {
        DataOutputStream dataOutputStream = RegionFileCache.getChunkOutputStream(this.chunkSaveLocation, chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
        CompressedStreamTools.write(nBTTagCompound, dataOutputStream);
        dataOutputStream.close();
    }

    @Override
    public void saveExtraChunkData(World world, Chunk chunk) throws IOException {
    }

    @Override
    public void chunkTick() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void saveExtraData() {
        try {
            this.field_183014_e = true;
            while (this.writeNextIO()) {
            }
        }
        finally {
            this.field_183014_e = false;
        }
    }

    private void writeChunkToNBT(Chunk chunk, World world, NBTTagCompound nBTTagCompound2) {
        nBTTagCompound2.setByte("V", (byte)1);
        nBTTagCompound2.setInteger("xPos", chunk.xPosition);
        nBTTagCompound2.setInteger("zPos", chunk.zPosition);
        nBTTagCompound2.setLong("LastUpdate", world.getTotalWorldTime());
        nBTTagCompound2.setIntArray("HeightMap", chunk.getHeightMap());
        nBTTagCompound2.setBoolean("TerrainPopulated", chunk.isTerrainPopulated());
        nBTTagCompound2.setBoolean("LightPopulated", chunk.isLightPopulated());
        nBTTagCompound2.setLong("InhabitedTime", chunk.getInhabitedTime());
        ExtendedBlockStorage[] extendedBlockStorageArray = chunk.getBlockStorageArray();
        NBTTagList \u26032 = new NBTTagList();
        boolean \u26033 = !world.provider.getHasNoSky();
        for (ExtendedBlockStorage extendedBlockStorage : extendedBlockStorageArray) {
            if (extendedBlockStorage == null) continue;
            NBTTagCompound nBTTagCompound3 = new NBTTagCompound();
            nBTTagCompound3.setByte("Y", (byte)(extendedBlockStorage.getYLocation() >> 4 & 0xFF));
            byte[] \u26034 = new byte[extendedBlockStorage.getData().length];
            NibbleArray \u26035 = new NibbleArray();
            NibbleArray \u26036 = null;
            for (int i = 0; i < extendedBlockStorage.getData().length; ++i) {
                char c = extendedBlockStorage.getData()[i];
                int \u26037 = i & 0xF;
                int \u26038 = i >> 8 & 0xF;
                int \u26039 = i >> 4 & 0xF;
                if (c >> 12 != 0) {
                    if (\u26036 == null) {
                        \u26036 = new NibbleArray();
                    }
                    \u26036.set(\u26037, \u26038, \u26039, c >> 12);
                }
                \u26034[i] = (byte)(c >> 4 & 0xFF);
                \u26035.set(\u26037, \u26038, \u26039, c & 0xF);
            }
            nBTTagCompound3.setByteArray("Blocks", \u26034);
            nBTTagCompound3.setByteArray("Data", \u26035.getData());
            if (\u26036 != null) {
                nBTTagCompound3.setByteArray("Add", \u26036.getData());
            }
            nBTTagCompound3.setByteArray("BlockLight", extendedBlockStorage.getBlocklightArray().getData());
            if (\u26033) {
                nBTTagCompound3.setByteArray("SkyLight", extendedBlockStorage.getSkylightArray().getData());
            } else {
                nBTTagCompound3.setByteArray("SkyLight", new byte[extendedBlockStorage.getBlocklightArray().getData().length]);
            }
            \u26032.appendTag(nBTTagCompound3);
        }
        nBTTagCompound2.setTag("Sections", \u26032);
        nBTTagCompound2.setByteArray("Biomes", chunk.getBiomeArray());
        chunk.setHasEntities(false);
        NBTTagList nBTTagList = new NBTTagList();
        for (int i = 0; i < chunk.getEntityLists().length; ++i) {
            for (Entity entity : chunk.getEntityLists()[i]) {
                if (!entity.writeToNBTOptional(nBTTagCompound = new NBTTagCompound())) continue;
                chunk.setHasEntities(true);
                nBTTagList.appendTag(nBTTagCompound);
            }
        }
        nBTTagCompound2.setTag("Entities", nBTTagList);
        NBTTagList \u260310 = new NBTTagList();
        for (TileEntity tileEntity : chunk.getTileEntityMap().values()) {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            tileEntity.writeToNBT(nBTTagCompound);
            \u260310.appendTag(nBTTagCompound);
        }
        nBTTagCompound2.setTag("TileEntities", \u260310);
        List<NextTickListEntry> list = world.getPendingBlockUpdates(chunk, false);
        if (list != null) {
            long l = world.getTotalWorldTime();
            NBTTagList nBTTagList2 = new NBTTagList();
            for (NextTickListEntry nextTickListEntry : list) {
                NBTTagCompound nBTTagCompound4 = new NBTTagCompound();
                ResourceLocation \u260312 = (ResourceLocation)Block.blockRegistry.getNameForObject(nextTickListEntry.getBlock());
                nBTTagCompound4.setString("i", \u260312 == null ? "" : \u260312.toString());
                nBTTagCompound4.setInteger("x", nextTickListEntry.position.getX());
                nBTTagCompound4.setInteger("y", nextTickListEntry.position.getY());
                nBTTagCompound4.setInteger("z", nextTickListEntry.position.getZ());
                nBTTagCompound4.setInteger("t", (int)(nextTickListEntry.scheduledTime - l));
                nBTTagCompound4.setInteger("p", nextTickListEntry.priority);
                nBTTagList2.appendTag(nBTTagCompound4);
            }
            nBTTagCompound2.setTag("TileTicks", nBTTagList2);
        }
    }

    private Chunk readChunkFromNBT(World world, NBTTagCompound nBTTagCompound2) {
        NBTTagList nBTTagList;
        NBTTagCompound nBTTagCompound2;
        Object \u260310;
        Object \u26039;
        Object \u26038;
        Object \u26037;
        int n = nBTTagCompound2.getInteger("xPos");
        \u2603 = nBTTagCompound2.getInteger("zPos");
        Chunk \u26032 = new Chunk(world, n, \u2603);
        \u26032.setHeightMap(nBTTagCompound2.getIntArray("HeightMap"));
        \u26032.setTerrainPopulated(nBTTagCompound2.getBoolean("TerrainPopulated"));
        \u26032.setLightPopulated(nBTTagCompound2.getBoolean("LightPopulated"));
        \u26032.setInhabitedTime(nBTTagCompound2.getLong("InhabitedTime"));
        NBTTagList \u26033 = nBTTagCompound2.getTagList("Sections", 10);
        \u2603 = 16;
        ExtendedBlockStorage[] \u26034 = new ExtendedBlockStorage[\u2603];
        boolean \u26035 = !world.provider.getHasNoSky();
        for (\u2603 = 0; \u2603 < \u26033.tagCount(); ++\u2603) {
            NBTTagCompound nBTTagCompound3 = \u26033.getCompoundTagAt(\u2603);
            byte \u26036 = nBTTagCompound3.getByte("Y");
            \u26037 = new ExtendedBlockStorage(\u26036 << 4, \u26035);
            \u26038 = nBTTagCompound3.getByteArray("Blocks");
            \u26039 = new NibbleArray(nBTTagCompound3.getByteArray("Data"));
            \u260310 = nBTTagCompound3.hasKey("Add", 7) ? new NibbleArray(nBTTagCompound3.getByteArray("Add")) : null;
            char[] \u260311 = new char[((byte[])\u26038).length];
            for (int i = 0; i < \u260311.length; ++i) {
                \u2603 = i & 0xF;
                \u2603 = i >> 8 & 0xF;
                \u2603 = i >> 4 & 0xF;
                \u2603 = \u260310 != null ? ((NibbleArray)\u260310).get(\u2603, \u2603, \u2603) : 0;
                \u260311[i] = (char)(\u2603 << 12 | (\u26038[i] & 0xFF) << 4 | ((NibbleArray)\u26039).get(\u2603, \u2603, \u2603));
            }
            ((ExtendedBlockStorage)\u26037).setData(\u260311);
            ((ExtendedBlockStorage)\u26037).setBlocklightArray(new NibbleArray(nBTTagCompound3.getByteArray("BlockLight")));
            if (\u26035) {
                ((ExtendedBlockStorage)\u26037).setSkylightArray(new NibbleArray(nBTTagCompound3.getByteArray("SkyLight")));
            }
            ((ExtendedBlockStorage)\u26037).removeInvalidBlocks();
            \u26034[\u26036] = \u26037;
        }
        \u26032.setStorageArrays(\u26034);
        if (nBTTagCompound2.hasKey("Biomes", 7)) {
            \u26032.setBiomeArray(nBTTagCompound2.getByteArray("Biomes"));
        }
        if ((\u2603 = nBTTagCompound2.getTagList("Entities", 10)) != null) {
            for (int i = 0; i < \u2603.tagCount(); ++i) {
                NBTTagCompound nBTTagCompound4 = \u2603.getCompoundTagAt(i);
                \u26037 = EntityList.createEntityFromNBT(nBTTagCompound4, world);
                \u26032.setHasEntities(true);
                if (\u26037 == null) continue;
                \u26032.addEntity((Entity)\u26037);
                \u26038 = \u26037;
                \u26039 = nBTTagCompound4;
                while (((NBTTagCompound)\u26039).hasKey("Riding", 10)) {
                    \u260310 = EntityList.createEntityFromNBT(((NBTTagCompound)\u26039).getCompoundTag("Riding"), world);
                    if (\u260310 != null) {
                        \u26032.addEntity((Entity)\u260310);
                        ((Entity)\u26038).mountEntity((Entity)\u260310);
                    }
                    \u26038 = \u260310;
                    \u26039 = ((NBTTagCompound)\u26039).getCompoundTag("Riding");
                }
            }
        }
        if ((nBTTagList = nBTTagCompound2.getTagList("TileEntities", 10)) != null) {
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                \u26037 = nBTTagList.getCompoundTagAt(i);
                \u26038 = TileEntity.createAndLoadEntity((NBTTagCompound)\u26037);
                if (\u26038 == null) continue;
                \u26032.addTileEntity((TileEntity)\u26038);
            }
        }
        if (nBTTagCompound2.hasKey("TileTicks", 9) && (\u2603 = nBTTagCompound2.getTagList("TileTicks", 10)) != null) {
            for (int i = 0; i < \u2603.tagCount(); ++i) {
                \u26038 = \u2603.getCompoundTagAt(i);
                \u26039 = ((NBTTagCompound)\u26038).hasKey("i", 8) ? Block.getBlockFromName(((NBTTagCompound)\u26038).getString("i")) : Block.getBlockById(((NBTTagCompound)\u26038).getInteger("i"));
                world.scheduleBlockUpdate(new BlockPos(((NBTTagCompound)\u26038).getInteger("x"), ((NBTTagCompound)\u26038).getInteger("y"), ((NBTTagCompound)\u26038).getInteger("z")), (Block)\u26039, ((NBTTagCompound)\u26038).getInteger("t"), ((NBTTagCompound)\u26038).getInteger("p"));
            }
        }
        return \u26032;
    }
}

