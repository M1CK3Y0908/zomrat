package zomrat.clientother.module.modules;

import zomrat.Zomrat;
import zomrat.clientmisc.enums.ChatColors;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.PacketEvent;
import zomrat.clientmisc.event.impl.Render3DEvent;
import zomrat.clientmisc.event.impl.TickEvent;
import zomrat.clientmain.mixin.IAccessorRenderManager;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.FloatProperty;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.render.RenderUtil;
import zomrat.clientother.util.TeamUtil;
import zomrat.clientother.util.text.I18n;
import zomrat.clientother.zombies.data.ZombiesHudData;
import zomrat.clientother.zombies.data.ZombiesMap;
import zomrat.clientother.zombies.engine.ZombiesDetectionEngine;
import zomrat.clientother.zombies.powerups.PowerupPatternEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class NameTags extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final DecimalFormat healthFormatter = new DecimalFormat("0.0", new DecimalFormatSymbols(Locale.US));

    // 精简后的核心控制选项
    public final FloatProperty scale = new FloatProperty("Scale", 1.0F, 0.5F, 2.0F);
    public final BooleanProperty throughWalls = new BooleanProperty("Through Walls", true);
    public final BooleanProperty powerupMob = new BooleanProperty("Powerup Mob", true);
    public final BooleanProperty armor = new BooleanProperty("Armor", true);
    public final BooleanProperty effects = new BooleanProperty("Effects", true);

    // 加成怪检测追踪列表与状态
    private final List<Integer> trackedMobIds = Collections.synchronizedList(new ArrayList<>());
    private int currentTrackedRound = 0;
    private boolean startCollecting = true;

    public NameTags() {
        super("NameTags", false);
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.theWorld == null || mc.thePlayer == null) {
            trackedMobIds.clear();
            startCollecting = true;
            return;
        }

        ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
        if (!data.inZombiesGame || !powerupMob.getValue()) {
            trackedMobIds.clear();
            return;
        }

        // 监测切波重置收集状态
        if (data.currentRound != currentTrackedRound) {
            currentTrackedRound = data.currentRound;
            trackedMobIds.clear();
            startCollecting = true;
        }

        // 移除已死亡实体
        trackedMobIds.removeIf(id -> {
            Entity ent = mc.theWorld.getEntityByID(id);
            return ent == null || ent.isDead || (ent instanceof EntityLivingBase && ((EntityLivingBase) ent).getHealth() <= 0);
        });
    }

    @EventTarget
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (!isEnabled() || !powerupMob.getValue() || mc.theWorld == null || mc.thePlayer == null) return;

        Entity entity = event.entity;
        if (!(entity instanceof EntityLivingBase) || entity.equals(mc.thePlayer) || entity instanceof EntityPlayer || entity instanceof EntityArmorStand) {
            return;
        }

        ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
        if (!data.inZombiesGame) return;

        EntityLivingBase mob = (EntityLivingBase) entity;

        // 过滤非有效僵尸末日敌怪实体
        if (!isValidZombieMob(mob, data.map)) return;

        if (startCollecting) {
            int incoming = PowerupPatternEngine.getInstance().getIncomingPowerups(data.currentRound);
            int targetLimit;
            if (PowerupPatternEngine.getInstance().isPatternEmpty()) {
                targetLimit = data.currentRound == 1 ? 1 : 2;
            } else {
                targetLimit = incoming > 0 ? incoming : 0;
            }

            if (targetLimit > 0 && trackedMobIds.size() < targetLimit) {
                if (!trackedMobIds.contains(mob.getEntityId())) {
                    trackedMobIds.add(mob.getEntityId());
                }
            }

            if (trackedMobIds.size() >= targetLimit && targetLimit > 0) {
                startCollecting = false;
            }
        }
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!isEnabled() || !powerupMob.getValue() || mc.theWorld == null) return;

        // 捕获拾取加成聊天消息，自动校准 Pattern 规律
        if (event.getPacket() instanceof S02PacketChat) {
            S02PacketChat chatPacket = (S02PacketChat) event.getPacket();
            String unformatted = chatPacket.getChatComponent().getUnformattedText();
            ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();

            if (data.inZombiesGame && data.currentRound > 0) {
                PowerupPatternEngine.getInstance().onPowerupActivated(unformatted, data.currentRound, data.map);
            }
        }
    }

    private boolean isValidZombieMob(EntityLivingBase entity, ZombiesMap map) {
        if (entity instanceof EntityZombie ||
                entity instanceof EntitySlime ||
                entity instanceof EntityWolf ||
                entity instanceof EntityWitch ||
                entity instanceof EntityEndermite ||
                entity instanceof EntityCreeper ||
                entity instanceof EntityBlaze ||
                entity instanceof EntitySkeleton ||
                entity instanceof EntityGhast ||
                entity instanceof EntityIronGolem ||
                entity instanceof EntitySilverfish ||
                entity instanceof EntityGiantZombie ||
                entity instanceof EntityCaveSpider ||
                entity instanceof EntityMagmaCube ||
                (entity instanceof EntityGuardian && entity.getMaxHealth() > 30)) {

            if (entity instanceof EntityWolf && map == ZombiesMap.ALIEN_ZOMRAT && entity.getDistanceSq(-16.5, 72, -0.5) <= 36) {
                return false;
            }
            return true;
        }
        return false;
    }

    public boolean shouldRenderTags(EntityLivingBase entityLivingBase) {
        if (entityLivingBase == null || entityLivingBase.deathTime > 0 || entityLivingBase.isDead || entityLivingBase.getHealth() <= 0) {
            return false;
        } else if (mc.getRenderViewEntity() != null && mc.getRenderViewEntity().getDistanceToEntity(entityLivingBase) > 512.0F) {
            return false;
        } else if (entityLivingBase instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entityLivingBase;
            if (FreeCam.cameraEntity != null && player == FreeCam.cameraEntity) {
                return false;
            }

            if (player == mc.thePlayer) {
                FreeCam freeCam = (FreeCam) Zomrat.moduleManager.modules.get(FreeCam.class);
                boolean inFreeCam = (freeCam != null && freeCam.isEnabled());
                boolean inFreeLook = (FreeLook.active);
                boolean inThirdPerson = (mc.gameSettings != null && mc.gameSettings.thirdPersonView != 0);
                return inFreeCam || inFreeLook || inThirdPerson;
            }
            return true;
        }
        return true;
    }

    private boolean isMobEntity(EntityLivingBase entity) {
        return entity instanceof EntityMob || entity instanceof EntitySlime || entity instanceof EntityIronGolem ||
               entity instanceof EntityWolf || entity instanceof EntityGhast || entity instanceof EntityGiantZombie ||
               entity instanceof EntitySilverfish || entity instanceof EntityEndermite || entity instanceof EntityMagmaCube;
    }

    @EventTarget
    public void onRender(Render3DEvent event) {
        if (!this.isEnabled()) return;

        UFontRenderer font = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(16) : null;
        if (font == null) return;

        IAccessorRenderManager rm = (IAccessorRenderManager) mc.getRenderManager();
        if (rm == null) return;

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);

        List<Entity> entityList = TeamUtil.getLoadedEntitiesSorted();
        for (Entity entity : entityList) {
            if (!(entity instanceof EntityLivingBase)) continue;
            EntityLivingBase living = (EntityLivingBase) entity;

            if (!this.shouldRenderTags(living)) continue;
            if (!entity.ignoreFrustumCheck && !RenderUtil.isInViewFrustum(entity.getEntityBoundingBox(), 10.0)) continue;

            String teamName = TeamUtil.stripName(entity);
            if (entity instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) entity;
                String rawName = net.minecraft.util.StringUtils.stripControlCodes(entity.getName());
                String syncUsername = null;
                String syncRole = null;

                if (entity == mc.thePlayer && zomrat.clientmisc.backend.WebClient.isLoggedIn) {
                    syncUsername = zomrat.clientmisc.backend.WebClient.currentUsername;
                    syncRole = zomrat.clientmisc.backend.WebClient.currentRole;
                } else if (zomrat.clientmisc.backend.WsClient.getInstance() != null && zomrat.clientmisc.backend.WsClient.getInstance().syncedPlayers.containsKey(rawName)) {
                    zomrat.clientmisc.backend.WsClient.ClientSyncData data = zomrat.clientmisc.backend.WsClient.getInstance().syncedPlayers.get(rawName);
                    syncUsername = data.username;
                    syncRole = data.role;
                }

                // 1. 先对 Minecraft 游戏 IGN 名字进行假名替换
                teamName = NameHider.formatPlayerName(player, teamName);

                // 2. 拼装云端同步身份标识
                if (syncUsername != null && !syncUsername.isEmpty()) {
                    String role = syncRole != null ? syncRole : "User";
                    String prefix;
                    if ("Dev".equalsIgnoreCase(role) || "Developer".equalsIgnoreCase(role)) {
                        prefix = "&c[Dev] ";
                    } else if ("Admin".equalsIgnoreCase(role)) {
                        prefix = "&9[Admin] ";
                    } else {
                        prefix = "&a[User] ";
                    }
                    teamName = prefix + "&7[" + syncUsername + "]&r " + teamName;
                }
            }

            if (StringUtils.isBlank(EnumChatFormatting.getTextWithoutFormattingCodes(teamName))) continue;

            double distance = mc.getRenderViewEntity() != null ? mc.getRenderViewEntity().getDistanceToEntity(entity) : 0.0;
            if (distance > 128.0) continue;

            double x = RenderUtil.lerpDouble(entity.posX, entity.lastTickPosX, event.getPartialTicks()) - rm.getRenderPosX();
            double yOffset = entity instanceof EntityPlayer ? (entity.height + (entity.isSneaking() ? 0.35 : 0.45)) : (entity.height + 0.35);
            double y = RenderUtil.lerpDouble(entity.posY, entity.lastTickPosY, event.getPartialTicks()) - rm.getRenderPosY() + yOffset;
            double z = RenderUtil.lerpDouble(entity.posZ, entity.lastTickPosZ, event.getPartialTicks()) - rm.getRenderPosZ();

            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, z);

            // 强制对齐相机视角 (Billboard)
            float viewY = (FreeLook.active ? FreeLook.cameraYaw : mc.getRenderManager().playerViewY);
            float viewX = (FreeLook.active ? FreeLook.cameraPitch : mc.getRenderManager().playerViewX);
            GlStateManager.rotate(-viewY, 0.0F, 1.0F, 0.0F);
            float view = (mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F);
            GlStateManager.rotate(viewX * view, 1.0F, 0.0F, 0.0F);

            // 距离自适应缩放 (与加成怪/留怪提示公式 100% 一致)
            double scaleFactor = Math.pow(Math.min(Math.max(distance, 4.0), 96.0), 0.75) * 0.0055 * (double) this.scale.getValue();
            GlStateManager.scale(-scaleFactor, -scaleFactor, 1.0);

            // 格式化距离文本
            String distanceText = String.format("&7%dm&r ", (int) distance);

            // 格式化血量
            float health = living.getHealth();
            float absorption = living.getAbsorptionAmount();
            float max = living.getMaxHealth();
            float percent = Math.min(Math.max((health + absorption) / max, 0.0F), 1.0F);

            String healColor = "&a";
            if (percent < 0.25f) healColor = "&c";
            else if (percent < 0.5f) healColor = "&6";
            else if (percent < 0.75f) healColor = "&e";

            String healText = String.format(
                    " %s%s%s",
                    healColor,
                    healthFormatter.format((double) health / 2.0),
                    absorption > 0.0F ? String.format(" &6%s&r", healthFormatter.format((double) absorption / 2.0)) : "&r"
            );

            // 僵尸末日胜场徽章
            String zombiesBadge = "";
            if (entity instanceof EntityPlayer && zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData().inZombiesGame) {
                zomrat.clientother.zombies.api.HypixelZombiesApiHelper.ZombiesPlayerStats zStats =
                        zomrat.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().getCachedStats(entity.getName());
                if (zStats != null) {
                    zombiesBadge = " &e[🏆" + zStats.wins + "]";
                } else {
                    zomrat.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().fetchPlayerZombiesStatsAsync(entity.getName(), null);
                }
            }

            // 加成怪标识检测
            boolean isPowerup = powerupMob.getValue() && trackedMobIds.contains(entity.getEntityId());
            String powerupBadge = isPowerup ? (I18n.isChinese() ? " &6[加成怪]&r" : " &6[POWERUP MOB]&r") : "";

            String fullFormatted = ChatColors.formatColor(distanceText + teamName + powerupBadge + zombiesBadge + healText);
            int textW = font.getStringWidth(fullFormatted);

            // =========================================================================
            // 风格写死：与加成怪/留怪卡片 100% 一致 (ClickGUI 工业风暗黑微光卡片)
            // =========================================================================
            int padX = 7;
            int padY = 4;
            float cardW = textW + padX * 2;
            float cardH = font.getHeight() + padY * 2;
            float halfW = cardW / 2.0f;
            float halfH = cardH / 2.0f;

            // 顶部条高亮颜色与边框判定
            int topBarColor = themeColor;
            int borderColor = new Color(255, 255, 255, 25).getRGB();

            if (isPowerup) {
                topBarColor = new Color(255, 180, 20).getRGB(); // 加成怪高亮金黄
                borderColor = topBarColor;
            } else if (entity instanceof EntityPlayer) {
                EntityPlayer p = (EntityPlayer) entity;
                if (TeamUtil.isFriend(p)) {
                    topBarColor = Zomrat.friendManager.getColor().getRGB();
                    borderColor = topBarColor;
                } else if (TeamUtil.isTarget(p)) {
                    topBarColor = Zomrat.targetManager.getColor().getRGB();
                    borderColor = topBarColor;
                }
            } else if (entity instanceof EntityDragon || entity instanceof EntityWither) {
                topBarColor = new Color(180, 50, 220).getRGB(); // Boss 紫色
            } else if (isMobEntity(living)) {
                topBarColor = new Color(255, 75, 75).getRGB();   // 敌怪红
            } else if (entity instanceof EntityAnimal || entity instanceof EntityVillager) {
                topBarColor = new Color(80, 210, 80).getRGB();   // 被动生物绿
            }

            // 1. GL 状态初始化与深度隔离
            GlStateManager.disableLighting();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            if (this.throughWalls.getValue()) {
                GlStateManager.disableDepth();
                GlStateManager.depthMask(false);
            }

            // 2. 绘制纯色暗黑卡片与边框：必须显式禁用 2D 纹理与背面剔除，杜绝闪烁与变透明
            GlStateManager.disableTexture2D();
            GlStateManager.disableCull();

            // 2.1 ClickGUI 风格暗黑半透明底色卡片
            RenderUtil.drawRect(-halfW, -halfH, halfW, halfH, new Color(20, 20, 20, 220).getRGB());

            // 2.2 顶部高亮线条 (严格联动主题/状态)
            RenderUtil.drawRect(-halfW, -halfH, halfW, -halfH + 2.0f, topBarColor);

            // 2.3 微弱外轮廓边框
            RenderUtil.drawRect(-halfW, -halfH, -halfW + 1.0f, halfH, borderColor);
            RenderUtil.drawRect(halfW - 1.0f, -halfH, halfW, halfH, borderColor);
            RenderUtil.drawRect(-halfW, halfH - 1.0f, halfW, halfH, borderColor);

            // 3. 恢复 2D 纹理用于绘制清晰文字与装备
            GlStateManager.enableTexture2D();
            GlStateManager.enableCull();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            // 3.1 文字居中渲染 (纯净白色基底 + 格式化颜色代码)
            font.drawString(fullFormatted, -halfW + padX, -halfH + padY + 1.0f, 0xFFFFFFFF, true);

            // 3.2 装备渲染 (居中于卡片上方)
            int extraHeight = (int) halfH + 2;
            if (this.armor.getValue()) {
                ArrayList<ItemStack> renderingItems = new ArrayList<>();
                for (int i = 4; i >= 0; i--) {
                    ItemStack itemStack = null;
                    if (i == 0) {
                        itemStack = living.getHeldItem();
                    } else {
                        itemStack = living.getCurrentArmor(i - 1);
                    }
                    if (itemStack != null) {
                        renderingItems.add(itemStack);
                    }
                }
                if (!renderingItems.isEmpty()) {
                    int offset = renderingItems.size() * -8;
                    for (int i = 0; i < renderingItems.size(); i++) {
                        RenderUtil.renderItemInGUI(renderingItems.get(i), offset + i * 16, -extraHeight - 16);
                    }
                    extraHeight += 16;
                    RenderHelper.disableStandardItemLighting();
                    GlStateManager.disableLighting();
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.enableTexture2D();
                    GlStateManager.enableBlend();
                }
            }

            // 3.3 药水效果图标渲染
            if (entity instanceof EntityPlayer && this.effects.getValue()) {
                List<PotionEffect> effects = ((EntityPlayer) entity)
                        .getActivePotionEffects()
                        .stream()
                        .filter(potionEffect -> Potion.potionTypes[potionEffect.getPotionID()].hasStatusIcon())
                        .collect(Collectors.toList());
                if (!effects.isEmpty()) {
                    GlStateManager.pushMatrix();
                    GlStateManager.scale(0.5F, 0.5F, 1.0F);
                    int offset = effects.size() * -9;
                    for (int i = 0; i < effects.size(); i++) {
                        RenderUtil.renderPotionEffect(effects.get(i), offset + i * 18, -(extraHeight * 2) - 18);
                    }
                    GlStateManager.popMatrix();
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.enableTexture2D();
                    GlStateManager.enableBlend();
                }
            }

            // 4. 彻底还原 GL 状态
            if (this.throughWalls.getValue()) {
                GlStateManager.depthMask(true);
                GlStateManager.enableDepth();
            }

            GlStateManager.disableBlend();
            GlStateManager.enableLighting();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
        }
    }
}
