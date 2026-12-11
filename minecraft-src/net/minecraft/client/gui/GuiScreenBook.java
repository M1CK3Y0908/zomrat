/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.gson.JsonParseException
 *  io.netty.buffer.Unpooled
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.input.Keyboard
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.init.Items;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

public class GuiScreenBook
extends GuiScreen {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation bookGuiTextures = new ResourceLocation("textures/gui/book.png");
    private final EntityPlayer editingPlayer;
    private final ItemStack bookObj;
    private final boolean bookIsUnsigned;
    private boolean bookIsModified;
    private boolean bookGettingSigned;
    private int updateCount;
    private int bookImageWidth = 192;
    private int bookImageHeight = 192;
    private int bookTotalPages = 1;
    private int currPage;
    private NBTTagList bookPages;
    private String bookTitle = "";
    private List<IChatComponent> field_175386_A;
    private int field_175387_B = -1;
    private NextPageButton buttonNextPage;
    private NextPageButton buttonPreviousPage;
    private GuiButton buttonDone;
    private GuiButton buttonSign;
    private GuiButton buttonFinalize;
    private GuiButton buttonCancel;

    public GuiScreenBook(EntityPlayer entityPlayer, ItemStack itemStack, boolean bl2) {
        boolean bl2;
        this.editingPlayer = entityPlayer;
        this.bookObj = itemStack;
        this.bookIsUnsigned = bl2;
        if (itemStack.hasTagCompound()) {
            NBTTagCompound nBTTagCompound = itemStack.getTagCompound();
            this.bookPages = nBTTagCompound.getTagList("pages", 8);
            if (this.bookPages != null) {
                this.bookPages = (NBTTagList)this.bookPages.copy();
                this.bookTotalPages = this.bookPages.tagCount();
                if (this.bookTotalPages < 1) {
                    this.bookTotalPages = 1;
                }
            }
        }
        if (this.bookPages == null && bl2) {
            this.bookPages = new NBTTagList();
            this.bookPages.appendTag(new NBTTagString(""));
            this.bookTotalPages = 1;
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ++this.updateCount;
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        Keyboard.enableRepeatEvents((boolean)true);
        if (this.bookIsUnsigned) {
            this.buttonSign = new GuiButton(3, this.width / 2 - 100, 4 + this.bookImageHeight, 98, 20, I18n.format("book.signButton", new Object[0]));
            this.buttonList.add(this.buttonSign);
            this.buttonDone = new GuiButton(0, this.width / 2 + 2, 4 + this.bookImageHeight, 98, 20, I18n.format("gui.done", new Object[0]));
            this.buttonList.add(this.buttonDone);
            this.buttonFinalize = new GuiButton(5, this.width / 2 - 100, 4 + this.bookImageHeight, 98, 20, I18n.format("book.finalizeButton", new Object[0]));
            this.buttonList.add(this.buttonFinalize);
            this.buttonCancel = new GuiButton(4, this.width / 2 + 2, 4 + this.bookImageHeight, 98, 20, I18n.format("gui.cancel", new Object[0]));
            this.buttonList.add(this.buttonCancel);
        } else {
            this.buttonDone = new GuiButton(0, this.width / 2 - 100, 4 + this.bookImageHeight, 200, 20, I18n.format("gui.done", new Object[0]));
            this.buttonList.add(this.buttonDone);
        }
        int n = (this.width - this.bookImageWidth) / 2;
        \u2603 = 2;
        this.buttonNextPage = new NextPageButton(1, n + 120, \u2603 + 154, true);
        this.buttonList.add(this.buttonNextPage);
        this.buttonPreviousPage = new NextPageButton(2, n + 38, \u2603 + 154, false);
        this.buttonList.add(this.buttonPreviousPage);
        this.updateButtons();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents((boolean)false);
    }

    private void updateButtons() {
        this.buttonNextPage.visible = !this.bookGettingSigned && (this.currPage < this.bookTotalPages - 1 || this.bookIsUnsigned);
        this.buttonPreviousPage.visible = !this.bookGettingSigned && this.currPage > 0;
        boolean bl = this.buttonDone.visible = !this.bookIsUnsigned || !this.bookGettingSigned;
        if (this.bookIsUnsigned) {
            this.buttonSign.visible = !this.bookGettingSigned;
            this.buttonCancel.visible = this.bookGettingSigned;
            this.buttonFinalize.visible = this.bookGettingSigned;
            this.buttonFinalize.enabled = this.bookTitle.trim().length() > 0;
        }
    }

    private void sendBookToServer(boolean bl) {
        if (!this.bookIsUnsigned || !this.bookIsModified) {
            return;
        }
        if (this.bookPages != null) {
            Object object;
            while (this.bookPages.tagCount() > 1 && ((String)(object = this.bookPages.getStringTagAt(this.bookPages.tagCount() - 1))).length() == 0) {
                this.bookPages.removeTag(this.bookPages.tagCount() - 1);
            }
            if (this.bookObj.hasTagCompound()) {
                object = this.bookObj.getTagCompound();
                ((NBTTagCompound)object).setTag("pages", this.bookPages);
            } else {
                this.bookObj.setTagInfo("pages", this.bookPages);
            }
            object = "MC|BEdit";
            if (bl) {
                object = "MC|BSign";
                this.bookObj.setTagInfo("author", new NBTTagString(this.editingPlayer.getName()));
                this.bookObj.setTagInfo("title", new NBTTagString(this.bookTitle.trim()));
                for (int i = 0; i < this.bookPages.tagCount(); ++i) {
                    String string = this.bookPages.getStringTagAt(i);
                    ChatComponentText \u26032 = new ChatComponentText(string);
                    string = IChatComponent.Serializer.componentToJson(\u26032);
                    this.bookPages.set(i, new NBTTagString(string));
                }
                this.bookObj.setItem(Items.written_book);
            }
            PacketBuffer packetBuffer = new PacketBuffer(Unpooled.buffer());
            packetBuffer.writeItemStackToBuffer(this.bookObj);
            this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload((String)object, packetBuffer));
        }
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (!guiButton.enabled) {
            return;
        }
        if (guiButton.id == 0) {
            this.mc.displayGuiScreen(null);
            this.sendBookToServer(false);
        } else if (guiButton.id == 3 && this.bookIsUnsigned) {
            this.bookGettingSigned = true;
        } else if (guiButton.id == 1) {
            if (this.currPage < this.bookTotalPages - 1) {
                ++this.currPage;
            } else if (this.bookIsUnsigned) {
                this.addNewPage();
                if (this.currPage < this.bookTotalPages - 1) {
                    ++this.currPage;
                }
            }
        } else if (guiButton.id == 2) {
            if (this.currPage > 0) {
                --this.currPage;
            }
        } else if (guiButton.id == 5 && this.bookGettingSigned) {
            this.sendBookToServer(true);
            this.mc.displayGuiScreen(null);
        } else if (guiButton.id == 4 && this.bookGettingSigned) {
            this.bookGettingSigned = false;
        }
        this.updateButtons();
    }

    private void addNewPage() {
        if (this.bookPages == null || this.bookPages.tagCount() >= 50) {
            return;
        }
        this.bookPages.appendTag(new NBTTagString(""));
        ++this.bookTotalPages;
        this.bookIsModified = true;
    }

    @Override
    protected void keyTyped(char c, int n) {
        super.keyTyped(c, n);
        if (!this.bookIsUnsigned) {
            return;
        }
        if (this.bookGettingSigned) {
            this.keyTypedInTitle(c, n);
        } else {
            this.keyTypedInBook(c, n);
        }
    }

    private void keyTypedInBook(char c2, int n) {
        char c2;
        if (GuiScreen.isKeyComboCtrlV(n)) {
            this.pageInsertIntoCurrent(GuiScreen.getClipboardString());
            return;
        }
        switch (n) {
            case 14: {
                String string = this.pageGetCurrent();
                if (string.length() > 0) {
                    this.pageSetCurrent(string.substring(0, string.length() - 1));
                }
                return;
            }
            case 28: 
            case 156: {
                this.pageInsertIntoCurrent("\n");
                return;
            }
        }
        if (ChatAllowedCharacters.isAllowedCharacter(c2)) {
            this.pageInsertIntoCurrent(Character.toString(c2));
            return;
        }
    }

    private void keyTypedInTitle(char c, int n) {
        switch (n) {
            case 14: {
                if (!this.bookTitle.isEmpty()) {
                    this.bookTitle = this.bookTitle.substring(0, this.bookTitle.length() - 1);
                    this.updateButtons();
                }
                return;
            }
            case 28: 
            case 156: {
                if (!this.bookTitle.isEmpty()) {
                    this.sendBookToServer(true);
                    this.mc.displayGuiScreen(null);
                }
                return;
            }
        }
        if (this.bookTitle.length() < 16 && ChatAllowedCharacters.isAllowedCharacter(c)) {
            this.bookTitle = this.bookTitle + Character.toString(c);
            this.updateButtons();
            this.bookIsModified = true;
        }
    }

    private String pageGetCurrent() {
        if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
            return this.bookPages.getStringTagAt(this.currPage);
        }
        return "";
    }

    private void pageSetCurrent(String string) {
        if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
            this.bookPages.set(this.currPage, new NBTTagString(string));
            this.bookIsModified = true;
        }
    }

    private void pageInsertIntoCurrent(String string) {
        \u2603 = this.pageGetCurrent();
        \u2603 = \u2603 + string;
        int n = this.fontRendererObj.splitStringWidth(\u2603 + "" + (Object)((Object)EnumChatFormatting.BLACK) + "_", 118);
        if (n <= 128 && \u2603.length() < 256) {
            this.pageSetCurrent(\u2603);
        }
    }

    @Override
    public void drawScreen(int n4, int n2, float f) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(bookGuiTextures);
        int n3 = (this.width - this.bookImageWidth) / 2;
        \u2603 = 2;
        this.drawTexturedModalRect(n3, \u2603, 0, 0, this.bookImageWidth, this.bookImageHeight);
        if (this.bookGettingSigned) {
            String string = this.bookTitle;
            if (this.bookIsUnsigned) {
                string = this.updateCount / 6 % 2 == 0 ? string + "" + (Object)((Object)EnumChatFormatting.BLACK) + "_" : string + "" + (Object)((Object)EnumChatFormatting.GRAY) + "_";
            }
            \u2603 = I18n.format("book.editTitle", new Object[0]);
            int \u26032 = this.fontRendererObj.getStringWidth(\u2603);
            this.fontRendererObj.drawString(\u2603, n3 + 36 + (116 - \u26032) / 2, \u2603 + 16 + 16, 0);
            int \u26033 = this.fontRendererObj.getStringWidth(string);
            this.fontRendererObj.drawString(string, n3 + 36 + (116 - \u26033) / 2, \u2603 + 48, 0);
            \u2603 = I18n.format("book.byAuthor", this.editingPlayer.getName());
            int \u26034 = this.fontRendererObj.getStringWidth(\u2603);
            this.fontRendererObj.drawString((Object)((Object)EnumChatFormatting.DARK_GRAY) + \u2603, n3 + 36 + (116 - \u26034) / 2, \u2603 + 48 + 10, 0);
            \u2603 = I18n.format("book.finalizeWarning", new Object[0]);
            this.fontRendererObj.drawSplitString(\u2603, n3 + 36, \u2603 + 80, 116, 0);
        } else {
            String string;
            string = I18n.format("book.pageIndicator", this.currPage + 1, this.bookTotalPages);
            \u2603 = "";
            if (this.bookPages != null && this.currPage >= 0 && this.currPage < this.bookPages.tagCount()) {
                \u2603 = this.bookPages.getStringTagAt(this.currPage);
            }
            if (this.bookIsUnsigned) {
                \u2603 = this.fontRendererObj.getBidiFlag() ? \u2603 + "_" : (this.updateCount / 6 % 2 == 0 ? \u2603 + "" + (Object)((Object)EnumChatFormatting.BLACK) + "_" : \u2603 + "" + (Object)((Object)EnumChatFormatting.GRAY) + "_");
            } else if (this.field_175387_B != this.currPage) {
                IChatComponent iChatComponent;
                if (ItemEditableBook.validBookTagContents(this.bookObj.getTagCompound())) {
                    try {
                        iChatComponent = IChatComponent.Serializer.jsonToComponent(\u2603);
                        this.field_175386_A = iChatComponent != null ? GuiUtilRenderComponents.splitText(iChatComponent, 116, this.fontRendererObj, true, true) : null;
                    }
                    catch (JsonParseException jsonParseException) {
                        this.field_175386_A = null;
                    }
                } else {
                    iChatComponent = new ChatComponentText(EnumChatFormatting.DARK_RED.toString() + "* Invalid book tag *");
                    this.field_175386_A = Lists.newArrayList((Iterable)iChatComponent);
                }
                this.field_175387_B = this.currPage;
            }
            int \u26035 = this.fontRendererObj.getStringWidth(string);
            this.fontRendererObj.drawString(string, n3 - \u26035 + this.bookImageWidth - 44, \u2603 + 16, 0);
            if (this.field_175386_A == null) {
                this.fontRendererObj.drawSplitString(\u2603, n3 + 36, \u2603 + 16 + 16, 116, 0);
            } else {
                int n4;
                int n5 = Math.min(128 / this.fontRendererObj.FONT_HEIGHT, this.field_175386_A.size());
                for (\u2603 = 0; \u2603 < n5; ++\u2603) {
                    IChatComponent iChatComponent = this.field_175386_A.get(\u2603);
                    this.fontRendererObj.drawString(iChatComponent.getUnformattedText(), n3 + 36, \u2603 + 16 + 16 + \u2603 * this.fontRendererObj.FONT_HEIGHT, 0);
                }
                IChatComponent \u26036 = this.func_175385_b(n4, n2);
                if (\u26036 != null) {
                    this.handleComponentHover(\u26036, n4, n2);
                }
            }
        }
        super.drawScreen(n4, n2, f);
    }

    @Override
    protected void mouseClicked(int n, int n2, int n3) {
        if (n3 == 0 && this.handleComponentClick(\u2603 = this.func_175385_b(n, n2))) {
            return;
        }
        super.mouseClicked(n, n2, n3);
    }

    @Override
    protected boolean handleComponentClick(IChatComponent iChatComponent2) {
        IChatComponent iChatComponent2;
        ClickEvent clickEvent = \u2603 = iChatComponent2 == null ? null : iChatComponent2.getChatStyle().getChatClickEvent();
        if (\u2603 == null) {
            return false;
        }
        if (\u2603.getAction() == ClickEvent.Action.CHANGE_PAGE) {
            String string = \u2603.getValue();
            try {
                int n = Integer.parseInt(string) - 1;
                if (n >= 0 && n < this.bookTotalPages && n != this.currPage) {
                    this.currPage = n;
                    this.updateButtons();
                    return true;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            return false;
        }
        boolean \u26032 = super.handleComponentClick(iChatComponent2);
        if (\u26032 && \u2603.getAction() == ClickEvent.Action.RUN_COMMAND) {
            this.mc.displayGuiScreen(null);
        }
        return \u26032;
    }

    public IChatComponent func_175385_b(int n, int n2) {
        if (this.field_175386_A == null) {
            return null;
        }
        \u2603 = n - (this.width - this.bookImageWidth) / 2 - 36;
        \u2603 = n2 - 2 - 16 - 16;
        if (\u2603 < 0 || \u2603 < 0) {
            return null;
        }
        \u2603 = Math.min(128 / this.fontRendererObj.FONT_HEIGHT, this.field_175386_A.size());
        if (\u2603 <= 116 && \u2603 < this.mc.fontRendererObj.FONT_HEIGHT * \u2603 + \u2603) {
            \u2603 = \u2603 / this.mc.fontRendererObj.FONT_HEIGHT;
            if (\u2603 >= 0 && \u2603 < this.field_175386_A.size()) {
                IChatComponent iChatComponent = this.field_175386_A.get(\u2603);
                int \u26032 = 0;
                for (IChatComponent iChatComponent2 : iChatComponent) {
                    if (!(iChatComponent2 instanceof ChatComponentText) || (\u26032 += this.mc.fontRendererObj.getStringWidth(((ChatComponentText)iChatComponent2).getChatComponentText_TextValue())) <= \u2603) continue;
                    return iChatComponent2;
                }
            }
            return null;
        }
        return null;
    }

    static class NextPageButton
    extends GuiButton {
        private final boolean field_146151_o;

        public NextPageButton(int n, int n2, int n3, boolean bl) {
            super(n, n2, n3, 23, 13, "");
            this.field_146151_o = bl;
        }

        @Override
        public void drawButton(Minecraft minecraft, int n, int n2) {
            if (!this.visible) {
                return;
            }
            boolean bl = n >= this.xPosition && n2 >= this.yPosition && n < this.xPosition + this.width && n2 < this.yPosition + this.height;
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            minecraft.getTextureManager().bindTexture(bookGuiTextures);
            int \u26032 = 0;
            int \u26033 = 192;
            if (bl) {
                \u26032 += 23;
            }
            if (!this.field_146151_o) {
                \u26033 += 13;
            }
            this.drawTexturedModalRect(this.xPosition, this.yPosition, \u26032, \u26033, 23, 13);
        }
    }
}

