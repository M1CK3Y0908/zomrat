/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFlameFX
extends EntityFX {
    private float flameScale;

    protected EntityFlameFX(World world, double d, double d2, double d3, double d4, double d5, double d6) {
        super(world, d, d2, d3, d4, d5, d6);
        this.motionX = this.motionX * (double)0.01f + d4;
        this.motionY = this.motionY * (double)0.01f + d5;
        this.motionZ = this.motionZ * (double)0.01f + d6;
        this.posX += (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.05f);
        this.posY += (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.05f);
        this.posZ += (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.05f);
        this.flameScale = this.particleScale;
        this.particleBlue = 1.0f;
        this.particleGreen = 1.0f;
        this.particleRed = 1.0f;
        this.particleMaxAge = (int)(8.0 / (Math.random() * 0.8 + 0.2)) + 4;
        this.noClip = true;
        this.setParticleTextureIndex(48);
    }

    @Override
    public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        \u2603 = ((float)this.particleAge + f) / (float)this.particleMaxAge;
        this.particleScale = this.flameScale * (1.0f - \u2603 * \u2603 * 0.5f);
        super.renderParticle(worldRenderer, entity, f, f2, f3, f4, f5, f6);
    }

    @Override
    public int getBrightnessForRender(float f) {
        \u2603 = ((float)this.particleAge + f) / (float)this.particleMaxAge;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        int n = super.getBrightnessForRender(f);
        \u2603 = n & 0xFF;
        \u2603 = n >> 16 & 0xFF;
        if ((\u2603 += (int)(\u2603 * 15.0f * 16.0f)) > 240) {
            \u2603 = 240;
        }
        return \u2603 | \u2603 << 16;
    }

    @Override
    public float getBrightness(float f) {
        \u2603 = ((float)this.particleAge + f) / (float)this.particleMaxAge;
        \u2603 = MathHelper.clamp_float(\u2603, 0.0f, 1.0f);
        \u2603 = super.getBrightness(f);
        return \u2603 * \u2603 + (1.0f - \u2603);
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();
        }
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= (double)0.96f;
        this.motionY *= (double)0.96f;
        this.motionZ *= (double)0.96f;
        if (this.onGround) {
            this.motionX *= (double)0.7f;
            this.motionZ *= (double)0.7f;
        }
    }

    public static class Factory
    implements IParticleFactory {
        @Override
        public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
            return new EntityFlameFX(world, d, d2, d3, d4, d5, d6);
        }
    }
}

