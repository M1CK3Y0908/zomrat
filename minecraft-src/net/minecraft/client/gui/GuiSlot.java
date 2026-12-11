/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.input.Mouse
 */
package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Mouse;

public abstract class GuiSlot {
    protected final Minecraft mc;
    protected int width;
    protected int height;
    protected int top;
    protected int bottom;
    protected int right;
    protected int left;
    protected final int slotHeight;
    private int scrollUpButtonID;
    private int scrollDownButtonID;
    protected int mouseX;
    protected int mouseY;
    protected boolean field_148163_i = true;
    protected int initialClickY = -2;
    protected float scrollMultiplier;
    protected float amountScrolled;
    protected int selectedElement = -1;
    protected long lastClicked;
    protected boolean field_178041_q = true;
    protected boolean showSelectionBox = true;
    protected boolean hasListHeader;
    protected int headerPadding;
    private boolean enabled = true;

    public GuiSlot(Minecraft minecraft, int n, int n2, int n3, int n4, int n5) {
        this.mc = minecraft;
        this.width = n;
        this.height = n2;
        this.top = n3;
        this.bottom = n4;
        this.slotHeight = n5;
        this.left = 0;
        this.right = n;
    }

    public void setDimensions(int n, int n2, int n3, int n4) {
        this.width = n;
        this.height = n2;
        this.top = n3;
        this.bottom = n4;
        this.left = 0;
        this.right = n;
    }

    public void setShowSelectionBox(boolean bl) {
        this.showSelectionBox = bl;
    }

    protected void setHasListHeader(boolean bl, int n) {
        this.hasListHeader = bl;
        this.headerPadding = n;
        if (!bl) {
            this.headerPadding = 0;
        }
    }

    protected abstract int getSize();

    protected abstract void elementClicked(int var1, boolean var2, int var3, int var4);

    protected abstract boolean isSelected(int var1);

    protected int getContentHeight() {
        return this.getSize() * this.slotHeight + this.headerPadding;
    }

    protected abstract void drawBackground();

    protected void func_178040_a(int n, int n2, int n3) {
    }

