/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer;

import java.util.Collection;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public abstract class InventoryEffectRenderer
extends GuiContainer {
    private boolean hasActivePotionEffects;

    public InventoryEffectRenderer(Container container) {
        super(container);
    }

    @Override
    public void initGui() {
        super.initGui();
        this.updateActivePotionEffects();
    }

    protected void updateActivePotionEffects() {
        if (!this.mc.thePlayer.getActivePotionEffects().isEmpty()) {
            this.guiLeft = 160 + (this.width - this.xSize - 200) / 2;
            this.hasActivePotionEffects = true;
        } else {
            this.guiLeft = (this.width - this.xSize) / 2;
            this.hasActivePotionEffects = false;
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        super.drawScreen(n, n2, f);
        if (this.hasActivePotionEffects) {
            this.drawActivePotionEffects();
        }
    }

    private void drawActivePotionEffects() {
        int n = this.guiLeft - 124;
        \u2603 = this.guiTop;
        \u2603 = 166;
        Collection<PotionEffect> \u26032 = this.mc.thePlayer.getActivePotionEffects();
        if (\u26032.isEmpty()) {
            return;
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableLighting();
        \u2603 = 33;
        if (\u26032.size() > 5) {
            \u2603 = 132 / (\u26032.size() - 1);
        }
        for (PotionEffect potionEffect : this.mc.thePlayer.getActivePotionEffects()) {
            Potion potion = Potion.potionTypes[potionEffect.getPotionID()];
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            this.mc.getTextureManager().bindTexture(inventoryBackground);
            this.drawTexturedModalRect(n, \u2603, 0, 166, 140, 32);
            if (potion.hasStatusIcon()) {
                int n2 = potion.getStatusIconIndex();
                this.drawTexturedModalRect(n + 6, \u2603 + 7, 0 + n2 % 8 * 18, 198 + n2 / 8 * 18, 18, 18);
            }
            String \u26033 = I18n.format(potion.getName(), new Object[0]);
            if (potionEffect.getAmplifier() == 1) {
                \u26033 = \u26033 + " " + I18n.format("enchantment.level.2", new Object[0]);
            } else if (potionEffect.getAmplifier() == 2) {
                \u26033 = \u26033 + " " + I18n.format("enchantment.level.3", new Object[0]);
            } else if (potionEffect.getAmplifier() == 3) {
                \u26033 = \u26033 + " " + I18n.format("enchantment.level.4", new Object[0]);
            }
            this.fontRendererObj.drawStringWithShadow(\u26033, n + 10 + 18, \u2603 + 6, 0xFFFFFF);
            String \u26034 = Potion.getDurationString(potionEffect);
            this.fontRendererObj.drawStringWithShadow(\u26034, n + 10 + 18, \u2603 + 6 + 10, 0x7F7F7F);
            \u2603 += \u2603;
        }
    }
}

