package zomrat.clientother.util.text;

import zomrat.clientother.module.modules.ClientTheme;

import java.util.HashMap;
import java.util.Map;

public class I18n {
    private static final Map<String, String> EN_DICT = new HashMap<>();
    private static final Map<String, String> CN_DICT = new HashMap<>();
    private static final Map<String, String> EN_DESC_DICT = new HashMap<>();
    private static final Map<String, String> CN_DESC_DICT = new HashMap<>();

    static {
        // =========================================================================
        // 1. 客户端核心系统与界面基础词条 (Client Core & GUI)
        // =========================================================================
        add("Rage", "Rage", "暴力");
        add("Render", "Render", "渲染");
        add("Player", "Player", "玩家");
        add("Theme", "Theme", "主题");
        add("Configs", "Configs", "配置");
        add("Scripts", "Scripts", "脚本");
        add("Edit HUD", "Edit HUD", "编辑 HUD");
        add("Reset Layout", "Reset Layout", "重置默认布局");
        add("Done", "Done", "完成");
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
        add("Hold", "Hold", "按住生效");
        add("ON", "ON", "开启");
        add("OFF", "OFF", "关闭");
        add("NONE", "NONE", "无");
        add("Debug", "Debug", "调试");
        add("Debug [ON]", "Debug [ON]", "调试 [开启]");
        add("Drag to adjust | Right-click to edit", "Drag to adjust | Right-click to edit", "拖拽调整 | 右键调节");
        add("XY Center Snapped", "XY Center Snapped", "XY中心吸附");
        add("X Center Snapped", "X Center Snapped", "X中心吸附");
        add("Y Center Snapped", "Y Center Snapped", "Y中心吸附");

        // Theme 模块属性与模式值
        addProperty("ClientTheme", "Color Mode", "Color Mode", "颜色模式", "Select color cycle mode.", "选择客户端整体界面的主题颜色渐变模式。");
        addProperty("ClientTheme", "Font", "Font", "字体选择", "Select GUI font typeface.", "选择客户端界面使用的字体类型。");
        addProperty("ClientTheme", "Language", "Language", "语言 (Language)", "Select UI language (English / Chinese).", "切换客户端界面显示语言。");
        addProperty("ClientTheme", "Color Speed", "Color Speed", "渐变速度", "Animation speed for rainbow and gradients.", "主题颜色流转和渐变切换的速度。");
        addProperty("ClientTheme", "Color Saturation", "Color Saturation", "颜色饱和度", "Saturation percentage for theme colors.", "主题颜色的鲜艳度与饱和度百分比。");
        addProperty("ClientTheme", "Color Brightness", "Color Brightness", "颜色亮度", "Brightness percentage for theme colors.", "主题颜色的明度与亮度百分比。");
        addProperty("ClientTheme", "Single Color", "Single Color", "纯色主题", "Primary accent color for Single mode.", "纯色模式下生效的主题高亮颜色。");
        addProperty("ClientTheme", "Custom Color 1", "Custom Color 1", "自定义颜色 1", "First gradient color.", "双色/三色渐变模式下的第一起始颜色。");
        addProperty("ClientTheme", "Custom Color 2", "Custom Color 2", "自定义颜色 2", "Second gradient color.", "双色/三色渐变模式下的第二过渡颜色。");
        addProperty("ClientTheme", "Custom Color 3", "Custom Color 3", "自定义颜色 3", "Third gradient color.", "三色渐变模式下的第三终止颜色。");
        addProperty("ClientTheme", "Show Announcement", "Show Announcement", "显示公告", "Display server announcement in ClickGUI.", "在 ClickGUI 界面中显示服务器最新公告。");
        addProperty("ClientTheme", "Show Tooltips", "Show Tooltips", "显示提示框", "Display helpful tooltips when hovering options.", "鼠标悬停在模块或属性上时显示详细的说明提示框。");
        addProperty("ClientTheme", "ClickGui Scale", "ClickGui Scale", "GUI 缩放比例", "Scale sizing for ClickGUI window.", "调整 ClickGUI 界面整体的缩放大小。");

        // Mode values
        add("SINGLE", "Single", "纯色");
        add("RAINBOW", "Rainbow", "彩虹");
        add("CHROMA", "Chroma", "色相流动");
        add("ASTOLFO", "Astolfo", "粉蓝渐变");
        add("CUSTOM1", "Custom 1", "双色渐变 1");
        add("CUSTOM12", "Custom 2", "双色渐变 2");
        add("CUSTOM123", "Custom 3", "三色渐变");
        add("English", "English", "英文");
        add("Chinese", "Chinese", "中文");
        add("50%", "50%", "迷你");
        add("100%", "100%", "标准");
        add("150%", "150%", "中等");
        add("200%", "200%", "特大");

        // =========================================================================
        // 2. 战斗与暴力模块 (Combat & Rage)
        // =========================================================================
        addModule("Rage", "Rage", "暴力",
                "Powerful combat assistant. Features silent aim, dynamic prediction, auto-fire, and weapon-specific tuning.",
                "暴力机器人 包含人性化 自动切换 预测 和武器库。");
        addModule("AutoRevive", "AutoRevive", "自动救援",
                "Automatically approaches and revives downed teammates to minimize squad wipes.",
                "靠近队友自动救援。");
        addModule("BabyZombieWarning", "BabyZombieWarning", "小僵尸预警",
                "Renders a high-visibility warning indicator and audio alert around dangerous baby zombies.",
                "在屏幕上用显眼的警告标记提示附近的小僵尸。");

        // Rage 全局属性
        addProperty("Rage", "SilentAim", "SilentAim", "静默自瞄",
                "Aims and fires server-side without altering your local camera view.",
                "静默自瞄：在服务器端自动对准敌人并开火，但在你本地的屏幕上视角完全不改变。");
        addProperty("Rage", "AutoFire", "AutoFire", "自动开火",
                "Automatically clicks attack button when aimbot locks onto a valid target.",
                "自动开火对的很简单的自动开火就这样。");
        addProperty("Rage", "ForceFire", "ForceFire", "强制开火",
                "Forces weapon fire even if aim is not perfectly aligned. Good for close quarters.",
                "字面意思");
        addProperty("Rage", "FireDelay(ms)", "FireDelay(ms)", "开火延迟(ms)",
                "Minimum millisecond delay between consecutive shots.",
                "每次开火之间的最小毫秒延迟，防止发包异常被检测。");
        addProperty("Rage", "Swap", "Swap", "自动切枪(DPS)",
                "Cycles weapons after firing to maximize DPS and avoid empty ammo downtime.",
                "开火后自动切换下一把武器最大化输出；当子弹耗尽或目标超出射程时强制切枪。");
        addProperty("Rage", "SwapDelay(ms)", "SwapDelay(ms)", "切枪延迟(ms)",
                "Delay before firing after switching weapons.",
                "切换武器后等待多久才能再次射击。");
        addProperty("Rage", "Prediction", "Prediction", "动态预判",
                "Calculates target velocity and trajectory to aim ahead of their movement.",
                "动态预判：根据目标当前的移动速度和方向，提前瞄准其下一步的位置。");
        addProperty("Rage", "PredictDelay(ms)", "PredictDelay(ms)", "预判延迟补偿",
                "Latency compensation parameter for prediction.",
                "预判时考虑的延迟补偿时间，Ping 较高时可适当调大。");
        addProperty("Rage", "SaveOne", "SaveOne", "保留一个僵尸",
                "Avoids firing the last bullet to prevent vanilla forced reload sequences.",
                "保留一个僵尸");
        addProperty("Rage", "WallCheck", "WallCheck", "掩体检测",
                "Prevents aiming or shooting if line of sight is obstructed by walls.",
                "穿墙检测：如果目标在墙后（视线被遮挡），则不进行瞄准或开火。");
        addProperty("Rage", "MovementFix", "MovementFix", "移动修复",
                "Ensures keyboard movement follows screen view rather than silent aim angles.",
                "移动修复：在静默自瞄开启时，保证你的键盘移动方向和你的屏幕视角一致，而不是和自瞄方向一致。");
        addProperty("Rage", "QuadraticRandom", "QuadraticRandom", "二次随机平滑",
                "Adds subtle natural mouse movement jitter to the aim trajectory.",
                "二次随机平滑：让自瞄的轨迹带有一点点人类鼠标微动的随机性。");
        addProperty("Rage", "FOV", "FOV", "自瞄视野(FOV)",
                "Field of View radius around crosshair within which targets can be locked.",
                "视野范围 (Field of View)：只有在屏幕准星这个角度范围内的敌人才会被自瞄锁定。");
        addProperty("Rage", "AimJitter", "AimJitter", "瞄准抖动",
                "Simulates human hand tremors to decrease spectator suspicion.",
                "瞄准抖动幅度：模拟人类手抖，降低被旁观者看出的概率。");
        addProperty("Rage", "Humanized", "Humanized", "拟人化平滑",
                "Applies humanized acceleration and drag to weapon aim curves.",
                "拟人化：整体让自瞄的平滑度、加速度更像是一个真实玩家在拉枪。");
        addProperty("Rage", "Priority", "Priority", "目标优先级",
                "Priority criteria for target selection (Distance, Health, FOV).",
                "设置自动瞄准时选择目标的优先级标准（如：距离最近、血量最低、FOV最小等）。");
        addProperty("Rage", "DefaultAimPos", "DefaultAimPos", "默认瞄准部位",
                "Body part to lock onto (Head, Chest, Feet).",
                "设置自瞄默认瞄准的部位（如头部、胸部等）。");

        // Rage 枪械子标签
        add("global", "Global", "全局通用");
        add("pistol", "Pistol", "手枪");
        add("rifle", "Rifle", "步枪");
        add("shotgun", "Shotgun", "霰弹枪");
        add("flame", "Flamethrower", "烈焰喷射器");
        add("soaker", "Water Soaker", "水枪");
        add("sniper", "Sniper", "狙击枪");
        add("rocket", "Rocket", "火箭筒");
        add("dart", "Dart Gun", "吹箭枪");
        add("rainbow", "Rainbow Gun", "彩虹枪");
        add("goldDigger", "Gold Digger", "黄金枪");
        add("zapper", "Zapper", "电击枪");
        add("elder", "Elder Gun", "远古守护枪");
        add("dbarrel", "Double Barrel", "双管猎枪");

        // 枪械独立参数后缀
        add("Range", "Range", "生效射程");
        add("Smooth", "Smooth", "平滑度");
        add("Delay", "Delay", "开火延迟");
        add("Hitbox", "Hitbox", "目标部位");
        add("Prediction", "Prediction", "弹道预判");
        add("SwapRange", "SwapRange", "速切射程");

        // =========================================================================
        // 3. 视觉与渲染模块 (Render & Visuals)
        // =========================================================================
        addModule("ESP", "ESP", "实体透视",
                "Extra Sensory Perception. Draws 2D/3D boxes, health bars, and glow outlines on entities.",
                "实体透视可绘制 2D/3D 方框、血条、护甲");
        addModule("DownedESP", "DownedESP", "倒地队友透视",
                "Highlights downed teammates needing revival with bounding boxes and glowing indicators.",
                "倒地队友透视：高亮显示倒地需要复活的队友");
        addModule("Chams", "Chams", "模型上色",
                "Renders entities in glowing textures or solid colors through walls.",
                "将实体渲染为纯色或者带有透视效果的发光模型，隔墙也能看清动作。");
        
        addModule("NameTags", "NameTags", "名牌标签",
                "Renders enlarged, unobstructed name, health, and distance tags above entities.",
                "在玩家和实体的头顶渲染更大、更清晰、不受遮挡的名字和血量信息。");
        addProperty("NameTags", "Scale", "Scale", "缩放比例",
                "Adjusts the overall rendering scale of NameTags.",
                "调节名牌标签的整体渲染大小缩放比例。");
        addProperty("NameTags", "Through Walls", "Through Walls", "隔墙透视",
                "Renders NameTags through obstacles and walls.",
                "允许名牌标签穿透方块和墙壁显示。");
        addProperty("NameTags", "Powerup Mob", "Powerup Mob", "加成怪标识",
                "Identifies and highlights powerup-dropping zombies with special golden tags.",
                "根据掉落规律智能识别并高亮标记即将掉落加成道具的目标怪物。");
        addProperty("NameTags", "Armor", "Armor", "装备显示",
                "Renders held and equipped armor/items above the NameTag.",
                "在名牌上方居中显示手持物品与穿戴防具。");
        addProperty("NameTags", "Effects", "Effects", "药水状态",
                "Renders active potion effect icons above the NameTag.",
                "在名牌上方显示当前生效的药水效果图标。");
        addModule("HighLight", "HighLight", "目标轮廓高亮",
                "Highlights hovered block and entity outlines with translucent fills.",
                "高亮显示准星当前所指的目标或方块轮廓与填充面，透视隔墙亦可清晰可见。");
        addModule("Crosshair", "Crosshair", "自定义准星",
                "Customizable modern dynamic crosshair with hit marker feedback.",
                "高度可定制的现代化准星，支持移动扩散、中心圆点、命中打击反馈与主题色联动。");
        addModule("BreadCrumbs", "BreadCrumbs", "粒子轨迹足迹",
                "Spawns smooth fading particle trails where the player walks.",
                "在玩家走过的地方留下平滑淡出的彩色粒子轨迹足迹。");
        addModule("JumpCircles", "JumpCircles", "跳跃落地光环",
                "Spawns expanding ground shockwave ripple rings upon landing from jumps.",
                "当玩家跳跃落地时，在地面生成向外扩散的波纹光环特效。");
        addModule("KillEffect", "KillEffect", "击杀特效",
                "Triggers lightning, explosions, blood splatter, and sound effects on kills.",
                "击杀敌人时触发雷击、爆炸、溅血粒子与震撼音效等多重击杀特效。");
        addModule("TargetMarker", "TargetMarker", "锁定目标光柱",
                "Renders spinning target circles and beacon light pillars on locked targets.",
                "在当前自瞄锁定或正在攻击的目标脚底生成旋转光盘与通天光柱标记。");
        addModule("BulletTrails", "BulletTrails", "子弹轨迹",
                "Visual bullet tracer trails to help adjust aim and prediction.",
                "渲染出每一发子弹的飞行轨迹");
        addModule("FlameTrail", "FlameTrail", "火焰拖尾",
                "Spawns flame particle trails behind the player.",
                "在玩家身后生成火焰粒子拖尾特效。");
        addModule("HurtColor", "HurtColor", "受击变色",
                "Customizes damage flashing color and opacity on hurt entities.",
                "自定义实体受到伤害时的变色效果（可跟随主题色或自定义颜色）。");
        addModule("Ambience", "Ambience", "环境与时间",
                "Customizes local world time and weather ambience (day, night, storm).",
                "自定义本地游戏时间与天气环境（支持白昼、黄昏、黑夜、晴天、雷雨等）。");
        addModule("ViewModel", "ViewModel", "第一人称模型调节",
                "Adjusts first-person held weapon X/Y/Z offsets, scale, and swing speed.",
                "第一人称手持模型精细调节：自定义武器手部在屏幕上的 X/Y/Z 偏移、缩放大小、旋转角度及挥手速率。");
        addModule("MotionCamera", "MotionCamera", "惯性相机",
                "Dynamic inertia camera with smooth physics roll, tilt, and view bobbing.",
                "动态惯性相机与平滑运镜：在移动、走位与转动视角时添加平滑物理倾斜与动感沉浸体验。");
        addModule("SkinLayers3D", "SkinLayers3D", "立体皮肤",
                "Renders second skin layers (jacket, sleeves, pants) as 3D voxels.",
                "字面意思");
        addModule("FullBright", "FullBright", "全图夜视",
                "Removes world darkness and keeps all areas fully lit.",
                "夜视仪。移除游戏中的黑暗迷雾，使所有区域保持最亮状态。");
        addModule("NoHurtCam", "NoHurtCam", "无受击镜头晃动",
                "Disables camera shake when taking damage for steady crosshair control.",
                "关闭受伤时的屏幕摇晃和反胃效果，保持战斗时的视角稳定。");
        addModule("ViewClip", "ViewClip", "视角防阻挡",
                "Allows third-person camera to clip through blocks without snapping close.",
                "允许在第三人称视角下，镜头穿透墙壁而不是被墙壁推近。");
        addModule("Radar", "Radar", "俯视雷达",
                "2D top-down minimap radar showing nearby enemy and teammate positions.",
                "在屏幕上显示一个 2D 雷达，俯瞰周围所有敌人的位置分布。");
        
        
        addModule("DroppedPowerUpESP", "DroppedPowerUpESP", "加成透视",
                "Renders ClickGUI-styled 3D floating tag over dropped Power-Ups with live countdown.",
                "在地面掉落的加成道具正上方渲染与 ClickGUI 风格一致的 3D 浮空小窗口与倒计时。");
        addProperty("DroppedPowerUpESP", "Through Walls", "Through Walls", "隔墙透视",
                "Renders the 3D tag through obstacles and walls.",
                "允许透视穿透墙壁与障碍物显示加成小窗口。");
        
        
        
        addModule("LastMobWarning", "LastMobWarning", "留怪保护",
                "Highlights the last surviving zombie with a 3D tag and prevents RageBot from accidentally killing it.",
                "在当波存活的最后 1 只僵尸头顶渲染 3D 悬浮标签，并联动 RageBot 自动停火保护防止误杀切波。");
        addProperty("LastMobWarning", "Through Walls", "Through Walls", "隔墙透视",
                "Renders the 3D tag through obstacles and walls.",
                "允许透视穿透墙壁与障碍物显示留怪标签。");
        addModule("GhostTeammates", "GhostTeammates", "防挡视野",
                "Hides nearby teammates within close distance to prevent blocking your line of sight.",
                "当队友贴近身前时将其隐藏/半透明化，防止在狭窄通道与射击时遮挡视线。");
        addProperty("GhostTeammates", "Distance", "Distance", "触发距离",
                "Distance threshold to hide teammates.",
                "隐藏近身队友的距离阈值。");
        addModule("ItemPhysics", "ItemPhysics", "掉落物理模拟",
                "Gives dropped items realistic physics rotations and ground-lying orientations.",
                "使地面掉落物具有更加逼真的物理旋转与平躺着地效果。");

        // 渲染通用属性
        addProperty("Crosshair", "Length", "Length", "准星长度", "Length of crosshair lines.", "准星四向线条的长度。");
        addProperty("Crosshair", "Thickness", "Thickness", "准星粗细", "Thickness of crosshair lines.", "准星线条的粗细。");
        addProperty("Crosshair", "Gap", "Gap", "准星间隙", "Gap distance from crosshair center.", "准星中心留空的间隙距离。");
        addProperty("Crosshair", "CenterDot", "CenterDot", "中心圆点", "Draws a precise aiming dot at screen center.", "在准星最中心绘制一个精确瞄准小圆点。");
        addProperty("Crosshair", "DynamicSpread", "DynamicSpread", "动态扩散", "Dynamically widens crosshair while moving or in air.", "在角色移动、疾跑或处于空中时动态扩散准星间距。");
        addProperty("Crosshair", "HitMarker", "HitMarker", "打击反馈", "Pops up an X hit marker when bullets hit enemies.", "在成功击中敌人时，准星周围弹出 X 型打击反馈标记。");

        addProperty("ESP", "Mode", "Mode", "透视模式", "2D/3D Box or Fill style.", "选择该模块的表现模式（如 2D框、3D框、填充等）。");
        addProperty("ESP", "Box", "Box", "方框透视", "Draws bounding box around entities.", "绘制实体的外边框。");
        addProperty("ESP", "HealthBar", "HealthBar", "血条透视", "Renders vertical health bar next to entities.", "在实体的一侧渲染一个彩色的血条，直观反映其剩余生命值。");
        addProperty("ESP", "Armor", "Armor", "护甲显示", "Displays entity armor icons.", "显示实体的护甲值或装备图标。");
        addProperty("ESP", "Distance", "Distance", "距离文本", "Displays distance in meters to target.", "在目标信息旁边显示你和目标之间的确切距离。");
        addProperty("ESP", "Skeleton", "Skeleton", "骨骼透视", "Renders entity bone structure lines.", "绘制实体的关节与骨骼连线。");
        addProperty("ESP", "Glow", "Glow", "边缘发光", "Adds an outer glow bloom around entities.", "为渲染的元素添加一层发光的泛光特效。");

        // =========================================================================
        // 4. 玩家与工具模块 (Player & Utility)
        // =========================================================================
        addModule("FreeLook", "FreeLook", "自由视角",
                "Freely orbit your 360° camera without altering movement or character aim.",
                "frrrrrrrrrrrrrrrrrreeeeeeeeeeeeeeeeeeelooooooooooooookkk！！！！！！！！！！！！。");
        addModule("FreeCam", "FreeCam", "灵魂出窍",
                "Leaves a dummy body behind while flying through walls in 3D noclip mode.",
                "自由相机（灵魂出窍）：将肉身留在原地，视角脱体并在三维空间中穿墙自由飞行侦察。");
        addModule("HologramFixer", "HologramFixer", "全息防卡枪",
                "Fixes gun jamming/misfires caused by invisible armor stand holograms in Hypixel Zombies.",
                "全息防卡枪：修复准星掠过倒地救援字、门洞购买全息盔甲架时导致的吞子弹与卡枪哑火问题。");
        addProperty("HologramFixer", "Only in Zombies", "Only in Zombies", "仅在僵尸模式生效",
                "Only activates hologram bypass inside Hypixel Zombies games.",
                "仅在 Hypixel 僵尸末日对局中启用全息防卡枪。");
        addProperty("HologramFixer", "Exclude Sword", "Exclude Sword", "排除近战武器",
                "Does not intercept when holding swords to allow normal blocking/skills.",
                "手持铁剑/近战武器时不拦截，保留原版右键格挡与技能行为。");
        addModule("PerspectiveFollowing", "PerspectiveFollowing", "视角随动",
                "Enhances view bobbing and camera sway while moving for dynamic immersion.",
                "走动时增强视角摇晃与镜头随动幅度，提供更强烈的动感。");
        addModule("AiAssistant", "AiAssistant", "AI助手",
                "DeepSeek AI assistant: Type .ai in chat to ask tactics with live health and weapon armory context.",
                "DeepSeek AI ");
        addModule("NameHider", "NameHider", "名字隐藏",
                "Replaces your real username locally for recording and stream privacy.",
                "名字隐藏：在本地将你的真实名字（以及其他玩家名字）替换为你自定义的假名，录制视频与直播时防止暴露真实 ID。在 ClickGui 中直接点击输入框即可修改假名。");
        addModule("ChatBypass", "ChatBypass", "聊天防屏蔽",
                "Uses homoglyphs to bypass chat word filters and censors on servers.",
                "聊天绕过：使用同形异义特殊字符自动替换聊天中的敏感词汇与屏蔽字，自由畅聊无惧服务器聊天过滤器。");
        addModule("VisualAntiAim", "VisualAntiAim", "反自瞄（只有视觉）",
                "Pure client-side cosmetic model spinbot/jitter animations with 0% ban risk.",
                "视觉假身/自旋 (Visual Anti-Aim)：纯本地客户端模型特效，支持自旋、抖动、背对、鬼畜乱晃与波浪等动作。不修改任何网络发包，绝对 0 Flag 零反作弊风险。");

        // 玩家属性
        addProperty("VisualAntiAim", "YawMode", "YawMode", "水平偏航模式",
                "Horizontal yaw animation mode (Spin, Jitter, Reverse, Derp, Sideways).",
                "水平偏航角动画模式（Spin 自旋 / Jitter 左右抖动 / Reverse 180°背身 / Derp 乱晃 / Sideways 90°侧身）。");
        addProperty("VisualAntiAim", "PitchMode", "PitchMode", "垂直俯仰模式",
                "Vertical pitch animation mode (Normal, Down, Up, Jitter, Wave).",
                "垂直俯仰角动画模式（Normal 正常 / Down 低头 / Up 仰天 / Jitter 上下快速摆动 / Wave 波浪起伏）。");
        addProperty("VisualAntiAim", "SpinSpeed", "SpinSpeed", "自旋速度", "Rotation speed per tick.", "自旋角速度（度/Tick）。");
        addProperty("VisualAntiAim", "JitterRange", "JitterRange", "抖动幅度", "Angle deviation range for Jitter.", "左右抖动角度偏离范围。");
        addProperty("VisualAntiAim", "BodySync", "BodySync", "身体同步", "Sync torso rotation with head.", "身体躯干是否与头部同步旋转。");
        addProperty("VisualAntiAim", "OnlyThirdPerson", "OnlyThirdPerson", "仅第三人称", "Only activate visual changes in F5 view.", "仅在 F5 第三人称视角或 GUI 纸娃娃中生效。");
        addProperty("VisualAntiAim", "ResetOnAttack", "ResetOnAttack", "攻击时回正", "Smoothly reset angles when attacking.", "当按下攻击键时自动平滑回正，保证出刀与射击姿态自然。");

        // =========================================================================
        // 5. 平视显示器与指示器系统 (HUD & Indicators)
        // =========================================================================
        addModule("HUD", "HUD", "平视显示器(HUD)",
                "Head-Up Display: Manages Zombies Info, Boss Threat, Lucky Chest, Revive, Evac, Buffs, etc.",
                "平视显示器（Head-Up Display）。提供游戏内的数据覆盖层，如目标信息、金钱、Boss威胁指示、幸运箱定位等。可以在 ClickGui 中右击调整细节，或在【编辑 HUD】中可视化拖拽。");
        addModule("GuiModule", "GuiModule", "图形界面",
                "Configures ClickGUI appearance and interactive behaviors.",
                "图形界面配置。管理 ClickGui 本身的行为表现。");

        // HUD 指示器全量命名与右键子属性
        add("Watermark", "Watermark", "水印");

        add("Zombies Info", "Zombies Info", "僵尸信息看板");
        add("Show Round", "Show Round", "显示波次");
        add("Show Zombies Left", "Show Zombies Left", "显示剩余怪物");
        add("Show Difficulty", "Show Difficulty", "显示难度");
        add("Show Area", "Show Area", "显示区域");

        add("Spawn Times", "Spawn Times", "波次刷新时间");
        add("Alien Spawn Order", "Alien Spawn Order", "外星刷新队列");
        add("Speedrun Timer", "Speedrun Timer", "速通计时");
        add("DPS Counter", "DPS Counter", "秒伤统计");

        add("Threat Indicator", "Threat Indicator", "Boss/威胁指示器");
        add("Threat Name", "Threat Name", "威胁名称");
        add("Threat Level", "Threat Level", "威胁等级");
        add("Threat Distance", "Threat Distance", "威胁距离");
        add("Threat Direction", "Threat Direction", "威胁方向");
        add("Threat HP Bar", "Threat HP Bar", "威胁血量条");
        add("Threat HP Text", "Threat HP Text", "威胁血量文本");

        add("Lucky Chest Indicator", "Lucky Chest Indicator", "幸运箱指示器");
        add("Lucky Chest Room", "Lucky Chest Room", "显示宝箱房间");
        add("Lucky Chest Distance", "Lucky Chest Distance", "显示宝箱距离");
        add("Lucky Chest Direction", "Lucky Chest Direction", "显示宝箱方向");

        add("Revive Beacon Indicator", "Revive Beacon Indicator", "队友倒地救援指示器");
        add("Revive Name", "Revive Name", "显示队友名称");
        add("Revive Distance", "Revive Distance", "显示救援距离");
        add("Revive Direction", "Revive Direction", "显示救援方向");
        add("Revive Timer", "Revive Timer", "显示救援倒计时");

        add("Escape & Hazard Indicator", "Escape & Hazard Indicator", "撤离与危险区指示器");
        add("Escape Timer", "Escape Timer", "显示撤离倒计时");
        add("Hazard Alert", "Hazard Alert", "显示危险区警报");

        add("Power-Up Indicator", "Power-Up Indicator", "强化增益指示器");
        add("Power-Up Name", "Power-Up Name", "道具名称");
        add("Power-Up Time", "Power-Up Time", "道具倒计时");

        add("TargetHUD", "TargetHUD", "目标血条面板");
        add("TargetHUD Name", "TargetHUD Name", "目标名称");
        add("TargetHUD HP Text", "TargetHUD HP Text", "目标血量文本");
        add("TargetHUD HP Bar", "TargetHUD HP Bar", "目标血条动画");

        add("Gold Indicator", "Gold Indicator", "金钱跳字指示器");
        add("Gold Show Text", "Gold Show Text", "显示金币文本");

        add("Rage Indicator", "Rage Indicator", "暴力切枪状态指示器");
        add("Rage Swap", "Rage Swap", "显示自动切枪");
        add("Rage SilentAim", "Rage SilentAim", "显示静默自瞄");

        add("HUD Animations", "HUD Animations", "HUD 平滑动画");

        // 指示器内文字词条
        add("LUCKY CHEST", "LUCKY CHEST", "幸运箱");
        add("REVIVE", "REVIVE", "救援信标");
        add("ESCAPE", "ESCAPE", "撤离序列");
        add("HAZARD", "HAZARD", "危险即死区");
        add("Helicopter", "Helicopter", "直升机");
        add("The Deep Water", "The Deep Water", "深渊即死水域");
        add("Roof", "Roof", "天台");
        add("FRONT", "FRONT", "正前");
        add("BEHIND", "BEHIND", "身后");
        add("Round", "Round", "回合");
        add("Zombies Left: ", "Zombies Left: ", "剩余怪物: ");
        add("Diff: ", "Diff: ", "难度: ");
        add("Area: ", "Area: ", "区域: ");
        add("Kills", "Kills", "击杀");
        add("Gold", "Gold", "金币");
        add("DEAD", "DEAD", "阵亡");
        add("QUIT", "QUIT", "退出");
        add("Normal", "Normal", "普通");
        add("Hard", "Hard", "困难");
        add("RIP", "RIP", "安息");
        add("Power-Up", "Power-Up", "强化道具");

        // Power-Ups
        add("Instant Kill", "Instant Kill", "瞬杀");
        add("Double Gold", "Double Gold", "双倍金币");
        add("Max Ammo", "Max Ammo", "全员弹药补满");
        add("Shopping Spree", "Shopping Spree", "大甩卖(减价)");
        add("Carpenter", "Carpenter", "全图修窗");
        add("Bonus Gold", "Bonus Gold", "全队奖励金币");

        // 威胁等级
        add("INSTANT_FAIL", "5s INSTANT KILL", "灭世威胁(5s)");
        add("FINAL_BOSS", "FINAL BOSS", "最终 BOSS");
        add("BOSS", "BOSS", "首领 BOSS");
        add("MINI_BOSS", "MINI BOSS", "次级 BOSS");
        add("CRITICAL", "CRITICAL", "极危目标");
        add("HIGH", "HIGH", "高危目标");
        add("MEDIUM", "MEDIUM", "中危目标");
        add("LOW", "LOW", "低危目标");

        // Boss & Mini-Boss 名称
        add("Broodmother", "Broodmother", "母巢守护者");
        add("World Ender", "World Ender", "终焉灭世者");
        add("Inferno", "Inferno", "炼狱领主");
        add("Bombie", "Bombie", "自爆僵尸王");
        add("Herobrine", "Herobrine", "恶灵领主");
        add("Wither", "Wither", "凋灵");
        add("King Slime", "King Slime", "史莱姆王");
        add("The Warden", "The Warden", "典狱长");
        add("Corrupted Pigman", "Corrupted Pigman", "堕落腐化猪人");
        add("Angry Prisoner", "Angry Prisoner", "暴怒囚犯");
        add("Rainbow Giant", "Rainbow Giant", "彩虹巨人");
        add("The Old One", "The Old One", "古老者");
        add("Lily", "Lily", "莉莉");
        add("Ellie", "Ellie", "艾莉");
        add("Clarence", "Clarence", "克莱伦斯");
        add("Adam", "Adam", "亚当");
        add("Steve", "Steve", "史蒂夫");
        add("Gertrude", "Gertrude", "格特鲁德");

        // 地图与房间
        add("Dead End", "Dead End", "穷途末路");
        add("Bad Blood", "Bad Blood", "坏血之宫");
        add("Alien Zomrat", "Alien Zomrat", "外星游乐园");
        add("Prison", "Prison", "幽闭牢狱");
        add("Gallery", "Gallery", "画廊");
        add("Office", "Office", "办公室");
        add("Hotel", "Hotel", "旅馆");
        add("Apartments", "Apartments", "公寓");
        add("Power Station", "Power Station", "发电站");
        add("Mansion", "Mansion", "豪宅");
        add("Dungeon", "Dungeon", "地牢");
        add("Crypt", "Crypt", "地穴");
        add("Balcony", "Balcony", "阳台");
        add("Great Hall", "Great Hall", "大厅");
        add("Graveyard", "Graveyard", "墓地");
        add("Roller Coaster", "Roller Coaster", "过山车");
        add("Park Entrance", "Park Entrance", "公园入口");

        // =========================================================================
        // 6. 配置系统与 Lua 脚本管理器 (Configs & Lua Scripts)
        // =========================================================================
        add("Load", "Load", "加载");
        add("Save", "Save", "保存");
        add("New", "New", "新建");
        add("Add", "Add", "添加");
        add("Delete", "Delete", "删除");
        add("Cancel", "Cancel", "返回");
        add("Back", "Back", "返回");
        add("Login", "Login", "登录");
        add("Refresh", "Refresh", "刷新");
        add("Folder", "Folder", "打开目录");
        add("Export to Clipboard", "Export to Clipboard", "导出至剪贴板");
        add("Import from Clipboard", "Import from Clipboard", "从剪贴板导入");
        add("New Script Name", "New Script Name", "新建脚本名称");
        add("Reload", "Reload", "重新加载");
        add("Settings", "Settings", "脚本配置");
        add("Console", "Console", "控制台日志");
        add("Clear", "Clear", "清空日志");
        add("Copy", "Copy", "复制日志");
        add("Author: ", "Author: ", "作者: ");
        add("No scripts loaded.", "No scripts loaded.", "暂无已加载的本地脚本。");
        add("This script has no configurable settings.", "This script has no configurable settings.", "此脚本未暴露可调节的动态配置项。");
        add("Copied logs to clipboard.", "Copied logs to clipboard.", "已成功将日志复制到剪贴板。");

        // =========================================================================
        // 7. 账号管理系统与认证 (Account Manager & Auth)
        // =========================================================================
        add("Account Manager", "Account Manager", "账号管理器");
        add("Account", "Account", "个账号");
        add("Accounts", "Accounts", "个账号");
        add("ACTIVE", "ACTIVE", "当前活跃");
        add("BANNED", "BANNED", "封禁中");
        add("CLEAN", "CLEAN", "正常");
        add("Add Token", "Add Token", "添加 Token");
        add("Enter Microsoft Refresh Token below:", "Enter Microsoft Refresh Token below:", "在下方输入微软 Refresh Token:");
        add("Microsoft Login", "Microsoft Login", "微软登录");
        add("Session Login", "Session Login", "Session 登录");
        add("Enter Token or IGN:UUID:Token below:", "Enter Token or IGN:UUID:Token below:", "输入 Token 或 游戏名:UUID:Token:");

        // =========================================================================
        // 8. 代理加速管理器 (Proxy Manager)
        // =========================================================================
        add("Proxy", "Proxy", "代理加速");
        add("Proxy Manager", "Proxy Manager", "代理加速管理器");
        add("Proxy Token Settings", "Proxy Token Settings", "代理 Token 设置");
        add("Token Settings", "Token Settings", "更换 Token");
        add("Enter FisProxy API Token below:", "Enter FisProxy API Token below:", "在下方输入 FisProxy API 令牌:");
        add("Token Settings", "Token Settings", "更换 Token");
        add("Connect", "Connect", "连接");
        add("Add Server", "Add Server", "添加到列表");
        add("Proxy Manager", "Proxy Manager", "代理加速管理器");
        add("Timeout", "Timeout", "超时");
        add("Save to Local", "Save to Local", "保存到本地");
        add("Token cannot be empty.", "Token cannot be empty.", "Token 不能为空。");
        add("Verifying token...", "Verifying token...", "正在验证 Token...");
        add("Token verified successfully!", "Token verified successfully!", "Token 验证成功！");
        add("RUNNING", "RUNNING", "运行中");
        add("IDLE", "IDLE", "未运行");
        add("CONNECTING", "CONNECTING", "连接中");
        add("No active session", "No active session", "暂无活跃会话");
        add("Service Point & Pass", "Service Point & Pass", "服务点数 / 订阅通行证");
        add("NFA Coin Balance", "NFA Coin Balance", "NFA Coin 余额");
        add("Select Service:", "Select Service:", "选择服务:");
        add("No services available", "No services available", "暂无可用服务");
        add("Auto NFA", "Auto NFA", "自动分配 NFA");
        add("Reuse Previous NFA", "Reuse Previous NFA", "复用上一份 NFA");
        add("Start Proxy", "Start Proxy", "启动加速");
        add("Change IP", "Change IP", "更换出口 IP");
        add("Stop Proxy", "Stop Proxy", "停止计费");
        add("Refresh", "Refresh", "刷新");
        add("Back", "Back", "返回");
        add("Add to Server List", "Add to Server List", "添加到服务器列表");
        add("Copied entrance address to clipboard!", "Copied entrance address to clipboard!", "已复制连接入口地址到剪贴板！");
        add("Added to Multiplayer server list!", "Added to Multiplayer server list!", "已成功添加到多人游戏服务器列表！");
        add("Starting proxy session...", "Starting proxy session...", "正在启动加速会话...");
        add("Proxy started successfully!", "Proxy started successfully!", "加速会话启动成功！");
        add("Changing egress IP...", "Changing egress IP...", "正在更换出口 IP...");
        add("Egress IP changed successfully!", "Egress IP changed successfully!", "出口 IP 更换成功！");
        add("Stopping proxy session...", "Stopping proxy session...", "正在停止加速并结算...");
        add("Proxy stopped. Duration: %d min, Cost: %s Pts", "Proxy stopped. Duration: %d min, Cost: %s Pts", "加速已停止。计费时长: %d 分钟，扣费: %s 点数");
        add("Loading data...", "Loading data...", "正在加载数据...");
        add("Proxy session is not active. Click 'Start Proxy' below to connect.", "Proxy session is not active. Click 'Start Proxy' below to connect.", "加速会话未运行。点击下方【启动加速】以连接节点。");
        add("No entrance nodes available.", "No entrance nodes available.", "暂无可用节点。");
    }

