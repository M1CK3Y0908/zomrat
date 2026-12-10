package dev.m1ckey.zombies.module;

import dev.m1ckey.zombies.util.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * {@link ModuleCatalog} over the <b>legacy</b> module registry.
 *
 * <p>Purpose (roadmap amendment, Phase 5b): let the UI be migrated to the catalog abstraction before the
 * modules themselves are replaced. The UI then talks to {@link CatalogModule}/
 * {@link CatalogSetting} and stops reaching into {@code Zomrat.moduleManager.modules} and
 * {@code Property} objects, which is the prerequisite for deleting the legacy framework in Phase 7.</p>
 *
 * <p>Everything is a live view: modules and settings are not snapshotted, so the UI always renders current
 * state, and the setting list is built once per module (never per frame).</p>
 */
public final class LegacyModuleCatalog implements ModuleCatalog {

    private final List<CatalogModule> modules = new ArrayList<CatalogModule>();
    private final List<CatalogModule> modulesView;

    private LegacyModuleCatalog(Collection<zomrat.clientother.module.Module> legacyModules,
                                zomrat.clientother.property.PropertyManager properties,
                                Function<zomrat.clientother.module.Module, Category> categorizer) {
        if (legacyModules != null) {
            for (zomrat.clientother.module.Module module : legacyModules) {
                if (module == null) {
                    continue;
                }
                Category category = categorizer == null
                        ? LegacyCategories.categoryOf(module.getName())
                        : categorizer.apply(module);
                this.modules.add(new LegacyEntry(module, properties,
                        category == null ? Category.MISC : category));
            }
        }
        // Built once: the UI polls this every frame while a page is open.
        this.modulesView = Collections.unmodifiableList(this.modules);
    }

    public static LegacyModuleCatalog of(Collection<zomrat.clientother.module.Module> legacyModules,
                                         zomrat.clientother.property.PropertyManager properties) {
        return new LegacyModuleCatalog(legacyModules, properties, null);
    }

    /** Test seam: lets a caller decide categories (used to verify the adapter without the full map). */
    public static LegacyModuleCatalog of(Collection<zomrat.clientother.module.Module> legacyModules,
                                         zomrat.clientother.property.PropertyManager properties,
                                         Function<zomrat.clientother.module.Module, Category> categorizer) {
        return new LegacyModuleCatalog(legacyModules, properties, categorizer);
    }

    @Override
    public List<CatalogModule> modules() {
        return this.modulesView;
    }

    @Override
    public List<CatalogModule> byCategory(Category category) {
        List<CatalogModule> matching = new ArrayList<CatalogModule>();
        for (int i = 0; i < this.modules.size(); i++) {
            CatalogModule module = this.modules.get(i);
            if (module.category() == category) {
                matching.add(module);
            }
        }
        return matching;
    }

    @Override
    public CatalogModule byName(String name) {
        if (name == null) {
            return null;
        }
        String needle = name.toLowerCase(Locale.ROOT);
        for (int i = 0; i < this.modules.size(); i++) {
            CatalogModule module = this.modules.get(i);
            if (module.name().toLowerCase(Locale.ROOT).equals(needle)) {
                return module;
            }
        }
        return null;
    }

    @Override
    public boolean setEnabled(String name, boolean enabled) {
        CatalogModule module = this.byName(name);
        if (module == null) {
            return false;
        }
        module.setEnabled(enabled);
        return true;
    }

    // ------------------------------------------------------------------ adapter types

    private static final class LegacyEntry implements CatalogModule {
        private final zomrat.clientother.module.Module module;
        private final Category category;
        private final List<CatalogSetting> settings;
        private final List<CatalogSetting> settingsView;

        LegacyEntry(zomrat.clientother.module.Module module,
                    zomrat.clientother.property.PropertyManager properties, Category category) {
            this.module = module;
            this.category = category;
            this.settings = buildSettings(module, properties);
            this.settingsView = Collections.unmodifiableList(this.settings);
        }

        private static List<CatalogSetting> buildSettings(zomrat.clientother.module.Module module,
                                                          zomrat.clientother.property.PropertyManager properties) {
            List<CatalogSetting> views = new ArrayList<CatalogSetting>();
            if (properties == null) {
                return views;
            }
            ArrayList<zomrat.clientother.property.Property<?>> declared = properties.properties.get(module.getClass());
            if (declared == null) {
                return views;
            }
            for (int i = 0; i < declared.size(); i++) {
                views.add(new LegacySettingView(declared.get(i)));
            }
            return views;
        }

        @Override
        public String name() {
            return this.module.getName();
        }

        @Override
        public String label() {
            return this.module.getName();
        }

        @Override
        public String description() {
            try {
                return this.module.getDescription();
            } catch (Throwable unavailableHeadless) {
                // getDescription() goes through the client's i18n layer; unavailable outside the game.
                return "";
            }
        }

