/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  tv.twitch.AuthToken
 *  tv.twitch.Core
 *  tv.twitch.CoreAPI
 *  tv.twitch.ErrorCode
 *  tv.twitch.MessageLevel
 *  tv.twitch.StandardCoreAPI
 *  tv.twitch.broadcast.ArchivingState
 *  tv.twitch.broadcast.AudioDeviceType
 *  tv.twitch.broadcast.AudioParams
 *  tv.twitch.broadcast.ChannelInfo
 *  tv.twitch.broadcast.DesktopStreamAPI
 *  tv.twitch.broadcast.EncodingCpuUsage
 *  tv.twitch.broadcast.FrameBuffer
 *  tv.twitch.broadcast.GameInfo
 *  tv.twitch.broadcast.GameInfoList
 *  tv.twitch.broadcast.IStatCallbacks
 *  tv.twitch.broadcast.IStreamCallbacks
 *  tv.twitch.broadcast.IngestList
 *  tv.twitch.broadcast.IngestServer
 *  tv.twitch.broadcast.PixelFormat
 *  tv.twitch.broadcast.StartFlags
 *  tv.twitch.broadcast.StatType
 *  tv.twitch.broadcast.Stream
 *  tv.twitch.broadcast.StreamAPI
 *  tv.twitch.broadcast.StreamInfo
 *  tv.twitch.broadcast.StreamInfoForSetting
 *  tv.twitch.broadcast.UserInfo
 *  tv.twitch.broadcast.VideoParams
 */
package net.minecraft.client.stream;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.stream.IngestServerTester;
import net.minecraft.client.stream.TwitchStream;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ThreadSafeBoundList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.CoreAPI;
import tv.twitch.ErrorCode;
import tv.twitch.MessageLevel;
import tv.twitch.StandardCoreAPI;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.AudioDeviceType;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.DesktopStreamAPI;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.StatType;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.StreamAPI;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.StreamInfoForSetting;
import tv.twitch.broadcast.UserInfo;
import tv.twitch.broadcast.VideoParams;

