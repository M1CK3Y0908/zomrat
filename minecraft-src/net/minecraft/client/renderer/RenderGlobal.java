/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 *  com.google.gson.JsonSyntaxException
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.vector.Matrix4f
 *  org.lwjgl.util.vector.Vector3f
 *  org.lwjgl.util.vector.Vector4f
 */
package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.ChunkRenderContainer;
import net.minecraft.client.renderer.DestroyBlockProgress;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.RenderList;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.VboRenderList;
import net.minecraft.client.renderer.ViewFrustum;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.ListChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.client.renderer.chunk.VboChunkFactory;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.culling.ClippingHelperImpl;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemRecord;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ClassInheritanceMultiMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.Vec3i;
import net.minecraft.util.Vector3d;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

public class RenderGlobal
implements IWorldAccess,
IResourceManagerReloadListener {
    private static final Logger logger = LogManager.getLogger();
    private static final ResourceLocation locationMoonPhasesPng = new ResourceLocation("textures/environment/moon_phases.png");
    private static final ResourceLocation locationSunPng = new ResourceLocation("textures/environment/sun.png");
    private static final ResourceLocation locationCloudsPng = new ResourceLocation("textures/environment/clouds.png");
    private static final ResourceLocation locationEndSkyPng = new ResourceLocation("textures/environment/end_sky.png");
    private static final ResourceLocation locationForcefieldPng = new ResourceLocation("textures/misc/forcefield.png");
    private final Minecraft mc;
    private final TextureManager renderEngine;
    private final RenderManager renderManager;
    private WorldClient theWorld;
    private Set<RenderChunk> chunksToUpdate = Sets.newLinkedHashSet();
    private List<ContainerLocalRenderInformation> renderInfos = Lists.newArrayListWithCapacity((int)69696);
    private final Set<TileEntity> setTileEntities = Sets.newHashSet();
    private ViewFrustum viewFrustum;
    private int starGLCallList = -1;
    private int glSkyList = -1;
    private int glSkyList2 = -1;
    private VertexFormat vertexBufferFormat;
    private VertexBuffer starVBO;
    private VertexBuffer skyVBO;
    private VertexBuffer sky2VBO;
    private int cloudTickCounter;
    private final Map<Integer, DestroyBlockProgress> damagedBlocks = Maps.newHashMap();
    private final Map<BlockPos, ISound> mapSoundPositions = Maps.newHashMap();
    private final TextureAtlasSprite[] destroyBlockIcons = new TextureAtlasSprite[10];
    private Framebuffer entityOutlineFramebuffer;
    private ShaderGroup entityOutlineShader;
    private double frustumUpdatePosX = Double.MIN_VALUE;
    private double frustumUpdatePosY = Double.MIN_VALUE;
    private double frustumUpdatePosZ = Double.MIN_VALUE;
    private int frustumUpdatePosChunkX = Integer.MIN_VALUE;
    private int frustumUpdatePosChunkY = Integer.MIN_VALUE;
    private int frustumUpdatePosChunkZ = Integer.MIN_VALUE;
    private double lastViewEntityX = Double.MIN_VALUE;
    private double lastViewEntityY = Double.MIN_VALUE;
    private double lastViewEntityZ = Double.MIN_VALUE;
    private double lastViewEntityPitch = Double.MIN_VALUE;
    private double lastViewEntityYaw = Double.MIN_VALUE;
    private final ChunkRenderDispatcher renderDispatcher = new ChunkRenderDispatcher();
    private ChunkRenderContainer renderContainer;
    private int renderDistanceChunks = -1;
    private int renderEntitiesStartupCounter = 2;
    private int countEntitiesTotal;
    private int countEntitiesRendered;
    private int countEntitiesHidden;
    private boolean debugFixTerrainFrustum = false;
    private ClippingHelper debugFixedClippingHelper;
    private final Vector4f[] debugTerrainMatrix = new Vector4f[8];
    private final Vector3d debugTerrainFrustumPosition = new Vector3d();
    private boolean vboEnabled = false;
    IRenderChunkFactory renderChunkFactory;
    private double prevRenderSortX;
    private double prevRenderSortY;
    private double prevRenderSortZ;
    private boolean displayListEntitiesDirty = true;

    public RenderGlobal(Minecraft minecraft) {
        this.mc = minecraft;
        this.renderManager = minecraft.getRenderManager();
        this.renderEngine = minecraft.getTextureManager();
        this.renderEngine.bindTexture(locationForcefieldPng);
        GL11.glTexParameteri((int)3553, (int)10242, (int)10497);
        GL11.glTexParameteri((int)3553, (int)10243, (int)10497);
        GlStateManager.bindTexture(0);
        this.updateDestroyBlockIcons();
        this.vboEnabled = OpenGlHelper.useVbo();
        if (this.vboEnabled) {
            this.renderContainer = new VboRenderList();
            this.renderChunkFactory = new VboChunkFactory();
        } else {
            this.renderContainer = new RenderList();
            this.renderChunkFactory = new ListChunkFactory();
        }
        this.vertexBufferFormat = new VertexFormat();
        this.vertexBufferFormat.addElement(new VertexFormatElement(0, VertexFormatElement.EnumType.FLOAT, VertexFormatElement.EnumUsage.POSITION, 3));
        this.generateStars();
        this.generateSky();
        this.generateSky2();
    }

    @Override
    public void onResourceManagerReload(IResourceManager iResourceManager) {
        this.updateDestroyBlockIcons();
    }

    private void updateDestroyBlockIcons() {
        TextureMap textureMap = this.mc.getTextureMapBlocks();
        for (int i = 0; i < this.destroyBlockIcons.length; ++i) {
            this.destroyBlockIcons[i] = textureMap.getAtlasSprite("minecraft:blocks/destroy_stage_" + i);
        }
    }

    public void makeEntityOutlineShader() {
        if (OpenGlHelper.shadersSupported) {
            if (ShaderLinkHelper.getStaticShaderLinkHelper() == null) {
                ShaderLinkHelper.setNewStaticShaderLinkHelper();
            }
            ResourceLocation resourceLocation = new ResourceLocation("shaders/post/entity_outline.json");
            try {
                this.entityOutlineShader = new ShaderGroup(this.mc.getTextureManager(), this.mc.getResourceManager(), this.mc.getFramebuffer(), resourceLocation);
                this.entityOutlineShader.createBindFramebuffers(this.mc.displayWidth, this.mc.displayHeight);
                this.entityOutlineFramebuffer = this.entityOutlineShader.getFramebufferRaw("final");
            }
            catch (IOException \u26032) {
                logger.warn("Failed to load shader: " + resourceLocation, (Throwable)\u26032);
                this.entityOutlineShader = null;
                this.entityOutlineFramebuffer = null;
            }
            catch (JsonSyntaxException \u26033) {
                logger.warn("Failed to load shader: " + resourceLocation, (Throwable)\u26033);
                this.entityOutlineShader = null;
                this.entityOutlineFramebuffer = null;
            }
        } else {
            this.entityOutlineShader = null;
            this.entityOutlineFramebuffer = null;
        }
    }

    public void renderEntityOutlineFramebuffer() {
        if (this.isRenderEntityOutlines()) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 0, 1);
            this.entityOutlineFramebuffer.framebufferRenderExt(this.mc.displayWidth, this.mc.displayHeight, false);
            GlStateManager.disableBlend();
        }
    }

    protected boolean isRenderEntityOutlines() {
        return this.entityOutlineFramebuffer != null && this.entityOutlineShader != null && this.mc.thePlayer != null && this.mc.thePlayer.isSpectator() && this.mc.gameSettings.keyBindSpectatorOutlines.isKeyDown();
    }

    private void generateSky2() {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        if (this.sky2VBO != null) {
            this.sky2VBO.deleteGlBuffers();
        }
        if (this.glSkyList2 >= 0) {
            GLAllocation.deleteDisplayLists(this.glSkyList2);
            this.glSkyList2 = -1;
        }
        if (this.vboEnabled) {
            this.sky2VBO = new VertexBuffer(this.vertexBufferFormat);
            this.renderSky(\u26032, -16.0f, true);
            \u26032.finishDrawing();
            \u26032.reset();
            this.sky2VBO.bufferData(\u26032.getByteBuffer());
        } else {
            this.glSkyList2 = GLAllocation.generateDisplayLists(1);
            GL11.glNewList((int)this.glSkyList2, (int)4864);
            this.renderSky(\u26032, -16.0f, true);
            tessellator.draw();
            GL11.glEndList();
        }
    }

    private void generateSky() {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        if (this.skyVBO != null) {
            this.skyVBO.deleteGlBuffers();
        }
        if (this.glSkyList >= 0) {
            GLAllocation.deleteDisplayLists(this.glSkyList);
            this.glSkyList = -1;
        }
        if (this.vboEnabled) {
            this.skyVBO = new VertexBuffer(this.vertexBufferFormat);
            this.renderSky(\u26032, 16.0f, false);
            \u26032.finishDrawing();
            \u26032.reset();
            this.skyVBO.bufferData(\u26032.getByteBuffer());
        } else {
            this.glSkyList = GLAllocation.generateDisplayLists(1);
            GL11.glNewList((int)this.glSkyList, (int)4864);
            this.renderSky(\u26032, 16.0f, false);
            tessellator.draw();
            GL11.glEndList();
        }
    }

    private void renderSky(WorldRenderer worldRenderer, float f, boolean bl) {
        int n = 64;
        \u2603 = 6;
        worldRenderer.begin(7, DefaultVertexFormats.POSITION);
        for (\u2603 = -384; \u2603 <= 384; \u2603 += 64) {
            for (\u2603 = -384; \u2603 <= 384; \u2603 += 64) {
                float f2 = \u2603;
                \u2603 = \u2603 + 64;
                if (bl) {
                    \u2603 = \u2603;
                    f2 = \u2603 + 64;
                }
                worldRenderer.pos(f2, f, \u2603).endVertex();
                worldRenderer.pos(\u2603, f, \u2603).endVertex();
                worldRenderer.pos(\u2603, f, \u2603 + 64).endVertex();
                worldRenderer.pos(f2, f, \u2603 + 64).endVertex();
            }
        }
    }

    private void generateStars() {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        if (this.starVBO != null) {
            this.starVBO.deleteGlBuffers();
        }
        if (this.starGLCallList >= 0) {
            GLAllocation.deleteDisplayLists(this.starGLCallList);
            this.starGLCallList = -1;
        }
        if (this.vboEnabled) {
            this.starVBO = new VertexBuffer(this.vertexBufferFormat);
            this.renderStars(\u26032);
            \u26032.finishDrawing();
            \u26032.reset();
            this.starVBO.bufferData(\u26032.getByteBuffer());
        } else {
            this.starGLCallList = GLAllocation.generateDisplayLists(1);
            GlStateManager.pushMatrix();
            GL11.glNewList((int)this.starGLCallList, (int)4864);
            this.renderStars(\u26032);
            tessellator.draw();
            GL11.glEndList();
            GlStateManager.popMatrix();
        }
    }

    private void renderStars(WorldRenderer worldRenderer) {
        Random random = new Random(10842L);
        worldRenderer.begin(7, DefaultVertexFormats.POSITION);
        for (int i = 0; i < 1500; ++i) {
            double d = random.nextFloat() * 2.0f - 1.0f;
            \u2603 = random.nextFloat() * 2.0f - 1.0f;
            \u2603 = random.nextFloat() * 2.0f - 1.0f;
            \u2603 = 0.15f + random.nextFloat() * 0.1f;
            \u2603 = d * d + \u2603 * \u2603 + \u2603 * \u2603;
            if (!(\u2603 < 1.0) || !(\u2603 > 0.01)) continue;
            \u2603 = 1.0 / Math.sqrt(\u2603);
            \u2603 = (d *= \u2603) * 100.0;
            \u2603 = (\u2603 *= \u2603) * 100.0;
            \u2603 = (\u2603 *= \u2603) * 100.0;
            \u2603 = Math.atan2(d, \u2603);
            \u2603 = Math.sin(\u2603);
            \u2603 = Math.cos(\u2603);
            \u2603 = Math.atan2(Math.sqrt(d * d + \u2603 * \u2603), \u2603);
            \u2603 = Math.sin(\u2603);
            \u2603 = Math.cos(\u2603);
            \u2603 = random.nextDouble() * Math.PI * 2.0;
            \u2603 = Math.sin(\u2603);
            \u2603 = Math.cos(\u2603);
            for (int j = 0; j < 4; ++j) {
                double d2 = 0.0;
                \u2603 = (double)((j & 2) - 1) * \u2603;
                \u2603 = (double)((j + 1 & 2) - 1) * \u2603;
                \u2603 = 0.0;
                \u2603 = \u2603 * \u2603 - \u2603 * \u2603;
                \u2603 = \u2603 = \u2603 * \u2603 + \u2603 * \u2603;
                \u2603 = \u2603 * \u2603 + 0.0 * \u2603;
                \u2603 = 0.0 * \u2603 - \u2603 * \u2603;
                \u2603 = \u2603 * \u2603 - \u2603 * \u2603;
                \u2603 = \u2603;
                \u2603 = \u2603 * \u2603 + \u2603 * \u2603;
                worldRenderer.pos(\u2603 + \u2603, \u2603 + \u2603, \u2603 + \u2603).endVertex();
            }
        }
    }

    public void setWorldAndLoadRenderers(WorldClient worldClient) {
        if (this.theWorld != null) {
            this.theWorld.removeWorldAccess(this);
        }
        this.frustumUpdatePosX = Double.MIN_VALUE;
        this.frustumUpdatePosY = Double.MIN_VALUE;
        this.frustumUpdatePosZ = Double.MIN_VALUE;
        this.frustumUpdatePosChunkX = Integer.MIN_VALUE;
        this.frustumUpdatePosChunkY = Integer.MIN_VALUE;
        this.frustumUpdatePosChunkZ = Integer.MIN_VALUE;
        this.renderManager.set(worldClient);
        this.theWorld = worldClient;
        if (worldClient != null) {
            worldClient.addWorldAccess(this);
            this.loadRenderers();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void loadRenderers() {
        if (this.theWorld == null) {
            return;
        }
        this.displayListEntitiesDirty = true;
        Blocks.leaves.setGraphicsLevel(this.mc.gameSettings.fancyGraphics);
        Blocks.leaves2.setGraphicsLevel(this.mc.gameSettings.fancyGraphics);
        this.renderDistanceChunks = this.mc.gameSettings.renderDistanceChunks;
        boolean bl = this.vboEnabled;
        this.vboEnabled = OpenGlHelper.useVbo();
        if (bl && !this.vboEnabled) {
            this.renderContainer = new RenderList();
            this.renderChunkFactory = new ListChunkFactory();
        } else if (!bl && this.vboEnabled) {
            this.renderContainer = new VboRenderList();
            this.renderChunkFactory = new VboChunkFactory();
        }
        if (bl != this.vboEnabled) {
            this.generateStars();
            this.generateSky();
            this.generateSky2();
        }
        if (this.viewFrustum != null) {
            this.viewFrustum.deleteGlResources();
        }
        this.stopChunkUpdates();
        Set<TileEntity> set = this.setTileEntities;
        synchronized (set) {
            this.setTileEntities.clear();
        }
        this.viewFrustum = new ViewFrustum(this.theWorld, this.mc.gameSettings.renderDistanceChunks, this, this.renderChunkFactory);
        if (this.theWorld != null && (\u2603 = this.mc.getRenderViewEntity()) != null) {
            this.viewFrustum.updateChunkPositions(\u2603.posX, \u2603.posZ);
        }
        this.renderEntitiesStartupCounter = 2;
    }

    protected void stopChunkUpdates() {
        this.chunksToUpdate.clear();
        this.renderDispatcher.stopChunkUpdates();
    }

    public void createBindEntityOutlineFbs(int n, int n2) {
        if (!OpenGlHelper.shadersSupported) {
            return;
        }
        if (this.entityOutlineShader != null) {
            this.entityOutlineShader.createBindFramebuffers(n, n2);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void renderEntities(Entity entity, ICamera iCamera, float f) {
        if (this.renderEntitiesStartupCounter > 0) {
            --this.renderEntitiesStartupCounter;
            return;
        }
        double d = entity.prevPosX + (entity.posX - entity.prevPosX) * (double)f;
        double d2 = entity.prevPosY + (entity.posY - entity.prevPosY) * (double)f;
        \u2603 = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * (double)f;
        this.theWorld.theProfiler.startSection("prepare");
        TileEntityRendererDispatcher.instance.cacheActiveRenderInfo(this.theWorld, this.mc.getTextureManager(), this.mc.fontRendererObj, this.mc.getRenderViewEntity(), f);
        this.renderManager.cacheActiveRenderInfo(this.theWorld, this.mc.fontRendererObj, this.mc.getRenderViewEntity(), this.mc.pointedEntity, this.mc.gameSettings, f);
        this.countEntitiesTotal = 0;
        this.countEntitiesRendered = 0;
        this.countEntitiesHidden = 0;
        Entity \u26032 = this.mc.getRenderViewEntity();
        \u2603 = \u26032.lastTickPosX + (\u26032.posX - \u26032.lastTickPosX) * (double)f;
        \u2603 = \u26032.lastTickPosY + (\u26032.posY - \u26032.lastTickPosY) * (double)f;
        \u2603 = \u26032.lastTickPosZ + (\u26032.posZ - \u26032.lastTickPosZ) * (double)f;
        TileEntityRendererDispatcher.staticPlayerX = \u2603;
        TileEntityRendererDispatcher.staticPlayerY = \u2603;
        TileEntityRendererDispatcher.staticPlayerZ = \u2603;
        this.renderManager.setRenderPosition(\u2603, \u2603, \u2603);
        this.mc.entityRenderer.enableLightmap();
        this.theWorld.theProfiler.endStartSection("global");
        List<Entity> \u26033 = this.theWorld.getLoadedEntityList();
        this.countEntitiesTotal = \u26033.size();
        for (int n = 0; n < this.theWorld.weatherEffects.size(); ++n) {
            Entity entity2 = (Entity)this.theWorld.weatherEffects.get(n);
            ++this.countEntitiesRendered;
            if (!entity2.isInRangeToRender3d(d, d2, \u2603)) continue;
            this.renderManager.renderEntitySimple(entity2, f);
        }
        if (this.isRenderEntityOutlines()) {
            GlStateManager.depthFunc(519);
            GlStateManager.disableFog();
            this.entityOutlineFramebuffer.framebufferClear();
            this.entityOutlineFramebuffer.bindFramebuffer(false);
            this.theWorld.theProfiler.endStartSection("entityOutlines");
            RenderHelper.disableStandardItemLighting();
            this.renderManager.setRenderOutlines(true);
            for (int i = 0; i < \u26033.size(); ++i) {
                Entity entity3 = \u26033.get(i);
                boolean \u26034 = this.mc.getRenderViewEntity() instanceof EntityLivingBase && ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping();
                boolean bl = \u2603 = entity3.isInRangeToRender3d(d, d2, \u2603) && (entity3.ignoreFrustumCheck || iCamera.isBoundingBoxInFrustum(entity3.getEntityBoundingBox()) || entity3.riddenByEntity == this.mc.thePlayer) && entity3 instanceof EntityPlayer;
                if (entity3 == this.mc.getRenderViewEntity() && this.mc.gameSettings.thirdPersonView == 0 && !\u26034 || !\u2603) continue;
                this.renderManager.renderEntitySimple(entity3, f);
            }
            this.renderManager.setRenderOutlines(false);
            RenderHelper.enableStandardItemLighting();
            GlStateManager.depthMask(false);
            this.entityOutlineShader.loadShaderGroup(f);
            GlStateManager.enableLighting();
            GlStateManager.depthMask(true);
            this.mc.getFramebuffer().bindFramebuffer(false);
            GlStateManager.enableFog();
            GlStateManager.enableBlend();
            GlStateManager.enableColorMaterial();
            GlStateManager.depthFunc(515);
            GlStateManager.enableDepth();
            GlStateManager.enableAlpha();
        }
        this.theWorld.theProfiler.endStartSection("entities");
        for (ContainerLocalRenderInformation containerLocalRenderInformation : this.renderInfos) {
            Chunk chunk = this.theWorld.getChunkFromBlockCoords(containerLocalRenderInformation.renderChunk.getPosition());
            ClassInheritanceMultiMap<Entity> \u26035 = chunk.getEntityLists()[containerLocalRenderInformation.renderChunk.getPosition().getY() / 16];
            if (\u26035.isEmpty()) continue;
            for (Entity entity2 : \u26035) {
                boolean bl;
                boolean bl2 = bl = this.renderManager.shouldRender(entity2, iCamera, d, d2, \u2603) || entity2.riddenByEntity == this.mc.thePlayer;
                if (bl) {
                    boolean bl3 = \u2603 = this.mc.getRenderViewEntity() instanceof EntityLivingBase ? ((EntityLivingBase)this.mc.getRenderViewEntity()).isPlayerSleeping() : false;
                    if (entity2 == this.mc.getRenderViewEntity() && this.mc.gameSettings.thirdPersonView == 0 && !\u2603 || entity2.posY >= 0.0 && entity2.posY < 256.0 && !this.theWorld.isBlockLoaded(new BlockPos(entity2))) continue;
                    ++this.countEntitiesRendered;
                    this.renderManager.renderEntitySimple(entity2, f);
                }
                if (bl || !(entity2 instanceof EntityWitherSkull)) continue;
                this.mc.getRenderManager().renderWitherSkull(entity2, f);
            }
        }
        this.theWorld.theProfiler.endStartSection("blockentities");
        RenderHelper.enableStandardItemLighting();
        for (ContainerLocalRenderInformation containerLocalRenderInformation : this.renderInfos) {
            List<TileEntity> list = containerLocalRenderInformation.renderChunk.getCompiledChunk().getTileEntities();
            if (list.isEmpty()) continue;
            for (TileEntity tileEntity : list) {
                TileEntityRendererDispatcher.instance.renderTileEntity(tileEntity, f, -1);
            }
        }
        Iterator<DestroyBlockProgress> iterator = this.setTileEntities;
        synchronized (iterator) {
            for (TileEntity tileEntity : this.setTileEntities) {
                TileEntityRendererDispatcher.instance.renderTileEntity(tileEntity, f, -1);
            }
        }
        this.preRenderDamagedBlocks();
        for (DestroyBlockProgress destroyBlockProgress : this.damagedBlocks.values()) {
            BlockPos blockPos = destroyBlockProgress.getPosition();
            TileEntity \u26036 = this.theWorld.getTileEntity(blockPos);
            if (\u26036 instanceof TileEntityChest) {
                TileEntityChest tileEntityChest = (TileEntityChest)\u26036;
                if (tileEntityChest.adjacentChestXNeg != null) {
                    blockPos = blockPos.offset(EnumFacing.WEST);
                    \u26036 = this.theWorld.getTileEntity(blockPos);
                } else if (tileEntityChest.adjacentChestZNeg != null) {
                    blockPos = blockPos.offset(EnumFacing.NORTH);
                    \u26036 = this.theWorld.getTileEntity(blockPos);
                }
            }
            Block block = this.theWorld.getBlockState(blockPos).getBlock();
            if (\u26036 == null || !(block instanceof BlockChest) && !(block instanceof BlockEnderChest) && !(block instanceof BlockSign) && !(block instanceof BlockSkull)) continue;
            TileEntityRendererDispatcher.instance.renderTileEntity(\u26036, f, destroyBlockProgress.getPartialBlockDamage());
        }
        this.postRenderDamagedBlocks();
        this.mc.entityRenderer.disableLightmap();
        this.mc.mcProfiler.endSection();
    }

    public String getDebugInfoRenders() {
        int n;
        int n2 = this.viewFrustum.renderChunks.length;
        n = 0;
        for (ContainerLocalRenderInformation containerLocalRenderInformation : this.renderInfos) {
            CompiledChunk compiledChunk = containerLocalRenderInformation.renderChunk.compiledChunk;
            if (compiledChunk == CompiledChunk.DUMMY || compiledChunk.isEmpty()) continue;
            ++n;
        }
        return String.format("C: %d/%d %sD: %d, %s", n, n2, this.mc.renderChunksMany ? "(s) " : "", this.renderDistanceChunks, this.renderDispatcher.getDebugInfo());
    }

    public String getDebugInfoEntities() {
        return "E: " + this.countEntitiesRendered + "/" + this.countEntitiesTotal + ", B: " + this.countEntitiesHidden + ", I: " + (this.countEntitiesTotal - this.countEntitiesHidden - this.countEntitiesRendered);
    }

    public void setupTerrain(Entity entity, double d, ICamera object, int n, boolean bl3) {
        Collection<RenderChunk> collection;
        double d2;
        Object \u26032;
        if (this.mc.gameSettings.renderDistanceChunks != this.renderDistanceChunks) {
            this.loadRenderers();
        }
        this.theWorld.theProfiler.startSection("camera");
        double d3 = entity.posX - this.frustumUpdatePosX;
        \u2603 = entity.posY - this.frustumUpdatePosY;
        \u2603 = entity.posZ - this.frustumUpdatePosZ;
        if (this.frustumUpdatePosChunkX != entity.chunkCoordX || this.frustumUpdatePosChunkY != entity.chunkCoordY || this.frustumUpdatePosChunkZ != entity.chunkCoordZ || d3 * d3 + \u2603 * \u2603 + \u2603 * \u2603 > 16.0) {
            this.frustumUpdatePosX = entity.posX;
            this.frustumUpdatePosY = entity.posY;
            this.frustumUpdatePosZ = entity.posZ;
            this.frustumUpdatePosChunkX = entity.chunkCoordX;
            this.frustumUpdatePosChunkY = entity.chunkCoordY;
            this.frustumUpdatePosChunkZ = entity.chunkCoordZ;
            this.viewFrustum.updateChunkPositions(entity.posX, entity.posZ);
        }
        this.theWorld.theProfiler.endStartSection("renderlistcamera");
        d2 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * d;
        \u2603 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * d;
        \u2603 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * d;
        this.renderContainer.initialize(d2, \u2603, \u2603);
        this.theWorld.theProfiler.endStartSection("cull");
        if (this.debugFixedClippingHelper != null) {
            \u26032 = new Frustum(this.debugFixedClippingHelper);
            ((Frustum)\u26032).setPosition(this.debugTerrainFrustumPosition.x, this.debugTerrainFrustumPosition.y, this.debugTerrainFrustumPosition.z);
            object = \u26032;
        }
        this.mc.mcProfiler.endStartSection("culling");
        \u26032 = new BlockPos(d2, \u2603 + (double)entity.getEyeHeight(), \u2603);
        RenderChunk \u26033 = this.viewFrustum.getRenderChunk((BlockPos)\u26032);
        BlockPos \u26034 = new BlockPos(MathHelper.floor_double(d2 / 16.0) * 16, MathHelper.floor_double(\u2603 / 16.0) * 16, MathHelper.floor_double(\u2603 / 16.0) * 16);
        this.displayListEntitiesDirty = this.displayListEntitiesDirty || !this.chunksToUpdate.isEmpty() || entity.posX != this.lastViewEntityX || entity.posY != this.lastViewEntityY || entity.posZ != this.lastViewEntityZ || (double)entity.rotationPitch != this.lastViewEntityPitch || (double)entity.rotationYaw != this.lastViewEntityYaw;
        this.lastViewEntityX = entity.posX;
        this.lastViewEntityY = entity.posY;
        this.lastViewEntityZ = entity.posZ;
        this.lastViewEntityPitch = entity.rotationPitch;
        this.lastViewEntityYaw = entity.rotationYaw;
        boolean bl2 = \u2603 = this.debugFixedClippingHelper != null;
        if (!\u2603 && this.displayListEntitiesDirty) {
            Object \u260312;
            this.displayListEntitiesDirty = false;
            this.renderInfos = Lists.newArrayList();
            collection = Lists.newLinkedList();
            boolean \u26035 = this.mc.renderChunksMany;
            if (\u26033 == null) {
                int n2 = ((Vec3i)\u26032).getY() > 0 ? 248 : 8;
                for (\u2603 = -this.renderDistanceChunks; \u2603 <= this.renderDistanceChunks; ++\u2603) {
                    for (\u2603 = -this.renderDistanceChunks; \u2603 <= this.renderDistanceChunks; ++\u2603) {
                        \u260312 = this.viewFrustum.getRenderChunk(new BlockPos((\u2603 << 4) + 8, n2, (\u2603 << 4) + 8));
                        if (\u260312 == null || !object.isBoundingBoxInFrustum(((RenderChunk)\u260312).boundingBox)) continue;
                        ((RenderChunk)\u260312).setFrameIndex(n);
                        collection.add((RenderChunk)((Object)new ContainerLocalRenderInformation((RenderChunk)\u260312, null, 0)));
                    }
                }
            } else {
                boolean bl3;
                boolean \u26039 = false;
                ContainerLocalRenderInformation \u26036 = new ContainerLocalRenderInformation(\u26033, null, 0);
                Set<EnumFacing> \u26037 = this.getVisibleFacings((BlockPos)\u26032);
                if (\u26037.size() == 1) {
                    \u260312 = this.getViewVector(entity, d);
                    EnumFacing[] \u26038 = EnumFacing.getFacingFromVector(((Vector3f)\u260312).x, ((Vector3f)\u260312).y, ((Vector3f)\u260312).z).getOpposite();
                    \u26037.remove(\u26038);
                }
                if (\u26037.isEmpty()) {
                    \u26039 = true;
                }
                if (!\u26039 || bl3) {
                    if (bl3 && this.theWorld.getBlockState((BlockPos)\u26032).getBlock().isOpaqueCube()) {
                        \u26035 = false;
                    }
                    \u26033.setFrameIndex(n);
                    collection.add((RenderChunk)((Object)\u26036));
                } else {
                    this.renderInfos.add(\u26036);
                }
            }
            while (!collection.isEmpty()) {
                ContainerLocalRenderInformation containerLocalRenderInformation = (ContainerLocalRenderInformation)collection.poll();
                RenderChunk \u260310 = containerLocalRenderInformation.renderChunk;
                EnumFacing \u260311 = containerLocalRenderInformation.facing;
                \u260312 = \u260310.getPosition();
                this.renderInfos.add(containerLocalRenderInformation);
                for (EnumFacing enumFacing : EnumFacing.values()) {
                    RenderChunk renderChunk = this.getRenderChunkOffset(\u26034, \u260310, enumFacing);
                    if (\u26035 && containerLocalRenderInformation.setFacing.contains(enumFacing.getOpposite()) || \u26035 && \u260311 != null && !\u260310.getCompiledChunk().isVisible(\u260311.getOpposite(), enumFacing) || renderChunk == null || !renderChunk.setFrameIndex(n) || !object.isBoundingBoxInFrustum(renderChunk.boundingBox)) continue;
                    ContainerLocalRenderInformation \u260313 = new ContainerLocalRenderInformation(renderChunk, enumFacing, containerLocalRenderInformation.counter + 1);
                    \u260313.setFacing.addAll(containerLocalRenderInformation.setFacing);
                    \u260313.setFacing.add(enumFacing);
                    collection.add((RenderChunk)((Object)\u260313));
                }
            }
        }
        if (this.debugFixTerrainFrustum) {
            this.fixTerrainFrustum(d2, \u2603, \u2603);
            this.debugFixTerrainFrustum = false;
        }
        this.renderDispatcher.clearChunkUpdates();
        collection = this.chunksToUpdate;
        this.chunksToUpdate = Sets.newLinkedHashSet();
        for (ContainerLocalRenderInformation containerLocalRenderInformation : this.renderInfos) {
            RenderChunk renderChunk = containerLocalRenderInformation.renderChunk;
            if (!renderChunk.isNeedsUpdate() && !collection.contains(renderChunk)) continue;
            this.displayListEntitiesDirty = true;
            if (this.isPositionInRenderChunk(\u26034, containerLocalRenderInformation.renderChunk)) {
                this.mc.mcProfiler.startSection("build near");
                this.renderDispatcher.updateChunkNow(renderChunk);
                renderChunk.setNeedsUpdate(false);
                this.mc.mcProfiler.endSection();
                continue;
            }
            this.chunksToUpdate.add(renderChunk);
        }
        this.chunksToUpdate.addAll(collection);
        this.mc.mcProfiler.endSection();
    }

    private boolean isPositionInRenderChunk(BlockPos blockPos, RenderChunk renderChunk) {
        BlockPos blockPos2 = renderChunk.getPosition();
        if (MathHelper.abs_int(blockPos.getX() - blockPos2.getX()) > 16) {
            return false;
        }
        if (MathHelper.abs_int(blockPos.getY() - blockPos2.getY()) > 16) {
            return false;
        }
        return MathHelper.abs_int(blockPos.getZ() - blockPos2.getZ()) <= 16;
    }

    private Set<EnumFacing> getVisibleFacings(BlockPos blockPos) {
        VisGraph visGraph = new VisGraph();
        BlockPos \u26032 = new BlockPos(blockPos.getX() >> 4 << 4, blockPos.getY() >> 4 << 4, blockPos.getZ() >> 4 << 4);
        Chunk \u26033 = this.theWorld.getChunkFromBlockCoords(\u26032);
        for (BlockPos.MutableBlockPos mutableBlockPos : BlockPos.getAllInBoxMutable(\u26032, \u26032.add(15, 15, 15))) {
            if (!\u26033.getBlock(mutableBlockPos).isOpaqueCube()) continue;
            visGraph.func_178606_a(mutableBlockPos);
        }
        return visGraph.func_178609_b(blockPos);
    }

    private RenderChunk getRenderChunkOffset(BlockPos blockPos, RenderChunk renderChunk, EnumFacing enumFacing) {
        BlockPos blockPos2 = renderChunk.getBlockPosOffset16(enumFacing);
        if (MathHelper.abs_int(blockPos.getX() - blockPos2.getX()) > this.renderDistanceChunks * 16) {
            return null;
        }
        if (blockPos2.getY() < 0 || blockPos2.getY() >= 256) {
            return null;
        }
        if (MathHelper.abs_int(blockPos.getZ() - blockPos2.getZ()) > this.renderDistanceChunks * 16) {
            return null;
        }
        return this.viewFrustum.getRenderChunk(blockPos2);
    }

    private void fixTerrainFrustum(double d, double d2, double d3) {
        this.debugFixedClippingHelper = new ClippingHelperImpl();
        ((ClippingHelperImpl)this.debugFixedClippingHelper).init();
        net.minecraft.util.Matrix4f matrix4f = new net.minecraft.util.Matrix4f(this.debugFixedClippingHelper.modelviewMatrix);
        matrix4f.transpose();
        \u2603 = new net.minecraft.util.Matrix4f(this.debugFixedClippingHelper.projectionMatrix);
        \u2603.transpose();
        \u2603 = new net.minecraft.util.Matrix4f();
        net.minecraft.util.Matrix4f.mul((Matrix4f)\u2603, (Matrix4f)matrix4f, (Matrix4f)\u2603);
        \u2603.invert();
        this.debugTerrainFrustumPosition.x = d;
        this.debugTerrainFrustumPosition.y = d2;
        this.debugTerrainFrustumPosition.z = d3;
        this.debugTerrainMatrix[0] = new Vector4f(-1.0f, -1.0f, -1.0f, 1.0f);
        this.debugTerrainMatrix[1] = new Vector4f(1.0f, -1.0f, -1.0f, 1.0f);
        this.debugTerrainMatrix[2] = new Vector4f(1.0f, 1.0f, -1.0f, 1.0f);
        this.debugTerrainMatrix[3] = new Vector4f(-1.0f, 1.0f, -1.0f, 1.0f);
        this.debugTerrainMatrix[4] = new Vector4f(-1.0f, -1.0f, 1.0f, 1.0f);
        this.debugTerrainMatrix[5] = new Vector4f(1.0f, -1.0f, 1.0f, 1.0f);
        this.debugTerrainMatrix[6] = new Vector4f(1.0f, 1.0f, 1.0f, 1.0f);
        this.debugTerrainMatrix[7] = new Vector4f(-1.0f, 1.0f, 1.0f, 1.0f);
        for (int i = 0; i < 8; ++i) {
            net.minecraft.util.Matrix4f.transform((Matrix4f)\u2603, (Vector4f)this.debugTerrainMatrix[i], (Vector4f)this.debugTerrainMatrix[i]);
            this.debugTerrainMatrix[i].x /= this.debugTerrainMatrix[i].w;
            this.debugTerrainMatrix[i].y /= this.debugTerrainMatrix[i].w;
            this.debugTerrainMatrix[i].z /= this.debugTerrainMatrix[i].w;
            this.debugTerrainMatrix[i].w = 1.0f;
        }
    }

    protected Vector3f getViewVector(Entity entity, double d) {
        float f = (float)((double)entity.prevRotationPitch + (double)(entity.rotationPitch - entity.prevRotationPitch) * d);
        \u2603 = (float)((double)entity.prevRotationYaw + (double)(entity.rotationYaw - entity.prevRotationYaw) * d);
        if (Minecraft.getMinecraft().gameSettings.thirdPersonView == 2) {
            f += 180.0f;
        }
        \u2603 = MathHelper.cos(-\u2603 * ((float)Math.PI / 180) - (float)Math.PI);
        \u2603 = MathHelper.sin(-\u2603 * ((float)Math.PI / 180) - (float)Math.PI);
        \u2603 = -MathHelper.cos(-f * ((float)Math.PI / 180));
        \u2603 = MathHelper.sin(-f * ((float)Math.PI / 180));
        return new Vector3f(\u2603 * \u2603, \u2603, \u2603 * \u2603);
    }

    public int renderBlockLayer(EnumWorldBlockLayer enumWorldBlockLayer2, double d, int n, Entity entity) {
        EnumWorldBlockLayer enumWorldBlockLayer2;
        RenderHelper.disableStandardItemLighting();
        if (enumWorldBlockLayer2 == EnumWorldBlockLayer.TRANSLUCENT) {
            this.mc.mcProfiler.startSection("translucent_sort");
            double d2 = entity.posX - this.prevRenderSortX;
            \u2603 = entity.posY - this.prevRenderSortY;
            \u2603 = entity.posZ - this.prevRenderSortZ;
            if (d2 * d2 + \u2603 * \u2603 + \u2603 * \u2603 > 1.0) {
                this.prevRenderSortX = entity.posX;
                this.prevRenderSortY = entity.posY;
                this.prevRenderSortZ = entity.posZ;
                int n2 = 0;
                for (ContainerLocalRenderInformation containerLocalRenderInformation : this.renderInfos) {
                    if (!containerLocalRenderInformation.renderChunk.compiledChunk.isLayerStarted(enumWorldBlockLayer2) || n2++ >= 15) continue;
                    this.renderDispatcher.updateTransparencyLater(containerLocalRenderInformation.renderChunk);
                }
            }
            this.mc.mcProfiler.endSection();
        }
        this.mc.mcProfiler.startSection("filterempty");
        int n3 = 0;
        boolean \u26032 = enumWorldBlockLayer2 == EnumWorldBlockLayer.TRANSLUCENT;
        \u2603 = \u26032 ? this.renderInfos.size() - 1 : 0;
        \u2603 = \u26032 ? -1 : this.renderInfos.size();
        \u2603 = \u26032 ? -1 : 1;
        for (\u2603 = \u2603; \u2603 != \u2603; \u2603 += \u2603) {
            RenderChunk renderChunk = this.renderInfos.get((int)\u2603).renderChunk;
            if (renderChunk.getCompiledChunk().isLayerEmpty(enumWorldBlockLayer2)) continue;
            ++n3;
            this.renderContainer.addRenderChunk(renderChunk, enumWorldBlockLayer2);
        }
        this.mc.mcProfiler.endStartSection("render_" + (Object)((Object)enumWorldBlockLayer2));
        this.renderBlockLayer(enumWorldBlockLayer2);
        this.mc.mcProfiler.endSection();
        return n3;
    }

    private void renderBlockLayer(EnumWorldBlockLayer enumWorldBlockLayer) {
        this.mc.entityRenderer.enableLightmap();
        if (OpenGlHelper.useVbo()) {
            GL11.glEnableClientState((int)32884);
            OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
            GL11.glEnableClientState((int)32888);
            OpenGlHelper.setClientActiveTexture(OpenGlHelper.lightmapTexUnit);
            GL11.glEnableClientState((int)32888);
            OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
            GL11.glEnableClientState((int)32886);
        }
        this.renderContainer.renderChunkLayer(enumWorldBlockLayer);
        if (OpenGlHelper.useVbo()) {
            List<VertexFormatElement> list = DefaultVertexFormats.BLOCK.getElements();
            for (VertexFormatElement vertexFormatElement : list) {
                VertexFormatElement.EnumUsage enumUsage = vertexFormatElement.getUsage();
                int \u26032 = vertexFormatElement.getIndex();
                switch (enumUsage) {
                    case POSITION: {
                        GL11.glDisableClientState((int)32884);
                        break;
                    }
                    case UV: {
                        OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + \u26032);
                        GL11.glDisableClientState((int)32888);
                        OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                        break;
                    }
                    case COLOR: {
                        GL11.glDisableClientState((int)32886);
                        GlStateManager.resetColor();
                    }
                }
            }
        }
        this.mc.entityRenderer.disableLightmap();
    }

    private void cleanupDamagedBlocks(Iterator<DestroyBlockProgress> iterator) {
        while (iterator.hasNext()) {
            DestroyBlockProgress destroyBlockProgress = iterator.next();
            int \u26032 = destroyBlockProgress.getCreationCloudUpdateTick();
            if (this.cloudTickCounter - \u26032 <= 400) continue;
            iterator.remove();
        }
    }

    public void updateClouds() {
        ++this.cloudTickCounter;
        if (this.cloudTickCounter % 20 == 0) {
            this.cleanupDamagedBlocks(this.damagedBlocks.values().iterator());
        }
    }

    private void renderSkyEnd() {
        GlStateManager.disableFog();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.depthMask(false);
        this.renderEngine.bindTexture(locationEndSkyPng);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        for (int i = 0; i < 6; ++i) {
            GlStateManager.pushMatrix();
            if (i == 1) {
                GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
            }
            if (i == 2) {
                GlStateManager.rotate(-90.0f, 1.0f, 0.0f, 0.0f);
            }
            if (i == 3) {
                GlStateManager.rotate(180.0f, 1.0f, 0.0f, 0.0f);
            }
            if (i == 4) {
                GlStateManager.rotate(90.0f, 0.0f, 0.0f, 1.0f);
            }
            if (i == 5) {
                GlStateManager.rotate(-90.0f, 0.0f, 0.0f, 1.0f);
            }
            \u26032.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            \u26032.pos(-100.0, -100.0, -100.0).tex(0.0, 0.0).color(40, 40, 40, 255).endVertex();
            \u26032.pos(-100.0, -100.0, 100.0).tex(0.0, 16.0).color(40, 40, 40, 255).endVertex();
            \u26032.pos(100.0, -100.0, 100.0).tex(16.0, 16.0).color(40, 40, 40, 255).endVertex();
            \u26032.pos(100.0, -100.0, -100.0).tex(16.0, 0.0).color(40, 40, 40, 255).endVertex();
            tessellator.draw();
            GlStateManager.popMatrix();
        }
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
    }

    public void renderSky(float f2, int n) {
        float f2;
        int \u26039;
        int \u26037;
        if (this.mc.theWorld.provider.getDimensionId() == 1) {
            this.renderSkyEnd();
            return;
        }
        if (!this.mc.theWorld.provider.isSurfaceWorld()) {
            return;
        }
        GlStateManager.disableTexture2D();
        Vec3 vec3 = this.theWorld.getSkyColor(this.mc.getRenderViewEntity(), f2);
        float \u26032 = (float)vec3.xCoord;
        float \u26033 = (float)vec3.yCoord;
        float \u26034 = (float)vec3.zCoord;
        if (n != 2) {
            float f3 = (\u26032 * 30.0f + \u26033 * 59.0f + \u26034 * 11.0f) / 100.0f;
            \u2603 = (\u26032 * 30.0f + \u26033 * 70.0f) / 100.0f;
            \u2603 = (\u26032 * 30.0f + \u26034 * 70.0f) / 100.0f;
            \u26032 = f3;
            \u26033 = \u2603;
            \u26034 = \u2603;
        }
        GlStateManager.color(\u26032, \u26033, \u26034);
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26035 = tessellator.getWorldRenderer();
        GlStateManager.depthMask(false);
        GlStateManager.enableFog();
        GlStateManager.color(\u26032, \u26033, \u26034);
        if (this.vboEnabled) {
            this.skyVBO.bindBuffer();
            GL11.glEnableClientState((int)32884);
            GL11.glVertexPointer((int)3, (int)5126, (int)12, (long)0L);
            this.skyVBO.drawArrays(7);
            this.skyVBO.unbindBuffer();
            GL11.glDisableClientState((int)32884);
        } else {
            GlStateManager.callList(this.glSkyList);
        }
        GlStateManager.disableFog();
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        RenderHelper.disableStandardItemLighting();
        float[] \u26036 = this.theWorld.provider.calcSunriseSunsetColors(this.theWorld.getCelestialAngle(f2), f2);
        if (\u26036 != null) {
            GlStateManager.disableTexture2D();
            GlStateManager.shadeModel(7425);
            GlStateManager.pushMatrix();
            GlStateManager.rotate(90.0f, 1.0f, 0.0f, 0.0f);
            GlStateManager.rotate(MathHelper.sin(this.theWorld.getCelestialAngleRadians(f2)) < 0.0f ? 180.0f : 0.0f, 0.0f, 0.0f, 1.0f);
            GlStateManager.rotate(90.0f, 0.0f, 0.0f, 1.0f);
            float f4 = \u26036[0];
            \u2603 = \u26036[1];
            \u2603 = \u26036[2];
            if (n != 2) {
                \u2603 = (f4 * 30.0f + \u2603 * 59.0f + \u2603 * 11.0f) / 100.0f;
                \u2603 = (f4 * 30.0f + \u2603 * 70.0f) / 100.0f;
                f5 = (f4 * 30.0f + \u2603 * 70.0f) / 100.0f;
                f4 = \u2603;
                \u2603 = \u2603;
                \u2603 = f5;
            }
            \u26035.begin(6, DefaultVertexFormats.POSITION_COLOR);
            \u26035.pos(0.0, 100.0, 0.0).color(f4, \u2603, \u2603, \u26036[3]).endVertex();
            \u26037 = 16;
            for (\u26039 = 0; \u26039 <= 16; ++\u26039) {
                float f5 = (float)\u26039 * (float)Math.PI * 2.0f / 16.0f;
                \u2603 = MathHelper.sin(f5);
                \u2603 = MathHelper.cos(f5);
                \u26035.pos(\u2603 * 120.0f, \u2603 * 120.0f, -\u2603 * 40.0f * \u26036[3]).color(\u26036[0], \u26036[1], \u26036[2], 0.0f).endVertex();
            }
            tessellator.draw();
            GlStateManager.popMatrix();
            GlStateManager.shadeModel(7424);
        }
        GlStateManager.enableTexture2D();
        GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
        GlStateManager.pushMatrix();
        f4 = 1.0f - this.theWorld.getRainStrength(f2);
        GlStateManager.color(1.0f, 1.0f, 1.0f, f4);
        GlStateManager.rotate(-90.0f, 0.0f, 1.0f, 0.0f);
        GlStateManager.rotate(this.theWorld.getCelestialAngle(f2) * 360.0f, 1.0f, 0.0f, 0.0f);
        \u2603 = 30.0f;
        this.renderEngine.bindTexture(locationSunPng);
        \u26035.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26035.pos(-\u2603, 100.0, -\u2603).tex(0.0, 0.0).endVertex();
        \u26035.pos(\u2603, 100.0, -\u2603).tex(1.0, 0.0).endVertex();
        \u26035.pos(\u2603, 100.0, \u2603).tex(1.0, 1.0).endVertex();
        \u26035.pos(-\u2603, 100.0, \u2603).tex(0.0, 1.0).endVertex();
        tessellator.draw();
        \u2603 = 20.0f;
        this.renderEngine.bindTexture(locationMoonPhasesPng);
        int \u26038 = this.theWorld.getMoonPhase();
        \u26037 = \u26038 % 4;
        \u26039 = \u26038 / 4 % 2;
        f5 = (float)(\u26037 + 0) / 4.0f;
        \u2603 = (float)(\u26039 + 0) / 2.0f;
        \u2603 = (float)(\u26037 + 1) / 4.0f;
        \u2603 = (float)(\u26039 + 1) / 2.0f;
        \u26035.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26035.pos(-\u2603, -100.0, \u2603).tex(\u2603, \u2603).endVertex();
        \u26035.pos(\u2603, -100.0, \u2603).tex(f5, \u2603).endVertex();
        \u26035.pos(\u2603, -100.0, -\u2603).tex(f5, \u2603).endVertex();
        \u26035.pos(-\u2603, -100.0, -\u2603).tex(\u2603, \u2603).endVertex();
        tessellator.draw();
        GlStateManager.disableTexture2D();
        \u2603 = this.theWorld.getStarBrightness(f2) * f4;
        if (\u2603 > 0.0f) {
            GlStateManager.color(\u2603, \u2603, \u2603, \u2603);
            if (this.vboEnabled) {
                this.starVBO.bindBuffer();
                GL11.glEnableClientState((int)32884);
                GL11.glVertexPointer((int)3, (int)5126, (int)12, (long)0L);
                this.starVBO.drawArrays(7);
                this.starVBO.unbindBuffer();
                GL11.glDisableClientState((int)32884);
            } else {
                GlStateManager.callList(this.starGLCallList);
            }
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableFog();
        GlStateManager.popMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.color(0.0f, 0.0f, 0.0f);
        double \u260310 = this.mc.thePlayer.getPositionEyes((float)f2).yCoord - this.theWorld.getHorizon();
        if (\u260310 < 0.0) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0f, 12.0f, 0.0f);
            if (this.vboEnabled) {
                this.sky2VBO.bindBuffer();
                GL11.glEnableClientState((int)32884);
                GL11.glVertexPointer((int)3, (int)5126, (int)12, (long)0L);
                this.sky2VBO.drawArrays(7);
                this.sky2VBO.unbindBuffer();
                GL11.glDisableClientState((int)32884);
            } else {
                GlStateManager.callList(this.glSkyList2);
            }
            GlStateManager.popMatrix();
            \u2603 = 1.0f;
            \u2603 = -((float)(\u260310 + 65.0));
            \u2603 = -1.0f;
            f5 = \u2603;
            \u26035.begin(7, DefaultVertexFormats.POSITION_COLOR);
            \u26035.pos(-1.0, f5, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, f5, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, f5, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, f5, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, f5, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, f5, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, f5, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, f5, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(-1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, -1.0, 1.0).color(0, 0, 0, 255).endVertex();
            \u26035.pos(1.0, -1.0, -1.0).color(0, 0, 0, 255).endVertex();
            tessellator.draw();
        }
        if (this.theWorld.provider.isSkyColored()) {
            GlStateManager.color(\u26032 * 0.2f + 0.04f, \u26033 * 0.2f + 0.04f, \u26034 * 0.6f + 0.1f);
        } else {
            GlStateManager.color(\u26032, \u26033, \u26034);
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0f, -((float)(\u260310 - 16.0)), 0.0f);
        GlStateManager.callList(this.glSkyList2);
        GlStateManager.popMatrix();
        GlStateManager.enableTexture2D();
        GlStateManager.depthMask(true);
    }

    public void renderClouds(float f, int n) {
        if (!this.mc.theWorld.provider.isSurfaceWorld()) {
            return;
        }
        if (this.mc.gameSettings.shouldRenderClouds() == 2) {
            this.renderCloudsFancy(f, n);
            return;
        }
        GlStateManager.disableCull();
        float f2 = (float)(this.mc.getRenderViewEntity().lastTickPosY + (this.mc.getRenderViewEntity().posY - this.mc.getRenderViewEntity().lastTickPosY) * (double)f);
        int \u26032 = 32;
        int \u26033 = 8;
        Tessellator \u26034 = Tessellator.getInstance();
        WorldRenderer \u26035 = \u26034.getWorldRenderer();
        this.renderEngine.bindTexture(locationCloudsPng);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        Vec3 \u26036 = this.theWorld.getCloudColour(f);
        \u2603 = (float)\u26036.xCoord;
        \u2603 = (float)\u26036.yCoord;
        \u2603 = (float)\u26036.zCoord;
        if (n != 2) {
            \u2603 = (\u2603 * 30.0f + \u2603 * 59.0f + \u2603 * 11.0f) / 100.0f;
            \u2603 = (\u2603 * 30.0f + \u2603 * 70.0f) / 100.0f;
            \u2603 = (\u2603 * 30.0f + \u2603 * 70.0f) / 100.0f;
            \u2603 = \u2603;
            \u2603 = \u2603;
            \u2603 = \u2603;
        }
        \u2603 = 4.8828125E-4f;
        double \u26037 = (float)this.cloudTickCounter + f;
        double \u26038 = this.mc.getRenderViewEntity().prevPosX + (this.mc.getRenderViewEntity().posX - this.mc.getRenderViewEntity().prevPosX) * (double)f + \u26037 * (double)0.03f;
        double \u26039 = this.mc.getRenderViewEntity().prevPosZ + (this.mc.getRenderViewEntity().posZ - this.mc.getRenderViewEntity().prevPosZ) * (double)f;
        int \u260310 = MathHelper.floor_double(\u26038 / 2048.0);
        int \u260311 = MathHelper.floor_double(\u26039 / 2048.0);
        \u2603 = this.theWorld.provider.getCloudHeight() - f2 + 0.33f;
        \u2603 = (float)((\u26038 -= (double)(\u260310 * 2048)) * 4.8828125E-4);
        \u2603 = (float)((\u26039 -= (double)(\u260311 * 2048)) * 4.8828125E-4);
        \u26035.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
        for (int i = -256; i < 256; i += 32) {
            for (\u2603 = -256; \u2603 < 256; \u2603 += 32) {
                \u26035.pos(i + 0, \u2603, \u2603 + 32).tex((float)(i + 0) * 4.8828125E-4f + \u2603, (float)(\u2603 + 32) * 4.8828125E-4f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).endVertex();
                \u26035.pos(i + 32, \u2603, \u2603 + 32).tex((float)(i + 32) * 4.8828125E-4f + \u2603, (float)(\u2603 + 32) * 4.8828125E-4f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).endVertex();
                \u26035.pos(i + 32, \u2603, \u2603 + 0).tex((float)(i + 32) * 4.8828125E-4f + \u2603, (float)(\u2603 + 0) * 4.8828125E-4f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).endVertex();
                \u26035.pos(i + 0, \u2603, \u2603 + 0).tex((float)(i + 0) * 4.8828125E-4f + \u2603, (float)(\u2603 + 0) * 4.8828125E-4f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).endVertex();
            }
        }
        \u26034.draw();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
    }

    public boolean hasCloudFog(double d, double d2, double d3, float f) {
        return false;
    }

    private void renderCloudsFancy(float f, int n) {
        GlStateManager.disableCull();
        float f2 = (float)(this.mc.getRenderViewEntity().lastTickPosY + (this.mc.getRenderViewEntity().posY - this.mc.getRenderViewEntity().lastTickPosY) * (double)f);
        Tessellator \u26032 = Tessellator.getInstance();
        WorldRenderer \u26033 = \u26032.getWorldRenderer();
        \u2603 = 12.0f;
        \u2603 = 4.0f;
        double \u26034 = (float)this.cloudTickCounter + f;
        double \u26035 = (this.mc.getRenderViewEntity().prevPosX + (this.mc.getRenderViewEntity().posX - this.mc.getRenderViewEntity().prevPosX) * (double)f + \u26034 * (double)0.03f) / 12.0;
        double \u26036 = (this.mc.getRenderViewEntity().prevPosZ + (this.mc.getRenderViewEntity().posZ - this.mc.getRenderViewEntity().prevPosZ) * (double)f) / 12.0 + (double)0.33f;
        \u2603 = this.theWorld.provider.getCloudHeight() - f2 + 0.33f;
        int \u26037 = MathHelper.floor_double(\u26035 / 2048.0);
        int \u26038 = MathHelper.floor_double(\u26036 / 2048.0);
        \u26035 -= (double)(\u26037 * 2048);
        \u26036 -= (double)(\u26038 * 2048);
        this.renderEngine.bindTexture(locationCloudsPng);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        Vec3 \u26039 = this.theWorld.getCloudColour(f);
        \u2603 = (float)\u26039.xCoord;
        \u2603 = (float)\u26039.yCoord;
        \u2603 = (float)\u26039.zCoord;
        if (n != 2) {
            \u2603 = (\u2603 * 30.0f + \u2603 * 59.0f + \u2603 * 11.0f) / 100.0f;
            \u2603 = (\u2603 * 30.0f + \u2603 * 70.0f) / 100.0f;
            \u2603 = (\u2603 * 30.0f + \u2603 * 70.0f) / 100.0f;
            \u2603 = \u2603;
            \u2603 = \u2603;
            \u2603 = \u2603;
        }
        \u2603 = \u2603 * 0.9f;
        \u2603 = \u2603 * 0.9f;
        \u2603 = \u2603 * 0.9f;
        \u2603 = \u2603 * 0.7f;
        \u2603 = \u2603 * 0.7f;
        \u2603 = \u2603 * 0.7f;
        \u2603 = \u2603 * 0.8f;
        \u2603 = \u2603 * 0.8f;
        \u2603 = \u2603 * 0.8f;
        \u2603 = 0.00390625f;
        \u2603 = (float)MathHelper.floor_double(\u26035) * 0.00390625f;
        \u2603 = (float)MathHelper.floor_double(\u26036) * 0.00390625f;
        \u2603 = (float)(\u26035 - (double)MathHelper.floor_double(\u26035));
        \u2603 = (float)(\u26036 - (double)MathHelper.floor_double(\u26036));
        int \u260310 = 8;
        int \u260311 = 4;
        \u2603 = 9.765625E-4f;
        GlStateManager.scale(12.0f, 1.0f, 12.0f);
        for (int i = 0; i < 2; ++i) {
            if (i == 0) {
                GlStateManager.colorMask(false, false, false, false);
            } else {
                switch (n) {
                    case 0: {
                        GlStateManager.colorMask(false, true, true, true);
                        break;
                    }
                    case 1: {
                        GlStateManager.colorMask(true, false, false, true);
                        break;
                    }
                    case 2: {
                        GlStateManager.colorMask(true, true, true, true);
                    }
                }
            }
            for (n2 = -3; n2 <= 4; ++n2) {
                for (\u2603 = -3; \u2603 <= 4; ++\u2603) {
                    int n2;
                    \u26033.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR_NORMAL);
                    float f3 = n2 * 8;
                    \u2603 = \u2603 * 8;
                    \u2603 = f3 - \u2603;
                    \u2603 = \u2603 - \u2603;
                    if (\u2603 > -5.0f) {
                        \u26033.pos(\u2603 + 0.0f, \u2603 + 0.0f, \u2603 + 8.0f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, -1.0f, 0.0f).endVertex();
                        \u26033.pos(\u2603 + 8.0f, \u2603 + 0.0f, \u2603 + 8.0f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, -1.0f, 0.0f).endVertex();
                        \u26033.pos(\u2603 + 8.0f, \u2603 + 0.0f, \u2603 + 0.0f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, -1.0f, 0.0f).endVertex();
                        \u26033.pos(\u2603 + 0.0f, \u2603 + 0.0f, \u2603 + 0.0f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, -1.0f, 0.0f).endVertex();
                    }
                    if (\u2603 <= 5.0f) {
                        \u26033.pos(\u2603 + 0.0f, \u2603 + 4.0f - 9.765625E-4f, \u2603 + 8.0f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 1.0f, 0.0f).endVertex();
                        \u26033.pos(\u2603 + 8.0f, \u2603 + 4.0f - 9.765625E-4f, \u2603 + 8.0f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 1.0f, 0.0f).endVertex();
                        \u26033.pos(\u2603 + 8.0f, \u2603 + 4.0f - 9.765625E-4f, \u2603 + 0.0f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 1.0f, 0.0f).endVertex();
                        \u26033.pos(\u2603 + 0.0f, \u2603 + 4.0f - 9.765625E-4f, \u2603 + 0.0f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 1.0f, 0.0f).endVertex();
                    }
                    if (n2 > -1) {
                        for (int j = 0; j < 8; ++j) {
                            \u26033.pos(\u2603 + (float)j + 0.0f, \u2603 + 0.0f, \u2603 + 8.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(-1.0f, 0.0f, 0.0f).endVertex();
                            \u26033.pos(\u2603 + (float)j + 0.0f, \u2603 + 4.0f, \u2603 + 8.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(-1.0f, 0.0f, 0.0f).endVertex();
                            \u26033.pos(\u2603 + (float)j + 0.0f, \u2603 + 4.0f, \u2603 + 0.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(-1.0f, 0.0f, 0.0f).endVertex();
                            \u26033.pos(\u2603 + (float)j + 0.0f, \u2603 + 0.0f, \u2603 + 0.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(-1.0f, 0.0f, 0.0f).endVertex();
                        }
                    }
                    if (n2 <= 1) {
                        for (j = 0; j < 8; ++j) {
                            \u26033.pos(\u2603 + (float)j + 1.0f - 9.765625E-4f, \u2603 + 0.0f, \u2603 + 8.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(1.0f, 0.0f, 0.0f).endVertex();
                            \u26033.pos(\u2603 + (float)j + 1.0f - 9.765625E-4f, \u2603 + 4.0f, \u2603 + 8.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 8.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(1.0f, 0.0f, 0.0f).endVertex();
                            \u26033.pos(\u2603 + (float)j + 1.0f - 9.765625E-4f, \u2603 + 4.0f, \u2603 + 0.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(1.0f, 0.0f, 0.0f).endVertex();
                            \u26033.pos(\u2603 + (float)j + 1.0f - 9.765625E-4f, \u2603 + 0.0f, \u2603 + 0.0f).tex((f3 + (float)j + 0.5f) * 0.00390625f + \u2603, (\u2603 + 0.0f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(1.0f, 0.0f, 0.0f).endVertex();
                        }
                    }
                    if (\u2603 > -1) {
                        for (j = 0; j < 8; ++j) {
                            \u26033.pos(\u2603 + 0.0f, \u2603 + 4.0f, \u2603 + (float)j + 0.0f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, -1.0f).endVertex();
                            \u26033.pos(\u2603 + 8.0f, \u2603 + 4.0f, \u2603 + (float)j + 0.0f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, -1.0f).endVertex();
                            \u26033.pos(\u2603 + 8.0f, \u2603 + 0.0f, \u2603 + (float)j + 0.0f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, -1.0f).endVertex();
                            \u26033.pos(\u2603 + 0.0f, \u2603 + 0.0f, \u2603 + (float)j + 0.0f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, -1.0f).endVertex();
                        }
                    }
                    if (\u2603 <= 1) {
                        for (j = 0; j < 8; ++j) {
                            \u26033.pos(\u2603 + 0.0f, \u2603 + 4.0f, \u2603 + (float)j + 1.0f - 9.765625E-4f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, 1.0f).endVertex();
                            \u26033.pos(\u2603 + 8.0f, \u2603 + 4.0f, \u2603 + (float)j + 1.0f - 9.765625E-4f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, 1.0f).endVertex();
                            \u26033.pos(\u2603 + 8.0f, \u2603 + 0.0f, \u2603 + (float)j + 1.0f - 9.765625E-4f).tex((f3 + 8.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, 1.0f).endVertex();
                            \u26033.pos(\u2603 + 0.0f, \u2603 + 0.0f, \u2603 + (float)j + 1.0f - 9.765625E-4f).tex((f3 + 0.0f) * 0.00390625f + \u2603, (\u2603 + (float)j + 0.5f) * 0.00390625f + \u2603).color(\u2603, \u2603, \u2603, 0.8f).normal(0.0f, 0.0f, 1.0f).endVertex();
                        }
                    }
                    \u26032.draw();
                }
            }
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
    }

    public void updateChunks(long l) {
        this.displayListEntitiesDirty |= this.renderDispatcher.runChunkUploads(l);
        if (!this.chunksToUpdate.isEmpty()) {
            Iterator<RenderChunk> iterator = this.chunksToUpdate.iterator();
            while (iterator.hasNext() && this.renderDispatcher.updateChunkLater(\u2603 = iterator.next())) {
                \u2603.setNeedsUpdate(false);
                iterator.remove();
                long l2 = l - System.nanoTime();
                if (l2 >= 0L) continue;
                break;
            }
        }
    }

    public void renderWorldBorder(Entity entity, float f) {
        float \u260320;
        double d;
        double \u260319;
        float f2;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        WorldBorder \u26033 = this.theWorld.getWorldBorder();
        double \u26034 = this.mc.gameSettings.renderDistanceChunks * 16;
        if (entity.posX < \u26033.maxX() - \u26034 && entity.posX > \u26033.minX() + \u26034 && entity.posZ < \u26033.maxZ() - \u26034 && entity.posZ > \u26033.minZ() + \u26034) {
            return;
        }
        double \u26035 = 1.0 - \u26033.getClosestDistance(entity) / \u26034;
        \u26035 = Math.pow(\u26035, 4.0);
        double \u26036 = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)f;
        double \u26037 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)f;
        double \u26038 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)f;
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 1, 1, 0);
        this.renderEngine.bindTexture(locationForcefieldPng);
        GlStateManager.depthMask(false);
        GlStateManager.pushMatrix();
        int \u26039 = \u26033.getStatus().getID();
        float \u260310 = (float)(\u26039 >> 16 & 0xFF) / 255.0f;
        float \u260311 = (float)(\u26039 >> 8 & 0xFF) / 255.0f;
        float \u260312 = (float)(\u26039 & 0xFF) / 255.0f;
        GlStateManager.color(\u260310, \u260311, \u260312, (float)\u26035);
        GlStateManager.doPolygonOffset(-3.0f, -3.0f);
        GlStateManager.enablePolygonOffset();
        GlStateManager.alphaFunc(516, 0.1f);
        GlStateManager.enableAlpha();
        GlStateManager.disableCull();
        float \u260313 = (float)(Minecraft.getSystemTime() % 3000L) / 3000.0f;
        float \u260314 = 0.0f;
        float \u260315 = 0.0f;
        float \u260316 = 128.0f;
        \u26032.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26032.setTranslation(-\u26036, -\u26037, -\u26038);
        double \u260317 = Math.max((double)MathHelper.floor_double(\u26038 - \u26034), \u26033.minZ());
        double \u260318 = Math.min((double)MathHelper.ceiling_double_int(\u26038 + \u26034), \u26033.maxZ());
        if (\u26036 > \u26033.maxX() - \u26034) {
            f2 = 0.0f;
            \u260319 = \u260317;
            while (\u260319 < \u260318) {
                d = Math.min(1.0, \u260318 - \u260319);
                \u260320 = (float)d * 0.5f;
                \u26032.pos(\u26033.maxX(), 256.0, \u260319).tex(\u260313 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u26033.maxX(), 256.0, \u260319 + d).tex(\u260313 + \u260320 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u26033.maxX(), 0.0, \u260319 + d).tex(\u260313 + \u260320 + f2, \u260313 + 128.0f).endVertex();
                \u26032.pos(\u26033.maxX(), 0.0, \u260319).tex(\u260313 + f2, \u260313 + 128.0f).endVertex();
                \u260319 += 1.0;
                f2 += 0.5f;
            }
        }
        if (\u26036 < \u26033.minX() + \u26034) {
            f2 = 0.0f;
            \u260319 = \u260317;
            while (\u260319 < \u260318) {
                d = Math.min(1.0, \u260318 - \u260319);
                \u260320 = (float)d * 0.5f;
                \u26032.pos(\u26033.minX(), 256.0, \u260319).tex(\u260313 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u26033.minX(), 256.0, \u260319 + d).tex(\u260313 + \u260320 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u26033.minX(), 0.0, \u260319 + d).tex(\u260313 + \u260320 + f2, \u260313 + 128.0f).endVertex();
                \u26032.pos(\u26033.minX(), 0.0, \u260319).tex(\u260313 + f2, \u260313 + 128.0f).endVertex();
                \u260319 += 1.0;
                f2 += 0.5f;
            }
        }
        \u260317 = Math.max((double)MathHelper.floor_double(\u26036 - \u26034), \u26033.minX());
        \u260318 = Math.min((double)MathHelper.ceiling_double_int(\u26036 + \u26034), \u26033.maxX());
        if (\u26038 > \u26033.maxZ() - \u26034) {
            f2 = 0.0f;
            \u260319 = \u260317;
            while (\u260319 < \u260318) {
                d = Math.min(1.0, \u260318 - \u260319);
                \u260320 = (float)d * 0.5f;
                \u26032.pos(\u260319, 256.0, \u26033.maxZ()).tex(\u260313 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u260319 + d, 256.0, \u26033.maxZ()).tex(\u260313 + \u260320 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u260319 + d, 0.0, \u26033.maxZ()).tex(\u260313 + \u260320 + f2, \u260313 + 128.0f).endVertex();
                \u26032.pos(\u260319, 0.0, \u26033.maxZ()).tex(\u260313 + f2, \u260313 + 128.0f).endVertex();
                \u260319 += 1.0;
                f2 += 0.5f;
            }
        }
        if (\u26038 < \u26033.minZ() + \u26034) {
            f2 = 0.0f;
            \u260319 = \u260317;
            while (\u260319 < \u260318) {
                d = Math.min(1.0, \u260318 - \u260319);
                \u260320 = (float)d * 0.5f;
                \u26032.pos(\u260319, 256.0, \u26033.minZ()).tex(\u260313 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u260319 + d, 256.0, \u26033.minZ()).tex(\u260313 + \u260320 + f2, \u260313 + 0.0f).endVertex();
                \u26032.pos(\u260319 + d, 0.0, \u26033.minZ()).tex(\u260313 + \u260320 + f2, \u260313 + 128.0f).endVertex();
                \u26032.pos(\u260319, 0.0, \u26033.minZ()).tex(\u260313 + f2, \u260313 + 128.0f).endVertex();
                \u260319 += 1.0;
                f2 += 0.5f;
            }
        }
        tessellator.draw();
        \u26032.setTranslation(0.0, 0.0, 0.0);
        GlStateManager.enableCull();
        GlStateManager.disableAlpha();
        GlStateManager.doPolygonOffset(0.0f, 0.0f);
        GlStateManager.disablePolygonOffset();
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        GlStateManager.depthMask(true);
    }

    private void preRenderDamagedBlocks() {
        GlStateManager.tryBlendFuncSeparate(774, 768, 1, 0);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 0.5f);
        GlStateManager.doPolygonOffset(-3.0f, -3.0f);
        GlStateManager.enablePolygonOffset();
        GlStateManager.alphaFunc(516, 0.1f);
        GlStateManager.enableAlpha();
        GlStateManager.pushMatrix();
    }

    private void postRenderDamagedBlocks() {
        GlStateManager.disableAlpha();
        GlStateManager.doPolygonOffset(0.0f, 0.0f);
        GlStateManager.disablePolygonOffset();
        GlStateManager.enableAlpha();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    public void drawBlockDamageTexture(Tessellator tessellator, WorldRenderer worldRenderer, Entity entity, float f) {
        double d = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double)f;
        \u2603 = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double)f;
        \u2603 = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double)f;
        if (!this.damagedBlocks.isEmpty()) {
            this.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
            this.preRenderDamagedBlocks();
            worldRenderer.begin(7, DefaultVertexFormats.BLOCK);
            worldRenderer.setTranslation(-d, -\u2603, -\u2603);
            worldRenderer.noColor();
            Iterator<DestroyBlockProgress> iterator = this.damagedBlocks.values().iterator();
            while (iterator.hasNext()) {
                DestroyBlockProgress destroyBlockProgress = iterator.next();
                BlockPos \u26032 = destroyBlockProgress.getPosition();
                double \u26033 = (double)\u26032.getX() - d;
                double \u26034 = (double)\u26032.getY() - \u2603;
                double \u26035 = (double)\u26032.getZ() - \u2603;
                Block \u26036 = this.theWorld.getBlockState(\u26032).getBlock();
                if (\u26036 instanceof BlockChest || \u26036 instanceof BlockEnderChest || \u26036 instanceof BlockSign || \u26036 instanceof BlockSkull) continue;
                if (\u26033 * \u26033 + \u26034 * \u26034 + \u26035 * \u26035 > 1024.0) {
                    iterator.remove();
                    continue;
                }
                IBlockState \u26037 = this.theWorld.getBlockState(\u26032);
                if (\u26037.getBlock().getMaterial() == Material.air) continue;
                int \u26038 = destroyBlockProgress.getPartialBlockDamage();
                TextureAtlasSprite \u26039 = this.destroyBlockIcons[\u26038];
                BlockRendererDispatcher \u260310 = this.mc.getBlockRendererDispatcher();
                \u260310.renderBlockDamage(\u26037, \u26032, \u26039, this.theWorld);
            }
            tessellator.draw();
            worldRenderer.setTranslation(0.0, 0.0, 0.0);
            this.postRenderDamagedBlocks();
        }
    }

    public void drawSelectionBox(EntityPlayer entityPlayer, MovingObjectPosition movingObjectPosition, int n, float f) {
        if (n == 0 && movingObjectPosition.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            GlStateManager.color(0.0f, 0.0f, 0.0f, 0.4f);
            GL11.glLineWidth((float)2.0f);
            GlStateManager.disableTexture2D();
            GlStateManager.depthMask(false);
            \u2603 = 0.002f;
            BlockPos blockPos = movingObjectPosition.getBlockPos();
            Block \u26032 = this.theWorld.getBlockState(blockPos).getBlock();
            if (\u26032.getMaterial() != Material.air && this.theWorld.getWorldBorder().contains(blockPos)) {
                \u26032.setBlockBoundsBasedOnState(this.theWorld, blockPos);
                double d = entityPlayer.lastTickPosX + (entityPlayer.posX - entityPlayer.lastTickPosX) * (double)f;
                \u2603 = entityPlayer.lastTickPosY + (entityPlayer.posY - entityPlayer.lastTickPosY) * (double)f;
                \u2603 = entityPlayer.lastTickPosZ + (entityPlayer.posZ - entityPlayer.lastTickPosZ) * (double)f;
                RenderGlobal.drawSelectionBoundingBox(\u26032.getSelectedBoundingBox(this.theWorld, blockPos).expand(0.002f, 0.002f, 0.002f).offset(-d, -\u2603, -\u2603));
            }
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
        }
    }

    public static void drawSelectionBoundingBox(AxisAlignedBB axisAlignedBB) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        \u26032.begin(3, DefaultVertexFormats.POSITION);
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        tessellator.draw();
        \u26032.begin(3, DefaultVertexFormats.POSITION);
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        tessellator.draw();
        \u26032.begin(1, DefaultVertexFormats.POSITION);
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).endVertex();
        tessellator.draw();
    }

    public static void drawOutlinedBoundingBox(AxisAlignedBB axisAlignedBB, int n, int n2, int n3, int n4) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer \u26032 = tessellator.getWorldRenderer();
        \u26032.begin(3, DefaultVertexFormats.POSITION_COLOR);
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        tessellator.draw();
        \u26032.begin(3, DefaultVertexFormats.POSITION_COLOR);
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        tessellator.draw();
        \u26032.begin(1, DefaultVertexFormats.POSITION_COLOR);
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.minZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.maxX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.minY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        \u26032.pos(axisAlignedBB.minX, axisAlignedBB.maxY, axisAlignedBB.maxZ).color(n, n2, n3, n4).endVertex();
        tessellator.draw();
    }

    private void markBlocksForUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
        this.viewFrustum.markBlocksForUpdate(n, n2, n3, n4, n5, n6);
    }

    @Override
    public void markBlockForUpdate(BlockPos blockPos) {
        int n = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        this.markBlocksForUpdate(n - 1, \u2603 - 1, \u2603 - 1, n + 1, \u2603 + 1, \u2603 + 1);
    }

    @Override
    public void notifyLightSet(BlockPos blockPos) {
        int n = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        this.markBlocksForUpdate(n - 1, \u2603 - 1, \u2603 - 1, n + 1, \u2603 + 1, \u2603 + 1);
    }

    @Override
    public void markBlockRangeForRenderUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
        this.markBlocksForUpdate(n - 1, n2 - 1, n3 - 1, n4 + 1, n5 + 1, n6 + 1);
    }

    @Override
    public void playRecord(String string, BlockPos blockPos) {
        ISound \u26032 = this.mapSoundPositions.get(blockPos);
        if (\u26032 != null) {
            this.mc.getSoundHandler().stopSound(\u26032);
            this.mapSoundPositions.remove(blockPos);
        }
        if (string != null) {
            ItemRecord itemRecord = ItemRecord.getRecord(string);
            if (itemRecord != null) {
                this.mc.ingameGUI.setRecordPlayingMessage(itemRecord.getRecordNameLocal());
            }
            \u26032 = PositionedSoundRecord.create(new ResourceLocation(string), blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.mapSoundPositions.put(blockPos, \u26032);
            this.mc.getSoundHandler().playSound(\u26032);
        }
    }

    @Override
    public void playSound(String string, double d, double d2, double d3, float f, float f2) {
    }

    @Override
    public void playSoundToNearExcept(EntityPlayer entityPlayer, String string, double d, double d2, double d3, float f, float f2) {
    }

    @Override
    public void spawnParticle(int n, boolean bl, final double d, final double d2, final double d3, double d4, double d5, double d6, int ... nArray) {
        try {
            this.spawnEntityFX(n, bl, d, d2, d3, d4, d5, d6, nArray);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Exception while adding particle");
            CrashReportCategory \u26032 = crashReport.makeCategory("Particle being added");
            \u26032.addCrashSection("ID", n);
            if (nArray != null) {
                \u26032.addCrashSection("Parameters", nArray);
            }
            \u26032.addCrashSectionCallable("Position", new Callable<String>(){

                @Override
                public String call() throws Exception {
                    return CrashReportCategory.getCoordinateInfo(d, d2, d3);
                }

                @Override
                public /* synthetic */ Object call() throws Exception {
                    return this.call();
                }
            });
            throw new ReportedException(crashReport);
        }
    }

    private void spawnParticle(EnumParticleTypes enumParticleTypes, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
        this.spawnParticle(enumParticleTypes.getParticleID(), enumParticleTypes.getShouldIgnoreRange(), d, d2, d3, d4, d5, d6, nArray);
    }

    private EntityFX spawnEntityFX(int n, boolean bl, double d, double d2, double d3, double d4, double d5, double d6, int ... nArray) {
        if (this.mc == null || this.mc.getRenderViewEntity() == null || this.mc.effectRenderer == null) {
            return null;
        }
        int n2 = this.mc.gameSettings.particleSetting;
        if (n2 == 1 && this.theWorld.rand.nextInt(3) == 0) {
            n2 = 2;
        }
        double \u26032 = this.mc.getRenderViewEntity().posX - d;
        double \u26033 = this.mc.getRenderViewEntity().posY - d2;
        double \u26034 = this.mc.getRenderViewEntity().posZ - d3;
        if (bl) {
            return this.mc.effectRenderer.spawnEffectParticle(n, d, d2, d3, d4, d5, d6, nArray);
        }
        double \u26035 = 16.0;
        if (\u26032 * \u26032 + \u26033 * \u26033 + \u26034 * \u26034 > 256.0) {
            return null;
        }
        if (n2 > 1) {
            return null;
        }
        return this.mc.effectRenderer.spawnEffectParticle(n, d, d2, d3, d4, d5, d6, nArray);
    }

    @Override
    public void onEntityAdded(Entity entity) {
    }

    @Override
    public void onEntityRemoved(Entity entity) {
    }

    public void deleteAllDisplayLists() {
    }

    @Override
    public void broadcastSound(int n, BlockPos blockPos, int n2) {
        switch (n) {
            case 1013: 
            case 1018: {
                if (this.mc.getRenderViewEntity() == null) break;
                double d = (double)blockPos.getX() - this.mc.getRenderViewEntity().posX;
                \u2603 = (double)blockPos.getY() - this.mc.getRenderViewEntity().posY;
                \u2603 = (double)blockPos.getZ() - this.mc.getRenderViewEntity().posZ;
                \u2603 = Math.sqrt(d * d + \u2603 * \u2603 + \u2603 * \u2603);
                \u2603 = this.mc.getRenderViewEntity().posX;
                \u2603 = this.mc.getRenderViewEntity().posY;
                \u2603 = this.mc.getRenderViewEntity().posZ;
                if (\u2603 > 0.0) {
                    \u2603 += d / \u2603 * 2.0;
                    \u2603 += \u2603 / \u2603 * 2.0;
                    \u2603 += \u2603 / \u2603 * 2.0;
                }
                if (n == 1013) {
                    this.theWorld.playSound(\u2603, \u2603, \u2603, "mob.wither.spawn", 1.0f, 1.0f, false);
                    break;
                }
                this.theWorld.playSound(\u2603, \u2603, \u2603, "mob.enderdragon.end", 5.0f, 1.0f, false);
            }
        }
    }

    @Override
    public void playAuxSFX(EntityPlayer entityPlayer, int n, BlockPos blockPos2, int n22) {
        Random random = this.theWorld.rand;
        switch (n) {
            case 1001: {
                this.theWorld.playSoundAtPos(blockPos2, "random.click", 1.0f, 1.2f, false);
                break;
            }
            case 1000: {
                this.theWorld.playSoundAtPos(blockPos2, "random.click", 1.0f, 1.0f, false);
                break;
            }
            case 1002: {
                this.theWorld.playSoundAtPos(blockPos2, "random.bow", 1.0f, 1.2f, false);
                break;
            }
            case 2000: {
                int n3 = n22 % 3 - 1;
                \u2603 = n22 / 3 % 3 - 1;
                double \u26032 = (double)blockPos2.getX() + (double)n3 * 0.6 + 0.5;
                double \u26033 = (double)blockPos2.getY() + 0.5;
                double \u26034 = (double)blockPos2.getZ() + (double)\u2603 * 0.6 + 0.5;
                for (\u2603 = 0; \u2603 < 10; ++\u2603) {
                    double d = random.nextDouble() * 0.2 + 0.01;
                    \u2603 = \u26032 + (double)n3 * 0.01 + (random.nextDouble() - 0.5) * (double)\u2603 * 0.5;
                    \u2603 = \u26033 + (random.nextDouble() - 0.5) * 0.5;
                    \u2603 = \u26034 + (double)\u2603 * 0.01 + (random.nextDouble() - 0.5) * (double)n3 * 0.5;
                    \u2603 = (double)n3 * d + random.nextGaussian() * 0.01;
                    \u2603 = -0.03 + random.nextGaussian() * 0.01;
                    \u2603 = (double)\u2603 * d + random.nextGaussian() * 0.01;
                    this.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, \u2603, \u2603, \u2603, \u2603, \u2603, \u2603, new int[0]);
                }
                break;
            }
            case 2003: {
                BlockPos blockPos2;
                double \u26035 = (double)blockPos2.getX() + 0.5;
                double \u26036 = blockPos2.getY();
                double \u26037 = (double)blockPos2.getZ() + 0.5;
                for (int i = 0; i < 8; ++i) {
                    this.spawnParticle(EnumParticleTypes.ITEM_CRACK, \u26035, \u26036, \u26037, random.nextGaussian() * 0.15, random.nextDouble() * 0.2, random.nextGaussian() * 0.15, Item.getIdFromItem(Items.ender_eye));
                }
                for (double d = 0.0; d < Math.PI * 2; d += 0.15707963267948966) {
                    this.spawnParticle(EnumParticleTypes.PORTAL, \u26035 + Math.cos(d) * 5.0, \u26036 - 0.4, \u26037 + Math.sin(d) * 5.0, Math.cos(d) * -5.0, 0.0, Math.sin(d) * -5.0, new int[0]);
                    this.spawnParticle(EnumParticleTypes.PORTAL, \u26035 + Math.cos(d) * 5.0, \u26036 - 0.4, \u26037 + Math.sin(d) * 5.0, Math.cos(d) * -7.0, 0.0, Math.sin(d) * -7.0, new int[0]);
                }
                break;
            }
            case 2002: {
                int n22;
                BlockPos blockPos2;
                double \u26038 = blockPos2.getX();
                double \u26039 = blockPos2.getY();
                double \u260310 = blockPos2.getZ();
                for (int i = 0; i < 8; ++i) {
                    this.spawnParticle(EnumParticleTypes.ITEM_CRACK, \u26038, \u26039, \u260310, random.nextGaussian() * 0.15, random.nextDouble() * 0.2, random.nextGaussian() * 0.15, Item.getIdFromItem(Items.potionitem), n22);
                }
                i = Items.potionitem.getColorFromDamage(n22);
                float \u260311 = (float)(i >> 16 & 0xFF) / 255.0f;
                float \u260312 = (float)(i >> 8 & 0xFF) / 255.0f;
                float \u260313 = (float)(i >> 0 & 0xFF) / 255.0f;
                EnumParticleTypes \u260314 = EnumParticleTypes.SPELL;
                if (Items.potionitem.isEffectInstant(n22)) {
                    \u260314 = EnumParticleTypes.SPELL_INSTANT;
                }
                for (\u2603 = 0; \u2603 < 100; ++\u2603) {
                    double d = random.nextDouble() * 4.0;
                    \u2603 = random.nextDouble() * Math.PI * 2.0;
                    \u2603 = Math.cos(\u2603) * d;
                    \u2603 = 0.01 + random.nextDouble() * 0.5;
                    \u2603 = Math.sin(\u2603) * d;
                    EntityFX \u260315 = this.spawnEntityFX(\u260314.getParticleID(), \u260314.getShouldIgnoreRange(), \u26038 + \u2603 * 0.1, \u26039 + 0.3, \u260310 + \u2603 * 0.1, \u2603, \u2603, \u2603, new int[0]);
                    if (\u260315 == null) continue;
                    float \u260316 = 0.75f + random.nextFloat() * 0.25f;
                    \u260315.setRBGColorF(\u260311 * \u260316, \u260312 * \u260316, \u260313 * \u260316);
                    \u260315.multiplyVelocity((float)d);
                }
                this.theWorld.playSoundAtPos(blockPos2, "game.potion.smash", 1.0f, this.theWorld.rand.nextFloat() * 0.1f + 0.9f, false);
                break;
            }
            case 2001: {
                Block block = Block.getBlockById(n22 & 0xFFF);
                if (block.getMaterial() != Material.air) {
                    this.mc.getSoundHandler().playSound(new PositionedSoundRecord(new ResourceLocation(block.stepSound.getBreakSound()), (block.stepSound.getVolume() + 1.0f) / 2.0f, block.stepSound.getFrequency() * 0.8f, (float)blockPos2.getX() + 0.5f, (float)blockPos2.getY() + 0.5f, (float)blockPos2.getZ() + 0.5f));
                }
                this.mc.effectRenderer.addBlockDestroyEffects(blockPos2, block.getStateFromMeta(n22 >> 12 & 0xFF));
                break;
            }
            case 2004: {
                for (int i = 0; i < 20; ++i) {
                    double d = (double)blockPos2.getX() + 0.5 + ((double)this.theWorld.rand.nextFloat() - 0.5) * 2.0;
                    \u2603 = (double)blockPos2.getY() + 0.5 + ((double)this.theWorld.rand.nextFloat() - 0.5) * 2.0;
                    \u2603 = (double)blockPos2.getZ() + 0.5 + ((double)this.theWorld.rand.nextFloat() - 0.5) * 2.0;
                    this.theWorld.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                    this.theWorld.spawnParticle(EnumParticleTypes.FLAME, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                }
                break;
            }
            case 2005: {
                BlockPos blockPos2;
                ItemDye.spawnBonemealParticles(this.theWorld, blockPos2, n22);
                break;
            }
            case 1006: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "random.door_close", 1.0f, this.theWorld.rand.nextFloat() * 0.1f + 0.9f, false);
                break;
            }
            case 1003: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "random.door_open", 1.0f, this.theWorld.rand.nextFloat() * 0.1f + 0.9f, false);
                break;
            }
            case 1004: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "random.fizz", 0.5f, 2.6f + (random.nextFloat() - random.nextFloat()) * 0.8f, false);
                break;
            }
            case 1020: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "random.anvil_break", 1.0f, this.theWorld.rand.nextFloat() * 0.1f + 0.9f, false);
                break;
            }
            case 1021: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "random.anvil_use", 1.0f, this.theWorld.rand.nextFloat() * 0.1f + 0.9f, false);
                break;
            }
            case 1022: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "random.anvil_land", 0.3f, this.theWorld.rand.nextFloat() * 0.1f + 0.9f, false);
                break;
            }
            case 1005: {
                int n22;
                if (Item.getItemById(n22) instanceof ItemRecord) {
                    this.theWorld.playRecord(blockPos2, "records." + ((ItemRecord)Item.getItemById((int)n22)).recordName);
                    break;
                }
                this.theWorld.playRecord(blockPos2, null);
                break;
            }
            case 1007: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.ghast.charge", 10.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1008: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.ghast.fireball", 10.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1010: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.zombie.wood", 2.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1012: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.zombie.woodbreak", 2.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1011: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.zombie.metal", 2.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1009: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.ghast.fireball", 2.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1014: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.wither.shoot", 2.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1016: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.zombie.infect", 2.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1017: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.zombie.unfect", 2.0f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
                break;
            }
            case 1015: {
                BlockPos blockPos2;
                this.theWorld.playSoundAtPos(blockPos2, "mob.bat.takeoff", 0.05f, (random.nextFloat() - random.nextFloat()) * 0.2f + 1.0f, false);
            }
        }
    }

    @Override
    public void sendBlockBreakProgress(int n, BlockPos blockPos, int n2) {
        if (n2 < 0 || n2 >= 10) {
            this.damagedBlocks.remove(n);
        } else {
            DestroyBlockProgress destroyBlockProgress = this.damagedBlocks.get(n);
            if (destroyBlockProgress == null || destroyBlockProgress.getPosition().getX() != blockPos.getX() || destroyBlockProgress.getPosition().getY() != blockPos.getY() || destroyBlockProgress.getPosition().getZ() != blockPos.getZ()) {
                destroyBlockProgress = new DestroyBlockProgress(n, blockPos);
                this.damagedBlocks.put(n, destroyBlockProgress);
            }
            destroyBlockProgress.setPartialBlockDamage(n2);
            destroyBlockProgress.setCloudUpdateTick(this.cloudTickCounter);
        }
    }

    public void setDisplayListEntitiesDirty() {
        this.displayListEntitiesDirty = true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void updateTileEntities(Collection<TileEntity> collection, Collection<TileEntity> collection2) {
        Set<TileEntity> set = this.setTileEntities;
        synchronized (set) {
            this.setTileEntities.removeAll(collection);
            this.setTileEntities.addAll(collection2);
        }
    }

    class ContainerLocalRenderInformation {
        final RenderChunk renderChunk;
        final EnumFacing facing;
        final Set<EnumFacing> setFacing = EnumSet.noneOf(EnumFacing.class);
        final int counter;

        private ContainerLocalRenderInformation(RenderChunk renderChunk, EnumFacing enumFacing, int n) {
            this.renderChunk = renderChunk;
            this.facing = enumFacing;
            this.counter = n;
        }
    }
}

