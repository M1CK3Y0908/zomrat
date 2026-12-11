/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui.inventory;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;

public class GuiBrewingStand
extends GuiContainer {
    private static final ResourceLocation brewingStandGuiTextures = new ResourceLocation("textures/gui/container/brewing_stand.png");
    private final InventoryPlayer playerInventory;
    private IInventory tileBrewingStand;

    public GuiBrewingStand(InventoryPlayer inventoryPlayer, IInventory iInventory) {
        super(new ContainerBrewingStand(inventoryPlayer, iInventory));
        this.playerInventory = inventoryPlayer;
        this.tileBrewingStand = iInventory;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        String string = this.tileBrewingStand.getDisplayName().getUnformattedText();
        this.fontRendererObj.drawString(string, this.xSize / 2 - this.fontRendererObj.getStringWidth(string) / 2, 6, 0x404040);
        this.fontRendererObj.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8, this.ySize - 96 + 2, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(brewingStandGuiTextures);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(\u2603, \u2603, 0, 0, this.xSize, this.ySize);
        \u2603 = this.tileBrewingStand.getField(0);
        if (\u2603 > 0) {
            \u2603 = (int)(28.0f * (1.0f - (float)\u2603 / 400.0f));
            if (\u2603 > 0) {
                this.drawTexturedModalRect(\u2603 + 97, \u2603 + 16, 176, 0, 9, \u2603);
            }
            \u2603 = \u2603 / 2 % 7;
            switch (\u2603) {
                case 6: {
                    \u2603 = 0;
                    break;
                }
                case 5: {
                    \u2603 = 6;
                    break;
                }
                case 4: {
                    \u2603 = 11;
                    break;
                }
                case 3: {
                    \u2603 = 16;
                    break;
                }
                case 2: {
                    \u2603 = 20;
                    break;
                }
                case 1: {
                    \u2603 = 24;
                    break;
                }
                case 0: {
                    \u2603 = 29;
                }
            }
            if (\u2603 > 0) {
                this.drawTexturedModalRect(\u2603 + 65, \u2603 + 14 + 29 - \u2603, 185, 29 - \u2603, 12, \u2603);
            }
        }
    }
}