    private static void add(String key, String en, String cn) {
        EN_DICT.put(key, en);
        CN_DICT.put(key, cn);
    }

    public static void addModule(String moduleName, String enName, String cnName, String enDesc, String cnDesc) {
        add(moduleName, enName, cnName);
        EN_DESC_DICT.put(moduleName, enDesc);
        CN_DESC_DICT.put(moduleName, cnDesc);
    }

    public static void addProperty(String moduleOrGroup, String propName, String enName, String cnName, String enDesc, String cnDesc) {
        add(propName, enName, cnName);
        String qualifiedKey = (moduleOrGroup != null && !moduleOrGroup.isEmpty()) ? moduleOrGroup + "." + propName : propName;
        EN_DESC_DICT.put(qualifiedKey, enDesc);
        CN_DESC_DICT.put(qualifiedKey, cnDesc);
        EN_DESC_DICT.putIfAbsent(propName, enDesc);
        CN_DESC_DICT.putIfAbsent(propName, cnDesc);
    }

    public static boolean isChinese() {
        ClientTheme theme = ClientTheme.getInstance();
        return (theme != null && theme.languageMode != null && theme.languageMode.getValue() == 1);
    }

    public static String get(String key) {
        if (key == null) return "";
        boolean zh = isChinese();
        if (zh) {
            String translated = CN_DICT.get(key);
            if (translated != null) return translated;

            // Check uppercase mode
            translated = CN_DICT.get(key.toUpperCase());
            if (translated != null) return translated;

            // Handle weapon specific property names like pistolRange -> 手枪 射程
            for (String prefix : new String[]{"pistol", "rifle", "shotgun", "flame", "soaker", "sniper", "rocket", "dart", "rainbow", "goldDigger", "zapper", "elder", "dbarrel", "global"}) {
                if (key.toLowerCase().startsWith(prefix.toLowerCase()) && key.length() > prefix.length()) {
                    String sub = key.substring(prefix.length());
                    String pfxTrans = CN_DICT.getOrDefault(prefix, prefix);
                    String subTrans = CN_DICT.getOrDefault(sub, sub);
                    return pfxTrans + " " + subTrans;
                }
            }
            return key;
        } else {
            String translated = EN_DICT.get(key);
            if (translated != null) return translated;
            translated = EN_DICT.get(key.toUpperCase());
            if (translated != null) return translated;
            return key;
        }
    }

