package arcadium.clientother.util.text;

import arcadium.clientother.module.modules.ClientTheme;

import java.util.HashMap;
import java.util.Map;

public class I18n {
    private static final Map<String, String> dict = new HashMap<>();

    static {
        // Categories
        dict.put("RageBot", "\u66b4\u529b");
        dict.put("Arsenal", "\u6b66\u5668\u5e93");
        dict.put("Render", "\u6e32\u67d3");
        dict.put("Player", "\u73a9\u5bb6");
        dict.put("Theme", "\u4e3b\u9898");
        dict.put("Configs", "\u914d\u7f6e");
        dict.put("Edit HUD", "\u7f16\u8f91 HUD");

        // Modules
        dict.put("AutoRevive", "\u81ea\u52a8\u590d\u6d3b");
        dict.put("BabyZombieWarning", "\u5c0f\u50f5\u5c38\u8b66\u544a");
        dict.put("BulletTrails", "\u5b50\u5f39\u8f68\u8ff9");
        dict.put("Chams", "\u4eba\u7269\u4e0a\u8272");
        dict.put("DownedESP", "\u5012\u5730\u900f\u89c6");
        dict.put("ESP", "\u900f\u89c6");
        dict.put("FullBright", "\u591c\u89c6");
        dict.put("NameTags", "\u73a9\u5bb6\u6807\u7b7e");
        dict.put("NoHurtCam", "\u9632\u53cd\u80c3");
        dict.put("Radar", "\u96f7\u8fbe");
        dict.put("TeamESP", "\u961f\u4f0d\u900f\u89c6");
        dict.put("Tracers", "\u8ffd\u8e2a\u7ebf");
        dict.put("ViewClip", "\u89c6\u89d2\u7a7f\u5899");
        dict.put("GuiModule", "\u56fe\u5f62\u754c\u9762");
        dict.put("HUD", "\u5e73\u89c6\u663e\u793a\u5668");

        // Target Types & Common
        dict.put("players", "\u73a9\u5bb6");
        dict.put("friends", "\u597d\u53cb");
        dict.put("enemies", "\u654c\u4eba");
        dict.put("bosses", "Boss");
        dict.put("mobs", "\u602a\u7269");
        dict.put("creepers", "\u82e6\u529b\u6015");
        dict.put("endermen", "\u672b\u5f71\u4eba");
        dict.put("blazes", "\u70c8\u7130\u4eba");
        dict.put("animals", "\u52a8\u7269");
        dict.put("self", "\u81ea\u8eab");
        dict.put("bots", "\u5047\u4eba");

        // RageBot Settings
        dict.put("SilentAim", "\u9759\u9ed8\u7784\u51c6");
        dict.put("AutoFire", "\u81ea\u52a8\u5f00\u706b");
        dict.put("ForceFire", "\u5f3a\u5236\u5f00\u706b");
        dict.put("FireDelay(ms)", "\u5f00\u706b\u5ef6\u8fdf(ms)");
        dict.put("Swap", "\u81ea\u52a8\u5207\u67aa");
        dict.put("Prediction", "\u9884\u5224\u7784\u51c6");
        dict.put("PredictDelay(ms)", "\u9884\u5224\u5ef6\u8fdf(ms)");
        dict.put("SaveOne", "\u4fdd\u7559\u4e00\u67aa");
        dict.put("WallCheck", "\u7a7f\u5899\u68c0\u6d4b");
        dict.put("MovementFix", "\u79fb\u52a8\u4fee\u590d");
        dict.put("QuadraticRandom", "\u4e8c\u6b21\u968f\u673a\u5e73\u6ed1");
        dict.put("FOV", "\u7784\u51c6\u89c6\u91ce");
        dict.put("AimJitter", "\u7784\u51c6\u6296\u52a8");
        dict.put("Humanized", "\u62df\u4eba\u5316");
        dict.put("SwapDelay(ms)", "\u5207\u67aa\u5ef6\u8fdf(ms)");

        dict.put("DefaultRange", "\u9ed8\u8ba4\u8303\u56f4");
        dict.put("DefaultSmooth", "\u9ed8\u8ba4\u5e73\u6ed1");
        dict.put("DefaultDelay", "\u9ed8\u8ba4\u5ef6\u8fdf");
        dict.put("DefaultPredict", "\u9ed8\u8ba4\u9884\u5224");

        dict.put("PistolRange", "\u624b\u67aa\u8303\u56f4");
        dict.put("PistolSmooth", "\u624b\u67aa\u5e73\u6ed1");
        dict.put("PistolDelay", "\u624b\u67aa\u5ef6\u8fdf");
        dict.put("PistolPredict", "\u624b\u67aa\u9884\u5224");

        dict.put("RifleRange", "\u6b65\u67aa\u8303\u56f4");
        dict.put("RifleSmooth", "\u6b65\u67aa\u5e73\u6ed1");
        dict.put("RifleDelay", "\u6b65\u67aa\u5ef6\u8fdf");
        dict.put("RiflePredict", "\u6b65\u67aa\u9884\u5224");

        dict.put("ShotgunRange", "\u9730\u5f39\u67aa\u8303\u56f4");
        dict.put("ShotgunSmooth", "\u9730\u5f39\u67aa\u5e73\u6ed1");
        dict.put("ShotgunDelay", "\u9730\u5f39\u67aa\u5ef6\u8fdf");
        dict.put("ShotgunPredict", "\u9730\u5f39\u67aa\u9884\u5224");

        dict.put("FlameRange", "\u55b7\u706b\u5668\u8303\u56f4");
        dict.put("FlameSmooth", "\u55b7\u706b\u5668\u5e73\u6ed1");
        dict.put("FlameDelay", "\u55b7\u706b\u5668\u5ef6\u8fdf");
        dict.put("FlamePredict", "\u55b7\u706b\u5668\u9884\u5224");

        dict.put("RainbowRange", "\u5f69\u8679\u67aa\u8303\u56f4");
        dict.put("RainbowSmooth", "\u5f69\u8679\u67aa\u5e73\u6ed1");
        dict.put("RainbowDelay", "\u5f69\u8679\u67aa\u5ef6\u8fdf");
        dict.put("RainbowPredict", "\u5f69\u8679\u67aa\u9884\u5224");

        dict.put("ElectricRange", "\u7535\u51fb\u67aa\u8303\u56f4");
        dict.put("ElectricSmooth", "\u7535\u51fb\u67aa\u5e73\u6ed1");
        dict.put("ElectricDelay", "\u7535\u51fb\u67aa\u5ef6\u8fdf");
        dict.put("ElectricPredict", "\u7535\u51fb\u67aa\u9884\u5224");

        dict.put("DBarrelRange", "\u53cc\u7ba1\u730e\u67aa\u8303\u56f4");
        dict.put("DBarrelSmooth", "\u53cc\u7ba1\u730e\u67aa\u5e73\u6ed1");
        dict.put("DBarrelDelay", "\u53cc\u7ba1\u730e\u67aa\u5ef6\u8fdf");
        dict.put("DBarrelPredict", "\u53cc\u7ba1\u730e\u67aa\u9884\u5224");

        // Render & HUD Settings
        dict.put("FadeTime(s)", "\u6d88\u5931\u65f6\u95f4(\u79d2)");
        dict.put("Thickness", "\u7c97\u7ec6\u5ea6");
        dict.put("Glow", "\u53d1\u5149\u6548\u679c");
        dict.put("mode", "\u6a21\u5f0f");
        dict.put("color", "\u989c\u8272");
        dict.put("health-bar", "\u8840\u91cf\u6761");
        dict.put("scale", "\u7f29\u653e\u6bd4\u4f8b");
        dict.put("auto-scale", "\u81ea\u52a8\u7f29\u653e");
        dict.put("background", "\u80cc\u666f");
        dict.put("shadow", "\u9634\u5f71");
        dict.put("distance", "\u8ddd\u79bb");
        dict.put("health", "\u8840\u91cf");
        dict.put("armor", "\u62a4\u7532");
        dict.put("effects", "\u72b6\u6001\u6548\u679c");
        dict.put("lines", "\u8fde\u7ebf");
        dict.put("arrows", "\u7bad\u5934");
        dict.put("opacity", "\u900f\u660e\u5ea6");
        dict.put("multiplier", "\u4e58\u6570\u5927\u5c0f");
        dict.put("dot-radius", "\u5706\u70b9\u534a\u5f84");
        dict.put("fill-color", "\u586b\u5145\u989c\u8272");
        dict.put("outline-color", "\u63cf\u8fb9\u989c\u8272");
        dict.put("cross-color", "\u5341\u5b57\u51c6\u661f\u989c\u8272");
        dict.put("show-pvp", "\u663e\u793a PVP");
        
        dict.put("Animations", "\u754c\u9762\u52a8\u753b");
        dict.put("RageBot Indicator", "\u66b4\u529b\u6a21\u5757\u6307\u793a\u5668");
        dict.put("Gold Indicator", "\u8d44\u6e90\u6307\u793a\u5668");
        dict.put("Zombies Info", "\u50f5\u5c38\u4fe1\u606f");
        dict.put("TargetHUD", "\u76ee\u6807\u9762\u677f");
        dict.put("Watermark", "\u5ba2\u6237\u7aef\u6c34\u5370");

        // Theme Settings
        dict.put("Color Mode", "\u989c\u8272\u6a21\u5f0f");
        dict.put("Font", "\u5b57\u4f53");
        dict.put("Language", "\u8bed\u8a00");
        dict.put("Color Speed", "\u6e10\u53d8\u901f\u5ea6");
        dict.put("Color Saturation", "\u9971\u548c\u5ea6");
        dict.put("Color Brightness", "\u4eae\u5ea6");
        dict.put("Single Color", "\u5355\u4e00\u989c\u8272");
        dict.put("Custom Color 1", "\u81ea\u5b9a\u4e49\u989c\u8272 1");
        dict.put("Custom Color 2", "\u81ea\u5b9a\u4e49\u989c\u8272 2");
        dict.put("Custom Color 3", "\u81ea\u5b9a\u4e49\u989c\u8272 3");
        dict.put("Show Announcement", "\u663e\u793a\u516c\u544a");

                dict.put("Priority", "\u76ee\u6807\u4f18\u5148\u7ea7");
                dict.put("Crosshair", "\u81ea\u5b9a\u4e49\u51c6\u661f");
                dict.put("DefaultAimPos", "\u9ed8\u8ba4\u7784\u51c6\u90e8\u4f4d");
                dict.put("ClickGUI", "\u56fe\u5f62\u754c\u9762");
                dict.put("ItemESP", "\u7269\u54c1\u900f\u89c6");
                dict.put("Show Tooltips", "\u663e\u793a\u63d0\u793a\u6846");
                dict.put("Miner", "\u9ec4\u91d1\u77ff\u67aa");
                dict.put("Sniper", "\u72d9\u51fb\u67aa");
                dict.put("MinerRange", "\u77ff\u67aa\u8303\u56f4");
                dict.put("MinerSmooth", "\u77ff\u67aa\u5e73\u6ed1");
                dict.put("MinerDelay", "\u77ff\u67aa\u5ef6\u8fdf");
                dict.put("MinerPredict", "\u77ff\u67aa\u9884\u5224");
                dict.put("SniperRange", "\u72d9\u51fb\u8303\u56f4");
                dict.put("SniperSmooth", "\u72d9\u51fb\u5e73\u6ed1");
                dict.put("SniperDelay", "\u72d9\u51fb\u5ef6\u8fdf");
                dict.put("SniperPredict", "\u72d9\u51fb\u9884\u5224");
                // SwapRange (Per-weapon swap fire distance)
                dict.put("DefaultSwapRange", "\u9ed8\u8ba4\u5207\u67aa\u5c04\u7a0b");
                dict.put("PistolSwapRange", "\u624b\u67aa\u5207\u67aa\u5c04\u7a0b");
                dict.put("RifleSwapRange", "\u6b65\u67aa\u5207\u67aa\u5c04\u7a0b");
                dict.put("ShotgunSwapRange", "\u9730\u5f39\u67aa\u5207\u67aa\u5c04\u7a0b");
                dict.put("FlameSwapRange", "\u55b7\u706b\u5668\u5207\u67aa\u5c04\u7a0b");
                dict.put("RainbowSwapRange", "\u5f69\u8679\u67aa\u5207\u67aa\u5c04\u7a0b");
                dict.put("ElectricSwapRange", "\u7535\u51fb\u67aa\u5207\u67aa\u5c04\u7a0b");
                dict.put("DBarrelSwapRange", "\u53cc\u7ba1\u730e\u67aa\u5207\u67aa\u5c04\u7a0b");
                dict.put("MinerSwapRange", "\u77ff\u67aa\u5207\u67aa\u5c04\u7a0b");
                dict.put("SniperSwapRange", "\u72d9\u51fb\u5207\u67aa\u5c04\u7a0b");
        // UI Texts
        dict.put("Announcement", "\u516c\u544a");
        dict.put("IRC Chat", "IRC \u804a\u5929");
        dict.put("Info", "\u5173\u4e8e");
        dict.put("Version: ", "\u7248\u672c: ");
        dict.put("Client Dev: ", "\u5ba2\u6237\u7aef\u4f5c\u8005: ");
        dict.put("Frontend Dev: ", "\u524d\u7aef\u5f00\u53d1: ");
        dict.put("Backend Dev: ", "\u540e\u7aef\u5f00\u53d1: ");
        dict.put("User", "\u7528\u6237");
        dict.put("Pts: ", "\u79ef\u5206: ");
        dict.put("UID: ", "UID: ");
        dict.put("Loading...", "\u52a0\u8f7d\u4e2d...");
        dict.put("Failed to fetch announcement.", "\u83b7\u53d6\u516c\u544a\u5931\u8d25\u3002");

        // Bind Strings
        dict.put("Binding...", "\u7ed1\u5b9a\u4e2d...");
        dict.put("Bind", "\u7ed1\u5b9a\u6309\u952e");
    }

    public static String get(String key) {
        if (key == null) return null;
        ClientTheme theme = ClientTheme.getInstance();
        if (theme != null && theme.languageMode != null) {
            // Index 0: English, 1: Chinese
            if (theme.languageMode.getValue() == 1) {
                return dict.getOrDefault(key, key);
            }
        }
        return key;
    }
}


