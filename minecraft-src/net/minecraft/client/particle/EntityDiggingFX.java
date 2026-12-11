/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.particle;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntityDiggingFX
extends EntityFX {
    private IBlockState sourceState;
    private BlockPos sourcePos;

    protected EntityDiggingFX(World world, double d, double d2, double d3, double d4, double d5, double d6, IBlockState iBlockState) {
        super(world, d, d2, d3, d4, d5, d6);
        this.sourceState = iBlockState;
        this.setParticleIcon(Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getTexture(iBlockState));
        this.particleGravity = iBlockState.getBlock().blockParticleGravity;
        this.particleBlue = 0.6f;
        this.particleGreen = 0.6f;
        this.particleRed = 0.6f;
        this.particleScale /= 2.0f;
    }

    public EntityDiggingFX setBlockPos(BlockPos blockPos) {
        this.sourcePos = blockPos;
        if (this.sourceState.getBlock() == Blocks.grass) {
            return this;
        }
        int n = this.sourceState.getBlock().colorMultiplier(this.worldObj, blockPos);
        this.particleRed *= (float)(n >> 16 & 0xFF) / 255.0f;
        this.particleGreen *= (float)(n >> 8 & 0xFF) / 255.0f;
        this.particleBlue *= (float)(n & 0xFF) / 255.0f;
        return this;
    }

    public EntityDiggingFX func_174845_l() {
        this.sourcePos = new BlockPos(this.posX, this.posY, this.posZ);
        Block block = this.sourceState.getBlock();
        if (block == Blocks.grass) {
            return this;
        }
        int \u26032 = block.getRenderColor(this.sourceState);
        this.particleRed *= (float)(\u26032 >> 16 & 0xFF) / 255.0f;
        this.particleGreen *= (float)(\u26032 >> 8 & 0xFF) / 255.0f;
        this.particleBlue *= (float)(\u26032 & 0xFF) / 255.0f;
        return this;
    }

    @Override
    public int getFXLayer() {
        return 1;
    }

    @Override
    public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        \u2603 = ((float)this.particleTextureIndexX + this.particleTextureJitterX / 4.0f) / 16.0f;
        \u2603 = \u2603 + 0.015609375f;
        \u2603 = ((float)this.particleTextureIndexY + this.particleTextureJitterY / 4.0f) / 16.0f;
        \u2603 = \u2603 + 0.015609375f;
        \u2603 = 0.1f * this.particleScale;
        if (this.particleIcon != null) {
            \u2603 = this.particleIcon.getInterpolatedU(this.particleTextureJitterX / 4.0f * 16.0f);
            \u2603 = this.particleIcon.getInterpolatedU((this.particleTextureJitterX + 1.0f) / 4.0f * 16.0f);
            \u2603 = this.particleIcon.getInterpolatedV(this.particleTextureJitterY / 4.0f * 16.0f);
            \u2603 = this.particleIcon.getInterpolatedV((this.particleTextureJitterY + 1.0f) / 4.0f * 16.0f);
        }
        \u2603 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)f - interpPosX);
        \u2603 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)f - interpPosY);
        \u2603 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)f - interpPosZ);
        int n = this.getBrightnessForRender(f);
        \u2603 = n >> 16 & 0xFFFF;
        \u2603 = n & 0xFFFF;
        worldRenderer.pos(\u2603 - f2 * \u2603 - f5 * \u2603, \u2603 - f3 * \u2603, \u2603 - f4 * \u2603 - f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 - f2 * \u2603 + f5 * \u2603, \u2603 + f3 * \u2603, \u2603 - f4 * \u2603 + f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 + f2 * \u2603 + f5 * \u2603, \u2603 + f3 * \u2603, \u2603 + f4 * \u2603 + f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
        worldRenderer.pos(\u2603 + f2 * \u2603 - f5 * \u2603, \u2603 - f3 * \u2603, \u2603 + f4 * \u2603 - f6 * \u2603).tex(\u2603, \u2603).color(this.particleRed, this.particleGreen, this.particleBlue, 1.0f).lightmap(\u2603, \u2603).endVertex();
    }

    @Override
    public int getBrightnessForRender(float f) {
        int n = super.getBrightnessForRender(f);
        \u2603 = 0;
        if (this.worldObj.isBlockLoaded(this.sourcePos)) {
            \u2603 = this.worldObj.getCombinedLight(this.sourcePos, 0);
        }
        return n == 0 ? \u2603 : n;
    }

    public static class Factory
    implements IParticleFactory {
        @Override
        public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
            return new EntityDiggingFX(world, d, d2, d3, d4, d5, d6, Block.getStateById(nArray[0])).func_174845_l();
        }
    }
}

