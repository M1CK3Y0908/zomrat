package zomrat.clientlua;

import zomrat.clientlua.api.*;
import zomrat.clientlua.engine.LuaEngineFactory;
import zomrat.clientlua.engine.LuaLogger;
import zomrat.clientlua.module.ScriptModule;
import zomrat.clientlua.property.LuaPropertyAdapter;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import org.luaj.vm2.*;
import org.luaj.vm2.lib.VarArgFunction;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class LuaScript {
    private static final ScheduledExecutorService SCHEDULER = Executors.newScheduledThreadPool(2);

    private final File file;
    private String memoryContent;
    private boolean isCloud = false;
    private boolean isUnsigned = false;
    private Long marketItemId;
    private String name;
    private String author = "Unknown";
    private String version = "1.0.0";
    private String description = "No description provided.";
    private boolean enabled = false;
    private boolean hasError = false;
    private String lastError = "";

    private Globals globals;
    private final LuaLogger logger;
    private ScriptModule module;
    private StorageAPI storage;

    private final Map<String, List<LuaFunction>> eventCallbacks = new ConcurrentHashMap<>();
    private final List<Property<?>> properties = new CopyOnWriteArrayList<>();
    private final List<ScheduledFuture<?>> activeTimers = new CopyOnWriteArrayList<>();

    public LuaScript(File file) {
        this.file = file;
        this.memoryContent = null;
        this.isCloud = false;
        this.name = file.getName().replace(".lua", "");
        this.logger = new LuaLogger(this.name);
        this.storage = new StorageAPI(new File(file.getParentFile(), "data"), this.name);
    }

    public LuaScript(String name, String content, boolean isCloud) {
        this.file = null;
        this.name = name;
        this.memoryContent = content;
        this.isCloud = isCloud;
        this.logger = new LuaLogger(this.name);
        File dataDir = new File(net.minecraft.client.Minecraft.getMinecraft().mcDataDir, "zomrat/cloud_data");
        if (!dataDir.exists()) dataDir.mkdirs();
        this.storage = new StorageAPI(dataDir, this.name);
    }

    public File getFile() { return file; }
    public boolean isUnsigned() { return isUnsigned; }
    public void setUnsigned(boolean isUnsigned) { this.isUnsigned = isUnsigned; }
    public boolean isCloud() { return isCloud; }
    public String getMemoryContent() { return memoryContent; }
    public void setMemoryContent(String memoryContent) { this.memoryContent = memoryContent; }
    public Long getMarketItemId() { return marketItemId; }
    public void setMarketItemId(Long marketItemId) { this.marketItemId = marketItemId; }
    public String getName() { return name; }
    public String getAuthor() { return author; }
    public String getVersion() { return version; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }
    public boolean hasError() { return hasError; }
    public String getLastError() { return lastError; }
    public LuaLogger getLogger() { return logger; }
    public List<Property<?>> getProperties() { return properties; }
    public ScriptModule getModule() { return module; }

    public synchronized void load() {
        this.hasError = false;
        this.lastError = "";
        this.eventCallbacks.clear();
        if (this.module != null) {
            this.module.clearDynamicProperties();
        }
        this.properties.clear();
        cancelTimers();

        try {
            this.globals = LuaEngineFactory.createGlobals(this);
            LuaTable scriptHandle = createScriptHandle();
            globals.set("script", scriptHandle);

            // Read and evaluate script (file or in-memory)
            if (file != null && file.exists()) {
                try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
                    LuaValue chunk = globals.load(reader, file.getName());
                    chunk.call();
                }
            } else if (memoryContent != null) {
                LuaValue chunk = globals.load(memoryContent, name);
                chunk.call();
            }

            // Sync metadata
            if (scriptHandle.get("name").isstring()) {
                this.name = scriptHandle.get("name").tojstring();
            }
            if (scriptHandle.get("author").isstring()) {
                this.author = scriptHandle.get("author").tojstring();
            }
            if (scriptHandle.get("version").isstring()) {
                this.version = scriptHandle.get("version").tojstring();
            }
            if (scriptHandle.get("description").isstring()) {
                this.description = scriptHandle.get("description").tojstring();
            }

            // If author is not explicitly specified in script, extract from verified signature (username + UID)
            if (this.author.equals("Unknown") || this.author.isEmpty()) {
                LuaValue luaVal = globals.get("lua");
                if (luaVal != null && luaVal.istable() && luaVal.get("verify").isstring()) {
                    String verifyStr = luaVal.get("verify").tojstring();
                    String[] parts = verifyStr.split(":");
                    if (parts.length >= 2) {
                        String sigUser = parts[0];
                        int sigUid = 0;
                        try { sigUid = Integer.parseInt(parts[1]); } catch (Exception ignored) {}
                        this.author = sigUser + (sigUid > 0 ? " (UID: " + sigUid + ")" : "");
                    }
                }
            }

            this.module = new ScriptModule(this);
            for (Property<?> p : properties) {
                module.addDynamicProperty(p);
            }

            // Auto-apply cached presets if this script was mentioned in a loaded config
            zomrat.clientmisc.config.ConfigManager.applyCachedPresetIfExists(this);

            logger.log("Script loaded successfully: " + name + " v" + version + " by " + author + (isCloud ? " [Cloud]" : " [Local]"));
        } catch (LuaError le) {
            this.hasError = true;
            this.lastError = le.getMessage();
            logger.error("Lua Error during script loading: " + le.getMessage(), le);
            if (this.module == null) {
                this.module = new ScriptModule(this);
            }
        } catch (Exception e) {
            this.hasError = true;
            this.lastError = e.getMessage();
            logger.error("Failed to load script: " + e.getMessage(), e);
            if (this.module == null) {
                this.module = new ScriptModule(this);
            }
        }
    }

    public synchronized void unload() {
        if (this.enabled) {
            this.enabled = false;
            try {
                dispatch("disable", LuaValue.NIL);
            } catch (Exception ignored) {}
        }
        cancelTimers();
        HudAPI.removeAllForScript(this);
        if (this.module != null) {
            this.module.clearDynamicProperties();
        }
        this.eventCallbacks.clear();
        this.properties.clear();
        logger.log("Script unloaded: " + name);
    }

    public synchronized void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;

        if (enabled) {
            if (hasError) {
                load();
                if (hasError) {
                    this.enabled = false;
                    return;
                }
            }
            dispatch("enable", LuaValue.NIL);
            logger.log("Script enabled: " + name);
        } else {
            dispatch("disable", LuaValue.NIL);
            cancelTimers();
            HudAPI.removeAllForScript(this);
            logger.log("Script disabled: " + name);
        }
    }

    public synchronized void reload() {
        boolean wasEnabled = this.enabled;
        if (wasEnabled) {
            setEnabled(false);
        }
        unload();
        load();
        if (wasEnabled && !hasError) {
            setEnabled(true);
        }
    }

    public void dispatch(String eventName, LuaValue eventArg) {
        if (!enabled && !eventName.equalsIgnoreCase("enable")) return;

        List<LuaFunction> callbacks = eventCallbacks.get(eventName.toLowerCase());
        if (callbacks != null && !callbacks.isEmpty()) {
            for (LuaFunction fn : callbacks) {
                try {
                    fn.call(eventArg != null ? eventArg : LuaValue.NIL);
                } catch (LuaError le) {
                    this.hasError = true;
                    this.lastError = le.getMessage();
                    this.enabled = false;
                    logger.error("Runtime error in event '" + eventName + "': " + le.getMessage(), le);
                    zomrat.clientother.util.text.ChatUtil.sendFormatted("&c[Lua Error] Script '" + name + "' was disabled due to error: " + le.getMessage());
                    break;
                } catch (Exception e) {
                    this.hasError = true;
                    this.lastError = e.getMessage();
                    this.enabled = false;
                    logger.error("Exception in event '" + eventName + "': " + e.getMessage(), e);
                    zomrat.clientother.util.text.ChatUtil.sendFormatted("&c[Lua Error] Script '" + name + "' was disabled: " + e.getMessage());
                    break;
                }
            }
        }
    }

    private void cancelTimers() {
        for (ScheduledFuture<?> future : activeTimers) {
            if (!future.isDone() && !future.isCancelled()) {
                future.cancel(true);
            }
        }
        activeTimers.clear();
    }

    private void cleanCompletedTimers() {
        activeTimers.removeIf(future -> future.isDone() || future.isCancelled());
    }

    private LuaTable createScriptHandle() {
        LuaTable table = new LuaTable();
        table.set("name", LuaValue.valueOf(this.name));
        table.set("author", LuaValue.valueOf(this.author));
        table.set("version", LuaValue.valueOf(this.version));
        table.set("description", LuaValue.valueOf(this.description));

        table.set("on", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 2) {
                    String eventName = LuaArgHelper.optString(args, 1, "").toLowerCase();
                    LuaValue fnVal = LuaArgHelper.getArg(args, 2);
                    if (fnVal.isfunction() && !eventName.isEmpty()) {
                        LuaFunction fn = (LuaFunction) fnVal;
                        eventCallbacks.computeIfAbsent(eventName, k -> new CopyOnWriteArrayList<>()).add(fn);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("addBoolean", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 1) {
                    String propName = LuaArgHelper.optString(args, 1, "Boolean");
                    boolean defVal = LuaArgHelper.optBoolean(args, 2, false);
                    BooleanProperty prop = new BooleanProperty(propName, defVal);
                    properties.add(prop);
                    return LuaPropertyAdapter.wrap(prop);
                }
                return LuaValue.NIL;
            }
        });

        table.set("addSlider", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 4) {
                    String propName = LuaArgHelper.optString(args, 1, "Slider");
                    float defVal = LuaArgHelper.optFloat(args, 2, 0);
                    float min = LuaArgHelper.optFloat(args, 3, 0);
                    float max = LuaArgHelper.optFloat(args, 4, 1);
                    FloatProperty prop = new FloatProperty(propName, defVal, min, max);
                    properties.add(prop);
                    return LuaPropertyAdapter.wrap(prop);
                }
                return LuaValue.NIL;
            }
        });

        table.set("addIntSlider", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 4) {
                    String propName = LuaArgHelper.optString(args, 1, "IntSlider");
                    int defVal = LuaArgHelper.optInt(args, 2, 0);
                    int min = LuaArgHelper.optInt(args, 3, 0);
                    int max = LuaArgHelper.optInt(args, 4, 100);
                    IntProperty prop = new IntProperty(propName, defVal, min, max);
                    properties.add(prop);
                    return LuaPropertyAdapter.wrap(prop);
                }
                return LuaValue.NIL;
            }
        });

        table.set("addBounds", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 5) {
                    String propName = LuaArgHelper.optString(args, 1, "Bounds");
                    float defMin = LuaArgHelper.optFloat(args, 2, 0);
                    float defMax = LuaArgHelper.optFloat(args, 3, 1);
                    float min = LuaArgHelper.optFloat(args, 4, 0);
                    float max = LuaArgHelper.optFloat(args, 5, 1);
                    BoundsProperty prop = new BoundsProperty(propName, defMin, defMax, min, max);
                    properties.add(prop);
                    return LuaPropertyAdapter.wrap(prop);
                }
                return LuaValue.NIL;
            }
        });

        table.set("addMode", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 2) {
                    String propName = LuaArgHelper.optString(args, 1, "Mode");
                    LuaValue modesVal = LuaArgHelper.getArg(args, 2);
                    if (modesVal.istable()) {
                        LuaTable modesTable = (LuaTable) modesVal;
                        int len = modesTable.length();
                        String[] modes = new String[len];
                        for (int i = 1; i <= len; i++) {
                            modes[i - 1] = modesTable.get(i).tojstring();
                        }
                        String defMode = count >= 3 ? LuaArgHelper.optString(args, 3, (modes.length > 0 ? modes[0] : "")) : (modes.length > 0 ? modes[0] : "");
                        int defIdx = 0;
                        for (int i = 0; i < modes.length; i++) {
                            if (modes[i].equalsIgnoreCase(defMode)) {
                                defIdx = i;
                                break;
                            }
                        }
                        ModeProperty prop = new ModeProperty(propName, defIdx, modes);
                        properties.add(prop);
                        return LuaPropertyAdapter.wrap(prop);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("addColor", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 1) {
                    String propName = LuaArgHelper.optString(args, 1, "Color");
                    int defColor = count >= 2 ? LuaArgHelper.optInt(args, 2, 0xFFFFFF) : 0xFFFFFF;
                    ColorProperty prop = new ColorProperty(propName, defColor);
                    properties.add(prop);
                    return LuaPropertyAdapter.wrap(prop);
                }
                return LuaValue.NIL;
            }
        });

        table.set("addText", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 1) {
                    String propName = LuaArgHelper.optString(args, 1, "Text");
                    String defText = count >= 2 ? LuaArgHelper.optString(args, 2, "") : "";
                    TextProperty prop = new TextProperty(propName, defText);
                    properties.add(prop);
                    return LuaPropertyAdapter.wrap(prop);
                }
                return LuaValue.NIL;
            }
        });

        table.set("addKey", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 1) {
                    String propName = LuaArgHelper.optString(args, 1, "Key");
                    int defKey = count >= 2 ? LuaArgHelper.optInt(args, 2, 0) : 0;
                    IntProperty prop = new IntProperty(propName, defKey, 0, 255);
                    properties.add(prop);
                    return LuaPropertyAdapter.wrap(prop);
                }
                return LuaValue.NIL;
            }
        });

        table.set("setTimeout", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 2) {
                    long delayMs = (long) LuaArgHelper.optDouble(args, 1, 0);
                    LuaValue fnVal = LuaArgHelper.getArg(args, 2);
                    if (fnVal.isfunction()) {
                        cleanCompletedTimers();
                        LuaFunction fn = (LuaFunction) fnVal;
                        ScheduledFuture<?> future = SCHEDULER.schedule(() -> {
                            if (enabled && !hasError) {
                                try {
                                    fn.call();
                                } catch (Exception e) {
                                    logger.error("Error in setTimeout callback: " + e.getMessage(), e);
                                }
                            }
                        }, delayMs, TimeUnit.MILLISECONDS);
                        activeTimers.add(future);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("setInterval", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 2) {
                    long intervalMs = (long) LuaArgHelper.optDouble(args, 1, 100);
                    LuaValue fnVal = LuaArgHelper.getArg(args, 2);
                    if (fnVal.isfunction()) {
                        cleanCompletedTimers();
                        LuaFunction fn = (LuaFunction) fnVal;
                        ScheduledFuture<?> future = SCHEDULER.scheduleAtFixedRate(() -> {
                            if (enabled && !hasError) {
                                try {
                                    fn.call();
                                } catch (Exception e) {
                                    logger.error("Error in setInterval callback: " + e.getMessage(), e);
                                }
                            }
                        }, intervalMs, intervalMs, TimeUnit.MILLISECONDS);
                        activeTimers.add(future);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("save", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 2) {
                    storage.createTable().get("set").invoke(args);
                }
                return LuaValue.NIL;
            }
        });

        table.set("load", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 1) {
                    return storage.createTable().get("get").invoke(args);
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

