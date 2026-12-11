/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.block.model;

import java.util.Arrays;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class BreakingFour
extends BakedQuad {
    private final TextureAtlasSprite texture;

    public BreakingFour(BakedQuad bakedQuad, TextureAtlasSprite textureAtlasSprite) {
        super(Arrays.copyOf(bakedQuad.getVertexData(), bakedQuad.getVertexData().length), bakedQuad.tintIndex, FaceBakery.getFacingFromVertexData(bakedQuad.getVertexData()));
        this.texture = textureAtlasSprite;
        this.remapQuad();
    }

    private void remapQuad() {
        for (int i = 0; i < 4; ++i) {
            this.remapVert(i);
        }
    }

    private void remapVert(int n) {
        \u2603 = 7 * n;
        float f = Float.intBitsToFloat(this.vertexData[\u2603]);
        \u2603 = Float.intBitsToFloat(this.vertexData[\u2603 + 1]);
        \u2603 = Float.intBitsToFloat(this.vertexData[\u2603 + 2]);
        \u2603 = 0.0f;
        \u2603 = 0.0f;
        switch (this.face) {
            case DOWN: {
                \u2603 = f * 16.0f;
                \u2603 = (1.0f - \u2603) * 16.0f;
                break;
            }
            case UP: {
                \u2603 = f * 16.0f;
                \u2603 = \u2603 * 16.0f;
                break;
            }
            case NORTH: {
                \u2603 = (1.0f - f) * 16.0f;
                \u2603 = (1.0f - \u2603) * 16.0f;
                break;
            }
            case SOUTH: {
                \u2603 = f * 16.0f;
                \u2603 = (1.0f - \u2603) * 16.0f;
                break;
            }
            case WEST: {
                \u2603 = \u2603 * 16.0f;
                \u2603 = (1.0f - \u2603) * 16.0f;
                break;
            }
            case EAST: {
                \u2603 = (1.0f - \u2603) * 16.0f;
                \u2603 = (1.0f - \u2603) * 16.0f;
            }
        }
        this.vertexData[\u2603 + 4] = Float.floatToRawIntBits(this.texture.getInterpolatedU(\u2603));
        this.vertexData[\u2603 + 4 + 1] = Float.floatToRawIntBits(this.texture.getInterpolatedV(\u2603));
    }
}

