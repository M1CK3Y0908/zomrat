/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.Unpooled
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.gui;

import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiMerchant
extends GuiContainer {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation MERCHANT_GUI_TEXTURE = new ResourceLocation("textures/gui/container/villager.png");
    private IMerchant merchant;
    private MerchantButton nextButton;
    private MerchantButton previousButton;
    private int selectedMerchantRecipe;
    private IChatComponent chatComponent;

    public GuiMerchant(InventoryPlayer inventoryPlayer, IMerchant iMerchant, World world) {
        super(new ContainerMerchant(inventoryPlayer, iMerchant, world));
        this.merchant = iMerchant;
        this.chatComponent = iMerchant.getDisplayName();
    }

    @Override
    public void initGui() {
        super.initGui();
        int n = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.nextButton = new MerchantButton(1, n + 120 + 27, \u2603 + 24 - 1, true);
        this.buttonList.add(this.nextButton);
        this.previousButton = new MerchantButton(2, n + 36 - 19, \u2603 + 24 - 1, false);
        this.buttonList.add(this.previousButton);
        this.nextButton.enabled = false;
        this.previousButton.enabled = false;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        String string = this.chatComponent.getUnformattedText();
        this.fontRendererObj.drawString(string, this.xSize / 2 - this.fontRendererObj.getStringWidth(string) / 2, 6, 0x404040);
        this.fontRendererObj.drawString(I18n.format("container.inventory", new Object[0]), 8, this.ySize - 96 + 2, 0x404040);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        MerchantRecipeList merchantRecipeList = this.merchant.getRecipes(this.mc.thePlayer);
        if (merchantRecipeList != null) {
            this.nextButton.enabled = this.selectedMerchantRecipe < merchantRecipeList.size() - 1;
            this.previousButton.enabled = this.selectedMerchantRecipe > 0;
        }
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        boolean \u26032 = false;
        if (guiButton == this.nextButton) {
            ++this.selectedMerchantRecipe;
            Object object = this.merchant.getRecipes(this.mc.thePlayer);
            if (object != null && this.selectedMerchantRecipe >= ((ArrayList)object).size()) {
                this.selectedMerchantRecipe = ((ArrayList)object).size() - 1;
            }
            \u26032 = true;
        } else if (guiButton == this.previousButton) {
            --this.selectedMerchantRecipe;
            if (this.selectedMerchantRecipe < 0) {
                this.selectedMerchantRecipe = 0;
            }
            \u26032 = true;
        }
        if (\u26032) {
            ((ContainerMerchant)this.inventorySlots).setCurrentRecipeIndex(this.selectedMerchantRecipe);
            object = new PacketBuffer(Unpooled.buffer());
            ((PacketBuffer)((Object)object)).writeInt(this.selectedMerchantRecipe);
            this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload("MC|TrSel", (PacketBuffer)((Object)object)));
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(MERCHANT_GUI_TEXTURE);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(\u2603, \u2603, 0, 0, this.xSize, this.ySize);
        MerchantRecipeList merchantRecipeList = this.merchant.getRecipes(this.mc.thePlayer);
        if (merchantRecipeList != null && !merchantRecipeList.isEmpty()) {
            int n3 = this.selectedMerchantRecipe;
            if (n3 < 0 || n3 >= merchantRecipeList.size()) {
                return;
            }
            MerchantRecipe \u26032 = (MerchantRecipe)merchantRecipeList.get(n3);
            if (\u26032.isRecipeDisabled()) {
                this.mc.getTextureManager().bindTexture(MERCHANT_GUI_TEXTURE);
                GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                GlStateManager.disableLighting();
                this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 21, 212, 0, 28, 21);
                this.drawTexturedModalRect(this.guiLeft + 83, this.guiTop + 51, 212, 0, 28, 21);
            }
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        super.drawScreen(n, n2, f);
        MerchantRecipeList merchantRecipeList = this.merchant.getRecipes(this.mc.thePlayer);
        if (merchantRecipeList != null && !merchantRecipeList.isEmpty()) {
            int n3 = (this.width - this.xSize) / 2;
            \u2603 = (this.height - this.ySize) / 2;
            \u2603 = this.selectedMerchantRecipe;
            MerchantRecipe \u26032 = (MerchantRecipe)merchantRecipeList.get(\u2603);
            ItemStack \u26033 = \u26032.getItemToBuy();
            ItemStack \u26034 = \u26032.getSecondItemToBuy();
            ItemStack \u26035 = \u26032.getItemToSell();
            GlStateManager.pushMatrix();
            RenderHelper.enableGUIStandardItemLighting();
            GlStateManager.disableLighting();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableColorMaterial();
            GlStateManager.enableLighting();
            this.itemRender.zLevel = 100.0f;
            this.itemRender.renderItemAndEffectIntoGUI(\u26033, n3 + 36, \u2603 + 24);
            this.itemRender.renderItemOverlays(this.fontRendererObj, \u26033, n3 + 36, \u2603 + 24);
            if (\u26034 != null) {
                this.itemRender.renderItemAndEffectIntoGUI(\u26034, n3 + 62, \u2603 + 24);
                this.itemRender.renderItemOverlays(this.fontRendererObj, \u26034, n3 + 62, \u2603 + 24);
            }
            this.itemRender.renderItemAndEffectIntoGUI(\u26035, n3 + 120, \u2603 + 24);
            this.itemRender.renderItemOverlays(this.fontRendererObj, \u26035, n3 + 120, \u2603 + 24);
            this.itemRender.zLevel = 0.0f;
            GlStateManager.disableLighting();
            if (this.isPointInRegion(36, 24, 16, 16, n, n2) && \u26033 != null) {
                this.renderToolTip(\u26033, n, n2);
            } else if (\u26034 != null && this.isPointInRegion(62, 24, 16, 16, n, n2) && \u26034 != null) {
                this.renderToolTip(\u26034, n, n2);
            } else if (\u26035 != null && this.isPointInRegion(120, 24, 16, 16, n, n2) && \u26035 != null) {
                this.renderToolTip(\u26035, n, n2);
            } else if (\u26032.isRecipeDisabled() && (this.isPointInRegion(83, 21, 28, 21, n, n2) || this.isPointInRegion(83, 51, 28, 21, n, n2))) {
                this.drawCreativeTabHoveringText(I18n.format("merchant.deprecated", new Object[0]), n, n2);
            }
            GlStateManager.popMatrix();
            GlStateManager.enableLighting();
            GlStateManager.enableDepth();
            RenderHelper.enableStandardItemLighting();
        }
    }

    public IMerchant getMerchant() {
        return this.merchant;
    }

    static class MerchantButton
    extends GuiButton {
        private final boolean field_146157_o;

        public MerchantButton(int n, int n2, int n3, boolean bl) {
            super(n, n2, n3, 12, 19, "");
            this.field_146157_o = bl;
        }

        @Override
        public void drawButton(Minecraft minecraft, int n, int n2) {
            if (!this.visible) {
                return;
            }
            minecraft.getTextureManager().bindTexture(MERCHANT_GUI_TEXTURE);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            boolean bl = n >= this.xPosition && n2 >= this.yPosition && n < this.xPosition + this.width && n2 < this.yPosition + this.height;
            int \u26032 = 0;
            int \u26033 = 176;
            if (!this.enabled) {
                \u26033 += this.width * 2;
            } else if (bl) {
                \u26033 += this.width;
            }
            if (!this.field_146157_o) {
                \u26032 += this.height;
            }
            this.drawTexturedModalRect(this.xPosition, this.yPosition, \u26033, \u26032, this.width, this.height);
        }
    }
}

