/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.server.management;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PlayerManager {
    private static final Logger pmLogger = LogManager.getLogger();
    private final WorldServer theWorldServer;
    private final List<EntityPlayerMP> players = Lists.newArrayList();
    private final LongHashMap<PlayerInstance> playerInstances = new LongHashMap();
    private final List<PlayerInstance> playerInstancesToUpdate = Lists.newArrayList();
    private final List<PlayerInstance> playerInstanceList = Lists.newArrayList();
    private int playerViewRadius;
    private long previousTotalWorldTime;
    private final int[][] xzDirectionsConst = new int[][]{{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

    public PlayerManager(WorldServer worldServer) {
        this.theWorldServer = worldServer;
        this.setPlayerViewRadius(worldServer.getMinecraftServer().getConfigurationManager().getViewDistance());
    }

    public WorldServer getWorldServer() {
        return this.theWorldServer;
    }

    public void updatePlayerInstances() {
        WorldProvider worldProvider;
        int n;
        long l = this.theWorldServer.getTotalWorldTime();
        if (l - this.previousTotalWorldTime > 8000L) {
            this.previousTotalWorldTime = l;
            for (n = 0; n < this.playerInstanceList.size(); ++n) {
                PlayerInstance playerInstance = this.playerInstanceList.get(n);
                playerInstance.onUpdate();
                playerInstance.processChunk();
            }
        } else {
            for (n = 0; n < this.playerInstancesToUpdate.size(); ++n) {
                PlayerInstance playerInstance = this.playerInstancesToUpdate.get(n);
                playerInstance.onUpdate();
            }
        }
        this.playerInstancesToUpdate.clear();
        if (this.players.isEmpty() && !(worldProvider = this.theWorldServer.provider).canRespawnHere()) {
            this.theWorldServer.theChunkProviderServer.unloadAllChunks();
        }
    }

    public boolean hasPlayerInstance(int n, int n2) {
        long l = (long)n + Integer.MAX_VALUE | (long)n2 + Integer.MAX_VALUE << 32;
        return this.playerInstances.getValueByKey(l) != null;
    }

    private PlayerInstance getPlayerInstance(int n, int n2, boolean bl) {
        long l = (long)n + Integer.MAX_VALUE | (long)n2 + Integer.MAX_VALUE << 32;
        PlayerInstance \u26032 = this.playerInstances.getValueByKey(l);
        if (\u26032 == null && bl) {
            \u26032 = new PlayerInstance(n, n2);
            this.playerInstances.add(l, \u26032);
            this.playerInstanceList.add(\u26032);
        }
        return \u26032;
    }

    public void markBlockForUpdate(BlockPos blockPos) {
        int n = blockPos.getX() >> 4;
        PlayerInstance \u26032 = this.getPlayerInstance(n, \u2603 = blockPos.getZ() >> 4, false);
        if (\u26032 != null) {
            \u26032.flagChunkForUpdate(blockPos.getX() & 0xF, blockPos.getY(), blockPos.getZ() & 0xF);
        }
    }

    public void addPlayer(EntityPlayerMP entityPlayerMP) {
        int n = (int)entityPlayerMP.posX >> 4;
        \u2603 = (int)entityPlayerMP.posZ >> 4;
        entityPlayerMP.managedPosX = entityPlayerMP.posX;
        entityPlayerMP.managedPosZ = entityPlayerMP.posZ;
        for (\u2603 = n - this.playerViewRadius; \u2603 <= n + this.playerViewRadius; ++\u2603) {
            for (\u2603 = \u2603 - this.playerViewRadius; \u2603 <= \u2603 + this.playerViewRadius; ++\u2603) {
                this.getPlayerInstance(\u2603, \u2603, true).addPlayer(entityPlayerMP);
            }
        }
        this.players.add(entityPlayerMP);
        this.filterChunkLoadQueue(entityPlayerMP);
    }

    public void filterChunkLoadQueue(EntityPlayerMP entityPlayerMP) {
        int n;
        ArrayList arrayList = Lists.newArrayList(entityPlayerMP.loadedChunks);
        int \u26032 = 0;
        int \u26033 = this.playerViewRadius;
        int \u26034 = (int)entityPlayerMP.posX >> 4;
        int \u26035 = (int)entityPlayerMP.posZ >> 4;
        int \u26036 = 0;
        int \u26037 = 0;
        ChunkCoordIntPair \u26038 = this.getPlayerInstance(\u26034, \u26035, true).chunkCoords;
        entityPlayerMP.loadedChunks.clear();
        if (arrayList.contains(\u26038)) {
            entityPlayerMP.loadedChunks.add(\u26038);
        }
        for (n = 1; n <= \u26033 * 2; ++n) {
            for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                int[] nArray = this.xzDirectionsConst[\u26032++ % 4];
                for (int i = 0; i < n; ++i) {
                    \u26038 = this.getPlayerInstance(\u26034 + (\u26036 += nArray[0]), \u26035 + (\u26037 += nArray[1]), true).chunkCoords;
                    if (!arrayList.contains(\u26038)) continue;
                    entityPlayerMP.loadedChunks.add(\u26038);
                }
            }
        }
        \u26032 %= 4;
        for (n = 0; n < \u26033 * 2; ++n) {
            \u26038 = this.getPlayerInstance(\u26034 + (\u26036 += this.xzDirectionsConst[\u26032][0]), \u26035 + (\u26037 += this.xzDirectionsConst[\u26032][1]), true).chunkCoords;
            if (!arrayList.contains(\u26038)) continue;
            entityPlayerMP.loadedChunks.add(\u26038);
        }
    }

    public void removePlayer(EntityPlayerMP entityPlayerMP2) {
        EntityPlayerMP entityPlayerMP2;
        int n = (int)entityPlayerMP2.managedPosX >> 4;
        \u2603 = (int)entityPlayerMP2.managedPosZ >> 4;
        for (\u2603 = n - this.playerViewRadius; \u2603 <= n + this.playerViewRadius; ++\u2603) {
            for (\u2603 = \u2603 - this.playerViewRadius; \u2603 <= \u2603 + this.playerViewRadius; ++\u2603) {
                PlayerInstance playerInstance = this.getPlayerInstance(\u2603, \u2603, false);
                if (playerInstance == null) continue;
                playerInstance.removePlayer(entityPlayerMP2);
            }
        }
        this.players.remove(entityPlayerMP2);
    }

    private boolean overlaps(int n, int n2, int n3, int n4, int n5) {
        \u2603 = n - n3;
        \u2603 = n2 - n4;
        if (\u2603 < -n5 || \u2603 > n5) {
            return false;
        }
        return \u2603 >= -n5 && \u2603 <= n5;
    }

    public void updateMountedMovingPlayer(EntityPlayerMP entityPlayerMP) {
        int n = (int)entityPlayerMP.posX >> 4;
        \u2603 = (int)entityPlayerMP.posZ >> 4;
        double \u26032 = entityPlayerMP.managedPosX - entityPlayerMP.posX;
        double \u26033 = entityPlayerMP.managedPosZ - entityPlayerMP.posZ;
        double \u26034 = \u26032 * \u26032 + \u26033 * \u26033;
        if (\u26034 < 64.0) {
            return;
        }
        \u2603 = (int)entityPlayerMP.managedPosX >> 4;
        \u2603 = (int)entityPlayerMP.managedPosZ >> 4;
        \u2603 = this.playerViewRadius;
        \u2603 = n - \u2603;
        \u2603 = \u2603 - \u2603;
        if (\u2603 == 0 && \u2603 == 0) {
            return;
        }
        for (\u2603 = n - \u2603; \u2603 <= n + \u2603; ++\u2603) {
            for (\u2603 = \u2603 - \u2603; \u2603 <= \u2603 + \u2603; ++\u2603) {
                if (!this.overlaps(\u2603, \u2603, \u2603, \u2603, \u2603)) {
                    this.getPlayerInstance(\u2603, \u2603, true).addPlayer(entityPlayerMP);
                }
                if (this.overlaps(\u2603 - \u2603, \u2603 - \u2603, n, \u2603, \u2603) || (\u2603 = this.getPlayerInstance(\u2603 - \u2603, \u2603 - \u2603, false)) == null) continue;
                \u2603.removePlayer(entityPlayerMP);
            }
        }
        this.filterChunkLoadQueue(entityPlayerMP);
        entityPlayerMP.managedPosX = entityPlayerMP.posX;
        entityPlayerMP.managedPosZ = entityPlayerMP.posZ;
    }

    public boolean isPlayerWatchingChunk(EntityPlayerMP entityPlayerMP, int n, int n2) {
        PlayerInstance playerInstance = this.getPlayerInstance(n, n2, false);
        return playerInstance != null && playerInstance.playersWatchingChunk.contains(entityPlayerMP) && !entityPlayerMP.loadedChunks.contains(playerInstance.chunkCoords);
    }

    public void setPlayerViewRadius(int n2) {
        int n2;
        if ((n2 = MathHelper.clamp_int(n2, 3, 32)) == this.playerViewRadius) {
            return;
        }
        \u2603 = n2 - this.playerViewRadius;
        ArrayList arrayList = Lists.newArrayList(this.players);
        for (EntityPlayerMP entityPlayerMP : arrayList) {
            int n3 = (int)entityPlayerMP.posX >> 4;
            \u2603 = (int)entityPlayerMP.posZ >> 4;
            if (\u2603 > 0) {
                for (i = n3 - n2; i <= n3 + n2; ++i) {
                    for (\u2603 = \u2603 - n2; \u2603 <= \u2603 + n2; ++\u2603) {
                        PlayerInstance playerInstance = this.getPlayerInstance(i, \u2603, true);
                        if (playerInstance.playersWatchingChunk.contains(entityPlayerMP)) continue;
                        playerInstance.addPlayer(entityPlayerMP);
                    }
                }
                continue;
            }
            for (int i = n3 - this.playerViewRadius; i <= n3 + this.playerViewRadius; ++i) {
                for (\u2603 = \u2603 - this.playerViewRadius; \u2603 <= \u2603 + this.playerViewRadius; ++\u2603) {
                    if (this.overlaps(i, \u2603, n3, \u2603, n2)) continue;
                    this.getPlayerInstance(i, \u2603, true).removePlayer(entityPlayerMP);
                }
            }
        }
        this.playerViewRadius = n2;
    }

    public static int getFurthestViewableBlock(int n) {
        return n * 16 - 16;
    }

    class PlayerInstance {
        private final List<EntityPlayerMP> playersWatchingChunk = Lists.newArrayList();
        private final ChunkCoordIntPair chunkCoords;
        private short[] locationOfBlockChange = new short[64];
        private int numBlocksToUpdate;
        private int flagsYAreasToUpdate;
        private long previousWorldTime;

        public PlayerInstance(int n, int n2) {
            this.chunkCoords = new ChunkCoordIntPair(n, n2);
            PlayerManager.this.getWorldServer().theChunkProviderServer.loadChunk(n, n2);
        }

        public void addPlayer(EntityPlayerMP entityPlayerMP) {
            if (this.playersWatchingChunk.contains(entityPlayerMP)) {
                pmLogger.debug("Failed to add player. {} already is in chunk {}, {}", new Object[]{entityPlayerMP, this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos});
                return;
            }
            if (this.playersWatchingChunk.isEmpty()) {
                this.previousWorldTime = PlayerManager.this.theWorldServer.getTotalWorldTime();
            }
            this.playersWatchingChunk.add(entityPlayerMP);
            entityPlayerMP.loadedChunks.add(this.chunkCoords);
        }

        public void removePlayer(EntityPlayerMP entityPlayerMP) {
            if (!this.playersWatchingChunk.contains(entityPlayerMP)) {
                return;
            }
            Chunk chunk = PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos);
            if (chunk.isPopulated()) {
                entityPlayerMP.playerNetServerHandler.sendPacket(new S21PacketChunkData(chunk, true, 0));
            }
            this.playersWatchingChunk.remove(entityPlayerMP);
            entityPlayerMP.loadedChunks.remove(this.chunkCoords);
            if (this.playersWatchingChunk.isEmpty()) {
                long l = (long)this.chunkCoords.chunkXPos + Integer.MAX_VALUE | (long)this.chunkCoords.chunkZPos + Integer.MAX_VALUE << 32;
                this.increaseInhabitedTime(chunk);
                PlayerManager.this.playerInstances.remove(l);
                PlayerManager.this.playerInstanceList.remove(this);
                if (this.numBlocksToUpdate > 0) {
                    PlayerManager.this.playerInstancesToUpdate.remove(this);
                }
                PlayerManager.this.getWorldServer().theChunkProviderServer.dropChunk(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos);
            }
        }

        public void processChunk() {
            this.increaseInhabitedTime(PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos));
        }

        private void increaseInhabitedTime(Chunk chunk) {
            chunk.setInhabitedTime(chunk.getInhabitedTime() + PlayerManager.this.theWorldServer.getTotalWorldTime() - this.previousWorldTime);
            this.previousWorldTime = PlayerManager.this.theWorldServer.getTotalWorldTime();
        }

        public void flagChunkForUpdate(int n, int n2, int n3) {
            if (this.numBlocksToUpdate == 0) {
                PlayerManager.this.playerInstancesToUpdate.add(this);
            }
            this.flagsYAreasToUpdate |= 1 << (n2 >> 4);
            if (this.numBlocksToUpdate < 64) {
                short s = (short)(n << 12 | n3 << 8 | n2);
                for (int i = 0; i < this.numBlocksToUpdate; ++i) {
                    if (this.locationOfBlockChange[i] != s) continue;
                    return;
                }
                this.locationOfBlockChange[this.numBlocksToUpdate++] = s;
            }
        }

        public void sendToAllPlayersWatchingChunk(Packet packet) {
            for (int i = 0; i < this.playersWatchingChunk.size(); ++i) {
                EntityPlayerMP entityPlayerMP = this.playersWatchingChunk.get(i);
                if (entityPlayerMP.loadedChunks.contains(this.chunkCoords)) continue;
                entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
        }

        public void onUpdate() {
            if (this.numBlocksToUpdate == 0) {
                return;
            }
            if (this.numBlocksToUpdate == 1) {
                int n = (this.locationOfBlockChange[0] >> 12 & 0xF) + this.chunkCoords.chunkXPos * 16;
                \u2603 = this.locationOfBlockChange[0] & 0xFF;
                \u2603 = (this.locationOfBlockChange[0] >> 8 & 0xF) + this.chunkCoords.chunkZPos * 16;
                BlockPos \u26032 = new BlockPos(n, \u2603, \u2603);
                this.sendToAllPlayersWatchingChunk(new S23PacketBlockChange(PlayerManager.this.theWorldServer, \u26032));
                if (PlayerManager.this.theWorldServer.getBlockState(\u26032).getBlock().hasTileEntity()) {
                    this.sendTileToAllPlayersWatchingChunk(PlayerManager.this.theWorldServer.getTileEntity(\u26032));
                }
            } else if (this.numBlocksToUpdate == 64) {
                \u2603 = this.chunkCoords.chunkXPos * 16;
                \u2603 = this.chunkCoords.chunkZPos * 16;
                this.sendToAllPlayersWatchingChunk(new S21PacketChunkData(PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos), false, this.flagsYAreasToUpdate));
                for (\u2603 = 0; \u2603 < 16; ++\u2603) {
                    if ((this.flagsYAreasToUpdate & 1 << \u2603) == 0) continue;
                    \u2603 = \u2603 << 4;
                    List<TileEntity> list = PlayerManager.this.theWorldServer.getTileEntitiesIn(\u2603, \u2603, \u2603, \u2603 + 16, \u2603 + 16, \u2603 + 16);
                    for (int i = 0; i < list.size(); ++i) {
                        this.sendTileToAllPlayersWatchingChunk(list.get(i));
                    }
                }
            } else {
                this.sendToAllPlayersWatchingChunk(new S22PacketMultiBlockChange(this.numBlocksToUpdate, this.locationOfBlockChange, PlayerManager.this.theWorldServer.getChunkFromChunkCoords(this.chunkCoords.chunkXPos, this.chunkCoords.chunkZPos)));
                for (int i = 0; i < this.numBlocksToUpdate; ++i) {
                    \u2603 = (this.locationOfBlockChange[i] >> 12 & 0xF) + this.chunkCoords.chunkXPos * 16;
                    \u2603 = this.locationOfBlockChange[i] & 0xFF;
                    \u2603 = (this.locationOfBlockChange[i] >> 8 & 0xF) + this.chunkCoords.chunkZPos * 16;
                    BlockPos blockPos = new BlockPos(\u2603, \u2603, \u2603);
                    if (!PlayerManager.this.theWorldServer.getBlockState(blockPos).getBlock().hasTileEntity()) continue;
                    this.sendTileToAllPlayersWatchingChunk(PlayerManager.this.theWorldServer.getTileEntity(blockPos));
                }
            }
            this.numBlocksToUpdate = 0;
            this.flagsYAreasToUpdate = 0;
        }

        private void sendTileToAllPlayersWatchingChunk(TileEntity tileEntity) {
            if (tileEntity != null && (\u2603 = tileEntity.getDescriptionPacket()) != null) {
                this.sendToAllPlayersWatchingChunk(\u2603);
            }
        }
    }
}

