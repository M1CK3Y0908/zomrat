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

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
