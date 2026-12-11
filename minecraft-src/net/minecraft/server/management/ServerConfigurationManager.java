/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 *  com.mojang.authlib.GameProfile
 *  io.netty.buffer.Unpooled
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.server.management;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S41PacketServerDifficulty;
import net.minecraft.network.play.server.S44PacketWorldBorder;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.BanList;
import net.minecraft.server.management.IPBanEntry;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.server.management.PlayerProfileCache;
import net.minecraft.server.management.UserListBans;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.server.management.UserListOps;
import net.minecraft.server.management.UserListOpsEntry;
import net.minecraft.server.management.UserListWhitelist;
import net.minecraft.server.management.UserListWhitelistEntry;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.border.IBorderListener;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.demo.DemoWorldManager;
import net.minecraft.world.storage.IPlayerFileData;
import net.minecraft.world.storage.WorldInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ServerConfigurationManager {
    public static final File FILE_PLAYERBANS = new File("banned-players.json");
    public static final File FILE_IPBANS = new File("banned-ips.json");
    public static final File FILE_OPS = new File("ops.json");
    public static final File FILE_WHITELIST = new File("whitelist.json");
    private static final Logger logger = LogManager.getLogger();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    private final MinecraftServer mcServer;
    private final List<EntityPlayerMP> playerEntityList = Lists.newArrayList();
    private final Map<UUID, EntityPlayerMP> uuidToPlayerMap = Maps.newHashMap();
    private final UserListBans bannedPlayers = new UserListBans(FILE_PLAYERBANS);
    private final BanList bannedIPs = new BanList(FILE_IPBANS);
    private final UserListOps ops = new UserListOps(FILE_OPS);
    private final UserListWhitelist whiteListedPlayers = new UserListWhitelist(FILE_WHITELIST);
    private final Map<UUID, StatisticsFile> playerStatFiles = Maps.newHashMap();
    private IPlayerFileData playerNBTManagerObj;
    private boolean whiteListEnforced;
    protected int maxPlayers;
    private int viewDistance;
    private WorldSettings.GameType gameType;
    private boolean commandsAllowedForAll;
    private int playerPingIndex;

    public ServerConfigurationManager(MinecraftServer minecraftServer) {
        this.mcServer = minecraftServer;
        this.bannedPlayers.setLanServer(false);
        this.bannedIPs.setLanServer(false);
        this.maxPlayers = 8;
    }

    public void initializeConnectionToPlayer(NetworkManager networkManager, EntityPlayerMP entityPlayerMP2) {
        EntityPlayerMP entityPlayerMP2;
        GameProfile gameProfile = entityPlayerMP2.getGameProfile();
        PlayerProfileCache \u26032 = this.mcServer.getPlayerProfileCache();
        \u2603 = \u26032.getProfileByUUID(gameProfile.getId());
        String \u26033 = \u2603 == null ? gameProfile.getName() : \u2603.getName();
        \u26032.addEntry(gameProfile);
        NBTTagCompound \u26034 = this.readPlayerDataFromFile(entityPlayerMP2);
        entityPlayerMP2.setWorld(this.mcServer.worldServerForDimension(entityPlayerMP2.dimension));
        entityPlayerMP2.theItemInWorldManager.setWorld((WorldServer)entityPlayerMP2.worldObj);
        String \u26035 = "local";
        if (networkManager.getRemoteAddress() != null) {
            \u26035 = networkManager.getRemoteAddress().toString();
        }
        logger.info(entityPlayerMP2.getName() + "[" + \u26035 + "] logged in with entity id " + entityPlayerMP2.getEntityId() + " at (" + entityPlayerMP2.posX + ", " + entityPlayerMP2.posY + ", " + entityPlayerMP2.posZ + ")");
        WorldServer \u26036 = this.mcServer.worldServerForDimension(entityPlayerMP2.dimension);
        WorldInfo \u26037 = \u26036.getWorldInfo();
        BlockPos \u26038 = \u26036.getSpawnPoint();
        this.setPlayerGameTypeBasedOnOther(entityPlayerMP2, null, \u26036);
        NetHandlerPlayServer \u26039 = new NetHandlerPlayServer(this.mcServer, networkManager, entityPlayerMP2);
        \u26039.sendPacket(new S01PacketJoinGame(entityPlayerMP2.getEntityId(), entityPlayerMP2.theItemInWorldManager.getGameType(), \u26037.isHardcoreModeEnabled(), \u26036.provider.getDimensionId(), \u26036.getDifficulty(), this.getMaxPlayers(), \u26037.getTerrainType(), \u26036.getGameRules().getBoolean("reducedDebugInfo")));
        \u26039.sendPacket(new S3FPacketCustomPayload("MC|Brand", new PacketBuffer(Unpooled.buffer()).writeString(this.getServerInstance().getServerModName())));
        \u26039.sendPacket(new S41PacketServerDifficulty(\u26037.getDifficulty(), \u26037.isDifficultyLocked()));
        \u26039.sendPacket(new S05PacketSpawnPosition(\u26038));
        \u26039.sendPacket(new S39PacketPlayerAbilities(entityPlayerMP2.capabilities));
        \u26039.sendPacket(new S09PacketHeldItemChange(entityPlayerMP2.inventory.currentItem));
        entityPlayerMP2.getStatFile().func_150877_d();
        entityPlayerMP2.getStatFile().sendAchievements(entityPlayerMP2);
        this.sendScoreboard((ServerScoreboard)\u26036.getScoreboard(), entityPlayerMP2);
        this.mcServer.refreshStatusNextTick();
        ChatComponentTranslation \u260310 = !entityPlayerMP2.getName().equalsIgnoreCase(\u26033) ? new ChatComponentTranslation("multiplayer.player.joined.renamed", entityPlayerMP2.getDisplayName(), \u26033) : new ChatComponentTranslation("multiplayer.player.joined", entityPlayerMP2.getDisplayName());
        \u260310.getChatStyle().setColor(EnumChatFormatting.YELLOW);
        this.sendChatMsg(\u260310);
        this.playerLoggedIn(entityPlayerMP2);
        \u26039.setPlayerLocation(entityPlayerMP2.posX, entityPlayerMP2.posY, entityPlayerMP2.posZ, entityPlayerMP2.rotationYaw, entityPlayerMP2.rotationPitch);
        this.updateTimeAndWeatherForPlayer(entityPlayerMP2, \u26036);
        if (this.mcServer.getResourcePackUrl().length() > 0) {
            entityPlayerMP2.loadResourcePack(this.mcServer.getResourcePackUrl(), this.mcServer.getResourcePackHash());
        }
        Object \u260311 = entityPlayerMP2.getActivePotionEffects().iterator();
        while (\u260311.hasNext()) {
            PotionEffect potionEffect = \u260311.next();
            \u26039.sendPacket(new S1DPacketEntityEffect(entityPlayerMP2.getEntityId(), potionEffect));
        }
        entityPlayerMP2.addSelfToInternalCraftingInventory();
        if (\u26034 != null && \u26034.hasKey("Riding", 10) && (\u260311 = EntityList.createEntityFromNBT(\u26034.getCompoundTag("Riding"), \u26036)) != null) {
            ((Entity)\u260311).forceSpawn = true;
            \u26036.spawnEntityInWorld((Entity)\u260311);
            entityPlayerMP2.mountEntity((Entity)\u260311);
            ((Entity)\u260311).forceSpawn = false;
        }
    }

    protected void sendScoreboard(ServerScoreboard serverScoreboard, EntityPlayerMP entityPlayerMP) {
        HashSet hashSet = Sets.newHashSet();
        for (ScorePlayerTeam scorePlayerTeam : serverScoreboard.getTeams()) {
            entityPlayerMP.playerNetServerHandler.sendPacket(new S3EPacketTeams(scorePlayerTeam, 0));
        }
        for (int i = 0; i < 19; ++i) {
            ScoreObjective scoreObjective = serverScoreboard.getObjectiveInDisplaySlot(i);
            if (scoreObjective == null || hashSet.contains(scoreObjective)) continue;
            List<Packet> \u26032 = serverScoreboard.func_96550_d(scoreObjective);
            for (Packet packet : \u26032) {
                entityPlayerMP.playerNetServerHandler.sendPacket(packet);
            }
            hashSet.add(scoreObjective);
        }
    }

    public void setPlayerManager(WorldServer[] worldServerArray) {
        this.playerNBTManagerObj = worldServerArray[0].getSaveHandler().getPlayerNBTManager();
        worldServerArray[0].getWorldBorder().addListener(new IBorderListener(){

            @Override
            public void onSizeChanged(WorldBorder worldBorder, double d) {
                ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder, S44PacketWorldBorder.Action.SET_SIZE));
            }

            @Override
            public void onTransitionStarted(WorldBorder worldBorder, double d, double d2, long l) {
                ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder, S44PacketWorldBorder.Action.LERP_SIZE));
            }

            @Override
            public void onCenterChanged(WorldBorder worldBorder, double d, double d2) {
                ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder, S44PacketWorldBorder.Action.SET_CENTER));
            }

            @Override
            public void onWarningTimeChanged(WorldBorder worldBorder, int n) {
                ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder, S44PacketWorldBorder.Action.SET_WARNING_TIME));
            }

            @Override
            public void onWarningDistanceChanged(WorldBorder worldBorder, int n) {
                ServerConfigurationManager.this.sendPacketToAllPlayers(new S44PacketWorldBorder(worldBorder, S44PacketWorldBorder.Action.SET_WARNING_BLOCKS));
            }

            @Override
            public void onDamageAmountChanged(WorldBorder worldBorder, double d) {
            }

            @Override
            public void onDamageBufferChanged(WorldBorder worldBorder, double d) {
            }
        });
    }

    public void preparePlayer(EntityPlayerMP entityPlayerMP, WorldServer worldServer) {
        \u2603 = entityPlayerMP.getServerForPlayer();
        if (worldServer != null) {
            worldServer.getPlayerManager().removePlayer(entityPlayerMP);
        }
        \u2603.getPlayerManager().addPlayer(entityPlayerMP);
        \u2603.theChunkProviderServer.loadChunk((int)entityPlayerMP.posX >> 4, (int)entityPlayerMP.posZ >> 4);
    }

    public int getEntityViewDistance() {
        return PlayerManager.getFurthestViewableBlock(this.getViewDistance());
    }

    public NBTTagCompound readPlayerDataFromFile(EntityPlayerMP entityPlayerMP) {
        NBTTagCompound nBTTagCompound = this.mcServer.worldServers[0].getWorldInfo().getPlayerNBTTagCompound();
        if (entityPlayerMP.getName().equals(this.mcServer.getServerOwner()) && nBTTagCompound != null) {
            entityPlayerMP.readFromNBT(nBTTagCompound);
            \u2603 = nBTTagCompound;
            logger.debug("loading single player");
        } else {
            \u2603 = this.playerNBTManagerObj.readPlayerData(entityPlayerMP);
        }
        return \u2603;
    }

    protected void writePlayerData(EntityPlayerMP entityPlayerMP) {
        this.playerNBTManagerObj.writePlayerData(entityPlayerMP);
        StatisticsFile statisticsFile = this.playerStatFiles.get(entityPlayerMP.getUniqueID());
        if (statisticsFile != null) {
            statisticsFile.saveStatFile();
        }
    }

    public void playerLoggedIn(EntityPlayerMP entityPlayerMP) {
        this.playerEntityList.add(entityPlayerMP);
        this.uuidToPlayerMap.put(entityPlayerMP.getUniqueID(), entityPlayerMP);
        this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.ADD_PLAYER, entityPlayerMP));
        WorldServer worldServer = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
        worldServer.spawnEntityInWorld(entityPlayerMP);
        this.preparePlayer(entityPlayerMP, null);
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            EntityPlayerMP entityPlayerMP2 = this.playerEntityList.get(i);
            entityPlayerMP.playerNetServerHandler.sendPacket(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.ADD_PLAYER, entityPlayerMP2));
        }
    }

    public void serverUpdateMountedMovingPlayer(EntityPlayerMP entityPlayerMP) {
        entityPlayerMP.getServerForPlayer().getPlayerManager().updateMountedMovingPlayer(entityPlayerMP);
    }

    public void playerLoggedOut(EntityPlayerMP entityPlayerMP) {
        entityPlayerMP.triggerAchievement(StatList.leaveGameStat);
        this.writePlayerData(entityPlayerMP);
        WorldServer worldServer = entityPlayerMP.getServerForPlayer();
        if (entityPlayerMP.ridingEntity != null) {
            worldServer.removePlayerEntityDangerously(entityPlayerMP.ridingEntity);
            logger.debug("removing player mount");
        }
        worldServer.removeEntity(entityPlayerMP);
        worldServer.getPlayerManager().removePlayer(entityPlayerMP);
        this.playerEntityList.remove(entityPlayerMP);
        UUID \u26032 = entityPlayerMP.getUniqueID();
        EntityPlayerMP \u26033 = this.uuidToPlayerMap.get(\u26032);
        if (\u26033 == entityPlayerMP) {
            this.uuidToPlayerMap.remove(\u26032);
            this.playerStatFiles.remove(\u26032);
        }
        this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.REMOVE_PLAYER, entityPlayerMP));
    }

    public String allowUserToConnect(SocketAddress socketAddress, GameProfile gameProfile) {
        if (this.bannedPlayers.isBanned(gameProfile)) {
            UserListBansEntry userListBansEntry = (UserListBansEntry)this.bannedPlayers.getEntry(gameProfile);
            String \u26032 = "You are banned from this server!\nReason: " + userListBansEntry.getBanReason();
            if (userListBansEntry.getBanEndDate() != null) {
                \u26032 = \u26032 + "\nYour ban will be removed on " + dateFormat.format(userListBansEntry.getBanEndDate());
            }
            return \u26032;
        }
        if (!this.canJoin(gameProfile)) {
            return "You are not white-listed on this server!";
        }
        if (this.bannedIPs.isBanned(socketAddress)) {
            IPBanEntry \u26033 = this.bannedIPs.getBanEntry(socketAddress);
            String \u26034 = "Your IP address is banned from this server!\nReason: " + \u26033.getBanReason();
            if (\u26033.getBanEndDate() != null) {
                \u26034 = \u26034 + "\nYour ban will be removed on " + dateFormat.format(\u26033.getBanEndDate());
            }
            return \u26034;
        }
        if (this.playerEntityList.size() >= this.maxPlayers && !this.bypassesPlayerLimit(gameProfile)) {
            return "The server is full!";
        }
        return null;
    }

    public EntityPlayerMP createPlayerForUser(GameProfile gameProfile2) {
        GameProfile gameProfile2;
        Object object;
        UUID uUID = EntityPlayer.getUUID(gameProfile2);
        ArrayList \u26032 = Lists.newArrayList();
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            object = this.playerEntityList.get(i);
            if (!((Entity)object).getUniqueID().equals(uUID)) continue;
            \u26032.add(object);
        }
        EntityPlayerMP \u26033 = this.uuidToPlayerMap.get(gameProfile2.getId());
        if (\u26033 != null && !\u26032.contains(\u26033)) {
            \u26032.add(\u26033);
        }
        for (EntityPlayerMP entityPlayerMP : \u26032) {
            entityPlayerMP.playerNetServerHandler.kickPlayerFromServer("You logged in from another location");
        }
        object = this.mcServer.isDemo() ? new DemoWorldManager(this.mcServer.worldServerForDimension(0)) : new ItemInWorldManager(this.mcServer.worldServerForDimension(0));
        return new EntityPlayerMP(this.mcServer, this.mcServer.worldServerForDimension(0), gameProfile2, (ItemInWorldManager)object);
    }

    public EntityPlayerMP recreatePlayerEntity(EntityPlayerMP entityPlayerMP, int n, boolean bl) {
        entityPlayerMP.getServerForPlayer().getEntityTracker().removePlayerFromTrackers(entityPlayerMP);
        entityPlayerMP.getServerForPlayer().getEntityTracker().untrackEntity(entityPlayerMP);
        entityPlayerMP.getServerForPlayer().getPlayerManager().removePlayer(entityPlayerMP);
        this.playerEntityList.remove(entityPlayerMP);
        this.mcServer.worldServerForDimension(entityPlayerMP.dimension).removePlayerEntityDangerously(entityPlayerMP);
        BlockPos blockPos = entityPlayerMP.getBedLocation();
        boolean \u26032 = entityPlayerMP.isSpawnForced();
        entityPlayerMP.dimension = n;
        ItemInWorldManager \u26033 = this.mcServer.isDemo() ? new DemoWorldManager(this.mcServer.worldServerForDimension(entityPlayerMP.dimension)) : new ItemInWorldManager(this.mcServer.worldServerForDimension(entityPlayerMP.dimension));
        EntityPlayerMP \u26034 = new EntityPlayerMP(this.mcServer, this.mcServer.worldServerForDimension(entityPlayerMP.dimension), entityPlayerMP.getGameProfile(), \u26033);
        \u26034.playerNetServerHandler = entityPlayerMP.playerNetServerHandler;
        \u26034.clonePlayer(entityPlayerMP, bl);
        \u26034.setEntityId(entityPlayerMP.getEntityId());
        \u26034.setCommandStats(entityPlayerMP);
        WorldServer \u26035 = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
        this.setPlayerGameTypeBasedOnOther(\u26034, entityPlayerMP, \u26035);
        if (blockPos != null) {
            \u2603 = EntityPlayer.getBedSpawnLocation(this.mcServer.worldServerForDimension(entityPlayerMP.dimension), blockPos, \u26032);
            if (\u2603 != null) {
                \u26034.setLocationAndAngles((float)\u2603.getX() + 0.5f, (float)\u2603.getY() + 0.1f, (float)\u2603.getZ() + 0.5f, 0.0f, 0.0f);
                \u26034.setSpawnPoint(blockPos, \u26032);
            } else {
                \u26034.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(0, 0.0f));
            }
        }
        \u26035.theChunkProviderServer.loadChunk((int)\u26034.posX >> 4, (int)\u26034.posZ >> 4);
        while (!\u26035.getCollidingBoundingBoxes(\u26034, \u26034.getEntityBoundingBox()).isEmpty() && \u26034.posY < 256.0) {
            \u26034.setPosition(\u26034.posX, \u26034.posY + 1.0, \u26034.posZ);
        }
        \u26034.playerNetServerHandler.sendPacket(new S07PacketRespawn(\u26034.dimension, \u26034.worldObj.getDifficulty(), \u26034.worldObj.getWorldInfo().getTerrainType(), \u26034.theItemInWorldManager.getGameType()));
        \u2603 = \u26035.getSpawnPoint();
        \u26034.playerNetServerHandler.setPlayerLocation(\u26034.posX, \u26034.posY, \u26034.posZ, \u26034.rotationYaw, \u26034.rotationPitch);
        \u26034.playerNetServerHandler.sendPacket(new S05PacketSpawnPosition(\u2603));
        \u26034.playerNetServerHandler.sendPacket(new S1FPacketSetExperience(\u26034.experience, \u26034.experienceTotal, \u26034.experienceLevel));
        this.updateTimeAndWeatherForPlayer(\u26034, \u26035);
        \u26035.getPlayerManager().addPlayer(\u26034);
        \u26035.spawnEntityInWorld(\u26034);
        this.playerEntityList.add(\u26034);
        this.uuidToPlayerMap.put(\u26034.getUniqueID(), \u26034);
        \u26034.addSelfToInternalCraftingInventory();
        \u26034.setHealth(\u26034.getHealth());
        return \u26034;
    }

    public void transferPlayerToDimension(EntityPlayerMP entityPlayerMP, int n) {
        \u2603 = entityPlayerMP.dimension;
        WorldServer worldServer = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
        entityPlayerMP.dimension = n;
        \u2603 = this.mcServer.worldServerForDimension(entityPlayerMP.dimension);
        entityPlayerMP.playerNetServerHandler.sendPacket(new S07PacketRespawn(entityPlayerMP.dimension, entityPlayerMP.worldObj.getDifficulty(), entityPlayerMP.worldObj.getWorldInfo().getTerrainType(), entityPlayerMP.theItemInWorldManager.getGameType()));
        worldServer.removePlayerEntityDangerously(entityPlayerMP);
        entityPlayerMP.isDead = false;
        this.transferEntityToWorld(entityPlayerMP, \u2603, worldServer, \u2603);
        this.preparePlayer(entityPlayerMP, worldServer);
        entityPlayerMP.playerNetServerHandler.setPlayerLocation(entityPlayerMP.posX, entityPlayerMP.posY, entityPlayerMP.posZ, entityPlayerMP.rotationYaw, entityPlayerMP.rotationPitch);
        entityPlayerMP.theItemInWorldManager.setWorld(\u2603);
        this.updateTimeAndWeatherForPlayer(entityPlayerMP, \u2603);
        this.syncPlayerInventory(entityPlayerMP);
        for (PotionEffect potionEffect : entityPlayerMP.getActivePotionEffects()) {
            entityPlayerMP.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(entityPlayerMP.getEntityId(), potionEffect));
        }
    }

    public void transferEntityToWorld(Entity entity, int n, WorldServer worldServer, WorldServer worldServer2) {
        double \u26034;
        double \u26033 = entity.posX;
        \u26034 = entity.posZ;
        \u2603 = 8.0;
        float \u26032 = entity.rotationYaw;
        worldServer.theProfiler.startSection("moving");
        if (entity.dimension == -1) {
            \u26033 = MathHelper.clamp_double(\u26033 / \u2603, worldServer2.getWorldBorder().minX() + 16.0, worldServer2.getWorldBorder().maxX() - 16.0);
            \u26034 = MathHelper.clamp_double(\u26034 / \u2603, worldServer2.getWorldBorder().minZ() + 16.0, worldServer2.getWorldBorder().maxZ() - 16.0);
            entity.setLocationAndAngles(\u26033, entity.posY, \u26034, entity.rotationYaw, entity.rotationPitch);
            if (entity.isEntityAlive()) {
                worldServer.updateEntityWithOptionalForce(entity, false);
            }
        } else if (entity.dimension == 0) {
            \u26033 = MathHelper.clamp_double(\u26033 * \u2603, worldServer2.getWorldBorder().minX() + 16.0, worldServer2.getWorldBorder().maxX() - 16.0);
            \u26034 = MathHelper.clamp_double(\u26034 * \u2603, worldServer2.getWorldBorder().minZ() + 16.0, worldServer2.getWorldBorder().maxZ() - 16.0);
            entity.setLocationAndAngles(\u26033, entity.posY, \u26034, entity.rotationYaw, entity.rotationPitch);
            if (entity.isEntityAlive()) {
                worldServer.updateEntityWithOptionalForce(entity, false);
            }
        } else {
            BlockPos blockPos = n == 1 ? worldServer2.getSpawnPoint() : worldServer2.getSpawnCoordinate();
            \u26033 = blockPos.getX();
            entity.posY = blockPos.getY();
            \u26034 = blockPos.getZ();
            entity.setLocationAndAngles(\u26033, entity.posY, \u26034, 90.0f, 0.0f);
            if (entity.isEntityAlive()) {
                worldServer.updateEntityWithOptionalForce(entity, false);
            }
        }
        worldServer.theProfiler.endSection();
        if (n != 1) {
            worldServer.theProfiler.startSection("placing");
            \u26033 = MathHelper.clamp_int((int)\u26033, -29999872, 29999872);
            \u26034 = MathHelper.clamp_int((int)\u26034, -29999872, 29999872);
            if (entity.isEntityAlive()) {
                entity.setLocationAndAngles(\u26033, entity.posY, \u26034, entity.rotationYaw, entity.rotationPitch);
                worldServer2.getDefaultTeleporter().placeInPortal(entity, \u26032);
                worldServer2.spawnEntityInWorld(entity);
                worldServer2.updateEntityWithOptionalForce(entity, false);
            }
            worldServer.theProfiler.endSection();
        }
        entity.setWorld(worldServer2);
    }

    public void onTick() {
        if (++this.playerPingIndex > 600) {
            this.sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.UPDATE_LATENCY, this.playerEntityList));
            this.playerPingIndex = 0;
        }
    }

    public void sendPacketToAllPlayers(Packet packet) {
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            this.playerEntityList.get((int)i).playerNetServerHandler.sendPacket(packet);
        }
    }

    public void sendPacketToAllPlayersInDimension(Packet packet, int n) {
        for (\u2603 = 0; \u2603 < this.playerEntityList.size(); ++\u2603) {
            EntityPlayerMP entityPlayerMP = this.playerEntityList.get(\u2603);
            if (entityPlayerMP.dimension != n) continue;
            entityPlayerMP.playerNetServerHandler.sendPacket(packet);
        }
    }

    public void sendMessageToAllTeamMembers(EntityPlayer entityPlayer, IChatComponent iChatComponent) {
        Team team = entityPlayer.getTeam();
        if (team == null) {
            return;
        }
        Collection<String> \u26032 = team.getMembershipCollection();
        for (String string : \u26032) {
            EntityPlayerMP entityPlayerMP = this.getPlayerByUsername(string);
            if (entityPlayerMP == null || entityPlayerMP == entityPlayer) continue;
            entityPlayerMP.addChatMessage(iChatComponent);
        }
    }

    public void sendMessageToTeamOrEvryPlayer(EntityPlayer entityPlayer, IChatComponent iChatComponent) {
        Team team = entityPlayer.getTeam();
        if (team == null) {
            this.sendChatMsg(iChatComponent);
            return;
        }
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            EntityPlayerMP entityPlayerMP = this.playerEntityList.get(i);
            if (entityPlayerMP.getTeam() == team) continue;
            entityPlayerMP.addChatMessage(iChatComponent);
        }
    }

    public String func_181058_b(boolean bl) {
        String string = "";
        ArrayList \u26032 = Lists.newArrayList(this.playerEntityList);
        for (int i = 0; i < \u26032.size(); ++i) {
            if (i > 0) {
                string = string + ", ";
            }
            string = string + ((EntityPlayerMP)\u26032.get(i)).getName();
            if (!bl) continue;
            string = string + " (" + ((EntityPlayerMP)\u26032.get(i)).getUniqueID().toString() + ")";
        }
        return string;
    }

    public String[] getAllUsernames() {
        String[] stringArray = new String[this.playerEntityList.size()];
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            stringArray[i] = this.playerEntityList.get(i).getName();
        }
        return stringArray;
    }

    public GameProfile[] getAllProfiles() {
        GameProfile[] gameProfileArray = new GameProfile[this.playerEntityList.size()];
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            gameProfileArray[i] = this.playerEntityList.get(i).getGameProfile();
        }
        return gameProfileArray;
    }

    public UserListBans getBannedPlayers() {
        return this.bannedPlayers;
    }

    public BanList getBannedIPs() {
        return this.bannedIPs;
    }

    public void addOp(GameProfile gameProfile) {
        this.ops.addEntry(new UserListOpsEntry(gameProfile, this.mcServer.getOpPermissionLevel(), this.ops.bypassesPlayerLimit(gameProfile)));
    }

    public void removeOp(GameProfile gameProfile) {
        this.ops.removeEntry(gameProfile);
    }

    public boolean canJoin(GameProfile gameProfile) {
        return !this.whiteListEnforced || this.ops.hasEntry(gameProfile) || this.whiteListedPlayers.hasEntry(gameProfile);
    }

    public boolean canSendCommands(GameProfile gameProfile) {
        return this.ops.hasEntry(gameProfile) || this.mcServer.isSinglePlayer() && this.mcServer.worldServers[0].getWorldInfo().areCommandsAllowed() && this.mcServer.getServerOwner().equalsIgnoreCase(gameProfile.getName()) || this.commandsAllowedForAll;
    }

    public EntityPlayerMP getPlayerByUsername(String string) {
        for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
            if (!entityPlayerMP.getName().equalsIgnoreCase(string)) continue;
            return entityPlayerMP;
        }
        return null;
    }

    public void sendToAllNear(double d, double d2, double d3, double d4, int n, Packet packet) {
        this.sendToAllNearExcept(null, d, d2, d3, d4, n, packet);
    }

    public void sendToAllNearExcept(EntityPlayer entityPlayer, double d, double d2, double d3, double d4, int n, Packet packet) {
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            EntityPlayerMP entityPlayerMP = this.playerEntityList.get(i);
            if (entityPlayerMP == entityPlayer || entityPlayerMP.dimension != n || !((\u2603 = d - entityPlayerMP.posX) * \u2603 + (\u2603 = d2 - entityPlayerMP.posY) * \u2603 + (\u2603 = d3 - entityPlayerMP.posZ) * \u2603 < d4 * d4)) continue;
            entityPlayerMP.playerNetServerHandler.sendPacket(packet);
        }
    }

    public void saveAllPlayerData() {
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            this.writePlayerData(this.playerEntityList.get(i));
        }
    }

    public void addWhitelistedPlayer(GameProfile gameProfile) {
        this.whiteListedPlayers.addEntry(new UserListWhitelistEntry(gameProfile));
    }

    public void removePlayerFromWhitelist(GameProfile gameProfile) {
        this.whiteListedPlayers.removeEntry(gameProfile);
    }

    public UserListWhitelist getWhitelistedPlayers() {
        return this.whiteListedPlayers;
    }

    public String[] getWhitelistedPlayerNames() {
        return this.whiteListedPlayers.getKeys();
    }

    public UserListOps getOppedPlayers() {
        return this.ops;
    }

    public String[] getOppedPlayerNames() {
        return this.ops.getKeys();
    }

    public void loadWhiteList() {
    }

    public void updateTimeAndWeatherForPlayer(EntityPlayerMP entityPlayerMP, WorldServer worldServer) {
        WorldBorder worldBorder = this.mcServer.worldServers[0].getWorldBorder();
        entityPlayerMP.playerNetServerHandler.sendPacket(new S44PacketWorldBorder(worldBorder, S44PacketWorldBorder.Action.INITIALIZE));
        entityPlayerMP.playerNetServerHandler.sendPacket(new S03PacketTimeUpdate(worldServer.getTotalWorldTime(), worldServer.getWorldTime(), worldServer.getGameRules().getBoolean("doDaylightCycle")));
        if (worldServer.isRaining()) {
            entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(1, 0.0f));
            entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(7, worldServer.getRainStrength(1.0f)));
            entityPlayerMP.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(8, worldServer.getThunderStrength(1.0f)));
        }
    }

    public void syncPlayerInventory(EntityPlayerMP entityPlayerMP) {
        entityPlayerMP.sendContainerToPlayer(entityPlayerMP.inventoryContainer);
        entityPlayerMP.setPlayerHealthUpdated();
        entityPlayerMP.playerNetServerHandler.sendPacket(new S09PacketHeldItemChange(entityPlayerMP.inventory.currentItem));
    }

    public int getCurrentPlayerCount() {
        return this.playerEntityList.size();
    }

    public int getMaxPlayers() {
        return this.maxPlayers;
    }

    public String[] getAvailablePlayerDat() {
        return this.mcServer.worldServers[0].getSaveHandler().getPlayerNBTManager().getAvailablePlayerDat();
    }

    public void setWhiteListEnabled(boolean bl) {
        this.whiteListEnforced = bl;
    }

    public List<EntityPlayerMP> getPlayersMatchingAddress(String string) {
        ArrayList arrayList = Lists.newArrayList();
        for (EntityPlayerMP entityPlayerMP : this.playerEntityList) {
            if (!entityPlayerMP.getPlayerIP().equals(string)) continue;
            arrayList.add(entityPlayerMP);
        }
        return arrayList;
    }

    public int getViewDistance() {
        return this.viewDistance;
    }

    public MinecraftServer getServerInstance() {
        return this.mcServer;
    }

    public NBTTagCompound getHostPlayerData() {
        return null;
    }

    public void setGameType(WorldSettings.GameType gameType) {
        this.gameType = gameType;
    }

    private void setPlayerGameTypeBasedOnOther(EntityPlayerMP entityPlayerMP, EntityPlayerMP entityPlayerMP2, World world) {
        if (entityPlayerMP2 != null) {
            entityPlayerMP.theItemInWorldManager.setGameType(entityPlayerMP2.theItemInWorldManager.getGameType());
        } else if (this.gameType != null) {
            entityPlayerMP.theItemInWorldManager.setGameType(this.gameType);
        }
        entityPlayerMP.theItemInWorldManager.initializeGameType(world.getWorldInfo().getGameType());
    }

    public void setCommandsAllowedForAll(boolean bl) {
        this.commandsAllowedForAll = bl;
    }

    public void removeAllPlayers() {
        for (int i = 0; i < this.playerEntityList.size(); ++i) {
            this.playerEntityList.get((int)i).playerNetServerHandler.kickPlayerFromServer("Server closed");
        }
    }

    public void sendChatMsgImpl(IChatComponent iChatComponent, boolean bl) {
        this.mcServer.addChatMessage(iChatComponent);
        byte by = bl ? (byte)1 : 0;
        this.sendPacketToAllPlayers(new S02PacketChat(iChatComponent, by));
    }

    public void sendChatMsg(IChatComponent iChatComponent) {
        this.sendChatMsgImpl(iChatComponent, true);
    }

    public StatisticsFile getPlayerStatsFile(EntityPlayer entityPlayer) {
        StatisticsFile \u26032;
        UUID uUID = entityPlayer.getUniqueID();
        StatisticsFile statisticsFile = \u26032 = uUID == null ? null : this.playerStatFiles.get(uUID);
        if (\u26032 == null) {
            File file = new File(this.mcServer.worldServerForDimension(0).getSaveHandler().getWorldDirectory(), "stats");
            \u2603 = new File(file, uUID.toString() + ".json");
            if (!\u2603.exists() && (\u2603 = new File(file, entityPlayer.getName() + ".json")).exists() && \u2603.isFile()) {
                \u2603.renameTo(\u2603);
            }
            \u26032 = new StatisticsFile(this.mcServer, \u2603);
            \u26032.readStatFile();
            this.playerStatFiles.put(uUID, \u26032);
        }
        return \u26032;
    }

    public void setViewDistance(int n) {
        this.viewDistance = n;
        if (this.mcServer.worldServers == null) {
            return;
        }
        for (WorldServer worldServer : this.mcServer.worldServers) {
            if (worldServer == null) continue;
            worldServer.getPlayerManager().setPlayerViewRadius(n);
        }
    }

    public List<EntityPlayerMP> getPlayerList() {
        return this.playerEntityList;
    }

    public EntityPlayerMP getPlayerByUUID(UUID uUID) {
        return this.uuidToPlayerMap.get(uUID);
    }

    public boolean bypassesPlayerLimit(GameProfile gameProfile) {
        return false;
    }
}

