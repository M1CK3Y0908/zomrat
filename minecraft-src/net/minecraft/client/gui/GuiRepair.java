/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.Unpooled
 *  org.lwjgl.input.Keyboard
 */
package net.minecraft.client.gui;

import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

public class GuiRepair
extends GuiContainer
implements ICrafting {
    private static final ResourceLocation anvilResource = new ResourceLocation("textures/gui/container/anvil.png");
    private ContainerRepair anvil;
    private GuiTextField nameField;
    private InventoryPlayer playerInventory;

    public GuiRepair(InventoryPlayer inventoryPlayer, World world) {
        super(new ContainerRepair(inventoryPlayer, world, Minecraft.getMinecraft().thePlayer));
        this.playerInventory = inventoryPlayer;
        this.anvil = (ContainerRepair)this.inventorySlots;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents((boolean)true);
        int n = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.nameField = new GuiTextField(0, this.fontRendererObj, n + 62, \u2603 + 24, 103, 12);
        this.nameField.setTextColor(-1);
        this.nameField.setDisabledTextColour(-1);
        this.nameField.setEnableBackgroundDrawing(false);
        this.nameField.setMaxStringLength(30);
        this.inventorySlots.removeCraftingFromCrafters(this);
        this.inventorySlots.onCraftGuiOpened(this);
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents((boolean)false);
        this.inventorySlots.removeCraftingFromCrafters(this);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        GlStateManager.disableLighting();
        GlStateManager.disableBlend();
        this.fontRendererObj.drawString(I18n.format("container.repair", new Object[0]), 60, 6, 0x404040);
        if (this.anvil.maximumCost > 0) {
            int n3;
            n3 = 8453920;
            boolean bl = true;
            String \u26032 = I18n.format("container.repair.cost", this.anvil.maximumCost);
            if (this.anvil.maximumCost >= 40 && !this.mc.thePlayer.capabilities.isCreativeMode) {
                \u26032 = I18n.format("container.repair.expensive", new Object[0]);
                n3 = 0xFF6060;
            } else if (!this.anvil.getSlot(2).getHasStack()) {
                bl = false;
            } else if (!this.anvil.getSlot(2).canTakeStack(this.playerInventory.player)) {
                n3 = 0xFF6060;
            }
            if (bl) {
                int n4 = 0xFF000000 | (n3 & 0xFCFCFC) >> 2 | n3 & 0xFF000000;
                \u2603 = this.xSize - 8 - this.fontRendererObj.getStringWidth(\u26032);
                \u2603 = 67;
                if (this.fontRendererObj.getUnicodeFlag()) {
                    GuiRepair.drawRect(\u2603 - 3, \u2603 - 2, this.xSize - 7, \u2603 + 10, -16777216);
                    GuiRepair.drawRect(\u2603 - 2, \u2603 - 1, this.xSize - 8, \u2603 + 9, -12895429);
                } else {
                    this.fontRendererObj.drawString(\u26032, \u2603, \u2603 + 1, n4);
                    this.fontRendererObj.drawString(\u26032, \u2603 + 1, \u2603, n4);
                    this.fontRendererObj.drawString(\u26032, \u2603 + 1, \u2603 + 1, n4);
                }
                this.fontRendererObj.drawString(\u26032, \u2603, \u2603, n3);
            }
        }
        GlStateManager.enableLighting();
    }

    @Override
    protected void keyTyped(char c, int n) {
        if (this.nameField.textboxKeyTyped(c, n)) {
            this.renameItem();
        } else {
            super.keyTyped(c, n);
        }
    }

    private void renameItem() {
        String string = this.nameField.getText();
        Slot \u26032 = this.anvil.getSlot(0);
        if (\u26032 != null && \u26032.getHasStack() && !\u26032.getStack().hasDisplayName() && string.equals(\u26032.getStack().getDisplayName())) {
            string = "";
        }
        this.anvil.updateItemName(string);
        this.mc.thePlayer.sendQueue.addToSendQueue(new C17PacketCustomPayload("MC|ItemName", new PacketBuffer(Unpooled.buffer()).writeString(string)));
    }

    @Override
    protected void mouseClicked(int n, int n2, int n3) {
        super.mouseClicked(n, n2, n3);
        this.nameField.mouseClicked(n, n2, n3);
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        super.drawScreen(n, n2, f);
        GlStateManager.disableLighting();
        GlStateManager.disableBlend();
        this.nameField.drawTextBox();
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(anvilResource);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(\u2603, \u2603, 0, 0, this.xSize, this.ySize);
        this.drawTexturedModalRect(\u2603 + 59, \u2603 + 20, 0, this.ySize + (this.anvil.getSlot(0).getHasStack() ? 0 : 16), 110, 16);
        if ((this.anvil.getSlot(0).getHasStack() || this.anvil.getSlot(1).getHasStack()) && !this.anvil.getSlot(2).getHasStack()) {
            this.drawTexturedModalRect(\u2603 + 99, \u2603 + 45, this.xSize, 0, 28, 21);
        }
    }

    @Override
    public void updateCraftingInventory(Container container, List<ItemStack> list) {
        this.sendSlotContents(container, 0, container.getSlot(0).getStack());
    }

    @Override
    public void sendSlotContents(Container container, int n, ItemStack itemStack) {
        if (n == 0) {
            this.nameField.setText(itemStack == null ? "" : itemStack.getDisplayName());
            this.nameField.setEnabled(itemStack != null);
            if (itemStack != null) {
                this.renameItem();
            }
        }
    }

    @Override
    public void sendProgressBarUpdate(Container container, int n, int n2) {
    }

    @Override
    public void sendAllWindowProperties(Container container, IInventory iInventory) {
    }
}