public class BroadcastController {
    private static final Logger logger = LogManager.getLogger();
    protected final int field_152865_a = 30;
    protected final int field_152866_b = 3;
    private static final ThreadSafeBoundList<String> field_152862_C = new ThreadSafeBoundList<String>(String.class, 50);
    private String lastError = null;
    protected BroadcastListener broadcastListener = null;
    protected String field_152868_d = "";
    protected String field_152869_e = "";
    protected String field_152870_f = "";
    protected boolean field_152871_g = true;
    protected Core streamCore = null;
    protected Stream theStream = null;
    protected List<FrameBuffer> field_152874_j = Lists.newArrayList();
    protected List<FrameBuffer> field_152875_k = Lists.newArrayList();
    protected boolean field_152876_l = false;
    protected boolean field_152877_m = false;
    protected boolean field_152878_n = false;
    protected BroadcastState broadcastState = BroadcastState.Uninitialized;
    protected String field_152880_p = null;
    protected VideoParams videoParamaters = null;
    protected AudioParams audioParamaters = null;
    protected IngestList ingestList = new IngestList(new IngestServer[0]);
    protected IngestServer ingestServ = null;
    protected AuthToken authenticationToken = new AuthToken();
    protected ChannelInfo channelInfo = new ChannelInfo();
    protected UserInfo userInfo = new UserInfo();
    protected StreamInfo streamInfo = new StreamInfo();
    protected ArchivingState archivingState = new ArchivingState();
    protected long field_152890_z = 0L;
    protected IngestServerTester ingestServTester = null;
    private ErrorCode errorCode;
    protected IStreamCallbacks streamCallback = new IStreamCallbacks(){

        public void requestAuthTokenCallback(ErrorCode errorCode2, AuthToken authToken) {
            if (ErrorCode.succeeded((ErrorCode)errorCode2)) {
                BroadcastController.this.authenticationToken = authToken;
                BroadcastController.this.func_152827_a(BroadcastState.Authenticated);
            } else {
                BroadcastController.this.authenticationToken.data = "";
                BroadcastController.this.func_152827_a(BroadcastState.Initialized);
                String string = ErrorCode.getString((ErrorCode)errorCode2);
                BroadcastController.this.logError(String.format("RequestAuthTokenDoneCallback got failure: %s", string));
            }
            try {
                if (BroadcastController.this.broadcastListener != null) {
                    ErrorCode errorCode2;
                    BroadcastController.this.broadcastListener.func_152900_a(errorCode2, authToken);
                }
            }
            catch (Exception exception) {
                BroadcastController.this.logError(exception.toString());
            }
        }

        public void loginCallback(ErrorCode errorCode2, ChannelInfo channelInfo) {
            if (ErrorCode.succeeded((ErrorCode)errorCode2)) {
                BroadcastController.this.channelInfo = channelInfo;
                BroadcastController.this.func_152827_a(BroadcastState.LoggedIn);
                BroadcastController.this.field_152877_m = true;
            } else {
                BroadcastController.this.func_152827_a(BroadcastState.Initialized);
                BroadcastController.this.field_152877_m = false;
                String string = ErrorCode.getString((ErrorCode)errorCode2);
                BroadcastController.this.logError(String.format("LoginCallback got failure: %s", string));
            }
            try {
                if (BroadcastController.this.broadcastListener != null) {
                    ErrorCode errorCode2;
                    BroadcastController.this.broadcastListener.func_152897_a(errorCode2);
                }
            }
            catch (Exception exception) {
                BroadcastController.this.logError(exception.toString());
            }
        }

        public void getIngestServersCallback(ErrorCode errorCode2, IngestList ingestList) {
            if (ErrorCode.succeeded((ErrorCode)errorCode2)) {
                BroadcastController.this.ingestList = ingestList;
                BroadcastController.this.ingestServ = BroadcastController.this.ingestList.getDefaultServer();
                BroadcastController.this.func_152827_a(BroadcastState.ReceivedIngestServers);
                try {
                    if (BroadcastController.this.broadcastListener != null) {
                        BroadcastController.this.broadcastListener.func_152896_a(ingestList);
                    }
                }
                catch (Exception exception) {
                    BroadcastController.this.logError(exception.toString());
                }
            } else {
                ErrorCode errorCode2;
                String \u26032 = ErrorCode.getString((ErrorCode)errorCode2);
                BroadcastController.this.logError(String.format("IngestListCallback got failure: %s", \u26032));
                BroadcastController.this.func_152827_a(BroadcastState.LoggingIn);
            }
        }

        public void getUserInfoCallback(ErrorCode errorCode, UserInfo userInfo) {
            BroadcastController.this.userInfo = userInfo;
            if (ErrorCode.failed((ErrorCode)errorCode)) {
                String string = ErrorCode.getString((ErrorCode)errorCode);
                BroadcastController.this.logError(String.format("UserInfoDoneCallback got failure: %s", string));
            }
        }

        public void getStreamInfoCallback(ErrorCode errorCode2, StreamInfo streamInfo) {
            if (ErrorCode.succeeded((ErrorCode)errorCode2)) {
                BroadcastController.this.streamInfo = streamInfo;
                try {
                    if (BroadcastController.this.broadcastListener != null) {
                        BroadcastController.this.broadcastListener.func_152894_a(streamInfo);
                    }
                }
                catch (Exception exception) {
                    BroadcastController.this.logError(exception.toString());
                }
            } else {
                ErrorCode errorCode2;
                String \u26032 = ErrorCode.getString((ErrorCode)errorCode2);
                BroadcastController.this.logWarning(String.format("StreamInfoDoneCallback got failure: %s", \u26032));
            }
        }

        public void getArchivingStateCallback(ErrorCode errorCode, ArchivingState archivingState) {
            BroadcastController.this.archivingState = archivingState;
            if (ErrorCode.failed((ErrorCode)errorCode)) {
                // empty if block
            }
        }

        public void runCommercialCallback(ErrorCode errorCode) {
            if (ErrorCode.failed((ErrorCode)errorCode)) {
                String string = ErrorCode.getString((ErrorCode)errorCode);
                BroadcastController.this.logWarning(String.format("RunCommercialCallback got failure: %s", string));
            }
        }

        public void setStreamInfoCallback(ErrorCode errorCode) {
            if (ErrorCode.failed((ErrorCode)errorCode)) {
                String string = ErrorCode.getString((ErrorCode)errorCode);
                BroadcastController.this.logWarning(String.format("SetStreamInfoCallback got failure: %s", string));
            }
        }

        public void getGameNameListCallback(ErrorCode errorCode2, GameInfoList gameInfoList) {
            if (ErrorCode.failed((ErrorCode)errorCode2)) {
                String string = ErrorCode.getString((ErrorCode)errorCode2);
                BroadcastController.this.logError(String.format("GameNameListCallback got failure: %s", string));
            }
            try {
                if (BroadcastController.this.broadcastListener != null) {
                    ErrorCode errorCode2;
                    BroadcastController.this.broadcastListener.func_152898_a(errorCode2, gameInfoList == null ? new GameInfo[]{} : gameInfoList.list);
                }
            }
            catch (Exception exception) {
                BroadcastController.this.logError(exception.toString());
            }
        }

        public void bufferUnlockCallback(long l) {
            FrameBuffer frameBuffer = FrameBuffer.lookupBuffer((long)l);
            BroadcastController.this.field_152875_k.add(frameBuffer);
        }

        public void startCallback(ErrorCode errorCode2) {
            if (ErrorCode.succeeded((ErrorCode)errorCode2)) {
                try {
                    if (BroadcastController.this.broadcastListener != null) {
                        BroadcastController.this.broadcastListener.func_152899_b();
                    }
                }
                catch (Exception exception) {
                    BroadcastController.this.logError(exception.toString());
                }
                BroadcastController.this.func_152827_a(BroadcastState.Broadcasting);
            } else {
                BroadcastController.this.videoParamaters = null;
                BroadcastController.this.audioParamaters = null;
                BroadcastController.this.func_152827_a(BroadcastState.ReadyToBroadcast);
                try {
                    if (BroadcastController.this.broadcastListener != null) {
                        ErrorCode errorCode2;
                        BroadcastController.this.broadcastListener.func_152892_c(errorCode2);
                    }
                }
                catch (Exception exception) {
                    BroadcastController.this.logError(exception.toString());
                }
                String string = ErrorCode.getString((ErrorCode)errorCode2);
                BroadcastController.this.logError(String.format("startCallback got failure: %s", string));
            }
        }

        public void stopCallback(ErrorCode errorCode2) {
            if (ErrorCode.succeeded((ErrorCode)errorCode2)) {
                BroadcastController.this.videoParamaters = null;
                BroadcastController.this.audioParamaters = null;
                BroadcastController.this.func_152831_M();
                try {
                    if (BroadcastController.this.broadcastListener != null) {
                        BroadcastController.this.broadcastListener.func_152901_c();
                    }
                }
                catch (Exception exception) {
                    BroadcastController.this.logError(exception.toString());
                }
                if (BroadcastController.this.field_152877_m) {
                    BroadcastController.this.func_152827_a(BroadcastState.ReadyToBroadcast);
                } else {
                    BroadcastController.this.func_152827_a(BroadcastState.Initialized);
                }
            } else {
                ErrorCode errorCode2;
                BroadcastController.this.func_152827_a(BroadcastState.ReadyToBroadcast);
                String \u26032 = ErrorCode.getString((ErrorCode)errorCode2);
                BroadcastController.this.logError(String.format("stopCallback got failure: %s", \u26032));
            }
        }

        public void sendActionMetaDataCallback(ErrorCode errorCode) {
            if (ErrorCode.failed((ErrorCode)errorCode)) {
                String string = ErrorCode.getString((ErrorCode)errorCode);
                BroadcastController.this.logError(String.format("sendActionMetaDataCallback got failure: %s", string));
            }
        }

        public void sendStartSpanMetaDataCallback(ErrorCode errorCode) {
            if (ErrorCode.failed((ErrorCode)errorCode)) {
                String string = ErrorCode.getString((ErrorCode)errorCode);
                BroadcastController.this.logError(String.format("sendStartSpanMetaDataCallback got failure: %s", string));
            }
        }

        public void sendEndSpanMetaDataCallback(ErrorCode errorCode) {
            if (ErrorCode.failed((ErrorCode)errorCode)) {
                String string = ErrorCode.getString((ErrorCode)errorCode);
                BroadcastController.this.logError(String.format("sendEndSpanMetaDataCallback got failure: %s", string));
            }
        }
    };
    protected IStatCallbacks field_177949_C = new IStatCallbacks(){

        public void statCallback(StatType statType, long l) {
        }
    };

