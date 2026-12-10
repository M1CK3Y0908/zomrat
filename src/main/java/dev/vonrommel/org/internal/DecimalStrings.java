package dev.vonrommel.org.internal;

import java.math.BigDecimal;

/**
 * 十进制字符串格式化与防精度丢失工具。
 */
public final class DecimalStrings {
    private DecimalStrings() {
    }

    public static String stringify(Object value) {
        if (value == null) {
            return "0";
        }
        if (value instanceof BigDecimal) {
            return ((BigDecimal) value).toPlainString();
        }
        if (value instanceof String) {
            String text = ((String) value).trim();
            return text.isEmpty() ? "0" : text;
        }
        return String.valueOf(value);
    }
}
