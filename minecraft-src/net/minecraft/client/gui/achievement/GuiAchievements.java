/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.input.Mouse
 */
package net.minecraft.client.gui.achievement;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

public class GuiAchievements
extends GuiScreen
implements IProgressMeter {
    private static final int field_146572_y = AchievementList.minDisplayColumn * 24 - 112;
    private static final int field_146571_z = AchievementList.minDisplayRow * 24 - 112;
    private static final int field_146559_A = AchievementList.maxDisplayColumn * 24 - 77;
    private static final int field_146560_B = AchievementList.maxDisplayRow * 24 - 77;
    private static final ResourceLocation ACHIEVEMENT_BACKGROUND = new ResourceLocation("textures/gui/achievement/achievement_background.png");
    protected GuiScreen parentScreen;
    protected int field_146555_f = 256;
    protected int field_146557_g = 202;
    protected int field_146563_h;
    protected int field_146564_i;
    protected float field_146570_r = 1.0f;
    protected double field_146569_s;
    protected double field_146568_t;
    protected double field_146567_u;
    protected double field_146566_v;
    protected double field_146565_w;
    protected double field_146573_x;
    private int field_146554_D;
    private StatFileWriter statFileWriter;
    private boolean loadingAchievements = true;

    public GuiAchievements(GuiScreen guiScreen, StatFileWriter statFileWriter) {
        this.parentScreen = guiScreen;
        this.statFileWriter = statFileWriter;
        int n = 141;
        \u2603 = 141;
        this.field_146567_u = this.field_146565_w = (double)(AchievementList.openInventory.displayColumn * 24 - n / 2 - 12);
        this.field_146569_s = this.field_146565_w;
        this.field_146566_v = this.field_146573_x = (double)(AchievementList.openInventory.displayRow * 24 - \u2603 / 2);
        this.field_146568_t = this.field_146573_x;
    }

    @Override
    public void initGui() {
        this.mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
        this.buttonList.clear();
        this.buttonList.add(new GuiOptionButton(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.format("gui.done", new Object[0])));
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (this.loadingAchievements) {
            return;
        }
        if (guiButton.id == 1) {
            this.mc.displayGuiScreen(this.parentScreen);
        }
    }

    @Override
    protected void keyTyped(char c, int n) {
        if (n == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            this.mc.displayGuiScreen(null);
            this.mc.setIngameFocus();
        } else {
            super.keyTyped(c, n);
        }
    }

    @Override
    public void drawScreen(int n3, int n2, float f) {
        if (this.loadingAchievements) {
            this.drawDefaultBackground();
            this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingStats", new Object[0]), this.width / 2, this.height / 2, 0xFFFFFF);
            this.drawCenteredString(this.fontRendererObj, lanSearchStates[(int)(Minecraft.getSystemTime() / 150L % (long)lanSearchStates.length)], this.width / 2, this.height / 2 + this.fontRendererObj.FONT_HEIGHT * 2, 0xFFFFFF);
        } else {
            int n3;
            int n4;
            if (Mouse.isButtonDown((int)0)) {
                n4 = (this.width - this.field_146555_f) / 2;
                \u2603 = (this.height - this.field_146557_g) / 2;
                \u2603 = n4 + 8;
                \u2603 = \u2603 + 17;
                if ((this.field_146554_D == 0 || this.field_146554_D == 1) && n3 >= \u2603 && n3 < \u2603 + 224 && n2 >= \u2603 && n2 < \u2603 + 155) {
                    if (this.field_146554_D == 0) {
                        this.field_146554_D = 1;
                    } else {
                        this.field_146567_u -= (double)((float)(n3 - this.field_146563_h) * this.field_146570_r);
                        this.field_146566_v -= (double)((float)(n2 - this.field_146564_i) * this.field_146570_r);
                        this.field_146565_w = this.field_146569_s = this.field_146567_u;
                        this.field_146573_x = this.field_146568_t = this.field_146566_v;
                    }
                    this.field_146563_h = n3;
                    this.field_146564_i = n2;
                }
            } else {
                this.field_146554_D = 0;
            }
            n4 = Mouse.getDWheel();
            float \u26032 = this.field_146570_r;
            if (n4 < 0) {
                this.field_146570_r += 0.25f;
            } else if (n4 > 0) {
                this.field_146570_r -= 0.25f;
            }
            this.field_146570_r = MathHelper.clamp_float(this.field_146570_r, 1.0f, 2.0f);
            if (this.field_146570_r != \u26032) {
                float f2 = \u26032 - this.field_146570_r;
                \u2603 = \u26032 * (float)this.field_146555_f;
                \u2603 = \u26032 * (float)this.field_146557_g;
                \u2603 = this.field_146570_r * (float)this.field_146555_f;
                \u2603 = this.field_146570_r * (float)this.field_146557_g;
                this.field_146567_u -= (double)((\u2603 - \u2603) * 0.5f);
                this.field_146566_v -= (double)((\u2603 - \u2603) * 0.5f);
                this.field_146565_w = this.field_146569_s = this.field_146567_u;
                this.field_146573_x = this.field_146568_t = this.field_146566_v;
            }
            if (this.field_146565_w < (double)field_146572_y) {
                this.field_146565_w = field_146572_y;
            }
            if (this.field_146573_x < (double)field_146571_z) {
                this.field_146573_x = field_146571_z;
            }
            if (this.field_146565_w >= (double)field_146559_A) {
                this.field_146565_w = field_146559_A - 1;
            }
            if (this.field_146573_x >= (double)field_146560_B) {
                this.field_146573_x = field_146560_B - 1;
            }
            this.drawDefaultBackground();
            this.drawAchievementScreen(n3, n2, f);
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            this.drawTitle();
            GlStateManager.enableLighting();
            GlStateManager.enableDepth();
        }
    }

    @Override
    public void doneLoading() {
        if (this.loadingAchievements) {
            this.loadingAchievements = false;
        }
    }

    @Override
    public void updateScreen() {
        if (this.loadingAchievements) {
            return;
        }
        this.field_146569_s = this.field_146567_u;
        this.field_146568_t = this.field_146566_v;
        double d = this.field_146565_w - this.field_146567_u;
        \u2603 = this.field_146573_x - this.field_146566_v;
        if (d * d + \u2603 * \u2603 < 4.0) {
            this.field_146567_u += d;
            this.field_146566_v += \u2603;
        } else {
            this.field_146567_u += d * 0.85;
            this.field_146566_v += \u2603 * 0.85;
        }
    }

    protected void drawTitle() {
        int n = (this.width - this.field_146555_f) / 2;
        \u2603 = (this.height - this.field_146557_g) / 2;
        this.fontRendererObj.drawString(I18n.format("gui.achievements", new Object[0]), n + 15, \u2603 + 5, 0x404040);
    }

    protected void drawAchievementScreen(int n, int n2, float f) {
        int n3;
        int \u260313;
        int \u260311;
        int \u260310;
        int n4;
        int \u26037;
        int \u26035;
        int n5 = MathHelper.floor_double(this.field_146569_s + (this.field_146567_u - this.field_146569_s) * (double)f);
        \u2603 = MathHelper.floor_double(this.field_146568_t + (this.field_146566_v - this.field_146568_t) * (double)f);
        if (n5 < field_146572_y) {
            n5 = field_146572_y;
        }
        if (\u2603 < field_146571_z) {
            \u2603 = field_146571_z;
        }
        if (n5 >= field_146559_A) {
            n5 = field_146559_A - 1;
        }
        if (\u2603 >= field_146560_B) {
            \u2603 = field_146560_B - 1;
        }
        n3 = (this.width - this.field_146555_f) / 2;
        \u2603 = (this.height - this.field_146557_g) / 2;
        \u2603 = n3 + 16;
        \u2603 = \u2603 + 17;
        this.zLevel = 0.0f;
        GlStateManager.depthFunc(518);
        GlStateManager.pushMatrix();
        GlStateManager.translate(\u2603, \u2603, -200.0f);
        GlStateManager.scale(1.0f / this.field_146570_r, 1.0f / this.field_146570_r, 0.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableColorMaterial();
        \u2603 = n5 + 288 >> 4;
        \u2603 = \u2603 + 288 >> 4;
        \u2603 = (n5 + 288) % 16;
        \u2603 = (\u2603 + 288) % 16;
        \u2603 = 4;
        \u2603 = 8;
        \u2603 = 10;
        \u2603 = 22;
        \u2603 = 37;
        Random \u26032 = new Random();
        float \u26033 = 16.0f / this.field_146570_r;
        float \u26034 = 16.0f / this.field_146570_r;
        n4 = 0;
        while ((float)n4 * \u26033 - (float)\u2603 < 155.0f) {
            float f2 = 0.6f - (float)(\u2603 + n4) / 25.0f * 0.3f;
            GlStateManager.color(f2, f2, f2, 1.0f);
            \u26035 = 0;
            while ((float)\u26035 * \u26034 - (float)\u2603 < 224.0f) {
                \u26032.setSeed(this.mc.getSession().getPlayerID().hashCode() + (\u2603 + \u26035) + (\u2603 + n4) * 16);
                \u26037 = \u26032.nextInt(1 + \u2603 + n4) + (\u2603 + n4) / 2;
                TextureAtlasSprite \u26036 = this.func_175371_a(Blocks.sand);
                if (\u26037 > 37 || \u2603 + n4 == 35) {
                    Block block = Blocks.bedrock;
                    \u26036 = this.func_175371_a(block);
                } else if (\u26037 == 22) {
                    \u26036 = \u26032.nextInt(2) == 0 ? this.func_175371_a(Blocks.diamond_ore) : this.func_175371_a(Blocks.redstone_ore);
                } else if (\u26037 == 10) {
                    \u26036 = this.func_175371_a(Blocks.iron_ore);
                } else if (\u26037 == 8) {
                    \u26036 = this.func_175371_a(Blocks.coal_ore);
                } else if (\u26037 > 4) {
                    \u26036 = this.func_175371_a(Blocks.stone);
                } else if (\u26037 > 0) {
                    \u26036 = this.func_175371_a(Blocks.dirt);
                }
                this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                this.drawTexturedModalRect(\u26035 * 16 - \u2603, n4 * 16 - \u2603, \u26036, 16, 16);
                ++\u26035;
            }
            ++n4;
        }
        GlStateManager.enableDepth();
        GlStateManager.depthFunc(515);
        this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
        for (n4 = 0; n4 < AchievementList.achievementList.size(); ++n4) {
            Achievement achievement = AchievementList.achievementList.get(n4);
            if (achievement.parentAchievement == null) continue;
            \u26035 = achievement.displayColumn * 24 - n5 + 11;
            \u26037 = achievement.displayRow * 24 - \u2603 + 11;
            int \u26038 = achievement.parentAchievement.displayColumn * 24 - n5 + 11;
            int \u26039 = achievement.parentAchievement.displayRow * 24 - \u2603 + 11;
            \u260310 = this.statFileWriter.hasAchievementUnlocked(achievement) ? 1 : 0;
            \u260311 = this.statFileWriter.canUnlockAchievement(achievement);
            int \u260312 = this.statFileWriter.func_150874_c(achievement);
            if (\u260312 > 4) continue;
            \u260313 = -16777216;
            if (\u260310 != 0) {
                \u260313 = -6250336;
            } else if (\u260311 != 0) {
                \u260313 = -16711936;
            }
            this.drawHorizontalLine(\u26035, \u26038, \u26037, \u260313);
            this.drawVerticalLine(\u26038, \u26037, \u26039, \u260313);
            if (\u26035 > \u26038) {
                this.drawTexturedModalRect(\u26035 - 11 - 7, \u26037 - 5, 114, 234, 7, 11);
                continue;
            }
            if (\u26035 < \u26038) {
                this.drawTexturedModalRect(\u26035 + 11, \u26037 - 5, 107, 234, 7, 11);
                continue;
            }
            if (\u26037 > \u26039) {
                this.drawTexturedModalRect(\u26035 - 5, \u26037 - 11 - 7, 96, 234, 11, 7);
                continue;
            }
            if (\u26037 >= \u26039) continue;
            this.drawTexturedModalRect(\u26035 - 5, \u26037 + 11, 96, 241, 11, 7);
        }
        \u2603 = null;
        float f3 = (float)(n - \u2603) * this.field_146570_r;
        \u2603 = (float)(n2 - \u2603) * this.field_146570_r;
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableColorMaterial();
        for (\u26037 = 0; \u26037 < AchievementList.achievementList.size(); ++\u26037) {
            float f4;
            Achievement achievement = AchievementList.achievementList.get(\u26037);
            int \u260314 = achievement.displayColumn * 24 - n5;
            \u260310 = achievement.displayRow * 24 - \u2603;
            if (\u260314 < -24 || \u260310 < -24 || !((float)\u260314 <= 224.0f * this.field_146570_r) || !((float)\u260310 <= 155.0f * this.field_146570_r)) continue;
            \u260311 = this.statFileWriter.func_150874_c(achievement);
            if (this.statFileWriter.hasAchievementUnlocked(achievement)) {
                f4 = 0.75f;
                GlStateManager.color(f4, f4, f4, 1.0f);
            } else if (this.statFileWriter.canUnlockAchievement(achievement)) {
                f4 = 1.0f;
                GlStateManager.color(f4, f4, f4, 1.0f);
            } else if (\u260311 < 3) {
                f4 = 0.3f;
                GlStateManager.color(f4, f4, f4, 1.0f);
            } else if (\u260311 == 3) {
                f4 = 0.2f;
                GlStateManager.color(f4, f4, f4, 1.0f);
            } else {
                if (\u260311 != 4) continue;
                f4 = 0.1f;
                GlStateManager.color(f4, f4, f4, 1.0f);
            }
            this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
            if (achievement.getSpecial()) {
                this.drawTexturedModalRect(\u260314 - 2, \u260310 - 2, 26, 202, 26, 26);
            } else {
                this.drawTexturedModalRect(\u260314 - 2, \u260310 - 2, 0, 202, 26, 26);
            }
            if (!this.statFileWriter.canUnlockAchievement(achievement)) {
                f4 = 0.1f;
                GlStateManager.color(f4, f4, f4, 1.0f);
                this.itemRender.isNotRenderingEffectsInGUI(false);
            }
            GlStateManager.enableLighting();
            GlStateManager.enableCull();
            this.itemRender.renderItemAndEffectIntoGUI(achievement.theItemStack, \u260314 + 3, \u260310 + 3);
            GlStateManager.blendFunc(770, 771);
            GlStateManager.disableLighting();
            if (!this.statFileWriter.canUnlockAchievement(achievement)) {
                this.itemRender.isNotRenderingEffectsInGUI(true);
            }
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            if (!(f3 >= (float)\u260314) || !(f3 <= (float)(\u260314 + 22)) || !(\u2603 >= (float)\u260310) || !(\u2603 <= (float)(\u260310 + 22))) continue;
            \u2603 = achievement;
        }
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
        this.drawTexturedModalRect(n3, \u2603, 0, 0, this.field_146555_f, this.field_146557_g);
        this.zLevel = 0.0f;
        GlStateManager.depthFunc(515);
        GlStateManager.disableDepth();
        GlStateManager.enableTexture2D();
        super.drawScreen(n, n2, f);
        if (\u2603 != null) {
            String string = \u2603.getStatName().getUnformattedText();
            \u2603 = \u2603.getDescription();
            int \u260315 = n + 12;
            \u260310 = n2 - 4;
            \u260311 = this.statFileWriter.func_150874_c(\u2603);
            if (this.statFileWriter.canUnlockAchievement(\u2603)) {
                int n6 = Math.max(this.fontRendererObj.getStringWidth(string), 120);
                \u260313 = this.fontRendererObj.splitStringWidth(\u2603, n6);
                if (this.statFileWriter.hasAchievementUnlocked(\u2603)) {
                    \u260313 += 12;
                }
                this.drawGradientRect(\u260315 - 3, \u260310 - 3, \u260315 + n6 + 3, \u260310 + \u260313 + 3 + 12, -1073741824, -1073741824);
                this.fontRendererObj.drawSplitString(\u2603, \u260315, \u260310 + 12, n6, -6250336);
                if (this.statFileWriter.hasAchievementUnlocked(\u2603)) {
                    this.fontRendererObj.drawStringWithShadow(I18n.format("achievement.taken", new Object[0]), \u260315, \u260310 + \u260313 + 4, -7302913);
                }
            } else if (\u260311 == 3) {
                string = I18n.format("achievement.unknown", new Object[0]);
                int \u260316 = Math.max(this.fontRendererObj.getStringWidth(string), 120);
                \u2603 = new ChatComponentTranslation("achievement.requires", \u2603.parentAchievement.getStatName()).getUnformattedText();
                int \u260317 = this.fontRendererObj.splitStringWidth(\u2603, \u260316);
                this.drawGradientRect(\u260315 - 3, \u260310 - 3, \u260315 + \u260316 + 3, \u260310 + \u260317 + 12 + 3, -1073741824, -1073741824);
                this.fontRendererObj.drawSplitString(\u2603, \u260315, \u260310 + 12, \u260316, -9416624);
            } else if (\u260311 < 3) {
                int \u260318 = Math.max(this.fontRendererObj.getStringWidth(string), 120);
                \u2603 = new ChatComponentTranslation("achievement.requires", \u2603.parentAchievement.getStatName()).getUnformattedText();
                int \u260319 = this.fontRendererObj.splitStringWidth(\u2603, \u260318);
                this.drawGradientRect(\u260315 - 3, \u260310 - 3, \u260315 + \u260318 + 3, \u260310 + \u260319 + 12 + 3, -1073741824, -1073741824);
                this.fontRendererObj.drawSplitString(\u2603, \u260315, \u260310 + 12, \u260318, -9416624);
            } else {
                string = null;
            }
            if (string != null) {
                this.fontRendererObj.drawStringWithShadow(string, \u260315, \u260310, this.statFileWriter.canUnlockAchievement(\u2603) ? (\u2603.getSpecial() ? -128 : -1) : (\u2603.getSpecial() ? -8355776 : -8355712));
            }
        }
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
        RenderHelper.disableStandardItemLighting();
    }

    private TextureAtlasSprite func_175371_a(Block block) {
        return Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(block.getDefaultState());
    }

    @Override
    public boolean doesGuiPauseGame() {
        return !this.loadingAchievements;
    }
}

