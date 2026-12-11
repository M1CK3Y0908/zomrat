/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 */
package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.nio.FloatBuffer;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RegionRenderCache;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.vertex.VertexBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class RenderChunk {
    private World world;
    private final RenderGlobal renderGlobal;
    public static int renderChunksUpdated;
    private BlockPos position;
    public CompiledChunk compiledChunk = CompiledChunk.DUMMY;
    private final ReentrantLock lockCompileTask = new ReentrantLock();
    private final ReentrantLock lockCompiledChunk = new ReentrantLock();
    private ChunkCompileTaskGenerator compileTask = null;
    private final Set<TileEntity> setTileEntities = Sets.newHashSet();
    private final int index;
    private final FloatBuffer modelviewMatrix = GLAllocation.createDirectFloatBuffer(16);
    private final VertexBuffer[] vertexBuffers = new VertexBuffer[EnumWorldBlockLayer.values().length];
    public AxisAlignedBB boundingBox;
    private int frameIndex = -1;
    private boolean needsUpdate = true;
    private EnumMap<EnumFacing, BlockPos> mapEnumFacing = Maps.newEnumMap(EnumFacing.class);

    public RenderChunk(World world, RenderGlobal renderGlobal, BlockPos blockPos, int n) {
        this.world = world;
        this.renderGlobal = renderGlobal;
        this.index = n;
        if (!blockPos.equals(this.getPosition())) {
            this.setPosition(blockPos);
        }
        if (OpenGlHelper.useVbo()) {
            for (\u2603 = 0; \u2603 < EnumWorldBlockLayer.values().length; ++\u2603) {
                this.vertexBuffers[\u2603] = new VertexBuffer(DefaultVertexFormats.BLOCK);
            }
        }
    }

    public boolean setFrameIndex(int n) {
        if (this.frameIndex == n) {
            return false;
        }
        this.frameIndex = n;
        return true;
    }

    public VertexBuffer getVertexBufferByLayer(int n) {
        return this.vertexBuffers[n];
    }

    public void setPosition(BlockPos blockPos) {
        this.stopCompileTask();
        this.position = blockPos;
        this.boundingBox = new AxisAlignedBB(blockPos, blockPos.add(16, 16, 16));
        for (EnumFacing enumFacing : EnumFacing.values()) {
            this.mapEnumFacing.put(enumFacing, blockPos.offset(enumFacing, 16));
        }
        this.initModelviewMatrix();
    }

    public void resortTransparency(float f, float f2, float f3, ChunkCompileTaskGenerator chunkCompileTaskGenerator) {
        CompiledChunk compiledChunk = chunkCompileTaskGenerator.getCompiledChunk();
        if (compiledChunk.getState() == null || compiledChunk.isLayerEmpty(EnumWorldBlockLayer.TRANSLUCENT)) {
            return;
        }
        this.preRenderBlocks(chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT), this.position);
        chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT).setVertexState(compiledChunk.getState());
        this.postRenderBlocks(EnumWorldBlockLayer.TRANSLUCENT, f, f2, f3, chunkCompileTaskGenerator.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT), compiledChunk);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - void declaration
     */
    public void rebuildChunk(float f, float f2, float f3, ChunkCompileTaskGenerator chunkCompileTaskGenerator2) {
        Object \u26039;
        void \u2603;
        CompiledChunk compiledChunk = new CompiledChunk();
        boolean \u26032 = true;
        BlockPos \u26033 = this.position;
        BlockPos \u26034 = \u26033.add(15, 15, 15);
        chunkCompileTaskGenerator2.getLock().lock();
        try {
            if (chunkCompileTaskGenerator2.getStatus() != ChunkCompileTaskGenerator.Status.COMPILING) {
                return;
            }
            RegionRenderCache regionRenderCache = new RegionRenderCache(this.world, \u26033.add(-1, -1, -1), \u26034.add(1, 1, 1), 1);
            chunkCompileTaskGenerator2.setCompiledChunk(compiledChunk);
        }
        finally {
            chunkCompileTaskGenerator2.getLock().unlock();
        }
        VisGraph visGraph = new VisGraph();
        HashSet \u26035 = Sets.newHashSet();
        if (!\u2603.extendedLevelsInChunkCache()) {
            ++renderChunksUpdated;
            boolean[] object = new boolean[EnumWorldBlockLayer.values().length];
            \u26039 = Minecraft.getMinecraft().getBlockRendererDispatcher();
            for (BlockPos.MutableBlockPos mutableBlockPos : BlockPos.getAllInBoxMutable(\u26033, \u26034)) {
                IBlockState iBlockState = \u2603.getBlockState(mutableBlockPos);
                Block block = iBlockState.getBlock();
                if (block.isOpaqueCube()) {
                    visGraph.func_178606_a(mutableBlockPos);
                }
                if (block.hasTileEntity()) {
                    TileEntity tileEntity = \u2603.getTileEntity(new BlockPos(mutableBlockPos));
                    TileEntitySpecialRenderer \u26037 = TileEntityRendererDispatcher.instance.getSpecialRenderer(tileEntity);
                    if (tileEntity != null && \u26037 != null) {
                        compiledChunk.addTileEntity(tileEntity);
                        if (\u26037.forceTileEntityRender()) {
                            \u26035.add(tileEntity);
                        }
                    }
                }
                EnumWorldBlockLayer object2 = block.getBlockLayer();
                int n = object2.ordinal();
                if (block.getRenderType() == -1) continue;
                WorldRenderer \u26038 = chunkCompileTaskGenerator2.getRegionRenderCacheBuilder().getWorldRendererByLayerId(n);
                if (!compiledChunk.isLayerStarted(object2)) {
                    compiledChunk.setLayerStarted(object2);
                    this.preRenderBlocks(\u26038, \u26033);
                }
                int n2 = n;
                object[n2] = object[n2] | ((BlockRendererDispatcher)\u26039).renderBlock(iBlockState, mutableBlockPos, (IBlockAccess)\u2603, \u26038);
            }
            for (EnumWorldBlockLayer enumWorldBlockLayer : EnumWorldBlockLayer.values()) {
                if (object[enumWorldBlockLayer.ordinal()]) {
                    compiledChunk.setLayerUsed(enumWorldBlockLayer);
                }
                if (!compiledChunk.isLayerStarted(enumWorldBlockLayer)) continue;
                this.postRenderBlocks(enumWorldBlockLayer, f, f2, f3, chunkCompileTaskGenerator2.getRegionRenderCacheBuilder().getWorldRendererByLayer(enumWorldBlockLayer), compiledChunk);
            }
        }
        compiledChunk.setVisibility(visGraph.computeVisibility());
        this.lockCompileTask.lock();
        try {
            HashSet hashSet = Sets.newHashSet((Iterable)\u26035);
            \u26039 = Sets.newHashSet(this.setTileEntities);
            hashSet.removeAll(this.setTileEntities);
            \u26039.removeAll(\u26035);
            this.setTileEntities.clear();
            this.setTileEntities.addAll(\u26035);
            this.renderGlobal.updateTileEntities((Collection<TileEntity>)\u26039, hashSet);
        }
        finally {
            this.lockCompileTask.unlock();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void finishCompileTask() {
        this.lockCompileTask.lock();
        try {
            if (this.compileTask != null && this.compileTask.getStatus() != ChunkCompileTaskGenerator.Status.DONE) {
                this.compileTask.finish();
                this.compileTask = null;
            }
        }
        finally {
            this.lockCompileTask.unlock();
        }
    }

    public ReentrantLock getLockCompileTask() {
        return this.lockCompileTask;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ChunkCompileTaskGenerator makeCompileTaskChunk() {
        this.lockCompileTask.lock();
        try {
            this.finishCompileTask();
            ChunkCompileTaskGenerator chunkCompileTaskGenerator = this.compileTask = new ChunkCompileTaskGenerator(this, ChunkCompileTaskGenerator.Type.REBUILD_CHUNK);
            return chunkCompileTaskGenerator;
        }
        finally {
            this.lockCompileTask.unlock();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ChunkCompileTaskGenerator makeCompileTaskTransparency() {
        this.lockCompileTask.lock();
        try {
            if (this.compileTask != null && this.compileTask.getStatus() == ChunkCompileTaskGenerator.Status.PENDING) {
                ChunkCompileTaskGenerator chunkCompileTaskGenerator = null;
                return chunkCompileTaskGenerator;
            }
            if (this.compileTask != null && this.compileTask.getStatus() != ChunkCompileTaskGenerator.Status.DONE) {
                this.compileTask.finish();
                this.compileTask = null;
            }
            this.compileTask = new ChunkCompileTaskGenerator(this, ChunkCompileTaskGenerator.Type.RESORT_TRANSPARENCY);
            this.compileTask.setCompiledChunk(this.compiledChunk);
            ChunkCompileTaskGenerator chunkCompileTaskGenerator = this.compileTask;
            return chunkCompileTaskGenerator;
        }
        finally {
            this.lockCompileTask.unlock();
        }
    }

    private void preRenderBlocks(WorldRenderer worldRenderer, BlockPos blockPos) {
        worldRenderer.begin(7, DefaultVertexFormats.BLOCK);
        worldRenderer.setTranslation(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ());
    }

    private void postRenderBlocks(EnumWorldBlockLayer enumWorldBlockLayer, float f, float f2, float f3, WorldRenderer worldRenderer, CompiledChunk compiledChunk) {
        if (enumWorldBlockLayer == EnumWorldBlockLayer.TRANSLUCENT && !compiledChunk.isLayerEmpty(enumWorldBlockLayer)) {
            worldRenderer.sortVertexData(f, f2, f3);
            compiledChunk.setState(worldRenderer.getVertexState());
        }
        worldRenderer.finishDrawing();
    }

    private void initModelviewMatrix() {
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        float f = 1.000001f;
        GlStateManager.translate(-8.0f, -8.0f, -8.0f);
        GlStateManager.scale(f, f, f);
        GlStateManager.translate(8.0f, 8.0f, 8.0f);
        GlStateManager.getFloat(2982, this.modelviewMatrix);
        GlStateManager.popMatrix();
    }

    public void multModelviewMatrix() {
        GlStateManager.multMatrix(this.modelviewMatrix);
    }

    public CompiledChunk getCompiledChunk() {
        return this.compiledChunk;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void setCompiledChunk(CompiledChunk compiledChunk) {
        this.lockCompiledChunk.lock();
        try {
            this.compiledChunk = compiledChunk;
        }
        finally {
            this.lockCompiledChunk.unlock();
        }
    }

    public void stopCompileTask() {
        this.finishCompileTask();
        this.compiledChunk = CompiledChunk.DUMMY;
    }

    public void deleteGlResources() {
        this.stopCompileTask();
        this.world = null;
        for (int i = 0; i < EnumWorldBlockLayer.values().length; ++i) {
            if (this.vertexBuffers[i] == null) continue;
            this.vertexBuffers[i].deleteGlBuffers();
        }
    }

    public BlockPos getPosition() {
        return this.position;
    }

    public void setNeedsUpdate(boolean bl) {
        this.needsUpdate = bl;
    }

    public boolean isNeedsUpdate() {
        return this.needsUpdate;
    }

    public BlockPos getBlockPosOffset16(EnumFacing enumFacing) {
        return this.mapEnumFacing.get(enumFacing);
    }
}

