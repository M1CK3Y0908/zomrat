/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemDye;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFirework {

    public static class Factory
    implements IParticleFactory {
        @Override
        public EntityFX getEntityFX(int n, World world, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
            SparkFX sparkFX = new SparkFX(world, d, d2, d3, d4, d5, d6, Minecraft.getMinecraft().effectRenderer);
            sparkFX.setAlphaF(0.99f);
            return sparkFX;
        }
    }

    public static class OverlayFX
    extends EntityFX {
        protected OverlayFX(World world, double d, double d2, double d3) {
            super(world, d, d2, d3);
            this.particleMaxAge = 4;
        }

        @Override
        public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
            \u2603 = 0.25f;
            \u2603 = 0.5f;
            \u2603 = 0.125f;
            \u2603 = 0.375f;
            \u2603 = 7.1f * MathHelper.sin(((float)this.particleAge + f - 1.0f) * 0.25f * (float)Math.PI);
            this.particleAlpha = 0.6f - ((float)this.particleAge + f - 1.0f) * 0.25f * 0.5f;
            \u2603 = (float)(this.prevPosX + (this.posX - this.prevPosX) * (double)f - interpPosX);
            \u2603 = (float)(this.prevPosY + (this.posY - this.prevPosY) * (double)f - interpPosY);
            \u2603 = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * (double)f - interpPosZ);
            int n = this.getBrightnessForRender(f);
            \u2603 = n >> 16 & 0xFFFF;
            \u2603 = n & 0xFFFF;
            worldRenderer.pos(\u2603 - f2 * \u2603 - f5 * \u2603, \u2603 - f3 * \u2603, \u2603 - f4 * \u2603 - f6 * \u2603).tex(0.5, 0.375).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u2603 - f2 * \u2603 + f5 * \u2603, \u2603 + f3 * \u2603, \u2603 - f4 * \u2603 + f6 * \u2603).tex(0.5, 0.125).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u2603 + f2 * \u2603 + f5 * \u2603, \u2603 + f3 * \u2603, \u2603 + f4 * \u2603 + f6 * \u2603).tex(0.25, 0.125).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
            worldRenderer.pos(\u2603 + f2 * \u2603 - f5 * \u2603, \u2603 - f3 * \u2603, \u2603 + f4 * \u2603 - f6 * \u2603).tex(0.25, 0.375).color(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha).lightmap(\u2603, \u2603).endVertex();
        }
    }

    public static class SparkFX
    extends EntityFX {
        private int baseTextureIndex = 160;
        private boolean trail;
        private boolean twinkle;
        private final EffectRenderer field_92047_az;
        private float fadeColourRed;
        private float fadeColourGreen;
        private float fadeColourBlue;
        private boolean hasFadeColour;

        public SparkFX(World world, double d, double d2, double d3, double d4, double d5, double d6, EffectRenderer effectRenderer) {
            super(world, d, d2, d3);
            this.motionX = d4;
            this.motionY = d5;
            this.motionZ = d6;
            this.field_92047_az = effectRenderer;
            this.particleScale *= 0.75f;
            this.particleMaxAge = 48 + this.rand.nextInt(12);
            this.noClip = false;
        }

        public void setTrail(boolean bl) {
            this.trail = bl;
        }

        public void setTwinkle(boolean bl) {
            this.twinkle = bl;
        }

        public void setColour(int n) {
            float f = (float)((n & 0xFF0000) >> 16) / 255.0f;
            \u2603 = (float)((n & 0xFF00) >> 8) / 255.0f;
            \u2603 = (float)((n & 0xFF) >> 0) / 255.0f;
            \u2603 = 1.0f;
            this.setRBGColorF(f * \u2603, \u2603 * \u2603, \u2603 * \u2603);
        }

        public void setFadeColour(int n) {
            this.fadeColourRed = (float)((n & 0xFF0000) >> 16) / 255.0f;
            this.fadeColourGreen = (float)((n & 0xFF00) >> 8) / 255.0f;
            this.fadeColourBlue = (float)((n & 0xFF) >> 0) / 255.0f;
            this.hasFadeColour = true;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBox() {
            return null;
        }

        @Override
        public boolean canBePushed() {
            return false;
        }

        @Override
        public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
            if (!this.twinkle || this.particleAge < this.particleMaxAge / 3 || (this.particleAge + this.particleMaxAge) / 3 % 2 == 0) {
                super.renderParticle(worldRenderer, entity, f, f2, f3, f4, f5, f6);
            }
        }

        @Override
        public void onUpdate() {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            if (this.particleAge++ >= this.particleMaxAge) {
                this.setDead();
            }
            if (this.particleAge > this.particleMaxAge / 2) {
                this.setAlphaF(1.0f - ((float)this.particleAge - (float)(this.particleMaxAge / 2)) / (float)this.particleMaxAge);
                if (this.hasFadeColour) {
                    this.particleRed += (this.fadeColourRed - this.particleRed) * 0.2f;
                    this.particleGreen += (this.fadeColourGreen - this.particleGreen) * 0.2f;
                    this.particleBlue += (this.fadeColourBlue - this.particleBlue) * 0.2f;
                }
            }
            this.setParticleTextureIndex(this.baseTextureIndex + (7 - this.particleAge * 8 / this.particleMaxAge));
            this.motionY -= 0.004;
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= (double)0.91f;
            this.motionY *= (double)0.91f;
            this.motionZ *= (double)0.91f;
            if (this.onGround) {
                this.motionX *= (double)0.7f;
                this.motionZ *= (double)0.7f;
            }
            if (this.trail && this.particleAge < this.particleMaxAge / 2 && (this.particleAge + this.particleMaxAge) % 2 == 0) {
                SparkFX sparkFX = new SparkFX(this.worldObj, this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0, this.field_92047_az);
                sparkFX.setAlphaF(0.99f);
                sparkFX.setRBGColorF(this.particleRed, this.particleGreen, this.particleBlue);
                sparkFX.particleAge = sparkFX.particleMaxAge / 2;
                if (this.hasFadeColour) {
                    sparkFX.hasFadeColour = true;
                    sparkFX.fadeColourRed = this.fadeColourRed;
                    sparkFX.fadeColourGreen = this.fadeColourGreen;
                    sparkFX.fadeColourBlue = this.fadeColourBlue;
                }
                sparkFX.twinkle = this.twinkle;
                this.field_92047_az.addEffect(sparkFX);
            }
        }

        @Override
        public int getBrightnessForRender(float f) {
            return 0xF000F0;
        }

        @Override
        public float getBrightness(float f) {
            return 1.0f;
        }
    }

    public static class StarterFX
    extends EntityFX {
        private int fireworkAge;
        private final EffectRenderer theEffectRenderer;
        private NBTTagList fireworkExplosions;
        boolean twinkle;

        public StarterFX(World world, double d, double d2, double d3, double d4, double d5, double d6, EffectRenderer effectRenderer, NBTTagCompound nBTTagCompound) {
            super(world, d, d2, d3, 0.0, 0.0, 0.0);
            this.motionX = d4;
            this.motionY = d5;
            this.motionZ = d6;
            this.theEffectRenderer = effectRenderer;
            this.particleMaxAge = 8;
            if (nBTTagCompound != null) {
                this.fireworkExplosions = nBTTagCompound.getTagList("Explosions", 10);
                if (this.fireworkExplosions.tagCount() == 0) {
                    this.fireworkExplosions = null;
                } else {
                    this.particleMaxAge = this.fireworkExplosions.tagCount() * 2 - 1;
                    for (int i = 0; i < this.fireworkExplosions.tagCount(); ++i) {
                        NBTTagCompound nBTTagCompound2 = this.fireworkExplosions.getCompoundTagAt(i);
                        if (!nBTTagCompound2.getBoolean("Flicker")) continue;
                        this.twinkle = true;
                        this.particleMaxAge += 15;
                        break;
                    }
                }
            }
        }

        @Override
        public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        }

        @Override
        public void onUpdate() {
            if (this.fireworkAge == 0 && this.fireworkExplosions != null) {
                int n = this.func_92037_i();
                boolean \u26032 = false;
                if (this.fireworkExplosions.tagCount() >= 3) {
                    \u26032 = true;
                } else {
                    for (\u2603 = 0; \u2603 < this.fireworkExplosions.tagCount(); ++\u2603) {
                        NBTTagCompound nBTTagCompound = this.fireworkExplosions.getCompoundTagAt(\u2603);
                        if (nBTTagCompound.getByte("Type") != 1) continue;
                        \u26032 = true;
                        break;
                    }
                }
                String \u26033 = "fireworks." + (\u26032 ? "largeBlast" : "blast") + (n != 0 ? "_far" : "");
                this.worldObj.playSound(this.posX, this.posY, this.posZ, \u26033, 20.0f, 0.95f + this.rand.nextFloat() * 0.1f, true);
            }
            if (this.fireworkAge % 2 == 0 && this.fireworkExplosions != null && this.fireworkAge / 2 < this.fireworkExplosions.tagCount()) {
                n = this.fireworkAge / 2;
                NBTTagCompound \u26034 = this.fireworkExplosions.getCompoundTagAt(n);
                byte \u26035 = \u26034.getByte("Type");
                boolean \u26036 = \u26034.getBoolean("Trail");
                boolean \u26037 = \u26034.getBoolean("Flicker");
                int[] \u26038 = \u26034.getIntArray("Colors");
                int[] \u26039 = \u26034.getIntArray("FadeColors");
                if (\u26038.length == 0) {
                    \u26038 = new int[]{ItemDye.dyeColors[0]};
                }
                if (\u26035 == 1) {
                    this.createBall(0.5, 4, \u26038, \u26039, \u26036, \u26037);
                } else if (\u26035 == 2) {
                    this.createShaped(0.5, new double[][]{{0.0, 1.0}, {0.3455, 0.309}, {0.9511, 0.309}, {0.3795918367346939, -0.12653061224489795}, {0.6122448979591837, -0.8040816326530612}, {0.0, -0.35918367346938773}}, \u26038, \u26039, \u26036, \u26037, false);
                } else if (\u26035 == 3) {
                    this.createShaped(0.5, new double[][]{{0.0, 0.2}, {0.2, 0.2}, {0.2, 0.6}, {0.6, 0.6}, {0.6, 0.2}, {0.2, 0.2}, {0.2, 0.0}, {0.4, 0.0}, {0.4, -0.6}, {0.2, -0.6}, {0.2, -0.4}, {0.0, -0.4}}, \u26038, \u26039, \u26036, \u26037, true);
                } else if (\u26035 == 4) {
                    this.createBurst(\u26038, \u26039, \u26036, \u26037);
                } else {
                    this.createBall(0.25, 2, \u26038, \u26039, \u26036, \u26037);
                }
                \u2603 = \u26038[0];
                float \u260310 = (float)((\u2603 & 0xFF0000) >> 16) / 255.0f;
                float \u260311 = (float)((\u2603 & 0xFF00) >> 8) / 255.0f;
                float \u260312 = (float)((\u2603 & 0xFF) >> 0) / 255.0f;
                OverlayFX \u260313 = new OverlayFX(this.worldObj, this.posX, this.posY, this.posZ);
                \u260313.setRBGColorF(\u260310, \u260311, \u260312);
                this.theEffectRenderer.addEffect(\u260313);
            }
            ++this.fireworkAge;
            if (this.fireworkAge > this.particleMaxAge) {
                if (this.twinkle) {
                    n = this.func_92037_i() ? 1 : 0;
                    String string = "fireworks." + (n != 0 ? "twinkle_far" : "twinkle");
                    this.worldObj.playSound(this.posX, this.posY, this.posZ, string, 20.0f, 0.9f + this.rand.nextFloat() * 0.15f, true);
                }
                this.setDead();
            }
        }

        private boolean func_92037_i() {
            Minecraft minecraft = Minecraft.getMinecraft();
            return minecraft == null || minecraft.getRenderViewEntity() == null || !(minecraft.getRenderViewEntity().getDistanceSq(this.posX, this.posY, this.posZ) < 256.0);
        }

        private void createParticle(double d, double d2, double d3, double d4, double d5, double d6, int[] nArray, int[] nArray2, boolean bl, boolean bl2) {
            SparkFX sparkFX = new SparkFX(this.worldObj, d, d2, d3, d4, d5, d6, this.theEffectRenderer);
            sparkFX.setAlphaF(0.99f);
            sparkFX.setTrail(bl);
            sparkFX.setTwinkle(bl2);
            int \u26032 = this.rand.nextInt(nArray.length);
            sparkFX.setColour(nArray[\u26032]);
            if (nArray2 != null && nArray2.length > 0) {
                sparkFX.setFadeColour(nArray2[this.rand.nextInt(nArray2.length)]);
            }
            this.theEffectRenderer.addEffect(sparkFX);
        }

        private void createBall(double d, int n, int[] nArray, int[] nArray2, boolean bl, boolean bl2) {
            double d2 = this.posX;
            \u2603 = this.posY;
            \u2603 = this.posZ;
            for (int i = -n; i <= n; ++i) {
                for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                    for (\u2603 = -n; \u2603 <= n; ++\u2603) {
                        double d3 = (double)\u2603 + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.5;
                        \u2603 = (double)i + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.5;
                        \u2603 = (double)\u2603 + (this.rand.nextDouble() - this.rand.nextDouble()) * 0.5;
                        \u2603 = (double)MathHelper.sqrt_double(d3 * d3 + \u2603 * \u2603 + \u2603 * \u2603) / d + this.rand.nextGaussian() * 0.05;
                        this.createParticle(d2, \u2603, \u2603, d3 / \u2603, \u2603 / \u2603, \u2603 / \u2603, nArray, nArray2, bl, bl2);
                        if (i == -n || i == n || \u2603 == -n || \u2603 == n) continue;
                        \u2603 += n * 2 - 1;
                    }
                }
            }
        }

        private void createShaped(double d, double[][] dArray, int[] nArray, int[] nArray2, boolean bl, boolean bl2, boolean bl3) {
            double d2 = dArray[0][0];
            \u2603 = dArray[0][1];
            this.createParticle(this.posX, this.posY, this.posZ, d2 * d, \u2603 * d, 0.0, nArray, nArray2, bl, bl2);
            float \u26032 = this.rand.nextFloat() * (float)Math.PI;
            \u2603 = bl3 ? 0.034 : 0.34;
            for (int i = 0; i < 3; ++i) {
                double d3 = (double)\u26032 + (double)((float)i * (float)Math.PI) * \u2603;
                \u2603 = d2;
                \u2603 = \u2603;
                for (int j = 1; j < dArray.length; ++j) {
                    double d4 = dArray[j][0];
                    \u2603 = dArray[j][1];
                    for (\u2603 = 0.25; \u2603 <= 1.0; \u2603 += 0.25) {
                        \u2603 = (\u2603 + (d4 - \u2603) * \u2603) * d;
                        \u2603 = (\u2603 + (\u2603 - \u2603) * \u2603) * d;
                        \u2603 = \u2603 * Math.sin(d3);
                        \u2603 *= Math.cos(d3);
                        for (\u2603 = -1.0; \u2603 <= 1.0; \u2603 += 2.0) {
                            this.createParticle(this.posX, this.posY, this.posZ, \u2603 * \u2603, \u2603, \u2603 * \u2603, nArray, nArray2, bl, bl2);
                        }
                    }
                    \u2603 = d4;
                    \u2603 = \u2603;
                }
            }
        }

        private void createBurst(int[] nArray, int[] nArray2, boolean bl, boolean bl2) {
            double d = this.rand.nextGaussian() * 0.05;
            \u2603 = this.rand.nextGaussian() * 0.05;
            for (int i = 0; i < 70; ++i) {
                double d2 = this.motionX * 0.5 + this.rand.nextGaussian() * 0.15 + d;
                \u2603 = this.motionZ * 0.5 + this.rand.nextGaussian() * 0.15 + \u2603;
                \u2603 = this.motionY * 0.5 + this.rand.nextDouble() * 0.5;
                this.createParticle(this.posX, this.posY, this.posZ, d2, \u2603, \u2603, nArray, nArray2, bl, bl2);
            }
        }

        @Override
        public int getFXLayer() {
            return 0;
        }
    }
}

