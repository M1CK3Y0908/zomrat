/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 *  com.google.common.util.concurrent.FutureCallback
 *  com.google.common.util.concurrent.Futures
 *  com.mojang.authlib.GameProfile
 *  io.netty.buffer.Unpooled
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.network;

import com.google.common.collect.Maps;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.GuardianSound;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.GuiScreenDemo;
import net.minecraft.client.gui.GuiScreenRealmsProxy;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.particle.EntityPickupFX;
import net.minecraft.client.player.inventory.ContainerLocalMenu;
import net.minecraft.client.player.inventory.LocalBlockIntercommunication;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.stream.MetadataAchievement;
import net.minecraft.client.stream.MetadataCombat;
import net.minecraft.client.stream.MetadataPlayerDeath;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.NpcMerchant;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.network.play.server.S06PacketUpdateHealth;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import net.minecraft.network.play.server.S0EPacketSpawnObject;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S10PacketSpawnPainting;
import net.minecraft.network.play.server.S11PacketSpawnExperienceOrb;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S20PacketEntityProperties;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S24PacketBlockAction;
import net.minecraft.network.play.server.S25PacketBlockBreakAnim;
import net.minecraft.network.play.server.S26PacketMapChunkBulk;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S28PacketEffect;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S31PacketWindowProperty;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.network.play.server.S33PacketUpdateSign;
import net.minecraft.network.play.server.S34PacketMaps;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.network.play.server.S36PacketSignEditorOpen;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.network.play.server.S41PacketServerDifficulty;
import net.minecraft.network.play.server.S42PacketCombatEvent;
import net.minecraft.network.play.server.S43PacketCamera;
import net.minecraft.network.play.server.S44PacketWorldBorder;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S46PacketSetCompressionLevel;
import net.minecraft.network.play.server.S47PacketPlayerListHeaderFooter;
import net.minecraft.network.play.server.S48PacketResourcePackSend;
import net.minecraft.network.play.server.S49PacketUpdateEntityNBT;
import net.minecraft.potion.PotionEffect;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StringUtils;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerPlayClient
implements INetHandlerPlayClient {
    private static final Logger logger = LogManager.getLogger();
    private final NetworkManager netManager;
    private final GameProfile profile;
    private final GuiScreen guiScreenServer;
    private Minecraft gameController;
    private WorldClient clientWorldController;
    private boolean doneLoadingTerrain;
    private final Map<UUID, NetworkPlayerInfo> playerInfoMap = Maps.newHashMap();
    public int currentServerMaxPlayers = 20;
    private boolean field_147308_k = false;
    private final Random avRandomizer = new Random();

    public NetHandlerPlayClient(Minecraft minecraft, GuiScreen guiScreen, NetworkManager networkManager, GameProfile gameProfile) {
        this.gameController = minecraft;
        this.guiScreenServer = guiScreen;
        this.netManager = networkManager;
        this.profile = gameProfile;
    }

    public void cleanup() {
        this.clientWorldController = null;
    }

    @Override
    public void handleJoinGame(S01PacketJoinGame s01PacketJoinGame) {
        PacketThreadUtil.checkThreadAndEnqueue(s01PacketJoinGame, this, this.gameController);
        this.gameController.playerController = new PlayerControllerMP(this.gameController, this);
        this.clientWorldController = new WorldClient(this, new WorldSettings(0L, s01PacketJoinGame.getGameType(), false, s01PacketJoinGame.isHardcoreMode(), s01PacketJoinGame.getWorldType()), s01PacketJoinGame.getDimension(), s01PacketJoinGame.getDifficulty(), this.gameController.mcProfiler);
        this.gameController.gameSettings.difficulty = s01PacketJoinGame.getDifficulty();
        this.gameController.loadWorld(this.clientWorldController);
        this.gameController.thePlayer.dimension = s01PacketJoinGame.getDimension();
        this.gameController.displayGuiScreen(new GuiDownloadTerrain(this));
        this.gameController.thePlayer.setEntityId(s01PacketJoinGame.getEntityId());
        this.currentServerMaxPlayers = s01PacketJoinGame.getMaxPlayers();
        this.gameController.thePlayer.setReducedDebug(s01PacketJoinGame.isReducedDebugInfo());
        this.gameController.playerController.setGameType(s01PacketJoinGame.getGameType());
        this.gameController.gameSettings.sendSettingsToServer();
        this.netManager.sendPacket(new C17PacketCustomPayload("MC|Brand", new PacketBuffer(Unpooled.buffer()).writeString(ClientBrandRetriever.getClientModName())));
    }

    @Override
    public void handleSpawnObject(S0EPacketSpawnObject s0EPacketSpawnObject2) {
        S0EPacketSpawnObject s0EPacketSpawnObject2;
        Entity[] entityArray;
        PacketThreadUtil.checkThreadAndEnqueue(s0EPacketSpawnObject2, this, this.gameController);
        double d = (double)s0EPacketSpawnObject2.getX() / 32.0;
        \u2603 = (double)s0EPacketSpawnObject2.getY() / 32.0;
        \u2603 = (double)s0EPacketSpawnObject2.getZ() / 32.0;
        Entity \u26032 = null;
        if (s0EPacketSpawnObject2.getType() == 10) {
            \u26032 = EntityMinecart.getMinecart(this.clientWorldController, d, \u2603, \u2603, EntityMinecart.EnumMinecartType.byNetworkID(s0EPacketSpawnObject2.func_149009_m()));
        } else if (s0EPacketSpawnObject2.getType() == 90) {
            entityArray = this.clientWorldController.getEntityByID(s0EPacketSpawnObject2.func_149009_m());
            if (entityArray instanceof EntityPlayer) {
                \u26032 = new EntityFishHook(this.clientWorldController, d, \u2603, \u2603, (EntityPlayer)entityArray);
            }
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 60) {
            \u26032 = new EntityArrow(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 61) {
            \u26032 = new EntitySnowball(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 71) {
            \u26032 = new EntityItemFrame(this.clientWorldController, new BlockPos(MathHelper.floor_double(d), MathHelper.floor_double(\u2603), MathHelper.floor_double(\u2603)), EnumFacing.getHorizontal(s0EPacketSpawnObject2.func_149009_m()));
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 77) {
            \u26032 = new EntityLeashKnot(this.clientWorldController, new BlockPos(MathHelper.floor_double(d), MathHelper.floor_double(\u2603), MathHelper.floor_double(\u2603)));
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 65) {
            \u26032 = new EntityEnderPearl(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 72) {
            \u26032 = new EntityEnderEye(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 76) {
            \u26032 = new EntityFireworkRocket(this.clientWorldController, d, \u2603, \u2603, null);
        } else if (s0EPacketSpawnObject2.getType() == 63) {
            \u26032 = new EntityLargeFireball(this.clientWorldController, d, \u2603, \u2603, (double)s0EPacketSpawnObject2.getSpeedX() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedY() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedZ() / 8000.0);
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 64) {
            \u26032 = new EntitySmallFireball(this.clientWorldController, d, \u2603, \u2603, (double)s0EPacketSpawnObject2.getSpeedX() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedY() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedZ() / 8000.0);
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 66) {
            \u26032 = new EntityWitherSkull(this.clientWorldController, d, \u2603, \u2603, (double)s0EPacketSpawnObject2.getSpeedX() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedY() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedZ() / 8000.0);
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 62) {
            \u26032 = new EntityEgg(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 73) {
            \u26032 = new EntityPotion((World)this.clientWorldController, d, \u2603, \u2603, s0EPacketSpawnObject2.func_149009_m());
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 75) {
            \u26032 = new EntityExpBottle(this.clientWorldController, d, \u2603, \u2603);
            s0EPacketSpawnObject2.func_149002_g(0);
        } else if (s0EPacketSpawnObject2.getType() == 1) {
            \u26032 = new EntityBoat(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 50) {
            \u26032 = new EntityTNTPrimed(this.clientWorldController, d, \u2603, \u2603, null);
        } else if (s0EPacketSpawnObject2.getType() == 78) {
            \u26032 = new EntityArmorStand(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 51) {
            \u26032 = new EntityEnderCrystal(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 2) {
            \u26032 = new EntityItem(this.clientWorldController, d, \u2603, \u2603);
        } else if (s0EPacketSpawnObject2.getType() == 70) {
            \u26032 = new EntityFallingBlock(this.clientWorldController, d, \u2603, \u2603, Block.getStateById(s0EPacketSpawnObject2.func_149009_m() & 0xFFFF));
            s0EPacketSpawnObject2.func_149002_g(0);
        }
        if (\u26032 != null) {
            \u26032.serverPosX = s0EPacketSpawnObject2.getX();
            \u26032.serverPosY = s0EPacketSpawnObject2.getY();
            \u26032.serverPosZ = s0EPacketSpawnObject2.getZ();
            \u26032.rotationPitch = (float)(s0EPacketSpawnObject2.getPitch() * 360) / 256.0f;
            \u26032.rotationYaw = (float)(s0EPacketSpawnObject2.getYaw() * 360) / 256.0f;
            entityArray = \u26032.getParts();
            if (entityArray != null) {
                int n = s0EPacketSpawnObject2.getEntityID() - \u26032.getEntityId();
                for (\u2603 = 0; \u2603 < entityArray.length; ++\u2603) {
                    entityArray[\u2603].setEntityId(entityArray[\u2603].getEntityId() + n);
                }
            }
            \u26032.setEntityId(s0EPacketSpawnObject2.getEntityID());
            this.clientWorldController.addEntityToWorld(s0EPacketSpawnObject2.getEntityID(), \u26032);
            if (s0EPacketSpawnObject2.func_149009_m() > 0) {
                if (s0EPacketSpawnObject2.getType() == 60 && (\u2603 = this.clientWorldController.getEntityByID(s0EPacketSpawnObject2.func_149009_m())) instanceof EntityLivingBase && \u26032 instanceof EntityArrow) {
                    ((EntityArrow)\u26032).shootingEntity = \u2603;
                }
                \u26032.setVelocity((double)s0EPacketSpawnObject2.getSpeedX() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedY() / 8000.0, (double)s0EPacketSpawnObject2.getSpeedZ() / 8000.0);
            }
        }
    }

    @Override
    public void handleSpawnExperienceOrb(S11PacketSpawnExperienceOrb s11PacketSpawnExperienceOrb) {
        PacketThreadUtil.checkThreadAndEnqueue(s11PacketSpawnExperienceOrb, this, this.gameController);
        EntityXPOrb entityXPOrb = new EntityXPOrb(this.clientWorldController, (double)s11PacketSpawnExperienceOrb.getX() / 32.0, (double)s11PacketSpawnExperienceOrb.getY() / 32.0, (double)s11PacketSpawnExperienceOrb.getZ() / 32.0, s11PacketSpawnExperienceOrb.getXPValue());
        entityXPOrb.serverPosX = s11PacketSpawnExperienceOrb.getX();
        entityXPOrb.serverPosY = s11PacketSpawnExperienceOrb.getY();
        entityXPOrb.serverPosZ = s11PacketSpawnExperienceOrb.getZ();
        entityXPOrb.rotationYaw = 0.0f;
        entityXPOrb.rotationPitch = 0.0f;
        entityXPOrb.setEntityId(s11PacketSpawnExperienceOrb.getEntityID());
        this.clientWorldController.addEntityToWorld(s11PacketSpawnExperienceOrb.getEntityID(), entityXPOrb);
    }

    @Override
    public void handleSpawnGlobalEntity(S2CPacketSpawnGlobalEntity s2CPacketSpawnGlobalEntity) {
        PacketThreadUtil.checkThreadAndEnqueue(s2CPacketSpawnGlobalEntity, this, this.gameController);
        double d = (double)s2CPacketSpawnGlobalEntity.func_149051_d() / 32.0;
        \u2603 = (double)s2CPacketSpawnGlobalEntity.func_149050_e() / 32.0;
        \u2603 = (double)s2CPacketSpawnGlobalEntity.func_149049_f() / 32.0;
        EntityLightningBolt \u26032 = null;
        if (s2CPacketSpawnGlobalEntity.func_149053_g() == 1) {
            \u26032 = new EntityLightningBolt(this.clientWorldController, d, \u2603, \u2603);
        }
        if (\u26032 != null) {
            \u26032.serverPosX = s2CPacketSpawnGlobalEntity.func_149051_d();
            \u26032.serverPosY = s2CPacketSpawnGlobalEntity.func_149050_e();
            \u26032.serverPosZ = s2CPacketSpawnGlobalEntity.func_149049_f();
            \u26032.rotationYaw = 0.0f;
            \u26032.rotationPitch = 0.0f;
            \u26032.setEntityId(s2CPacketSpawnGlobalEntity.func_149052_c());
            this.clientWorldController.addWeatherEffect(\u26032);
        }
    }

    @Override
    public void handleSpawnPainting(S10PacketSpawnPainting s10PacketSpawnPainting) {
        PacketThreadUtil.checkThreadAndEnqueue(s10PacketSpawnPainting, this, this.gameController);
        EntityPainting entityPainting = new EntityPainting(this.clientWorldController, s10PacketSpawnPainting.getPosition(), s10PacketSpawnPainting.getFacing(), s10PacketSpawnPainting.getTitle());
        this.clientWorldController.addEntityToWorld(s10PacketSpawnPainting.getEntityID(), entityPainting);
    }

    @Override
    public void handleEntityVelocity(S12PacketEntityVelocity s12PacketEntityVelocity) {
        PacketThreadUtil.checkThreadAndEnqueue(s12PacketEntityVelocity, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s12PacketEntityVelocity.getEntityID());
        if (entity == null) {
            return;
        }
        entity.setVelocity((double)s12PacketEntityVelocity.getMotionX() / 8000.0, (double)s12PacketEntityVelocity.getMotionY() / 8000.0, (double)s12PacketEntityVelocity.getMotionZ() / 8000.0);
    }

    @Override
    public void handleEntityMetadata(S1CPacketEntityMetadata s1CPacketEntityMetadata) {
        PacketThreadUtil.checkThreadAndEnqueue(s1CPacketEntityMetadata, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s1CPacketEntityMetadata.getEntityId());
        if (entity != null && s1CPacketEntityMetadata.func_149376_c() != null) {
            entity.getDataWatcher().updateWatchedObjectsFromList(s1CPacketEntityMetadata.func_149376_c());
        }
    }

    @Override
    public void handleSpawnPlayer(S0CPacketSpawnPlayer s0CPacketSpawnPlayer) {
        PacketThreadUtil.checkThreadAndEnqueue(s0CPacketSpawnPlayer, this, this.gameController);
        double d = (double)s0CPacketSpawnPlayer.getX() / 32.0;
        \u2603 = (double)s0CPacketSpawnPlayer.getY() / 32.0;
        \u2603 = (double)s0CPacketSpawnPlayer.getZ() / 32.0;
        float \u26032 = (float)(s0CPacketSpawnPlayer.getYaw() * 360) / 256.0f;
        float \u26033 = (float)(s0CPacketSpawnPlayer.getPitch() * 360) / 256.0f;
        EntityOtherPlayerMP \u26034 = new EntityOtherPlayerMP(this.gameController.theWorld, this.getPlayerInfo(s0CPacketSpawnPlayer.getPlayer()).getGameProfile());
        \u26034.serverPosX = s0CPacketSpawnPlayer.getX();
        \u26034.prevPosX = \u26034.lastTickPosX = (double)\u26034.serverPosX;
        \u26034.serverPosY = s0CPacketSpawnPlayer.getY();
        \u26034.prevPosY = \u26034.lastTickPosY = (double)\u26034.serverPosY;
        \u26034.serverPosZ = s0CPacketSpawnPlayer.getZ();
        \u26034.prevPosZ = \u26034.lastTickPosZ = (double)\u26034.serverPosZ;
        int \u26035 = s0CPacketSpawnPlayer.getCurrentItemID();
        \u26034.inventory.mainInventory[\u26034.inventory.currentItem] = \u26035 == 0 ? null : new ItemStack(Item.getItemById(\u26035), 1, 0);
        \u26034.setPositionAndRotation(d, \u2603, \u2603, \u26032, \u26033);
        this.clientWorldController.addEntityToWorld(s0CPacketSpawnPlayer.getEntityID(), \u26034);
        List<DataWatcher.WatchableObject> \u26036 = s0CPacketSpawnPlayer.func_148944_c();
        if (\u26036 != null) {
            \u26034.getDataWatcher().updateWatchedObjectsFromList(\u26036);
        }
    }

    @Override
    public void handleEntityTeleport(S18PacketEntityTeleport s18PacketEntityTeleport) {
        PacketThreadUtil.checkThreadAndEnqueue(s18PacketEntityTeleport, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s18PacketEntityTeleport.getEntityId());
        if (entity == null) {
            return;
        }
        entity.serverPosX = s18PacketEntityTeleport.getX();
        entity.serverPosY = s18PacketEntityTeleport.getY();
        entity.serverPosZ = s18PacketEntityTeleport.getZ();
        double \u26032 = (double)entity.serverPosX / 32.0;
        double \u26033 = (double)entity.serverPosY / 32.0;
        double \u26034 = (double)entity.serverPosZ / 32.0;
        float \u26035 = (float)(s18PacketEntityTeleport.getYaw() * 360) / 256.0f;
        float \u26036 = (float)(s18PacketEntityTeleport.getPitch() * 360) / 256.0f;
        if (Math.abs(entity.posX - \u26032) >= 0.03125 || Math.abs(entity.posY - \u26033) >= 0.015625 || Math.abs(entity.posZ - \u26034) >= 0.03125) {
            entity.setPositionAndRotation2(\u26032, \u26033, \u26034, \u26035, \u26036, 3, true);
        } else {
            entity.setPositionAndRotation2(entity.posX, entity.posY, entity.posZ, \u26035, \u26036, 3, true);
        }
        entity.onGround = s18PacketEntityTeleport.getOnGround();
    }

    @Override
    public void handleHeldItemChange(S09PacketHeldItemChange s09PacketHeldItemChange) {
        PacketThreadUtil.checkThreadAndEnqueue(s09PacketHeldItemChange, this, this.gameController);
        if (s09PacketHeldItemChange.getHeldItemHotbarIndex() >= 0 && s09PacketHeldItemChange.getHeldItemHotbarIndex() < InventoryPlayer.getHotbarSize()) {
            this.gameController.thePlayer.inventory.currentItem = s09PacketHeldItemChange.getHeldItemHotbarIndex();
        }
    }

    @Override
    public void handleEntityMovement(S14PacketEntity s14PacketEntity) {
        PacketThreadUtil.checkThreadAndEnqueue(s14PacketEntity, this, this.gameController);
        Entity entity = s14PacketEntity.getEntity(this.clientWorldController);
        if (entity == null) {
            return;
        }
        entity.serverPosX += s14PacketEntity.func_149062_c();
        entity.serverPosY += s14PacketEntity.func_149061_d();
        entity.serverPosZ += s14PacketEntity.func_149064_e();
        double \u26032 = (double)entity.serverPosX / 32.0;
        double \u26033 = (double)entity.serverPosY / 32.0;
        double \u26034 = (double)entity.serverPosZ / 32.0;
        float \u26035 = s14PacketEntity.func_149060_h() ? (float)(s14PacketEntity.func_149066_f() * 360) / 256.0f : entity.rotationYaw;
        float \u26036 = s14PacketEntity.func_149060_h() ? (float)(s14PacketEntity.func_149063_g() * 360) / 256.0f : entity.rotationPitch;
        entity.setPositionAndRotation2(\u26032, \u26033, \u26034, \u26035, \u26036, 3, false);
        entity.onGround = s14PacketEntity.getOnGround();
    }

    @Override
    public void handleEntityHeadLook(S19PacketEntityHeadLook s19PacketEntityHeadLook) {
        PacketThreadUtil.checkThreadAndEnqueue(s19PacketEntityHeadLook, this, this.gameController);
        Entity entity = s19PacketEntityHeadLook.getEntity(this.clientWorldController);
        if (entity == null) {
            return;
        }
        float \u26032 = (float)(s19PacketEntityHeadLook.getYaw() * 360) / 256.0f;
        entity.setRotationYawHead(\u26032);
    }

    @Override
    public void handleDestroyEntities(S13PacketDestroyEntities s13PacketDestroyEntities) {
        PacketThreadUtil.checkThreadAndEnqueue(s13PacketDestroyEntities, this, this.gameController);
        for (int i = 0; i < s13PacketDestroyEntities.getEntityIDs().length; ++i) {
            this.clientWorldController.removeEntityFromWorld(s13PacketDestroyEntities.getEntityIDs()[i]);
        }
    }

    @Override
    public void handlePlayerPosLook(S08PacketPlayerPosLook s08PacketPlayerPosLook) {
        PacketThreadUtil.checkThreadAndEnqueue(s08PacketPlayerPosLook, this, this.gameController);
        EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
        double \u26032 = s08PacketPlayerPosLook.getX();
        double \u26033 = s08PacketPlayerPosLook.getY();
        double \u26034 = s08PacketPlayerPosLook.getZ();
        float \u26035 = s08PacketPlayerPosLook.getYaw();
        float \u26036 = s08PacketPlayerPosLook.getPitch();
        if (s08PacketPlayerPosLook.func_179834_f().contains((Object)S08PacketPlayerPosLook.EnumFlags.X)) {
            \u26032 += entityPlayerSP.posX;
        } else {
            entityPlayerSP.motionX = 0.0;
        }
        if (s08PacketPlayerPosLook.func_179834_f().contains((Object)S08PacketPlayerPosLook.EnumFlags.Y)) {
            \u26033 += entityPlayerSP.posY;
        } else {
            entityPlayerSP.motionY = 0.0;
        }
        if (s08PacketPlayerPosLook.func_179834_f().contains((Object)S08PacketPlayerPosLook.EnumFlags.Z)) {
            \u26034 += entityPlayerSP.posZ;
        } else {
            entityPlayerSP.motionZ = 0.0;
        }
        if (s08PacketPlayerPosLook.func_179834_f().contains((Object)S08PacketPlayerPosLook.EnumFlags.X_ROT)) {
            \u26036 += entityPlayerSP.rotationPitch;
        }
        if (s08PacketPlayerPosLook.func_179834_f().contains((Object)S08PacketPlayerPosLook.EnumFlags.Y_ROT)) {
            \u26035 += entityPlayerSP.rotationYaw;
        }
        entityPlayerSP.setPositionAndRotation(\u26032, \u26033, \u26034, \u26035, \u26036);
        this.netManager.sendPacket(new C03PacketPlayer.C06PacketPlayerPosLook(entityPlayerSP.posX, entityPlayerSP.getEntityBoundingBox().minY, entityPlayerSP.posZ, entityPlayerSP.rotationYaw, entityPlayerSP.rotationPitch, false));
        if (!this.doneLoadingTerrain) {
            this.gameController.thePlayer.prevPosX = this.gameController.thePlayer.posX;
            this.gameController.thePlayer.prevPosY = this.gameController.thePlayer.posY;
            this.gameController.thePlayer.prevPosZ = this.gameController.thePlayer.posZ;
            this.doneLoadingTerrain = true;
            this.gameController.displayGuiScreen(null);
        }
    }

    @Override
    public void handleMultiBlockChange(S22PacketMultiBlockChange s22PacketMultiBlockChange) {
        PacketThreadUtil.checkThreadAndEnqueue(s22PacketMultiBlockChange, this, this.gameController);
        for (S22PacketMultiBlockChange.BlockUpdateData blockUpdateData : s22PacketMultiBlockChange.getChangedBlocks()) {
            this.clientWorldController.invalidateRegionAndSetBlock(blockUpdateData.getPos(), blockUpdateData.getBlockState());
        }
    }

    @Override
    public void handleChunkData(S21PacketChunkData s21PacketChunkData) {
        PacketThreadUtil.checkThreadAndEnqueue(s21PacketChunkData, this, this.gameController);
        if (s21PacketChunkData.func_149274_i()) {
            if (s21PacketChunkData.getExtractedSize() != 0) {
                this.clientWorldController.doPreChunk(s21PacketChunkData.getChunkX(), s21PacketChunkData.getChunkZ(), true);
            } else {
                this.clientWorldController.doPreChunk(s21PacketChunkData.getChunkX(), s21PacketChunkData.getChunkZ(), false);
                return;
            }
        }
        this.clientWorldController.invalidateBlockReceiveRegion(s21PacketChunkData.getChunkX() << 4, 0, s21PacketChunkData.getChunkZ() << 4, (s21PacketChunkData.getChunkX() << 4) + 15, 256, (s21PacketChunkData.getChunkZ() << 4) + 15);
        Chunk chunk = this.clientWorldController.getChunkFromChunkCoords(s21PacketChunkData.getChunkX(), s21PacketChunkData.getChunkZ());
        chunk.fillChunk(s21PacketChunkData.getExtractedDataBytes(), s21PacketChunkData.getExtractedSize(), s21PacketChunkData.func_149274_i());
        this.clientWorldController.markBlockRangeForRenderUpdate(s21PacketChunkData.getChunkX() << 4, 0, s21PacketChunkData.getChunkZ() << 4, (s21PacketChunkData.getChunkX() << 4) + 15, 256, (s21PacketChunkData.getChunkZ() << 4) + 15);
        if (!s21PacketChunkData.func_149274_i() || !(this.clientWorldController.provider instanceof WorldProviderSurface)) {
            chunk.resetRelightChecks();
        }
    }

    @Override
    public void handleBlockChange(S23PacketBlockChange s23PacketBlockChange) {
        PacketThreadUtil.checkThreadAndEnqueue(s23PacketBlockChange, this, this.gameController);
        this.clientWorldController.invalidateRegionAndSetBlock(s23PacketBlockChange.getBlockPosition(), s23PacketBlockChange.getBlockState());
    }

    @Override
    public void handleDisconnect(S40PacketDisconnect s40PacketDisconnect) {
        this.netManager.closeChannel(s40PacketDisconnect.getReason());
    }

    @Override
    public void onDisconnect(IChatComponent iChatComponent) {
        this.gameController.loadWorld(null);
        if (this.guiScreenServer != null) {
            if (this.guiScreenServer instanceof GuiScreenRealmsProxy) {
                this.gameController.displayGuiScreen(new DisconnectedRealmsScreen(((GuiScreenRealmsProxy)this.guiScreenServer).func_154321_a(), "disconnect.lost", iChatComponent).getProxy());
            } else {
                this.gameController.displayGuiScreen(new GuiDisconnected(this.guiScreenServer, "disconnect.lost", iChatComponent));
            }
        } else {
            this.gameController.displayGuiScreen(new GuiDisconnected(new GuiMultiplayer(new GuiMainMenu()), "disconnect.lost", iChatComponent));
        }
    }

    public void addToSendQueue(Packet packet) {
        this.netManager.sendPacket(packet);
    }

    @Override
    public void handleCollectItem(S0DPacketCollectItem s0DPacketCollectItem) {
        PacketThreadUtil.checkThreadAndEnqueue(s0DPacketCollectItem, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s0DPacketCollectItem.getCollectedItemEntityID());
        EntityLivingBase \u26032 = (EntityLivingBase)this.clientWorldController.getEntityByID(s0DPacketCollectItem.getEntityID());
        if (\u26032 == null) {
            \u26032 = this.gameController.thePlayer;
        }
        if (entity != null) {
            if (entity instanceof EntityXPOrb) {
                this.clientWorldController.playSoundAtEntity(entity, "random.orb", 0.2f, ((this.avRandomizer.nextFloat() - this.avRandomizer.nextFloat()) * 0.7f + 1.0f) * 2.0f);
            } else {
                this.clientWorldController.playSoundAtEntity(entity, "random.pop", 0.2f, ((this.avRandomizer.nextFloat() - this.avRandomizer.nextFloat()) * 0.7f + 1.0f) * 2.0f);
            }
            this.gameController.effectRenderer.addEffect(new EntityPickupFX((World)this.clientWorldController, entity, \u26032, 0.5f));
            this.clientWorldController.removeEntityFromWorld(s0DPacketCollectItem.getCollectedItemEntityID());
        }
    }

    @Override
    public void handleChat(S02PacketChat s02PacketChat) {
        PacketThreadUtil.checkThreadAndEnqueue(s02PacketChat, this, this.gameController);
        if (s02PacketChat.getType() == 2) {
            this.gameController.ingameGUI.setRecordPlaying(s02PacketChat.getChatComponent(), false);
        } else {
            this.gameController.ingameGUI.getChatGUI().printChatMessage(s02PacketChat.getChatComponent());
        }
    }

    @Override
    public void handleAnimation(S0BPacketAnimation s0BPacketAnimation2) {
        S0BPacketAnimation s0BPacketAnimation2;
        PacketThreadUtil.checkThreadAndEnqueue(s0BPacketAnimation2, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s0BPacketAnimation2.getEntityID());
        if (entity == null) {
            return;
        }
        if (s0BPacketAnimation2.getAnimationType() == 0) {
            EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
            entityLivingBase.swingItem();
        } else if (s0BPacketAnimation2.getAnimationType() == 1) {
            entity.performHurtAnimation();
        } else if (s0BPacketAnimation2.getAnimationType() == 2) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            entityPlayer.wakeUpPlayer(false, false, false);
        } else if (s0BPacketAnimation2.getAnimationType() == 4) {
            this.gameController.effectRenderer.emitParticleAtEntity(entity, EnumParticleTypes.CRIT);
        } else if (s0BPacketAnimation2.getAnimationType() == 5) {
            this.gameController.effectRenderer.emitParticleAtEntity(entity, EnumParticleTypes.CRIT_MAGIC);
        }
    }

    @Override
    public void handleUseBed(S0APacketUseBed s0APacketUseBed) {
        PacketThreadUtil.checkThreadAndEnqueue(s0APacketUseBed, this, this.gameController);
        s0APacketUseBed.getPlayer(this.clientWorldController).trySleep(s0APacketUseBed.getBedPosition());
    }

    @Override
    public void handleSpawnMob(S0FPacketSpawnMob s0FPacketSpawnMob2) {
        S0FPacketSpawnMob s0FPacketSpawnMob2;
        PacketThreadUtil.checkThreadAndEnqueue(s0FPacketSpawnMob2, this, this.gameController);
        double d = (double)s0FPacketSpawnMob2.getX() / 32.0;
        \u2603 = (double)s0FPacketSpawnMob2.getY() / 32.0;
        \u2603 = (double)s0FPacketSpawnMob2.getZ() / 32.0;
        float \u26032 = (float)(s0FPacketSpawnMob2.getYaw() * 360) / 256.0f;
        float \u26033 = (float)(s0FPacketSpawnMob2.getPitch() * 360) / 256.0f;
        EntityLivingBase \u26034 = (EntityLivingBase)EntityList.createEntityByID(s0FPacketSpawnMob2.getEntityType(), this.gameController.theWorld);
        \u26034.serverPosX = s0FPacketSpawnMob2.getX();
        \u26034.serverPosY = s0FPacketSpawnMob2.getY();
        \u26034.serverPosZ = s0FPacketSpawnMob2.getZ();
        \u26034.renderYawOffset = \u26034.rotationYawHead = (float)(s0FPacketSpawnMob2.getHeadPitch() * 360) / 256.0f;
        Entity[] \u26035 = \u26034.getParts();
        if (\u26035 != null) {
            int n = s0FPacketSpawnMob2.getEntityID() - \u26034.getEntityId();
            for (\u2603 = 0; \u2603 < \u26035.length; ++\u2603) {
                \u26035[\u2603].setEntityId(\u26035[\u2603].getEntityId() + n);
            }
        }
        \u26034.setEntityId(s0FPacketSpawnMob2.getEntityID());
        \u26034.setPositionAndRotation(d, \u2603, \u2603, \u26032, \u26033);
        \u26034.motionX = (float)s0FPacketSpawnMob2.getVelocityX() / 8000.0f;
        \u26034.motionY = (float)s0FPacketSpawnMob2.getVelocityY() / 8000.0f;
        \u26034.motionZ = (float)s0FPacketSpawnMob2.getVelocityZ() / 8000.0f;
        this.clientWorldController.addEntityToWorld(s0FPacketSpawnMob2.getEntityID(), \u26034);
        List<DataWatcher.WatchableObject> \u26036 = s0FPacketSpawnMob2.func_149027_c();
        if (\u26036 != null) {
            \u26034.getDataWatcher().updateWatchedObjectsFromList(\u26036);
        }
    }

    @Override
    public void handleTimeUpdate(S03PacketTimeUpdate s03PacketTimeUpdate) {
        PacketThreadUtil.checkThreadAndEnqueue(s03PacketTimeUpdate, this, this.gameController);
        this.gameController.theWorld.setTotalWorldTime(s03PacketTimeUpdate.getTotalWorldTime());
        this.gameController.theWorld.setWorldTime(s03PacketTimeUpdate.getWorldTime());
    }

    @Override
    public void handleSpawnPosition(S05PacketSpawnPosition s05PacketSpawnPosition) {
        PacketThreadUtil.checkThreadAndEnqueue(s05PacketSpawnPosition, this, this.gameController);
        this.gameController.thePlayer.setSpawnPoint(s05PacketSpawnPosition.getSpawnPos(), true);
        this.gameController.theWorld.getWorldInfo().setSpawn(s05PacketSpawnPosition.getSpawnPos());
    }

    @Override
    public void handleEntityAttach(S1BPacketEntityAttach s1BPacketEntityAttach) {
        PacketThreadUtil.checkThreadAndEnqueue(s1BPacketEntityAttach, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s1BPacketEntityAttach.getEntityId());
        \u2603 = this.clientWorldController.getEntityByID(s1BPacketEntityAttach.getVehicleEntityId());
        if (s1BPacketEntityAttach.getLeash() == 0) {
            boolean \u26032 = false;
            if (s1BPacketEntityAttach.getEntityId() == this.gameController.thePlayer.getEntityId()) {
                entity = this.gameController.thePlayer;
                if (\u2603 instanceof EntityBoat) {
                    ((EntityBoat)\u2603).setIsBoatEmpty(false);
                }
                \u26032 = entity.ridingEntity == null && \u2603 != null;
            } else if (\u2603 instanceof EntityBoat) {
                ((EntityBoat)\u2603).setIsBoatEmpty(true);
            }
            if (entity == null) {
                return;
            }
            entity.mountEntity(\u2603);
            if (\u26032) {
                GameSettings \u26033 = this.gameController.gameSettings;
                this.gameController.ingameGUI.setRecordPlaying(I18n.format("mount.onboard", GameSettings.getKeyDisplayString(\u26033.keyBindSneak.getKeyCode())), false);
            }
        } else if (s1BPacketEntityAttach.getLeash() == 1 && entity instanceof EntityLiving) {
            if (\u2603 != null) {
                ((EntityLiving)entity).setLeashedToEntity(\u2603, false);
            } else {
                ((EntityLiving)entity).clearLeashed(false, false);
            }
        }
    }

    @Override
    public void handleEntityStatus(S19PacketEntityStatus s19PacketEntityStatus) {
        PacketThreadUtil.checkThreadAndEnqueue(s19PacketEntityStatus, this, this.gameController);
        Entity entity = s19PacketEntityStatus.getEntity(this.clientWorldController);
        if (entity != null) {
            if (s19PacketEntityStatus.getOpCode() == 21) {
                this.gameController.getSoundHandler().playSound(new GuardianSound((EntityGuardian)entity));
            } else {
                entity.handleStatusUpdate(s19PacketEntityStatus.getOpCode());
            }
        }
    }

    @Override
    public void handleUpdateHealth(S06PacketUpdateHealth s06PacketUpdateHealth) {
        PacketThreadUtil.checkThreadAndEnqueue(s06PacketUpdateHealth, this, this.gameController);
        this.gameController.thePlayer.setPlayerSPHealth(s06PacketUpdateHealth.getHealth());
        this.gameController.thePlayer.getFoodStats().setFoodLevel(s06PacketUpdateHealth.getFoodLevel());
        this.gameController.thePlayer.getFoodStats().setFoodSaturationLevel(s06PacketUpdateHealth.getSaturationLevel());
    }

    @Override
    public void handleSetExperience(S1FPacketSetExperience s1FPacketSetExperience) {
        PacketThreadUtil.checkThreadAndEnqueue(s1FPacketSetExperience, this, this.gameController);
        this.gameController.thePlayer.setXPStats(s1FPacketSetExperience.func_149397_c(), s1FPacketSetExperience.getTotalExperience(), s1FPacketSetExperience.getLevel());
    }

    @Override
    public void handleRespawn(S07PacketRespawn s07PacketRespawn2) {
        S07PacketRespawn s07PacketRespawn2;
        PacketThreadUtil.checkThreadAndEnqueue(s07PacketRespawn2, this, this.gameController);
        if (s07PacketRespawn2.getDimensionID() != this.gameController.thePlayer.dimension) {
            this.doneLoadingTerrain = false;
            Scoreboard scoreboard = this.clientWorldController.getScoreboard();
            this.clientWorldController = new WorldClient(this, new WorldSettings(0L, s07PacketRespawn2.getGameType(), false, this.gameController.theWorld.getWorldInfo().isHardcoreModeEnabled(), s07PacketRespawn2.getWorldType()), s07PacketRespawn2.getDimensionID(), s07PacketRespawn2.getDifficulty(), this.gameController.mcProfiler);
            this.clientWorldController.setWorldScoreboard(scoreboard);
            this.gameController.loadWorld(this.clientWorldController);
            this.gameController.thePlayer.dimension = s07PacketRespawn2.getDimensionID();
            this.gameController.displayGuiScreen(new GuiDownloadTerrain(this));
        }
        this.gameController.setDimensionAndSpawnPlayer(s07PacketRespawn2.getDimensionID());
        this.gameController.playerController.setGameType(s07PacketRespawn2.getGameType());
    }

    @Override
    public void handleExplosion(S27PacketExplosion s27PacketExplosion) {
        PacketThreadUtil.checkThreadAndEnqueue(s27PacketExplosion, this, this.gameController);
        Explosion explosion = new Explosion(this.gameController.theWorld, null, s27PacketExplosion.getX(), s27PacketExplosion.getY(), s27PacketExplosion.getZ(), s27PacketExplosion.getStrength(), s27PacketExplosion.getAffectedBlockPositions());
        explosion.doExplosionB(true);
        this.gameController.thePlayer.motionX += (double)s27PacketExplosion.func_149149_c();
        this.gameController.thePlayer.motionY += (double)s27PacketExplosion.func_149144_d();
        this.gameController.thePlayer.motionZ += (double)s27PacketExplosion.func_149147_e();
    }

    @Override
    public void handleOpenWindow(S2DPacketOpenWindow s2DPacketOpenWindow2) {
        S2DPacketOpenWindow s2DPacketOpenWindow2;
        PacketThreadUtil.checkThreadAndEnqueue(s2DPacketOpenWindow2, this, this.gameController);
        EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
        if ("minecraft:container".equals(s2DPacketOpenWindow2.getGuiId())) {
            entityPlayerSP.displayGUIChest(new InventoryBasic(s2DPacketOpenWindow2.getWindowTitle(), s2DPacketOpenWindow2.getSlotCount()));
            entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow2.getWindowId();
        } else if ("minecraft:villager".equals(s2DPacketOpenWindow2.getGuiId())) {
            entityPlayerSP.displayVillagerTradeGui(new NpcMerchant(entityPlayerSP, s2DPacketOpenWindow2.getWindowTitle()));
            entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow2.getWindowId();
        } else if ("EntityHorse".equals(s2DPacketOpenWindow2.getGuiId())) {
            Entity entity = this.clientWorldController.getEntityByID(s2DPacketOpenWindow2.getEntityId());
            if (entity instanceof EntityHorse) {
                entityPlayerSP.displayGUIHorse((EntityHorse)entity, new AnimalChest(s2DPacketOpenWindow2.getWindowTitle(), s2DPacketOpenWindow2.getSlotCount()));
                entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow2.getWindowId();
            }
        } else if (!s2DPacketOpenWindow2.hasSlots()) {
            entityPlayerSP.displayGui(new LocalBlockIntercommunication(s2DPacketOpenWindow2.getGuiId(), s2DPacketOpenWindow2.getWindowTitle()));
            entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow2.getWindowId();
        } else {
            ContainerLocalMenu containerLocalMenu = new ContainerLocalMenu(s2DPacketOpenWindow2.getGuiId(), s2DPacketOpenWindow2.getWindowTitle(), s2DPacketOpenWindow2.getSlotCount());
            entityPlayerSP.displayGUIChest(containerLocalMenu);
            entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow2.getWindowId();
        }
    }

    @Override
    public void handleSetSlot(S2FPacketSetSlot s2FPacketSetSlot2) {
        PacketThreadUtil.checkThreadAndEnqueue(s2FPacketSetSlot2, this, this.gameController);
        EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
        if (s2FPacketSetSlot2.func_149175_c() == -1) {
            entityPlayerSP.inventory.setItemStack(s2FPacketSetSlot2.func_149174_e());
        } else {
            S2FPacketSetSlot s2FPacketSetSlot2;
            Object object;
            boolean bl = false;
            if (this.gameController.currentScreen instanceof GuiContainerCreative) {
                object = (GuiContainerCreative)this.gameController.currentScreen;
                boolean bl2 = bl = ((GuiContainerCreative)object).getSelectedTabIndex() != CreativeTabs.tabInventory.getTabIndex();
            }
            if (s2FPacketSetSlot2.func_149175_c() == 0 && s2FPacketSetSlot2.func_149173_d() >= 36 && s2FPacketSetSlot2.func_149173_d() < 45) {
                object = entityPlayerSP.inventoryContainer.getSlot(s2FPacketSetSlot2.func_149173_d()).getStack();
                if (s2FPacketSetSlot2.func_149174_e() != null && (object == null || ((ItemStack)object).stackSize < s2FPacketSetSlot2.func_149174_e().stackSize)) {
                    s2FPacketSetSlot2.func_149174_e().animationsToGo = 5;
                }
                entityPlayerSP.inventoryContainer.putStackInSlot(s2FPacketSetSlot2.func_149173_d(), s2FPacketSetSlot2.func_149174_e());
            } else if (!(s2FPacketSetSlot2.func_149175_c() != entityPlayerSP.openContainer.windowId || s2FPacketSetSlot2.func_149175_c() == 0 && bl)) {
                entityPlayerSP.openContainer.putStackInSlot(s2FPacketSetSlot2.func_149173_d(), s2FPacketSetSlot2.func_149174_e());
            }
        }
    }

    @Override
    public void handleConfirmTransaction(S32PacketConfirmTransaction s32PacketConfirmTransaction) {
        PacketThreadUtil.checkThreadAndEnqueue(s32PacketConfirmTransaction, this, this.gameController);
        Container container = null;
        EntityPlayerSP \u26032 = this.gameController.thePlayer;
        if (s32PacketConfirmTransaction.getWindowId() == 0) {
            container = \u26032.inventoryContainer;
        } else if (s32PacketConfirmTransaction.getWindowId() == \u26032.openContainer.windowId) {
            container = \u26032.openContainer;
        }
        if (container != null && !s32PacketConfirmTransaction.func_148888_e()) {
            this.addToSendQueue(new C0FPacketConfirmTransaction(s32PacketConfirmTransaction.getWindowId(), s32PacketConfirmTransaction.getActionNumber(), true));
        }
    }

    @Override
    public void handleWindowItems(S30PacketWindowItems s30PacketWindowItems) {
        PacketThreadUtil.checkThreadAndEnqueue(s30PacketWindowItems, this, this.gameController);
        EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
        if (s30PacketWindowItems.func_148911_c() == 0) {
            entityPlayerSP.inventoryContainer.putStacksInSlots(s30PacketWindowItems.getItemStacks());
        } else if (s30PacketWindowItems.func_148911_c() == entityPlayerSP.openContainer.windowId) {
            entityPlayerSP.openContainer.putStacksInSlots(s30PacketWindowItems.getItemStacks());
        }
    }

    @Override
    public void handleSignEditorOpen(S36PacketSignEditorOpen s36PacketSignEditorOpen) {
        PacketThreadUtil.checkThreadAndEnqueue(s36PacketSignEditorOpen, this, this.gameController);
        TileEntity tileEntity = this.clientWorldController.getTileEntity(s36PacketSignEditorOpen.getSignPosition());
        if (!(tileEntity instanceof TileEntitySign)) {
            tileEntity = new TileEntitySign();
            tileEntity.setWorldObj(this.clientWorldController);
            tileEntity.setPos(s36PacketSignEditorOpen.getSignPosition());
        }
        this.gameController.thePlayer.openEditSign((TileEntitySign)tileEntity);
    }

    @Override
    public void handleUpdateSign(S33PacketUpdateSign s33PacketUpdateSign) {
        PacketThreadUtil.checkThreadAndEnqueue(s33PacketUpdateSign, this, this.gameController);
        boolean \u26032 = false;
        if (this.gameController.theWorld.isBlockLoaded(s33PacketUpdateSign.getPos()) && (\u2603 = this.gameController.theWorld.getTileEntity(s33PacketUpdateSign.getPos())) instanceof TileEntitySign) {
            TileEntitySign tileEntitySign = (TileEntitySign)\u2603;
            if (tileEntitySign.getIsEditable()) {
                System.arraycopy(s33PacketUpdateSign.getLines(), 0, tileEntitySign.signText, 0, 4);
                tileEntitySign.markDirty();
            }
            \u26032 = true;
        }
        if (!\u26032 && this.gameController.thePlayer != null) {
            this.gameController.thePlayer.addChatMessage(new ChatComponentText("Unable to locate sign at " + s33PacketUpdateSign.getPos().getX() + ", " + s33PacketUpdateSign.getPos().getY() + ", " + s33PacketUpdateSign.getPos().getZ()));
        }
    }

    @Override
    public void handleUpdateTileEntity(S35PacketUpdateTileEntity s35PacketUpdateTileEntity) {
        PacketThreadUtil.checkThreadAndEnqueue(s35PacketUpdateTileEntity, this, this.gameController);
        if (this.gameController.theWorld.isBlockLoaded(s35PacketUpdateTileEntity.getPos())) {
            TileEntity tileEntity = this.gameController.theWorld.getTileEntity(s35PacketUpdateTileEntity.getPos());
            int \u26032 = s35PacketUpdateTileEntity.getTileEntityType();
            if (\u26032 == 1 && tileEntity instanceof TileEntityMobSpawner || \u26032 == 2 && tileEntity instanceof TileEntityCommandBlock || \u26032 == 3 && tileEntity instanceof TileEntityBeacon || \u26032 == 4 && tileEntity instanceof TileEntitySkull || \u26032 == 5 && tileEntity instanceof TileEntityFlowerPot || \u26032 == 6 && tileEntity instanceof TileEntityBanner) {
                tileEntity.readFromNBT(s35PacketUpdateTileEntity.getNbtCompound());
            }
        }
    }

    @Override
    public void handleWindowProperty(S31PacketWindowProperty s31PacketWindowProperty) {
        PacketThreadUtil.checkThreadAndEnqueue(s31PacketWindowProperty, this, this.gameController);
        EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
        if (entityPlayerSP.openContainer != null && entityPlayerSP.openContainer.windowId == s31PacketWindowProperty.getWindowId()) {
            entityPlayerSP.openContainer.updateProgressBar(s31PacketWindowProperty.getVarIndex(), s31PacketWindowProperty.getVarValue());
        }
    }

    @Override
    public void handleEntityEquipment(S04PacketEntityEquipment s04PacketEntityEquipment) {
        PacketThreadUtil.checkThreadAndEnqueue(s04PacketEntityEquipment, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s04PacketEntityEquipment.getEntityID());
        if (entity != null) {
            entity.setCurrentItemOrArmor(s04PacketEntityEquipment.getEquipmentSlot(), s04PacketEntityEquipment.getItemStack());
        }
    }

    @Override
    public void handleCloseWindow(S2EPacketCloseWindow s2EPacketCloseWindow) {
        PacketThreadUtil.checkThreadAndEnqueue(s2EPacketCloseWindow, this, this.gameController);
        this.gameController.thePlayer.closeScreenAndDropStack();
    }

    @Override
    public void handleBlockAction(S24PacketBlockAction s24PacketBlockAction) {
        PacketThreadUtil.checkThreadAndEnqueue(s24PacketBlockAction, this, this.gameController);
        this.gameController.theWorld.addBlockEvent(s24PacketBlockAction.getBlockPosition(), s24PacketBlockAction.getBlockType(), s24PacketBlockAction.getData1(), s24PacketBlockAction.getData2());
    }

    @Override
    public void handleBlockBreakAnim(S25PacketBlockBreakAnim s25PacketBlockBreakAnim) {
        PacketThreadUtil.checkThreadAndEnqueue(s25PacketBlockBreakAnim, this, this.gameController);
        this.gameController.theWorld.sendBlockBreakProgress(s25PacketBlockBreakAnim.getBreakerId(), s25PacketBlockBreakAnim.getPosition(), s25PacketBlockBreakAnim.getProgress());
    }

    @Override
    public void handleMapChunkBulk(S26PacketMapChunkBulk s26PacketMapChunkBulk) {
        PacketThreadUtil.checkThreadAndEnqueue(s26PacketMapChunkBulk, this, this.gameController);
        for (int i = 0; i < s26PacketMapChunkBulk.getChunkCount(); ++i) {
            \u2603 = s26PacketMapChunkBulk.getChunkX(i);
            \u2603 = s26PacketMapChunkBulk.getChunkZ(i);
            this.clientWorldController.doPreChunk(\u2603, \u2603, true);
            this.clientWorldController.invalidateBlockReceiveRegion(\u2603 << 4, 0, \u2603 << 4, (\u2603 << 4) + 15, 256, (\u2603 << 4) + 15);
            Chunk chunk = this.clientWorldController.getChunkFromChunkCoords(\u2603, \u2603);
            chunk.fillChunk(s26PacketMapChunkBulk.getChunkBytes(i), s26PacketMapChunkBulk.getChunkSize(i), true);
            this.clientWorldController.markBlockRangeForRenderUpdate(\u2603 << 4, 0, \u2603 << 4, (\u2603 << 4) + 15, 256, (\u2603 << 4) + 15);
            if (this.clientWorldController.provider instanceof WorldProviderSurface) continue;
            chunk.resetRelightChecks();
        }
    }

    @Override
    public void handleChangeGameState(S2BPacketChangeGameState s2BPacketChangeGameState) {
        PacketThreadUtil.checkThreadAndEnqueue(s2BPacketChangeGameState, this, this.gameController);
        EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
        int \u26032 = s2BPacketChangeGameState.getGameState();
        float \u26033 = s2BPacketChangeGameState.func_149137_d();
        int \u26034 = MathHelper.floor_float(\u26033 + 0.5f);
        if (\u26032 >= 0 && \u26032 < S2BPacketChangeGameState.MESSAGE_NAMES.length && S2BPacketChangeGameState.MESSAGE_NAMES[\u26032] != null) {
            ((EntityPlayer)entityPlayerSP).addChatComponentMessage(new ChatComponentTranslation(S2BPacketChangeGameState.MESSAGE_NAMES[\u26032], new Object[0]));
        }
        if (\u26032 == 1) {
            this.clientWorldController.getWorldInfo().setRaining(true);
            this.clientWorldController.setRainStrength(0.0f);
        } else if (\u26032 == 2) {
            this.clientWorldController.getWorldInfo().setRaining(false);
            this.clientWorldController.setRainStrength(1.0f);
        } else if (\u26032 == 3) {
            this.gameController.playerController.setGameType(WorldSettings.GameType.getByID(\u26034));
        } else if (\u26032 == 4) {
            this.gameController.displayGuiScreen(new GuiWinGame());
        } else if (\u26032 == 5) {
            GameSettings gameSettings = this.gameController.gameSettings;
            if (\u26033 == 0.0f) {
                this.gameController.displayGuiScreen(new GuiScreenDemo());
            } else if (\u26033 == 101.0f) {
                this.gameController.ingameGUI.getChatGUI().printChatMessage(new ChatComponentTranslation("demo.help.movement", GameSettings.getKeyDisplayString(gameSettings.keyBindForward.getKeyCode()), GameSettings.getKeyDisplayString(gameSettings.keyBindLeft.getKeyCode()), GameSettings.getKeyDisplayString(gameSettings.keyBindBack.getKeyCode()), GameSettings.getKeyDisplayString(gameSettings.keyBindRight.getKeyCode())));
            } else if (\u26033 == 102.0f) {
                this.gameController.ingameGUI.getChatGUI().printChatMessage(new ChatComponentTranslation("demo.help.jump", GameSettings.getKeyDisplayString(gameSettings.keyBindJump.getKeyCode())));
            } else if (\u26033 == 103.0f) {
                this.gameController.ingameGUI.getChatGUI().printChatMessage(new ChatComponentTranslation("demo.help.inventory", GameSettings.getKeyDisplayString(gameSettings.keyBindInventory.getKeyCode())));
            }
        } else if (\u26032 == 6) {
            this.clientWorldController.playSound(entityPlayerSP.posX, entityPlayerSP.posY + (double)entityPlayerSP.getEyeHeight(), entityPlayerSP.posZ, "random.successful_hit", 0.18f, 0.45f, false);
        } else if (\u26032 == 7) {
            this.clientWorldController.setRainStrength(\u26033);
        } else if (\u26032 == 8) {
            this.clientWorldController.setThunderStrength(\u26033);
        } else if (\u26032 == 10) {
            this.clientWorldController.spawnParticle(EnumParticleTypes.MOB_APPEARANCE, entityPlayerSP.posX, entityPlayerSP.posY, entityPlayerSP.posZ, 0.0, 0.0, 0.0, new int[0]);
            this.clientWorldController.playSound(entityPlayerSP.posX, entityPlayerSP.posY, entityPlayerSP.posZ, "mob.guardian.curse", 1.0f, 1.0f, false);
        }
    }

    @Override
    public void handleMaps(S34PacketMaps s34PacketMaps) {
        PacketThreadUtil.checkThreadAndEnqueue(s34PacketMaps, this, this.gameController);
        MapData mapData = ItemMap.loadMapData(s34PacketMaps.getMapId(), this.gameController.theWorld);
        s34PacketMaps.setMapdataTo(mapData);
        this.gameController.entityRenderer.getMapItemRenderer().updateMapTexture(mapData);
    }

    @Override
    public void handleEffect(S28PacketEffect s28PacketEffect) {
        PacketThreadUtil.checkThreadAndEnqueue(s28PacketEffect, this, this.gameController);
        if (s28PacketEffect.isSoundServerwide()) {
            this.gameController.theWorld.playBroadcastSound(s28PacketEffect.getSoundType(), s28PacketEffect.getSoundPos(), s28PacketEffect.getSoundData());
        } else {
            this.gameController.theWorld.playAuxSFX(s28PacketEffect.getSoundType(), s28PacketEffect.getSoundPos(), s28PacketEffect.getSoundData());
        }
    }

    @Override
    public void handleStatistics(S37PacketStatistics s37PacketStatistics) {
        PacketThreadUtil.checkThreadAndEnqueue(s37PacketStatistics, this, this.gameController);
        boolean bl = false;
        for (Map.Entry<StatBase, Integer> entry : s37PacketStatistics.func_148974_c().entrySet()) {
            StatBase statBase = entry.getKey();
            int \u26032 = entry.getValue();
            if (statBase.isAchievement() && \u26032 > 0) {
                if (this.field_147308_k && this.gameController.thePlayer.getStatFileWriter().readStat(statBase) == 0) {
                    Achievement achievement = (Achievement)statBase;
                    this.gameController.guiAchievement.displayAchievement(achievement);
                    this.gameController.getTwitchStream().func_152911_a(new MetadataAchievement(achievement), 0L);
                    if (statBase == AchievementList.openInventory) {
                        this.gameController.gameSettings.showInventoryAchievementHint = false;
                        this.gameController.gameSettings.saveOptions();
                    }
                }
                bl = true;
            }
            this.gameController.thePlayer.getStatFileWriter().unlockAchievement(this.gameController.thePlayer, statBase, \u26032);
        }
        if (!this.field_147308_k && !bl && this.gameController.gameSettings.showInventoryAchievementHint) {
            this.gameController.guiAchievement.displayUnformattedAchievement(AchievementList.openInventory);
        }
        this.field_147308_k = true;
        if (this.gameController.currentScreen instanceof IProgressMeter) {
            ((IProgressMeter)((Object)this.gameController.currentScreen)).doneLoading();
        }
    }

    @Override
    public void handleEntityEffect(S1DPacketEntityEffect s1DPacketEntityEffect) {
        PacketThreadUtil.checkThreadAndEnqueue(s1DPacketEntityEffect, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s1DPacketEntityEffect.getEntityId());
        if (!(entity instanceof EntityLivingBase)) {
            return;
        }
        PotionEffect \u26032 = new PotionEffect(s1DPacketEntityEffect.getEffectId(), s1DPacketEntityEffect.getDuration(), s1DPacketEntityEffect.getAmplifier(), false, s1DPacketEntityEffect.func_179707_f());
        \u26032.setPotionDurationMax(s1DPacketEntityEffect.func_149429_c());
        ((EntityLivingBase)entity).addPotionEffect(\u26032);
    }

    @Override
    public void handleCombatEvent(S42PacketCombatEvent s42PacketCombatEvent) {
        PacketThreadUtil.checkThreadAndEnqueue(s42PacketCombatEvent, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s42PacketCombatEvent.field_179775_c);
        EntityLivingBase entityLivingBase = \u2603 = entity instanceof EntityLivingBase ? (EntityLivingBase)entity : null;
        if (s42PacketCombatEvent.eventType == S42PacketCombatEvent.Event.END_COMBAT) {
            long l = 1000 * s42PacketCombatEvent.field_179772_d / 20;
            MetadataCombat \u26032 = new MetadataCombat(this.gameController.thePlayer, \u2603);
            this.gameController.getTwitchStream().func_176026_a(\u26032, 0L - l, 0L);
        } else if (s42PacketCombatEvent.eventType == S42PacketCombatEvent.Event.ENTITY_DIED && (\u2603 = this.clientWorldController.getEntityByID(s42PacketCombatEvent.field_179774_b)) instanceof EntityPlayer) {
            MetadataPlayerDeath \u26033 = new MetadataPlayerDeath((EntityPlayer)\u2603, \u2603);
            \u26033.func_152807_a(s42PacketCombatEvent.deathMessage);
            this.gameController.getTwitchStream().func_152911_a(\u26033, 0L);
        }
    }

    @Override
    public void handleServerDifficulty(S41PacketServerDifficulty s41PacketServerDifficulty) {
        PacketThreadUtil.checkThreadAndEnqueue(s41PacketServerDifficulty, this, this.gameController);
        this.gameController.theWorld.getWorldInfo().setDifficulty(s41PacketServerDifficulty.getDifficulty());
        this.gameController.theWorld.getWorldInfo().setDifficultyLocked(s41PacketServerDifficulty.isDifficultyLocked());
    }

    @Override
    public void handleCamera(S43PacketCamera s43PacketCamera) {
        PacketThreadUtil.checkThreadAndEnqueue(s43PacketCamera, this, this.gameController);
        Entity entity = s43PacketCamera.getEntity(this.clientWorldController);
        if (entity != null) {
            this.gameController.setRenderViewEntity(entity);
        }
    }

    @Override
    public void handleWorldBorder(S44PacketWorldBorder s44PacketWorldBorder) {
        PacketThreadUtil.checkThreadAndEnqueue(s44PacketWorldBorder, this, this.gameController);
        s44PacketWorldBorder.func_179788_a(this.clientWorldController.getWorldBorder());
    }

    @Override
    public void handleTitle(S45PacketTitle s45PacketTitle) {
        PacketThreadUtil.checkThreadAndEnqueue(s45PacketTitle, this, this.gameController);
        S45PacketTitle.Type type = s45PacketTitle.getType();
        String \u26032 = null;
        String \u26033 = null;
        String \u26034 = s45PacketTitle.getMessage() != null ? s45PacketTitle.getMessage().getFormattedText() : "";
        switch (type) {
            case TITLE: {
                \u26032 = \u26034;
                break;
            }
            case SUBTITLE: {
                \u26033 = \u26034;
                break;
            }
            case RESET: {
                this.gameController.ingameGUI.displayTitle("", "", -1, -1, -1);
                this.gameController.ingameGUI.setDefaultTitlesTimes();
                return;
            }
        }
        this.gameController.ingameGUI.displayTitle(\u26032, \u26033, s45PacketTitle.getFadeInTime(), s45PacketTitle.getDisplayTime(), s45PacketTitle.getFadeOutTime());
    }

    @Override
    public void handleSetCompressionLevel(S46PacketSetCompressionLevel s46PacketSetCompressionLevel) {
        if (!this.netManager.isLocalChannel()) {
            this.netManager.setCompressionTreshold(s46PacketSetCompressionLevel.getThreshold());
        }
    }

    @Override
    public void handlePlayerListHeaderFooter(S47PacketPlayerListHeaderFooter s47PacketPlayerListHeaderFooter) {
        this.gameController.ingameGUI.getTabList().setHeader(s47PacketPlayerListHeaderFooter.getHeader().getFormattedText().length() == 0 ? null : s47PacketPlayerListHeaderFooter.getHeader());
        this.gameController.ingameGUI.getTabList().setFooter(s47PacketPlayerListHeaderFooter.getFooter().getFormattedText().length() == 0 ? null : s47PacketPlayerListHeaderFooter.getFooter());
    }

    @Override
    public void handleRemoveEntityEffect(S1EPacketRemoveEntityEffect s1EPacketRemoveEntityEffect) {
        PacketThreadUtil.checkThreadAndEnqueue(s1EPacketRemoveEntityEffect, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s1EPacketRemoveEntityEffect.getEntityId());
        if (entity instanceof EntityLivingBase) {
            ((EntityLivingBase)entity).removePotionEffectClient(s1EPacketRemoveEntityEffect.getEffectId());
        }
    }

    @Override
    public void handlePlayerListItem(S38PacketPlayerListItem s38PacketPlayerListItem) {
        PacketThreadUtil.checkThreadAndEnqueue(s38PacketPlayerListItem, this, this.gameController);
        for (S38PacketPlayerListItem.AddPlayerData addPlayerData : s38PacketPlayerListItem.getEntries()) {
            if (s38PacketPlayerListItem.getAction() == S38PacketPlayerListItem.Action.REMOVE_PLAYER) {
                this.playerInfoMap.remove(addPlayerData.getProfile().getId());
                continue;
            }
            NetworkPlayerInfo networkPlayerInfo = this.playerInfoMap.get(addPlayerData.getProfile().getId());
            if (s38PacketPlayerListItem.getAction() == S38PacketPlayerListItem.Action.ADD_PLAYER) {
                networkPlayerInfo = new NetworkPlayerInfo(addPlayerData);
                this.playerInfoMap.put(networkPlayerInfo.getGameProfile().getId(), networkPlayerInfo);
            }
            if (networkPlayerInfo == null) continue;
            switch (s38PacketPlayerListItem.getAction()) {
                case ADD_PLAYER: {
                    networkPlayerInfo.setGameType(addPlayerData.getGameMode());
                    networkPlayerInfo.setResponseTime(addPlayerData.getPing());
                    break;
                }
                case UPDATE_GAME_MODE: {
                    networkPlayerInfo.setGameType(addPlayerData.getGameMode());
                    break;
                }
                case UPDATE_LATENCY: {
                    networkPlayerInfo.setResponseTime(addPlayerData.getPing());
                    break;
                }
                case UPDATE_DISPLAY_NAME: {
                    networkPlayerInfo.setDisplayName(addPlayerData.getDisplayName());
                }
            }
        }
    }

    @Override
    public void handleKeepAlive(S00PacketKeepAlive s00PacketKeepAlive) {
        this.addToSendQueue(new C00PacketKeepAlive(s00PacketKeepAlive.func_149134_c()));
    }

    @Override
    public void handlePlayerAbilities(S39PacketPlayerAbilities s39PacketPlayerAbilities) {
        PacketThreadUtil.checkThreadAndEnqueue(s39PacketPlayerAbilities, this, this.gameController);
        EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
        entityPlayerSP.capabilities.isFlying = s39PacketPlayerAbilities.isFlying();
        entityPlayerSP.capabilities.isCreativeMode = s39PacketPlayerAbilities.isCreativeMode();
        entityPlayerSP.capabilities.disableDamage = s39PacketPlayerAbilities.isInvulnerable();
        entityPlayerSP.capabilities.allowFlying = s39PacketPlayerAbilities.isAllowFlying();
        entityPlayerSP.capabilities.setFlySpeed(s39PacketPlayerAbilities.getFlySpeed());
        entityPlayerSP.capabilities.setPlayerWalkSpeed(s39PacketPlayerAbilities.getWalkSpeed());
    }

    @Override
    public void handleTabComplete(S3APacketTabComplete s3APacketTabComplete) {
        PacketThreadUtil.checkThreadAndEnqueue(s3APacketTabComplete, this, this.gameController);
        String[] stringArray = s3APacketTabComplete.func_149630_c();
        if (this.gameController.currentScreen instanceof GuiChat) {
            GuiChat guiChat = (GuiChat)this.gameController.currentScreen;
            guiChat.onAutocompleteResponse(stringArray);
        }
    }

    @Override
    public void handleSoundEffect(S29PacketSoundEffect s29PacketSoundEffect) {
        PacketThreadUtil.checkThreadAndEnqueue(s29PacketSoundEffect, this, this.gameController);
        this.gameController.theWorld.playSound(s29PacketSoundEffect.getX(), s29PacketSoundEffect.getY(), s29PacketSoundEffect.getZ(), s29PacketSoundEffect.getSoundName(), s29PacketSoundEffect.getVolume(), s29PacketSoundEffect.getPitch(), false);
    }

    @Override
    public void handleResourcePack(S48PacketResourcePackSend s48PacketResourcePackSend) {
        final String string = s48PacketResourcePackSend.getURL();
        \u2603 = s48PacketResourcePackSend.getHash();
        if (string.startsWith("level://")) {
            File file = new File(this.gameController.mcDataDir, "saves");
            String \u26032 = string.substring("level://".length());
            \u2603 = new File(file, \u26032);
            if (\u2603.isFile()) {
                this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.ACCEPTED));
                Futures.addCallback(this.gameController.getResourcePackRepository().setResourcePackInstance(\u2603), (FutureCallback)new FutureCallback<Object>(){

                    public void onSuccess(Object object) {
                        NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.SUCCESSFULLY_LOADED));
                    }

                    public void onFailure(Throwable throwable) {
                        NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
                    }
                });
            } else {
                this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
            }
            return;
        }
        if (this.gameController.getCurrentServerData() != null && this.gameController.getCurrentServerData().getResourceMode() == ServerData.ServerResourceMode.ENABLED) {
            this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.ACCEPTED));
            Futures.addCallback(this.gameController.getResourcePackRepository().downloadResourcePack(string, \u2603), (FutureCallback)new FutureCallback<Object>(){

                public void onSuccess(Object object) {
                    NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.SUCCESSFULLY_LOADED));
                }

                public void onFailure(Throwable throwable) {
                    NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
                }
            });
        } else if (this.gameController.getCurrentServerData() == null || this.gameController.getCurrentServerData().getResourceMode() == ServerData.ServerResourceMode.PROMPT) {
            this.gameController.addScheduledTask(new Runnable(){

                @Override
                public void run() {
                    NetHandlerPlayClient.this.gameController.displayGuiScreen(new GuiYesNo(new GuiYesNoCallback(){

                        @Override
                        public void confirmClicked(boolean bl, int n) {
                            NetHandlerPlayClient.this.gameController = Minecraft.getMinecraft();
                            if (bl) {
                                if (NetHandlerPlayClient.this.gameController.getCurrentServerData() != null) {
                                    NetHandlerPlayClient.this.gameController.getCurrentServerData().setResourceMode(ServerData.ServerResourceMode.ENABLED);
                                }
                                NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.ACCEPTED));
                                Futures.addCallback(NetHandlerPlayClient.this.gameController.getResourcePackRepository().downloadResourcePack(string, \u2603), (FutureCallback)new FutureCallback<Object>(){

                                    public void onSuccess(Object object) {
                                        NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.SUCCESSFULLY_LOADED));
                                    }

                                    public void onFailure(Throwable throwable) {
                                        NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
                                    }
                                });
                            } else {
                                if (NetHandlerPlayClient.this.gameController.getCurrentServerData() != null) {
                                    NetHandlerPlayClient.this.gameController.getCurrentServerData().setResourceMode(ServerData.ServerResourceMode.DISABLED);
                                }
                                NetHandlerPlayClient.this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.DECLINED));
                            }
                            ServerList.func_147414_b(NetHandlerPlayClient.this.gameController.getCurrentServerData());
                            NetHandlerPlayClient.this.gameController.displayGuiScreen(null);
                        }
                    }, I18n.format("multiplayer.texturePrompt.line1", new Object[0]), I18n.format("multiplayer.texturePrompt.line2", new Object[0]), 0));
                }
            });
        } else {
            this.netManager.sendPacket(new C19PacketResourcePackStatus(\u2603, C19PacketResourcePackStatus.Action.DECLINED));
        }
    }

    @Override
    public void handleEntityNBT(S49PacketUpdateEntityNBT s49PacketUpdateEntityNBT) {
        PacketThreadUtil.checkThreadAndEnqueue(s49PacketUpdateEntityNBT, this, this.gameController);
        Entity entity = s49PacketUpdateEntityNBT.getEntity(this.clientWorldController);
        if (entity != null) {
            entity.clientUpdateEntityNBT(s49PacketUpdateEntityNBT.getTagCompound());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public void handleCustomPayload(S3FPacketCustomPayload s3FPacketCustomPayload2) {
        S3FPacketCustomPayload s3FPacketCustomPayload2;
        PacketThreadUtil.checkThreadAndEnqueue(s3FPacketCustomPayload2, this, this.gameController);
        if ("MC|TrList".equals(s3FPacketCustomPayload2.getChannelName())) {
            PacketBuffer packetBuffer = s3FPacketCustomPayload2.getBufferData();
            try {
                int n = packetBuffer.readInt();
                GuiScreen \u26032 = this.gameController.currentScreen;
                if (\u26032 == null || !(\u26032 instanceof GuiMerchant) || n != this.gameController.thePlayer.openContainer.windowId) return;
                IMerchant \u26033 = ((GuiMerchant)\u26032).getMerchant();
                MerchantRecipeList \u26034 = MerchantRecipeList.readFromBuf(packetBuffer);
                \u26033.setRecipes(\u26034);
                return;
            }
            catch (IOException iOException) {
                logger.error("Couldn't load trade info", (Throwable)iOException);
                return;
            }
            finally {
                packetBuffer.release();
            }
        } else if ("MC|Brand".equals(s3FPacketCustomPayload2.getChannelName())) {
            this.gameController.thePlayer.setClientBrand(s3FPacketCustomPayload2.getBufferData().readStringFromBuffer(Short.MAX_VALUE));
            return;
        } else {
            if (!"MC|BOpen".equals(s3FPacketCustomPayload2.getChannelName()) || (\u2603 = this.gameController.thePlayer.getCurrentEquippedItem()) == null || \u2603.getItem() != Items.written_book) return;
            this.gameController.displayGuiScreen(new GuiScreenBook(this.gameController.thePlayer, \u2603, false));
        }
    }

    @Override
    public void handleScoreboardObjective(S3BPacketScoreboardObjective s3BPacketScoreboardObjective) {
        PacketThreadUtil.checkThreadAndEnqueue(s3BPacketScoreboardObjective, this, this.gameController);
        Scoreboard scoreboard = this.clientWorldController.getScoreboard();
        if (s3BPacketScoreboardObjective.func_149338_e() == 0) {
            ScoreObjective scoreObjective = scoreboard.addScoreObjective(s3BPacketScoreboardObjective.func_149339_c(), IScoreObjectiveCriteria.DUMMY);
            scoreObjective.setDisplayName(s3BPacketScoreboardObjective.func_149337_d());
            scoreObjective.setRenderType(s3BPacketScoreboardObjective.func_179817_d());
        } else {
            ScoreObjective \u26032 = scoreboard.getObjective(s3BPacketScoreboardObjective.func_149339_c());
            if (s3BPacketScoreboardObjective.func_149338_e() == 1) {
                scoreboard.removeObjective(\u26032);
            } else if (s3BPacketScoreboardObjective.func_149338_e() == 2) {
                \u26032.setDisplayName(s3BPacketScoreboardObjective.func_149337_d());
                \u26032.setRenderType(s3BPacketScoreboardObjective.func_179817_d());
            }
        }
    }

    @Override
    public void handleUpdateScore(S3CPacketUpdateScore s3CPacketUpdateScore2) {
        S3CPacketUpdateScore s3CPacketUpdateScore2;
        PacketThreadUtil.checkThreadAndEnqueue(s3CPacketUpdateScore2, this, this.gameController);
        Scoreboard scoreboard = this.clientWorldController.getScoreboard();
        ScoreObjective \u26032 = scoreboard.getObjective(s3CPacketUpdateScore2.getObjectiveName());
        if (s3CPacketUpdateScore2.getScoreAction() == S3CPacketUpdateScore.Action.CHANGE) {
            Score score = scoreboard.getValueFromObjective(s3CPacketUpdateScore2.getPlayerName(), \u26032);
            score.setScorePoints(s3CPacketUpdateScore2.getScoreValue());
        } else if (s3CPacketUpdateScore2.getScoreAction() == S3CPacketUpdateScore.Action.REMOVE) {
            if (StringUtils.isNullOrEmpty(s3CPacketUpdateScore2.getObjectiveName())) {
                scoreboard.removeObjectiveFromEntity(s3CPacketUpdateScore2.getPlayerName(), null);
            } else if (\u26032 != null) {
                scoreboard.removeObjectiveFromEntity(s3CPacketUpdateScore2.getPlayerName(), \u26032);
            }
        }
    }

    @Override
    public void handleDisplayScoreboard(S3DPacketDisplayScoreboard s3DPacketDisplayScoreboard) {
        PacketThreadUtil.checkThreadAndEnqueue(s3DPacketDisplayScoreboard, this, this.gameController);
        Scoreboard scoreboard = this.clientWorldController.getScoreboard();
        if (s3DPacketDisplayScoreboard.func_149370_d().length() == 0) {
            scoreboard.setObjectiveInDisplaySlot(s3DPacketDisplayScoreboard.func_149371_c(), null);
        } else {
            ScoreObjective scoreObjective = scoreboard.getObjective(s3DPacketDisplayScoreboard.func_149370_d());
            scoreboard.setObjectiveInDisplaySlot(s3DPacketDisplayScoreboard.func_149371_c(), scoreObjective);
        }
    }

    @Override
    public void handleTeams(S3EPacketTeams s3EPacketTeams2) {
        S3EPacketTeams s3EPacketTeams2;
        PacketThreadUtil.checkThreadAndEnqueue(s3EPacketTeams2, this, this.gameController);
        Scoreboard scoreboard = this.clientWorldController.getScoreboard();
        ScorePlayerTeam \u26032 = s3EPacketTeams2.getAction() == 0 ? scoreboard.createTeam(s3EPacketTeams2.getName()) : scoreboard.getTeam(s3EPacketTeams2.getName());
        if (s3EPacketTeams2.getAction() == 0 || s3EPacketTeams2.getAction() == 2) {
            \u26032.setTeamName(s3EPacketTeams2.getDisplayName());
            \u26032.setNamePrefix(s3EPacketTeams2.getPrefix());
            \u26032.setNameSuffix(s3EPacketTeams2.getSuffix());
            \u26032.setChatFormat(EnumChatFormatting.func_175744_a(s3EPacketTeams2.getColor()));
            \u26032.func_98298_a(s3EPacketTeams2.getFriendlyFlags());
            Object object = Team.EnumVisible.func_178824_a(s3EPacketTeams2.getNameTagVisibility());
            if (object != null) {
                \u26032.setNameTagVisibility((Team.EnumVisible)((Object)object));
            }
        }
        if (s3EPacketTeams2.getAction() == 0 || s3EPacketTeams2.getAction() == 3) {
            for (String string : s3EPacketTeams2.getPlayers()) {
                scoreboard.addPlayerToTeam(string, s3EPacketTeams2.getName());
            }
        }
        if (s3EPacketTeams2.getAction() == 4) {
            for (String string : s3EPacketTeams2.getPlayers()) {
                scoreboard.removePlayerFromTeam(string, \u26032);
            }
        }
        if (s3EPacketTeams2.getAction() == 1) {
            scoreboard.removeTeam(\u26032);
        }
    }

    @Override
    public void handleParticles(S2APacketParticles s2APacketParticles) {
        PacketThreadUtil.checkThreadAndEnqueue(s2APacketParticles, this, this.gameController);
        if (s2APacketParticles.getParticleCount() == 0) {
            double d = s2APacketParticles.getParticleSpeed() * s2APacketParticles.getXOffset();
            \u2603 = s2APacketParticles.getParticleSpeed() * s2APacketParticles.getYOffset();
            \u2603 = s2APacketParticles.getParticleSpeed() * s2APacketParticles.getZOffset();
            try {
                this.clientWorldController.spawnParticle(s2APacketParticles.getParticleType(), s2APacketParticles.isLongDistance(), s2APacketParticles.getXCoordinate(), s2APacketParticles.getYCoordinate(), s2APacketParticles.getZCoordinate(), d, \u2603, \u2603, s2APacketParticles.getParticleArgs());
            }
            catch (Throwable \u26032) {
                logger.warn("Could not spawn particle effect " + (Object)((Object)s2APacketParticles.getParticleType()));
            }
        } else {
            for (int i = 0; i < s2APacketParticles.getParticleCount(); ++i) {
                double d = this.avRandomizer.nextGaussian() * (double)s2APacketParticles.getXOffset();
                \u2603 = this.avRandomizer.nextGaussian() * (double)s2APacketParticles.getYOffset();
                \u2603 = this.avRandomizer.nextGaussian() * (double)s2APacketParticles.getZOffset();
                \u2603 = this.avRandomizer.nextGaussian() * (double)s2APacketParticles.getParticleSpeed();
                \u2603 = this.avRandomizer.nextGaussian() * (double)s2APacketParticles.getParticleSpeed();
                \u2603 = this.avRandomizer.nextGaussian() * (double)s2APacketParticles.getParticleSpeed();
                try {
                    this.clientWorldController.spawnParticle(s2APacketParticles.getParticleType(), s2APacketParticles.isLongDistance(), s2APacketParticles.getXCoordinate() + d, s2APacketParticles.getYCoordinate() + \u2603, s2APacketParticles.getZCoordinate() + \u2603, \u2603, \u2603, \u2603, s2APacketParticles.getParticleArgs());
                    continue;
                }
                catch (Throwable \u26033) {
                    logger.warn("Could not spawn particle effect " + (Object)((Object)s2APacketParticles.getParticleType()));
                    return;
                }
            }
        }
    }

    @Override
    public void handleEntityProperties(S20PacketEntityProperties s20PacketEntityProperties) {
        PacketThreadUtil.checkThreadAndEnqueue(s20PacketEntityProperties, this, this.gameController);
        Entity entity = this.clientWorldController.getEntityByID(s20PacketEntityProperties.getEntityId());
        if (entity == null) {
            return;
        }
        if (!(entity instanceof EntityLivingBase)) {
            throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + entity + ")");
        }
        BaseAttributeMap \u26032 = ((EntityLivingBase)entity).getAttributeMap();
        for (S20PacketEntityProperties.Snapshot snapshot : s20PacketEntityProperties.func_149441_d()) {
            IAttributeInstance iAttributeInstance = \u26032.getAttributeInstanceByName(snapshot.func_151409_a());
            if (iAttributeInstance == null) {
                iAttributeInstance = \u26032.registerAttribute(new RangedAttribute(null, snapshot.func_151409_a(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
            }
            iAttributeInstance.setBaseValue(snapshot.func_151410_b());
            iAttributeInstance.removeAllModifiers();
            for (AttributeModifier attributeModifier : snapshot.func_151408_c()) {
                iAttributeInstance.applyModifier(attributeModifier);
            }
        }
    }

    public NetworkManager getNetworkManager() {
        return this.netManager;
    }

    public Collection<NetworkPlayerInfo> getPlayerInfoMap() {
        return this.playerInfoMap.values();
    }

    public NetworkPlayerInfo getPlayerInfo(UUID uUID) {
        return this.playerInfoMap.get(uUID);
    }

    public NetworkPlayerInfo getPlayerInfo(String string) {
        for (NetworkPlayerInfo networkPlayerInfo : this.playerInfoMap.values()) {
            if (!networkPlayerInfo.getGameProfile().getName().equals(string)) continue;
            return networkPlayerInfo;
        }
        return null;
    }

    public GameProfile getGameProfile() {
        return this.profile;
    }
}