        @Override
        public Category category() {
            return this.category;
        }

        @Override
        public boolean enabled() {
            return this.module.isEnabled();
        }

        @Override
        public int key() {
            return this.module.getKey();
        }

        @Override
        public boolean hidden() {
            return this.module.isHidden();
        }

        @Override
        public boolean hold() {
            return this.module.isHold();
        }

        @Override
        public List<CatalogSetting> settings() {
            return this.settingsView;
        }

        @Override
        public boolean toggle() {
            // Delegates to the legacy toggle so its side effects (click sound, validation gate) are
            // preserved exactly. The UI must not reimplement them.
            return this.module.toggle();
        }

        @Override
        public boolean setEnabled(boolean enabled) {
            this.module.setEnabled(enabled);
            return this.module.isEnabled();
        }
    }

    private static final class LegacySettingView implements CatalogSetting {
        private final zomrat.clientother.property.Property<?> property;
        private final SettingKind kind;
        private final List<String> modes;
        private final float minimum;
        private final float maximum;

        LegacySettingView(zomrat.clientother.property.Property<?> property) {
            this.property = property;
            this.kind = kindOf(property);
            this.modes = this.kind == SettingKind.MODE
                    ? Collections.unmodifiableList(Arrays.asList(
                            ((zomrat.clientother.property.properties.ModeProperty) property).getModes()))
                    : Collections.emptyList();
            this.minimum = numericMinimum(property);
            this.maximum = numericMaximum(property);
        }

        private static SettingKind kindOf(zomrat.clientother.property.Property<?> property) {
            if (property instanceof zomrat.clientother.property.properties.ModeProperty) {
                return SettingKind.MODE;
            }
            if (property instanceof zomrat.clientother.property.properties.BooleanProperty) {
                return SettingKind.BOOLEAN;
            }
            if (property instanceof zomrat.clientother.property.properties.IntProperty) {
                return SettingKind.INT;
            }
            if (property instanceof zomrat.clientother.property.properties.FloatProperty) {
                return SettingKind.FLOAT;
            }
            if (property instanceof zomrat.clientother.property.properties.PercentProperty) {
                return SettingKind.PERCENT;
            }
            if (property instanceof zomrat.clientother.property.properties.ColorProperty) {
                return SettingKind.COLOR;
            }
            if (property instanceof zomrat.clientother.property.properties.BoundsProperty) {
                return SettingKind.BOUNDS;
            }
            return SettingKind.TEXT;
        }

        private static float numericMinimum(zomrat.clientother.property.Property<?> property) {
            if (property instanceof zomrat.clientother.property.properties.IntProperty) {
                return ((zomrat.clientother.property.properties.IntProperty) property).getMinimum();
            }
            if (property instanceof zomrat.clientother.property.properties.FloatProperty) {
                return ((zomrat.clientother.property.properties.FloatProperty) property).getMinimum();
            }
            if (property instanceof zomrat.clientother.property.properties.PercentProperty) {
                return ((zomrat.clientother.property.properties.PercentProperty) property).getMinimum();
            }
            return Float.NaN;
        }

        private static float numericMaximum(zomrat.clientother.property.Property<?> property) {
            if (property instanceof zomrat.clientother.property.properties.IntProperty) {
                return ((zomrat.clientother.property.properties.IntProperty) property).getMaximum();
            }
            if (property instanceof zomrat.clientother.property.properties.FloatProperty) {
                return ((zomrat.clientother.property.properties.FloatProperty) property).getMaximum();
            }
            if (property instanceof zomrat.clientother.property.properties.PercentProperty) {
                return ((zomrat.clientother.property.properties.PercentProperty) property).getMaximum();
            }
            return Float.NaN;
        }

        @Override
        public String name() {
            return this.property.getName();
        }

        @Override
        public String label() {
            return this.property.getName();
        }

        @Override
        public SettingKind kind() {
            return this.kind;
        }

        @Override
        public String valueText() {
            try {
                return Text.stripDisplay(this.property.formatValue());
            } catch (Throwable unavailableHeadless) {
                return "";
            }
        }

        @Override
        public String prompt() {
            try {
                return this.property.getValuePrompt();
            } catch (Throwable unavailableHeadless) {
                return "";
            }
        }

        @Override
        public List<String> modes() {
            return this.modes;
        }

        @Override
        public float minimum() {
            return this.minimum;
        }

        @Override
        public float maximum() {
            return this.maximum;
        }

        @Override
        public boolean visible() {
            try {
                return this.property.isVisible();
            } catch (Throwable unavailableHeadless) {
                return true;
            }
        }

        @Override
        public boolean setText(String text) {
            try {
                return this.property.parseString(text);
            } catch (RuntimeException invalid) {
                // NumberFormatException et al: invalid input must never propagate into the UI loop.
                return false;
            }
        }
    }
}
