/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 */
package net.minecraft.world;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3;
import net.minecraft.village.VillageCollection;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.Explosion;
import net.minecraft.world.GameRules;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldInfo;

public abstract class World
implements IBlockAccess {
    private int seaLevel = 63;
    protected boolean scheduledUpdatesAreImmediate;
    public final List<Entity> loadedEntityList = Lists.newArrayList();
    protected final List<Entity> unloadedEntityList = Lists.newArrayList();
    public final List<TileEntity> loadedTileEntityList = Lists.newArrayList();
    public final List<TileEntity> tickableTileEntities = Lists.newArrayList();
    private final List<TileEntity> addedTileEntityList = Lists.newArrayList();
    private final List<TileEntity> tileEntitiesToBeRemoved = Lists.newArrayList();
    public final List<EntityPlayer> playerEntities = Lists.newArrayList();
    public final List<Entity> weatherEffects = Lists.newArrayList();
    protected final IntHashMap<Entity> entitiesById = new IntHashMap();
    private long cloudColour = 0xFFFFFFL;
    private int skylightSubtracted;
    protected int updateLCG = new Random().nextInt();
    protected final int DIST_HASH_MAGIC = 1013904223;
    protected float prevRainingStrength;
    protected float rainingStrength;
    protected float prevThunderingStrength;
    protected float thunderingStrength;
    private int lastLightningBolt;
    public final Random rand = new Random();
    public final WorldProvider provider;
    protected List<IWorldAccess> worldAccesses = Lists.newArrayList();
    protected IChunkProvider chunkProvider;
    protected final ISaveHandler saveHandler;
    protected WorldInfo worldInfo;
    protected boolean findingSpawnPoint;
    protected MapStorage mapStorage;
    protected VillageCollection villageCollectionObj;
    public final Profiler theProfiler;
    private final Calendar theCalendar = Calendar.getInstance();
    protected Scoreboard worldScoreboard = new Scoreboard();
    public final boolean isRemote;
    protected Set<ChunkCoordIntPair> activeChunkSet = Sets.newHashSet();
    private int ambientTickCountdown = this.rand.nextInt(12000);
    protected boolean spawnHostileMobs = true;
    protected boolean spawnPeacefulMobs = true;
    private boolean processingLoadedTiles;
    private final WorldBorder worldBorder;
    int[] lightUpdateBlockList = new int[32768];

    protected World(ISaveHandler iSaveHandler, WorldInfo worldInfo, WorldProvider worldProvider, Profiler profiler, boolean bl) {
        this.saveHandler = iSaveHandler;
        this.theProfiler = profiler;
        this.worldInfo = worldInfo;
        this.provider = worldProvider;
        this.isRemote = bl;
        this.worldBorder = worldProvider.getWorldBorder();
    }

    public World init() {
        return this;
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(final BlockPos blockPos) {
        if (this.isBlockLoaded(blockPos)) {
            Chunk chunk = this.getChunkFromBlockCoords(blockPos);
            try {
                return chunk.getBiome(blockPos, this.provider.getWorldChunkManager());
            }
            catch (Throwable \u26032) {
                CrashReport crashReport = CrashReport.makeCrashReport(\u26032, "Getting biome");
                CrashReportCategory \u26033 = crashReport.makeCategory("Coordinates of biome request");
                \u26033.addCrashSectionCallable("Location", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return CrashReportCategory.getCoordinateInfo(blockPos);
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                throw new ReportedException(crashReport);
            }
        }
        return this.provider.getWorldChunkManager().getBiomeGenerator(blockPos, BiomeGenBase.plains);
    }

    public WorldChunkManager getWorldChunkManager() {
        return this.provider.getWorldChunkManager();
    }

    protected abstract IChunkProvider createChunkProvider();

    public void initialize(WorldSettings worldSettings) {
        this.worldInfo.setServerInitialized(true);
    }

    public void setInitialSpawnLocation() {
        this.setSpawnPoint(new BlockPos(8, 64, 8));
    }

    public Block getGroundAboveSeaLevel(BlockPos blockPos) {
        \u2603 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());
        while (!this.isAirBlock(\u2603.up())) {
            \u2603 = \u2603.up();
        }
        return this.getBlockState(\u2603).getBlock();
    }

    private boolean isValid(BlockPos blockPos) {
        return blockPos.getX() >= -30000000 && blockPos.getZ() >= -30000000 && blockPos.getX() < 30000000 && blockPos.getZ() < 30000000 && blockPos.getY() >= 0 && blockPos.getY() < 256;
    }

    @Override
    public boolean isAirBlock(BlockPos blockPos) {
        return this.getBlockState(blockPos).getBlock().getMaterial() == Material.air;
    }

    public boolean isBlockLoaded(BlockPos blockPos) {
        return this.isBlockLoaded(blockPos, true);
    }

    public boolean isBlockLoaded(BlockPos blockPos, boolean bl) {
        if (!this.isValid(blockPos)) {
            return false;
        }
        return this.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4, bl);
    }

    public boolean isAreaLoaded(BlockPos blockPos, int n) {
        return this.isAreaLoaded(blockPos, n, true);
    }

    public boolean isAreaLoaded(BlockPos blockPos, int n, boolean bl) {
        return this.isAreaLoaded(blockPos.getX() - n, blockPos.getY() - n, blockPos.getZ() - n, blockPos.getX() + n, blockPos.getY() + n, blockPos.getZ() + n, bl);
    }

    public boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2) {
        return this.isAreaLoaded(blockPos, blockPos2, true);
    }

    public boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2, boolean bl) {
        return this.isAreaLoaded(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), bl);
    }

    public boolean isAreaLoaded(StructureBoundingBox structureBoundingBox) {
        return this.isAreaLoaded(structureBoundingBox, true);
    }

    public boolean isAreaLoaded(StructureBoundingBox structureBoundingBox, boolean bl) {
        return this.isAreaLoaded(structureBoundingBox.minX, structureBoundingBox.minY, structureBoundingBox.minZ, structureBoundingBox.maxX, structureBoundingBox.maxY, structureBoundingBox.maxZ, bl);
    }

    private boolean isAreaLoaded(int n, int n2, int n3, int n4, int n5, int n6, boolean bl) {
        if (n5 < 0 || n2 >= 256) {
            return false;
        }
        n3 >>= 4;
        n4 >>= 4;
        n6 >>= 4;
        for (int i = n >>= 4; i <= n4; ++i) {
            for (\u2603 = n3; \u2603 <= n6; ++\u2603) {
                if (this.isChunkLoaded(i, \u2603, bl)) continue;
                return false;
            }
        }
        return true;
    }

    protected boolean isChunkLoaded(int n, int n2, boolean bl) {
        return this.chunkProvider.chunkExists(n, n2) && (bl || !this.chunkProvider.provideChunk(n, n2).isEmpty());
    }

    public Chunk getChunkFromBlockCoords(BlockPos blockPos) {
        return this.getChunkFromChunkCoords(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    public Chunk getChunkFromChunkCoords(int n, int n2) {
        return this.chunkProvider.provideChunk(n, n2);
    }

    public boolean setBlockState(BlockPos blockPos, IBlockState iBlockState, int n) {
        if (!this.isValid(blockPos)) {
            return false;
        }
        if (!this.isRemote && this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
            return false;
        }
        Chunk chunk = this.getChunkFromBlockCoords(blockPos);
        Block \u26032 = iBlockState.getBlock();
        IBlockState \u26033 = chunk.setBlockState(blockPos, iBlockState);
        if (\u26033 != null) {
            Block block = \u26033.getBlock();
            if (\u26032.getLightOpacity() != block.getLightOpacity() || \u26032.getLightValue() != block.getLightValue()) {
                this.theProfiler.startSection("checkLight");
                this.checkLight(blockPos);
                this.theProfiler.endSection();
            }
            if ((n & 2) != 0 && (!this.isRemote || (n & 4) == 0) && chunk.isPopulated()) {
                this.markBlockForUpdate(blockPos);
            }
            if (!this.isRemote && (n & 1) != 0) {
                this.notifyNeighborsRespectDebug(blockPos, \u26033.getBlock());
                if (\u26032.hasComparatorInputOverride()) {
                    this.updateComparatorOutputLevel(blockPos, \u26032);
                }
            }
            return true;
        }
        return false;
    }

    public boolean setBlockToAir(BlockPos blockPos) {
        return this.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
    }

    public boolean destroyBlock(BlockPos blockPos, boolean bl) {
        IBlockState iBlockState = this.getBlockState(blockPos);
        Block \u26032 = iBlockState.getBlock();
        if (\u26032.getMaterial() == Material.air) {
            return false;
        }
        this.playAuxSFX(2001, blockPos, Block.getStateId(iBlockState));
        if (bl) {
            \u26032.dropBlockAsItem(this, blockPos, iBlockState, 0);
        }
        return this.setBlockState(blockPos, Blocks.air.getDefaultState(), 3);
    }

    public boolean setBlockState(BlockPos blockPos, IBlockState iBlockState) {
        return this.setBlockState(blockPos, iBlockState, 3);
    }

    public void markBlockForUpdate(BlockPos blockPos) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).markBlockForUpdate(blockPos);
        }
    }

    public void notifyNeighborsRespectDebug(BlockPos blockPos, Block block) {
        if (this.worldInfo.getTerrainType() != WorldType.DEBUG_WORLD) {
            this.notifyNeighborsOfStateChange(blockPos, block);
        }
    }

    public void markBlocksDirtyVertical(int n, int n2, int n3, int n4) {
        if (n3 > n4) {
            \u2603 = n4;
            n4 = n3;
            n3 = \u2603;
        }
        if (!this.provider.getHasNoSky()) {
            for (\u2603 = n3; \u2603 <= n4; ++\u2603) {
                this.checkLightFor(EnumSkyBlock.SKY, new BlockPos(n, \u2603, n2));
            }
        }
        this.markBlockRangeForRenderUpdate(n, n3, n2, n, n4, n2);
    }

    public void markBlockRangeForRenderUpdate(BlockPos blockPos, BlockPos blockPos2) {
        this.markBlockRangeForRenderUpdate(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
    }

    public void markBlockRangeForRenderUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
        for (\u2603 = 0; \u2603 < this.worldAccesses.size(); ++\u2603) {
            this.worldAccesses.get(\u2603).markBlockRangeForRenderUpdate(n, n2, n3, n4, n5, n6);
        }
    }

    public void notifyNeighborsOfStateChange(BlockPos blockPos, Block block) {
        this.notifyBlockOfStateChange(blockPos.west(), block);
        this.notifyBlockOfStateChange(blockPos.east(), block);
        this.notifyBlockOfStateChange(blockPos.down(), block);
        this.notifyBlockOfStateChange(blockPos.up(), block);
        this.notifyBlockOfStateChange(blockPos.north(), block);
        this.notifyBlockOfStateChange(blockPos.south(), block);
    }

    public void notifyNeighborsOfStateExcept(BlockPos blockPos, Block block, EnumFacing enumFacing) {
        if (enumFacing != EnumFacing.WEST) {
            this.notifyBlockOfStateChange(blockPos.west(), block);
        }
        if (enumFacing != EnumFacing.EAST) {
            this.notifyBlockOfStateChange(blockPos.east(), block);
        }
        if (enumFacing != EnumFacing.DOWN) {
            this.notifyBlockOfStateChange(blockPos.down(), block);
        }
        if (enumFacing != EnumFacing.UP) {
            this.notifyBlockOfStateChange(blockPos.up(), block);
        }
        if (enumFacing != EnumFacing.NORTH) {
            this.notifyBlockOfStateChange(blockPos.north(), block);
        }
        if (enumFacing != EnumFacing.SOUTH) {
            this.notifyBlockOfStateChange(blockPos.south(), block);
        }
    }

    public void notifyBlockOfStateChange(BlockPos blockPos, final Block block) {
        if (this.isRemote) {
            return;
        }
        IBlockState iBlockState = this.getBlockState(blockPos);
        try {
            iBlockState.getBlock().onNeighborBlockChange(this, blockPos, iBlockState, block);
        }
        catch (Throwable \u26032) {
            CrashReport crashReport = CrashReport.makeCrashReport(\u26032, "Exception while updating neighbours");
            CrashReportCategory \u26033 = crashReport.makeCategory("Block being updated");
            \u26033.addCrashSectionCallable("Source block type", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    try {
                        return String.format("ID #%d (%s // %s)", Block.getIdFromBlock(block), block.getUnlocalizedName(), block.getClass().getCanonicalName());
                    }
                    catch (Throwable throwable) {
                        return "ID #" + Block.getIdFromBlock(block);
                    }
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            CrashReportCategory.addBlockInfo(\u26033, blockPos, iBlockState);
            throw new ReportedException(crashReport);
        }
    }

    public boolean isBlockTickPending(BlockPos blockPos, Block block) {
        return false;
    }

    public boolean canSeeSky(BlockPos blockPos) {
        return this.getChunkFromBlockCoords(blockPos).canSeeSky(blockPos);
    }

    public boolean canBlockSeeSky(BlockPos blockPos) {
        if (blockPos.getY() >= this.getSeaLevel()) {
            return this.canSeeSky(blockPos);
        }
        \u26032 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());
        if (!this.canSeeSky(\u26032)) {
            return false;
        }
        \u26032 = \u26032.down();
        while (\u26032.getY() > blockPos.getY()) {
            Block block = this.getBlockState(\u26032).getBlock();
            if (block.getLightOpacity() > 0 && !block.getMaterial().isLiquid()) {
                return false;
            }
            BlockPos \u26032 = \u26032.down();
        }
        return true;
    }

    public int getLight(BlockPos blockPos) {
        if (blockPos.getY() < 0) {
            return 0;
        }
        if (blockPos.getY() >= 256) {
            blockPos = new BlockPos(blockPos.getX(), 255, blockPos.getZ());
        }
        return this.getChunkFromBlockCoords(blockPos).getLightSubtracted(blockPos, 0);
    }

    public int getLightFromNeighbors(BlockPos blockPos) {
        return this.getLight(blockPos, true);
    }

    public int getLight(BlockPos blockPos2, boolean bl) {
        BlockPos blockPos2;
        if (blockPos2.getX() < -30000000 || blockPos2.getZ() < -30000000 || blockPos2.getX() >= 30000000 || blockPos2.getZ() >= 30000000) {
            return 15;
        }
        if (bl && this.getBlockState(blockPos2).getBlock().getUseNeighborBrightness()) {
            int n = this.getLight(blockPos2.up(), false);
            \u2603 = this.getLight(blockPos2.east(), false);
            \u2603 = this.getLight(blockPos2.west(), false);
            \u2603 = this.getLight(blockPos2.south(), false);
            \u2603 = this.getLight(blockPos2.north(), false);
            if (\u2603 > n) {
                n = \u2603;
            }
            if (\u2603 > n) {
                n = \u2603;
            }
            if (\u2603 > n) {
                n = \u2603;
            }
            if (\u2603 > n) {
                n = \u2603;
            }
            return n;
        }
        if (blockPos2.getY() < 0) {
            return 0;
        }
        if (blockPos2.getY() >= 256) {
            blockPos2 = new BlockPos(blockPos2.getX(), 255, blockPos2.getZ());
        }
        Chunk \u26032 = this.getChunkFromBlockCoords(blockPos2);
        return \u26032.getLightSubtracted(blockPos2, this.skylightSubtracted);
    }

    public BlockPos getHeight(BlockPos blockPos) {
        int n = blockPos.getX() < -30000000 || blockPos.getZ() < -30000000 || blockPos.getX() >= 30000000 || blockPos.getZ() >= 30000000 ? this.getSeaLevel() + 1 : (this.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4, true) ? this.getChunkFromChunkCoords(blockPos.getX() >> 4, blockPos.getZ() >> 4).getHeightValue(blockPos.getX() & 0xF, blockPos.getZ() & 0xF) : 0);
        return new BlockPos(blockPos.getX(), n, blockPos.getZ());
    }

    public int getChunksLowestHorizon(int n, int n2) {
        if (n < -30000000 || n2 < -30000000 || n >= 30000000 || n2 >= 30000000) {
            return this.getSeaLevel() + 1;
        }
        if (!this.isChunkLoaded(n >> 4, n2 >> 4, true)) {
            return 0;
        }
        Chunk chunk = this.getChunkFromChunkCoords(n >> 4, n2 >> 4);
        return chunk.getLowestHeight();
    }

    public int getLightFromNeighborsFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos2) {
        BlockPos blockPos2;
        if (this.provider.getHasNoSky() && enumSkyBlock == EnumSkyBlock.SKY) {
            return 0;
        }
        if (blockPos2.getY() < 0) {
            blockPos2 = new BlockPos(blockPos2.getX(), 0, blockPos2.getZ());
        }
        if (!this.isValid(blockPos2)) {
            return enumSkyBlock.defaultLightValue;
        }
        if (!this.isBlockLoaded(blockPos2)) {
            return enumSkyBlock.defaultLightValue;
        }
        if (this.getBlockState(blockPos2).getBlock().getUseNeighborBrightness()) {
            int n = this.getLightFor(enumSkyBlock, blockPos2.up());
            \u2603 = this.getLightFor(enumSkyBlock, blockPos2.east());
            \u2603 = this.getLightFor(enumSkyBlock, blockPos2.west());
            \u2603 = this.getLightFor(enumSkyBlock, blockPos2.south());
            \u2603 = this.getLightFor(enumSkyBlock, blockPos2.north());
            if (\u2603 > n) {
                n = \u2603;
            }
            if (\u2603 > n) {
                n = \u2603;
            }
            if (\u2603 > n) {
                n = \u2603;
            }
            if (\u2603 > n) {
                n = \u2603;
            }
            return n;
        }
        Chunk \u26032 = this.getChunkFromBlockCoords(blockPos2);
        return \u26032.getLightFor(enumSkyBlock, blockPos2);
    }

    public int getLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
        if (blockPos.getY() < 0) {
            blockPos = new BlockPos(blockPos.getX(), 0, blockPos.getZ());
        }
        if (!this.isValid(blockPos)) {
            return enumSkyBlock.defaultLightValue;
        }
        if (!this.isBlockLoaded(blockPos)) {
            return enumSkyBlock.defaultLightValue;
        }
        Chunk chunk = this.getChunkFromBlockCoords(blockPos);
        return chunk.getLightFor(enumSkyBlock, blockPos);
    }

    public void setLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos, int n) {
        if (!this.isValid(blockPos)) {
            return;
        }
        if (!this.isBlockLoaded(blockPos)) {
            return;
        }
        Chunk chunk = this.getChunkFromBlockCoords(blockPos);
        chunk.setLightFor(enumSkyBlock, blockPos, n);
        this.notifyLightSet(blockPos);
    }

    public void notifyLightSet(BlockPos blockPos) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).notifyLightSet(blockPos);
        }
    }

    @Override
    public int getCombinedLight(BlockPos blockPos, int n) {
        \u2603 = this.getLightFromNeighborsFor(EnumSkyBlock.SKY, blockPos);
        \u2603 = this.getLightFromNeighborsFor(EnumSkyBlock.BLOCK, blockPos);
        if (\u2603 < n) {
            \u2603 = n;
        }
        return \u2603 << 20 | \u2603 << 4;
    }

    public float getLightBrightness(BlockPos blockPos) {
        return this.provider.getLightBrightnessTable()[this.getLightFromNeighbors(blockPos)];
    }

    @Override
    public IBlockState getBlockState(BlockPos blockPos) {
        if (!this.isValid(blockPos)) {
            return Blocks.air.getDefaultState();
        }
        Chunk chunk = this.getChunkFromBlockCoords(blockPos);
        return chunk.getBlockState(blockPos);
    }

    public boolean isDaytime() {
        return this.skylightSubtracted < 4;
    }

    public MovingObjectPosition rayTraceBlocks(Vec3 vec3, Vec3 vec32) {
        return this.rayTraceBlocks(vec3, vec32, false, false, false);
    }

    public MovingObjectPosition rayTraceBlocks(Vec3 vec3, Vec3 vec32, boolean bl) {
        return this.rayTraceBlocks(vec3, vec32, bl, false, false);
    }

    public MovingObjectPosition rayTraceBlocks(Vec3 \u2603142, Vec3 vec3, boolean bl, boolean bl2, boolean bl32) {
        boolean bl32;
        if (Double.isNaN(\u2603142.xCoord) || Double.isNaN(\u2603142.yCoord) || Double.isNaN(\u2603142.zCoord)) {
            return null;
        }
        if (Double.isNaN(vec3.xCoord) || Double.isNaN(vec3.yCoord) || Double.isNaN(vec3.zCoord)) {
            return null;
        }
        int n = MathHelper.floor_double(vec3.xCoord);
        n2 = MathHelper.floor_double(vec3.yCoord);
        \u2603 = MathHelper.floor_double(vec3.zCoord);
        \u2603 = MathHelper.floor_double(\u2603142.xCoord);
        \u2603 = MathHelper.floor_double(\u2603142.yCoord);
        \u2603 = MathHelper.floor_double(\u2603142.zCoord);
        BlockPos \u26032 = new BlockPos(\u2603, \u2603, \u2603);
        Object \u26033 = this.getBlockState(\u26032);
        Block \u26034 = \u26033.getBlock();
        if ((!bl2 || \u26034.getCollisionBoundingBox(this, \u26032, (IBlockState)\u26033) != null) && \u26034.canCollideCheck((IBlockState)\u26033, bl) && (\u2603 = \u26034.collisionRayTrace(this, \u26032, \u2603142, vec3)) != null) {
            return \u2603;
        }
        \u26033 = null;
        \u2603 = 200;
        while (\u2603-- >= 0) {
            Vec3 \u2603142;
            EnumFacing \u260315;
            if (Double.isNaN(\u2603142.xCoord) || Double.isNaN(\u2603142.yCoord) || Double.isNaN(\u2603142.zCoord)) {
                return null;
            }
            if (\u2603 == n && \u2603 == n2 && \u2603 == \u2603) {
                return bl32 ? \u26033 : null;
            }
            boolean bl4 = true;
            \u2603 = true;
            \u2603 = true;
            double \u26035 = 999.0;
            double \u26036 = 999.0;
            double \u26037 = 999.0;
            if (n > \u2603) {
                \u26035 = (double)\u2603 + 1.0;
            } else if (n < \u2603) {
                \u26035 = (double)\u2603 + 0.0;
            } else {
                bl4 = false;
            }
            if (n2 > \u2603) {
                \u26036 = (double)\u2603 + 1.0;
            } else if (n2 < \u2603) {
                \u26036 = (double)\u2603 + 0.0;
            } else {
                \u2603 = false;
            }
            if (\u2603 > \u2603) {
                \u26037 = (double)\u2603 + 1.0;
            } else if (\u2603 < \u2603) {
                \u26037 = (double)\u2603 + 0.0;
            } else {
                \u2603 = false;
            }
            double \u26038 = 999.0;
            double \u26039 = 999.0;
            double \u260310 = 999.0;
            double \u260311 = vec3.xCoord - \u2603142.xCoord;
            double \u260312 = vec3.yCoord - \u2603142.yCoord;
            double \u260313 = vec3.zCoord - \u2603142.zCoord;
            if (bl4) {
                \u26038 = (\u26035 - \u2603142.xCoord) / \u260311;
            }
            if (\u2603) {
                \u26039 = (\u26036 - \u2603142.yCoord) / \u260312;
            }
            if (\u2603) {
                \u260310 = (\u26037 - \u2603142.zCoord) / \u260313;
            }
            if (\u26038 == -0.0) {
                \u26038 = -1.0E-4;
            }
            if (\u26039 == -0.0) {
                \u26039 = -1.0E-4;
            }
            if (\u260310 == -0.0) {
                \u260310 = -1.0E-4;
            }
            if (\u26038 < \u26039 && \u26038 < \u260310) {
                \u260315 = n > \u2603 ? EnumFacing.WEST : EnumFacing.EAST;
                \u2603142 = new Vec3(\u26035, \u2603142.yCoord + \u260312 * \u26038, \u2603142.zCoord + \u260313 * \u26038);
            } else if (\u26039 < \u260310) {
                int n2;
                \u260315 = n2 > \u2603 ? EnumFacing.DOWN : EnumFacing.UP;
                \u2603142 = new Vec3(\u2603142.xCoord + \u260311 * \u26039, \u26036, \u2603142.zCoord + \u260313 * \u26039);
            } else {
                \u260315 = \u2603 > \u2603 ? EnumFacing.NORTH : EnumFacing.SOUTH;
                \u2603142 = new Vec3(\u2603142.xCoord + \u260311 * \u260310, \u2603142.yCoord + \u260312 * \u260310, \u26037);
            }
            \u2603 = MathHelper.floor_double(\u2603142.xCoord) - (\u260315 == EnumFacing.EAST ? 1 : 0);
            \u2603 = MathHelper.floor_double(\u2603142.yCoord) - (\u260315 == EnumFacing.UP ? 1 : 0);
            \u2603 = MathHelper.floor_double(\u2603142.zCoord) - (\u260315 == EnumFacing.SOUTH ? 1 : 0);
            \u26032 = new BlockPos(\u2603, \u2603, \u2603);
            IBlockState iBlockState = this.getBlockState(\u26032);
            Block \u260316 = iBlockState.getBlock();
            if (bl2 && \u260316.getCollisionBoundingBox(this, \u26032, iBlockState) == null) continue;
            if (\u260316.canCollideCheck(iBlockState, bl)) {
                MovingObjectPosition movingObjectPosition = \u260316.collisionRayTrace(this, \u26032, \u2603142, vec3);
                if (movingObjectPosition == null) continue;
                return movingObjectPosition;
            }
            \u26033 = new MovingObjectPosition(MovingObjectPosition.MovingObjectType.MISS, \u2603142, \u260315, \u26032);
        }
        return bl32 ? \u26033 : null;
    }

    public void playSoundAtEntity(Entity entity, String string, float f, float f2) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).playSound(string, entity.posX, entity.posY, entity.posZ, f, f2);
        }
    }

    public void playSoundToNearExcept(EntityPlayer entityPlayer, String string, float f, float f2) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).playSoundToNearExcept(entityPlayer, string, entityPlayer.posX, entityPlayer.posY, entityPlayer.posZ, f, f2);
        }
    }

    public void playSoundEffect(double d, double d2, double d3, String string, float f, float f2) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).playSound(string, d, d2, d3, f, f2);
        }
    }

    public void playSound(double d, double d2, double d3, String string, float f, float f2, boolean bl) {
    }

    public void playRecord(BlockPos blockPos, String string) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).playRecord(string, blockPos);
        }
    }

    public void spawnParticle(EnumParticleTypes enumParticleTypes, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
        this.spawnParticle(enumParticleTypes.getParticleID(), enumParticleTypes.getShouldIgnoreRange(), d, d2, d3, d4, d5, d6, nArray);
    }

    public void spawnParticle(EnumParticleTypes enumParticleTypes, boolean bl, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
        this.spawnParticle(enumParticleTypes.getParticleID(), enumParticleTypes.getShouldIgnoreRange() | bl, d, d2, d3, d4, d5, d6, nArray);
    }

    private void spawnParticle(int n, boolean bl, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).spawnParticle(n, bl, d, d2, d3, d4, d5, d6, nArray);
        }
    }

    public boolean addWeatherEffect(Entity entity) {
        this.weatherEffects.add(entity);
        return true;
    }

    public boolean spawnEntityInWorld(Entity entity) {
        int n = MathHelper.floor_double(entity.posX / 16.0);
        \u2603 = MathHelper.floor_double(entity.posZ / 16.0);
        boolean \u26032 = entity.forceSpawn;
        if (entity instanceof EntityPlayer) {
            \u26032 = true;
        }
        if (\u26032 || this.isChunkLoaded(n, \u2603, true)) {
            if (entity instanceof EntityPlayer) {
                EntityPlayer entityPlayer = (EntityPlayer)entity;
                this.playerEntities.add(entityPlayer);
                this.updateAllPlayersSleepingFlag();
            }
            this.getChunkFromChunkCoords(n, \u2603).addEntity(entity);
            this.loadedEntityList.add(entity);
            this.onEntityAdded(entity);
            return true;
        }
        return false;
    }

    protected void onEntityAdded(Entity entity) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).onEntityAdded(entity);
        }
    }

    protected void onEntityRemoved(Entity entity) {
        for (int i = 0; i < this.worldAccesses.size(); ++i) {
            this.worldAccesses.get(i).onEntityRemoved(entity);
        }
    }

    public void removeEntity(Entity entity) {
        if (entity.riddenByEntity != null) {
            entity.riddenByEntity.mountEntity(null);
        }
        if (entity.ridingEntity != null) {
            entity.mountEntity(null);
        }
        entity.setDead();
        if (entity instanceof EntityPlayer) {
            this.playerEntities.remove(entity);
            this.updateAllPlayersSleepingFlag();
            this.onEntityRemoved(entity);
        }
    }

    public void removePlayerEntityDangerously(Entity entity) {
        entity.setDead();
        if (entity instanceof EntityPlayer) {
            this.playerEntities.remove(entity);
            this.updateAllPlayersSleepingFlag();
        }
        int n = entity.chunkCoordX;
        \u2603 = entity.chunkCoordZ;
        if (entity.addedToChunk && this.isChunkLoaded(n, \u2603, true)) {
            this.getChunkFromChunkCoords(n, \u2603).removeEntity(entity);
        }
        this.loadedEntityList.remove(entity);
        this.onEntityRemoved(entity);
    }

    public void addWorldAccess(IWorldAccess iWorldAccess) {
        this.worldAccesses.add(iWorldAccess);
    }

    public void removeWorldAccess(IWorldAccess iWorldAccess) {
        this.worldAccesses.remove(iWorldAccess);
    }

    public List<AxisAlignedBB> getCollidingBoundingBoxes(Entity entity, AxisAlignedBB axisAlignedBB) {
        ArrayList arrayList = Lists.newArrayList();
        int \u26032 = MathHelper.floor_double(axisAlignedBB.minX);
        int \u26033 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
        int \u26034 = MathHelper.floor_double(axisAlignedBB.minY);
        int \u26035 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
        int \u26036 = MathHelper.floor_double(axisAlignedBB.minZ);
        int \u26037 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
        WorldBorder \u26038 = this.getWorldBorder();
        boolean \u26039 = entity.isOutsideBorder();
        boolean \u260310 = this.isInsideBorder(\u26038, entity);
        IBlockState \u260311 = Blocks.stone.getDefaultState();
        BlockPos.MutableBlockPos \u260312 = new BlockPos.MutableBlockPos();
        for (int i = \u26032; i < \u26033; ++i) {
            for (\u2603 = \u26036; \u2603 < \u26037; ++\u2603) {
                if (!this.isBlockLoaded(\u260312.set(i, 64, \u2603))) continue;
                for (\u2603 = \u26034 - 1; \u2603 < \u26035; ++\u2603) {
                    \u260312.set(i, \u2603, \u2603);
                    if (\u26039 && \u260310) {
                        entity.setOutsideBorder(false);
                    } else if (!\u26039 && !\u260310) {
                        entity.setOutsideBorder(true);
                    }
                    IBlockState iBlockState = \u260311;
                    if (\u26038.contains(\u260312) || !\u260310) {
                        iBlockState = this.getBlockState(\u260312);
                    }
                    iBlockState.getBlock().addCollisionBoxesToList(this, \u260312, iBlockState, axisAlignedBB, arrayList, entity);
                }
            }
        }
        double d = 0.25;
        List<Entity> \u260313 = this.getEntitiesWithinAABBExcludingEntity(entity, axisAlignedBB.expand(d, d, d));
        for (int i = 0; i < \u260313.size(); ++i) {
            if (entity.riddenByEntity == \u260313 || entity.ridingEntity == \u260313) continue;
            AxisAlignedBB axisAlignedBB2 = \u260313.get(i).getCollisionBoundingBox();
            if (axisAlignedBB2 != null && axisAlignedBB2.intersectsWith(axisAlignedBB)) {
                arrayList.add(axisAlignedBB2);
            }
            if ((axisAlignedBB2 = entity.getCollisionBox(\u260313.get(i))) == null || !axisAlignedBB2.intersectsWith(axisAlignedBB)) continue;
            arrayList.add(axisAlignedBB2);
        }
        return arrayList;
    }

    public boolean isInsideBorder(WorldBorder worldBorder, Entity entity) {
        double d = worldBorder.minX();
        \u2603 = worldBorder.minZ();
        \u2603 = worldBorder.maxX();
        \u2603 = worldBorder.maxZ();
        if (entity.isOutsideBorder()) {
            d += 1.0;
            \u2603 += 1.0;
            \u2603 -= 1.0;
            \u2603 -= 1.0;
        } else {
            d -= 1.0;
            \u2603 -= 1.0;
            \u2603 += 1.0;
            \u2603 += 1.0;
        }
        return entity.posX > d && entity.posX < \u2603 && entity.posZ > \u2603 && entity.posZ < \u2603;
    }

    public List<AxisAlignedBB> getCollisionBoxes(AxisAlignedBB axisAlignedBB) {
        ArrayList arrayList = Lists.newArrayList();
        int \u26032 = MathHelper.floor_double(axisAlignedBB.minX);
        int \u26033 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
        int \u26034 = MathHelper.floor_double(axisAlignedBB.minY);
        int \u26035 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
        int \u26036 = MathHelper.floor_double(axisAlignedBB.minZ);
        int \u26037 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
        BlockPos.MutableBlockPos \u26038 = new BlockPos.MutableBlockPos();
        for (int i = \u26032; i < \u26033; ++i) {
            for (\u2603 = \u26036; \u2603 < \u26037; ++\u2603) {
                if (!this.isBlockLoaded(\u26038.set(i, 64, \u2603))) continue;
                for (\u2603 = \u26034 - 1; \u2603 < \u26035; ++\u2603) {
                    \u26038.set(i, \u2603, \u2603);
                    IBlockState iBlockState = i < -30000000 || i >= 30000000 || \u2603 < -30000000 || \u2603 >= 30000000 ? Blocks.bedrock.getDefaultState() : this.getBlockState(\u26038);
                    iBlockState.getBlock().addCollisionBoxesToList(this, \u26038, iBlockState, axisAlignedBB, arrayList, null);
                }
            }
        }
        return arrayList;
    }

    public int calculateSkylightSubtracted(float f) {
        \u2603 = this.getCelestialAngle(f);
        \u2603 = 1.0f - (MathHelper.cos(\u2603 * (float)Math.PI * 2.0f) * 2.0f + 0.5f);
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 = 1.0f - \u2603;
        \u2603 = (float)((double)\u2603 * (1.0 - (double)(this.getRainStrength(f) * 5.0f) / 16.0));
        \u2603 = (float)((double)\u2603 * (1.0 - (double)(this.getThunderStrength(f) * 5.0f) / 16.0));
        \u2603 = 1.0f - \u2603;
        return (int)(\u2603 * 11.0f);
    }

    public float getSunBrightness(float f) {
        \u2603 = this.getCelestialAngle(f);
        \u2603 = 1.0f - (MathHelper.cos(\u2603 * (float)Math.PI * 2.0f) * 2.0f + 0.2f);
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 = 1.0f - \u2603;
        \u2603 = (float)((double)\u2603 * (1.0 - (double)(this.getRainStrength(f) * 5.0f) / 16.0));
        \u2603 = (float)((double)\u2603 * (1.0 - (double)(this.getThunderStrength(f) * 5.0f) / 16.0));
        return \u2603 * 0.8f + 0.2f;
    }

    public Vec3 getSkyColor(Entity entity, float f) {
        float f2;
        \u2603 = this.getCelestialAngle(f);
        \u2603 = MathHelper.cos(\u2603 * (float)Math.PI * 2.0f) * 2.0f + 0.5f;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        int n = MathHelper.floor_double(entity.posX);
        \u2603 = MathHelper.floor_double(entity.posY);
        \u2603 = MathHelper.floor_double(entity.posZ);
        BlockPos \u26032 = new BlockPos(n, \u2603, \u2603);
        BiomeGenBase \u26033 = this.getBiomeGenForCoords(\u26032);
        float \u26034 = \u26033.getFloatTemperature(\u26032);
        \u2603 = \u26033.getSkyColorByTemp(\u26034);
        float \u26035 = (float)(\u2603 >> 16 & 0xFF) / 255.0f;
        float \u26036 = (float)(\u2603 >> 8 & 0xFF) / 255.0f;
        float \u26037 = (float)(\u2603 & 0xFF) / 255.0f;
        \u26035 *= \u2603;
        \u26036 *= \u2603;
        \u26037 *= \u2603;
        float \u26038 = this.getRainStrength(f);
        if (\u26038 > 0.0f) {
            f2 = (\u26035 * 0.3f + \u26036 * 0.59f + \u26037 * 0.11f) * 0.6f;
            \u2603 = 1.0f - \u26038 * 0.75f;
            \u26035 = \u26035 * \u2603 + f2 * (1.0f - \u2603);
            \u26036 = \u26036 * \u2603 + f2 * (1.0f - \u2603);
            \u26037 = \u26037 * \u2603 + f2 * (1.0f - \u2603);
        }
        if ((f2 = this.getThunderStrength(f)) > 0.0f) {
            \u2603 = (\u26035 * 0.3f + \u26036 * 0.59f + \u26037 * 0.11f) * 0.2f;
            \u2603 = 1.0f - f2 * 0.75f;
            \u26035 = \u26035 * \u2603 + \u2603 * (1.0f - \u2603);
            \u26036 = \u26036 * \u2603 + \u2603 * (1.0f - \u2603);
            \u26037 = \u26037 * \u2603 + \u2603 * (1.0f - \u2603);
        }
        if (this.lastLightningBolt > 0) {
            \u2603 = (float)this.lastLightningBolt - f;
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            \u26035 = \u26035 * (1.0f - (\u2603 *= 0.45f)) + 0.8f * \u2603;
            \u26036 = \u26036 * (1.0f - \u2603) + 0.8f * \u2603;
            \u26037 = \u26037 * (1.0f - \u2603) + 1.0f * \u2603;
        }
        return new Vec3(\u26035, \u26036, \u26037);
    }

    public float getCelestialAngle(float f) {
        return this.provider.calculateCelestialAngle(this.worldInfo.getWorldTime(), f);
    }

    public int getMoonPhase() {
        return this.provider.getMoonPhase(this.worldInfo.getWorldTime());
    }

    public float getCurrentMoonPhaseFactor() {
        return WorldProvider.moonPhaseFactors[this.provider.getMoonPhase(this.worldInfo.getWorldTime())];
    }

    public float getCelestialAngleRadians(float f) {
        \u2603 = this.getCelestialAngle(f);
        return \u2603 * (float)Math.PI * 2.0f;
    }

    public Vec3 getCloudColour(float f) {
        \u2603 = this.getCelestialAngle(f);
        \u2603 = MathHelper.cos(\u2603 * (float)Math.PI * 2.0f) * 2.0f + 0.5f;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 = (float)(this.cloudColour >> 16 & 0xFFL) / 255.0f;
        \u2603 = (float)(this.cloudColour >> 8 & 0xFFL) / 255.0f;
        \u2603 = (float)(this.cloudColour & 0xFFL) / 255.0f;
        \u2603 = this.getRainStrength(f);
        if (\u2603 > 0.0f) {
            \u2603 = (\u2603 * 0.3f + \u2603 * 0.59f + \u2603 * 0.11f) * 0.6f;
            \u2603 = 1.0f - \u2603 * 0.95f;
            \u2603 = \u2603 * \u2603 + \u2603 * (1.0f - \u2603);
            \u2603 = \u2603 * \u2603 + \u2603 * (1.0f - \u2603);
            \u2603 = \u2603 * \u2603 + \u2603 * (1.0f - \u2603);
        }
        \u2603 *= \u2603 * 0.9f + 0.1f;
        \u2603 *= \u2603 * 0.9f + 0.1f;
        \u2603 *= \u2603 * 0.85f + 0.15f;
        \u2603 = this.getThunderStrength(f);
        if (\u2603 > 0.0f) {
            \u2603 = (\u2603 * 0.3f + \u2603 * 0.59f + \u2603 * 0.11f) * 0.2f;
            \u2603 = 1.0f - \u2603 * 0.95f;
            \u2603 = \u2603 * \u2603 + \u2603 * (1.0f - \u2603);
            \u2603 = \u2603 * \u2603 + \u2603 * (1.0f - \u2603);
            \u2603 = \u2603 * \u2603 + \u2603 * (1.0f - \u2603);
        }
        return new Vec3(\u2603, \u2603, \u2603);
    }

    public Vec3 getFogColor(float f) {
        \u2603 = this.getCelestialAngle(f);
        return this.provider.getFogColor(\u2603, f);
    }

    public BlockPos getPrecipitationHeight(BlockPos blockPos) {
        return this.getChunkFromBlockCoords(blockPos).getPrecipitationHeight(blockPos);
    }

    public BlockPos getTopSolidOrLiquidBlock(BlockPos blockPos) {
        Chunk chunk = this.getChunkFromBlockCoords(blockPos);
        BlockPos \u26032 = new BlockPos(blockPos.getX(), chunk.getTopFilledSegment() + 16, blockPos.getZ());
        while (!(\u26032.getY() < 0 || (\u2603 = chunk.getBlock(\u2603 = \u26032.down()).getMaterial()).blocksMovement() && \u2603 != Material.leaves)) {
            \u26032 = \u2603;
        }
        return \u26032;
    }

    public float getStarBrightness(float f) {
        \u2603 = this.getCelestialAngle(f);
        \u2603 = 1.0f - (MathHelper.cos(\u2603 * (float)Math.PI * 2.0f) * 2.0f + 0.25f);
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        return \u2603 * \u2603 * 0.5f;
    }

    public void scheduleUpdate(BlockPos blockPos, Block block, int n) {
    }

    public void updateBlockTick(BlockPos blockPos, Block block, int n, int n2) {
    }

    public void scheduleBlockUpdate(BlockPos blockPos, Block block, int n, int n2) {
    }

    public void updateEntities() {
        int \u26035;
        int \u26034;
        Object object;
        int n;
        this.theProfiler.startSection("entities");
        this.theProfiler.startSection("global");
        for (n = 0; n < this.weatherEffects.size(); ++n) {
            object = this.weatherEffects.get(n);
            try {
                ++((Entity)object).ticksExisted;
                ((Entity)object).onUpdate();
            }
            catch (Throwable \u26032) {
                CrashReport crashReport = CrashReport.makeCrashReport(\u26032, "Ticking entity");
                CrashReportCategory \u26033 = crashReport.makeCategory("Entity being ticked");
                if (object == null) {
                    \u26033.addCrashSection("Entity", "~~NULL~~");
                } else {
                    ((Entity)object).addEntityCrashInfo(\u26033);
                }
                throw new ReportedException(crashReport);
            }
            if (!((Entity)object).isDead) continue;
            this.weatherEffects.remove(n--);
        }
        this.theProfiler.endStartSection("remove");
        this.loadedEntityList.removeAll(this.unloadedEntityList);
        for (n = 0; n < this.unloadedEntityList.size(); ++n) {
            object = this.unloadedEntityList.get(n);
            \u26034 = ((Entity)object).chunkCoordX;
            \u26035 = ((Entity)object).chunkCoordZ;
            if (!((Entity)object).addedToChunk || !this.isChunkLoaded(\u26034, \u26035, true)) continue;
            this.getChunkFromChunkCoords(\u26034, \u26035).removeEntity((Entity)object);
        }
        for (n = 0; n < this.unloadedEntityList.size(); ++n) {
            this.onEntityRemoved(this.unloadedEntityList.get(n));
        }
        this.unloadedEntityList.clear();
        this.theProfiler.endStartSection("regular");
        for (n = 0; n < this.loadedEntityList.size(); ++n) {
            object = this.loadedEntityList.get(n);
            if (((Entity)object).ridingEntity != null) {
                if (!((Entity)object).ridingEntity.isDead && ((Entity)object).ridingEntity.riddenByEntity == object) continue;
                ((Entity)object).ridingEntity.riddenByEntity = null;
                ((Entity)object).ridingEntity = null;
            }
            this.theProfiler.startSection("tick");
            if (!((Entity)object).isDead) {
                try {
                    this.updateEntity((Entity)object);
                }
                catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Ticking entity");
                    CrashReportCategory \u26036 = crashReport.makeCategory("Entity being ticked");
                    ((Entity)object).addEntityCrashInfo(\u26036);
                    throw new ReportedException(crashReport);
                }
            }
            this.theProfiler.endSection();
            this.theProfiler.startSection("remove");
            if (((Entity)object).isDead) {
                \u26034 = ((Entity)object).chunkCoordX;
                \u26035 = ((Entity)object).chunkCoordZ;
                if (((Entity)object).addedToChunk && this.isChunkLoaded(\u26034, \u26035, true)) {
                    this.getChunkFromChunkCoords(\u26034, \u26035).removeEntity((Entity)object);
                }
                this.loadedEntityList.remove(n--);
                this.onEntityRemoved((Entity)object);
            }
            this.theProfiler.endSection();
        }
        this.theProfiler.endStartSection("blockEntities");
        this.processingLoadedTiles = true;
        Iterator<TileEntity> iterator = this.tickableTileEntities.iterator();
        while (iterator.hasNext()) {
            object = iterator.next();
            if (!((TileEntity)object).isInvalid() && ((TileEntity)object).hasWorldObj() && this.isBlockLoaded(\u2603 = ((TileEntity)object).getPos()) && this.worldBorder.contains(\u2603)) {
                try {
                    ((ITickable)object).update();
                }
                catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Ticking block entity");
                    CrashReportCategory \u26037 = crashReport.makeCategory("Block entity being ticked");
                    ((TileEntity)object).addInfoToCrashReport(\u26037);
                    throw new ReportedException(crashReport);
                }
            }
            if (!((TileEntity)object).isInvalid()) continue;
            iterator.remove();
            this.loadedTileEntityList.remove(object);
            if (!this.isBlockLoaded(((TileEntity)object).getPos())) continue;
            this.getChunkFromBlockCoords(((TileEntity)object).getPos()).removeTileEntity(((TileEntity)object).getPos());
        }
        this.processingLoadedTiles = false;
        if (!this.tileEntitiesToBeRemoved.isEmpty()) {
            this.tickableTileEntities.removeAll(this.tileEntitiesToBeRemoved);
            this.loadedTileEntityList.removeAll(this.tileEntitiesToBeRemoved);
            this.tileEntitiesToBeRemoved.clear();
        }
        this.theProfiler.endStartSection("pendingBlockEntities");
        if (!this.addedTileEntityList.isEmpty()) {
            for (int i = 0; i < this.addedTileEntityList.size(); ++i) {
                TileEntity tileEntity = this.addedTileEntityList.get(i);
                if (tileEntity.isInvalid()) continue;
                if (!this.loadedTileEntityList.contains(tileEntity)) {
                    this.addTileEntity(tileEntity);
                }
                if (this.isBlockLoaded(tileEntity.getPos())) {
                    this.getChunkFromBlockCoords(tileEntity.getPos()).addTileEntity(tileEntity.getPos(), tileEntity);
                }
                this.markBlockForUpdate(tileEntity.getPos());
            }
            this.addedTileEntityList.clear();
        }
        this.theProfiler.endSection();
        this.theProfiler.endSection();
    }

    public boolean addTileEntity(TileEntity tileEntity) {
        boolean bl = this.loadedTileEntityList.add(tileEntity);
        if (bl && tileEntity instanceof ITickable) {
            this.tickableTileEntities.add(tileEntity);
        }
        return bl;
    }

    public void addTileEntities(Collection<TileEntity> collection) {
        if (this.processingLoadedTiles) {
            this.addedTileEntityList.addAll(collection);
        } else {
            for (TileEntity tileEntity : collection) {
                this.loadedTileEntityList.add(tileEntity);
                if (!(tileEntity instanceof ITickable)) continue;
                this.tickableTileEntities.add(tileEntity);
            }
        }
    }

    public void updateEntity(Entity entity) {
        this.updateEntityWithOptionalForce(entity, true);
    }

    public void updateEntityWithOptionalForce(Entity entity, boolean bl) {
        int n = MathHelper.floor_double(entity.posX);
        \u2603 = MathHelper.floor_double(entity.posZ);
        \u2603 = 32;
        if (bl && !this.isAreaLoaded(n - \u2603, 0, \u2603 - \u2603, n + \u2603, 0, \u2603 + \u2603, true)) {
            return;
        }
        entity.lastTickPosX = entity.posX;
        entity.lastTickPosY = entity.posY;
        entity.lastTickPosZ = entity.posZ;
        entity.prevRotationYaw = entity.rotationYaw;
        entity.prevRotationPitch = entity.rotationPitch;
        if (bl && entity.addedToChunk) {
            ++entity.ticksExisted;
            if (entity.ridingEntity != null) {
                entity.updateRidden();
            } else {
                entity.onUpdate();
            }
        }
        this.theProfiler.startSection("chunkCheck");
        if (Double.isNaN(entity.posX) || Double.isInfinite(entity.posX)) {
            entity.posX = entity.lastTickPosX;
        }
        if (Double.isNaN(entity.posY) || Double.isInfinite(entity.posY)) {
            entity.posY = entity.lastTickPosY;
        }
        if (Double.isNaN(entity.posZ) || Double.isInfinite(entity.posZ)) {
            entity.posZ = entity.lastTickPosZ;
        }
        if (Double.isNaN(entity.rotationPitch) || Double.isInfinite(entity.rotationPitch)) {
            entity.rotationPitch = entity.prevRotationPitch;
        }
        if (Double.isNaN(entity.rotationYaw) || Double.isInfinite(entity.rotationYaw)) {
            entity.rotationYaw = entity.prevRotationYaw;
        }
        \u2603 = MathHelper.floor_double(entity.posX / 16.0);
        \u2603 = MathHelper.floor_double(entity.posY / 16.0);
        \u2603 = MathHelper.floor_double(entity.posZ / 16.0);
        if (!entity.addedToChunk || entity.chunkCoordX != \u2603 || entity.chunkCoordY != \u2603 || entity.chunkCoordZ != \u2603) {
            if (entity.addedToChunk && this.isChunkLoaded(entity.chunkCoordX, entity.chunkCoordZ, true)) {
                this.getChunkFromChunkCoords(entity.chunkCoordX, entity.chunkCoordZ).removeEntityAtIndex(entity, entity.chunkCoordY);
            }
            if (this.isChunkLoaded(\u2603, \u2603, true)) {
                entity.addedToChunk = true;
                this.getChunkFromChunkCoords(\u2603, \u2603).addEntity(entity);
            } else {
                entity.addedToChunk = false;
            }
        }
        this.theProfiler.endSection();
        if (bl && entity.addedToChunk && entity.riddenByEntity != null) {
            if (entity.riddenByEntity.isDead || entity.riddenByEntity.ridingEntity != entity) {
                entity.riddenByEntity.ridingEntity = null;
                entity.riddenByEntity = null;
            } else {
                this.updateEntity(entity.riddenByEntity);
            }
        }
    }

    public boolean checkNoEntityCollision(AxisAlignedBB axisAlignedBB) {
        return this.checkNoEntityCollision(axisAlignedBB, null);
    }

    public boolean checkNoEntityCollision(AxisAlignedBB axisAlignedBB, Entity entity) {
        List<Entity> list = this.getEntitiesWithinAABBExcludingEntity(null, axisAlignedBB);
        for (int i = 0; i < list.size(); ++i) {
            Entity entity2 = list.get(i);
            if (entity2.isDead || !entity2.preventEntitySpawning || entity2 == entity || entity != null && (entity.ridingEntity == entity2 || entity.riddenByEntity == entity2)) continue;
            return false;
        }
        return true;
    }

    public boolean checkBlockCollision(AxisAlignedBB axisAlignedBB) {
        int n = MathHelper.floor_double(axisAlignedBB.minX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minZ);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxZ);
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos();
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    Block block = this.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock();
                    if (block.getMaterial() == Material.air) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isAnyLiquid(AxisAlignedBB axisAlignedBB) {
        int n = MathHelper.floor_double(axisAlignedBB.minX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minZ);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxZ);
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos();
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    Block block = this.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock();
                    if (!block.getMaterial().isLiquid()) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isFlammableWithin(AxisAlignedBB axisAlignedBB) {
        int n = MathHelper.floor_double(axisAlignedBB.minX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minZ);
        if (this.isAreaLoaded(n, \u2603, \u2603, \u2603, \u2603, \u2603 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0), true)) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            for (int i = n; i < \u2603; ++i) {
                for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                    for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                        Block block = this.getBlockState(mutableBlockPos.set(i, \u2603, \u2603)).getBlock();
                        if (block != Blocks.fire && block != Blocks.flowing_lava && block != Blocks.lava) continue;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean handleMaterialAcceleration(AxisAlignedBB axisAlignedBB, Material material, Entity entity) {
        int n = MathHelper.floor_double(axisAlignedBB.minX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minZ);
        if (!this.isAreaLoaded(n, \u2603, \u2603, \u2603, \u2603, \u2603 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0), true)) {
            return false;
        }
        boolean \u26032 = false;
        Vec3 \u26033 = new Vec3(0.0, 0.0, 0.0);
        BlockPos.MutableBlockPos \u26034 = new BlockPos.MutableBlockPos();
        for (\u2603 = n; \u2603 < \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                    \u26034.set(\u2603, \u2603, \u2603);
                    IBlockState iBlockState = this.getBlockState(\u26034);
                    Block \u26035 = iBlockState.getBlock();
                    if (\u26035.getMaterial() != material || !((double)\u2603 >= (\u2603 = (double)((float)(\u2603 + 1) - BlockLiquid.getLiquidHeightPercent(iBlockState.getValue(BlockLiquid.LEVEL)))))) continue;
                    \u26032 = true;
                    \u26033 = \u26035.modifyAcceleration(this, \u26034, entity, \u26033);
                }
            }
        }
        if (\u26033.lengthVector() > 0.0 && entity.isPushedByWater()) {
            \u26033 = \u26033.normalize();
            double d = 0.014;
            entity.motionX += \u26033.xCoord * d;
            entity.motionY += \u26033.yCoord * d;
            entity.motionZ += \u26033.zCoord * d;
        }
        return \u26032;
    }

    public boolean isMaterialInBB(AxisAlignedBB axisAlignedBB, Material material) {
        int n = MathHelper.floor_double(axisAlignedBB.minX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minZ);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos();
        for (\u2603 = n; \u2603 < \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                    if (this.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock().getMaterial() != material) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isAABBInMaterial(AxisAlignedBB axisAlignedBB, Material material) {
        int n = MathHelper.floor_double(axisAlignedBB.minX);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxX + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minY);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxY + 1.0);
        \u2603 = MathHelper.floor_double(axisAlignedBB.minZ);
        \u2603 = MathHelper.floor_double(axisAlignedBB.maxZ + 1.0);
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos();
        for (\u2603 = n; \u2603 < \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                for (\u2603 = \u2603; \u2603 < \u2603; ++\u2603) {
                    IBlockState iBlockState = this.getBlockState(\u26032.set(\u2603, \u2603, \u2603));
                    Block \u26033 = iBlockState.getBlock();
                    if (\u26033.getMaterial() != material) continue;
                    int \u26034 = iBlockState.getValue(BlockLiquid.LEVEL);
                    double \u26035 = \u2603 + 1;
                    if (\u26034 < 8) {
                        \u26035 = (double)(\u2603 + 1) - (double)\u26034 / 8.0;
                    }
                    if (!(\u26035 >= axisAlignedBB.minY)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    public Explosion createExplosion(Entity entity, double d, double d2, double d3, float f, boolean bl) {
        return this.newExplosion(entity, d, d2, d3, f, false, bl);
    }

    public Explosion newExplosion(Entity entity, double d, double d2, double d3, float f, boolean bl, boolean bl2) {
        Explosion explosion = new Explosion(this, entity, d, d2, d3, f, bl, bl2);
        explosion.doExplosionA();
        explosion.doExplosionB(true);
        return explosion;
    }

    public float getBlockDensity(Vec3 vec3, AxisAlignedBB axisAlignedBB) {
        double d = 1.0 / ((axisAlignedBB.maxX - axisAlignedBB.minX) * 2.0 + 1.0);
        \u2603 = 1.0 / ((axisAlignedBB.maxY - axisAlignedBB.minY) * 2.0 + 1.0);
        \u2603 = 1.0 / ((axisAlignedBB.maxZ - axisAlignedBB.minZ) * 2.0 + 1.0);
        \u2603 = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        \u2603 = (1.0 - Math.floor(1.0 / \u2603) * \u2603) / 2.0;
        if (d < 0.0 || \u2603 < 0.0 || \u2603 < 0.0) {
            return 0.0f;
        }
        int \u26032 = 0;
        int \u26033 = 0;
        float \u26034 = 0.0f;
        while (\u26034 <= 1.0f) {
            float f = 0.0f;
            while (f <= 1.0f) {
                \u26035 = 0.0f;
                while (\u26035 <= 1.0f) {
                    double d2 = axisAlignedBB.minX + (axisAlignedBB.maxX - axisAlignedBB.minX) * (double)\u26034;
                    \u2603 = axisAlignedBB.minY + (axisAlignedBB.maxY - axisAlignedBB.minY) * (double)f;
                    \u2603 = axisAlignedBB.minZ + (axisAlignedBB.maxZ - axisAlignedBB.minZ) * (double)\u26035;
                    if (this.rayTraceBlocks(new Vec3(d2 + \u2603, \u2603, \u2603 + \u2603), vec3) == null) {
                        ++\u26032;
                    }
                    ++\u26033;
                    float \u26035 = (float)((double)\u26035 + \u2603);
                }
                f = (float)((double)f + \u2603);
            }
            \u26034 = (float)((double)\u26034 + d);
        }
        return (float)\u26032 / (float)\u26033;
    }

    public boolean extinguishFire(EntityPlayer entityPlayer, BlockPos blockPos, EnumFacing enumFacing) {
        if (this.getBlockState(blockPos = blockPos.offset(enumFacing)).getBlock() == Blocks.fire) {
            this.playAuxSFXAtEntity(entityPlayer, 1004, blockPos, 0);
            this.setBlockToAir(blockPos);
            return true;
        }
        return false;
    }

    public String getDebugLoadedEntities() {
        return "All: " + this.loadedEntityList.size();
    }

    public String getProviderName() {
        return this.chunkProvider.makeString();
    }

    @Override
    public TileEntity getTileEntity(BlockPos blockPos) {
        TileEntity tileEntity;
        int n;
        if (!this.isValid(blockPos)) {
            return null;
        }
        TileEntity tileEntity2 = null;
        if (this.processingLoadedTiles) {
            for (n = 0; n < this.addedTileEntityList.size(); ++n) {
                tileEntity = this.addedTileEntityList.get(n);
                if (tileEntity.isInvalid() || !tileEntity.getPos().equals(blockPos)) continue;
                tileEntity2 = tileEntity;
                break;
            }
        }
        if (tileEntity2 == null) {
            tileEntity2 = this.getChunkFromBlockCoords(blockPos).getTileEntity(blockPos, Chunk.EnumCreateEntityType.IMMEDIATE);
        }
        if (tileEntity2 == null) {
            for (n = 0; n < this.addedTileEntityList.size(); ++n) {
                tileEntity = this.addedTileEntityList.get(n);
                if (tileEntity.isInvalid() || !tileEntity.getPos().equals(blockPos)) continue;
                tileEntity2 = tileEntity;
                break;
            }
        }
        return tileEntity2;
    }

    public void setTileEntity(BlockPos blockPos, TileEntity tileEntity2) {
        if (tileEntity2 != null && !tileEntity2.isInvalid()) {
            TileEntity tileEntity2;
            if (this.processingLoadedTiles) {
                tileEntity2.setPos(blockPos);
                Iterator<TileEntity> iterator = this.addedTileEntityList.iterator();
                while (iterator.hasNext()) {
                    TileEntity tileEntity3 = iterator.next();
                    if (!tileEntity3.getPos().equals(blockPos)) continue;
                    tileEntity3.invalidate();
                    iterator.remove();
                }
                this.addedTileEntityList.add(tileEntity2);
            } else {
                this.addTileEntity(tileEntity2);
                this.getChunkFromBlockCoords(blockPos).addTileEntity(blockPos, tileEntity2);
            }
        }
    }

    public void removeTileEntity(BlockPos blockPos) {
        TileEntity tileEntity = this.getTileEntity(blockPos);
        if (tileEntity != null && this.processingLoadedTiles) {
            tileEntity.invalidate();
            this.addedTileEntityList.remove(tileEntity);
        } else {
            if (tileEntity != null) {
                this.addedTileEntityList.remove(tileEntity);
                this.loadedTileEntityList.remove(tileEntity);
                this.tickableTileEntities.remove(tileEntity);
            }
            this.getChunkFromBlockCoords(blockPos).removeTileEntity(blockPos);
        }
    }

    public void markTileEntityForRemoval(TileEntity tileEntity) {
        this.tileEntitiesToBeRemoved.add(tileEntity);
    }

    public boolean isBlockFullCube(BlockPos blockPos) {
        IBlockState iBlockState = this.getBlockState(blockPos);
        AxisAlignedBB \u26032 = iBlockState.getBlock().getCollisionBoundingBox(this, blockPos, iBlockState);
        return \u26032 != null && \u26032.getAverageEdgeLength() >= 1.0;
    }

    public static boolean doesBlockHaveSolidTopSurface(IBlockAccess iBlockAccess, BlockPos blockPos) {
        IBlockState iBlockState = iBlockAccess.getBlockState(blockPos);
        Block \u26032 = iBlockState.getBlock();
        if (\u26032.getMaterial().isOpaque() && \u26032.isFullCube()) {
            return true;
        }
        if (\u26032 instanceof BlockStairs) {
            return iBlockState.getValue(BlockStairs.HALF) == BlockStairs.EnumHalf.TOP;
        }
        if (\u26032 instanceof BlockSlab) {
            return iBlockState.getValue(BlockSlab.HALF) == BlockSlab.EnumBlockHalf.TOP;
        }
        if (\u26032 instanceof BlockHopper) {
            return true;
        }
        if (\u26032 instanceof BlockSnow) {
            return iBlockState.getValue(BlockSnow.LAYERS) == 7;
        }
        return false;
    }

    public boolean isBlockNormalCube(BlockPos blockPos, boolean bl) {
        if (!this.isValid(blockPos)) {
            return bl;
        }
        Chunk chunk = this.chunkProvider.provideChunk(blockPos);
        if (chunk.isEmpty()) {
            return bl;
        }
        Block \u26032 = this.getBlockState(blockPos).getBlock();
        return \u26032.getMaterial().isOpaque() && \u26032.isFullCube();
    }

    public void calculateInitialSkylight() {
        int n = this.calculateSkylightSubtracted(1.0f);
        if (n != this.skylightSubtracted) {
            this.skylightSubtracted = n;
        }
    }

    public void setAllowedSpawnTypes(boolean bl, boolean bl2) {
        this.spawnHostileMobs = bl;
        this.spawnPeacefulMobs = bl2;
    }

    public void tick() {
        this.updateWeather();
    }

    protected void calculateInitialWeather() {
        if (this.worldInfo.isRaining()) {
            this.rainingStrength = 1.0f;
            if (this.worldInfo.isThundering()) {
                this.thunderingStrength = 1.0f;
            }
        }
    }

    protected void updateWeather() {
        if (this.provider.getHasNoSky()) {
            return;
        }
        if (this.isRemote) {
            return;
        }
        int n = this.worldInfo.getCleanWeatherTime();
        if (n > 0) {
            this.worldInfo.setCleanWeatherTime(--n);
            this.worldInfo.setThunderTime(this.worldInfo.isThundering() ? 1 : 2);
            this.worldInfo.setRainTime(this.worldInfo.isRaining() ? 1 : 2);
        }
        if ((\u2603 = this.worldInfo.getThunderTime()) <= 0) {
            if (this.worldInfo.isThundering()) {
                this.worldInfo.setThunderTime(this.rand.nextInt(12000) + 3600);
            } else {
                this.worldInfo.setThunderTime(this.rand.nextInt(168000) + 12000);
            }
        } else {
            this.worldInfo.setThunderTime(--\u2603);
            if (\u2603 <= 0) {
                this.worldInfo.setThundering(!this.worldInfo.isThundering());
            }
        }
        this.prevThunderingStrength = this.thunderingStrength;
        this.thunderingStrength = this.worldInfo.isThundering() ? (float)((double)this.thunderingStrength + 0.01) : (float)((double)this.thunderingStrength - 0.01);
        this.thunderingStrength = MathHelper.clamp_float(this.thunderingStrength, 0.0f, 1.0f);
        \u2603 = this.worldInfo.getRainTime();
        if (\u2603 <= 0) {
            if (this.worldInfo.isRaining()) {
                this.worldInfo.setRainTime(this.rand.nextInt(12000) + 12000);
            } else {
                this.worldInfo.setRainTime(this.rand.nextInt(168000) + 12000);
            }
        } else {
            this.worldInfo.setRainTime(--\u2603);
            if (\u2603 <= 0) {
                this.worldInfo.setRaining(!this.worldInfo.isRaining());
            }
        }
        this.prevRainingStrength = this.rainingStrength;
        this.rainingStrength = this.worldInfo.isRaining() ? (float)((double)this.rainingStrength + 0.01) : (float)((double)this.rainingStrength - 0.01);
        this.rainingStrength = MathHelper.clamp_float(this.rainingStrength, 0.0f, 1.0f);
    }

    protected void setActivePlayerChunksAndCheckLight() {
        int \u26034;
        int \u26033;
        int \u26032;
        EntityPlayer \u26035;
        int n;
        this.activeChunkSet.clear();
        this.theProfiler.startSection("buildList");
        for (n = 0; n < this.playerEntities.size(); ++n) {
            \u26035 = this.playerEntities.get(n);
            \u26032 = MathHelper.floor_double(\u26035.posX / 16.0);
            \u26033 = MathHelper.floor_double(\u26035.posZ / 16.0);
            \u26034 = this.getRenderDistanceChunks();
            for (int i = -\u26034; i <= \u26034; ++i) {
                for (\u2603 = -\u26034; \u2603 <= \u26034; ++\u2603) {
                    this.activeChunkSet.add(new ChunkCoordIntPair(i + \u26032, \u2603 + \u26033));
                }
            }
        }
        this.theProfiler.endSection();
        if (this.ambientTickCountdown > 0) {
            --this.ambientTickCountdown;
        }
        this.theProfiler.startSection("playerCheckLight");
        if (!this.playerEntities.isEmpty()) {
            n = this.rand.nextInt(this.playerEntities.size());
            \u26035 = this.playerEntities.get(n);
            \u26032 = MathHelper.floor_double(\u26035.posX) + this.rand.nextInt(11) - 5;
            \u26033 = MathHelper.floor_double(\u26035.posY) + this.rand.nextInt(11) - 5;
            \u26034 = MathHelper.floor_double(\u26035.posZ) + this.rand.nextInt(11) - 5;
            this.checkLight(new BlockPos(\u26032, \u26033, \u26034));
        }
        this.theProfiler.endSection();
    }

    protected abstract int getRenderDistanceChunks();

    protected void playMoodSoundAndCheckLight(int n, int n2, Chunk chunk) {
        this.theProfiler.endStartSection("moodSound");
        if (this.ambientTickCountdown == 0 && !this.isRemote) {
            this.updateLCG = this.updateLCG * 3 + 1013904223;
            int n3 = this.updateLCG >> 2;
            \u2603 = n3 & 0xF;
            \u2603 = n3 >> 8 & 0xF;
            \u2603 = n3 >> 16 & 0xFF;
            BlockPos \u26032 = new BlockPos(\u2603, \u2603, \u2603);
            Block \u26033 = chunk.getBlock(\u26032);
            if (\u26033.getMaterial() == Material.air && this.getLight(\u26032) <= this.rand.nextInt(8) && this.getLightFor(EnumSkyBlock.SKY, \u26032) <= 0 && (\u2603 = this.getClosestPlayer((double)(\u2603 += n) + 0.5, (double)\u2603 + 0.5, (double)(\u2603 += n2) + 0.5, 8.0)) != null && \u2603.getDistanceSq((double)\u2603 + 0.5, (double)\u2603 + 0.5, (double)\u2603 + 0.5) > 4.0) {
                this.playSoundEffect((double)\u2603 + 0.5, (double)\u2603 + 0.5, (double)\u2603 + 0.5, "ambient.cave.cave", 0.7f, 0.8f + this.rand.nextFloat() * 0.2f);
                this.ambientTickCountdown = this.rand.nextInt(12000) + 6000;
            }
        }
        this.theProfiler.endStartSection("checkLight");
        chunk.enqueueRelightChecks();
    }

    protected void updateBlocks() {
        this.setActivePlayerChunksAndCheckLight();
    }

    public void forceBlockUpdateTick(Block block, BlockPos blockPos, Random random) {
        this.scheduledUpdatesAreImmediate = true;
        block.updateTick(this, blockPos, this.getBlockState(blockPos), random);
        this.scheduledUpdatesAreImmediate = false;
    }

    public boolean canBlockFreezeWater(BlockPos blockPos) {
        return this.canBlockFreeze(blockPos, false);
    }

    public boolean canBlockFreezeNoWater(BlockPos blockPos) {
        return this.canBlockFreeze(blockPos, true);
    }

    public boolean canBlockFreeze(BlockPos blockPos, boolean bl) {
        BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
        float \u26032 = biomeGenBase.getFloatTemperature(blockPos);
        if (\u26032 > 0.15f) {
            return false;
        }
        if (blockPos.getY() >= 0 && blockPos.getY() < 256 && this.getLightFor(EnumSkyBlock.BLOCK, blockPos) < 10 && ((\u2603 = (\u2603 = this.getBlockState(blockPos)).getBlock()) == Blocks.water || \u2603 == Blocks.flowing_water) && \u2603.getValue(BlockLiquid.LEVEL) == 0) {
            if (!bl) {
                return true;
            }
            boolean bl2 = \u2603 = this.isWater(blockPos.west()) && this.isWater(blockPos.east()) && this.isWater(blockPos.north()) && this.isWater(blockPos.south());
            if (!\u2603) {
                return true;
            }
        }
        return false;
    }

    private boolean isWater(BlockPos blockPos) {
        return this.getBlockState(blockPos).getBlock().getMaterial() == Material.water;
    }

    public boolean canSnowAt(BlockPos blockPos, boolean bl) {
        BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
        float \u26032 = biomeGenBase.getFloatTemperature(blockPos);
        if (\u26032 > 0.15f) {
            return false;
        }
        if (!bl) {
            return true;
        }
        return blockPos.getY() >= 0 && blockPos.getY() < 256 && this.getLightFor(EnumSkyBlock.BLOCK, blockPos) < 10 && (\u2603 = this.getBlockState(blockPos).getBlock()).getMaterial() == Material.air && Blocks.snow_layer.canPlaceBlockAt(this, blockPos);
    }

    public boolean checkLight(BlockPos blockPos) {
        boolean bl = false;
        if (!this.provider.getHasNoSky()) {
            bl |= this.checkLightFor(EnumSkyBlock.SKY, blockPos);
        }
        return bl |= this.checkLightFor(EnumSkyBlock.BLOCK, blockPos);
    }

    private int getRawLight(BlockPos blockPos, EnumSkyBlock enumSkyBlock) {
        if (enumSkyBlock == EnumSkyBlock.SKY && this.canSeeSky(blockPos)) {
            return 15;
        }
        Block block = this.getBlockState(blockPos).getBlock();
        int \u26032 = enumSkyBlock == EnumSkyBlock.SKY ? 0 : block.getLightValue();
        int \u26033 = block.getLightOpacity();
        if (\u26033 >= 15 && block.getLightValue() > 0) {
            \u26033 = 1;
        }
        if (\u26033 < 1) {
            \u26033 = 1;
        }
        if (\u26033 >= 15) {
            return 0;
        }
        if (\u26032 >= 14) {
            return \u26032;
        }
        for (EnumFacing enumFacing : EnumFacing.values()) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            int \u26034 = this.getLightFor(enumSkyBlock, blockPos2) - \u26033;
            if (\u26034 > \u26032) {
                \u26032 = \u26034;
            }
            if (\u26032 < 14) continue;
            return \u26032;
        }
        return \u26032;
    }

    public boolean checkLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
        int \u26032;
        if (!this.isAreaLoaded(blockPos, 17, false)) {
            return false;
        }
        int n = 0;
        \u2603 = 0;
        this.theProfiler.startSection("getBrightness");
        \u2603 = this.getLightFor(enumSkyBlock, blockPos);
        \u2603 = this.getRawLight(blockPos, enumSkyBlock);
        \u2603 = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        if (\u2603 > \u2603) {
            this.lightUpdateBlockList[\u2603++] = 133152;
        } else if (\u2603 < \u2603) {
            this.lightUpdateBlockList[\u2603++] = 0x20820 | \u2603 << 18;
            while (n < \u2603) {
                \u2603 = this.lightUpdateBlockList[n++];
                \u2603 = (\u2603 & 0x3F) - 32 + \u2603;
                \u2603 = (\u2603 >> 6 & 0x3F) - 32 + \u2603;
                \u2603 = (\u2603 >> 12 & 0x3F) - 32 + \u2603;
                \u2603 = \u2603 >> 18 & 0xF;
                BlockPos blockPos2 = new BlockPos(\u2603, \u2603, \u2603);
                \u26032 = this.getLightFor(enumSkyBlock, blockPos2);
                if (\u26032 != \u2603) continue;
                this.setLightFor(enumSkyBlock, blockPos2, 0);
                if (\u2603 <= 0 || (\u26035 = MathHelper.abs_int(\u2603 - \u2603)) + (\u26036 = MathHelper.abs_int(\u2603 - \u2603)) + (\u26037 = MathHelper.abs_int(\u2603 - \u2603)) >= 17) continue;
                BlockPos.MutableBlockPos \u26033 = new BlockPos.MutableBlockPos();
                for (EnumFacing enumFacing : EnumFacing.values()) {
                    int n2 = \u2603 + enumFacing.getFrontOffsetX();
                    \u2603 = \u2603 + enumFacing.getFrontOffsetY();
                    \u2603 = \u2603 + enumFacing.getFrontOffsetZ();
                    \u26033.set(n2, \u2603, \u2603);
                    \u2603 = Math.max(1, this.getBlockState(\u26033).getBlock().getLightOpacity());
                    \u26032 = this.getLightFor(enumSkyBlock, \u26033);
                    if (\u26032 != \u2603 - \u2603 || \u2603 >= this.lightUpdateBlockList.length) continue;
                    this.lightUpdateBlockList[\u2603++] = n2 - \u2603 + 32 | \u2603 - \u2603 + 32 << 6 | \u2603 - \u2603 + 32 << 12 | \u2603 - \u2603 << 18;
                }
            }
            n = 0;
        }
        this.theProfiler.endSection();
        this.theProfiler.startSection("checkedPosition < toCheckCount");
        while (n < \u2603) {
            \u2603 = this.lightUpdateBlockList[n++];
            \u2603 = (\u2603 & 0x3F) - 32 + \u2603;
            \u2603 = (\u2603 >> 6 & 0x3F) - 32 + \u2603;
            \u2603 = (\u2603 >> 12 & 0x3F) - 32 + \u2603;
            BlockPos blockPos3 = new BlockPos(\u2603, \u2603, \u2603);
            int \u26034 = this.getLightFor(enumSkyBlock, blockPos3);
            \u26032 = this.getRawLight(blockPos3, enumSkyBlock);
            if (\u26032 == \u26034) continue;
            this.setLightFor(enumSkyBlock, blockPos3, \u26032);
            if (\u26032 <= \u26034) continue;
            int \u26035 = Math.abs(\u2603 - \u2603);
            int \u26036 = Math.abs(\u2603 - \u2603);
            int \u26037 = Math.abs(\u2603 - \u2603);
            boolean bl = \u2603 = \u2603 < this.lightUpdateBlockList.length - 6;
            if (\u26035 + \u26036 + \u26037 >= 17 || !\u2603) continue;
            if (this.getLightFor(enumSkyBlock, blockPos3.west()) < \u26032) {
                this.lightUpdateBlockList[\u2603++] = \u2603 - 1 - \u2603 + 32 + (\u2603 - \u2603 + 32 << 6) + (\u2603 - \u2603 + 32 << 12);
            }
            if (this.getLightFor(enumSkyBlock, blockPos3.east()) < \u26032) {
                this.lightUpdateBlockList[\u2603++] = \u2603 + 1 - \u2603 + 32 + (\u2603 - \u2603 + 32 << 6) + (\u2603 - \u2603 + 32 << 12);
            }
            if (this.getLightFor(enumSkyBlock, blockPos3.down()) < \u26032) {
                this.lightUpdateBlockList[\u2603++] = \u2603 - \u2603 + 32 + (\u2603 - 1 - \u2603 + 32 << 6) + (\u2603 - \u2603 + 32 << 12);
            }
            if (this.getLightFor(enumSkyBlock, blockPos3.up()) < \u26032) {
                this.lightUpdateBlockList[\u2603++] = \u2603 - \u2603 + 32 + (\u2603 + 1 - \u2603 + 32 << 6) + (\u2603 - \u2603 + 32 << 12);
            }
            if (this.getLightFor(enumSkyBlock, blockPos3.north()) < \u26032) {
                this.lightUpdateBlockList[\u2603++] = \u2603 - \u2603 + 32 + (\u2603 - \u2603 + 32 << 6) + (\u2603 - 1 - \u2603 + 32 << 12);
            }
            if (this.getLightFor(enumSkyBlock, blockPos3.south()) >= \u26032) continue;
            this.lightUpdateBlockList[\u2603++] = \u2603 - \u2603 + 32 + (\u2603 - \u2603 + 32 << 6) + (\u2603 + 1 - \u2603 + 32 << 12);
        }
        this.theProfiler.endSection();
        return true;
    }

    public boolean tickUpdates(boolean bl) {
        return false;
    }

    public List<NextTickListEntry> getPendingBlockUpdates(Chunk chunk, boolean bl) {
        return null;
    }

    public List<NextTickListEntry> func_175712_a(StructureBoundingBox structureBoundingBox, boolean bl) {
        return null;
    }

    public List<Entity> getEntitiesWithinAABBExcludingEntity(Entity entity, AxisAlignedBB axisAlignedBB) {
        return this.getEntitiesInAABBexcluding(entity, axisAlignedBB, EntitySelectors.NOT_SPECTATING);
    }

    public List<Entity> getEntitiesInAABBexcluding(Entity entity, AxisAlignedBB axisAlignedBB, Predicate<? super Entity> predicate) {
        ArrayList arrayList = Lists.newArrayList();
        int \u26032 = MathHelper.floor_double((axisAlignedBB.minX - 2.0) / 16.0);
        int \u26033 = MathHelper.floor_double((axisAlignedBB.maxX + 2.0) / 16.0);
        int \u26034 = MathHelper.floor_double((axisAlignedBB.minZ - 2.0) / 16.0);
        int \u26035 = MathHelper.floor_double((axisAlignedBB.maxZ + 2.0) / 16.0);
        for (int i = \u26032; i <= \u26033; ++i) {
            for (\u2603 = \u26034; \u2603 <= \u26035; ++\u2603) {
                if (!this.isChunkLoaded(i, \u2603, true)) continue;
                this.getChunkFromChunkCoords(i, \u2603).getEntitiesWithinAABBForEntity(entity, axisAlignedBB, arrayList, predicate);
            }
        }
        return arrayList;
    }

    public <T extends Entity> List<T> getEntities(Class<? extends T> clazz, Predicate<? super T> predicate) {
        ArrayList arrayList = Lists.newArrayList();
        for (Entity entity : this.loadedEntityList) {
            if (!clazz.isAssignableFrom(entity.getClass()) || !predicate.apply((Object)entity)) continue;
            arrayList.add(entity);
        }
        return arrayList;
    }

    public <T extends Entity> List<T> getPlayers(Class<? extends T> clazz, Predicate<? super T> predicate) {
        ArrayList arrayList = Lists.newArrayList();
        for (Entity entity : this.playerEntities) {
            if (!clazz.isAssignableFrom(entity.getClass()) || !predicate.apply((Object)entity)) continue;
            arrayList.add(entity);
        }
        return arrayList;
    }

    public <T extends Entity> List<T> getEntitiesWithinAABB(Class<? extends T> clazz, AxisAlignedBB axisAlignedBB) {
        return this.getEntitiesWithinAABB(clazz, axisAlignedBB, EntitySelectors.NOT_SPECTATING);
    }

    public <T extends Entity> List<T> getEntitiesWithinAABB(Class<? extends T> clazz, AxisAlignedBB axisAlignedBB, Predicate<? super T> predicate) {
        int n = MathHelper.floor_double((axisAlignedBB.minX - 2.0) / 16.0);
        \u2603 = MathHelper.floor_double((axisAlignedBB.maxX + 2.0) / 16.0);
        \u2603 = MathHelper.floor_double((axisAlignedBB.minZ - 2.0) / 16.0);
        \u2603 = MathHelper.floor_double((axisAlignedBB.maxZ + 2.0) / 16.0);
        ArrayList \u26032 = Lists.newArrayList();
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                if (!this.isChunkLoaded(\u2603, \u2603, true)) continue;
                this.getChunkFromChunkCoords(\u2603, \u2603).getEntitiesOfTypeWithinAAAB(clazz, axisAlignedBB, \u26032, predicate);
            }
        }
        return \u26032;
    }

    public <T extends Entity> T findNearestEntityWithinAABB(Class<? extends T> clazz, AxisAlignedBB axisAlignedBB, T t) {
        List<T> list = this.getEntitiesWithinAABB(clazz, axisAlignedBB);
        Entity \u26032 = null;
        double \u26033 = Double.MAX_VALUE;
        for (int i = 0; i < list.size(); ++i) {
            Entity entity = (Entity)list.get(i);
            if (entity == t || !EntitySelectors.NOT_SPECTATING.apply((Object)entity) || (\u2603 = t.getDistanceSqToEntity(entity)) > \u26033) continue;
            \u26032 = entity;
            \u26033 = \u2603;
        }
        return (T)\u26032;
    }

    public Entity getEntityByID(int n) {
        return this.entitiesById.lookup(n);
    }

    public List<Entity> getLoadedEntityList() {
        return this.loadedEntityList;
    }

    public void markChunkDirty(BlockPos blockPos, TileEntity tileEntity) {
        if (this.isBlockLoaded(blockPos)) {
            this.getChunkFromBlockCoords(blockPos).setChunkModified();
        }
    }

    public int countEntities(Class<?> clazz) {
        int n = 0;
        for (Entity entity : this.loadedEntityList) {
            if (entity instanceof EntityLiving && ((EntityLiving)entity).isNoDespawnRequired() || !clazz.isAssignableFrom(entity.getClass())) continue;
            ++n;
        }
        return n;
    }

    public void loadEntities(Collection<Entity> collection) {
        this.loadedEntityList.addAll(collection);
        for (Entity entity : collection) {
            this.onEntityAdded(entity);
        }
    }

    public void unloadEntities(Collection<Entity> collection) {
        this.unloadedEntityList.addAll(collection);
    }

    public boolean canBlockBePlaced(Block block, BlockPos blockPos, boolean bl, EnumFacing enumFacing, Entity entity, ItemStack itemStack) {
        Block block2 = this.getBlockState(blockPos).getBlock();
        AxisAlignedBB axisAlignedBB = \u2603 = bl ? null : block.getCollisionBoundingBox(this, blockPos, block.getDefaultState());
        if (\u2603 != null && !this.checkNoEntityCollision(\u2603, entity)) {
            return false;
        }
        if (block2.getMaterial() == Material.circuits && block == Blocks.anvil) {
            return true;
        }
        return block2.getMaterial().isReplaceable() && block.canReplace(this, blockPos, enumFacing, itemStack);
    }

    public int getSeaLevel() {
        return this.seaLevel;
    }

    public void setSeaLevel(int n) {
        this.seaLevel = n;
    }

    @Override
    public int getStrongPower(BlockPos blockPos, EnumFacing enumFacing) {
        IBlockState iBlockState = this.getBlockState(blockPos);
        return iBlockState.getBlock().getStrongPower(this, blockPos, iBlockState, enumFacing);
    }

    @Override
    public WorldType getWorldType() {
        return this.worldInfo.getTerrainType();
    }

    public int getStrongPower(BlockPos blockPos) {
        int n = 0;
        if ((n = Math.max(n, this.getStrongPower(blockPos.down(), EnumFacing.DOWN))) >= 15) {
            return n;
        }
        if ((n = Math.max(n, this.getStrongPower(blockPos.up(), EnumFacing.UP))) >= 15) {
            return n;
        }
        if ((n = Math.max(n, this.getStrongPower(blockPos.north(), EnumFacing.NORTH))) >= 15) {
            return n;
        }
        if ((n = Math.max(n, this.getStrongPower(blockPos.south(), EnumFacing.SOUTH))) >= 15) {
            return n;
        }
        if ((n = Math.max(n, this.getStrongPower(blockPos.west(), EnumFacing.WEST))) >= 15) {
            return n;
        }
        if ((n = Math.max(n, this.getStrongPower(blockPos.east(), EnumFacing.EAST))) >= 15) {
            return n;
        }
        return n;
    }

    public boolean isSidePowered(BlockPos blockPos, EnumFacing enumFacing) {
        return this.getRedstonePower(blockPos, enumFacing) > 0;
    }

    public int getRedstonePower(BlockPos blockPos, EnumFacing enumFacing) {
        IBlockState iBlockState = this.getBlockState(blockPos);
        Block \u26032 = iBlockState.getBlock();
        if (\u26032.isNormalCube()) {
            return this.getStrongPower(blockPos);
        }
        return \u26032.getWeakPower(this, blockPos, iBlockState, enumFacing);
    }

    public boolean isBlockPowered(BlockPos blockPos) {
        if (this.getRedstonePower(blockPos.down(), EnumFacing.DOWN) > 0) {
            return true;
        }
        if (this.getRedstonePower(blockPos.up(), EnumFacing.UP) > 0) {
            return true;
        }
        if (this.getRedstonePower(blockPos.north(), EnumFacing.NORTH) > 0) {
            return true;
        }
        if (this.getRedstonePower(blockPos.south(), EnumFacing.SOUTH) > 0) {
            return true;
        }
        if (this.getRedstonePower(blockPos.west(), EnumFacing.WEST) > 0) {
            return true;
        }
        return this.getRedstonePower(blockPos.east(), EnumFacing.EAST) > 0;
    }

    public int isBlockIndirectlyGettingPowered(BlockPos blockPos) {
        int n = 0;
        for (EnumFacing enumFacing : EnumFacing.values()) {
            int n2 = this.getRedstonePower(blockPos.offset(enumFacing), enumFacing);
            if (n2 >= 15) {
                return 15;
            }
            if (n2 <= n) continue;
            n = n2;
        }
        return n;
    }

    public EntityPlayer getClosestPlayerToEntity(Entity entity, double d) {
        return this.getClosestPlayer(entity.posX, entity.posY, entity.posZ, d);
    }

    public EntityPlayer getClosestPlayer(double d, double d2, double d3, double d4) {
        \u26033 = -1.0;
        EntityPlayer entityPlayer = null;
        for (int i = 0; i < this.playerEntities.size(); ++i) {
            EntityPlayer entityPlayer2 = this.playerEntities.get(i);
            if (!EntitySelectors.NOT_SPECTATING.apply((Object)entityPlayer2)) continue;
            double \u26032 = entityPlayer2.getDistanceSq(d, d2, d3);
            if (!(d4 < 0.0) && !(\u26032 < d4 * d4) || \u26033 != -1.0 && !(\u26032 < \u26033)) continue;
            double \u26033 = \u26032;
            entityPlayer = entityPlayer2;
        }
        return entityPlayer;
    }

    public boolean isAnyPlayerWithinRangeAt(double d, double d2, double d3, double d4) {
        for (int i = 0; i < this.playerEntities.size(); ++i) {
            EntityPlayer entityPlayer = this.playerEntities.get(i);
            if (!EntitySelectors.NOT_SPECTATING.apply((Object)entityPlayer)) continue;
            double \u26032 = entityPlayer.getDistanceSq(d, d2, d3);
            if (!(d4 < 0.0) && !(\u26032 < d4 * d4)) continue;
            return true;
        }
        return false;
    }

    public EntityPlayer getPlayerEntityByName(String string) {
        for (int i = 0; i < this.playerEntities.size(); ++i) {
            EntityPlayer entityPlayer = this.playerEntities.get(i);
            if (!string.equals(entityPlayer.getName())) continue;
            return entityPlayer;
        }
        return null;
    }

    public EntityPlayer getPlayerEntityByUUID(UUID uUID) {
        for (int i = 0; i < this.playerEntities.size(); ++i) {
            EntityPlayer entityPlayer = this.playerEntities.get(i);
            if (!uUID.equals(entityPlayer.getUniqueID())) continue;
            return entityPlayer;
        }
        return null;
    }

    public void sendQuittingDisconnectingPacket() {
    }

    public void checkSessionLock() throws MinecraftException {
        this.saveHandler.checkSessionLock();
    }

    public void setTotalWorldTime(long l) {
        this.worldInfo.setWorldTotalTime(l);
    }

    public long getSeed() {
        return this.worldInfo.getSeed();
    }

    public long getTotalWorldTime() {
        return this.worldInfo.getWorldTotalTime();
    }

    public long getWorldTime() {
        return this.worldInfo.getWorldTime();
    }

    public void setWorldTime(long l) {
        this.worldInfo.setWorldTime(l);
    }

    public BlockPos getSpawnPoint() {
        BlockPos blockPos = new BlockPos(this.worldInfo.getSpawnX(), this.worldInfo.getSpawnY(), this.worldInfo.getSpawnZ());
        if (!this.getWorldBorder().contains(blockPos)) {
            blockPos = this.getHeight(new BlockPos(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ()));
        }
        return blockPos;
    }

    public void setSpawnPoint(BlockPos blockPos) {
        this.worldInfo.setSpawn(blockPos);
    }

    public void joinEntityInSurroundings(Entity entity) {
        int n = MathHelper.floor_double(entity.posX / 16.0);
        \u2603 = MathHelper.floor_double(entity.posZ / 16.0);
        \u2603 = 2;
        for (\u2603 = n - \u2603; \u2603 <= n + \u2603; ++\u2603) {
            for (\u2603 = \u2603 - \u2603; \u2603 <= \u2603 + \u2603; ++\u2603) {
                this.getChunkFromChunkCoords(\u2603, \u2603);
            }
        }
        if (!this.loadedEntityList.contains(entity)) {
            this.loadedEntityList.add(entity);
        }
    }

    public boolean isBlockModifiable(EntityPlayer entityPlayer, BlockPos blockPos) {
        return true;
    }

    public void setEntityState(Entity entity, byte by) {
    }

    public IChunkProvider getChunkProvider() {
        return this.chunkProvider;
    }

    public void addBlockEvent(BlockPos blockPos, Block block, int n, int n2) {
        block.onBlockEventReceived(this, blockPos, this.getBlockState(blockPos), n, n2);
    }

    public ISaveHandler getSaveHandler() {
        return this.saveHandler;
    }

    public WorldInfo getWorldInfo() {
        return this.worldInfo;
    }

    public GameRules getGameRules() {
        return this.worldInfo.getGameRulesInstance();
    }

    public void updateAllPlayersSleepingFlag() {
    }

    public float getThunderStrength(float f) {
        return (this.prevThunderingStrength + (this.thunderingStrength - this.prevThunderingStrength) * f) * this.getRainStrength(f);
    }

    public void setThunderStrength(float f) {
        this.prevThunderingStrength = f;
        this.thunderingStrength = f;
    }

    public float getRainStrength(float f) {
        return this.prevRainingStrength + (this.rainingStrength - this.prevRainingStrength) * f;
    }

    public void setRainStrength(float f) {
        this.prevRainingStrength = f;
        this.rainingStrength = f;
    }

    public boolean isThundering() {
        return (double)this.getThunderStrength(1.0f) > 0.9;
    }

    public boolean isRaining() {
        return (double)this.getRainStrength(1.0f) > 0.2;
    }

    public boolean isRainingAt(BlockPos blockPos) {
        if (!this.isRaining()) {
            return false;
        }
        if (!this.canSeeSky(blockPos)) {
            return false;
        }
        if (this.getPrecipitationHeight(blockPos).getY() > blockPos.getY()) {
            return false;
        }
        BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
        if (biomeGenBase.getEnableSnow()) {
            return false;
        }
        if (this.canSnowAt(blockPos, false)) {
            return false;
        }
        return biomeGenBase.canRain();
    }

    public boolean isBlockinHighHumidity(BlockPos blockPos) {
        BiomeGenBase biomeGenBase = this.getBiomeGenForCoords(blockPos);
        return biomeGenBase.isHighHumidity();
    }

    public MapStorage getMapStorage() {
        return this.mapStorage;
    }

    public void setItemData(String string, WorldSavedData worldSavedData) {
        this.mapStorage.setData(string, worldSavedData);
    }

    public WorldSavedData loadItemData(Class<? extends WorldSavedData> clazz, String string) {
        return this.mapStorage.loadData(clazz, string);
    }

    public int getUniqueDataId(String string) {
        return this.mapStorage.getUniqueDataId(string);
    }

    public void playBroadcastSound(int n, BlockPos blockPos, int n2) {
        for (\u2603 = 0; \u2603 < this.worldAccesses.size(); ++\u2603) {
            this.worldAccesses.get(\u2603).broadcastSound(n, blockPos, n2);
        }
    }

    public void playAuxSFX(int n, BlockPos blockPos, int n2) {
        this.playAuxSFXAtEntity(null, n, blockPos, n2);
    }

    public void playAuxSFXAtEntity(EntityPlayer entityPlayer, int n, BlockPos blockPos, int n2) {
        try {
            for (\u2603 = 0; \u2603 < this.worldAccesses.size(); ++\u2603) {
                this.worldAccesses.get(\u2603).playAuxSFX(entityPlayer, n, blockPos, n2);
            }
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Playing level event");
            CrashReportCategory \u26032 = crashReport.makeCategory("Level event being played");
            \u26032.addCrashSection("Block coordinates", CrashReportCategory.getCoordinateInfo(blockPos));
            \u26032.addCrashSection("Event source", entityPlayer);
            \u26032.addCrashSection("Event type", n);
            \u26032.addCrashSection("Event data", n2);
            throw new ReportedException(crashReport);
        }
    }

    public int getHeight() {
        return 256;
    }

    public int getActualHeight() {
        return this.provider.getHasNoSky() ? 128 : 256;
    }

    public Random setRandomSeed(int n, int n2, int n3) {
        long l = (long)n * 341873128712L + (long)n2 * 132897987541L + this.getWorldInfo().getSeed() + (long)n3;
        this.rand.setSeed(l);
        return this.rand;
    }

    public BlockPos getStrongholdPos(String string, BlockPos blockPos) {
        return this.getChunkProvider().getStrongholdGen(this, string, blockPos);
    }

    @Override
    public boolean extendedLevelsInChunkCache() {
        return false;
    }

    public double getHorizon() {
        if (this.worldInfo.getTerrainType() == WorldType.FLAT) {
            return 0.0;
        }
        return 63.0;
    }

    public CrashReportCategory addWorldInfoToCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = crashReport.makeCategoryDepth("Affected level", 1);
        crashReportCategory.addCrashSection("Level name", this.worldInfo == null ? "????" : this.worldInfo.getWorldName());
        crashReportCategory.addCrashSectionCallable("All players", new Callable<String>(){

            @Override
            public String call() {
                return World.this.playerEntities.size() + " total; " + World.this.playerEntities.toString();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Chunk stats", new Callable<String>(){

            @Override
            public String call() {
                return World.this.chunkProvider.makeString();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        try {
            this.worldInfo.addToCrashReport(crashReportCategory);
        }
        catch (Throwable \u26032) {
            crashReportCategory.addCrashSectionThrowable("Level Data Unobtainable", \u26032);
        }
        return crashReportCategory;
    }

    public void sendBlockBreakProgress(int n, BlockPos blockPos, int n2) {
        for (\u2603 = 0; \u2603 < this.worldAccesses.size(); ++\u2603) {
            IWorldAccess iWorldAccess = this.worldAccesses.get(\u2603);
            iWorldAccess.sendBlockBreakProgress(n, blockPos, n2);
        }
    }

    public Calendar getCurrentDate() {
        if (this.getTotalWorldTime() % 600L == 0L) {
            this.theCalendar.setTimeInMillis(MinecraftServer.getCurrentTimeMillis());
        }
        return this.theCalendar;
    }

    public void makeFireworks(double d, double d2, double d3, double d4, double d5, double d6, NBTTagCompound nBTTagCompound) {
    }

    public Scoreboard getScoreboard() {
        return this.worldScoreboard;
    }

    public void updateComparatorOutputLevel(BlockPos blockPos, Block block) {
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(enumFacing);
            if (!this.isBlockLoaded(blockPos2)) continue;
            IBlockState \u26032 = this.getBlockState(blockPos2);
            if (Blocks.unpowered_comparator.isAssociated(\u26032.getBlock())) {
                \u26032.getBlock().onNeighborBlockChange(this, blockPos2, \u26032, block);
                continue;
            }
            if (!\u26032.getBlock().isNormalCube() || !Blocks.unpowered_comparator.isAssociated((\u26032 = this.getBlockState(blockPos2 = blockPos2.offset(enumFacing))).getBlock())) continue;
            \u26032.getBlock().onNeighborBlockChange(this, blockPos2, \u26032, block);
        }
    }

    public DifficultyInstance getDifficultyForLocation(BlockPos blockPos) {
        long l = 0L;
        float \u26032 = 0.0f;
        if (this.isBlockLoaded(blockPos)) {
            \u26032 = this.getCurrentMoonPhaseFactor();
            l = this.getChunkFromBlockCoords(blockPos).getInhabitedTime();
        }
        return new DifficultyInstance(this.getDifficulty(), this.getWorldTime(), l, \u26032);
    }

    public EnumDifficulty getDifficulty() {
        return this.getWorldInfo().getDifficulty();
    }

    public int getSkylightSubtracted() {
        return this.skylightSubtracted;
    }

    public void setSkylightSubtracted(int n) {
        this.skylightSubtracted = n;
    }

    public int getLastLightningBolt() {
        return this.lastLightningBolt;
    }

    public void setLastLightningBolt(int n) {
        this.lastLightningBolt = n;
    }

    public boolean isFindingSpawnPoint() {
        return this.findingSpawnPoint;
    }

    public VillageCollection getVillageCollection() {
        return this.villageCollectionObj;
    }

    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    public boolean isSpawnChunk(int n, int n2) {
        BlockPos blockPos = this.getSpawnPoint();
        int \u26032 = n * 16 + 8 - blockPos.getX();
        int \u26033 = n2 * 16 + 8 - blockPos.getZ();
        int \u26034 = 128;
        return \u26032 >= -\u26034 && \u26032 <= \u26034 && \u26033 >= -\u26034 && \u26033 <= \u26034;
    }
}

