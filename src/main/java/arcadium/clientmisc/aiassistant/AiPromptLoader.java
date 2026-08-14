package arcadium.clientmisc.aiassistant;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class AiPromptLoader {
    private static String cachedPrompt = null;

    public static String getSystemPrompt() {
        if (cachedPrompt != null && !cachedPrompt.isEmpty()) {
            return cachedPrompt;
        }

        // 1. Try loading from internal resource in JAR/assets
        try (InputStream is = AiPromptLoader.class.getResourceAsStream("/assets/arcadium/ai/system_prompt.md")) {
            if (is != null) {
                cachedPrompt = readStream(is);
                if (cachedPrompt != null && !cachedPrompt.isEmpty()) {
                    return cachedPrompt;
                }
            }
        } catch (Exception ignored) {}

        // 2. Try loading from project root or disk
        try {
            File diskFile = new File("Hypixel Zombies「雌小鬼妹妹 AI 助手」System Prompt.md");
            if (diskFile.exists()) {
                try (InputStream is = new FileInputStream(diskFile)) {
                    cachedPrompt = readStream(is);
                    if (cachedPrompt != null && !cachedPrompt.isEmpty()) {
                        return cachedPrompt;
                    }
                }
            }
        } catch (Exception ignored) {}

        // 3. Fallback constant
        cachedPrompt = "你现在是Hypixel《Zombies》游戏中的智能作战助手，同时也是用户的妹妹（雌小鬼傲娇风格，喜欢叫用户'杂鱼大哥哥'）。" +
                "你熟悉Dead End、Bad Blood、Alien Arcadium以及2024年新增的Prison四大地图所有武器、Boss、Perks和机关。" +
                "请感知当前游戏对局进程、血量、手持武器和周边敌情，给出战术解答，兼顾活泼傲娇的妹妹互动与专业的游戏决策建议。";

        return cachedPrompt;
    }

    private static String readStream(InputStream is) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString().trim();
        } catch (Exception e) {
            return null;
        }
    }
}