    protected abstract void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6);

    protected void drawListHeader(int n, int n2, Tessellator tessellator) {
    }

    protected void func_148132_a(int n, int n2) {
    }

    protected void func_148142_b(int n, int n2) {
    }

    public int getSlotIndexFromScreenCoords(int n, int n2) {
        \u2603 = this.left + this.width / 2 - this.getListWidth() / 2;
        \u2603 = this.left + this.width / 2 + this.getListWidth() / 2;
        \u2603 = n2 - this.top - this.headerPadding + (int)this.amountScrolled - 4;
        \u2603 = \u2603 / this.slotHeight;
        if (n < this.getScrollBarX() && n >= \u2603 && n <= \u2603 && \u2603 >= 0 && \u2603 >= 0 && \u2603 < this.getSize()) {
            return \u2603;
        }
        return -1;
    }

    public void registerScrollButtons(int n, int n2) {
        this.scrollUpButtonID = n;
        this.scrollDownButtonID = n2;
    }

    protected void bindAmountScrolled() {
        this.amountScrolled = MathHelper.clamp_float(this.amountScrolled, 0.0f, this.func_148135_f());
    }

    public int func_148135_f() {
        return Math.max(0, this.getContentHeight() - (this.bottom - this.top - 4));
    }

    public int getAmountScrolled() {
        return (int)this.amountScrolled;
    }

    public boolean isMouseYWithinSlotBounds(int n) {
        return n >= this.top && n <= this.bottom && this.mouseX >= this.left && this.mouseX <= this.right;
    }

    public void scrollBy(int n) {
        this.amountScrolled += (float)n;
        this.bindAmountScrolled();
        this.initialClickY = -2;
    }

    public void actionPerformed(GuiButton guiButton) {
        if (!guiButton.enabled) {
            return;
        }
        if (guiButton.id == this.scrollUpButtonID) {
            this.amountScrolled -= (float)(this.slotHeight * 2 / 3);
            this.initialClickY = -2;
            this.bindAmountScrolled();
        } else if (guiButton.id == this.scrollDownButtonID) {
            this.amountScrolled += (float)(this.slotHeight * 2 / 3);
            this.initialClickY = -2;
            this.bindAmountScrolled();
        }
    }

    public void drawScreen(int n, int n2, float f) {
        if (!this.field_178041_q) {
            return;
        }
        this.mouseX = n;
        this.mouseY = n2;
        this.drawBackground();
        int n3 = this.getScrollBarX();
        \u2603 = n3 + 6;
        this.bindAmountScrolled();
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        float \u26034 = 32.0f;
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26033.pos(this.left, this.bottom, 0.0).tex((float)this.left / \u26034, (float)(this.bottom + (int)this.amountScrolled) / \u26034).color(32, 32, 32, 255).endVertex();
        \u26033.pos(this.right, this.bottom, 0.0).tex((float)this.right / \u26034, (float)(this.bottom + (int)this.amountScrolled) / \u26034).color(32, 32, 32, 255).endVertex();
        \u26033.pos(this.right, this.top, 0.0).tex((float)this.right / \u26034, (float)(this.top + (int)this.amountScrolled) / \u26034).color(32, 32, 32, 255).endVertex();
        \u26033.pos(this.left, this.top, 0.0).tex((float)this.left / \u26034, (float)(this.top + (int)this.amountScrolled) / \u26034).color(32, 32, 32, 255).endVertex();
        \u26032.draw();
        \u2603 = this.left + (this.width / 2 - this.getListWidth() / 2 + 2);
        \u2603 = this.top + 4 - (int)this.amountScrolled;
        if (this.hasListHeader) {
            this.drawListHeader(\u2603, \u2603, \u26032);
        }
        this.drawSelectionBox(\u2603, \u2603, n, n2);
        GlStateManager.disableDepth();
        \u2603 = 4;
        this.overlayBackground(0, this.top, 255, 255);
        this.overlayBackground(this.bottom, this.height, 255, 255);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
        GlStateManager.disableAlpha();
        GlStateManager.shadeModel(7425);
        GlStateManager.disableTexture2D();
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26033.pos(this.left, this.top + \u2603, 0.0).tex(0.0, 1.0).color(0, 0, 0, 0).endVertex();
        \u26033.pos(this.right, this.top + \u2603, 0.0).tex(1.0, 1.0).color(0, 0, 0, 0).endVertex();
        \u26033.pos(this.right, this.top, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
        \u26033.pos(this.left, this.top, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
        \u26032.draw();
        \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26033.pos(this.left, this.bottom, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
        \u26033.pos(this.right, this.bottom, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
        \u26033.pos(this.right, this.bottom - \u2603, 0.0).tex(1.0, 0.0).color(0, 0, 0, 0).endVertex();
        \u26033.pos(this.left, this.bottom - \u2603, 0.0).tex(0.0, 0.0).color(0, 0, 0, 0).endVertex();
        \u26032.draw();
        \u2603 = this.func_148135_f();
        if (\u2603 > 0) {
            \u2603 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
            \u2603 = (int)this.amountScrolled * (this.bottom - this.top - (\u2603 = MathHelper.clamp_int(\u2603, 32, this.bottom - this.top - 8))) / \u2603 + this.top;
            if (\u2603 < this.top) {
                \u2603 = this.top;
            }
            \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            \u26033.pos(n3, this.bottom, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26033.pos(\u2603, this.bottom, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26033.pos(\u2603, this.top, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
            \u26033.pos(n3, this.top, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
            \u26032.draw();
            \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            \u26033.pos(n3, \u2603 + \u2603, 0.0).tex(0.0, 1.0).color(128, 128, 128, 255).endVertex();
            \u26033.pos(\u2603, \u2603 + \u2603, 0.0).tex(1.0, 1.0).color(128, 128, 128, 255).endVertex();
            \u26033.pos(\u2603, \u2603, 0.0).tex(1.0, 0.0).color(128, 128, 128, 255).endVertex();
            \u26033.pos(n3, \u2603, 0.0).tex(0.0, 0.0).color(128, 128, 128, 255).endVertex();
            \u26032.draw();
            \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            \u26033.pos(n3, \u2603 + \u2603 - 1, 0.0).tex(0.0, 1.0).color(192, 192, 192, 255).endVertex();
            \u26033.pos(\u2603 - 1, \u2603 + \u2603 - 1, 0.0).tex(1.0, 1.0).color(192, 192, 192, 255).endVertex();
            \u26033.pos(\u2603 - 1, \u2603, 0.0).tex(1.0, 0.0).color(192, 192, 192, 255).endVertex();
            \u26033.pos(n3, \u2603, 0.0).tex(0.0, 0.0).color(192, 192, 192, 255).endVertex();
            \u26032.draw();
        }
        this.func_148142_b(n, n2);
        GlStateManager.enableTexture2D();
        GlStateManager.shadeModel(7424);
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
    }

    public void handleMouseInput() {
        int n;
        if (!this.isMouseYWithinSlotBounds(this.mouseY)) {
            return;
        }
        if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState() && this.mouseY >= this.top && this.mouseY <= this.bottom) {
            n = (this.width - this.getListWidth()) / 2;
            \u2603 = (this.width + this.getListWidth()) / 2;
            \u2603 = this.mouseY - this.top - this.headerPadding + (int)this.amountScrolled - 4;
            \u2603 = \u2603 / this.slotHeight;
            if (\u2603 < this.getSize() && this.mouseX >= n && this.mouseX <= \u2603 && \u2603 >= 0 && \u2603 >= 0) {
                this.elementClicked(\u2603, false, this.mouseX, this.mouseY);
                this.selectedElement = \u2603;
            } else if (this.mouseX >= n && this.mouseX <= \u2603 && \u2603 < 0) {
                this.func_148132_a(this.mouseX - n, this.mouseY - this.top + (int)this.amountScrolled - 4);
            }
        }
        if (Mouse.isButtonDown((int)0) && this.getEnabled()) {
            if (this.initialClickY == -1) {
                n = 1;
                if (this.mouseY >= this.top && this.mouseY <= this.bottom) {
                    \u2603 = (this.width - this.getListWidth()) / 2;
                    \u2603 = (this.width + this.getListWidth()) / 2;
                    \u2603 = this.mouseY - this.top - this.headerPadding + (int)this.amountScrolled - 4;
                    \u2603 = \u2603 / this.slotHeight;
                    if (\u2603 < this.getSize() && this.mouseX >= \u2603 && this.mouseX <= \u2603 && \u2603 >= 0 && \u2603 >= 0) {
                        \u2603 = \u2603 == this.selectedElement && Minecraft.getSystemTime() - this.lastClicked < 250L ? 1 : 0;
                        this.elementClicked(\u2603, \u2603 != 0, this.mouseX, this.mouseY);
                        this.selectedElement = \u2603;
                        this.lastClicked = Minecraft.getSystemTime();
                    } else if (this.mouseX >= \u2603 && this.mouseX <= \u2603 && \u2603 < 0) {
                        this.func_148132_a(this.mouseX - \u2603, this.mouseY - this.top + (int)this.amountScrolled - 4);
                        n = 0;
                    }
                    \u2603 = this.getScrollBarX();
                    \u2603 = \u2603 + 6;
                    if (this.mouseX >= \u2603 && this.mouseX <= \u2603) {
                        this.scrollMultiplier = -1.0f;
                        \u2603 = this.func_148135_f();
                        if (\u2603 < 1) {
                            \u2603 = 1;
                        }
                        \u2603 = (int)((float)((this.bottom - this.top) * (this.bottom - this.top)) / (float)this.getContentHeight());
                        \u2603 = MathHelper.clamp_int(\u2603, 32, this.bottom - this.top - 8);
                        this.scrollMultiplier /= (float)(this.bottom - this.top - \u2603) / (float)\u2603;
                    } else {
                        this.scrollMultiplier = 1.0f;
                    }
                    this.initialClickY = n != 0 ? this.mouseY : -2;
                } else {
                    this.initialClickY = -2;
                }
            } else if (this.initialClickY >= 0) {
                this.amountScrolled -= (float)(this.mouseY - this.initialClickY) * this.scrollMultiplier;
                this.initialClickY = this.mouseY;
            }
        } else {
            this.initialClickY = -1;
        }
        n = Mouse.getEventDWheel();
        if (n != 0) {
            if (n > 0) {
                n = -1;
            } else if (n < 0) {
                n = 1;
            }
            this.amountScrolled += (float)(n * this.slotHeight / 2);
        }
    }

    public void setEnabled(boolean bl) {
        this.enabled = bl;
    }

    public boolean getEnabled() {
        return this.enabled;
    }

    public int getListWidth() {
        return 220;
    }

    protected void drawSelectionBox(int n, int n2, int n3, int n4) {
        \u2603 = this.getSize();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        for (int i = 0; i < \u2603; ++i) {
            \u2603 = n2 + i * this.slotHeight + this.headerPadding;
            \u2603 = this.slotHeight - 4;
            if (\u2603 > this.bottom || \u2603 + \u2603 < this.top) {
                this.func_178040_a(i, n, \u2603);
            }
            if (this.showSelectionBox && this.isSelected(i)) {
                \u2603 = this.left + (this.width / 2 - this.getListWidth() / 2);
                \u2603 = this.left + (this.width / 2 + this.getListWidth() / 2);
                GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                GlStateManager.disableTexture2D();
                \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
                \u26032.pos(\u2603, \u2603 + \u2603 + 2, 0.0).tex(0.0, 1.0).color(128, 128, 128, 255).endVertex();
                \u26032.pos(\u2603, \u2603 + \u2603 + 2, 0.0).tex(1.0, 1.0).color(128, 128, 128, 255).endVertex();
                \u26032.pos(\u2603, \u2603 - 2, 0.0).tex(1.0, 0.0).color(128, 128, 128, 255).endVertex();
                \u26032.pos(\u2603, \u2603 - 2, 0.0).tex(0.0, 0.0).color(128, 128, 128, 255).endVertex();
                \u26032.pos(\u2603 + 1, \u2603 + \u2603 + 1, 0.0).tex(0.0, 1.0).color(0, 0, 0, 255).endVertex();
                \u26032.pos(\u2603 - 1, \u2603 + \u2603 + 1, 0.0).tex(1.0, 1.0).color(0, 0, 0, 255).endVertex();
                \u26032.pos(\u2603 - 1, \u2603 - 1, 0.0).tex(1.0, 0.0).color(0, 0, 0, 255).endVertex();
                \u26032.pos(\u2603 + 1, \u2603 - 1, 0.0).tex(0.0, 0.0).color(0, 0, 0, 255).endVertex();
                tessellator.draw();
                GlStateManager.enableTexture2D();
            }
            this.drawSlot(i, n, \u2603, \u2603, n3, n4);
        }
    }

    protected int getScrollBarX() {
        return this.width / 2 + 124;
    }

    protected void overlayBackground(int n, int n2, int n3, int n4) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        float \u26033 = 32.0f;
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26032.pos(this.left, n2, 0.0).tex(0.0, (float)n2 / 32.0f).color(64, 64, 64, n4).endVertex();
        \u26032.pos(this.left + this.width, n2, 0.0).tex((float)this.width / 32.0f, (float)n2 / 32.0f).color(64, 64, 64, n4).endVertex();
        \u26032.pos(this.left + this.width, n, 0.0).tex((float)this.width / 32.0f, (float)n / 32.0f).color(64, 64, 64, n3).endVertex();
        \u26032.pos(this.left, n, 0.0).tex(0.0, (float)n / 32.0f).color(64, 64, 64, n3).endVertex();
        tessellator.draw();
    }

    public void setSlotXBoundsFromLeft(int n) {
        this.left = n;
        this.right = n + this.width;
    }

    public int getSlotHeight() {
        return this.slotHeight;
    }
}

