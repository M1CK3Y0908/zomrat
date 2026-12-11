/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer.culling;

import java.nio.FloatBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.util.MathHelper;

public class ClippingHelperImpl
extends ClippingHelper {
    private static ClippingHelperImpl instance = new ClippingHelperImpl();
    private FloatBuffer projectionMatrixBuffer = GLAllocation.createDirectFloatBuffer(16);
    private FloatBuffer modelviewMatrixBuffer = GLAllocation.createDirectFloatBuffer(16);
    private FloatBuffer field_78564_h = GLAllocation.createDirectFloatBuffer(16);

    public static ClippingHelper getInstance() {
        instance.init();
        return instance;
    }

    private void normalize(float[] fArray) {
        float f = MathHelper.sqrt_float(fArray[0] * fArray[0] + fArray[1] * fArray[1] + fArray[2] * fArray[2]);
        fArray[0] = fArray[0] / f;
        fArray[1] = fArray[1] / f;
        fArray[2] = fArray[2] / f;
        fArray[3] = fArray[3] / f;
    }

    public void init() {
        this.projectionMatrixBuffer.clear();
        this.modelviewMatrixBuffer.clear();
        this.field_78564_h.clear();
        GlStateManager.getFloat(2983, this.projectionMatrixBuffer);
        GlStateManager.getFloat(2982, this.modelviewMatrixBuffer);
        float[] fArray = this.projectionMatrix;
        \u2603 = this.modelviewMatrix;
        this.projectionMatrixBuffer.flip().limit(16);
        this.projectionMatrixBuffer.get(fArray);
        this.modelviewMatrixBuffer.flip().limit(16);
        this.modelviewMatrixBuffer.get(\u2603);
        this.clippingMatrix[0] = \u2603[0] * fArray[0] + \u2603[1] * fArray[4] + \u2603[2] * fArray[8] + \u2603[3] * fArray[12];
        this.clippingMatrix[1] = \u2603[0] * fArray[1] + \u2603[1] * fArray[5] + \u2603[2] * fArray[9] + \u2603[3] * fArray[13];
        this.clippingMatrix[2] = \u2603[0] * fArray[2] + \u2603[1] * fArray[6] + \u2603[2] * fArray[10] + \u2603[3] * fArray[14];
        this.clippingMatrix[3] = \u2603[0] * fArray[3] + \u2603[1] * fArray[7] + \u2603[2] * fArray[11] + \u2603[3] * fArray[15];
        this.clippingMatrix[4] = \u2603[4] * fArray[0] + \u2603[5] * fArray[4] + \u2603[6] * fArray[8] + \u2603[7] * fArray[12];
        this.clippingMatrix[5] = \u2603[4] * fArray[1] + \u2603[5] * fArray[5] + \u2603[6] * fArray[9] + \u2603[7] * fArray[13];
        this.clippingMatrix[6] = \u2603[4] * fArray[2] + \u2603[5] * fArray[6] + \u2603[6] * fArray[10] + \u2603[7] * fArray[14];
        this.clippingMatrix[7] = \u2603[4] * fArray[3] + \u2603[5] * fArray[7] + \u2603[6] * fArray[11] + \u2603[7] * fArray[15];
        this.clippingMatrix[8] = \u2603[8] * fArray[0] + \u2603[9] * fArray[4] + \u2603[10] * fArray[8] + \u2603[11] * fArray[12];
        this.clippingMatrix[9] = \u2603[8] * fArray[1] + \u2603[9] * fArray[5] + \u2603[10] * fArray[9] + \u2603[11] * fArray[13];
        this.clippingMatrix[10] = \u2603[8] * fArray[2] + \u2603[9] * fArray[6] + \u2603[10] * fArray[10] + \u2603[11] * fArray[14];
        this.clippingMatrix[11] = \u2603[8] * fArray[3] + \u2603[9] * fArray[7] + \u2603[10] * fArray[11] + \u2603[11] * fArray[15];
        this.clippingMatrix[12] = \u2603[12] * fArray[0] + \u2603[13] * fArray[4] + \u2603[14] * fArray[8] + \u2603[15] * fArray[12];
        this.clippingMatrix[13] = \u2603[12] * fArray[1] + \u2603[13] * fArray[5] + \u2603[14] * fArray[9] + \u2603[15] * fArray[13];
        this.clippingMatrix[14] = \u2603[12] * fArray[2] + \u2603[13] * fArray[6] + \u2603[14] * fArray[10] + \u2603[15] * fArray[14];
        this.clippingMatrix[15] = \u2603[12] * fArray[3] + \u2603[13] * fArray[7] + \u2603[14] * fArray[11] + \u2603[15] * fArray[15];
        \u2603 = this.frustum[0];
        \u2603[0] = this.clippingMatrix[3] - this.clippingMatrix[0];
        \u2603[1] = this.clippingMatrix[7] - this.clippingMatrix[4];
        \u2603[2] = this.clippingMatrix[11] - this.clippingMatrix[8];
        \u2603[3] = this.clippingMatrix[15] - this.clippingMatrix[12];
        this.normalize(\u2603);
        \u2603 = this.frustum[1];
        \u2603[0] = this.clippingMatrix[3] + this.clippingMatrix[0];
        \u2603[1] = this.clippingMatrix[7] + this.clippingMatrix[4];
        \u2603[2] = this.clippingMatrix[11] + this.clippingMatrix[8];
        \u2603[3] = this.clippingMatrix[15] + this.clippingMatrix[12];
        this.normalize(\u2603);
        \u2603 = this.frustum[2];
        \u2603[0] = this.clippingMatrix[3] + this.clippingMatrix[1];
        \u2603[1] = this.clippingMatrix[7] + this.clippingMatrix[5];
        \u2603[2] = this.clippingMatrix[11] + this.clippingMatrix[9];
        \u2603[3] = this.clippingMatrix[15] + this.clippingMatrix[13];
        this.normalize(\u2603);
        \u2603 = this.frustum[3];
        \u2603[0] = this.clippingMatrix[3] - this.clippingMatrix[1];
        \u2603[1] = this.clippingMatrix[7] - this.clippingMatrix[5];
        \u2603[2] = this.clippingMatrix[11] - this.clippingMatrix[9];
        \u2603[3] = this.clippingMatrix[15] - this.clippingMatrix[13];
        this.normalize(\u2603);
        \u2603 = this.frustum[4];
        \u2603[0] = this.clippingMatrix[3] - this.clippingMatrix[2];
        \u2603[1] = this.clippingMatrix[7] - this.clippingMatrix[6];
        \u2603[2] = this.clippingMatrix[11] - this.clippingMatrix[10];
        \u2603[3] = this.clippingMatrix[15] - this.clippingMatrix[14];
        this.normalize(\u2603);
        \u2603 = this.frustum[5];
        \u2603[0] = this.clippingMatrix[3] + this.clippingMatrix[2];
        \u2603[1] = this.clippingMatrix[7] + this.clippingMatrix[6];
        \u2603[2] = this.clippingMatrix[11] + this.clippingMatrix[10];
        \u2603[3] = this.clippingMatrix[15] + this.clippingMatrix[14];
        this.normalize(\u2603);
    }
}

