package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmain.mixin.IAccessorRenderManager;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.impl.Render3DEvent;
import arcadium.clientmisc.event.impl.TickEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.FloatProperty;
import arcadium.clientother.property.properties.IntProperty;
import arcadium.clientvisual.render.RenderUtil;
import arcadium.clientother.util.text.I18n;
import arcadium.clientother.zombies.data.ZombiesHudData;
import arcadium.clientother.zombies.data.ZombiesMap;
import arcadium.clientother.zombies.engine.ZombiesDetectionEngine;
import arcadium.clientother.zombies.powerups.PowerupPatternEngine;
import arcadium.clientother.zombies.util.LanguageUtils;
import arcadium.clientvisual.font.UFontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PowerupMobESP extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public final IntProperty predictCount = new IntProperty("Predict Count", 2, 1, 3);
    public final BooleanProperty throughWalls = new BooleanProperty("Through Walls", true);
    public final FloatProperty scale = new FloatProperty("Scale", 1.0F, 0.5F, 2.0F);

    private final List<Integer> trackedMobIds = Collections.synchronizedList(new ArrayList<>());
    private int currentTrackedRound = 0;
    private boolean startCollecting = true;

    public PowerupMobESP() {
        super("PowerupMobESP", true);
    }

    @EventTarget
    public void onTick(TickEvent event) {
        if (mc.theWorld == null || mc.thePlayer == null) {
            trackedMobIds.clear();
            startCollecting = true;
            return;
        }

        ZombiesHudData data = ZombiesDetectionEngine.getInstance().getHudData();
        if (!data.inZombiesGame) {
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
        if (!isEnabled() || mc.theWorld == null || mc.thePlayer == null) return;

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
                targetLimit = data.currentRound == 1 ? 1 : predictCount.getValue();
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
        if (!isEnabled() || mc.theWorld == null) return;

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

    @EventTarget
    public void onRender3D(Render3DEvent event) {
        if (!isEnabled() || mc.theWorld == null || mc.thePlayer == null || trackedMobIds.isEmpty()) return;

        IAccessorRenderManager rm = (IAccessorRenderManager) mc.getRenderManager();
        if (rm == null) return;

        UFontRenderer font = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;
        if (font == null) return;

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);

        synchronized (trackedMobIds) {
            for (int id : trackedMobIds) {
                Entity ent = mc.theWorld.getEntityByID(id);
                if (ent == null || ent.isDead || (ent instanceof EntityLivingBase && ((EntityLivingBase) ent).getHealth() <= 0)) {
                    continue;
                }

                double x = RenderUtil.lerpDouble(ent.posX, ent.lastTickPosX, event.getPartialTicks()) - rm.getRenderPosX();
                double y = RenderUtil.lerpDouble(ent.posY, ent.lastTickPosY, event.getPartialTicks()) - rm.getRenderPosY() + ent.height + 0.35;
                double z = RenderUtil.lerpDouble(ent.posZ, ent.lastTickPosZ, event.getPartialTicks()) - rm.getRenderPosZ();

                double distance = mc.getRenderViewEntity() != null ? mc.getRenderViewEntity().getDistanceToEntity(ent) : 0.0;
                if (distance > 128.0) continue;

                GlStateManager.pushMatrix();
                GlStateManager.translate(x, y, z);

                // 强制对齐相机视角 (Billboard)
                float viewY = (FreeLook.active ? FreeLook.cameraYaw : mc.getRenderManager().playerViewY);
                float viewX = (FreeLook.active ? FreeLook.cameraPitch : mc.getRenderManager().playerViewX);
                GlStateManager.rotate(-viewY, 0.0F, 1.0F, 0.0F);
                float view = (mc.gameSettings.thirdPersonView == 2 ? -1.0F : 1.0F);
                GlStateManager.rotate(viewX, view, 0.0F, 0.0F);

                // 距离自适应缩放 (兼顾远近清晰度)
                double scaleFactor = Math.pow(Math.min(Math.max(distance, 4.0), 96.0), 0.75) * 0.0055 * (double) this.scale.getValue();
                GlStateManager.scale(-scaleFactor, -scaleFactor, 1.0);

                // GL 状态隔离
                GlStateManager.disableLighting();
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
                GlStateManager.enableTexture2D();

                if (this.throughWalls.getValue()) {
                    GlStateManager.disableDepth();
                    GlStateManager.depthMask(false);
                }

                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

                // 纯净文本 (无 emoji，无图标)
                String label = I18n.isChinese() ? "加成怪" : "POWERUP MOB";

                int textW = font.getStringWidth(label);
                int padX = 7;
                int padY = 4;
                float cardW = textW + padX * 2;
                float cardH = font.getHeight() + padY * 2;
                float halfW = cardW / 2.0f;
                float halfH = cardH / 2.0f;

                // 1. ClickGUI 风格暗黑半透明底色卡片
                RenderUtil.drawRect(-halfW, -halfH, halfW, halfH, new Color(20, 20, 20, 220).getRGB());

                // 2. 顶部高亮线条 (严格联动 ClickGUI 主题变色)
                RenderUtil.drawRect(-halfW, -halfH, halfW, -halfH + 2.0f, themeColor);

                // 3. 微弱外轮廓边框
                RenderUtil.drawRect(-halfW, -halfH, -halfW + 1.0f, halfH, new Color(255, 255, 255, 25).getRGB());
                RenderUtil.drawRect(halfW - 1.0f, -halfH, halfW, halfH, new Color(255, 255, 255, 25).getRGB());
                RenderUtil.drawRect(-halfW, halfH - 1.0f, halfW, halfH, new Color(255, 255, 255, 25).getRGB());

                // 4. 纯净白色文本居中渲染
                font.drawString(label, -halfW + padX, -halfH + padY + 1.0f, 0xFFFFFFFF);

                if (this.throughWalls.getValue()) {
                    GlStateManager.enableDepth();
                    GlStateManager.depthMask(true);
                }

                GlStateManager.disableBlend();
                GlStateManager.enableLighting();
                GlStateManager.popMatrix();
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

            // 过滤外星游乐园专属诱饵与无效怪
            if (entity instanceof EntityWolf && map == ZombiesMap.ALIEN_ARCADIUM && entity.getDistanceSq(-16.5, 72, -0.5) <= 36) {
                return false;
            }
            return true;
        }
        return false;
    }
}
