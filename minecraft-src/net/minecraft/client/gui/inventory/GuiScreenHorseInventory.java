/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.gui.inventory;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.inventory.ContainerHorseInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;

public class GuiScreenHorseInventory
extends GuiContainer {
    private static final ResourceLocation horseGuiTextures = new ResourceLocation("textures/gui/container/horse.png");
    private IInventory playerInventory;
    private IInventory horseInventory;
    private EntityHorse horseEntity;
    private float mousePosx;
    private float mousePosY;

    public GuiScreenHorseInventory(IInventory iInventory, IInventory iInventory2, EntityHorse entityHorse) {
        super(new ContainerHorseInventory(iInventory, iInventory2, entityHorse, Minecraft.getMinecraft().thePlayer));
        this.playerInventory = iInventory;
        this.horseInventory = iInventory2;
        this.horseEntity = entityHorse;
        this.allowUserInput = false;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        this.fontRendererObj.drawString(this.horseInventory.getDisplayName().getUnformattedText(), 8, 6, 0x404040);
        this.fontRendererObj.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8, this.ySize - 96 + 2, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(horseGuiTextures);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(\u2603, \u2603, 0, 0, this.xSize, this.ySize);
        if (this.horseEntity.isChested()) {
            this.drawTexturedModalRect(\u2603 + 79, \u2603 + 17, 0, this.ySize, 90, 54);
        }
        if (this.horseEntity.canWearArmor()) {
            this.drawTexturedModalRect(\u2603 + 7, \u2603 + 35, 0, this.ySize + 54, 18, 18);
        }
        GuiInventory.drawEntityOnScreen(\u2603 + 51, \u2603 + 60, 17, (float)(\u2603 + 51) - this.mousePosx, (float)(\u2603 + 75 - 50) - this.mousePosY, this.horseEntity);
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.mousePosx = n;
        this.mousePosY = n2;
        super.drawScreen(n, n2, f);
    }
}

