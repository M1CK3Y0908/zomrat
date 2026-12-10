package dev.m1ckey.zombies.module;

import dev.m1ckey.zombies.setting.Setting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * {@link ModuleCatalog} over the new {@code module.Module} framework.
 *
 * <p>This is the second implementation of the same interface. Its purpose is to make the catalog claim
 * testable: the UI code must behave identically whether it is looking at a legacy module (during the
 * migration) or a new-style module (after it). {@code ModuleCatalogContractTest} runs one contract against
 * both implementations.</p>
 *
 * <p>Built from the registry at construction time: modules are registered during bootstrap, before any
 * menu can open.</p>
 */
public final class ModuleManagerCatalog implements ModuleCatalog {

    private final List<CatalogModule> modules = new ArrayList<CatalogModule>();
    private final List<CatalogModule> modulesView;

    public ModuleManagerCatalog(ModuleManager manager) {
        if (manager != null) {
            List<Module> registered = manager.modules();
            for (int i = 0; i < registered.size(); i++) {
                this.modules.add(new ManagedEntry(registered.get(i)));
            }
        }
        this.modulesView = Collections.unmodifiableList(this.modules);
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

    private static final class ManagedEntry implements CatalogModule {
        private final Module module;
        private final List<CatalogSetting> settings;
        private final List<CatalogSetting> settingsView;

        ManagedEntry(Module module) {
            this.module = module;
            List<CatalogSetting> built = new ArrayList<CatalogSetting>();
            List<Setting<?>> declared = module.settings();
            for (int i = 0; i < declared.size(); i++) {
                built.add(new ManagedSettingView(declared.get(i)));
            }
            this.settings = built;
            this.settingsView = Collections.unmodifiableList(built);
        }

        @Override
        public String name() {
            return this.module.name();
        }

        @Override
        public String label() {
            return this.module.name();
        }

        @Override
        public String description() {
            return this.module.description();
        }

        @Override
        public Category category() {
            return this.module.category();
        }

        @Override
        public boolean enabled() {
            return this.module.isEnabled();
        }

        @Override
        public int key() {
            return this.module.key();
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
            return this.module.toggle();
        }

        @Override
        public boolean setEnabled(boolean enabled) {
            return this.module.setEnabled(enabled);
        }
    }

    private static final class ManagedSettingView implements CatalogSetting {
        private final Setting<?> setting;
        private final SettingKind kind;

        ManagedSettingView(Setting<?> setting) {
            this.setting = setting;
            this.kind = kindOf(setting);
        }

        private static SettingKind kindOf(Setting<?> setting) {
            if (setting instanceof Setting.Bool) {
                return SettingKind.BOOLEAN;
            }
            if (setting instanceof Setting.Int) {
                return SettingKind.INT;
            }
            if (setting instanceof Setting.Float) {
                return SettingKind.FLOAT;
            }
            if (setting instanceof Setting.Percent) {
                return SettingKind.PERCENT;
            }
            if (setting instanceof Setting.Mode) {
                return SettingKind.MODE;
            }
            if (setting instanceof Setting.Color) {
                return SettingKind.COLOR;
            }
            return SettingKind.TEXT;
        }

        @Override
        public String name() {
            return this.setting.name();
        }

        @Override
        public String label() {
            return this.setting.name();
        }

        @Override
        public SettingKind kind() {
            return this.kind;
        }

        @Override
        public String valueText() {
            switch (this.kind) {
                case BOOLEAN:
                    return Boolean.toString(((Setting.Bool) this.setting).get());
                case INT:
                    return Integer.toString(((Setting.Int) this.setting).get());
                case FLOAT:
                    return Float.toString(((Setting.Float) this.setting).get());
                case PERCENT:
                    return ((Setting.Percent) this.setting).get() + "%";
                case MODE:
                    return ((Setting.Mode) this.setting).currentName();
                case COLOR:
                    return String.format("%06X", ((Setting.Color) this.setting).get() & 0xFFFFFF);
                default:
                    return String.valueOf(this.setting.get());
            }
        }

        @Override
        public String prompt() {
            switch (this.kind) {
                case BOOLEAN:
                    return "true/false";
                case INT:
                    return ((Setting.Int) this.setting).min() + "-" + ((Setting.Int) this.setting).max();
                case FLOAT:
                    return ((Setting.Float) this.setting).min() + "-" + ((Setting.Float) this.setting).max();
                case PERCENT:
                    return "0-100";
                case MODE:
                    return join(((Setting.Mode) this.setting).modes());
                case COLOR:
                    return "%06X";
                default:
                    return "";
            }
        }

        private static String join(String[] values) {
            StringBuilder text = new StringBuilder();
            for (int i = 0; i < values.length; i++) {
                if (i > 0) {
                    text.append(", ");
                }
                text.append(values[i]);
            }
            return text.toString();
        }

        @Override
        public List<String> modes() {
            if (this.kind != SettingKind.MODE) {
                return Collections.emptyList();
            }
            return Collections.unmodifiableList(Arrays.asList(((Setting.Mode) this.setting).modes()));
        }

        @Override
        public float minimum() {
            if (this.kind == SettingKind.INT) {
                return ((Setting.Int) this.setting).min();
            }
            if (this.kind == SettingKind.FLOAT) {
                return ((Setting.Float) this.setting).min();
            }
            if (this.kind == SettingKind.PERCENT) {
                return 0;
            }
            return Float.NaN;
        }

        @Override
        public float maximum() {
            if (this.kind == SettingKind.INT) {
                return ((Setting.Int) this.setting).max();
            }
            if (this.kind == SettingKind.FLOAT) {
                return ((Setting.Float) this.setting).max();
            }
            if (this.kind == SettingKind.PERCENT) {
                return 100;
            }
            return Float.NaN;
        }

        @Override
        public boolean visible() {
            return this.setting.isVisible();
        }

        @Override
        public boolean setText(String text) {
            if (text == null) {
                return false;
            }
            try {
                switch (this.kind) {
                    case BOOLEAN:
                        return ((Setting.Bool) this.setting).set(Boolean.parseBoolean(text));
                    case INT:
                        return ((Setting.Int) this.setting).set(Integer.parseInt(text.trim()));
                    case FLOAT:
                        return ((Setting.Float) this.setting).set(Float.parseFloat(text.trim()));
                    case PERCENT:
                        return ((Setting.Percent) this.setting).set(Integer.parseInt(text.trim()));
                    case MODE:
                        return ((Setting.Mode) this.setting).setByName(text.trim());
                    case COLOR:
                        return ((Setting.Color) this.setting)
                                .set((int) Long.parseLong(text.trim().replace("#", ""), 16));
                    default:
                        return ((Setting.Text) this.setting).set(text);
                }
            } catch (NumberFormatException invalid) {
                return false;
            }
        }
    }
}
