package myau.module.modules;

import myau.Myau;
import myau.event.EventTarget;
import myau.events.PacketEvent;
import myau.events.Render2DEvent;
import myau.module.Module;
import myau.property.properties.BooleanProperty;
import myau.property.properties.IntProperty;
import myau.util.Animation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.network.play.server.S02PacketChat;

import java.awt.Color;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HUD extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();
    
    // Switch Properties
    public final BooleanProperty showRageBot = new BooleanProperty("RageBot Indicator", true);
    public final BooleanProperty showGold = new BooleanProperty("Gold Indicator", true);
    public final BooleanProperty showZombiesInfo = new BooleanProperty("Zombies Info", true);
    public final BooleanProperty showTargetHUD = new BooleanProperty("TargetHUD", true);
    public final BooleanProperty showWatermark = new BooleanProperty("Watermark", true);
    
    // Position Properties (Hidden from ClickGui)
    public final IntProperty rageBotX = new IntProperty("RageBot X", 10, -4000, 4000, () -> false);
    public final IntProperty rageBotY = new IntProperty("RageBot Y", 10, -4000, 4000, () -> false);
    public final IntProperty goldX = new IntProperty("Gold X", -1, -4000, 4000, () -> false); // -1 = center
    public final IntProperty goldY = new IntProperty("Gold Y", -1, -4000, 4000, () -> false);
    public final IntProperty zombiesInfoX = new IntProperty("Zombies Info X", 10, -4000, 4000, () -> false);
    public final IntProperty zombiesInfoY = new IntProperty("Zombies Info Y", 100, -4000, 4000, () -> false);
    public final IntProperty targetHUDX = new IntProperty("TargetHUD X", 150, -4000, 4000, () -> false);
    public final IntProperty targetHUDY = new IntProperty("TargetHUD Y", 150, -4000, 4000, () -> false);
    public final IntProperty watermarkX = new IntProperty("Watermark X", 5, 0, 4000, () -> false);
    public final IntProperty watermarkY = new IntProperty("Watermark Y", 5, 0, 4000, () -> false);
    
    private myau.font.UFontRenderer getFontRenderer() {
        if (Myau.fontManager != null) {
            return Myau.fontManager.getFont(20);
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
    private myau.util.TimerUtil scaleAnimTimer = new myau.util.TimerUtil();
    private myau.util.TimerUtil targetLostTimer = new myau.util.TimerUtil();
    private myau.util.TimerUtil lastAttackTimer = new myau.util.TimerUtil();
    private float scaleAnimation = 0.0F;
    private boolean isAnimatingOut = false;
    private boolean targetLost = false;

    public HUD() {
        super("HUD", true, true);
    }

    @EventTarget
    public void onPacket(PacketEvent event) {
        if (!isEnabled()) return;
        
        if (event.getPacket() instanceof S02PacketChat) {
            S02PacketChat chatPacket = (S02PacketChat) event.getPacket();
            String unformatted = chatPacket.getChatComponent().getUnformattedText();
            
            if (unformatted.contains("Gold") || unformatted.contains("金钱") || unformatted.contains("gold")) {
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
        } else if (event.getType() == myau.event.types.EventType.SEND && event.getPacket() instanceof net.minecraft.network.play.client.C02PacketUseEntity) {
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
        
        if (showRageBot.getValue()) {
            drawRageBotIndicator(false);
        }
        
        if (showGold.getValue()) {
            drawGoldIndicator(false);
        }
        
        if (showZombiesInfo.getValue()) {
            drawZombiesInfoIndicator(false);
        }
        
        if (showTargetHUD.getValue()) {
            drawTargetHUD(false);
        }
        
        if (showWatermark.getValue()) {
            drawWatermark(false);
        }
    }
    
    // --- TargetHUD Render Logic ---
    private net.minecraft.entity.EntityLivingBase resolveTarget() {
        RageBot rageBot = (RageBot) Myau.moduleManager.getModule(RageBot.class);
        if (rageBot != null && rageBot.isEnabled() && myau.util.TeamUtil.isEntityLoaded(rageBot.getTarget())) {
            return rageBot.getTarget();
        } else if (!this.lastAttackTimer.hasTimeElapsed(1500L) && myau.util.TeamUtil.isEntityLoaded(this.lastTarget)) {
            return this.lastTarget;
        }
        return null;
    }

    private void updateScaleAnimation() {
        long elapsedTime = scaleAnimTimer.getElapsedTime();
        float animationDuration = 200.0F;
        if (!isAnimatingOut) {
            scaleAnimation = Math.min(elapsedTime / animationDuration, 1.0F);
        } else {
            scaleAnimation = Math.max(1.0F - (elapsedTime / animationDuration), 0.0F);
        }
        scaleAnimation = 1.0F - (float) Math.pow(1.0F - scaleAnimation, 4.0F);
    }

    public void drawTargetHUD(boolean isEditMode) {
        net.minecraft.entity.EntityLivingBase currentTarget = this.resolveTarget();
        if (isEditMode) {
            this.target = mc.thePlayer;
            scaleAnimation = 1.0f;
            renderTargetHUDPanel(true);
            return;
        }

        if (currentTarget != null) {
            targetLost = false;
            if (!isAnimatingOut) {
                if (this.target != currentTarget) {
                    if (this.target == null) scaleAnimTimer.reset();
                    this.target = currentTarget;
                    this.lastRenderTarget = currentTarget;
                }
                updateScaleAnimation();
                renderTargetHUDPanel(false);
            }
        } else if (this.target != null) {
            if (!targetLost) {
                targetLost = true;
                targetLostTimer.reset();
            }
            if (targetLostTimer.hasTimeElapsed(50L)) {
                isAnimatingOut = true;
                scaleAnimTimer.reset();
                this.target = null;
            } else {
                renderTargetHUDPanel(false);
            }
        }

        if (isAnimatingOut) {
            updateScaleAnimation();
            if (scaleAnimation > 0.0F && lastRenderTarget != null) {
                this.target = lastRenderTarget;
                renderTargetHUDPanel(false);
                this.target = null;
            } else if (scaleAnimation <= 0.0F) {
                isAnimatingOut = false;
                targetLost = false;
                lastRenderTarget = null;
            }
        }
    }

    private void renderTargetHUDPanel(boolean isEditMode) {
        net.minecraft.entity.EntityLivingBase targetToRender = this.target;
        if (targetToRender == null) return;
        
        float x = targetHUDX.getValue();
        float y = targetHUDY.getValue();
        float width = 140;
        float height = 45;
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isRight = x > (sr.getScaledWidth() / 2f);
        
        float finalScale = isEditMode ? 1.0f : scaleAnimation;
        
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + width/2, y + height/2, 0);
        GlStateManager.scale(finalScale, finalScale, 1.0f);
        GlStateManager.translate(-(x + width/2), -(y + height/2), 0);
        
        float health = targetToRender.getHealth();
        float maxHealth = targetToRender.getMaxHealth();
        
        net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + width), (int)(y + height), new Color(20, 20, 20, 200).getRGB());
        
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect((int)(x + width - 2), (int)y, (int)(x + width), (int)(y + height), themeColor);
            
            String name = targetToRender.getName();
            getFontRenderer().drawString(name, (int)(x + width - 10 - getFontRenderer().getStringWidth(name)), (int)y + 5, -1);
            
            float healthRatio = Math.min(Math.max(health / maxHealth, 0.0f), 1.0f);
            net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 20, (int)(x + width - 10), (int)(y + 25), new Color(40, 40, 40, 200).getRGB());
            net.minecraft.client.gui.Gui.drawRect((int)(x + width - 10 - (width - 20) * healthRatio), (int)y + 20, (int)(x + width - 10), (int)(y + 25), themeColor);
            
            String hpText = String.format("%.1f \u2764", health / 2.0f);
            getFontRenderer().drawString(hpText, (int)x + 10, (int)y + 5, themeColor);
        } else {
            net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + 2), (int)(y + height), themeColor);
            
            getFontRenderer().drawString(targetToRender.getName(), (int)x + 10, (int)y + 5, -1);
            
            float healthRatio = Math.min(Math.max(health / maxHealth, 0.0f), 1.0f);
            net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 20, (int)(x + width - 10), (int)(y + 25), new Color(40, 40, 40, 200).getRGB());
            net.minecraft.client.gui.Gui.drawRect((int)x + 10, (int)y + 20, (int)(x + 10 + (width - 20) * healthRatio), (int)(y + 25), themeColor);
            
            String hpText = String.format("%.1f \u2764", health / 2.0f);
            getFontRenderer().drawString(hpText, (int)(x + width - 10 - getFontRenderer().getStringWidth(hpText)), (int)y + 5, themeColor);
        }
        
        GlStateManager.popMatrix();
    }
    
    // --- Other Indicators ---

    public void drawWatermark(boolean isEditMode) {
        String text = Myau.name + " | FPS: " + Minecraft.getDebugFPS() + " | v" + Myau.version;
        
        int x = watermarkX.getValue();
        int y = watermarkY.getValue();
        int width = getFontRenderer().getStringWidth(text) + 12;
        int height = 18;

        // ClickGui style background
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(20, 20, 20, 200).getRGB());
        
        // Top edge highlight like ClickGui
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + 2, themeColor);
        
        getFontRenderer().drawString(text, x + 6, y + 6, -1);
    }

    public void drawRageBotIndicator(boolean isEditMode) {
        Module rb = Myau.moduleManager.getModule(RageBot.class);
        boolean rbOn = rb != null && rb.isEnabled();
        String rbText = "RageBot: " + (rbOn ? "ON" : "OFF");
        
        int x = rageBotX.getValue();
        int y = rageBotY.getValue();
        int width = 90;
        int height = 22;
        
        ScaledResolution sr = new ScaledResolution(mc);
        boolean isRight = x > (sr.getScaledWidth() / 2f);
        
        net.minecraft.client.gui.Gui.drawRect(x, y, x + width, y + height, new Color(20, 20, 20, 240).getRGB());
        
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect(x + width - 2, y, x + width, y + height, themeColor);
            getFontRenderer().drawString(rbText, x + width - 10 - getFontRenderer().getStringWidth(rbText), y + 5, rbOn ? -1 : new Color(170, 170, 170).getRGB());
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 2, y + height, themeColor);
            getFontRenderer().drawString(rbText, x + 10, y + 5, rbOn ? -1 : new Color(170, 170, 170).getRGB());
        }
    }
    
    public void drawGoldIndicator(boolean isEditMode) {
        if (!isEditMode && lastGold <= 0) return;
        
        long elapsed = System.currentTimeMillis() - goldTimer;
        if (!isEditMode && elapsed > 3000) return; 
        
        float alpha = 1.0f;
        if (!isEditMode && elapsed > 2000) {
            alpha = 1.0f - ((elapsed - 2000) / 1000f);
        }
        
        ScaledResolution sr = new ScaledResolution(mc);
        int width = 100;
        int height = 25;
        
        if (goldX.getValue() == -1) goldX.setValue(sr.getScaledWidth() / 2 - width / 2);
        if (goldY.getValue() == -1) goldY.setValue(sr.getScaledHeight() / 2 + 30);
        
        int gx = goldX.getValue();
        int gy = goldY.getValue();
        
        boolean isRight = gx > (sr.getScaledWidth() / 2f);
        
        int bgAlpha = (int)(240 * alpha);
        net.minecraft.client.gui.Gui.drawRect(gx, gy, gx + width, gy + height, new Color(20, 20, 20, bgAlpha).getRGB());
        
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        int r = (themeColor >> 16) & 0xFF;
        int g = (themeColor >> 8) & 0xFF;
        int b = themeColor & 0xFF;
        int leftBarColor = new Color(r, g, b, (int)(255 * alpha)).getRGB();
        
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect(gx + width - 2, gy, gx + width, gy + height, leftBarColor);
        } else {
            net.minecraft.client.gui.Gui.drawRect(gx, gy, gx + 2, gy + height, leftBarColor);
        }
        
        float scale = 1.0f;
        if (!isEditMode) {
            textAnim.update();
            scale = textAnim.getValue();
        }
        
        String text = "+" + (isEditMode ? 10 : lastGold) + " Gold";
        int textW = getFontRenderer().getStringWidth(text);
        int textX = gx + width / 2; 
        int textY = gy + 8;
        
        int goldTextColor = new Color(255, 215, 0, (int)(255 * alpha)).getRGB();
        
        GlStateManager.pushMatrix();
        GlStateManager.translate(textX, textY + 4, 0);
        GlStateManager.scale(scale, scale, 1);
        GlStateManager.translate(-textX, -(textY + 4), 0);
        
        getFontRenderer().drawString(text, textX - textW / 2, textY, goldTextColor);
        
        GlStateManager.popMatrix();
    }
    
    public void drawZombiesInfoIndicator(boolean isEditMode) {
        myau.util.ZombiesInfoHelper.GameInfo info = null;
        if (!isEditMode) {
            info = myau.util.ZombiesInfoHelper.parse();
            if (info == null) return;
        } else {
            info = new myau.util.ZombiesInfoHelper.GameInfo();
            info.round = "Round 7";
            info.zombiesLeft = "2";
            info.difficulty = "Normal";
            info.area = "Park Entrance";
            
            myau.util.ZombiesInfoHelper.PlayerInfo p1 = new myau.util.ZombiesInfoHelper.PlayerInfo();
            p1.name = mc.thePlayer != null ? mc.thePlayer.getName() : "Player1";
            p1.goldText = "1,111";
            p1.kills = 37;
            info.players.add(p1);
            
            myau.util.ZombiesInfoHelper.PlayerInfo p2 = new myau.util.ZombiesInfoHelper.PlayerInfo();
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
        
        if (isRight) {
            net.minecraft.client.gui.Gui.drawRect(x + width - 2, y, x + width, y + height, themeColor);
            
            String r = info.round;
            String zl = "Zombies Left: " + info.zombiesLeft;
            getFontRenderer().drawString(r, x + width - 10 - getFontRenderer().getStringWidth(r), y + 10, -1);
            getFontRenderer().drawString(zl, x + width - 10 - getFontRenderer().getStringWidth(zl), y + 25, -1);
            
            getFontRenderer().drawString("Diff: " + info.difficulty, x + 10, y + 10, -1);
            getFontRenderer().drawString("Area: " + info.area, x + 10, y + 25, -1);
        } else {
            net.minecraft.client.gui.Gui.drawRect(x, y, x + 2, y + height, themeColor);
            
            getFontRenderer().drawString(info.round, x + 10, y + 10, -1);
            getFontRenderer().drawString("Zombies Left: " + info.zombiesLeft, x + 10, y + 25, -1);
            
            getFontRenderer().drawString("Diff: " + info.difficulty, x + 120, y + 10, -1);
            getFontRenderer().drawString("Area: " + info.area, x + 120, y + 25, -1);
        }
        
        int currentY = y + 50;
        
        for (myau.util.ZombiesInfoHelper.PlayerInfo p : info.players) {
            boolean dead = p.goldText.equalsIgnoreCase("DEAD") || p.goldText.equalsIgnoreCase("QUIT");
            boolean isMe = p.name.equalsIgnoreCase(mc.thePlayer != null ? mc.thePlayer.getName() : "");
            
            int nameColor = dead ? new Color(255, 80, 80).getRGB() : (isMe ? new Color(80, 255, 80).getRGB() : -1);
            int goldColor = dead ? new Color(255, 80, 80).getRGB() : new Color(255, 215, 0).getRGB();
            int killsColor = new Color(170, 170, 170).getRGB();
            
            if (isRight) {
                getFontRenderer().drawString(p.name, x + width - 10 - getFontRenderer().getStringWidth(p.name), currentY, nameColor);
                getFontRenderer().drawString(p.goldText, x + width - 10 - getFontRenderer().getStringWidth(p.goldText), currentY + 15, goldColor);
                String kStr = p.kills + " Kills";
                getFontRenderer().drawString(kStr, x + width - 70 - getFontRenderer().getStringWidth(kStr), currentY + 15, killsColor);
            } else {
                getFontRenderer().drawString(p.name, x + 10, currentY, nameColor);
                getFontRenderer().drawString(p.goldText, x + 10, currentY + 15, goldColor);
                getFontRenderer().drawString(p.kills + " Kills", x + 70, currentY + 15, killsColor);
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
}
