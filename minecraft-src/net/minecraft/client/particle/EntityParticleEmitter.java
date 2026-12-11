/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;

public class EntityParticleEmitter
extends EntityFX {
    private Entity attachedEntity;
    private int age;
    private int lifetime;
    private EnumParticleTypes particleTypes;

    public EntityParticleEmitter(World world, Entity entity, EnumParticleTypes enumParticleTypes) {
        super(world, entity.posX, entity.getEntityBoundingBox().minY + (double)(entity.height / 2.0f), entity.posZ, entity.motionX, entity.motionY, entity.motionZ);
        this.attachedEntity = entity;
        this.lifetime = 3;
        this.particleTypes = enumParticleTypes;
        this.onUpdate();
    }

    @Override
    public void renderParticle(WorldRenderer worldRenderer, Entity entity, float f, float f2, float f3, float f4, float f5, float f6) {
    }

    @Override
    public void onUpdate() {
        for (int i = 0; i < 16; ++i) {
            double d = this.rand.nextFloat() * 2.0f - 1.0f;
            if (d * d + (\u2603 = (double)(this.rand.nextFloat() * 2.0f - 1.0f)) * \u2603 + (\u2603 = (double)(this.rand.nextFloat() * 2.0f - 1.0f)) * \u2603 > 1.0) continue;
            \u2603 = this.attachedEntity.posX + d * (double)this.attachedEntity.width / 4.0;
            \u2603 = this.attachedEntity.getEntityBoundingBox().minY + (double)(this.attachedEntity.height / 2.0f) + \u2603 * (double)this.attachedEntity.height / 4.0;
            \u2603 = this.attachedEntity.posZ + \u2603 * (double)this.attachedEntity.width / 4.0;
            this.worldObj.spawnParticle(this.particleTypes, false, \u2603, \u2603, \u2603, d, \u2603 + 0.2, \u2603, new int[0]);
        }
        ++this.age;
        if (this.age >= this.lifetime) {
            this.setDead();
        }
    }

    @Override
    public int getFXLayer() {
        return 3;
    }
}

