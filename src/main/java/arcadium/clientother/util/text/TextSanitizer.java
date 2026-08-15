package arcadium.clientother.util.text;

import java.util.regex.Pattern;

public class TextSanitizer {
    // 匹配所有不可见控制字符、零宽字符、双向格式标记
    private static final Pattern INVISIBLE_CHARS_PATTERN = Pattern.compile("[\u0000-\u001F\u007F-\u009F\u200B-\u200F\u202A-\u202E\uFEFF\u2060-\u206F]");
    // 匹配孤立/残缺的色彩代码（例如末尾残留的单个 §）
    private static final Pattern DANGLING_COLOR_CODE_PATTERN = Pattern.compile("§(?![0-9a-fklmnorA-FKLMNOR])");

    /**
     * 清洗文本，移除不可见控制字符、零宽字符与缺失字形符号，确保在 UFontRenderer 与原版字体中均能正常渲染，不产生 □ 方框
     */
    public static String clean(String text) {
        if (text == null || text.isEmpty()) return "";

        // 1. 将不间断空格 (NBSP \u00A0) 转换为标准空格
        String s = text.replace('\u00A0', ' ').replace('\u3000', ' ');

        // 2. 移除不可见的控制字符与零宽字符
        s = INVISIBLE_CHARS_PATTERN.matcher(s).replaceAll("");

        // 3. 清除孤立无后继的 § 格式符
        s = DANGLING_COLOR_CODE_PATTERN.matcher(s).replaceAll("");

        // 4. 清理首尾空格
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
