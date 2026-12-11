/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class EntityPickupFX
extends EntityFX {
    private Entity field_174840_a;
    private Entity field_174843_ax;
    private int age;
    private int maxAge;
    private float field_174841_aA;
    private RenderManager field_174842_aB = Minecraft.getMinecraft().getRenderManager();

    public EntityPickupFX(World world, Entity entity, Entity entity2, float f) {
        super(world, entity.posX, entity.posY, entity.posZ, entity.motionX, entity.motionY, entity.motionZ);
        this.field_174840_a = entity;
        this.field_174843_ax = entity2;
        this.maxAge = 3;
        this.field_174841_aA = f;
    }

    @Override
    public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
        \u2603 = ((float)this.age + f) / (float)this.maxAge;
        \u2603 *= \u2603;
        double d = this.field_174840_a.posX;
        \u2603 = this.field_174840_a.posY;
        \u2603 = this.field_174840_a.posZ;
        \u2603 = this.field_174843_ax.lastTickPosX + (this.field_174843_ax.posX - this.field_174843_ax.lastTickPosX) * (double)f;
        \u2603 = this.field_174843_ax.lastTickPosY + (this.field_174843_ax.posY - this.field_174843_ax.lastTickPosY) * (double)f + (double)this.field_174841_aA;
        \u2603 = this.field_174843_ax.lastTickPosZ + (this.field_174843_ax.posZ - this.field_174843_ax.lastTickPosZ) * (double)f;
        \u2603 = d + (\u2603 - d) * (double)\u2603;
        \u2603 = \u2603 + (\u2603 - \u2603) * (double)\u2603;
        \u2603 = \u2603 + (\u2603 - \u2603) * (double)\u2603;
        int \u26032 = this.getBrightnessForRender(f);
        int \u26033 = \u26032 % 65536;
        int \u26034 = \u26032 / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)\u26033 / 1.0f, (float)\u26034 / 1.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.field_174842_aB.renderEntityWithPosYaw(this.field_174840_a, (float)(\u2603 -= interpPosX), (float)(\u2603 -= interpPosY), (float)(\u2603 -= interpPosZ), this.field_174840_a.rotationYaw, f);
    }

    @Override
    public void onUpdate() {
        ++this.age;
        if (this.age == this.maxAge) {
            this.setDead();
        }
    }

    @Override
    public int getFXLayer() {
        return 3;
    }
}

