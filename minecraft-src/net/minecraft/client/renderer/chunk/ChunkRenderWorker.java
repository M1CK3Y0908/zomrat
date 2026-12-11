/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.util.concurrent.FutureCallback
 *  com.google.common.util.concurrent.Futures
 *  com.google.common.util.concurrent.ListenableFuture
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RegionRenderCacheBuilder;
import net.minecraft.client.renderer.chunk.ChunkCompileTaskGenerator;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.crash.CrashReport;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumWorldBlockLayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkRenderWorker
implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkRenderDispatcher chunkRenderDispatcher;
    private final RegionRenderCacheBuilder regionRenderCacheBuilder;

    public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher) {
        this(chunkRenderDispatcher, null);
    }

    public ChunkRenderWorker(ChunkRenderDispatcher chunkRenderDispatcher, RegionRenderCacheBuilder regionRenderCacheBuilder) {
        this.chunkRenderDispatcher = chunkRenderDispatcher;
        this.regionRenderCacheBuilder = regionRenderCacheBuilder;
    }

    @Override
    public void run() {
        try {
            while (true) {
                this.processTask(this.chunkRenderDispatcher.getNextChunkUpdate());
            }
        }
        catch (InterruptedException interruptedException) {
            LOGGER.debug("Stopping due to interrupt");
            return;
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Batching chunks");
            Minecraft.getMinecraft().crashed(Minecraft.getMinecraft().addGraphicsAndWorldToCrashReport(crashReport));
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void processTask(final ChunkCompileTaskGenerator chunkCompileTaskGenerator2) throws InterruptedException {
        chunkCompileTaskGenerator2.getLock().lock();
        try {
            if (chunkCompileTaskGenerator2.getStatus() != ChunkCompileTaskGenerator.Status.PENDING) {
                if (!chunkCompileTaskGenerator2.isFinished()) {
                    LOGGER.warn("Chunk render task was " + (Object)((Object)chunkCompileTaskGenerator2.getStatus()) + " when I expected it to be pending; ignoring task");
                }
                return;
            }
            chunkCompileTaskGenerator2.setStatus(ChunkCompileTaskGenerator.Status.COMPILING);
        }
        finally {
            chunkCompileTaskGenerator2.getLock().unlock();
        }
        Entity entity = Minecraft.getMinecraft().getRenderViewEntity();
        if (entity == null) {
            chunkCompileTaskGenerator2.finish();
            return;
        }
        chunkCompileTaskGenerator2.setRegionRenderCacheBuilder(this.getRegionRenderCacheBuilder());
        float \u26032 = (float)entity.posX;
        float \u26033 = (float)entity.posY + entity.getEyeHeight();
        float \u26034 = (float)entity.posZ;
        ChunkCompileTaskGenerator.Type \u26035 = chunkCompileTaskGenerator2.getType();
        if (\u26035 == ChunkCompileTaskGenerator.Type.REBUILD_CHUNK) {
            chunkCompileTaskGenerator2.getRenderChunk().rebuildChunk(\u26032, \u26033, \u26034, chunkCompileTaskGenerator2);
        } else if (\u26035 == ChunkCompileTaskGenerator.Type.RESORT_TRANSPARENCY) {
            chunkCompileTaskGenerator2.getRenderChunk().resortTransparency(\u26032, \u26033, \u26034, chunkCompileTaskGenerator2);
        }
        chunkCompileTaskGenerator2.getLock().lock();
        try {
            if (chunkCompileTaskGenerator2.getStatus() != ChunkCompileTaskGenerator.Status.COMPILING) {
                if (!chunkCompileTaskGenerator2.isFinished()) {
                    LOGGER.warn("Chunk render task was " + (Object)((Object)chunkCompileTaskGenerator2.getStatus()) + " when I expected it to be compiling; aborting task");
                }
                this.freeRenderBuilder(chunkCompileTaskGenerator2);
                return;
            }
            chunkCompileTaskGenerator2.setStatus(ChunkCompileTaskGenerator.Status.UPLOADING);
        }
        finally {
            chunkCompileTaskGenerator2.getLock().unlock();
        }
        final CompiledChunk \u26036 = chunkCompileTaskGenerator2.getCompiledChunk();
        ArrayList \u26037 = Lists.newArrayList();
        if (\u26035 == ChunkCompileTaskGenerator.Type.REBUILD_CHUNK) {
            for (ListenableFuture listenableFuture : EnumWorldBlockLayer.values()) {
                if (!\u26036.isLayerStarted((EnumWorldBlockLayer)listenableFuture)) continue;
                \u26037.add(this.chunkRenderDispatcher.uploadChunk((EnumWorldBlockLayer)listenableFuture, chunkCompileTaskGenerator2.getRegionRenderCacheBuilder().getWorldRendererByLayer((EnumWorldBlockLayer)listenableFuture), chunkCompileTaskGenerator2.getRenderChunk(), \u26036));
            }
        } else if (\u26035 == ChunkCompileTaskGenerator.Type.RESORT_TRANSPARENCY) {
            ChunkCompileTaskGenerator chunkCompileTaskGenerator2;
            \u26037.add(this.chunkRenderDispatcher.uploadChunk(EnumWorldBlockLayer.TRANSLUCENT, chunkCompileTaskGenerator2.getRegionRenderCacheBuilder().getWorldRendererByLayer(EnumWorldBlockLayer.TRANSLUCENT), chunkCompileTaskGenerator2.getRenderChunk(), \u26036));
        }
        final ListenableFuture listenableFuture = Futures.allAsList((Iterable)\u26037);
        chunkCompileTaskGenerator2.addFinishRunnable(new Runnable(){

            @Override
            public void run() {
                listenableFuture.cancel(false);
            }
        });
        Futures.addCallback((ListenableFuture)listenableFuture, (FutureCallback)new FutureCallback<List<Object>>(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            public void onSuccess(List<Object> list) {
                ChunkRenderWorker.this.freeRenderBuilder(chunkCompileTaskGenerator2);
                chunkCompileTaskGenerator2.getLock().lock();
                try {
                    if (chunkCompileTaskGenerator2.getStatus() != ChunkCompileTaskGenerator.Status.UPLOADING) {
                        if (!chunkCompileTaskGenerator2.isFinished()) {
                            LOGGER.warn("Chunk render task was " + (Object)((Object)chunkCompileTaskGenerator2.getStatus()) + " when I expected it to be uploading; aborting task");
                        }
                        return;
                    }
                    chunkCompileTaskGenerator2.setStatus(ChunkCompileTaskGenerator.Status.DONE);
                }
                finally {
                    chunkCompileTaskGenerator2.getLock().unlock();
                }
                chunkCompileTaskGenerator2.getRenderChunk().setCompiledChunk(\u26036);
            }

            public void onFailure(Throwable throwable) {
                ChunkRenderWorker.this.freeRenderBuilder(chunkCompileTaskGenerator2);
                if (!(throwable instanceof CancellationException) && !(throwable instanceof InterruptedException)) {
                    Minecraft.getMinecraft().crashed(CrashReport.makeCrashReport(throwable, "Rendering chunk"));
                }
            }

            public /* synthetic */ void onSuccess(Object object) {
                this.onSuccess((List)object);
            }
        });
    }

    private RegionRenderCacheBuilder getRegionRenderCacheBuilder() throws InterruptedException {
        return this.regionRenderCacheBuilder != null ? this.regionRenderCacheBuilder : this.chunkRenderDispatcher.allocateRenderBuilder();
    }

    private void freeRenderBuilder(ChunkCompileTaskGenerator chunkCompileTaskGenerator) {
        if (this.regionRenderCacheBuilder == null) {
            this.chunkRenderDispatcher.freeRenderBuilder(chunkCompileTaskGenerator.getRegionRenderCacheBuilder());
        }
    }
}

