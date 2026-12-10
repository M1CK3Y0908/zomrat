package dev.vonrommel.org.mod.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;
import dev.vonrommel.org.Client;
import dev.vonrommel.org.exception.AuthException;
import dev.vonrommel.org.exception.ConflictException;
import dev.vonrommel.org.exception.FisProxyException;
import dev.vonrommel.org.exception.OperationFailedException;
import dev.vonrommel.org.exception.OperationTimeoutException;
import dev.vonrommel.org.exception.TransportException;
import dev.vonrommel.org.model.Entrance;
import dev.vonrommel.org.model.Operation;
import dev.vonrommel.org.model.SessionStatus;
import dev.vonrommel.org.model.StopResult;
import dev.vonrommel.org.model.UserProfile;
import dev.vonrommel.org.mod.config.FisProxyConfig;
import dev.vonrommel.org.options.ChangeIpOptions;
import dev.vonrommel.org.options.StartOptions;
import net.minecraft.client.resources.I18n;

/**
 * FisProxy 核心业务状态管理器。
 * 维护全局单例、后台异步调度线程池、当前会话状态、可用服务及节点列表。
 */
public class FisProxyManager {
    private static final FisProxyManager INSTANCE = new FisProxyManager();

    private final ExecutorService executor = Executors.newCachedThreadPool(new ThreadFactory() {
        private int count = 0;
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "FisProxy-Worker-" + (++count));
            t.setDaemon(true);
            return t;
        }
    });

    private Client client;
    private UserProfile userProfile;
    private SessionStatus sessionStatus;
    private List<Map<String, Object>> availableServices = Collections.emptyList();
    private List<Entrance> entrances = Collections.emptyList();

    private volatile boolean isStarting = false;
    private volatile boolean isStopping = false;
    private volatile boolean isChangingIp = false;
    private volatile boolean isRefreshing = false;

    private String statusKey = "fisproxy.info.idle";
    private Object[] statusArgs = new Object[0];
    private String statusMessage = "";
    private String lastErrorMessage = "";

    private FisProxyManager() {
        String token = FisProxyConfig.getInstance().getApiToken();
        if (token != null && !token.trim().isEmpty()) {
            try {
                this.client = new Client(token.trim());
            } catch (Exception ignored) {
            }
        }
    }

    public static FisProxyManager getInstance() {
        return INSTANCE;
    }

    public synchronized Client getClient() {
        if (this.client == null) {
            String token = FisProxyConfig.getInstance().getApiToken();
            if (token != null && !token.trim().isEmpty()) {
                try {
                    this.client = new Client(token.trim());
                } catch (Exception ignored) {
                }
            }
        }
        return client;
    }

    public synchronized boolean hasValidClient() {
        return getClient() != null;
    }

    public synchronized void setApiToken(String token) {
        String cleanToken = token != null ? token.trim() : "";
        if (cleanToken.isEmpty()) {
            if (this.client != null) {
                this.client.close();
            }
            this.client = null;
            this.userProfile = null;
            this.sessionStatus = null;
            return;
        }
        if (this.client != null) {
            this.client.close();
        }
        this.client = new Client(cleanToken);
    }

    public synchronized UserProfile getUserProfile() {
        return userProfile;
    }

    public synchronized SessionStatus getSessionStatus() {
        return sessionStatus;
    }

    public synchronized List<Map<String, Object>> getAvailableServices() {
        return availableServices;
    }

    /**
     * 提取当前加速会话中的用户个人专属前缀识别码 (如: 2dadbad8c)。
     */
    public synchronized String getSessionPrefix() {
        if (sessionStatus == null || !sessionStatus.running()) {
            return "";
        }
        String addr = sessionStatus.address();
        if (addr == null || addr.trim().isEmpty()) {
            return "";
        }
        String clean = addr.trim();
        if (clean.contains(":")) {
            clean = clean.split(":")[0];
        }
        int idx = clean.indexOf('.');
        if (idx > 0) {
            return clean.substring(0, idx);
        }
        return "";
    }

    /**
     * 获取节点列表。在会话接通状态下，自动为所有节点注入用户个人专属前缀。
     * 在会话未运行状态下，返回空列表。
     */
    public synchronized List<Entrance> getEntrances() {
        if (sessionStatus == null || !sessionStatus.running()) {
            return Collections.emptyList();
        }
        if (entrances == null || entrances.isEmpty()) {
            return Collections.emptyList();
        }
        String prefix = getSessionPrefix();
        if (prefix.isEmpty()) {
            return Collections.emptyList();
        }
        List<Entrance> prefixedList = new ArrayList<Entrance>(entrances.size());
        for (Entrance e : entrances) {
            if (e != null) {
                prefixedList.add(e.withSessionPrefix(prefix));
            }
        }
        return Collections.unmodifiableList(prefixedList);
    }

    public synchronized boolean isRunning() {
        return sessionStatus != null && sessionStatus.running();
    }

    public synchronized String getProxyAddress() {
        if (sessionStatus != null && sessionStatus.running()) {
            String addr = sessionStatus.address();
            if (addr != null && !addr.isEmpty()) {
                return addr;
            }
        }
        return FisProxyConfig.getInstance().getLastProxyAddress();
    }

    public boolean isBusy() {
        return isStarting || isStopping || isChangingIp || isRefreshing;
    }

    public boolean isStarting() {
        return isStarting;
    }

    public boolean isStopping() {
        return isStopping;
    }

    public boolean isChangingIp() {
        return isChangingIp;
    }

    public boolean isRefreshing() {
        return isRefreshing;
    }

    public synchronized String getStatusMessage() {
        if (statusKey != null && !statusKey.isEmpty()) {
            try {
                return I18n.format(statusKey, statusArgs);
            } catch (Exception ignored) {
                return statusKey;
            }
        }
        return statusMessage;
    }

    public synchronized void setStatusKey(String key, Object... args) {
        this.statusKey = key;
        this.statusArgs = args != null ? args : new Object[0];
        this.statusMessage = "";
    }

    public synchronized void setStatusMessage(String statusMessage) {
        this.statusKey = "";
        this.statusArgs = new Object[0];
        this.statusMessage = statusMessage;
    }

    public synchronized String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public synchronized void setLastErrorMessage(String lastErrorMessage) {
        this.lastErrorMessage = lastErrorMessage;
    }

    /**
     * 刷新账户资料、会话状态与可用服务及节点列表。
     */
    public void refreshAll(final Runnable onDone, final Consumer<String> onError) {
        if (isRefreshing) {
            return;
        }
        isRefreshing = true;
        setStatusKey("fisproxy.info.refreshing");
        setLastErrorMessage("");

        executor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    Client currentClient = getClient();
                    if (currentClient == null) {
                        String token = FisProxyConfig.getInstance().getApiToken();
                        if (token == null || token.trim().isEmpty()) {
                            throw new IllegalArgumentException(I18n.format("fisproxy.info.no_token"));
                        }
                        currentClient = new Client(token.trim());
                        synchronized (FisProxyManager.this) {
                            client = currentClient;
                        }
                    }

                    UserProfile me = currentClient.me();
                    SessionStatus status = currentClient.status();
                    List<Map<String, Object>> services;
                    try {
                        services = currentClient.services();
                    } catch (Exception e) {
                        services = Collections.emptyList();
                    }

                    List<Entrance> fetchedEntrances = new ArrayList<Entrance>();
                    try {
                        List<Map<String, Object>> rawList = currentClient.entrances();
                        if (rawList != null) {
                            for (Map<String, Object> item : rawList) {
                                fetchedEntrances.add(Entrance.fromMapping(item));
                            }
                        }
                    } catch (Exception ignored) {
                    }

                    if (status.entrances() != null && !status.entrances().isEmpty()) {
                        for (Entrance e : status.entrances()) {
                            boolean exists = false;
                            for (Entrance existing : fetchedEntrances) {
                                if (existing.fullAddress().equalsIgnoreCase(e.fullAddress())) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                fetchedEntrances.add(e);
                            }
                        }
                    }

                    if (status.running() && !status.address().isEmpty()) {
                        boolean exists = false;
                        for (Entrance existing : fetchedEntrances) {
                            if (existing.fullAddress().equalsIgnoreCase(status.address())) {
                                exists = true;
                                break;
                            }
                        }
                        if (!exists) {
                            Entrance active = Entrance.fromAddress(status.address(), "当前会话节点");
                            if (active != null) {
                                fetchedEntrances.add(0, active);
                            }
                        }
                    }

                    if (fetchedEntrances.isEmpty()) {
                        String lastAddr = FisProxyConfig.getInstance().getLastProxyAddress();
                        if (lastAddr != null && !lastAddr.trim().isEmpty()) {
                            Entrance last = Entrance.fromAddress(lastAddr, "上次连接节点");
                            if (last != null) {
                                fetchedEntrances.add(last);
                            }
                        }
                    }

                    synchronized (FisProxyManager.this) {
                        userProfile = me;
                        sessionStatus = status;
                        if (status.running()) {
                            entrances = Collections.unmodifiableList(fetchedEntrances);
                        } else {
                            entrances = Collections.emptyList();
                        }
                        if (services != null) {
                            availableServices = services;
                        }
                        if (status.running() && !status.address().isEmpty()) {
                            FisProxyConfig.getInstance().setLastProxyAddress(status.address());
                            FisProxyConfig.getInstance().save();
                        }
                    }

                    // 异步触发客户端对全部可用节点的真实 TCP Ping 测速
                    NodePingService.getInstance().pingAll(fetchedEntrances);

                    if (status.running() && !status.address().isEmpty()) {
                        setStatusKey("fisproxy.info.running", status.address());
                    } else {
                        setStatusKey("fisproxy.info.idle");
                    }
                    if (onDone != null) {
                        onDone.run();
                    }
                } catch (Exception e) {
                    String msg = extractErrorMessage(e);
                    setLastErrorMessage(msg);
                    setStatusKey("fisproxy.info.refresh_fail", msg);
                    if (onError != null) {
                        onError.accept(msg);
                    }
                } finally {
                    isRefreshing = false;
                }
            }
        });
    }

    /**
     * 启动加速会话并等待接入。
     */
    public void startSession(final String serviceId, final String target, final boolean autoNfa,
                             final Runnable onDone, final Consumer<String> onError) {
        if (isBusy()) {
            return;
        }
        isStarting = true;
        setStatusKey("fisproxy.info.starting");
        setLastErrorMessage("");

        executor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    Client currentClient = getClient();
                    if (currentClient == null) {
                        throw new IllegalArgumentException(I18n.format("fisproxy.info.no_token"));
                    }

                    StartOptions.Builder builder = StartOptions.builder()
                            .serviceId(serviceId)
                            .target(target)
                            .autoNfa(autoNfa)
                            .wait(true);

                    Operation op = currentClient.start(builder.build());
                    SessionStatus status = currentClient.status();

                    List<Entrance> fetchedEntrances = new ArrayList<Entrance>();
                    try {
                        List<Map<String, Object>> rawList = currentClient.entrances();
                        if (rawList != null) {
                            for (Map<String, Object> item : rawList) {
                                fetchedEntrances.add(Entrance.fromMapping(item));
                            }
                        }
                    } catch (Exception ignored) {
                    }

                    if (status.entrances() != null && !status.entrances().isEmpty()) {
                        for (Entrance e : status.entrances()) {
                            boolean exists = false;
                            for (Entrance existing : fetchedEntrances) {
                                if (existing.fullAddress().equalsIgnoreCase(e.fullAddress())) {
                                    exists = true;
                                    break;
                                }
                            }
                            if (!exists) {
                                fetchedEntrances.add(e);
                            }
                        }
                    }

                    if (status.running() && !status.address().isEmpty()) {
                        boolean exists = false;
                        for (Entrance existing : fetchedEntrances) {
                            if (existing.fullAddress().equalsIgnoreCase(status.address())) {
                                exists = true;
                                break;
                            }
                        }
                        if (!exists) {
                            Entrance active = Entrance.fromAddress(status.address(), I18n.format("fisproxy.node.default_region"));
                            if (active != null) {
                                fetchedEntrances.add(0, active);
                            }
                        }
                    }

                    synchronized (FisProxyManager.this) {
                        sessionStatus = status;
                        if (!fetchedEntrances.isEmpty()) {
                            entrances = Collections.unmodifiableList(fetchedEntrances);
                        }
                        if (status.running() && !status.address().isEmpty()) {
                            FisProxyConfig.getInstance().setLastProxyAddress(status.address());
                            FisProxyConfig.getInstance().save();
                        }
                    }

                    if (!fetchedEntrances.isEmpty()) {
                        NodePingService.getInstance().pingAll(fetchedEntrances);
                    }

                    try {
                        UserProfile me = currentClient.me();
                        synchronized (FisProxyManager.this) {
                            userProfile = me;
                        }
                    } catch (Exception ignored) {
                    }

                    setStatusKey("fisproxy.info.running", status.address());
                    if (onDone != null) {
                        onDone.run();
                    }
                } catch (Exception e) {
                    String msg = extractErrorMessage(e);
                    setLastErrorMessage(msg);
                    setStatusKey("fisproxy.info.start_fail", msg);
                    if (onError != null) {
                        onError.accept(msg);
                    }
                } finally {
                    isStarting = false;
                }
            }
        });
    }

    /**
     * 更换出口 IP 并等待路由确认。
     */
    public void changeIp(final Runnable onDone, final Consumer<String> onError) {
        if (isBusy()) {
            return;
        }
        isChangingIp = true;
        setStatusKey("fisproxy.info.changing_ip");
        setLastErrorMessage("");

        executor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    Client currentClient = getClient();
                    if (currentClient == null) {
                        throw new IllegalArgumentException(I18n.format("fisproxy.info.no_token"));
                    }

                    Operation op = currentClient.changeIp(ChangeIpOptions.builder().wait(true).waitRouteAck(true).build());
                    SessionStatus status = currentClient.status();

                    synchronized (FisProxyManager.this) {
                        sessionStatus = status;
                    }

                    setStatusKey("fisproxy.info.change_ip_success");
                    if (onDone != null) {
                        onDone.run();
                    }
                } catch (Exception e) {
                    String msg = extractErrorMessage(e);
                    setLastErrorMessage(msg);
                    setStatusKey("fisproxy.info.change_ip_fail", msg);
                    if (onError != null) {
                        onError.accept(msg);
                    }
                } finally {
                    isChangingIp = false;
                }
            }
        });
    }

    /**
     * 停止计费会话并同步结算。
     */
    public void stopSession(final Consumer<StopResult> onDone, final Consumer<String> onError) {
        if (isBusy()) {
            return;
        }
        isStopping = true;
        setStatusKey("fisproxy.info.stopping");
        setLastErrorMessage("");

        executor.submit(new Runnable() {
            @Override
            public void run() {
                try {
                    Client currentClient = getClient();
                    if (currentClient == null) {
                        throw new IllegalArgumentException(I18n.format("fisproxy.info.no_token"));
                    }

                    StopResult result = currentClient.stop();
                    SessionStatus status = currentClient.status();

                    synchronized (FisProxyManager.this) {
                        sessionStatus = status;
                        entrances = Collections.emptyList();
                    }

                    try {
                        UserProfile me = currentClient.me();
                        synchronized (FisProxyManager.this) {
                            userProfile = me;
                        }
                    } catch (Exception ignored) {
                    }

                    // 自动清理 servers.dat 中由 FisProxy 添加的临时加速条目
                    try {
                        McServerHelper.removeFisProxyServers();
                    } catch (Exception ignored) {
                    }

                    setStatusKey("fisproxy.info.stopped", result.duration(), result.deduction());
                    if (onDone != null) {
                        onDone.accept(result);
                    }
                } catch (Exception e) {
                    String msg = extractErrorMessage(e);
                    setLastErrorMessage(msg);
                    setStatusKey("fisproxy.info.stop_fail", msg);
                    if (onError != null) {
                        onError.accept(msg);
                    }
                } finally {
                    isStopping = false;
                }
            }
        });
    }

    /**
     * 统一异常信息转译。
     */
    public static String extractErrorMessage(Exception e) {
        if (e instanceof AuthException) {
            return I18n.format("fisproxy.err.auth");
        }
        if (e instanceof ConflictException) {
            return I18n.format("fisproxy.err.conflict");
        }
        if (e instanceof OperationFailedException) {
            OperationFailedException ofe = (OperationFailedException) e;
            String msg = ofe.operation() != null ? ofe.operation().message() : null;
            return msg != null ? msg : I18n.format("fisproxy.err.op_failed", "Unknown");
        }
        if (e instanceof OperationTimeoutException) {
            return I18n.format("fisproxy.err.timeout");
        }
        if (e instanceof TransportException) {
            return I18n.format("fisproxy.err.transport");
        }
        if (e instanceof FisProxyException) {
            FisProxyException fpe = (FisProxyException) e;
            String detail = fpe.detail();
            if (detail != null && !detail.isEmpty()) {
                return detail;
            }
            return fpe.getMessage();
        }
        if (e.getMessage() != null && !e.getMessage().isEmpty()) {
            return e.getMessage();
        }
        return e.toString();
    }
}
