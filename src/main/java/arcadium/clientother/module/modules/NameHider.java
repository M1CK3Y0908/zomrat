package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.TextProperty;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NameHider extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final TextProperty fakeName = new TextProperty("Fake Name", "You");
    public final BooleanProperty hideAllNames = new BooleanProperty("Hide All Names", false);

    // 匹配如 §c[Dev] §7[username]§r / &c[Dev] &7[username]&r / [Dev] [username] 等同步身份标识
    private static final Pattern SYNC_TAG_PATTERN = Pattern.compile(
            "(?:[\u00A7&][0-9a-fk-orA-FK-OR])*\\[(?:Dev|Developer|Admin|User)\\](?:[\u00A7&][0-9a-fk-orA-FK-OR]|\\s)*\\[[^\\]]+\\](?:[\u00A7&][0-9a-fk-orA-FK-OR]|\\s)*"
    );

    public NameHider() {
        super("NameHider", false);
    }

    public static String getFakeName() {
        if (Arcadium.moduleManager != null) {
            NameHider hider = (NameHider) Arcadium.moduleManager.modules.get(NameHider.class);
            if (hider != null && hider.isEnabled()) {
                String val = hider.fakeName.getValue();
                return (val != null && !val.isEmpty()) ? val : "You";
            }
        }
        return "You";
    }

    public static boolean isHiding() {
        if (Arcadium.moduleManager != null) {
            NameHider hider = (NameHider) Arcadium.moduleManager.modules.get(NameHider.class);
            return hider != null && hider.isEnabled();
        }
        return false;
    }

    public static boolean isHidingAll() {
        if (Arcadium.moduleManager != null) {
            NameHider hider = (NameHider) Arcadium.moduleManager.modules.get(NameHider.class);
            return hider != null && hider.isEnabled() && hider.hideAllNames.getValue();
        }
        return false;
    }

    public static String format(String text) {
        if (text == null || text.isEmpty()) return text;
        if (mc.thePlayer == null) return text;
        if (!isHiding()) return text;

        // 1. 保护 IRC 聊天广播消息：IRC 消息代表云端内部通讯，不隐藏云端账号名字
        if (text.contains("[IRC]")) {
            return text;
        }

        // 2. 保护同步标识 [Dev] [username] / [Admin] [username] / [User] [username]
        List<String> placeholders = new ArrayList<>();
        Matcher matcher = SYNC_TAG_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer();
        int index = 0;
        while (matcher.find()) {
            placeholders.add(matcher.group());
            matcher.appendReplacement(sb, "\u0000SYNC" + (index++) + "\u0000");
        }
        matcher.appendTail(sb);
        String protectedText = sb.toString();

        // 3. 执行玩家本地 Minecraft IGN 名字替换
        String selfIgn = mc.thePlayer.getName();
        String customFake = getFakeName();

        if (isHidingAll()) {
            if (selfIgn != null && !selfIgn.isEmpty()) {
                protectedText = protectedText.replace(selfIgn, customFake);
            }
            if (mc.getNetHandler() != null && mc.getNetHandler().getPlayerInfoMap() != null) {
                for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
                    if (info != null && info.getGameProfile() != null) {
                        String otherName = info.getGameProfile().getName();
                        if (otherName != null && !otherName.isEmpty() && !otherName.equalsIgnoreCase(selfIgn)) {
                            protectedText = protectedText.replace(otherName, "Player");
                        }
                    }
                }
            }
        } else {
            if (selfIgn != null && !selfIgn.isEmpty()) {
                protectedText = protectedText.replace(selfIgn, customFake);
            }
        }

        // 4. 还原受保护的云端同步标识
        for (int i = 0; i < placeholders.size(); i++) {
            protectedText = protectedText.replace("\u0000SYNC" + i + "\u0000", placeholders.get(i));
        }

        return protectedText;
    }

    public static String formatPlayerName(EntityPlayer player, String originalName) {
        if (player == null || originalName == null || !isHiding()) return originalName;

        if (player == mc.thePlayer) {
            String selfIgn = mc.thePlayer.getName();
            return originalName.replace(selfIgn, getFakeName());
        } else if (isHidingAll()) {
            String targetIgn = player.getName();
            return originalName.replace(targetIgn, "Player");
        }
        return originalName;
    }
}