    public static String getForGameLanguage(String key) {
        if (key == null) return "";
        String lang = "en_US";
        try {
            if (net.minecraft.client.Minecraft.getMinecraft() != null &&
                net.minecraft.client.Minecraft.getMinecraft().gameSettings != null) {
                lang = net.minecraft.client.Minecraft.getMinecraft().gameSettings.language;
            }
        } catch (Throwable ignored) {
        }
        boolean zh = lang != null && lang.toLowerCase().startsWith("zh");
        if (zh) {
            String translated = CN_DICT.get(key);
            if (translated != null) return translated;
            translated = CN_DICT.get(key.toUpperCase());
            if (translated != null) return translated;
            return key;
        } else {
            String translated = EN_DICT.get(key);
            if (translated != null) return translated;
            translated = EN_DICT.get(key.toUpperCase());
            if (translated != null) return translated;
            return key;
        }
    }

    public static String getModuleDescription(String moduleName) {
        if (moduleName == null) return null;
        boolean zh = isChinese();
        if (zh) {
            String desc = CN_DESC_DICT.get(moduleName);
            if (desc != null) return desc;
            return CN_DICT.get(moduleName);
        } else {
            String desc = EN_DESC_DICT.get(moduleName);
            if (desc != null) return desc;
            return EN_DICT.get(moduleName);
        }
    }