    public void setBroadcastListener(BroadcastListener broadcastListener) {
        this.broadcastListener = broadcastListener;
    }

    public boolean func_152858_b() {
        return this.field_152876_l;
    }

    public void func_152842_a(String string) {
        this.field_152868_d = string;
    }

    public StreamInfo getStreamInfo() {
        return this.streamInfo;
    }

    public ChannelInfo getChannelInfo() {
        return this.channelInfo;
    }

    public boolean isBroadcasting() {
        return this.broadcastState == BroadcastState.Broadcasting || this.broadcastState == BroadcastState.Paused;
    }

    public boolean isReadyToBroadcast() {
        return this.broadcastState == BroadcastState.ReadyToBroadcast;
    }

    public boolean isIngestTesting() {
        return this.broadcastState == BroadcastState.IngestTesting;
    }

    public boolean isBroadcastPaused() {
        return this.broadcastState == BroadcastState.Paused;
    }

    public boolean func_152849_q() {
        return this.field_152877_m;
    }

    public IngestServer getIngestServer() {
        return this.ingestServ;
    }

    public void setIngestServer(IngestServer ingestServer) {
        this.ingestServ = ingestServer;
    }

    public IngestList getIngestList() {
        return this.ingestList;
    }

    public void setRecordingDeviceVolume(float f) {
        this.theStream.setVolume(AudioDeviceType.TTV_RECORDER_DEVICE, f);
    }

