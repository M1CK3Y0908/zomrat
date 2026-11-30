package zomrat.clientmisc.aiassistant;

import zomrat.clientother.util.ZombiesInfoHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;

import java.util.Collection;
import java.util.List;

public class AiContextHelper {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static String getWeaponName(ItemStack itemStack) {
        if (itemStack == null || itemStack.getItem() == null) {
            return "空手 (Empty Hand)";
        }
        Item item = itemStack.getItem();
        String customName = itemStack.hasDisplayName() ? itemStack.getDisplayName() : "";

        String weaponType;

        // 1. Ragebot 枪械库映射 (All 13 Guns)
        if (item == Items.wooden_hoe) {
            weaponType = "手枪 (Pistol - 木锄)";
        } else if (item == Items.stone_hoe) {
            weaponType = "步枪 (Rifle - 石锄)";
        } else if (item == Items.iron_hoe) {
            weaponType = "霰弹枪 (Shotgun - 铁锄)";
        } else if (item == Items.golden_hoe) {
            weaponType = "火焰发射器 (Flame - 金锄)";
        } else if (item == Items.diamond_hoe) {
            weaponType = "消音冲锋枪/水枪 (Soaker - 钻石锄)";
        } else if (item == Items.wooden_shovel) {
            weaponType = "狙击枪 (Sniper - 木锹)";
        } else if (item == Items.stone_shovel) {
            weaponType = "火箭发射器 (Rocket - 石锹)";
        } else if (item == Items.iron_shovel) {
            weaponType = "飞镖枪 (Dart - 铁锹)";
        } else if (item == Items.golden_shovel) {
            weaponType = "彩虹发射器 (Rainbow - 金锹)";
        } else if (item == Items.golden_pickaxe) {
            weaponType = "掘金者 (GoldDigger - 金镐)";
        } else if (item == Items.diamond_pickaxe) {
            weaponType = "电磁脉冲炮/电击枪 (Zapper - 钻石镐)";
        } else if (item == Items.shears) {
            weaponType = "远古守卫者/切割剪 (Elder - 剪刀)";
        } else if (item == Items.flint_and_steel) {
            weaponType = "双管霰弹枪 (DoubleBarrel - 打火石)";
        }
        // 2. 近战刀剑 (Swords)
        else if (item == Items.diamond_sword) {
            weaponType = "钻石剑 (Diamond Sword)";
        } else if (item == Items.iron_sword) {
            weaponType = "铁剑 (Iron Sword)";
        } else if (item == Items.golden_sword) {
            weaponType = "金剑 (Golden Sword)";
        } else if (item == Items.stone_sword) {
            weaponType = "石剑 (Stone Sword)";
        } else if (item == Items.wooden_sword) {
            weaponType = "木剑 (Wooden Sword)";
        }
        // 3. 近战战斧 (Axes)
        else if (item == Items.diamond_axe) {
            weaponType = "钻石斧 (Diamond Axe)";
        } else if (item == Items.iron_axe) {
            weaponType = "铁斧 (Iron Axe)";
        } else if (item == Items.golden_axe) {
            weaponType = "金斧 (Golden Axe)";
        } else if (item == Items.stone_axe) {
            weaponType = "石斧 (Stone Axe)";
        } else if (item == Items.wooden_axe) {
            weaponType = "木斧 (Wooden Axe)";
        }
        // 4. 远程与投掷武器 (Ranged & Projectiles)
        else if (item == Items.bow) {
            weaponType = "弓 (Bow)";
        } else if (item == Items.fishing_rod) {
            weaponType = "钓鱼竿 (Fishing Rod)";
        } else if (item == Items.snowball) {
            weaponType = "雪球 (Snowball)";
        } else if (item == Items.egg) {
            weaponType = "鸡蛋 (Egg)";
        } else if (item == Items.ender_pearl) {
            weaponType = "末影珍珠 (Ender Pearl)";
        } else if (item == Items.potionitem) {
            weaponType = "药水 (Potion)";
        } else if (item == Items.golden_apple) {
            weaponType = itemStack.getItemDamage() == 1 ? "附魔金苹果/神金 (Enchanted Golden Apple)" : "金苹果 (Golden Apple)";
        } else if (item == Items.experience_bottle) {
            weaponType = "附魔之瓶 (Exp Bottle)";
        } else if (item == Items.fire_charge) {
            weaponType = "火焰弹 (Fire Charge)";
        } else if (item == Item.getItemFromBlock(Blocks.tnt)) {
            weaponType = "TNT 炸药 (TNT)";
        } else {
            weaponType = itemStack.getDisplayName();
        }

        if (!customName.isEmpty() && !customName.equalsIgnoreCase(weaponType)) {
            return String.format("%s [自定义名: %s]", weaponType, customName);
        }
        return weaponType;
    }

