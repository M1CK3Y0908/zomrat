/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Queues
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world.chunk;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.gen.ChunkProviderDebug;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Chunk {
    private static final Logger logger = LogManager.getLogger();
    private final ExtendedBlockStorage[] storageArrays = new ExtendedBlockStorage[16];
    private final byte[] blockBiomeArray = new byte[256];
    private final int[] precipitationHeightMap = new int[256];
    private final boolean[] updateSkylightColumns = new boolean[256];
    private boolean isChunkLoaded;
    private final World worldObj;
    private final int[] heightMap;
    public final int xPosition;
    public final int zPosition;
    private boolean isGapLightingUpdated;
    private final Map<BlockPos, TileEntity> chunkTileEntityMap = Maps.newHashMap();
    private final ClassInheritanceMultiMap<Entity>[] entityLists;
    private boolean isTerrainPopulated;
    private boolean isLightPopulated;
    private boolean field_150815_m;
    private boolean isModified;
    private boolean hasEntities;
    private long lastSaveTime;
    private int heightMapMinimum;
    private long inhabitedTime;
    private int queuedLightChecks = 4096;
    private ConcurrentLinkedQueue<BlockPos> tileEntityPosQueue = Queues.newConcurrentLinkedQueue();

    public Chunk(World world, int n, int n2) {
        this.entityLists = new ClassInheritanceMultiMap[16];
        this.worldObj = world;
        this.xPosition = n;
        this.zPosition = n2;
        this.heightMap = new int[256];
        for (\u2603 = 0; \u2603 < this.entityLists.length; ++\u2603) {
            this.entityLists[\u2603] = new ClassInheritanceMultiMap<Entity>(Entity.class);
        }
        Arrays.fill(this.precipitationHeightMap, -999);
        Arrays.fill(this.blockBiomeArray, (byte)-1);
    }

    public Chunk(World world, ChunkPrimer chunkPrimer, int n, int n2) {
        this(world, n, n2);
        \u2603 = 256;
        boolean bl = !world.provider.getHasNoSky();
        for (int i = 0; i < 16; ++i) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
                    \u2603 = i * \u2603 * 16 | \u2603 * \u2603 | \u2603;
                    IBlockState iBlockState = chunkPrimer.getBlockState(\u2603);
                    if (iBlockState.getBlock().getMaterial() == Material.air) continue;
                    int \u26032 = \u2603 >> 4;
                    if (this.storageArrays[\u26032] == null) {
                        this.storageArrays[\u26032] = new ExtendedBlockStorage(\u26032 << 4, bl);
                    }
                    this.storageArrays[\u26032].set(i, \u2603 & 0xF, \u2603, iBlockState);
                }
            }
        }
    }

    public boolean isAtLocation(int n, int n2) {
        return n == this.xPosition && n2 == this.zPosition;
    }

    public int getHeight(BlockPos blockPos) {
        return this.getHeightValue(blockPos.getX() & 0xF, blockPos.getZ() & 0xF);
    }

    public int getHeightValue(int n, int n2) {
        return this.heightMap[n2 << 4 | n];
    }

    public int getTopFilledSegment() {
        for (int i = this.storageArrays.length - 1; i >= 0; --i) {
            if (this.storageArrays[i] == null) continue;
            return this.storageArrays[i].getYLocation();
        }
        return 0;
    }

    public ExtendedBlockStorage[] getBlockStorageArray() {
        return this.storageArrays;
    }

    protected void generateHeightMap() {
        int n = this.getTopFilledSegment();
        this.heightMapMinimum = Integer.MAX_VALUE;
        for (\u2603 = 0; \u2603 < 16; ++\u2603) {
            block1: for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                this.precipitationHeightMap[\u2603 + (\u2603 << 4)] = -999;
                for (\u2603 = n + 16; \u2603 > 0; --\u2603) {
                    Block block = this.getBlock0(\u2603, \u2603 - 1, \u2603);
                    if (block.getLightOpacity() == 0) continue;
                    this.heightMap[\u2603 << 4 | \u2603] = \u2603;
                    if (\u2603 >= this.heightMapMinimum) continue block1;
                    this.heightMapMinimum = \u2603;
                    continue block1;
                }
            }
        }
        this.isModified = true;
    }

    public void generateSkylightMap() {
        int n = this.getTopFilledSegment();
        this.heightMapMinimum = Integer.MAX_VALUE;
        for (\u2603 = 0; \u2603 < 16; ++\u2603) {
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                this.precipitationHeightMap[\u2603 + (\u2603 << 4)] = -999;
                for (\u2603 = n + 16; \u2603 > 0; --\u2603) {
                    if (this.getBlockLightOpacity(\u2603, \u2603 - 1, \u2603) == 0) continue;
                    this.heightMap[\u2603 << 4 | \u2603] = \u2603;
                    if (\u2603 >= this.heightMapMinimum) break;
                    this.heightMapMinimum = \u2603;
                    break;
                }
                if (this.worldObj.provider.getHasNoSky()) continue;
                \u2603 = 15;
                \u2603 = n + 16 - 1;
                do {
                    if ((\u2603 = this.getBlockLightOpacity(\u2603, \u2603, \u2603)) == 0 && \u2603 != 15) {
                        \u2603 = 1;
                    }
                    if ((\u2603 -= \u2603) <= 0 || (\u2603 = this.storageArrays[\u2603 >> 4]) == null) continue;
                    \u2603.setExtSkylightValue(\u2603, \u2603 & 0xF, \u2603, \u2603);
                    this.worldObj.notifyLightSet(new BlockPos((this.xPosition << 4) + \u2603, \u2603, (this.zPosition << 4) + \u2603));
                } while (--\u2603 > 0 && \u2603 > 0);
            }
        }
        this.isModified = true;
    }

    private void propagateSkylightOcclusion(int n, int n2) {
        this.updateSkylightColumns[n + n2 * 16] = true;
        this.isGapLightingUpdated = true;
    }

    private void recheckGaps(boolean bl2) {
        this.worldObj.theProfiler.startSection("recheckGaps");
        if (this.worldObj.isAreaLoaded(new BlockPos(this.xPosition * 16 + 8, 0, this.zPosition * 16 + 8), 16)) {
            for (int i = 0; i < 16; ++i) {
                for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                    boolean bl2;
                    int n;
                    if (!this.updateSkylightColumns[i + \u2603 * 16]) continue;
                    this.updateSkylightColumns[i + \u2603 * 16] = false;
                    \u2603 = this.getHeightValue(i, \u2603);
                    n = this.xPosition * 16 + i;
                    \u2603 = this.zPosition * 16 + \u2603;
                    n2 = Integer.MAX_VALUE;
                    for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                        int n2 = Math.min(n2, this.worldObj.getChunksLowestHorizon(n + enumFacing.getFrontOffsetX(), \u2603 + enumFacing.getFrontOffsetZ()));
                    }
                    this.checkSkylightNeighborHeight(n, \u2603, n2);
                    for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                        this.checkSkylightNeighborHeight(n + enumFacing.getFrontOffsetX(), \u2603 + enumFacing.getFrontOffsetZ(), \u2603);
                    }
                    if (!bl2) continue;
                    this.worldObj.theProfiler.endSection();
                    return;
                }
            }
            this.isGapLightingUpdated = false;
        }
        this.worldObj.theProfiler.endSection();
    }

    private void checkSkylightNeighborHeight(int n, int n2, int n3) {
        \u2603 = this.worldObj.getHeight(new BlockPos(n, 0, n2)).getY();
        if (\u2603 > n3) {
            this.updateSkylightNeighborHeight(n, n2, n3, \u2603 + 1);
        } else if (\u2603 < n3) {
            this.updateSkylightNeighborHeight(n, n2, \u2603, n3 + 1);
        }
    }

    private void updateSkylightNeighborHeight(int n, int n2, int n3, int n4) {
        if (n4 > n3 && this.worldObj.isAreaLoaded(new BlockPos(n, 0, n2), 16)) {
            for (\u2603 = n3; \u2603 < n4; ++\u2603) {
                this.worldObj.checkLightFor(EnumSkyBlock.SKY, new BlockPos(n, \u2603, n2));
            }
            this.isModified = true;
        }
    }

    private void relightBlock(int n, int n2, int n3) {
        int n4;
        \u2603 = \u2603 = this.heightMap[n3 << 4 | n] & 0xFF;
        if (n2 > \u2603) {
            \u2603 = n2;
        }
        while (\u2603 > 0 && this.getBlockLightOpacity(n, \u2603 - 1, n3) == 0) {
            --\u2603;
        }
        if (\u2603 == \u2603) {
            return;
        }
        this.worldObj.markBlocksDirtyVertical(n + this.xPosition * 16, n3 + this.zPosition * 16, \u2603, \u2603);
        this.heightMap[n3 << 4 | n] = \u2603;
        n6 = this.xPosition * 16 + n;
        \u2603 = this.zPosition * 16 + n3;
        if (!this.worldObj.provider.getHasNoSky()) {
            int n5;
            ExtendedBlockStorage extendedBlockStorage;
            if (\u2603 < \u2603) {
                for (n5 = \u2603; n5 < \u2603; ++n5) {
                    extendedBlockStorage = this.storageArrays[n5 >> 4];
                    if (extendedBlockStorage == null) continue;
                    extendedBlockStorage.setExtSkylightValue(n, n5 & 0xF, n3, 15);
                    this.worldObj.notifyLightSet(new BlockPos((this.xPosition << 4) + n, n5, (this.zPosition << 4) + n3));
                }
            } else {
                for (n5 = \u2603; n5 < \u2603; ++n5) {
                    extendedBlockStorage = this.storageArrays[n5 >> 4];
                    if (extendedBlockStorage == null) continue;
                    extendedBlockStorage.setExtSkylightValue(n, n5 & 0xF, n3, 0);
                    this.worldObj.notifyLightSet(new BlockPos((this.xPosition << 4) + n, n5, (this.zPosition << 4) + n3));
                }
            }
            n5 = 15;
            while (\u2603 > 0 && n5 > 0) {
                if ((\u2603 = this.getBlockLightOpacity(n, --\u2603, n3)) == 0) {
                    \u2603 = 1;
                }
                if ((n5 -= \u2603) < 0) {
                    n5 = 0;
                }
                if ((\u2603 = this.storageArrays[\u2603 >> 4]) == null) continue;
                \u2603.setExtSkylightValue(n, \u2603 & 0xF, n3, n5);
            }
        }
        if ((n4 = (n5 = this.heightMap[n3 << 4 | n])) < (\u2603 = \u2603)) {
            \u2603 = \u2603;
            \u2603 = n4;
            n4 = \u2603;
        }
        if (n5 < this.heightMapMinimum) {
            this.heightMapMinimum = n5;
        }
        if (!this.worldObj.provider.getHasNoSky()) {
            int n6;
            for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                this.updateSkylightNeighborHeight(n6 + enumFacing.getFrontOffsetX(), \u2603 + enumFacing.getFrontOffsetZ(), \u2603, n4);
            }
            this.updateSkylightNeighborHeight(n6, \u2603, \u2603, n4);
        }
        this.isModified = true;
    }

    public int getBlockLightOpacity(BlockPos blockPos) {
        return this.getBlock(blockPos).getLightOpacity();
    }

    private int getBlockLightOpacity(int n, int n2, int n3) {
        return this.getBlock0(n, n2, n3).getLightOpacity();
    }

    private Block getBlock0(int n, int n2, int n3) {
        Block block = Blocks.air;
        if (n2 >= 0 && n2 >> 4 < this.storageArrays.length && (\u2603 = this.storageArrays[n2 >> 4]) != null) {
            try {
                block = \u2603.getBlockByExtId(n, n2 & 0xF, n3);
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Getting block");
                throw new ReportedException(crashReport);
            }
        }
        return block;
    }

    public Block getBlock(final int n, final int n2, final int n3) {
        try {
            return this.getBlock0(n & 0xF, n2, n3 & 0xF);
        }
        catch (ReportedException reportedException) {
            CrashReportCategory crashReportCategory = reportedException.getCrashReport().makeCategory("Block being got");
            crashReportCategory.addCrashSectionCallable("Location", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return CrashReportCategory.getCoordinateInfo(new BlockPos(Chunk.this.xPosition * 16 + n, n2, Chunk.this.zPosition * 16 + n3));
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw reportedException;
        }
    }

    public Block getBlock(final BlockPos blockPos) {
        try {
            return this.getBlock0(blockPos.getX() & 0xF, blockPos.getY(), blockPos.getZ() & 0xF);
        }
        catch (ReportedException reportedException) {
            CrashReportCategory crashReportCategory = reportedException.getCrashReport().makeCategory("Block being got");
            crashReportCategory.addCrashSectionCallable("Location", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return CrashReportCategory.getCoordinateInfo(blockPos);
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw reportedException;
        }
    }

    public IBlockState getBlockState(final BlockPos blockPos2) {
        if (this.worldObj.getWorldType() == WorldType.DEBUG_WORLD) {
            IBlockState iBlockState = null;
            if (blockPos2.getY() == 60) {
                iBlockState = Blocks.barrier.getDefaultState();
            }
            if (blockPos2.getY() == 70) {
                iBlockState = ChunkProviderDebug.func_177461_b(blockPos2.getX(), blockPos2.getZ());
            }
            return iBlockState == null ? Blocks.air.getDefaultState() : iBlockState;
        }
        try {
            BlockPos blockPos2;
            if (blockPos2.getY() >= 0 && blockPos2.getY() >> 4 < this.storageArrays.length && (\u2603 = this.storageArrays[blockPos2.getY() >> 4]) != null) {
                int n = blockPos2.getX() & 0xF;
                \u2603 = blockPos2.getY() & 0xF;
                \u2603 = blockPos2.getZ() & 0xF;
                return \u2603.get(n, \u2603, \u2603);
            }
            return Blocks.air.getDefaultState();
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Getting block state");
            CrashReportCategory \u26032 = crashReport.makeCategory("Block being got");
            \u26032.addCrashSectionCallable("Location", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return CrashReportCategory.getCoordinateInfo(blockPos2);
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException(crashReport);
        }
    }

    private int getBlockMetadata(int n, int n2, int n3) {
        if (n2 >> 4 >= this.storageArrays.length) {
            return 0;
        }
        ExtendedBlockStorage extendedBlockStorage = this.storageArrays[n2 >> 4];
        if (extendedBlockStorage != null) {
            return extendedBlockStorage.getExtBlockMetadata(n, n2 & 0xF, n3);
        }
        return 0;
    }

    public int getBlockMetadata(BlockPos blockPos) {
        return this.getBlockMetadata(blockPos.getX() & 0xF, blockPos.getY(), blockPos.getZ() & 0xF);
    }

    public IBlockState setBlockState(BlockPos blockPos, IBlockState iBlockState) {
        int n = blockPos.getX() & 0xF;
        \u2603 = blockPos.getY();
        if (\u2603 >= this.precipitationHeightMap[\u2603 = (\u2603 = blockPos.getZ() & 0xF) << 4 | n] - 1) {
            this.precipitationHeightMap[\u2603] = -999;
        }
        \u2603 = this.heightMap[\u2603];
        IBlockState \u26032 = this.getBlockState(blockPos);
        if (\u26032 == iBlockState) {
            return null;
        }
        Block \u26033 = iBlockState.getBlock();
        Block \u26034 = \u26032.getBlock();
        ExtendedBlockStorage \u26035 = this.storageArrays[\u2603 >> 4];
        boolean \u26036 = false;
        if (\u26035 == null) {
            if (\u26033 == Blocks.air) {
                return null;
            }
            ExtendedBlockStorage extendedBlockStorage = new ExtendedBlockStorage(\u2603 >> 4 << 4, !this.worldObj.provider.getHasNoSky());
            this.storageArrays[\u2603 >> 4] = extendedBlockStorage;
            \u26035 = extendedBlockStorage;
            \u26036 = \u2603 >= \u2603;
        }
        \u26035.set(n, \u2603 & 0xF, \u2603, iBlockState);
        if (\u26034 != \u26033) {
            if (!this.worldObj.isRemote) {
                \u26034.breakBlock(this.worldObj, blockPos, \u26032);
            } else if (\u26034 instanceof ITileEntityProvider) {
                this.worldObj.removeTileEntity(blockPos);
            }
        }
        if (\u26035.getBlockByExtId(n, \u2603 & 0xF, \u2603) != \u26033) {
            return null;
        }
        if (\u26036) {
            this.generateSkylightMap();
        } else {
            \u2603 = \u26033.getLightOpacity();
            \u2603 = \u26034.getLightOpacity();
            if (\u2603 > 0) {
                if (\u2603 >= \u2603) {
                    this.relightBlock(n, \u2603 + 1, \u2603);
                }
            } else if (\u2603 == \u2603 - 1) {
                this.relightBlock(n, \u2603, \u2603);
            }
            if (\u2603 != \u2603 && (\u2603 < \u2603 || this.getLightFor(EnumSkyBlock.SKY, blockPos) > 0 || this.getLightFor(EnumSkyBlock.BLOCK, blockPos) > 0)) {
                this.propagateSkylightOcclusion(n, \u2603);
            }
        }
        if (\u26034 instanceof ITileEntityProvider && (\u2603 = this.getTileEntity(blockPos, EnumCreateEntityType.CHECK)) != null) {
            \u2603.updateContainingBlockInfo();
        }
        if (!this.worldObj.isRemote && \u26034 != \u26033) {
            \u26033.onBlockAdded(this.worldObj, blockPos, iBlockState);
        }
        if (\u26033 instanceof ITileEntityProvider) {
            TileEntity tileEntity = this.getTileEntity(blockPos, EnumCreateEntityType.CHECK);
            if (tileEntity == null) {
                tileEntity = ((ITileEntityProvider)((Object)\u26033)).createNewTileEntity(this.worldObj, \u26033.getMetaFromState(iBlockState));
                this.worldObj.setTileEntity(blockPos, tileEntity);
            }
            if (tileEntity != null) {
                tileEntity.updateContainingBlockInfo();
            }
        }
        this.isModified = true;
        return \u26032;
    }

    public int getLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
        int n = blockPos.getX() & 0xF;
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ() & 0xF;
        ExtendedBlockStorage \u26032 = this.storageArrays[\u2603 >> 4];
        if (\u26032 == null) {
            if (this.canSeeSky(blockPos)) {
                return enumSkyBlock.defaultLightValue;
            }
            return 0;
        }
        if (enumSkyBlock == EnumSkyBlock.SKY) {
            if (this.worldObj.provider.getHasNoSky()) {
                return 0;
            }
            return \u26032.getExtSkylightValue(n, \u2603 & 0xF, \u2603);
        }
        if (enumSkyBlock == EnumSkyBlock.BLOCK) {
            return \u26032.getExtBlocklightValue(n, \u2603 & 0xF, \u2603);
        }
        return enumSkyBlock.defaultLightValue;
    }

    public void setLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos, int n) {
        \u2603 = blockPos.getX() & 0xF;
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ() & 0xF;
        ExtendedBlockStorage extendedBlockStorage = this.storageArrays[\u2603 >> 4];
        if (extendedBlockStorage == null) {
            ExtendedBlockStorage extendedBlockStorage2 = new ExtendedBlockStorage(\u2603 >> 4 << 4, !this.worldObj.provider.getHasNoSky());
            this.storageArrays[\u2603 >> 4] = extendedBlockStorage2;
            extendedBlockStorage = extendedBlockStorage2;
            this.generateSkylightMap();
        }
        this.isModified = true;
        if (enumSkyBlock == EnumSkyBlock.SKY) {
            if (!this.worldObj.provider.getHasNoSky()) {
                extendedBlockStorage.setExtSkylightValue(\u2603, \u2603 & 0xF, \u2603, n);
            }
        } else if (enumSkyBlock == EnumSkyBlock.BLOCK) {
            extendedBlockStorage.setExtBlocklightValue(\u2603, \u2603 & 0xF, \u2603, n);
        }
    }

    public int getLightSubtracted(BlockPos blockPos, int n) {
        \u2603 = blockPos.getX() & 0xF;
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ() & 0xF;
        ExtendedBlockStorage extendedBlockStorage = this.storageArrays[\u2603 >> 4];
        if (extendedBlockStorage == null) {
            if (!this.worldObj.provider.getHasNoSky() && n < EnumSkyBlock.SKY.defaultLightValue) {
                return EnumSkyBlock.SKY.defaultLightValue - n;
            }
            return 0;
        }
        int \u26032 = this.worldObj.provider.getHasNoSky() ? 0 : extendedBlockStorage.getExtSkylightValue(\u2603, \u2603 & 0xF, \u2603);
        int \u26033 = extendedBlockStorage.getExtBlocklightValue(\u2603, \u2603 & 0xF, \u2603);
        if (\u26033 > (\u26032 -= n)) {
            \u26032 = \u26033;
        }
        return \u26032;
    }

    public void addEntity(Entity entity) {
        this.hasEntities = true;
        int n = MathHelper.floor_double(entity.posX / 16.0);
        \u2603 = MathHelper.floor_double(entity.posZ / 16.0);
        if (n != this.xPosition || \u2603 != this.zPosition) {
            logger.warn("Wrong location! (" + n + ", " + \u2603 + ") should be (" + this.xPosition + ", " + this.zPosition + "), " + entity, new Object[]{entity});
            entity.setDead();
        }
        if ((\u2603 = MathHelper.floor_double(entity.posY / 16.0)) < 0) {
            \u2603 = 0;
        }
        if (\u2603 >= this.entityLists.length) {
            \u2603 = this.entityLists.length - 1;
        }
        entity.addedToChunk = true;
        entity.chunkCoordX = this.xPosition;
        entity.chunkCoordY = \u2603;
        entity.chunkCoordZ = this.zPosition;
        this.entityLists[\u2603].add(entity);
    }

    public void removeEntity(Entity entity) {
        this.removeEntityAtIndex(entity, entity.chunkCoordY);
    }

    public void removeEntityAtIndex(Entity entity, int n) {
        if (n < 0) {
            n = 0;
        }
        if (n >= this.entityLists.length) {
            n = this.entityLists.length - 1;
        }
        this.entityLists[n].remove(entity);
    }

    public boolean canSeeSky(BlockPos blockPos) {
        int n = blockPos.getX() & 0xF;
        \u2603 = blockPos.getY();
        return \u2603 >= this.heightMap[(\u2603 = blockPos.getZ() & 0xF) << 4 | n];
    }

    private TileEntity createNewTileEntity(BlockPos blockPos) {
        Block block = this.getBlock(blockPos);
        if (!block.hasTileEntity()) {
            return null;
        }
        return ((ITileEntityProvider)((Object)block)).createNewTileEntity(this.worldObj, this.getBlockMetadata(blockPos));
    }

    public TileEntity getTileEntity(BlockPos blockPos, EnumCreateEntityType enumCreateEntityType) {
        TileEntity tileEntity = this.chunkTileEntityMap.get(blockPos);
        if (tileEntity == null) {
            if (enumCreateEntityType == EnumCreateEntityType.IMMEDIATE) {
                tileEntity = this.createNewTileEntity(blockPos);
                this.worldObj.setTileEntity(blockPos, tileEntity);
            } else if (enumCreateEntityType == EnumCreateEntityType.QUEUED) {
                this.tileEntityPosQueue.add(blockPos);
            }
        } else if (tileEntity.isInvalid()) {
            this.chunkTileEntityMap.remove(blockPos);
            return null;
        }
        return tileEntity;
    }

    public void addTileEntity(TileEntity tileEntity) {
        this.addTileEntity(tileEntity.getPos(), tileEntity);
        if (this.isChunkLoaded) {
            this.worldObj.addTileEntity(tileEntity);
        }
    }

    public void addTileEntity(BlockPos blockPos, TileEntity tileEntity) {
        tileEntity.setWorldObj(this.worldObj);
        tileEntity.setPos(blockPos);
        if (!(this.getBlock(blockPos) instanceof ITileEntityProvider)) {
            return;
        }
        if (this.chunkTileEntityMap.containsKey(blockPos)) {
            this.chunkTileEntityMap.get(blockPos).invalidate();
        }
        tileEntity.validate();
        this.chunkTileEntityMap.put(blockPos, tileEntity);
    }

    public void removeTileEntity(BlockPos blockPos) {
        if (this.isChunkLoaded && (\u2603 = this.chunkTileEntityMap.remove(blockPos)) != null) {
            \u2603.invalidate();
        }
    }

    public void onChunkLoad() {
        this.isChunkLoaded = true;
        this.worldObj.addTileEntities(this.chunkTileEntityMap.values());
        for (int i = 0; i < this.entityLists.length; ++i) {
            for (Entity entity : this.entityLists[i]) {
                entity.onChunkLoad();
            }
            this.worldObj.loadEntities(this.entityLists[i]);
        }
    }

    public void onChunkUnload() {
        this.isChunkLoaded = false;
        for (TileEntity tileEntity : this.chunkTileEntityMap.values()) {
            this.worldObj.markTileEntityForRemoval(tileEntity);
        }
        for (int i = 0; i < this.entityLists.length; ++i) {
            this.worldObj.unloadEntities(this.entityLists[i]);
        }
    }

    public void setChunkModified() {
        this.isModified = true;
    }

    public void getEntitiesWithinAABBForEntity(Entity entity, AxisAlignedBB axisAlignedBB, List<Entity> list, Predicate<? super Entity> predicate) {
        int n = MathHelper.floor_double((axisAlignedBB.minY - 2.0) / 16.0);
        \u2603 = MathHelper.floor_double((axisAlignedBB.maxY + 2.0) / 16.0);
        n = MathHelper.clamp_int(n, 0, this.entityLists.length - 1);
        \u2603 = MathHelper.clamp_int(\u2603, 0, this.entityLists.length - 1);
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            if (this.entityLists[\u2603].isEmpty()) continue;
            for (Entity entity22 : this.entityLists[\u2603]) {
                if (!entity22.getEntityBoundingBox().intersectsWith(axisAlignedBB) || entity22 == entity) continue;
                if (predicate == null || predicate.apply((Object)entity22)) {
                    list.add(entity22);
                }
                if ((\u2603 = entity22.getParts()) == null) continue;
                for (int i = 0; i < \u2603.length; ++i) {
                    Entity entity22;
                    entity22 = \u2603[i];
                    if (entity22 == entity || !entity22.getEntityBoundingBox().intersectsWith(axisAlignedBB) || predicate != null && !predicate.apply((Object)entity22)) continue;
                    list.add(entity22);
                }
            }
        }
    }

    public <T extends Entity> void getEntitiesOfTypeWithinAAAB(Class<? extends T> clazz, AxisAlignedBB axisAlignedBB, List<T> list, Predicate<? super T> predicate) {
        int n = MathHelper.floor_double((axisAlignedBB.minY - 2.0) / 16.0);
        \u2603 = MathHelper.floor_double((axisAlignedBB.maxY + 2.0) / 16.0);
        n = MathHelper.clamp_int(n, 0, this.entityLists.length - 1);
        \u2603 = MathHelper.clamp_int(\u2603, 0, this.entityLists.length - 1);
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            for (Entity entity : this.entityLists[\u2603].getByClass(clazz)) {
                if (!entity.getEntityBoundingBox().intersectsWith(axisAlignedBB) || predicate != null && !predicate.apply((Object)entity)) continue;
                list.add(entity);
            }
        }
    }

    public boolean needsSaving(boolean bl) {
        if (bl ? this.hasEntities && this.worldObj.getTotalWorldTime() != this.lastSaveTime || this.isModified : this.hasEntities && this.worldObj.getTotalWorldTime() >= this.lastSaveTime + 600L) {
            return true;
        }
        return this.isModified;
    }

    public Random getRandomWithSeed(long l) {
        return new Random(this.worldObj.getSeed() + (long)(this.xPosition * this.xPosition * 4987142) + (long)(this.xPosition * 5947611) + (long)(this.zPosition * this.zPosition) * 4392871L + (long)(this.zPosition * 389711) ^ l);
    }

    public boolean isEmpty() {
        return false;
    }

    public void populateChunk(IChunkProvider iChunkProvider, IChunkProvider iChunkProvider2, int n, int n2) {
        boolean bl;
        Chunk chunk;
        boolean bl2 = iChunkProvider.chunkExists(n, n2 - 1);
        \u2603 = iChunkProvider.chunkExists(n + 1, n2);
        \u2603 = iChunkProvider.chunkExists(n, n2 + 1);
        \u2603 = iChunkProvider.chunkExists(n - 1, n2);
        bl = iChunkProvider.chunkExists(n - 1, n2 - 1);
        \u2603 = iChunkProvider.chunkExists(n + 1, n2 + 1);
        \u2603 = iChunkProvider.chunkExists(n - 1, n2 + 1);
        \u2603 = iChunkProvider.chunkExists(n + 1, n2 - 1);
        if (\u2603 && \u2603 && \u2603) {
            if (!this.isTerrainPopulated) {
                iChunkProvider.populate(iChunkProvider2, n, n2);
            } else {
                iChunkProvider.populateChunk(iChunkProvider2, this, n, n2);
            }
        }
        if (\u2603 && \u2603 && \u2603) {
            chunk = iChunkProvider.provideChunk(n - 1, n2);
            if (!chunk.isTerrainPopulated) {
                iChunkProvider.populate(iChunkProvider2, n - 1, n2);
            } else {
                iChunkProvider.populateChunk(iChunkProvider2, chunk, n - 1, n2);
            }
        }
        if (bl2 && \u2603 && \u2603) {
            chunk = iChunkProvider.provideChunk(n, n2 - 1);
            if (!chunk.isTerrainPopulated) {
                iChunkProvider.populate(iChunkProvider2, n, n2 - 1);
            } else {
                iChunkProvider.populateChunk(iChunkProvider2, chunk, n, n2 - 1);
            }
        }
        if (bl && bl2 && \u2603) {
            chunk = iChunkProvider.provideChunk(n - 1, n2 - 1);
            if (!chunk.isTerrainPopulated) {
                iChunkProvider.populate(iChunkProvider2, n - 1, n2 - 1);
            } else {
                iChunkProvider.populateChunk(iChunkProvider2, chunk, n - 1, n2 - 1);
            }
        }
    }

    public BlockPos getPrecipitationHeight(BlockPos blockPos) {
        int n = blockPos.getX() & 0xF;
        \u2603 = blockPos.getZ() & 0xF;
        \u2603 = n | \u2603 << 4;
        BlockPos \u26032 = new BlockPos(blockPos.getX(), this.precipitationHeightMap[\u2603], blockPos.getZ());
        if (\u26032.getY() == -999) {
            int \u26034;
            \u2603 = this.getTopFilledSegment() + 15;
            \u26032 = new BlockPos(blockPos.getX(), \u2603, blockPos.getZ());
            \u26034 = -1;
            while (\u26032.getY() > 0 && \u26034 == -1) {
                Block block = this.getBlock(\u26032);
                Material \u26033 = block.getMaterial();
                if (!\u26033.blocksMovement() && !\u26033.isLiquid()) {
                    \u26032 = \u26032.down();
                    continue;
                }
                \u26034 = \u26032.getY() + 1;
            }
            this.precipitationHeightMap[\u2603] = \u26034;
        }
        return new BlockPos(blockPos.getX(), this.precipitationHeightMap[\u2603], blockPos.getZ());
    }

    public void func_150804_b(boolean bl) {
        if (this.isGapLightingUpdated && !this.worldObj.provider.getHasNoSky() && !bl) {
            this.recheckGaps(this.worldObj.isRemote);
        }
        this.field_150815_m = true;
        if (!this.isLightPopulated && this.isTerrainPopulated) {
            this.func_150809_p();
        }
        while (!this.tileEntityPosQueue.isEmpty()) {
            BlockPos blockPos = this.tileEntityPosQueue.poll();
            if (this.getTileEntity(blockPos, EnumCreateEntityType.CHECK) != null || !this.getBlock(blockPos).hasTileEntity()) continue;
            TileEntity \u26032 = this.createNewTileEntity(blockPos);
            this.worldObj.setTileEntity(blockPos, \u26032);
            this.worldObj.markBlockRangeForRenderUpdate(blockPos, blockPos);
        }
    }

    public boolean isPopulated() {
        return this.field_150815_m && this.isTerrainPopulated && this.isLightPopulated;
    }

    public ChunkCoordIntPair getChunkCoordIntPair() {
        return new ChunkCoordIntPair(this.xPosition, this.zPosition);
    }

    public boolean getAreLevelsEmpty(int n, int n2) {
        if (n < 0) {
            n = 0;
        }
        if (n2 >= 256) {
            n2 = 255;
        }
        for (\u2603 = n; \u2603 <= n2; \u2603 += 16) {
            ExtendedBlockStorage extendedBlockStorage = this.storageArrays[\u2603 >> 4];
            if (extendedBlockStorage == null || extendedBlockStorage.isEmpty()) continue;
            return false;
        }
        return true;
    }

    public void setStorageArrays(ExtendedBlockStorage[] extendedBlockStorageArray) {
        if (this.storageArrays.length != extendedBlockStorageArray.length) {
            logger.warn("Could not set level chunk sections, array length is " + extendedBlockStorageArray.length + " instead of " + this.storageArrays.length);
            return;
        }
        for (int i = 0; i < this.storageArrays.length; ++i) {
            this.storageArrays[i] = extendedBlockStorageArray[i];
        }
    }

    public void fillChunk(byte[] byArray, int n, boolean bl2) {
        int n2;
        int n3 = 0;
        boolean \u26032 = !this.worldObj.provider.getHasNoSky();
        for (int n22 = 0; n22 < this.storageArrays.length; ++n22) {
            if ((n & 1 << n22) != 0) {
                if (this.storageArrays[n22] == null) {
                    this.storageArrays[n22] = new ExtendedBlockStorage(n22 << 4, \u26032);
                }
                char[] cArray = this.storageArrays[n22].getData();
                for (int i = 0; i < cArray.length; ++i) {
                    cArray[i] = (char)((byArray[n3 + 1] & 0xFF) << 8 | byArray[n3] & 0xFF);
                    n3 += 2;
                }
                continue;
            }
            if (!bl2 || this.storageArrays[n22] == null) continue;
            this.storageArrays[n22] = null;
        }
        for (n2 = 0; n2 < this.storageArrays.length; ++n2) {
            if ((n & 1 << n2) == 0 || this.storageArrays[n2] == null) continue;
            NibbleArray nibbleArray = this.storageArrays[n2].getBlocklightArray();
            System.arraycopy(byArray, n3, nibbleArray.getData(), 0, nibbleArray.getData().length);
            n3 += nibbleArray.getData().length;
        }
        if (\u26032) {
            for (n2 = 0; n2 < this.storageArrays.length; ++n2) {
                if ((n & 1 << n2) == 0 || this.storageArrays[n2] == null) continue;
                NibbleArray nibbleArray = this.storageArrays[n2].getSkylightArray();
                System.arraycopy(byArray, n3, nibbleArray.getData(), 0, nibbleArray.getData().length);
                n3 += nibbleArray.getData().length;
            }
        }
        if (bl2) {
            System.arraycopy(byArray, n3, this.blockBiomeArray, 0, this.blockBiomeArray.length);
            n3 += this.blockBiomeArray.length;
        }
        for (n2 = 0; n2 < this.storageArrays.length; ++n2) {
            if (this.storageArrays[n2] == null || (n & 1 << n2) == 0) continue;
            this.storageArrays[n2].removeInvalidBlocks();
        }
        this.isLightPopulated = true;
        this.isTerrainPopulated = true;
        this.generateHeightMap();
        for (TileEntity tileEntity : this.chunkTileEntityMap.values()) {
            tileEntity.updateContainingBlockInfo();
        }
    }

    public BiomeGenBase getBiome(BlockPos blockPos, WorldChunkManager worldChunkManager) {
        int \u26032;
        int n = blockPos.getX() & 0xF;
        \u2603 = blockPos.getZ() & 0xF;
        \u26032 = this.blockBiomeArray[\u2603 << 4 | n] & 0xFF;
        if (\u26032 == 255) {
            BiomeGenBase biomeGenBase = worldChunkManager.getBiomeGenerator(blockPos, BiomeGenBase.plains);
            \u26032 = biomeGenBase.biomeID;
            this.blockBiomeArray[\u2603 << 4 | n] = (byte)(\u26032 & 0xFF);
        }
        if ((biomeGenBase = BiomeGenBase.getBiome(\u26032)) == null) {
            return BiomeGenBase.plains;
        }
        return biomeGenBase;
    }

    public byte[] getBiomeArray() {
        return this.blockBiomeArray;
    }

    public void setBiomeArray(byte[] byArray) {
        if (this.blockBiomeArray.length != byArray.length) {
            logger.warn("Could not set level chunk biomes, array length is " + byArray.length + " instead of " + this.blockBiomeArray.length);
            return;
        }
        for (int i = 0; i < this.blockBiomeArray.length; ++i) {
            this.blockBiomeArray[i] = byArray[i];
        }
    }

    public void resetRelightChecks() {
        this.queuedLightChecks = 0;
    }

    public void enqueueRelightChecks() {
        BlockPos blockPos = new BlockPos(this.xPosition << 4, 0, this.zPosition << 4);
        for (int i = 0; i < 8; ++i) {
            if (this.queuedLightChecks >= 4096) {
                return;
            }
            \u2603 = this.queuedLightChecks % 16;
            \u2603 = this.queuedLightChecks / 16 % 16;
            \u2603 = this.queuedLightChecks / 256;
            ++this.queuedLightChecks;
            for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                BlockPos blockPos2 = blockPos.add(\u2603, (\u2603 << 4) + \u2603, \u2603);
                boolean bl = \u2603 = \u2603 == 0 || \u2603 == 15 || \u2603 == 0 || \u2603 == 15 || \u2603 == 0 || \u2603 == 15;
                if ((this.storageArrays[\u2603] != null || !\u2603) && (this.storageArrays[\u2603] == null || this.storageArrays[\u2603].getBlockByExtId(\u2603, \u2603, \u2603).getMaterial() != Material.air)) continue;
                for (EnumFacing enumFacing : EnumFacing.values()) {
                    BlockPos blockPos3 = blockPos2.offset(enumFacing);
                    if (this.worldObj.getBlockState(blockPos3).getBlock().getLightValue() <= 0) continue;
                    this.worldObj.checkLight(blockPos3);
                }
                this.worldObj.checkLight(blockPos2);
            }
        }
    }

    public void func_150809_p() {
        this.isTerrainPopulated = true;
        this.isLightPopulated = true;
        BlockPos blockPos = new BlockPos(this.xPosition << 4, 0, this.zPosition << 4);
        if (!this.worldObj.provider.getHasNoSky()) {
            if (this.worldObj.isAreaLoaded(blockPos.add(-1, 0, -1), blockPos.add(16, this.worldObj.getSeaLevel(), 16))) {
                block0: for (int i = 0; i < 16; ++i) {
                    for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                        if (this.func_150811_f(i, \u2603)) continue;
                        this.isLightPopulated = false;
                        break block0;
                    }
                }
                if (this.isLightPopulated) {
                    for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                        int n = enumFacing.getAxisDirection() == EnumFacing.AxisDirection.POSITIVE ? 16 : 1;
                        this.worldObj.getChunkFromBlockCoords(blockPos.offset(enumFacing, n)).func_180700_a(enumFacing.getOpposite());
                    }
                    this.func_177441_y();
                }
            } else {
                this.isLightPopulated = false;
            }
        }
    }

    private void func_177441_y() {
        for (int i = 0; i < this.updateSkylightColumns.length; ++i) {
            this.updateSkylightColumns[i] = true;
        }
        this.recheckGaps(false);
    }

    private void func_180700_a(EnumFacing enumFacing2) {
        block6: {
            EnumFacing enumFacing2;
            block8: {
                block7: {
                    block5: {
                        if (!this.isTerrainPopulated) {
                            return;
                        }
                        if (enumFacing2 != EnumFacing.EAST) break block5;
                        for (int i = 0; i < 16; ++i) {
                            this.func_150811_f(15, i);
                        }
                        break block6;
                    }
                    if (enumFacing2 != EnumFacing.WEST) break block7;
                    for (int i = 0; i < 16; ++i) {
                        this.func_150811_f(0, i);
                    }
                    break block6;
                }
                if (enumFacing2 != EnumFacing.SOUTH) break block8;
                for (int i = 0; i < 16; ++i) {
                    this.func_150811_f(i, 15);
                }
                break block6;
            }
            if (enumFacing2 != EnumFacing.NORTH) break block6;
            for (int i = 0; i < 16; ++i) {
                this.func_150811_f(i, 0);
            }
        }
    }

    private boolean func_150811_f(int n, int n2) {
        int n3;
        \u2603 = this.getTopFilledSegment();
        boolean bl = false;
        bl2 = false;
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos((this.xPosition << 4) + n, 0, (this.zPosition << 4) + n2);
        for (n3 = \u2603 + 16 - 1; n3 > this.worldObj.getSeaLevel() || n3 > 0 && !bl2; --n3) {
            \u26032.set(\u26032.getX(), n3, \u26032.getZ());
            \u2603 = this.getBlockLightOpacity(\u26032);
            if (\u2603 == 255 && \u26032.getY() < this.worldObj.getSeaLevel()) {
                boolean bl2 = true;
            }
            if (!bl && \u2603 > 0) {
                bl = true;
                continue;
            }
            if (!bl || \u2603 != 0 || this.worldObj.checkLight(\u26032)) continue;
            return false;
        }
        for (n3 = \u26032.getY(); n3 > 0; --n3) {
            \u26032.set(\u26032.getX(), n3, \u26032.getZ());
            if (this.getBlock(\u26032).getLightValue() <= 0) continue;
            this.worldObj.checkLight(\u26032);
        }
        return true;
    }

    public boolean isLoaded() {
        return this.isChunkLoaded;
    }

    public void setChunkLoaded(boolean bl) {
        this.isChunkLoaded = bl;
    }

    public World getWorld() {
        return this.worldObj;
    }

    public int[] getHeightMap() {
        return this.heightMap;
    }

    public void setHeightMap(int[] nArray) {
        if (this.heightMap.length != nArray.length) {
            logger.warn("Could not set level chunk heightmap, array length is " + nArray.length + " instead of " + this.heightMap.length);
            return;
        }
        for (int i = 0; i < this.heightMap.length; ++i) {
            this.heightMap[i] = nArray[i];
        }
    }

    public Map<BlockPos, TileEntity> getTileEntityMap() {
        return this.chunkTileEntityMap;
    }

    public ClassInheritanceMultiMap<Entity>[] getEntityLists() {
        return this.entityLists;
    }

    public boolean isTerrainPopulated() {
        return this.isTerrainPopulated;
    }

    public void setTerrainPopulated(boolean bl) {
        this.isTerrainPopulated = bl;
    }

    public boolean isLightPopulated() {
        return this.isLightPopulated;
    }

    public void setLightPopulated(boolean bl) {
        this.isLightPopulated = bl;
    }

    public void setModified(boolean bl) {
        this.isModified = bl;
    }

    public void setHasEntities(boolean bl) {
        this.hasEntities = bl;
    }

    public void setLastSaveTime(long l) {
        this.lastSaveTime = l;
    }

    public int getLowestHeight() {
        return this.heightMapMinimum;
    }

    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    public void setInhabitedTime(long l) {
        this.inhabitedTime = l;
    }

    public static enum EnumCreateEntityType {
        IMMEDIATE,
        QUEUED,
        CHECK;

    }
}

