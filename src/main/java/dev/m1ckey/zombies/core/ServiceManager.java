package dev.m1ckey.zombies.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ordered registry of {@link Service}s.
 *
 * <p>One failing service is reported and skipped; it never prevents the others from starting.
 * Stop runs in reverse order and is also individually guarded.</p>
 */
public final class ServiceManager {

    private final List<Service> services = new ArrayList<Service>();
    private final Map<String, Service> byName = new LinkedHashMap<String, Service>();
    private final String logPrefix;
    private boolean started;

    public ServiceManager() {
        this("[services]");
    }

    public ServiceManager(String logPrefix) {
        this.logPrefix = logPrefix;
    }

    /** Registers a service. Duplicate names are rejected (the second registration is ignored). */
    public <T extends Service> T register(T service) {
        if (service == null) {
            throw new IllegalArgumentException("service == null");
        }
        if (this.byName.containsKey(service.name())) {
            System.err.println(this.logPrefix + " duplicate service name: " + service.name());
            return service;
        }
        this.byName.put(service.name(), service);
        this.services.add(service);
        Collections.sort(this.services, (left, right) -> Byte.compare(left.order(), right.order()));
        return service;
    }

    /** Initialises then starts every registered service, in order. */
    public void startAll(ClientContext context) {
        if (this.started) {
            return;
        }
        for (int i = 0; i < this.services.size(); i++) {
            Service service = this.services.get(i);
            try {
                service.init(context);
            } catch (Throwable problem) {
                this.report("init", service, problem);
            }
        }
        for (int i = 0; i < this.services.size(); i++) {
            Service service = this.services.get(i);
            try {
                service.start();
            } catch (Throwable problem) {
                this.report("start", service, problem);
            }
        }
        this.started = true;
        System.out.println(this.logPrefix + " started " + this.services.size() + " services");
    }

    /** Stops every service in reverse order. Idempotent. */
    public void stopAll() {
        if (!this.started) {
            return;
        }
        this.started = false;
        for (int i = this.services.size() - 1; i >= 0; i--) {
            Service service = this.services.get(i);
            try {
                service.stop();
            } catch (Throwable problem) {
                this.report("stop", service, problem);
            }
        }
    }

    public boolean isStarted() {
        return this.started;
    }

    public List<Service> services() {
        return Collections.unmodifiableList(this.services);
    }

    public Service get(String name) {
        return this.byName.get(name);
    }

    @SuppressWarnings("unchecked")
    public <T extends Service> T get(Class<T> type) {
        for (int i = 0; i < this.services.size(); i++) {
            Service service = this.services.get(i);
            if (type.isInstance(service)) {
                return (T) service;
            }
        }
        return null;
    }

    private void report(String phase, Service service, Throwable problem) {
        System.err.println(this.logPrefix + " service '" + service.name() + "' failed to " + phase
                + ": " + problem);
        problem.printStackTrace();
    }
}
