/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.structure.MapGenStructureData;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;

public abstract class MapGenStructure
extends MapGenBase {
    private MapGenStructureData structureData;
    protected Map<Long, StructureStart> structureMap = Maps.newHashMap();

    public abstract String getStructureName();

    @Override
    protected final void recursiveGenerate(World world, final int n, final int n2, int n3, int n4, ChunkPrimer chunkPrimer) {
        this.initializeStructureData(world);
        if (this.structureMap.containsKey(ChunkCoordIntPair.chunkXZ2Int(n, n2))) {
            return;
        }
        this.rand.nextInt();
        try {
            if (this.canSpawnStructureAtCoords(n, n2)) {
                StructureStart structureStart = this.getStructureStart(n, n2);
                this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(n, n2), structureStart);
                this.setStructureStart(n, n2, structureStart);
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception preparing structure feature");
            CrashReportCategory \u26032 = crashReport.makeCategory("Feature being prepared");
            \u26032.addCrashSectionCallable("Is feature chunk", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return MapGenStructure.this.canSpawnStructureAtCoords(n, n2) ? "True" : "False";
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            \u26032.addCrashSection("Chunk location", String.format("%d,%d", n, n2));
            \u26032.addCrashSectionCallable("Chunk pos hash", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return String.valueOf(ChunkCoordIntPair.chunkXZ2Int(n, n2));
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            \u26032.addCrashSectionCallable("Structure type", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return MapGenStructure.this.getClass().getCanonicalName();
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException(crashReport);
        }
    }

    public boolean generateStructure(World world, Random random, ChunkCoordIntPair chunkCoordIntPair) {
        this.initializeStructureData(world);
        int n = (chunkCoordIntPair.chunkXPos << 4) + 8;
        \u2603 = (chunkCoordIntPair.chunkZPos << 4) + 8;
        boolean \u26032 = false;
        for (StructureStart structureStart : this.structureMap.values()) {
            if (!structureStart.isSizeableStructure() || !structureStart.func_175788_a(chunkCoordIntPair) || !structureStart.getBoundingBox().intersectsWith(n, \u2603, n + 15, \u2603 + 15)) continue;
            structureStart.generateStructure(world, random, new StructureBoundingBox(n, \u2603, n + 15, \u2603 + 15));
            structureStart.func_175787_b(chunkCoordIntPair);
            \u26032 = true;
            this.setStructureStart(structureStart.getChunkPosX(), structureStart.getChunkPosZ(), structureStart);
        }
        return \u26032;
    }

    public boolean func_175795_b(BlockPos blockPos) {
        this.initializeStructureData(this.worldObj);
        return this.func_175797_c(blockPos) != null;
    }

    protected StructureStart func_175797_c(BlockPos blockPos) {
        for (StructureStart structureStart : this.structureMap.values()) {
            if (!structureStart.isSizeableStructure() || !structureStart.getBoundingBox().isVecInside(blockPos)) continue;
            for (StructureComponent structureComponent : structureStart.getComponents()) {
                if (!structureComponent.getBoundingBox().isVecInside(blockPos)) continue;
                return structureStart;
            }
        }
        return null;
    }

    public boolean isPositionInStructure(World world, BlockPos blockPos) {
        this.initializeStructureData(world);
        for (StructureStart structureStart : this.structureMap.values()) {
            if (!structureStart.isSizeableStructure() || !structureStart.getBoundingBox().isVecInside(blockPos)) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - void declaration
     */
    public BlockPos getClosestStrongholdPos(World world, BlockPos blockPos) {
        this.worldObj = world;
        this.initializeStructureData(world);
        this.rand.setSeed(world.getSeed());
        long l = this.rand.nextLong();
        long l2 = this.rand.nextLong();
        \u2603 = (long)(blockPos.getX() >> 4) * l;
        \u2603 = (long)(blockPos.getZ() >> 4) * l2;
        this.rand.setSeed(\u2603 ^ \u2603 ^ world.getSeed());
        this.recursiveGenerate(world, blockPos.getX() >> 4, blockPos.getZ() >> 4, 0, 0, null);
        double \u26032 = Double.MAX_VALUE;
        BlockPos \u26033 = null;
        for (StructureStart structureStart : this.structureMap.values()) {
            BlockPos blockPos2;
            double d;
            if (!structureStart.isSizeableStructure() || !((d = (blockPos2 = ((StructureComponent)(\u2603 = structureStart.getComponents().get(0))).getBoundingBoxCenter()).distanceSq(blockPos)) < \u26032)) continue;
            \u26032 = d;
            \u26033 = blockPos2;
        }
        if (\u26033 != null) {
            return \u26033;
        }
        List<BlockPos> \u26035 = this.getCoordList();
        if (\u26035 != null) {
            void var15_12;
            Object var15_11 = null;
            for (BlockPos blockPos2 : \u26035) {
                double d = blockPos2.distanceSq(blockPos);
                if (!(d < \u26032)) continue;
                \u26032 = d;
                BlockPos blockPos3 = blockPos2;
            }
            return var15_12;
        }
        return null;
    }

    protected List<BlockPos> getCoordList() {
        return null;
    }

    private void initializeStructureData(World world) {
        if (this.structureData == null) {
            this.structureData = (MapGenStructureData)world.loadItemData(MapGenStructureData.class, this.getStructureName());
            if (this.structureData == null) {
                this.structureData = new MapGenStructureData(this.getStructureName());
                world.setItemData(this.getStructureName(), this.structureData);
            } else {
                NBTTagCompound nBTTagCompound = this.structureData.getTagCompound();
                for (String string : nBTTagCompound.getKeySet()) {
                    NBTBase nBTBase = nBTTagCompound.getTag(string);
                    if (nBTBase.getId() != 10 || !(\u2603 = (NBTTagCompound)nBTBase).hasKey("ChunkX") || !\u2603.hasKey("ChunkZ")) continue;
                    int \u26032 = \u2603.getInteger("ChunkX");
                    int \u26033 = \u2603.getInteger("ChunkZ");
                    StructureStart \u26034 = MapGenStructureIO.getStructureStart(\u2603, world);
                    if (\u26034 == null) continue;
                    this.structureMap.put(ChunkCoordIntPair.chunkXZ2Int(\u26032, \u26033), \u26034);
                }
            }
        }
    }

    private void setStructureStart(int n, int n2, StructureStart structureStart) {
        this.structureData.writeInstance(structureStart.writeStructureComponentsToNBT(n, n2), n, n2);
        this.structureData.markDirty();
    }

    protected abstract boolean canSpawnStructureAtCoords(int var1, int var2);

    protected abstract StructureStart getStructureStart(int var1, int var2);
}

