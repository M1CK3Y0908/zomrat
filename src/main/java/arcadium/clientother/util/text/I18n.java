package arcadium.clientother.util.text;

import arcadium.clientother.module.modules.ClientTheme;

import java.util.HashMap;
import java.util.Map;

public class I18n {
    private static final Map<String, String> EN_DICT = new HashMap<>();
    private static final Map<String, String> CN_DICT = new HashMap<>();

    static {
        // =========================================================================
        // CATEGORY 1: CLIENT CORE & UI (客户端系统与基础界面)
        // =========================================================================
        add("Rage", "Rage", "暴力");
        add("Arsenal", "Arsenal", "武器库");
        add("Render", "Render", "渲染");
        add("Player", "Player", "玩家");
        add("Theme", "Theme", "主题");
        add("Configs", "Configs", "配置");
        add("Edit HUD", "Edit HUD", "编辑 HUD");
        add("GuiModule", "GuiModule", "图形界面");
        add("HUD", "HUD", "平视显示器");
        add("ClientTheme", "ClientTheme", "客户端主题");
        add("AiAssistant", "AiAssistant", "AI 助手");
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
        add("Announcement", "Announcement", "公告");
        add("IRC Chat", "IRC Chat", "IRC 聊天");
        add("Info", "Info", "关于");
        add("Version: ", "Version: ", "版本: ");
        add("Client Dev: ", "Client Dev: ", "客户端作者: ");
        add("Frontend Dev: ", "Frontend Dev: ", "前端开发: ");
        add("Backend Dev: ", "Backend Dev: ", "后端开发: ");
        add("Developer", "Developer", "开发者");
        add("Admin", "Admin", "管理员");
        add("VIP", "VIP", "VIP 用户");
        add("User", "User", "普通用户");
        add("Pts: ", "Pts: ", "积分: ");
        add("UID: ", "UID: ", "UID: ");
        add("Loading...", "Loading...", "加载中...");
        add("Failed to fetch announcement.", "Failed to fetch announcement.", "获取公告失败。");
        add("Binding...", "Binding...", "绑定中...");
        add("Bind", "Bind", "绑定按键");
        add("Hold", "Hold", "按住");
        add("AutoF5", "AutoF5", "自动第三人称");
        add("Invert", "Invert", "反转垂直");
        add("GameContext", "GameContext", "感知游戏状态");
        add("Show Tooltips", "Show Tooltips", "显示提示框");

        // =========================================================================
        // CATEGORY 2: COMBAT, RAGE & TARGETING (战斗、暴力与自瞄)
        // =========================================================================
        add("SilentAim", "SilentAim", "静默自瞄");
        add("AutoFire", "AutoFire", "自动开火");
        add("ForceFire", "ForceFire", "强制开火");
        add("FireDelay(ms)", "FireDelay(ms)", "开火延迟(ms)");
        add("Swap", "Swap", "自动切枪");
        add("Prediction", "Prediction", "弹道预测");
        add("PredictDelay(ms)", "PredictDelay(ms)", "预测延迟");
        add("SaveOne", "SaveOne", "保留一把");
        add("WallCheck", "WallCheck", "穿墙检测");
        add("MovementFix", "MovementFix", "移动修复");
        add("QuadraticRandom", "QuadraticRandom", "二次随机平滑");
        add("FOV", "FOV", "视场角");
        add("AimJitter", "AimJitter", "瞄准抖动");
        add("Humanized", "Humanized", "拟人化");
        add("SwapDelay(ms)", "SwapDelay(ms)", "切枪延迟");
        add("AutoRevive", "AutoRevive", "自动救援复活");
        add("BabyZombieWarning", "BabyZombieWarning", "小僵尸预警");
        add("DownedESP", "DownedESP", "倒地队友透视");
        add("ESP", "ESP", "透视");
        add("Chams", "Chams", "实体上色");
        add("FullBright", "FullBright", "全亮夜视");
        add("NameTags", "NameTags", "名牌标签");
        add("NoHurtCam", "NoHurtCam", "受击防晃动");
        add("Radar", "Radar", "雷达");
        add("TeamESP", "TeamESP", "队友透视");
        add("Tracers", "Tracers", "追踪连线");
        add("ViewClip", "ViewClip", "视角防阻挡");
        add("FlameTrail", "FlameTrail", "火焰拖尾");
        add("BulletTrails", "BulletTrails", "子弹轨迹");
        add("PerspectiveFollowing", "PerspectiveFollowing", "视角随动");
        add("FreeLook", "FreeLook", "自由环视");
        add("FreeCam", "FreeCam", "自由相机");
        add("NameHider", "NameHider", "名字隐藏");
        add("ChatBypass", "ChatBypass", "聊天绕过");
        add("Fake Name", "Fake Name", "自定义假名");
        add("Hide All Names", "Hide All Names", "隐藏全员名字");
        add("Only Known Words", "Only Known Words", "仅敏感词");
        add("Spawners", "Spawners", "刷怪笼/生成点");
        add("Ores", "Ores", "所有矿物");
        add("Doors", "Doors", "门与机关");
        add("Stations", "Stations", "特技机/强化机");
        add("Redstone", "Redstone", "红石方块");
        add("Fast Multiplier", "Fast Multiplier", "加速倍率");
        add("Smooth Inertia", "Smooth Inertia", "平滑惯性");
        add("3D Flight", "3D Flight", "3D飞行");
        add("Show Tracer", "Show Tracer", "示踪线");
        add("Body Outline", "Body Outline", "本体轮廓");
        add("AutoF5", "AutoF5", "自动切第三人称");
        add("Invert", "Invert", "反转视角");
        add("Priority", "Priority", "目标优先级");
        add("Crosshair", "Crosshair", "自定义准星");
        add("ItemESP", "ItemESP", "掉落物透视");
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

        // =========================================================================
        // CATEGORY 3: HUD GENERAL SETTINGS & ELEMENTS (HUD 界面元素与属性)
        // =========================================================================
        add("Animations", "Animations", "界面动画");
        add("Rage Indicator", "Rage Indicator", "暴力模块指示器");
        add("Gold Indicator", "Gold Indicator", "金钱变动指示器");
        add("Zombies Info", "Zombies Info", "僵尸看板");
        add("TargetHUD", "TargetHUD", "目标面板");
        add("Watermark", "Watermark", "客户端水印");
        add("Power-Up Indicator", "Power-Up Indicator", "强化道具指示器");
        add("Threat Indicator", "Threat Indicator", "Boss/高危指示器");
        add("Lucky Chest Indicator", "Lucky Chest Indicator", "幸运宝箱指示器");
        add("Revive Beacon Indicator", "Revive Beacon Indicator", "倒地队友救援指示器");
        add("Escape & Hazard Indicator", "Escape & Hazard Indicator", "撤离与危险区指示器");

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

        add("Lucky Chest Room", "Lucky Chest Room", "显示宝箱房间");
        add("Lucky Chest Distance", "Lucky Chest Distance", "显示宝箱距离");
        add("Lucky Chest Direction", "Lucky Chest Direction", "显示宝箱方向");
        add("Revive Name", "Revive Name", "显示队友名称");
        add("Revive Distance", "Revive Distance", "显示救援距离");
        add("Revive Direction", "Revive Direction", "显示救援方向");
        add("Revive Timer", "Revive Timer", "显示救援倒计时");
        add("Escape Timer", "Escape Timer", "显示撤离倒计时");
        add("Hazard Alert", "Hazard Alert", "显示危险区警报");
        add("LUCKY CHEST", "LUCKY CHEST", "幸运宝箱");
        add("REVIVE", "REVIVE", "救援信标");
        add("ESCAPE", "ESCAPE", "撤离序列");
        add("HAZARD", "HAZARD", "危险即死区");
        add("Helicopter", "Helicopter", "直升机");
        add("The Deep Water", "The Deep Water", "深渊即死水域");

        // Directions & Navigation
        add("LEFT", "L", "左");
        add("RIGHT", "R", "右");
        add("FRONT", "FRONT", "正前");
        add("BEHIND", "BEHIND", "正后");

        // =========================================================================
        // CATEGORY 4: ZOMBIES MAPS & BASIC TERMS (僵尸地图与基础术语)
        // =========================================================================
        add("Dead End", "Dead End", "死亡尽头");
        add("DEAD_END", "Dead End", "死亡尽头");
        add("Bad Blood", "Bad Blood", "恶血之源");
        add("BAD_BLOOD", "Bad Blood", "恶血之源");
        add("Alien Arcadium", "Alien Arcadium", "异形游乐场");
        add("ALIEN_ARCADIUM", "Alien Arcadium", "异形游乐场");
        add("Prison", "Prison", "幽闭牢狱");
        add("PRISON", "Prison", "幽闭牢狱");
        add("Unknown Map", "Unknown Map", "未知地图");
        add("UNKNOWN", "Unknown Map", "未知地图");

        add("Round", "Round", "回合");
        add("Zombies Left: ", "Zombies Left: ", "剩余怪物: ");
        add("Diff: ", "Diff: ", "难度: ");
        add("Area: ", "Area: ", "区域: ");
        add("Kills", "Kills", "击杀");
        add("Gold", "Gold", "金钱");
        add("DEAD", "DEAD", "阵亡");
        add("QUIT", "QUIT", "离线");
        add("Normal", "Normal", "普通");
        add("Hard", "Hard", "困难");
        add("RIP", "RIP", "安息 (RIP)");
        add("Power-Up", "Power-Up", "强化道具");
        add("Boss Approaching!", "Boss Approaching!", "Boss 接近中！");
        add("High Threat!", "High Threat!", "高危威胁！");

        // =========================================================================
        // CATEGORY 5: THREAT LEVELS & INDICATOR TYPES (威胁等级与指示器分类)
        // =========================================================================
        add("INSTANT_FAIL", "5s INSTANT KILL", "瞬灭 (5秒必杀)");
        add("FINAL_BOSS", "FINAL BOSS", "最终 BOSS");
        add("BOSS", "BOSS", "主要 BOSS");
        add("CRITICAL", "CRITICAL", "极度危险");
        add("HIGH", "HIGH", "高危威胁");
        add("MEDIUM", "MEDIUM", "中等威胁");
        add("LOW", "LOW", "普通威胁");

        add("INSTANT_FAIL_DESC", "Tier 5: Instant Fail (5s Kill Window)", "Tier 5: 瞬灭级 (5秒必杀窗口)");
        add("FINAL_BOSS_DESC", "Tier 4: Final Boss", "Tier 4: 最终 Boss");
        add("BOSS_DESC", "Tier 4: Map Boss", "Tier 4: 关卡 Boss");
        add("CRITICAL_DESC", "Tier 3: Critical Threat", "Tier 3: 极高危威胁");
        add("HIGH_DESC", "Tier 2: High Threat", "Tier 2: 高危威胁");
        add("MEDIUM_DESC", "Tier 1: Special Mechanism", "Tier 1: 特殊机制怪");
        add("LOW_DESC", "Tier 0: Common Enemy", "Tier 0: 普通基础怪");

        add("MINI_BOSS", "MINI-BOSS", "精英怪");
        add("CRITICAL_ENEMY", "CRITICAL", "极度高危");
        add("HIGH_THREAT", "HIGH THREAT", "高危威胁");
        add("SPECIAL_ENEMY", "SPECIAL", "特殊敌人");
        add("LUCKY_CHEST", "LUCKY CHEST", "幸运宝箱");
        add("POWER_UP", "POWER-UP", "掉落道具");
        add("HAZARD_ZONE", "HAZARD", "危险区域");
        add("TEAMMATE_DOWNED", "REVIVE", "队友倒地");
        add("ESCAPE_POINT", "ESCAPE", "撤离点");

        // =========================================================================
        // CATEGORY 6: BOSSES & MINI-BOSSES (全地图 Boss 与精英怪)
        // =========================================================================
        // Alien Arcadium Bosses
        add("World Ender", "World Ender", "终焉灭世者");
        add("WORLD_ENDER", "World Ender", "终焉灭世者");
        add("The Old One", "The Old One", "古老者");
        add("THE_OLD_ONE", "The Old One", "古老者");
        add("Rainbow Giant", "Rainbow Giant", "彩虹巨人");
        add("RAINBOW_GIANT", "Rainbow Giant", "彩虹巨人");

        // Dead End Bosses
        add("Bombie", "Bombie", "自爆僵尸王");
        add("BOMBIE", "Bombie", "自爆僵尸王");
        add("Inferno", "Inferno", "炼狱烈焰王");
        add("INFERNO", "Inferno", "炼狱烈焰王");
        add("Broodmother", "Broodmother", "母巢守护者");
        add("BROODMOTHER", "Broodmother", "母巢守护者");

        // Bad Blood Bosses
        add("King Slime", "King Slime", "巨型史莱姆王");
        add("KING_SLIME", "King Slime", "巨型史莱姆王");
        add("Wither", "Wither", "大厅凋灵领主");
        add("WITHER", "Wither", "大厅凋灵领主");
        add("Herobrine", "Herobrine", "恶灵领主");
        add("HEROBRINE", "Herobrine", "恶灵领主");

        // Prison Bosses
        add("Angry Prisoner Zombie", "Angry Prisoner Zombie", "暴怒囚犯僵尸");
        add("ANGRY_PRISONER", "Angry Prisoner Zombie", "暴怒囚犯僵尸");
        add("Corrupted Pigman", "Corrupted Pigman", "堕落腐化猪人");
        add("CORRUPTED_PIGMAN", "Corrupted Pigman", "堕落腐化猪人");
        add("The Warden", "The Warden", "典狱长");
        add("THE_WARDEN", "The Warden", "典狱长");

        // Bad Blood Mini-Bosses
        add("Lily", "Lily", "莉莉 (链甲剑士)");
        add("LILY", "Lily", "莉莉 (链甲剑士)");
        add("Ellie", "Ellie", "艾莉 (狂暴幼狼)");
        add("ELLIE", "Ellie", "艾莉 (狂暴幼狼)");
        add("Clarence", "Clarence", "克莱伦斯 (雷电剑士)");
        add("CLARENCE", "Clarence", "克莱伦斯 (雷电剑士)");
        add("Adam", "Adam", "亚当 (图书馆双生)");
        add("ADAM", "Adam", "亚当 (图书馆双生)");
        add("Steve", "Steve", "史蒂夫 (图书馆双生)");
        add("STEVE", "Steve", "史蒂夫 (图书馆双生)");
        add("Gertrude", "Gertrude", "格特鲁德 (墓地巨兽)");
        add("GERTRUDE", "Gertrude", "格特鲁德 (墓地巨兽)");

        // =========================================================================
        // CATEGORY 7: ENEMY MOBS & FAMILIES (30+ 种独立怪物与家族)
        // =========================================================================
        // Tier 3 Critical Mobs
        add("Ender Zombie", "Ender Zombie", "末影僵尸");
        add("ENDER_ZOMBIE", "Ender Zombie", "末影僵尸");
        add("Guardian Zombie", "Guardian Zombie", "守卫者僵尸");
        add("GUARDIAN_ZOMBIE", "Guardian Zombie", "守卫者僵尸");
        add("Drowned Wolf", "Drowned Wolf", "狂暴水鬼狼");
        add("DROWNED_WOLF", "Drowned Wolf", "狂暴水鬼狼");
        add("Knight Drowned", "Knight Drowned", "钻石剑水鬼骑士");
        add("KNIGHT_DROWNED", "Knight Drowned", "钻石剑水鬼骑士");
        add("Tank Zombie", "Tank Zombie", "重装装甲坦克");
        add("TANK_ZOMBIE", "Tank Zombie", "重装装甲坦克");
        add("Herobrine's Minion", "Herobrine's Minion", "Herobrine 随从");
        add("HEROBRINE_MINION", "Herobrine's Minion", "Herobrine 随从");
        add("Wither Skeleton", "Wither Skeleton", "重装凋灵骷髅");
        add("WITHER_SKELETON", "Wither Skeleton", "重装凋灵骷髅");
        add("Nurse Zombie", "Nurse Zombie", "护士僵尸");
        add("NURSE_ZOMBIE", "Nurse Zombie", "护士僵尸");
        add("Charged Creeper", "Charged Creeper", "高压闪电苦力怕");
        add("CHARGED_CREEPER", "Charged Creeper", "高压闪电苦力怕");
        add("Shady Skeleton", "Shady Skeleton", "潜行隐形骷髅");
        add("SHADY_SKELETON", "Shady Skeleton", "潜行隐形骷髅");
        add("Sentinel", "Sentinel", "潜行哨兵");
        add("SENTINEL", "Sentinel", "潜行哨兵");
        add("Invisible Zombie", "Invisible Zombie", "隐形潜行僵尸");
        add("INVISIBLE_ZOMBIE", "Invisible Zombie", "隐形潜行僵尸");
        add("Fire Lord", "Fire Lord", "烈焰领主");
        add("FIRE_LORD", "Fire Lord", "烈焰领主");
        add("Molten Zombie", "Molten Zombie", "熔岩僵尸");
        add("MOLTEN_ZOMBIE", "Molten Zombie", "熔岩僵尸");
        add("Inferno Pigman", "Inferno Pigman", "烈焰猪人");
        add("INFERNO_PIGMAN", "Inferno Pigman", "烈焰猪人");
        add("Headless Pigman", "Headless Pigman", "无头狂暴猪人");
        add("HEADLESS_PIGMAN", "Headless Pigman", "无头狂暴猪人");
        add("Tank Drowned", "Tank Drowned", "装甲水鬼坦克");
        add("TANK_DROWNED", "Tank Drowned", "装甲水鬼坦克");

        // Tier 2 High Threat Mobs
        add("Li'l Bombie", "Li'l Bombie", "迷你自爆怪");
        add("LIL_BOMBIE", "Li'l Bombie", "迷你自爆怪");
        add("Da Bomb", "Da Bomb", "大爆弹僵尸");
        add("DA_BOMB", "Da Bomb", "大爆弹僵尸");
        add("Bomb Zombie", "Bomb Zombie", "炸弹投掷者");
        add("BOMB_ZOMBIE", "Bomb Zombie", "炸弹投掷者");
        add("Creeper", "Creeper", "苦力怕");
        add("CREEPER", "Creeper", "苦力怕");
        add("Blaze", "Blaze", "烈焰人");
        add("BLAZE", "Blaze", "烈焰人");
        add("Witch", "Witch", "剧毒女巫");
        add("WITCH", "Witch", "剧毒女巫");
        add("Skelefish", "Skelefish", "骷髅蠹虫射手");
        add("SKELEFISH", "Skelefish", "骷髅蠹虫射手");
        add("Werewolf", "Werewolf", "狂暴狼人");
        add("WEREWOLF", "Werewolf", "狂暴狼人");
        add("Zombie Wolf", "Zombie Wolf", "狂暴僵尸狼");
        add("ZOMBIE_WOLF", "Zombie Wolf", "狂暴僵尸狼");
        add("Fire Zombie", "Fire Zombie", "烈焰僵尸");
        add("FIRE_ZOMBIE", "Fire Zombie", "烈焰僵尸");
        add("Wither Zombie", "Wither Zombie", "凋灵僵尸");
        add("WITHER_ZOMBIE", "Wither Zombie", "凋灵僵尸");
        add("Ghast", "Ghast", "轰炸恶魂");
        add("GHAST", "Ghast", "轰炸恶魂");
        add("Iron Golem", "Iron Golem", "装甲铁傀儡");
        add("IRON_GOLEM", "Iron Golem", "装甲铁傀儡");
        add("Clown", "Clown", "高爆小丑");
        add("CLOWN", "Clown", "高爆小丑");
        add("Giant", "Giant", "狂暴巨人");
        add("GIANT", "Giant", "狂暴巨人");
        add("Space Blaster", "Space Blaster", "太空射击兵");
        add("SPACE_BLASTER", "Space Blaster", "太空射击兵");
        add("Baby Prisoner Pigman", "Baby Prisoner Pigman", "极速幼年囚犯猪人");
        add("BABY_PRISONER_PIGMAN", "Baby Prisoner Pigman", "极速幼年囚犯猪人");
        add("Frost Zombie", "Frost Zombie", "寒霜冰冻僵尸");
        add("FROST_ZOMBIE", "Frost Zombie", "寒霜冰冻僵尸");
        add("King Drowned", "King Drowned", "水鬼王");
        add("KING_DROWNED", "King Drowned", "水鬼王");
        add("Human Zombie", "Human Zombie", "狂暴人类僵尸");
        add("HUMAN_ZOMBIE", "Human Zombie", "狂暴人类僵尸");
        add("Murder Zombie", "Murder Zombie", "谋杀狂僵尸");
        add("MURDER_ZOMBIE", "Murder Zombie", "谋杀狂僵尸");
        add("Murder Pigman", "Murder Pigman", "谋杀狂猪人");
        add("MURDER_PIGMAN", "Murder Pigman", "谋杀狂猪人");
        add("Fly Zombie", "Fly Zombie", "飞行烈焰僵尸");
        add("FLY_ZOMBIE", "Fly Zombie", "飞行烈焰僵尸");
        add("Fly Pigman", "Fly Pigman", "飞行烈焰猪人");
        add("FLY_PIGMAN", "Fly Pigman", "飞行烈焰猪人");
        add("Prison Zombie Wolf", "Prison Zombie Wolf", "监狱僵尸狼");
        add("ZOMBIE_WOLF_PRISON", "Prison Zombie Wolf", "监狱僵尸狼");
        add("Prison Drowned", "Prison Drowned", "监狱远程水鬼");
        add("DROWNED_PRISON", "Prison Drowned", "监狱远程水鬼");
        add("Boiler Blaze", "Boiler Blaze", "锅炉烈焰人");
        add("BLAZE_PRISON", "Boiler Blaze", "锅炉烈焰人");
        add("Angry Prisoner Minion", "Angry Prisoner Minion", "暴怒随从");
        add("ANGRY_MINION", "Angry Prisoner Minion", "暴怒随从");

        // Tier 1 Special Mobs
        add("Empowered Zombie", "Empowered Zombie", "强化僵尸");
        add("EMPOWERED_ZOMBIE", "Empowered Zombie", "强化僵尸");
        add("Slime", "Slime", "分裂史莱姆");
        add("SLIME", "Slime", "分裂史莱姆");
        add("Magma Cube", "Magma Cube", "岩浆怪");
        add("MAGMA_CUBE", "Magma Cube", "岩浆怪");
        add("Magma Zombie", "Magma Zombie", "岩浆僵尸");
        add("MAGMA_ZOMBIE", "Magma Zombie", "岩浆僵尸");
        add("Cave Spider", "Cave Spider", "洞穴蜘蛛");
        add("CAVE_SPIDER", "Cave Spider", "洞穴蜘蛛");
        add("Space Grunt", "Space Grunt", "太空步兵");
        add("SPACE_GRUNT", "Space Grunt", "太空步兵");
        add("Worm Zombie", "Worm Zombie", "分裂蠕虫");
        add("WORM_ZOMBIE", "Worm Zombie", "分裂蠕虫");
        add("Chagluglu", "Chagluglu", "漂浮水母怪");
        add("CHAGLUGLU", "Chagluglu", "漂浮水母怪");
        add("Eye Hunter", "Eye Hunter", "猎眼者");
        add("EYE_HUNTER", "Eye Hunter", "猎眼者");
        add("Guard Zombie", "Guard Zombie", "警卫僵尸");
        add("GUARD_ZOMBIE", "Guard Zombie", "警卫僵尸");
        add("Scuba Zombie", "Scuba Zombie", "潜水僵尸");
        add("SCUBA_ZOMBIE", "Scuba Zombie", "潜水僵尸");
        add("Basketball Zombie", "Basketball Zombie", "篮球僵尸");
        add("BASKETBALL_ZOMBIE", "Basketball Zombie", "篮球僵尸");
        add("Prisoner Skeleton", "Prisoner Skeleton", "囚犯骷髅");
        add("PRISONER_SKELETON", "Prisoner Skeleton", "囚犯骷髅");
        add("Celled Pigman Follower", "Celled Pigman Follower", "牢房猪人随从");
        add("CELLED_PIGMAN_FOLLOWER", "Celled Pigman Follower", "牢房猪人随从");
        add("Angry Prisoner Follower", "Angry Prisoner Follower", "暴怒信徒");
        add("ANGRY_FOLLOWER", "Angry Prisoner Follower", "暴怒信徒");
        add("Follower", "Follower", "随从信徒");
        add("FOLLOWER", "Follower", "随从信徒");
        add("Blob", "Blob", "巨型原形怪");
        add("BLOB", "Blob", "巨型原形怪");
        add("Rainbow Zombie", "Rainbow Zombie", "彩虹僵尸");
        add("RAINBOW_ZOMBIE", "Rainbow Zombie", "彩虹僵尸");

        // Tier 0 Common Mobs
        add("Normal Zombie", "Normal Zombie", "普通僵尸");
        add("NORMAL_ZOMBIE", "Normal Zombie", "普通僵尸");
        add("Prisoner Zombie", "Prisoner Zombie", "基础囚犯僵尸");
        add("PRISONER_ZOMBIE", "Prisoner Zombie", "基础囚犯僵尸");
        add("Celled Prisoner Zombie", "Celled Prisoner Zombie", "单间牢房僵尸");
        add("CELLED_PRISONER_ZOMBIE", "Celled Prisoner Zombie", "单间牢房僵尸");
        add("Pig Zombie", "Pig Zombie", "猪人僵尸");
        add("PIG_ZOMBIE", "Pig Zombie", "猪人僵尸");
        add("Prisoner Pigman", "Prisoner Pigman", "基础囚犯猪人");
        add("PRISONER_PIGMAN", "Prisoner Pigman", "基础囚犯猪人");
        add("Celled Prisoner Pigman", "Celled Prisoner Pigman", "单间牢房猪人");
        add("CELLED_PRISONER_PIGMAN", "Celled Prisoner Pigman", "单间牢房猪人");
        add("Alien", "Alien", "外星异形");
        add("ALIEN", "Alien", "外星异形");

        // Enemy Families
        add("ZOMBIE_WOLF_FAMILY", "Zombie Wolf Family", "狼类家族");
        add("PIGMAN_FAMILY", "Pigman Family", "猪人类家族");
        add("SKELETON_FAMILY", "Skeleton Family", "骷髅类家族");
        add("SLIME_FAMILY", "Slime / Magma Family", "史莱姆/岩浆怪家族");
        add("CREEPER_FAMILY", "Creeper Family", "苦力怕家族");
        add("GIANT_FAMILY", "Giant Family", "巨人类家族");
        add("DROWNED_FAMILY", "Drowned Family", "水鬼溺尸家族");
        add("GUARDIAN_FAMILY", "Guardian Laser Family", "守卫者激光家族");
        add("BLAZE_FAMILY", "Blaze Family", "烈焰人家族");
        add("ZOMBIE_BASE_FAMILY", "Base Zombie Family", "基础僵尸家族");

        // =========================================================================
        // CATEGORY 8: POWER-UPS, PERKS & VENDING MACHINES (强化道具与特技机)
        // =========================================================================
        add("Insta-Kill", "Insta-Kill", "瞬杀");
        add("Instant Kill", "Instant Kill", "瞬杀");
        add("INSTANT_KILL", "Instant Kill", "瞬杀");
        add("Max Ammo", "Max Ammo", "满弹药");
        add("MAX_AMMO", "Max Ammo", "满弹药");
        add("Double Gold", "Double Gold", "双倍金币");
        add("DOUBLE_GOLD", "Double Gold", "双倍金币");
        add("Shopping Spree", "Shopping Spree", "大甩卖");
        add("SHOPPING_SPREE", "Shopping Spree", "大甩卖");
        add("Carpenter", "Carpenter", "全图修窗");
        add("CARPENTER", "Carpenter", "全图修窗");
        add("Bonus Gold", "Bonus Gold", "全队奖励金币");
        add("BONUS_GOLD", "Bonus Gold", "全队奖励金币");

        add("Ultimate Machine", "Ultimate Machine", "终极改造机");
        add("ULTIMATE_MACHINE", "Ultimate Machine", "终极改造机");
        add("Flame Bullets", "Flame Bullets", "烈焰子弹");
        add("FLAME_BULLETS", "Flame Bullets", "烈焰子弹");
        add("Frozen Bullets", "Frozen Bullets", "冰冻子弹");
        add("FROZEN_BULLETS", "Frozen Bullets", "冰冻子弹");
        add("Speed Perk", "Speed Perk", "迅捷饮料");
        add("SPEED_PERK", "Speed Perk", "迅捷饮料");
        add("Fast Revive", "Fast Revive", "快速复活");
        add("FAST_REVIVE", "Fast Revive", "快速复活");
        add("Quick Fire", "Quick Fire", "快速射击");
        add("FAST_FIRE", "Quick Fire", "快速射击");
        add("Extra Health", "Extra Health", "额外生命值");
        add("EXTRA_HEALTH", "Extra Health", "额外生命值");
        add("Extra Weapon", "Extra Weapon", "额外武器栏");
        add("EXTRA_WEAPON", "Extra Weapon", "额外武器栏");
        add("Team Machine", "Team Machine", "团队强化机");
        add("TEAM_MACHINE", "Team Machine", "团队强化机");
        add("Power Switch", "Power Switch", "电力开关");
        add("POWER_SWITCH", "Power Switch", "电力开关");

        // =========================================================================
        // CATEGORY 9: ROOMS, LOCATIONS & HAZARDS (全地图房间与危险即死区)
        // =========================================================================
        add("Park Entrance", "Park Entrance", "公园入口");
        add("Alleyway", "Alleyway", "小巷");
        add("Office", "Office", "办公室");
        add("Hotel", "Hotel", "旅馆");
        add("Power Station", "Power Station", "发电厂");
        add("Mansion", "Mansion", "大厦");
        add("Balcony", "Balcony", "阳台");
        add("Great Hall", "Great Hall", "大厅");
        add("Graveyard", "Graveyard", "墓地");
        add("Crypt", "Crypt", "地窖");
        add("Dungeon", "Dungeon", "地牢");
        add("Library", "Library", "图书馆");
        add("Roller Coaster", "Roller Coaster", "过山车");
        add("Attic", "Attic", "阁楼");
        add("Yard", "Yard", "庭院");
        add("Cell Block", "Cell Block", "牢房区");
        add("Cafeteria", "Cafeteria", "食堂");
        add("Showers", "Showers", "浴室");
        add("Roof", "Roof", "天台");
        add("Solitary", "Solitary", "禁闭室");
        add("The Deep", "The Deep", "深渊区");
        add("The Deep Hazard Zone", "The Deep Hazard Zone", "深渊即死危险区");
        add("Unknown", "Unknown", "未知");

        // =========================================================================
        // CATEGORY 10: WEAPONS & ARSENAL (武器库与军火池)
        // =========================================================================
        add("global", "Global", "全局");
        add("globalRange", "Global Range", "全局开火距离");
        add("globalSmooth", "Global Smooth", "全局平滑度");
        add("globalDelay", "Global Delay", "全局开火延迟");
        add("globalPrediction", "Global Prediction", "全局预测");
        add("globalHitbox", "Global Hitbox", "全局射击部位");
        add("globalSwapRange", "Global Swap Range", "全局切换射程");

        add("rifle", "Rifle", "步枪");
        add("rifleRange", "Rifle Range", "步枪开火距离");
        add("rifleSmooth", "Rifle Smooth", "步枪平滑度");
        add("rifleDelay", "Rifle Delay", "步枪开火延迟");
        add("riflePrediction", "Rifle Prediction", "步枪预测");
        add("rifleHitbox", "Rifle Hitbox", "步枪射击部位");
        add("rifleSwapRange", "Rifle Swap Range", "步枪切换射程");

        add("pistol", "Pistol", "手枪");
        add("pistolRange", "Pistol Range", "手枪开火距离");
        add("pistolSmooth", "Pistol Smooth", "手枪平滑度");
        add("pistolDelay", "Pistol Delay", "手枪开火延迟");
        add("pistolPrediction", "Pistol Prediction", "手枪预测");
        add("pistolHitbox", "Pistol Hitbox", "手枪射击部位");
        add("pistolSwapRange", "Pistol Swap Range", "手枪切换射程");

        add("shotgun", "Shotgun", "霰弹枪");
        add("shotgunRange", "Shotgun Range", "霰弹枪开火距离");
        add("shotgunSmooth", "Shotgun Smooth", "霰弹枪平滑度");
        add("shotgunDelay", "Shotgun Delay", "霰弹枪开火延迟");
        add("shotgunPrediction", "Shotgun Prediction", "霰弹枪预测");
        add("shotgunHitbox", "Shotgun Hitbox", "霰弹枪射击部位");
        add("shotgunSwapRange", "Shotgun Swap Range", "霰弹枪切换射程");

        add("sniper", "Sniper", "狙击枪");
        add("sniperRange", "Sniper Range", "狙击枪开火距离");
        add("sniperSmooth", "Sniper Smooth", "狙击枪平滑度");
        add("sniperDelay", "Sniper Delay", "狙击枪开火延迟");
        add("sniperPrediction", "Sniper Prediction", "狙击枪预测");
        add("sniperHitbox", "Sniper Hitbox", "狙击枪射击部位");
        add("sniperSwapRange", "Sniper Swap Range", "狙击枪切换射程");

        add("rocket", "Rocket", "火箭筒");
        add("rocketRange", "Rocket Range", "火箭筒开火距离");
        add("rocketSmooth", "Rocket Smooth", "火箭筒平滑度");
        add("rocketDelay", "Rocket Delay", "火箭筒开火延迟");
        add("rocketPrediction", "Rocket Prediction", "火箭筒预测");
        add("rocketHitbox", "Rocket Hitbox", "火箭筒射击部位");
        add("rocketSwapRange", "Rocket Swap Range", "火箭筒切换射程");

        add("golddigger", "GoldDigger", "淘金者");
        add("golddiggerRange", "GoldDigger Range", "淘金者开火距离");
        add("golddiggerSmooth", "GoldDigger Smooth", "淘金者平滑度");
        add("golddiggerDelay", "GoldDigger Delay", "淘金者开火延迟");
        add("golddiggerPrediction", "GoldDigger Prediction", "淘金者预测");
        add("golddiggerHitbox", "GoldDigger Hitbox", "淘金者射击部位");
        add("golddiggerSwapRange", "GoldDigger Swap Range", "淘金者切换射程");

        add("flamethrower", "Flamethrower", "火焰喷射器");
        add("flamethrowerRange", "Flamethrower Range", "火焰喷射器开火距离");
        add("flamethrowerSmooth", "Flamethrower Smooth", "火焰喷射器平滑度");
        add("flamethrowerDelay", "Flamethrower Delay", "火焰喷射器开火延迟");
        add("flamethrowerPrediction", "Flamethrower Prediction", "火焰喷射器预测");
        add("flamethrowerHitbox", "Flamethrower Hitbox", "火焰喷射器射击部位");
        add("flamethrowerSwapRange", "Flamethrower Swap Range", "火焰喷射器切换射程");

        add("puncher", "Puncher", "重击拳套");
        add("puncherRange", "Puncher Range", "重击拳套开火距离");
        add("puncherSmooth", "Puncher Smooth", "重击拳套平滑度");
        add("puncherDelay", "Puncher Delay", "重击拳套开火延迟");
        add("puncherPrediction", "Puncher Prediction", "重击拳套预测");
        add("puncherHitbox", "Puncher Hitbox", "重击拳套射击部位");
        add("puncherSwapRange", "Puncher Swap Range", "重击拳套切换射程");

        add("rainbow", "Rainbow", "彩虹枪");
        add("rainbowRange", "Rainbow Range", "彩虹枪开火距离");
        add("rainbowSmooth", "Rainbow Smooth", "彩虹枪平滑度");
        add("rainbowDelay", "Rainbow Delay", "彩虹枪开火延迟");
        add("rainbowPrediction", "Rainbow Prediction", "彩虹枪预测");
        add("rainbowHitbox", "Rainbow Hitbox", "彩虹枪射击部位");
        add("rainbowSwapRange", "Rainbow Swap Range", "彩虹枪切换射程");

        add("zapper", "Zapper", "僵尸电击器");
        add("zapperRange", "Zapper Range", "僵尸电击器开火距离");
        add("zapperSmooth", "Zapper Smooth", "僵尸电击器平滑度");
        add("zapperDelay", "Zapper Delay", "僵尸电击器开火延迟");
        add("zapperPrediction", "Zapper Prediction", "僵尸电击器预测");
        add("zapperHitbox", "Zapper Hitbox", "僵尸电击器射击部位");
        add("zapperSwapRange", "Zapper Swap Range", "僵尸电击器切换射程");

        add("elder", "Elder", "接骨木枪");
        add("elderRange", "Elder Range", "接骨木枪开火距离");
        add("elderSmooth", "Elder Smooth", "接骨木枪平滑度");
        add("elderDelay", "Elder Delay", "接骨木枪开火延迟");
        add("elderPrediction", "Elder Prediction", "接骨木枪预测");
        add("elderHitbox", "Elder Hitbox", "接骨木枪射击部位");
        add("elderSwapRange", "Elder Swap Range", "接骨木枪切换射程");

        add("dbarrel", "Dbarrel", "双管霰弹枪");
        add("dbarrelRange", "Dbarrel Range", "双管霰弹枪开火距离");
        add("dbarrelSmooth", "Dbarrel Smooth", "双管霰弹枪平滑度");
        add("dbarrelDelay", "Dbarrel Delay", "双管霰弹枪开火延迟");
        add("dbarrelPrediction", "Dbarrel Prediction", "双管霰弹枪预测");
        add("dbarrelHitbox", "Dbarrel Hitbox", "双管霰弹枪射击部位");
        add("dbarrelSwapRange", "Dbarrel Swap Range", "双管霰弹枪切换射程");

        add("electric", "Electric", "电击枪");
        add("electricRange", "Electric Range", "电击枪开火距离");
        add("electricSmooth", "Electric Smooth", "电击枪平滑度");
        add("electricDelay", "Electric Delay", "电击枪开火延迟");
        add("electricPrediction", "Electric Prediction", "电击枪预测");
        add("electricHitbox", "Electric Hitbox", "电击枪射击部位");
        add("electricSwapRange", "Electric Swap Range", "电击枪切换射程");

        // =========================================================================
        // CATEGORY 11: DETECTION CONFIDENCE & CLASSIFICATIONS (置信度与实体分类)
        // =========================================================================
        add("CONFIRMED_CONFIDENCE", "Confirmed (Official/Authoritative)", "已确认(官方/权威)");
        add("VERIFIED_CONFIDENCE", "Verified In-game", "已实测验证");
        add("PROBABLE_CONFIDENCE", "Probable", "高度可信");
        add("UNVERIFIED_CONFIDENCE", "Unverified/Speculative", "未验证/推测");
        add("UNKNOWN_CONFIDENCE", "Unknown", "未知/未收录");

        add("FINAL_BOSS_CLASS", "Final Boss", "最终Boss");
        add("BOSS_CLASS", "Map Boss", "关卡Boss");
        add("MINI_BOSS_CLASS", "Mini-Boss", "精英小Boss");
        add("CRITICAL_ENEMY_CLASS", "Critical Enemy", "极高危敌人");
        add("SPECIAL_ENEMY_CLASS", "Special Enemy", "特殊功能敌人");
        add("FAST_ENEMY_CLASS", "Fast Rush Enemy", "高速突进敌人");
        add("RANGED_ENEMY_CLASS", "Ranged Enemy", "远程射击敌人");
        add("EXPLOSIVE_ENEMY_CLASS", "Explosive Enemy", "自爆爆炸敌人");
        add("NORMAL_ENEMY_CLASS", "Normal Enemy", "普通敌人");
        add("SUMMONED_ENEMY_CLASS", "Summoned Minion", "召唤随从");

        // =========================================================================
        // CATEGORY 12: GAME MESSAGES & STATUSES (战局事件、结算与状态)
        // =========================================================================
        add("Game Over", "Game Over", "游戏结束");
        add("Victory", "Victory", "胜利");
        add("Defeat", "Defeat", "失败");
        add("All players died", "All players died", "全员阵亡");
        add("was knocked down!", "was knocked down!", "倒地了！");
        add("was revived by", "was revived by", "已被复活");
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
