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
import net.minecraft.item.ItemSword;
import net.minecraft.util.StringUtils;

public class BossAndThreatTracker {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static void track(ZombiesHudData data) {
        update(data);
    }

    public static void update(ZombiesHudData data) {
        data.activeBosses.clear();
        data.activeThreats.clear();
        data.indicatorTargets.clear();

        if (!data.inZombiesGame || mc.theWorld == null || mc.thePlayer == null) return;

        double pX = mc.thePlayer.posX;
        double pY = mc.thePlayer.posY + mc.thePlayer.getEyeHeight();
        double pZ = mc.thePlayer.posZ;
        float pYaw = mc.thePlayer.rotationYaw;
        float pPitch = mc.thePlayer.rotationPitch;

        for (Entity entity : mc.theWorld.loadedEntityList) {
            if (entity == null || entity == mc.thePlayer) continue;
            if (!(entity instanceof EntityLivingBase)) continue;
            if (entity instanceof EntityPlayer) continue;

            EntityLivingBase living = (EntityLivingBase) entity;
            if (living.isDead || living.getHealth() <= 0) continue;

            double dx = living.posX - pX;
            double dy = (living.posY + living.getEyeHeight()) - pY;
            double dz = living.posZ - pZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

            // Max tracking radius: 120 blocks
            if (dist > 120.0) continue;

            double hAngle = AngleUtil.getHorizontalAngle(mc.thePlayer, living.posX, living.posZ);
            double vAngle = AngleUtil.getVerticalAngle(mc.thePlayer, living.posX, living.posY + living.getEyeHeight(), living.posZ);

            String rawName = living.getCustomNameTag();
            if (rawName == null || rawName.trim().isEmpty()) {
                rawName = living.getName();
            }
            String cleanName = StringUtils.stripControlCodes(rawName).trim();

            // 1. Boss Detection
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
                boss.horizontalAngle = hAngle;
                boss.verticalAngle = vAngle;
                boss.health = living.getHealth();
                boss.maxHealth = living.getMaxHealth();

                // World Ender has 5s kill window
                if (boss.id.equalsIgnoreCase("WORLD_ENDER")) {
                    boss.threat = ThreatLevel.INSTANT_FAIL;
                    boss.isFinalBoss = true;
                } else if (boss.id.equalsIgnoreCase("BROODMOTHER") || boss.id.equalsIgnoreCase("HEROBRINE") || boss.id.equalsIgnoreCase("THE_WARDEN")) {
                    boss.threat = ThreatLevel.FINAL_BOSS;
                    boss.isFinalBoss = true;
                } else {
                    boss.threat = ThreatLevel.BOSS;
                    boss.isFinalBoss = false;
                }

                data.activeBosses.add(boss);

                // Bosses always enter top indicator candidate pool
                IndicatorTarget target = new IndicatorTarget(
                        boss.id, boss.displayName, boss.entityId, boss.uuid,
                        boss.x, boss.y, boss.z, boss.distance,
                        boss.horizontalAngle, boss.verticalAngle,
                        boss.isFinalBoss ? IndicatorType.FINAL_BOSS : IndicatorType.BOSS,
                        boss.threat, boss.health, boss.maxHealth, 1.0f
                );
                data.indicatorTargets.add(target);
                continue;
            }

            // 2. Mini-Boss Detection (Bad Blood twins & Graveyard)
            if (isMiniBossEntity(living, cleanName)) {
                TrackedThreat mini = new TrackedThreat();
                mini.id = cleanName.toUpperCase();
                mini.displayName = cleanName;
                mini.entityId = living.getEntityId();
                mini.uuid = living.getUniqueID();
                mini.x = living.posX;
                mini.y = living.posY;
                mini.z = living.posZ;
                mini.distance = dist;
                mini.horizontalAngle = hAngle;
                mini.verticalAngle = vAngle;
                mini.health = living.getHealth();
                mini.maxHealth = living.getMaxHealth();
                mini.threat = cleanName.equalsIgnoreCase("Gertrude") ? ThreatLevel.CRITICAL : ThreatLevel.HIGH;
                mini.classification = EntityClassification.MINI_BOSS;

                data.activeThreats.add(mini);

                // Mini-Bosses always enter indicator candidate pool
                IndicatorTarget target = new IndicatorTarget(
                        mini.id, mini.displayName, mini.entityId, mini.uuid,
                        mini.x, mini.y, mini.z, mini.distance,
                        mini.horizontalAngle, mini.verticalAngle,
                        IndicatorType.MINI_BOSS, mini.threat,
                        mini.health, mini.maxHealth, 1.0f
                );
                data.indicatorTargets.add(target);
                continue;
            }

            // 3. Special Mobs and Threat Classification
            TrackedThreat threat = classifySpecialEnemy(living, cleanName, dist, hAngle, vAngle, data);
            if (threat != null) {
                data.activeThreats.add(threat);

                // Indicator Filtering:
                // 1) Tier 3 (Critical): Global 120 blocks added to indicator
                // 2) Tier 2 (High): Added to indicator only if dist <= 30 blocks
                // 3) Tier 1 (Special) & Tier 0 (Common): Never added to indicatorTargets
                if (threat.threat == ThreatLevel.CRITICAL) {
                    IndicatorTarget target = new IndicatorTarget(
                            threat.id, threat.displayName, threat.entityId, threat.uuid,
                            threat.x, threat.y, threat.z, threat.distance,
                            threat.horizontalAngle, threat.verticalAngle,
                            IndicatorType.CRITICAL_ENEMY, threat.threat,
                            threat.health, threat.maxHealth, 1.0f
                    );
                    data.indicatorTargets.add(target);
                } else if (threat.threat == ThreatLevel.HIGH && dist <= 30.0) {
                    IndicatorTarget target = new IndicatorTarget(
                            threat.id, threat.displayName, threat.entityId, threat.uuid,
                            threat.x, threat.y, threat.z, threat.distance,
                            threat.horizontalAngle, threat.verticalAngle,
                            IndicatorType.HIGH_THREAT, threat.threat,
                            threat.health, threat.maxHealth, 1.0f
                    );
                    data.indicatorTargets.add(target);
                }
            }
        }

