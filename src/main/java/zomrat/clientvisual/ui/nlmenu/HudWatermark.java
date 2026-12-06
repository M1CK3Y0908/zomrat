package zomrat.clientvisual.ui.nlmenu;

import java.lang.management.ManagementFactory;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;

/**
 * Neverlose watermark, ported from PrismDeck 1.0.6 {@code HudWatermark} and bound to
 * {@link MenuSettings} instead of PrismDeck's app object.
 */
final class HudWatermark {
    static final int FPS = 0, TIME = 1, PROFILE = 2, BRAND = 3, NAME = 4;
    static final int PING = 5, SPEED = 6, CPU = 7, MEMORY = 8, CUSTOM = 9;
    static final int COUNT = 10;
    private static final int[] ORDER = {BRAND, NAME, FPS, SPEED, PING, CPU, MEMORY, TIME, PROFILE, CUSTOM};
    private static final int[] ICONS = {MenuIcons.CHART, MenuIcons.CLOCK, MenuIcons.USER, -1,
            MenuIcons.USER, MenuIcons.NETWORK, MenuIcons.GAUGE, MenuIcons.CPU, MenuIcons.MEMORY, MenuIcons.LIST_BOX};
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
    private static final float FONT = MenuTheme.FONT_SMALL;
    private static final float BRAND_FONT = MenuTheme.FONT_SMALL;
    private static final Density[] DENSITIES = {
            new Density(18, 6, 10, 3, 8), new Density(22, 8, 11, 4, 10), new Density(26, 10, 12, 5, 14)
    };
    private static final long REFRESH_NANOS = 500_000_000L;
    private static final String BRAND_TEXT = "ZR";

    private final String[] values = new String[ORDER.length];
    private final float[] widths = new float[ORDER.length];
    private long nextRefresh;
    private int previousFields = -1;
    private String previousProfile;
    private String previousCustom;
    private float measuredWidth = 24;
    private int visibleFields;
    private Density density = DENSITIES[1];

    float width() { return measuredWidth; }

    int height() { return density.height; }

    void refresh(long now, MenuSettings settings) {
        if (settings == null) return;
        int fields = settings.watermarkFields;
        if (now < nextRefresh && fields == previousFields && density == DENSITIES[settings.style]
                && same(previousProfile, settings.profileName) && same(previousCustom, settings.watermarkText)) return;
        nextRefresh = now + REFRESH_NANOS;
        previousFields = fields;
        previousProfile = settings.profileName;
        previousCustom = settings.watermarkText;
        density = DENSITIES[Math.max(0, Math.min(DENSITIES.length - 1, settings.style))];
        measuredWidth = 2 * density.padding;
        visibleFields = 0;
        Minecraft mc = Minecraft.getMinecraft();
        for (int id : ORDER) {
            String text = (fields & (1 << id)) == 0 ? null : value(id, mc, settings);
            values[id] = text;
            if (text == null) continue;
            float textWidth = id == BRAND ? Draw.boldWidth(text, BRAND_FONT) : Draw.width(text, FONT);
            widths[id] = textWidth + (ICONS[id] < 0 ? 0 : density.icon + density.iconGap);
            if (visibleFields++ > 0) measuredWidth += density.fieldGap;
            measuredWidth += widths[id];
        }
        measuredWidth = visibleFields == 0 ? 2 * density.padding + Draw.width("–", FONT) : (float) Math.ceil(measuredWidth);
    }

    void render(float width, float height, float opacity, int accent) {
        Draw.shadowOutside(0, 0, width, height, 5, 5, Draw.alpha(MenuTheme.ACTION, opacity * .45f));
        plate(0, 0, width, height, 5, MenuTheme.SHEET, opacity);

        int tone = Draw.alpha(accent, opacity);
        int caption = Draw.alpha(MenuTheme.ITEM_TEXT, opacity);
        int text = Draw.alpha(MenuTheme.TEXT, opacity);
        float x = density.padding;
        if (visibleFields == 0) {
            Draw.textCenteredY("–", (width - Draw.width("–", FONT)) / 2, 0, height, FONT, caption);
            return;
        }
        for (int id : ORDER) {
            String value = values[id];
            if (value == null) continue;
            int symbol = ICONS[id];
            float room = width - x - density.padding;
            if (room < widths[id] && room < density.icon + density.iconGap + Draw.width("…", FONT)) {
                if (room >= Draw.width("…", FONT)) Draw.textCenteredY("…", x, 0, height, FONT, caption);
                break;
            }
            if (symbol >= 0) MenuIcons.draw(symbol, x, (height - density.icon) / 2f, density.icon, tone);
            if (id == BRAND) {
                Draw.boldCenteredY(value, x, 0, height, BRAND_FONT, text);
            } else {
                float textX = x + (symbol < 0 ? 0 : density.icon + density.iconGap);
                if (room < widths[id]) value = fit(value, FONT, width - density.padding - textX);
                Draw.textCenteredY(value, textX, 0, height, FONT, caption);
            }
            if (room < widths[id]) break;
            x += widths[id] + density.fieldGap;
        }
    }

