/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Splitter
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.input.Keyboard
 *  org.lwjgl.input.Mouse
 *  tv.twitch.chat.ChatUserInfo
 */
package net.minecraft.client.gui;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.gui.stream.GuiTwitchUserMode;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityList;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import tv.twitch.chat.ChatUserInfo;

public abstract class GuiScreen
extends Gui
implements GuiYesNoCallback {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<String> PROTOCOLS = Sets.newHashSet((Object[])new String[]{"http", "https"});
    private static final Splitter NEWLINE_SPLITTER = Splitter.on((char)'\n');
    protected Minecraft mc;
    protected RenderItem itemRender;
    public int width;
    public int height;
    protected List<GuiButton> buttonList = Lists.newArrayList();
    protected List<GuiLabel> labelList = Lists.newArrayList();
    public boolean allowUserInput;
    protected FontRenderer fontRendererObj;
    private GuiButton selectedButton;
    private int eventButton;
    private long lastMouseEvent;
    private int touchValue;
    private URI clickedLinkURI;

    public void drawScreen(int n, int n2, float f) {
        int n3;
        for (n3 = 0; n3 < this.buttonList.size(); ++n3) {
            this.buttonList.get(n3).drawButton(this.mc, n, n2);
        }
        for (n3 = 0; n3 < this.labelList.size(); ++n3) {
            this.labelList.get(n3).drawLabel(this.mc, n, n2);
        }
    }

    protected void keyTyped(char c, int n) {
        if (n == 1) {
            this.mc.displayGuiScreen(null);
            if (this.mc.currentScreen == null) {
                this.mc.setIngameFocus();
            }
        }
    }

    public static String getClipboardString() {
        try {
            Transferable transferable = Toolkit.getDefaultToolkit().getSystemClipboard().getContents(null);
            if (transferable != null && transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                return (String)transferable.getTransferData(DataFlavor.stringFlavor);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        return "";
    }

    public static void setClipboardString(String string) {
        if (StringUtils.isEmpty((CharSequence)string)) {
            return;
        }
        try {
            StringSelection stringSelection = new StringSelection(string);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(stringSelection, null);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    protected void renderToolTip(ItemStack itemStack, int n, int n2) {
        List<String> list = itemStack.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);
        for (int i = 0; i < list.size(); ++i) {
            if (i == 0) {
                list.set(i, (Object)((Object)itemStack.getRarity().rarityColor) + list.get(i));
                continue;
            }
            list.set(i, (Object)((Object)EnumChatFormatting.GRAY) + list.get(i));
        }
        this.drawHoveringText(list, n, n2);
    }

    protected void drawCreativeTabHoveringText(String string, int n, int n2) {
        this.drawHoveringText(Arrays.asList(string), n, n2);
    }

    protected void drawHoveringText(List<String> list, int n3, int n2) {
        int n3;
        if (list.isEmpty()) {
            return;
        }
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        \u2603 = 0;
        for (String string : list) {
            int n4 = this.fontRendererObj.getStringWidth(string);
            if (n4 <= \u2603) continue;
            \u2603 = n4;
        }
        \u2603 = n3 + 12;
        \u2603 = n2 - 12;
        n4 = \u2603;
        \u2603 = 8;
        if (list.size() > 1) {
            \u2603 += 2 + (list.size() - 1) * 10;
        }
        if (\u2603 + \u2603 > this.width) {
            \u2603 -= 28 + \u2603;
        }
        if (\u2603 + \u2603 + 6 > this.height) {
            \u2603 = this.height - \u2603 - 6;
        }
        this.zLevel = 300.0f;
        this.itemRender.zLevel = 300.0f;
        \u2603 = -267386864;
        this.drawGradientRect(\u2603 - 3, \u2603 - 4, \u2603 + n4 + 3, \u2603 - 3, \u2603, \u2603);
        this.drawGradientRect(\u2603 - 3, \u2603 + \u2603 + 3, \u2603 + n4 + 3, \u2603 + \u2603 + 4, \u2603, \u2603);
        this.drawGradientRect(\u2603 - 3, \u2603 - 3, \u2603 + n4 + 3, \u2603 + \u2603 + 3, \u2603, \u2603);
        this.drawGradientRect(\u2603 - 4, \u2603 - 3, \u2603 - 3, \u2603 + \u2603 + 3, \u2603, \u2603);
        this.drawGradientRect(\u2603 + n4 + 3, \u2603 - 3, \u2603 + n4 + 4, \u2603 + \u2603 + 3, \u2603, \u2603);
        \u2603 = 0x505000FF;
        \u2603 = (\u2603 & 0xFEFEFE) >> 1 | \u2603 & 0xFF000000;
        this.drawGradientRect(\u2603 - 3, \u2603 - 3 + 1, \u2603 - 3 + 1, \u2603 + \u2603 + 3 - 1, \u2603, \u2603);
        this.drawGradientRect(\u2603 + n4 + 2, \u2603 - 3 + 1, \u2603 + n4 + 3, \u2603 + \u2603 + 3 - 1, \u2603, \u2603);
        this.drawGradientRect(\u2603 - 3, \u2603 - 3, \u2603 + n4 + 3, \u2603 - 3 + 1, \u2603, \u2603);
        this.drawGradientRect(\u2603 - 3, \u2603 + \u2603 + 2, \u2603 + n4 + 3, \u2603 + \u2603 + 3, \u2603, \u2603);
        for (\u2603 = 0; \u2603 < list.size(); ++\u2603) {
            String string = list.get(\u2603);
            this.fontRendererObj.drawStringWithShadow(string, \u2603, \u2603, -1);
            if (\u2603 == 0) {
                \u2603 += 2;
            }
            \u2603 += 10;
        }
        this.zLevel = 0.0f;
        this.itemRender.zLevel = 0.0f;
        GlStateManager.enableLighting();
        GlStateManager.enableDepth();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.enableRescaleNormal();
    }

    protected void handleComponentHover(IChatComponent iChatComponent, int n3, int n2) {
        block21: {
            if (iChatComponent == null || iChatComponent.getChatStyle().getChatHoverEvent() == null) {
                return;
            }
            HoverEvent hoverEvent = iChatComponent.getChatStyle().getChatHoverEvent();
            if (hoverEvent.getAction() == HoverEvent.Action.SHOW_ITEM) {
                ItemStack itemStack = null;
                try {
                    NBTTagCompound nBTTagCompound = JsonToNBT.getTagFromJson(hoverEvent.getValue().getUnformattedText());
                    if (nBTTagCompound instanceof NBTTagCompound) {
                        itemStack = ItemStack.loadItemStackFromNBT(nBTTagCompound);
                    }
                }
                catch (NBTException nBTTagCompound) {
                    // empty catch block
                }
                if (itemStack != null) {
                    this.renderToolTip(itemStack, n3, n2);
                } else {
                    this.drawCreativeTabHoveringText((Object)((Object)EnumChatFormatting.RED) + "Invalid Item!", n3, n2);
                }
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_ENTITY) {
                if (this.mc.gameSettings.advancedItemTooltips) {
                    try {
                        int n3;
                        NBTTagCompound nBTTagCompound = JsonToNBT.getTagFromJson(hoverEvent.getValue().getUnformattedText());
                        if (nBTTagCompound instanceof NBTTagCompound) {
                            ArrayList arrayList = Lists.newArrayList();
                            NBTTagCompound \u26032 = nBTTagCompound;
                            arrayList.add(\u26032.getString("name"));
                            if (\u26032.hasKey("type", 8)) {
                                String string = \u26032.getString("type");
                                arrayList.add("Type: " + string + " (" + EntityList.getIDFromString(string) + ")");
                            }
                            arrayList.add(\u26032.getString("id"));
                            this.drawHoveringText(arrayList, n3, n2);
                            break block21;
                        }
                        this.drawCreativeTabHoveringText((Object)((Object)EnumChatFormatting.RED) + "Invalid Entity!", n3, n2);
                    }
                    catch (NBTException nBTException) {
                        this.drawCreativeTabHoveringText((Object)((Object)EnumChatFormatting.RED) + "Invalid Entity!", n3, n2);
                    }
                }
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_TEXT) {
                this.drawHoveringText(NEWLINE_SPLITTER.splitToList((CharSequence)hoverEvent.getValue().getFormattedText()), n3, n2);
            } else if (hoverEvent.getAction() == HoverEvent.Action.SHOW_ACHIEVEMENT) {
                StatBase statBase = StatList.getOneShotStat(hoverEvent.getValue().getUnformattedText());
                if (statBase != null) {
                    IChatComponent iChatComponent2 = statBase.getStatName();
                    ChatComponentTranslation \u26033 = new ChatComponentTranslation("stats.tooltip.type." + (statBase.isAchievement() ? "achievement" : "statistic"), new Object[0]);
                    \u26033.getChatStyle().setItalic(true);
                    String \u26034 = statBase instanceof Achievement ? ((Achievement)statBase).getDescription() : null;
                    ArrayList \u26035 = Lists.newArrayList((Object[])new String[]{iChatComponent2.getFormattedText(), \u26033.getFormattedText()});
                    if (\u26034 != null) {
                        \u26035.addAll(this.fontRendererObj.listFormattedStringToWidth(\u26034, 150));
                    }
                    this.drawHoveringText(\u26035, n3, n2);
                } else {
                    this.drawCreativeTabHoveringText((Object)((Object)EnumChatFormatting.RED) + "Invalid statistic/achievement!", n3, n2);
                }
            }
        }
        GlStateManager.disableLighting();
    }

    protected void setText(String string, boolean bl) {
    }

    protected boolean handleComponentClick(IChatComponent iChatComponent) {
        if (iChatComponent == null) {
            return false;
        }
        ClickEvent clickEvent = iChatComponent.getChatStyle().getChatClickEvent();
        if (GuiScreen.isShiftKeyDown()) {
            if (iChatComponent.getChatStyle().getInsertion() != null) {
                this.setText(iChatComponent.getChatStyle().getInsertion(), false);
            }
        } else if (clickEvent != null) {
            block23: {
                if (clickEvent.getAction() == ClickEvent.Action.OPEN_URL) {
                    if (!this.mc.gameSettings.chatLinks) {
                        return false;
                    }
                    try {
                        URI uRI = new URI(clickEvent.getValue());
                        String \u26032 = uRI.getScheme();
                        if (\u26032 == null) {
                            throw new URISyntaxException(clickEvent.getValue(), "Missing protocol");
                        }
                        if (!PROTOCOLS.contains(\u26032.toLowerCase())) {
                            throw new URISyntaxException(clickEvent.getValue(), "Unsupported protocol: " + \u26032.toLowerCase());
                        }
                        if (this.mc.gameSettings.chatLinksPrompt) {
                            this.clickedLinkURI = uRI;
                            this.mc.displayGuiScreen(new GuiConfirmOpenLink((GuiYesNoCallback)this, clickEvent.getValue(), 31102009, false));
                            break block23;
                        }
                        this.openWebLink(uRI);
                    }
                    catch (URISyntaxException uRISyntaxException) {
                        LOGGER.error("Can't open url for " + clickEvent, (Throwable)uRISyntaxException);
                    }
                } else if (clickEvent.getAction() == ClickEvent.Action.OPEN_FILE) {
                    URI uRI = new File(clickEvent.getValue()).toURI();
                    this.openWebLink(uRI);
                } else if (clickEvent.getAction() == ClickEvent.Action.SUGGEST_COMMAND) {
                    this.setText(clickEvent.getValue(), true);
                } else if (clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                    this.sendChatMessage(clickEvent.getValue(), false);
                } else if (clickEvent.getAction() == ClickEvent.Action.TWITCH_USER_INFO) {
                    ChatUserInfo chatUserInfo = this.mc.getTwitchStream().func_152926_a(clickEvent.getValue());
                    if (chatUserInfo != null) {
                        this.mc.displayGuiScreen(new GuiTwitchUserMode(this.mc.getTwitchStream(), chatUserInfo));
                    } else {
                        LOGGER.error("Tried to handle twitch user but couldn't find them!");
                    }
                } else {
                    LOGGER.error("Don't know how to handle " + clickEvent);
                }
            }
            return true;
        }
        return false;
    }

    public void sendChatMessage(String string) {
        this.sendChatMessage(string, true);
    }

    public void sendChatMessage(String string, boolean bl) {
        if (bl) {
            this.mc.ingameGUI.getChatGUI().addToSentMessages(string);
        }
        this.mc.thePlayer.sendChatMessage(string);
    }

    protected void mouseClicked(int n, int n2, int n3) {
        if (n3 == 0) {
            for (\u2603 = 0; \u2603 < this.buttonList.size(); ++\u2603) {
                GuiButton guiButton = this.buttonList.get(\u2603);
                if (!guiButton.mousePressed(this.mc, n, n2)) continue;
                this.selectedButton = guiButton;
                guiButton.playPressSound(this.mc.getSoundHandler());
                this.actionPerformed(guiButton);
            }
        }
    }

    protected void mouseReleased(int n, int n2, int n3) {
        if (this.selectedButton != null && n3 == 0) {
            this.selectedButton.mouseReleased(n, n2);
            this.selectedButton = null;
        }
    }

    protected void mouseClickMove(int n, int n2, int n3, long l) {
    }

    protected void actionPerformed(GuiButton guiButton) {
    }

    public void setWorldAndResolution(Minecraft minecraft, int n, int n2) {
        this.mc = minecraft;
        this.itemRender = minecraft.getRenderItem();
        this.fontRendererObj = minecraft.fontRendererObj;
        this.width = n;
        this.height = n2;
        this.buttonList.clear();
        this.initGui();
    }

    public void setGuiSize(int n, int n2) {
        this.width = n;
        this.height = n2;
    }

    public void initGui() {
    }

    public void handleInput() {
        if (Mouse.isCreated()) {
            while (Mouse.next()) {
                this.handleMouseInput();
            }
        }
        if (Keyboard.isCreated()) {
            while (Keyboard.next()) {
                this.handleKeyboardInput();
            }
        }
    }

    public void handleMouseInput() {
        int n = Mouse.getEventX() * this.width / this.mc.displayWidth;
        \u2603 = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
        \u2603 = Mouse.getEventButton();
        if (Mouse.getEventButtonState()) {
            if (this.mc.gameSettings.touchscreen && this.touchValue++ > 0) {
                return;
            }
            this.eventButton = \u2603;
            this.lastMouseEvent = Minecraft.getSystemTime();
            this.mouseClicked(n, \u2603, this.eventButton);
        } else if (\u2603 != -1) {
            if (this.mc.gameSettings.touchscreen && --this.touchValue > 0) {
                return;
            }
            this.eventButton = -1;
            this.mouseReleased(n, \u2603, \u2603);
        } else if (this.eventButton != -1 && this.lastMouseEvent > 0L) {
            long l = Minecraft.getSystemTime() - this.lastMouseEvent;
            this.mouseClickMove(n, \u2603, this.eventButton, l);
        }
    }

    public void handleKeyboardInput() {
        if (Keyboard.getEventKeyState()) {
            this.keyTyped(Keyboard.getEventCharacter(), Keyboard.getEventKey());
        }
        this.mc.dispatchKeypresses();
    }

    public void updateScreen() {
    }

    public void onGuiClosed() {
    }

    public void drawDefaultBackground() {
        this.drawWorldBackground(0);
    }

    public void drawWorldBackground(int n) {
        if (this.mc.theWorld != null) {
            this.drawGradientRect(0, 0, this.width, this.height, -1072689136, -804253680);
        } else {
            this.drawBackground(n);
        }
    }

    public void drawBackground(int n) {
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        this.mc.getTextureManager().bindTexture(optionsBackground);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        float \u26033 = 32.0f;
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        \u26032.pos(0.0, this.height, 0.0).tex(0.0, (float)this.height / 32.0f + (float)n).color(64, 64, 64, 255).endVertex();
        \u26032.pos(this.width, this.height, 0.0).tex((float)this.width / 32.0f, (float)this.height / 32.0f + (float)n).color(64, 64, 64, 255).endVertex();
        \u26032.pos(this.width, 0.0, 0.0).tex((float)this.width / 32.0f, n).color(64, 64, 64, 255).endVertex();
        \u26032.pos(0.0, 0.0, 0.0).tex(0.0, n).color(64, 64, 64, 255).endVertex();
        tessellator.draw();
    }

    public boolean doesGuiPauseGame() {
        return true;
    }

    @Override
    public void confirmClicked(boolean bl, int n) {
        if (n == 31102009) {
            if (bl) {
                this.openWebLink(this.clickedLinkURI);
            }
            this.clickedLinkURI = null;
            this.mc.displayGuiScreen(this);
        }
    }

    private void openWebLink(URI uRI) {
        try {
            Class<?> clazz = Class.forName("java.awt.Desktop");
            Object \u26032 = clazz.getMethod("getDesktop", new Class[0]).invoke(null, new Object[0]);
            clazz.getMethod("browse", URI.class).invoke(\u26032, uRI);
        }
        catch (Throwable throwable) {
            LOGGER.error("Couldn't open link", throwable);
        }
    }

    public static boolean isCtrlKeyDown() {
        if (Minecraft.isRunningOnMac) {
            return Keyboard.isKeyDown((int)219) || Keyboard.isKeyDown((int)220);
        }
        return Keyboard.isKeyDown((int)29) || Keyboard.isKeyDown((int)157);
    }

    public static boolean isShiftKeyDown() {
        return Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54);
    }

    public static boolean isAltKeyDown() {
        return Keyboard.isKeyDown((int)56) || Keyboard.isKeyDown((int)184);
    }

    public static boolean isKeyComboCtrlX(int n) {
        return n == 45 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !GuiScreen.isAltKeyDown();
    }

    public static boolean isKeyComboCtrlV(int n) {
        return n == 47 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !GuiScreen.isAltKeyDown();
    }

    public static boolean isKeyComboCtrlC(int n) {
        return n == 46 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !GuiScreen.isAltKeyDown();
    }

    public static boolean isKeyComboCtrlA(int n) {
        return n == 30 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !GuiScreen.isAltKeyDown();
    }

    public void onResize(Minecraft minecraft, int n, int n2) {
        this.setWorldAndResolution(minecraft, n, n2);
    }
}

