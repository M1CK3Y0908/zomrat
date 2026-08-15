package arcadium.clientother.module;

import arcadium.clientother.module.modules.ClientTheme;
import java.util.HashMap;
import java.util.Map;

public class Description {
    private static final Map<String, String> ZH_DESCRIPTIONS = new HashMap<>();
    private static final Map<String, String> EN_DESCRIPTIONS = new HashMap<>();

    static {
        // ==========================================
        // \u4e2d\u6587\u63cf\u8ff0 (Chinese Descriptions)
        // ==========================================
        
        // --- \u6a21\u5757 (Modules) ---
        ZH_DESCRIPTIONS.put("Rage", "\u5f3a\u5927\u7684\u6218\u6597\u8f85\u52a9\u6a21\u5757\u3002\u5305\u542b\u81ea\u52a8\u9501\u5b9a\u3001\u9884\u5224\u3001\u81ea\u52a8\u5f00\u706b\u3001\u6b66\u5668\u72ec\u7acb\u914d\u7f6e\u7b49\u5168\u5957\u6218\u6597\u903b\u8f91\u3002");
        ZH_DESCRIPTIONS.put("AutoRevive", "\u5728\u961f\u53cb\u5012\u5730\u65f6\u81ea\u52a8\u9760\u8fd1\u5e76\u8fdb\u884c\u590d\u6d3b\u4ea4\u4e92\uff0c\u6781\u5927\u5730\u51cf\u5c11\u624b\u52a8\u590d\u6d3b\u7684\u5931\u8bef\u3002");
        ZH_DESCRIPTIONS.put("BabyZombieWarning", "\u5728\u5c4f\u5e55\u4e0a\u7528\u663e\u773c\u7684\u8b66\u544a\u6807\u8bb0\u63d0\u793a\u9644\u8fd1\u7684\u5c0f\u50f5\u5c38\uff0c\u9632\u4e0d\u80dc\u9632\u7684\u6740\u624b\u4e0d\u518d\u53ef\u6015\u3002");
        ZH_DESCRIPTIONS.put("BulletTrails", "\u6e32\u67d3\u51fa\u6bcf\u4e00\u53d1\u5b50\u5f39\u7684\u98de\u884c\u8f68\u8ff9\uff0c\u5e2e\u52a9\u4f60\u4fee\u6b63\u5f39\u9053\u548c\u9884\u5224\u3002");
        ZH_DESCRIPTIONS.put("Chams", "\u5c06\u5b9e\u4f53\u6e32\u67d3\u4e3a\u7eaf\u8272\u6216\u8005\u5e26\u6709\u900f\u89c6\u6548\u679c\u7684\u53d1\u5149\u6a21\u578b\uff0c\u9694\u5899\u4e5f\u80fd\u770b\u6e05\u52a8\u4f5c\u3002");
        ZH_DESCRIPTIONS.put("DownedESP", "\u900f\u89c6\u9ad8\u4eae\u90a3\u4e9b\u5df2\u7ecf\u5012\u5730\u9700\u8981\u6551\u63f4\u7684\u961f\u53cb\uff0c\u4e89\u5206\u593a\u79d2\u3002");
        ZH_DESCRIPTIONS.put("ESP", "\u5168\u80fd\u900f\u89c6\u7cfb\u7edf\uff08Extra Sensory Perception\uff09\u3002\u53ef\u7ed8\u5236\u8fb9\u6846\u3001\u8840\u6761\uff0c\u5168\u65b9\u4f4d\u638c\u63a7\u6218\u573a\u3002");
        ZH_DESCRIPTIONS.put("FullBright", "\u591c\u89c6\u4eea\u3002\u79fb\u9664\u6e38\u620f\u4e2d\u7684\u9ed1\u6697\u8ff7\u96fe\uff0c\u4f7f\u6240\u6709\u533a\u57df\u4fdd\u6301\u6700\u4eae\u72b6\u6001\u3002");
        ZH_DESCRIPTIONS.put("GuiModule", "\u56fe\u5f62\u754c\u9762\u914d\u7f6e\u3002\u7ba1\u7406 ClickGui \u672c\u8eab\u7684\u884c\u4e3a\u8868\u73b0\u3002");
        ZH_DESCRIPTIONS.put("HUD", "\u5e73\u89c6\u663e\u793a\u5668\uff08Head-Up Display\uff09\u3002\u63d0\u4f9b\u6e38\u620f\u5185\u7684\u6570\u636e\u8986\u76d6\u5c42\uff0c\u5982\u76ee\u6807\u4fe1\u606f\u3001\u91d1\u94b1\u7b49\u3002\u53ef\u4ee5\u5728 ClickGui \u4e2d\u53f3\u51fb\u8c03\u6574\u7ec6\u8282\u3002");
        ZH_DESCRIPTIONS.put("ItemESP", "\u900f\u89c6\u9ad8\u4eae\u5730\u9762\u4e0a\u7684\u6389\u843d\u7269\u3001\u6b66\u5668\u548c\u9053\u5177\u3002");
        ZH_DESCRIPTIONS.put("NameTags", "\u5728\u73a9\u5bb6\u548c\u5b9e\u4f53\u7684\u5934\u9876\u6e32\u67d3\u66f4\u5927\u3001\u66f4\u6e05\u6670\u3001\u4e0d\u53d7\u906e\u6321\u7684\u540d\u5b57\u548c\u8840\u91cf\u4fe1\u606f\u3002");
        ZH_DESCRIPTIONS.put("NoHurtCam", "\u5173\u95ed\u53d7\u4f24\u65f6\u7684\u5c4f\u5e55\u6447\u6643\u548c\u53cd\u80c3\u6548\u679c\uff0c\u4fdd\u6301\u6218\u6597\u65f6\u7684\u89c6\u89d2\u7a33\u5b9a\u3002");
        ZH_DESCRIPTIONS.put("Radar", "\u5728\u5c4f\u5e55\u4e0a\u663e\u793a\u4e00\u4e2a 2D \u96f7\u8fbe\uff0c\u4fef\u77b0\u5468\u56f4\u6240\u6709\u654c\u4eba\u7684\u4f4d\u7f6e\u5206\u5e03\u3002");
        ZH_DESCRIPTIONS.put("TeamESP", "\u4e13\u95e8\u4e3a\u961f\u53cb\u8bbe\u8ba1\u7684\u900f\u89c6\u6a21\u5757\uff0c\u65b9\u4fbf\u5728\u6df7\u6218\u4e2d\u786e\u8ba4\u56e2\u961f\u7ad9\u4f4d\u3002");
        ZH_DESCRIPTIONS.put("Tracers", "\u4ece\u5c4f\u5e55\u51c6\u661f\u6216\u8005\u5e95\u90e8\u7ed8\u5236\u4e00\u6761\u76f4\u7ebf\u8fde\u63a5\u5230\u5b9e\u4f53\uff0c\u5feb\u901f\u6307\u51fa\u654c\u4eba\u65b9\u4f4d\u3002");
        ZH_DESCRIPTIONS.put("ViewClip", "\u5141\u8bb8\u5728\u7b2c\u4e09\u4eba\u79f0\u89c6\u89d2\u4e0b\uff0c\u955c\u5934\u7a7f\u900f\u5899\u58c1\u800c\u4e0d\u662f\u88ab\u5899\u58c1\u63a8\u8fd1\u3002");
        ZH_DESCRIPTIONS.put("ClientTheme", "\u81ea\u5b9a\u4e49\u5ba2\u6237\u7aef\u7684\u5168\u5c40\u4e3b\u9898\u8272\u548c\u52a8\u753b\u5916\u89c2\u3002");
        ZH_DESCRIPTIONS.put("FlameTrail", "在玩家身后生成火焰粒子拖尾特效。");
        ZH_DESCRIPTIONS.put("PerspectiveFollowing", "走动时增强视角摇晃与镜头随动幅度，提供更强烈的动感。");
        ZH_DESCRIPTIONS.put("FreeLook", "自由环视：自由旋转 360° 视角观察周围，不改变角色身体朝向、移动方向和准星。推荐开启【按住模式】配合鼠标侧键使用。");
        ZH_DESCRIPTIONS.put("FreeCam", "自由相机（灵魂出窍）：将肉身替身留在原地，视角脱体并在三维空间中穿墙自由飞行侦察。");
        ZH_DESCRIPTIONS.put("AiAssistant", "DeepSeek AI 游戏助手：在聊天栏输入 .ai <问题> 即可提问，支持感知当前血量与手持武器进行战术分析。");
        ZH_DESCRIPTIONS.put("NameHider", "名字隐藏：在本地将你的真实名字（以及其他玩家名字）替换为你自定义的假名，录制视频与直播时防止暴露真实 ID。在 ClickGui 中直接点击输入框即可修改假名。");
        ZH_DESCRIPTIONS.put("ChatBypass", "聊天绕过：使用同形异义特殊字符自动替换聊天中的敏感词汇与屏蔽字，自由畅聊无惧服务器聊天过滤器。");

        // --- Rage \u901a\u7528\u8bbe\u7f6e (Rage Settings) ---
        ZH_DESCRIPTIONS.put("SilentAim", "\u9759\u9ed8\u81ea\u7784\uff1a\u5728\u670d\u52a1\u5668\u7aef\u81ea\u52a8\u5bf9\u51c6\u654c\u4eba\u5e76\u5f00\u706b\uff0c\u4f46\u5728\u4f60\u672c\u5730\u7684\u5c4f\u5e55\u4e0a\u89c6\u89d2\u5b8c\u5168\u4e0d\u6539\u53d8\uff08\u53ef\u6b63\u5e38\u8d70\u8def\uff09\u3002");
        ZH_DESCRIPTIONS.put("AutoFire", "\u5f53\u4f60\u6216\u8005\u81ea\u7784\u5c06\u51c6\u661f\u5bf9\u51c6\u6709\u6548\u76ee\u6807\u65f6\uff0c\u81ea\u52a8\u6309\u4e0b\u5de6\u952e\u5f00\u706b\u3002");
        ZH_DESCRIPTIONS.put("ForceFire", "\u65e0\u89c6\u4e00\u5207\u6761\u4ef6\u5f3a\u5236\u5f00\u706b\uff0c\u54ea\u6015\u51c6\u661f\u8fd8\u6ca1\u5b8c\u5168\u5bf9\u51c6\uff0c\u9002\u5408\u8fd1\u6218\u7cca\u8138\u3002");
        ZH_DESCRIPTIONS.put("FireDelay(ms)", "\u6bcf\u6b21\u5f00\u706b\u4e4b\u95f4\u7684\u6700\u5c0f\u6beb\u79d2\u5ef6\u8fdf\uff0c\u9632\u6b62\u88ab\u53cd\u4f5c\u5f0a\u68c0\u6d4b\u4e3a\u53d1\u5305\u5f02\u5e38\u3002");
        ZH_DESCRIPTIONS.put("Swap", "智能速切(DPS)：开火后自动切换下一把武器最大化输出；当子弹耗尽或目标超出射程时强制切枪。");
        ZH_DESCRIPTIONS.put("SwapDelay(ms)", "\u5207\u6362\u6b66\u5668\u540e\u7b49\u5f85\u591a\u4e45\u624d\u80fd\u518d\u6b21\u5c04\u51fb\u3002");
        ZH_DESCRIPTIONS.put("Prediction", "\u52a8\u6001\u9884\u5224\uff1a\u6839\u636e\u76ee\u6807\u5f53\u524d\u7684\u79fb\u52a8\u901f\u5ea6\u548c\u65b9\u5411\uff0c\u63d0\u524d\u7784\u51c6\u5176\u4e0b\u4e00\u6b65\u7684\u4f4d\u7f6e\u3002");
        ZH_DESCRIPTIONS.put("PredictDelay(ms)", "\u9884\u5224\u65f6\u8003\u8651\u7684\u5ef6\u8fdf\u8865\u507f\u65f6\u95f4\uff0cPing \u8f83\u9ad8\u65f6\u53ef\u9002\u5f53\u8c03\u5927\u3002");
        ZH_DESCRIPTIONS.put("SaveOne", "\u4fdd\u7559\u4e00\u67aa\uff1a\u5207\u67aa\u65f6\u5982\u679c\u5f00\u542f\u6b64\u9879\uff0c\u4f1a\u5f3a\u884c\u7559\u6700\u540e\u4e00\u53d1\u5b50\u5f39\u4e0d\u6253\u51fa\uff0c\u907f\u514d\u89e6\u53d1\u6e38\u620f\u539f\u751f\u7684\u5f3a\u5236\u6362\u5f39\u3002");
        ZH_DESCRIPTIONS.put("WallCheck", "\u7a7f\u5899\u68c0\u6d4b\uff1a\u5982\u679c\u76ee\u6807\u5728\u5899\u540e\uff08\u89c6\u7ebf\u88ab\u906e\u6321\uff09\uff0c\u5219\u4e0d\u8fdb\u884c\u7784\u51c6\u6216\u5f00\u706b\u3002");
        ZH_DESCRIPTIONS.put("MovementFix", "\u79fb\u52a8\u4fee\u6b63\uff1a\u5728\u9759\u9ed8\u81ea\u7784\u5f00\u542f\u65f6\uff0c\u4fdd\u8bc1\u4f60\u7684\u952e\u76d8\u79fb\u52a8\u65b9\u5411\u548c\u4f60\u7684\u5c4f\u5e55\u89c6\u89d2\u4e00\u81f4\uff0c\u800c\u4e0d\u662f\u548c\u81ea\u7784\u65b9\u5411\u4e00\u81f4\u3002");
        ZH_DESCRIPTIONS.put("QuadraticRandom", "\u4e8c\u6b21\u968f\u673a\u5e73\u6ed1\uff1a\u8ba9\u81ea\u7784\u7684\u8f68\u8ff9\u5e26\u6709\u4e00\u70b9\u70b9\u4eba\u7c7b\u9f20\u6807\u5fae\u52a8\u7684\u968f\u673a\u6027\u3002");
        ZH_DESCRIPTIONS.put("FOV", "\u89c6\u91ce\u8303\u56f4 (Field of View)\uff1a\u53ea\u6709\u5728\u5c4f\u5e55\u51c6\u661f\u8fd9\u4e2a\u89d2\u5ea6\u8303\u56f4\u5185\u7684\u654c\u4eba\u624d\u4f1a\u88ab\u81ea\u7784\u9501\u5b9a\u3002");
        ZH_DESCRIPTIONS.put("AimJitter", "\u7784\u51c6\u6296\u52a8\u5e45\u5ea6\uff1a\u6a21\u62df\u4eba\u7c7b\u624b\u6296\uff0c\u964d\u4f4e\u88ab\u65c1\u89c2\u8005\u770b\u51fa\u7684\u6982\u7387\u3002");
        ZH_DESCRIPTIONS.put("Humanized", "\u62df\u4eba\u5316\uff1a\u6574\u4f53\u8ba9\u81ea\u7784\u7684\u5e73\u6ed1\u5ea6\u3001\u52a0\u901f\u5ea6\u66f4\u50cf\u662f\u4e00\u4e2a\u771f\u5b9e\u73a9\u5bb6\u5728\u62c9\u67aa\u3002");
        
        // --- \u6b66\u5668\u72ec\u7acb\u914d\u7f6e (Weapon Specific Settings) ---
        ZH_DESCRIPTIONS.put("Range", "\u8be5\u7c7b\u6b66\u5668\u81ea\u7784\u751f\u6548\u7684\u6700\u5927\u8ddd\u79bb\uff08\u65b9\u5757/\u683c\uff09\u3002");
        ZH_DESCRIPTIONS.put("Smooth", "\u7784\u51c6\u65f6\u7684\u5e73\u6ed1\u5ea6\u3002\u6570\u503c\u8d8a\u5927\u62c9\u67aa\u8d8a\u6162\u8d8a\u81ea\u7136\uff0c0\u4e3a\u77ac\u95f4\u9501\u5934\u3002");
        ZH_DESCRIPTIONS.put("Delay", "\u8be5\u7c7b\u6b66\u5668\u89e6\u53d1\u81ea\u52a8\u5f00\u706b\u7684\u5ef6\u8fdf(ms)\u3002");
        ZH_DESCRIPTIONS.put("Predict", "\u8be5\u7c7b\u6b66\u5668\u7684\u5b50\u5f39\u98de\u884c\u901f\u5ea6\u8865\u507f\u7cfb\u6570\u3002");


        // --- \u89c6\u89c9\u4e0e HUD \u8bbe\u7f6e (Render & HUD Settings) ---
        ZH_DESCRIPTIONS.put("FadeTime(s)", "\u8f68\u8ff9\u6d88\u5931\u7684\u65f6\u95f4\uff0c\u5355\u4f4d\u4e3a\u79d2\u3002");
        ZH_DESCRIPTIONS.put("Thickness", "\u6e32\u67d3\u7ebf\u6761\u3001\u8fb9\u6846\u6216\u8f68\u8ff9\u65f6\u7684\u7ebf\u6761\u7c97\u7ec6\u5ea6\u3002");
        ZH_DESCRIPTIONS.put("Glow", "\u4e3a\u6e32\u67d3\u7684\u5143\u7d20\u6dfb\u52a0\u4e00\u5c42\u53d1\u5149\u7684\u6cdb\u5149\u7279\u6548\uff08\u53ef\u80fd\u964d\u4f4e\u5c11\u8bb8\u5e27\u7387\uff09\u3002");
        ZH_DESCRIPTIONS.put("mode", "\u9009\u62e9\u8be5\u6a21\u5757\u7684\u8868\u73b0\u6a21\u5f0f\uff08\u5982 2D\u6846\u30013D\u6846\u3001\u586b\u5145\u7b49\uff09\u3002");
        ZH_DESCRIPTIONS.put("color", "\u9009\u62e9\u6e32\u67d3\u989c\u8272\u7684\u6765\u6e90\uff08\u8ddf\u968f\u4e3b\u9898\u8272\u3001\u8840\u91cf\u6e10\u53d8\u8272\u6216\u8005\u81ea\u5b9a\u4e49\uff09\u3002");
        ZH_DESCRIPTIONS.put("health-bar", "\u5728\u5b9e\u4f53\u7684\u4e00\u4fa7\u6e32\u67d3\u4e00\u4e2a\u5f69\u8272\u7684\u8840\u6761\uff0c\u76f4\u89c2\u53cd\u6620\u5176\u5269\u4f59\u751f\u547d\u503c\u3002");
        ZH_DESCRIPTIONS.put("scale", "\u6574\u4f53\u7f29\u653e\u6bd4\u4f8b\uff0c\u6570\u503c\u8d8a\u5927\u5143\u7d20\u6e32\u67d3\u5f97\u8d8a\u5927\u3002");
        ZH_DESCRIPTIONS.put("auto-scale", "\u5f00\u542f\u540e\uff0c\u5143\u7d20\u5927\u5c0f\u4f1a\u6839\u636e\u8ddd\u79bb\u4f60\u7684\u8fdc\u8fd1\u81ea\u52a8\u7f29\u653e\u3002");
        ZH_DESCRIPTIONS.put("background", "\u4e3a\u6587\u672c\u6216\u56fe\u8868\u6e32\u67d3\u4e00\u4e2a\u534a\u900f\u660e\u7684\u9ed1\u8272\u80cc\u666f\u6846\uff0c\u589e\u52a0\u5bf9\u6bd4\u5ea6\u4ee5\u4fbf\u9605\u8bfb\u3002");
        ZH_DESCRIPTIONS.put("shadow", "\u4e3a\u6e32\u67d3\u7684\u6587\u5b57\u548c\u56fe\u5f62\u6dfb\u52a0\u9ed1\u8272\u7684\u9634\u5f71\u6548\u679c\u3002");
        ZH_DESCRIPTIONS.put("distance", "\u5728\u76ee\u6807\u4fe1\u606f\u65c1\u8fb9\u663e\u793a\u4f60\u548c\u76ee\u6807\u4e4b\u95f4\u7684\u786e\u5207\u8ddd\u79bb\u3002");
        ZH_DESCRIPTIONS.put("health", "\u4ee5\u6570\u5b57\u5f62\u5f0f\u663e\u793a\u5b9e\u4f53\u7684\u751f\u547d\u503c\u3002");
        ZH_DESCRIPTIONS.put("armor", "\u663e\u793a\u5b9e\u4f53\u7684\u62a4\u7532\u503c\u6216\u88c5\u5907\u56fe\u6807\u3002");
        ZH_DESCRIPTIONS.put("effects", "\u663e\u793a\u5b9e\u4f53\u5f53\u524d\u5e26\u6709\u7684\u836f\u6c34\u6548\u679c\u6216\u72b6\u6001\u3002");
        ZH_DESCRIPTIONS.put("lines", "\u5728\u96f7\u8fbe\u7b49\u6a21\u5757\u4e0a\u7ed8\u5236\u5212\u5206\u7f51\u683c\u6216\u65b9\u4f4d\u7ebf\u3002");
        ZH_DESCRIPTIONS.put("opacity", "\u63a7\u5236\u80cc\u666f\u6216\u586b\u5145\u989c\u8272\u7684\u900f\u660e\u5ea6\uff080\u4e3a\u5b8c\u5168\u900f\u660e\uff0c255\u4e3a\u5b8c\u5168\u4e0d\u900f\u660e\uff09\u3002");
        ZH_DESCRIPTIONS.put("outline-color", "\u7ed8\u5236 2D \u6846\u6216\u5f62\u72b6\u8fb9\u7f18\u65f6\u7684\u63cf\u8fb9\u989c\u8272\u3002");
        ZH_DESCRIPTIONS.put("Animations", "HUD 动画：控制界面元素的淡入淡出、滑动等平滑过渡动画。");
        ZH_DESCRIPTIONS.put("Rage Indicator", "暴力指示器：在屏幕准星附近显示当前自瞄状态、视野范围或锁定目标的简易标识。");
        ZH_DESCRIPTIONS.put("Gold Indicator", "金钱指示器：实时追踪并在屏幕上以特殊动画显示你的金钱数量及增减变动。");
        ZH_DESCRIPTIONS.put("Zombies Info", "僵尸信息看板：综合显示回合数、当前存活的僵尸数量、所属区域，以及队友列表。");
        ZH_DESCRIPTIONS.put("TargetHUD", "目标面板：当你攻击实体时，在屏幕上弹出一个精美的面板，展示该目标的 3D 头像、血量、护甲和名称。");
        ZH_DESCRIPTIONS.put("Watermark", "客户端水印：在屏幕角落显示 Arcadium 标志、FPS、时间和当前大区信息。");
        ZH_DESCRIPTIONS.put("Power-Up Indicator", "道具指示器：显示当前拾取的局内强化道具名称及剩余有效时间倒计时。");
        ZH_DESCRIPTIONS.put("Threat Indicator", "Boss/高危指示器：当检测到 Boss 或极高危特殊敌人接近时，在屏幕正上方动态展示其名称、血量、距离及偏角方位。");
        ZH_DESCRIPTIONS.put("Threat Name", "在威胁指示器中显示目标的名称。");
        ZH_DESCRIPTIONS.put("Threat Level", "在威胁指示器中显示目标的危险等级标签（如 BOSS、极高危、瞬灭等）。");
        ZH_DESCRIPTIONS.put("Threat Distance", "在威胁指示器中显示目标与你的实时距离。");
        ZH_DESCRIPTIONS.put("Threat Direction", "在威胁指示器中显示目标相对于你视角的方位与偏角（如左、右、正前、正后）。");
        ZH_DESCRIPTIONS.put("Threat HP Text", "在威胁指示器中显示目标的生命值文字数值或百分比。");
        ZH_DESCRIPTIONS.put("Threat HP Bar", "在威胁指示器中渲染动态生命值进度条。");

        // --- \u76ee\u6807\u5206\u7c7b (Target Filters) ---
        ZH_DESCRIPTIONS.put("players", "\u5bf9\u666e\u901a\u73a9\u5bb6\u751f\u6548\u3002");
        ZH_DESCRIPTIONS.put("friends", "\u5bf9\u4f60\u7684\u597d\u53cb\u751f\u6548\uff08\u901a\u5e38\u7528\u4e8e\u9632\u8bef\u4f24\u6216\u961f\u53cb\u8f85\u52a9\uff09\u3002");
        ZH_DESCRIPTIONS.put("enemies", "\u5bf9\u7cfb\u7edf\u5224\u5b9a\u7684\u654c\u4eba\u751f\u6548\u3002");
        ZH_DESCRIPTIONS.put("bosses", "\u5bf9 Boss \u7ea7\u522b\u5b9e\u4f53\u751f\u6548\u3002");
        ZH_DESCRIPTIONS.put("mobs", "\u5bf9\u666e\u901a\u654c\u5bf9\u751f\u7269\u751f\u6548\u3002");
        ZH_DESCRIPTIONS.put("animals", "\u5bf9\u4e2d\u7acb/\u53cb\u597d\u751f\u7269\u751f\u6548\u3002");
        ZH_DESCRIPTIONS.put("bots", "\u5c06\u5047\u4eba/\u53cd\u4f5c\u5f0a\u751f\u6210\u7684\u865a\u5047\u5b9e\u4f53\u7eb3\u5165\u8ba1\u7b97\uff08\u4e0d\u63a8\u8350\u5f00\u542f\uff09\u3002");
        ZH_DESCRIPTIONS.put("creepers", "\u5bf9\u82e6\u529b\u6015\u751f\u6548\u3002");


        // ==========================================
        // English Descriptions
        // ==========================================
        
        // --- Modules ---
                ZH_DESCRIPTIONS.put("Priority", "\u8bbe\u7f6e\u81ea\u52a8\u7784\u51c6\u65f6\u9009\u62e9\u76ee\u6807\u7684\u4f18\u5148\u7ea7\u6807\u51c6\uff08\u5982\uff1a\u8ddd\u79bb\u6700\u8fd1\u3001\u8840\u91cf\u6700\u4f4e\u3001FOV\u6700\u5c0f\u7b49\uff09\u3002");
                ZH_DESCRIPTIONS.put("Crosshair", "\u5728\u5c4f\u5e55\u4e2d\u5fc3\u7ed8\u5236\u4e00\u4e2a\u81ea\u5b9a\u4e49\u7684\u51c6\u661f\uff0c\u5e2e\u52a9\u4f60\u66f4\u597d\u5730\u7784\u51c6\u3002");
                ZH_DESCRIPTIONS.put("DefaultAimPos", "\u8bbe\u7f6e\u81ea\u7784\u9ed8\u8ba4\u7784\u51c6\u7684\u90e8\u4f4d\uff08\u5982\u5934\u90e8\u3001\u80f8\u90e8\u7b49\uff09\u3002");
                ZH_DESCRIPTIONS.put("ClickGUI", "\u8bbe\u7f6e\u548c\u7ba1\u7406\u6240\u6709\u7684\u529f\u80fd\u6a21\u5757\uff0c\u63d0\u4f9b\u53ef\u89c6\u5316\u7684\u4ea4\u4e92\u754c\u9762\u3002");
                ZH_DESCRIPTIONS.put("Show Tooltips", "\u5f00\u542f\u540e\uff0c\u5f53\u9f20\u6807\u60ac\u505c\u5728\u6a21\u5757\u6216\u8bbe\u7f6e\u4e0a\u65f6\uff0c\u4f1a\u663e\u793a\u8be6\u7ec6\u7684\u529f\u80fd\u4ecb\u7ecd\u63d0\u793a\u6846\u3002");
        EN_DESCRIPTIONS.put("Rage", "Powerful combat assistant. Features aim locking, prediction, auto-fire, and specific weapon configs.");
        EN_DESCRIPTIONS.put("AutoRevive", "Automatically approaches and revives downed teammates to minimize manual errors.");
        EN_DESCRIPTIONS.put("BabyZombieWarning", "Renders a highly visible warning around dangerous baby zombies.");
        EN_DESCRIPTIONS.put("BulletTrails", "Draws visual trails behind fired bullets to help you analyze ballistics and prediction.");
        EN_DESCRIPTIONS.put("Chams", "Renders entities in solid colors or glowing textures that can be seen through walls.");
        EN_DESCRIPTIONS.put("DownedESP", "Highlights teammates who are downed and need immediate reviving.");
        EN_DESCRIPTIONS.put("ESP", "Extra Sensory Perception. Draws 2D/3D boxes and health bars around entities to reveal their positions.");
        EN_DESCRIPTIONS.put("FullBright", "Night vision. Removes darkness and sets game brightness to maximum.");
        EN_DESCRIPTIONS.put("GuiModule", "Configures the appearance and behavior of the ClickGui itself.");
        EN_DESCRIPTIONS.put("HUD", "Head-Up Display. Manages overlays like TargetHUD, Gold, Watermark. Right-click in Edit Mode for details.");
        EN_DESCRIPTIONS.put("ItemESP", "Highlights dropped items, weapons, and loot on the ground.");
        EN_DESCRIPTIONS.put("NameTags", "Renders enlarged, unobstructed name and health tags above players and entities.");
        EN_DESCRIPTIONS.put("NoHurtCam", "Disables the screen shake (hurt camera) effect when taking damage.");
        EN_DESCRIPTIONS.put("Radar", "Displays a 2D minimap/radar indicating the relative positions of nearby entities.");
        EN_DESCRIPTIONS.put("TeamESP", "ESP specifically optimized for identifying and locating teammates in chaotic fights.");
        EN_DESCRIPTIONS.put("Tracers", "Draws straight lines from your crosshair (or bottom of screen) to nearby entities.");
        EN_DESCRIPTIONS.put("ViewClip", "Allows the third-person camera to clip through walls instead of zooming in.");
        EN_DESCRIPTIONS.put("ClientTheme", "Customizes the global color palette, animations, and stylistic feel of the client.");
        EN_DESCRIPTIONS.put("FlameTrail", "Spawns flame particle trails behind the player.");
        EN_DESCRIPTIONS.put("PerspectiveFollowing", "Enhances view bobbing and camera sway while moving for dynamic immersion.");
        EN_DESCRIPTIONS.put("FreeLook", "FreeLook: Freely orbit your 360° camera around your character without altering movement, body rotation, or attack angles. Best used with Hold Mode on mouse side buttons.");
        EN_DESCRIPTIONS.put("FreeCam", "FreeCam: Leaves a dummy body at your origin while allowing your camera to fly freely through walls in noclip mode.");
        EN_DESCRIPTIONS.put("AiAssistant", "DeepSeek AI Assistant: Type .ai <question> in chat to ask AI, with dynamic health and weapon armory context awareness.");
        EN_DESCRIPTIONS.put("NameHider", "NameHider: Replaces your real in-game name (and other players' names) with a custom fake name locally for streaming and recording privacy. Click the input box in ClickGui to edit.");
        EN_DESCRIPTIONS.put("ChatBypass", "ChatBypass: Uses homoglyphic Unicode characters to bypass chat blacklists and censorship filters on servers.");

        // --- Rage Settings ---
        EN_DESCRIPTIONS.put("SilentAim", "Silent Aim: Aims and fires server-side without snapping your local camera view.");
        EN_DESCRIPTIONS.put("AutoFire", "Automatically clicks the attack button when the crosshair or aimbot targets an entity.");
        EN_DESCRIPTIONS.put("ForceFire", "Forces the weapon to fire even if the aim is not fully locked. Good for close quarters.");
        EN_DESCRIPTIONS.put("FireDelay(ms)", "Minimum delay between shots in milliseconds to avoid anti-cheat packet limits.");
        EN_DESCRIPTIONS.put("Swap", "DPS Quick-Swap: Cycles weapons after firing to maximize DPS, and forces swap on empty ammo or out of range.");
        EN_DESCRIPTIONS.put("SwapDelay(ms)", "Delay before firing after switching weapons.");
        EN_DESCRIPTIONS.put("Prediction", "Calculates target's velocity and direction to aim ahead of their current position.");
        EN_DESCRIPTIONS.put("PredictDelay(ms)", "Latency compensation parameter for prediction. Increase if you have high ping.");
        EN_DESCRIPTIONS.put("SaveOne", "Save One Bullet: Prevents firing the very last bullet to avoid vanilla forced reload sequences.");
        EN_DESCRIPTIONS.put("WallCheck", "Checks for blocks in the line of sight and prevents aiming/firing through walls.");
        EN_DESCRIPTIONS.put("MovementFix", "Maintains vanilla movement direction relative to your visual camera while SilentAim is active.");
        EN_DESCRIPTIONS.put("QuadraticRandom", "Adds a randomized smoothing curve to mouse movements to bypass heuristic checks.");
        EN_DESCRIPTIONS.put("FOV", "Field of View: The aimbot will only lock onto targets inside this angular radius.");
        EN_DESCRIPTIONS.put("AimJitter", "Simulates human hand jitter/shaking while tracking a target.");
        EN_DESCRIPTIONS.put("Humanized", "Applies advanced smoothing and acceleration limits to make tracking look like a real player.");
        
        // --- Weapon Specific Settings ---
        EN_DESCRIPTIONS.put("Range", "The maximum block distance the aimbot will engage a target with this weapon class.");
        EN_DESCRIPTIONS.put("Smooth", "Aim smoothing speed. Higher means slower and more legit. 0 means instant snap.");
        EN_DESCRIPTIONS.put("Delay", "AutoFire delay specifically for this weapon class.");
        EN_DESCRIPTIONS.put("Predict", "Projectile speed compensation coefficient for this weapon class.");


        // --- Render & HUD Settings ---
        EN_DESCRIPTIONS.put("FadeTime(s)", "How long (in seconds) trails or temporary renders take to fade out.");
        EN_DESCRIPTIONS.put("Thickness", "Line width for 2D boxes, tracers, and bounding boxes.");
        EN_DESCRIPTIONS.put("Glow", "Applies a bloom/glow shader effect to the rendered elements.");
        EN_DESCRIPTIONS.put("mode", "Selects the visual style (e.g., 2D Box, 3D Box, Outline).");
        EN_DESCRIPTIONS.put("color", "Color source (Theme Color, Health-based gradient, or Custom).");
        EN_DESCRIPTIONS.put("health-bar", "Renders a vertical colored bar next to entities indicating health.");
        EN_DESCRIPTIONS.put("scale", "Overall size scaling factor for the rendered element.");
        EN_DESCRIPTIONS.put("auto-scale", "Dynamically scales the render size based on the entity's distance from you.");
        EN_DESCRIPTIONS.put("background", "Renders a translucent dark background behind text or panels for contrast.");
        EN_DESCRIPTIONS.put("shadow", "Draws a drop shadow behind text and shapes.");
        EN_DESCRIPTIONS.put("distance", "Displays the exact distance (in blocks) to the target.");
        EN_DESCRIPTIONS.put("health", "Displays numerical health values.");
        EN_DESCRIPTIONS.put("armor", "Displays armor values or equipped armor icons.");
        EN_DESCRIPTIONS.put("effects", "Shows active potion effects or states on the target.");
        EN_DESCRIPTIONS.put("opacity", "Alpha transparency of backgrounds or filled shapes (0-255).");
        EN_DESCRIPTIONS.put("outline-color", "Color of the outer border lines.");
        EN_DESCRIPTIONS.put("Animations", "Enables smooth transitional animations for HUD overlays (slide, fade in/out).");
        EN_DESCRIPTIONS.put("Rage Indicator", "Displays your current Rage state, FOV circle, or locked target near the crosshair.");
        EN_DESCRIPTIONS.put("Gold Indicator", "Tracks and beautifully animates your current money/gold balance and changes.");
        EN_DESCRIPTIONS.put("Zombies Info", "A board showing the current round, remaining zombies, zone, and teammate status.");
        EN_DESCRIPTIONS.put("TargetHUD", "An overlay that pops up when attacking, displaying a 3D head, health, armor, and name of the victim.");
        EN_DESCRIPTIONS.put("Watermark", "Displays the Arcadium logo, FPS, time, and server info in the corner of the screen.");
        EN_DESCRIPTIONS.put("Power-Up Indicator", "Displays active power-up names and remaining timer duration.");
        EN_DESCRIPTIONS.put("Threat Indicator", "An overlay at the top of the screen displaying nearby Bosses or high-threat special enemies with health, distance, and angle direction.");
        EN_DESCRIPTIONS.put("Threat Name", "Shows the name of the threat entity.");
        EN_DESCRIPTIONS.put("Threat Level", "Shows the threat level badge (e.g. BOSS, CRITICAL, 5s INSTANT KILL).");
        EN_DESCRIPTIONS.put("Threat Distance", "Shows the real-time distance in blocks to the threat.");
        EN_DESCRIPTIONS.put("Threat Direction", "Shows the relative camera angle and direction (Left, Right, Front, Behind) towards the threat.");
        EN_DESCRIPTIONS.put("Threat HP Text", "Shows the numerical health points or percentage of the threat.");
        EN_DESCRIPTIONS.put("Threat HP Bar", "Renders an animated dynamic health bar for the threat.");

        // --- Target Filters ---
        EN_DESCRIPTIONS.put("players", "Target or render human players.");
        EN_DESCRIPTIONS.put("friends", "Target or render users added to your friend list.");
        EN_DESCRIPTIONS.put("enemies", "Target or render entities designated as enemies.");
        EN_DESCRIPTIONS.put("bosses", "Target or render boss-tier entities.");
        EN_DESCRIPTIONS.put("mobs", "Target or render standard hostile mobs.");
        EN_DESCRIPTIONS.put("animals", "Target or render passive/neutral animals.");
        EN_DESCRIPTIONS.put("bots", "Include anti-cheat generated fake entities (Not recommended).");
        EN_DESCRIPTIONS.put("creepers", "Target or render creepers.");
        EN_DESCRIPTIONS.put("Priority", "Sets the priority standard for selecting targets when using AutoAim (e.g., Closest Distance, Lowest Health, Smallest FOV).");
        EN_DESCRIPTIONS.put("Crosshair", "Draws a customized crosshair at the center of the screen to help you aim better.");
        EN_DESCRIPTIONS.put("DefaultAimPos", "Sets the default body part to aim at (e.g., Head, Chest).");
        EN_DESCRIPTIONS.put("ClickGUI", "Manage and configure all feature modules with a visual interactive interface.");
        EN_DESCRIPTIONS.put("Show Tooltips", "When enabled, displays a detailed tooltip description when you hover over modules or settings.");
    }

