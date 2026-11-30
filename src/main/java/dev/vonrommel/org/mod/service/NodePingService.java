package dev.vonrommel.org.mod.service;

import dev.vonrommel.org.model.Entrance;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Offline node status service. */
public final class NodePingService {
    private static final NodePingService INSTANCE = new NodePingService();
    private final Map<String, Long> pingCache = new ConcurrentHashMap<String, Long>();
    private NodePingService() {}
    public static NodePingService getInstance() { return INSTANCE; }
    public Long getPing(String fullAddress) { return fullAddress == null ? -1L : -2L; }
    public boolean isPinging(String fullAddress) { return false; }
    public void pingAll(List<Entrance> entrances) {}
    public void clear() { pingCache.clear(); }
}
