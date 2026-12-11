/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Sets
 */
package net.minecraft.client.multiplayer;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSoundMinecart;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.particle.EntityFirework;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.SaveDataMemoryStorage;
import net.minecraft.world.storage.SaveHandlerMP;
import net.minecraft.world.storage.WorldInfo;

public class WorldClient
extends World {
    private NetHandlerPlayClient sendQueue;
    private ChunkProviderClient clientChunkProvider;
    private final Set<Entity> entityList = Sets.newHashSet();
    private final Set<Entity> entitySpawnQueue = Sets.newHashSet();
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Set<ChunkCoordIntPair> previousActiveChunkSet = Sets.newHashSet();

    public WorldClient(NetHandlerPlayClient netHandlerPlayClient, WorldSettings worldSettings, int n, EnumDifficulty enumDifficulty, Profiler profiler) {
        super(new SaveHandlerMP(), new WorldInfo(worldSettings, "MpServer"), WorldProvider.getProviderForDimension(n), profiler, true);
        this.sendQueue = netHandlerPlayClient;
        this.getWorldInfo().setDifficulty(enumDifficulty);
        this.setSpawnPoint(new BlockPos(8, 64, 8));
        this.provider.registerWorld(this);
        this.chunkProvider = this.createChunkProvider();
        this.mapStorage = new SaveDataMemoryStorage();
        this.calculateInitialSkylight();
        this.calculateInitialWeather();
    }

    @Override
    public void tick() {
        super.tick();
        this.setTotalWorldTime(this.getTotalWorldTime() + 1L);
        if (this.getGameRules().getBoolean("doDaylightCycle")) {
            this.setWorldTime(this.getWorldTime() + 1L);
        }
        this.theProfiler.startSection("reEntryProcessing");
        for (int i = 0; i < 10 && !this.entitySpawnQueue.isEmpty(); ++i) {
            Entity entity = this.entitySpawnQueue.iterator().next();
            this.entitySpawnQueue.remove(entity);
            if (this.loadedEntityList.contains(entity)) continue;
            this.spawnEntityInWorld(entity);
        }
        this.theProfiler.endStartSection("chunkCache");
        this.clientChunkProvider.unloadQueuedChunks();
        this.theProfiler.endStartSection("blocks");
        this.updateBlocks();
        this.theProfiler.endSection();
    }

    public void invalidateBlockReceiveRegion(int n, int n2, int n3, int n4, int n5, int n6) {
    }

    @Override
    protected IChunkProvider createChunkProvider() {
        this.clientChunkProvider = new ChunkProviderClient(this);
        return this.clientChunkProvider;
    }

    @Override
    protected void updateBlocks() {
        super.updateBlocks();
        this.previousActiveChunkSet.retainAll(this.activeChunkSet);
        if (this.previousActiveChunkSet.size() == this.activeChunkSet.size()) {
            this.previousActiveChunkSet.clear();
        }
        int n = 0;
        for (ChunkCoordIntPair chunkCoordIntPair : this.activeChunkSet) {
            if (this.previousActiveChunkSet.contains(chunkCoordIntPair)) continue;
            int n2 = chunkCoordIntPair.chunkXPos * 16;
            \u2603 = chunkCoordIntPair.chunkZPos * 16;
            this.theProfiler.startSection("getChunk");
            Chunk \u26032 = this.getChunkFromChunkCoords(chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
            this.playMoodSoundAndCheckLight(n2, \u2603, \u26032);
            this.theProfiler.endSection();
            this.previousActiveChunkSet.add(chunkCoordIntPair);
            if (++n < 10) continue;
            return;
        }
    }

    public void doPreChunk(int n, int n2, boolean bl) {
        if (bl) {
            this.clientChunkProvider.loadChunk(n, n2);
        } else {
            this.clientChunkProvider.unloadChunk(n, n2);
        }
        if (!bl) {
            this.markBlockRangeForRenderUpdate(n * 16, 0, n2 * 16, n * 16 + 15, 256, n2 * 16 + 15);
        }
    }

    @Override
    public boolean spawnEntityInWorld(Entity entity) {
        boolean bl = super.spawnEntityInWorld(entity);
        this.entityList.add(entity);
        if (!bl) {
            this.entitySpawnQueue.add(entity);
        } else if (entity instanceof EntityMinecart) {
            this.mc.getSoundHandler().playSound(new MovingSoundMinecart((EntityMinecart)entity));
        }
        return bl;
    }

    @Override
    public void removeEntity(Entity entity) {
        super.removeEntity(entity);
        this.entityList.remove(entity);
    }

    @Override
    protected void onEntityAdded(Entity entity) {
        super.onEntityAdded(entity);
        if (this.entitySpawnQueue.contains(entity)) {
            this.entitySpawnQueue.remove(entity);
        }
    }

    @Override
    protected void onEntityRemoved(Entity entity) {
        super.onEntityRemoved(entity);
        boolean bl = false;
        if (this.entityList.contains(entity)) {
            if (entity.isEntityAlive()) {
                this.entitySpawnQueue.add(entity);
                bl = true;
            } else {
                this.entityList.remove(entity);
            }
        }
    }

    public void addEntityToWorld(int n, Entity entity) {
        \u2603 = this.getEntityByID(n);
        if (\u2603 != null) {
            this.removeEntity(\u2603);
        }
        this.entityList.add(entity);
        entity.setEntityId(n);
        if (!this.spawnEntityInWorld(entity)) {
            this.entitySpawnQueue.add(entity);
        }
        this.entitiesById.addKey(n, entity);
    }

    @Override
    public Entity getEntityByID(int n) {
        if (n == this.mc.thePlayer.getEntityId()) {
            return this.mc.thePlayer;
        }
        return super.getEntityByID(n);
    }

    public Entity removeEntityFromWorld(int n) {
        Entity entity = (Entity)this.entitiesById.removeObject(n);
        if (entity != null) {
            this.entityList.remove(entity);
            this.removeEntity(entity);
        }
        return entity;
    }

    public boolean invalidateRegionAndSetBlock(BlockPos blockPos, IBlockState iBlockState) {
        int n = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        this.invalidateBlockReceiveRegion(n, \u2603, \u2603, n, \u2603, \u2603);
        return super.setBlockState(blockPos, iBlockState, 3);
    }

    @Override
    public void sendQuittingDisconnectingPacket() {
        this.sendQueue.getNetworkManager().closeChannel(new ChatComponentText("Quitting"));
    }

    @Override
    protected void updateWeather() {
    }

    @Override
    protected int getRenderDistanceChunks() {
        return this.mc.gameSettings.renderDistanceChunks;
    }

    public void doVoidFogParticles(int n, int n2, int n3) {
        \u2603 = 16;
        Random random = new Random();
        ItemStack \u26032 = this.mc.thePlayer.getHeldItem();
        boolean \u26033 = this.mc.playerController.getCurrentGameType() == WorldSettings.GameType.CREATIVE && \u26032 != null && Block.getBlockFromItem(\u26032.getItem()) == Blocks.barrier;
        BlockPos.MutableBlockPos \u26034 = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 1000; ++i) {
            \u2603 = n + this.rand.nextInt(\u2603) - this.rand.nextInt(\u2603);
            \u2603 = n2 + this.rand.nextInt(\u2603) - this.rand.nextInt(\u2603);
            \u2603 = n3 + this.rand.nextInt(\u2603) - this.rand.nextInt(\u2603);
            \u26034.set(\u2603, \u2603, \u2603);
            IBlockState iBlockState = this.getBlockState(\u26034);
            iBlockState.getBlock().randomDisplayTick(this, \u26034, iBlockState, random);
            if (!\u26033 || iBlockState.getBlock() != Blocks.barrier) continue;
            this.spawnParticle(EnumParticleTypes.BARRIER, (float)\u2603 + 0.5f, (double)((float)\u2603 + 0.5f), (double)((float)\u2603 + 0.5f), 0.0, 0.0, 0.0, new int[0]);
        }
    }

    public void removeAllEntities() {
        int \u26033;
        int \u26032;
        Entity entity;
        int n;
        this.loadedEntityList.removeAll(this.unloadedEntityList);
        for (n = 0; n < this.unloadedEntityList.size(); ++n) {
            entity = (Entity)this.unloadedEntityList.get(n);
            \u26032 = entity.chunkCoordX;
            \u26033 = entity.chunkCoordZ;
            if (!entity.addedToChunk || !this.isChunkLoaded(\u26032, \u26033, true)) continue;
            this.getChunkFromChunkCoords(\u26032, \u26033).removeEntity(entity);
        }
        for (n = 0; n < this.unloadedEntityList.size(); ++n) {
            this.onEntityRemoved((Entity)this.unloadedEntityList.get(n));
        }
        this.unloadedEntityList.clear();
        for (n = 0; n < this.loadedEntityList.size(); ++n) {
            entity = (Entity)this.loadedEntityList.get(n);
            if (entity.ridingEntity != null) {
                if (!entity.ridingEntity.isDead && entity.ridingEntity.riddenByEntity == entity) continue;
                entity.ridingEntity.riddenByEntity = null;
                entity.ridingEntity = null;
            }
            if (!entity.isDead) continue;
            \u26032 = entity.chunkCoordX;
            \u26033 = entity.chunkCoordZ;
            if (entity.addedToChunk && this.isChunkLoaded(\u26032, \u26033, true)) {
                this.getChunkFromChunkCoords(\u26032, \u26033).removeEntity(entity);
            }
            this.loadedEntityList.remove(n--);
            this.onEntityRemoved(entity);
        }
    }

    @Override
    public CrashReportCategory addWorldInfoToCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = super.addWorldInfoToCrashReport(crashReport);
        crashReportCategory.addCrashSectionCallable("Forced entities", new Callable<String>(){

            @Override
            public String call() {
                return WorldClient.this.entityList.size() + " total; " + WorldClient.this.entityList.toString();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Retry entities", new Callable<String>(){

            @Override
            public String call() {
                return WorldClient.this.entitySpawnQueue.size() + " total; " + WorldClient.this.entitySpawnQueue.toString();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Server brand", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return ((WorldClient)WorldClient.this).mc.thePlayer.getClientBrand();
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        crashReportCategory.addCrashSectionCallable("Server type", new Callable<String>(){

            @Override
            public String call() throws Exception {
                return WorldClient.this.mc.getIntegratedServer() == null ? "Non-integrated multiplayer server" : "Integrated singleplayer server";
            }

            @Override
            public /* synthetic */ Object call() throws Exception {
                return this.call();
            }
        });
        return crashReportCategory;
    }

    public void playSoundAtPos(BlockPos blockPos, String string, float f, float f2, boolean bl) {
        this.playSound((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, string, f, f2, bl);
    }

    @Override
    public void playSound(double d, double d2, double d3, String string, float f, float f2, boolean bl) {
        double d4 = this.mc.getRenderViewEntity().getDistanceSq(d, d2, d3);
        PositionedSoundRecord \u26032 = new PositionedSoundRecord(new ResourceLocation(string), f, f2, (float)d, (float)d2, (float)d3);
        if (bl && d4 > 100.0) {
            \u2603 = Math.sqrt(d4) / 40.0;
            this.mc.getSoundHandler().playDelayedSound(\u26032, (int)(\u2603 * 20.0));
        } else {
            this.mc.getSoundHandler().playSound(\u26032);
        }
    }

    @Override
    public void makeFireworks(double d, double d2, double d3, double d4, double d5, double d6, NBTTagCompound nBTTagCompound) {
        this.mc.effectRenderer.addEffect(new EntityFirework.StarterFX(this, d, d2, d3, d4, d5, d6, this.mc.effectRenderer, nBTTagCompound));
    }

    public void setWorldScoreboard(Scoreboard scoreboard) {
        this.worldScoreboard = scoreboard;
    }

    @Override
    public void setWorldTime(long l) {
        if (l < 0L) {
            l = -l;
            this.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
        } else {
            this.getGameRules().setOrCreateGameRule("doDaylightCycle", "true");
        }
        super.setWorldTime(l);
    }
}

