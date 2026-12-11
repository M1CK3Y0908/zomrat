/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer.tileentity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class TileEntitySignRenderer
extends TileEntitySpecialRenderer<TileEntitySign> {
    private static final ResourceLocation SIGN_TEXTURE = new ResourceLocation("textures/entity/sign.png");
    private final ModelSign model = new ModelSign();

    @Override
    public void renderTileEntityAt(TileEntitySign tileEntitySign2, double d, double d2, double d3, float f, int n2) {
        int n2;
        float \u26034;
        Block block = tileEntitySign2.getBlockType();
        GlStateManager.pushMatrix();
        float \u26032 = 0.6666667f;
        if (block == Blocks.standing_sign) {
            GlStateManager.translate((float)d + 0.5f, (float)d2 + 0.75f * \u26032, (float)d3 + 0.5f);
            float f2 = (float)(tileEntitySign2.getBlockMetadata() * 360) / 16.0f;
            GlStateManager.rotate(-f2, 0.0f, 1.0f, 0.0f);
            this.model.signStick.showModel = true;
        } else {
            TileEntitySign tileEntitySign2;
            int \u26033 = tileEntitySign2.getBlockMetadata();
            \u26034 = 0.0f;
            if (\u26033 == 2) {
                \u26034 = 180.0f;
            }
            if (\u26033 == 4) {
                \u26034 = 90.0f;
            }
            if (\u26033 == 5) {
                \u26034 = -90.0f;
            }
            GlStateManager.translate((float)d + 0.5f, (float)d2 + 0.75f * \u26032, (float)d3 + 0.5f);
            GlStateManager.rotate(-\u26034, 0.0f, 1.0f, 0.0f);
            GlStateManager.translate(0.0f, -0.3125f, -0.4375f);
            this.model.signStick.showModel = false;
        }
        if (n2 >= 0) {
            this.bindTexture(DESTROY_STAGES[n2]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0f, 2.0f, 1.0f);
            GlStateManager.translate(0.0625f, 0.0625f, 0.0625f);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(SIGN_TEXTURE);
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.scale(\u26032, -\u26032, -\u26032);
        this.model.renderSign();
        GlStateManager.popMatrix();
        FontRenderer fontRenderer = this.getFontRenderer();
        \u26034 = 0.015625f * \u26032;
        GlStateManager.translate(0.0f, 0.5f * \u26032, 0.07f * \u26032);
        GlStateManager.scale(\u26034, -\u26034, \u26034);
        GL11.glNormal3f((float)0.0f, (float)0.0f, (float)(-1.0f * \u26034));
        GlStateManager.depthMask(false);
        int \u26035 = 0;
        if (n2 < 0) {
            for (int i = 0; i < tileEntitySign2.signText.length; ++i) {
                if (tileEntitySign2.signText[i] == null) continue;
                IChatComponent iChatComponent = tileEntitySign2.signText[i];
                List<IChatComponent> \u26036 = GuiUtilRenderComponents.splitText(iChatComponent, 90, fontRenderer, false, true);
                String string = string2 = \u26036 != null && \u26036.size() > 0 ? \u26036.get(0).getFormattedText() : "";
                if (i == tileEntitySign2.lineBeingEdited) {
                    String string2 = "> " + string2 + " <";
                    fontRenderer.drawString(string2, -fontRenderer.getStringWidth(string2) / 2, i * 10 - tileEntitySign2.signText.length * 5, \u26035);
                    continue;
                }
                fontRenderer.drawString(string2, -fontRenderer.getStringWidth(string2) / 2, i * 10 - tileEntitySign2.signText.length * 5, \u26035);
            }
        }
        GlStateManager.depthMask(true);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.popMatrix();
        if (n2 >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

