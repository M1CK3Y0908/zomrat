package dev.m1ckey.zombies.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory configuration document: module display name -> module block.
 *
 * <p>The layout is byte-compatible with the legacy client, so an existing config keeps working:</p>
 *
 * <pre>{@code
 * {
 *   "HUD": { "toggled": true, "key": 0, "hidden": false, "hold": false,
 *            "Rage Indicator": true, ... }
 * }
 * }</pre>
 *
 * <p>Unknown blocks and unknown keys inside known blocks are preserved, which the legacy writer did
 * not do (it rebuilt the file from scratch, so a hand-edited or forward-compatible key was silently
 * dropped).</p>
 */
public final class ConfigDocument {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final JsonObject root;

    private ConfigDocument(JsonObject root) {
        this.root = root;
    }

    public static ConfigDocument empty() {
        return new ConfigDocument(new JsonObject());
    }

    /**
     * Parses a document.
     *
     * @return the document, or null when the text is not a JSON object
     */
    public static ConfigDocument parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            JsonElement parsed = new JsonParser().parse(json);
            if (parsed == null || !parsed.isJsonObject()) {
                return null;
            }
            return new ConfigDocument(parsed.getAsJsonObject());
        } catch (RuntimeException malformed) {
            return null;
        }
    }

    /** Parses, returning an empty document instead of null on failure. */
    public static ConfigDocument parseOrEmpty(String json) {
        ConfigDocument parsed = parse(json);
        return parsed == null ? empty() : parsed;
    }

    public JsonObject root() {
        return this.root;
    }

    public String toJson() {
        return GSON.toJson(this.root);
    }

    public boolean hasModule(String moduleName) {
        return moduleName != null && this.root.has(moduleName);
    }

    /** The module block, or null when absent (or present but not an object). */
    public JsonObject moduleBlock(String moduleName) {
        if (!this.hasModule(moduleName)) {
            return null;
        }
        JsonElement block = this.root.get(moduleName);
        return block.isJsonObject() ? block.getAsJsonObject() : null;
    }

    /** Returns the module block, creating an empty one when absent. */
    public JsonObject ensureModule(String moduleName) {
        JsonObject block = this.moduleBlock(moduleName);
        if (block == null) {
            block = new JsonObject();
            this.root.add(moduleName, block);
        }
        return block;
    }

    /**
     * Module names present in the document, in file order.
     *
     * <p>Uses {@code entrySet()} rather than {@code keySet()}/{@code size()}: Minecraft 1.8.9 ships Gson
     * 2.2.4, whose {@code JsonObject} does not yet extend {@code Map}. This is a real portability
     * constraint of the target environment, not a style choice.</p>
     */
    public List<String> moduleNames() {
        List<String> names = new ArrayList<String>();
        for (java.util.Map.Entry<String, JsonElement> entry : this.root.entrySet()) {
            names.add(entry.getKey());
        }
        return Collections.unmodifiableList(names);
    }

    public int size() {
        return this.root.entrySet().size();
    }

    @Override
    public String toString() {
        return "ConfigDocument{modules=" + this.root.entrySet().size() + '}';
    }
}
