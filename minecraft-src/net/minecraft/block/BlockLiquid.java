/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDynamicLiquid;
import net.minecraft.block.BlockStaticLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeColorHelper;

public abstract class BlockLiquid
extends Block {
    public static final PropertyInteger LEVEL = PropertyInteger.create("level", 0, 15);

    protected BlockLiquid(Material material) {
        super(material);
        this.setDefaultState(this.blockState.getBaseState().withProperty(LEVEL, 0));
        this.setBlockBounds(0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
        this.setTickRandomly(true);
    }

    @Override
    public boolean isPassable(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return this.blockMaterial != Material.lava;
    }

    @Override
    public int colorMultiplier(IBlockAccess iBlockAccess, BlockPos blockPos, int n) {
        if (this.blockMaterial == Material.water) {
            return BiomeColorHelper.getWaterColorAtPos(iBlockAccess, blockPos);
        }
        return 0xFFFFFF;
    }

    public static float getLiquidHeightPercent(int n) {
        if (n >= 8) {
            n = 0;
        }
        return (float)(n + 1) / 9.0f;
    }

    protected int getLevel(IBlockAccess iBlockAccess, BlockPos blockPos) {
        if (iBlockAccess.getBlockState(blockPos).getBlock().getMaterial() == this.blockMaterial) {
            return iBlockAccess.getBlockState(blockPos).getValue(LEVEL);
        }
        return -1;
    }

    protected int getEffectiveFlowDecay(IBlockAccess iBlockAccess, BlockPos blockPos) {
        int n = this.getLevel(iBlockAccess, blockPos);
        return n >= 8 ? 0 : n;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean canCollideCheck(IBlockState iBlockState, boolean bl) {
        return bl && iBlockState.getValue(LEVEL) == 0;
    }

    @Override
    public boolean isBlockSolid(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        Material material = iBlockAccess.getBlockState(blockPos).getBlock().getMaterial();
        if (material == this.blockMaterial) {
            return false;
        }
        if (enumFacing == EnumFacing.UP) {
            return true;
        }
        if (material == Material.ice) {
            return false;
        }
        return super.isBlockSolid(iBlockAccess, blockPos, enumFacing);
    }

    @Override
    public boolean shouldSideBeRendered(IBlockAccess iBlockAccess, BlockPos blockPos, EnumFacing enumFacing) {
        if (iBlockAccess.getBlockState(blockPos).getBlock().getMaterial() == this.blockMaterial) {
            return false;
        }
        if (enumFacing == EnumFacing.UP) {
            return true;
        }
        return super.shouldSideBeRendered(iBlockAccess, blockPos, enumFacing);
    }

    public boolean shouldRenderSides(IBlockAccess iBlockAccess, BlockPos blockPos) {
        for (int i = -1; i <= 1; ++i) {
            for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                IBlockState iBlockState = iBlockAccess.getBlockState(blockPos.add(i, 0, \u2603));
                Block \u26032 = iBlockState.getBlock();
                Material \u26033 = \u26032.getMaterial();
                if (\u26033 == this.blockMaterial || \u26032.isFullBlock()) continue;
                return true;
            }
        }
        return false;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        return null;
    }

    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return null;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    protected Vec3 getFlowVector(IBlockAccess iBlockAccess, BlockPos blockPos) {
        BlockPos blockPos2;
        Vec3 \u26034 = new Vec3(0.0, 0.0, 0.0);
        int \u26032 = this.getEffectiveFlowDecay(iBlockAccess, blockPos);
        for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
            blockPos2 = blockPos.offset(enumFacing);
            int \u26033 = this.getEffectiveFlowDecay(iBlockAccess, blockPos2);
            if (\u26033 < 0) {
                if (iBlockAccess.getBlockState(blockPos2).getBlock().getMaterial().blocksMovement() || (\u26033 = this.getEffectiveFlowDecay(iBlockAccess, blockPos2.down())) < 0) continue;
                int n = \u26033 - (\u26032 - 8);
                \u26034 = \u26034.addVector((blockPos2.getX() - blockPos.getX()) * n, (blockPos2.getY() - blockPos.getY()) * n, (blockPos2.getZ() - blockPos.getZ()) * n);
                continue;
            }
            if (\u26033 < 0) continue;
            n = \u26033 - \u26032;
            \u26034 = \u26034.addVector((blockPos2.getX() - blockPos.getX()) * n, (blockPos2.getY() - blockPos.getY()) * n, (blockPos2.getZ() - blockPos.getZ()) * n);
        }
        if (iBlockAccess.getBlockState(blockPos).getValue(LEVEL) >= 8) {
            for (EnumFacing enumFacing : EnumFacing.Plane.HORIZONTAL) {
                blockPos2 = blockPos.offset(enumFacing);
                if (!this.isBlockSolid(iBlockAccess, blockPos2, enumFacing) && !this.isBlockSolid(iBlockAccess, blockPos2.up(), enumFacing)) continue;
                \u26034 = \u26034.normalize().addVector(0.0, -6.0, 0.0);
                break;
            }
        }
        return \u26034.normalize();
    }

    @Override
    public Vec3 modifyAcceleration(World world, BlockPos blockPos, Entity entity, Vec3 vec3) {
        return vec3.add(this.getFlowVector(world, blockPos));
    }

    @Override
    public int tickRate(World world) {
        if (this.blockMaterial == Material.water) {
            return 5;
        }
        if (this.blockMaterial == Material.lava) {
            return world.provider.getHasNoSky() ? 10 : 30;
        }
        return 0;
    }

    @Override
    public int getMixedBrightnessForBlock(IBlockAccess iBlockAccess, BlockPos blockPos) {
        int n = iBlockAccess.getCombinedLight(blockPos, 0);
        \u2603 = iBlockAccess.getCombinedLight(blockPos.up(), 0);
        \u2603 = n & 0xFF;
        \u2603 = \u2603 & 0xFF;
        \u2603 = n >> 16 & 0xFF;
        \u2603 = \u2603 >> 16 & 0xFF;
        return (\u2603 > \u2603 ? \u2603 : \u2603) | (\u2603 > \u2603 ? \u2603 : \u2603) << 16;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return this.blockMaterial == Material.water ? EnumWorldBlockLayer.TRANSLUCENT : EnumWorldBlockLayer.SOLID;
    }

    @Override
    public void randomDisplayTick(World world2, BlockPos blockPos, IBlockState iBlockState, Random random2) {
        Random random2;
        World world2;
        double d = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        if (this.blockMaterial == Material.water) {
            int n = iBlockState.getValue(LEVEL);
            if (n > 0 && n < 8) {
                if (random2.nextInt(64) == 0) {
                    world2.playSound(d + 0.5, \u2603 + 0.5, \u2603 + 0.5, "liquid.water", random2.nextFloat() * 0.25f + 0.75f, random2.nextFloat() * 1.0f + 0.5f, false);
                }
            } else if (random2.nextInt(10) == 0) {
                world2.spawnParticle(EnumParticleTypes.SUSPENDED, d + (double)random2.nextFloat(), \u2603 + (double)random2.nextFloat(), \u2603 + (double)random2.nextFloat(), 0.0, 0.0, 0.0, new int[0]);
            }
        }
        if (this.blockMaterial == Material.lava && world2.getBlockState(blockPos.up()).getBlock().getMaterial() == Material.air && !world2.getBlockState(blockPos.up()).getBlock().isOpaqueCube()) {
            if (random2.nextInt(100) == 0) {
                double d2 = d + (double)random2.nextFloat();
                \u2603 = \u2603 + this.maxY;
                \u2603 = \u2603 + (double)random2.nextFloat();
                world2.spawnParticle(EnumParticleTypes.LAVA, d2, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                world2.playSound(d2, \u2603, \u2603, "liquid.lavapop", 0.2f + random2.nextFloat() * 0.2f, 0.9f + random2.nextFloat() * 0.15f, false);
            }
            if (random2.nextInt(200) == 0) {
                world2.playSound(d, \u2603, \u2603, "liquid.lava", 0.2f + random2.nextFloat() * 0.2f, 0.9f + random2.nextFloat() * 0.15f, false);
            }
        }
        if (random2.nextInt(10) == 0 && World.doesBlockHaveSolidTopSurface(world2, blockPos.down()) && !(\u2603 = world2.getBlockState(blockPos.down(2)).getBlock().getMaterial()).blocksMovement() && !\u2603.isLiquid()) {
            double d3 = d + (double)random2.nextFloat();
            \u2603 = \u2603 - 1.05;
            \u2603 = \u2603 + (double)random2.nextFloat();
            if (this.blockMaterial == Material.water) {
                world2.spawnParticle(EnumParticleTypes.DRIP_WATER, d3, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
            } else {
                world2.spawnParticle(EnumParticleTypes.DRIP_LAVA, d3, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
            }
        }
    }

    public static double getFlowDirection(IBlockAccess iBlockAccess, BlockPos blockPos, Material material) {
        Vec3 vec3 = BlockLiquid.getFlowingBlock(material).getFlowVector(iBlockAccess, blockPos);
        if (vec3.xCoord == 0.0 && vec3.zCoord == 0.0) {
            return -1000.0;
        }
        return MathHelper.atan2(vec3.zCoord, vec3.xCoord) - 1.5707963267948966;
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.checkForMixing(world, blockPos, iBlockState);
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        this.checkForMixing(world, blockPos, iBlockState);
    }

    public boolean checkForMixing(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.blockMaterial == Material.lava) {
            boolean bl = false;
            for (EnumFacing enumFacing : EnumFacing.values()) {
                if (enumFacing == EnumFacing.DOWN || world.getBlockState(blockPos.offset(enumFacing)).getBlock().getMaterial() != Material.water) continue;
                bl = true;
                break;
            }
            if (bl) {
                Integer n = iBlockState.getValue(LEVEL);
                if (n == 0) {
                    world.setBlockState(blockPos, Blocks.obsidian.getDefaultState());
                    this.triggerMixEffects(world, blockPos);
                    return true;
                }
                if (n <= 4) {
                    world.setBlockState(blockPos, Blocks.cobblestone.getDefaultState());
                    this.triggerMixEffects(world, blockPos);
                    return true;
                }
            }
        }
        return false;
    }

    protected void triggerMixEffects(World world, BlockPos blockPos) {
        double d = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        world.playSoundEffect(d + 0.5, \u2603 + 0.5, \u2603 + 0.5, "random.fizz", 0.5f, 2.6f + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.8f);
        for (int i = 0; i < 8; ++i) {
            world.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d + Math.random(), \u2603 + 1.2, \u2603 + Math.random(), 0.0, 0.0, 0.0, new int[0]);
        }
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(LEVEL, n);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(LEVEL);
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, LEVEL);
    }

    public static BlockDynamicLiquid getFlowingBlock(Material material) {
        if (material == Material.water) {
            return Blocks.flowing_water;
        }
        if (material == Material.lava) {
            return Blocks.flowing_lava;
        }
        throw new IllegalArgumentException("Invalid material");
    }

    public static BlockStaticLiquid getStaticBlock(Material material) {
        if (material == Material.water) {
            return Blocks.water;
        }
        if (material == Material.lava) {
            return Blocks.lava;
        }
        throw new IllegalArgumentException("Invalid material");
    }
}

