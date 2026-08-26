package dev.vonrommel.org.mod.service;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import dev.vonrommel.org.model.Entrance;

/**
 * 客户端节点实时 TCP 延迟探测与网络质量评测服务。
 * 异步向各节点服务器发起轻量 TCP 连接测量往返时延 (RTT / Ping)，完全避免阻塞游戏渲染主线程。
 */
public final class NodePingService {
    private static final NodePingService INSTANCE = new NodePingService();

    private final Map<String, Long> pingCache = new ConcurrentHashMap<String, Long>();
    private final Map<String, Boolean> pingingMap = new ConcurrentHashMap<String, Boolean>();

    private final ExecutorService pingExecutor = Executors.newFixedThreadPool(6, new ThreadFactory() {
        private int count = 0;

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "FisProxy-PingWorker-" + (++count));
            t.setDaemon(true);
            return t;
        }
    });

    private NodePingService() {
    }

    public static NodePingService getInstance() {
        return INSTANCE;
    }

    /**
     * 获取指定节点的实时 Ping (毫秒)。
     *
     * @return 毫秒值，若尚未测出返回 -1，若超时/离线返回 -2
     */
    public Long getPing(String fullAddress) {
        if (fullAddress == null) {
            return -1L;
        }
        Long val = pingCache.get(fullAddress);
        return val != null ? val : -1L;
    }

    public boolean isPinging(String fullAddress) {
        if (fullAddress == null) {
            return false;
        }
        Boolean b = pingingMap.get(fullAddress);
        return b != null && b;
    }

    /**
     * 异步探测所有节点延迟。
     */
    public void pingAll(List<Entrance> entrances) {
        if (entrances == null || entrances.isEmpty()) {
            return;
        }
        for (final Entrance entrance : entrances) {
            if (entrance == null) {
                continue;
            }
            final String addr = entrance.fullAddress();
            final String host = entrance.hostOnly();
            final int port = entrance.port();
            if (host.isEmpty()) {
                continue;
            }

            pingingMap.put(addr, true);
            pingExecutor.submit(new Runnable() {
                @Override
                public void run() {
                    Socket socket = null;
                    try {
                        long start = System.currentTimeMillis();
                        socket = new Socket();
                        socket.setTcpNoDelay(true);
                        socket.connect(new InetSocketAddress(host, port), 2000);
                        long ping = System.currentTimeMillis() - start;
                        pingCache.put(addr, ping);
                    } catch (Exception e) {
                        pingCache.put(addr, -2L);
                    } finally {
                        pingingMap.remove(addr);
                        if (socket != null) {
                            try {
                                socket.close();
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            });
        }
    }

    /**
     * 清理延迟缓存。
     */
    public void clear() {
        pingCache.clear();
        pingingMap.clear();
    }
}
