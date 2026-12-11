/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Strings
 *  com.google.common.collect.Maps
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.authlib.properties.Property
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.apache.logging.log4j.Marker
 *  org.apache.logging.log4j.MarkerManager
 *  org.lwjgl.opengl.GL11
 *  tv.twitch.AuthToken
 *  tv.twitch.ErrorCode
 *  tv.twitch.broadcast.EncodingCpuUsage
 *  tv.twitch.broadcast.FrameBuffer
 *  tv.twitch.broadcast.GameInfo
 *  tv.twitch.broadcast.IngestList
 *  tv.twitch.broadcast.IngestServer
 *  tv.twitch.broadcast.StreamInfo
 *  tv.twitch.broadcast.VideoParams
 *  tv.twitch.chat.ChatRawMessage
 *  tv.twitch.chat.ChatTokenizedMessage
 *  tv.twitch.chat.ChatUserInfo
 *  tv.twitch.chat.ChatUserMode
 *  tv.twitch.chat.ChatUserSubscription
 */
package net.minecraft.client.stream;

import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.stream.GuiTwitchUserMode;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.stream.BroadcastController;
import net.minecraft.client.stream.ChatController;
import net.minecraft.client.stream.IStream;
import net.minecraft.client.stream.IngestServerTester;
import net.minecraft.client.stream.Metadata;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.lwjgl.opengl.GL11;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.VideoParams;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

