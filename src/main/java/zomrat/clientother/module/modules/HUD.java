package zomrat.clientother.module.modules;

import zomrat.Zomrat;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.PacketEvent;
import zomrat.clientmisc.event.impl.Render2DEvent;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.properties.BooleanProperty;
import zomrat.clientother.property.properties.IntProperty;
import zomrat.clientvisual.render.Animation;
import zomrat.clientother.util.text.I18n;
import zomrat.clientother.zombies.data.IndicatorTarget;
import zomrat.clientother.zombies.data.IndicatorType;
import zomrat.clientother.zombies.data.ThreatLevel;
import zomrat.clientvisual.font.UFontRenderer;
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
    public final IntProperty speedrunTimerX = new IntProperty("Speedrun Timer X", 6, -4000, 4000, () -> false);
    public final IntProperty speedrunTimerY = new IntProperty("Speedrun Timer Y", 275, -4000, 4000, () -> false);
    public final IntProperty dpsX = new IntProperty("DPS X", -1, -4000, 4000, () -> false);
    public final IntProperty dpsY = new IntProperty("DPS Y", -1, -4000, 4000, () -> false);
    public final IntProperty targetHUDX = new IntProperty("TargetHUD X", -1, -4000, 4000, () -> false);
    public final IntProperty targetHUDY = new IntProperty("TargetHUD Y", -1, -4000, 4000, () -> false);
    public final IntProperty watermarkX = new IntProperty("Watermark X", 6, -4000, 4000, () -> false);
    public final IntProperty watermarkY = new IntProperty("Watermark Y", 6, -4000, 4000, () -> false);
    public final IntProperty powerUpX = new IntProperty("Power-Up X", -1, -4000, 4000, () -> false);
    public final IntProperty powerUpY = new IntProperty("Power-Up Y", -1, -4000, 4000, () -> false);
    
    // Layout & Geometry Constants
    public static final int ROW_HEIGHT = 16;
    public static final int TOP_BAR_HEIGHT = 2;
    public static final int PADDING_X = 8;
    public static final int PADDING_Y = 4;

    private zomrat.clientvisual.font.UFontRenderer getFontRenderer() {
        if (Zomrat.fontManager != null) {
            return Zomrat.fontManager.getFont(18);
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
    private zomrat.clientother.util.TimerUtil lastAttackTimer = new zomrat.clientother.util.TimerUtil();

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
                    zomrat.clientother.zombies.features.DPSCounter.getInstance().recordDamage(Math.max(10, g * 1.5));
                }
                
                if (matched) {
                    lastGold = currentHitGold;
                    goldTimer = System.currentTimeMillis();
                    textAnim.setValue(1.5f);
                    textAnim.setTarget(1.0f);
                    event.setCancelled(true);
                }
            }
        } else if (event.getType() == zomrat.clientmisc.event.types.EventType.SEND && event.getPacket() instanceof net.minecraft.network.play.client.C02PacketUseEntity) {
            net.minecraft.network.play.client.C02PacketUseEntity packet = (net.minecraft.network.play.client.C02PacketUseEntity) event.getPacket();
            if (packet.getAction() == net.minecraft.network.play.client.C02PacketUseEntity.Action.ATTACK) {
                net.minecraft.entity.Entity entity = packet.getEntityFromWorld(mc.theWorld);
                if (entity instanceof net.minecraft.entity.EntityLivingBase && !(entity instanceof net.minecraft.entity.item.EntityArmorStand)) {
                    if (!(entity instanceof net.minecraft.entity.player.EntityPlayer)) {
                        this.lastAttackTimer.reset();
                        this.lastTarget = (net.minecraft.entity.EntityLivingBase) entity;
                    }
                    zomrat.clientother.zombies.features.DPSCounter.getInstance().recordDamage(20.0);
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
        if (dpsX.getValue() == -1) dpsX.setValue(screenW - getDPSWidth(true) - 6);
        if (dpsY.getValue() == -1) dpsY.setValue(screenH - 58);
        if (rageX.getValue() == -1) rageX.setValue(screenW - getRageWidth() - 6);
        if (rageY.getValue() == -1) rageY.setValue(screenH - 30);

        // Clamp each indicator to safety zone
        clampIndicator(watermarkX, watermarkY, getWatermarkWidth(), getWatermarkHeight(), screenW, screenH);
        clampIndicator(zombiesInfoX, zombiesInfoY, getZombiesInfoWidth(true), getZombiesInfoHeight(true), screenW, screenH);
        clampIndicator(spawnTimesX, spawnTimesY, getSpawnTimesWidth(true), getSpawnTimesHeight(true), screenW, screenH);
        clampIndicator(alienSpawnOrderX, alienSpawnOrderY, getAlienSpawnOrderWidth(true), getAlienSpawnOrderHeight(true), screenW, screenH);
        clampIndicator(speedrunTimerX, speedrunTimerY, getSpeedrunTimerWidth(true), getSpeedrunTimerHeight(true), screenW, screenH);
        clampIndicator(powerUpX, powerUpY, getPowerUpWidth(true), getPowerUpHeight(), screenW, screenH);
        clampIndicator(targetHUDX, targetHUDY, getTargetHUDWidth(true), getTargetHUDHeight(), screenW, screenH);
        clampIndicator(goldX, goldY, getGoldWidth(true), getGoldHeight(), screenW, screenH);
        clampIndicator(dpsX, dpsY, getDPSWidth(true), getDPSHeight(), screenW, screenH);
        clampIndicator(rageX, rageY, getRageWidth(), getRageHeight(), screenW, screenH);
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
        dpsX.setValue(screenW - getDPSWidth(true) - 6);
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
            adaptIndicator(rageX, rageY, getRageWidth(), getRageHeight(), oldW, oldH, newW, newH);
            adaptIndicator(goldX, goldY, getGoldWidth(true), getGoldHeight(), oldW, oldH, newW, newH);
            adaptIndicator(dpsX, dpsY, getDPSWidth(true), getDPSHeight(), oldW, oldH, newW, newH);
            adaptIndicator(zombiesInfoX, zombiesInfoY, getZombiesInfoWidth(true), getZombiesInfoHeight(true), oldW, oldH, newW, newH);
            adaptIndicator(spawnTimesX, spawnTimesY, getSpawnTimesWidth(true), getSpawnTimesHeight(true), oldW, oldH, newW, newH);
            adaptIndicator(alienSpawnOrderX, alienSpawnOrderY, getAlienSpawnOrderWidth(true), getAlienSpawnOrderHeight(true), oldW, oldH, newW, newH);
            adaptIndicator(speedrunTimerX, speedrunTimerY, getSpeedrunTimerWidth(true), getSpeedrunTimerHeight(true), oldW, oldH, newW, newH);
            adaptIndicator(targetHUDX, targetHUDY, getTargetHUDWidth(true), getTargetHUDHeight(), oldW, oldH, newW, newH);
            adaptIndicator(watermarkX, watermarkY, getWatermarkWidth(), getWatermarkHeight(), oldW, oldH, newW, newH);
            adaptIndicator(powerUpX, powerUpY, getPowerUpWidth(true), getPowerUpHeight(), oldW, oldH, newW, newH);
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
        if (!isEnabled() || mc.gameSettings.showDebugInfo || mc.currentScreen instanceof zomrat.clientvisual.ui.GuiEditHUD) return;

        ScaledResolution sr = new ScaledResolution(mc);
        int currentW = sr.getScaledWidth();
        int currentH = sr.getScaledHeight();
        if (this.lastScaledWidth != currentW || this.lastScaledHeight != currentH) {
            handleResolutionChange(this.lastScaledWidth, this.lastScaledHeight, currentW, currentH, sr);
            this.lastScaledWidth = currentW;
            this.lastScaledHeight = currentH;
        }
        
        boolean isDebug = zomrat.clientvisual.ui.ClickGui.debugHudMode;
        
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
        java.util.List<zomrat.clientlua.api.HudAPI.HudIndicator> indicators = zomrat.clientlua.api.HudAPI.getIndicators();
        if (indicators == null || indicators.isEmpty()) return;

        ScaledResolution sr = new ScaledResolution(mc);
        int startY = 40;
        int rightMargin = 8;
        zomrat.clientvisual.font.UFontRenderer font = getFontRenderer();
        ClientTheme theme = ClientTheme.getInstance();
        for (zomrat.clientlua.api.HudAPI.HudIndicator ind : indicators) {
            if (ind.getScript() != null && !ind.getScript().isEnabled()) continue;
            String text = ind.getText();
            if (text == null || text.trim().isEmpty()) continue;

            int textW = (font != null) ? font.getStringWidth(text) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(text) : 60);
            int boxW = textW + PADDING_X * 2;
            int boxH = 20;
            int boxX = sr.getScaledWidth() - boxW - rightMargin;
            int boxY = startY;

            int accentColor = ind.getColor() != -1 ? ind.getColor() : (theme != null ? theme.getColor(System.currentTimeMillis(), 0) : 0xFF55FF55);

            // 顶部色条向上偏移一个色块与卡片背景
            net.minecraft.client.gui.Gui.drawRect(boxX, boxY - TOP_BAR_HEIGHT, boxX + boxW, boxY, accentColor);
            net.minecraft.client.gui.Gui.drawRect(boxX, boxY, boxX + boxW, boxY + boxH, new Color(20, 20, 20, 220).getRGB());

            int textColor = ind.getColor() != -1 ? ind.getColor() : -1;
            int fontH = (font != null ? font.getHeight() : 9);
            int textY = boxY + (boxH - fontH) / 2;
            if (font != null) {
                font.drawString(text, boxX + PADDING_X, textY, textColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawString(text, boxX + PADDING_X, textY, textColor, false);
            }
            startY += boxH + 4;
        }
    }

    private void drawLuaCustomElements(boolean isDebug) {
        java.util.List<zomrat.clientlua.api.HudAPI.CustomHudElement> elements = zomrat.clientlua.api.HudAPI.getCustomElements();
        if (elements == null || elements.isEmpty()) return;
        for (zomrat.clientlua.api.HudAPI.CustomHudElement elem : elements) {
            if (elem.getScript() != null && !elem.getScript().isEnabled()) continue;
            elem.render(isDebug);
        }
    }
    
    // --- TargetHUD Render Logic ---
    private net.minecraft.entity.EntityLivingBase resolveTarget() {
        Rage rage = (Rage) Zomrat.moduleManager.getModule(Rage.class);
        if (rage != null && rage.isEnabled() && zomrat.clientother.util.TeamUtil.isEntityLoaded(rage.getTarget()) && !(rage.getTarget() instanceof net.minecraft.entity.player.EntityPlayer)) {
            return rage.getTarget();
        } else if (!this.lastAttackTimer.hasTimeElapsed(2500L) && zomrat.clientother.util.TeamUtil.isEntityLoaded(this.lastTarget) && !(this.lastTarget instanceof net.minecraft.entity.player.EntityPlayer)) {
            return this.lastTarget;
        } else if (mc.pointedEntity instanceof net.minecraft.entity.EntityLivingBase && !(mc.pointedEntity instanceof net.minecraft.entity.player.EntityPlayer) && mc.pointedEntity.isEntityAlive()) {
            return (net.minecraft.entity.EntityLivingBase) mc.pointedEntity;
        }
        return null;
    }

    public int getTargetHUDWidth(boolean isEditMode) {
        net.minecraft.entity.EntityLivingBase targetToRender = isEditMode ? mc.thePlayer : (this.target != null ? this.target : this.lastRenderTarget);
        String name = zomrat.clientother.util.text.TextSanitizer.clean((targetToRender != null && !isEditMode) ? targetToRender.getName() : "TargetEnemy");
        float health = isEditMode ? 16.0f : (targetToRender != null ? targetToRender.getHealth() : 20.0f);
        String hpText = zomrat.clientother.util.text.TextSanitizer.clean(String.format("%.1f HP", health));
        
        UFontRenderer font = getFontRenderer();
        int nameW = (font != null) ? font.getStringWidth(name) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(name) : 60);
        int hpW = (font != null) ? font.getStringWidth(hpText) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(hpText) : 40);
        
        int contentW = (thShowName.getValue() ? nameW : 0) + (thShowHPText.getValue() ? hpW + 16 : 0);
        return Math.max(130, contentW + PADDING_X * 2);
    }

    public int getTargetHUDHeight() {
        int rows = 0;
        if (thShowName.getValue() || thShowHPText.getValue()) rows++;
        if (thShowHPBar.getValue()) rows++;
        if (rows == 0) rows = 1;
        return TOP_BAR_HEIGHT + PADDING_Y * 2 + rows * ROW_HEIGHT;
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
        int width = getTargetHUDWidth(isEditMode);
        int height = getTargetHUDHeight();
        
        float alpha = targetAnim.getValue();
        int currentBgHeight = (int)((height - TOP_BAR_HEIGHT) * alpha);
        
        long time = System.currentTimeMillis();
        int themeColor = ClientTheme.getInstance().getColor(time, 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;
        int textRgba = new Color(255, 255, 255, (int)(255 * alpha)).getRGB();
        int hpThemeRgba = new Color(r, g, b, (int)(255 * alpha)).getRGB();
        
        float health = isEditMode ? 16.0f : targetToRender.getHealth();
        float maxHealth = isEditMode ? 20.0f : targetToRender.getMaxHealth();
        float healthRatio = Math.min(Math.max(health / maxHealth, 0.0f), 1.0f);
        
        UFontRenderer font = getFontRenderer();
        int fontH = font != null ? font.getHeight() : 9;

        // 1. 顶部色条
        drawHorizontalGradient((int)x, (int)y, (int)(x + width), (int)(y + TOP_BAR_HEIGHT), time, 0L, 300L);

        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)(y + TOP_BAR_HEIGHT), (int)(x + width), (int)(y + TOP_BAR_HEIGHT + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());
            
            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + TOP_BAR_HEIGHT, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            
            int curRow = 0;
            if (thShowName.getValue() || thShowHPText.getValue()) {
                float row1Y = y + TOP_BAR_HEIGHT + PADDING_Y + curRow * ROW_HEIGHT + (ROW_HEIGHT - fontH) / 2.0f;
                if (thShowName.getValue()) {
                    String cleanName = zomrat.clientother.util.text.TextSanitizer.clean(isEditMode ? "TargetEnemy" : targetToRender.getName());
                    if (font != null) {
                        font.drawString(cleanName, x + PADDING_X, row1Y, textRgba);
                    } else if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawStringWithShadow(cleanName, x + PADDING_X, row1Y, textRgba);
                    }
                }
                if (thShowHPText.getValue()) {
                    String hpText = zomrat.clientother.util.text.TextSanitizer.clean(String.format("%.1f HP", health));
                    int hpW = (font != null) ? font.getStringWidth(hpText) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(hpText) : 40);
                    if (font != null) {
                        font.drawString(hpText, x + width - PADDING_X - hpW, row1Y, hpThemeRgba);
                    } else if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawStringWithShadow(hpText, x + width - PADDING_X - hpW, row1Y, hpThemeRgba);
                    }
                }
                curRow++;
            }
            
            if (thShowHPBar.getValue()) {
                float row2Y = y + TOP_BAR_HEIGHT + PADDING_Y + curRow * ROW_HEIGHT;
                int barY = (int)(row2Y + (ROW_HEIGHT - 6) / 2.0f);
                int barWidth = width - PADDING_X * 2;
                net.minecraft.client.gui.Gui.drawRect((int)x + PADDING_X, barY, (int)(x + PADDING_X + barWidth), barY + 6, new Color(40, 40, 40, (int)(200 * alpha)).getRGB());
                net.minecraft.client.gui.Gui.drawRect((int)x + PADDING_X, barY, (int)(x + PADDING_X + barWidth * healthRatio), barY + 6, hpThemeRgba);
            }
            
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
    
    // --- Other Indicators ---

    public String getWatermarkText(boolean isEditMode) {
        int fps = isEditMode ? 144 : Minecraft.getDebugFPS();
        String uname;
        String uid;
        String role;

        if (zomrat.clientmisc.backend.WebClient.isLoggedIn) {
            uname = zomrat.clientmisc.backend.WebClient.currentUsername;
            uid = String.valueOf(zomrat.clientmisc.backend.WebClient.currentUid);
            role = zomrat.clientmisc.backend.WebClient.currentRole;
        } else {
            uname = mc.thePlayer != null ? mc.thePlayer.getName() : "User";
            uid = zomrat.clientmisc.backend.WebClient.currentUid > 0 ? String.valueOf(zomrat.clientmisc.backend.WebClient.currentUid) : "2";
            role = zomrat.clientmisc.backend.WebClient.currentRole;
        }

        if (uname == null || uname.isEmpty()) uname = "User";
        if (uid == null || uid.isEmpty() || uid.equals("0")) uid = "2";
        if (role == null || role.isEmpty()) role = "User";

        String text = Zomrat.name + " \u00a77|\u00a7f v" + Zomrat.version + " \u00a77|\u00a7f " + fps + " FPS \u00a77|\u00a7f " + uname + " \u00a77|\u00a7f uid:" + uid + " \u00a77|\u00a7f " + role;
        return zomrat.clientother.util.text.TextSanitizer.clean(text);
    }

    public String getWatermarkText() {
        return getWatermarkText(false);
    }

    public int getWatermarkWidth(boolean isEditMode) {
        UFontRenderer font = getFontRenderer();
        String text = getWatermarkText(isEditMode);
        int textW = (font != null) ? font.getStringWidth(text) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(text) : 120);
        return textW + 12;
    }

    public int getWatermarkWidth() {
        return getWatermarkWidth(false);
    }

    public int getWatermarkHeight() {
        return 20;
    }

    public void drawWatermark(boolean isEditMode) {
        String watermarkText = getWatermarkText(isEditMode);
        
        int x = watermarkX.getValue();
        int y = watermarkY.getValue();
        int width = getWatermarkWidth(isEditMode);
        int height = getWatermarkHeight();

        long time = System.currentTimeMillis();

        // 1. 顶部色条向上偏移一个色块
        drawHorizontalGradient(x, y - TOP_BAR_HEIGHT, x + width, y, time, 0L, 300L);
        // 2. 卡片底色
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(20, 20, 20, 220).getRGB());
        
        UFontRenderer font = getFontRenderer();
        int fontH = font != null ? font.getHeight() : 9;
        // 忽略顶部色条，在整个卡片高度内垂直居中
        int textY = y + (height - fontH) / 2;
        int textX = x + 6;

        // 所有文字统一为白色
        int whiteColor = -1;
        if (font != null) {
            font.drawString(watermarkText, textX, textY, whiteColor);
        } else if (mc.fontRendererObj != null) {
            mc.fontRendererObj.drawStringWithShadow(watermarkText, textX, textY, whiteColor);
        }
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

    public String getRageText() {
        Module rb = Zomrat.moduleManager.getModule(Rage.class);
        String rbText = I18n.get("Rage");
        if (rb instanceof Rage) {
            Rage rage = (Rage) rb;
            if (rbShowSwap.getValue() && rage.swap.getValue()) rbText += " | " + I18n.get("Swap");
            if (rbShowSilentAim.getValue() && rage.silentAim.getValue()) rbText += " | " + I18n.get("SilentAim");
        }
        return zomrat.clientother.util.text.TextSanitizer.clean(rbText);
    }

    public int getRageWidth() {
        UFontRenderer font = getFontRenderer();
        String rbText = getRageText();
        int textW = (font != null) ? font.getStringWidth(rbText) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(rbText) : 60);
        return textW + 12;
    }

    public int getRageHeight() {
        return 20;
    }

    public void drawRageIndicator(boolean isEditMode) {
        Module rb = Zomrat.moduleManager.getModule(Rage.class);
        boolean rbOn = rb != null && rb.isEnabled();
        
        rbAnim.setVisible(rbOn || isEditMode, isEditMode || !hudAnimations.getValue());
        rbAnim.update();
        
        if (rbAnim.isCompletelyHidden()) return;
        
        String rbText = getRageText();
        int x = rageX.getValue();
        int y = rageY.getValue();
        int width = getRageWidth();
        int height = getRageHeight();
        
        float alpha = rbAnim.getValue();
        int currentBgHeight = (int)(height * alpha);
        
        long time = System.currentTimeMillis();
        int textRgba = new Color(255, 255, 255, (int)(255 * alpha)).getRGB();
        
        UFontRenderer font = getFontRenderer();
        int fontH = font != null ? font.getHeight() : 9;
        int textY = y + (height - fontH) / 2;
        
        // 1. 顶部色条向上偏移一个色块
        drawHorizontalGradient(x, y - TOP_BAR_HEIGHT, x + width, y, time, 0L, 300L);
        
        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + currentBgHeight, new Color(20, 20, 20, (int)(220 * alpha)).getRGB());
            
            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            
            int color = rbOn ? textRgba : new Color(170, 170, 170, (int)(255 * alpha)).getRGB();
            if (font != null) {
                font.drawString(rbText, x + 6, textY, color);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(rbText, x + 6, textY, color);
            }
            
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
    
    public String getGoldText(boolean isEditMode) {
        return zomrat.clientother.util.text.TextSanitizer.clean("+" + (isEditMode ? 10 : lastGold) + (goldShowText.getValue() ? " " + I18n.get("Gold") : ""));
    }

    public int getGoldWidth(boolean isEditMode) {
        UFontRenderer font = getFontRenderer();
        String text = getGoldText(isEditMode);
        int textW = (font != null) ? font.getStringWidth(text) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(text) : 60);
        return textW + 12;
    }

    public int getGoldHeight() {
        return 20;
    }

    public void drawGoldIndicator(boolean isEditMode) {
        long elapsed = System.currentTimeMillis() - goldTimer;
        boolean shouldShow = (elapsed <= 2000 && lastGold > 0) || isEditMode;
        
        goldAnim.setVisible(shouldShow, isEditMode || !hudAnimations.getValue());
        goldAnim.update();
        
        if (goldAnim.isCompletelyHidden()) return;
        
        ScaledResolution sr = new ScaledResolution(mc);
        int width = getGoldWidth(isEditMode);
        int height = getGoldHeight();
        
        if (goldX.getValue() == -1) goldX.setValue(sr.getScaledWidth() / 2 - width / 2);
        if (goldY.getValue() == -1) goldY.setValue(sr.getScaledHeight() / 2 + 30);
        
        int gx = goldX.getValue();
        int gy = goldY.getValue();
        
        float alpha = goldAnim.getValue();
        int currentBgHeight = (int)(height * alpha);
        
        long time = System.currentTimeMillis();
        int textRgba = new Color(255, 215, 0, (int)(255 * alpha)).getRGB();
        
        String text = getGoldText(isEditMode);
        UFontRenderer font = getFontRenderer();
        int fontH = font != null ? font.getHeight() : 9;
        int textY = gy + (height - fontH) / 2;
        
        // 1. 顶部色条向上偏移一个色块
        drawHorizontalGradient(gx, gy - TOP_BAR_HEIGHT, gx + width, gy, time, 0L, 300L);
        
        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect(gx, gy, gx + width, gy + currentBgHeight, new Color(20, 20, 20, (int)(220 * alpha)).getRGB());
            
            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(gx, gy, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            
            if (font != null) {
                font.drawString(text, gx + 6, textY, textRgba);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(text, gx + 6, textY, textRgba);
            }
            
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
    
    public int getZombiesInfoWidth(boolean isEditMode) {
        zomrat.clientother.util.ZombiesInfoHelper.GameInfo info = null;
        if (!isEditMode) {
            info = zomrat.clientother.util.ZombiesInfoHelper.parse();
        }
        if (info == null) {
            info = new zomrat.clientother.util.ZombiesInfoHelper.GameInfo();
            info.round = "Round 15";
            info.zombiesLeft = "1";
            info.difficulty = "Normal";
            info.area = "Park Entrance";
            
            zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo p1 = new zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p1.name = mc.thePlayer != null ? mc.thePlayer.getName() : "Player1";
            p1.goldText = "2,450";
            p1.kills = 52;
            info.players.add(p1);
        }

        UFontRenderer font = getFontRenderer();
        int maxRowW = 160;

        // Check header row 1
        String roundLabel = info.round != null ? info.round : "";
        if (roundLabel.startsWith("Round ")) {
            roundLabel = I18n.get("Round") + " " + roundLabel.replace("Round ", "");
        }
        String diffLabel = I18n.get("Diff: ") + I18n.get(info.difficulty != null ? info.difficulty : "Normal");
        int rW = (font != null) ? font.getStringWidth(roundLabel) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(roundLabel) : 40);
        int dW = (font != null) ? font.getStringWidth(diffLabel) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(diffLabel) : 40);
        if (ziShowRound.getValue() || ziShowDifficulty.getValue()) {
            int row1W = (ziShowRound.getValue() ? rW : 0) + (ziShowDifficulty.getValue() ? dW + 20 : 0);
            if (row1W > maxRowW) maxRowW = row1W;
        }

        // Check header row 2
        boolean isLastMobRemaining = "1".equals(info.zombiesLeft != null ? info.zombiesLeft.trim() : "");
        String saveTag = isLastMobRemaining ? (I18n.isChinese() ? " (留怪)" : " (SAVE)") : "";
        String zombiesLeftLabel = I18n.get("Zombies Left: ") + (info.zombiesLeft != null ? info.zombiesLeft : "0") + saveTag;
        String areaLabel = I18n.get("Area: ") + I18n.get(info.area != null ? info.area : "");
        int zW = (font != null) ? font.getStringWidth(zombiesLeftLabel) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(zombiesLeftLabel) : 60);
        int aW = (font != null) ? font.getStringWidth(areaLabel) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(areaLabel) : 50);
        if (ziShowZombiesLeft.getValue() || ziShowArea.getValue()) {
            int row2W = (ziShowZombiesLeft.getValue() ? zW : 0) + (ziShowArea.getValue() ? aW + 20 : 0);
            if (row2W > maxRowW) maxRowW = row2W;
        }

        // Check players
        if (info.players != null) {
            for (zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo p : info.players) {
                zomrat.clientother.zombies.api.HypixelZombiesApiHelper.ZombiesPlayerStats zStats =
                        zomrat.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().getCachedStats(p.name);
                String badge = (zStats != null && zStats.wins > 0) ? " [" + zStats.wins + "W]" : "";
                String pName = p.name + badge;
                int nameW = (font != null) ? font.getStringWidth(pName) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(pName) : 50);
                
                String displayGold = p.goldText != null ? p.goldText : "0";
                String kStr = p.kills + " " + I18n.get("Kills");
                int goldW = (font != null) ? font.getStringWidth(displayGold) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(displayGold) : 30);
                int killW = (font != null) ? font.getStringWidth(kStr) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(kStr) : 30);
                
                int playerRowW = Math.max(nameW, goldW + killW + 12) + 70; // 70px for 4 armor icons
                if (playerRowW > maxRowW) maxRowW = playerRowW;
            }
        }

        return maxRowW + PADDING_X * 2;
    }

    public int getZombiesInfoHeight(boolean isEditMode) {
        int headerRows = 0;
        if (ziShowRound.getValue() || ziShowDifficulty.getValue()) headerRows++;
        if (ziShowZombiesLeft.getValue() || ziShowArea.getValue()) headerRows++;
        
        int playerCount = 0;
        if (isEditMode) {
            playerCount = 4;
        } else {
            zomrat.clientother.util.ZombiesInfoHelper.GameInfo info = zomrat.clientother.util.ZombiesInfoHelper.parse();
            if (info != null && info.players != null) {
                playerCount = info.players.size();
            }
        }
        
        return TOP_BAR_HEIGHT + PADDING_Y * 2 + headerRows * ROW_HEIGHT + playerCount * (2 * ROW_HEIGHT);
    }

    public void drawZombiesInfoIndicator(boolean isEditMode) {
        zomrat.clientother.util.ZombiesInfoHelper.GameInfo info = null;
        if (!isEditMode) {
            info = zomrat.clientother.util.ZombiesInfoHelper.parse();
            if (info == null) return;
        } else {
            info = new zomrat.clientother.util.ZombiesInfoHelper.GameInfo();
            info.round = "Round 15";
            info.zombiesLeft = "1";
            info.difficulty = "Normal";
            info.area = "Park Entrance";
            
            zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo p1 = new zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p1.name = mc.thePlayer != null ? mc.thePlayer.getName() : "Player1";
            p1.goldText = "2,450";
            p1.kills = 52;
            info.players.add(p1);
            
            zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo p2 = new zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p2.name = "Teammate_A";
            p2.goldText = "1,800";
            p2.kills = 38;
            info.players.add(p2);

            zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo p3 = new zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p3.name = "Teammate_B";
            p3.goldText = "950";
            p3.kills = 19;
            info.players.add(p3);

            zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo p4 = new zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p4.name = "Teammate_C";
            p4.goldText = "DEAD";
            p4.kills = 8;
            info.players.add(p4);
        }
        
        int x = zombiesInfoX.getValue();
        int y = zombiesInfoY.getValue();
        int width = getZombiesInfoWidth(isEditMode);
        int height = getZombiesInfoHeight(isEditMode);
        
        long time = System.currentTimeMillis();
        UFontRenderer font = getFontRenderer();
        int fontH = font != null ? font.getHeight() : 9;

        // 1. 顶部色条
        drawHorizontalGradient(x, y, x + width, y + TOP_BAR_HEIGHT, time, 0L, 300L);
        // 2. 卡片底色
        net.minecraft.client.gui.Gui.drawRect(x, y + TOP_BAR_HEIGHT, x + width, y + height, new Color(20, 20, 20, 220).getRGB());
        
        int curHeaderRow = 0;
        if (ziShowRound.getValue() || ziShowDifficulty.getValue()) {
            float rowY = y + TOP_BAR_HEIGHT + PADDING_Y + curHeaderRow * ROW_HEIGHT + (ROW_HEIGHT - fontH) / 2.0f;
            if (ziShowRound.getValue()) {
                String roundLabel = info.round != null ? info.round : "";
                if (roundLabel.startsWith("Round ")) {
                    roundLabel = I18n.get("Round") + " " + roundLabel.replace("Round ", "");
                }
                roundLabel = zomrat.clientother.util.text.TextSanitizer.clean(roundLabel);
                if (font != null) {
                    font.drawString(roundLabel, x + PADDING_X, rowY, -1);
                } else if (mc.fontRendererObj != null) {
                    mc.fontRendererObj.drawStringWithShadow(roundLabel, x + PADDING_X, rowY, -1);
                }
            }
            if (ziShowDifficulty.getValue()) {
                String diffLabel = zomrat.clientother.util.text.TextSanitizer.clean(I18n.get("Diff: ") + I18n.get(info.difficulty != null ? info.difficulty : "Normal"));
                int dW = (font != null) ? font.getStringWidth(diffLabel) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(diffLabel) : 40);
                if (font != null) {
                    font.drawString(diffLabel, x + width - PADDING_X - dW, rowY, -1);
                } else if (mc.fontRendererObj != null) {
                    mc.fontRendererObj.drawStringWithShadow(diffLabel, x + width - PADDING_X - dW, rowY, -1);
                }
            }
            curHeaderRow++;
        }
        
        if (ziShowZombiesLeft.getValue() || ziShowArea.getValue()) {
            float rowY = y + TOP_BAR_HEIGHT + PADDING_Y + curHeaderRow * ROW_HEIGHT + (ROW_HEIGHT - fontH) / 2.0f;
            if (ziShowZombiesLeft.getValue()) {
                boolean isLastMobRemaining = "1".equals(info.zombiesLeft != null ? info.zombiesLeft.trim() : "");
                String saveTag = isLastMobRemaining ? (I18n.isChinese() ? " (留怪)" : " (SAVE)") : "";
                String zombiesLeftLabel = zomrat.clientother.util.text.TextSanitizer.clean(I18n.get("Zombies Left: ") + (info.zombiesLeft != null ? info.zombiesLeft : "0") + saveTag);
                int zombiesLeftColor = isLastMobRemaining ? new Color(255, 170, 0, 255).getRGB() : -1;
                if (font != null) {
                    font.drawString(zombiesLeftLabel, x + PADDING_X, rowY, zombiesLeftColor);
                } else if (mc.fontRendererObj != null) {
                    mc.fontRendererObj.drawStringWithShadow(zombiesLeftLabel, x + PADDING_X, rowY, zombiesLeftColor);
                }
            }
            if (ziShowArea.getValue()) {
                String areaLabel = zomrat.clientother.util.text.TextSanitizer.clean(I18n.get("Area: ") + I18n.get(info.area != null ? info.area : ""));
                int aW = (font != null) ? font.getStringWidth(areaLabel) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(areaLabel) : 40);
                if (font != null) {
                    font.drawString(areaLabel, x + width - PADDING_X - aW, rowY, -1);
                } else if (mc.fontRendererObj != null) {
                    mc.fontRendererObj.drawStringWithShadow(areaLabel, x + width - PADDING_X - aW, rowY, -1);
                }
            }
            curHeaderRow++;
        }
        
        int pBaseY = y + TOP_BAR_HEIGHT + PADDING_Y + curHeaderRow * ROW_HEIGHT;
        if (info.players != null) {
            for (zomrat.clientother.util.ZombiesInfoHelper.PlayerInfo p : info.players) {
                boolean dead = p.goldText.equalsIgnoreCase("DEAD") || p.goldText.equalsIgnoreCase("QUIT") || p.goldText.contains("阵亡") || p.goldText.contains("死亡") || p.goldText.contains("离开");
                boolean isMe = p.name.equalsIgnoreCase(mc.thePlayer != null ? mc.thePlayer.getName() : "");
                
                int nameColor = dead ? new Color(255, 80, 80).getRGB() : (isMe ? new Color(80, 255, 80).getRGB() : -1);
                int goldColor = dead ? new Color(255, 80, 80).getRGB() : new Color(255, 215, 0).getRGB();
                int killsColor = new Color(170, 170, 170).getRGB();
                
                String displayGold = dead ? (p.goldText.equalsIgnoreCase("QUIT") ? I18n.get("QUIT") : I18n.get("DEAD")) : p.goldText;
                displayGold = zomrat.clientother.util.text.TextSanitizer.clean(displayGold);
                
                zomrat.clientother.zombies.api.HypixelZombiesApiHelper.ZombiesPlayerStats zStats =
                        zomrat.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().getCachedStats(p.name);
                if (zStats == null) {
                    zomrat.clientother.zombies.api.HypixelZombiesApiHelper.getInstance().fetchPlayerZombiesStatsAsync(p.name, null);
                }
                String badge = (zStats != null && zStats.wins > 0) ? " [" + zStats.wins + "W]" : "";
                String pName = zomrat.clientother.util.text.TextSanitizer.clean(p.name + badge);

                float pRow1Y = pBaseY + (ROW_HEIGHT - fontH) / 2.0f;
                float pRow2Y = pBaseY + ROW_HEIGHT + (ROW_HEIGHT - fontH) / 2.0f;

                if (font != null) {
                    font.drawString(pName, x + PADDING_X, pRow1Y, nameColor);
                    font.drawString(displayGold, x + PADDING_X, pRow2Y, goldColor);
                    int goldW = font.getStringWidth(displayGold);
                    String kStr = zomrat.clientother.util.text.TextSanitizer.clean(p.kills + " " + I18n.get("Kills"));
                    font.drawString(kStr, x + PADDING_X + goldW + 8, pRow2Y, killsColor);
                } else if (mc.fontRendererObj != null) {
                    mc.fontRendererObj.drawStringWithShadow(pName, x + PADDING_X, pRow1Y, nameColor);
                    mc.fontRendererObj.drawStringWithShadow(displayGold, x + PADDING_X, pRow2Y, goldColor);
                    int goldW = mc.fontRendererObj.getStringWidth(displayGold);
                    String kStr = zomrat.clientother.util.text.TextSanitizer.clean(p.kills + " " + I18n.get("Kills"));
                    mc.fontRendererObj.drawStringWithShadow(kStr, x + PADDING_X + goldW + 8, pRow2Y, killsColor);
                }
                
                // 渲染盔甲
                net.minecraft.entity.player.EntityPlayer playerEntity = null;
                if (isMe) {
                    playerEntity = mc.thePlayer;
                } else if (mc.theWorld != null) {
                    playerEntity = mc.theWorld.getPlayerEntityByName(p.name);
                }
                int armorX = x + width - PADDING_X - 64;
                int armorY = pBaseY + (ROW_HEIGHT * 2 - 16) / 2;
                if (playerEntity != null) {
                    for (int i = 3; i >= 0; i--) {
                        net.minecraft.item.ItemStack stack = playerEntity.getCurrentArmor(i);
                        if (stack != null) {
                            GlStateManager.pushMatrix();
                            GlStateManager.translate(armorX, armorY, 0);
                            GlStateManager.scale(0.85f, 0.85f, 1.0f);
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
                        GlStateManager.translate(armorX, armorY, 0);
                        GlStateManager.scale(0.85f, 0.85f, 1.0f);
                        net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
                        mc.getRenderItem().renderItemIntoGUI(stack, 0, 0);
                        net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
                        GlStateManager.popMatrix();
                        armorX += 16;
                    }
                }
                
                pBaseY += ROW_HEIGHT * 2;
            }
        }
    }

    public String getPowerUpText(boolean isEditMode) {
        String nameStr = "Instant Kill";
        String timeStr = "0:10";
        if (!isEditMode) {
            java.util.List<zomrat.clientother.zombies.data.PowerUpState> activeList = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData().activePowerUps;
            if (!activeList.isEmpty()) {
                zomrat.clientother.zombies.data.PowerUpState pu = activeList.get(0);
                nameStr = pu.displayName;
                timeStr = pu.getFormattedTime();
            }
        }
        String text = "";
        if (puShowName.getValue() && !nameStr.isEmpty()) text += I18n.get(nameStr);
        if (puShowTime.getValue() && !timeStr.isEmpty()) text += (text.isEmpty() ? "" : " ") + timeStr;
        if (text.isEmpty()) text = I18n.get("Power-Up");
        return zomrat.clientother.util.text.TextSanitizer.clean(text);
    }

    public int getPowerUpWidth(boolean isEditMode) {
        UFontRenderer font = getFontRenderer();
        String text = getPowerUpText(isEditMode);
        int textW = (font != null) ? font.getStringWidth(text) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(text) : 60);
        return textW + 12;
    }

    public int getPowerUpHeight() {
        return 20;
    }

    public void drawPowerUpIndicator(boolean isEditMode) {
        java.util.List<zomrat.clientother.zombies.data.PowerUpState> activeList = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData().activePowerUps;
        boolean hasPowerUp = isEditMode || (!activeList.isEmpty() && !activeList.get(0).isExpired());

        powerUpAnim.update();
        powerUpAnim.setVisible(hasPowerUp, isEditMode || !hudAnimations.getValue());
        if (powerUpAnim.isCompletelyHidden()) return;

        float alpha = powerUpAnim.getValue();
        float x = powerUpX.getValue();
        float y = powerUpY.getValue();
        int height = getPowerUpHeight();
        int width = getPowerUpWidth(isEditMode);

        int currentBgHeight = (int)(height * alpha);

        float progress = 1.0f;
        if (!isEditMode && !activeList.isEmpty()) {
            zomrat.clientother.zombies.data.PowerUpState pu = activeList.get(0);
            progress = pu.getProgress();
        }

        String text = getPowerUpText(isEditMode);
        long time = System.currentTimeMillis();
        int textRgba = new Color(255, 255, 255, (int)(255 * alpha)).getRGB();

        UFontRenderer font = getFontRenderer();
        int fontH = (font != null ? font.getHeight() : 9);
        float textY = y + (height - fontH) / 2.0f;

        // 1. 顶部色条向上偏移一个色块
        drawHorizontalGradient((int)x, (int)y - TOP_BAR_HEIGHT, (int)(x + width), (int)y, time, 0L, 300L);

        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + width), (int)y + currentBgHeight, new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            // 底部进度条 (若有持续时间)
            if (progress > 0.0f && progress <= 1.0f) {
                int progWidth = (int)(width * progress);
                int themeColor = ClientTheme.getInstance().getColor(time, 0);
                net.minecraft.client.gui.Gui.drawRect((int)x, (int)(y + height - 2), (int)(x + progWidth), (int)(y + height), themeColor);
            }

            if (font != null) {
                font.drawString(text, x + 6, (int)textY, textRgba);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(text, x + 6, textY, textRgba);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    // ==========================================
    // Spawn Times Indicator
    // ==========================================

    public int getSpawnTimesWidth(boolean isEditMode) {
        UFontRenderer font = getFontRenderer();
        String header = I18n.get("Spawn Times");
        int maxW = (font != null) ? font.getStringWidth(header) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(header) : 60);
        
        zomrat.clientother.zombies.data.ZombiesHudData data = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        int round = isEditMode ? 5 : data.currentRound;
        int[] waves = isEditMode ? new int[]{10, 22, 37} : zomrat.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getCurrentWaves(data.map, round);
        if (waves != null) {
            for (int i = 0; i < waves.length; i++) {
                int sec = waves[i];
                String timeFormatted = String.format("%02d:%02d (%ds)", sec / 60, sec % 60, 99);
                String waveLine = "➤ W" + (i + 1) + "  " + timeFormatted;
                int lineW = (font != null) ? font.getStringWidth(waveLine) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(waveLine) : 60);
                if (lineW > maxW) maxW = lineW;
            }
        }
        return maxW + PADDING_X * 2;
    }

    public int getSpawnTimesHeight(boolean isEditMode) {
        zomrat.clientother.zombies.data.ZombiesHudData data = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        int round = isEditMode ? 5 : data.currentRound;
        int[] waves = isEditMode ? new int[]{10, 22, 37} : zomrat.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getCurrentWaves(data.map, round);
        int waveCount = (waves != null && waves.length > 0) ? waves.length : 3;
        return TOP_BAR_HEIGHT + PADDING_Y * 2 + (1 + waveCount) * ROW_HEIGHT;
    }

    public void drawSpawnTimesIndicator(boolean isEditMode) {
        zomrat.clientother.zombies.data.ZombiesHudData data = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || (data.inZombiesGame && data.currentRound > 0);

        spawnTimesAnim.update();
        spawnTimesAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (spawnTimesAnim.isCompletelyHidden()) return;

        float alpha = spawnTimesAnim.getValue();
        int width = getSpawnTimesWidth(isEditMode);
        int height = getSpawnTimesHeight(isEditMode);

        float x = spawnTimesX.getValue();
        float y = spawnTimesY.getValue();

        long time = System.currentTimeMillis();
        int currentBgHeight = (int)((height - TOP_BAR_HEIGHT) * alpha);

        // 1. 顶部色条
        drawHorizontalGradient((int)x, (int)y, (int)(x + width), (int)(y + TOP_BAR_HEIGHT), time, 0L, 300L);

        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)(y + TOP_BAR_HEIGHT), (int)(x + width), (int)(y + TOP_BAR_HEIGHT + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + TOP_BAR_HEIGHT, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            UFontRenderer font = getFontRenderer();
            int fontH = font != null ? font.getHeight() : 9;

            // 标题: 波次刷新时间 (Spawn Times)
            String header = I18n.get("Spawn Times");
            int headerColor = new Color(220, 220, 220, (int)(255 * alpha)).getRGB();
            float headerY = y + TOP_BAR_HEIGHT + PADDING_Y + (ROW_HEIGHT - fontH) / 2.0f;
            if (font != null) {
                font.drawString(header, x + PADDING_X, headerY, headerColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(header, x + PADDING_X, headerY, headerColor);
            }

            int round = isEditMode ? 5 : data.currentRound;
            int[] waves = isEditMode ? new int[]{10, 22, 37} : zomrat.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getCurrentWaves(data.map, round);
            float elapsed = isEditMode ? 14.5f : zomrat.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getElapsedSeconds();
            int nextWaveIdx = isEditMode ? 1 : zomrat.clientother.zombies.spawntimes.SpawnTimesTracker.getInstance().getNextWaveIndex(waves);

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
                    float rowY = y + TOP_BAR_HEIGHT + PADDING_Y + (1 + i) * ROW_HEIGHT + (ROW_HEIGHT - fontH) / 2.0f;

                    if (font != null) {
                        font.drawString(waveLine, x + PADDING_X, rowY, rowColor);
                    } else if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawStringWithShadow(waveLine, x + PADDING_X, rowY, rowColor);
                    }
                }
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    // ==========================================
    // DPS Counter Indicator
    // ==========================================

    public String getDPSText(boolean isEditMode) {
        float liveDPS = isEditMode ? 245.8f : zomrat.clientother.zombies.features.DPSCounter.getInstance().getLiveDPS();
        return (I18n.isChinese() ? "秒伤: " : "DPS: ") + String.format("%.1f", liveDPS);
    }

    public int getDPSWidth(boolean isEditMode) {
        UFontRenderer font = getFontRenderer();
        String text = getDPSText(isEditMode);
        int textW = (font != null) ? font.getStringWidth(text) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(text) : 60);
        return textW + 12;
    }

    public int getDPSHeight() {
        return 20;
    }

    public void drawDPSIndicator(boolean isEditMode) {
        zomrat.clientother.zombies.data.ZombiesHudData data = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || data.inZombiesGame;

        dpsAnim.update();
        dpsAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (dpsAnim.isCompletelyHidden()) return;

        float alpha = dpsAnim.getValue();
        int width = getDPSWidth(isEditMode);
        int height = getDPSHeight();

        float x = dpsX.getValue();
        float y = dpsY.getValue();

        long time = System.currentTimeMillis();
        int currentBgHeight = (int)(height * alpha);

        // 1. 顶部色条向上偏移一个色块
        drawHorizontalGradient((int)x, (int)y - TOP_BAR_HEIGHT, (int)(x + width), (int)y, time, 0L, 300L);

        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + width), (int)y + currentBgHeight, new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            UFontRenderer font = getFontRenderer();
            int fontH = font != null ? font.getHeight() : 9;
            String label = getDPSText(isEditMode);
            int textColor = new Color(240, 240, 240, (int)(255 * alpha)).getRGB();
            float textY = y + (height - fontH) / 2.0f;

            if (font != null) {
                font.drawString(label, x + 6, textY, textColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(label, x + 6, textY, textColor);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    // ==========================================
    // Alien Spawn Order Indicator
    // ==========================================

    public String getAlienSpawnOrderText(boolean isEditMode) {
        if (isEditMode) {
            return I18n.isChinese() ? "傀儡 ➔ 恶魂 ➔ 烈焰 ➔ 巨人" : "Golem ➔ Ghast ➔ Blaze ➔ Giant";
        }
        java.util.List<zomrat.clientother.zombies.features.AlienSpawnOrderTracker.EliteMobType> list = zomrat.clientother.zombies.features.AlienSpawnOrderTracker.getInstance().getCurrentOrder();
        if (list.isEmpty()) {
            return I18n.isChinese() ? "等待生成..." : "Waiting...";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(" ➔ ");
            sb.append(list.get(i).getDisplayName());
        }
        return sb.toString();
    }

    public int getAlienSpawnOrderWidth(boolean isEditMode) {
        UFontRenderer font = getFontRenderer();
        String header = I18n.isChinese() ? "外星刷新队列" : "Spawn Order";
        String queueText = getAlienSpawnOrderText(isEditMode);
        int hW = (font != null) ? font.getStringWidth(header) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(header) : 60);
        int qW = (font != null) ? font.getStringWidth(queueText) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(queueText) : 80);
        return Math.max(hW, qW) + PADDING_X * 2;
    }

    public int getAlienSpawnOrderHeight(boolean isEditMode) {
        return TOP_BAR_HEIGHT + PADDING_Y * 2 + 2 * ROW_HEIGHT;
    }

    public void drawAlienSpawnOrderIndicator(boolean isEditMode) {
        zomrat.clientother.zombies.data.ZombiesHudData data = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || (data.inZombiesGame && data.map == zomrat.clientother.zombies.data.ZombiesMap.ALIEN_ZOMRAT);

        alienSpawnOrderAnim.update();
        alienSpawnOrderAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (alienSpawnOrderAnim.isCompletelyHidden()) return;

        float alpha = alienSpawnOrderAnim.getValue();
        int width = getAlienSpawnOrderWidth(isEditMode);
        int height = getAlienSpawnOrderHeight(isEditMode);

        float x = alienSpawnOrderX.getValue();
        float y = alienSpawnOrderY.getValue();

        long time = System.currentTimeMillis();
        int currentBgHeight = (int)((height - TOP_BAR_HEIGHT) * alpha);

        // 1. 顶部色条
        drawHorizontalGradient((int)x, (int)y, (int)(x + width), (int)(y + TOP_BAR_HEIGHT), time, 0L, 300L);

        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)(y + TOP_BAR_HEIGHT), (int)(x + width), (int)(y + TOP_BAR_HEIGHT + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + TOP_BAR_HEIGHT, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            UFontRenderer font = getFontRenderer();
            int fontH = font != null ? font.getHeight() : 9;

            // 标题
            String header = I18n.isChinese() ? "外星刷新队列" : "Spawn Order";
            int headerColor = new Color(220, 220, 220, (int)(255 * alpha)).getRGB();
            float headerY = y + TOP_BAR_HEIGHT + PADDING_Y + (ROW_HEIGHT - fontH) / 2.0f;
            if (font != null) {
                font.drawString(header, x + PADDING_X, headerY, headerColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(header, x + PADDING_X, headerY, headerColor);
            }

            // 队列内容
            String queueText = getAlienSpawnOrderText(isEditMode);
            int contentColor = new Color(245, 245, 245, (int)(255 * alpha)).getRGB();
            float queueY = y + TOP_BAR_HEIGHT + PADDING_Y + ROW_HEIGHT + (ROW_HEIGHT - fontH) / 2.0f;
            if (font != null) {
                font.drawString(queueText, x + PADDING_X, queueY, contentColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(queueText, x + PADDING_X, queueY, contentColor);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }

    // ==========================================
    // Speedrun Timer Indicator
    // ==========================================

    public int getSpeedrunTimerWidth(boolean isEditMode) {
        UFontRenderer font = getFontRenderer();
        String header = I18n.isChinese() ? "速通计时" : "Speedrun Timer";
        String timeText = isEditMode ? "14:32.8" : zomrat.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().getFormattedCurrentTime();
        String deltaText = isEditMode ? " [-14.2s]" : (" " + zomrat.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().getCurrentPbDeltaText()).trim();
        String fullTime = timeText + (deltaText.isEmpty() ? "" : " " + deltaText);
        
        int hW = (font != null) ? font.getStringWidth(header) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(header) : 60);
        int tW = (font != null) ? font.getStringWidth(fullTime) : (mc.fontRendererObj != null ? mc.fontRendererObj.getStringWidth(fullTime) : 70);
        return Math.max(hW, tW) + PADDING_X * 2;
    }

    public int getSpeedrunTimerHeight(boolean isEditMode) {
        return TOP_BAR_HEIGHT + PADDING_Y * 2 + 2 * ROW_HEIGHT;
    }

    public void drawSpeedrunTimerIndicator(boolean isEditMode) {
        zomrat.clientother.zombies.data.ZombiesHudData data = zomrat.clientother.zombies.engine.ZombiesDetectionEngine.getInstance().getHudData();
        boolean active = isEditMode || data.inZombiesGame;

        speedrunTimerAnim.update();
        speedrunTimerAnim.setVisible(active, isEditMode || !hudAnimations.getValue());
        if (speedrunTimerAnim.isCompletelyHidden()) return;

        float alpha = speedrunTimerAnim.getValue();
        int width = getSpeedrunTimerWidth(isEditMode);
        int height = getSpeedrunTimerHeight(isEditMode);

        float x = speedrunTimerX.getValue();
        float y = speedrunTimerY.getValue();

        long time = System.currentTimeMillis();
        int currentBgHeight = (int)((height - TOP_BAR_HEIGHT) * alpha);

        // 1. 顶部色条
        drawHorizontalGradient((int)x, (int)y, (int)(x + width), (int)(y + TOP_BAR_HEIGHT), time, 0L, 300L);

        if (currentBgHeight > 0) {
            // 2. 卡片底色
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)(y + TOP_BAR_HEIGHT), (int)(x + width), (int)(y + TOP_BAR_HEIGHT + currentBgHeight), new Color(20, 20, 20, (int)(220 * alpha)).getRGB());

            org.lwjgl.opengl.GL11.glPushMatrix();
            doScissorBox(x, y + TOP_BAR_HEIGHT, width, currentBgHeight);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            UFontRenderer font = getFontRenderer();
            int fontH = font != null ? font.getHeight() : 9;

            // 标题: 速通计时 (Speedrun)
            String header = I18n.isChinese() ? "速通计时" : "Speedrun Timer";
            int headerColor = new Color(220, 220, 220, (int)(255 * alpha)).getRGB();
            float headerY = y + TOP_BAR_HEIGHT + PADDING_Y + (ROW_HEIGHT - fontH) / 2.0f;
            if (font != null) {
                font.drawString(header, x + PADDING_X, headerY, headerColor);
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(header, x + PADDING_X, headerY, headerColor);
            }

            // 时间显示
            String timeText = isEditMode ? "14:32.8" : zomrat.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().getFormattedCurrentTime();
            String deltaText = isEditMode ? " [-14.2s]" : (" " + zomrat.clientother.zombies.speedrun.SpeedrunTimerTracker.getInstance().getCurrentPbDeltaText()).trim();
            int timeColor = new Color(16, 185, 129, (int)(255 * alpha)).getRGB(); // 翡翠绿
            float timeY = y + TOP_BAR_HEIGHT + PADDING_Y + ROW_HEIGHT + (ROW_HEIGHT - fontH) / 2.0f;

            if (font != null) {
                font.drawString(timeText, x + PADDING_X, timeY, timeColor);
                if (deltaText != null && !deltaText.isEmpty()) {
                    float timeWidth = font.getStringWidth(timeText);
                    font.drawString(deltaText, x + PADDING_X + timeWidth + 4, timeY, new Color(255, 255, 255, (int)(255 * alpha)).getRGB());
                }
            } else if (mc.fontRendererObj != null) {
                mc.fontRendererObj.drawStringWithShadow(timeText + " " + deltaText, x + PADDING_X, timeY, timeColor);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
}