    public static String buildGameContext(EntityPlayer player) {
        if (player == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();

        // 1. 客户端登录与身份信息
        String clientUser = zomrat.clientmisc.backend.WebClient.currentUsername;
        if (clientUser == null || clientUser.isEmpty()) {
            clientUser = mc.getSession() != null ? mc.getSession().getUsername() : "未知用户";
        }
        String clientRole = zomrat.clientmisc.backend.WebClient.currentRole;
        if (clientRole == null || clientRole.isEmpty()) {
            clientRole = "User";
        }

        sb.append("【客户端与用户身份】\n");
        sb.append(String.format("- 客户端用户名: %s\n", clientUser));
        sb.append(String.format("- 客户端身份组: %s\n", clientRole));
        if (mc.getSession() != null) {
            sb.append(String.format("- 游戏内角色名(IGN): %s\n", mc.getSession().getUsername()));
        }

        // 2. 当前对局进程 (Zombies 记分板数据)
        ZombiesInfoHelper.GameInfo zInfo = ZombiesInfoHelper.parse();
        sb.append("\n【当前对局进程与地图状态】\n");
        if (zInfo != null) {
            if (!zInfo.round.isEmpty()) sb.append(String.format("- 当前回合: %s\n", zInfo.round));
            if (!zInfo.zombiesLeft.isEmpty()) sb.append(String.format("- 剩余僵尸数量: %s只\n", zInfo.zombiesLeft));
            if (!zInfo.difficulty.isEmpty()) sb.append(String.format("- 游戏难度: %s\n", zInfo.difficulty));
            if (!zInfo.area.isEmpty()) sb.append(String.format("- 所在区域/房间: %s\n", zInfo.area));
            if (!zInfo.time.isEmpty()) sb.append(String.format("- 已进行时间: %s\n", zInfo.time));
            if (!zInfo.players.isEmpty()) {
                sb.append("- 队伍成员金币与击杀:\n");
                for (ZombiesInfoHelper.PlayerInfo p : zInfo.players) {
                    sb.append(String.format("  * %s: 金币/状态=%s, 击杀数=%d\n", p.name, p.goldText, p.kills));
                }
            }
        } else {
            sb.append("- 记分板状态: 非 Hypixel Zombies 专属房间或处于等待大厅\n");
        }

        // 3. 全局高精检测器感知 (四大地图 Boss、Mini-Boss、特殊高危怪与专属机制)
        String zombiesDetectionSummary = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getFormattedSummaryForAi();
        sb.append("\n【全量地图机制与高危威胁检测器数据】\n");
        sb.append(zombiesDetectionSummary).append("\n");

        // 4. 最近局内大事件动向
        List<String> events = AiGameTracker.getRecentEvents();
        if (!events.isEmpty()) {
            sb.append("【最近局内大事件与动向】\n");
            for (String ev : events) {
                sb.append("- ").append(ev).append("\n");
            }
            sb.append("\n");
        }

        // 5. 周围敌情与常规威胁感知
        sb.append("【常规威胁感知】\n");
        sb.append("- ").append(AiGameTracker.getThreatSummary()).append("\n");

        // 5. 队友状态
        sb.append("\n【队友实时站位与状态】\n");
        sb.append(AiGameTracker.getTeammatesSummary());

        // 6. 玩家自身状态与装备
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();
        float hearts = health / 2.0f;
        ItemStack heldItem = player.getHeldItem();
        String weaponInfo = getWeaponName(heldItem);

        sb.append("\n【玩家自身生命与装备状态】\n");
        sb.append(String.format("- 当前血量: %.1f / %.1f (%.1f颗心)\n", health, maxHealth, hearts));
        sb.append(String.format("- 当前手持主武器: %s\n", weaponInfo));
        sb.append(String.format("- 当前坐标位置: X=%.1f, Y=%.1f, Z=%.1f\n", player.posX, player.posY, player.posZ));

        // Hotbar items
        sb.append("- 快捷栏武器清单: [");
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.inventory.mainInventory[i];
            if (stack != null) {
                sb.append(String.format("槽%d: %s", i + 1, getWeaponName(stack))).append("; ");
            }
        }
        sb.append("]\n");

        // Armor
        ItemStack helmet = player.getCurrentArmor(3);
        ItemStack chest = player.getCurrentArmor(2);
        ItemStack legs = player.getCurrentArmor(1);
        ItemStack boots = player.getCurrentArmor(0);
        sb.append("- 穿戴护甲: ");
        sb.append(helmet != null ? helmet.getDisplayName() : "无头盔").append(", ");
        sb.append(chest != null ? chest.getDisplayName() : "无胸甲").append(", ");
        sb.append(legs != null ? legs.getDisplayName() : "无护腿").append(", ");
        sb.append(boots != null ? boots.getDisplayName() : "无靴子").append("\n");

        // Potion effects
        Collection<PotionEffect> effects = player.getActivePotionEffects();
        if (effects != null && !effects.isEmpty()) {
            sb.append("- 激活药水/能力效果: ");
            for (PotionEffect ef : effects) {
                sb.append(ef.getEffectName()).append("(等级").append(ef.getAmplifier() + 1).append("), ");
            }
            sb.append("\n");
        }

        return sb.toString();
    }
}