    public void setPlaybackDeviceVolume(float f) {
        this.theStream.setVolume(AudioDeviceType.TTV_PLAYBACK_DEVICE, f);
    }

    public IngestServerTester isReady() {
        return this.ingestServTester;
    }

    public long getStreamTime() {
        return this.theStream.getStreamTime();
    }

    protected boolean func_152848_y() {
        return true;
    }

    public ErrorCode getErrorCode() {
        return this.errorCode;
    }

    public BroadcastController() {
        this.streamCore = Core.getInstance();
        if (Core.getInstance() == null) {
            this.streamCore = new Core((CoreAPI)new StandardCoreAPI());
        }
        this.theStream = new Stream((StreamAPI)new DesktopStreamAPI());
    }

    protected PixelFormat getPixelFormat() {
        return PixelFormat.TTV_PF_RGBA;
    }

    public boolean func_152817_A() {
        if (this.field_152876_l) {
            return false;
        }
        this.theStream.setStreamCallbacks(this.streamCallback);
        ErrorCode errorCode = this.streamCore.initialize(this.field_152868_d, System.getProperty("java.library.path"));
        if (!this.func_152853_a(errorCode)) {
            this.theStream.setStreamCallbacks(null);
            this.errorCode = errorCode;
            return false;
        }
        errorCode = this.streamCore.setTraceLevel(MessageLevel.TTV_ML_ERROR);
        if (!this.func_152853_a(errorCode)) {
            this.theStream.setStreamCallbacks(null);
            this.streamCore.shutdown();
            this.errorCode = errorCode;
            return false;
        }
        if (ErrorCode.succeeded((ErrorCode)errorCode)) {
            this.field_152876_l = true;
            this.func_152827_a(BroadcastState.Initialized);
            return true;
        }
        this.errorCode = errorCode;
        this.streamCore.shutdown();
        return false;
    }

