/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.tileentity;

import java.util.Calendar;
import net.minecraft.block.BlockChest;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelLargeChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;

public class TileEntityChestRenderer
extends TileEntitySpecialRenderer<TileEntityChest> {
    private static final ResourceLocation textureTrappedDouble = new ResourceLocation("textures/entity/chest/trapped_double.png");
    private static final ResourceLocation textureChristmasDouble = new ResourceLocation("textures/entity/chest/christmas_double.png");
    private static final ResourceLocation textureNormalDouble = new ResourceLocation("textures/entity/chest/normal_double.png");
    private static final ResourceLocation textureTrapped = new ResourceLocation("textures/entity/chest/trapped.png");
    private static final ResourceLocation textureChristmas = new ResourceLocation("textures/entity/chest/christmas.png");
    private static final ResourceLocation textureNormal = new ResourceLocation("textures/entity/chest/normal.png");
    private ModelChest simpleChest = new ModelChest();
    private ModelChest largeChest = new ModelLargeChest();
    private boolean isChristmas;

    public TileEntityChestRenderer() {
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(2) + 1 == 12 && calendar.get(5) >= 24 && calendar.get(5) <= 26) {
            this.isChristmas = true;
        }
    }

    @Override
    public void renderTileEntityAt(TileEntityChest tileEntityChest, double d, double d2, double d3, float f, int n) {
        int \u26032;
        GlStateManager.enableDepth();
        GlStateManager.depthFunc(515);
        GlStateManager.depthMask(true);
        if (!tileEntityChest.hasWorldObj()) {
            \u26032 = 0;
        } else {
            Object object = tileEntityChest.getBlockType();
            \u26032 = tileEntityChest.getBlockMetadata();
            if (object instanceof BlockChest && \u26032 == 0) {
                ((BlockChest)object).checkForSurroundingChests(tileEntityChest.getWorld(), tileEntityChest.getPos(), tileEntityChest.getWorld().getBlockState(tileEntityChest.getPos()));
                \u26032 = tileEntityChest.getBlockMetadata();
            }
            tileEntityChest.checkForAdjacentChests();
        }
        if (tileEntityChest.adjacentChestZNeg != null || tileEntityChest.adjacentChestXNeg != null) {
            return;
        }
        if (tileEntityChest.adjacentChestXPos != null || tileEntityChest.adjacentChestZPos != null) {
            object = this.largeChest;
            if (n >= 0) {
                this.bindTexture(DESTROY_STAGES[n]);
                GlStateManager.matrixMode(5890);
                GlStateManager.pushMatrix();
                GlStateManager.scale(8.0f, 4.0f, 1.0f);
                GlStateManager.translate(0.0625f, 0.0625f, 0.0625f);
                GlStateManager.matrixMode(5888);
            } else if (this.isChristmas) {
                this.bindTexture(textureChristmasDouble);
            } else if (tileEntityChest.getChestType() == 1) {
                this.bindTexture(textureTrappedDouble);
            } else {
                this.bindTexture(textureNormalDouble);
            }
        } else {
            object = this.simpleChest;
            if (n >= 0) {
                this.bindTexture(DESTROY_STAGES[n]);
                GlStateManager.matrixMode(5890);
                GlStateManager.pushMatrix();
                GlStateManager.scale(4.0f, 4.0f, 1.0f);
                GlStateManager.translate(0.0625f, 0.0625f, 0.0625f);
                GlStateManager.matrixMode(5888);
            } else if (this.isChristmas) {
                this.bindTexture(textureChristmas);
            } else if (tileEntityChest.getChestType() == 1) {
                this.bindTexture(textureTrapped);
            } else {
                this.bindTexture(textureNormal);
            }
        }
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        if (n < 0) {
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        }
        GlStateManager.translate((float)d, (float)d2 + 1.0f, (float)d3 + 1.0f);
        GlStateManager.scale(1.0f, -1.0f, -1.0f);
        GlStateManager.translate(0.5f, 0.5f, 0.5f);
        int n2 = 0;
        if (\u26032 == 2) {
            n2 = 180;
        }
        if (\u26032 == 3) {
            n2 = 0;
        }
        if (\u26032 == 4) {
            n2 = 90;
        }
        if (\u26032 == 5) {
            n2 = -90;
        }
        if (\u26032 == 2 && tileEntityChest.adjacentChestXPos != null) {
            GlStateManager.translate(1.0f, 0.0f, 0.0f);
        }
        if (\u26032 == 5 && tileEntityChest.adjacentChestZPos != null) {
            GlStateManager.translate(0.0f, 0.0f, -1.0f);
        }
        GlStateManager.rotate(n2, 0.0f, 1.0f, 0.0f);
        GlStateManager.translate(-0.5f, -0.5f, -0.5f);
        float \u26033 = tileEntityChest.prevLidAngle + (tileEntityChest.lidAngle - tileEntityChest.prevLidAngle) * f;
        if (tileEntityChest.adjacentChestZNeg != null && (\u2603 = tileEntityChest.adjacentChestZNeg.prevLidAngle + (tileEntityChest.adjacentChestZNeg.lidAngle - tileEntityChest.adjacentChestZNeg.prevLidAngle) * f) > \u26033) {
            \u26033 = \u2603;
        }
        if (tileEntityChest.adjacentChestXNeg != null && (\u2603 = tileEntityChest.adjacentChestXNeg.prevLidAngle + (tileEntityChest.adjacentChestXNeg.lidAngle - tileEntityChest.adjacentChestXNeg.prevLidAngle) * f) > \u26033) {
            \u26033 = \u2603;
        }
        \u26033 = 1.0f - \u26033;
        \u26033 = 1.0f - \u26033 * \u26033 * \u26033;
        ((ModelChest)object).chestLid.rotateAngleX = -(\u26033 * (float)Math.PI / 2.0f);
        ((ModelChest)object).renderAll();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        if (n >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

