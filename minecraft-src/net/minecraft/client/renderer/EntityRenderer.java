/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.base.Predicates
 *  com.google.gson.JsonSyntaxException
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.input.Mouse
 *  org.lwjgl.opengl.Display
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.opengl.GLContext
 *  org.lwjgl.util.glu.Project
 */
package net.minecraft.client.renderer;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.MapItemRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MouseFilter;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.BiomeGenBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

public class EntityRenderer
implements IResourceManagerReloadListener {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation locationRainPng = new ResourceLocation("textures/environment/rain.png");
    private static final ResourceLocation locationSnowPng = new ResourceLocation("textures/environment/snow.png");
    public static boolean anaglyphEnable;
    public static int anaglyphField;
    private Minecraft mc;
    private final IResourceManager resourceManager;
    private Random random = new Random();
    private float farPlaneDistance;
    public final ItemRenderer itemRenderer;
    private final MapItemRenderer theMapItemRenderer;
    private int rendererUpdateCount;
    private Entity pointedEntity;
    private MouseFilter mouseFilterXAxis = new MouseFilter();
    private MouseFilter mouseFilterYAxis = new MouseFilter();
    private float thirdPersonDistance = 4.0f;
    private float thirdPersonDistanceTemp = 4.0f;
    private float smoothCamYaw;
    private float smoothCamPitch;
    private float smoothCamFilterX;
    private float smoothCamFilterY;
    private float smoothCamPartialTicks;
    private float fovModifierHand;
    private float fovModifierHandPrev;
    private float bossColorModifier;
    private float bossColorModifierPrev;
    private boolean cloudFog;
    private boolean renderHand = true;
    private boolean drawBlockOutline = true;
    private long prevFrameTime = Minecraft.getSystemTime();
    private long renderEndNanoTime;
    private final DynamicTexture lightmapTexture;
    private final int[] lightmapColors;
    private final ResourceLocation locationLightMap;
    private boolean lightmapUpdateNeeded;
    private float torchFlickerX;
    private float torchFlickerDX;
    private int rainSoundCounter;
    private float[] rainXCoords = new float[1024];
    private float[] rainYCoords = new float[1024];
    private FloatBuffer fogColorBuffer = GLAllocation.createDirectFloatBuffer(16);
    private float fogColorRed;
    private float fogColorGreen;
    private float fogColorBlue;
    private float fogColor2;
    private float fogColor1;
    private int debugViewDirection = 0;
    private boolean debugView = false;
    private double cameraZoom = 1.0;
    private double cameraYaw;
    private double cameraPitch;
    private ShaderGroup theShaderGroup;
    private static final ResourceLocation[] shaderResourceLocations;
    public static final int shaderCount;
    private int shaderIndex = shaderCount;
    private boolean useShader = false;
    private int frameCount = 0;

    public EntityRenderer(Minecraft minecraft, IResourceManager iResourceManager) {
        this.mc = minecraft;
        this.resourceManager = iResourceManager;
        this.itemRenderer = minecraft.getItemRenderer();
        this.theMapItemRenderer = new MapItemRenderer(minecraft.getTextureManager());
        this.lightmapTexture = new DynamicTexture(16, 16);
        this.locationLightMap = minecraft.getTextureManager().getDynamicTextureLocation("lightMap", this.lightmapTexture);
        this.lightmapColors = this.lightmapTexture.getTextureData();
        this.theShaderGroup = null;
        for (int i = 0; i < 32; ++i) {
            for (\u2603 = 0; \u2603 < 32; ++\u2603) {
                float f = \u2603 - 16;
                \u2603 = i - 16;
                \u2603 = MathHelper.sqrt_float(f * f + \u2603 * \u2603);
                this.rainXCoords[i << 5 | \u2603] = -\u2603 / \u2603;
                this.rainYCoords[i << 5 | \u2603] = f / \u2603;
            }
        }
    }

    public boolean isShaderActive() {
        return OpenGlHelper.shadersSupported && this.theShaderGroup != null;
    }

    public void stopUseShader() {
        if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
        }
        this.theShaderGroup = null;
        this.shaderIndex = shaderCount;
    }

    public void switchUseShader() {
        this.useShader = !this.useShader;
    }

    public void loadEntityShader(Entity entity) {
        if (!OpenGlHelper.shadersSupported) {
            return;
        }
        if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
        }
        this.theShaderGroup = null;
        if (entity instanceof EntityCreeper) {
            this.loadShader(new ResourceLocation("shaders/post/creeper.json"));
        } else if (entity instanceof EntitySpider) {
            this.loadShader(new ResourceLocation("shaders/post/spider.json"));
        } else if (entity instanceof EntityEnderman) {
            this.loadShader(new ResourceLocation("shaders/post/invert.json"));
        }
    }

    public void activateNextShader() {
        if (!OpenGlHelper.shadersSupported) {
            return;
        }
        if (!(this.mc.getRenderViewEntity() instanceof EntityPlayer)) {
            return;
        }
        if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
        }
        this.shaderIndex = (this.shaderIndex + 1) % (shaderResourceLocations.length + 1);
        if (this.shaderIndex != shaderCount) {
            this.loadShader(shaderResourceLocations[this.shaderIndex]);
        } else {
            this.theShaderGroup = null;
        }
    }

    private void loadShader(ResourceLocation resourceLocation) {
        try {
            this.theShaderGroup = new ShaderGroup(this.mc.getTextureManager(), this.resourceManager, this.mc.getFramebuffer(), resourceLocation);
            this.theShaderGroup.createBindFramebuffers(this.mc.displayWidth, this.mc.displayHeight);
            this.useShader = true;
        }
        catch (IOException iOException) {
            logger.warn("Failed to load shader: " + resourceLocation, (Throwable)iOException);
            this.shaderIndex = shaderCount;
            this.useShader = false;
        }
        catch (JsonSyntaxException jsonSyntaxException) {
            logger.warn("Failed to load shader: " + resourceLocation, (Throwable)jsonSyntaxException);
            this.shaderIndex = shaderCount;
            this.useShader = false;
        }
    }

    @Override
    public void onResourceManagerReload(IResourceManager iResourceManager) {
        if (this.theShaderGroup != null) {
            this.theShaderGroup.deleteShaderGroup();
        }
        this.theShaderGroup = null;
        if (this.shaderIndex != shaderCount) {
            this.loadShader(shaderResourceLocations[this.shaderIndex]);
        } else {
            this.loadEntityShader(this.mc.getRenderViewEntity());
        }
    }

    public void updateRenderer() {
        float f;
        if (OpenGlHelper.shadersSupported && ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
            ShaderLinkHelper.setNewStaticShaderLinkHelper();
        }
        this.updateFovModifierHand();
        this.updateTorchFlicker();
        this.fogColor2 = this.fogColor1;
        this.thirdPersonDistanceTemp = this.thirdPersonDistance;
        if (this.mc.gameSettings.smoothCamera) {
            f = this.mc.gameSettings.mouseSensitivity * 0.6f + 0.2f;
            \u2603 = f * f * f * 8.0f;
            this.smoothCamFilterX = this.mouseFilterXAxis.smooth(this.smoothCamYaw, 0.05f * \u2603);
            this.smoothCamFilterY = this.mouseFilterYAxis.smooth(this.smoothCamPitch, 0.05f * \u2603);
            this.smoothCamPartialTicks = 0.0f;
            this.smoothCamYaw = 0.0f;
            this.smoothCamPitch = 0.0f;
        } else {
            this.smoothCamFilterX = 0.0f;
            this.smoothCamFilterY = 0.0f;
            this.mouseFilterXAxis.reset();
            this.mouseFilterYAxis.reset();
        }
        if (this.mc.getRenderViewEntity() == null) {
            this.mc.setRenderViewEntity(this.mc.thePlayer);
        }
        f = this.mc.theWorld.getLightBrightness(new BlockPos(this.mc.getRenderViewEntity()));
        \u2603 = (float)this.mc.gameSettings.renderDistanceChunks / 32.0f;
        \u2603 = f * (1.0f - \u2603) + \u2603;
        this.fogColor1 += (\u2603 - this.fogColor1) * 0.1f;
        ++this.rendererUpdateCount;
        this.itemRenderer.updateEquippedItem();
        this.addRainParticles();
        this.bossColorModifierPrev = this.bossColorModifier;
        if (BossStatus.hasColorModifier) {
            this.bossColorModifier += 0.05f;
            if (this.bossColorModifier > 1.0f) {
                this.bossColorModifier = 1.0f;
            }
            BossStatus.hasColorModifier = false;
        } else if (this.bossColorModifier > 0.0f) {
            this.bossColorModifier -= 0.0125f;
        }
    }

    public ShaderGroup getShaderGroup() {
        return this.theShaderGroup;
    }

    public void updateShaderGroupSize(int n, int n2) {
        if (!OpenGlHelper.shadersSupported) {
            return;
        }
        if (this.theShaderGroup != null) {
            this.theShaderGroup.createBindFramebuffers(n, n2);
        }
        this.mc.renderGlobal.createBindEntityOutlineFbs(n, n2);
    }

    public void getMouseOver(float f) {
        Entity entity = this.mc.getRenderViewEntity();
        if (entity == null) {
            return;
        }
        if (this.mc.theWorld == null) {
            return;
        }
        this.mc.mcProfiler.startSection("pick");
        this.mc.pointedEntity = null;
        double \u26032 = this.mc.playerController.getBlockReachDistance();
        this.mc.objectMouseOver = entity.rayTrace(\u26032, f);
        double \u26033 = \u26032;
        Vec3 \u26034 = entity.getPositionEyes(f);
        boolean \u26035 = false;
        int \u26036 = 3;
        if (this.mc.playerController.extendedReach()) {
            \u26032 = 6.0;
            \u26033 = 6.0;
        } else {
            if (\u26033 > 3.0) {
                \u26035 = true;
            }
            \u26032 = \u26033;
        }
        if (this.mc.objectMouseOver != null) {
            \u26033 = this.mc.objectMouseOver.hitVec.distanceTo(\u26034);
        }
        Vec3 \u26037 = entity.getLook(f);
        Vec3 \u26038 = \u26034.addVector(\u26037.xCoord * \u26032, \u26037.yCoord * \u26032, \u26037.zCoord * \u26032);
        this.pointedEntity = null;
        Vec3 \u26039 = null;
        float \u260310 = 1.0f;
        List<Entity> \u260311 = this.mc.theWorld.getEntitiesInAABBexcluding(entity, entity.getEntityBoundingBox().addCoord(\u26037.xCoord * \u26032, \u26037.yCoord * \u26032, \u26037.zCoord * \u26032).expand(\u260310, \u260310, \u260310), (Predicate<? super Entity>)Predicates.and(EntitySelectors.NOT_SPECTATING, (Predicate)new Predicate<Entity>(){

            public boolean apply(Entity entity) {
                return entity.canBeCollidedWith();
            }

            public /* synthetic */ boolean apply(Object object) {
                return this.apply((Entity)object);
            }
        }));
        double \u260312 = \u26033;
        for (int i = 0; i < \u260311.size(); ++i) {
            Entity entity2 = \u260311.get(i);
            float \u260313 = entity2.getCollisionBorderSize();
            AxisAlignedBB \u260314 = entity2.getEntityBoundingBox().expand(\u260313, \u260313, \u260313);
            MovingObjectPosition \u260315 = \u260314.calculateIntercept(\u26034, \u26038);
            if (\u260314.isVecInside(\u26034)) {
                if (!(\u260312 >= 0.0)) continue;
                this.pointedEntity = entity2;
                \u26039 = \u260315 == null ? \u26034 : \u260315.hitVec;
                \u260312 = 0.0;
                continue;
            }
            if (\u260315 == null || !((\u2603 = \u26034.distanceTo(\u260315.hitVec)) < \u260312) && \u260312 != 0.0) continue;
            if (entity2 == entity.ridingEntity) {
                if (\u260312 != 0.0) continue;
                this.pointedEntity = entity2;
                \u26039 = \u260315.hitVec;
                continue;
            }
            this.pointedEntity = entity2;
            \u26039 = \u260315.hitVec;
            \u260312 = \u2603;
        }
        if (this.pointedEntity != null && \u26035 && \u26034.distanceTo(\u26039) > 3.0) {
            this.pointedEntity = null;
            this.mc.objectMouseOver = new MovingObjectPosition(MovingObjectPosition.MovingObjectType.MISS, \u26039, null, new BlockPos(\u26039));
        }
        if (this.pointedEntity != null && (\u260312 < \u26033 || this.mc.objectMouseOver == null)) {
            this.mc.objectMouseOver = new MovingObjectPosition(this.pointedEntity, \u26039);
            if (this.pointedEntity instanceof EntityLivingBase || this.pointedEntity instanceof EntityItemFrame) {
                this.mc.pointedEntity = this.pointedEntity;
            }
        }
        this.mc.mcProfiler.endSection();
    }

    private void updateFovModifierHand() {
        float \u26032 = 1.0f;
        if (this.mc.getRenderViewEntity() instanceof AbstractClientPlayer) {
            AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)this.mc.getRenderViewEntity();
            \u26032 = abstractClientPlayer.getFovModifier();
        }
        this.fovModifierHandPrev = this.fovModifierHand;
        this.fovModifierHand += (\u26032 - this.fovModifierHand) * 0.5f;
        if (this.fovModifierHand > 1.5f) {
            this.fovModifierHand = 1.5f;
        }
        if (this.fovModifierHand < 0.1f) {
            this.fovModifierHand = 0.1f;
        }
    }

    private float getFOVModifier(float f, boolean bl) {
        Block block;
        if (this.debugView) {
            return 90.0f;
        }
        Entity entity = this.mc.getRenderViewEntity();
        float \u26032 = 70.0f;
        if (bl) {
            \u26032 = this.mc.gameSettings.fovSetting;
            \u26032 *= this.fovModifierHandPrev + (this.fovModifierHand - this.fovModifierHandPrev) * f;
        }
        if (entity instanceof EntityLivingBase && ((EntityLivingBase)entity).getHealth() <= 0.0f) {
            float f2 = (float)((EntityLivingBase)entity).deathTime + f;
            \u26032 /= (1.0f - 500.0f / (f2 + 500.0f)) * 2.0f + 1.0f;
        }
        if ((block = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, entity, f)).getMaterial() == Material.water) {
            \u26032 = \u26032 * 60.0f / 70.0f;
        }
        return \u26032;
    }

    private void hurtCameraEffect(float f) {
        if (this.mc.getRenderViewEntity() instanceof EntityLivingBase) {
            float \u26033;
            EntityLivingBase entityLivingBase = (EntityLivingBase)this.mc.getRenderViewEntity();
            float \u26032 = (float)entityLivingBase.hurtTime - f;
            if (entityLivingBase.getHealth() <= 0.0f) {
                \u26033 = (float)entityLivingBase.deathTime + f;
                GlStateManager.rotate(40.0f - 8000.0f / (\u26033 + 200.0f), 0.0f, 0.0f, 1.0f);
            }
            if (\u26032 < 0.0f) {
                return;
            }
            \u26032 /= (float)entityLivingBase.maxHurtTime;
            \u26032 = MathHelper.sin(\u26032 * \u26032 * \u26032 * \u26032 * (float)Math.PI);
            \u26033 = entityLivingBase.attackedAtYaw;
            GlStateManager.rotate(-\u26033, 0.0f, 1.0f, 0.0f);
            GlStateManager.rotate(-\u26032 * 14.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.rotate(\u26033, 0.0f, 1.0f, 0.0f);
        }
    }

    private void setupViewBobbing(float f) {
        if (!(this.mc.getRenderViewEntity() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer entityPlayer = (EntityPlayer)this.mc.getRenderViewEntity();
        float \u26032 = entityPlayer.distanceWalkedModified - entityPlayer.prevDistanceWalkedModified;
        float \u26033 = -(entityPlayer.distanceWalkedModified + \u26032 * f);
        float \u26034 = entityPlayer.prevCameraYaw + (entityPlayer.cameraYaw - entityPlayer.prevCameraYaw) * f;
        float \u26035 = entityPlayer.prevCameraPitch + (entityPlayer.cameraPitch - entityPlayer.prevCameraPitch) * f;
        GlStateManager.translate(MathHelper.sin(\u26033 * (float)Math.PI) * \u26034 * 0.5f, -Math.abs(MathHelper.cos(\u26033 * (float)Math.PI) * \u26034), 0.0f);
        GlStateManager.rotate(MathHelper.sin(\u26033 * (float)Math.PI) * \u26034 * 3.0f, 0.0f, 0.0f, 1.0f);
        GlStateManager.rotate(Math.abs(MathHelper.cos(\u26033 * (float)Math.PI - 0.2f) * \u26034) * 5.0f, 1.0f, 0.0f, 0.0f);
        GlStateManager.rotate(\u26035, 1.0f, 0.0f, 0.0f);
    }

    private void orientCamera(float f2) {
        Object object;
        Entity entity = this.mc.getRenderViewEntity();
        float \u26032 = entity.getEyeHeight();
        double \u26033 = entity.prevPosX + (entity.posX - entity.prevPosX) * (double)f2;
        double \u26034 = entity.prevPosY + (entity.posY - entity.prevPosY) * (double)f2 + (double)\u26032;
        double \u26035 = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * (double)f2;
        if (entity instanceof EntityLivingBase && ((EntityLivingBase)entity).isPlayerSleeping()) {
            \u26032 = (float)((double)\u26032 + 1.0);
            GlStateManager.translate(0.0f, 0.3f, 0.0f);
            if (!this.mc.gameSettings.debugCamEnable) {
                object = new BlockPos(entity);
                IBlockState \u26036 = this.mc.theWorld.getBlockState((BlockPos)object);
                Block \u26037 = \u26036.getBlock();
                if (\u26037 == Blocks.bed) {
                    int n = \u26036.getValue(BlockBed.FACING).getHorizontalIndex();
                    GlStateManager.rotate(n * 90, 0.0f, 1.0f, 0.0f);
                }
                GlStateManager.rotate(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f2 + 180.0f, 0.0f, -1.0f, 0.0f);
                GlStateManager.rotate(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * f2, -1.0f, 0.0f, 0.0f);
            }
        } else if (this.mc.gameSettings.thirdPersonView > 0) {
            float f2;
            double \u26038 = this.thirdPersonDistanceTemp + (this.thirdPersonDistance - this.thirdPersonDistanceTemp) * f2;
            if (this.mc.gameSettings.debugCamEnable) {
                GlStateManager.translate(0.0f, 0.0f, (float)(-\u26038));
            } else {
                \u2603 = entity.rotationYaw;
                \u2603 = entity.rotationPitch;
                if (this.mc.gameSettings.thirdPersonView == 2) {
                    \u2603 += 180.0f;
                }
                double d = (double)(-MathHelper.sin(\u2603 / 180.0f * (float)Math.PI) * MathHelper.cos(\u2603 / 180.0f * (float)Math.PI)) * \u26038;
                \u2603 = (double)(MathHelper.cos(\u2603 / 180.0f * (float)Math.PI) * MathHelper.cos(\u2603 / 180.0f * (float)Math.PI)) * \u26038;
                \u2603 = (double)(-MathHelper.sin(\u2603 / 180.0f * (float)Math.PI)) * \u26038;
                for (int i = 0; i < 8; ++i) {
                    float f3 = (i & 1) * 2 - 1;
                    \u2603 = (i >> 1 & 1) * 2 - 1;
                    \u2603 = (i >> 2 & 1) * 2 - 1;
                    if ((\u2603 = this.mc.theWorld.rayTraceBlocks(new Vec3(\u26033 + (double)(f3 *= 0.1f), \u26034 + (double)(\u2603 *= 0.1f), \u26035 + (double)(\u2603 *= 0.1f)), new Vec3(\u26033 - d + (double)f3 + (double)\u2603, \u26034 - \u2603 + (double)\u2603, \u26035 - \u2603 + (double)\u2603))) == null || !((\u2603 = \u2603.hitVec.distanceTo(new Vec3(\u26033, \u26034, \u26035))) < \u26038)) continue;
                    \u26038 = \u2603;
                }
                if (this.mc.gameSettings.thirdPersonView == 2) {
                    GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f);
                }
                GlStateManager.rotate(entity.rotationPitch - \u2603, 1.0f, 0.0f, 0.0f);
                GlStateManager.rotate(entity.rotationYaw - \u2603, 0.0f, 1.0f, 0.0f);
                GlStateManager.translate(0.0f, 0.0f, (float)(-\u26038));
                GlStateManager.rotate(\u2603 - entity.rotationYaw, 0.0f, 1.0f, 0.0f);
                GlStateManager.rotate(\u2603 - entity.rotationPitch, 1.0f, 0.0f, 0.0f);
            }
        } else {
            GlStateManager.translate(0.0f, 0.0f, -0.1f);
        }
        if (!this.mc.gameSettings.debugCamEnable) {
            GlStateManager.rotate(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * f2, 1.0f, 0.0f, 0.0f);
            if (entity instanceof EntityAnimal) {
                object = (EntityAnimal)entity;
                GlStateManager.rotate(((EntityAnimal)object).prevRotationYawHead + (((EntityAnimal)object).rotationYawHead - ((EntityAnimal)object).prevRotationYawHead) * f2 + 180.0f, 0.0f, 1.0f, 0.0f);
            } else {
                GlStateManager.rotate(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f2 + 180.0f, 0.0f, 1.0f, 0.0f);
            }
        }
        GlStateManager.translate(0.0f, -\u26032, 0.0f);
        \u26033 = entity.prevPosX + (entity.posX - entity.prevPosX) * (double)f2;
        \u26034 = entity.prevPosY + (entity.posY - entity.prevPosY) * (double)f2 + (double)\u26032;
        \u26035 = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * (double)f2;
        this.cloudFog = this.mc.renderGlobal.hasCloudFog(\u26033, \u26034, \u26035, f2);
    }

    private void setupCameraTransform(float f, int n) {
        this.farPlaneDistance = this.mc.gameSettings.renderDistanceChunks * 16;
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        float f2 = 0.07f;
        if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(-(n * 2 - 1)) * f2, 0.0f, 0.0f);
        }
        if (this.cameraZoom != 1.0) {
            GlStateManager.translate((float)this.cameraYaw, (float)(-this.cameraPitch), 0.0f);
            GlStateManager.scale(this.cameraZoom, this.cameraZoom, 1.0);
        }
        Project.gluPerspective((float)this.getFOVModifier(f, true), (float)((float)this.mc.displayWidth / (float)this.mc.displayHeight), (float)0.05f, (float)(this.farPlaneDistance * MathHelper.SQRT_2));
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(n * 2 - 1) * 0.1f, 0.0f, 0.0f);
        }
        this.hurtCameraEffect(f);
        if (this.mc.gameSettings.viewBobbing) {
            this.setupViewBobbing(f);
        }
        if ((\u2603 = this.mc.thePlayer.prevTimeInPortal + (this.mc.thePlayer.timeInPortal - this.mc.thePlayer.prevTimeInPortal) * f) > 0.0f) {
            int n2 = 20;
            if (this.mc.thePlayer.isPotionActive(Potion.confusion)) {
                n2 = 7;
            }
            float \u26032 = 5.0f / (\u2603 * \u2603 + 5.0f) - \u2603 * 0.04f;
            \u26032 *= \u26032;
            GlStateManager.rotate(((float)this.rendererUpdateCount + f) * (float)n2, 0.0f, 1.0f, 1.0f);
            GlStateManager.scale(1.0f / \u26032, 1.0f, 1.0f);
            GlStateManager.rotate(-((float)this.rendererUpdateCount + f) * (float)n2, 0.0f, 1.0f, 1.0f);
        }
        this.orientCamera(f);
        if (this.debugView) {
            switch (this.debugViewDirection) {
                case 0: {
                    GlStateManager.rotate(90.0f, 0.0f, 1.0f, 0.0f);
                    break;
                }
                case 1: {
                    GlStateManager.rotate(180.0f, 0.0f, 1.0f, 0.0f);
                    break;
                }
                case 2: {
                    GlStateManager.rotate(-90.0f, 0.0f, 1.0f, 0.0f);
                    break;
                }
                case 3: {
                    GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
                    break;
                }
                case 4: {
                    GlStateManager.rotate(-90.0f, 1.0f, 0.0f, 0.0f);
                }
            }
        }
    }

    private void renderHand(float f, int n) {
        if (this.debugView) {
            return;
        }
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        float f2 = 0.07f;
        if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(-(n * 2 - 1)) * f2, 0.0f, 0.0f);
        }
        Project.gluPerspective((float)this.getFOVModifier(f, false), (float)((float)this.mc.displayWidth / (float)this.mc.displayHeight), (float)0.05f, (float)(this.farPlaneDistance * 2.0f));
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        if (this.mc.gameSettings.anaglyph) {
            GlStateManager.translate((float)(n * 2 - 1) * 0.1f, 0.0f, 0.0f);
        }
        GlStateManager.pushMatrix();
        this.hurtCameraEffect(f);
        if (this.mc.gameSettings.viewBobbing) {
            this.setupViewBobbing(f);
        }
        boolean bl = \u2603 = this.mc.getRenderViewEntity() instanceof EntityLivingBase && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
        if (!(this.mc.gameSettings.thirdPersonView != 0 || \u2603 || this.mc.gameSettings.hideGUI || this.mc.playerController.isSpectator())) {
            this.enableLightmap();
            this.itemRenderer.renderItemInFirstPerson(f);
            this.disableLightmap();
        }
        GlStateManager.popMatrix();
        if (this.mc.gameSettings.thirdPersonView == 0 && !\u2603) {
            this.itemRenderer.renderOverlays(f);
            this.hurtCameraEffect(f);
        }
        if (this.mc.gameSettings.viewBobbing) {
            this.setupViewBobbing(f);
        }
    }

    public void disableLightmap() {
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.disableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    public void enableLightmap() {
        GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        float f = 0.00390625f;
        GlStateManager.scale(f, f, f);
        GlStateManager.translate(8.0f, 8.0f, 8.0f);
        GlStateManager.matrixMode(5888);
        this.mc.getTextureManager().bindTexture(this.locationLightMap);
        GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
        GL11.glTexParameteri((int)3553, (int)10242, (int)10496);
        GL11.glTexParameteri((int)3553, (int)10243, (int)10496);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableTexture2D();
        GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
    }

    private void updateTorchFlicker() {
        this.torchFlickerDX = (float)((double)this.torchFlickerDX + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.torchFlickerDX = (float)((double)this.torchFlickerDX * 0.9);
        this.torchFlickerX += (this.torchFlickerDX - this.torchFlickerX) * 1.0f;
        this.lightmapUpdateNeeded = true;
    }

    private void updateLightmap(float f) {
        if (!this.lightmapUpdateNeeded) {
            return;
        }
        this.mc.mcProfiler.startSection("lightTex");
        WorldClient worldClient = this.mc.theWorld;
        if (worldClient == null) {
            return;
        }
        float \u26032 = worldClient.getSunBrightness(1.0f);
        float \u26033 = \u26032 * 0.95f + 0.05f;
        for (int i = 0; i < 256; ++i) {
            float f2 = worldClient.provider.getLightBrightnessTable()[i / 16] * \u26033;
            \u2603 = worldClient.provider.getLightBrightnessTable()[i % 16] * (this.torchFlickerX * 0.1f + 1.5f);
            if (worldClient.getLastLightningBolt() > 0) {
                f2 = worldClient.provider.getLightBrightnessTable()[i / 16];
            }
            \u2603 = f2 * (\u26032 * 0.65f + 0.35f);
            \u2603 = f2 * (\u26032 * 0.65f + 0.35f);
            \u2603 = f2;
            \u2603 = \u2603;
            \u2603 = \u2603 * ((\u2603 * 0.6f + 0.4f) * 0.6f + 0.4f);
            \u2603 = \u2603 * (\u2603 * \u2603 * 0.6f + 0.4f);
            \u2603 = \u2603 + \u2603;
            \u2603 = \u2603 + \u2603;
            \u2603 = \u2603 + \u2603;
            \u2603 = \u2603 * 0.96f + 0.03f;
            \u2603 = \u2603 * 0.96f + 0.03f;
            \u2603 = \u2603 * 0.96f + 0.03f;
            if (this.bossColorModifier > 0.0f) {
                \u2603 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * f;
                \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * 0.7f * \u2603;
                \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * 0.6f * \u2603;
                \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * 0.6f * \u2603;
            }
            if (worldClient.provider.getDimensionId() == 1) {
                \u2603 = 0.22f + \u2603 * 0.75f;
                \u2603 = 0.28f + \u2603 * 0.75f;
                \u2603 = 0.25f + \u2603 * 0.75f;
            }
            if (this.mc.thePlayer.isPotionActive(Potion.nightVision)) {
                \u2603 = this.getNightVisionBrightness(this.mc.thePlayer, f);
                \u2603 = 1.0f / \u2603;
                if (\u2603 > 1.0f / \u2603) {
                    \u2603 = 1.0f / \u2603;
                }
                if (\u2603 > 1.0f / \u2603) {
                    \u2603 = 1.0f / \u2603;
                }
                \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * \u2603 * \u2603;
                \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * \u2603 * \u2603;
                \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * \u2603 * \u2603;
            }
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            \u2603 = this.mc.gameSettings.gammaSetting;
            \u2603 = 1.0f - \u2603;
            \u2603 = 1.0f - \u2603;
            \u2603 = 1.0f - \u2603;
            \u2603 = 1.0f - \u2603 * \u2603 * \u2603 * \u2603;
            \u2603 = 1.0f - \u2603 * \u2603 * \u2603 * \u2603;
            \u2603 = 1.0f - \u2603 * \u2603 * \u2603 * \u2603;
            \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * \u2603;
            \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * \u2603;
            \u2603 = \u2603 * (1.0f - \u2603) + \u2603 * \u2603;
            \u2603 = \u2603 * 0.96f + 0.03f;
            \u2603 = \u2603 * 0.96f + 0.03f;
            \u2603 = \u2603 * 0.96f + 0.03f;
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            if (\u2603 > 1.0f) {
                \u2603 = 1.0f;
            }
            if (\u2603 < 0.0f) {
                \u2603 = 0.0f;
            }
            if (\u2603 < 0.0f) {
                \u2603 = 0.0f;
            }
            if (\u2603 < 0.0f) {
                \u2603 = 0.0f;
            }
            int \u26034 = 255;
            int \u26035 = (int)(\u2603 * 255.0f);
            int \u26036 = (int)(\u2603 * 255.0f);
            int \u26037 = (int)(\u2603 * 255.0f);
            this.lightmapColors[i] = \u26034 << 24 | \u26035 << 16 | \u26036 << 8 | \u26037;
        }
        this.lightmapTexture.updateDynamicTexture();
        this.lightmapUpdateNeeded = false;
        this.mc.mcProfiler.endSection();
    }

    private float getNightVisionBrightness(EntityLivingBase entityLivingBase, float f) {
        int n = entityLivingBase.getActivePotionEffect(Potion.nightVision).getDuration();
        if (n > 200) {
            return 1.0f;
        }
        return 0.7f + MathHelper.sin(((float)n - f) * (float)Math.PI * 0.2f) * 0.3f;
    }

    public void updateCameraAndRender(float f, long l) {
        int \u26032;
        boolean bl = Display.isActive();
        if (bl || !this.mc.gameSettings.pauseOnLostFocus || this.mc.gameSettings.touchscreen && Mouse.isButtonDown((int)1)) {
            this.prevFrameTime = Minecraft.getSystemTime();
        } else if (Minecraft.getSystemTime() - this.prevFrameTime > 500L) {
            this.mc.displayInGameMenu();
        }
        this.mc.mcProfiler.startSection("mouse");
        if (bl && Minecraft.isRunningOnMac && this.mc.inGameHasFocus && !Mouse.isInsideWindow()) {
            Mouse.setGrabbed((boolean)false);
            Mouse.setCursorPosition((int)(Display.getWidth() / 2), (int)(Display.getHeight() / 2));
            Mouse.setGrabbed((boolean)true);
        }
        if (this.mc.inGameHasFocus && bl) {
            this.mc.mouseHelper.mouseXYChange();
            float f2 = this.mc.gameSettings.mouseSensitivity * 0.6f + 0.2f;
            \u2603 = f2 * f2 * f2 * 8.0f;
            \u2603 = (float)this.mc.mouseHelper.deltaX * \u2603;
            \u2603 = (float)this.mc.mouseHelper.deltaY * \u2603;
            \u26032 = 1;
            if (this.mc.gameSettings.invertMouse) {
                \u26032 = -1;
            }
            if (this.mc.gameSettings.smoothCamera) {
                this.smoothCamYaw += \u2603;
                this.smoothCamPitch += \u2603;
                \u2603 = f - this.smoothCamPartialTicks;
                this.smoothCamPartialTicks = f;
                \u2603 = this.smoothCamFilterX * \u2603;
                \u2603 = this.smoothCamFilterY * \u2603;
                this.mc.thePlayer.setAngles(\u2603, \u2603 * (float)\u26032);
            } else {
                this.smoothCamYaw = 0.0f;
                this.smoothCamPitch = 0.0f;
                this.mc.thePlayer.setAngles(\u2603, \u2603 * (float)\u26032);
            }
        }
        this.mc.mcProfiler.endSection();
        if (this.mc.skipRenderWorld) {
            return;
        }
        anaglyphEnable = this.mc.gameSettings.anaglyph;
        final ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        int \u26033 = scaledResolution.getScaledWidth();
        int \u26034 = scaledResolution.getScaledHeight();
        final int \u26035 = Mouse.getX() * \u26033 / this.mc.displayWidth;
        \u26032 = \u26034 - Mouse.getY() * \u26034 / this.mc.displayHeight - 1;
        int \u26036 = this.mc.gameSettings.limitFramerate;
        if (this.mc.theWorld != null) {
            this.mc.mcProfiler.startSection("level");
            int n = Math.min(Minecraft.getDebugFPS(), \u26036);
            n = Math.max(n, 60);
            long \u26037 = System.nanoTime() - l;
            long \u26038 = Math.max((long)(1000000000 / n / 4) - \u26037, 0L);
            this.renderWorld(f, System.nanoTime() + \u26038);
            if (OpenGlHelper.shadersSupported) {
                this.mc.renderGlobal.renderEntityOutlineFramebuffer();
                if (this.theShaderGroup != null && this.useShader) {
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.loadIdentity();
                    this.theShaderGroup.loadShaderGroup(f);
                    GlStateManager.popMatrix();
                }
                this.mc.getFramebuffer().bindFramebuffer(true);
            }
            this.renderEndNanoTime = System.nanoTime();
            this.mc.mcProfiler.endStartSection("gui");
            if (!this.mc.gameSettings.hideGUI || this.mc.currentScreen != null) {
                GlStateManager.alphaFunc(516, 0.1f);
                this.mc.ingameGUI.renderGameOverlay(f);
            }
            this.mc.mcProfiler.endSection();
        } else {
            GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            this.setupOverlayRendering();
            this.renderEndNanoTime = System.nanoTime();
        }
        if (this.mc.currentScreen != null) {
            GlStateManager.clear(256);
            try {
                this.mc.currentScreen.drawScreen(\u26035, \u26032, f);
            }
            catch (Throwable \u26039) {
                CrashReport crashReport = CrashReport.makeCrashReport(\u26039, "Rendering screen");
                CrashReportCategory \u260310 = crashReport.makeCategory("Screen render details");
                \u260310.addCrashSectionCallable("Screen name", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return ((EntityRenderer)EntityRenderer.this).mc.currentScreen.getClass().getCanonicalName();
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                \u260310.addCrashSectionCallable("Mouse location", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", \u26035, \u26032, Mouse.getX(), Mouse.getY());
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                \u260310.addCrashSectionCallable("Screen size", new Callable<String>(){

                    @Override
                    public String call() throws Exception {
                        return String.format("Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d", scaledResolution.getScaledWidth(), scaledResolution.getScaledHeight(), ((EntityRenderer)EntityRenderer.this).mc.displayWidth, ((EntityRenderer)EntityRenderer.this).mc.displayHeight, scaledResolution.getScaleFactor());
                    }

                    @Override
                    public /* synthetic */ Object call() throws Exception {
                        return this.call();
                    }
                });
                throw new ReportedException(crashReport);
            }
        }
    }

    public void renderStreamIndicator(float f) {
        this.setupOverlayRendering();
        this.mc.ingameGUI.renderStreamIndicator(new ScaledResolution(this.mc));
    }

    private boolean isDrawBlockOutline() {
        boolean \u26033;
        if (!this.drawBlockOutline) {
            return false;
        }
        Entity entity = this.mc.getRenderViewEntity();
        boolean bl = \u26033 = entity instanceof EntityPlayer && !this.mc.gameSettings.hideGUI;
        if (\u26033 && !((EntityPlayer)entity).capabilities.allowEdit) {
            ItemStack itemStack = ((EntityPlayer)entity).getCurrentEquippedItem();
            if (this.mc.objectMouseOver != null && this.mc.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                BlockPos blockPos = this.mc.objectMouseOver.getBlockPos();
                Block \u26032 = this.mc.theWorld.getBlockState(blockPos).getBlock();
                \u26033 = this.mc.playerController.getCurrentGameType() == WorldSettings.GameType.SPECTATOR ? \u26032.hasTileEntity() && this.mc.theWorld.getTileEntity(blockPos) instanceof IInventory : itemStack != null && (itemStack.canDestroy(\u26032) || itemStack.canPlaceOn(\u26032));
            }
        }
        return \u26033;
    }

    private void renderWorldDirections(float f) {
        if (this.mc.gameSettings.showDebugInfo && !this.mc.gameSettings.hideGUI && !this.mc.thePlayer.hasReducedDebug() && !this.mc.gameSettings.reducedDebugInfo) {
            Entity entity = this.mc.getRenderViewEntity();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GL11.glLineWidth((float)1.0f);
            GlStateManager.disableTexture2D();
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            this.orientCamera(f);
            GlStateManager.translate(0.0f, entity.getEyeHeight(), 0.0f);
            RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB(0.0, 0.0, 0.0, 0.005, 1.0E-4, 1.0E-4), 255, 0, 0, 255);
            RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB(0.0, 0.0, 0.0, 1.0E-4, 1.0E-4, 0.005), 0, 0, 255, 255);
            RenderGlobal.drawOutlinedBoundingBox(new AxisAlignedBB(0.0, 0.0, 0.0, 1.0E-4, 0.0033, 1.0E-4), 0, 255, 0, 255);
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
        }
    }

    public void renderWorld(float f, long l) {
        this.updateLightmap(f);
        if (this.mc.getRenderViewEntity() == null) {
            this.mc.setRenderViewEntity(this.mc.thePlayer);
        }
        this.getMouseOver(f);
        GlStateManager.enableDepth();
        GlStateManager.enableAlpha();
        GlStateManager.alphaFunc(516, 0.5f);
        this.mc.mcProfiler.startSection("center");
        if (this.mc.gameSettings.anaglyph) {
            anaglyphField = 0;
            GlStateManager.colorMask(false, true, true, false);
            this.renderWorldPass(0, f, l);
            anaglyphField = 1;
            GlStateManager.colorMask(true, false, false, false);
            this.renderWorldPass(1, f, l);
            GlStateManager.colorMask(true, true, true, false);
        } else {
            this.renderWorldPass(2, f, l);
        }
        this.mc.mcProfiler.endSection();
    }

    private void renderWorldPass(int n, float f, long l) {
        EntityPlayer entityPlayer;
        RenderGlobal renderGlobal = this.mc.renderGlobal;
        EffectRenderer \u26032 = this.mc.effectRenderer;
        boolean \u26033 = this.isDrawBlockOutline();
        GlStateManager.enableCull();
        this.mc.mcProfiler.endStartSection("clear");
        GlStateManager.viewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
        this.updateFogColor(f);
        GlStateManager.clear(16640);
        this.mc.mcProfiler.endStartSection("camera");
        this.setupCameraTransform(f, n);
        ActiveRenderInfo.updateRenderInfo(this.mc.thePlayer, this.mc.gameSettings.thirdPersonView == 2);
        this.mc.mcProfiler.endStartSection("frustum");
        ClippingHelperImpl.getInstance();
        this.mc.mcProfiler.endStartSection("culling");
        Frustum \u26034 = new Frustum();
        Entity \u26035 = this.mc.getRenderViewEntity();
        double \u26036 = \u26035.lastTickPosX + (\u26035.posX - \u26035.lastTickPosX) * (double)f;
        double \u26037 = \u26035.lastTickPosY + (\u26035.posY - \u26035.lastTickPosY) * (double)f;
        double \u26038 = \u26035.lastTickPosZ + (\u26035.posZ - \u26035.lastTickPosZ) * (double)f;
        \u26034.setPosition(\u26036, \u26037, \u26038);
        if (this.mc.gameSettings.renderDistanceChunks >= 4) {
            this.setupFog(-1, f);
            this.mc.mcProfiler.endStartSection("sky");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective((float)this.getFOVModifier(f, true), (float)((float)this.mc.displayWidth / (float)this.mc.displayHeight), (float)0.05f, (float)(this.farPlaneDistance * 2.0f));
            GlStateManager.matrixMode(5888);
            renderGlobal.renderSky(f, n);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective((float)this.getFOVModifier(f, true), (float)((float)this.mc.displayWidth / (float)this.mc.displayHeight), (float)0.05f, (float)(this.farPlaneDistance * MathHelper.SQRT_2));
            GlStateManager.matrixMode(5888);
        }
        this.setupFog(0, f);
        GlStateManager.shadeModel(7425);
        if (\u26035.posY + (double)\u26035.getEyeHeight() < 128.0) {
            this.renderCloudsCheck(renderGlobal, f, n);
        }
        this.mc.mcProfiler.endStartSection("prepareterrain");
        this.setupFog(0, f);
        this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        RenderHelper.disableStandardItemLighting();
        this.mc.mcProfiler.endStartSection("terrain_setup");
        renderGlobal.setupTerrain(\u26035, f, \u26034, this.frameCount++, this.mc.thePlayer.isSpectator());
        if (n == 0 || n == 2) {
            this.mc.mcProfiler.endStartSection("updatechunks");
            this.mc.renderGlobal.updateChunks(l);
        }
        this.mc.mcProfiler.endStartSection("terrain");
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.disableAlpha();
        renderGlobal.renderBlockLayer(EnumWorldBlockLayer.SOLID, f, n, \u26035);
        GlStateManager.enableAlpha();
        renderGlobal.renderBlockLayer(EnumWorldBlockLayer.CUTOUT_MIPPED, f, n, \u26035);
        this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
        renderGlobal.renderBlockLayer(EnumWorldBlockLayer.CUTOUT, f, n, \u26035);
        this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
        GlStateManager.shadeModel(7424);
        GlStateManager.alphaFunc(516, 0.1f);
        if (!this.debugView) {
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            RenderHelper.enableStandardItemLighting();
            this.mc.mcProfiler.endStartSection("entities");
            renderGlobal.renderEntities(\u26035, \u26034, f);
            RenderHelper.disableStandardItemLighting();
            this.disableLightmap();
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            if (this.mc.objectMouseOver != null && \u26035.isInsideOfMaterial(Material.water) && \u26033) {
                entityPlayer = (EntityPlayer)\u26035;
                GlStateManager.disableAlpha();
                this.mc.mcProfiler.endStartSection("outline");
                renderGlobal.drawSelectionBox(entityPlayer, this.mc.objectMouseOver, 0, f);
                GlStateManager.enableAlpha();
            }
        }
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        if (\u26033 && this.mc.objectMouseOver != null && !\u26035.isInsideOfMaterial(Material.water)) {
            entityPlayer = (EntityPlayer)\u26035;
            GlStateManager.disableAlpha();
            this.mc.mcProfiler.endStartSection("outline");
            renderGlobal.drawSelectionBox(entityPlayer, this.mc.objectMouseOver, 0, f);
            GlStateManager.enableAlpha();
        }
        this.mc.mcProfiler.endStartSection("destroyProgress");
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
        this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).setBlurMipmap(false, false);
        renderGlobal.drawBlockDamageTexture(Tessellator.getInstance(), Tessellator.getInstance().getWorldRenderer(), \u26035, f);
        this.mc.getTextureManager().getTexture(TextureMap.locationBlocksTexture).restoreLastBlurMipmap();
        GlStateManager.disableBlend();
        if (!this.debugView) {
            this.enableLightmap();
            this.mc.mcProfiler.endStartSection("litParticles");
            \u26032.renderLitParticles(\u26035, f);
            RenderHelper.disableStandardItemLighting();
            this.setupFog(0, f);
            this.mc.mcProfiler.endStartSection("particles");
            \u26032.renderParticles(\u26035, f);
            this.disableLightmap();
        }
        GlStateManager.depthMask(false);
        GlStateManager.enableCull();
        this.mc.mcProfiler.endStartSection("weather");
        this.renderRainSnow(f);
        GlStateManager.depthMask(true);
        renderGlobal.renderWorldBorder(\u26035, f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.1f);
        this.setupFog(0, f);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
        GlStateManager.shadeModel(7425);
        this.mc.mcProfiler.endStartSection("translucent");
        renderGlobal.renderBlockLayer(EnumWorldBlockLayer.TRANSLUCENT, f, n, \u26035);
        GlStateManager.shadeModel(7424);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.disableFog();
        if (\u26035.posY + (double)\u26035.getEyeHeight() >= 128.0) {
            this.mc.mcProfiler.endStartSection("aboveClouds");
            this.renderCloudsCheck(renderGlobal, f, n);
        }
        this.mc.mcProfiler.endStartSection("hand");
        if (this.renderHand) {
            GlStateManager.clear(256);
            this.renderHand(f, n);
            this.renderWorldDirections(f);
        }
    }

    private void renderCloudsCheck(RenderGlobal renderGlobal, float f, int n) {
        if (this.mc.gameSettings.shouldRenderClouds() != 0) {
            this.mc.mcProfiler.endStartSection("clouds");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective((float)this.getFOVModifier(f, true), (float)((float)this.mc.displayWidth / (float)this.mc.displayHeight), (float)0.05f, (float)(this.farPlaneDistance * 4.0f));
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            this.setupFog(0, f);
            renderGlobal.renderClouds(f, n);
            GlStateManager.disableFog();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective((float)this.getFOVModifier(f, true), (float)((float)this.mc.displayWidth / (float)this.mc.displayHeight), (float)0.05f, (float)(this.farPlaneDistance * MathHelper.SQRT_2));
            GlStateManager.matrixMode(5888);
        }
    }

    private void addRainParticles() {
        float f = this.mc.theWorld.getRainStrength(1.0f);
        if (!this.mc.gameSettings.fancyGraphics) {
            f /= 2.0f;
        }
        if (f == 0.0f) {
            return;
        }
        this.random.setSeed((long)this.rendererUpdateCount * 312987231L);
        Entity \u26032 = this.mc.getRenderViewEntity();
        WorldClient \u26033 = this.mc.theWorld;
        BlockPos \u26034 = new BlockPos(\u26032);
        int \u26035 = 10;
        double \u26036 = 0.0;
        double \u26037 = 0.0;
        double \u26038 = 0.0;
        int \u26039 = 0;
        int \u260310 = (int)(100.0f * f * f);
        if (this.mc.gameSettings.particleSetting == 1) {
            \u260310 >>= 1;
        } else if (this.mc.gameSettings.particleSetting == 2) {
            \u260310 = 0;
        }
        for (int i = 0; i < \u260310; ++i) {
            BlockPos blockPos = \u26033.getPrecipitationHeight(\u26034.add(this.random.nextInt(\u26035) - this.random.nextInt(\u26035), 0, this.random.nextInt(\u26035) - this.random.nextInt(\u26035)));
            BiomeGenBase \u260311 = \u26033.getBiomeGenForCoords(blockPos);
            \u2603 = blockPos.down();
            Block \u260312 = \u26033.getBlockState(\u2603).getBlock();
            if (blockPos.getY() > \u26034.getY() + \u26035 || blockPos.getY() < \u26034.getY() - \u26035 || !\u260311.canRain() || !(\u260311.getFloatTemperature(blockPos) >= 0.15f)) continue;
            double \u260313 = this.random.nextDouble();
            double \u260314 = this.random.nextDouble();
            if (\u260312.getMaterial() == Material.lava) {
                this.mc.theWorld.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, (double)blockPos.getX() + \u260313, (double)((float)blockPos.getY() + 0.1f) - \u260312.getBlockBoundsMinY(), (double)blockPos.getZ() + \u260314, 0.0, 0.0, 0.0, new int[0]);
                continue;
            }
            if (\u260312.getMaterial() == Material.air) continue;
            \u260312.setBlockBoundsBasedOnState(\u26033, \u2603);
            if (this.random.nextInt(++\u26039) == 0) {
                \u26036 = (double)\u2603.getX() + \u260313;
                \u26037 = (double)((float)\u2603.getY() + 0.1f) + \u260312.getBlockBoundsMaxY() - 1.0;
                \u26038 = (double)\u2603.getZ() + \u260314;
            }
            this.mc.theWorld.spawnParticle(EnumParticleTypes.WATER_DROP, (double)\u2603.getX() + \u260313, (double)((float)\u2603.getY() + 0.1f) + \u260312.getBlockBoundsMaxY(), (double)\u2603.getZ() + \u260314, 0.0, 0.0, 0.0, new int[0]);
        }
        if (\u26039 > 0 && this.random.nextInt(3) < this.rainSoundCounter++) {
            this.rainSoundCounter = 0;
            if (\u26037 > (double)(\u26034.getY() + 1) && \u26033.getPrecipitationHeight(\u26034).getY() > MathHelper.floor_float(\u26034.getY())) {
                this.mc.theWorld.playSound(\u26036, \u26037, \u26038, "ambient.weather.rain", 0.1f, 0.5f, false);
            } else {
                this.mc.theWorld.playSound(\u26036, \u26037, \u26038, "ambient.weather.rain", 0.2f, 1.0f, false);
            }
        }
    }

    protected void renderRainSnow(float f) {
        \u2603 = this.mc.theWorld.getRainStrength(f);
        if (\u2603 <= 0.0f) {
            return;
        }
        this.enableLightmap();
        Entity entity = this.mc.getRenderViewEntity();
        WorldClient \u26032 = this.mc.theWorld;
        int \u26033 = MathHelper.floor_double(entity.posX);
        int \u26034 = MathHelper.floor_double(entity.posY);
        int \u26035 = MathHelper.floor_double(entity.posZ);
        Tessellator \u26036 = Tessellator.getInstance();
        WorldRenderer \u26037 = \u26036.getWorldRenderer();
        GlStateManager.disableCull();
        GL11.glNormal3f((float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.1f);
        double \u26038 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)f;
        double \u26039 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)f;
        double \u260310 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)f;
        int \u260311 = MathHelper.floor_double(\u26039);
        int \u260312 = 5;
        if (this.mc.gameSettings.fancyGraphics) {
            \u260312 = 10;
        }
        int \u260313 = -1;
        float \u260314 = (float)this.rendererUpdateCount + f;
        \u26037.setTranslation(-\u26038, -\u26039, -\u260310);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        BlockPos.MutableBlockPos \u260315 = new BlockPos.MutableBlockPos();
        for (int i = \u26035 - \u260312; i <= \u26035 + \u260312; ++i) {
            for (n = \u26033 - \u260312; n <= \u26033 + \u260312; ++n) {
                int n;
                \u2603 = (i - \u26035 + 16) * 32 + (n - \u26033 + 16);
                double d = (double)this.rainXCoords[\u2603] * 0.5;
                \u2603 = (double)this.rainYCoords[\u2603] * 0.5;
                \u260315.set(n, 0, i);
                BiomeGenBase \u260316 = \u26032.getBiomeGenForCoords(\u260315);
                if (!\u260316.canRain() && !\u260316.getEnableSnow()) continue;
                int \u260317 = \u26032.getPrecipitationHeight(\u260315).getY();
                int \u260318 = \u26034 - \u260312;
                int \u260319 = \u26034 + \u260312;
                if (\u260318 < \u260317) {
                    \u260318 = \u260317;
                }
                if (\u260319 < \u260317) {
                    \u260319 = \u260317;
                }
                if ((n2 = \u260317) < \u260311) {
                    int n2 = \u260311;
                }
                if (\u260318 == \u260319) continue;
                this.random.setSeed(n * n * 3121 + n * 45238971 ^ i * i * 418711 + i * 13761);
                \u260315.set(n, \u260318, i);
                float \u260320 = \u260316.getFloatTemperature(\u260315);
                if (\u26032.getWorldChunkManager().getTemperatureAtHeight(\u260320, \u260317) >= 0.15f) {
                    if (\u260313 != 0) {
                        if (\u260313 >= 0) {
                            \u26036.draw();
                        }
                        \u260313 = 0;
                        this.mc.getTextureManager().bindTexture(locationRainPng);
                        \u26037.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
                    }
                    double d2 = ((double)(this.rendererUpdateCount + n * n * 3121 + n * 45238971 + i * i * 418711 + i * 13761 & 0x1F) + (double)f) / 32.0 * (3.0 + this.random.nextDouble());
                    \u2603 = (double)((float)n + 0.5f) - entity.posX;
                    \u2603 = (double)((float)i + 0.5f) - entity.posZ;
                    float \u260321 = MathHelper.sqrt_double(\u2603 * \u2603 + \u2603 * \u2603) / (float)\u260312;
                    float \u260322 = ((1.0f - \u260321 * \u260321) * 0.5f + 0.5f) * \u2603;
                    \u260315.set(n, n2, i);
                    int \u260323 = \u26032.getCombinedLight(\u260315, 0);
                    int \u260324 = \u260323 >> 16 & 0xFFFF;
                    int \u260325 = \u260323 & 0xFFFF;
                    \u26037.pos((double)n - d + 0.5, \u260318, (double)i - \u2603 + 0.5).tex(0.0, (double)\u260318 * 0.25 + d2).color(1.0f, 1.0f, 1.0f, \u260322).lightmap(\u260324, \u260325).endVertex();
                    \u26037.pos((double)n + d + 0.5, \u260318, (double)i + \u2603 + 0.5).tex(1.0, (double)\u260318 * 0.25 + d2).color(1.0f, 1.0f, 1.0f, \u260322).lightmap(\u260324, \u260325).endVertex();
                    \u26037.pos((double)n + d + 0.5, \u260319, (double)i + \u2603 + 0.5).tex(1.0, (double)\u260319 * 0.25 + d2).color(1.0f, 1.0f, 1.0f, \u260322).lightmap(\u260324, \u260325).endVertex();
                    \u26037.pos((double)n - d + 0.5, \u260319, (double)i - \u2603 + 0.5).tex(0.0, (double)\u260319 * 0.25 + d2).color(1.0f, 1.0f, 1.0f, \u260322).lightmap(\u260324, \u260325).endVertex();
                    continue;
                }
                if (\u260313 != 1) {
                    if (\u260313 >= 0) {
                        \u26036.draw();
                    }
                    \u260313 = 1;
                    this.mc.getTextureManager().bindTexture(locationSnowPng);
                    \u26037.begin(7, DefaultVertexFormats.PARTICLE_POSITION_TEX_COLOR_LMAP);
                }
                d2 = ((float)(this.rendererUpdateCount & 0x1FF) + f) / 512.0f;
                \u2603 = this.random.nextDouble() + (double)\u260314 * 0.01 * (double)((float)this.random.nextGaussian());
                \u2603 = this.random.nextDouble() + (double)(\u260314 * (float)this.random.nextGaussian()) * 0.001;
                \u2603 = (double)((float)n + 0.5f) - entity.posX;
                \u2603 = (double)((float)i + 0.5f) - entity.posZ;
                float f2 = MathHelper.sqrt_double(\u2603 * \u2603 + \u2603 * \u2603) / (float)\u260312;
                \u2603 = ((1.0f - f2 * f2) * 0.3f + 0.5f) * \u2603;
                \u260315.set(n, n2, i);
                int \u260326 = (\u26032.getCombinedLight(\u260315, 0) * 3 + 0xF000F0) / 4;
                int \u260327 = \u260326 >> 16 & 0xFFFF;
                int \u260328 = \u260326 & 0xFFFF;
                \u26037.pos((double)n - d + 0.5, \u260318, (double)i - \u2603 + 0.5).tex(0.0 + \u2603, (double)\u260318 * 0.25 + d2 + \u2603).color(1.0f, 1.0f, 1.0f, \u2603).lightmap(\u260327, \u260328).endVertex();
                \u26037.pos((double)n + d + 0.5, \u260318, (double)i + \u2603 + 0.5).tex(1.0 + \u2603, (double)\u260318 * 0.25 + d2 + \u2603).color(1.0f, 1.0f, 1.0f, \u2603).lightmap(\u260327, \u260328).endVertex();
                \u26037.pos((double)n + d + 0.5, \u260319, (double)i + \u2603 + 0.5).tex(1.0 + \u2603, (double)\u260319 * 0.25 + d2 + \u2603).color(1.0f, 1.0f, 1.0f, \u2603).lightmap(\u260327, \u260328).endVertex();
                \u26037.pos((double)n - d + 0.5, \u260319, (double)i - \u2603 + 0.5).tex(0.0 + \u2603, (double)\u260319 * 0.25 + d2 + \u2603).color(1.0f, 1.0f, 1.0f, \u2603).lightmap(\u260327, \u260328).endVertex();
            }
        }
        if (\u260313 >= 0) {
            \u26036.draw();
        }
        \u26037.setTranslation(0.0, 0.0, 0.0);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.alphaFunc(516, 0.1f);
        this.disableLightmap();
    }

    public void setupOverlayRendering() {
        ScaledResolution scaledResolution = new ScaledResolution(this.mc);
        GlStateManager.clear(256);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, scaledResolution.getScaledWidth_double(), scaledResolution.getScaledHeight_double(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0f, 0.0f, -2000.0f);
    }

    private void updateFogColor(float f2) {
        float f2;
        float \u260310;
        Object \u26039;
        WorldClient worldClient = this.mc.theWorld;
        Entity \u26032 = this.mc.getRenderViewEntity();
        float \u26033 = 0.25f + 0.75f * (float)this.mc.gameSettings.renderDistanceChunks / 32.0f;
        \u26033 = 1.0f - (float)Math.pow(\u26033, 0.25);
        Vec3 \u26034 = worldClient.getSkyColor(this.mc.getRenderViewEntity(), f2);
        float \u26035 = (float)\u26034.xCoord;
        float \u26036 = (float)\u26034.yCoord;
        float \u26037 = (float)\u26034.zCoord;
        Vec3 \u26038 = worldClient.getFogColor(f2);
        this.fogColorRed = (float)\u26038.xCoord;
        this.fogColorGreen = (float)\u26038.yCoord;
        this.fogColorBlue = (float)\u26038.zCoord;
        if (this.mc.gameSettings.renderDistanceChunks >= 4) {
            double d = -1.0;
            \u26039 = MathHelper.sin(worldClient.getCelestialAngleRadians(f2)) > 0.0f ? new Vec3(d, 0.0, 0.0) : new Vec3(1.0, 0.0, 0.0);
            \u260310 = (float)\u26032.getLook(f2).dotProduct((Vec3)\u26039);
            if (\u260310 < 0.0f) {
                \u260310 = 0.0f;
            }
            if (\u260310 > 0.0f && (\u2603 = worldClient.provider.calcSunriseSunsetColors(worldClient.getCelestialAngle(f2), f2)) != null) {
                this.fogColorRed = this.fogColorRed * (1.0f - (\u260310 *= \u2603[3])) + \u2603[0] * \u260310;
                this.fogColorGreen = this.fogColorGreen * (1.0f - \u260310) + \u2603[1] * \u260310;
                this.fogColorBlue = this.fogColorBlue * (1.0f - \u260310) + \u2603[2] * \u260310;
            }
        }
        this.fogColorRed += (\u26035 - this.fogColorRed) * \u26033;
        this.fogColorGreen += (\u26036 - this.fogColorGreen) * \u26033;
        this.fogColorBlue += (\u26037 - this.fogColorBlue) * \u26033;
        float f3 = worldClient.getRainStrength(f2);
        if (f3 > 0.0f) {
            \u2603 = 1.0f - f3 * 0.5f;
            \u2603 = 1.0f - f3 * 0.4f;
            this.fogColorRed *= \u2603;
            this.fogColorGreen *= \u2603;
            this.fogColorBlue *= \u2603;
        }
        if ((\u2603 = worldClient.getThunderStrength(f2)) > 0.0f) {
            \u2603 = 1.0f - \u2603 * 0.5f;
            this.fogColorRed *= \u2603;
            this.fogColorGreen *= \u2603;
            this.fogColorBlue *= \u2603;
        }
        \u26039 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, \u26032, f2);
        if (this.cloudFog) {
            Vec3 vec3 = worldClient.getCloudColour(f2);
            this.fogColorRed = (float)vec3.xCoord;
            this.fogColorGreen = (float)vec3.yCoord;
            this.fogColorBlue = (float)vec3.zCoord;
        } else if (((Block)\u26039).getMaterial() == Material.water) {
            \u260310 = (float)EnchantmentHelper.getRespiration(\u26032) * 0.2f;
            if (\u26032 instanceof EntityLivingBase && ((EntityLivingBase)\u26032).isPotionActive(Potion.waterBreathing)) {
                \u260310 = \u260310 * 0.3f + 0.6f;
            }
            this.fogColorRed = 0.02f + \u260310;
            this.fogColorGreen = 0.02f + \u260310;
            this.fogColorBlue = 0.2f + \u260310;
        } else if (((Block)\u26039).getMaterial() == Material.lava) {
            this.fogColorRed = 0.6f;
            this.fogColorGreen = 0.1f;
            this.fogColorBlue = 0.0f;
        }
        \u2603 = this.fogColor2 + (this.fogColor1 - this.fogColor2) * f2;
        this.fogColorRed *= \u2603;
        this.fogColorGreen *= \u2603;
        this.fogColorBlue *= \u2603;
        double \u260311 = (\u26032.lastTickPosY + (\u26032.posY - \u26032.lastTickPosY) * (double)f2) * worldClient.provider.getVoidFogYFactor();
        if (\u26032 instanceof EntityLivingBase && ((EntityLivingBase)\u26032).isPotionActive(Potion.blindness)) {
            int n = ((EntityLivingBase)\u26032).getActivePotionEffect(Potion.blindness).getDuration();
            \u260311 = n < 20 ? (\u260311 *= (double)(1.0f - (float)n / 20.0f)) : 0.0;
        }
        if (\u260311 < 1.0) {
            if (\u260311 < 0.0) {
                \u260311 = 0.0;
            }
            \u260311 *= \u260311;
            this.fogColorRed = (float)((double)this.fogColorRed * \u260311);
            this.fogColorGreen = (float)((double)this.fogColorGreen * \u260311);
            this.fogColorBlue = (float)((double)this.fogColorBlue * \u260311);
        }
        if (this.bossColorModifier > 0.0f) {
            \u2603 = this.bossColorModifierPrev + (this.bossColorModifier - this.bossColorModifierPrev) * f2;
            this.fogColorRed = this.fogColorRed * (1.0f - \u2603) + this.fogColorRed * 0.7f * \u2603;
            this.fogColorGreen = this.fogColorGreen * (1.0f - \u2603) + this.fogColorGreen * 0.6f * \u2603;
            this.fogColorBlue = this.fogColorBlue * (1.0f - \u2603) + this.fogColorBlue * 0.6f * \u2603;
        }
        if (\u26032 instanceof EntityLivingBase && ((EntityLivingBase)\u26032).isPotionActive(Potion.nightVision)) {
            \u2603 = this.getNightVisionBrightness((EntityLivingBase)\u26032, f2);
            \u2603 = 1.0f / this.fogColorRed;
            if (\u2603 > 1.0f / this.fogColorGreen) {
                \u2603 = 1.0f / this.fogColorGreen;
            }
            if (\u2603 > 1.0f / this.fogColorBlue) {
                \u2603 = 1.0f / this.fogColorBlue;
            }
            this.fogColorRed = this.fogColorRed * (1.0f - \u2603) + this.fogColorRed * \u2603 * \u2603;
            this.fogColorGreen = this.fogColorGreen * (1.0f - \u2603) + this.fogColorGreen * \u2603 * \u2603;
            this.fogColorBlue = this.fogColorBlue * (1.0f - \u2603) + this.fogColorBlue * \u2603 * \u2603;
        }
        if (this.mc.gameSettings.anaglyph) {
            float f4 = (this.fogColorRed * 30.0f + this.fogColorGreen * 59.0f + this.fogColorBlue * 11.0f) / 100.0f;
            \u2603 = (this.fogColorRed * 30.0f + this.fogColorGreen * 70.0f) / 100.0f;
            \u2603 = (this.fogColorRed * 30.0f + this.fogColorBlue * 70.0f) / 100.0f;
            this.fogColorRed = f4;
            this.fogColorGreen = \u2603;
            this.fogColorBlue = \u2603;
        }
        GlStateManager.clearColor(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, 0.0f);
    }

    private void setupFog(int n, float f) {
        Entity entity = this.mc.getRenderViewEntity();
        boolean \u26032 = false;
        if (entity instanceof EntityPlayer) {
            \u26032 = ((EntityPlayer)entity).capabilities.isCreativeMode;
        }
        GL11.glFog((int)2918, (FloatBuffer)this.setFogColorBuffer(this.fogColorRed, this.fogColorGreen, this.fogColorBlue, 1.0f));
        GL11.glNormal3f((float)0.0f, (float)-1.0f, (float)0.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        Block \u26033 = ActiveRenderInfo.getBlockAtEntityViewpoint(this.mc.theWorld, entity, f);
        if (entity instanceof EntityLivingBase && ((EntityLivingBase)entity).isPotionActive(Potion.blindness)) {
            float f2 = 5.0f;
            int \u26034 = ((EntityLivingBase)entity).getActivePotionEffect(Potion.blindness).getDuration();
            if (\u26034 < 20) {
                f2 = 5.0f + (this.farPlaneDistance - 5.0f) * (1.0f - (float)\u26034 / 20.0f);
            }
            GlStateManager.setFog(9729);
            if (n == -1) {
                GlStateManager.setFogStart(0.0f);
                GlStateManager.setFogEnd(f2 * 0.8f);
            } else {
                GlStateManager.setFogStart(f2 * 0.25f);
                GlStateManager.setFogEnd(f2);
            }
            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GL11.glFogi((int)34138, (int)34139);
            }
        } else if (this.cloudFog) {
            GlStateManager.setFog(2048);
            GlStateManager.setFogDensity(0.1f);
        } else if (\u26033.getMaterial() == Material.water) {
            GlStateManager.setFog(2048);
            if (entity instanceof EntityLivingBase && ((EntityLivingBase)entity).isPotionActive(Potion.waterBreathing)) {
                GlStateManager.setFogDensity(0.01f);
            } else {
                GlStateManager.setFogDensity(0.1f - (float)EnchantmentHelper.getRespiration(entity) * 0.03f);
            }
        } else if (\u26033.getMaterial() == Material.lava) {
            GlStateManager.setFog(2048);
            GlStateManager.setFogDensity(2.0f);
        } else {
            \u2603 = this.farPlaneDistance;
            GlStateManager.setFog(9729);
            if (n == -1) {
                GlStateManager.setFogStart(0.0f);
                GlStateManager.setFogEnd(\u2603);
            } else {
                GlStateManager.setFogStart(\u2603 * 0.75f);
                GlStateManager.setFogEnd(\u2603);
            }
            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GL11.glFogi((int)34138, (int)34139);
            }
            if (this.mc.theWorld.provider.doesXZShowFog((int)entity.posX, (int)entity.posZ)) {
                GlStateManager.setFogStart(\u2603 * 0.05f);
                GlStateManager.setFogEnd(Math.min(\u2603, 192.0f) * 0.5f);
            }
        }
        GlStateManager.enableColorMaterial();
        GlStateManager.enableFog();
        GlStateManager.colorMaterial(1028, 4608);
    }

    private FloatBuffer setFogColorBuffer(float f, float f2, float f3, float f4) {
        this.fogColorBuffer.clear();
        this.fogColorBuffer.put(f).put(f2).put(f3).put(f4);
        this.fogColorBuffer.flip();
        return this.fogColorBuffer;
    }

    public MapItemRenderer getMapItemRenderer() {
        return this.theMapItemRenderer;
    }

    static {
        shaderResourceLocations = new ResourceLocation[]{new ResourceLocation("shaders/post/notch.json"), new ResourceLocation("shaders/post/fxaa.json"), new ResourceLocation("shaders/post/art.json"), new ResourceLocation("shaders/post/bumpy.json"), new ResourceLocation("shaders/post/blobs2.json"), new ResourceLocation("shaders/post/pencil.json"), new ResourceLocation("shaders/post/color_convolve.json"), new ResourceLocation("shaders/post/deconverge.json"), new ResourceLocation("shaders/post/flip.json"), new ResourceLocation("shaders/post/invert.json"), new ResourceLocation("shaders/post/ntsc.json"), new ResourceLocation("shaders/post/outline.json"), new ResourceLocation("shaders/post/phosphor.json"), new ResourceLocation("shaders/post/scan_pincushion.json"), new ResourceLocation("shaders/post/sobel.json"), new ResourceLocation("shaders/post/bits.json"), new ResourceLocation("shaders/post/desaturate.json"), new ResourceLocation("shaders/post/green.json"), new ResourceLocation("shaders/post/blur.json"), new ResourceLocation("shaders/post/wobble.json"), new ResourceLocation("shaders/post/blobs.json"), new ResourceLocation("shaders/post/antialias.json"), new ResourceLocation("shaders/post/creeper.json"), new ResourceLocation("shaders/post/spider.json")};
        shaderCount = shaderResourceLocations.length;
    }
}

