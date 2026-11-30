package zomrat.clientother.util.text;

import java.util.regex.Pattern;

public class TextSanitizer {
    // 匹配不可见控制字符、零宽字符、双向标记
    private static final Pattern INVISIBLE_CHARS_PATTERN = Pattern.compile("[\u0000-\u001F\u007F-\u009F\u200B-\u200F\u202A-\u202E\uFEFF\u2060-\u206F]");
    // 匹配孤立/残缺的色彩代码（例如末尾残留的单个 §）
    private static final Pattern DANGLING_COLOR_CODE_PATTERN = Pattern.compile("§(?![0-9a-fklmnorA-FKLMNOR])");
    // 匹配所有高位 Emoji 代理对与未适配特殊图形符号
    private static final Pattern EMOJI_AND_SPECIAL_SYMBOLS = Pattern.compile("[\\uD800-\\uDFFF\\u2600-\\u27BF\\uE000-\\uF8FF\\uFE00-\\uFE0F]");

    /**
     * 清洗文本，移除不可见控制字符、零宽字符、高位 Emoji 与未适配特殊符号，确保在 UFontRenderer 与原版字体中均能正常渲染，绝不产生 □ 方框
     */
    public static String clean(String text) {
        if (text == null || text.isEmpty()) return "";

        // 1. 将不间断空格 (NBSP \u00A0) 与全角空格转换为标准 ASCII 空格
        String s = text.replace('\u00A0', ' ').replace('\u3000', ' ');

        // 2. 替换常见 Emoji 为纯净 ASCII 文本或移除
        s = s.replace("🏆", "").replace("💉", "").replace("❤", "").replace("✪", "").replace("✦", "");

        // 3. 移除高位 Emoji 代理对与特殊图形符号
        s = EMOJI_AND_SPECIAL_SYMBOLS.matcher(s).replaceAll("");

        // 4. 移除不可见的控制字符与零宽字符
        s = INVISIBLE_CHARS_PATTERN.matcher(s).replaceAll("");

        // 5. 清除孤立无后继的 § 格式符
        s = DANGLING_COLOR_CODE_PATTERN.matcher(s).replaceAll("");

        // 6. 清理首尾空格
        return s.trim();
    }

    /**
     * 清洗并移除所有 Minecraft 色彩代码 (§0 - §r)
     */
    public static String stripColorAndClean(String text) {
        if (text == null || text.isEmpty()) return "";
        String s = net.minecraft.util.StringUtils.stripControlCodes(text);
        return clean(s);
    }
}
