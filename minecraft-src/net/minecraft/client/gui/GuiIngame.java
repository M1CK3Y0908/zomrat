/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Iterables
 *  com.google.common.collect.Lists
 */
package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.GuiOverlayDebug;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.client.gui.GuiSpectator;
import net.minecraft.client.gui.GuiStreamIndicator;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.world.border.WorldBorder;

public class GuiIngame
extends Gui {
    private static final ResourceLocation vignetteTexPath = new ResourceLocation("textures/misc/vignette.png");
    private static final ResourceLocation widgetsTexPath = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation pumpkinBlurTexPath = new ResourceLocation("textures/misc/pumpkinblur.png");
    private final Random rand = new Random();
    private final Minecraft mc;
    private final RenderItem itemRenderer;
    private final GuiNewChat persistantChatGUI;
    private final GuiStreamIndicator streamIndicator;
    private int updateCounter;
    private String recordPlaying = "";
    private int recordPlayingUpFor;
    private boolean recordIsPlaying;
    public float prevVignetteBrightness = 1.0f;
    private int remainingHighlightTicks;
    private ItemStack highlightingItemStack;
    private final GuiOverlayDebug overlayDebug;
    private final GuiSpectator spectatorGui;
    private final GuiPlayerTabOverlay overlayPlayerList;
    private int titlesTimer;
    private String displayedTitle = "";
    private String displayedSubTitle = "";
    private int titleFadeIn;
    private int titleDisplayTime;
    private int titleFadeOut;
    private int playerHealth = 0;
    private int lastPlayerHealth = 0;
    private long lastSystemTime = 0L;
    private long healthUpdateCounter = 0L;

    public GuiIngame(Minecraft minecraft) {
        this.mc = minecraft;
        this.itemRenderer = minecraft.getRenderItem();
        this.overlayDebug = new GuiOverlayDebug(minecraft);
        this.spectatorGui = new GuiSpectator(minecraft);
        this.persistantChatGUI = new GuiNewChat(minecraft);
        this.streamIndicator = new GuiStreamIndicator(minecraft);
        this.overlayPlayerList = new GuiPlayerTabOverlay(minecraft, this);
        this.setDefaultTitlesTimes();
    }

    public void setDefaultTitlesTimes() {
        this.titleFadeIn = 10;
        this.titleDisplayTime = 70;
        this.titleFadeOut = 20;
    }

    public void renderGameOverlay(float f) {
        float \u26035;
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        int \u26032 = scaledResolution.getScaledWidth();
        int \u26033 = scaledResolution.getScaledHeight();
        this.mc.entityRenderer.setupOverlayRendering();
        GlStateManager.enableBlend();
        if (Minecraft.isFancyGraphicsEnabled()) {
            this.renderVignette(this.mc.thePlayer.getBrightness(f), scaledResolution);
        } else {
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        }
        ItemStack \u26034 = this.mc.thePlayer.inventory.armorItemInSlot(3);
        if (this.mc.gameSettings.thirdPersonView == 0 && \u26034 != null && \u26034.getItem() == Item.getItemFromBlock(Blocks.pumpkin)) {
            this.renderPumpkinOverlay(scaledResolution);
        }
        if (!this.mc.thePlayer.isPotionActive(Potion.confusion) && (\u2603 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * f) > 0.0f) {
            this.renderPortal(\u2603, scaledResolution);
        }
        if (this.mc.playerController.isSpectator()) {
            this.spectatorGui.renderTooltip(scaledResolution, f);
        } else {
            this.renderTooltip(scaledResolution, f);
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(icons);
        GlStateManager.enableBlend();
        if (this.showCrosshair()) {
            GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0);
            GlStateManager.enableAlpha();
            this.drawTexturedModalRect(\u26032 / 2 - 7, \u26033 / 2 - 7, 0, 0, 16, 16);
        }
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        this.mc.mcProfiler.startSection("bossHealth");
        this.renderBossHealth();
        this.mc.mcProfiler.endSection();
        if (this.mc.playerController.shouldDrawHUD()) {
            this.renderPlayerStats(scaledResolution);
        }
        GlStateManager.disableBlend();
        if (this.mc.thePlayer.getSleepTimer() > 0) {
            this.mc.mcProfiler.startSection("sleep");
            GlStateManager.disableDepth();
            GlStateManager.disableAlpha();
            int n = this.mc.thePlayer.getSleepTimer();
            \u26035 = (float)n / 100.0f;
            if (\u26035 > 1.0f) {
                \u26035 = 1.0f - (float)(n - 100) / 10.0f;
            }
            \u26036 = (int)(220.0f * \u26035) << 24 | 0x101020;
            GuiIngame.drawRect(0, 0, \u26032, \u26033, \u26036);
            GlStateManager.enableAlpha();
            GlStateManager.enableDepth();
            this.mc.mcProfiler.endSection();
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        \u2603 = \u26032 / 2 - 91;
        if (this.mc.thePlayer.isRidingHorse()) {
            this.renderHorseJumpBar(scaledResolution, \u2603);
        } else if (this.mc.playerController.gameIsSurvivalOrAdventure()) {
            this.renderExpBar(scaledResolution, \u2603);
        }
        if (this.mc.gameSettings.heldItemTooltips && !this.mc.playerController.isSpectator()) {
            this.renderSelectedItem(scaledResolution);
        } else if (this.mc.thePlayer.isSpectator()) {
            this.spectatorGui.renderSelectedItem(scaledResolution);
        }
        if (this.mc.isDemo()) {
            this.renderDemo(scaledResolution);
        }
        if (this.mc.gameSettings.showDebugInfo) {
            this.overlayDebug.renderDebugInfo(scaledResolution);
        }
        if (this.recordPlayingUpFor > 0) {
            this.mc.mcProfiler.startSection("overlayMessage");
            \u26035 = (float)this.recordPlayingUpFor - f;
            \u26036 = (int)(\u26035 * 255.0f / 20.0f);
            if (\u26036 > 255) {
                \u26036 = 255;
            }
            if (\u26036 > 8) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(\u26032 / 2, \u26033 - 68, 0.0f);
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                \u2603 = 0xFFFFFF;
                if (this.recordIsPlaying) {
                    \u2603 = MathHelper.hsvToRGB(\u26035 / 50.0f, 0.7f, 0.6f) & 0xFFFFFF;
                }
                this.getFontRenderer().drawString(this.recordPlaying, -this.getFontRenderer().getStringWidth(this.recordPlaying) / 2, -4, \u2603 + (\u26036 << 24 & 0xFF000000));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
            this.mc.mcProfiler.endSection();
        }
        if (this.titlesTimer > 0) {
            int \u26036;
            this.mc.mcProfiler.startSection("titleAndSubtitle");
            \u26035 = (float)this.titlesTimer - f;
            \u26036 = 255;
            if (this.titlesTimer > this.titleFadeOut + this.titleDisplayTime) {
                float f2 = (float)(this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut) - \u26035;
                \u26036 = (int)(f2 * 255.0f / (float)this.titleFadeIn);
            }
            if (this.titlesTimer <= this.titleFadeOut) {
                \u2603 = \u26035;
                \u26036 = (int)(\u2603 * 255.0f / (float)this.titleFadeOut);
            }
            if ((\u26036 = MathHelper.clamp_int(\u26036, 0, 255)) > 8) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(\u26032 / 2, \u26033 / 2, 0.0f);
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                GlStateManager.pushMatrix();
                GlStateManager.scale(4.0f, 4.0f, 4.0f);
                int \u26037 = \u26036 << 24 & 0xFF000000;
                this.getFontRenderer().drawString(this.displayedTitle, -this.getFontRenderer().getStringWidth(this.displayedTitle) / 2, -10.0f, 0xFFFFFF | \u26037, true);
                GlStateManager.popMatrix();
                GlStateManager.pushMatrix();
                GlStateManager.scale(2.0f, 2.0f, 2.0f);
                this.getFontRenderer().drawString(this.displayedSubTitle, -this.getFontRenderer().getStringWidth(this.displayedSubTitle) / 2, 5.0f, 0xFFFFFF | \u26037, true);
                GlStateManager.popMatrix();
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
            this.mc.mcProfiler.endSection();
        }
        Scoreboard scoreboard = this.mc.theWorld.getScoreboard();
        ScoreObjective \u26038 = null;
        ScorePlayerTeam \u26039 = scoreboard.getPlayersTeam(this.mc.thePlayer.getName());
        if (\u26039 != null && (\u2603 = \u26039.getChatFormat().getColorIndex()) >= 0) {
            \u26038 = scoreboard.getObjectiveInDisplaySlot(3 + \u2603);
        }
        ScoreObjective scoreObjective = \u260310 = \u26038 != null ? \u26038 : scoreboard.getObjectiveInDisplaySlot(1);
        if (\u260310 != null) {
            this.renderScoreboard(\u260310, scaledResolution);
        }
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableAlpha();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, \u26033 - 48, 0.0f);
        this.mc.mcProfiler.startSection("chat");
        this.persistantChatGUI.drawChat(this.updateCounter);
        this.mc.mcProfiler.endSection();
        GlStateManager.popMatrix();
        ScoreObjective \u260310 = scoreboard.getObjectiveInDisplaySlot(0);
        if (this.mc.gameSettings.keyBindPlayerList.isKeyDown() && (!this.mc.isIntegratedServerRunning() || this.mc.thePlayer.sendQueue.getPlayerInfoMap().size() > 1 || \u260310 != null)) {
            this.overlayPlayerList.updatePlayerList(true);
            this.overlayPlayerList.renderPlayerlist(\u26032, scoreboard, \u260310);
        } else {
            this.overlayPlayerList.updatePlayerList(false);
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableLighting();
        GlStateManager.enableAlpha();
    }

    protected void renderTooltip(ScaledResolution scaledResolution, float f) {
        if (!(this.mc.getRenderViewEntity() instanceof EntityPlayer)) {
            return;
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(widgetsTexPath);
        EntityPlayer entityPlayer = (EntityPlayer)this.mc.getRenderViewEntity();
        int \u26032 = scaledResolution.getScaledWidth() / 2;
        float \u26033 = this.zLevel;
        this.zLevel = -90.0f;
        this.drawTexturedModalRect(\u26032 - 91, scaledResolution.getScaledHeight() - 22, 0, 0, 182, 22);
        this.drawTexturedModalRect(\u26032 - 91 - 1 + entityPlayer.inventory.currentItem * 20, scaledResolution.getScaledHeight() - 22 - 1, 0, 22, 24, 22);
        this.zLevel = \u26033;
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < 9; ++i) {
            \u2603 = scaledResolution.getScaledWidth() / 2 - 90 + i * 20 + 2;
            \u2603 = scaledResolution.getScaledHeight() - 16 - 3;
            this.renderHotbarItem(i, \u2603, \u2603, f, entityPlayer);
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
    }

    public void renderHorseJumpBar(ScaledResolution scaledResolution, int n) {
        this.mc.mcProfiler.startSection("jumpBar");
        this.mc.getTextureManager().bindTexture(Gui.icons);
        float f = this.mc.thePlayer.getHorseJumpPower();
        int \u26032 = 182;
        int \u26033 = (int)(f * (float)(\u26032 + 1));
        int \u26034 = scaledResolution.getScaledHeight() - 32 + 3;
        this.drawTexturedModalRect(n, \u26034, 0, 84, \u26032, 5);
        if (\u26033 > 0) {
            this.drawTexturedModalRect(n, \u26034, 0, 89, \u26033, 5);
        }
        this.mc.mcProfiler.endSection();
    }

    public void renderExpBar(ScaledResolution scaledResolution, int n) {
        this.mc.mcProfiler.startSection("expBar");
        this.mc.getTextureManager().bindTexture(Gui.icons);
        \u2603 = this.mc.thePlayer.xpBarCap();
        if (\u2603 > 0) {
            \u2603 = 182;
            \u2603 = (int)(this.mc.thePlayer.experience * (float)(\u2603 + 1));
            \u26032 = scaledResolution.getScaledHeight() - 32 + 3;
            this.drawTexturedModalRect(n, \u26032, 0, 64, \u2603, 5);
            if (\u2603 > 0) {
                this.drawTexturedModalRect(n, \u26032, 0, 69, \u2603, 5);
            }
        }
        this.mc.mcProfiler.endSection();
        if (this.mc.thePlayer.experienceLevel > 0) {
            this.mc.mcProfiler.startSection("expLevel");
            \u2603 = 8453920;
            String string = "" + this.mc.thePlayer.experienceLevel;
            int \u26032 = (scaledResolution.getScaledWidth() - this.getFontRenderer().getStringWidth(string)) / 2;
            int \u26033 = scaledResolution.getScaledHeight() - 31 - 4;
            boolean \u26034 = false;
            this.getFontRenderer().drawString(string, \u26032 + 1, \u26033, 0);
            this.getFontRenderer().drawString(string, \u26032 - 1, \u26033, 0);
            this.getFontRenderer().drawString(string, \u26032, \u26033 + 1, 0);
            this.getFontRenderer().drawString(string, \u26032, \u26033 - 1, 0);
            this.getFontRenderer().drawString(string, \u26032, \u26033, \u2603);
            this.mc.mcProfiler.endSection();
        }
    }

    public void renderSelectedItem(ScaledResolution scaledResolution) {
        this.mc.mcProfiler.startSection("selectedItemName");
        if (this.remainingHighlightTicks > 0 && this.highlightingItemStack != null) {
            int n;
            String string = this.highlightingItemStack.getDisplayName();
            if (this.highlightingItemStack.hasDisplayName()) {
                string = (Object)((Object)EnumChatFormatting.ITALIC) + string;
            }
            int \u26032 = (scaledResolution.getScaledWidth() - this.getFontRenderer().getStringWidth(string)) / 2;
            int \u26033 = scaledResolution.getScaledHeight() - 59;
            if (!this.mc.playerController.shouldDrawHUD()) {
                \u26033 += 14;
            }
            if ((n = (int)((float)this.remainingHighlightTicks * 256.0f / 10.0f)) > 255) {
                n = 255;
            }
            if (n > 0) {
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                this.getFontRenderer().drawStringWithShadow(string, \u26032, \u26033, 0xFFFFFF + (n << 24));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }
        this.mc.mcProfiler.endSection();
    }

    public void renderDemo(ScaledResolution scaledResolution) {
        this.mc.mcProfiler.startSection("demo");
        String string = "";
        string = this.mc.theWorld.getTotalWorldTime() >= 120500L ? I18n.format("demo.demoExpired", new Object[0]) : I18n.format("demo.remainingTime", StringUtils.ticksToElapsedTime((int)(120500L - this.mc.theWorld.getTotalWorldTime())));
        int \u26032 = this.getFontRenderer().getStringWidth(string);
        this.getFontRenderer().drawStringWithShadow(string, scaledResolution.getScaledWidth() - \u26032 - 10, 5.0f, 0xFFFFFF);
        this.mc.mcProfiler.endSection();
    }

    protected boolean showCrosshair() {
        if (this.mc.gameSettings.showDebugInfo && !this.mc.thePlayer.hasReducedDebug() && !this.mc.gameSettings.reducedDebugInfo) {
            return false;
        }
        if (this.mc.playerController.isSpectator()) {
            BlockPos blockPos;
            if (this.mc.pointedEntity != null) {
                return true;
            }
            return this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && this.mc.theWorld.getTileEntity(blockPos = this.mc.objectMouseOver.getBlockPos()) instanceof IInventory;
        }
        return true;
    }

    public void renderStreamIndicator(ScaledResolution scaledResolution) {
        this.streamIndicator.render(scaledResolution.getScaledWidth() - 10, 10);
    }

    private void renderScoreboard(ScoreObjective scoreObjective, ScaledResolution scaledResolution) {
        Scoreboard scoreboard = scoreObjective.getScoreboard();
        ArrayList \u26032 = scoreboard.getSortedScores(scoreObjective);
        ArrayList \u26033 = Lists.newArrayList((Iterable)Iterables.filter(\u26032, (Predicate)new Predicate<Score>(){

            public boolean apply(Score score) {
                return score.getPlayerName() != null && !score.getPlayerName().startsWith("#");
            }

            public /* synthetic */ boolean apply(Object object) {
                return this.apply((Score)object);
            }
        }));
        \u26032 = \u26033.size() > 15 ? Lists.newArrayList((Iterable)Iterables.skip((Iterable)\u26033, (int)(\u26032.size() - 15))) : \u26033;
        int \u26034 = this.getFontRenderer().getStringWidth(scoreObjective.getDisplayName());
        for (Score score : \u26032) {
            ScorePlayerTeam scorePlayerTeam = scoreboard.getPlayersTeam(score.getPlayerName());
            String \u26035 = ScorePlayerTeam.formatPlayerName(scorePlayerTeam, score.getPlayerName()) + ": " + (Object)((Object)EnumChatFormatting.RED) + score.getScorePoints();
            \u26034 = Math.max(\u26034, this.getFontRenderer().getStringWidth(\u26035));
        }
        int n = \u26032.size() * this.getFontRenderer().FONT_HEIGHT;
        \u2603 = scaledResolution.getScaledHeight() / 2 + n / 3;
        \u2603 = 3;
        \u2603 = scaledResolution.getScaledWidth() - \u26034 - \u2603;
        \u2603 = 0;
        for (Score score : \u26032) {
            ScorePlayerTeam scorePlayerTeam = scoreboard.getPlayersTeam(score.getPlayerName());
            String \u26036 = ScorePlayerTeam.formatPlayerName(scorePlayerTeam, score.getPlayerName());
            String \u26037 = (Object)((Object)EnumChatFormatting.RED) + "" + score.getScorePoints();
            int \u26038 = \u2603;
            int \u26039 = \u2603 - ++\u2603 * this.getFontRenderer().FONT_HEIGHT;
            int \u260310 = scaledResolution.getScaledWidth() - \u2603 + 2;
            GuiIngame.drawRect(\u26038 - 2, \u26039, \u260310, \u26039 + this.getFontRenderer().FONT_HEIGHT, 0x50000000);
            this.getFontRenderer().drawString(\u26036, \u26038, \u26039, 0x20FFFFFF);
            this.getFontRenderer().drawString(\u26037, \u260310 - this.getFontRenderer().getStringWidth(\u26037), \u26039, 0x20FFFFFF);
            if (\u2603 != \u26032.size()) continue;
            String \u260311 = scoreObjective.getDisplayName();
            GuiIngame.drawRect(\u26038 - 2, \u26039 - this.getFontRenderer().FONT_HEIGHT - 1, \u260310, \u26039 - 1, 0x60000000);
            GuiIngame.drawRect(\u26038 - 2, \u26039 - 1, \u260310, \u26039, 0x50000000);
            this.getFontRenderer().drawString(\u260311, \u26038 + \u26034 / 2 - this.getFontRenderer().getStringWidth(\u260311) / 2, \u26039 - this.getFontRenderer().FONT_HEIGHT, 0x20FFFFFF);
        }
    }

    private void renderPlayerStats(ScaledResolution scaledResolution) {
        int \u260323;
        int \u260321;
        int n;
        if (!(this.mc.getRenderViewEntity() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer entityPlayer = (EntityPlayer)this.mc.getRenderViewEntity();
        int \u26032 = MathHelper.ceiling_float_int(entityPlayer.getHealth());
        boolean bl = \u2603 = this.healthUpdateCounter > (long)this.updateCounter && (this.healthUpdateCounter - (long)this.updateCounter) / 3L % 2L == 1L;
        if (\u26032 < this.playerHealth && entityPlayer.hurtResistantTime > 0) {
            this.lastSystemTime = Minecraft.getSystemTime();
            this.healthUpdateCounter = this.updateCounter + 20;
        } else if (\u26032 > this.playerHealth && entityPlayer.hurtResistantTime > 0) {
            this.lastSystemTime = Minecraft.getSystemTime();
            this.healthUpdateCounter = this.updateCounter + 10;
        }
        if (Minecraft.getSystemTime() - this.lastSystemTime > 1000L) {
            this.playerHealth = \u26032;
            this.lastPlayerHealth = \u26032;
            this.lastSystemTime = Minecraft.getSystemTime();
        }
        this.playerHealth = \u26032;
        int \u26033 = this.lastPlayerHealth;
        this.rand.setSeed(this.updateCounter * 312871);
        boolean \u26034 = false;
        FoodStats \u26035 = entityPlayer.getFoodStats();
        int \u26036 = \u26035.getFoodLevel();
        int \u26037 = \u26035.getPrevFoodLevel();
        IAttributeInstance \u26038 = entityPlayer.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        int \u26039 = scaledResolution.getScaledWidth() / 2 - 91;
        int \u260310 = scaledResolution.getScaledWidth() / 2 + 91;
        int \u260311 = scaledResolution.getScaledHeight() - 39;
        float \u260312 = (float)\u26038.getAttributeValue();
        float \u260313 = entityPlayer.getAbsorptionAmount();
        int \u260314 = MathHelper.ceiling_float_int((\u260312 + \u260313) / 2.0f / 10.0f);
        int \u260315 = Math.max(10 - (\u260314 - 2), 3);
        int \u260316 = \u260311 - (\u260314 - 1) * \u260315 - 10;
        float \u260317 = \u260313;
        int \u260318 = entityPlayer.getTotalArmorValue();
        int \u260319 = -1;
        if (entityPlayer.isPotionActive(Potion.regeneration)) {
            \u260319 = this.updateCounter % MathHelper.ceiling_float_int(\u260312 + 5.0f);
        }
        this.mc.mcProfiler.startSection("armor");
        for (n = 0; n < 10; ++n) {
            if (\u260318 <= 0) continue;
            i = \u26039 + n * 8;
            if (n * 2 + 1 < \u260318) {
                this.drawTexturedModalRect(i, \u260316, 34, 9, 9, 9);
            }
            if (n * 2 + 1 == \u260318) {
                this.drawTexturedModalRect(i, \u260316, 25, 9, 9, 9);
            }
            if (n * 2 + 1 <= \u260318) continue;
            this.drawTexturedModalRect(i, \u260316, 16, 9, 9, 9);
        }
        this.mc.mcProfiler.endStartSection("health");
        for (n = MathHelper.ceiling_float_int((\u260312 + \u260313) / 2.0f) - 1; n >= 0; --n) {
            i = 16;
            if (entityPlayer.isPotionActive(Potion.poison)) {
                i += 36;
            } else if (entityPlayer.isPotionActive(Potion.wither)) {
                i += 72;
            }
            \u260321 = 0;
            if (\u2603) {
                \u260321 = 1;
            }
            \u2603 = MathHelper.ceiling_float_int((float)(n + 1) / 10.0f) - 1;
            \u260323 = \u26039 + n % 10 * 8;
            \u260324 = \u260311 - \u2603 * \u260315;
            if (\u26032 <= 4) {
                \u260324 += this.rand.nextInt(2);
            }
            if (n == \u260319) {
                \u260324 -= 2;
            }
            \u260325 = 0;
            if (entityPlayer.worldObj.getWorldInfo().isHardcoreModeEnabled()) {
                \u260325 = 5;
            }
            this.drawTexturedModalRect(\u260323, \u260324, 16 + \u260321 * 9, 9 * \u260325, 9, 9);
            if (\u2603) {
                if (n * 2 + 1 < \u26033) {
                    this.drawTexturedModalRect(\u260323, \u260324, i + 54, 9 * \u260325, 9, 9);
                }
                if (n * 2 + 1 == \u26033) {
                    this.drawTexturedModalRect(\u260323, \u260324, i + 63, 9 * \u260325, 9, 9);
                }
            }
            if (\u260317 > 0.0f) {
                if (\u260317 == \u260313 && \u260313 % 2.0f == 1.0f) {
                    this.drawTexturedModalRect(\u260323, \u260324, i + 153, 9 * \u260325, 9, 9);
                } else {
                    this.drawTexturedModalRect(\u260323, \u260324, i + 144, 9 * \u260325, 9, 9);
                }
                \u260317 -= 2.0f;
                continue;
            }
            if (n * 2 + 1 < \u26032) {
                this.drawTexturedModalRect(\u260323, \u260324, i + 36, 9 * \u260325, 9, 9);
            }
            if (n * 2 + 1 != \u26032) continue;
            this.drawTexturedModalRect(\u260323, \u260324, i + 45, 9 * \u260325, 9, 9);
        }
        Entity \u260320 = entityPlayer.ridingEntity;
        if (\u260320 == null) {
            this.mc.mcProfiler.endStartSection("food");
            for (int i = 0; i < 10; ++i) {
                \u260321 = \u260311;
                \u2603 = 16;
                \u260323 = 0;
                if (entityPlayer.isPotionActive(Potion.hunger)) {
                    \u2603 += 36;
                    \u260323 = 13;
                }
                if (entityPlayer.getFoodStats().getSaturationLevel() <= 0.0f && this.updateCounter % (\u26036 * 3 + 1) == 0) {
                    \u260321 += this.rand.nextInt(3) - 1;
                }
                if (\u26034) {
                    \u260323 = 1;
                }
                \u260324 = \u260310 - i * 8 - 9;
                this.drawTexturedModalRect(\u260324, \u260321, 16 + \u260323 * 9, 27, 9, 9);
                if (\u26034) {
                    if (i * 2 + 1 < \u26037) {
                        this.drawTexturedModalRect(\u260324, \u260321, \u2603 + 54, 27, 9, 9);
                    }
                    if (i * 2 + 1 == \u26037) {
                        this.drawTexturedModalRect(\u260324, \u260321, \u2603 + 63, 27, 9, 9);
                    }
                }
                if (i * 2 + 1 < \u26036) {
                    this.drawTexturedModalRect(\u260324, \u260321, \u2603 + 36, 27, 9, 9);
                }
                if (i * 2 + 1 != \u26036) continue;
                this.drawTexturedModalRect(\u260324, \u260321, \u2603 + 45, 27, 9, 9);
            }
        } else if (\u260320 instanceof EntityLivingBase) {
            this.mc.mcProfiler.endStartSection("mountHealth");
            EntityLivingBase entityLivingBase = (EntityLivingBase)\u260320;
            \u260321 = (int)Math.ceil(entityLivingBase.getHealth());
            float \u260322 = entityLivingBase.getMaxHealth();
            \u260323 = (int)(\u260322 + 0.5f) / 2;
            if (\u260323 > 30) {
                \u260323 = 30;
            }
            int \u260324 = \u260311;
            int \u260325 = 0;
            while (\u260323 > 0) {
                int n2 = Math.min(\u260323, 10);
                \u260323 -= n2;
                for (\u2603 = 0; \u2603 < n2; ++\u2603) {
                    \u2603 = 52;
                    \u2603 = 0;
                    if (\u26034) {
                        \u2603 = 1;
                    }
                    \u2603 = \u260310 - \u2603 * 8 - 9;
                    this.drawTexturedModalRect(\u2603, \u260324, \u2603 + \u2603 * 9, 9, 9, 9);
                    if (\u2603 * 2 + 1 + \u260325 < \u260321) {
                        this.drawTexturedModalRect(\u2603, \u260324, \u2603 + 36, 9, 9, 9);
                    }
                    if (\u2603 * 2 + 1 + \u260325 != \u260321) continue;
                    this.drawTexturedModalRect(\u2603, \u260324, \u2603 + 45, 9, 9, 9);
                }
                \u260324 -= 10;
                \u260325 += 20;
            }
        }
        this.mc.mcProfiler.endStartSection("air");
        if (entityPlayer.isInsideOfMaterial(Material.water)) {
            int n3 = this.mc.thePlayer.getAir();
            \u260321 = MathHelper.ceiling_double_int((double)(n3 - 2) * 10.0 / 300.0);
            \u2603 = MathHelper.ceiling_double_int((double)n3 * 10.0 / 300.0) - \u260321;
            for (\u260323 = 0; \u260323 < \u260321 + \u2603; ++\u260323) {
                if (\u260323 < \u260321) {
                    this.drawTexturedModalRect(\u260310 - \u260323 * 8 - 9, \u260316, 16, 18, 9, 9);
                    continue;
                }
                this.drawTexturedModalRect(\u260310 - \u260323 * 8 - 9, \u260316, 25, 18, 9, 9);
            }
        }
        this.mc.mcProfiler.endSection();
    }

    private void renderBossHealth() {
        if (BossStatus.bossName == null || BossStatus.statusBarTime <= 0) {
            return;
        }
        --BossStatus.statusBarTime;
        FontRenderer fontRenderer = this.mc.fontRendererObj;
        ScaledResolution \u26032 = new ScaledResolution(this.mc);
        int \u26033 = \u26032.getScaledWidth();
        int \u26034 = 182;
        int \u26035 = \u26033 / 2 - \u26034 / 2;
        int \u26036 = (int)(BossStatus.healthScale * (float)(\u26034 + 1));
        int \u26037 = 12;
        this.drawTexturedModalRect(\u26035, \u26037, 0, 74, \u26034, 5);
        this.drawTexturedModalRect(\u26035, \u26037, 0, 74, \u26034, 5);
        if (\u26036 > 0) {
            this.drawTexturedModalRect(\u26035, \u26037, 0, 79, \u26036, 5);
        }
        String \u26038 = BossStatus.bossName;
        this.getFontRenderer().drawStringWithShadow(\u26038, \u26033 / 2 - this.getFontRenderer().getStringWidth(\u26038) / 2, \u26037 - 10, 0xFFFFFF);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(icons);
    }

    private void renderPumpkinOverlay(ScaledResolution scaledResolution) {
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableAlpha();
        this.mc.getTextureManager().bindTexture(pumpkinBlurTexPath);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.pos(0.0, scaledResolution.getScaledHeight(), -90.0).tex(0.0, 1.0).endVertex();
        \u26032.pos(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), -90.0).tex(1.0, 1.0).endVertex();
        \u26032.pos(scaledResolution.getScaledWidth(), 0.0, -90.0).tex(1.0, 0.0).endVertex();
        \u26032.pos(0.0, 0.0, -90.0).tex(0.0, 0.0).endVertex();
        tessellator.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void renderVignette(float f2, ScaledResolution scaledResolution) {
        float f2 = 1.0f - f2;
        f2 = MathHelper.clamp_float(f2, 0.0f, 1.0f);
        WorldBorder \u26032 = this.mc.theWorld.getWorldBorder();
        \u2603 = (float)\u26032.getClosestDistance(this.mc.thePlayer);
        double \u26033 = Math.min(\u26032.getResizeSpeed() * (double)\u26032.getWarningTime() * 1000.0, Math.abs(\u26032.getTargetSize() - \u26032.getDiameter()));
        double \u26034 = Math.max((double)\u26032.getWarningDistance(), \u26033);
        \u2603 = (double)\u2603 < \u26034 ? 1.0f - (float)((double)\u2603 / \u26034) : 0.0f;
        this.prevVignetteBrightness = (float)((double)this.prevVignetteBrightness + (double)(f2 - this.prevVignetteBrightness) * 0.01);
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(0, 769, 1, 0);
        if (\u2603 > 0.0f) {
            GlStateManager.color(0.0f, \u2603, \u2603, 1.0f);
        } else {
            GlStateManager.color(this.prevVignetteBrightness, this.prevVignetteBrightness, this.prevVignetteBrightness, 1.0f);
        }
        this.mc.getTextureManager().bindTexture(vignetteTexPath);
        Tessellator \u26035 = Tessellator.getInstance();
        WorldRenderer \u26036 = \u26035.getWorldRenderer();
        \u26036.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26036.pos(0.0, scaledResolution.getScaledHeight(), -90.0).tex(0.0, 1.0).endVertex();
        \u26036.pos(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), -90.0).tex(1.0, 1.0).endVertex();
        \u26036.pos(scaledResolution.getScaledWidth(), 0.0, -90.0).tex(1.0, 0.0).endVertex();
        \u26036.pos(0.0, 0.0, -90.0).tex(0.0, 0.0).endVertex();
        \u26035.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
    }

    private void renderPortal(float f2, ScaledResolution scaledResolution) {
        float f2;
        if (f2 < 1.0f) {
            f2 *= f2;
            f2 *= f2;
            f2 = f2 * 0.8f + 0.2f;
        }
        GlStateManager.disableAlpha();
        GlStateManager.disableDepth();
        GlStateManager.depthMask(false);
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0f, 1.0f, 1.0f, f2);
        this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        TextureAtlasSprite \u26032 = this.mc.getBlockRendererDispatcher().getBlockModelShapes().getTexture(Blocks.portal.getDefaultState());
        \u2603 = \u26032.getMinU();
        \u2603 = \u26032.getMinV();
        \u2603 = \u26032.getMaxU();
        \u2603 = \u26032.getMaxV();
        Tessellator \u26033 = Tessellator.getInstance();
        WorldRenderer \u26034 = \u26033.getWorldRenderer();
        \u26034.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26034.pos(0.0, scaledResolution.getScaledHeight(), -90.0).tex(\u2603, \u2603).endVertex();
        \u26034.pos(scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), -90.0).tex(\u2603, \u2603).endVertex();
        \u26034.pos(scaledResolution.getScaledWidth(), 0.0, -90.0).tex(\u2603, \u2603).endVertex();
        \u26034.pos(0.0, 0.0, -90.0).tex(\u2603, \u2603).endVertex();
        \u26033.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void renderHotbarItem(int n, int n2, int n3, float f, EntityPlayer entityPlayer) {
        ItemStack itemStack = entityPlayer.inventory.mainInventory[n];
        if (itemStack == null) {
            return;
        }
        float \u26032 = (float)itemStack.animationsToGo - f;
        if (\u26032 > 0.0f) {
            GlStateManager.pushMatrix();
            float f2 = 1.0f + \u26032 / 5.0f;
            GlStateManager.translate(n2 + 8, n3 + 12, 0.0f);
            GlStateManager.scale(1.0f / f2, (f2 + 1.0f) / 2.0f, 1.0f);
            GlStateManager.translate(-(n2 + 8), -(n3 + 12), 0.0f);
        }
        this.itemRenderer.renderItemAndEffectIntoGUI(itemStack, n2, n3);
        if (\u26032 > 0.0f) {
            GlStateManager.popMatrix();
        }
        this.itemRenderer.renderItemOverlays(this.mc.fontRendererObj, itemStack, n2, n3);
    }

    public void updateTick() {
        if (this.recordPlayingUpFor > 0) {
            --this.recordPlayingUpFor;
        }
        if (this.titlesTimer > 0) {
            --this.titlesTimer;
            if (this.titlesTimer <= 0) {
                this.displayedTitle = "";
                this.displayedSubTitle = "";
            }
        }
        ++this.updateCounter;
        this.streamIndicator.updateStreamAlpha();
        if (this.mc.thePlayer != null) {
            ItemStack itemStack = this.mc.thePlayer.inventory.getCurrentItem();
            if (itemStack == null) {
                this.remainingHighlightTicks = 0;
            } else if (this.highlightingItemStack == null || itemStack.getItem() != this.highlightingItemStack.getItem() || !ItemStack.areItemStackTagsEqual(itemStack, this.highlightingItemStack) || !itemStack.isItemStackDamageable() && itemStack.getMetadata() != this.highlightingItemStack.getMetadata()) {
                this.remainingHighlightTicks = 40;
            } else if (this.remainingHighlightTicks > 0) {
                --this.remainingHighlightTicks;
            }
            this.highlightingItemStack = itemStack;
        }
    }

    public void setRecordPlayingMessage(String string) {
        this.setRecordPlaying(I18n.format("record.nowPlaying", string), true);
    }

    public void setRecordPlaying(String string, boolean bl) {
        this.recordPlaying = string;
        this.recordPlayingUpFor = 60;
        this.recordIsPlaying = bl;
    }

    public void displayTitle(String string, String string2, int n, int n2, int n3) {
        if (string == null && string2 == null && n < 0 && n2 < 0 && n3 < 0) {
            this.displayedTitle = "";
            this.displayedSubTitle = "";
            this.titlesTimer = 0;
            return;
        }
        if (string != null) {
            this.displayedTitle = string;
            this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
            return;
        }
        if (string2 != null) {
            this.displayedSubTitle = string2;
            return;
        }
        if (n >= 0) {
            this.titleFadeIn = n;
        }
        if (n2 >= 0) {
            this.titleDisplayTime = n2;
        }
        if (n3 >= 0) {
            this.titleFadeOut = n3;
        }
        if (this.titlesTimer > 0) {
            this.titlesTimer = this.titleFadeIn + this.titleDisplayTime + this.titleFadeOut;
        }
    }

    public void setRecordPlaying(IChatComponent iChatComponent, boolean bl) {
        this.setRecordPlaying(iChatComponent.getUnformattedText(), bl);
    }

    public GuiNewChat getChatGUI() {
        return this.persistantChatGUI;
    }

    public int getUpdateCounter() {
        return this.updateCounter;
    }

    public FontRenderer getFontRenderer() {
        return this.mc.fontRendererObj;
    }

    public GuiSpectator getSpectatorGui() {
        return this.spectatorGui;
    }

    public GuiPlayerTabOverlay getTabList() {
        return this.overlayPlayerList;
    }

    public void resetPlayersOverlayFooterHeader() {
        this.overlayPlayerList.resetFooterHeader();
    }
}

