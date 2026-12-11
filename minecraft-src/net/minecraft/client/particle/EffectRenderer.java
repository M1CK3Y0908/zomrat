/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.client.particle;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.particle.Barrier;
import net.minecraft.client.particle.EntityAuraFX;
import net.minecraft.client.particle.EntityBlockDustFX;
import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.client.particle.EntityBubbleFX;
import net.minecraft.client.particle.EntityCloudFX;
import net.minecraft.client.particle.EntityCrit2FX;
import net.minecraft.client.particle.EntityCritFX;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityDropParticleFX;
import net.minecraft.client.particle.EntityEnchantmentTableParticleFX;
import net.minecraft.client.particle.EntityExplodeFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFirework;
import net.minecraft.client.particle.EntityFishWakeFX;
import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.client.particle.EntityFootStepFX;
import net.minecraft.client.particle.EntityHeartFX;
import net.minecraft.client.particle.EntityHugeExplodeFX;
import net.minecraft.client.particle.EntityLargeExplodeFX;
import net.minecraft.client.particle.EntityLavaFX;
import net.minecraft.client.particle.EntityNoteFX;
import net.minecraft.client.particle.EntityParticleEmitter;
import net.minecraft.client.particle.EntityPortalFX;
import net.minecraft.client.particle.EntityRainFX;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.client.particle.EntitySnowShovelFX;
import net.minecraft.client.particle.EntitySpellParticleFX;
import net.minecraft.client.particle.EntitySplashFX;
import net.minecraft.client.particle.EntitySuspendFX;
import net.minecraft.client.particle.IParticleFactory;
import net.minecraft.client.particle.MobAppearance;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EffectRenderer {
    private static final ResourceLocation particleTextures = new ResourceLocation("textures/particle/particles.png");
    protected World worldObj;
    private List<EntityFX>[][] fxLayers = new List[4][];
    private List<EntityParticleEmitter> particleEmitters = Lists.newArrayList();
    private TextureManager renderer;
    private Random rand = new Random();
    private Map<Integer, IParticleFactory> particleTypes = Maps.newHashMap();

    public EffectRenderer(World world, TextureManager textureManager) {
        this.worldObj = world;
        this.renderer = textureManager;
        for (int i = 0; i < 4; ++i) {
            this.fxLayers[i] = new List[2];
            for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                this.fxLayers[i][\u2603] = Lists.newArrayList();
            }
        }
        this.registerVanillaParticles();
    }

    private void registerVanillaParticles() {
        this.registerParticle(EnumParticleTypes.EXPLOSION_NORMAL.getParticleID(), new EntityExplodeFX.Factory());
        this.registerParticle(EnumParticleTypes.WATER_BUBBLE.getParticleID(), new EntityBubbleFX.Factory());
        this.registerParticle(EnumParticleTypes.WATER_SPLASH.getParticleID(), new EntitySplashFX.Factory());
        this.registerParticle(EnumParticleTypes.WATER_WAKE.getParticleID(), new EntityFishWakeFX.Factory());
        this.registerParticle(EnumParticleTypes.WATER_DROP.getParticleID(), new EntityRainFX.Factory());
        this.registerParticle(EnumParticleTypes.SUSPENDED.getParticleID(), new EntitySuspendFX.Factory());
        this.registerParticle(EnumParticleTypes.SUSPENDED_DEPTH.getParticleID(), new EntityAuraFX.Factory());
        this.registerParticle(EnumParticleTypes.CRIT.getParticleID(), new EntityCrit2FX.Factory());
        this.registerParticle(EnumParticleTypes.CRIT_MAGIC.getParticleID(), new EntityCrit2FX.MagicFactory());
        this.registerParticle(EnumParticleTypes.SMOKE_NORMAL.getParticleID(), new EntitySmokeFX.Factory());
        this.registerParticle(EnumParticleTypes.SMOKE_LARGE.getParticleID(), new EntityCritFX.Factory());
        this.registerParticle(EnumParticleTypes.SPELL.getParticleID(), new EntitySpellParticleFX.Factory());
        this.registerParticle(EnumParticleTypes.SPELL_INSTANT.getParticleID(), new EntitySpellParticleFX.InstantFactory());
        this.registerParticle(EnumParticleTypes.SPELL_MOB.getParticleID(), new EntitySpellParticleFX.MobFactory());
        this.registerParticle(EnumParticleTypes.SPELL_MOB_AMBIENT.getParticleID(), new EntitySpellParticleFX.AmbientMobFactory());
        this.registerParticle(EnumParticleTypes.SPELL_WITCH.getParticleID(), new EntitySpellParticleFX.WitchFactory());
        this.registerParticle(EnumParticleTypes.DRIP_WATER.getParticleID(), new EntityDropParticleFX.WaterFactory());
        this.registerParticle(EnumParticleTypes.DRIP_LAVA.getParticleID(), new EntityDropParticleFX.LavaFactory());
        this.registerParticle(EnumParticleTypes.VILLAGER_ANGRY.getParticleID(), new EntityHeartFX.AngryVillagerFactory());
        this.registerParticle(EnumParticleTypes.VILLAGER_HAPPY.getParticleID(), new EntityAuraFX.HappyVillagerFactory());
        this.registerParticle(EnumParticleTypes.TOWN_AURA.getParticleID(), new EntityAuraFX.Factory());
        this.registerParticle(EnumParticleTypes.NOTE.getParticleID(), new EntityNoteFX.Factory());
        this.registerParticle(EnumParticleTypes.PORTAL.getParticleID(), new EntityPortalFX.Factory());
        this.registerParticle(EnumParticleTypes.ENCHANTMENT_TABLE.getParticleID(), new EntityEnchantmentTableParticleFX.EnchantmentTable());
        this.registerParticle(EnumParticleTypes.FLAME.getParticleID(), new EntityFlameFX.Factory());
        this.registerParticle(EnumParticleTypes.LAVA.getParticleID(), new EntityLavaFX.Factory());
        this.registerParticle(EnumParticleTypes.FOOTSTEP.getParticleID(), new EntityFootStepFX.Factory());
        this.registerParticle(EnumParticleTypes.CLOUD.getParticleID(), new EntityCloudFX.Factory());
        this.registerParticle(EnumParticleTypes.REDSTONE.getParticleID(), new EntityReddustFX.Factory());
        this.registerParticle(EnumParticleTypes.SNOWBALL.getParticleID(), new EntityBreakingFX.SnowballFactory());
        this.registerParticle(EnumParticleTypes.SNOW_SHOVEL.getParticleID(), new EntitySnowShovelFX.Factory());
        this.registerParticle(EnumParticleTypes.SLIME.getParticleID(), new EntityBreakingFX.SlimeFactory());
        this.registerParticle(EnumParticleTypes.HEART.getParticleID(), new EntityHeartFX.Factory());
        this.registerParticle(EnumParticleTypes.BARRIER.getParticleID(), new Barrier.Factory());
        this.registerParticle(EnumParticleTypes.ITEM_CRACK.getParticleID(), new EntityBreakingFX.Factory());
        this.registerParticle(EnumParticleTypes.BLOCK_CRACK.getParticleID(), new EntityDiggingFX.Factory());
        this.registerParticle(EnumParticleTypes.BLOCK_DUST.getParticleID(), new EntityBlockDustFX.Factory());
        this.registerParticle(EnumParticleTypes.EXPLOSION_HUGE.getParticleID(), new EntityHugeExplodeFX.Factory());
        this.registerParticle(EnumParticleTypes.EXPLOSION_LARGE.getParticleID(), new EntityLargeExplodeFX.Factory());
        this.registerParticle(EnumParticleTypes.FIREWORKS_SPARK.getParticleID(), new EntityFirework.Factory());
        this.registerParticle(EnumParticleTypes.MOB_APPEARANCE.getParticleID(), new MobAppearance.Factory());
    }

    public void registerParticle(int n, IParticleFactory iParticleFactory) {
        this.particleTypes.put(n, iParticleFactory);
    }

    public void emitParticleAtEntity(Entity entity, EnumParticleTypes enumParticleTypes) {
        this.particleEmitters.add(new EntityParticleEmitter(this.worldObj, entity, enumParticleTypes));
    }

    public EntityFX spawnEffectParticle(int n, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
        IParticleFactory iParticleFactory = this.particleTypes.get(n);
        if (iParticleFactory != null && (\u2603 = iParticleFactory.getEntityFX(n, this.worldObj, d, d2, d3, d4, d5, d6, nArray)) != null) {
            this.addEffect(\u2603);
            return \u2603;
        }
        return null;
    }

    public void addEffect(EntityFX entityFX) {
        int n = entityFX.getFXLayer();
        int n2 = \u2603 = entityFX.getAlpha() != 1.0f ? 0 : 1;
        if (this.fxLayers[n][\u2603].size() >= 4000) {
            this.fxLayers[n][\u2603].remove(0);
        }
        this.fxLayers[n][\u2603].add(entityFX);
    }

    public void updateEffects() {
        for (int i = 0; i < 4; ++i) {
            this.updateEffectLayer(i);
        }
        ArrayList arrayList = Lists.newArrayList();
        for (EntityParticleEmitter entityParticleEmitter : this.particleEmitters) {
            entityParticleEmitter.onUpdate();
            if (!entityParticleEmitter.isDead) continue;
            arrayList.add(entityParticleEmitter);
        }
        this.particleEmitters.removeAll(arrayList);
    }

    private void updateEffectLayer(int n) {
        for (\u2603 = 0; \u2603 < 2; ++\u2603) {
            this.updateEffectAlphaLayer(this.fxLayers[n][\u2603]);
        }
    }

    private void updateEffectAlphaLayer(List<EntityFX> list2) {
        List<EntityFX> list2;
        ArrayList arrayList = Lists.newArrayList();
        for (int i = 0; i < list2.size(); ++i) {
            EntityFX entityFX = list2.get(i);
            this.tickParticle(entityFX);
            if (!entityFX.isDead) continue;
            arrayList.add(entityFX);
        }
        list2.removeAll(arrayList);
    }

    private void tickParticle(final EntityFX entityFX) {
        try {
            entityFX.onUpdate();
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Ticking Particle");
            CrashReportCategory \u26032 = crashReport.makeCategory("Particle being ticked");
            final int \u26033 = entityFX.getFXLayer();
            \u26032.addCrashSectionCallable("Particle", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return entityFX.toString();
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            \u26032.addCrashSectionCallable("Particle Type", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    if (\u26033 == 0) {
                        return "MISC_TEXTURE";
                    }
                    if (\u26033 == 1) {
                        return "TERRAIN_TEXTURE";
                    }
                    if (\u26033 == 3) {
                        return "ENTITY_PARTICLE_TEXTURE";
                    }
                    return "Unknown - " + \u26033;
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException(crashReport);
        }
    }

    public void renderParticles(Entity entity, float f) {
        \u2603 = ActiveRenderInfo.getRotationX();
        \u2603 = ActiveRenderInfo.getRotationZ();
        \u2603 = ActiveRenderInfo.getRotationYZ();
        \u2603 = ActiveRenderInfo.getRotationXY();
        \u2603 = ActiveRenderInfo.getRotationXZ();
        EntityFX.interpPosX = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)f;
        EntityFX.interpPosY = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)f;
        EntityFX.interpPosZ = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)f;
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GlStateManager.alphaFunc(516, 0.003921569f);
        for (int i = 0; i < 3; ++i) {
            for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                if (this.fxLayers[i][\u2603].isEmpty()) continue;
                switch (\u2603) {
                    case 0: {
                        GlStateManager.depthMask(false);
                        break;
                    }
                    case 1: {
                        GlStateManager.depthMask(true);
                    }
                }
                switch (i) {
                    default: {
                        this.renderer.bindTexture(particleTextures);
                        break;
                    }
                    case 1: {
                        this.renderer.bindTexture(TextureMap.locationBlocksTexture);
                    }
                }
                GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                Tessellator tessellator = Tessellator.getInstance();
                WorldRenderer \u26032 = tessellator.getWorldRenderer();
                \u26032.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
                for (int j = 0; j < this.fxLayers[i][\u2603].size(); ++j) {
                    final EntityFX entityFX = this.fxLayers[i][\u2603].get(j);
                    try {
                        entityFX.renderParticle(\u26032, entity, f, \u2603, \u2603, \u2603, \u2603, \u2603);
                        continue;
                    }
                    catch (Throwable \u26033) {
                        CrashReport crashReport = CrashReport.makeCrashReport(\u26033, "Rendering Particle");
                        CrashReportCategory \u26034 = crashReport.makeCategory("Particle being rendered");
                        final int \u26035 = i;
                        \u26034.addCrashSectionCallable("Particle", new Callable<String>(){

                            @Override
                            public String call() throws Exception {
                                return entityFX.toString();
                            }

                            @Override
                            public /* synthetic */ Object call() throws Exception {
                                return this.call();
                            }
                        });
                        \u26034.addCrashSectionCallable("Particle Type", new Callable<String>(){

                            @Override
                            public String call() throws Exception {
                                if (\u26035 == 0) {
                                    return "MISC_TEXTURE";
                                }
                                if (\u26035 == 1) {
                                    return "TERRAIN_TEXTURE";
                                }
                                if (\u26035 == 3) {
                                    return "ENTITY_PARTICLE_TEXTURE";
                                }
                                return "Unknown - " + \u26035;
                            }

                            @Override
                            public /* synthetic */ Object call() throws Exception {
                                return this.call();
                            }
                        });
                        throw new ReportedException(crashReport);
                    }
                }
                tessellator.draw();
            }
        }
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.alphaFunc(516, 0.1f);
    }

    public void renderLitParticles(Entity entity, float f) {
        \u2603 = (float)Math.PI / 180;
        \u2603 = MathHelper.cos(entity.rotationYaw * ((float)Math.PI / 180));
        \u2603 = MathHelper.sin(entity.rotationYaw * ((float)Math.PI / 180));
        \u2603 = -\u2603 * MathHelper.sin(entity.rotationPitch * ((float)Math.PI / 180));
        \u2603 = \u2603 * MathHelper.sin(entity.rotationPitch * ((float)Math.PI / 180));
        \u2603 = MathHelper.cos(entity.rotationPitch * ((float)Math.PI / 180));
        for (int i = 0; i < 2; ++i) {
            List<EntityFX> list = this.fxLayers[3][i];
            if (list.isEmpty()) continue;
            Tessellator \u26032 = Tessellator.getInstance();
            WorldRenderer \u26033 = \u26032.getWorldRenderer();
            for (int j = 0; j < list.size(); ++j) {
                EntityFX entityFX = list.get(j);
                entityFX.renderParticle(\u26033, entity, f, \u2603, \u2603, \u2603, \u2603, \u2603);
            }
        }
    }

    public void clearEffects(World world) {
        this.worldObj = world;
        for (int i = 0; i < 4; ++i) {
            for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                this.fxLayers[i][\u2603].clear();
            }
        }
        this.particleEmitters.clear();
    }

    public void addBlockDestroyEffects(BlockPos blockPos, IBlockState iBlockState) {
        if (iBlockState.getBlock().getMaterial() == Material.air) {
            return;
        }
        iBlockState = iBlockState.getBlock().getActualState(iBlockState, this.worldObj, blockPos);
        int n = 4;
        for (\u2603 = 0; \u2603 < n; ++\u2603) {
            for (\u2603 = 0; \u2603 < n; ++\u2603) {
                for (\u2603 = 0; \u2603 < n; ++\u2603) {
                    double d = (double)blockPos.getX() + ((double)\u2603 + 0.5) / (double)n;
                    \u2603 = (double)blockPos.getY() + ((double)\u2603 + 0.5) / (double)n;
                    \u2603 = (double)blockPos.getZ() + ((double)\u2603 + 0.5) / (double)n;
                    this.addEffect(new EntityDiggingFX(this.worldObj, d, \u2603, \u2603, d - (double)blockPos.getX() - 0.5, \u2603 - (double)blockPos.getY() - 0.5, \u2603 - (double)blockPos.getZ() - 0.5, iBlockState).setBlockPos(blockPos));
                }
            }
        }
    }

    public void addBlockHitEffects(BlockPos blockPos, EnumFacing enumFacing) {
        IBlockState iBlockState = this.worldObj.getBlockState(blockPos);
        Block \u26032 = iBlockState.getBlock();
        if (\u26032.getRenderType() == -1) {
            return;
        }
        int \u26033 = blockPos.getX();
        int \u26034 = blockPos.getY();
        int \u26035 = blockPos.getZ();
        float \u26036 = 0.1f;
        double \u26037 = (double)\u26033 + this.rand.nextDouble() * (\u26032.getBlockBoundsMaxX() - \u26032.getBlockBoundsMinX() - (double)(\u26036 * 2.0f)) + (double)\u26036 + \u26032.getBlockBoundsMinX();
        double \u26038 = (double)\u26034 + this.rand.nextDouble() * (\u26032.getBlockBoundsMaxY() - \u26032.getBlockBoundsMinY() - (double)(\u26036 * 2.0f)) + (double)\u26036 + \u26032.getBlockBoundsMinY();
        double \u26039 = (double)\u26035 + this.rand.nextDouble() * (\u26032.getBlockBoundsMaxZ() - \u26032.getBlockBoundsMinZ() - (double)(\u26036 * 2.0f)) + (double)\u26036 + \u26032.getBlockBoundsMinZ();
        if (enumFacing == EnumFacing.DOWN) {
            \u26038 = (double)\u26034 + \u26032.getBlockBoundsMinY() - (double)\u26036;
        }
        if (enumFacing == EnumFacing.UP) {
            \u26038 = (double)\u26034 + \u26032.getBlockBoundsMaxY() + (double)\u26036;
        }
        if (enumFacing == EnumFacing.NORTH) {
            \u26039 = (double)\u26035 + \u26032.getBlockBoundsMinZ() - (double)\u26036;
        }
        if (enumFacing == EnumFacing.SOUTH) {
            \u26039 = (double)\u26035 + \u26032.getBlockBoundsMaxZ() + (double)\u26036;
        }
        if (enumFacing == EnumFacing.WEST) {
            \u26037 = (double)\u26033 + \u26032.getBlockBoundsMinX() - (double)\u26036;
        }
        if (enumFacing == EnumFacing.EAST) {
            \u26037 = (double)\u26033 + \u26032.getBlockBoundsMaxX() + (double)\u26036;
        }
        this.addEffect(new EntityDiggingFX(this.worldObj, \u26037, \u26038, \u26039, 0.0, 0.0, 0.0, iBlockState).setBlockPos(blockPos).multiplyVelocity(0.2f).multipleParticleScaleBy(0.6f));
    }

    public void moveToAlphaLayer(EntityFX entityFX) {
        this.moveToLayer(entityFX, 1, 0);
    }

    public void moveToNoAlphaLayer(EntityFX entityFX) {
        this.moveToLayer(entityFX, 0, 1);
    }

    private void moveToLayer(EntityFX entityFX, int n, int n2) {
        for (\u2603 = 0; \u2603 < 4; ++\u2603) {
            if (!this.fxLayers[\u2603][n].contains(entityFX)) continue;
            this.fxLayers[\u2603][n].remove(entityFX);
            this.fxLayers[\u2603][n2].add(entityFX);
        }
    }

    public String getStatistics() {
        int n = 0;
        for (\u2603 = 0; \u2603 < 4; ++\u2603) {
            for (\u2603 = 0; \u2603 < 2; ++\u2603) {
                n += this.fxLayers[\u2603][\u2603].size();
            }
        }
        return "" + n;
    }
}