    public static String getPropertyDescription(String moduleName, String propertyName) {
        if (propertyName == null) return null;
        boolean zh = isChinese();
        String qualifiedKey = (moduleName != null && !moduleName.isEmpty()) ? moduleName + "." + propertyName : null;

        if (zh) {
            if (qualifiedKey != null && CN_DESC_DICT.containsKey(qualifiedKey)) {
                return CN_DESC_DICT.get(qualifiedKey);
            }
            if (CN_DESC_DICT.containsKey(propertyName)) {
                return CN_DESC_DICT.get(propertyName);
            }
            // Dynamic weapon property description resolver
            for (String prefix : new String[]{"pistol", "rifle", "shotgun", "flame", "soaker", "sniper", "rocket", "dart", "rainbow", "goldDigger", "zapper", "elder", "dbarrel", "global"}) {
                if (propertyName.toLowerCase().startsWith(prefix.toLowerCase()) && propertyName.length() > prefix.length()) {
                    String sub = propertyName.substring(prefix.length());
                    String pfxTrans = CN_DICT.getOrDefault(prefix, prefix);
                    String subTrans = CN_DICT.getOrDefault(sub, sub);
                    if (sub.equalsIgnoreCase("Range")) {
                        return "【" + pfxTrans + "】在此距离范围内的有效目标才会触发自动瞄准与开火。";
                    } else if (sub.equalsIgnoreCase("Smooth")) {
                        return "【" + pfxTrans + "】自瞄拉枪平滑度（数值越小越迅速，数值越大拉枪越平缓柔和）。";
                    } else if (sub.equalsIgnoreCase("Delay")) {
                        return "【" + pfxTrans + "】两次射击之间的开火毫秒间隔延迟。";
                    } else if (sub.equalsIgnoreCase("Hitbox")) {
                        return "【" + pfxTrans + "】自动瞄准优先锁定的身体部位（头部/胸部/脚部）。";
                    } else if (sub.equalsIgnoreCase("Prediction")) {
                        return "【" + pfxTrans + "】动态弹道预判提前量系数。";
                    } else if (sub.equalsIgnoreCase("SwapRange")) {
                        return "【" + pfxTrans + "】当目标超出此距离时自动切到下一把枪。";
                    }
                    return "【" + pfxTrans + "】" + subTrans + " 独立参数调节。";
                }
            }
            return CN_DICT.get(propertyName);
        } else {
            if (qualifiedKey != null && EN_DESC_DICT.containsKey(qualifiedKey)) {
                return EN_DESC_DICT.get(qualifiedKey);
            }
            if (EN_DESC_DICT.containsKey(propertyName)) {
                return EN_DESC_DICT.get(propertyName);
            }
            return EN_DICT.get(propertyName);
        }
    }
}

