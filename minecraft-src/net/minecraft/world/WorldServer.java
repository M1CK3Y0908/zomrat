/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 *  com.google.common.util.concurrent.ListenableFuture
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEventData;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.INpc;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S24PacketBlockAction;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.ScoreboardSaveData;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.IThreadListener;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3i;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.village.VillageCollection;
import net.minecraft.village.VillageSiege;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.SpawnerAnimals;
import net.minecraft.world.Teleporter;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.feature.WorldGeneratorBonusChest;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldServer
extends World
implements IThreadListener {
    private static final Logger logger = LogManager.getLogger();
    private final MinecraftServer mcServer;
    private final EntityTracker theEntityTracker;
    private final PlayerManager thePlayerManager;
    private final Set<NextTickListEntry> pendingTickListEntriesHashSet = Sets.newHashSet();
    private final TreeSet<NextTickListEntry> pendingTickListEntriesTreeSet = new TreeSet();
    private final Map<UUID, Entity> entitiesByUuid = Maps.newHashMap();
    public ChunkProviderServer theChunkProviderServer;
    public boolean disableLevelSaving;
    private boolean allPlayersSleeping;
    private int updateEntityTick;
    private final Teleporter worldTeleporter;
    private final SpawnerAnimals mobSpawner = new SpawnerAnimals();
    protected final VillageSiege villageSiege = new VillageSiege(this);
    private ServerBlockEventList[] blockEventQueue = new ServerBlockEventList[]{new ServerBlockEventList(), new ServerBlockEventList()};
    private int blockEventCacheIndex;
    private static final List<WeightedRandomChestContent> bonusChestContent = Lists.newArrayList((Object[])new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.stick, 0, 1, 3, 10), new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.planks), 0, 1, 3, 10), new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.log), 0, 1, 3, 10), new WeightedRandomChestContent(Items.stone_axe, 0, 1, 1, 3), new WeightedRandomChestContent(Items.wooden_axe, 0, 1, 1, 5), new WeightedRandomChestContent(Items.stone_pickaxe, 0, 1, 1, 3), new WeightedRandomChestContent(Items.wooden_pickaxe, 0, 1, 1, 5), new WeightedRandomChestContent(Items.apple, 0, 2, 3, 5), new WeightedRandomChestContent(Items.bread, 0, 2, 3, 3), new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.log2), 0, 1, 3, 10)});
    private List<NextTickListEntry> pendingTickListEntriesThisTick = Lists.newArrayList();

    public WorldServer(MinecraftServer minecraftServer, ISaveHandler iSaveHandler, WorldInfo worldInfo, int n, Profiler profiler) {
        super(iSaveHandler, worldInfo, WorldProvider.getProviderForDimension(n), profiler, false);
        this.mcServer = minecraftServer;
        this.theEntityTracker = new EntityTracker(this);
        this.thePlayerManager = new PlayerManager(this);
        this.provider.registerWorld(this);
        this.chunkProvider = this.createChunkProvider();
        this.worldTeleporter = new Teleporter(this);
        this.calculateInitialSkylight();
        this.calculateInitialWeather();
        this.getWorldBorder().setSize(minecraftServer.getMaxWorldSize());
    }

    @Override
    public World init() {
        this.mapStorage = new MapStorage(this.saveHandler);
        String string = VillageCollection.fileNameForProvider(this.provider);
        VillageCollection \u26032 = (VillageCollection)this.mapStorage.loadData(VillageCollection.class, string);
        if (\u26032 == null) {
            this.villageCollectionObj = new VillageCollection(this);
            this.mapStorage.setData(string, this.villageCollectionObj);
        } else {
            this.villageCollectionObj = \u26032;
            this.villageCollectionObj.setWorldsForAll(this);
        }
        this.worldScoreboard = new ServerScoreboard(this.mcServer);
        ScoreboardSaveData \u26033 = (ScoreboardSaveData)this.mapStorage.loadData(ScoreboardSaveData.class, "scoreboard");
        if (\u26033 == null) {
            \u26033 = new ScoreboardSaveData();
            this.mapStorage.setData("scoreboard", \u26033);
        }
        \u26033.setScoreboard(this.worldScoreboard);
        ((ServerScoreboard)this.worldScoreboard).func_96547_a(\u26033);
        this.getWorldBorder().setCenter(this.worldInfo.getBorderCenterX(), this.worldInfo.getBorderCenterZ());
        this.getWorldBorder().setDamageAmount(this.worldInfo.getBorderDamagePerBlock());
        this.getWorldBorder().setDamageBuffer(this.worldInfo.getBorderSafeZone());
        this.getWorldBorder().setWarningDistance(this.worldInfo.getBorderWarningDistance());
        this.getWorldBorder().setWarningTime(this.worldInfo.getBorderWarningTime());
        if (this.worldInfo.getBorderLerpTime() > 0L) {
            this.getWorldBorder().setTransition(this.worldInfo.getBorderSize(), this.worldInfo.getBorderLerpTarget(), this.worldInfo.getBorderLerpTime());
        } else {
            this.getWorldBorder().setTransition(this.worldInfo.getBorderSize());
        }
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorldInfo().isHardcoreModeEnabled() && this.getDifficulty() != EnumDifficulty.HARD) {
            this.getWorldInfo().setDifficulty(EnumDifficulty.HARD);
        }
        this.provider.getWorldChunkManager().cleanupCache();
        if (this.areAllPlayersAsleep()) {
            if (this.getGameRules().getBoolean("doDaylightCycle")) {
                long l = this.worldInfo.getWorldTime() + 24000L;
                this.worldInfo.setWorldTime(l - l % 24000L);
            }
            this.wakeAllPlayers();
        }
        this.theProfiler.startSection("mobSpawner");
        if (this.getGameRules().getBoolean("doMobSpawning") && this.worldInfo.getTerrainType() != WorldType.DEBUG_WORLD) {
            this.mobSpawner.findChunksForSpawning(this, this.spawnHostileMobs, this.spawnPeacefulMobs, this.worldInfo.getWorldTotalTime() % 400L == 0L);
        }
        this.theProfiler.endStartSection("chunkSource");
        this.chunkProvider.unloadQueuedChunks();
        int n = this.calculateSkylightSubtracted(1.0f);
        if (n != this.getSkylightSubtracted()) {
            this.setSkylightSubtracted(n);
        }
        this.worldInfo.setWorldTotalTime(this.worldInfo.getWorldTotalTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.worldInfo.setWorldTime(this.worldInfo.getWorldTime() + 1L);
        }
        this.theProfiler.endStartSection("tickPending");
        this.tickUpdates(false);
        this.theProfiler.endStartSection("tickBlocks");
        this.updateBlocks();
        this.theProfiler.endStartSection("chunkMap");
        this.thePlayerManager.updatePlayerInstances();
        this.theProfiler.endStartSection("village");
        this.villageCollectionObj.tick();
        this.villageSiege.tick();
        this.theProfiler.endStartSection("portalForcer");
        this.worldTeleporter.removeStalePortalLocations(this.getTotalWorldTime());
        this.theProfiler.endSection();
        this.sendQueuedBlockEvents();
    }

    public BiomeGenBase.SpawnListEntry getSpawnListEntryForTypeAt(EnumCreatureType enumCreatureType, BlockPos blockPos) {
        List<BiomeGenBase.SpawnListEntry> list = this.getChunkProvider().getPossibleCreatures(enumCreatureType, blockPos);
        if (list == null || list.isEmpty()) {
            return null;
        }
        return WeightedRandom.getRandomItem(this.rand, list);
    }

    public boolean canCreatureTypeSpawnHere(EnumCreatureType enumCreatureType, BiomeGenBase.SpawnListEntry spawnListEntry, BlockPos blockPos) {
        List<BiomeGenBase.SpawnListEntry> list = this.getChunkProvider().getPossibleCreatures(enumCreatureType, blockPos);
        if (list == null || list.isEmpty()) {
            return false;
        }
        return list.contains(spawnListEntry);
    }

    @Override
    public void updateAllPlayersSleepingFlag() {
        this.allPlayersSleeping = false;
        if (!this.playerEntities.isEmpty()) {
            int n;
            int n2 = 0;
            n = 0;
            for (EntityPlayer entityPlayer : this.playerEntities) {
                if (entityPlayer.isSpectator()) {
                    ++n2;
                    continue;
                }
                if (!entityPlayer.isPlayerSleeping()) continue;
                ++n;
            }
            this.allPlayersSleeping = n > 0 && n >= this.playerEntities.size() - n2;
        }
    }

    protected void wakeAllPlayers() {
        this.allPlayersSleeping = false;
        for (EntityPlayer entityPlayer : this.playerEntities) {
            if (!entityPlayer.isPlayerSleeping()) continue;
            entityPlayer.wakeUpPlayer(false, false, true);
        }
        this.resetRainAndThunder();
    }

    private void resetRainAndThunder() {
        this.worldInfo.setRainTime(0);
        this.worldInfo.setRaining(false);
        this.worldInfo.setThunderTime(0);
        this.worldInfo.setThundering(false);
    }

    public boolean areAllPlayersAsleep() {
        if (this.allPlayersSleeping && !this.isRemote) {
            for (EntityPlayer entityPlayer : this.playerEntities) {
                if (!entityPlayer.isSpectator() && entityPlayer.isPlayerFullyAsleep()) continue;
                return false;
            }
            return true;
        }
        return false;
    }

    @Override
    public void setInitialSpawnLocation() {
        if (this.worldInfo.getSpawnY() <= 0) {
            this.worldInfo.setSpawnY(this.getSeaLevel() + 1);
        }
        int n = this.worldInfo.getSpawnX();
        \u2603 = this.worldInfo.getSpawnZ();
        \u2603 = 0;
        while (this.getGroundAboveSeaLevel(new BlockPos(n, 0, \u2603)).getMaterial() == Material.air) {
            n += this.rand.nextInt(8) - this.rand.nextInt(8);
            \u2603 += this.rand.nextInt(8) - this.rand.nextInt(8);
            if (++\u2603 != 10000) continue;
        }
        this.worldInfo.setSpawnX(n);
        this.worldInfo.setSpawnZ(\u2603);
    }

    @Override
    protected void updateBlocks() {
        super.updateBlocks();
        if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
            for (ChunkCoordIntPair chunkCoordIntPair : this.activeChunkSet) {
                this.getChunkFromChunkCoords(chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos).func_150804_b(false);
            }
            return;
        }
        int n = 0;
        \u2603 = 0;
        for (ChunkCoordIntPair chunkCoordIntPair : this.activeChunkSet) {
            Object \u26033;
            int n2 = chunkCoordIntPair.chunkXPos * 16;
            \u2603 = chunkCoordIntPair.chunkZPos * 16;
            this.theProfiler.startSection("getChunk");
            Chunk \u26032 = this.getChunkFromChunkCoords(chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
            this.playMoodSoundAndCheckLight(n2, \u2603, \u26032);
            this.theProfiler.endStartSection("tickChunk");
            \u26032.func_150804_b(false);
            this.theProfiler.endStartSection("thunder");
            if (this.rand.nextInt(100000) == 0 && this.isRaining() && this.isThundering()) {
                this.updateLCG = this.updateLCG * 3 + 1013904223;
                n3 = this.updateLCG >> 2;
                \u26033 = this.adjustPosToNearbyEntity(new BlockPos(n2 + (n3 & 0xF), 0, \u2603 + (n3 >> 8 & 0xF)));
                if (this.isRainingAt((BlockPos)\u26033)) {
                    this.addWeatherEffect(new EntityLightningBolt(this, ((Vec3i)\u26033).getX(), ((Vec3i)\u26033).getY(), ((Vec3i)\u26033).getZ()));
                }
            }
            this.theProfiler.endStartSection("iceandsnow");
            if (this.rand.nextInt(16) == 0) {
                this.updateLCG = this.updateLCG * 3 + 1013904223;
                int n3 = this.updateLCG >> 2;
                \u26033 = this.getPrecipitationHeight(new BlockPos(n2 + (n3 & 0xF), 0, \u2603 + (n3 >> 8 & 0xF)));
                BlockPos \u26034 = ((BlockPos)\u26033).down();
                if (this.canBlockFreezeNoWater(\u26034)) {
                    this.setBlockState(\u26034, Blocks.ice.getDefaultState());
                }
                if (this.isRaining() && this.canSnowAt((BlockPos)\u26033, true)) {
                    this.setBlockState((BlockPos)\u26033, Blocks.snow_layer.getDefaultState());
                }
                if (this.isRaining() && this.getBiomeGenForCoords(\u26034).canRain()) {
                    this.getBlockState(\u26034).getBlock().fillWithRain(this, \u26034);
                }
            }
            this.theProfiler.endStartSection("tickBlocks");
            n3 = this.getGameRules().getInt("randomTickSpeed");
            if (n3 > 0) {
                for (ExtendedBlockStorage extendedBlockStorage : \u26032.getBlockStorageArray()) {
                    if (extendedBlockStorage == null || !extendedBlockStorage.getNeedsRandomTick()) continue;
                    for (int i = 0; i < n3; ++i) {
                        this.updateLCG = this.updateLCG * 3 + 1013904223;
                        \u2603 = this.updateLCG >> 2;
                        \u2603 = \u2603 & 0xF;
                        \u2603 = \u2603 >> 8 & 0xF;
                        \u2603 = \u2603 >> 16 & 0xF;
                        ++\u2603;
                        IBlockState iBlockState = extendedBlockStorage.get(\u2603, \u2603, \u2603);
                        Block \u26035 = iBlockState.getBlock();
                        if (!\u26035.getTickRandomly()) continue;
                        ++n;
                        \u26035.randomTick(this, new BlockPos(\u2603 + n2, \u2603 + extendedBlockStorage.getYLocation(), \u2603 + \u2603), iBlockState, this.rand);
                    }
                }
            }
            this.theProfiler.endSection();
        }
    }

    protected BlockPos adjustPosToNearbyEntity(BlockPos blockPos) {
        \u2603 = this.getPrecipitationHeight(blockPos);
        AxisAlignedBB axisAlignedBB = new AxisAlignedBB(\u2603, new BlockPos(\u2603.getX(), this.getHeight(), \u2603.getZ())).expand(3.0, 3.0, 3.0);
        List<EntityLivingBase> \u26032 = this.getEntitiesWithinAABB(EntityLivingBase.class, axisAlignedBB, new Predicate<EntityLivingBase>(){

            public boolean apply(EntityLivingBase entityLivingBase) {
                return entityLivingBase != null && entityLivingBase.isEntityAlive() && WorldServer.this.canSeeSky(entityLivingBase.getPosition());
            }

            public /* synthetic */ boolean apply(Object object) {
                return this.apply((EntityLivingBase)object);
            }
        });
        if (!\u26032.isEmpty()) {
            return \u26032.get(this.rand.nextInt(\u26032.size())).getPosition();
        }
        return \u2603;
    }

    @Override
    public boolean isBlockTickPending(BlockPos blockPos, Block block) {
        NextTickListEntry nextTickListEntry = new NextTickListEntry(blockPos, block);
        return this.pendingTickListEntriesThisTick.contains(nextTickListEntry);
    }

    @Override
    public void scheduleUpdate(BlockPos blockPos, Block block, int n) {
        this.updateBlockTick(blockPos, block, n, 0);
    }

    @Override
    public void updateBlockTick(BlockPos blockPos2, Block block, int n3, int n2) {
        BlockPos blockPos2;
        NextTickListEntry nextTickListEntry = new NextTickListEntry(blockPos2, block);
        int \u26032 = 0;
        if (this.scheduledUpdatesAreImmediate && block.getMaterial() != Material.air) {
            if (block.requiresUpdates()) {
                \u26032 = 8;
                if (this.isAreaLoaded(nextTickListEntry.position.add(-\u26032, -\u26032, -\u26032), nextTickListEntry.position.add(\u26032, \u26032, \u26032)) && (\u2603 = this.getBlockState(nextTickListEntry.position)).getBlock().getMaterial() != Material.air && \u2603.getBlock() == nextTickListEntry.getBlock()) {
                    \u2603.getBlock().updateTick(this, nextTickListEntry.position, \u2603, this.rand);
                }
                return;
            }
            int n3 = 1;
        }
        if (this.isAreaLoaded(blockPos2.add(-\u26032, -\u26032, -\u26032), blockPos2.add(\u26032, \u26032, \u26032))) {
            if (block.getMaterial() != Material.air) {
                nextTickListEntry.setScheduledTime((long)n3 + this.worldInfo.getWorldTotalTime());
                nextTickListEntry.setPriority(n2);
            }
            if (!this.pendingTickListEntriesHashSet.contains(nextTickListEntry)) {
                this.pendingTickListEntriesHashSet.add(nextTickListEntry);
                this.pendingTickListEntriesTreeSet.add(nextTickListEntry);
            }
        }
    }

    @Override
    public void scheduleBlockUpdate(BlockPos blockPos, Block block, int n, int n2) {
        NextTickListEntry nextTickListEntry = new NextTickListEntry(blockPos, block);
        nextTickListEntry.setPriority(n2);
        if (block.getMaterial() != Material.air) {
            nextTickListEntry.setScheduledTime((long)n + this.worldInfo.getWorldTotalTime());
        }
        if (!this.pendingTickListEntriesHashSet.contains(nextTickListEntry)) {
            this.pendingTickListEntriesHashSet.add(nextTickListEntry);
            this.pendingTickListEntriesTreeSet.add(nextTickListEntry);
        }
    }

    @Override
    public void updateEntities() {
        if (this.playerEntities.isEmpty()) {
            if (this.updateEntityTick++ >= 1200) {
                return;
            }
        } else {
            this.resetUpdateEntityTick();
        }
        super.updateEntities();
    }

    public void resetUpdateEntityTick() {
        this.updateEntityTick = 0;
    }

    @Override
    public boolean tickUpdates(boolean bl) {
        NextTickListEntry nextTickListEntry;
        if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
            return false;
        }
        int n = this.pendingTickListEntriesTreeSet.size();
        if (n != this.pendingTickListEntriesHashSet.size()) {
            throw new IllegalStateException("TickNextTick list out of synch");
        }
        if (n > 1000) {
            n = 1000;
        }
        this.theProfiler.startSection("cleaning");
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            nextTickListEntry = this.pendingTickListEntriesTreeSet.first();
            if (!bl && nextTickListEntry.scheduledTime > this.worldInfo.getWorldTotalTime()) break;
            this.pendingTickListEntriesTreeSet.remove(nextTickListEntry);
            this.pendingTickListEntriesHashSet.remove(nextTickListEntry);
            this.pendingTickListEntriesThisTick.add(nextTickListEntry);
        }
        this.theProfiler.endSection();
        this.theProfiler.startSection("ticking");
        Iterator<NextTickListEntry> iterator = this.pendingTickListEntriesThisTick.iterator();
        while (iterator.hasNext()) {
            nextTickListEntry = iterator.next();
            iterator.remove();
            int \u26032 = 0;
            if (this.isAreaLoaded(nextTickListEntry.position.add(-\u26032, -\u26032, -\u26032), nextTickListEntry.position.add(\u26032, \u26032, \u26032))) {
                IBlockState iBlockState = this.getBlockState(nextTickListEntry.position);
                if (iBlockState.getBlock().getMaterial() == Material.air || !Block.isEqualTo(iBlockState.getBlock(), nextTickListEntry.getBlock())) continue;
                try {
                    iBlockState.getBlock().updateTick(this, nextTickListEntry.position, iBlockState, this.rand);
                    continue;
                }
                catch (Throwable \u26033) {
                    CrashReport crashReport = CrashReport.makeCrashReport(\u26033, "Exception while ticking a block");
                    CrashReportCategory \u26034 = crashReport.makeCategory("Block being ticked");
                    CrashReportCategory.addBlockInfo(\u26034, nextTickListEntry.position, iBlockState);
                    throw new ReportedException(crashReport);
                }
            }
            this.scheduleUpdate(nextTickListEntry.position, nextTickListEntry.getBlock(), 0);
        }
        this.theProfiler.endSection();
        this.pendingTickListEntriesThisTick.clear();
        return !this.pendingTickListEntriesTreeSet.isEmpty();
    }

    @Override
    public List<NextTickListEntry> getPendingBlockUpdates(Chunk chunk, boolean bl) {
        ChunkCoordIntPair chunkCoordIntPair = chunk.getChunkCoordIntPair();
        int \u26032 = (chunkCoordIntPair.chunkXPos << 4) - 2;
        int \u26033 = \u26032 + 16 + 2;
        int \u26034 = (chunkCoordIntPair.chunkZPos << 4) - 2;
        int \u26035 = \u26034 + 16 + 2;
        return this.func_175712_a(new StructureBoundingBox(\u26032, 0, \u26034, \u26033, 256, \u26035), bl);
    }

    @Override
    public List<NextTickListEntry> func_175712_a(StructureBoundingBox structureBoundingBox, boolean bl) {
        ArrayList arrayList = null;
        for (int i = 0; i < 2; ++i) {
            Iterator<NextTickListEntry> iterator = i == 0 ? this.pendingTickListEntriesTreeSet.iterator() : this.pendingTickListEntriesThisTick.iterator();
            while (iterator.hasNext()) {
                NextTickListEntry nextTickListEntry = iterator.next();
                BlockPos \u26032 = nextTickListEntry.position;
                if (\u26032.getX() < structureBoundingBox.minX || \u26032.getX() >= structureBoundingBox.maxX || \u26032.getZ() < structureBoundingBox.minZ || \u26032.getZ() >= structureBoundingBox.maxZ) continue;
                if (bl) {
                    this.pendingTickListEntriesHashSet.remove(nextTickListEntry);
                    iterator.remove();
                }
                if (arrayList == null) {
                    arrayList = Lists.newArrayList();
                }
                arrayList.add(nextTickListEntry);
            }
        }
        return arrayList;
    }

    @Override
    public void updateEntityWithOptionalForce(Entity entity, boolean bl) {
        if (!this.canSpawnAnimals() && (entity instanceof EntityAnimal || entity instanceof EntityWaterMob)) {
            entity.setDead();
        }
        if (!this.canSpawnNPCs() && entity instanceof INpc) {
            entity.setDead();
        }
        super.updateEntityWithOptionalForce(entity, bl);
    }

    private boolean canSpawnNPCs() {
        return this.mcServer.getCanSpawnNPCs();
    }

    private boolean canSpawnAnimals() {
        return this.mcServer.getCanSpawnAnimals();
    }

    @Override
    protected IChunkProvider createChunkProvider() {
        IChunkLoader iChunkLoader = this.saveHandler.getChunkLoader(this.provider);
        this.theChunkProviderServer = new ChunkProviderServer(this, iChunkLoader, this.provider.createChunkGenerator());
        return this.theChunkProviderServer;
    }

    public List<TileEntity> getTileEntitiesIn(int n, int n2, int n3, int n4, int n5, int n6) {
        ArrayList arrayList = Lists.newArrayList();
        for (int i = 0; i < this.loadedTileEntityList.size(); ++i) {
            TileEntity tileEntity = (TileEntity)this.loadedTileEntityList.get(i);
            BlockPos \u26032 = tileEntity.getPos();
            if (\u26032.getX() < n || \u26032.getY() < n2 || \u26032.getZ() < n3 || \u26032.getX() >= n4 || \u26032.getY() >= n5 || \u26032.getZ() >= n6) continue;
            arrayList.add(tileEntity);
        }
        return arrayList;
    }

    @Override
    public boolean isBlockModifiable(EntityPlayer entityPlayer, BlockPos blockPos) {
        return !this.mcServer.isBlockProtected(this, blockPos, entityPlayer) && this.getWorldBorder().contains(blockPos);
    }

    @Override
    public void initialize(WorldSettings worldSettings) {
        if (!this.worldInfo.isInitialized()) {
            try {
                this.createSpawnPosition(worldSettings);
                if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
                    this.setDebugWorldSettings();
                }
                super.initialize(worldSettings);
            }
            catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception initializing level");
                try {
                    this.addWorldInfoToCrashReport(crashReport);
                }
                catch (Throwable throwable2) {
                    // empty catch block
                }
                throw new ReportedException(crashReport);
            }
            this.worldInfo.setServerInitialized(true);
        }
    }

    private void setDebugWorldSettings() {
        this.worldInfo.setMapFeaturesEnabled(false);
        this.worldInfo.setAllowCommands(true);
        this.worldInfo.setRaining(false);
        this.worldInfo.setThundering(false);
        this.worldInfo.setCleanWeatherTime(1000000000);
        this.worldInfo.setWorldTime(6000L);
        this.worldInfo.setGameType(WorldSettings.GameType.SPECTATOR);
        this.worldInfo.setHardcore(false);
        this.worldInfo.setDifficulty(EnumDifficulty.PEACEFUL);
        this.worldInfo.setDifficultyLocked(true);
        this.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
    }

    private void createSpawnPosition(WorldSettings worldSettings) {
        if (!this.provider.canRespawnHere()) {
            this.worldInfo.setSpawn(BlockPos.ORIGIN.up(this.provider.getAverageGroundLevel()));
            return;
        }
        if (this.worldInfo.getTerrainType() == WorldType.DEBUG_WORLD) {
            this.worldInfo.setSpawn(BlockPos.ORIGIN.up());
            return;
        }
        this.findingSpawnPoint = true;
        WorldChunkManager worldChunkManager = this.provider.getWorldChunkManager();
        List<BiomeGenBase> \u26032 = worldChunkManager.getBiomesToSpawnIn();
        Random \u26033 = new Random(this.getSeed());
        BlockPos \u26034 = worldChunkManager.findBiomePosition(0, 0, 256, \u26032, \u26033);
        int \u26035 = 0;
        int \u26036 = this.provider.getAverageGroundLevel();
        int \u26037 = 0;
        if (\u26034 != null) {
            \u26035 = \u26034.getX();
            \u26037 = \u26034.getZ();
        } else {
            logger.warn("Unable to find spawn biome");
        }
        int \u26038 = 0;
        while (!this.provider.canCoordinateBeSpawn(\u26035, \u26037)) {
            \u26035 += \u26033.nextInt(64) - \u26033.nextInt(64);
            \u26037 += \u26033.nextInt(64) - \u26033.nextInt(64);
            if (++\u26038 != 1000) continue;
        }
        this.worldInfo.setSpawn(new BlockPos(\u26035, \u26036, \u26037));
        this.findingSpawnPoint = false;
        if (worldSettings.isBonusChestEnabled()) {
            this.createBonusChest();
        }
    }

    protected void createBonusChest() {
        WorldGeneratorBonusChest worldGeneratorBonusChest = new WorldGeneratorBonusChest(bonusChestContent, 10);
        for (int i = 0; i < 10 && !worldGeneratorBonusChest.generate(this, this.rand, \u2603 = this.getTopSolidOrLiquidBlock(new BlockPos(\u2603 = this.worldInfo.getSpawnX() + this.rand.nextInt(6) - this.rand.nextInt(6), 0, \u2603 = this.worldInfo.getSpawnZ() + this.rand.nextInt(6) - this.rand.nextInt(6))).up()); ++i) {
        }
    }

    public BlockPos getSpawnCoordinate() {
        return this.provider.getSpawnCoordinate();
    }

    public void saveAllChunks(boolean bl, IProgressUpdate iProgressUpdate) throws MinecraftException {
        if (!this.chunkProvider.canSave()) {
            return;
        }
        if (iProgressUpdate != null) {
            iProgressUpdate.displaySavingString("Saving level");
        }
        this.saveLevel();
        if (iProgressUpdate != null) {
            iProgressUpdate.displayLoadingString("Saving chunks");
        }
        this.chunkProvider.saveChunks(bl, iProgressUpdate);
        ArrayList arrayList = Lists.newArrayList(this.theChunkProviderServer.func_152380_a());
        for (Chunk chunk : arrayList) {
            if (chunk == null || this.thePlayerManager.hasPlayerInstance(chunk.xPosition, chunk.zPosition)) continue;
            this.theChunkProviderServer.dropChunk(chunk.xPosition, chunk.zPosition);
        }
    }

    public void saveChunkData() {
        if (!this.chunkProvider.canSave()) {
            return;
        }
        this.chunkProvider.saveExtraData();
    }

    protected void saveLevel() throws MinecraftException {
        this.checkSessionLock();
        this.worldInfo.setBorderSize(this.getWorldBorder().getDiameter());
        this.worldInfo.getBorderCenterX(this.getWorldBorder().getCenterX());
        this.worldInfo.getBorderCenterZ(this.getWorldBorder().getCenterZ());
        this.worldInfo.setBorderSafeZone(this.getWorldBorder().getDamageBuffer());
        this.worldInfo.setBorderDamagePerBlock(this.getWorldBorder().getDamageAmount());
        this.worldInfo.setBorderWarningDistance(this.getWorldBorder().getWarningDistance());
        this.worldInfo.setBorderWarningTime(this.getWorldBorder().getWarningTime());
        this.worldInfo.setBorderLerpTarget(this.getWorldBorder().getTargetSize());
        this.worldInfo.setBorderLerpTime(this.getWorldBorder().getTimeUntilTarget());
        this.saveHandler.saveWorldInfoWithPlayer(this.worldInfo, this.mcServer.getConfigurationManager().getHostPlayerData());
        this.mapStorage.saveAllData();
    }

    @Override
    protected void onEntityAdded(Entity entity) {
        super.onEntityAdded(entity);
        this.entitiesById.addKey(entity.getEntityId(), entity);
        this.entitiesByUuid.put(entity.getUniqueID(), entity);
        Entity[] entityArray = entity.getParts();
        if (entityArray != null) {
            for (int i = 0; i < entityArray.length; ++i) {
                this.entitiesById.addKey(entityArray[i].getEntityId(), entityArray[i]);
            }
        }
    }

    @Override
    protected void onEntityRemoved(Entity entity) {
        super.onEntityRemoved(entity);
        this.entitiesById.removeObject(entity.getEntityId());
        this.entitiesByUuid.remove(entity.getUniqueID());
        Entity[] entityArray = entity.getParts();
        if (entityArray != null) {
            for (int i = 0; i < entityArray.length; ++i) {
                this.entitiesById.removeObject(entityArray[i].getEntityId());
            }
        }
    }

    @Override
    public boolean addWeatherEffect(Entity entity) {
        if (super.addWeatherEffect(entity)) {
            this.mcServer.getConfigurationManager().sendToAllNear(entity.posX, entity.posY, entity.posZ, 512.0, this.provider.getDimensionId(), new S2CPacketSpawnGlobalEntity(entity));
            return true;
        }
        return false;
    }

    @Override
    public void setEntityState(Entity entity, byte by) {
        this.getEntityTracker().func_151248_b(entity, new S19PacketEntityStatus(entity, by));
    }

    @Override
    public Explosion newExplosion(Entity entity, double d, double d2, double d3, float f, boolean bl, boolean bl2) {
        Explosion explosion = new Explosion(this, entity, d, d2, d3, f, bl, bl2);
        explosion.doExplosionA();
        explosion.doExplosionB(false);
        if (!bl2) {
            explosion.clearAffectedBlockPositions();
        }
        for (EntityPlayer entityPlayer : this.playerEntities) {
            if (!(entityPlayer.getDistanceSq(d, d2, d3) < 4096.0)) continue;
            ((EntityPlayerMP)entityPlayer).playerNetServerHandler.sendPacket(new S27PacketExplosion(d, d2, d3, f, explosion.getAffectedBlockPositions(), explosion.getPlayerKnockbackMap().get(entityPlayer)));
        }
        return explosion;
    }

    @Override
    public void addBlockEvent(BlockPos blockPos, Block block, int n, int n2) {
        BlockEventData blockEventData = new BlockEventData(blockPos, block, n, n2);
        for (BlockEventData blockEventData2 : this.blockEventQueue[this.blockEventCacheIndex]) {
            if (!blockEventData2.equals(blockEventData)) continue;
            return;
        }
        this.blockEventQueue[this.blockEventCacheIndex].add(blockEventData);
    }

    private void sendQueuedBlockEvents() {
        while (!this.blockEventQueue[this.blockEventCacheIndex].isEmpty()) {
            int n = this.blockEventCacheIndex;
            this.blockEventCacheIndex ^= 1;
            for (BlockEventData blockEventData : this.blockEventQueue[n]) {
                if (!this.fireBlockEvent(blockEventData)) continue;
                this.mcServer.getConfigurationManager().sendToAllNear(blockEventData.getPosition().getX(), blockEventData.getPosition().getY(), blockEventData.getPosition().getZ(), 64.0, this.provider.getDimensionId(), new S24PacketBlockAction(blockEventData.getPosition(), blockEventData.getBlock(), blockEventData.getEventID(), blockEventData.getEventParameter()));
            }
            this.blockEventQueue[n].clear();
        }
    }

    private boolean fireBlockEvent(BlockEventData blockEventData) {
        IBlockState iBlockState = this.getBlockState(blockEventData.getPosition());
        if (iBlockState.getBlock() == blockEventData.getBlock()) {
            return iBlockState.getBlock().onBlockEventReceived(this, blockEventData.getPosition(), iBlockState, blockEventData.getEventID(), blockEventData.getEventParameter());
        }
        return false;
    }

    public void flush() {
        this.saveHandler.flush();
    }

    @Override
    protected void updateWeather() {
        boolean bl = this.isRaining();
        super.updateWeather();
        if (this.prevRainingStrength != this.rainingStrength) {
            this.mcServer.getConfigurationManager().sendPacketToAllPlayersInDimension(new S2BPacketChangeGameState(7, this.rainingStrength), this.provider.getDimensionId());
        }
        if (this.prevThunderingStrength != this.thunderingStrength) {
            this.mcServer.getConfigurationManager().sendPacketToAllPlayersInDimension(new S2BPacketChangeGameState(8, this.thunderingStrength), this.provider.getDimensionId());
        }
        if (bl != this.isRaining()) {
            if (bl) {
                this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(2, 0.0f));
            } else {
                this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(1, 0.0f));
            }
            this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(7, this.rainingStrength));
            this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(8, this.thunderingStrength));
        }
    }

    @Override
    protected int getRenderDistanceChunks() {
        return this.mcServer.getConfigurationManager().getViewDistance();
    }

    public MinecraftServer getMinecraftServer() {
        return this.mcServer;
    }

    public EntityTracker getEntityTracker() {
        return this.theEntityTracker;
    }

    public PlayerManager getPlayerManager() {
        return this.thePlayerManager;
    }

    public Teleporter getDefaultTeleporter() {
        return this.worldTeleporter;
    }

    public void spawnParticle(EnumParticleTypes enumParticleTypes, double d, double d2, double d3, int n, double d4, double d5, double d6, double d7, int ... nArray) {
        this.spawnParticle(enumParticleTypes, false, d, d2, d3, n, d4, d5, d6, d7, nArray);
    }

    public void spawnParticle(EnumParticleTypes enumParticleTypes, boolean bl, double d, double d2, double d3, int n, double d4, double d5, double d6, double d7, int ... nArray) {
        S2APacketParticles s2APacketParticles = new S2APacketParticles(enumParticleTypes, bl, (float)d, (float)d2, (float)d3, (float)d4, (float)d5, (float)d6, (float)d7, n, nArray);
        for (int i = 0; i < this.playerEntities.size(); ++i) {
            EntityPlayerMP entityPlayerMP = (EntityPlayerMP)this.playerEntities.get(i);
            BlockPos \u26032 = entityPlayerMP.getPosition();
            double \u26033 = \u26032.distanceSq(d, d2, d3);
            if (!(\u26033 <= 256.0) && (!bl || !(\u26033 <= 65536.0))) continue;
            entityPlayerMP.playerNetServerHandler.sendPacket(s2APacketParticles);
        }
    }

    public Entity getEntityFromUuid(UUID uUID) {
        return this.entitiesByUuid.get(uUID);
    }

    @Override
    public ListenableFuture<Object> addScheduledTask(Runnable runnable) {
        return this.mcServer.addScheduledTask(runnable);
    }

    @Override
    public boolean isCallingFromMinecraftThread() {
        return this.mcServer.isCallingFromMinecraftThread();
    }

    static class ServerBlockEventList
    extends ArrayList<BlockEventData> {
        private ServerBlockEventList() {
        }
    }
}