        // Sort by absolute priority and select primary target
        data.sortAndSelectPrimaryTarget();
    }

    private static boolean isBossEntity(EntityLivingBase living, String name, ZombiesHudData data) {
        String lower = name.toLowerCase();

        // 1. World Ender
        if (lower.contains("world ender") || lower.contains("终焉灭世者")) return true;

        // 2. Dead End Bosses
        if ((lower.contains("bombie") || lower.contains("自爆僵尸王")) && !lower.contains("li'l") && !lower.contains("lil") && !lower.contains("迷你")) return true;
        if (lower.contains("inferno") || lower.contains("炼狱")) return true;
        if (lower.contains("broodmother") || lower.contains("母巢守护者")) return true;

        // 3. Bad Blood Bosses
        if (lower.contains("king slime") || lower.contains("史莱姆王")) return true;
        if ((lower.contains("wither") || lower.contains("凋灵")) && !lower.contains("skeleton") && !lower.contains("zombie") && !lower.contains("骷髅") && !lower.contains("僵尸")) return true;
        if ((lower.contains("herobrine") || lower.contains("恶灵领主")) && !lower.contains("minion") && !lower.contains("随从")) return true;

        // 4. Prison Bosses
        if (lower.contains("warden") || lower.contains("典狱长")) return true;
        if (lower.contains("corrupted pigman") || lower.contains("corrupeted pigman") || lower.contains("堕落腐化猪人") || lower.contains("堕落猪人")) return true;
        if ((lower.contains("angry prisoner") || lower.contains("暴怒囚犯")) && !lower.contains("minion") && !lower.contains("follower") && !lower.contains("随从") && !lower.contains("信徒")) return true;

        // 5. Alien Arcadium Bosses / Heavy Bosses
        if (lower.contains("the old one") || lower.contains("古老者")) return true;
        if (lower.contains("rainbow giant") || lower.contains("彩虹巨人")) return true;

        // Entity type heuristics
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
        if (lower.contains("herobrine") || lower.contains("恶灵领主")) return "HEROBRINE";
        if (lower.contains("wither") || lower.contains("凋灵")) return "WITHER";
        if (lower.contains("king slime") || lower.contains("史莱姆王")) return "KING_SLIME";
        if (lower.contains("warden") || lower.contains("典狱长")) return "THE_WARDEN";
        if (lower.contains("corrupted pigman") || lower.contains("堕落腐化猪人") || lower.contains("堕落猪人")) return "CORRUPTED_PIGMAN";
        if (lower.contains("angry prisoner") || lower.contains("暴怒囚犯")) return "ANGRY_PRISONER";
        if (lower.contains("rainbow giant") || lower.contains("彩虹巨人")) return "RAINBOW_GIANT";
        if (lower.contains("the old one") || lower.contains("古老者")) return "THE_OLD_ONE";
        if (living instanceof EntityGiantZombie) return "GIANT_BOSS";
        if (living instanceof EntityWither) return "WITHER_BOSS";
        return "UNKNOWN_BOSS";
    }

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
        String lower = name.toLowerCase();

        // ==================== TIER 3: Critical Threat ====================

        // 1. Ender Zombie
        if (lower.contains("ender zombie") || lower.contains("末影僵尸") || (data.map == ZombiesMap.DEAD_END && lower.contains("ender"))) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "ENDER_ZOMBIE";
            t.displayName = "Ender Zombie";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            t.specialNote = "Dead End #1 Threat: knockback immune, enrages on hit, spawns endermite";
            return t;
        }

        // 2. Guardian Zombie
        if (living instanceof EntityGuardian || lower.contains("guardian") || lower.contains("守卫者")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "GUARDIAN_ZOMBIE";
            t.displayName = "Guardian Zombie";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.RANGED_ENEMY;
            t.specialNote = "Piercing high damage laser beam";
            return t;
        }

        // 3. Drowned Wolf
        if ((lower.contains("drowned wolf") || lower.contains("水鬼狼")) ||
                ((living instanceof EntityWolf || lower.contains("wolf")) && data.map == ZombiesMap.PRISON && data.currentRound >= 21)) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "DROWNED_WOLF";
            t.displayName = "Drowned Wolf";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.FAST_ENEMY;
            t.specialNote = "Prison R21+ major death cause! Ultra-fast swarm";
            return t;
        }

        // 4. Knight Drowned
        if (lower.contains("knight drowned") || lower.contains("水鬼骑士") || (data.map == ZombiesMap.PRISON && hasDiamondSword(living))) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "KNIGHT_DROWNED";
            t.displayName = "Knight Drowned";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            t.specialNote = "Wields diamond sword, high burst damage";
            return t;
        }

        // 5. Tank Zombie
        if (lower.contains("tank zombie") || lower.contains("装甲坦克") || (data.map == ZombiesMap.PRISON && hasIronOrChainArmor(living) && living.getMaxHealth() >= 40)) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "TANK_ZOMBIE";
            t.displayName = "Tank Zombie";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            t.specialNote = "Knockback immune, heavy armor and HP";
            return t;
        }

        // 6. Herobrine's Minion
        if (lower.contains("herobrine's minion") || lower.contains("herobrine minion") || (data.map == ZombiesMap.BAD_BLOOD && lower.contains("minion"))) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "HEROBRINE_MINION";
            t.displayName = "Herobrine's Minion";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SUMMONED_ENEMY;
            t.specialNote = "Random teleport ambush";
            return t;
        }

        // 7. Wither Skeleton
        if (living instanceof EntitySkeleton && ((EntitySkeleton) living).getSkeletonType() == 1) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "WITHER_SKELETON";
            t.displayName = "Wither Skeleton";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            t.specialNote = "Helmet blocks one headshot";
            return t;
        }

        // 8. Nurse Zombie
        if (lower.contains("nurse") || lower.contains("护士")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "NURSE_ZOMBIE";
            t.displayName = "Nurse Zombie";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "Continuously heals all surrounding zombies";
            return t;
        }

        // 9. Charged Creeper
        if (living instanceof EntityCreeper && ((EntityCreeper) living).getPowered()) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "CHARGED_CREEPER";
            t.displayName = "Charged Creeper";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.EXPLOSIVE_ENEMY;
            t.specialNote = "Devastating explosion upon being hit";
            return t;
        }

        // 10. Shady Skeleton / Invisible Zombie / Sentinel
        if (living.isInvisible() || lower.contains("invisible") || lower.contains("sentinel") || lower.contains("shady")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.visible = false;
            t.threat = ThreatLevel.CRITICAL;
            if (data.map == ZombiesMap.PRISON) {
                t.id = "SHADY_SKELETON";
                t.displayName = "Shady Skeleton";
            } else if (data.map == ZombiesMap.ALIEN_ARCADIUM) {
                t.id = "SENTINEL";
                t.displayName = "Sentinel";
            } else {
                t.id = "INVISIBLE_ZOMBIE";
                t.displayName = "Invisible Zombie";
            }
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "Invisible body, tracked via coordinates";
            return t;
        }

        // 11. Fire Lord & Molten Zombie
        if (lower.contains("fire lord") || lower.contains("firelord") || lower.contains("烈焰领主")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "FIRE_LORD";
            t.displayName = "Fire Lord";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "High burn damage, spawns Magma Cubes";
            return t;
        }
        if (lower.contains("molten") || lower.contains("熔岩")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "MOLTEN_ZOMBIE";
            t.displayName = "Molten Zombie";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            t.specialNote = "Continuous lethal lava burn damage";
            return t;
        }

        // 12. Inferno Pigman / Headless Pigman / Tank Drowned
        if (lower.contains("inferno pigman") || (data.map == ZombiesMap.PRISON && lower.contains("inferno"))) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "INFERNO_PIGMAN";
            t.displayName = "Inferno Pigman";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }
        if (lower.contains("headless") || lower.contains("无头")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "HEADLESS_PIGMAN";
            t.displayName = "Headless Pigman";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.SUMMONED_ENEMY;
            return t;
        }
        if (lower.contains("tank drowned")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "TANK_DROWNED";
            t.displayName = "Tank Drowned";
            t.threat = ThreatLevel.CRITICAL;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            return t;
        }

        // ==================== TIER 2: High Threat ====================

        // 13. Explosive Enemies
        if (lower.contains("li'l bombie") || lower.contains("lil bombie") || lower.contains("da bomb") || lower.contains("bomb") || lower.contains("炸弹")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = lower.contains("da bomb") ? "DA_BOMB" : (lower.contains("li'l") || lower.contains("lil") ? "LIL_BOMBIE" : "BOMB_ZOMBIE");
            t.displayName = lower.contains("da bomb") ? "Da Bomb" : (t.id.equals("LIL_BOMBIE") ? "Li'l Bombie" : "Bomb Zombie");
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.EXPLOSIVE_ENEMY;
            return t;
        }

        // 14. Creeper
        if (living instanceof EntityCreeper) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "CREEPER";
            t.displayName = "Creeper";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.EXPLOSIVE_ENEMY;
            return t;
        }

        // 15. Blaze
        if (living instanceof EntityBlaze || lower.contains("blaze") || lower.contains("烈焰人")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "BLAZE";
            t.displayName = "Blaze";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 16. Witch
        if (living instanceof EntityWitch || lower.contains("witch") || lower.contains("女巫")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "WITCH";
            t.displayName = "Witch";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 17. Skelefish
        if (data.map == ZombiesMap.DEAD_END && living instanceof EntitySkeleton) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "SKELEFISH";
            t.displayName = "Skelefish";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 18. Zombie Wolf / Werewolf
        if (living instanceof EntityWolf || lower.contains("werewolf") || lower.contains("wolf") || lower.contains("狼")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            if (lower.contains("werewolf") || lower.contains("狼人")) {
                t.id = "WEREWOLF";
                t.displayName = "Werewolf";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.SPECIAL_ENEMY;
                t.specialNote = "High HP and single hit melee damage";
            } else {
                t.id = "ZOMBIE_WOLF";
                t.displayName = "Zombie Wolf";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.FAST_ENEMY;
            }
            return t;
        }

        // 19. Fire Zombie / Wither Zombie
        if (lower.contains("fire zombie") || lower.contains("烈焰僵尸")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "FIRE_ZOMBIE";
            t.displayName = "Fire Zombie";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }
        if (lower.contains("wither zombie") || lower.contains("凋灵僵尸")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "WITHER_ZOMBIE";
            t.displayName = "Wither Zombie";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.CRITICAL_ENEMY;
            return t;
        }

        // 20. Ghast
        if (living instanceof EntityGhast || lower.contains("ghast") || lower.contains("恶魂")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "GHAST";
            t.displayName = "Ghast";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 21. Iron Golem
        if (living instanceof EntityIronGolem || lower.contains("golem") || lower.contains("铁傀儡")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "IRON_GOLEM";
            t.displayName = "Iron Golem";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        // 22. Clown
        if (lower.contains("clown") || lower.contains("小丑")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "CLOWN";
            t.displayName = "Clown";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.EXPLOSIVE_ENEMY;
            return t;
        }

        // 23. Giant
        if (lower.contains("giant") || lower.contains("巨人")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "GIANT";
            t.displayName = "Giant";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.BOSS;
            return t;
        }

        // 24. Space Blaster
        if (lower.contains("space blaster") || lower.contains("blaster") || lower.contains("射击兵")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "SPACE_BLASTER";
            t.displayName = "Space Blaster";
            t.threat = ThreatLevel.HIGH;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        // 25. Prison Dedicated Enemies
        if (data.map == ZombiesMap.PRISON) {
            if (living instanceof EntityPigZombie && ((EntityPigZombie) living).isChild()) {
                TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
                t.id = "BABY_PRISONER_PIGMAN";
                t.displayName = "Baby Prisoner Pigman";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.FAST_ENEMY;
                t.specialNote = "Fits into 1-block tunnels";
                return t;
            }
            if (lower.contains("frost") || lower.contains("寒霜") || lower.contains("冰冻")) {
                TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
                t.id = "FROST_ZOMBIE";
                t.displayName = "Frost Zombie";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.SPECIAL_ENEMY;
                return t;
            }
            if (lower.contains("king drowned") || lower.contains("水鬼王")) {
                TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
                t.id = "KING_DROWNED";
                t.displayName = "King Drowned";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.RANGED_ENEMY;
                return t;
            }
            if (lower.contains("human") || lower.contains("人类僵尸")) {
                TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
                t.id = "HUMAN_ZOMBIE";
                t.displayName = "Human Zombie";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.SPECIAL_ENEMY;
                return t;
            }
            if (lower.contains("murder") || lower.contains("谋杀")) {
                TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
                t.id = lower.contains("pigman") ? "MURDER_PIGMAN" : "MURDER_ZOMBIE";
                t.displayName = lower.contains("pigman") ? "Murder Pigman" : "Murder Zombie";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.FAST_ENEMY;
                return t;
            }
            if (lower.contains("fly") || lower.contains("飞行")) {
                TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
                t.id = lower.contains("pigman") ? "FLY_PIGMAN" : "FLY_ZOMBIE";
                t.displayName = lower.contains("pigman") ? "Fly Pigman" : "Fly Zombie";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.RANGED_ENEMY;
                return t;
            }
            if (lower.contains("drowned") || lower.contains("水鬼") || lower.contains("溺尸")) {
                TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
                t.id = "DROWNED_PRISON";
                t.displayName = "Prison Drowned";
                t.threat = ThreatLevel.HIGH;
                t.classification = EntityClassification.RANGED_ENEMY;
                return t;
            }
        }

        // ==================== TIER 1: Special Mechanism ====================

        if (lower.contains("empowered") || lower.contains("强化僵尸")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "EMPOWERED_ZOMBIE";
            t.displayName = "Empowered Zombie";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (living instanceof EntitySlime) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "SLIME";
            t.displayName = "Slime";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (living instanceof EntityMagmaCube) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "MAGMA_CUBE";
            t.displayName = "Magma Cube";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (living instanceof EntityCaveSpider) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "CAVE_SPIDER";
            t.displayName = "Cave Spider";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (lower.contains("space grunt") || lower.contains("grunt")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "SPACE_GRUNT";
            t.displayName = "Space Grunt";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.NORMAL_ENEMY;
            return t;
        }

        if (lower.contains("worm") || lower.contains("蠕虫")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "WORM_ZOMBIE";
            t.displayName = "Worm Zombie";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (lower.contains("chagluglu")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "CHAGLUGLU";
            t.displayName = "Chagluglu";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (lower.contains("eye hunter") || lower.contains("猎眼者")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "EYE_HUNTER";
            t.displayName = "Eye Hunter";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        if (lower.contains("guard") || lower.contains("警卫")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "GUARD_ZOMBIE";
            t.displayName = "Guard Zombie";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (lower.contains("scuba") || lower.contains("潜水")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "SCUBA_ZOMBIE";
            t.displayName = "Scuba Zombie";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.FAST_ENEMY;
            return t;
        }

        if (lower.contains("basketball") || lower.contains("篮球")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "BASKETBALL_ZOMBIE";
            t.displayName = "Basketball Zombie";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SPECIAL_ENEMY;
            return t;
        }

        if (data.map == ZombiesMap.PRISON && living instanceof EntitySkeleton) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "PRISONER_SKELETON";
            t.displayName = "Prisoner Skeleton";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.RANGED_ENEMY;
            return t;
        }

        if (lower.contains("follower") || lower.contains("信徒") || lower.contains("随从")) {
            TrackedThreat t = createBaseThreat(living, dist, hAngle, vAngle);
            t.id = "FOLLOWER";
            t.displayName = "Follower";
            t.threat = ThreatLevel.MEDIUM;
            t.classification = EntityClassification.SUMMONED_ENEMY;
            return t;
        }

        // Unknown entity diagnostics
        String customTag = living.getCustomNameTag();
        if (customTag != null && !customTag.trim().isEmpty() && !lower.contains("zombie") && !lower.contains("pigman")) {
            String equipmentInfo = getEquipmentSummary(living);
            String logEntry = String.format("[UNKNOWN_%s_ENTITY] Round=%d, Type=%s, Name=%s, Equip=[%s], Pos=(%.1f,%.1f,%.1f), HP=%.1f/%.1f, Room=%s",
                    data.map.name(), data.currentRound,
                    living.getClass().getSimpleName(), name,
                    equipmentInfo,
                    living.posX, living.posY, living.posZ,
                    living.getHealth(), living.getMaxHealth(),
                    data.currentRoom.isEmpty() ? "Unknown" : data.currentRoom);
            if (data.unrecordedEntities.size() < 30 && !data.unrecordedEntities.contains(logEntry)) {
                data.unrecordedEntities.add(logEntry);
            }
        }

        // Tier 0: Common Enemy (Filtered as null)
        return null;
    }

    private static TrackedThreat createBaseThreat(EntityLivingBase living, double dist, double hAngle, double vAngle) {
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
        return t;
    }

    private static boolean hasDiamondSword(EntityLivingBase living) {
        ItemStack held = living.getHeldItem();
        if (held != null && held.getItem() instanceof ItemSword) {
            return held.getDisplayName().toLowerCase().contains("diamond") || held.getItem().getUnlocalizedName().toLowerCase().contains("diamond");
        }
        return false;
    }

    private static boolean hasIronOrChainArmor(EntityLivingBase living) {
        for (int i = 1; i <= 4; i++) {
            ItemStack armor = living.getEquipmentInSlot(i);
            if (armor != null) {
                String unloc = armor.getItem().getUnlocalizedName().toLowerCase();
                if (unloc.contains("iron") || unloc.contains("chain")) {
                    return true;
                }
            }
        }
        return false;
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
        return sb.length() > 0 ? sb.toString() : "None";
    }
}
