/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.renderer;

import java.util.Arrays;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3i;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class RegionRenderCache
extends ChunkCache {
    private static final IBlockState DEFAULT_STATE = Blocks.air.getDefaultState();
    private final BlockPos position;
    private int[] combinedLights;
    private IBlockState[] blockStates;

    public RegionRenderCache(World world, BlockPos blockPos, BlockPos blockPos2, int n) {
        super(world, blockPos, blockPos2, n);
        this.position = blockPos.subtract(new Vec3i(n, n, n));
        \u2603 = 8000;
        this.combinedLights = new int[8000];
        Arrays.fill(this.combinedLights, -1);
        this.blockStates = new IBlockState[8000];
    }

    @Override
    public TileEntity getTileEntity(BlockPos blockPos) {
        int n = (blockPos.getX() >> 4) - this.chunkX;
        \u2603 = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunkArray[n][\u2603].getTileEntity(blockPos, Chunk.EnumCreateEntityType.QUEUED);
    }

    @Override
    public int getCombinedLight(BlockPos blockPos, int n) {
        \u2603 = this.getPositionIndex(blockPos);
        \u2603 = this.combinedLights[\u2603];
        if (\u2603 == -1) {
            this.combinedLights[\u2603] = \u2603 = super.getCombinedLight(blockPos, n);
        }
        return \u2603;
    }

    @Override
    public IBlockState getBlockState(BlockPos blockPos) {
        int n = this.getPositionIndex(blockPos);
        IBlockState \u26032 = this.blockStates[n];
        if (\u26032 == null) {
            this.blockStates[n] = \u26032 = this.getBlockStateRaw(blockPos);
        }
        return \u26032;
    }

    private IBlockState getBlockStateRaw(BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int n = (blockPos.getX() >> 4) - this.chunkX;
            \u2603 = (blockPos.getZ() >> 4) - this.chunkZ;
            return this.chunkArray[n][\u2603].getBlockState(blockPos);
        }
        return DEFAULT_STATE;
    }

    private int getPositionIndex(BlockPos blockPos) {
        int n = blockPos.getX() - this.position.getX();
        \u2603 = blockPos.getY() - this.position.getY();
        \u2603 = blockPos.getZ() - this.position.getZ();
        return n * 400 + \u2603 * 20 + \u2603;
    }
}