public class TwitchStream
implements BroadcastController.BroadcastListener,
ChatController.ChatListener,
IngestServerTester.IngestTestListener,
IStream {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker STREAM_MARKER = MarkerManager.getMarker((String)"STREAM");
    private final BroadcastController broadcastController;
    private final ChatController chatController;
    private String field_176029_e;
    private final Minecraft mc;
    private final IChatComponent twitchComponent = new ChatComponentText("Twitch");
    private final Map<String, ChatUserInfo> field_152955_g = Maps.newHashMap();
    private Framebuffer framebuffer;
    private boolean field_152957_i;
    private int targetFPS = 30;
    private long field_152959_k = 0L;
    private boolean field_152960_l = false;
    private boolean loggedIn;
    private boolean field_152962_n;
    private boolean field_152963_o;
    private IStream.AuthFailureReason authFailureReason = IStream.AuthFailureReason.ERROR;
    private static boolean field_152965_q;

    public TwitchStream(Minecraft minecraft, final Property property) {
        this.mc = minecraft;
        this.broadcastController = new BroadcastController();
        this.chatController = new ChatController();
        this.broadcastController.setBroadcastListener(this);
        this.chatController.func_152990_a(this);
        this.broadcastController.func_152842_a("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.chatController.func_152984_a("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.twitchComponent.getChatStyle().setColor(EnumChatFormatting.DARK_PURPLE);
        if (property != null && !Strings.isNullOrEmpty((String)property.getValue()) && OpenGlHelper.framebufferSupported) {
            Thread thread = new Thread("Twitch authenticator"){

                @Override
                public void run() {
                    try {
                        URL uRL = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(property.getValue(), "UTF-8"));
                        String \u26032 = HttpUtil.get(uRL);
                        JsonObject \u26033 = JsonUtils.getJsonObject(new JsonParser().parse(\u26032), "Response");
                        JsonObject \u26034 = JsonUtils.getJsonObject(\u26033, "token");
                        if (JsonUtils.getBoolean(\u26034, "valid")) {
                            String string = JsonUtils.getString(\u26034, "user_name");
                            LOGGER.debug(STREAM_MARKER, "Authenticated with twitch; username is {}", new Object[]{string});
                            AuthToken \u26035 = new AuthToken();
                            \u26035.data = property.getValue();
                            TwitchStream.this.broadcastController.func_152818_a(string, \u26035);
                            TwitchStream.this.chatController.func_152998_c(string);
                            TwitchStream.this.chatController.func_152994_a(\u26035);
                            Runtime.getRuntime().addShutdownHook(new Thread("Twitch shutdown hook"){

                                @Override
                                public void run() {
                                    TwitchStream.this.shutdownStream();
                                }
                            });
                            TwitchStream.this.broadcastController.func_152817_A();
                            TwitchStream.this.chatController.func_175984_n();
                        } else {
                            TwitchStream.this.authFailureReason = IStream.AuthFailureReason.INVALID_TOKEN;
                            LOGGER.error(STREAM_MARKER, "Given twitch access token is invalid");
                        }
                    }
                    catch (IOException iOException) {
                        TwitchStream.this.authFailureReason = IStream.AuthFailureReason.ERROR;
                        LOGGER.error(STREAM_MARKER, "Could not authenticate with twitch", (Throwable)iOException);
                    }
                }
            };
            thread.setDaemon(true);
            thread.start();
        }
    }

    @Override
    public void shutdownStream() {
        LOGGER.debug(STREAM_MARKER, "Shutdown streaming");
        this.broadcastController.statCallback();
        this.chatController.func_175988_p();
    }

    @Override
    public void func_152935_j() {
        int n = this.mc.gameSettings.streamChatEnabled;
        boolean \u26032 = this.field_176029_e != null && this.chatController.func_175990_d(this.field_176029_e);
        boolean bl = \u2603 = this.chatController.func_153000_j() == ChatController.ChatState.Initialized && (this.field_176029_e == null || this.chatController.func_175989_e(this.field_176029_e) == ChatController.EnumChannelState.Disconnected);
        if (n == 2) {
            if (\u26032) {
                LOGGER.debug(STREAM_MARKER, "Disconnecting from twitch chat per user options");
                this.chatController.func_175991_l(this.field_176029_e);
            }
        } else if (n == 1) {
            if (\u2603 && this.broadcastController.func_152849_q()) {
                LOGGER.debug(STREAM_MARKER, "Connecting to twitch chat per user options");
                this.func_152942_I();
            }
        } else if (n == 0) {
            if (\u26032 && !this.isBroadcasting()) {
                LOGGER.debug(STREAM_MARKER, "Disconnecting from twitch chat as user is no longer streaming");
                this.chatController.func_175991_l(this.field_176029_e);
            } else if (\u2603 && this.isBroadcasting()) {
                LOGGER.debug(STREAM_MARKER, "Connecting to twitch chat as user is streaming");
                this.func_152942_I();
            }
        }
        this.broadcastController.func_152821_H();
        this.chatController.func_152997_n();
    }

    protected void func_152942_I() {
        ChatController.ChatState chatState = this.chatController.func_153000_j();
        this.field_176029_e = \u2603 = this.broadcastController.getChannelInfo().name;
        if (chatState != ChatController.ChatState.Initialized) {
            LOGGER.warn("Invalid twitch chat state {}", new Object[]{chatState});
        } else if (this.chatController.func_175989_e(this.field_176029_e) == ChatController.EnumChannelState.Disconnected) {
            this.chatController.func_152986_d(\u2603);
        } else {
            LOGGER.warn("Invalid twitch chat state {}", new Object[]{chatState});
        }
    }

    @Override
    public void func_152922_k() {
        if (!this.broadcastController.isBroadcasting() || this.broadcastController.isBroadcastPaused()) {
            return;
        }
        long l = System.nanoTime();
        \u2603 = l - this.field_152959_k;
        boolean bl = \u2603 = \u2603 >= (\u2603 = (long)(1000000000 / this.targetFPS));
        if (\u2603) {
            FrameBuffer frameBuffer = this.broadcastController.func_152822_N();
            Framebuffer \u26032 = this.mc.getFramebuffer();
            this.framebuffer.bindFramebuffer(true);
            GlStateManager.matrixMode(5889);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0, this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight, 0.0, 1000.0, 3000.0);
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0f, 0.0f, -2000.0f);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            GlStateManager.viewport(0, 0, this.framebuffer.framebufferWidth, this.framebuffer.framebufferHeight);
            GlStateManager.enableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.disableBlend();
            float \u26033 = this.framebuffer.framebufferWidth;
            float \u26034 = this.framebuffer.framebufferHeight;
            float \u26035 = (float)\u26032.framebufferWidth / (float)\u26032.framebufferTextureWidth;
            float \u26036 = (float)\u26032.framebufferHeight / (float)\u26032.framebufferTextureHeight;
            \u26032.bindFramebufferTexture();
            GL11.glTexParameterf((int)3553, (int)10241, (float)9729.0f);
            GL11.glTexParameterf((int)3553, (int)10240, (float)9729.0f);
            Tessellator \u26037 = Tessellator.getInstance();
            WorldRenderer \u26038 = \u26037.getWorldRenderer();
            \u26038.begin(7, DefaultVertexFormats.POSITION_TEX);
            \u26038.pos(0.0, \u26034, 0.0).tex(0.0, \u26036).endVertex();
            \u26038.pos(\u26033, \u26034, 0.0).tex(\u26035, \u26036).endVertex();
            \u26038.pos(\u26033, 0.0, 0.0).tex(\u26035, 0.0).endVertex();
            \u26038.pos(0.0, 0.0, 0.0).tex(0.0, 0.0).endVertex();
            \u26037.draw();
            \u26032.unbindFramebufferTexture();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
            this.broadcastController.captureFramebuffer(frameBuffer);
            this.framebuffer.unbindFramebuffer();
            this.broadcastController.submitStreamFrame(frameBuffer);
            this.field_152959_k = l;
        }
    }

    @Override
    public boolean func_152936_l() {
        return this.broadcastController.func_152849_q();
    }

    @Override
    public boolean isReadyToBroadcast() {
        return this.broadcastController.isReadyToBroadcast();
    }

    @Override
    public boolean isBroadcasting() {
        return this.broadcastController.isBroadcasting();
    }

    @Override
    public void func_152911_a(Metadata metadata, long l) {
        if (!this.isBroadcasting() || !this.field_152957_i) {
            return;
        }
        \u2603 = this.broadcastController.getStreamTime();
        if (!this.broadcastController.func_152840_a(metadata.func_152810_c(), \u2603 + l, metadata.func_152809_a(), metadata.func_152806_b())) {
            LOGGER.warn(STREAM_MARKER, "Couldn't send stream metadata action at {}: {}", new Object[]{\u2603 + l, metadata});
        } else {
            LOGGER.debug(STREAM_MARKER, "Sent stream metadata action at {}: {}", new Object[]{\u2603 + l, metadata});
        }
    }

    @Override
    public void func_176026_a(Metadata metadata, long l, long l2) {
        if (!this.isBroadcasting() || !this.field_152957_i) {
            return;
        }
        \u2603 = this.broadcastController.getStreamTime();
        String string = metadata.func_152809_a();
        \u2603 = metadata.func_152806_b();
        long \u26032 = this.broadcastController.func_177946_b(metadata.func_152810_c(), \u2603 + l, string, \u2603);
        if (\u26032 < 0L) {
            LOGGER.warn(STREAM_MARKER, "Could not send stream metadata sequence from {} to {}: {}", new Object[]{\u2603 + l, \u2603 + l2, metadata});
        } else if (this.broadcastController.func_177947_a(metadata.func_152810_c(), \u2603 + l2, \u26032, string, \u2603)) {
            LOGGER.debug(STREAM_MARKER, "Sent stream metadata sequence from {} to {}: {}", new Object[]{\u2603 + l, \u2603 + l2, metadata});
        } else {
            LOGGER.warn(STREAM_MARKER, "Half-sent stream metadata sequence from {} to {}: {}", new Object[]{\u2603 + l, \u2603 + l2, metadata});
        }
    }

    @Override
    public boolean isPaused() {
        return this.broadcastController.isBroadcastPaused();
    }

    @Override
    public void requestCommercial() {
        if (this.broadcastController.requestCommercial()) {
            LOGGER.debug(STREAM_MARKER, "Requested commercial from Twitch");
        } else {
            LOGGER.warn(STREAM_MARKER, "Could not request commercial from Twitch");
        }
    }

    @Override
    public void pause() {
        this.broadcastController.func_152847_F();
        this.field_152962_n = true;
        this.updateStreamVolume();
    }

    @Override
    public void unpause() {
        this.broadcastController.func_152854_G();
        this.field_152962_n = false;
        this.updateStreamVolume();
    }

    @Override
    public void updateStreamVolume() {
        if (this.isBroadcasting()) {
            float f = this.mc.gameSettings.streamGameVolume;
            boolean \u26032 = this.field_152962_n || f <= 0.0f;
            this.broadcastController.setPlaybackDeviceVolume(\u26032 ? 0.0f : f);
            this.broadcastController.setRecordingDeviceVolume(this.func_152929_G() ? 0.0f : this.mc.gameSettings.streamMicVolume);
        }
    }

    @Override
    public void func_152930_t() {
        GameSettings gameSettings = this.mc.gameSettings;
        VideoParams \u26032 = this.broadcastController.func_152834_a(TwitchStream.formatStreamKbps(gameSettings.streamKbps), TwitchStream.formatStreamFps(gameSettings.streamFps), TwitchStream.formatStreamBps(gameSettings.streamBytesPerPixel), (float)this.mc.displayWidth / (float)this.mc.displayHeight);
        switch (gameSettings.streamCompression) {
            case 2: {
                \u26032.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
                break;
            }
            case 1: {
                \u26032.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_MEDIUM;
                break;
            }
            case 0: {
                \u26032.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_LOW;
            }
        }
        if (this.framebuffer == null) {
            this.framebuffer = new Framebuffer(\u26032.outputWidth, \u26032.outputHeight, false);
        } else {
            this.framebuffer.createBindFramebuffer(\u26032.outputWidth, \u26032.outputHeight);
        }
        if (gameSettings.streamPreferredServer != null && gameSettings.streamPreferredServer.length() > 0) {
            for (IngestServer ingestServer : this.func_152925_v()) {
                if (!ingestServer.serverUrl.equals(gameSettings.streamPreferredServer)) continue;
                this.broadcastController.setIngestServer(ingestServer);
                break;
            }
        }
        this.targetFPS = \u26032.targetFps;
        this.field_152957_i = gameSettings.streamSendMetadata;
        this.broadcastController.func_152836_a(\u26032);
        LOGGER.info(STREAM_MARKER, "Streaming at {}/{} at {} kbps to {}", new Object[]{\u26032.outputWidth, \u26032.outputHeight, \u26032.maxKbps, this.broadcastController.getIngestServer().serverUrl});
        this.broadcastController.func_152828_a(null, "Minecraft", null);
    }

    @Override
    public void stopBroadcasting() {
        if (this.broadcastController.stopBroadcasting()) {
            LOGGER.info(STREAM_MARKER, "Stopped streaming to Twitch");
        } else {
            LOGGER.warn(STREAM_MARKER, "Could not stop streaming to Twitch");
        }
    }

    @Override
    public void func_152900_a(ErrorCode errorCode, AuthToken authToken) {
    }

    @Override
    public void func_152897_a(ErrorCode errorCode) {
        if (ErrorCode.succeeded((ErrorCode)errorCode)) {
            LOGGER.debug(STREAM_MARKER, "Login attempt successful");
            this.loggedIn = true;
        } else {
            LOGGER.warn(STREAM_MARKER, "Login attempt unsuccessful: {} (error code {})", new Object[]{ErrorCode.getString((ErrorCode)errorCode), errorCode.getValue()});
            this.loggedIn = false;
        }
    }

    @Override
    public void func_152898_a(ErrorCode errorCode, GameInfo[] gameInfoArray) {
    }

    @Override
    public void func_152891_a(BroadcastController.BroadcastState broadcastState) {
        LOGGER.debug(STREAM_MARKER, "Broadcast state changed to {}", new Object[]{broadcastState});
        if (broadcastState == BroadcastController.BroadcastState.Initialized) {
            this.broadcastController.func_152827_a(BroadcastController.BroadcastState.Authenticated);
        }
    }

    @Override
    public void func_152895_a() {
        LOGGER.info(STREAM_MARKER, "Logged out of twitch");
    }

    @Override
    public void func_152894_a(StreamInfo streamInfo) {
        LOGGER.debug(STREAM_MARKER, "Stream info updated; {} viewers on stream ID {}", new Object[]{streamInfo.viewers, streamInfo.streamId});
    }

    @Override
    public void func_152896_a(IngestList ingestList) {
    }

    @Override
    public void func_152893_b(ErrorCode errorCode) {
        LOGGER.warn(STREAM_MARKER, "Issue submitting frame: {} (Error code {})", new Object[]{ErrorCode.getString((ErrorCode)errorCode), errorCode.getValue()});
        this.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(new ChatComponentText("Issue streaming frame: " + errorCode + " (" + ErrorCode.getString((ErrorCode)errorCode) + ")"), 2);
    }

    @Override
    public void func_152899_b() {
        this.updateStreamVolume();
        LOGGER.info(STREAM_MARKER, "Broadcast to Twitch has started");
    }

    @Override
    public void func_152901_c() {
        LOGGER.info(STREAM_MARKER, "Broadcast to Twitch has stopped");
    }

    @Override
    public void func_152892_c(ErrorCode errorCode2) {
        if (errorCode2 == ErrorCode.TTV_EC_SOUNDFLOWER_NOT_INSTALLED) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("stream.unavailable.soundflower.chat.link", new Object[0]);
            chatComponentTranslation.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://help.mojang.com/customer/portal/articles/1374877-configuring-soundflower-for-streaming-on-apple-computers"));
            chatComponentTranslation.getChatStyle().setUnderlined(true);
            \u2603 = new ChatComponentTranslation("stream.unavailable.soundflower.chat", chatComponentTranslation);
            \u2603.getChatStyle().setColor(EnumChatFormatting.DARK_RED);
            this.mc.ingameGUI.getChatGUI().printChatMessage(\u2603);
        } else {
            ErrorCode errorCode2;
            ChatComponentTranslation \u26032 = new ChatComponentTranslation("stream.unavailable.unknown.chat", ErrorCode.getString((ErrorCode)errorCode2));
            \u26032.getChatStyle().setColor(EnumChatFormatting.DARK_RED);
            this.mc.ingameGUI.getChatGUI().printChatMessage(\u26032);
        }
    }

    @Override
    public void func_152907_a(IngestServerTester ingestServerTester, IngestServerTester.IngestTestState ingestTestState) {
        LOGGER.debug(STREAM_MARKER, "Ingest test state changed to {}", new Object[]{ingestTestState});
        if (ingestTestState == IngestServerTester.IngestTestState.Finished) {
            this.field_152960_l = true;
        }
    }

    public static int formatStreamFps(float f) {
        return MathHelper.floor_float(10.0f + f * 50.0f);
    }

    public static int formatStreamKbps(float f) {
        return MathHelper.floor_float(230.0f + f * 3270.0f);
    }

    public static float formatStreamBps(float f) {
        return 0.1f + f * 0.1f;
    }

    @Override
    public IngestServer[] func_152925_v() {
        return this.broadcastController.getIngestList().getServers();
    }

    @Override
    public void func_152909_x() {
        IngestServerTester ingestServerTester = this.broadcastController.func_152838_J();
        if (ingestServerTester != null) {
            ingestServerTester.func_153042_a(this);
        }
    }

    @Override
    public IngestServerTester func_152932_y() {
        return this.broadcastController.isReady();
    }

    @Override
    public boolean func_152908_z() {
        return this.broadcastController.isIngestTesting();
    }

    @Override
    public int func_152920_A() {
        return this.isBroadcasting() ? this.broadcastController.getStreamInfo().viewers : 0;
    }

    @Override
    public void func_176023_d(ErrorCode errorCode) {
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            LOGGER.error(STREAM_MARKER, "Chat failed to initialize");
        }
    }

    @Override
    public void func_176022_e(ErrorCode errorCode) {
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            LOGGER.error(STREAM_MARKER, "Chat failed to shutdown");
        }
    }

    @Override
    public void func_176017_a(ChatController.ChatState chatState) {
    }

    @Override
    public void func_180605_a(String string, ChatRawMessage[] chatRawMessageArray) {
        for (ChatRawMessage chatRawMessage : chatRawMessageArray) {
            this.func_176027_a(chatRawMessage.userName, chatRawMessage);
            if (!this.func_176028_a(chatRawMessage.modes, chatRawMessage.subscriptions, this.mc.gameSettings.streamChatUserFilter)) continue;
            ChatComponentText chatComponentText = new ChatComponentText(chatRawMessage.userName);
            ChatComponentTranslation \u26032 = new ChatComponentTranslation("chat.stream." + (chatRawMessage.action ? "emote" : "text"), this.twitchComponent, chatComponentText, EnumChatFormatting.getTextWithoutFormattingCodes(chatRawMessage.message));
            if (chatRawMessage.action) {
                \u26032.getChatStyle().setItalic(true);
            }
            \u2603 = new ChatComponentText("");
            \u2603.appendSibling(new ChatComponentTranslation("stream.userinfo.chatTooltip", new Object[0]));
            for (IChatComponent iChatComponent : GuiTwitchUserMode.func_152328_a(chatRawMessage.modes, chatRawMessage.subscriptions, null)) {
                \u2603.appendText("\n");
                \u2603.appendSibling(iChatComponent);
            }
            chatComponentText.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, \u2603));
            chatComponentText.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.TWITCH_USER_INFO, chatRawMessage.userName));
            this.mc.ingameGUI.getChatGUI().printChatMessage(\u26032);
        }
    }

    @Override
    public void func_176025_a(String string, ChatTokenizedMessage[] chatTokenizedMessageArray) {
    }

    private void func_176027_a(String string, ChatRawMessage chatRawMessage) {
        ChatUserInfo chatUserInfo = this.field_152955_g.get(string);
        if (chatUserInfo == null) {
            chatUserInfo = new ChatUserInfo();
            chatUserInfo.displayName = string;
            this.field_152955_g.put(string, chatUserInfo);
        }
        chatUserInfo.subscriptions = chatRawMessage.subscriptions;
        chatUserInfo.modes = chatRawMessage.modes;
        chatUserInfo.nameColorARGB = chatRawMessage.nameColorARGB;
    }

    private boolean func_176028_a(Set<ChatUserMode> set, Set<ChatUserSubscription> set2, int n) {
        if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_BANNED)) {
            return false;
        }
        if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR)) {
            return true;
        }
        if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_MODERATOR)) {
            return true;
        }
        if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_STAFF)) {
            return true;
        }
        if (n == 0) {
            return true;
        }
        if (n == 1) {
            return set2.contains(ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER);
        }
        return false;
    }

    @Override
    public void func_176018_a(String string, ChatUserInfo[] chatUserInfoArray, ChatUserInfo[] chatUserInfoArray2, ChatUserInfo[] chatUserInfoArray32) {
        ChatUserInfo[] chatUserInfoArray32;
        for (ChatUserInfo \u26032 : chatUserInfoArray2) {
            this.field_152955_g.remove(\u26032.displayName);
        }
        for (ChatUserInfo \u26032 : chatUserInfoArray32) {
            this.field_152955_g.put(\u26032.displayName, \u26032);
        }
        for (ChatUserInfo \u26032 : chatUserInfoArray) {
            this.field_152955_g.put(\u26032.displayName, \u26032);
        }
    }

    @Override
    public void func_180606_a(String string) {
        LOGGER.debug(STREAM_MARKER, "Chat connected");
    }

    @Override
    public void func_180607_b(String string) {
        LOGGER.debug(STREAM_MARKER, "Chat disconnected");
        this.field_152955_g.clear();
    }

    @Override
    public void func_176019_a(String string, String string2) {
    }

    @Override
    public void func_176021_d() {
    }

    @Override
    public void func_176024_e() {
    }

    @Override
    public void func_176016_c(String string) {
    }

    @Override
    public void func_176020_d(String string) {
    }

    @Override
    public boolean func_152927_B() {
        return this.field_176029_e != null && this.field_176029_e.equals(this.broadcastController.getChannelInfo().name);
    }

    @Override
    public String func_152921_C() {
        return this.field_176029_e;
    }

    @Override
    public ChatUserInfo func_152926_a(String string) {
        return this.field_152955_g.get(string);
    }

    @Override
    public void func_152917_b(String string) {
        this.chatController.func_175986_a(this.field_176029_e, string);
    }

    @Override
    public boolean func_152928_D() {
        return field_152965_q && this.broadcastController.func_152858_b();
    }

    @Override
    public ErrorCode func_152912_E() {
        if (!field_152965_q) {
            return ErrorCode.TTV_EC_OS_TOO_OLD;
        }
        return this.broadcastController.getErrorCode();
    }

    @Override
    public boolean func_152913_F() {
        return this.loggedIn;
    }

    @Override
    public void muteMicrophone(boolean bl) {
        this.field_152963_o = bl;
        this.updateStreamVolume();
    }

    @Override
    public boolean func_152929_G() {
        boolean bl = this.mc.gameSettings.streamMicToggleBehavior == 1;
        return this.field_152962_n || this.mc.gameSettings.streamMicVolume <= 0.0f || bl != this.field_152963_o;
    }

    @Override
    public IStream.AuthFailureReason func_152918_H() {
        return this.authFailureReason;
    }

    static {
        try {
            if (Util.getOSType() == Util.EnumOS.WINDOWS) {
                System.loadLibrary("avutil-ttv-51");
                System.loadLibrary("swresample-ttv-0");
                System.loadLibrary("libmp3lame-ttv");
                if (System.getProperty("os.arch").contains("64")) {
                    System.loadLibrary("libmfxsw64");
                } else {
                    System.loadLibrary("libmfxsw32");
                }
            }
            field_152965_q = true;
        }
        catch (Throwable throwable) {
            field_152965_q = false;
        }
    }
}

