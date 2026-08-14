package arcadium.clientother.zombies.detector;

import arcadium.clientother.zombies.data.*;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class BossAndThreatTracker {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static void track(ZombiesHudData data) {
        if (mc.theWorld == null || mc.thePlayer == null || !data.inZombiesGame) {
            return;
        }

        data.activeBosses.clear();
        data.activeThreats.clear();
        data.indicatorTargets.clear();
        data.unrecordedEntities.clear();

        // FIX ISSUE-6: 快照拷贝防止 ConcurrentModificationException
        List<Entity> snapshot;
        try {
            snapshot = new ArrayList<>(mc.theWorld.loadedEntityList);
        } catch (Exception e) {
            return;
        }

        for (Entity entity : snapshot) {
            if (entity == null || entity == mc.thePlayer || entity.isDead) continue;
            if (!(entity instanceof EntityLivingBase)) continue;
            // FIX ISSUE-7: 排除玩家实体，避免误判玩家为 Mini-Boss
            if (entity instanceof EntityPlayer) continue;

            EntityLivingBase living = (EntityLivingBase) entity;
            if (living.getHealth() <= 0.0f) continue;

            double dist = mc.thePlayer.getDistanceToEntity(entity);
            if (dist > 120.0) continue; // 仅检测 120 格以内加载实体

            double horizAngle = AngleUtil.getHorizontalAngle(mc.thePlayer, entity.posX, entity.posZ);
            double vertAngle = AngleUtil.getVerticalAngle(mc.thePlayer, entity.posX, entity.posY, entity.posZ);

            String rawName = living.getCustomNameTag();
            String cleanName = StringUtils.stripControlCodes(rawName).trim();
            if (cleanName.isEmpty()) {
                cleanName = living.getName();
            }

            // ==========================================
            // 1. BOSS 级别识别
            // ==========================================
            if (isBossEntity(living, cleanName, data)) {
                BossState boss = new BossState();
                boss.id = resolveBossId(living, cleanName, data);
                boss.displayName = cleanName.isEmpty() ? boss.id : cleanName;
                boss.entityId = living.getEntityId();
                boss.uuid = living.getUniqueID();
                boss.x = living.posX;
                boss.y = living.posY;
                boss.z = living.posZ;
                boss.distance = dist;
                boss.horizontalAngle = horizAngle;
                boss.verticalAngle = vertAngle;
                boss.health = living.getHealth();
                boss.maxHealth = living.getMaxHealth();
                boss.healthPercent = boss.maxHealth > 0 ? (boss.health / boss.maxHealth) * 100f : 100f;
                boss.spawnRound = data.currentRound;

                // 根据回合验证 Boss 置信度 (FIX ISSUE-5 部分)
                if (boss.isWorldEnder()) {
                    boss.threat = ThreatLevel.INSTANT_FAIL;
                    boss.classification = EntityClassification.FINAL_BOSS;
                    boss.confidence = data.currentRound >= 101 ? DetectionConfidence.CONFIRMED : DetectionConfidence.UNVERIFIED;
                } else if (cleanName.toLowerCase().contains("broodmother") || cleanName.toLowerCase().contains("herobrine") || cleanName.toLowerCase().contains("warden")) {
                    boss.threat = ThreatLevel.FINAL_BOSS;
                    boss.classification = EntityClassification.FINAL_BOSS;
                    boss.confidence = data.currentRound >= 30 ? DetectionConfidence.CONFIRMED : DetectionConfidence.UNVERIFIED;
                } else {
                    boss.threat = ThreatLevel.BOSS;
                    boss.classification = EntityClassification.BOSS;
                    boss.confidence = DetectionConfidence.CONFIRMED;
                }

                data.activeBosses.add(boss);

                // 添加至 HUD 指示器候选列表
                IndicatorTarget target = new IndicatorTarget(
                        boss.id, boss.displayName, boss.entityId, boss.uuid,
                        boss.x, boss.y, boss.z, boss.distance,
                        boss.horizontalAngle, boss.verticalAngle,
                        IndicatorType.BOSS, boss.threat, boss.health, boss.maxHealth, 1.0f
                );
                data.indicatorTargets.add(target);
                continue;
            }

            // ==========================================
            // 2. MINI-BOSS 级别识别 (Bad Blood 等)
            // ==========================================
            if (isMiniBossEntity(living, cleanName)) {
                TrackedThreat threat = new TrackedThreat();
                threat.id = cleanName.toUpperCase();
                threat.displayName = cleanName;
                threat.entityId = living.getEntityId();
                threat.uuid = living.getUniqueID();
                threat.x = living.posX;
                threat.y = living.posY;
                threat.z = living.posZ;
                threat.distance = dist;
                threat.horizontalAngle = horizAngle;
                threat.verticalAngle = vertAngle;
                threat.health = living.getHealth();
                threat.maxHealth = living.getMaxHealth();
                threat.threat = ThreatLevel.HIGH;
                threat.classification = EntityClassification.MINI_BOSS;

                data.activeThreats.add(threat);

                IndicatorTarget target = new IndicatorTarget(
                        threat.id, threat.displayName, threat.entityId, threat.uuid,
                        threat.x, threat.y, threat.z, threat.distance,
                        threat.horizontalAngle, threat.verticalAngle,
                        IndicatorType.MINI_BOSS, threat.threat, threat.health, threat.maxHealth, 0.95f
                );
                data.indicatorTargets.add(target);
                continue;
            }

            // ==========================================
            // 3. 特殊高危与普通敌人群体识别
            // ==========================================
            TrackedThreat threat = classifySpecialEnemy(living, cleanName, dist, horizAngle, vertAngle, data);
            if (threat != null) {
                data.activeThreats.add(threat);

                // 若属于高危以上威胁，加入 HUD 指示器候选
                if (threat.threat.getPriority() >= ThreatLevel.HIGH.getPriority()) {
                    IndicatorTarget target = new IndicatorTarget(
                            threat.id, threat.displayName, threat.entityId, threat.uuid,
                            threat.x, threat.y, threat.z, threat.distance,
                            threat.horizontalAngle, threat.verticalAngle,
                            IndicatorType.SPECIAL_ENEMY, threat.threat, threat.health, threat.maxHealth, 0.9f
                    );
                    data.indicatorTargets.add(target);
                }
            }
        }

        // 智能排序并遴选第一核心目标
        data.sortAndSelectPrimaryTarget();
    }

    private static boolean isBossEntity(EntityLivingBase living, String name, ZombiesHudData data) {
        String lower = name.toLowerCase();
        if ((lower.contains("bombie") || lower.contains("自爆僵尸王")) && !lower.contains("li'l") && !lower.contains("lil") && !lower.contains("迷你")) return true;
        if (lower.contains("inferno") || lower.contains("炼狱") || lower.contains("broodmother") || lower.contains("母巢守护者")) return true;
        if (lower.contains("king slime") || lower.contains("史莱姆王") || lower.contains("wither") || lower.contains("凋灵") || lower.contains("herobrine")) return true;
        if (lower.contains("world ender") || lower.contains("终焉灭世者") || lower.contains("warden") || lower.contains("典狱长") || lower.contains("the old one") || lower.contains("古老者") || lower.contains("rainbow giant") || lower.contains("彩虹巨人")) return true;

        if (living instanceof EntityGiantZombie || living instanceof EntityWither) return true;
        if (living instanceof EntitySlime && ((EntitySlime) living).getSlimeSize() >= 10) return true;
        return false;
    }

    private static String resolveBossId(EntityLivingBase living, String name, ZombiesHudData data) {
        String lower = name.toLowerCase();
        if (lower.contains("world ender") || lower.contains("终焉灭世者")) return "WORLD_ENDER";
        if (lower.contains("broodmother") || lower.contains("母巢守护者")) return "BROODMOTHER";
        if (lower.contains("inferno") || lower.contains("炼狱")) return "INFERNO";
        if (lower.contains("bombie") || lower.contains("自爆僵尸王")) return "BOMBIE";
        if (lower.contains("herobrine")) return "HEROBRINE";
        if (lower.contains("wither") || lower.contains("凋灵")) return "WITHER";
        if (lower.contains("king slime") || lower.contains("史莱姆王")) return "KING_SLIME";
        if (lower.contains("warden") || lower.contains("典狱长")) return "THE_WARDEN";
        if (lower.contains("rainbow giant") || lower.contains("彩虹巨人")) return "RAINBOW_GIANT";
        if (lower.contains("the old one") || lower.contains("古老者")) return "THE_OLD_ONE";
        if (living instanceof EntityGiantZombie) return "GIANT_BOSS";
        if (living instanceof EntityWither) return "WITHER_BOSS";
        return "UNKNOWN_BOSS";
    }

    // 精确匹配 Mini-Boss 名称，兼容中英文
    private static boolean isMiniBossEntity(EntityLivingBase living, String name) {
        String lower = name.toLowerCase().trim();
        return lower.equals("lily") || lower.equals("莉莉")
                || lower.equals("ellie") || lower.equals("艾莉")
                || lower.equals("clarence") || lower.equals("克莱伦斯")
                || lower.equals("adam") || lower.equals("亚当")
                || lower.equals("steve") || lower.equals("史蒂夫")
                || lower.equals("gertrude") || lower.equals("格特鲁德");
    }

    private static TrackedThreat classifySpecialEnemy(EntityLivingBase living, String name,
                                                       double dist, double hAngle, double vAngle,
                                                       ZombiesHudData data) {
        TrackedThreat t = new TrackedThreat();
        t.entityId = living.getEntityId();
        t.uuid = living.getUniqueID();
        t.x = living.posX;
        t.y = living.posY;
        t.z = living.posZ;
        t.distance = dist;
        t.horizontalAngle = hAngle;
        t.verticalAngle = vAngle;
        t.health = living.getHealth();
        t.maxHealth = living.getMaxHealth();

        String lower = name.toLowerCase();

        // 1. 自爆类
        if (lower.contains("li'l bombie") || lower.contains("lil bombie") || lower.contains("da bomb")) {
            t.id = lower.contains("da bomb") ? "DA_BOMB" : "LIL_BOMBIE";
            t.displayName = lower.contains("da bomb") ? "大爆弹僵尸 (Da Bomb)" : "迷你炸药怪 (Li'l Bombie)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.EXPLOSIVE_ENEMY;
            return t;
        }

        // 2. 闪电高压苦力怕
        if (living instanceof EntityCreeper) {
            EntityCreeper creeper = (EntityCreeper) living;
            if (creeper.getPowered()) {
                t.id = "CHARGED_CREEPER";
                t.displayName = "高压闪电苦力怕 (Charged Creeper)";
                t.threat = ThreatLevel.CRITICAL;
                t.classification = EntityClassification.EXPLOSIVE_ENEMY;
            } else {
                t.id = "CREEPER";
                t.displayName = "苦力怕 (Creeper)";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.EXPLOSIVE_ENEMY;
            }
            return t;
        }

        // 3. 守卫者 (激光远程高危)
        if (living instanceof EntityGuardian) {
            t.id = "GUARDIAN_ZOMBIE";
            t.displayName = "守卫者僵尸 (Guardian Laser)";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 4. 末影僵尸
        if (lower.contains("ender zombie") || lower.contains("ender")) {
            t.id = "ENDER_ZOMBIE";
            t.displayName = "末影僵尸 (Ender Zombie)";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            return t;
        }

        // 5. 恶魂 / 烈焰人 / 女巫
        if (living instanceof EntityGhast) {
            t.id = "GHAST";
            t.displayName = "恶魂 (Ghast)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }
        if (living instanceof EntityBlaze) {
            t.id = "BLAZE";
            t.displayName = "烈焰人 (Blaze)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }
        if (living instanceof EntityWitch) {
            t.id = "WITCH";
            t.displayName = "女巫 (Witch)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 6. 隐形僵尸 (必须依靠真实 Entity Position 追踪，不能依靠 Rendering Visibility)
        if (living.isInvisible()) {
            t.id = "INVISIBLE_ZOMBIE";
            t.displayName = "隐形潜行僵尸 (Invisible Zombie)";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.visible = false;
            return t;
        }

        // 7. 僵尸狼 / 狼人
        if (living instanceof EntityWolf || lower.contains("werewolf")) {
            if (lower.contains("werewolf")) {
                t.id = "WEREWOLF";
                t.displayName = "狼人 (Werewolf)";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.SPECIAL_ENEMY;
                t.specialNote = "高血量近战超高单发伤害";
            } else {
                t.id = "ZOMBIE_WOLF";
                t.displayName = "狂暴僵尸狼 (Zombie Wolf)";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.FAST_ENEMY;
            }
            return t;
        }
        if (lower.contains("wolf") || lower.contains("zombie wolf")) {
            t.id = "ZOMBIE_WOLF";
            t.displayName = "狂暴僵尸狼 (Zombie Wolf)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.FAST_ENEMY;
            return t;
        }

        // 8. 凋灵骷髅 (铁盔装甲、爆头减伤判定)
        if (living instanceof EntitySkeleton && ((EntitySkeleton) living).getSkeletonType() == 1) {
            t.id = "WITHER_SKELETON";
            t.displayName = "重装凋灵骷髅 (Wither Skeleton)";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            t.specialNote = "铁盔装甲、爆头存在减伤判定";
            return t;
        }

        // 9. 骷髅射手 (远程高频射击)
        if (living instanceof EntitySkeleton) {
            t.id = "SKELEFISH";
            t.displayName = "骷髅射手 (Skeleton / Skelefish)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 10. 小僵尸 (极速近战)
        if (living instanceof EntityZombie && ((EntityZombie) living).isChild()) {
            t.id = "BABY_ZOMBIE";
            t.displayName = "极速小僵尸 (Baby Zombie)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.FAST_ENEMY;
            return t;
        }

        // 11. 猪人僵尸 (火焰免疫)
        if (living instanceof EntityPigZombie) {
            t.id = "PIG_ZOMBIE";
            t.displayName = "猪人僵尸 (Pig Zombie)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "火焰与燃烧免疫";
            return t;
        }

        // 12. 洞穴蜘蛛 (Bad Blood Crypt/Dungeon)
        if (living instanceof EntityCaveSpider) {
            t.id = "CAVE_SPIDER";
            t.displayName = "洞穴蜘蛛 (Cave Spider)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        // 13. 史莱姆 (Bad Blood Slime Zombie 分裂产物)
        if (living instanceof EntitySlime) {
            t.id = "SLIME";
            t.displayName = "史莱姆 (Slime)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "附带强击退效果";
            return t;
        }

        // 14. 岩浆怪 (Magma Zombie 死后分裂)
        if (living instanceof EntityMagmaCube) {
            t.id = "MAGMA_CUBE";
            t.displayName = "岩浆怪 (Magma Cube)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        // 15. 外星系敌人 (AA)
        if (lower.contains("space blaster") || lower.contains("blaster")) {
            t.id = "SPACE_BLASTER";
            t.displayName = "太空射击兵 (Space Blaster)";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }
        if (lower.contains("eye hunter")) {
            t.id = "EYE_HUNTER";
            t.displayName = "猎眼者 (Eye Hunter)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }
        if (lower.contains("worm")) {
            t.id = "WORM_ZOMBIE";
            t.displayName = "分裂蠕虫 (Worm Zombie)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "被击杀后分裂出多只小型蠕虫";
            return t;
        }
        if (lower.contains("chagluglu")) {
            t.id = "CHAGLUGLU";
            t.displayName = "漂浮水母怪 (Chagluglu)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }
        if (lower.contains("fire lord") || lower.contains("firelord")) {
            t.id = "FIRE_LORD";
            t.displayName = "烈焰领主 (Fire Lord)";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "超高伤害近战、持续生成高阶岩浆怪";
            return t;
        }
        if (lower.contains("molten")) {
            t.id = "MOLTEN_ZOMBIE";
            t.displayName = "熔岩僵尸 (Molten Zombie)";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }
        if (lower.contains("space grunt") || lower.contains("grunt")) {
            t.id = "SPACE_GRUNT";
            t.displayName = "太空步兵 (Space Grunt)";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.NORMAL_ENEMY;
            return t;
        }

        // 16. 具有自定义名称标签的可疑实体(非普通僵尸) → 记录为 UNKNOWN
        // FIX ISSUE-3: 实现提示词 §59 的未知实体运行时日志
        String customTag = living.getCustomNameTag();
        if (customTag != null && !customTag.trim().isEmpty()) {
            String equipmentInfo = getEquipmentSummary(living);
            String logEntry = String.format("[UNKNOWN] Map=%s, Round=%d, Type=%s, Name=%s, Equipment=[%s], Pos=(%.1f,%.1f,%.1f), HP=%.1f/%.1f, Room=%s",
                    data.map.getDisplayName(), data.currentRound,
                    living.getClass().getSimpleName(), name,
                    equipmentInfo,
                    living.posX, living.posY, living.posZ,
                    living.getHealth(), living.getMaxHealth(),
                    data.currentRoom.isEmpty() ? "未知" : data.currentRoom);
            // 限制最多记录 20 条防止内存泄漏
            if (data.unrecordedEntities.size() < 20) {
                data.unrecordedEntities.add(logEntry);
            }
            // 不猜测为 Boss，不创建 TrackedThreat
        }

        // FIX ISSUE-2: 普通僵尸返回 null，不创建 TrackedThreat 对象
        // 避免高波次上百只普通怪每帧创建大量短命对象引发 GC 抖动
        return null;
    }

    private static String getEquipmentSummary(EntityLivingBase living) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            ItemStack stack = living.getEquipmentInSlot(i);
            if (stack != null) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(stack.getDisplayName());
            }
        }
        return sb.length() > 0 ? sb.toString() : "无装备";
    }
}