    private static boolean same(String first, String second) {
        return first == null ? second == null : first.equals(second);
    }

    private static void plate(float x, float y, float width, float height, float radius, int fill, float opacity) {
        Draw.round(x, y, width, height, radius, Draw.alpha(fill, opacity));
        Draw.outline(x, y, width, height, radius, 1, Draw.alpha(MenuTheme.SHEET_BORDER, opacity));
    }

    private static String fit(String text, float size, float maxWidth) {
        if (text == null || text.isEmpty()) return "";
        if (Draw.width(text, size) <= maxWidth) return text;
        for (int end = text.length(); end > 0; ) {
            end = text.offsetByCodePoints(end, -1);
            String candidate = text.substring(0, end) + "…";
            if (Draw.width(candidate, size) <= maxWidth) return candidate;
        }
        return "";
    }

    private static final class Density {
        final int height, padding, icon, iconGap, fieldGap;

        Density(int height, int padding, int icon, int iconGap, int fieldGap) {
            this.height = height;
            this.padding = padding;
            this.icon = icon;
            this.iconGap = iconGap;
            this.fieldGap = fieldGap;
        }
    }

    private String value(int id, Minecraft mc, MenuSettings settings) {
        EntityPlayerSP player = mc.thePlayer;
        switch (id) {
            case FPS:
                int fps = Minecraft.getDebugFPS();
                return fps > 0 ? fps + " FPS" : null;
            case TIME:
                return CLOCK.format(LocalTime.now());
            case PROFILE:
                return compact(settings.profileName, 90);
            case BRAND:
                return BRAND_TEXT;
            case NAME:
                return player == null ? null : compact(player.getName(), 100);
            case PING:
                return ping(mc, player);
            case SPEED:
                if (player == null || player.ticksExisted <= 1) return null;
                double speed = Math.hypot(player.posX - player.prevPosX, player.posZ - player.prevPosZ) * 20;
                return Double.isFinite(speed) ? String.format(Locale.ROOT, "%.1f B/S", speed) : null;
            case CPU:
                return processCpu();
            case MEMORY:
                Runtime runtime = Runtime.getRuntime();
                return (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024) + " MiB";
            case CUSTOM:
                return compact(settings.watermarkText, 130);
            default:
                return null;
        }
    }

    private static String ping(Minecraft mc, EntityPlayerSP player) {
        NetHandlerPlayClient handler = mc.getNetHandler();
        if (player == null || handler == null || mc.isSingleplayer()) return null;
        NetworkPlayerInfo playerInfo = handler.getPlayerInfo(player.getUniqueID());
        if (playerInfo == null) return null;
        int ping = playerInfo.getResponseTime();
        return ping > 0 ? ping + " MS" : null;
    }

    private static String processCpu() {
        try {
            java.lang.management.OperatingSystemMXBean operatingSystem = ManagementFactory.getOperatingSystemMXBean();
            if (!(operatingSystem instanceof com.sun.management.OperatingSystemMXBean)) return null;
            double load = ((com.sun.management.OperatingSystemMXBean) operatingSystem).getProcessCpuLoad();
            return load >= 0 && load <= 1 ? Math.round(load * 100) + "% CPU" : null;
        } catch (RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    private static String compact(String text, int maxWidth) {
        if (text == null || text.trim().isEmpty()) return null;
        text = text.trim();
        if (Draw.width(text, FONT) <= maxWidth) return text;
        int end = text.length();
        while (end > 0) {
            end = text.offsetByCodePoints(end, -1);
            String shortened = text.substring(0, end) + "…";
            if (Draw.width(shortened, FONT) <= maxWidth) return shortened;
        }
        return null;
    }
}
