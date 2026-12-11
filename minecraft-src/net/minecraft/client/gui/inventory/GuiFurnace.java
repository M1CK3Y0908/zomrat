/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui.inventory;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.ResourceLocation;

public class GuiFurnace
extends GuiContainer {
    private static final ResourceLocation furnaceGuiTextures = new ResourceLocation("textures/gui/container/furnace.png");
    private final InventoryPlayer playerInventory;
    private IInventory tileFurnace;

    public GuiFurnace(InventoryPlayer inventoryPlayer, IInventory iInventory) {
        super(new ContainerFurnace(inventoryPlayer, iInventory));
        this.playerInventory = inventoryPlayer;
        this.tileFurnace = iInventory;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        String string = this.tileFurnace.getDisplayName().getUnformattedText();
        this.fontRendererObj.drawString(string, this.xSize / 2 - this.fontRendererObj.getStringWidth(string) / 2, 6, 0x404040);
        this.fontRendererObj.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8, this.ySize - 96 + 2, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(furnaceGuiTextures);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(\u2603, \u2603, 0, 0, this.xSize, this.ySize);
        if (TileEntityFurnace.isBurning(this.tileFurnace)) {
            \u2603 = this.getBurnLeftScaled(13);
            this.drawTexturedModalRect(\u2603 + 56, \u2603 + 36 + 12 - \u2603, 176, 12 - \u2603, 14, \u2603 + 1);
        }
        \u2603 = this.getCookProgressScaled(24);
        this.drawTexturedModalRect(\u2603 + 79, \u2603 + 34, 176, 14, \u2603 + 1, 16);
    }

    private int getCookProgressScaled(int n) {
        \u2603 = this.tileFurnace.getField(2);
        \u2603 = this.tileFurnace.getField(3);
        if (\u2603 == 0 || \u2603 == 0) {
            return 0;
        }
        return \u2603 * n / \u2603;
    }

    private int getBurnLeftScaled(int n) {
        \u2603 = this.tileFurnace.getField(1);
        if (\u2603 == 0) {
            \u2603 = 200;
        }
        return this.tileFurnace.getField(0) * n / \u2603;
    }
}

