package zomrat.clientvisual.font;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class EmojiManager {

    private static final Map<String, ResourceLocation> emojis = new HashMap<>();
    public static final Pattern EMOJI_PATTERN = Pattern.compile("(:[a-zA-Z0-9_]+:)");

    public static void init() {
        register("smile");
        register("laughing");
        register("heart");
        register("thumbsup");
        register("crying");
        register("sunglasses");
        register("fire");
        register("thinking");
        register("sob");
        register("joy");
        register("wink");
        register("star");
    }

    private static void register(String name) {
        emojis.put(":" + name + ":", new ResourceLocation("minecraft", "zomrat/emojis/" + name + ".png"));
    }

    public static ResourceLocation getEmoji(String shortcode) {
        return emojis.get(shortcode);
    }
    
    public static Map<String, ResourceLocation> getEmojis() {
        return emojis;
    }

    public static boolean isEmoji(String shortcode) {
        return emojis.containsKey(shortcode);
    }
}
