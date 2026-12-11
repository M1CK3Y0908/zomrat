/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.primitives.Doubles
 *  com.google.common.primitives.Floats
 *  com.google.common.util.concurrent.Futures
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  io.netty.util.concurrent.Future
 *  io.netty.util.concurrent.GenericFutureListener
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.network;

import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import com.google.common.primitives.Floats;
import com.google.common.util.concurrent.Futures;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.block.material.Material;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemWritableBook;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C11PacketEnchantItem;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.client.C18PacketSpectate;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentStyle;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerPlayServer
implements INetHandlerPlayServer,
ITickable {
    private static final Logger logger = LogManager.getLogger();
    public final NetworkManager netManager;
    private final MinecraftServer serverController;
    public EntityPlayerMP playerEntity;
    private int networkTickCount;
    private int field_175090_f;
    private int floatingTickCount;
    private boolean field_147366_g;
    private int field_147378_h;
    private long lastPingTime;
    private long lastSentPingPacket;
    private int chatSpamThresholdCount;
    private int itemDropThreshold;
    private IntHashMap<Short> field_147372_n = new IntHashMap();
    private double lastPosX;
    private double lastPosY;
    private double lastPosZ;
    private boolean hasMoved = true;

    public NetHandlerPlayServer(MinecraftServer minecraftServer, NetworkManager networkManager, EntityPlayerMP entityPlayerMP) {
        this.serverController = minecraftServer;
        this.netManager = networkManager;
        networkManager.setNetHandler(this);
        this.playerEntity = entityPlayerMP;
        entityPlayerMP.playerNetServerHandler = this;
    }

    @Override
    public void update() {
        this.field_147366_g = false;
        ++this.networkTickCount;
        this.serverController.theProfiler.startSection("keepAlive");
        if ((long)this.networkTickCount - this.lastSentPingPacket > 40L) {
            this.lastSentPingPacket = this.networkTickCount;
            this.lastPingTime = this.currentTimeMillis();
            this.field_147378_h = (int)this.lastPingTime;
            this.sendPacket(new S00PacketKeepAlive(this.field_147378_h));
        }
        this.serverController.theProfiler.endSection();
        if (this.chatSpamThresholdCount > 0) {
            --this.chatSpamThresholdCount;
        }
        if (this.itemDropThreshold > 0) {
            --this.itemDropThreshold;
        }
        if (this.playerEntity.getLastActiveTime() > 0L && this.serverController.getMaxPlayerIdleMinutes() > 0 && MinecraftServer.getCurrentTimeMillis() - this.playerEntity.getLastActiveTime() > (long)(this.serverController.getMaxPlayerIdleMinutes() * 1000 * 60)) {
            this.kickPlayerFromServer("You have been idle for too long!");
        }
    }

    public NetworkManager getNetworkManager() {
        return this.netManager;
    }

    public void kickPlayerFromServer(String string) {
        final ChatComponentText chatComponentText = new ChatComponentText(string);
        this.netManager.sendPacket(new S40PacketDisconnect(chatComponentText), (GenericFutureListener<? extends Future<? super Void>>)new GenericFutureListener<Future<? super Void>>(){

            public void operationComplete(Future<? super Void> future) throws Exception {
                NetHandlerPlayServer.this.netManager.closeChannel(chatComponentText);
            }
        }, new GenericFutureListener[0]);
        this.netManager.disableAutoRead();
        Futures.getUnchecked(this.serverController.addScheduledTask(new Runnable(){

            @Override
            public void run() {
                NetHandlerPlayServer.this.netManager.checkDisconnected();
            }
        }));
    }

    @Override
    public void processInput(C0CPacketInput c0CPacketInput) {
        PacketThreadUtil.checkThreadAndEnqueue(c0CPacketInput, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.setEntityActionState(c0CPacketInput.getStrafeSpeed(), c0CPacketInput.getForwardSpeed(), c0CPacketInput.isJumping(), c0CPacketInput.isSneaking());
    }

    private boolean func_183006_b(C03PacketPlayer c03PacketPlayer) {
        return !Doubles.isFinite((double)c03PacketPlayer.getPositionX()) || !Doubles.isFinite((double)c03PacketPlayer.getPositionY()) || !Doubles.isFinite((double)c03PacketPlayer.getPositionZ()) || !Floats.isFinite((float)c03PacketPlayer.getPitch()) || !Floats.isFinite((float)c03PacketPlayer.getYaw());
    }

    @Override
    public void processPlayer(C03PacketPlayer c03PacketPlayer) {
        PacketThreadUtil.checkThreadAndEnqueue(c03PacketPlayer, this, this.playerEntity.getServerForPlayer());
        if (this.func_183006_b(c03PacketPlayer)) {
            this.kickPlayerFromServer("Invalid move packet received");
            return;
        }
        WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
        this.field_147366_g = true;
        if (this.playerEntity.playerConqueredTheEnd) {
            return;
        }
        double \u26032 = this.playerEntity.posX;
        double \u26033 = this.playerEntity.posY;
        double \u26034 = this.playerEntity.posZ;
        double \u26035 = 0.0;
        double \u26036 = c03PacketPlayer.getPositionX() - this.lastPosX;
        double \u26037 = c03PacketPlayer.getPositionY() - this.lastPosY;
        double \u26038 = c03PacketPlayer.getPositionZ() - this.lastPosZ;
        if (c03PacketPlayer.isMoving()) {
            \u26035 = \u26036 * \u26036 + \u26037 * \u26037 + \u26038 * \u26038;
            if (!this.hasMoved && \u26035 < 0.25) {
                this.hasMoved = true;
            }
        }
        if (this.hasMoved) {
            this.field_175090_f = this.networkTickCount;
            if (this.playerEntity.ridingEntity != null) {
                float f = this.playerEntity.rotationYaw;
                \u2603 = this.playerEntity.rotationPitch;
                this.playerEntity.ridingEntity.updateRiderPosition();
                double \u26039 = this.playerEntity.posX;
                double \u260310 = this.playerEntity.posY;
                double \u260311 = this.playerEntity.posZ;
                if (c03PacketPlayer.getRotating()) {
                    f = c03PacketPlayer.getYaw();
                    \u2603 = c03PacketPlayer.getPitch();
                }
                this.playerEntity.onGround = c03PacketPlayer.isOnGround();
                this.playerEntity.onUpdateEntity();
                this.playerEntity.setPositionAndRotation(\u26039, \u260310, \u260311, f, \u2603);
                if (this.playerEntity.ridingEntity != null) {
                    this.playerEntity.ridingEntity.updateRiderPosition();
                }
                this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
                if (this.playerEntity.ridingEntity != null) {
                    if (\u26035 > 4.0) {
                        Entity entity = this.playerEntity.ridingEntity;
                        this.playerEntity.playerNetServerHandler.sendPacket(new S18PacketEntityTeleport(entity));
                        this.setPlayerLocation(this.playerEntity.posX, this.playerEntity.posY, this.playerEntity.posZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
                    }
                    this.playerEntity.ridingEntity.isAirBorne = true;
                }
                if (this.hasMoved) {
                    this.lastPosX = this.playerEntity.posX;
                    this.lastPosY = this.playerEntity.posY;
                    this.lastPosZ = this.playerEntity.posZ;
                }
                worldServer.updateEntity(this.playerEntity);
                return;
            }
            if (this.playerEntity.isPlayerSleeping()) {
                this.playerEntity.onUpdateEntity();
                this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
                worldServer.updateEntity(this.playerEntity);
                return;
            }
            double d = this.playerEntity.posY;
            this.lastPosX = this.playerEntity.posX;
            this.lastPosY = this.playerEntity.posY;
            this.lastPosZ = this.playerEntity.posZ;
            \u2603 = this.playerEntity.posX;
            \u2603 = this.playerEntity.posY;
            \u2603 = this.playerEntity.posZ;
            float \u260312 = this.playerEntity.rotationYaw;
            float \u260313 = this.playerEntity.rotationPitch;
            if (c03PacketPlayer.isMoving() && c03PacketPlayer.getPositionY() == -999.0) {
                c03PacketPlayer.setMoving(false);
            }
            if (c03PacketPlayer.isMoving()) {
                \u2603 = c03PacketPlayer.getPositionX();
                \u2603 = c03PacketPlayer.getPositionY();
                \u2603 = c03PacketPlayer.getPositionZ();
                if (Math.abs(c03PacketPlayer.getPositionX()) > 3.0E7 || Math.abs(c03PacketPlayer.getPositionZ()) > 3.0E7) {
                    this.kickPlayerFromServer("Illegal position");
                    return;
                }
            }
            if (c03PacketPlayer.getRotating()) {
                \u260312 = c03PacketPlayer.getYaw();
                \u260313 = c03PacketPlayer.getPitch();
            }
            this.playerEntity.onUpdateEntity();
            this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, \u260312, \u260313);
            if (!this.hasMoved) {
                return;
            }
            \u2603 = \u2603 - this.playerEntity.posX;
            \u2603 = \u2603 - this.playerEntity.posY;
            \u2603 = \u2603 - this.playerEntity.posZ;
            \u2603 = \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
            \u2603 = this.playerEntity.motionX * this.playerEntity.motionX + this.playerEntity.motionY * this.playerEntity.motionY + this.playerEntity.motionZ * this.playerEntity.motionZ;
            if (!(!(\u2603 - \u2603 > 100.0) || this.serverController.isSinglePlayer() && this.serverController.getServerOwner().equals(this.playerEntity.getName()))) {
                logger.warn(this.playerEntity.getName() + " moved too quickly! " + \u2603 + "," + \u2603 + "," + \u2603 + " (" + \u2603 + ", " + \u2603 + ", " + \u2603 + ")");
                this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
                return;
            }
            float \u260314 = 0.0625f;
            boolean \u260315 = worldServer.getCollidingBoundingBoxes(this.playerEntity, this.playerEntity.getEntityBoundingBox().contract(\u260314, \u260314, \u260314)).isEmpty();
            if (this.playerEntity.onGround && !c03PacketPlayer.isOnGround() && \u2603 > 0.0) {
                this.playerEntity.jump();
            }
            this.playerEntity.moveEntity(\u2603, \u2603, \u2603);
            this.playerEntity.onGround = c03PacketPlayer.isOnGround();
            \u2603 = \u2603;
            \u2603 = \u2603 - this.playerEntity.posX;
            \u2603 = \u2603 - this.playerEntity.posY;
            if (\u2603 > -0.5 || \u2603 < 0.5) {
                \u2603 = 0.0;
            }
            \u2603 = \u2603 - this.playerEntity.posZ;
            \u2603 = \u2603 * \u2603 + \u2603 * \u2603 + \u2603 * \u2603;
            boolean \u260316 = false;
            if (\u2603 > 0.0625 && !this.playerEntity.isPlayerSleeping() && !this.playerEntity.theItemInWorldManager.isCreative()) {
                \u260316 = true;
                logger.warn(this.playerEntity.getName() + " moved wrongly!");
            }
            this.playerEntity.setPositionAndRotation(\u2603, \u2603, \u2603, \u260312, \u260313);
            this.playerEntity.addMovementStat(this.playerEntity.posX - \u26032, this.playerEntity.posY - \u26033, this.playerEntity.posZ - \u26034);
            if (!this.playerEntity.noClip) {
                boolean bl = worldServer.getCollidingBoundingBoxes(this.playerEntity, this.playerEntity.getEntityBoundingBox().contract(\u260314, \u260314, \u260314)).isEmpty();
                if (\u260315 && (\u260316 || !bl) && !this.playerEntity.isPlayerSleeping()) {
                    this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, \u260312, \u260313);
                    return;
                }
            }
            AxisAlignedBB axisAlignedBB = this.playerEntity.getEntityBoundingBox().expand(\u260314, \u260314, \u260314).addCoord(0.0, -0.55, 0.0);
            if (!(this.serverController.isFlightAllowed() || this.playerEntity.capabilities.allowFlying || worldServer.checkBlockCollision(axisAlignedBB))) {
                if (\u2603 >= -0.03125) {
                    ++this.floatingTickCount;
                    if (this.floatingTickCount > 80) {
                        logger.warn(this.playerEntity.getName() + " was kicked for floating too long!");
                        this.kickPlayerFromServer("Flying is not enabled on this server");
                        return;
                    }
                }
            } else {
                this.floatingTickCount = 0;
            }
            this.playerEntity.onGround = c03PacketPlayer.isOnGround();
            this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
            this.playerEntity.handleFalling(this.playerEntity.posY - d, c03PacketPlayer.isOnGround());
        } else if (this.networkTickCount - this.field_175090_f > 20) {
            this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
        }
    }

    public void setPlayerLocation(double d, double d2, double d3, float f, float f2) {
        this.setPlayerLocation(d, d2, d3, f, f2, Collections.<S08PacketPlayerPosLook.EnumFlags>emptySet());
    }

    public void setPlayerLocation(double d, double d2, double d3, float f, float f2, Set<S08PacketPlayerPosLook.EnumFlags> set) {
        this.hasMoved = false;
        this.lastPosX = d;
        this.lastPosY = d2;
        this.lastPosZ = d3;
        if (set.contains((Object)S08PacketPlayerPosLook.EnumFlags.X)) {
            this.lastPosX += this.playerEntity.posX;
        }
        if (set.contains((Object)S08PacketPlayerPosLook.EnumFlags.Y)) {
            this.lastPosY += this.playerEntity.posY;
        }
        if (set.contains((Object)S08PacketPlayerPosLook.EnumFlags.Z)) {
            this.lastPosZ += this.playerEntity.posZ;
        }
        float f3 = f;
        \u2603 = f2;
        if (set.contains((Object)S08PacketPlayerPosLook.EnumFlags.Y_ROT)) {
            f3 += this.playerEntity.rotationYaw;
        }
        if (set.contains((Object)S08PacketPlayerPosLook.EnumFlags.X_ROT)) {
            \u2603 += this.playerEntity.rotationPitch;
        }
        this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, f3, \u2603);
        this.playerEntity.playerNetServerHandler.sendPacket(new S08PacketPlayerPosLook(d, d2, d3, f, f2, set));
    }

    @Override
    public void processPlayerDigging(C07PacketPlayerDigging c07PacketPlayerDigging2) {
        C07PacketPlayerDigging c07PacketPlayerDigging2;
        PacketThreadUtil.checkThreadAndEnqueue(c07PacketPlayerDigging2, this, this.playerEntity.getServerForPlayer());
        WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
        BlockPos \u26032 = c07PacketPlayerDigging2.getPosition();
        this.playerEntity.markPlayerActive();
        switch (c07PacketPlayerDigging2.getStatus()) {
            case DROP_ITEM: {
                if (!this.playerEntity.isSpectator()) {
                    this.playerEntity.dropOneItem(false);
                }
                return;
            }
            case DROP_ALL_ITEMS: {
                if (!this.playerEntity.isSpectator()) {
                    this.playerEntity.dropOneItem(true);
                }
                return;
            }
            case RELEASE_USE_ITEM: {
                this.playerEntity.stopUsingItem();
                return;
            }
            case START_DESTROY_BLOCK: 
            case ABORT_DESTROY_BLOCK: 
            case STOP_DESTROY_BLOCK: {
                double d = this.playerEntity.posX - ((double)\u26032.getX() + 0.5);
                \u2603 = this.playerEntity.posY - ((double)\u26032.getY() + 0.5) + 1.5;
                \u2603 = this.playerEntity.posZ - ((double)\u26032.getZ() + 0.5);
                \u2603 = d * d + \u2603 * \u2603 + \u2603 * \u2603;
                if (\u2603 > 36.0) {
                    return;
                }
                if (\u26032.getY() < this.serverController.getBuildLimit()) break;
                return;
            }
            default: {
                throw new IllegalArgumentException("Invalid player action");
            }
        }
        if (c07PacketPlayerDigging2.getStatus() == C07PacketPlayerDigging.Action.START_DESTROY_BLOCK) {
            if (!this.serverController.isBlockProtected(worldServer, \u26032, this.playerEntity) && worldServer.getWorldBorder().contains(\u26032)) {
                this.playerEntity.theItemInWorldManager.onBlockClicked(\u26032, c07PacketPlayerDigging2.getFacing());
            } else {
                this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, \u26032));
            }
        } else {
            if (c07PacketPlayerDigging2.getStatus() == C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK) {
                this.playerEntity.theItemInWorldManager.blockRemoving(\u26032);
            } else if (c07PacketPlayerDigging2.getStatus() == C07PacketPlayerDigging.Action.ABORT_DESTROY_BLOCK) {
                this.playerEntity.theItemInWorldManager.cancelDestroyingBlock();
            }
            if (worldServer.getBlockState(\u26032).getBlock().getMaterial() != Material.air) {
                this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, \u26032));
            }
        }
    }

    @Override
    public void processPlayerBlockPlacement(C08PacketPlayerBlockPlacement c08PacketPlayerBlockPlacement) {
        Object object;
        PacketThreadUtil.checkThreadAndEnqueue(c08PacketPlayerBlockPlacement, this, this.playerEntity.getServerForPlayer());
        WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
        ItemStack \u26032 = this.playerEntity.inventory.getCurrentItem();
        boolean \u26033 = false;
        BlockPos \u26034 = c08PacketPlayerBlockPlacement.getPosition();
        EnumFacing \u26035 = EnumFacing.getFront(c08PacketPlayerBlockPlacement.getPlacedBlockDirection());
        this.playerEntity.markPlayerActive();
        if (c08PacketPlayerBlockPlacement.getPlacedBlockDirection() == 255) {
            if (\u26032 == null) {
                return;
            }
            this.playerEntity.theItemInWorldManager.tryUseItem(this.playerEntity, worldServer, \u26032);
        } else if (\u26034.getY() < this.serverController.getBuildLimit() - 1 || \u26035 != EnumFacing.UP && \u26034.getY() < this.serverController.getBuildLimit()) {
            if (this.hasMoved && this.playerEntity.getDistanceSq((double)\u26034.getX() + 0.5, (double)\u26034.getY() + 0.5, (double)\u26034.getZ() + 0.5) < 64.0 && !this.serverController.isBlockProtected(worldServer, \u26034, this.playerEntity) && worldServer.getWorldBorder().contains(\u26034)) {
                this.playerEntity.theItemInWorldManager.activateBlockOrUseItem(this.playerEntity, worldServer, \u26032, \u26034, \u26035, c08PacketPlayerBlockPlacement.getPlacedBlockOffsetX(), c08PacketPlayerBlockPlacement.getPlacedBlockOffsetY(), c08PacketPlayerBlockPlacement.getPlacedBlockOffsetZ());
            }
            \u26033 = true;
        } else {
            object = new ChatComponentTranslation("build.tooHigh", this.serverController.getBuildLimit());
            ((ChatComponentStyle)object).getChatStyle().setColor(EnumChatFormatting.RED);
            this.playerEntity.playerNetServerHandler.sendPacket(new S02PacketChat((IChatComponent)object));
            \u26033 = true;
        }
        if (\u26033) {
            this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, \u26034));
            this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, \u26034.offset(\u26035)));
        }
        if ((\u26032 = this.playerEntity.inventory.getCurrentItem()) != null && \u26032.stackSize == 0) {
            this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = null;
            \u26032 = null;
        }
        if (\u26032 == null || \u26032.getMaxItemUseDuration() == 0) {
            this.playerEntity.isChangingQuantityOnly = true;
            this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = ItemStack.copyItemStack(this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem]);
            object = this.playerEntity.openContainer.getSlotFromInventory(this.playerEntity.inventory, this.playerEntity.inventory.currentItem);
            this.playerEntity.openContainer.detectAndSendChanges();
            this.playerEntity.isChangingQuantityOnly = false;
            if (!ItemStack.areItemStacksEqual(this.playerEntity.inventory.getCurrentItem(), c08PacketPlayerBlockPlacement.getStack())) {
                this.sendPacket(new S2FPacketSetSlot(this.playerEntity.openContainer.windowId, ((Slot)object).slotNumber, this.playerEntity.inventory.getCurrentItem()));
            }
        }
    }

    @Override
    public void handleSpectate(C18PacketSpectate c18PacketSpectate) {
        PacketThreadUtil.checkThreadAndEnqueue(c18PacketSpectate, this, this.playerEntity.getServerForPlayer());
        if (this.playerEntity.isSpectator()) {
            Entity entity = null;
            for (WorldServer worldServer : this.serverController.worldServers) {
                if (worldServer != null && (entity = c18PacketSpectate.getEntity(worldServer)) != null) break;
            }
            if (entity != null) {
                this.playerEntity.setSpectatingEntity(this.playerEntity);
                this.playerEntity.mountEntity(null);
                if (entity.worldObj != this.playerEntity.worldObj) {
                    WorldServer worldServer = this.playerEntity.getServerForPlayer();
                    \u2603 = (WorldServer)entity.worldObj;
                    this.playerEntity.dimension = entity.dimension;
                    this.sendPacket(new S07PacketRespawn(this.playerEntity.dimension, worldServer.getDifficulty(), worldServer.getWorldInfo().getTerrainType(), this.playerEntity.theItemInWorldManager.getGameType()));
                    worldServer.removePlayerEntityDangerously(this.playerEntity);
                    this.playerEntity.isDead = false;
                    this.playerEntity.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
                    if (this.playerEntity.isEntityAlive()) {
                        worldServer.updateEntityWithOptionalForce(this.playerEntity, false);
                        \u2603.spawnEntityInWorld(this.playerEntity);
                        \u2603.updateEntityWithOptionalForce(this.playerEntity, false);
                    }
                    this.playerEntity.setWorld(\u2603);
                    this.serverController.getConfigurationManager().preparePlayer(this.playerEntity, worldServer);
                    this.playerEntity.setPositionAndUpdate(entity.posX, entity.posY, entity.posZ);
                    this.playerEntity.theItemInWorldManager.setWorld(\u2603);
                    this.serverController.getConfigurationManager().updateTimeAndWeatherForPlayer(this.playerEntity, \u2603);
                    this.serverController.getConfigurationManager().syncPlayerInventory(this.playerEntity);
                } else {
                    this.playerEntity.setPositionAndUpdate(entity.posX, entity.posY, entity.posZ);
                }
            }
        }
    }

    @Override
    public void handleResourcePackStatus(C19PacketResourcePackStatus c19PacketResourcePackStatus) {
    }

    @Override
    public void onDisconnect(IChatComponent iChatComponent) {
        logger.info(this.playerEntity.getName() + " lost connection: " + iChatComponent);
        this.serverController.refreshStatusNextTick();
        ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("multiplayer.player.left", this.playerEntity.getDisplayName());
        chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.YELLOW);
        this.serverController.getConfigurationManager().sendChatMsg(chatComponentTranslation);
        this.playerEntity.mountEntityAndWakeUp();
        this.serverController.getConfigurationManager().playerLoggedOut(this.playerEntity);
        if (this.serverController.isSinglePlayer() && this.playerEntity.getName().equals(this.serverController.getServerOwner())) {
            logger.info("Stopping singleplayer server as player logged out");
            this.serverController.initiateShutdown();
        }
    }

    public void sendPacket(final Packet packet) {
        Object \u26032;
        if (packet instanceof S02PacketChat) {
            S02PacketChat s02PacketChat = (S02PacketChat)packet;
            \u26032 = this.playerEntity.getChatVisibility();
            if (\u26032 == EntityPlayer.EnumChatVisibility.HIDDEN) {
                return;
            }
            if (\u26032 == EntityPlayer.EnumChatVisibility.SYSTEM && !s02PacketChat.isChat()) {
                return;
            }
        }
        try {
            this.netManager.sendPacket(packet);
        }
        catch (Throwable throwable) {
            \u26032 = CrashReport.makeCrashReport(throwable, "Sending packet");
            CrashReportCategory crashReportCategory = ((CrashReport)\u26032).makeCategory("Packet being sent");
            crashReportCategory.addCrashSectionCallable("Packet class", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return packet.getClass().getCanonicalName();
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException((CrashReport)\u26032);
        }
    }

    @Override
    public void processHeldItemChange(C09PacketHeldItemChange c09PacketHeldItemChange) {
        PacketThreadUtil.checkThreadAndEnqueue(c09PacketHeldItemChange, this, this.playerEntity.getServerForPlayer());
        if (c09PacketHeldItemChange.getSlotId() < 0 || c09PacketHeldItemChange.getSlotId() >= InventoryPlayer.getHotbarSize()) {
            logger.warn(this.playerEntity.getName() + " tried to set an invalid carried item");
            return;
        }
        this.playerEntity.inventory.currentItem = c09PacketHeldItemChange.getSlotId();
        this.playerEntity.markPlayerActive();
    }

    @Override
    public void processChatMessage(C01PacketChatMessage c01PacketChatMessage2) {
        C01PacketChatMessage c01PacketChatMessage2;
        PacketThreadUtil.checkThreadAndEnqueue(c01PacketChatMessage2, this, this.playerEntity.getServerForPlayer());
        if (this.playerEntity.getChatVisibility() == EntityPlayer.EnumChatVisibility.HIDDEN) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("chat.cannotSend", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            this.sendPacket(new S02PacketChat(chatComponentTranslation));
            return;
        }
        this.playerEntity.markPlayerActive();
        String \u26032 = c01PacketChatMessage2.getMessage();
        \u26032 = StringUtils.normalizeSpace((String)\u26032);
        for (int i = 0; i < \u26032.length(); ++i) {
            if (ChatAllowedCharacters.isAllowedCharacter(\u26032.charAt(i))) continue;
            this.kickPlayerFromServer("Illegal characters in chat");
            return;
        }
        if (\u26032.startsWith("/")) {
            this.handleSlashCommand(\u26032);
        } else {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("chat.type.text", this.playerEntity.getDisplayName(), \u26032);
            this.serverController.getConfigurationManager().sendChatMsgImpl(chatComponentTranslation, false);
        }
        this.chatSpamThresholdCount += 20;
        if (this.chatSpamThresholdCount > 200 && !this.serverController.getConfigurationManager().canSendCommands(this.playerEntity.getGameProfile())) {
            this.kickPlayerFromServer("disconnect.spam");
        }
    }

    private void handleSlashCommand(String string) {
        this.serverController.getCommandManager().executeCommand(this.playerEntity, string);
    }

    @Override
    public void handleAnimation(C0APacketAnimation c0APacketAnimation) {
        PacketThreadUtil.checkThreadAndEnqueue(c0APacketAnimation, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.markPlayerActive();
        this.playerEntity.swingItem();
    }

    @Override
    public void processEntityAction(C0BPacketEntityAction c0BPacketEntityAction) {
        PacketThreadUtil.checkThreadAndEnqueue(c0BPacketEntityAction, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.markPlayerActive();
        switch (c0BPacketEntityAction.getAction()) {
            case START_SNEAKING: {
                this.playerEntity.setSneaking(true);
                break;
            }
            case STOP_SNEAKING: {
                this.playerEntity.setSneaking(false);
                break;
            }
            case START_SPRINTING: {
                this.playerEntity.setSprinting(true);
                break;
            }
            case STOP_SPRINTING: {
                this.playerEntity.setSprinting(false);
                break;
            }
            case STOP_SLEEPING: {
                this.playerEntity.wakeUpPlayer(false, true, true);
                this.hasMoved = false;
                break;
            }
            case RIDING_JUMP: {
                if (!(this.playerEntity.ridingEntity instanceof EntityHorse)) break;
                ((EntityHorse)this.playerEntity.ridingEntity).setJumpPower(c0BPacketEntityAction.getAuxData());
                break;
            }
            case OPEN_INVENTORY: {
                if (!(this.playerEntity.ridingEntity instanceof EntityHorse)) break;
                ((EntityHorse)this.playerEntity.ridingEntity).openGUI(this.playerEntity);
                break;
            }
            default: {
                throw new IllegalArgumentException("Invalid client command!");
            }
        }
    }

    @Override
    public void processUseEntity(C02PacketUseEntity c02PacketUseEntity) {
        PacketThreadUtil.checkThreadAndEnqueue(c02PacketUseEntity, this, this.playerEntity.getServerForPlayer());
        WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
        Entity \u26032 = c02PacketUseEntity.getEntityFromWorld(worldServer);
        this.playerEntity.markPlayerActive();
        if (\u26032 != null) {
            boolean bl = this.playerEntity.canEntityBeSeen(\u26032);
            double \u26033 = 36.0;
            if (!bl) {
                \u26033 = 9.0;
            }
            if (this.playerEntity.getDistanceSqToEntity(\u26032) < \u26033) {
                if (c02PacketUseEntity.getAction() == C02PacketUseEntity.Action.INTERACT) {
                    this.playerEntity.interactWith(\u26032);
                } else if (c02PacketUseEntity.getAction() == C02PacketUseEntity.Action.INTERACT_AT) {
                    \u26032.interactAt(this.playerEntity, c02PacketUseEntity.getHitVec());
                } else if (c02PacketUseEntity.getAction() == C02PacketUseEntity.Action.ATTACK) {
                    if (\u26032 instanceof EntityItem || \u26032 instanceof EntityXPOrb || \u26032 instanceof EntityArrow || \u26032 == this.playerEntity) {
                        this.kickPlayerFromServer("Attempting to attack an invalid entity");
                        this.serverController.logWarning("Player " + this.playerEntity.getName() + " tried to attack an invalid entity");
                        return;
                    }
                    this.playerEntity.attackTargetEntityWithCurrentItem(\u26032);
                }
            }
        }
    }

    @Override
    public void processClientStatus(C16PacketClientStatus c16PacketClientStatus) {
        PacketThreadUtil.checkThreadAndEnqueue(c16PacketClientStatus, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.markPlayerActive();
        C16PacketClientStatus.EnumState enumState = c16PacketClientStatus.getStatus();
        switch (enumState) {
            case PERFORM_RESPAWN: {
                if (this.playerEntity.playerConqueredTheEnd) {
                    this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, true);
                    break;
                }
                if (this.playerEntity.getServerForPlayer().getWorldInfo().isHardcoreModeEnabled()) {
                    if (this.serverController.isSinglePlayer() && this.playerEntity.getName().equals(this.serverController.getServerOwner())) {
                        this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
                        this.serverController.deleteWorldAndStopServer();
                        break;
                    }
                    UserListBansEntry userListBansEntry = new UserListBansEntry(this.playerEntity.getGameProfile(), null, "(You just lost the game)", null, "Death in Hardcore");
                    this.serverController.getConfigurationManager().getBannedPlayers().addEntry(userListBansEntry);
                    this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
                    break;
                }
                if (this.playerEntity.getHealth() > 0.0f) {
                    return;
                }
                this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, false);
                break;
            }
            case REQUEST_STATS: {
                this.playerEntity.getStatFile().func_150876_a(this.playerEntity);
                break;
            }
            case OPEN_INVENTORY_ACHIEVEMENT: {
                this.playerEntity.triggerAchievement(AchievementList.openInventory);
            }
        }
    }

    @Override
    public void processCloseWindow(C0DPacketCloseWindow c0DPacketCloseWindow) {
        PacketThreadUtil.checkThreadAndEnqueue(c0DPacketCloseWindow, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.closeContainer();
    }

    @Override
    public void processClickWindow(C0EPacketClickWindow c0EPacketClickWindow2) {
        PacketThreadUtil.checkThreadAndEnqueue(c0EPacketClickWindow2, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.markPlayerActive();
        if (this.playerEntity.openContainer.windowId == c0EPacketClickWindow2.getWindowId() && this.playerEntity.openContainer.getCanCraft(this.playerEntity)) {
            if (this.playerEntity.isSpectator()) {
                ArrayList arrayList = Lists.newArrayList();
                for (int i = 0; i < this.playerEntity.openContainer.inventorySlots.size(); ++i) {
                    arrayList.add(this.playerEntity.openContainer.inventorySlots.get(i).getStack());
                }
                this.playerEntity.updateCraftingInventory(this.playerEntity.openContainer, arrayList);
            } else {
                C0EPacketClickWindow c0EPacketClickWindow2;
                ItemStack \u26032 = this.playerEntity.openContainer.slotClick(c0EPacketClickWindow2.getSlotId(), c0EPacketClickWindow2.getUsedButton(), c0EPacketClickWindow2.getMode(), this.playerEntity);
                if (ItemStack.areItemStacksEqual(c0EPacketClickWindow2.getClickedItem(), \u26032)) {
                    this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(c0EPacketClickWindow2.getWindowId(), c0EPacketClickWindow2.getActionNumber(), true));
                    this.playerEntity.isChangingQuantityOnly = true;
                    this.playerEntity.openContainer.detectAndSendChanges();
                    this.playerEntity.updateHeldItem();
                    this.playerEntity.isChangingQuantityOnly = false;
                } else {
                    this.field_147372_n.addKey(this.playerEntity.openContainer.windowId, c0EPacketClickWindow2.getActionNumber());
                    this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(c0EPacketClickWindow2.getWindowId(), c0EPacketClickWindow2.getActionNumber(), false));
                    this.playerEntity.openContainer.setCanCraft(this.playerEntity, false);
                    ArrayList arrayList = Lists.newArrayList();
                    for (int i = 0; i < this.playerEntity.openContainer.inventorySlots.size(); ++i) {
                        arrayList.add(this.playerEntity.openContainer.inventorySlots.get(i).getStack());
                    }
                    this.playerEntity.updateCraftingInventory(this.playerEntity.openContainer, arrayList);
                }
            }
        }
    }

    @Override
    public void processEnchantItem(C11PacketEnchantItem c11PacketEnchantItem) {
        PacketThreadUtil.checkThreadAndEnqueue(c11PacketEnchantItem, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.markPlayerActive();
        if (this.playerEntity.openContainer.windowId == c11PacketEnchantItem.getWindowId() && this.playerEntity.openContainer.getCanCraft(this.playerEntity) && !this.playerEntity.isSpectator()) {
            this.playerEntity.openContainer.enchantItem(this.playerEntity, c11PacketEnchantItem.getButton());
            this.playerEntity.openContainer.detectAndSendChanges();
        }
    }

    @Override
    public void processCreativeInventoryAction(C10PacketCreativeInventoryAction c10PacketCreativeInventoryAction2) {
        PacketThreadUtil.checkThreadAndEnqueue(c10PacketCreativeInventoryAction2, this, this.playerEntity.getServerForPlayer());
        if (this.playerEntity.theItemInWorldManager.isCreative()) {
            C10PacketCreativeInventoryAction c10PacketCreativeInventoryAction2;
            Object object;
            boolean bl = c10PacketCreativeInventoryAction2.getSlotId() < 0;
            ItemStack \u26032 = c10PacketCreativeInventoryAction2.getStack();
            if (\u26032 != null && \u26032.hasTagCompound() && \u26032.getTagCompound().hasKey("BlockEntityTag", 10) && (\u2603 = \u26032.getTagCompound().getCompoundTag("BlockEntityTag")).hasKey("x") && \u2603.hasKey("y") && \u2603.hasKey("z") && (\u2603 = this.playerEntity.worldObj.getTileEntity(\u2603 = new BlockPos(\u2603.getInteger("x"), \u2603.getInteger("y"), \u2603.getInteger("z")))) != null) {
                object = new NBTTagCompound();
                \u2603.writeToNBT((NBTTagCompound)object);
                ((NBTTagCompound)object).removeTag("x");
                ((NBTTagCompound)object).removeTag("y");
                ((NBTTagCompound)object).removeTag("z");
                \u26032.setTagInfo("BlockEntityTag", (NBTBase)object);
            }
            boolean \u26033 = c10PacketCreativeInventoryAction2.getSlotId() >= 1 && c10PacketCreativeInventoryAction2.getSlotId() < 36 + InventoryPlayer.getHotbarSize();
            boolean \u26034 = \u26032 == null || \u26032.getItem() != null;
            boolean bl2 = \u2603 = \u26032 == null || \u26032.getMetadata() >= 0 && \u26032.stackSize <= 64 && \u26032.stackSize > 0;
            if (\u26033 && \u26034 && \u2603) {
                if (\u26032 == null) {
                    this.playerEntity.inventoryContainer.putStackInSlot(c10PacketCreativeInventoryAction2.getSlotId(), null);
                } else {
                    this.playerEntity.inventoryContainer.putStackInSlot(c10PacketCreativeInventoryAction2.getSlotId(), \u26032);
                }
                this.playerEntity.inventoryContainer.setCanCraft(this.playerEntity, true);
            } else if (bl && \u26034 && \u2603 && this.itemDropThreshold < 200) {
                this.itemDropThreshold += 20;
                object = this.playerEntity.dropPlayerItemWithRandomChoice(\u26032, true);
                if (object != null) {
                    ((EntityItem)object).setAgeToCreativeDespawnTime();
                }
            }
        }
    }

    @Override
    public void processConfirmTransaction(C0FPacketConfirmTransaction c0FPacketConfirmTransaction) {
        PacketThreadUtil.checkThreadAndEnqueue(c0FPacketConfirmTransaction, this, this.playerEntity.getServerForPlayer());
        Short s = this.field_147372_n.lookup(this.playerEntity.openContainer.windowId);
        if (s != null && c0FPacketConfirmTransaction.getUid() == s.shortValue() && this.playerEntity.openContainer.windowId == c0FPacketConfirmTransaction.getWindowId() && !this.playerEntity.openContainer.getCanCraft(this.playerEntity) && !this.playerEntity.isSpectator()) {
            this.playerEntity.openContainer.setCanCraft(this.playerEntity, true);
        }
    }

    @Override
    public void processUpdateSign(C12PacketUpdateSign c12PacketUpdateSign) {
        PacketThreadUtil.checkThreadAndEnqueue(c12PacketUpdateSign, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.markPlayerActive();
        WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
        BlockPos \u26032 = c12PacketUpdateSign.getPosition();
        if (worldServer.isBlockLoaded(\u26032)) {
            TileEntity tileEntity = worldServer.getTileEntity(\u26032);
            if (!(tileEntity instanceof TileEntitySign)) {
                return;
            }
            TileEntitySign \u26033 = (TileEntitySign)tileEntity;
            if (!\u26033.getIsEditable() || \u26033.getPlayer() != this.playerEntity) {
                this.serverController.logWarning("Player " + this.playerEntity.getName() + " just tried to change non-editable sign");
                return;
            }
            IChatComponent[] \u26034 = c12PacketUpdateSign.getLines();
            for (int i = 0; i < \u26034.length; ++i) {
                \u26033.signText[i] = new ChatComponentText(EnumChatFormatting.getTextWithoutFormattingCodes(\u26034[i].getUnformattedText()));
            }
            \u26033.markDirty();
            worldServer.markBlockForUpdate(\u26032);
        }
    }

    @Override
    public void processKeepAlive(C00PacketKeepAlive c00PacketKeepAlive) {
        if (c00PacketKeepAlive.getKey() == this.field_147378_h) {
            int n = (int)(this.currentTimeMillis() - this.lastPingTime);
            this.playerEntity.ping = (this.playerEntity.ping * 3 + n) / 4;
        }
    }

    private long currentTimeMillis() {
        return System.nanoTime() / 1000000L;
    }

    @Override
    public void processPlayerAbilities(C13PacketPlayerAbilities c13PacketPlayerAbilities) {
        PacketThreadUtil.checkThreadAndEnqueue(c13PacketPlayerAbilities, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.capabilities.isFlying = c13PacketPlayerAbilities.isFlying() && this.playerEntity.capabilities.allowFlying;
    }

    @Override
    public void processTabComplete(C14PacketTabComplete c14PacketTabComplete) {
        PacketThreadUtil.checkThreadAndEnqueue(c14PacketTabComplete, this, this.playerEntity.getServerForPlayer());
        ArrayList arrayList = Lists.newArrayList();
        for (String string : this.serverController.getTabCompletions(this.playerEntity, c14PacketTabComplete.getMessage(), c14PacketTabComplete.getTargetBlock())) {
            arrayList.add(string);
        }
        this.playerEntity.playerNetServerHandler.sendPacket(new S3APacketTabComplete(arrayList.toArray(new String[arrayList.size()])));
    }

    @Override
    public void processClientSettings(C15PacketClientSettings c15PacketClientSettings) {
        PacketThreadUtil.checkThreadAndEnqueue(c15PacketClientSettings, this, this.playerEntity.getServerForPlayer());
        this.playerEntity.handleClientSettings(c15PacketClientSettings);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public void processVanilla250Packet(C17PacketCustomPayload c17PacketCustomPayload2) {
        C17PacketCustomPayload c17PacketCustomPayload2;
        PacketThreadUtil.checkThreadAndEnqueue(c17PacketCustomPayload2, this, this.playerEntity.getServerForPlayer());
        if ("MC|BEdit".equals(c17PacketCustomPayload2.getChannelName())) {
            PacketBuffer packetBuffer = new PacketBuffer(Unpooled.wrappedBuffer((ByteBuf)c17PacketCustomPayload2.getBufferData()));
            try {
                ItemStack itemStack = packetBuffer.readItemStackFromBuffer();
                if (itemStack == null) {
                    return;
                }
                if (!ItemWritableBook.isNBTValid(itemStack.getTagCompound())) {
                    throw new IOException("Invalid book tag!");
                }
                \u2603 = this.playerEntity.inventory.getCurrentItem();
                if (\u2603 == null) {
                    return;
                }
                if (itemStack.getItem() != Items.writable_book || itemStack.getItem() != \u2603.getItem()) return;
                \u2603.setTagInfo("pages", itemStack.getTagCompound().getTagList("pages", 8));
                return;
            }
            catch (Exception exception) {
                logger.error("Couldn't handle book info", (Throwable)exception);
                return;
            }
            finally {
                packetBuffer.release();
            }
        } else if ("MC|BSign".equals(c17PacketCustomPayload2.getChannelName())) {
            PacketBuffer packetBuffer = new PacketBuffer(Unpooled.wrappedBuffer((ByteBuf)c17PacketCustomPayload2.getBufferData()));
            try {
                ItemStack itemStack = packetBuffer.readItemStackFromBuffer();
                if (itemStack == null) {
                    return;
                }
                if (!ItemEditableBook.validBookTagContents(itemStack.getTagCompound())) {
                    throw new IOException("Invalid book tag!");
                }
                \u2603 = this.playerEntity.inventory.getCurrentItem();
                if (\u2603 == null) {
                    return;
                }
                if (itemStack.getItem() != Items.written_book || \u2603.getItem() != Items.writable_book) return;
                \u2603.setTagInfo("author", new NBTTagString(this.playerEntity.getName()));
                \u2603.setTagInfo("title", new NBTTagString(itemStack.getTagCompound().getString("title")));
                \u2603.setTagInfo("pages", itemStack.getTagCompound().getTagList("pages", 8));
                \u2603.setItem(Items.written_book);
                return;
            }
            catch (Exception exception) {
                logger.error("Couldn't sign book", (Throwable)exception);
                return;
            }
            finally {
                packetBuffer.release();
            }
        } else if ("MC|TrSel".equals(c17PacketCustomPayload2.getChannelName())) {
            try {
                int n = c17PacketCustomPayload2.getBufferData().readInt();
                Container \u26032 = this.playerEntity.openContainer;
                if (!(\u26032 instanceof ContainerMerchant)) return;
                ((ContainerMerchant)\u26032).setCurrentRecipeIndex(n);
                return;
            }
            catch (Exception exception) {
                logger.error("Couldn't select trade", (Throwable)exception);
            }
            return;
        } else if ("MC|AdvCdm".equals(c17PacketCustomPayload2.getChannelName())) {
            if (!this.serverController.isCommandBlockEnabled()) {
                this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notEnabled", new Object[0]));
                return;
            } else if (this.playerEntity.canCommandSenderUseCommand(2, "") && this.playerEntity.capabilities.isCreativeMode) {
                PacketBuffer packetBuffer = c17PacketCustomPayload2.getBufferData();
                try {
                    Object \u26034;
                    byte by = packetBuffer.readByte();
                    CommandBlockLogic \u26033 = null;
                    if (by == 0) {
                        \u26034 = this.playerEntity.worldObj.getTileEntity(new BlockPos(packetBuffer.readInt(), packetBuffer.readInt(), packetBuffer.readInt()));
                        if (\u26034 instanceof TileEntityCommandBlock) {
                            \u26033 = ((TileEntityCommandBlock)\u26034).getCommandBlockLogic();
                        }
                    } else if (by == 1 && (\u26034 = this.playerEntity.worldObj.getEntityByID(packetBuffer.readInt())) instanceof EntityMinecartCommandBlock) {
                        \u26033 = ((EntityMinecartCommandBlock)\u26034).getCommandBlockLogic();
                    }
                    \u26034 = packetBuffer.readStringFromBuffer(packetBuffer.readableBytes());
                    boolean \u26035 = packetBuffer.readBoolean();
                    if (\u26033 == null) return;
                    \u26033.setCommand((String)\u26034);
                    \u26033.setTrackOutput(\u26035);
                    if (!\u26035) {
                        \u26033.setLastOutput(null);
                    }
                    \u26033.updateCommand();
                    this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.setCommand.success", \u26034));
                    return;
                }
                catch (Exception exception) {
                    logger.error("Couldn't set command block", (Throwable)exception);
                    return;
                }
                finally {
                    packetBuffer.release();
                }
            } else {
                this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notAllowed", new Object[0]));
            }
            return;
        } else if ("MC|Beacon".equals(c17PacketCustomPayload2.getChannelName())) {
            if (!(this.playerEntity.openContainer instanceof ContainerBeacon)) return;
            try {
                PacketBuffer packetBuffer = c17PacketCustomPayload2.getBufferData();
                int \u26036 = packetBuffer.readInt();
                int \u26037 = packetBuffer.readInt();
                ContainerBeacon \u26038 = (ContainerBeacon)this.playerEntity.openContainer;
                Slot \u26039 = \u26038.getSlot(0);
                if (!\u26039.getHasStack()) return;
                \u26039.decrStackSize(1);
                IInventory \u260310 = \u26038.func_180611_e();
                \u260310.setField(1, \u26036);
                \u260310.setField(2, \u26037);
                \u260310.markDirty();
                return;
            }
            catch (Exception exception) {
                logger.error("Couldn't set beacon", (Throwable)exception);
            }
            return;
        } else {
            if (!"MC|ItemName".equals(c17PacketCustomPayload2.getChannelName()) || !(this.playerEntity.openContainer instanceof ContainerRepair)) return;
            ContainerRepair \u260311 = (ContainerRepair)this.playerEntity.openContainer;
            if (c17PacketCustomPayload2.getBufferData() == null || c17PacketCustomPayload2.getBufferData().readableBytes() < 1) {
                \u260311.updateItemName("");
                return;
            } else {
                String string = ChatAllowedCharacters.filterAllowedCharacters(c17PacketCustomPayload2.getBufferData().readStringFromBuffer(Short.MAX_VALUE));
                if (string.length() > 30) return;
                \u260311.updateItemName(string);
            }
        }
    }
}

