/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class Barrier
extends EntityFX {
    protected Barrier(World world, double d, double d2, double d3, Item item) {
        super(world, d, d2, d3, 0.0, 0.0, 0.0);
        this.setParticleIcon(Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getParticleIcon(item));
        this.particleBlue = 1.0f;
        this.particleGreen = 1.0f;
        this.particleRed = 1.0f;
        this.motionZ = 0.0;
        this.motionY = 0.0;
        this.motionX = 0.0;
        this.particleGravity = 0.0f;
        this.particleMaxAge = 80;
    }

    @Override
    public int getFXLayer() {
        return 1;
    }

    @Override
    public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        \u2603 = this.particleIcon.getMinU();
        \u2603 = this.particleIcon.getMaxU();
        \u2603 = this.particleIcon.getMinV();
        \u2603 = this.particleIcon.getMaxV();
        \u2603 = 0.5f;
        \u2603 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)f - interpPosX);
        \u2603 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)f - interpPosY);
        \u2603 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)f - interpPosZ);
        int n = this.getBrightnessForRender(f);
        \u2603 = n >> 16 & 0xFFFF;
        \u2603 = n & 0xFFFF;
        worldRenderer.pos(\u2603 - f2 * 0.5f - f5 * 0.5f, \u2603 - f3 * 0.5f, \u2603 - f4 * 0.5f - f6 * 0.5f).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 - f2 * 0.5f + f5 * 0.5f, \u2603 + f3 * 0.5f, \u2603 - f4 * 0.5f + f6 * 0.5f).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 + f2 * 0.5f + f5 * 0.5f, \u2603 + f3 * 0.5f, \u2603 + f4 * 0.5f + f6 * 0.5f).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 + f2 * 0.5f - f5 * 0.5f, \u2603 - f3 * 0.5f, \u2603 + f4 * 0.5f - f6 * 0.5f).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
    }

    public static class Factory
    implements IParticleFactory {
        @Override
        public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
            return new Barrier(world, d, d2, d3, Item.getItemFromBlock(Blocks.barrier));
        }
    }
}

