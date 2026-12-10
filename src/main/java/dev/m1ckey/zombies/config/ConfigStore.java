package dev.m1ckey.zombies.config;

import com.google.gson.JsonObject;
import dev.m1ckey.zombies.module.Module;
import dev.m1ckey.zombies.module.ModuleManager;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Bridges a {@link ConfigDocument} to the module registry, and to a file on disk.
 *
 * <p>Behaviour that must be preserved from the legacy client (audit finding C-06):</p>
 * <ul>
 *   <li>the outer key is the module's <b>display name</b>, not its class;</li>
 *   <li>the inner keys are the setting <b>names</b>, plus {@code toggled/key/hidden/hold};</li>
 *   <li>a missing key leaves the current value untouched (defaults are never reset by a partial file).</li>
 * </ul>
 *
 * <p>Behaviour that is deliberately better than the legacy writer: blocks for modules that are not
 * registered (older or newer builds) are preserved instead of being deleted on save.</p>
 */
public final class ConfigStore {

    private final ConfigDocument document;
    private String lastError = "";

    private ConfigStore(ConfigDocument document) {
        this.document = document;
    }

    public static ConfigStore empty() {
        return new ConfigStore(ConfigDocument.empty());
    }

    public static ConfigStore of(ConfigDocument document) {
        return new ConfigStore(document == null ? ConfigDocument.empty() : document);
    }

    /**
     * Reads a config file. A missing or unreadable file yields an empty store; failures are recorded in
     * {@link #lastError()} rather than thrown, because config loading happens during client start-up.
     */
    public static ConfigStore load(File file) {
        if (file == null || !file.isFile()) {
            return new ConfigStore(ConfigDocument.empty());
        }
        try (InputStream stream = Files.newInputStream(file.toPath())) {
            byte[] bytes = new byte[(int) Math.min(Integer.MAX_VALUE, file.length())];
            int read = 0;
            while (read < bytes.length) {
                int step = stream.read(bytes, read, bytes.length - read);
                if (step < 0) {
                    break;
                }
                read += step;
            }
            String json = new String(bytes, 0, read, StandardCharsets.UTF_8);
            ConfigDocument parsed = ConfigDocument.parse(json);
            if (parsed == null) {
                ConfigStore failed = new ConfigStore(ConfigDocument.empty());
                failed.lastError = "invalid JSON: " + file;
                return failed;
            }
            return new ConfigStore(parsed);
        } catch (IOException problem) {
            ConfigStore failed = new ConfigStore(ConfigDocument.empty());
            failed.lastError = "read failed: " + problem;
            return failed;
        }
    }

    /** Writes the document as UTF-8 JSON, creating parent directories. Never throws. */
    public boolean save(File file) {
        if (file == null) {
            return false;
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.isDirectory() && !parent.mkdirs()) {
                this.lastError = "cannot create " + parent;
                return false;
            }
            Files.write(file.toPath(), this.document.toJson().getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException problem) {
            this.lastError = "write failed: " + problem;
            return false;
        }
    }

    /**
     * Applies the document to the registry, block by block, by module display name.
     *
     * @return number of modules that had a block
     */
    public int readInto(ModuleManager modules) {
        if (modules == null) {
            return 0;
        }
        int applied = 0;
        List<Module> registered = modules.modules();
        for (int i = 0; i < registered.size(); i++) {
            Module module = registered.get(i);
            JsonObject block = this.document.moduleBlock(module.name());
            if (block == null) {
                continue;
            }
            module.readConfig(block);
            applied++;
        }
        return applied;
    }

    /**
     * Copies the registry into the document. Unknown blocks and unknown keys survive.
     *
     * @return number of module blocks written
     */
    public int writeFrom(ModuleManager modules) {
        if (modules == null) {
            return 0;
        }
        int written = 0;
        List<Module> registered = modules.modules();
        for (int i = 0; i < registered.size(); i++) {
            Module module = registered.get(i);
            JsonObject block = this.document.ensureModule(module.name());
            module.writeConfig(block);
            written++;
        }
        return written;
    }

    public ConfigDocument document() {
        return this.document;
    }

    /** Empty when the last operation succeeded. */
    public String lastError() {
        return this.lastError;
    }
}
