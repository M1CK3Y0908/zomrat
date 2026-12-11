/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.model;

import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.Vec3;

public class TexturedQuad {
    public PositionTextureVertex[] vertexPositions;
    public int nVertices;
    private boolean invertNormal;

    public TexturedQuad(PositionTextureVertex[] positionTextureVertexArray) {
        this.vertexPositions = positionTextureVertexArray;
        this.nVertices = positionTextureVertexArray.length;
    }

    public TexturedQuad(PositionTextureVertex[] positionTextureVertexArray, int n, int n2, int n3, int n4, float f, float f2) {
        this(positionTextureVertexArray);
        \u2603 = 0.0f / f;
        \u2603 = 0.0f / f2;
        positionTextureVertexArray[0] = positionTextureVertexArray[0].setTexturePosition((float)n3 / f - \u2603, (float)n2 / f2 + \u2603);
        positionTextureVertexArray[1] = positionTextureVertexArray[1].setTexturePosition((float)n / f + \u2603, (float)n2 / f2 + \u2603);
        positionTextureVertexArray[2] = positionTextureVertexArray[2].setTexturePosition((float)n / f + \u2603, (float)n4 / f2 - \u2603);
        positionTextureVertexArray[3] = positionTextureVertexArray[3].setTexturePosition((float)n3 / f - \u2603, (float)n4 / f2 - \u2603);
    }

    public void flipFace() {
        PositionTextureVertex[] positionTextureVertexArray = new PositionTextureVertex[this.vertexPositions.length];
        for (int i = 0; i < this.vertexPositions.length; ++i) {
            positionTextureVertexArray[i] = this.vertexPositions[this.vertexPositions.length - i - 1];
        }
        this.vertexPositions = positionTextureVertexArray;
    }

    public void draw(WorldRenderer worldRenderer, float f) {
        Vec3 vec3 = this.vertexPositions[1].vector3D.subtractReverse(this.vertexPositions[0].vector3D);
        \u2603 = this.vertexPositions[1].vector3D.subtractReverse(this.vertexPositions[2].vector3D);
        \u2603 = \u2603.crossProduct(vec3).normalize();
        float \u26032 = (float)\u2603.xCoord;
        float \u26033 = (float)\u2603.yCoord;
        float \u26034 = (float)\u2603.zCoord;
        if (this.invertNormal) {
            \u26032 = -\u26032;
            \u26033 = -\u26033;
            \u26034 = -\u26034;
        }
        worldRenderer.begin(7, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);
        for (int i = 0; i < 4; ++i) {
            PositionTextureVertex positionTextureVertex = this.vertexPositions[i];
            worldRenderer.pos(positionTextureVertex.vector3D.xCoord * (double)f, positionTextureVertex.vector3D.yCoord * (double)f, positionTextureVertex.vector3D.zCoord * (double)f).tex(positionTextureVertex.texturePositionX, positionTextureVertex.texturePositionY).normal(\u26032, \u26033, \u26034).endVertex();
        }
        Tessellator.getInstance().draw();
    }
}

