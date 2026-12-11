/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.util.vector.Matrix4f
 *  org.lwjgl.util.vector.ReadableVector3f
 *  org.lwjgl.util.vector.Vector3f
 *  org.lwjgl.util.vector.Vector4f
 */
package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.EnumFaceDirection;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.BlockPartRotation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.ReadableVector3f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

public class FaceBakery {
    private static final float SCALE_ROTATION_22_5 = 1.0f / (float)Math.cos(0.3926991f) - 1.0f;
    private static final float SCALE_ROTATION_GENERAL = 1.0f / (float)Math.cos(0.7853981852531433) - 1.0f;

    public BakedQuad makeBakedQuad(Vector3f vector3f, Vector3f vector3f2, BlockPartFace blockPartFace, TextureAtlasSprite textureAtlasSprite, EnumFacing enumFacing, ModelRotation modelRotation, BlockPartRotation blockPartRotation, boolean bl, boolean bl2) {
        int[] nArray = this.makeQuadVertexData(blockPartFace, textureAtlasSprite, enumFacing, this.getPositionsDiv16(vector3f, vector3f2), modelRotation, blockPartRotation, bl, bl2);
        EnumFacing \u26032 = FaceBakery.getFacingFromVertexData(nArray);
        if (bl) {
            this.lockUv(nArray, \u26032, blockPartFace.blockFaceUV, textureAtlasSprite);
        }
        if (blockPartRotation == null) {
            this.applyFacing(nArray, \u26032);
        }
        return new BakedQuad(nArray, blockPartFace.tintIndex, \u26032);
    }

    private int[] makeQuadVertexData(BlockPartFace blockPartFace, TextureAtlasSprite textureAtlasSprite, EnumFacing enumFacing, float[] fArray, ModelRotation modelRotation, BlockPartRotation blockPartRotation, boolean bl, boolean bl2) {
        int[] nArray = new int[28];
        for (int i = 0; i < 4; ++i) {
            this.fillVertexData(nArray, i, enumFacing, blockPartFace, fArray, textureAtlasSprite, modelRotation, blockPartRotation, bl, bl2);
        }
        return nArray;
    }

    private int getFaceShadeColor(EnumFacing enumFacing) {
        float f = this.getFaceBrightness(enumFacing);
        int \u26032 = MathHelper.clamp_int((int)(f * 255.0f), 0, 255);
        return 0xFF000000 | \u26032 << 16 | \u26032 << 8 | \u26032;
    }

    private float getFaceBrightness(EnumFacing enumFacing) {
        switch (enumFacing) {
            case DOWN: {
                return 0.5f;
            }
            case UP: {
                return 1.0f;
            }
            case NORTH: 
            case SOUTH: {
                return 0.8f;
            }
            case WEST: 
            case EAST: {
                return 0.6f;
            }
        }
        return 1.0f;
    }

    private float[] getPositionsDiv16(Vector3f vector3f, Vector3f vector3f2) {
        float[] fArray = new float[EnumFacing.values().length];
        fArray[EnumFaceDirection.Constants.WEST_INDEX] = vector3f.x / 16.0f;
        fArray[EnumFaceDirection.Constants.DOWN_INDEX] = vector3f.y / 16.0f;
        fArray[EnumFaceDirection.Constants.NORTH_INDEX] = vector3f.z / 16.0f;
        fArray[EnumFaceDirection.Constants.EAST_INDEX] = vector3f2.x / 16.0f;
        fArray[EnumFaceDirection.Constants.UP_INDEX] = vector3f2.y / 16.0f;
        fArray[EnumFaceDirection.Constants.SOUTH_INDEX] = vector3f2.z / 16.0f;
        return fArray;
    }

    private void fillVertexData(int[] nArray, int n, EnumFacing enumFacing, BlockPartFace blockPartFace, float[] fArray, TextureAtlasSprite textureAtlasSprite, ModelRotation modelRotation, BlockPartRotation blockPartRotation, boolean bl, boolean bl2) {
        EnumFacing enumFacing2 = modelRotation.rotateFace(enumFacing);
        int \u26032 = bl2 ? this.getFaceShadeColor(enumFacing2) : -1;
        EnumFaceDirection.VertexInformation \u26033 = EnumFaceDirection.getFacing(enumFacing).getVertexInformation(n);
        Vector3f \u26034 = new Vector3f(fArray[\u26033.xIndex], fArray[\u26033.yIndex], fArray[\u26033.zIndex]);
        this.rotatePart(\u26034, blockPartRotation);
        int \u26035 = this.rotateVertex(\u26034, enumFacing, n, modelRotation, bl);
        this.storeVertexData(nArray, \u26035, n, \u26034, \u26032, textureAtlasSprite, blockPartFace.blockFaceUV);
    }

