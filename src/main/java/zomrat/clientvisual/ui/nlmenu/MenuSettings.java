package zomrat.clientvisual.ui.nlmenu;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/** Local state of the Neverlose menu (ported from PrismDeck 1.0.6), persisted to config/Zomrat/nl_hud.txt. */
final class MenuSettings {
    static final int DEFAULT_ACCENT = MenuTheme.ACCENT;
    static final int[] MENU_SCALES = {50, 75, 100, 125, 150};
    private static final File FILE = new File("config/Zomrat/nl_hud.txt");
    private static long lastSave;

    int accent = DEFAULT_ACCENT;
    int menuScale = 100;
    float opacity = 1.0f;
    boolean motion = true;
    boolean blur = true;

    /** 0 = low, 1 = medium, 2 = high (default; the original behaviour). */
    int blurQuality = 2;
    String profileName = "Local profile";
    int style = 1;
    int page = 0;
    int rageWeapon = 0;

    // Watermark (ported from PrismDeck HudWatermark defaults).
    boolean watermarkEnabled = true;
    int watermarkFields = (1 << HudWatermark.FPS) | (1 << HudWatermark.BRAND)
            | (1 << HudWatermark.NAME) | (1 << HudWatermark.SPEED);
    String watermarkText = "";
    int watermarkColor = 0;
    float watermarkScale = 1.0f;
    float watermarkOpacity = 1.0f;
    float watermarkX = 1.0f;
    float watermarkY = 0.0f;

    void load() {
        if (!FILE.isFile()) return;
        Properties properties = new Properties();
        try (InputStream input = new FileInputStream(FILE)) {
            properties.load(input);
        } catch (IOException ignored) {
            return;
        }
        accent = color(properties, "accent", accent);
        menuScale = integer(properties, "menuScale", menuScale);
        opacity = decimal(properties, "opacity", opacity);
        motion = bool(properties, "motion", motion);
        blur = bool(properties, "blur", blur);
        blurQuality = integer(properties, "blurQuality", blurQuality);
        style = integer(properties, "density", style);
        rageWeapon = integer(properties, "rage.weapon", rageWeapon);
        profileName = properties.getProperty("profileName", profileName);
        watermarkEnabled = bool(properties, "watermark.enabled", watermarkEnabled);
        watermarkFields = integer(properties, "watermark.fields", watermarkFields);
        watermarkText = properties.getProperty("watermark.text", watermarkText);
        watermarkColor = color(properties, "watermark.color", watermarkColor);
        watermarkScale = decimal(properties, "watermark.scale", watermarkScale);
        watermarkOpacity = decimal(properties, "watermark.opacity", watermarkOpacity);
        watermarkX = decimal(properties, "watermark.x", watermarkX);
        watermarkY = decimal(properties, "watermark.y", watermarkY);
    }

    /** Debounced save so dragging a slider does not rewrite the file every frame. */
    void save() {
        long now = System.currentTimeMillis();
        if (now - lastSave < 350L) return;
        lastSave = now;
        saveNow();
    }

    void saveNow() {
        lastSave = System.currentTimeMillis();
        Properties properties = new Properties();
        properties.setProperty("accent", Integer.toHexString(accent));
        properties.setProperty("menuScale", Integer.toString(menuScale));
        properties.setProperty("opacity", Float.toString(opacity));
        properties.setProperty("motion", Boolean.toString(motion));
        properties.setProperty("blur", Boolean.toString(blur));
        properties.setProperty("blurQuality", Integer.toString(blurQuality));
        properties.setProperty("density", Integer.toString(style));
        properties.setProperty("rage.weapon", Integer.toString(rageWeapon));
        properties.setProperty("profileName", profileName == null ? "" : profileName);
        properties.setProperty("watermark.enabled", Boolean.toString(watermarkEnabled));
        properties.setProperty("watermark.fields", Integer.toString(watermarkFields));
        properties.setProperty("watermark.text", watermarkText == null ? "" : watermarkText);
        properties.setProperty("watermark.color", Integer.toHexString(watermarkColor));
        properties.setProperty("watermark.scale", Float.toString(watermarkScale));
        properties.setProperty("watermark.opacity", Float.toString(watermarkOpacity));
        properties.setProperty("watermark.x", Float.toString(watermarkX));
        properties.setProperty("watermark.y", Float.toString(watermarkY));
        File parent = FILE.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) return;
        try (OutputStream output = new FileOutputStream(FILE)) {
            properties.store(output, "Zomrat Neverlose menu");
        } catch (IOException ignored) {
            // a missing/read-only config folder must never break the menu
        }
    }

    private static int color(Properties properties, String key, int fallback) {
        try {
            return (int) Long.parseLong(properties.getProperty(key, Integer.toHexString(fallback)), 16);
        } catch (NumberFormatException invalid) {
            return fallback;
        }
    }

    private static int integer(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException invalid) {
            return fallback;
        }
    }

    private static float decimal(Properties properties, String key, float fallback) {
        try {
            return Float.parseFloat(properties.getProperty(key, Float.toString(fallback)).trim());
        } catch (NumberFormatException invalid) {
            return fallback;
        }
    }

    private static boolean bool(Properties properties, String key, boolean fallback) {
        return Boolean.parseBoolean(properties.getProperty(key, Boolean.toString(fallback)).trim());
    }
}
