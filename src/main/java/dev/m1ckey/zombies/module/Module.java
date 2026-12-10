package dev.m1ckey.zombies.module;

import com.google.gson.JsonObject;
import dev.m1ckey.zombies.event.Event;
import dev.m1ckey.zombies.event.EventBus;
import dev.m1ckey.zombies.event.Listener;
import dev.m1ckey.zombies.event.Subscription;
import dev.m1ckey.zombies.setting.Setting;
import dev.m1ckey.zombies.setting.SettingOwner;
import dev.m1ckey.zombies.setting.SettingScanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for client modules.
 *
 * <p>The important change over the legacy {@code Module} is the <b>subscription lifecycle</b>: an
 * enabled module is subscribed to the bus, a disabled module is not. The audit found every module
 * was registered at startup regardless of state, so disabled modules still ran handlers that scanned
 * the world (Phase 0, finding M-1 / E-1).</p>
 *
 * <p>Scheduling and thread contract are unchanged: handlers run on whatever thread the producer
 * dispatches from, and gameplay state must only be touched on the client thread.</p>
 */
public abstract class Module implements SettingOwner {

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<Setting<?>>();
    private final List<Subscription> extraSubscriptions = new ArrayList<Subscription>();

    private EventBus bus;
    private boolean enabled;
    private boolean hidden;
    private boolean hold;
    private int key;

    protected Module(String name, String description, Category category) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("module name must not be blank");
        }
        this.name = name;
        this.description = description == null ? "" : description;
        this.category = category;
    }

    // ------------------------------------------------------------------ identity

    /** Display name; this is also the module's config key and must stay stable. */
    public final String name() {
        return this.name;
    }

    public final String description() {
        return this.description;
    }

    public final Category category() {
        return this.category;
    }

    @Override
    public final String settingOwnerName() {
        return this.name;
    }

    // ------------------------------------------------------------------ state

    public final boolean isEnabled() {
        return this.enabled;
    }

    public final boolean isHidden() {
        return this.hidden;
    }

    public final boolean isHold() {
        return this.hold;
    }

    public final int key() {
        return this.key;
    }

    public final void setKey(int key) {
        this.key = key;
    }

    public final void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public final void setHold(boolean hold) {
        this.hold = hold;
    }

    /** Binds the module to a bus. Called once by {@link ModuleManager#register}. */
    public final void attach(EventBus bus) {
        this.bus = bus;
        if (this.enabled && this.bus != null) {
            this.bus.subscribe(this);
        }
    }

    /**
     * Enables or disables the module, which subscribes or unsubscribes its listeners.
     *
     * @return true when the state changed
     */
    public final boolean setEnabled(boolean enabled) {
        if (this.enabled == enabled) {
            return false;
        }
        this.enabled = enabled;
        if (enabled) {
            if (this.bus != null) {
                this.bus.subscribe(this);
            }
            this.onEnable();
        } else {
            if (this.bus != null) {
                this.bus.unsubscribeAll(this);
            }
            this.closeExtraSubscriptions();
            this.onDisable();
        }
        return true;
    }

    /** Convenience for keybinds. */
    public final boolean toggle() {
        return this.setEnabled(!this.enabled);
    }

    /** Called after the module became enabled and subscribed. */
    protected void onEnable() {
    }

    /** Called after the module became disabled and unsubscribed. */
    protected void onDisable() {
    }

    @Override
    public void onSettingChanged(String settingName) {
    }

    // ------------------------------------------------------------------ settings

    /** Registers a setting field. Call from the subclass constructor. */
    protected final <S extends Setting<?>> S setting(S setting) {
        setting.bindOwner(this);
        this.settings.add(setting);
        return setting;
    }

    /** Discovers settings declared as fields (alternative to explicit {@link #setting}). */
    protected final void scanSettings() {
        for (Setting<?> setting : SettingScanner.scan(this)) {
            if (!this.settings.contains(setting)) {
                this.settings.add(setting);
            }
        }
    }

    public final List<Setting<?>> settings() {
        return Collections.unmodifiableList(this.settings);
    }

    /**
     * Registers a non-annotation listener tied to this module's lifecycle.
     *
     * <p>Used by modules that prefer lambdas over {@code @Subscribe} methods; the subscription is
     * closed automatically when the module is disabled.</p>
     */
    protected final <E extends Event> void listen(Class<E> eventType, byte priority, Listener listener) {
        if (this.bus == null) {
            throw new IllegalStateException("module '" + this.name + "' is not attached to a bus");
        }
        this.extraSubscriptions.add(this.bus.subscribe(eventType, priority, listener));
    }

    private void closeExtraSubscriptions() {
        for (int i = this.extraSubscriptions.size() - 1; i >= 0; i--) {
            this.extraSubscriptions.remove(i).close();
        }
    }

    // ------------------------------------------------------------------ configuration

    /**
     * Writes this module's config block: {@code toggled/key/hidden/hold} plus every setting.
     *
     * <p>Keys are byte-compatible with the legacy format so an existing config loads unchanged.</p>
     */
    public final void writeConfig(JsonObject target) {
        target.addProperty("toggled", this.enabled);
        target.addProperty("key", this.key);
        target.addProperty("hidden", this.hidden);
        target.addProperty("hold", this.hold);
        Setting.writeAll(this.settings, target);
    }

    /**
     * Reads this module's config block. Enabling is applied through {@link #setEnabled} so the
     * subscription lifecycle stays correct even while loading.
     *
     * @return number of settings applied
     */
    public final int readConfig(JsonObject source) {
        int applied = Setting.readAll(this.settings, source);
        if (source.has("key") && source.get("key").isJsonPrimitive()) {
            this.key = source.get("key").getAsInt();
        }
        if (source.has("hidden") && source.get("hidden").isJsonPrimitive()) {
            this.hidden = source.get("hidden").getAsBoolean();
        }
        if (source.has("hold") && source.get("hold").isJsonPrimitive()) {
            this.hold = source.get("hold").getAsBoolean();
        }
        if (source.has("toggled") && source.get("toggled").isJsonPrimitive()) {
            this.setEnabled(source.get("toggled").getAsBoolean());
        }
        return applied;
    }

    @Override
    public String toString() {
        return this.category + "/" + this.name + (this.enabled ? " [on]" : " [off]");
    }
}
