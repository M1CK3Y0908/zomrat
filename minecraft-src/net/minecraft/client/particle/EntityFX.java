/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFX
extends Entity {
    protected int particleTextureIndexX;
    protected int particleTextureIndexY;
    protected float particleTextureJitterX;
    protected float particleTextureJitterY;
    protected int particleAge;
    protected int particleMaxAge;
    protected float particleScale;
    protected float particleGravity;
    protected float particleRed;
    protected float particleGreen;
    protected float particleBlue;
    protected float particleAlpha = 1.0f;
    protected TextureAtlasSprite particleIcon;
    public static double interpPosX;
    public static double interpPosY;
    public static double interpPosZ;

    protected EntityFX(World world, double d, double d2, double d3) {
        super(world);
        this.setSize(0.2f, 0.2f);
        this.setPosition(d, d2, d3);
        this.lastTickPosX = this.prevPosX = d;
        this.lastTickPosY = this.prevPosY = d2;
        this.lastTickPosZ = this.prevPosZ = d3;
        this.particleBlue = 1.0f;
        this.particleGreen = 1.0f;
        this.particleRed = 1.0f;
        this.particleTextureJitterX = this.rand.nextFloat() * 3.0f;
        this.particleTextureJitterY = this.rand.nextFloat() * 3.0f;
        this.particleScale = (this.rand.nextFloat() * 0.5f + 0.5f) * 2.0f;
        this.particleMaxAge = (int)(4.0f / (this.rand.nextFloat() * 0.9f + 0.1f));
        this.particleAge = 0;
    }

    public EntityFX(World world, double d, double d2, double d3, double d4, double d5, double d6) {
        this(world, d, d2, d3);
        this.motionX = d4 + (Math.random() * 2.0 - 1.0) * (double)0.4f;
        this.motionY = d5 + (Math.random() * 2.0 - 1.0) * (double)0.4f;
        this.motionZ = d6 + (Math.random() * 2.0 - 1.0) * (double)0.4f;
        float f = (float)(Math.random() + Math.random() + 1.0) * 0.15f;
        \u2603 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
        this.motionX = this.motionX / (double)\u2603 * (double)f * (double)0.4f;
        this.motionY = this.motionY / (double)\u2603 * (double)f * (double)0.4f + (double)0.1f;
        this.motionZ = this.motionZ / (double)\u2603 * (double)f * (double)0.4f;
    }

    public EntityFX multiplyVelocity(float f) {
        this.motionX *= (double)f;
        this.motionY = (this.motionY - (double)0.1f) * (double)f + (double)0.1f;
        this.motionZ *= (double)f;
        return this;
    }

    public EntityFX multipleParticleScaleBy(float f) {
        this.setSize(0.2f * f, 0.2f * f);
        this.particleScale *= f;
        return this;
    }

    public void setRBGColorF(float f, float f2, float f3) {
        this.particleRed = f;
        this.particleGreen = f2;
        this.particleBlue = f3;
    }

    public void setAlphaF(float f) {
        if (this.particleAlpha == 1.0f && f < 1.0f) {
            Minecraft.getMinecraft().effectRenderer.moveToAlphaLayer(this);
        } else if (this.particleAlpha < 1.0f && f == 1.0f) {
            Minecraft.getMinecraft().effectRenderer.moveToNoAlphaLayer(this);
        }
        this.particleAlpha = f;
    }

    public float getRedColorF() {
        return this.particleRed;
    }

    public float getGreenColorF() {
        return this.particleGreen;
    }

    public float getBlueColorF() {
        return this.particleBlue;
    }

    public float getAlpha() {
        return this.particleAlpha;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();
        }
        this.motionY -= 0.04 * (double)this.particleGravity;
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        this.motionX *= (double)0.98f;
        this.motionY *= (double)0.98f;
        this.motionZ *= (double)0.98f;
        if (this.onGround) {
            this.motionX *= (double)0.7f;
            this.motionZ *= (double)0.7f;
        }
    }

    public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        \u2603 = (float)this.particleTextureIndexX / 16.0f;
        \u2603 = \u2603 + 0.0624375f;
        \u2603 = (float)this.particleTextureIndexY / 16.0f;
        \u2603 = \u2603 + 0.0624375f;
        \u2603 = 0.1f * this.particleScale;
        if (this.particleIcon != null) {
            \u2603 = this.particleIcon.getMinU();
            \u2603 = this.particleIcon.getMaxU();
            \u2603 = this.particleIcon.getMinV();
            \u2603 = this.particleIcon.getMaxV();
        }
        \u2603 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)f - interpPosX);
        \u2603 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)f - interpPosY);
        \u2603 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)f - interpPosZ);
        int n = this.getBrightnessForRender(f);
        \u2603 = n >> 16 & 0xFFFF;
        \u2603 = n & 0xFFFF;
        worldRenderer.pos(\u2603 - f2 * \u2603 - f5 * \u2603, \u2603 - f3 * \u2603, \u2603 - f4 * \u2603 - f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 - f2 * \u2603 + f5 * \u2603, \u2603 + f3 * \u2603, \u2603 - f4 * \u2603 + f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 + f2 * \u2603 + f5 * \u2603, \u2603 + f3 * \u2603, \u2603 + f4 * \u2603 + f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 + f2 * \u2603 - f5 * \u2603, \u2603 - f3 * \u2603, \u2603 + f4 * \u2603 - f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
    }

    public int getFXLayer() {
        return 0;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound nBTTagCompound) {
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound nBTTagCompound) {
    }

    public void setParticleIcon(TextureAtlasSprite textureAtlasSprite) {
        int n = this.getFXLayer();
        if (n != 1) {
            throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
        }
        this.particleIcon = textureAtlasSprite;
    }

    public void setParticleTextureIndex(int n) {
        if (this.getFXLayer() != 0) {
            throw new RuntimeException("Invalid call to Particle.setMiscTex");
        }
        this.particleTextureIndexX = n % 16;
        this.particleTextureIndexY = n / 16;
    }

    public void nextTextureIndexX() {
        ++this.particleTextureIndexX;
    }

    @Override
    public boolean canAttackWithItem() {
        return false;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + ", Pos (" + this.posX + "," + this.posY + "," + this.posZ + "), RGBA (" + this.particleRed + "," + this.particleGreen + "," + this.particleBlue + "," + this.particleAlpha + "), Age " + this.particleAge;
    }
}

