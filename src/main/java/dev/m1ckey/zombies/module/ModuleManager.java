package dev.m1ckey.zombies.module;

import dev.m1ckey.zombies.event.EventBus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Registry for {@link Module}s.
 *
 * <p>Responsibilities: registration, lookup by class or by (stable) name, category queries, and
 * keybind dispatch. It is deliberately free of Minecraft types so it can be unit-tested; the bridge
 * that reads Minecraft input calls {@link #handleKey(int, boolean)}.</p>
 *
 * <p>Default states are explicit, not implicit: {@link #register(Module, boolean)} records the
 * default so config loading and "reset to defaults" cannot drift apart (the legacy client had no
 * such record and default-on modules skipped their enable hook entirely).</p>
 */
public final class ModuleManager {

    private final EventBus bus;
    private final List<Module> modules = new ArrayList<Module>();
    private final Map<Class<?>, Module> byClass = new LinkedHashMap<Class<?>, Module>();
    private final Map<String, Module> byName = new LinkedHashMap<String, Module>();
    private final Map<Class<?>, Boolean> defaults = new LinkedHashMap<Class<?>, Boolean>();

    public ModuleManager(EventBus bus) {
        this.bus = bus;
    }

    /** Registers a module with its default enabled state. */
    public <T extends Module> T register(T module, boolean enabledByDefault) {
        if (module == null) {
            throw new IllegalArgumentException("module == null");
        }
        String key = module.name().toLowerCase(Locale.ROOT);
        if (this.byName.containsKey(key)) {
            throw new IllegalStateException("duplicate module name: " + module.name());
        }
        if (this.byClass.containsKey(module.getClass())) {
            throw new IllegalStateException("duplicate module class: " + module.getClass().getName());
        }
        module.attach(this.bus);
        this.modules.add(module);
        this.byClass.put(module.getClass(), module);
        this.byName.put(key, module);
        this.defaults.put(module.getClass(), enabledByDefault);
        if (enabledByDefault) {
            module.setEnabled(true);
        }
        return module;
    }

    public Module get(Class<?> type) {
        return this.byClass.get(type);
    }

    public Module get(String name) {
        return name == null ? null : this.byName.get(name.toLowerCase(Locale.ROOT));
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getAs(Class<T> type) {
        return (T) this.byClass.get(type);
    }

    public List<Module> modules() {
        return Collections.unmodifiableList(this.modules);
    }

    public List<Module> byCategory(Category category) {
        List<Module> matching = new ArrayList<Module>();
        for (int i = 0; i < this.modules.size(); i++) {
            Module module = this.modules.get(i);
            if (module.category() == category) {
                matching.add(module);
            }
        }
        return matching;
    }

    public boolean defaultEnabled(Class<?> type) {
        Boolean value = this.defaults.get(type);
        return value != null && value;
    }

    public int size() {
        return this.modules.size();
    }

    public EventBus bus() {
        return this.bus;
    }

    /**
     * Keybind dispatch.
     *
     * @param key     the pressed/released key code
     * @param pressed true on press, false on release
     * @return the module whose state changed, or null
     */
    public Module handleKey(int key, boolean pressed) {
        if (key == 0) {
            return null;
        }
        for (int i = 0; i < this.modules.size(); i++) {
            Module module = this.modules.get(i);
            if (module.key() != key) {
                continue;
            }
            if (module.isHold()) {
                module.setEnabled(pressed);
                return module;
            }
            if (pressed) {
                module.toggle();
                return module;
            }
        }
        return null;
    }

    /** Restores every module's default enabled state. */
    public void resetEnabledStates() {
        for (int i = 0; i < this.modules.size(); i++) {
            Module module = this.modules.get(i);
            module.setEnabled(this.defaultEnabled(module.getClass()));
        }
    }

    /** Disables every module (used on shutdown / disconnect). */
    public void disableAll() {
        for (int i = 0; i < this.modules.size(); i++) {
            this.modules.get(i).setEnabled(false);
        }
    }
}
