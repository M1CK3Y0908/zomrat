/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Objects
 *  com.google.common.collect.Lists
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.properties.Property
 */
package net.minecraft.network.play.server;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings;

public class S38PacketPlayerListItem
implements Packet<INetHandlerPlayClient> {
    private Action action;
    private final List<AddPlayerData> players = Lists.newArrayList();

    public S38PacketPlayerListItem() {
    }

    public S38PacketPlayerListItem(Action action, EntityPlayerMP ... entityPlayerMPArray) {
        this.action = action;
        for (EntityPlayerMP entityPlayerMP : entityPlayerMPArray) {
            this.players.add(new AddPlayerData(entityPlayerMP.getGameProfile(), entityPlayerMP.ping, entityPlayerMP.theItemInWorldManager.getGameType(), entityPlayerMP.getTabListDisplayName()));
        }
    }

    public S38PacketPlayerListItem(Action action, Iterable<EntityPlayerMP> iterable) {
        this.action = action;
        for (EntityPlayerMP entityPlayerMP : iterable) {
            this.players.add(new AddPlayerData(entityPlayerMP.getGameProfile(), entityPlayerMP.ping, entityPlayerMP.theItemInWorldManager.getGameType(), entityPlayerMP.getTabListDisplayName()));
        }
    }

    @Override
    public void readPacketData(PacketBuffer packetBuffer2) throws IOException {
        this.action = packetBuffer2.readEnumValue(Action.class);
        int n = packetBuffer2.readVarIntFromBuffer();
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            GameProfile \u26035 = null;
            int \u26032 = 0;
            WorldSettings.GameType \u26033 = null;
            IChatComponent \u26034 = null;
            switch (this.action) {
                case ADD_PLAYER: {
                    PacketBuffer packetBuffer2;
                    \u26035 = new GameProfile(packetBuffer2.readUuid(), packetBuffer2.readStringFromBuffer(16));
                    int n2 = packetBuffer2.readVarIntFromBuffer();
                    for (\u2603 = 0; \u2603 < n2; ++\u2603) {
                        String string = packetBuffer2.readStringFromBuffer(Short.MAX_VALUE);
                        \u2603 = packetBuffer2.readStringFromBuffer(Short.MAX_VALUE);
                        if (packetBuffer2.readBoolean()) {
                            \u26035.getProperties().put((Object)string, (Object)new Property(string, \u2603, packetBuffer2.readStringFromBuffer(Short.MAX_VALUE)));
                            continue;
                        }
                        \u26035.getProperties().put((Object)string, (Object)new Property(string, \u2603));
                    }
                    \u26033 = WorldSettings.GameType.getByID(packetBuffer2.readVarIntFromBuffer());
                    \u26032 = packetBuffer2.readVarIntFromBuffer();
                    if (!packetBuffer2.readBoolean()) break;
                    \u26034 = packetBuffer2.readChatComponent();
                    break;
                }
                case UPDATE_GAME_MODE: {
                    PacketBuffer packetBuffer2;
                    \u26035 = new GameProfile(packetBuffer2.readUuid(), null);
                    \u26033 = WorldSettings.GameType.getByID(packetBuffer2.readVarIntFromBuffer());
                    break;
                }
                case UPDATE_LATENCY: {
                    \u26035 = new GameProfile(packetBuffer2.readUuid(), null);
                    \u26032 = packetBuffer2.readVarIntFromBuffer();
                    break;
                }
                case UPDATE_DISPLAY_NAME: {
                    \u26035 = new GameProfile(packetBuffer2.readUuid(), null);
                    if (!packetBuffer2.readBoolean()) break;
                    \u26034 = packetBuffer2.readChatComponent();
                    break;
                }
                case REMOVE_PLAYER: {
                    \u26035 = new GameProfile(packetBuffer2.readUuid(), null);
                }
            }
            this.players.add(new AddPlayerData(\u26035, \u26032, \u26033, \u26034));
        }
    }

    @Override
    public void writePacketData(PacketBuffer packetBuffer2) throws IOException {
        packetBuffer2.writeEnumValue(this.action);
        packetBuffer2.writeVarIntToBuffer(this.players.size());
        for (AddPlayerData addPlayerData : this.players) {
            switch (this.action) {
                case ADD_PLAYER: {
                    PacketBuffer packetBuffer2;
                    packetBuffer2.writeUuid(addPlayerData.getProfile().getId());
                    packetBuffer2.writeString(addPlayerData.getProfile().getName());
                    packetBuffer2.writeVarIntToBuffer(addPlayerData.getProfile().getProperties().size());
                    for (Property property : addPlayerData.getProfile().getProperties().values()) {
                        packetBuffer2.writeString(property.getName());
                        packetBuffer2.writeString(property.getValue());
                        if (property.hasSignature()) {
                            packetBuffer2.writeBoolean(true);
                            packetBuffer2.writeString(property.getSignature());
                            continue;
                        }
                        packetBuffer2.writeBoolean(false);
                    }
                    packetBuffer2.writeVarIntToBuffer(addPlayerData.getGameMode().getID());
                    packetBuffer2.writeVarIntToBuffer(addPlayerData.getPing());
                    if (addPlayerData.getDisplayName() == null) {
                        packetBuffer2.writeBoolean(false);
                        break;
                    }
                    packetBuffer2.writeBoolean(true);
                    packetBuffer2.writeChatComponent(addPlayerData.getDisplayName());
                    break;
                }
                case UPDATE_GAME_MODE: {
                    PacketBuffer packetBuffer2;
                    packetBuffer2.writeUuid(addPlayerData.getProfile().getId());
                    packetBuffer2.writeVarIntToBuffer(addPlayerData.getGameMode().getID());
                    break;
                }
                case UPDATE_LATENCY: {
                    PacketBuffer packetBuffer2;
                    packetBuffer2.writeUuid(addPlayerData.getProfile().getId());
                    packetBuffer2.writeVarIntToBuffer(addPlayerData.getPing());
                    break;
                }
                case UPDATE_DISPLAY_NAME: {
                    PacketBuffer packetBuffer2;
                    packetBuffer2.writeUuid(addPlayerData.getProfile().getId());
                    if (addPlayerData.getDisplayName() == null) {
                        packetBuffer2.writeBoolean(false);
                        break;
                    }
                    packetBuffer2.writeBoolean(true);
                    packetBuffer2.writeChatComponent(addPlayerData.getDisplayName());
                    break;
                }
                case REMOVE_PLAYER: {
                    PacketBuffer packetBuffer2;
                    packetBuffer2.writeUuid(addPlayerData.getProfile().getId());
                }
            }
        }
    }

    @Override
    public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
        iNetHandlerPlayClient.handlePlayerListItem(this);
    }

    public List<AddPlayerData> getEntries() {
        return this.players;
    }

    public Action getAction() {
        return this.action;
    }

    public String toString() {
        return Objects.toStringHelper((Object)this).add("action", (Object)this.action).add("entries", this.players).toString();
    }

    public class AddPlayerData {
        private final int ping;
        private final WorldSettings.GameType gamemode;
        private final GameProfile profile;
        private final IChatComponent displayName;

        public AddPlayerData(GameProfile gameProfile, int n, WorldSettings.GameType gameType, IChatComponent iChatComponent) {
            this.profile = gameProfile;
            this.ping = n;
            this.gamemode = gameType;
            this.displayName = iChatComponent;
        }

        public GameProfile getProfile() {
            return this.profile;
        }

        public int getPing() {
            return this.ping;
        }

        public WorldSettings.GameType getGameMode() {
            return this.gamemode;
        }

        public IChatComponent getDisplayName() {
            return this.displayName;
        }

        public String toString() {
            return Objects.toStringHelper((Object)this).add("latency", this.ping).add("gameMode", (Object)this.gamemode).add("profile", (Object)this.profile).add("displayName", this.displayName == null ? null : IChatComponent.Serializer.componentToJson(this.displayName)).toString();
        }
    }

    public static enum Action {
        ADD_PLAYER,
        UPDATE_GAME_MODE,
        UPDATE_LATENCY,
        UPDATE_DISPLAY_NAME,
        REMOVE_PLAYER;

    }
}