    public boolean func_152851_B() {
        if (!this.field_152876_l) {
            return true;
        }
        if (this.isIngestTesting()) {
            return false;
        }
        this.field_152878_n = true;
        this.func_152845_C();
        this.theStream.setStreamCallbacks(null);
        this.theStream.setStatCallbacks(null);
        ErrorCode errorCode = this.streamCore.shutdown();
        this.func_152853_a(errorCode);
        this.field_152876_l = false;
        this.field_152878_n = false;
        this.func_152827_a(BroadcastState.Uninitialized);
        return true;
    }

    public void statCallback() {
        if (this.broadcastState != BroadcastState.Uninitialized) {
            if (this.ingestServTester != null) {
                this.ingestServTester.func_153039_l();
            }
            while (this.ingestServTester != null) {
                try {
                    Thread.sleep(200L);
                }
                catch (Exception exception) {
                    this.logError(exception.toString());
                }
                this.func_152821_H();
            }
            this.func_152851_B();
        }
    }

    public boolean func_152818_a(String string, AuthToken authToken) {
        if (this.isIngestTesting()) {
            return false;
        }
        this.func_152845_C();
        if (string == null || string.isEmpty()) {
            this.logError("Username must be valid");
            return false;
        }
        if (authToken == null || authToken.data == null || authToken.data.isEmpty()) {
            this.logError("Auth token must be valid");
            return false;
        }
        this.field_152880_p = string;
        this.authenticationToken = authToken;
        if (this.func_152858_b()) {
            this.func_152827_a(BroadcastState.Authenticated);
        }
        return true;
    }

    public boolean func_152845_C() {
        if (this.isIngestTesting()) {
            return false;
        }
        if (this.isBroadcasting()) {
            this.theStream.stop(false);
        }
        this.field_152880_p = "";
        this.authenticationToken = new AuthToken();
        if (!this.field_152877_m) {
            return false;
        }
        this.field_152877_m = false;
        if (!this.field_152878_n) {
            try {
                if (this.broadcastListener != null) {
                    this.broadcastListener.func_152895_a();
                }
            }
            catch (Exception exception) {
                this.logError(exception.toString());
            }
        }
        this.func_152827_a(BroadcastState.Initialized);
        return true;
    }

    public boolean func_152828_a(String string, String string2, String string3) {
        if (!this.field_152877_m) {
            return false;
        }
        if (string == null || string.equals("")) {
            string = this.field_152880_p;
        }
        if (string2 == null) {
            string2 = "";
        }
        if (string3 == null) {
            string3 = "";
        }
        StreamInfoForSetting streamInfoForSetting = new StreamInfoForSetting();
        streamInfoForSetting.streamTitle = string3;
        streamInfoForSetting.gameName = string2;
        ErrorCode \u26032 = this.theStream.setStreamInfo(this.authenticationToken, string, streamInfoForSetting);
        this.func_152853_a(\u26032);
        return ErrorCode.succeeded((ErrorCode)\u26032);
    }

    public boolean requestCommercial() {
        if (!this.isBroadcasting()) {
            return false;
        }
        ErrorCode errorCode = this.theStream.runCommercial(this.authenticationToken);
        this.func_152853_a(errorCode);
        return ErrorCode.succeeded((ErrorCode)errorCode);
    }

    public VideoParams func_152834_a(int n, int n2, float f, float f2) {
        int[] nArray = this.theStream.getMaxResolution(n, n2, f, f2);
        VideoParams \u26032 = new VideoParams();
        \u26032.maxKbps = n;
        \u26032.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
        \u26032.pixelFormat = this.getPixelFormat();
        \u26032.targetFps = n2;
        \u26032.outputWidth = nArray[0];
        \u26032.outputHeight = nArray[1];
        \u26032.disableAdaptiveBitrate = false;
        \u26032.verticalFlip = false;
        return \u26032;
    }

