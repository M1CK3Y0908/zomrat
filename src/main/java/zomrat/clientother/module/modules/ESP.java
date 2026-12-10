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

    // Phase 4b: matrices are captured once per render pass; projecting N entities allocates nothing.
    private final dev.m1ckey.zombies.render.ProjectionManager projection =
            new dev.m1ckey.zombies.render.ProjectionManager(
                    new dev.m1ckey.zombies.render.GlMatrixSource());

    private final dev.m1ckey.zombies.render.ScreenBounds screenBounds =
            new dev.m1ckey.zombies.render.ScreenBounds();

    private final float[] screenRect = new float[4];

    private int passEpoch;

    private boolean outline = true;

    private boolean glow = true;

    

    public final ModeProperty mode = new ModeProperty("mode", 3, new String[]{"NONE", "2D", "3D", "OUTLINE", "FAKECORNER", "FAKE2D"});

    public final ModeProperty healthBar = new ModeProperty("health-bar", 0, new String[]{"NONE", "2D", "RAVEN"});



    private boolean shouldRenderEntity(EntityLivingBase entity) {

        if (entity.deathTime > 0) return false;

        if (mc.getRenderViewEntity().getDistanceToEntity(entity) > 512.0F) return false;

        // Phase 4d (F-04): visibility is decided by isVisibleInProjection() from the captured
        // pass, not here - this filter runs before drawing and must stay allocation free.

        // Allow invisible entities (Alien Zomrat has invisible mobs)

        return entity instanceof EntityZombie || entity instanceof EntitySkeleton || entity instanceof EntityIronGolem || 

               entity instanceof EntitySlime || entity instanceof EntityMagmaCube || entity instanceof EntityGiantZombie || 

               entity instanceof EntityWolf || entity instanceof EntityPigZombie || entity instanceof EntitySpider || 

               entity instanceof EntityCaveSpider || entity instanceof EntityEnderman || entity instanceof EntitySilverfish || 

               entity instanceof EntityBlaze || entity instanceof EntityWither || entity instanceof EntityGhast || 

               entity instanceof EntityWitch || entity instanceof EntityCreeper || entity instanceof EntityGuardian ||

               entity instanceof EntitySquid;

    }



    /**
     * Phase 4d (F-04): captures the pass matrices once so the candidate filter and the projection use
     * the same snapshot.
     *
     * @param establishCamera true in the HUD phase, where the world camera transform must be rebuilt;
     *                        false inside the world pass, where it is already live
     */
    private void beginProjectionPass(float partialTicks, boolean establishCamera) {
        if (establishCamera) {
            ((IAccessorEntityRenderer) mc.entityRenderer).callSetupCameraTransform(partialTicks, 0);
        }
        this.projection.beginPass(++this.passEpoch,
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosX(),
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosY(),
                ((IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ());
    }

    /** Visibility from the captured frustum planes; allocates nothing (no AxisAlignedBB copy). */
    private boolean isVisibleInProjection(EntityLivingBase entity) {
        if (entity.ignoreFrustumCheck) {
            return true;
        }
        net.minecraft.util.AxisAlignedBB box = entity.getEntityBoundingBox();
        return this.projection.isVisible(box.minX - 0.1D, box.minY - 0.1D, box.minZ - 0.1D,
                box.maxX + 0.1D, box.maxY + 0.1D, box.maxZ + 0.1D);
    }

    private Color getEntityColor(EntityLivingBase entity) {

        return Color.RED;

    }



    public ESP() {

        super("ESP", false);

    }

    /** Phase 4c (R-8): the outline target is released on disable instead of living forever. */
    @Override
    public void onDisabled() {

        super.onDisabled();

        if (this.framebuffer != null) {

            this.framebuffer.deleteFramebuffer();

            this.framebuffer = null;

        }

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

            // Phase 4d (F-04): capture before filtering so visibility needs no allocation.
            this.beginProjectionPass(event.getPartialTicks(), true);

            List<EntityLivingBase> renderedEntities = mc.theWorld.loadedEntityList.stream()

                    .filter(e -> e instanceof EntityLivingBase && this.shouldRenderEntity((EntityLivingBase) e))

                    .map(e -> (EntityLivingBase) e)

                    .collect(Collectors.toList());

            // Phase 4d (F-04): one primitive-bounds test per entity against the pass.
            renderedEntities.removeIf(entity -> !this.isVisibleInProjection(entity));

                    

            if (!renderedEntities.isEmpty()) {

                if (this.mode.getValue() == 3) {

                    GlStateManager.pushMatrix();

                    GlStateManager.pushAttrib();

                    final boolean previousOutline = this.outline;

                    final boolean previousGlow = this.glow;

                    try {

                        if (this.framebuffer == null
                                || this.framebuffer.framebufferWidth != mc.displayWidth
                                || this.framebuffer.framebufferHeight != mc.displayHeight) {
                            if (this.framebuffer != null) {
                                this.framebuffer.deleteFramebuffer();
                            }
                            this.framebuffer = new Framebuffer(mc.displayWidth, mc.displayHeight, false);
                        }

                        // Phase 4c (R-7): clear before use. framebufferClear() binds the target,
                        // clears it and then unbinds to the main framebuffer, so the draw pass must
                        // re-bind afterwards. The legacy code cleared *after* drawing, which meant the
                        // first frame after creation/resize sampled undefined texture content.
                        this.framebuffer.framebufferClear();

                        this.framebuffer.bindFramebuffer(false);

                        ((IAccessorEntityRenderer) mc.entityRenderer)
                                .callSetupCameraTransform(event.getPartialTicks(), 0);

                        this.outline = false;

                        this.glow = false;

                        this.glowShader.use();

                        // Phase 4c (B-15): these flags cannot be restored by a GL attribute stack, so
                        // they are guarded explicitly; the guard restores even on an exception.
                        try (dev.m1ckey.zombies.render.FlagGuard shadows =
                                     dev.m1ckey.zombies.render.RenderStateManager.shadowsOff(mc)) {

                            for (EntityLivingBase entity : renderedEntities) {

                                Color entityColor = this.getEntityColor(entity);

                                this.glowShader.W(entityColor);

                                try (dev.m1ckey.zombies.render.FlagGuard visible =
                                             dev.m1ckey.zombies.render.RenderStateManager.visible(entity)) {

                                    mc.getRenderManager().renderEntityStatic(
                                            entity, event.getPartialTicks(), true);

                                }

                            }

                        } finally {

                            this.glowShader.stop();

                        }

                        mc.entityRenderer.disableLightmap();

                        mc.entityRenderer.setupOverlayRendering();

                        mc.getFramebuffer().bindFramebuffer(false);

                        this.outlineRenderer.use();

                        RenderUtil.drawFramebuffer(this.framebuffer);

                        this.outlineRenderer.stop();

                        mc.getFramebuffer().bindFramebuffer(false);

                    } finally {

                        this.outline = previousOutline;

                        this.glow = previousGlow;

                        GlStateManager.popAttrib();

                        GlStateManager.popMatrix();

                    }

                }

                if (this.mode.getValue() == 1 || this.healthBar.getValue() == 1) {

                    RenderUtil.enableRenderState();

                    double scaleFactor = new ScaledResolution(mc).getScaleFactor();

                    double scale = scaleFactor / Math.pow(scaleFactor, 2.0);

                    GlStateManager.pushMatrix();

                    GlStateManager.scale(scale, scale, scale);

                    // Phase 4b/4d: the pass was captured before filtering; only the GUI projection is
        // switched here.
        mc.entityRenderer.setupOverlayRendering();

        for (EntityLivingBase entity : renderedEntities) {

            if (this.projectEntity(entity, event.getPartialTicks(), scaleFactor)) {

                float x = this.screenRect[0];

                float y = this.screenRect[1];

                float z = this.screenRect[2];

                float w = this.screenRect[3];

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



    /**
     * Projects the entity's interpolated bounding box once and converts it to the same GUI-space
     * rectangle the legacy code produced ({@code win / scaleFactor}, Y flipped).
     *
     * @return false when no corner is inside the depth range
     */
    private boolean projectEntity(EntityLivingBase entity, float partialTicks, double scaleFactor) {
        double posX = RenderUtil.lerpDouble(entity.posX, entity.lastTickPosX, partialTicks);
        double posY = RenderUtil.lerpDouble(entity.posY, entity.lastTickPosY, partialTicks);
        double posZ = RenderUtil.lerpDouble(entity.posZ, entity.lastTickPosZ, partialTicks);
        net.minecraft.util.AxisAlignedBB box = entity.getEntityBoundingBox()
                .expand(0.1F, 0.1F, 0.1F)
                .offset(posX - entity.posX, posY - entity.posY, posZ - entity.posZ);
        this.projection.projectBounds(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                this.screenBounds);
        if (!this.screenBounds.isVisible()) {
            return false;
        }
        double displayHeight = org.lwjgl.opengl.Display.getHeight();
        this.screenRect[0] = (float) (this.screenBounds.minX() / scaleFactor);
        this.screenRect[1] = (float) ((displayHeight - this.screenBounds.maxY()) / scaleFactor);
        this.screenRect[2] = (float) (this.screenBounds.maxX() / scaleFactor);
        this.screenRect[3] = (float) ((displayHeight - this.screenBounds.minY()) / scaleFactor);
        return true;
    }

    @EventTarget

    public void onRender(Render3DEvent event) {

        if (this.isEnabled() && (this.mode.getValue() == 2 || this.mode.getValue() == 4 || this.mode.getValue() == 5 || this.healthBar.getValue() == 2)) {

            RenderUtil.enableRenderState();

            // Phase 4d: world matrices are already live inside the world pass.
            this.beginProjectionPass(event.getPartialTicks(), false);

            mc.theWorld.loadedEntityList.stream()

                .filter(e -> e instanceof EntityLivingBase && this.shouldRenderEntity((EntityLivingBase)e))

                .map(e -> (EntityLivingBase)e)
                .filter(this::isVisibleInProjection)

                .forEach(entity -> {

                {

                    // Phase 4b (F-01/F-04): shouldRenderEntity() already applied exactly this test.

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