    private void storeVertexData(int[] nArray, int n, int n2, Vector3f vector3f, int n3, TextureAtlasSprite textureAtlasSprite, BlockFaceUV blockFaceUV) {
        int n4 = n * 7;
        nArray[n4] = Float.floatToRawIntBits(vector3f.x);
        nArray[n4 + 1] = Float.floatToRawIntBits(vector3f.y);
        nArray[n4 + 2] = Float.floatToRawIntBits(vector3f.z);
        nArray[n4 + 3] = n3;
        nArray[n4 + 4] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedU(blockFaceUV.func_178348_a(n2)));
        nArray[n4 + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedV(blockFaceUV.func_178346_b(n2)));
    }

    private void rotatePart(Vector3f vector3f, BlockPartRotation blockPartRotation) {
        if (blockPartRotation == null) {
            return;
        }
        Matrix4f matrix4f = this.getMatrixIdentity();
        Vector3f \u26032 = new Vector3f(0.0f, 0.0f, 0.0f);
        switch (blockPartRotation.axis) {
            case X: {
                Matrix4f.rotate((float)(blockPartRotation.angle * ((float)Math.PI / 180)), (Vector3f)new Vector3f(1.0f, 0.0f, 0.0f), (Matrix4f)matrix4f, (Matrix4f)matrix4f);
                \u26032.set(0.0f, 1.0f, 1.0f);
                break;
            }
            case Y: {
                Matrix4f.rotate((float)(blockPartRotation.angle * ((float)Math.PI / 180)), (Vector3f)new Vector3f(0.0f, 1.0f, 0.0f), (Matrix4f)matrix4f, (Matrix4f)matrix4f);
                \u26032.set(1.0f, 0.0f, 1.0f);
                break;
            }
            case Z: {
                Matrix4f.rotate((float)(blockPartRotation.angle * ((float)Math.PI / 180)), (Vector3f)new Vector3f(0.0f, 0.0f, 1.0f), (Matrix4f)matrix4f, (Matrix4f)matrix4f);
                \u26032.set(1.0f, 1.0f, 0.0f);
            }
        }
        if (blockPartRotation.rescale) {
            if (Math.abs(blockPartRotation.angle) == 22.5f) {
                \u26032.scale(SCALE_ROTATION_22_5);
            } else {
                \u26032.scale(SCALE_ROTATION_GENERAL);
            }
            Vector3f.add((Vector3f)\u26032, (Vector3f)new Vector3f(1.0f, 1.0f, 1.0f), (Vector3f)\u26032);
        } else {
            \u26032.set(1.0f, 1.0f, 1.0f);
        }
        this.rotateScale(vector3f, new Vector3f((ReadableVector3f)blockPartRotation.origin), matrix4f, \u26032);
    }

    public int rotateVertex(Vector3f vector3f, EnumFacing enumFacing, int n, ModelRotation modelRotation, boolean bl) {
        if (modelRotation == ModelRotation.X0_Y0) {
            return n;
        }
        this.rotateScale(vector3f, new Vector3f(0.5f, 0.5f, 0.5f), modelRotation.getMatrix4d(), new Vector3f(1.0f, 1.0f, 1.0f));
        return modelRotation.rotateVertex(enumFacing, n);
    }

    private void rotateScale(Vector3f vector3f, Vector3f vector3f2, Matrix4f matrix4f, Vector3f vector3f3) {
        Vector4f vector4f = new Vector4f(vector3f.x - vector3f2.x, vector3f.y - vector3f2.y, vector3f.z - vector3f2.z, 1.0f);
        Matrix4f.transform((Matrix4f)matrix4f, (Vector4f)vector4f, (Vector4f)vector4f);
        vector4f.x *= vector3f3.x;
        vector4f.y *= vector3f3.y;
        vector4f.z *= vector3f3.z;
        vector3f.set(vector4f.x + vector3f2.x, vector4f.y + vector3f2.y, vector4f.z + vector3f2.z);
    }

    private Matrix4f getMatrixIdentity() {
        Matrix4f matrix4f = new Matrix4f();
        matrix4f.setIdentity();
        return matrix4f;
    }

    public static EnumFacing getFacingFromVertexData(int[] nArray) {
        Vector3f vector3f = new Vector3f(Float.intBitsToFloat(nArray[0]), Float.intBitsToFloat(nArray[1]), Float.intBitsToFloat(nArray[2]));
        \u2603 = new Vector3f(Float.intBitsToFloat(nArray[7]), Float.intBitsToFloat(nArray[8]), Float.intBitsToFloat(nArray[9]));
        \u2603 = new Vector3f(Float.intBitsToFloat(nArray[14]), Float.intBitsToFloat(nArray[15]), Float.intBitsToFloat(nArray[16]));
        \u2603 = new Vector3f();
        \u2603 = new Vector3f();
        \u2603 = new Vector3f();
        Vector3f.sub((Vector3f)vector3f, (Vector3f)\u2603, (Vector3f)\u2603);
        Vector3f.sub((Vector3f)\u2603, (Vector3f)\u2603, (Vector3f)\u2603);
        Vector3f.cross((Vector3f)\u2603, (Vector3f)\u2603, (Vector3f)\u2603);
        float \u26032 = (float)Math.sqrt(\u2603.x * \u2603.x + \u2603.y * \u2603.y + \u2603.z * \u2603.z);
        \u2603.x /= \u26032;
        \u2603.y /= \u26032;
        \u2603.z /= \u26032;
        EnumFacing \u26033 = null;
        float \u26034 = 0.0f;
        for (EnumFacing enumFacing : EnumFacing.values()) {
            Vec3i vec3i = enumFacing.getDirectionVec();
            Vector3f \u26035 = new Vector3f((float)vec3i.getX(), (float)vec3i.getY(), (float)vec3i.getZ());
            float \u26036 = Vector3f.dot((Vector3f)\u2603, (Vector3f)\u26035);
            if (!(\u26036 >= 0.0f) || !(\u26036 > \u26034)) continue;
            \u26034 = \u26036;
            \u26033 = enumFacing;
        }
        if (\u26033 == null) {
            return EnumFacing.UP;
        }
        return \u26033;
    }

    public void lockUv(int[] nArray, EnumFacing enumFacing, BlockFaceUV blockFaceUV, TextureAtlasSprite textureAtlasSprite) {
        for (int i = 0; i < 4; ++i) {
            this.lockVertexUv(i, nArray, enumFacing, blockFaceUV, textureAtlasSprite);
        }
    }

    private void applyFacing(int[] nArray, EnumFacing enumFacing2) {
        EnumFacing enumFacing2;
        int[] nArray2 = new int[nArray.length];
        System.arraycopy(nArray, 0, nArray2, 0, nArray.length);
        float[] \u26032 = new float[EnumFacing.values().length];
        \u26032[EnumFaceDirection.Constants.WEST_INDEX] = 999.0f;
        \u26032[EnumFaceDirection.Constants.DOWN_INDEX] = 999.0f;
        \u26032[EnumFaceDirection.Constants.NORTH_INDEX] = 999.0f;
        \u26032[EnumFaceDirection.Constants.EAST_INDEX] = -999.0f;
        \u26032[EnumFaceDirection.Constants.UP_INDEX] = -999.0f;
        \u26032[EnumFaceDirection.Constants.SOUTH_INDEX] = -999.0f;
        for (int i = 0; i < 4; ++i) {
            i = 7 * i;
            float f = Float.intBitsToFloat(nArray2[i]);
            \u2603 = Float.intBitsToFloat(nArray2[i + 1]);
            \u26034 = Float.intBitsToFloat(nArray2[i + 2]);
            if (f < \u26032[EnumFaceDirection.Constants.WEST_INDEX]) {
                \u26032[EnumFaceDirection.Constants.WEST_INDEX] = f;
            }
            if (\u2603 < \u26032[EnumFaceDirection.Constants.DOWN_INDEX]) {
                \u26032[EnumFaceDirection.Constants.DOWN_INDEX] = \u2603;
            }
            if (\u26034 < \u26032[EnumFaceDirection.Constants.NORTH_INDEX]) {
                \u26032[EnumFaceDirection.Constants.NORTH_INDEX] = \u26034;
            }
            if (f > \u26032[EnumFaceDirection.Constants.EAST_INDEX]) {
                \u26032[EnumFaceDirection.Constants.EAST_INDEX] = f;
            }
            if (\u2603 > \u26032[EnumFaceDirection.Constants.UP_INDEX]) {
                \u26032[EnumFaceDirection.Constants.UP_INDEX] = \u2603;
            }
            if (!(\u26034 > \u26032[EnumFaceDirection.Constants.SOUTH_INDEX])) continue;
            \u26032[EnumFaceDirection.Constants.SOUTH_INDEX] = \u26034;
        }
        EnumFaceDirection \u26033 = EnumFaceDirection.getFacing(enumFacing2);
        for (int i = 0; i < 4; ++i) {
            \u2603 = 7 * i;
            EnumFaceDirection.VertexInformation vertexInformation = \u26033.getVertexInformation(i);
            float \u26034 = \u26032[vertexInformation.xIndex];
            float \u26035 = \u26032[vertexInformation.yIndex];
            float \u26036 = \u26032[vertexInformation.zIndex];
            nArray[\u2603] = Float.floatToRawIntBits(\u26034);
            nArray[\u2603 + 1] = Float.floatToRawIntBits(\u26035);
            nArray[\u2603 + 2] = Float.floatToRawIntBits(\u26036);
            for (int j = 0; j < 4; ++j) {
                \u2603 = 7 * j;
                float f = Float.intBitsToFloat(nArray2[\u2603]);
                \u2603 = Float.intBitsToFloat(nArray2[\u2603 + 1]);
                \u2603 = Float.intBitsToFloat(nArray2[\u2603 + 2]);
                if (!MathHelper.epsilonEquals(\u26034, f) || !MathHelper.epsilonEquals(\u26035, \u2603) || !MathHelper.epsilonEquals(\u26036, \u2603)) continue;
                nArray[\u2603 + 4] = nArray2[\u2603 + 4];
                nArray[\u2603 + 4 + 1] = nArray2[\u2603 + 4 + 1];
            }
        }
    }

    private void lockVertexUv(int n, int[] nArray, EnumFacing enumFacing, BlockFaceUV blockFaceUV, TextureAtlasSprite textureAtlasSprite) {
        int n2 = 7 * n;
        float \u26032 = Float.intBitsToFloat(nArray[n2]);
        float \u26033 = Float.intBitsToFloat(nArray[n2 + 1]);
        float \u26034 = Float.intBitsToFloat(nArray[n2 + 2]);
        if (\u26032 < -0.1f || \u26032 >= 1.1f) {
            \u26032 -= (float)MathHelper.floor_float(\u26032);
        }
        if (\u26033 < -0.1f || \u26033 >= 1.1f) {
            \u26033 -= (float)MathHelper.floor_float(\u26033);
        }
        if (\u26034 < -0.1f || \u26034 >= 1.1f) {
            \u26034 -= (float)MathHelper.floor_float(\u26034);
        }
        float \u26035 = 0.0f;
        float \u26036 = 0.0f;
        switch (enumFacing) {
            case DOWN: {
                \u26035 = \u26032 * 16.0f;
                \u26036 = (1.0f - \u26034) * 16.0f;
                break;
            }
            case UP: {
                \u26035 = \u26032 * 16.0f;
                \u26036 = \u26034 * 16.0f;
                break;
            }
            case NORTH: {
                \u26035 = (1.0f - \u26032) * 16.0f;
                \u26036 = (1.0f - \u26033) * 16.0f;
                break;
            }
            case SOUTH: {
                \u26035 = \u26032 * 16.0f;
                \u26036 = (1.0f - \u26033) * 16.0f;
                break;
            }
            case WEST: {
                \u26035 = \u26034 * 16.0f;
                \u26036 = (1.0f - \u26033) * 16.0f;
                break;
            }
            case EAST: {
                \u26035 = (1.0f - \u26034) * 16.0f;
                \u26036 = (1.0f - \u26033) * 16.0f;
            }
        }
        \u2603 = blockFaceUV.func_178345_c(n) * 7;
        nArray[\u2603 + 4] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedU(\u26035));
        nArray[\u2603 + 4 + 1] = Float.floatToRawIntBits(textureAtlasSprite.getInterpolatedV(\u26036));
    }
}

