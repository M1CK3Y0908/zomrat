package zomrat.clientother.module.modules;



import zomrat.Zomrat;

import zomrat.clientmisc.event.EventTarget;

import zomrat.clientmisc.event.types.Priority;

import zomrat.clientmisc.event.impl.Render2DEvent;

import zomrat.clientmisc.event.impl.Render3DEvent;

import zomrat.clientmisc.event.impl.ResizeEvent;

import zomrat.clientmain.mixin.IAccessorEntityRenderer;

import zomrat.clientmain.mixin.IAccessorRenderManager;

import zomrat.clientother.module.Module;

import zomrat.clientother.property.properties.ModeProperty;

import zomrat.clientvisual.render.ColorUtil;

import zomrat.clientvisual.render.RenderUtil;

import zomrat.clientvisual.shaders.GlowShader;

import zomrat.clientvisual.shaders.OutlineShader;

import net.minecraft.client.Minecraft;

import net.minecraft.client.gui.ScaledResolution;

import net.minecraft.client.renderer.GlStateManager;

import net.minecraft.client.shader.Framebuffer;

import net.minecraft.entity.EntityLivingBase;

import net.minecraft.entity.boss.EntityWither;

import net.minecraft.entity.item.EntityArmorStand;

import net.minecraft.entity.monster.EntityIronGolem;

import net.minecraft.entity.monster.EntityPigZombie;

import net.minecraft.entity.monster.EntityZombie;

import net.minecraft.entity.monster.EntitySkeleton;

import net.minecraft.entity.monster.EntitySlime;

import net.minecraft.entity.monster.EntityMagmaCube;

import net.minecraft.entity.monster.EntityGiantZombie;

import net.minecraft.entity.monster.EntitySpider;

import net.minecraft.entity.monster.EntityCaveSpider;

import net.minecraft.entity.monster.EntityEnderman;

import net.minecraft.entity.monster.EntitySilverfish;

import net.minecraft.entity.monster.EntityBlaze;

import net.minecraft.entity.monster.EntityGhast;

import net.minecraft.entity.monster.EntityWitch;

import net.minecraft.entity.monster.EntityCreeper;

import net.minecraft.entity.monster.EntityGuardian;

import net.minecraft.entity.passive.EntitySquid;

import net.minecraft.entity.passive.EntityWolf;

import net.minecraft.item.ItemStack;



import javax.vecmath.Vector4d;

import java.awt.Color;

import java.util.List;

import java.util.stream.Collectors;



public class ESP extends Module {

    private static final Minecraft mc = Minecraft.getMinecraft();

    private final OutlineShader outlineRenderer = new OutlineShader();

    private final GlowShader glowShader = new GlowShader();

    private Framebuffer framebuffer = null;

    private boolean outline = true;

    private boolean glow = true;

    

    public final ModeProperty mode = new ModeProperty("mode", 3, new String[]{"NONE", "2D", "3D", "OUTLINE", "FAKECORNER", "FAKE2D"});

    public final ModeProperty healthBar = new ModeProperty("health-bar", 0, new String[]{"NONE", "2D", "RAVEN"});



    private boolean shouldRenderEntity(EntityLivingBase entity) {

        if (entity.deathTime > 0) return false;

        if (mc.getRenderViewEntity().getDistanceToEntity(entity) > 512.0F) return false;

        if (!entity.ignoreFrustumCheck && !zomrat.clientvisual.render.RenderUtil.isInViewFrustum(entity.getEntityBoundingBox(), 0.1F)) return false;

        // Allow invisible entities (Alien Zomrat has invisible mobs)

        return entity instanceof EntityZombie || entity instanceof EntitySkeleton || entity instanceof EntityIronGolem || 

               entity instanceof EntitySlime || entity instanceof EntityMagmaCube || entity instanceof EntityGiantZombie || 

               entity instanceof EntityWolf || entity instanceof EntityPigZombie || entity instanceof EntitySpider || 

               entity instanceof EntityCaveSpider || entity instanceof EntityEnderman || entity instanceof EntitySilverfish || 

               entity instanceof EntityBlaze || entity instanceof EntityWither || entity instanceof EntityGhast || 

               entity instanceof EntityWitch || entity instanceof EntityCreeper || entity instanceof EntityGuardian ||

               entity instanceof EntitySquid;

    }



