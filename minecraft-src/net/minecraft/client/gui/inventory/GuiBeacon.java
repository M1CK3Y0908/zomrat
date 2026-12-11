/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.Unpooled
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.gui.inventory;

import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.potion.Potion;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiBeacon
extends GuiContainer {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation beaconGuiTextures = new ResourceLocation("textures/gui/container/beacon.png");
    private IInventory tileBeacon;
    private ConfirmButton beaconConfirmButton;
    private boolean buttonsNotDrawn;

    public GuiBeacon(InventoryPlayer inventoryPlayer, IInventory iInventory) {
        super(new ContainerBeacon(inventoryPlayer, iInventory));
        this.tileBeacon = iInventory;
        this.xSize = 230;
        this.ySize = 219;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.beaconConfirmButton = new ConfirmButton(-1, this.guiLeft + 164, this.guiTop + 107);
        this.buttonList.add(this.beaconConfirmButton);
        this.buttonList.add(new CancelButton(-2, this.guiLeft + 190, this.guiTop + 107));
        this.buttonsNotDrawn = true;
        this.beaconConfirmButton.enabled = false;
    }

    @Override
    public void updateScreen() {
        int n;
        super.updateScreen();
        int n2 = this.tileBeacon.getField(0);
        n = this.tileBeacon.getField(1);
        \u2603 = this.tileBeacon.getField(2);
        if (this.buttonsNotDrawn && n2 >= 0) {
            PowerButton powerButton;
            this.buttonsNotDrawn = false;
            for (n3 = 0; n3 <= 2; ++n3) {
                \u2603 = TileEntityBeacon.effectsList[n3].length;
                \u2603 = \u2603 * 22 + (\u2603 - 1) * 2;
                for (\u2603 = 0; \u2603 < \u2603; ++\u2603) {
                    \u2603 = TileEntityBeacon.effectsList[n3][\u2603].id;
                    powerButton = new PowerButton(n3 << 8 | \u2603, this.guiLeft + 76 + \u2603 * 24 - \u2603 / 2, this.guiTop + 22 + n3 * 25, \u2603, n3);
                    this.buttonList.add(powerButton);
                    if (n3 >= n2) {
                        powerButton.enabled = false;
                        continue;
                    }
                    if (\u2603 != n) continue;
                    powerButton.func_146140_b(true);
                }
            }
            int n3 = 3;
            \u2603 = TileEntityBeacon.effectsList[n3].length + 1;
            \u2603 = \u2603 * 22 + (\u2603 - 1) * 2;
            for (\u2603 = 0; \u2603 < \u2603 - 1; ++\u2603) {
                \u2603 = TileEntityBeacon.effectsList[n3][\u2603].id;
                powerButton = new PowerButton(n3 << 8 | \u2603, this.guiLeft + 167 + \u2603 * 24 - \u2603 / 2, this.guiTop + 47, \u2603, n3);
                this.buttonList.add(powerButton);
                if (n3 >= n2) {
                    powerButton.enabled = false;
                    continue;
                }
                if (\u2603 != \u2603) continue;
                powerButton.func_146140_b(true);
            }
            if (n > 0) {
                PowerButton powerButton2 = new PowerButton(n3 << 8 | n, this.guiLeft + 167 + (\u2603 - 1) * 24 - \u2603 / 2, this.guiTop + 47, n, n3);
                this.buttonList.add(powerButton2);
                if (n3 >= n2) {
                    powerButton2.enabled = false;
                } else if (n == \u2603) {
                    powerButton2.func_146140_b(true);
                }
            }
        }
        this.beaconConfirmButton.enabled = this.tileBeacon.getStackInSlot(0) != null && n > 0;
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (guiButton.id == -2) {
            this.mc.displayGuiScreen(null);
        } else if (guiButton.id == -1) {
            String string = "MC|Beacon";
            PacketBuffer \u26032 = new PacketBuffer(Unpooled.buffer());
            \u26032.writeInt(this.tileBeacon.getField(1));
            \u26032.writeInt(this.tileBeacon.getField(2));
            this.mc.getNetHandler().addToSendQueue(new C17PacketCustomPayload(string, \u26032));
            this.mc.displayGuiScreen(null);
        } else if (guiButton instanceof PowerButton) {
            if (((PowerButton)guiButton).func_146141_c()) {
                return;
            }
            int \u26033 = guiButton.id;
            int \u26034 = \u26033 & 0xFF;
            int \u26035 = \u26033 >> 8;
            if (\u26035 < 3) {
                this.tileBeacon.setField(1, \u26034);
            } else {
                this.tileBeacon.setField(2, \u26034);
            }
            this.buttonList.clear();
            this.initGui();
            this.updateScreen();
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        RenderHelper.disableStandardItemLighting();
        this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.primary", new Object[0]), 62, 10, 0xE0E0E0);
        this.drawCenteredString(this.fontRendererObj, I18n.format("tile.beacon.secondary", new Object[0]), 169, 10, 0xE0E0E0);
        for (GuiButton guiButton : this.buttonList) {
            if (!guiButton.isMouseOver()) continue;
            guiButton.drawButtonForegroundLayer(n - this.guiLeft, n2 - this.guiTop);
            break;
        }
        RenderHelper.enableGUIStandardItemLighting();
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(beaconGuiTextures);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(\u2603, \u2603, 0, 0, this.xSize, this.ySize);
        this.itemRender.zLevel = 100.0f;
        this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.emerald), \u2603 + 42, \u2603 + 109);
        this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.diamond), \u2603 + 42 + 22, \u2603 + 109);
        this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.gold_ingot), \u2603 + 42 + 44, \u2603 + 109);
        this.itemRender.renderItemAndEffectIntoGUI(new ItemStack(Items.iron_ingot), \u2603 + 42 + 66, \u2603 + 109);
        this.itemRender.zLevel = 0.0f;
    }

    class CancelButton
    extends Button {
        public CancelButton(int n, int n2, int n3) {
            super(n, n2, n3, beaconGuiTextures, 112, 220);
        }

        @Override
        public void drawButtonForegroundLayer(int n, int n2) {
            GuiBeacon.this.drawCreativeTabHoveringText(I18n.format("gui.cancel", new Object[0]), n, n2);
        }
    }

    class ConfirmButton
    extends Button {
        public ConfirmButton(int n, int n2, int n3) {
            super(n, n2, n3, beaconGuiTextures, 90, 220);
        }

        @Override
        public void drawButtonForegroundLayer(int n, int n2) {
            GuiBeacon.this.drawCreativeTabHoveringText(I18n.format("gui.done", new Object[0]), n, n2);
        }
    }

    class PowerButton
    extends Button {
        private final int field_146149_p;
        private final int field_146148_q;

        public PowerButton(int n, int n2, int n3, int n4, int n5) {
            super(n, n2, n3, GuiContainer.inventoryBackground, 0 + Potion.potionTypes[n4].getStatusIconIndex() % 8 * 18, 198 + Potion.potionTypes[n4].getStatusIconIndex() / 8 * 18);
            this.field_146149_p = n4;
            this.field_146148_q = n5;
        }

        @Override
        public void drawButtonForegroundLayer(int n, int n2) {
            String string = I18n.format(Potion.potionTypes[this.field_146149_p].getName(), new Object[0]);
            if (this.field_146148_q >= 3 && this.field_146149_p != Potion.regeneration.id) {
                string = string + " II";
            }
            GuiBeacon.this.drawCreativeTabHoveringText(string, n, n2);
        }
    }

    static class Button
    extends GuiButton {
        private final ResourceLocation field_146145_o;
        private final int field_146144_p;
        private final int field_146143_q;
        private boolean field_146142_r;

        protected Button(int n, int n2, int n3, ResourceLocation resourceLocation, int n4, int n5) {
            super(n, n2, n3, 22, 22, "");
            this.field_146145_o = resourceLocation;
            this.field_146144_p = n4;
            this.field_146143_q = n5;
        }

        @Override
        public void drawButton(Minecraft minecraft, int n, int n2) {
            if (!this.visible) {
                return;
            }
            minecraft.getTextureManager().bindTexture(beaconGuiTextures);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            this.hovered = n >= this.xPosition && n2 >= this.yPosition && n < this.xPosition + this.width && n2 < this.yPosition + this.height;
            \u2603 = 219;
            \u2603 = 0;
            if (!this.enabled) {
                \u2603 += this.width * 2;
            } else if (this.field_146142_r) {
                \u2603 += this.width * 1;
            } else if (this.hovered) {
                \u2603 += this.width * 3;
            }
            this.drawTexturedModalRect(this.xPosition, this.yPosition, \u2603, \u2603, this.width, this.height);
            if (!beaconGuiTextures.equals(this.field_146145_o)) {
                minecraft.getTextureManager().bindTexture(this.field_146145_o);
            }
            this.drawTexturedModalRect(this.xPosition + 2, this.yPosition + 2, this.field_146144_p, this.field_146143_q, 18, 18);
        }

        public boolean func_146141_c() {
            return this.field_146142_r;
        }

        public void func_146140_b(boolean bl) {
            this.field_146142_r = bl;
        }
    }
}

