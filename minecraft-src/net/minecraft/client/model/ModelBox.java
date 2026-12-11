/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.client.renderer.WorldRenderer;

public class ModelBox {
    private PositionTextureVertex[] vertexPositions;
    private TexturedQuad[] quadList;
    public final float posX1;
    public final float posY1;
    public final float posZ1;
    public final float posX2;
    public final float posY2;
    public final float posZ2;
    public String boxName;

    public ModelBox(ModelRenderer modelRenderer, int n, int n2, float f, float f2, float f3, int n3, int n4, int n5, float f4) {
        this(modelRenderer, n, n2, f, f2, f3, n3, n4, n5, f4, modelRenderer.mirror);
    }

    public ModelBox(ModelRenderer modelRenderer, int n, int n2, float f, float f2, float f3, int n3, int n4, int n5, float f4, boolean bl) {
        this.posX1 = f;
        this.posY1 = f2;
        this.posZ1 = f3;
        this.posX2 = f + (float)n3;
        this.posY2 = f2 + (float)n4;
        this.posZ2 = f3 + (float)n5;
        this.vertexPositions = new PositionTextureVertex[8];
        this.quadList = new TexturedQuad[6];
        float f5 = f + (float)n3;
        \u2603 = f2 + (float)n4;
        \u2603 = f3 + (float)n5;
        f -= f4;
        f2 -= f4;
        f3 -= f4;
        f5 += f4;
        \u2603 += f4;
        \u2603 += f4;
        if (bl) {
            \u2603 = f5;
            f5 = f;
            f = \u2603;
        }
        PositionTextureVertex \u26032 = new PositionTextureVertex(f, f2, f3, 0.0f, 0.0f);
        PositionTextureVertex \u26033 = new PositionTextureVertex(f5, f2, f3, 0.0f, 8.0f);
        PositionTextureVertex \u26034 = new PositionTextureVertex(f5, \u2603, f3, 8.0f, 8.0f);
        PositionTextureVertex \u26035 = new PositionTextureVertex(f, \u2603, f3, 8.0f, 0.0f);
        PositionTextureVertex \u26036 = new PositionTextureVertex(f, f2, \u2603, 0.0f, 0.0f);
        PositionTextureVertex \u26037 = new PositionTextureVertex(f5, f2, \u2603, 0.0f, 8.0f);
        PositionTextureVertex \u26038 = new PositionTextureVertex(f5, \u2603, \u2603, 8.0f, 8.0f);
        PositionTextureVertex \u26039 = new PositionTextureVertex(f, \u2603, \u2603, 8.0f, 0.0f);
        this.vertexPositions[0] = \u26032;
        this.vertexPositions[1] = \u26033;
        this.vertexPositions[2] = \u26034;
        this.vertexPositions[3] = \u26035;
        this.vertexPositions[4] = \u26036;
        this.vertexPositions[5] = \u26037;
        this.vertexPositions[6] = \u26038;
        this.vertexPositions[7] = \u26039;
        this.quadList[0] = new TexturedQuad(new PositionTextureVertex[]{\u26037, \u26033, \u26034, \u26038}, n + n5 + n3, n2 + n5, n + n5 + n3 + n5, n2 + n5 + n4, modelRenderer.textureWidth, modelRenderer.textureHeight);
        this.quadList[1] = new TexturedQuad(new PositionTextureVertex[]{\u26032, \u26036, \u26039, \u26035}, n, n2 + n5, n + n5, n2 + n5 + n4, modelRenderer.textureWidth, modelRenderer.textureHeight);
        this.quadList[2] = new TexturedQuad(new PositionTextureVertex[]{\u26037, \u26036, \u26032, \u26033}, n + n5, n2, n + n5 + n3, n2 + n5, modelRenderer.textureWidth, modelRenderer.textureHeight);
        this.quadList[3] = new TexturedQuad(new PositionTextureVertex[]{\u26034, \u26035, \u26039, \u26038}, n + n5 + n3, n2 + n5, n + n5 + n3 + n3, n2, modelRenderer.textureWidth, modelRenderer.textureHeight);
        this.quadList[4] = new TexturedQuad(new PositionTextureVertex[]{\u26033, \u26032, \u26035, \u26034}, n + n5, n2 + n5, n + n5 + n3, n2 + n5 + n4, modelRenderer.textureWidth, modelRenderer.textureHeight);
        this.quadList[5] = new TexturedQuad(new PositionTextureVertex[]{\u26036, \u26037, \u26038, \u26039}, n + n5 + n3 + n5, n2 + n5, n + n5 + n3 + n5 + n3, n2 + n5 + n4, modelRenderer.textureWidth, modelRenderer.textureHeight);
        if (bl) {
            for (int i = 0; i < this.quadList.length; ++i) {
                this.quadList[i].flipFace();
            }
        }
    }

    public void render(WorldRenderer worldRenderer, float f) {
        for (int i = 0; i < this.quadList.length; ++i) {
            this.quadList[i].draw(worldRenderer, f);
        }
    }

    public ModelBox setBoxName(String string) {
        this.boxName = string;
        return this;
    }
}

