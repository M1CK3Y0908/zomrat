package arcadium.clientother.util.text;

import arcadium.clientother.module.modules.ClientTheme;

import java.util.HashMap;
import java.util.Map;

public class I18n {
    private static final Map<String, String> EN_DICT = new HashMap<>();
    private static final Map<String, String> CN_DICT = new HashMap<>();

    static {
        // Categories
        add("Rage", "Rage", "暴力");
        add("Arsenal", "Arsenal", "武器库");
        add("Render", "Render", "渲染");
        add("Player", "Player", "玩家");
        add("Theme", "Theme", "主题");
        add("Configs", "Configs", "配置");
        add("Edit HUD", "Edit HUD", "编辑 HUD");

        // Modules
        add("AutoRevive", "AutoRevive", "自动复活");
        add("BabyZombieWarning", "BabyZombieWarning", "小僵尸警告");
        add("BulletTrails", "BulletTrails", "子弹轨迹");
        add("Chams", "Chams", "人物上色");
        add("DownedESP", "DownedESP", "倒地透视");
        add("ESP", "ESP", "透视");
        add("FullBright", "FullBright", "夜视");
        add("NameTags", "NameTags", "玩家标签");
        add("NoHurtCam", "NoHurtCam", "防反胃");
        add("Radar", "Radar", "雷达");
        add("TeamESP", "TeamESP", "队伍透视");
        add("Tracers", "Tracers", "追踪线");
        add("ViewClip", "ViewClip", "视角穿墙");
        add("GuiModule", "GuiModule", "图形界面");
        add("HUD", "HUD", "平视显示器");
        add("ClientTheme", "ClientTheme", "客户端主题");
        add("FlameTrail", "FlameTrail", "火焰拖尾");
        add("PerspectiveFollowing", "PerspectiveFollowing", "视角随动");
        add("FreeLook", "FreeLook", "自由环视");
        add("FreeCam", "FreeCam", "自由相机");
        add("AiAssistant", "AiAssistant", "AI助手");

        // Target Types & Common
        add("players", "players", "玩家");
        add("friends", "friends", "好友");
        add("enemies", "enemies", "敌人");
        add("bosses", "bosses", "Boss");
        add("mobs", "mobs", "怪物");
        add("creepers", "creepers", "苦力怕");
        add("endermen", "endermen", "末影人");
        add("blazes", "blazes", "烈焰人");
        add("animals", "animals", "动物");
        add("self", "self", "自身");
        add("bots", "bots", "假人");

        // Rage Settings
        add("SilentAim", "SilentAim", "静默自瞄");
        add("AutoFire", "AutoFire", "自动开火");
        add("ForceFire", "ForceFire", "强制开火");
        add("FireDelay(ms)", "FireDelay(ms)", "开火延迟(ms)");
        add("Swap", "Swap", "自动切换武器");
        add("Prediction", "Prediction", "预测");
        add("PredictDelay(ms)", "PredictDelay(ms)", "预测延迟");
        add("SaveOne", "SaveOne", "保留一个");
        add("WallCheck", "WallCheck", "穿墙检测");
        add("MovementFix", "MovementFix", "移动修复");
        add("QuadraticRandom", "QuadraticRandom", "二次随机平滑");
        add("FOV", "Fov", "Fov");
        add("AimJitter", "AimJitter", "抖动");
        add("Humanized", "Humanized", "拟人化");
        add("SwapDelay(ms)", "SwapDelay(ms)", "切换武器延迟");

        // Render & HUD Settings
        add("FadeTime(s)", "FadeTime(s)", "消失时间(秒)");
        add("Thickness", "Thickness", "粗细度");
        add("Glow", "Glow", "发光效果");
        add("mode", "mode", "模式");
        add("color", "color", "颜色");
        add("health-bar", "health-bar", "血量条");
        add("scale", "scale", "缩放比例");
        add("auto-scale", "auto-scale", "自动缩放");
        add("background", "background", "背景");
        add("shadow", "shadow", "阴影");
        add("distance", "distance", "距离");
        add("health", "health", "血量");
        add("armor", "armor", "护甲");
        add("effects", "effects", "状态效果");
        add("lines", "lines", "连线");
        add("arrows", "arrows", "箭头");
        add("opacity", "opacity", "透明度");
        add("multiplier", "multiplier", "乘数大小");
        add("dot-radius", "dot-radius", "圆点半径");
        add("fill-color", "fill-color", "填充颜色");
        add("outline-color", "outline-color", "描边颜色");
        add("cross-color", "cross-color", "十字准星颜色");
        add("show-pvp", "show-pvp", "显示 PVP");
        add("amount", "amount", "粒子数量");
        add("moving-only", "moving-only", "仅移动时");
        
        // HUD Elements
        add("Animations", "Animations", "界面动画");
        add("Rage Indicator", "Rage Indicator", "暴力模块指示器");
        add("Gold Indicator", "Gold Indicator", "资源指示器");
        add("Zombies Info", "Zombies Info", "僵尸信息");
        add("TargetHUD", "TargetHUD", "目标面板");
        add("Watermark", "Watermark", "客户端水印");
        add("Power-Up Indicator", "Power-Up Indicator", "道具指示器");
        add("Threat Indicator", "Threat Indicator", "Boss/高危指示器");

        // HUD Sub-properties
        add("Rage Swap", "Rage Swap", "显示自动切枪");
        add("Rage SilentAim", "Rage SilentAim", "显示静默自瞄");
        add("Gold Show Text", "Gold Show Text", "显示金钱文本");
        add("Show Round", "Show Round", "显示波次");
        add("Show Zombies Left", "Show Zombies Left", "显示剩余怪物");
        add("Show Difficulty", "Show Difficulty", "显示难度");
        add("Show Area", "Show Area", "显示区域");
        add("TargetHUD Name", "TargetHUD Name", "目标名称");
        add("TargetHUD HP Text", "TargetHUD HP Text", "目标血量文本");
        add("TargetHUD HP Bar", "TargetHUD HP Bar", "目标血量条");
        add("Watermark Logo", "Watermark Logo", "水印图标");
        add("Watermark FPS", "Watermark FPS", "水印 FPS");
        add("Watermark Version", "Watermark Version", "水印版本");
        add("Watermark Username", "Watermark Username", "水印用户名");
        add("Watermark Role", "Watermark Role", "水印权限组");
        add("Power-Up Name", "Power-Up Name", "道具名称");
        add("Power-Up Time", "Power-Up Time", "道具倒计时");
        add("Threat Name", "Threat Name", "威胁名称");
        add("Threat Level", "Threat Level", "威胁等级");
        add("Threat Distance", "Threat Distance", "威胁距离");
        add("Threat Direction", "Threat Direction", "威胁方向");
        add("Threat HP Text", "Threat HP Text", "威胁血量文本");
        add("Threat HP Bar", "Threat HP Bar", "威胁血量条");

        // In-game HUD Labels & Texts
        add("Round", "Round", "回合");
        add("Zombies Left: ", "Zombies Left: ", "剩余怪物: ");
        add("Diff: ", "Diff: ", "难度: ");
        add("Area: ", "Area: ", "区域: ");
        add("Kills", "Kills", "击杀");
        add("Gold", "Gold", "金钱");
        add("DEAD", "DEAD", "阵亡");
        add("QUIT", "QUIT", "离线");
        add("Power-Up", "Power-Up", "强化道具");
        add("Boss Approaching!", "Boss Approaching!", "Boss 接近中！");
        add("High Threat!", "High Threat!", "高危威胁！");

        // Threat Levels
        add("INSTANT_FAIL", "5s INSTANT KILL", "瞬灭 (5秒必杀)");
        add("FINAL_BOSS", "FINAL BOSS", "最终 BOSS");
        add("BOSS", "BOSS", "主要 BOSS");
        add("CRITICAL", "CRITICAL", "极度危险");
        add("HIGH", "HIGH", "高危威胁");
        add("MEDIUM", "MEDIUM", "中等威胁");
        add("LOW", "LOW", "普通威胁");

        // Indicator Types
        add("SPECIAL_ENEMY", "SPECIAL", "特殊敌人");
        add("MINI_BOSS", "MINI-BOSS", "精英怪");
        add("LUCKY_CHEST", "LUCKY CHEST", "幸运宝箱");
        add("POWER_UP", "POWER-UP", "掉落道具");
        add("HAZARD_ZONE", "HAZARD", "危险区域");
        add("TEAMMATE_DOWNED", "REVIVE", "队友倒地");
        add("ESCAPE_POINT", "ESCAPE", "撤离点");

        // Directions
        add("LEFT", "L", "左");
        add("RIGHT", "R", "右");
        add("FRONT", "FRONT", "正前");
        add("BEHIND", "BEHIND", "正后");

        // Power-Ups
        add("Insta-Kill", "Insta-Kill", "瞬杀");
        add("Instant Kill", "Instant Kill", "瞬杀");
        add("Max Ammo", "Max Ammo", "满弹药");
        add("Double Gold", "Double Gold", "双倍金币");
        add("Shopping Spree", "Shopping Spree", "大甩卖");
        add("Carpenter", "Carpenter", "全图修窗");
        add("Bonus Gold", "Bonus Gold", "全队奖励金币");

        // Theme Settings
        add("Color Mode", "Color Mode", "颜色模式");
        add("Font", "Font", "字体");
        add("Language", "Language", "语言");
        add("Color Speed", "Color Speed", "渐变速度");
        add("Color Saturation", "Color Saturation", "饱和度");
        add("Color Brightness", "Color Brightness", "亮度");
        add("Single Color", "Single Color", "单一颜色");
        add("Custom Color 1", "Custom Color 1", "自定义颜色 1");
        add("Custom Color 2", "Custom Color 2", "自定义颜色 2");
        add("Custom Color 3", "Custom Color 3", "自定义颜色 3");
        add("Show Announcement", "Show Announcement", "显示公告");

        add("Priority", "Priority", "目标优先级");
        add("Crosshair", "Crosshair", "自定义准星");
        add("ClickGUI", "ClickGUI", "图形界面");
        add("ItemESP", "ItemESP", "物品透视");
        add("Show Tooltips", "Show Tooltips", "显示提示框");

        // UI Texts
        add("Announcement", "Announcement", "公告");
        add("IRC Chat", "IRC Chat", "IRC 聊天");
        add("Info", "Info", "关于");
        add("Version: ", "Version: ", "版本: ");
        add("Client Dev: ", "Client Dev: ", "客户端作者: ");
        add("Frontend Dev: ", "Frontend Dev: ", "前端开发: ");
        add("Backend Dev: ", "Backend Dev: ", "后端开发: ");
        add("User", "User", "用户");
        add("Pts: ", "Pts: ", "积分: ");
        add("UID: ", "UID: ", "UID: ");
        add("Loading...", "Loading...", "加载中...");
        add("Failed to fetch announcement.", "Failed to fetch announcement.", "获取公告失败。");

        // Bind Strings
        add("Binding...", "Binding...", "绑定中...");
        add("Bind", "Bind", "绑定按键");
        add("Hold", "Hold", "按住");
        add("AutoF5", "AutoF5", "自动第三人称");
        add("Invert", "Invert", "反转垂直");
        add("GameContext", "GameContext", "感知游戏状态");

        // --- Weapon Specific Settings ---

        // Global
        add("global", "Global", "全局");
        add("globalRange", "Global Range", "全局开火距离");
        add("globalSmooth", "Global Smooth", "全局平滑度");
        add("globalDelay", "Global Delay", "全局开火延迟");
        add("globalPrediction", "Global Prediction", "全局预测");
        add("globalHitbox", "Global Hitbox", "全局射击部位");
        add("globalSwapRange", "Global Swap Range", "全局切换射程");

        // Rifle
        add("rifle", "Rifle", "步枪");
        add("rifleRange", "Rifle Range", "步枪开火距离");
        add("rifleSmooth", "Rifle Smooth", "步枪平滑度");
        add("rifleDelay", "Rifle Delay", "步枪开火延迟");
        add("riflePrediction", "Rifle Prediction", "步枪预测");
        add("rifleHitbox", "Rifle Hitbox", "步枪射击部位");
        add("rifleSwapRange", "Rifle Swap Range", "步枪切换射程");

        // Pistol
        add("pistol", "Pistol", "手枪");
        add("pistolRange", "Pistol Range", "手枪开火距离");
        add("pistolSmooth", "Pistol Smooth", "手枪平滑度");
        add("pistolDelay", "Pistol Delay", "手枪开火延迟");
        add("pistolPrediction", "Pistol Prediction", "手枪预测");
        add("pistolHitbox", "Pistol Hitbox", "手枪射击部位");
        add("pistolSwapRange", "Pistol Swap Range", "手枪切换射程");

        // Shotgun
        add("shotgun", "Shotgun", "霰弹枪");
        add("shotgunRange", "Shotgun Range", "霰弹枪开火距离");
        add("shotgunSmooth", "Shotgun Smooth", "霰弹枪平滑度");
        add("shotgunDelay", "Shotgun Delay", "霰弹枪开火延迟");
        add("shotgunPrediction", "Shotgun Prediction", "霰弹枪预测");
        add("shotgunHitbox", "Shotgun Hitbox", "霰弹枪射击部位");
        add("shotgunSwapRange", "Shotgun Swap Range", "霰弹枪切换射程");

        // Sniper
        add("sniper", "Sniper", "狙击枪");
        add("sniperRange", "Sniper Range", "狙击枪开火距离");
        add("sniperSmooth", "Sniper Smooth", "狙击枪平滑度");
        add("sniperDelay", "Sniper Delay", "狙击枪开火延迟");
        add("sniperPrediction", "Sniper Prediction", "狙击枪预测");
        add("sniperHitbox", "Sniper Hitbox", "狙击枪射击部位");
        add("sniperSwapRange", "Sniper Swap Range", "狙击枪切换射程");

        // Rocket
        add("rocket", "Rocket", "火箭筒");
        add("rocketRange", "Rocket Range", "火箭筒开火距离");
        add("rocketSmooth", "Rocket Smooth", "火箭筒平滑度");
        add("rocketDelay", "Rocket Delay", "火箭筒开火延迟");
        add("rocketPrediction", "Rocket Prediction", "火箭筒预测");
        add("rocketHitbox", "Rocket Hitbox", "火箭筒射击部位");
        add("rocketSwapRange", "Rocket Swap Range", "火箭筒切换射程");

        // GoldDigger
        add("golddigger", "GoldDigger", "淘金者");
        add("golddiggerRange", "GoldDigger Range", "淘金者开火距离");
        add("golddiggerSmooth", "GoldDigger Smooth", "淘金者平滑度");
        add("golddiggerDelay", "GoldDigger Delay", "淘金者开火延迟");
        add("golddiggerPrediction", "GoldDigger Prediction", "淘金者预测");
        add("golddiggerHitbox", "GoldDigger Hitbox", "淘金者射击部位");
        add("golddiggerSwapRange", "GoldDigger Swap Range", "淘金者切换射程");

        // Flamethrower
        add("flamethrower", "Flamethrower", "火焰喷射器");
        add("flamethrowerRange", "Flamethrower Range", "火焰喷射器开火距离");
        add("flamethrowerSmooth", "Flamethrower Smooth", "火焰喷射器平滑度");
        add("flamethrowerDelay", "Flamethrower Delay", "火焰喷射器开火延迟");
        add("flamethrowerPrediction", "Flamethrower Prediction", "火焰喷射器预测");
        add("flamethrowerHitbox", "Flamethrower Hitbox", "火焰喷射器射击部位");
        add("flamethrowerSwapRange", "Flamethrower Swap Range", "火焰喷射器切换射程");

        // Puncher
        add("puncher", "Puncher", "重击拳套");
        add("puncherRange", "Puncher Range", "重击拳套开火距离");
        add("puncherSmooth", "Puncher Smooth", "重击拳套平滑度");
        add("puncherDelay", "Puncher Delay", "重击拳套开火延迟");
        add("puncherPrediction", "Puncher Prediction", "重击拳套预测");
        add("puncherHitbox", "Puncher Hitbox", "重击拳套射击部位");
        add("puncherSwapRange", "Puncher Swap Range", "重击拳套切换射程");

        // Rainbow
        add("rainbow", "Rainbow", "彩虹枪");
        add("rainbowRange", "Rainbow Range", "彩虹枪开火距离");
        add("rainbowSmooth", "Rainbow Smooth", "彩虹枪平滑度");
        add("rainbowDelay", "Rainbow Delay", "彩虹枪开火延迟");
        add("rainbowPrediction", "Rainbow Prediction", "彩虹枪预测");
        add("rainbowHitbox", "Rainbow Hitbox", "彩虹枪射击部位");
        add("rainbowSwapRange", "Rainbow Swap Range", "彩虹枪切换射程");

        // Zapper
        add("zapper", "Zapper", "僵尸电击器");
        add("zapperRange", "Zapper Range", "僵尸电击器开火距离");
        add("zapperSmooth", "Zapper Smooth", "僵尸电击器平滑度");
        add("zapperDelay", "Zapper Delay", "僵尸电击器开火延迟");
        add("zapperPrediction", "Zapper Prediction", "僵尸电击器预测");
        add("zapperHitbox", "Zapper Hitbox", "僵尸电击器射击部位");
        add("zapperSwapRange", "Zapper Swap Range", "僵尸电击器切换射程");

        // Elder
        add("elder", "Elder", "接骨木枪");
        add("elderRange", "Elder Range", "接骨木枪开火距离");
        add("elderSmooth", "Elder Smooth", "接骨木枪平滑度");
        add("elderDelay", "Elder Delay", "接骨木枪开火延迟");
        add("elderPrediction", "Elder Prediction", "接骨木枪预测");
        add("elderHitbox", "Elder Hitbox", "接骨木枪射击部位");
        add("elderSwapRange", "Elder Swap Range", "接骨木枪切换射程");

        // Dbarrel
        add("dbarrel", "Dbarrel", "双管霰弹枪");
        add("dbarrelRange", "Dbarrel Range", "双管霰弹枪开火距离");
        add("dbarrelSmooth", "Dbarrel Smooth", "双管霰弹枪平滑度");
        add("dbarrelDelay", "Dbarrel Delay", "双管霰弹枪开火延迟");
        add("dbarrelPrediction", "Dbarrel Prediction", "双管霰弹枪预测");
        add("dbarrelHitbox", "Dbarrel Hitbox", "双管霰弹枪射击部位");
        add("dbarrelSwapRange", "Dbarrel Swap Range", "双管霰弹枪切换射程");

        // Electric
        add("electric", "Electric", "电击枪");
        add("electricRange", "Electric Range", "电击枪开火距离");
        add("electricSmooth", "Electric Smooth", "电击枪平滑度");
        add("electricDelay", "Electric Delay", "电击枪开火延迟");
        add("electricPrediction", "Electric Prediction", "电击枪预测");
        add("electricHitbox", "Electric Hitbox", "电击枪射击部位");
        add("electricSwapRange", "Electric Swap Range", "电击枪切换射程");
    }

    private static void add(String key, String en, String cn) {
        EN_DICT.put(key, en);
        CN_DICT.put(key, cn);
    }

    public static String get(String key) {
        if (key == null) return null;
        ClientTheme theme = ClientTheme.getInstance();
        boolean isChinese = (theme != null && theme.languageMode != null && theme.languageMode.getValue() == 1);

        if (isChinese) {
            return CN_DICT.getOrDefault(key, key);
        } else {
            return EN_DICT.getOrDefault(key, key);
        }
    }
}
