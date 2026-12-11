/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.lwjgl.util.glu.Project
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnchantmentNameParts;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;
import org.lwjgl.util.glu.Project;

public class GuiEnchantment
extends GuiContainer {
    private static final ResourceLocation ENCHANTMENT_TABLE_GUI_TEXTURE = new ResourceLocation("textures/gui/container/enchanting_table.png");
    private static final ResourceLocation ENCHANTMENT_TABLE_BOOK_TEXTURE = new ResourceLocation("textures/entity/enchanting_table_book.png");
    private static final ModelBook MODEL_BOOK = new ModelBook();
    private final InventoryPlayer playerInventory;
    private Random random = new Random();
    private ContainerEnchantment container;
    public int field_147073_u;
    public float field_147071_v;
    public float field_147069_w;
    public float field_147082_x;
    public float field_147081_y;
    public float field_147080_z;
    public float field_147076_A;
    ItemStack field_147077_B;
    private final IWorldNameable field_175380_I;

    public GuiEnchantment(InventoryPlayer inventoryPlayer, World world, IWorldNameable iWorldNameable) {
        super(new ContainerEnchantment(inventoryPlayer, world));
        this.playerInventory = inventoryPlayer;
        this.container = (ContainerEnchantment)this.inventorySlots;
        this.field_175380_I = iWorldNameable;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        this.fontRendererObj.drawString(this.field_175380_I.getDisplayName().getUnformattedText(), 12, 5, 0x404040);
        this.fontRendererObj.drawString(this.playerInventory.getDisplayName().getUnformattedText(), 8, this.ySize - 96 + 2, 0x404040);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.func_147068_g();
    }

    @Override
    protected void mouseClicked(int n, int n2, int n3) {
        super.mouseClicked(n, n2, n3);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        for (\u2603 = 0; \u2603 < 3; ++\u2603) {
            \u2603 = n - (\u2603 + 60);
            \u2603 = n2 - (\u2603 + 14 + 19 * \u2603);
            if (\u2603 < 0 || \u2603 < 0 || \u2603 >= 108 || \u2603 >= 19 || !this.container.enchantItem(this.mc.thePlayer, \u2603)) continue;
            this.mc.playerController.sendEnchantPacket(this.container.windowId, \u2603);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_GUI_TEXTURE);
        \u2603 = (this.width - this.xSize) / 2;
        \u2603 = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(\u2603, \u2603, 0, 0, this.xSize, this.ySize);
        GlStateManager.pushMatrix();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        GlStateManager.viewport((scaledResolution.getScaledWidth() - 320) / 2 * scaledResolution.getScaleFactor(), (scaledResolution.getScaledHeight() - 240) / 2 * scaledResolution.getScaleFactor(), 320 * scaledResolution.getScaleFactor(), 240 * scaledResolution.getScaleFactor());
        GlStateManager.translate(-0.34f, 0.23f, 0.0f);
        Project.gluPerspective((float)90.0f, (float)1.3333334f, (float)9.0f, (float)80.0f);
        float \u26032 = 1.0f;
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.translate(0.0f, 3.3f, -16.0f);
        GlStateManager.scale(\u26032, \u26032, \u26032);
        float \u26033 = 5.0f;
        GlStateManager.scale(\u26033, \u26033, \u26033);
        GlStateManager.rotate(180.0f, 0.0f, 0.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_BOOK_TEXTURE);
        GlStateManager.rotate(20.0f, 1.0f, 0.0f, 0.0f);
        float \u26034 = this.field_147076_A + (this.field_147080_z - this.field_147076_A) * f;
        GlStateManager.translate((1.0f - \u26034) * 0.2f, (1.0f - \u26034) * 0.1f, (1.0f - \u26034) * 0.25f);
        GlStateManager.rotate(-(1.0f - \u26034) * 90.0f - 90.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(180.0f, 1.0f, 0.0f, 0.0f);
        float \u26035 = this.field_147069_w + (this.field_147071_v - this.field_147069_w) * f + 0.25f;
        float \u26036 = this.field_147069_w + (this.field_147071_v - this.field_147069_w) * f + 0.75f;
        \u26035 = (\u26035 - (float)MathHelper.truncateDoubleToInt(\u26035)) * 1.6f - 0.3f;
        \u26036 = (\u26036 - (float)MathHelper.truncateDoubleToInt(\u26036)) * 1.6f - 0.3f;
        if (\u26035 < 0.0f) {
            \u26035 = 0.0f;
        }
        if (\u26036 < 0.0f) {
            \u26036 = 0.0f;
        }
        if (\u26035 > 1.0f) {
            \u26035 = 1.0f;
        }
        if (\u26036 > 1.0f) {
            \u26036 = 1.0f;
        }
        GlStateManager.enableRescaleNormal();
        MODEL_BOOK.render(null, 0.0f, \u26035, \u26036, \u26034, 0.0f, 0.0625f);
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.matrixMode(5889);
        GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        EnchantmentNameParts.getInstance().reseedRandomGenerator(this.container.xpSeed);
        int \u26037 = this.container.getLapisAmount();
        for (int i = 0; i < 3; ++i) {
            String string;
            \u2603 = \u2603 + 60;
            \u2603 = \u2603 + 20;
            \u2603 = 86;
            String string2 = EnchantmentNameParts.getInstance().generateNewRandomName();
            this.zLevel = 0.0f;
            this.mc.getTextureManager().bindTexture(ENCHANTMENT_TABLE_GUI_TEXTURE);
            int \u26038 = this.container.enchantLevels[i];
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            if (\u26038 == 0) {
                this.drawTexturedModalRect(\u2603, \u2603 + 14 + 19 * i, 0, 185, 108, 19);
                continue;
            }
            string = "" + \u26038;
            FontRenderer \u26039 = this.mc.standardGalacticFontRenderer;
            int \u260310 = 6839882;
            if (!(\u26037 >= i + 1 && this.mc.thePlayer.experienceLevel >= \u26038 || this.mc.thePlayer.capabilities.isCreativeMode)) {
                this.drawTexturedModalRect(\u2603, \u2603 + 14 + 19 * i, 0, 185, 108, 19);
                this.drawTexturedModalRect(\u2603 + 1, \u2603 + 15 + 19 * i, 16 * i, 239, 16, 16);
                \u26039.drawSplitString(string2, \u2603, \u2603 + 16 + 19 * i, \u2603, (\u260310 & 0xFEFEFE) >> 1);
                \u260310 = 4226832;
            } else {
                int n3 = n - (\u2603 + 60);
                \u2603 = n2 - (\u2603 + 14 + 19 * i);
                if (n3 >= 0 && \u2603 >= 0 && n3 < 108 && \u2603 < 19) {
                    this.drawTexturedModalRect(\u2603, \u2603 + 14 + 19 * i, 0, 204, 108, 19);
                    \u260310 = 0xFFFF80;
                } else {
                    this.drawTexturedModalRect(\u2603, \u2603 + 14 + 19 * i, 0, 166, 108, 19);
                }
                this.drawTexturedModalRect(\u2603 + 1, \u2603 + 15 + 19 * i, 16 * i, 223, 16, 16);
                \u26039.drawSplitString(string2, \u2603, \u2603 + 16 + 19 * i, \u2603, \u260310);
                \u260310 = 8453920;
            }
            \u26039 = this.mc.fontRendererObj;
            \u26039.drawStringWithShadow(string, \u2603 + 86 - \u26039.getStringWidth(string), \u2603 + 16 + 19 * i + 7, \u260310);
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        super.drawScreen(n, n2, f);
        boolean bl = this.mc.thePlayer.capabilities.isCreativeMode;
        int \u26032 = this.container.getLapisAmount();
        for (int i = 0; i < 3; ++i) {
            String string;
            \u2603 = this.container.enchantLevels[i];
            \u2603 = this.container.enchantmentIds[i];
            \u2603 = i + 1;
            if (!this.isPointInRegion(60, 14 + 19 * i, 108, 17, n, n2) || \u2603 <= 0 || \u2603 < 0) continue;
            ArrayList arrayList = Lists.newArrayList();
            if (\u2603 >= 0 && Enchantment.getEnchantmentById(\u2603 & 0xFF) != null) {
                string = Enchantment.getEnchantmentById(\u2603 & 0xFF).getTranslatedName((\u2603 & 0xFF00) >> 8);
                arrayList.add(EnumChatFormatting.WHITE.toString() + EnumChatFormatting.ITALIC.toString() + I18n.format("container.enchant.clue", string));
            }
            if (!bl) {
                if (\u2603 >= 0) {
                    arrayList.add("");
                }
                if (this.mc.thePlayer.experienceLevel < \u2603) {
                    arrayList.add(EnumChatFormatting.RED.toString() + "Level Requirement: " + this.container.enchantLevels[i]);
                } else {
                    string = "";
                    string = \u2603 == 1 ? I18n.format("container.enchant.lapis.one", new Object[0]) : I18n.format("container.enchant.lapis.many", \u2603);
                    if (\u26032 >= \u2603) {
                        arrayList.add(EnumChatFormatting.GRAY.toString() + "" + string);
                    } else {
                        arrayList.add(EnumChatFormatting.RED.toString() + "" + string);
                    }
                    string = \u2603 == 1 ? I18n.format("container.enchant.level.one", new Object[0]) : I18n.format("container.enchant.level.many", \u2603);
                    arrayList.add(EnumChatFormatting.GRAY.toString() + "" + string);
                }
            }
            this.drawHoveringText(arrayList, n, n2);
            break;
        }
    }

    public void func_147068_g() {
        ItemStack itemStack = this.inventorySlots.getSlot(0).getStack();
        if (!ItemStack.areItemStacksEqual(itemStack, this.field_147077_B)) {
            this.field_147077_B = itemStack;
            do {
                this.field_147082_x += (float)(this.random.nextInt(4) - this.random.nextInt(4));
            } while (this.field_147071_v <= this.field_147082_x + 1.0f && this.field_147071_v >= this.field_147082_x - 1.0f);
        }
        ++this.field_147073_u;
        this.field_147069_w = this.field_147071_v;
        this.field_147076_A = this.field_147080_z;
        boolean \u26032 = false;
        for (int i = 0; i < 3; ++i) {
            if (this.container.enchantLevels[i] == 0) continue;
            \u26032 = true;
        }
        this.field_147080_z = \u26032 ? (this.field_147080_z += 0.2f) : (this.field_147080_z -= 0.2f);
        this.field_147080_z = MathHelper.clamp_float(this.field_147080_z, 0.0f, 1.0f);
        float f = (this.field_147082_x - this.field_147071_v) * 0.4f;
        \u2603 = 0.2f;
        f = MathHelper.clamp_float(f, -\u2603, \u2603);
        this.field_147081_y += (f - this.field_147081_y) * 0.9f;
        this.field_147071_v += this.field_147081_y;
    }
}

