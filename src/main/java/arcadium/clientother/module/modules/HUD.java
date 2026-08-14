package arcadium.clientother.module.modules;

import arcadium.Arcadium;
import arcadium.clientmisc.event.EventTarget;
import arcadium.clientmisc.event.impl.PacketEvent;
import arcadium.clientmisc.event.impl.Render2DEvent;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.properties.BooleanProperty;
import arcadium.clientother.property.properties.IntProperty;
import arcadium.clientother.util.render.Animation;
import arcadium.clientother.util.text.I18n;
import arcadium.clientother.zombies.data.IndicatorTarget;
import arcadium.clientother.zombies.data.IndicatorType;
import arcadium.clientother.zombies.data.ThreatLevel;
import arcadium.clientother.zombies.engine.ZombiesDetectionEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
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

    // Threat / Boss Indicator Properties
    public final BooleanProperty tiShowName = new BooleanProperty("Threat Name", true, () -> false);
    public final BooleanProperty tiShowThreatLevel = new BooleanProperty("Threat Level", true, () -> false);
    public final BooleanProperty tiShowDistance = new BooleanProperty("Threat Distance", true, () -> false);
    public final BooleanProperty tiShowDirection = new BooleanProperty("Threat Direction", true, () -> false);
    public final BooleanProperty tiShowHPText = new BooleanProperty("Threat HP Text", true, () -> false);
    public final BooleanProperty tiShowHPBar = new BooleanProperty("Threat HP Bar", true, () -> false);

    public final BooleanProperty showGold = new BooleanProperty("Gold Indicator", true);
    public final BooleanProperty showZombiesInfo = new BooleanProperty("Zombies Info", true);
    public final BooleanProperty showTargetHUD = new BooleanProperty("TargetHUD", true);
    public final BooleanProperty showWatermark = new BooleanProperty("Watermark", true);
    public final BooleanProperty showPowerUp = new BooleanProperty("Power-Up Indicator", true);
    public final BooleanProperty showThreatIndicator = new BooleanProperty("Threat Indicator", true);
    
    // Position Properties (Hidden from ClickGui)
    public final IntProperty rageX = new IntProperty("Rage X", 10, -4000, 4000, () -> false);
    public final IntProperty rageY = new IntProperty("Rage Y", 10, -4000, 4000, () -> false);
    public final IntProperty goldX = new IntProperty("Gold X", -1, -4000, 4000, () -> false); // -1 = center
    public final IntProperty goldY = new IntProperty("Gold Y", -1, -4000, 4000, () -> false);
    public final IntProperty zombiesInfoX = new IntProperty("Zombies Info X", 10, -4000, 4000, () -> false);
    public final IntProperty zombiesInfoY = new IntProperty("Zombies Info Y", 100, -4000, 4000, () -> false);
    public final IntProperty targetHUDX = new IntProperty("TargetHUD X", 150, -4000, 4000, () -> false);
    public final IntProperty targetHUDY = new IntProperty("TargetHUD Y", 150, -4000, 4000, () -> false);
    public final IntProperty watermarkX = new IntProperty("Watermark X", 5, 0, 4000, () -> false);
    public final IntProperty watermarkY = new IntProperty("Watermark Y", 5, 0, 4000, () -> false);
    public final IntProperty powerUpX = new IntProperty("Power-Up X", 300, -4000, 4000, () -> false);
    public final IntProperty powerUpY = new IntProperty("Power-Up Y", 100, -4000, 4000, () -> false);
    public final IntProperty threatIndicatorX = new IntProperty("Threat X", -1, -4000, 4000, () -> false); // -1 = center top
    public final IntProperty threatIndicatorY = new IntProperty("Threat Y", -1, -4000, 4000, () -> false); // -1 = 20
    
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
    private HudAnimState threatAnim = new HudAnimState();
    private String currentPowerUpName = "";
    private String currentPowerUpTime = "";
    private IndicatorTarget lastThreatTarget = null;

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
                    currentHitGold += Integer.parseInt(m.group(1));
                    matched = true;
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
                    this.lastAttackTimer.reset();
                    this.lastTarget = (net.minecraft.entity.EntityLivingBase) entity;
                }
            }
        }
    }

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        if (!isEnabled() || mc.gameSettings.showDebugInfo) return;
        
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

        if (showThreatIndicator.getValue()) {
            drawThreatIndicator(isDebug);
        } else {
            threatAnim.setVisible(false, true);
        }
    }
    
    // --- TargetHUD Render Logic ---
    private net.minecraft.entity.EntityLivingBase resolveTarget() {
        Rage rage = (Rage) Arcadium.moduleManager.getModule(Rage.class);
        if (rage != null && rage.isEnabled() && arcadium.clientother.util.TeamUtil.isEntityLoaded(rage.getTarget())) {
            return rage.getTarget();
        } else if (!this.lastAttackTimer.hasTimeElapsed(1500L) && arcadium.clientother.util.TeamUtil.isEntityLoaded(this.lastTarget)) {
            return this.lastTarget;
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
        
        float health = targetToRender.getHealth();
        float maxHealth = targetToRender.getMaxHealth();
        float healthRatio = Math.min(Math.max(health / maxHealth, 0.0f), 1.0f);
        
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect((int)(x + width - 2), (int)y, (int)(x + width), (int)(y + height), lineRgba);
            
            int currentBgWidth = (int)((width - 2) * bgProgress);
            int bgStartX = (int)(x + width - 2) - currentBgWidth;
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(bgStartX, (int)y, (int)(x + width - 2), (int)(y + height), new Color(20, 20, 20, 240).getRGB());
                
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(bgStartX, y, currentBgWidth, height);
                
                String name = targetToRender.getName();
                if (thShowName.getValue()) {
                    getFontRenderer().drawString(name, (int)(x + width - 10 - getFontRenderer().getStringWidth(name)), (int)y + 5, textRgba);
                }
                
                if (thShowHPBar.getValue()) {
                    net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 20, (int)(x + width - 10), (int)(y + 25), new Color(40, 40, 40, (int)(200 * textAlpha)).getRGB());
                    net.minecraft.client.gui.Gui.drawRect((int)(x + width - 10 - (width - 20) * healthRatio), (int)y + 20, (int)(x + width - 10), (int)(y + 25), hpThemeRgba);
                }
                
                if (thShowHPText.getValue()) {
                    String hpText = String.format("%.1f \u2764", health / 2.0f);
                    getFontRenderer().drawString(hpText, (int)x + 10, (int)y + 5, hpThemeRgba);
                }
                
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        } else {
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + 2), (int)(y + height), lineRgba);
            
            int currentBgWidth = (int)((width - 2) * bgProgress);
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect((int)x + 2, (int)y, (int)(x + 2) + currentBgWidth, (int)(y + height), new Color(20, 20, 20, 240).getRGB());
                
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(x + 2, y, currentBgWidth, height);
                
                if (thShowName.getValue()) {
                    getFontRenderer().drawString(targetToRender.getName(), (int)x + 10, (int)y + 5, textRgba);
                }
                
                if (thShowHPBar.getValue()) {
                    net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 20, (int)(x + width - 10), (int)(y + 25), new Color(40, 40, 40, (int)(200 * textAlpha)).getRGB());
                    net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 20, (int)(x + 10 + (width - 20) * healthRatio), (int)(y + 25), hpThemeRgba);
                }
                
                if (thShowHPText.getValue()) {
                    String hpText = String.format("%.1f \u2764", health / 2.0f);
                    getFontRenderer().drawString(hpText, (int)(x + width - 10 - getFontRenderer().getStringWidth(hpText)), (int)y + 5, hpThemeRgba);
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
        if (arcadium.clientmisc.auth.WebClient.isLoggedIn) {
            String role = arcadium.clientmisc.auth.WebClient.currentRole != null && !arcadium.clientmisc.auth.WebClient.currentRole.isEmpty() ? arcadium.clientmisc.auth.WebClient.currentRole : "User";
            if (wmShowUsername.getValue()) base += " | " + arcadium.clientmisc.auth.WebClient.currentUsername + " | UID: " + arcadium.clientmisc.auth.WebClient.currentUid;
            if (wmShowRole.getValue()) base += " | " + I18n.get(role);
        }
        return base;
    }

    public void drawWatermark(boolean isEditMode) {
        String text = getWatermarkText();
        
        int x = watermarkX.getValue();
        int y = watermarkY.getValue();
        int width = getWatermarkWidth();
        int height = 18;

        // ClickGui style background
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(20, 20, 20, 200).getRGB());
        
        // Top edge highlight like ClickGui
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + 2, themeColor);
        
        int textX = x + 6;
        if (wmShowLogo.getValue()) {
            if (Arcadium.fontManager != null && Arcadium.fontManager.getIconFont(18) != null) {
                Arcadium.fontManager.getIconFont(18).drawString("\uf17b", textX, y + 5, themeColor);
                textX += Arcadium.fontManager.getIconFont(18).getStringWidth("\uf17b") + 5;
            }
        }
        
        getFontRenderer().drawString(text, textX, y + 6, -1);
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
        
        int x = rageX.getValue();
        int y = rageY.getValue();
        int width = getRageWidth();
        int height = 22;
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isRight = x > (sr.getScaledWidth() / 2f);
        
        float lineAlpha = rbAnim.getSubProgress(0.0f, 0.4f);
        float bgProgress = rbAnim.getSubProgress(0.3f, 1.0f);
        float textAlpha = rbAnim.getSubProgress(0.5f, 1.0f);
        
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;
        int lineRgba = new Color(r, g, b, (int)(255 * lineAlpha)).getRGB();
        int textRgba = new Color(255, 255, 255, (int)(255 * textAlpha)).getRGB();
        
        int textY = y + 6;
        
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect(x + width - 2, y, x + width, y + height, lineRgba);
            int currentBgWidth = (int)((width - 2) * bgProgress);
            int bgStartX = x + width - 2 - currentBgWidth;
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(bgStartX, y, x + width - 2, y + height, new Color(20, 20, 20, 240).getRGB());
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(bgStartX, y, currentBgWidth, height);
                getFontRenderer().drawString(rbText, x + width - 10 - getFontRenderer().getStringWidth(rbText), textY, rbOn ? textRgba : new Color(170, 170, 170, (int)(255 * textAlpha)).getRGB());
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 2, y + height, lineRgba);
            int currentBgWidth = (int)((width - 2) * bgProgress);
            
            if (currentBgWidth > 0) {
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
        int height = 25;
        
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
        
        String text = "+" + (isEditMode ? 10 : lastGold) + (goldShowText.getValue() ? " " + I18n.get("Gold") : "");
        int textY = gy + 8;
        
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect(gx + width - 2, gy, gx + width, gy + height, lineRgba);
            int currentBgWidth = (int)((width - 2) * bgProgress);
            int bgStartX = gx + width - 2 - currentBgWidth;
            
            if (currentBgWidth > 0) {
                net.minecraft.client.gui.Gui.drawRect(bgStartX, gy, gx + width - 2, gy + height, new Color(20, 20, 20, 240).getRGB());
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                doScissorBox(bgStartX, gy, currentBgWidth, height);
                getFontRenderer().drawString(text, gx + width - 10 - getFontRenderer().getStringWidth(text), textY, textRgba);
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            }
        } else {
            net.minecraft.client.gui.Gui.drawRect(gx, gy, gx + 2, gy + height, lineRgba);
            int currentBgWidth = (int)((width - 2) * bgProgress);
            
            if (currentBgWidth > 0) {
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
            h += 2 * 35;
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
            info.round = "Round 7";
            info.zombiesLeft = "2";
            info.difficulty = "Normal";
            info.area = "Park Entrance";
            
            arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo p1 = new arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p1.name = mc.thePlayer != null ? mc.thePlayer.getName() : "Player1";
            p1.goldText = "1,111";
            p1.kills = 37;
            info.players.add(p1);
            
            arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo p2 = new arcadium.clientother.util.ZombiesInfoHelper.PlayerInfo();
            p2.name = "Player2";
            p2.goldText = "DEAD";
            p2.kills = 12;
            info.players.add(p2);
        }
        
        int x = zombiesInfoX.getValue();
        int y = zombiesInfoY.getValue();
        
        int width = 250;
        int height = 45 + info.players.size() * 35 + 5;
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isRight = x > (sr.getScaledWidth() / 2f);
        
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(20, 20, 20, 200).getRGB());
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        
        int row1Y = 10;
        int row2Y = 25;
        if (!ziShowRound.getValue() && !ziShowDifficulty.getValue()) {
            row2Y = 10;
        }
        
        String roundLabel = info.round;
        if (roundLabel.startsWith("Round ")) {
            roundLabel = I18n.get("Round") + " " + roundLabel.replace("Round ", "");
        }
        String zombiesLeftLabel = I18n.get("Zombies Left: ") + info.zombiesLeft;
        String diffLabel = I18n.get("Diff: ") + I18n.get(info.difficulty);
        String areaLabel = I18n.get("Area: ") + I18n.get(info.area);

        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect(x + width - 2, y, x + width, y + height, themeColor);
            
            if (ziShowRound.getValue()) {
                getFontRenderer().drawString(roundLabel, x + width - 10 - getFontRenderer().getStringWidth(roundLabel), y + row1Y, -1);
            }
            if (ziShowZombiesLeft.getValue()) {
                getFontRenderer().drawString(zombiesLeftLabel, x + width - 10 - getFontRenderer().getStringWidth(zombiesLeftLabel), y + row2Y, -1);
            }
            
            if (ziShowDifficulty.getValue()) {
                getFontRenderer().drawString(diffLabel, x + 10, y + row1Y, -1);
            }
            if (ziShowArea.getValue()) {
                getFontRenderer().drawString(areaLabel, x + 10, y + row2Y, -1);
            }
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 2, y + height, themeColor);
            
            if (ziShowRound.getValue()) {
                getFontRenderer().drawString(roundLabel, x + 10, y + row1Y, -1);
            }
            if (ziShowZombiesLeft.getValue()) {
                getFontRenderer().drawString(zombiesLeftLabel, x + 10, y + row2Y, -1);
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

            if (isRight) {
                getFontRenderer().drawString(p.name, x + width - 10 - getFontRenderer().getStringWidth(p.name), currentY, nameColor);
                getFontRenderer().drawString(displayGold, x + width - 10 - getFontRenderer().getStringWidth(displayGold), currentY + 15, goldColor);
                String kStr = p.kills + " " + I18n.get("Kills");
                getFontRenderer().drawString(kStr, x + width - 70 - getFontRenderer().getStringWidth(kStr), currentY + 15, killsColor);
            } else {
                getFontRenderer().drawString(p.name, x + 10, currentY, nameColor);
                getFontRenderer().drawString(displayGold, x + 10, currentY + 15, goldColor);
                getFontRenderer().drawString(p.kills + " " + I18n.get("Kills"), x + 70, currentY + 15, killsColor);
            }
            
            net.minecraft.entity.player.EntityPlayer playerEntity = isMe ? mc.thePlayer : (mc.theWorld != null ? mc.theWorld.getPlayerEntityByName(p.name) : null);
            if (playerEntity != null) {
                int armorX = isRight ? x + 10 : x + 130;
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
        String name = currentPowerUpName;
        String time = currentPowerUpTime;
        if (isEditMode) {
            name = "Insta-Kill";
            time = "0:10";
        }
        String text = "";
        if (puShowName.getValue() && !name.isEmpty()) text += I18n.get(name);
        if (puShowTime.getValue() && !time.isEmpty()) text += (text.isEmpty() ? "" : " ") + time;
        if (text.isEmpty()) text = I18n.get("Power-Up");
        int txtW = getFontRenderer() != null ? getFontRenderer().getStringWidth(text) : mc.fontRendererObj.getStringWidth(text);
        return txtW + 20;
    }

    public void drawPowerUpIndicator(boolean isEditMode) {
        String rawBossName = "";
        int bossTime = 0;
        if (net.minecraft.entity.boss.BossStatus.bossName != null && net.minecraft.entity.boss.BossStatus.statusBarTime > 0) {
            rawBossName = net.minecraft.entity.boss.BossStatus.bossName;
            bossTime = net.minecraft.entity.boss.BossStatus.statusBarTime;
        }
        
        boolean hasPowerUp = false;
        String nameStr = "";
        String timeStr = "";
        
        if (isEditMode) {
            hasPowerUp = true;
            nameStr = "Insta-Kill";
            timeStr = "0:10";
        } else if (!rawBossName.isEmpty()) {
            String unformatted = net.minecraft.util.StringUtils.stripControlCodes(rawBossName);
            if (unformatted.contains("0:") || unformatted.contains("Insta-Kill") || unformatted.contains("Double Gold") || unformatted.contains("Shopping Spree") || unformatted.contains("Max Ammo") || unformatted.contains("Carpenter") || unformatted.contains("Bonus gold")
                    || unformatted.contains("瞬杀") || unformatted.contains("双倍") || unformatted.contains("满弹药") || unformatted.contains("木匠")) {
                hasPowerUp = true;
                String[] parts = unformatted.split("[:\\-]", 2);
                if (parts.length == 2 && parts[1].trim().startsWith("0:")) {
                    nameStr = parts[0].trim();
                    timeStr = parts[1].trim();
                } else {
                    nameStr = unformatted;
                }
            }
        }
        
        if (hasPowerUp) {
            currentPowerUpName = nameStr;
            currentPowerUpTime = timeStr;
        }
        
        powerUpAnim.update();
        powerUpAnim.setVisible(hasPowerUp, !hudAnimations.getValue());
        if (powerUpAnim.isCompletelyHidden()) return;
        
        float alpha = powerUpAnim.getValue();
        float x = powerUpX.getValue();
        float y = powerUpY.getValue();
        float height = 22;
        float width = getPowerUpWidth(isEditMode);
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isLeftAligned = (x + width / 2) < (sr.getScaledWidth() / 2);
        
        float currentBgWidth = width * alpha;
        
        String text = "";
        if (puShowName.getValue() && !currentPowerUpName.isEmpty()) text += I18n.get(currentPowerUpName);
        if (puShowTime.getValue() && !currentPowerUpTime.isEmpty()) text += (text.isEmpty() ? "" : " ") + currentPowerUpTime;
        if (text.isEmpty()) text = I18n.get("Power-Up");
        
        int textRgba = new Color(255, 255, 255, (int)(255 * alpha)).getRGB();
        int lineRgba = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        Color c = new Color(lineRgba);
        lineRgba = new Color(c.getRed(), c.getGreen(), c.getBlue(), (int)(255 * alpha)).getRGB();
        
        float textY = y + (height - (getFontRenderer() != null ? 18 : 8)) / 2;
        
        if (isLeftAligned) {
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + 2), (int)(y + height), lineRgba);
            if (alpha > 0.05f) {
                net.minecraft.client.gui.Gui.drawRect((int)x + 2, (int)y, (int)(x + 2 + currentBgWidth), (int)(y + height), new Color(20, 20, 20, (int)(240 * alpha)).getRGB());
                
                org.lwjgl.opengl.GL11.glPushMatrix();
                doScissorBox(x + 2, y, currentBgWidth, height);
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                
                float textX = x + 10;
                
                if (getFontRenderer() != null) {
                    getFontRenderer().drawString(text, (int)textX, (int)textY, textRgba);
                } else {
                    mc.fontRendererObj.drawStringWithShadow(text, textX, textY + 4, textRgba);
                }
                
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                org.lwjgl.opengl.GL11.glPopMatrix();
            }
        } else {
            net.minecraft.client.gui.Gui.drawRect((int)(x + width - 2), (int)y, (int)(x + width), (int)(y + height), lineRgba);
            if (alpha > 0.05f) {
                float bgStartX = (x + width - 2) - currentBgWidth;
                net.minecraft.client.gui.Gui.drawRect((int)bgStartX, (int)y, (int)(x + width - 2), (int)(y + height), new Color(20, 20, 20, (int)(240 * alpha)).getRGB());
                
                org.lwjgl.opengl.GL11.glPushMatrix();
                doScissorBox(bgStartX, y, currentBgWidth, height);
                org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                
                int txtW = getFontRenderer() != null ? getFontRenderer().getStringWidth(text) : mc.fontRendererObj.getStringWidth(text);
                float textX = x + width - 10 - txtW;
                
                if (getFontRenderer() != null) {
                    getFontRenderer().drawString(text, (int)textX, (int)textY, textRgba);
                } else {
                    mc.fontRendererObj.drawStringWithShadow(text, textX, textY + 4, textRgba);
                }
                
                org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
                org.lwjgl.opengl.GL11.glPopMatrix();
            }
        }
    }

    // ==========================================
    // Boss / High Threat Indicator
    // ==========================================

    private IndicatorTarget resolveThreatTarget() {
        IndicatorTarget primary = ZombiesDetectionEngine.getInstance().getPrimaryTarget();
        if (primary != null) {
            // 只要威胁等级大于等于 HIGH，或者属于 Boss / Mini-Boss
            if (primary.threat.getPriority() >= ThreatLevel.HIGH.getPriority() || primary.type == IndicatorType.BOSS || primary.type == IndicatorType.MINI_BOSS) {
                return primary;
            }
        }
        return null;
    }

    public int getThreatIndicatorWidth(boolean isEditMode) {
        IndicatorTarget target = isEditMode ? getDummyThreatTarget() : (lastThreatTarget != null ? lastThreatTarget : getDummyThreatTarget());
        String name = target.displayName;
        int baseWidth = 180;
        if (getFontRenderer() != null) {
            int nameW = getFontRenderer().getStringWidth(name);
            baseWidth = Math.max(baseWidth, nameW + 80);
        }
        return baseWidth;
    }

    public int getThreatIndicatorHeight() {
        return 42;
    }

    private IndicatorTarget getDummyThreatTarget() {
        return new IndicatorTarget("BROODMOTHER", "Broodmother (母巢守护者)", 0, UUID.randomUUID(),
                0, 0, 0, 18.5, 45.0, 0.0,
                IndicatorType.BOSS, ThreatLevel.FINAL_BOSS, 450.0f, 500.0f, 1.0f);
    }

    public void drawThreatIndicator(boolean isEditMode) {
        IndicatorTarget currentThreat = resolveThreatTarget();
        if (isEditMode) {
            lastThreatTarget = getDummyThreatTarget();
            threatAnim.setVisible(true, true);
        } else {
            if (currentThreat != null) {
                lastThreatTarget = currentThreat;
            }
            threatAnim.setVisible(currentThreat != null, !hudAnimations.getValue());
        }

        threatAnim.update();
        if (threatAnim.isCompletelyHidden()) return;

        IndicatorTarget renderTarget = isEditMode ? getDummyThreatTarget() : lastThreatTarget;
        if (renderTarget == null) return;

        ScaledResolution sr = new ScaledResolution(mc);
        int width = getThreatIndicatorWidth(isEditMode);
        int height = getThreatIndicatorHeight();

        // 默认位置：屏幕正上方居中
        if (threatIndicatorX.getValue() == -1) threatIndicatorX.setValue(sr.getScaledWidth() / 2 - width / 2);
        if (threatIndicatorY.getValue() == -1) threatIndicatorY.setValue(20);

        int x = threatIndicatorX.getValue();
        int y = threatIndicatorY.getValue();

        float lineAlpha = threatAnim.getSubProgress(0.0f, 0.35f);
        float bgProgress = threatAnim.getSubProgress(0.2f, 0.9f);
        float textAlpha = threatAnim.getSubProgress(0.4f, 1.0f);

        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;

        // 根据威胁等级高低调整强调线颜色 (INSTANT_FAIL 使用高亮红闪烁)
        if (renderTarget.threat == ThreatLevel.INSTANT_FAIL) {
            boolean flash = (System.currentTimeMillis() / 250) % 2 == 0;
            r = 255; g = flash ? 50 : 0; b = flash ? 50 : 0;
        } else if (renderTarget.threat == ThreatLevel.FINAL_BOSS || renderTarget.threat == ThreatLevel.BOSS) {
            // 保留主题色
        } else if (renderTarget.threat == ThreatLevel.CRITICAL) {
            r = 255; g = 100; b = 50;
        }

        int lineRgba = new Color(r, g, b, (int)(255 * lineAlpha)).getRGB();
        int textRgba = new Color(255, 255, 255, (int)(255 * textAlpha)).getRGB();
        int hpThemeRgba = new Color(r, g, b, (int)(255 * textAlpha)).getRGB();

        float healthRatio = renderTarget.maxHealth > 0 ? Math.min(Math.max(renderTarget.health / renderTarget.maxHealth, 0.0f), 1.0f) : 1.0f;

        // 居中从两侧向中间展开或常规滑动展开
        int currentBgWidth = (int)(width * bgProgress);
        int bgStartX = x + (width - currentBgWidth) / 2;

        // 绘制顶端/底端强调指示线
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + 2, lineRgba);

        if (currentBgWidth > 0) {
            // 背景板
            net.minecraft.client.gui.Gui.drawRect(bgStartX, y + 2, bgStartX + currentBgWidth, y + height, new Color(20, 20, 20, (int)(240 * textAlpha)).getRGB());

            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            doScissorBox(bgStartX, y + 2, currentBgWidth, height - 2);

            // 第一行：威胁等级 Badge + 怪物名称 + 偏角方向 + 距离
            int row1Y = y + 6;
            int currentX = x + 8;

            if (tiShowThreatLevel.getValue()) {
                String threatBadge = "[" + I18n.get(renderTarget.threat.name()) + "] ";
                getFontRenderer().drawString(threatBadge, currentX, row1Y, hpThemeRgba);
                currentX += getFontRenderer().getStringWidth(threatBadge);
            }

            if (tiShowName.getValue()) {
                getFontRenderer().drawString(renderTarget.displayName, currentX, row1Y, textRgba);
            }

            // 右侧方位与距离指示
            StringBuilder rightInfo = new StringBuilder();
            if (tiShowDirection.getValue()) {
                double angle = renderTarget.horizontalAngle;
                if (Math.abs(angle) <= 20.0) {
                    rightInfo.append("▲ ").append(I18n.get("FRONT")).append(" ");
                } else if (Math.abs(angle) >= 150.0) {
                    rightInfo.append("▼ ").append(I18n.get("BEHIND")).append(" ");
                } else if (angle < -20.0) {
                    rightInfo.append(String.format("◀ %.0f° ", Math.abs(angle)));
                } else {
                    rightInfo.append(String.format("▶ %.0f° ", Math.abs(angle)));
                }
            }

            if (tiShowDistance.getValue()) {
                rightInfo.append(String.format("%.1fm", renderTarget.distance));
            }

            String rStr = rightInfo.toString().trim();
            if (!rStr.isEmpty()) {
                int rWidth = getFontRenderer().getStringWidth(rStr);
                getFontRenderer().drawString(rStr, x + width - 8 - rWidth, row1Y, hpThemeRgba);
            }

            // 第二行：血量进度条与血量文字
            int barY = y + 24;
            int barHeight = 8;
            int barWidth = width - 16;
            int barX = x + 8;

            if (tiShowHPBar.getValue()) {
                // 血量槽底色
                net.minecraft.client.gui.Gui.drawRect(barX, barY, barX + barWidth, barY + barHeight, new Color(40, 40, 40, (int)(200 * textAlpha)).getRGB());
                // 血量填充色
                int filledWidth = (int)(barWidth * healthRatio);
                if (filledWidth > 0) {
                    net.minecraft.client.gui.Gui.drawRect(barX, barY, barX + filledWidth, barY + barHeight, hpThemeRgba);
                }
            }

            if (tiShowHPText.getValue()) {
                String hpText = String.format("%.0f / %.0f (%.0f%%)", renderTarget.health, renderTarget.maxHealth, healthRatio * 100f);
                int hpTextW = getFontRenderer().getStringWidth(hpText);
                getFontRenderer().drawString(hpText, x + (width - hpTextW) / 2, barY - 1, textRgba);
            }

            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        }
    }
}
