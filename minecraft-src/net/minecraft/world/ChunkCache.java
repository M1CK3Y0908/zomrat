/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class ChunkCache
implements IBlockAccess {
    protected int chunkX;
    protected int chunkZ;
    protected Chunk[][] chunkArray;
    protected boolean hasExtendedLevels;
    protected World worldObj;

    public ChunkCache(World world, BlockPos blockPos, BlockPos blockPos2, int n) {
        this.worldObj = world;
        this.chunkX = blockPos.getX() - n >> 4;
        this.chunkZ = blockPos.getZ() - n >> 4;
        \u2603 = blockPos2.getX() + n >> 4;
        \u2603 = blockPos2.getZ() + n >> 4;
        this.chunkArray = new Chunk[\u2603 - this.chunkX + 1][\u2603 - this.chunkZ + 1];
        this.hasExtendedLevels = true;
        for (\u2603 = this.chunkX; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = this.chunkZ; \u2603 <= \u2603; ++\u2603) {
                this.chunkArray[\u2603 - this.chunkX][\u2603 - this.chunkZ] = world.getChunkFromChunkCoords(\u2603, \u2603);
            }
        }
        for (\u2603 = blockPos.getX() >> 4; \u2603 <= blockPos2.getX() >> 4; ++\u2603) {
            for (\u2603 = blockPos.getZ() >> 4; \u2603 <= blockPos2.getZ() >> 4; ++\u2603) {
                Chunk chunk = this.chunkArray[\u2603 - this.chunkX][\u2603 - this.chunkZ];
                if (chunk == null || chunk.getAreLevelsEmpty(blockPos.getY(), blockPos2.getY())) continue;
                this.hasExtendedLevels = false;
            }
        }
    }

    @Override
    public boolean extendedLevelsInChunkCache() {
        return this.hasExtendedLevels;
    }

    @Override
    public TileEntity getTileEntity(BlockPos blockPos) {
        int n = (blockPos.getX() >> 4) - this.chunkX;
        \u2603 = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunkArray[n][\u2603].getTileEntity(blockPos, Chunk.EnumCreateEntityType.IMMEDIATE);
    }

    @Override
    public int getCombinedLight(BlockPos blockPos, int n) {
        \u2603 = this.getLightForExt(EnumSkyBlock.SKY, blockPos);
        \u2603 = this.getLightForExt(EnumSkyBlock.BLOCK, blockPos);
        if (\u2603 < n) {
            \u2603 = n;
        }
        return \u2603 << 20 | \u2603 << 4;
    }

    @Override
    public IBlockState getBlockState(BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int n = (blockPos.getX() >> 4) - this.chunkX;
            \u2603 = (blockPos.getZ() >> 4) - this.chunkZ;
            if (n >= 0 && n < this.chunkArray.length && \u2603 >= 0 && \u2603 < this.chunkArray[n].length && (\u2603 = this.chunkArray[n][\u2603]) != null) {
                return \u2603.getBlockState(blockPos);
            }
        }
        return Blocks.air.getDefaultState();
    }

    @Override
    public BiomeGenBase getBiomeGenForCoords(BlockPos blockPos) {
        return this.worldObj.getBiomeGenForCoords(blockPos);
    }

    private int getLightForExt(EnumSkyBlock enumSkyBlock, BlockPos blockPos2) {
        BlockPos blockPos2;
        if (enumSkyBlock == EnumSkyBlock.SKY && this.worldObj.provider.getHasNoSky()) {
            return 0;
        }
        if (blockPos2.getY() < 0 || blockPos2.getY() >= 256) {
            return enumSkyBlock.defaultLightValue;
        }
        if (this.getBlockState(blockPos2).getBlock().getUseNeighborBrightness()) {
            int n = 0;
            for (EnumFacing enumFacing : EnumFacing.values()) {
                int n2 = this.getLightFor(enumSkyBlock, blockPos2.offset(enumFacing));
                if (n2 > n) {
                    n = n2;
                }
                if (n < 15) continue;
                return n;
            }
            return n;
        }
        int \u26032 = (blockPos2.getX() >> 4) - this.chunkX;
        int \u26033 = (blockPos2.getZ() >> 4) - this.chunkZ;
        return this.chunkArray[\u26032][\u26033].getLightFor(enumSkyBlock, blockPos2);
    }

    @Override
    public boolean isAirBlock(BlockPos blockPos) {
        return this.getBlockState(blockPos).getBlock().getMaterial() == Material.air;
    }

    public int getLightFor(EnumSkyBlock enumSkyBlock, BlockPos blockPos) {
        if (blockPos.getY() < 0 || blockPos.getY() >= 256) {
            return enumSkyBlock.defaultLightValue;
        }
        int n = (blockPos.getX() >> 4) - this.chunkX;
        \u2603 = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunkArray[n][\u2603].getLightFor(enumSkyBlock, blockPos);
    }

    @Override
    public int getStrongPower(BlockPos blockPos, EnumFacing enumFacing) {
        IBlockState iBlockState = this.getBlockState(blockPos);
        return iBlockState.getBlock().getStrongPower(this, blockPos, iBlockState, enumFacing);
    }

    @Override
    public WorldType getWorldType() {
        return this.worldObj.getWorldType();
    }
}