    private Color getEntityColor(EntityLivingBase entity) {

        return Color.RED;

    }



    public ESP() {

        super("ESP", false);

    }



    public boolean isOutlineEnabled() {

        return this.outline;

    }



    public boolean isGlowEnabled() {

        return this.glow;

    }



    @EventTarget

    public void onResize(ResizeEvent event) {

        if (this.framebuffer != null) {

            this.framebuffer.deleteFramebuffer();

        }

        this.framebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, false);

    }



    @EventTarget(Priority.HIGH)

    public void onRender(Render2DEvent event) {

        if (this.isEnabled() && (this.mode.getValue() == 1 || this.mode.getValue() == 3 || this.healthBar.getValue() == 1)) {

            List<EntityLivingBase> renderedEntities = mc.theWorld.loadedEntityList.stream()

                    .filter(e -> e instanceof EntityLivingBase && this.shouldRenderEntity((EntityLivingBase) e))

                    .map(e -> (EntityLivingBase) e)

                    .collect(Collectors.toList());

                    

            if (!renderedEntities.isEmpty()) {

                if (this.mode.getValue() == 3) {

                    GlStateManager.pushMatrix();

                    GlStateManager.pushAttrib();

                    if (this.framebuffer == null
                            || this.framebuffer.framebufferWidth != mc.displayWidth
                            || this.framebuffer.framebufferHeight != mc.displayHeight) {
                        if (this.framebuffer != null) {
                            this.framebuffer.deleteFramebuffer();
                        }
                        this.framebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, false);
                    }

                    this.framebuffer.bindFramebuffer(false);

                    ((IAccessorEntityRenderer) mc.entityRenderer).callSetupCameraTransform(event.getPartialTicks(), 0);

                    boolean shadow = mc.gameSettings.entityShadows;

                    mc.gameSettings.entityShadows = false;

                    this.outline = false;

                    this.glow = false;

                    this.glowShader.use();

                    for (EntityLivingBase entity : renderedEntities) {

                        Color entityColor = this.getEntityColor(entity);

                        this.glowShader.W(entityColor);

                        boolean invisible = entity.isInvisible();

                        entity.setInvisible(false);

                        mc.getRenderManager().renderEntityStatic(entity, event.getPartialTicks(), true);

                        entity.setInvisible(invisible);

                    }

                    this.glowShader.stop();

                    this.glow = true;

                    this.outline = true;

                    mc.gameSettings.entityShadows = shadow;

                    mc.entityRenderer.disableLightmap();

                    mc.entityRenderer.setupOverlayRendering();

                    mc.getFramebuffer().bindFramebuffer(false);

                    this.outlineRenderer.use();

                    RenderUtil.drawFramebuffer(this.framebuffer);

                    this.outlineRenderer.stop();

                    this.framebuffer.framebufferClear();

                    mc.getFramebuffer().bindFramebuffer(false);

                    GlStateManager.popAttrib();

                    GlStateManager.popMatrix();

                }

                if (this.mode.getValue() == 1 || this.healthBar.getValue() == 1) {

                    RenderUtil.enableRenderState();

                    double scaleFactor = new ScaledResolution(mc).getScaleFactor();

                    double scale = scaleFactor / Math.pow(scaleFactor, 2.0);

                    GlStateManager.pushMatrix();

                    GlStateManager.scale(scale, scale, scale);

                    for (EntityLivingBase entity : renderedEntities) {

                        ((IAccessorEntityRenderer) mc.entityRenderer).callSetupCameraTransform(event.getPartialTicks(), 0);

                        Vector4d screenPosition = RenderUtil.projectToScreen(entity, scaleFactor);

                        mc.entityRenderer.setupOverlayRendering();

                        if (screenPosition != null) {

                            float x = (float) screenPosition.x;

                            float y = (float) screenPosition.y;

                            float z = (float) screenPosition.z;

                            float w = (float) screenPosition.w;

                            if (this.mode.getValue() == 1) {

                                int color = this.getEntityColor(entity).getRGB();

                                RenderUtil.drawOutlineRect(x, y, z, w, 3.0F, 0, (color & 16579836) >> 2 | color & 0xFF000000);

                                RenderUtil.drawOutlineRect(x, y, z, w, 1.5F, 0, color);

                            }

                            if (this.healthBar.getValue() == 1) {

                                float heal = entity.getHealth() + entity.getAbsorptionAmount();

                                float percent = Math.min(Math.max(heal / entity.getMaxHealth(), 0.0F), 1.0F);

                                float box = (z - x) * 0.08F;

                                Color healthColor = ColorUtil.getHealthBlend(percent);

                                RenderUtil.drawLine(x - box, y, x - box, w, 3.0F, ColorUtil.darker(healthColor, 0.2F).getRGB());

                                RenderUtil.drawLine(x - box, w, x - box, w + (y - w) * percent, 1.5F, healthColor.getRGB());

                            }

                        }

                    }

                    GlStateManager.popMatrix();

                    RenderUtil.disableRenderState();

                }

            }

        }

    }



    @EventTarget

    public void onRender(Render3DEvent event) {

        if (this.isEnabled() && (this.mode.getValue() == 2 || this.mode.getValue() == 4 || this.mode.getValue() == 5 || this.healthBar.getValue() == 2)) {

            RenderUtil.enableRenderState();

            mc.theWorld.loadedEntityList.stream()

                .filter(e -> e instanceof EntityLivingBase && this.shouldRenderEntity((EntityLivingBase)e))

                .map(e -> (EntityLivingBase)e)

                .forEach(entity -> {

                if (entity.ignoreFrustumCheck || RenderUtil.isInViewFrustum(entity.getEntityBoundingBox(), 0.1F)) {

                    if (this.mode.getValue() == 2) {

                        Color color = this.getEntityColor(entity);

                        RenderUtil.drawEntityBoundingBox(entity, color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha(), 1.5F, 0.1F);

                        GlStateManager.resetColor();

                    }

                    if (this.mode.getValue() == 4) {

                        Color color = this.getEntityColor(entity);

                        RenderUtil.drawCornerESP(entity, color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);

                    }

                    if (this.mode.getValue() == 5) {

                        Color color = this.getEntityColor(entity);

                        RenderUtil.drawFake2DESP(entity, color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F);

                    }

                    if (this.healthBar.getValue() == 2) {

                        double x = RenderUtil.lerpDouble(entity.posX, entity.lastTickPosX, event.getPartialTicks())

                                - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();

                        double y = RenderUtil.lerpDouble(entity.posY, entity.lastTickPosY, event.getPartialTicks())

                                - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY()

                                - 0.1F;

                        double z = RenderUtil.lerpDouble(entity.posZ, entity.lastTickPosZ, event.getPartialTicks())

                                - ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();

                        GlStateManager.pushMatrix();

                        GlStateManager.translate(x, y, z);

                        GlStateManager.rotate(mc.getRenderManager().playerViewY * -1.0F, 0.0F, 1.0F, 0.0F);

                        float heal = entity.getHealth() + entity.getAbsorptionAmount();

                        float percent = Math.min(Math.max(heal / entity.getMaxHealth(), 0.0F), 1.0F);

                        Color healthColor = ColorUtil.getHealthBlend(percent);

                        float height = entity.height + 0.2F;

                        RenderUtil.drawRect3D(0.57250005F, -0.027500002F, 0.7275F, height + 0.027500002F, Color.black.getRGB());

                        RenderUtil.drawRect3D(0.6F, 0.0F, 0.70000005F, height, Color.darkGray.getRGB());

                        RenderUtil.drawRect3D(0.6F, 0.0F, 0.70000005F, height * percent, healthColor.getRGB());

                        GlStateManager.popMatrix();

                    }

                }

            });

            RenderUtil.disableRenderState();

        }

    }

}