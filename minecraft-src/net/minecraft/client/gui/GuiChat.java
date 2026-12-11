/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.input.Keyboard
 *  org.lwjgl.input.Mouse
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class GuiChat
extends GuiScreen {
    private static final Logger logger = LogManager.getLogger();
    private String historyBuffer = "";
    private int sentHistoryCursor = -1;
    private boolean playerNamesFound;
    private boolean waitingOnAutocomplete;
    private int autocompleteIndex;
    private List<String> foundPlayerNames = Lists.newArrayList();
    protected GuiTextField inputField;
    private String defaultInputFieldText = "";

    public GuiChat() {
    }

    public GuiChat(String string) {
        this.defaultInputFieldText = string;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents((boolean)true);
        this.sentHistoryCursor = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
        this.inputField = new GuiTextField(0, this.fontRendererObj, 4, this.height - 12, this.width - 4, 12);
        this.inputField.setMaxStringLength(100);
        this.inputField.setEnableBackgroundDrawing(false);
        this.inputField.setFocused(true);
        this.inputField.setText(this.defaultInputFieldText);
        this.inputField.setCanLoseFocus(false);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents((boolean)false);
        this.mc.ingameGUI.getChatGUI().resetScroll();
    }

    @Override
    public void updateScreen() {
        this.inputField.updateCursorCounter();
    }

    @Override
    protected void keyTyped(char c, int n2) {
        int n2;
        this.waitingOnAutocomplete = false;
        if (n2 == 15) {
            this.autocompletePlayerNames();
        } else {
            this.playerNamesFound = false;
        }
        if (n2 == 1) {
            this.mc.displayGuiScreen(null);
        } else if (n2 == 28 || n2 == 156) {
            String string = this.inputField.getText().trim();
            if (string.length() > 0) {
                this.sendChatMessage(string);
            }
            this.mc.displayGuiScreen(null);
        } else if (n2 == 200) {
            this.getSentHistory(-1);
        } else if (n2 == 208) {
            this.getSentHistory(1);
        } else if (n2 == 201) {
            this.mc.ingameGUI.getChatGUI().scroll(this.mc.ingameGUI.getChatGUI().getLineCount() - 1);
        } else if (n2 == 209) {
            this.mc.ingameGUI.getChatGUI().scroll(-this.mc.ingameGUI.getChatGUI().getLineCount() + 1);
        } else {
            this.inputField.textboxKeyTyped(c, n2);
        }
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int n = Mouse.getEventDWheel();
        if (n != 0) {
            if (n > 1) {
                n = 1;
            }
            if (n < -1) {
                n = -1;
            }
            if (!GuiChat.isShiftKeyDown()) {
                n *= 7;
            }
            this.mc.ingameGUI.getChatGUI().scroll(n);
        }
    }

    @Override
    protected void mouseClicked(int n, int n2, int n3) {
        if (n3 == 0 && this.handleComponentClick(\u2603 = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY()))) {
            return;
        }
        this.inputField.mouseClicked(n, n2, n3);
        super.mouseClicked(n, n2, n3);
    }

    @Override
    protected void setText(String string, boolean bl) {
        if (bl) {
            this.inputField.setText(string);
        } else {
            this.inputField.writeText(string);
        }
    }

    public void autocompletePlayerNames() {
        if (this.playerNamesFound) {
            this.inputField.deleteFromCursor(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());
            if (this.autocompleteIndex >= this.foundPlayerNames.size()) {
                this.autocompleteIndex = 0;
            }
        } else {
            int n = this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false);
            this.foundPlayerNames.clear();
            this.autocompleteIndex = 0;
            String \u26032 = this.inputField.getText().substring(n).toLowerCase();
            String \u26033 = this.inputField.getText().substring(0, this.inputField.getCursorPosition());
            this.sendAutocompleteRequest(\u26033, \u26032);
            if (this.foundPlayerNames.isEmpty()) {
                return;
            }
            this.playerNamesFound = true;
            this.inputField.deleteFromCursor(n - this.inputField.getCursorPosition());
        }
        if (this.foundPlayerNames.size() > 1) {
            StringBuilder \u26034 = new StringBuilder();
            for (String \u26033 : this.foundPlayerNames) {
                if (\u26034.length() > 0) {
                    \u26034.append(", ");
                }
                \u26034.append(\u26033);
            }
            this.mc.ingameGUI.getChatGUI().printChatMessageWithOptionalDeletion(new ChatComponentText(\u26034.toString()), 1);
        }
        this.inputField.writeText(this.foundPlayerNames.get(this.autocompleteIndex++));
    }

    private void sendAutocompleteRequest(String string, String string2) {
        if (string.length() < 1) {
            return;
        }
        BlockPos blockPos = null;
        if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            blockPos = this.mc.objectMouseOver.getBlockPos();
        }
        this.mc.thePlayer.sendQueue.addToSendQueue(new C14PacketTabComplete(string, blockPos));
        this.waitingOnAutocomplete = true;
    }

    public void getSentHistory(int n) {
        \u2603 = this.sentHistoryCursor + n;
        \u2603 = this.mc.ingameGUI.getChatGUI().getSentMessages().size();
        if ((\u2603 = MathHelper.clamp_int(\u2603, 0, \u2603)) == this.sentHistoryCursor) {
            return;
        }
        if (\u2603 == \u2603) {
            this.sentHistoryCursor = \u2603;
            this.inputField.setText(this.historyBuffer);
            return;
        }
        if (this.sentHistoryCursor == \u2603) {
            this.historyBuffer = this.inputField.getText();
        }
        this.inputField.setText(this.mc.ingameGUI.getChatGUI().getSentMessages().get(\u2603));
        this.sentHistoryCursor = \u2603;
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        GuiChat.drawRect(2, this.height - 14, this.width - 2, this.height - 2, Integer.MIN_VALUE);
        this.inputField.drawTextBox();
        IChatComponent iChatComponent = this.mc.ingameGUI.getChatGUI().getChatComponent(Mouse.getX(), Mouse.getY());
        if (iChatComponent != null && iChatComponent.getChatStyle().getChatHoverEvent() != null) {
            this.handleComponentHover(iChatComponent, n, n2);
        }
        super.drawScreen(n, n2, f);
    }

    public void onAutocompleteResponse(String[] stringArray) {
        if (this.waitingOnAutocomplete) {
            this.playerNamesFound = false;
            this.foundPlayerNames.clear();
            for (String string : stringArray) {
                if (string.length() <= 0) continue;
                this.foundPlayerNames.add(string);
            }
            String string = this.inputField.getText().substring(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false));
            \u2603 = StringUtils.getCommonPrefix((String[])stringArray);
            if (\u2603.length() > 0 && !string.equalsIgnoreCase(\u2603)) {
                this.inputField.deleteFromCursor(this.inputField.func_146197_a(-1, this.inputField.getCursorPosition(), false) - this.inputField.getCursorPosition());
                this.inputField.writeText(\u2603);
            } else if (this.foundPlayerNames.size() > 0) {
                this.playerNamesFound = true;
                this.autocompletePlayerNames();
            }
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}