    private static Map<String, String> getDict() {
        ClientTheme theme = ClientTheme.getInstance();
        if (theme != null && theme.languageMode != null) {
            // Index 0: English, 1: Chinese
            if (theme.languageMode.getValue() == 1) {
                return ZH_DESCRIPTIONS;
            }
        }
        return EN_DESCRIPTIONS;
    }

    /**
     * \u83b7\u53d6\u6a21\u5757\u7684\u63cf\u8ff0
     */
    public static String getModuleDescription(String moduleName) {
        return getDict().get(moduleName);
    }

    /**
     * \u83b7\u53d6\u5177\u4f53\u8bbe\u7f6e\u9879\u7684\u63cf\u8ff0
     * \u4f18\u5148\u5339\u914d "ModuleName.PropertyName" (\u7cbe\u786e\u5339\u914d)
     * \u5982\u679c\u6ca1\u6709\uff0c\u5219\u5c1d\u8bd5\u5339\u914d\u53bb\u9664\u6b66\u5668\u524d\u7f00\u7684\u901a\u7528\u540d\u79f0\uff0c\u6700\u540e\u5339\u914d\u5168\u5c40
     */
    public static String getPropertyDescription(String moduleName, String propertyName) {
        Map<String, String> dict = getDict();
        
        // 1. \u5c1d\u8bd5\u5b8c\u5168\u7cbe\u786e\u5339\u914d (\u5982 Rage.Swap)
        if (moduleName != null && !moduleName.isEmpty()) {
            String exactKey = moduleName + "." + propertyName;
            if (dict.containsKey(exactKey)) {
                return dict.get(exactKey);
            }
        }
        
        // 2. \u5982\u679c\u662f\u6b66\u5668\u72ec\u7acb\u8bbe\u7f6e (\u5982 PistolRange, RifleSmooth)\uff0c\u63d0\u53d6\u901a\u7528\u540e\u7f00 (Range, Smooth) \u5339\u914d
        if (propertyName.endsWith("Range")) {
            return dict.get("Range");
        }
        if (propertyName.endsWith("Smooth")) {
            return dict.get("Smooth");
        }
        if (propertyName.endsWith("Delay")) {
            return dict.get("Delay");
        }
        if (propertyName.endsWith("Predict")) {
            return dict.get("Predict");
        }
        
        // 3. \u5c1d\u8bd5\u6a21\u7cca\u5168\u5c40\u5339\u914d
        return dict.get(propertyName);
    }
}
