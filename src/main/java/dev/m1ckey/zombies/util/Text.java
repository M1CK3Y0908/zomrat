package dev.m1ckey.zombies.util;

import java.util.Locale;

/**
 * Small, allocation-conscious string helpers that the game layer needs without pulling in
 * Minecraft's {@code StringUtils} (the rules package must stay testable off-client).
 */
public final class Text {

    private Text() {
    }

    /**
     * Removes Minecraft formatting codes ({@code §a}, {@code §l}, ...) and trims.
     *
     * <p>Equivalent to the legacy {@code StringUtils.stripControlCodes(name).trim()} for the cases the
     * entity-name rules care about; unknown {@code §} sequences are dropped the same way.</p>
     */
    public static String stripFormatting(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder out = null;
        int length = value.length();
        for (int i = 0; i < length; i++) {
            char c = value.charAt(i);
            if (c == '\u00a7') {
                if (out == null) {
                    out = new StringBuilder(length);
                    out.append(value, 0, i);
                }
                i++; // skip the code character
            } else if (out != null) {
                out.append(c);
            }
        }
        String result = out == null ? value : out.toString();
        return result.trim();
    }

    public static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    /**
     * Strips both {@code §x} and {@code &x} formatting codes and trims.
     *
     * <p>Separate from {@link #stripFormatting} on purpose: entity names only ever contain {@code §},
     * while the legacy UI formats setting values with {@code &} (e.g. {@code "&atrue"}). Keeping them
     * apart means an entity whose name contains a literal {@code &} is not modified.</p>
     */
    public static String stripDisplay(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        StringBuilder out = null;
        int length = value.length();
        for (int i = 0; i < length; i++) {
            char c = value.charAt(i);
            boolean code = (c == '\u00a7' || c == '&') && i + 1 < length && isFormatChar(value.charAt(i + 1));
            if (code) {
                if (out == null) {
                    out = new StringBuilder(length);
                    out.append(value, 0, i);
                }
                i++;
            } else if (out != null) {
                out.append(c);
            }
        }
        String result = out == null ? value : out.toString();
        return result.trim();
    }

    private static boolean isFormatChar(char c) {
        char lower = Character.toLowerCase(c);
        return (lower >= '0' && lower <= '9') || (lower >= 'a' && lower <= 'f')
                || lower == 'k' || lower == 'l' || lower == 'm' || lower == 'n'
                || lower == 'o' || lower == 'r' || lower == 'x';
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
