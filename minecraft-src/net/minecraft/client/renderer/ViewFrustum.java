/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.IRenderChunkFactory;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ViewFrustum {
    protected final RenderGlobal renderGlobal;
    protected final World world;
    protected int countChunksY;
    protected int countChunksX;
    protected int countChunksZ;
    public RenderChunk[] renderChunks;

    public ViewFrustum(World world, int n, RenderGlobal renderGlobal, IRenderChunkFactory iRenderChunkFactory) {
        this.renderGlobal = renderGlobal;
        this.world = world;
        this.setCountChunksXYZ(n);
        this.createRenderChunks(iRenderChunkFactory);
    }

    protected void createRenderChunks(IRenderChunkFactory iRenderChunkFactory) {
        int n = this.countChunksX * this.countChunksY * this.countChunksZ;
        this.renderChunks = new RenderChunk[n];
        \u2603 = 0;
        for (\u2603 = 0; \u2603 < this.countChunksX; ++\u2603) {
            for (\u2603 = 0; \u2603 < this.countChunksY; ++\u2603) {
                for (\u2603 = 0; \u2603 < this.countChunksZ; ++\u2603) {
                    \u2603 = (\u2603 * this.countChunksY + \u2603) * this.countChunksX + \u2603;
                    BlockPos blockPos = new BlockPos(\u2603 * 16, \u2603 * 16, \u2603 * 16);
                    this.renderChunks[\u2603] = iRenderChunkFactory.makeRenderChunk(this.world, this.renderGlobal, blockPos, \u2603++);
                }
            }
        }
    }

    public void deleteGlResources() {
        for (RenderChunk renderChunk : this.renderChunks) {
            renderChunk.deleteGlResources();
        }
    }

    protected void setCountChunksXYZ(int n) {
        this.countChunksX = \u2603 = n * 2 + 1;
        this.countChunksY = 16;
        this.countChunksZ = \u2603;
    }

    public void updateChunkPositions(double d, double d2) {
        int n = MathHelper.floor_double(d) - 8;
        \u2603 = MathHelper.floor_double(d2) - 8;
        \u2603 = this.countChunksX * 16;
        for (\u2603 = 0; \u2603 < this.countChunksX; ++\u2603) {
            \u2603 = this.func_178157_a(n, \u2603, \u2603);
            for (\u2603 = 0; \u2603 < this.countChunksZ; ++\u2603) {
                \u2603 = this.func_178157_a(\u2603, \u2603, \u2603);
                for (\u2603 = 0; \u2603 < this.countChunksY; ++\u2603) {
                    \u2603 = \u2603 * 16;
                    BlockPos blockPos = new BlockPos(\u2603, \u2603, \u2603);
                    RenderChunk \u26032 = this.renderChunks[(\u2603 * this.countChunksY + \u2603) * this.countChunksX + \u2603];
                    if (blockPos.equals(\u26032.getPosition())) continue;
                    \u26032.setPosition(blockPos);
                }
            }
        }
    }

    private int func_178157_a(int n, int n2, int n3) {
        \u2603 = n3 * 16;
        \u2603 = \u2603 - n + n2 / 2;
        if (\u2603 < 0) {
            \u2603 -= n2 - 1;
        }
        return \u2603 - \u2603 / n2 * n2;
    }

    public void markBlocksForUpdate(int n, int n2, int n3, int n4, int n5, int n6) {
        \u2603 = MathHelper.bucketInt(n, 16);
        \u2603 = MathHelper.bucketInt(n2, 16);
        \u2603 = MathHelper.bucketInt(n3, 16);
        \u2603 = MathHelper.bucketInt(n4, 16);
        \u2603 = MathHelper.bucketInt(n5, 16);
        \u2603 = MathHelper.bucketInt(n6, 16);
        for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
            \u2603 = \u2603 % this.countChunksX;
            if (\u2603 < 0) {
                \u2603 += this.countChunksX;
            }
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                \u2603 = \u2603 % this.countChunksY;
                if (\u2603 < 0) {
                    \u2603 += this.countChunksY;
                }
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    \u2603 = \u2603 % this.countChunksZ;
                    if (\u2603 < 0) {
                        \u2603 += this.countChunksZ;
                    }
                    \u2603 = (\u2603 * this.countChunksY + \u2603) * this.countChunksX + \u2603;
                    RenderChunk renderChunk = this.renderChunks[\u2603];
                    renderChunk.setNeedsUpdate(true);
                }
            }
        }
    }

    protected RenderChunk getRenderChunk(BlockPos blockPos) {
        int n = MathHelper.bucketInt(blockPos.getX(), 16);
        \u2603 = MathHelper.bucketInt(blockPos.getY(), 16);
        \u2603 = MathHelper.bucketInt(blockPos.getZ(), 16);
        if (\u2603 < 0 || \u2603 >= this.countChunksY) {
            return null;
        }
        if ((n %= this.countChunksX) < 0) {
            n += this.countChunksX;
        }
        if ((\u2603 %= this.countChunksZ) < 0) {
            \u2603 += this.countChunksZ;
        }
        \u2603 = (\u2603 * this.countChunksY + \u2603) * this.countChunksX + n;
        return this.renderChunks[\u2603];
    }
}

