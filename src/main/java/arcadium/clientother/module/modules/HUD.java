package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.impl.Render2DEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.IntProperty;
import arcadium.clientvisual.render.Animation;
import arcadium.clientother.util.text.I18n;
import arcadium.clientother.zombies.data.IndicatorTarget;
import arcadium.clientother.zombies.data.IndicatorType;
import arcadium.clientother.zombies.data.ThreatLevel;
import arcadium.clientother.zombies.engine.ZombiesDetectionEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.network.play.server.S02PacketChat;

import java.awt.Color;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HUD extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    
    // Switch Properties
    public final BooleanProperty hudAnimations = new BooleanProperty("Animations", true);
    public final BooleanProperty showRage = new BooleanProperty("Rage Indicator", true);
    public final BooleanProperty goldShowText = new BooleanProperty("Gold Show Text", true, () -> false);
    
    // Rage Properties
    public final BooleanProperty rbShowSwap = new BooleanProperty("Rage Swap", true, () -> false);
    public final BooleanProperty rbShowSilentAim = new BooleanProperty("Rage SilentAim", true, () -> false);
    
    // ZombiesInfo Properties
    public final BooleanProperty ziShowRound = new BooleanProperty("Show Round", true, () -> false);
    public final BooleanProperty ziShowZombiesLeft = new BooleanProperty("Show Zombies Left", true, () -> false);
    public final BooleanProperty ziShowDifficulty = new BooleanProperty("Show Difficulty", true, () -> false);
    public final BooleanProperty ziShowArea = new BooleanProperty("Show Area", true, () -> false);
    
    // TargetHUD Properties
    public final BooleanProperty thShowName = new BooleanProperty("TargetHUD Name", true, () -> false);
    public final BooleanProperty thShowHPText = new BooleanProperty("TargetHUD HP Text", true, () -> false);
    public final BooleanProperty thShowHPBar = new BooleanProperty("TargetHUD HP Bar", true, () -> false);
    
    // Watermark Properties
    public final BooleanProperty wmShowLogo = new BooleanProperty("Watermark Logo", true, () -> false);
    public final BooleanProperty wmShowFPS = new BooleanProperty("Watermark FPS", true, () -> false);
    public final BooleanProperty wmShowVersion = new BooleanProperty("Watermark Version", true, () -> false);
    public final BooleanProperty wmShowUsername = new BooleanProperty("Watermark Username", true, () -> false);
    public final BooleanProperty wmShowRole = new BooleanProperty("Watermark Role", true, () -> false);
    
    // Power-Up Properties
    public final BooleanProperty puShowName = new BooleanProperty("Power-Up Name", true, () -> false);
    public final BooleanProperty puShowTime = new BooleanProperty("Power-Up Time", true, () -> false);

    public final BooleanProperty showGold = new BooleanProperty("Gold Indicator", true);
    public final BooleanProperty showZombiesInfo = new BooleanProperty("Zombies Info", true);
    public final BooleanProperty showSpawnTimes = new BooleanProperty("Spawn Times", true);
    public final BooleanProperty showAlienSpawnOrder = new BooleanProperty("Alien Spawn Order", true);
    public final BooleanProperty showSpeedrunTimer = new BooleanProperty("Speedrun Timer", true);
    public final BooleanProperty showDPS = new BooleanProperty("DPS Counter", true);
    public final BooleanProperty showTargetHUD = new BooleanProperty("TargetHUD", true);
    public final BooleanProperty showWatermark = new BooleanProperty("Watermark", true);
    public final BooleanProperty showPowerUp = new BooleanProperty("Power-Up Indicator", true);
    
    // Position Properties (Hidden from ClickGui)
    public final IntProperty rageX = new IntProperty("Rage X", -1, -4000, 4000, () -> false);
    public final IntProperty rageY = new IntProperty("Rage Y", -1, -4000, 4000, () -> false);
    public final IntProperty goldX = new IntProperty("Gold X", -1, -4000, 4000, () -> false); // -1 = center bottom
    public final IntProperty goldY = new IntProperty("Gold Y", -1, -4000, 4000, () -> false);
    public final IntProperty zombiesInfoX = new IntProperty("Zombies Info X", 6, -4000, 4000, () -> false);
    public final IntProperty zombiesInfoY = new IntProperty("Zombies Info Y", 65, -4000, 4000, () -> false);
    public final IntProperty spawnTimesX = new IntProperty("Spawn Times X", 6, -4000, 4000, () -> false);
    public final IntProperty spawnTimesY = new IntProperty("Spawn Times Y", 165, -4000, 4000, () -> false);
    public final IntProperty alienSpawnOrderX = new IntProperty("Alien Spawn Order X", 6, -4000, 4000, () -> false);
    public final IntProperty alienSpawnOrderY = new IntProperty("Alien Spawn Order Y", 235, -4000, 4000, () -> false);
    public final IntProperty speedrunTimerX = new IntProperty("Speedrun Timer X", -1, -4000, 4000, () -> false);
    public final IntProperty speedrunTimerY = new IntProperty("Speedrun Timer Y", -1, -4000, 4000, () -> false);
    public final IntProperty dpsX = new IntProperty("DPS X", -1, -4000, 4000, () -> false);
    public final IntProperty dpsY = new IntProperty("DPS Y", -1, -4000, 4000, () -> false);
    public final IntProperty targetHUDX = new IntProperty("TargetHUD X", -1, -4000, 4000, () -> false);
    public final IntProperty targetHUDY = new IntProperty("TargetHUD Y", -1, -4000, 4000, () -> false);
    public final IntProperty watermarkX = new IntProperty("Watermark X", 6, 0, 4000, () -> false);
    public final IntProperty watermarkY = new IntProperty("Watermark Y", 6, 0, 4000, () -> false);
    public final IntProperty powerUpX = new IntProperty("Power-Up X", -1, -4000, 4000, () -> false);
    public final IntProperty powerUpY = new IntProperty("Power-Up Y", -1, -4000, 4000, () -> false);
    
    private arcadium.clientvisual.font.UFontRenderer getFontRenderer() {
        if (Arcadium.fontManager != null) {
            return Arcadium.fontManager.getFont(18);
        }
        return null;
    }

    private int lastGold = 0;
    private long goldTimer = 0;
    private Animation textAnim = new Animation(1.0f, 1.0f, 0.2f);
    
    // TargetHUD states
    private net.minecraft.entity.EntityLivingBase target = null;
    private net.minecraft.entity.EntityLivingBase lastTarget = null;
    private net.minecraft.entity.EntityLivingBase lastRenderTarget = null;
    private arcadium.clientother.util.TimerUtil lastAttackTimer = new arcadium.clientother.util.TimerUtil();

    // Anim States
    public class HudAnimState {
        private long lastUpdateTime = System.currentTimeMillis();
        private float progress = 0.0f;
        private boolean targetVisible = false;
        private float speed = 0.003f; // 333ms total duration
        
        public void setVisible(boolean visible, boolean instant) {
            this.targetVisible = visible;
            if (instant) {
                this.progress = visible ? 1.0f : 0.0f;
            }
        }
        
        public void update() {
            long now = System.currentTimeMillis();
            long delta = now - lastUpdateTime;
            lastUpdateTime = now;
            
            float target = targetVisible ? 1.0f : 0.0f;
            if (progress < target) {
                progress = Math.min(progress + delta * speed, target);
            } else if (progress > target) {
                progress = Math.max(progress - delta * speed, target);
            }
        }
        
        public float getValue() {
            // Cubic ease out
            return 1.0f - (float)Math.pow(1.0f - progress, 3.0f);
        }
        
        public boolean isCompletelyHidden() {
            return !targetVisible && this.progress <= 0.01f;
        }
        
        public float getSubProgress(float start, float end) {
            float p = getValue();
            if (p <= start) return 0.0f;
            if (p >= end) return 1.0f;
            return (p - start) / (end - start);
        }
    }

    private HudAnimState rbAnim = new HudAnimState();
    private HudAnimState goldAnim = new HudAnimState();
    private HudAnimState targetAnim = new HudAnimState();
    private HudAnimState powerUpAnim = new HudAnimState();
    private HudAnimState spawnTimesAnim = new HudAnimState();
    private HudAnimState alienSpawnOrderAnim = new HudAnimState();
    private HudAnimState speedrunTimerAnim = new HudAnimState();
    private HudAnimState dpsAnim = new HudAnimState();
    private String currentPowerUpName = "";
    private String currentPowerUpTime = "";

    private void doScissorBox(float x, float y, float width, float height) {
        if (width <= 0 || height <= 0) return;
        ScaledResolution sr = new ScaledResolution(mc);
        int factor = sr.getScaleFactor();
        org.lwjgl.opengl.GL11.glScissor((int)(x * factor), (int)(mc.displayHeight - (y + height) * factor), (int)(width * factor), (int)(height * factor));
    }

    public HUD() {
        super("HUD", true, true);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!isEnabled()) return;
        
        if (event.getPacket() instanceof S02PacketChat) {
            S02PacketChat chatPacket = (S02PacketChat) event.getPacket();
            String unformatted = chatPacket.getChatComponent().getUnformattedText();
            
            if (unformatted.contains("Gold") || unformatted.contains("金钱") || unformatted.contains("金币") || unformatted.contains("gold")) {
                Matcher m = Pattern.compile("\\+(\\d+)").matcher(unformatted);
                int currentHitGold = 0;
                boolean matched = false;
                
                while (m.find()) {
                    int g = Integer.parseInt(m.group(1));
                    currentHitGold += g;
                    matched = true;
                    // 估算伤害同步记录至 DPS 计数器 (每次命中大约 10 金币，造成对应武器伤害)
                    arcadium.clientother.zombies.features.DPSCounter.getInstance().recordDamage(Math.max(10, g * 1.5));
                }
                
                if (matched) {
                    lastGold = currentHitGold;
                    goldTimer = System.currentTimeMillis();
                    textAnim.setValue(1.5f);
                    textAnim.setTarget(1.0f);
                    event.setCancelled(true);
                }
            }
        } else if (event.getType() == arcadium.clientmisc.event.types.EventType.SEND && event.getPacket() instanceof net.minecraft.network.play.client.C02PacketUseEntity) {
            net.minecraft.network.play.client.C02PacketUseEntity packet = (net.minecraft.network.play.client.C02PacketUseEntity) event.getPacket();
            if (packet.getAction() == net.minecraft.network.play.client.C02PacketUseEntity.Action.ATTACK) {
                net.minecraft.entity.Entity entity = packet.getEntityFromWorld(mc.theWorld);
                if (entity instanceof net.minecraft.entity.EntityLivingBase && !(entity instanceof net.minecraft.entity.item.EntityArmorStand)) {
                    if (!(entity instanceof net.minecraft.entity.player.EntityPlayer)) {
                        this.lastAttackTimer.reset();
                        this.lastTarget = (net.minecraft.entity.EntityLivingBase) entity;
                    }
                    arcadium.clientother.zombies.features.DPSCounter.getInstance().recordDamage(20.0);
                }
            }
        }
    }

    public static final int SAFETY_MARGIN = 4;
    private int lastScaledWidth = -1;
    private int lastScaledHeight = -1;

    public void clampAllToSafetyZone(ScaledResolution sr) {
        if (sr == null) return;
        int screenW = sr.getScaledWidth();
        int screenH = sr.getScaledHeight();
        if (screenW <= 0 || screenH <= 0) return;

        // Initialize defaults if -1 (Clean, distinct non-overlapping zones)
        if (watermarkX.getValue() == -1) watermarkX.setValue(6);
        if (watermarkY.getValue() == -1) watermarkY.setValue(6);
        if (zombiesInfoX.getValue() == -1) zombiesInfoX.setValue(6);
        if (zombiesInfoY.getValue() == -1) zombiesInfoY.setValue(65);
        if (spawnTimesX.getValue() == -1) spawnTimesX.setValue(6);
        if (spawnTimesY.getValue() == -1) spawnTimesY.setValue(165);
        if (alienSpawnOrderX.getValue() == -1) alienSpawnOrderX.setValue(6);
        if (alienSpawnOrderY.getValue() == -1) alienSpawnOrderY.setValue(235);
        if (speedrunTimerX.getValue() == -1) speedrunTimerX.setValue(6);
        if (speedrunTimerY.getValue() == -1) speedrunTimerY.setValue(275);

        if (powerUpX.getValue() == -1) powerUpX.setValue(screenW - getPowerUpWidth(true) - 6);
        if (powerUpY.getValue() == -1) powerUpY.setValue(36);

        if (targetHUDX.getValue() == -1) targetHUDX.setValue(screenW / 2 + 25);
        if (targetHUDY.getValue() == -1) targetHUDY.setValue(screenH / 2 + 25);
        if (goldX.getValue() == -1) goldX.setValue((screenW - getGoldWidth(true)) / 2);
        if (goldY.getValue() == -1) goldY.setValue(screenH - 70);
        if (dpsX.getValue() == -1) dpsX.setValue(screenW - getDPSWidth() - 6);
        if (dpsY.getValue() == -1) dpsY.setValue(screenH - 58);
        if (rageX.getValue() == -1) rageX.setValue(screenW - getRageWidth() - 6);
        if (rageY.getValue() == -1) rageY.setValue(screenH - 30);

        // Clamp each indicator to safety zone
        clampIndicator(watermarkX, watermarkY, getWatermarkWidth(), 20, screenW, screenH);
        clampIndicator(zombiesInfoX, zombiesInfoY, 250, getZombiesInfoHeight(true), screenW, screenH);
        clampIndicator(spawnTimesX, spawnTimesY, getSpawnTimesWidth(), getSpawnTimesHeight(true), screenW, screenH);
        clampIndicator(alienSpawnOrderX, alienSpawnOrderY, getAlienSpawnOrderWidth(), getAlienSpawnOrderHeight(), screenW, screenH);
        clampIndicator(speedrunTimerX, speedrunTimerY, getSpeedrunTimerWidth(), getSpeedrunTimerHeight(), screenW, screenH);
        clampIndicator(powerUpX, powerUpY, getPowerUpWidth(true), 24, screenW, screenH);
        clampIndicator(targetHUDX, targetHUDY, 140, getTargetHUDHeight(), screenW, screenH);
        clampIndicator(goldX, goldY, getGoldWidth(true), 24, screenW, screenH);
        clampIndicator(dpsX, dpsY, getDPSWidth(), getDPSHeight(), screenW, screenH);
        clampIndicator(rageX, rageY, getRageWidth(), 24, screenW, screenH);
    }

    public void resetDefaultPositions(ScaledResolution sr) {
        if (sr == null) return;
        int screenW = sr.getScaledWidth();
        int screenH = sr.getScaledHeight();

        watermarkX.setValue(6);
        watermarkY.setValue(6);
        zombiesInfoX.setValue(6);
        zombiesInfoY.setValue(65);
        spawnTimesX.setValue(6);
        spawnTimesY.setValue(165);
        alienSpawnOrderX.setValue(6);
        alienSpawnOrderY.setValue(235);
        speedrunTimerX.setValue(6);
        speedrunTimerY.setValue(275);

        powerUpX.setValue(screenW - getPowerUpWidth(true) - 6);
        powerUpY.setValue(36);

        targetHUDX.setValue(screenW / 2 + 25);
        targetHUDY.setValue(screenH / 2 + 25);
        goldX.setValue((screenW - getGoldWidth(true)) / 2);
        goldY.setValue(screenH - 70);
        dpsX.setValue(screenW - getDPSWidth() - 6);
        dpsY.setValue(screenH - 58);
        rageX.setValue(screenW - getRageWidth() - 6);
        rageY.setValue(screenH - 30);

        clampAllToSafetyZone(sr);
    }

    private void clampIndicator(IntProperty xProp, IntProperty yProp, int width, int height, int screenW, int screenH) {
        int minX = SAFETY_MARGIN;
        int maxX = Math.max(minX, screenW - width - SAFETY_MARGIN);
        int minY = SAFETY_MARGIN;
        int maxY = Math.max(minY, screenH - height - SAFETY_MARGIN);

        if (xProp.getValue() < minX) xProp.setValue(minX);
        else if (xProp.getValue() > maxX) xProp.setValue(maxX);

        if (yProp.getValue() < minY) yProp.setValue(minY);
        else if (yProp.getValue() > maxY) yProp.setValue(maxY);
    }

    public void handleResolutionChange(int oldW, int oldH, int newW, int newH, ScaledResolution sr) {
        if (oldW > 0 && oldH > 0 && (oldW != newW || oldH != newH)) {
            adaptIndicator(rageX, rageY, getRageWidth(), 24, oldW, oldH, newW, newH);
            adaptIndicator(goldX, goldY, getGoldWidth(true), 24, oldW, oldH, newW, newH);
            adaptIndicator(dpsX, dpsY, getDPSWidth(), getDPSHeight(), oldW, oldH, newW, newH);
            adaptIndicator(zombiesInfoX, zombiesInfoY, 250, getZombiesInfoHeight(true), oldW, oldH, newW, newH);
            adaptIndicator(spawnTimesX, spawnTimesY, getSpawnTimesWidth(), getSpawnTimesHeight(true), oldW, oldH, newW, newH);
            adaptIndicator(alienSpawnOrderX, alienSpawnOrderY, getAlienSpawnOrderWidth(), getAlienSpawnOrderHeight(), oldW, oldH, newW, newH);
            adaptIndicator(speedrunTimerX, speedrunTimerY, getSpeedrunTimerWidth(), getSpeedrunTimerHeight(), oldW, oldH, newW, newH);
            adaptIndicator(targetHUDX, targetHUDY, 140, getTargetHUDHeight(), oldW, oldH, newW, newH);
            adaptIndicator(watermarkX, watermarkY, getWatermarkWidth(), 20, oldW, oldH, newW, newH);
            adaptIndicator(powerUpX, powerUpY, getPowerUpWidth(true), 24, oldW, oldH, newW, newH);
        }
        clampAllToSafetyZone(sr);
    }

    private void adaptIndicator(IntProperty xProp, IntProperty yProp, int width, int height, int oldW, int oldH, int newW, int newH) {
        int curX = xProp.getValue();
        int curY = yProp.getValue();

        int rightDist = oldW - (curX + width);
        int bottomDist = oldH - (curY + height);

        int newX, newY;
        if (rightDist >= 0 && rightDist < 60) {
            newX = newW - width - rightDist;
        } else if (curX > oldW * 0.4f && curX < oldW * 0.6f) {
            float centerRatio = (float)(curX + width / 2.0f) / oldW;
            newX = Math.round(newW * centerRatio - width / 2.0f);
        } else {
            float ratioX = (float) curX / Math.max(1, oldW - width);
            newX = Math.round(ratioX * Math.max(1, newW - width));
        }

        if (bottomDist >= 0 && bottomDist < 60) {
            newY = newH - height - bottomDist;
        } else if (curY > oldH * 0.4f && curY < oldH * 0.6f) {
            float centerRatioY = (float)(curY + height / 2.0f) / oldH;
            newY = Math.round(newH * centerRatioY - height / 2.0f);
        } else {
            float ratioY = (float) curY / Math.max(1, oldH - height);
            newY = Math.round(ratioY * Math.max(1, newH - height));
        }

        xProp.setValue(newX);
        yProp.setValue(newY);
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (!isEnabled() || mc.gameSettings.showDebugInfo || mc.currentScreen instanceof arcadium.clientvisual.ui.GuiEditHUD) return;

        ScaledResolution sr = new ScaledResolution(mc);
        int currentW = sr.getScaledWidth();
        int currentH = sr.getScaledHeight();
        if (this.lastScaledWidth != currentW || this.lastScaledHeight != currentH) {
            handleResolutionChange(this.lastScaledWidth, this.lastScaledHeight, currentW, currentH, sr);
            this.lastScaledWidth = currentW;
            this.lastScaledHeight = currentH;
        }
        
        boolean isDebug = arcadium.clientvisual.ui.ClickGui.debugHudMode;
        
        if (showRage.getValue()) {
            drawRageIndicator(isDebug);
        } else {
            rbAnim.setVisible(false, true);
        }
        
        if (showGold.getValue()) {
            drawGoldIndicator(isDebug);
        } else {
            goldAnim.setVisible(false, true);
        }
        
        if (showZombiesInfo.getValue()) {
            drawZombiesInfoIndicator(isDebug);
        }
        
        if (showTargetHUD.getValue()) {
            drawTargetHUD(isDebug);
        } else {
            targetAnim.setVisible(false, true);
        }
        
        if (showWatermark.getValue()) {
            drawWatermark(isDebug);
        }
        
        if (showPowerUp.getValue()) {
            drawPowerUpIndicator(isDebug);
        } else {
            powerUpAnim.setVisible(false, true);
        }

        if (showSpawnTimes.getValue()) {
            drawSpawnTimesIndicator(isDebug);
        } else {
            spawnTimesAnim.setVisible(false, true);
        }

        if (showAlienSpawnOrder.getValue()) {
            drawAlienSpawnOrderIndicator(isDebug);
        } else {
            alienSpawnOrderAnim.setVisible(false, true);
        }

        if (showSpeedrunTimer.getValue()) {
            drawSpeedrunTimerIndicator(isDebug);
        } else {
            speedrunTimerAnim.setVisible(false, true);
        }

        if (showDPS.getValue()) {
            drawDPSIndicator(isDebug);
        } else {
            dpsAnim.setVisible(false, true);
        }

        drawLuaIndicators(isDebug);
        drawLuaCustomElements(isDebug);
    }

    private void drawLuaIndicators(boolean isDebug) {
        java.util.List<arcadium.clientlua.api.HudAPI.HudIndicator> indicators = arcadium.clientlua.api.HudAPI.getIndicators();
        if (indicators == null || indicators.isEmpty()) return;

        ScaledResolution sr = new ScaledResolution(mc);
        int startY = 40;
        int rightMargin = 8;
        arcadium.clientvisual.font.UFontRenderer font = getFontRenderer();
        ClientTheme theme = ClientTheme.getInstance();
        for (arcadium.clientlua.api.HudAPI.HudIndicator ind : indicators) {
            if (ind.getScript() != null && !ind.getScript().isEnabled()) continue;
            String text = ind.getText();
            if (text == null || text.trim().isEmpty()) continue;

            int textW = (font != null) ? (int) font.getStringWidth(text) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(text) : 60);
            int boxW = textW + 16;
            int boxH = 22;
            int boxX = sr.getScaledWidth() - boxW - rightMargin;
            int boxY = startY;

            int accentColor = ind.getColor() != -1 ? ind.getColor() : (theme != null ? theme.getColor(System.currentTimeMillis(), 0) : 0xFF55FF55);

            net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxW, boxY + boxH, new Color(20, 20, 20, 230).getRGB());
            net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + 2, boxY + boxH, accentColor);

            int textColor = ind.getColor() != -1 ? ind.getColor() : -1;
            if (font != null) {
                font.drawString(text, boxX + 8, boxY + 6, textColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawString(text, boxX + 8, boxY + 6, textColor, false);
            }
            startY += boxH + 4;
        }
    }

    private void drawLuaCustomElements(boolean isDebug) {
        java.util.List<arcadium.clientlua.api.HudAPI.CustomHudElement> elements = arcadium.clientlua.api.HudAPI.getCustomElements();
        if (elements == null || elements.isEmpty()) return;
        for (arcadium.clientlua.api.HudAPI.CustomHudElement elem : elements) {
            if (elem.getScript() != null && !elem.getScript().isEnabled()) continue;
            elem.render(isDebug);
        }
    }
    
    // --- TargetHUD Render Logic ---
    private net.minecraft.entity.EntityLivingBase resolveTarget() {
        Rage rage = (Rage) Arcadium.moduleManager.getModule(Rage.class);
        if (rage != null && rage.isEnabled() && arcadium.clientother.util.TeamUtil.isEntityLoaded(rage.getTarget()) && !(rage.getTarget() instanceof net.minecraft.entity.player.EntityPlayer)) {
            return rage.getTarget();
        } else if (!this.lastAttackTimer.hasTimeElapsed(2500L) && arcadium.clientother.util.TeamUtil.isEntityLoaded(this.lastTarget) && !(this.lastTarget instanceof net.minecraft.entity.player.EntityPlayer)) {
            return this.lastTarget;
        } else if (mc.pointedEntity instanceof net.minecraft.entity.EntityLivingBase && !(mc.pointedEntity instanceof net.minecraft.entity.player.EntityPlayer) && mc.pointedEntity.isEntityAlive()) {
            return (net.minecraft.entity.EntityLivingBase) mc.pointedEntity;
        }
        return null;
    }

    public int getTargetHUDHeight() {
        return 45;
    }

    public void drawTargetHUD(boolean isEditMode) {
        net.minecraft.entity.EntityLivingBase currentTarget = resolveTarget();
        if (isEditMode) {
            this.target = mc.thePlayer;
            targetAnim.setVisible(true, true);
        } else {
            if (currentTarget != null) {
                this.target = currentTarget;
                this.lastRenderTarget = currentTarget;
            }
            targetAnim.setVisible(currentTarget != null, !hudAnimations.getValue());
        }
        
        targetAnim.update();
        
        if (targetAnim.isCompletelyHidden()) return;
        
        net.minecraft.entity.EntityLivingBase targetToRender = isEditMode ? this.target : this.lastRenderTarget;
        if (targetToRender == null) return;
        
        float x = targetHUDX.getValue();
        float y = targetHUDY.getValue();
        float width = 140;
        float height = 45;
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isRight = x > (sr.getScaledWidth() / 2f);
        
        float lineAlpha = targetAnim.getSubProgress(0.0f, 0.4f);
        float bgProgress = targetAnim.getSubProgress(0.3f, 1.0f);
        float textAlpha = targetAnim.getSubProgress(0.5f, 1.0f);
        
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;
        int lineRgba = new Color(r, g, b, (int)(255 * lineAlpha)).getRGB();
        int textRgba = new Color(255, 255, 255, (int)(255 * textAlpha)).getRGB();
        int hpThemeRgba = new Color(r, g, b, (int)(255 * textAlpha)).getRGB();
        
        float health = isEditMode ? 16.0f : targetToRender.getHealth();
        float maxHealth = isEditMode ? 20.0f : targetToRender.getMaxHealth();
        float healthRatio = Math.min(Math.max(health / maxHealth, 0.0f), 1.0f);
        
        ClientTheme theme = ClientTheme.getInstance();

        if (isRight) {
            int currentBgWidth = (int)((width - 2) * bgProgress);
            int bgStartX = (int)(x + width - 2) - currentBgWidth;
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect((int)(x + width - 2), (int)y, (int)(x + width), (int)(y + height), lineRgba);
                net.minecraft.client.gui.Gui.drawRect(bgStartX, (int)y, (int)(x + width - 2), (int)(y + height), new Color(20, 20, 20, 240).getRGB());
                
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(bgStartX, y, currentBgWidth, height);
                
                if (thShowName.getValue()) {
                    String cleanName = arcadium.clientother.util.text.TextSanitizer.clean(isEditMode ? "TargetEnemy" : targetToRender.getName());
                    getFontRenderer().drawString(cleanName, (int)x + 10, (int)y + 7, textRgba);
                }
                
                if (thShowHPBar.getValue()) {
                    net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 22, (int)(x + width - 10), (int)(y + 30), new Color(40, 40, 40, (int)(200 * textAlpha)).getRGB());
                    net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 22, (int)(x + 10 + (width - 20) * healthRatio), (int)(y + 30), hpThemeRgba);
                }
                
                if (thShowHPText.getValue()) {
                    String hpText = arcadium.clientother.util.text.TextSanitizer.clean(String.format("%.1f HP", health));
                    getFontRenderer().drawString(hpText, (int)x + width - 10 - getFontRenderer().getStringWidth(hpText), (int)y + 7, hpThemeRgba);
                }
                
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        } else {
            int currentBgWidth = (int)((width - 2) * bgProgress);
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + 2), (int)(y + height), lineRgba);
                net.minecraft.client.gui.Gui.drawRect((int)x + 2, (int)y, (int)(x + 2 + currentBgWidth), (int)(y + height), new Color(20, 20, 20, 240).getRGB());
                
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(x + 2, y, currentBgWidth, height);
                
                if (thShowName.getValue()) {
                    String cleanName = arcadium.clientother.util.text.TextSanitizer.clean(isEditMode ? "TargetEnemy" : targetToRender.getName());
                    getFontRenderer().drawString(cleanName, (int)x + 10, (int)y + 7, textRgba);
                }
                
                if (thShowHPBar.getValue()) {
                    net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 22, (int)(x + width - 10), (int)(y + 30), new Color(40, 40, 40, (int)(200 * textAlpha)).getRGB());
                    net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 22, (int)(x + 10 + (width - 20) * healthRatio), (int)(y + 30), hpThemeRgba);
                }
                
                if (thShowHPText.getValue()) {
                    String hpText = arcadium.clientother.util.text.TextSanitizer.clean(String.format("%.1f HP", health));
                    getFontRenderer().drawString(hpText, (int)x + width - 10 - getFontRenderer().getStringWidth(hpText), (int)y + 7, hpThemeRgba);
                }
                
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        }
    }
    
    // --- Other Indicators ---

    private String getWatermarkText() {
        String base = Arcadium.name;
        if (wmShowFPS.getValue()) base += " | FPS: " + Minecraft.getDebugFPS();
        if (wmShowVersion.getValue()) base += " | v" + Arcadium.version;
        if (arcadium.clientmisc.backend.WebClient.isLoggedIn) {
            String role = arcadium.clientmisc.backend.WebClient.currentRole != null && !arcadium.clientmisc.backend.WebClient.currentRole.isEmpty() ? arcadium.clientmisc.backend.WebClient.currentRole : "User";
            if (wmShowUsername.getValue()) base += " | " + arcadium.clientmisc.backend.WebClient.currentUsername + " | UID: " + arcadium.clientmisc.backend.WebClient.currentUid;
            if (wmShowRole.getValue()) base += " | " + I18n.get(role);
        }
        return base;
    }

    private void drawHorizontalGradient(int left, int top, int right, int bottom, long time, long offsetStart, long offsetEnd) {
        int startColor = ClientTheme.getInstance().getColor(time, offsetStart);
        int endColor = ClientTheme.getInstance().getColor(time, offsetEnd);
        float f = (float)(startColor >> 24 & 255) / 255.0F;
        float f1 = (float)(startColor >> 16 & 255) / 255.0F;
        float f2 = (float)(startColor >> 8 & 255) / 255.0F;
        float f3 = (float)(startColor & 255) / 255.0F;
        float f4 = (float)(endColor >> 24 & 255) / 255.0F;
        float f5 = (float)(endColor >> 16 & 255) / 255.0F;
        float f6 = (float)(endColor >> 8 & 255) / 255.0F;
        float f7 = (float)(endColor & 255) / 255.0F;
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.shadeModel(7425);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
        worldrenderer.pos((double)right, (double)top, 0.0D).color(f5, f6, f7, f4).endVertex();
        worldrenderer.pos((double)left, (double)top, 0.0D).color(f1, f2, f3, f).endVertex();
        worldrenderer.pos((double)left, (double)bottom, 0.0D).color(f1, f2, f3, f).endVertex();
        worldrenderer.pos((double)right, (double)bottom, 0.0D).color(f5, f6, f7, f4).endVertex();
        tessellator.draw();
        GlStateManager.shadeModel(7424);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
    }

    private void drawGradientString(String text, float x, float y, long time, long offsetStep) {
        float curX = x;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            int col = ClientTheme.getInstance().getColor(time, i * offsetStep);
            getFontRenderer().drawString(ch, (int) curX, (int) y, col);
            curX += getFontRenderer().getStringWidth(ch);
        }
    }

    public void drawWatermark(boolean isEditMode) {
        String brand = Arcadium.name;
        StringBuilder details = new StringBuilder();
        if (wmShowFPS.getValue()) details.append(" | FPS: ").append(Minecraft.getDebugFPS());
        if (wmShowVersion.getValue()) details.append(" | v").append(Arcadium.version);
        if (arcadium.clientmisc.backend.WebClient.isLoggedIn) {
            String role = arcadium.clientmisc.backend.WebClient.currentRole != null && !arcadium.clientmisc.backend.WebClient.currentRole.isEmpty() ? arcadium.clientmisc.backend.WebClient.currentRole : "User";
            if (wmShowUsername.getValue()) details.append(" | ").append(arcadium.clientmisc.backend.WebClient.currentUsername).append(" | UID: ").append(arcadium.clientmisc.backend.WebClient.currentUid);
            if (wmShowRole.getValue()) details.append(" | ").append(I18n.get(role));
        }
        String detailsStr = arcadium.clientother.util.text.TextSanitizer.clean(details.toString());
        
        int x = watermarkX.getValue();
        int y = watermarkY.getValue();
        int width = getWatermarkWidth();
        int height = 20;

        ClientTheme theme = ClientTheme.getInstance();
        long time = System.currentTimeMillis();

        // ClickGui style background
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(20, 20, 20, 200).getRGB());
        // Top edge highlight with smooth horizontal gradient!
        drawHorizontalGradient(x, y, x + width, y + 2, time, 0L, 300L);
        
        int textX = x + 7;
        int fontH = getFontRenderer() != null ? 9 : 8;
        int textY = y + (height - fontH) / 2;

        if (wmShowLogo.getValue()) {
            if (Arcadium.fontManager != null && Arcadium.fontManager.getIconFont(18) != null) {
                int logoCol = theme.getColor(time, 0);
                Arcadium.fontManager.getIconFont(18).drawString("\uf17b", textX, textY - 1, logoCol);
                textX += Arcadium.fontManager.getIconFont(18).getStringWidth("\uf17b") + 5;
            }
        }
        
        // Brand name with theme gradient / color
        drawGradientString(brand, textX, textY, time, 25L);
        textX += getFontRenderer().getStringWidth(brand);
        
        // Details with crisp white color
        getFontRenderer().drawString(detailsStr, textX, textY, -1);
    }

    public void drawRageIndicator(boolean isEditMode) {
        Module rb = Arcadium.moduleManager.getModule(Rage.class);
        boolean rbOn = rb != null && rb.isEnabled();
        
        rbAnim.setVisible(rbOn || isEditMode, isEditMode || !hudAnimations.getValue());
        rbAnim.update();
        
        if (rbAnim.isCompletelyHidden()) return;
        
        String rbText = I18n.get("Rage");
        if (rb instanceof Rage) {
            Rage rage = (Rage) rb;
            if (rbShowSwap.getValue() && rage.swap.getValue()) rbText += " | " + I18n.get("Swap");
            if (rbShowSilentAim.getValue() && rage.silentAim.getValue()) rbText += " | " + I18n.get("SilentAim");
        }
        rbText = arcadium.clientother.util.text.TextSanitizer.clean(rbText);
        
        int x = rageX.getValue();
        int y = rageY.getValue();
        int width = getRageWidth();
        int height = 24;
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isRight = x > (sr.getScaledWidth() / 2f);
        
        float lineAlpha = rbAnim.getSubProgress(0.0f, 0.4f);
        float bgProgress = rbAnim.getSubProgress(0.3f, 1.0f);
        float textAlpha = rbAnim.getSubProgress(0.5f, 1.0f);
        
        ClientTheme theme = ClientTheme.getInstance();
        
        int themeColor = theme.getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;
        int lineRgba = new Color(r, g, b, (int)(255 * lineAlpha)).getRGB();
        int textRgba = new Color(255, 255, 255, (int)(255 * textAlpha)).getRGB();
        
        int fontH = getFontRenderer() != null ? 9 : 8;
        int textY = y + (height - fontH) / 2;
        
        if (isRight) {
            int currentBgWidth = (int)((width - 2) * bgProgress);
            int bgStartX = x + width - 2 - currentBgWidth;
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(x + width - 2, y, x + width, y + height, lineRgba);
                net.minecraft.client.gui.Gui.drawRect(bgStartX, y, x + width - 2, y + height, new Color(20, 20, 20, 240).getRGB());
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(bgStartX, y, currentBgWidth, height);
                getFontRenderer().drawString(rbText, x + width - 10 - getFontRenderer().getStringWidth(rbText), textY, rbOn ? textRgba : new Color(170, 170, 170, (int)(255 * textAlpha)).getRGB());
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        } else {
            int currentBgWidth = (int)((width - 2) * bgProgress);
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(x, y, x + 2, y + height, lineRgba);
                net.minecraft.client.gui.Gui.drawRect(x + 2, y, x + 2 + currentBgWidth, y + height, new Color(20, 20, 20, 240).getRGB());
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(x + 2, y, currentBgWidth, height);
                getFontRenderer().drawString(rbText, x + 10, textY, rbOn ? textRgba : new Color(170, 170, 170, (int)(255 * textAlpha)).getRGB());
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        }
    }
    
    public void drawGoldIndicator(boolean isEditMode) {
        long elapsed = System.currentTimeMillis() - goldTimer;
        boolean shouldShow = (elapsed <= 2000 && lastGold > 0) || isEditMode;
        
        goldAnim.setVisible(shouldShow, isEditMode || !hudAnimations.getValue());
        goldAnim.update();
        
        if (goldAnim.isCompletelyHidden()) return;
        
        ScaledResolution sr = new ScaledResolution(mc);
        int width = getGoldWidth(isEditMode);
        int height = 24;
        
        if (goldX.getValue() == -1) goldX.setValue(sr.getScaledWidth() / 2 - width / 2);
        if (goldY.getValue() == -1) goldY.setValue(sr.getScaledHeight() / 2 + 30);
        
        int gx = goldX.getValue();
        int gy = goldY.getValue();
        boolean isRight = gx > (sr.getScaledWidth() / 2f);
        
        float lineAlpha = goldAnim.getSubProgress(0.0f, 0.4f);
        float bgProgress = goldAnim.getSubProgress(0.3f, 1.0f);
        float textAlpha = goldAnim.getSubProgress(0.5f, 1.0f);
        
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;
        int lineRgba = new Color(r, g, b, (int)(255 * lineAlpha)).getRGB();
        int textRgba = new Color(255, 215, 0, (int)(255 * textAlpha)).getRGB();
        
        String text = arcadium.clientother.util.text.TextSanitizer.clean("+" + (isEditMode ? 10 : lastGold) + (goldShowText.getValue() ? " " + I18n.get("Gold") : ""));
        int fontH = getFontRenderer() != null ? 9 : 8;
        int textY = gy + (height - fontH) / 2;
        
        if (isRight) {
            int currentBgWidth = (int)((width - 2) * bgProgress);
            int bgStartX = gx + width - 2 - currentBgWidth;
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(gx + width - 2, gy, gx + width, gy + height, lineRgba);
                net.minecraft.client.gui.Gui.drawRect(bgStartX, gy, gx + width - 2, gy + height, new Color(20, 20, 20, 240).getRGB());
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(bgStartX, gy, currentBgWidth, height);
                getFontRenderer().drawString(text, gx + width - 10 - getFontRenderer().getStringWidth(text), textY, textRgba);
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        } else {
            int currentBgWidth = (int)((width - 2) * bgProgress);
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(gx, gy, gx + 2, gy + height, lineRgba);
                net.minecraft.client.gui.Gui.drawRect(gx + 2, gy, gx + 2 + currentBgWidth, gy + height, new Color(20, 20, 20, 240).getRGB());
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(gx + 2, gy, currentBgWidth, height);
                getFontRenderer().drawString(text, gx + 10, textY, textRgba);
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        }
    }
    
    public int getZombiesInfoHeight(boolean isEditMode) {
        int h = 5;
        if (ziShowRound.getValue() || ziShowDifficulty.getValue()) h += 15;
        if (ziShowZombiesLeft.getValue() || ziShowArea.getValue()) h += 15;
        
        if (h > 5) h += 10;
        else h = 5;
        
        if (isEditMode) {
            h += 4 * 35;
        } else {
            arcadium.clientother.util.ZombiesInfoHelper.GameInfo info = arcadium.clientother.util.ZombiesInfoHelper.parse();
            if (info != null && info.players != null) {
                h += info.players.size() * 35;
            }
        }
        return h + 5;
    }

    public void drawZombiesInfoIndicator(boolean isEditMode) {
        arcadium.clientother.util.ZombiesInfoHelper.GameInfo info = null;
        if (!isEditMode) {
            info = arcadium.clientother.util.ZombiesInfoHelper.parse();
            if (info == null) return;
        } else {
            info = new arcadium.clientother.util.ZombiesInfoHelper.GameInfo();
            info.round = "Round 15";
            info.zombiesLeft = "1";
            info.difficulty = "Normal";
            info.area = "Park Entrance";
            
            arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo p1 = new arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p1.name = mc.thePlayer != null ? mc.thePlayer.getName() : "Player1";
            p1.goldText = "2,450";
            p1.kills = 52;
            info.players.add(p1);
            
            arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo p2 = new arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p2.name = "Teammate_A";
            p2.goldText = "1,800";
            p2.kills = 38;
            info.players.add(p2);

            arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo p3 = new arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p3.name = "Teammate_B";
            p3.goldText = "950";
            p3.kills = 19;
            info.players.add(p3);

            arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo p4 = new arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p4.name = "Teammate_C";
            p4.goldText = "DEAD";
            p4.kills = 8;
            info.players.add(p4);
        }
        
        int x = zombiesInfoX.getValue();
        int y = zombiesInfoY.getValue();
        
        int width = 250;
        int height = 45 + info.players.size() * 35 + 5;
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isRight = x > (sr.getScaledWidth() / 2f);
        
        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme.getColor(System.currentTimeMillis(), 0);

        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(20, 20, 20, 200).getRGB());
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect(x + width - 2, y, x + width, y + height, themeColor);
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 2, y + height, themeColor);
        }
        
        int row1Y = 10;
        int row2Y = 25;
        if (!ziShowRound.getValue() && !ziShowDifficulty.getValue()) {
            row2Y = 10;
        }
        
        String roundLabel = info.round;
        if (roundLabel.startsWith("Round ")) {
            roundLabel = I18n.get("Round") + " " + roundLabel.replace("Round ", "");
        }
        roundLabel = arcadium.clientother.util.text.TextSanitizer.clean(roundLabel);
        boolean isLastMobRemaining = "1".equals(info.zombiesLeft.trim());
        String saveTag = isLastMobRemaining ? (I18n.isChinese() ? " (留怪)" : " (SAVE)") : "";
        String zombiesLeftLabel = arcadium.clientother.util.text.TextSanitizer.clean(I18n.get("Zombies Left: ") + info.zombiesLeft + saveTag);
        int zombiesLeftColor = isLastMobRemaining ? new Color(255, 170, 0, 255).getRGB() : -1;
        String diffLabel = arcadium.clientother.util.text.TextSanitizer.clean(I18n.get("Diff: ") + I18n.get(info.difficulty));
        String areaLabel = arcadium.clientother.util.text.TextSanitizer.clean(I18n.get("Area: ") + I18n.get(info.area));

        if (isRight) {
            if (ziShowRound.getValue()) {
                getFontRenderer().drawString(roundLabel, x + width - 10 - getFontRenderer().getStringWidth(roundLabel), y + row1Y, -1);
            }
            if (ziShowZombiesLeft.getValue()) {
                getFontRenderer().drawString(zombiesLeftLabel, x + width - 10 - getFontRenderer().getStringWidth(zombiesLeftLabel), y + row2Y, zombiesLeftColor);
            }
            
            if (ziShowDifficulty.getValue()) {
                getFontRenderer().drawString(diffLabel, x + 10, y + row1Y, -1);
            }
            if (ziShowArea.getValue()) {
                getFontRenderer().drawString(areaLabel, x + 10, y + row2Y, -1);
            }
        } else {
            if (ziShowRound.getValue()) {
                getFontRenderer().drawString(roundLabel, x + 10, y + row1Y, -1);
            }
            if (ziShowZombiesLeft.getValue()) {
                getFontRenderer().drawString(zombiesLeftLabel, x + 10, y + row2Y, zombiesLeftColor);
            }
            
            if (ziShowDifficulty.getValue()) {
                getFontRenderer().drawString(diffLabel, x + 120, y + row1Y, -1);
            }
            if (ziShowArea.getValue()) {
                getFontRenderer().drawString(areaLabel, x + 120, y + row2Y, -1);
            }
        }
        
        int currentY = y + 5;
        if (ziShowRound.getValue() || ziShowDifficulty.getValue()) currentY += 15;
        if (ziShowZombiesLeft.getValue() || ziShowArea.getValue()) currentY += 15;
        if (currentY > y + 5) currentY += 10;

        for (arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo p : info.players) {
            boolean dead = p.goldText.equalsIgnoreCase("DEAD") || p.goldText.equalsIgnoreCase("QUIT") || p.goldText.contains("阵亡") || p.goldText.contains("死亡") || p.goldText.contains("离开");
            boolean isMe = p.name.equalsIgnoreCase(mc.thePlayer != null ? mc.thePlayer.getName() : "");
            
            int nameColor = dead ? new Color(255, 80, 80).getRGB() : (isMe ? new Color(80, 255, 80).getRGB() : -1);
            int goldColor = dead ? new Color(255, 80, 80).getRGB() : new Color(255, 215, 0).getRGB();
            int killsColor = new Color(170, 170, 170).getRGB();
            
            String displayGold = dead ? (p.goldText.equalsIgnoreCase("QUIT") ? I18n.get("QUIT") : I18n.get("DEAD")) : p.goldText;
            displayGold = arcadium.clientother.util.text.TextSanitizer.clean(displayGold);
            
            arcadium.clientother.zombies.api.HypixelZombiesApiHelper.ZombiesPlayerStats zStats =
                    arcadium.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().getCachedStats(p.name);
            if (zStats == null) {
                arcadium.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().fetchPlayerZombiesStatsAsync(p.name, null);
            }
            String badge = (zStats != null && zStats.wins > 0) ? " [" + zStats.wins + "W]" : "";
            String pName = arcadium.clientother.util.text.TextSanitizer.clean(p.name + badge);

            if (isRight) {
                getFontRenderer().drawString(pName, x + width - 10 - getFontRenderer().getStringWidth(pName), currentY, nameColor);
                getFontRenderer().drawString(displayGold, x + width - 10 - getFontRenderer().getStringWidth(displayGold), currentY + 15, goldColor);
                String kStr = arcadium.clientother.util.text.TextSanitizer.clean(p.kills + " " + I18n.get("Kills"));
                getFontRenderer().drawString(kStr, x + width - 70 - getFontRenderer().getStringWidth(kStr), currentY + 15, killsColor);
            } else {
                getFontRenderer().drawString(pName, x + 10, currentY, nameColor);
                getFontRenderer().drawString(displayGold, x + 10, currentY + 15, goldColor);
                String kStr = arcadium.clientother.util.text.TextSanitizer.clean(p.kills + " " + I18n.get("Kills"));
                getFontRenderer().drawString(kStr, x + 70, currentY + 15, killsColor);
            }
            
            net.minecraft.entity.player.EntityPlayer playerEntity = null;
            if (isMe) {
                playerEntity = mc.thePlayer;
            } else if (mc.theWorld != null) {
                playerEntity = mc.theWorld.getPlayerEntityByName(p.name);
            }
            int armorX = isRight ? x + 10 : x + 130;
            if (playerEntity != null) {
                for (int i = 3; i >= 0; i--) {
                    net.minecraft.item.ItemStack stack = playerEntity.getCurrentArmor(i);
                    if (stack != null) {
                        GlStateManager.pushMatrix();
                        GlStateManager.translate(armorX, currentY - 5, 0);
                        GlStateManager.scale(0.8f, 0.8f, 1.0f);
                        net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
                        mc.getRenderItem().renderItemIntoGUI(stack, 0, 0);
                        net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
                        GlStateManager.popMatrix();
                    }
                    armorX += 16;
                }
            } else if (isEditMode) {
                net.minecraft.item.Item[] dummyArmor = {
                    net.minecraft.init.Items.diamond_boots,
                    net.minecraft.init.Items.diamond_leggings,
                    net.minecraft.init.Items.diamond_chestplate,
                    net.minecraft.init.Items.diamond_helmet
                };
                for (int i = 3; i >= 0; i--) {
                    net.minecraft.item.ItemStack stack = new net.minecraft.item.ItemStack(dummyArmor[i]);
                    GlStateManager.pushMatrix();
                    GlStateManager.translate(armorX, currentY - 5, 0);
                    GlStateManager.scale(0.8f, 0.8f, 1.0f);
                    net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
                    mc.getRenderItem().renderItemIntoGUI(stack, 0, 0);
                    net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
                    GlStateManager.popMatrix();
                    armorX += 16;
                }
            }
            
            currentY += 35;
        }
    }

    public int getWatermarkWidth() {
        int logoSize = wmShowLogo.getValue() ? 18 : 0;
        return getFontRenderer() != null ? getFontRenderer().getStringWidth(getWatermarkText()) + 12 + logoSize : 150;
    }

    public int getRageWidth() {
        Module rb = Arcadium.moduleManager.getModule(Rage.class);
        boolean rbOn = rb != null && rb.isEnabled();
        String rbText = I18n.get("Rage");
        if (rb instanceof Rage) {
            Rage rage = (Rage) rb;
            if (rbShowSwap.getValue() && rage.swap.getValue()) rbText += " | " + I18n.get("Swap");
            if (rbShowSilentAim.getValue() && rage.silentAim.getValue()) rbText += " | " + I18n.get("SilentAim");
        }
        return getFontRenderer() != null ? getFontRenderer().getStringWidth(rbText) + 20 : 90;
    }

    public int getGoldWidth(boolean isEditMode) {
        String text = "+" + (isEditMode ? 10 : lastGold) + (goldShowText.getValue() ? " " + I18n.get("Gold") : "");
        return getFontRenderer() != null ? getFontRenderer().getStringWidth(text) + 20 : 100;
    }

    public int getPowerUpWidth(boolean isEditMode) {
        if (isEditMode) {
            String text = I18n.get("Instant Kill") + " 0:10";
            int txtW = getFontRenderer() != null ? getFontRenderer().getStringWidth(text) : mc.fontRendererObj.getStringWidth(text);
            return txtW + 24;
        }

        java.util.List<arcadium.clientother.zombies.data.PowerUpState> activeList = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData().activePowerUps;
        if (!activeList.isEmpty()) {
            arcadium.clientother.zombies.data.PowerUpState pu = activeList.get(0);
            String text = I18n.get(pu.displayName) + " " + pu.getFormattedTime();
            int txtW = getFontRenderer() != null ? getFontRenderer().getStringWidth(text) : mc.fontRendererObj.getStringWidth(text);
            return txtW + 24;
        }
        return 120;
    }

    public void drawPowerUpIndicator(boolean isEditMode) {
        java.util.List<arcadium.clientother.zombies.data.PowerUpState> activeList = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData().activePowerUps;
        boolean hasPowerUp = isEditMode || (!activeList.isEmpty() && !activeList.get(0).isExpired());

        powerUpAnim.update();
        powerUpAnim.setVisible(hasPowerUp, isEditMode || !hudAnimations.getValue());
        if (powerUpAnim.isCompletelyHidden()) return;

        float alpha = powerUpAnim.getValue();
        float x = powerUpX.getValue();
        float y = powerUpY.getValue();
        float height = 24;
        float width = getPowerUpWidth(isEditMode);

        ScaledResolution sr = new ScaledResolution(mc);
        boolean isLeftAligned = (x + width / 2) < (sr.getScaledWidth() / 2);

        float currentBgWidth = width * alpha;

        String nameStr = "Instant Kill";
        String timeStr = "0:10";
        float progress = 1.0f;

        if (!isEditMode && !activeList.isEmpty()) {
            arcadium.clientother.zombies.data.PowerUpState pu = activeList.get(0);
            nameStr = pu.displayName;
            timeStr = pu.getFormattedTime();
            progress = pu.getProgress();
        }

        String text = "";
        if (puShowName.getValue() && !nameStr.isEmpty()) text += I18n.get(nameStr);
        if (puShowTime.getValue() && !timeStr.isEmpty()) text += (text.isEmpty() ? "" : " ") + timeStr;
        if (text.isEmpty()) text = I18n.get("Power-Up");
        text = arcadium.clientother.util.text.TextSanitizer.clean(text);

        int textRgba = new Color(255, 255, 255, (int)(255 * alpha)).getRGB();
        int lineRgba = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        Color c = new Color(lineRgba);
        lineRgba = new Color(c.getRed(), c.getGreen(), c.getBlue(), (int)(255 * alpha)).getRGB();

        int fontH = (getFontRenderer() != null ? 9 : 8);
        float textY = y + (height - fontH) / 2.0f;

        if (isLeftAligned) {
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + 2), (int)(y + height), lineRgba);
            if (alpha > 0.05f) {
                net.minecraft.client.gui.Gui.drawRect((int)x + 2, (int)y, (int)(x + 2 + currentBgWidth), (int)(y + height), new Color(20, 20, 20, (int)(240 * alpha)).getRGB());

                if (progress > 0.0f && progress <= 1.0f) {
                    int progWidth = (int)((width - 2) * progress);
                    net.minecraft.client.gui.Gui.drawRect((int)x + 2, (int)(y + height - 2), (int)(x + 2 + progWidth), (int)(y + height), lineRgba);
                }

                org.lwjgl.opengl.GL11.glPushMatrix();
                doScissorBox(x + 2, y, currentBgWidth, height);
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

                float textX = x + 10;
                if (getFontRenderer() != null) {
                    getFontRenderer().drawString(text, (int)textX, (int)textY, textRgba);
                } else {
                    mc.fontRendererObj.drawStringWithShadow(text, textX, textY, textRgba);
                }

                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                org.lwjgl.opengl.GL11.glPopMatrix();
            }
        } else {
            net.minecraft.client.gui.Gui.drawRect((int)(x + width - 2), (int)y, (int)(x + width), (int)(y + height), lineRgba);
            if (alpha > 0.05f) {
                float bgStartX = (x + width - 2) - currentBgWidth;
                net.minecraft.client.gui.Gui.drawRect((int)bgStartX, (int)y, (int)(x + width - 2), (int)(y + height), new Color(20, 20, 20, (int)(240 * alpha)).getRGB());

                if (progress > 0.0f && progress <= 1.0f) {
                    int progWidth = (int)((width - 2) * progress);
                    net.minecraft.client.gui.Gui.drawRect((int)(x + width - 2 - progWidth), (int)(y + height - 2), (int)(x + width - 2), (int)(y + height), lineRgba);
                }

                org.lwjgl.opengl.GL11.glPushMatrix();
                doScissorBox(bgStartX, y, currentBgWidth, height);
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

                int txtW = getFontRenderer() != null ? getFontRenderer().getStringWidth(text) : mc.fontRendererObj.getStringWidth(text);
                float textX = x + width - 10 - txtW;

                if (getFontRenderer() != null) {
                    getFontRenderer().drawString(text, (int)textX, (int)textY, textRgba);
                } else {
                    mc.fontRendererObj.drawStringWithShadow(text, textX, textY, textRgba);
                }

                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                org.lwjgl.opengl.GL11.glPopMatrix();
            }
        }
    }

    // ==========================================
    // Spawn Times Indicator
    // ==========================================

    public int getSpawnTimesWidth() {
        return 135;
    }

    public int getSpawnTimesHeight(boolean isEditMode) {
        arcadium.clientother.zombies.data.ZombiesHudData data = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        int round = isEditMode ? 5 : data.currentRound;
        int[] waves = isEditMode ? new int[]{10, 22, 37} : arcadium.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getCurrentWaves(data.map, round);
        int waveCount = (waves != null && waves.length > 0) ? waves.length : 3;
        return 22 + waveCount * 14;
    }

    public void drawSpawnTimesIndicator(boolean isEditMode) {
        arcadium.clientother.zombies.data.ZombiesHudData data = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || (data.inZombiesGame && data.currentRound > 0);

        spawnTimesAnim.update();
        spawnTimesAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (spawnTimesAnim.isCompletelyHidden()) return;

        float alpha = spawnTimesAnim.getValue();
        ScaledResolution sr = new ScaledResolution(mc);

        int width = getSpawnTimesWidth();
        int height = getSpawnTimesHeight(isEditMode);

        if (spawnTimesX.getValue() == -1) spawnTimesX.setValue(6);
        if (spawnTimesY.getValue() == -1) spawnTimesY.setValue(165);

        float x = spawnTimesX.getValue();
        float y = spawnTimesY.getValue();

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int themeAlpha = (int)(255 * alpha);
        int cardTheme = (themeColor & 0x00FFFFFF) | (themeAlpha << 24);

        int currentBgHeight = (int)((height - 2) * alpha);

        // 1. 顶部 ClickGUI 风格主题高亮线条
        net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + width), (int)(y + 2), cardTheme);

        if (currentBgHeight > 0) {
            // 2. 暗黑半透明底色卡片
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y + 2, (int)(x + width), (int)(y + 2 + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + 2, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            arcadium.clientvisual.font.UFontRenderer fontSmall = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(14) : null;

            // 标题: 波次刷新时间 (Spawn Times)
            String header = I18n.get("Spawn Times");
            int headerColor = new Color(220, 220, 220, (int)(255 * alpha)).getRGB();
            if (fontSmall != null) {
                fontSmall.drawString(header, x + 8, y + 6, headerColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(header, x + 8, y + 6, headerColor);
            }

            int round = isEditMode ? 5 : data.currentRound;
            int[] waves = isEditMode ? new int[]{10, 22, 37} : arcadium.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getCurrentWaves(data.map, round);
            float elapsed = isEditMode ? 14.5f : arcadium.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getElapsedSeconds();
            int nextWaveIdx = isEditMode ? 1 : arcadium.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getNextWaveIndex(waves);

            float rowY = y + 20;
            if (waves != null) {
                for (int i = 0; i < waves.length; i++) {
                    int sec = waves[i];
                    int m = sec / 60;
                    int s = sec % 60;
                    String timeFormatted = String.format("%02d:%02d", m, s);

                    String prefix;
                    int rowColor;
                    if (i == nextWaveIdx) {
                        int rem = Math.max(0, (int) Math.ceil(sec - elapsed));
                        prefix = "➤ ";
                        timeFormatted += String.format(" (%ds)", rem);
                        rowColor = new Color(255, 255, 255, (int)(255 * alpha)).getRGB();
                    } else if (i < nextWaveIdx) {
                        prefix = "✓ ";
                        rowColor = new Color(110, 110, 110, (int)(200 * alpha)).getRGB();
                    } else {
                        prefix = "  ";
                        rowColor = new Color(170, 170, 170, (int)(220 * alpha)).getRGB();
                    }

                    String waveLine = prefix + "W" + (i + 1) + "  " + timeFormatted;

                    if (fontSmall != null) {
                        fontSmall.drawString(waveLine, x + 8, rowY, rowColor);
                    } else if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawStringWithShadow(waveLine, x + 8, rowY, rowColor);
                    }
                    rowY += 14;
                }
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    // ==========================================
    // DPS Counter Indicator
    // ==========================================

    public int getDPSWidth() {
        return 85;
    }

    public int getDPSHeight() {
        return 22;
    }

    public void drawDPSIndicator(boolean isEditMode) {
        arcadium.clientother.zombies.data.ZombiesHudData data = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || data.inZombiesGame;

        dpsAnim.update();
        dpsAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (dpsAnim.isCompletelyHidden()) return;

        float alpha = dpsAnim.getValue();
        ScaledResolution sr = new ScaledResolution(mc);

        int width = getDPSWidth();
        int height = getDPSHeight();

        if (dpsX.getValue() == -1) dpsX.setValue(sr.getScaledWidth() - width - 6);
        if (dpsY.getValue() == -1) dpsY.setValue(sr.getScaledHeight() - 58);

        float x = dpsX.getValue();
        float y = dpsY.getValue();

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int themeAlpha = (int)(255 * alpha);
        int cardTheme = (themeColor & 0x00FFFFFF) | (themeAlpha << 24);

        int currentBgHeight = (int)((height - 2) * alpha);

        // 顶部主题高亮条
        net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + width), (int)(y + 2), cardTheme);

        if (currentBgHeight > 0) {
            // 暗黑半透明卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y + 2, (int)(x + width), (int)(y + 2 + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + 2, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            arcadium.clientvisual.font.UFontRenderer font = getFontRenderer();
            float liveDPS = isEditMode ? 245.8f : arcadium.clientother.zombies.features.DPSCounter.getInstance().getLiveDPS();

            String label = (I18n.isChinese() ? "秒伤: " : "DPS: ") + String.format("%.1f", liveDPS);
            int textColor = new Color(240, 240, 240, (int)(255 * alpha)).getRGB();

            if (font != null) {
                int tw = font.getStringWidth(label);
                font.drawString(label, x + (width - tw) / 2.0f, y + 7, textColor);
            } else if (mc.fontRendererObj != null) {
                int tw = mc.fontRendererObj.getStringWidth(label);
                mc.fontRendererObj.drawStringWithShadow(label, x + (width - tw) / 2.0f, y + 7, textColor);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    // ==========================================
    // Alien Spawn Order Indicator
    // ==========================================

    public int getAlienSpawnOrderWidth() {
        return 145;
    }

    public int getAlienSpawnOrderHeight() {
        return 34;
    }

    public void drawAlienSpawnOrderIndicator(boolean isEditMode) {
        arcadium.clientother.zombies.data.ZombiesHudData data = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || (data.inZombiesGame && data.map == arcadium.clientother.zombies.data.ZombiesMap.ALIEN_ARCADIUM);

        alienSpawnOrderAnim.update();
        alienSpawnOrderAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (alienSpawnOrderAnim.isCompletelyHidden()) return;

        float alpha = alienSpawnOrderAnim.getValue();
        ScaledResolution sr = new ScaledResolution(mc);

        int width = getAlienSpawnOrderWidth();
        int height = getAlienSpawnOrderHeight();

        if (alienSpawnOrderX.getValue() == -1) alienSpawnOrderX.setValue(6);
        if (alienSpawnOrderY.getValue() == -1) alienSpawnOrderY.setValue(235);

        float x = alienSpawnOrderX.getValue();
        float y = alienSpawnOrderY.getValue();

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int themeAlpha = (int)(255 * alpha);
        int cardTheme = (themeColor & 0x00FFFFFF) | (themeAlpha << 24);

        int currentBgHeight = (int)((height - 2) * alpha);

        // 1. 顶部 ClickGUI 风格主题高亮线条
        net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + width), (int)(y + 2), cardTheme);

        if (currentBgHeight > 0) {
            // 2. 暗黑半透明卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y + 2, (int)(x + width), (int)(y + 2 + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + 2, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            arcadium.clientvisual.font.UFontRenderer fontSmall = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(14) : null;

            // 标题: 外星刷新队列 (Spawn Order)
            String header = I18n.isChinese() ? "外星刷新队列" : "Spawn Order";
            int headerColor = new Color(220, 220, 220, (int)(255 * alpha)).getRGB();
            if (fontSmall != null) {
                fontSmall.drawString(header, x + 8, y + 6, headerColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(header, x + 8, y + 6, headerColor);
            }

            // 队列内容拼装 (统一使用 ClickGUI 主题白/灰文字，无杂乱彩字)
            String queueText;
            if (isEditMode) {
                queueText = I18n.isChinese() ? "傀儡 ➔ 恶魂 ➔ 烈焰 ➔ 巨人" : "Golem ➔ Ghast ➔ Blaze ➔ Giant";
            } else {
                java.util.List<arcadium.clientother.zombies.features.AlienSpawnOrderTracker.EliteMobType> list = arcadium.clientother.zombies.features.AlienSpawnOrderTracker.getInstance().getCurrentOrder();
                if (list.isEmpty()) {
                    queueText = I18n.isChinese() ? "等待生成..." : "Waiting...";
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < list.size(); i++) {
                        if (i > 0) sb.append(" ➔ ");
                        sb.append(list.get(i).getDisplayName());
                    }
                    queueText = sb.toString();
                }
            }

            int contentColor = new Color(245, 245, 245, (int)(255 * alpha)).getRGB();
            if (fontSmall != null) {
                fontSmall.drawString(queueText, x + 8, y + 20, contentColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(queueText, x + 8, y + 20, contentColor);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    // ==========================================
    // Speedrun Timer Indicator
    // ==========================================

    public int getSpeedrunTimerWidth() {
        String delta = arcadium.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().getCurrentPbDeltaText();
        return (delta != null && !delta.isEmpty()) ? 145 : 120;
    }

    public int getSpeedrunTimerHeight() {
        return 34;
    }

    public void drawSpeedrunTimerIndicator(boolean isEditMode) {
        arcadium.clientother.zombies.data.ZombiesHudData data = arcadium.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || data.inZombiesGame;

        speedrunTimerAnim.update();
        speedrunTimerAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (speedrunTimerAnim.isCompletelyHidden()) return;

        float alpha = speedrunTimerAnim.getValue();
        ScaledResolution sr = new ScaledResolution(mc);

        int width = getSpeedrunTimerWidth();
        int height = getSpeedrunTimerHeight();

        if (speedrunTimerX.getValue() == -1) speedrunTimerX.setValue(6);
        if (speedrunTimerY.getValue() == -1) speedrunTimerY.setValue(275);

        float x = speedrunTimerX.getValue();
        float y = speedrunTimerY.getValue();

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int themeAlpha = (int)(255 * alpha);
        int cardTheme = (themeColor & 0x00FFFFFF) | (themeAlpha << 24);

        int currentBgHeight = (int)((height - 2) * alpha);

        // 1. 顶部 ClickGUI 风格主题高亮线条
        net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + width), (int)(y + 2), cardTheme);

        if (currentBgHeight > 0) {
            // 2. 暗黑半透明卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y + 2, (int)(x + width), (int)(y + 2 + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + 2, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            arcadium.clientvisual.font.UFontRenderer fontSmall = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(14) : null;
            arcadium.clientvisual.font.UFontRenderer fontLarge = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;

            // 标题: 速通计时 (Speedrun)
            String header = I18n.isChinese() ? "速通计时" : "Speedrun Timer";
            int headerColor = new Color(220, 220, 220, (int)(255 * alpha)).getRGB();
            if (fontSmall != null) {
                fontSmall.drawString(header, x + 8, y + 6, headerColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(header, x + 8, y + 6, headerColor);
            }

            // 时间显示
            String timeText = isEditMode ? "14:32.8" : arcadium.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().getFormattedCurrentTime();
            String deltaText = isEditMode ? " §a[-14.2s]" : (" " + arcadium.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().getCurrentPbDeltaText()).trim();
            int timeColor = new Color(16, 185, 129, (int)(255 * alpha)).getRGB(); // 翡翠绿

            if (fontLarge != null) {
                fontLarge.drawString(timeText, x + 8, y + 19, timeColor);
                if (deltaText != null && !deltaText.isEmpty()) {
                    float timeWidth = fontLarge.getStringWidth(timeText);
                    if (fontSmall != null) {
                        fontSmall.drawString(deltaText, x + 8 + timeWidth + 4, y + 20, new Color(255, 255, 255, (int)(255 * alpha)).getRGB());
                    }
                }
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(timeText + " " + deltaText, x + 8, y + 19, timeColor);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
}