    public boolean func_152836_a(VideoParams videoParams) {
        if (videoParams == null || !this.isReadyToBroadcast()) {
            return false;
        }
        this.videoParamaters = videoParams.clone();
        this.audioParamaters = new AudioParams();
        this.audioParamaters.enableMicCapture = this.audioParamaters.audioEnabled = this.field_152871_g && this.func_152848_y();
        this.audioParamaters.enablePlaybackCapture = this.audioParamaters.audioEnabled;
        this.audioParamaters.enablePassthroughAudio = false;
        if (!this.func_152823_L()) {
            this.videoParamaters = null;
            this.audioParamaters = null;
            return false;
        }
        ErrorCode errorCode = this.theStream.start(videoParams, this.audioParamaters, this.ingestServ, StartFlags.None, true);
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            this.func_152831_M();
            String string = ErrorCode.getString((ErrorCode)errorCode);
            this.logError(String.format("Error while starting to broadcast: %s", string));
            this.videoParamaters = null;
            this.audioParamaters = null;
            return false;
        }
        this.func_152827_a(BroadcastState.Starting);
        return true;
    }

    public boolean stopBroadcasting() {
        if (!this.isBroadcasting()) {
            return false;
        }
        ErrorCode errorCode = this.theStream.stop(true);
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            String string = ErrorCode.getString((ErrorCode)errorCode);
            this.logError(String.format("Error while stopping the broadcast: %s", string));
            return false;
        }
        this.func_152827_a(BroadcastState.Stopping);
        return ErrorCode.succeeded((ErrorCode)errorCode);
    }

    public boolean func_152847_F() {
        if (!this.isBroadcasting()) {
            return false;
        }
        ErrorCode errorCode = this.theStream.pauseVideo();
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            this.stopBroadcasting();
            String string = ErrorCode.getString((ErrorCode)errorCode);
            this.logError(String.format("Error pausing stream: %s\n", string));
        } else {
            this.func_152827_a(BroadcastState.Paused);
        }
        return ErrorCode.succeeded((ErrorCode)errorCode);
    }

    public boolean func_152854_G() {
        if (!this.isBroadcastPaused()) {
            return false;
        }
        this.func_152827_a(BroadcastState.Broadcasting);
        return true;
    }

    public boolean func_152840_a(String string, long l, String string2, String string3) {
        ErrorCode errorCode = this.theStream.sendActionMetaData(this.authenticationToken, string, l, string2, string3);
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            String string4 = ErrorCode.getString((ErrorCode)errorCode);
            this.logError(String.format("Error while sending meta data: %s\n", string4));
            return false;
        }
        return true;
    }

    public long func_177946_b(String string, long l, String string2, String string3) {
        long l2 = this.theStream.sendStartSpanMetaData(this.authenticationToken, string, l, string2, string3);
        if (l2 == -1L) {
            this.logError(String.format("Error in SendStartSpanMetaData\n", new Object[0]));
        }
        return l2;
    }

    public boolean func_177947_a(String string, long l, long l2, String string2, String string3) {
        if (l2 == -1L) {
            this.logError(String.format("Invalid sequence id: %d\n", l2));
            return false;
        }
        ErrorCode errorCode = this.theStream.sendEndSpanMetaData(this.authenticationToken, string, l, l2, string2, string3);
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            String string4 = ErrorCode.getString((ErrorCode)errorCode);
            this.logError(String.format("Error in SendStopSpanMetaData: %s\n", string4));
            return false;
        }
        return true;
    }

    protected void func_152827_a(BroadcastState broadcastState) {
        if (broadcastState == this.broadcastState) {
            return;
        }
        this.broadcastState = broadcastState;
        try {
            if (this.broadcastListener != null) {
                this.broadcastListener.func_152891_a(broadcastState);
            }
        }
        catch (Exception exception) {
            this.logError(exception.toString());
        }
    }

    public void func_152821_H() {
        if (this.theStream == null || !this.field_152876_l) {
            return;
        }
        ErrorCode errorCode = this.theStream.pollTasks();
        this.func_152853_a(errorCode);
        if (this.isIngestTesting()) {
            this.ingestServTester.func_153041_j();
            if (this.ingestServTester.func_153032_e()) {
                this.ingestServTester = null;
                this.func_152827_a(BroadcastState.ReadyToBroadcast);
            }
        }
        switch (this.broadcastState) {
            case Authenticated: {
                this.func_152827_a(BroadcastState.LoggingIn);
                errorCode = this.theStream.login(this.authenticationToken);
                if (!ErrorCode.failed((ErrorCode)errorCode)) break;
                String string = ErrorCode.getString((ErrorCode)errorCode);
                this.logError(String.format("Error in TTV_Login: %s\n", string));
                break;
            }
            case LoggedIn: {
                this.func_152827_a(BroadcastState.FindingIngestServer);
                errorCode = this.theStream.getIngestServers(this.authenticationToken);
                if (!ErrorCode.failed((ErrorCode)errorCode)) break;
                this.func_152827_a(BroadcastState.LoggedIn);
                String \u26032 = ErrorCode.getString((ErrorCode)errorCode);
                this.logError(String.format("Error in TTV_GetIngestServers: %s\n", \u26032));
                break;
            }
            case ReceivedIngestServers: {
                String \u26033;
                this.func_152827_a(BroadcastState.ReadyToBroadcast);
                errorCode = this.theStream.getUserInfo(this.authenticationToken);
                if (ErrorCode.failed((ErrorCode)errorCode)) {
                    \u26033 = ErrorCode.getString((ErrorCode)errorCode);
                    this.logError(String.format("Error in TTV_GetUserInfo: %s\n", \u26033));
                }
                this.func_152835_I();
                errorCode = this.theStream.getArchivingState(this.authenticationToken);
                if (!ErrorCode.failed((ErrorCode)errorCode)) break;
                \u26033 = ErrorCode.getString((ErrorCode)errorCode);
                this.logError(String.format("Error in TTV_GetArchivingState: %s\n", \u26033));
                break;
            }
            case Starting: 
            case Stopping: {
                break;
            }
            case FindingIngestServer: 
            case Authenticating: 
            case Initialized: 
            case Uninitialized: 
            case IngestTesting: {
                break;
            }
            case Paused: 
            case Broadcasting: {
                this.func_152835_I();
                break;
            }
        }
    }

    protected void func_152835_I() {
        long l = System.nanoTime();
        \u2603 = (l - this.field_152890_z) / 1000000000L;
        if (\u2603 < 30L) {
            return;
        }
        this.field_152890_z = l;
        ErrorCode \u26032 = this.theStream.getStreamInfo(this.authenticationToken, this.field_152880_p);
        if (ErrorCode.failed((ErrorCode)\u26032)) {
            String string = ErrorCode.getString((ErrorCode)\u26032);
            this.logError(String.format("Error in TTV_GetStreamInfo: %s", string));
        }
    }

    public IngestServerTester func_152838_J() {
        if (!this.isReadyToBroadcast() || this.ingestList == null) {
            return null;
        }
        if (this.isIngestTesting()) {
            return null;
        }
        this.ingestServTester = new IngestServerTester(this.theStream, this.ingestList);
        this.ingestServTester.func_176004_j();
        this.func_152827_a(BroadcastState.IngestTesting);
        return this.ingestServTester;
    }

    protected boolean func_152823_L() {
        for (int i = 0; i < 3; ++i) {
            FrameBuffer frameBuffer = this.theStream.allocateFrameBuffer(this.videoParamaters.outputWidth * this.videoParamaters.outputHeight * 4);
            if (!frameBuffer.getIsValid()) {
                this.logError(String.format("Error while allocating frame buffer", new Object[0]));
                return false;
            }
            this.field_152874_j.add(frameBuffer);
            this.field_152875_k.add(frameBuffer);
        }
        return true;
    }

    protected void func_152831_M() {
        for (int i = 0; i < this.field_152874_j.size(); ++i) {
            FrameBuffer frameBuffer = this.field_152874_j.get(i);
            frameBuffer.free();
        }
        this.field_152875_k.clear();
        this.field_152874_j.clear();
    }

    public FrameBuffer func_152822_N() {
        if (this.field_152875_k.size() == 0) {
            this.logError(String.format("Out of free buffers, this should never happen", new Object[0]));
            return null;
        }
        FrameBuffer frameBuffer = this.field_152875_k.get(this.field_152875_k.size() - 1);
        this.field_152875_k.remove(this.field_152875_k.size() - 1);
        return frameBuffer;
    }

    public void captureFramebuffer(FrameBuffer frameBuffer) {
        try {
            this.theStream.captureFrameBuffer_ReadPixels(frameBuffer);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Trying to submit a frame to Twitch");
            CrashReportCategory \u26032 = crashReport.makeCategory("Broadcast State");
            \u26032.addCrashSection("Last reported errors", Arrays.toString(field_152862_C.func_152756_c()));
            \u26032.addCrashSection("Buffer", frameBuffer);
            \u26032.addCrashSection("Free buffer count", this.field_152875_k.size());
            \u26032.addCrashSection("Capture buffer count", this.field_152874_j.size());
            throw new ReportedException(crashReport);
        }
    }

    public ErrorCode submitStreamFrame(FrameBuffer frameBuffer) {
        if (this.isBroadcastPaused()) {
            this.func_152854_G();
        } else if (!this.isBroadcasting()) {
            return ErrorCode.TTV_EC_STREAM_NOT_STARTED;
        }
        ErrorCode errorCode = this.theStream.submitVideoFrame(frameBuffer);
        if (errorCode != ErrorCode.TTV_EC_SUCCESS) {
            String string = ErrorCode.getString((ErrorCode)errorCode);
            if (ErrorCode.succeeded((ErrorCode)errorCode)) {
                this.logWarning(String.format("Warning in SubmitTexturePointer: %s\n", string));
            } else {
                this.logError(String.format("Error in SubmitTexturePointer: %s\n", string));
                this.stopBroadcasting();
            }
            if (this.broadcastListener != null) {
                this.broadcastListener.func_152893_b(errorCode);
            }
        }
        return errorCode;
    }

    protected boolean func_152853_a(ErrorCode errorCode) {
        if (ErrorCode.failed((ErrorCode)errorCode)) {
            this.logError(ErrorCode.getString((ErrorCode)errorCode));
            return false;
        }
        return true;
    }

    protected void logError(String string) {
        this.lastError = string;
        field_152862_C.func_152757_a("<Error> " + string);
        logger.error(TwitchStream.STREAM_MARKER, "[Broadcast controller] {}", new Object[]{string});
    }

    protected void logWarning(String string) {
        field_152862_C.func_152757_a("<Warning> " + string);
        logger.warn(TwitchStream.STREAM_MARKER, "[Broadcast controller] {}", new Object[]{string});
    }

    public static interface BroadcastListener {
        public void func_152900_a(ErrorCode var1, AuthToken var2);

        public void func_152897_a(ErrorCode var1);

        public void func_152898_a(ErrorCode var1, GameInfo[] var2);

        public void func_152891_a(BroadcastState var1);

        public void func_152895_a();

        public void func_152894_a(StreamInfo var1);

        public void func_152896_a(IngestList var1);

        public void func_152893_b(ErrorCode var1);

        public void func_152899_b();

        public void func_152901_c();

        public void func_152892_c(ErrorCode var1);
    }

    public static enum BroadcastState {
        Uninitialized,
        Initialized,
        Authenticating,
        Authenticated,
        LoggingIn,
        LoggedIn,
        FindingIngestServer,
        ReceivedIngestServers,
        ReadyToBroadcast,
        Starting,
        Broadcasting,
        Stopping,
        Paused,
        IngestTesting;

    }
}

