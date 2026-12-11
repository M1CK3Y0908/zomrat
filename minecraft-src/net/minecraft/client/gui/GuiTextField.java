/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.base.Predicates
 */
package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiPageButtonList;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.MathHelper;

public class GuiTextField
extends Gui {
    private final int id;
    private final FontRenderer fontRendererInstance;
    public int xPosition;
    public int yPosition;
    private final int width;
    private final int height;
    private String text = "";
    private int maxStringLength = 32;
    private int cursorCounter;
    private boolean enableBackgroundDrawing = true;
    private boolean canLoseFocus = true;
    private boolean isFocused;
    private boolean isEnabled = true;
    private int lineScrollOffset;
    private int cursorPosition;
    private int selectionEnd;
    private int enabledColor = 0xE0E0E0;
    private int disabledColor = 0x707070;
    private boolean visible = true;
    private GuiPageButtonList.GuiResponder field_175210_x;
    private Predicate<String> validator = Predicates.alwaysTrue();

    public GuiTextField(int n, FontRenderer fontRenderer, int n2, int n3, int n4, int n5) {
        this.id = n;
        this.fontRendererInstance = fontRenderer;
        this.xPosition = n2;
        this.yPosition = n3;
        this.width = n4;
        this.height = n5;
    }

    public void func_175207_a(GuiPageButtonList.GuiResponder guiResponder) {
        this.field_175210_x = guiResponder;
    }

    public void updateCursorCounter() {
        ++this.cursorCounter;
    }

    public void setText(String string) {
        if (!this.validator.apply((Object)string)) {
            return;
        }
        this.text = string.length() > this.maxStringLength ? string.substring(0, this.maxStringLength) : string;
        this.setCursorPositionEnd();
    }

    public String getText() {
        return this.text;
    }

    public String getSelectedText() {
        int n = this.cursorPosition < this.selectionEnd ? this.cursorPosition : this.selectionEnd;
        \u2603 = this.cursorPosition < this.selectionEnd ? this.selectionEnd : this.cursorPosition;
        return this.text.substring(n, \u2603);
    }

    public void setValidator(Predicate<String> predicate) {
        this.validator = predicate;
    }

    public void writeText(String string) {
        int \u26032;
        int n;
        String string2;
        string2 = "";
        \u2603 = ChatAllowedCharacters.filterAllowedCharacters(string);
        int n2 = this.cursorPosition < this.selectionEnd ? this.cursorPosition : this.selectionEnd;
        \u2603 = this.cursorPosition < this.selectionEnd ? this.selectionEnd : this.cursorPosition;
        n = this.maxStringLength - this.text.length() - (n2 - \u2603);
        \u26032 = 0;
        if (this.text.length() > 0) {
            string2 = string2 + this.text.substring(0, n2);
        }
        if (n < \u2603.length()) {
            string2 = string2 + \u2603.substring(0, n);
            \u26032 = n;
        } else {
            string2 = string2 + \u2603;
            \u26032 = \u2603.length();
        }
        if (this.text.length() > 0 && \u2603 < this.text.length()) {
            string2 = string2 + this.text.substring(\u2603);
        }
        if (!this.validator.apply((Object)string2)) {
            return;
        }
        this.text = string2;
        this.moveCursorBy(n2 - this.selectionEnd + \u26032);
        if (this.field_175210_x != null) {
            this.field_175210_x.func_175319_a(this.id, this.text);
        }
    }

    public void deleteWords(int n) {
        if (this.text.length() == 0) {
            return;
        }
        if (this.selectionEnd != this.cursorPosition) {
            this.writeText("");
            return;
        }
        this.deleteFromCursor(this.getNthWordFromCursor(n) - this.cursorPosition);
    }

    public void deleteFromCursor(int n) {
        if (this.text.length() == 0) {
            return;
        }
        if (this.selectionEnd != this.cursorPosition) {
            this.writeText("");
            return;
        }
        boolean bl = n < 0;
        int \u26032 = bl ? this.cursorPosition + n : this.cursorPosition;
        int \u26033 = bl ? this.cursorPosition : this.cursorPosition + n;
        String \u26034 = "";
        if (\u26032 >= 0) {
            \u26034 = this.text.substring(0, \u26032);
        }
        if (\u26033 < this.text.length()) {
            \u26034 = \u26034 + this.text.substring(\u26033);
        }
        if (!this.validator.apply((Object)\u26034)) {
            return;
        }
        this.text = \u26034;
        if (bl) {
            this.moveCursorBy(n);
        }
        if (this.field_175210_x != null) {
            this.field_175210_x.func_175319_a(this.id, this.text);
        }
    }

    public int getId() {
        return this.id;
    }

    public int getNthWordFromCursor(int n) {
        return this.getNthWordFromPos(n, this.getCursorPosition());
    }

    public int getNthWordFromPos(int n, int n2) {
        return this.func_146197_a(n, n2, true);
    }

    public int func_146197_a(int n, int n2, boolean bl) {
        int n3 = n2;
        boolean \u26032 = n < 0;
        \u2603 = Math.abs(n);
        for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
            if (\u26032) {
                while (bl && n3 > 0 && this.text.charAt(n3 - 1) == ' ') {
                    --n3;
                }
                while (n3 > 0 && this.text.charAt(n3 - 1) != ' ') {
                    --n3;
                }
                continue;
            }
            \u2603 = this.text.length();
            if ((n3 = this.text.indexOf(32, n3)) == -1) {
                n3 = \u2603;
                continue;
            }
            while (bl && n3 < \u2603 && this.text.charAt(n3) == ' ') {
                ++n3;
            }
        }
        return n3;
    }

    public void moveCursorBy(int n) {
        this.setCursorPosition(this.selectionEnd + n);
    }

    public void setCursorPosition(int n) {
        this.cursorPosition = n;
        \u2603 = this.text.length();
        this.cursorPosition = MathHelper.clamp_int(this.cursorPosition, 0, \u2603);
        this.setSelectionPos(this.cursorPosition);
    }

    public void setCursorPositionZero() {
        this.setCursorPosition(0);
    }

    public void setCursorPositionEnd() {
        this.setCursorPosition(this.text.length());
    }

    public boolean textboxKeyTyped(char c, int n) {
        if (!this.isFocused) {
            return false;
        }
        if (GuiScreen.isKeyComboCtrlA(n)) {
            this.setCursorPositionEnd();
            this.setSelectionPos(0);
            return true;
        }
        if (GuiScreen.isKeyComboCtrlC(n)) {
            GuiScreen.setClipboardString(this.getSelectedText());
            return true;
        }
        if (GuiScreen.isKeyComboCtrlV(n)) {
            if (this.isEnabled) {
                this.writeText(GuiScreen.getClipboardString());
            }
            return true;
        }
        if (GuiScreen.isKeyComboCtrlX(n)) {
            GuiScreen.setClipboardString(this.getSelectedText());
            if (this.isEnabled) {
                this.writeText("");
            }
            return true;
        }
        switch (n) {
            case 203: {
                if (GuiScreen.isShiftKeyDown()) {
                    if (GuiScreen.isCtrlKeyDown()) {
                        this.setSelectionPos(this.getNthWordFromPos(-1, this.getSelectionEnd()));
                    } else {
                        this.setSelectionPos(this.getSelectionEnd() - 1);
                    }
                } else if (GuiScreen.isCtrlKeyDown()) {
                    this.setCursorPosition(this.getNthWordFromCursor(-1));
                } else {
                    this.moveCursorBy(-1);
                }
                return true;
            }
            case 205: {
                if (GuiScreen.isShiftKeyDown()) {
                    if (GuiScreen.isCtrlKeyDown()) {
                        this.setSelectionPos(this.getNthWordFromPos(1, this.getSelectionEnd()));
                    } else {
                        this.setSelectionPos(this.getSelectionEnd() + 1);
                    }
                } else if (GuiScreen.isCtrlKeyDown()) {
                    this.setCursorPosition(this.getNthWordFromCursor(1));
                } else {
                    this.moveCursorBy(1);
                }
                return true;
            }
            case 14: {
                if (GuiScreen.isCtrlKeyDown()) {
                    if (this.isEnabled) {
                        this.deleteWords(-1);
                    }
                } else if (this.isEnabled) {
                    this.deleteFromCursor(-1);
                }
                return true;
            }
            case 211: {
                if (GuiScreen.isCtrlKeyDown()) {
                    if (this.isEnabled) {
                        this.deleteWords(1);
                    }
                } else if (this.isEnabled) {
                    this.deleteFromCursor(1);
                }
                return true;
            }
            case 199: {
                if (GuiScreen.isShiftKeyDown()) {
                    this.setSelectionPos(0);
                } else {
                    this.setCursorPositionZero();
                }
                return true;
            }
            case 207: {
                if (GuiScreen.isShiftKeyDown()) {
                    this.setSelectionPos(this.text.length());
                } else {
                    this.setCursorPositionEnd();
                }
                return true;
            }
        }
        if (ChatAllowedCharacters.isAllowedCharacter(c)) {
            if (this.isEnabled) {
                this.writeText(Character.toString(c));
            }
            return true;
        }
        return false;
    }

    public void mouseClicked(int n, int n2, int n3) {
        boolean bl = \u2603 = n >= this.xPosition && n < this.xPosition + this.width && n2 >= this.yPosition && n2 < this.yPosition + this.height;
        if (this.canLoseFocus) {
            this.setFocused(\u2603);
        }
        if (this.isFocused && \u2603 && n3 == 0) {
            \u2603 = n - this.xPosition;
            if (this.enableBackgroundDrawing) {
                \u2603 -= 4;
            }
            String string = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
            this.setCursorPosition(this.fontRendererInstance.trimStringToWidth(string, \u2603).length() + this.lineScrollOffset);
        }
    }

    public void drawTextBox() {
        int \u26035;
        if (!this.getVisible()) {
            return;
        }
        if (this.getEnableBackgroundDrawing()) {
            GuiTextField.drawRect(this.xPosition - 1, this.yPosition - 1, this.xPosition + this.width + 1, this.yPosition + this.height + 1, -6250336);
            GuiTextField.drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, -16777216);
        }
        int n = this.isEnabled ? this.enabledColor : this.disabledColor;
        \u2603 = this.cursorPosition - this.lineScrollOffset;
        \u2603 = this.selectionEnd - this.lineScrollOffset;
        String \u26032 = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), this.getWidth());
        boolean \u26033 = \u2603 >= 0 && \u2603 <= \u26032.length();
        boolean \u26034 = this.isFocused && this.cursorCounter / 6 % 2 == 0 && \u26033;
        \u2603 = this.enableBackgroundDrawing ? this.xPosition + 4 : this.xPosition;
        \u2603 = this.enableBackgroundDrawing ? this.yPosition + (this.height - 8) / 2 : this.yPosition;
        \u26035 = \u2603;
        if (\u2603 > \u26032.length()) {
            \u2603 = \u26032.length();
        }
        if (\u26032.length() > 0) {
            String string = \u26033 ? \u26032.substring(0, \u2603) : \u26032;
            \u26035 = this.fontRendererInstance.drawStringWithShadow(string, \u26035, \u2603, n);
        }
        boolean bl = this.cursorPosition < this.text.length() || this.text.length() >= this.getMaxStringLength();
        int \u26036 = \u26035;
        if (!\u26033) {
            \u26036 = \u2603 > 0 ? \u2603 + this.width : \u2603;
        } else if (bl) {
            --\u26036;
            --\u26035;
        }
        if (\u26032.length() > 0 && \u26033 && \u2603 < \u26032.length()) {
            \u26035 = this.fontRendererInstance.drawStringWithShadow(\u26032.substring(\u2603), \u26035, \u2603, n);
        }
        if (\u26034) {
            if (bl) {
                Gui.drawRect(\u26036, \u2603 - 1, \u26036 + 1, \u2603 + 1 + this.fontRendererInstance.FONT_HEIGHT, -3092272);
            } else {
                this.fontRendererInstance.drawStringWithShadow("_", \u26036, \u2603, n);
            }
        }
        if (\u2603 != \u2603) {
            int n2 = \u2603 + this.fontRendererInstance.getStringWidth(\u26032.substring(0, \u2603));
            this.drawCursorVertical(\u26036, \u2603 - 1, n2 - 1, \u2603 + 1 + this.fontRendererInstance.FONT_HEIGHT);
        }
    }

    private void drawCursorVertical(int n, int n2, int n3, int n4) {
        if (n < n3) {
            \u2603 = n;
            n = n3;
            n3 = \u2603;
        }
        if (n2 < n4) {
            \u2603 = n2;
            n2 = n4;
            n4 = \u2603;
        }
        if (n3 > this.xPosition + this.width) {
            n3 = this.xPosition + this.width;
        }
        if (n > this.xPosition + this.width) {
            n = this.xPosition + this.width;
        }
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        GlStateManager.color(0.0f, 0.0f, 255.0f, 255.0f);
        GlStateManager.disableTexture2D();
        GlStateManager.enableColorLogic();
        GlStateManager.colorLogicOp(5387);
        \u26032.begin(7, DefaultVertexFormats.POSITION);
        \u26032.pos(n, n4, 0.0).endVertex();
        \u26032.pos(n3, n4, 0.0).endVertex();
        \u26032.pos(n3, n2, 0.0).endVertex();
        \u26032.pos(n, n2, 0.0).endVertex();
        tessellator.draw();
        GlStateManager.disableColorLogic();
        GlStateManager.enableTexture2D();
    }

    public void setMaxStringLength(int n) {
        this.maxStringLength = n;
        if (this.text.length() > n) {
            this.text = this.text.substring(0, n);
        }
    }

    public int getMaxStringLength() {
        return this.maxStringLength;
    }

    public int getCursorPosition() {
        return this.cursorPosition;
    }

    public boolean getEnableBackgroundDrawing() {
        return this.enableBackgroundDrawing;
    }

    public void setEnableBackgroundDrawing(boolean bl) {
        this.enableBackgroundDrawing = bl;
    }

    public void setTextColor(int n) {
        this.enabledColor = n;
    }

    public void setDisabledTextColour(int n) {
        this.disabledColor = n;
    }

    public void setFocused(boolean bl) {
        if (bl && !this.isFocused) {
            this.cursorCounter = 0;
        }
        this.isFocused = bl;
    }

    public boolean isFocused() {
        return this.isFocused;
    }

    public void setEnabled(boolean bl) {
        this.isEnabled = bl;
    }

    public int getSelectionEnd() {
        return this.selectionEnd;
    }

    public int getWidth() {
        return this.getEnableBackgroundDrawing() ? this.width - 8 : this.width;
    }

    public void setSelectionPos(int n) {
        \u2603 = this.text.length();
        if (n > \u2603) {
            n = \u2603;
        }
        if (n < 0) {
            n = 0;
        }
        this.selectionEnd = n;
        if (this.fontRendererInstance != null) {
            if (this.lineScrollOffset > \u2603) {
                this.lineScrollOffset = \u2603;
            }
            \u2603 = this.getWidth();
            String string = this.fontRendererInstance.trimStringToWidth(this.text.substring(this.lineScrollOffset), \u2603);
            int \u26032 = string.length() + this.lineScrollOffset;
            if (n == this.lineScrollOffset) {
                this.lineScrollOffset -= this.fontRendererInstance.trimStringToWidth(this.text, \u2603, true).length();
            }
            if (n > \u26032) {
                this.lineScrollOffset += n - \u26032;
            } else if (n <= this.lineScrollOffset) {
                this.lineScrollOffset -= this.lineScrollOffset - n;
            }
            this.lineScrollOffset = MathHelper.clamp_int(this.lineScrollOffset, 0, \u2603);
        }
    }

    public void setCanLoseFocus(boolean bl) {
        this.canLoseFocus = bl;
    }

    public boolean getVisible() {
        return this.visible;
    }

    public void setVisible(boolean bl) {
        this.visible = bl;
    }
}

