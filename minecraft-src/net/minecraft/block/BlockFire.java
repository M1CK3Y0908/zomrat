/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTNT;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;

public class BlockFire
extends Block {
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, 15);
    public static final PropertyBool FLIP = PropertyBool.create("flip");
    public static final PropertyBool ALT = PropertyBool.create("alt");
    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool WEST = PropertyBool.create("west");
    public static final PropertyInteger UPPER = PropertyInteger.create("upper", 0, 2);
    private final Map<Block, Integer> encouragements = Maps.newIdentityHashMap();
    private final Map<Block, Integer> flammabilities = Maps.newIdentityHashMap();

    @Override
    public IBlockState getActualState(IBlockState iBlockState, IBlockAccess iBlockAccess, BlockPos blockPos) {
        int n = blockPos.getX();
        \u2603 = blockPos.getY();
        \u2603 = blockPos.getZ();
        if (World.doesBlockHaveSolidTopSurface(iBlockAccess, blockPos.down()) || Blocks.fire.canCatchFire(iBlockAccess, blockPos.down())) {
            return this.getDefaultState();
        }
        boolean \u26032 = (n + \u2603 + \u2603 & 1) == 1;
        boolean \u26033 = (n / 2 + \u2603 / 2 + \u2603 / 2 & 1) == 1;
        \u2603 = 0;
        if (this.canCatchFire(iBlockAccess, blockPos.up())) {
            \u2603 = \u26032 ? 1 : 2;
        }
        return iBlockState.withProperty(NORTH, this.canCatchFire(iBlockAccess, blockPos.north())).withProperty(EAST, this.canCatchFire(iBlockAccess, blockPos.east())).withProperty(SOUTH, this.canCatchFire(iBlockAccess, blockPos.south())).withProperty(WEST, this.canCatchFire(iBlockAccess, blockPos.west())).withProperty(UPPER, \u2603).withProperty(FLIP, \u26033).withProperty(ALT, \u26032);
    }

    protected BlockFire() {
        super(Material.fire);
        this.setDefaultState(this.blockState.getBaseState().withProperty(AGE, 0).withProperty(FLIP, false).withProperty(ALT, false).withProperty(NORTH, false).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false).withProperty(UPPER, 0));
        this.setTickRandomly(true);
    }

    public static void init() {
        Blocks.fire.setFireInfo(Blocks.planks, 5, 20);
        Blocks.fire.setFireInfo(Blocks.double_wooden_slab, 5, 20);
        Blocks.fire.setFireInfo(Blocks.wooden_slab, 5, 20);
        Blocks.fire.setFireInfo(Blocks.oak_fence_gate, 5, 20);
        Blocks.fire.setFireInfo(Blocks.spruce_fence_gate, 5, 20);
        Blocks.fire.setFireInfo(Blocks.birch_fence_gate, 5, 20);
        Blocks.fire.setFireInfo(Blocks.jungle_fence_gate, 5, 20);
        Blocks.fire.setFireInfo(Blocks.dark_oak_fence_gate, 5, 20);
        Blocks.fire.setFireInfo(Blocks.acacia_fence_gate, 5, 20);
        Blocks.fire.setFireInfo(Blocks.oak_fence, 5, 20);
        Blocks.fire.setFireInfo(Blocks.spruce_fence, 5, 20);
        Blocks.fire.setFireInfo(Blocks.birch_fence, 5, 20);
        Blocks.fire.setFireInfo(Blocks.jungle_fence, 5, 20);
        Blocks.fire.setFireInfo(Blocks.dark_oak_fence, 5, 20);
        Blocks.fire.setFireInfo(Blocks.acacia_fence, 5, 20);
        Blocks.fire.setFireInfo(Blocks.oak_stairs, 5, 20);
        Blocks.fire.setFireInfo(Blocks.birch_stairs, 5, 20);
        Blocks.fire.setFireInfo(Blocks.spruce_stairs, 5, 20);
        Blocks.fire.setFireInfo(Blocks.jungle_stairs, 5, 20);
        Blocks.fire.setFireInfo(Blocks.log, 5, 5);
        Blocks.fire.setFireInfo(Blocks.log2, 5, 5);
        Blocks.fire.setFireInfo(Blocks.leaves, 30, 60);
        Blocks.fire.setFireInfo(Blocks.leaves2, 30, 60);
        Blocks.fire.setFireInfo(Blocks.bookshelf, 30, 20);
        Blocks.fire.setFireInfo(Blocks.tnt, 15, 100);
        Blocks.fire.setFireInfo(Blocks.tallgrass, 60, 100);
        Blocks.fire.setFireInfo(Blocks.double_plant, 60, 100);
        Blocks.fire.setFireInfo(Blocks.yellow_flower, 60, 100);
        Blocks.fire.setFireInfo(Blocks.red_flower, 60, 100);
        Blocks.fire.setFireInfo(Blocks.deadbush, 60, 100);
        Blocks.fire.setFireInfo(Blocks.wool, 30, 60);
        Blocks.fire.setFireInfo(Blocks.vine, 15, 100);
        Blocks.fire.setFireInfo(Blocks.coal_block, 5, 5);
        Blocks.fire.setFireInfo(Blocks.hay_block, 60, 20);
        Blocks.fire.setFireInfo(Blocks.carpet, 60, 20);
    }

    public void setFireInfo(Block block, int n, int n2) {
        this.encouragements.put(block, n);
        this.flammabilities.put(block, n2);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos blockPos, IBlockState iBlockState) {
        return null;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean isFullCube() {
        return false;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public int tickRate(World world) {
        return 30;
    }

    @Override
    public void updateTick(World world2, BlockPos blockPos, IBlockState iBlockState2, Random random) {
        World world2;
        boolean bl;
        if (!world2.getGameRules().getBoolean("doFireTick")) {
            return;
        }
        if (!this.canPlaceBlockAt(world2, blockPos)) {
            world2.setBlockToAir(blockPos);
        }
        boolean bl2 = bl = (\u2603 = world2.getBlockState(blockPos.down()).getBlock()) == Blocks.netherrack;
        if (world2.provider instanceof WorldProviderEnd && \u2603 == Blocks.bedrock) {
            bl = true;
        }
        if (!bl && world2.isRaining() && this.canDie(world2, blockPos)) {
            world2.setBlockToAir(blockPos);
            return;
        }
        int \u26032 = iBlockState2.getValue(AGE);
        if (\u26032 < 15) {
            IBlockState iBlockState2 = iBlockState2.withProperty(AGE, \u26032 + random.nextInt(3) / 2);
            world2.setBlockState(blockPos, iBlockState2, 4);
        }
        world2.scheduleUpdate(blockPos, this, this.tickRate(world2) + random.nextInt(10));
        if (!bl) {
            if (!this.canNeighborCatchFire(world2, blockPos)) {
                if (!World.doesBlockHaveSolidTopSurface(world2, blockPos.down()) || \u26032 > 3) {
                    world2.setBlockToAir(blockPos);
                }
                return;
            }
            if (!this.canCatchFire(world2, blockPos.down()) && \u26032 == 15 && random.nextInt(4) == 0) {
                world2.setBlockToAir(blockPos);
                return;
            }
        }
        boolean \u26033 = world2.isBlockinHighHumidity(blockPos);
        int \u26034 = 0;
        if (\u26033) {
            \u26034 = -50;
        }
        this.catchOnFire(world2, blockPos.east(), 300 + \u26034, random, \u26032);
        this.catchOnFire(world2, blockPos.west(), 300 + \u26034, random, \u26032);
        this.catchOnFire(world2, blockPos.down(), 250 + \u26034, random, \u26032);
        this.catchOnFire(world2, blockPos.up(), 250 + \u26034, random, \u26032);
        this.catchOnFire(world2, blockPos.north(), 300 + \u26034, random, \u26032);
        this.catchOnFire(world2, blockPos.south(), 300 + \u26034, random, \u26032);
        for (int i = -1; i <= 1; ++i) {
            for (\u2603 = -1; \u2603 <= 1; ++\u2603) {
                for (\u2603 = -1; \u2603 <= 4; ++\u2603) {
                    if (i == 0 && \u2603 == 0 && \u2603 == 0) continue;
                    \u2603 = 100;
                    if (\u2603 > 1) {
                        \u2603 += (\u2603 - 1) * 100;
                    }
                    if ((\u2603 = this.getNeighborEncouragement(world2, \u2603 = blockPos.add(i, \u2603, \u2603))) <= 0) continue;
                    \u2603 = (\u2603 + 40 + world2.getDifficulty().getDifficultyId() * 7) / (\u26032 + 30);
                    if (\u26033) {
                        \u2603 /= 2;
                    }
                    if (\u2603 <= 0 || random.nextInt(\u2603) > \u2603 || world2.isRaining() && this.canDie(world2, \u2603)) continue;
                    \u2603 = \u26032 + random.nextInt(5) / 4;
                    if (\u2603 > 15) {
                        \u2603 = 15;
                    }
                    world2.setBlockState(\u2603, iBlockState2.withProperty(AGE, \u2603), 3);
                }
            }
        }
    }

    protected boolean canDie(World world, BlockPos blockPos) {
        return world.isRainingAt(blockPos) || world.isRainingAt(blockPos.west()) || world.isRainingAt(blockPos.east()) || world.isRainingAt(blockPos.north()) || world.isRainingAt(blockPos.south());
    }

    @Override
    public boolean requiresUpdates() {
        return false;
    }

    private int getFlammability(Block block) {
        Integer n = this.flammabilities.get(block);
        return n == null ? 0 : n;
    }

    private int getEncouragement(Block block) {
        Integer n = this.encouragements.get(block);
        return n == null ? 0 : n;
    }

    private void catchOnFire(World world2, BlockPos blockPos, int n, Random random, int n2) {
        \u2603 = this.getFlammability(world2.getBlockState(blockPos).getBlock());
        if (random.nextInt(n) < \u2603) {
            IBlockState iBlockState = world2.getBlockState(blockPos);
            if (random.nextInt(n2 + 10) < 5 && !world2.isRainingAt(blockPos)) {
                int n3 = n2 + random.nextInt(5) / 4;
                if (n3 > 15) {
                    n3 = 15;
                }
                world2.setBlockState(blockPos, this.getDefaultState().withProperty(AGE, n3), 3);
            } else {
                World world2;
                world2.setBlockToAir(blockPos);
            }
            if (iBlockState.getBlock() == Blocks.tnt) {
                Blocks.tnt.onBlockDestroyedByPlayer(world2, blockPos, iBlockState.withProperty(BlockTNT.EXPLODE, true));
            }
        }
    }

    private boolean canNeighborCatchFire(World world, BlockPos blockPos) {
        for (EnumFacing enumFacing : EnumFacing.values()) {
            if (!this.canCatchFire(world, blockPos.offset(enumFacing))) continue;
            return true;
        }
        return false;
    }

    private int getNeighborEncouragement(World world, BlockPos blockPos) {
        if (!world.isAirBlock(blockPos)) {
            return 0;
        }
        int n = 0;
        for (EnumFacing enumFacing : EnumFacing.values()) {
            n = Math.max(this.getEncouragement(world.getBlockState(blockPos.offset(enumFacing)).getBlock()), n);
        }
        return n;
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    public boolean canCatchFire(IBlockAccess iBlockAccess, BlockPos blockPos) {
        return this.getEncouragement(iBlockAccess.getBlockState(blockPos).getBlock()) > 0;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos blockPos) {
        return World.doesBlockHaveSolidTopSurface(world, blockPos.down()) || this.canNeighborCatchFire(world, blockPos);
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && !this.canNeighborCatchFire(world, blockPos)) {
            world.setBlockToAir(blockPos);
        }
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (world.provider.getDimensionId() <= 0 && Blocks.portal.func_176548_d(world, blockPos)) {
            return;
        }
        if (!World.doesBlockHaveSolidTopSurface(world, blockPos.down()) && !this.canNeighborCatchFire(world, blockPos)) {
            world.setBlockToAir(blockPos);
            return;
        }
        world.scheduleUpdate(blockPos, this, this.tickRate(world) + world.rand.nextInt(10));
    }

    @Override
    public void randomDisplayTick(World world2, BlockPos blockPos, IBlockState iBlockState, Random random) {
        block12: {
            double d;
            int n;
            World world2;
            block11: {
                if (random.nextInt(24) == 0) {
                    world2.playSound((float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.5f, (float)blockPos.getZ() + 0.5f, "fire.fire", 1.0f + random.nextFloat(), random.nextFloat() * 0.7f + 0.3f, false);
                }
                if (!World.doesBlockHaveSolidTopSurface(world2, blockPos.down()) && !Blocks.fire.canCatchFire(world2, blockPos.down())) break block11;
                for (int i = 0; i < 3; ++i) {
                    double d2 = (double)blockPos.getX() + random.nextDouble();
                    \u2603 = (double)blockPos.getY() + random.nextDouble() * 0.5 + 0.5;
                    \u2603 = (double)blockPos.getZ() + random.nextDouble();
                    world2.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d2, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                }
                break block12;
            }
            if (Blocks.fire.canCatchFire(world2, blockPos.west())) {
                for (n = 0; n < 2; ++n) {
                    d = (double)blockPos.getX() + random.nextDouble() * (double)0.1f;
                    \u2603 = (double)blockPos.getY() + random.nextDouble();
                    \u2603 = (double)blockPos.getZ() + random.nextDouble();
                    world2.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                }
            }
            if (Blocks.fire.canCatchFire(world2, blockPos.east())) {
                for (n = 0; n < 2; ++n) {
                    d = (double)(blockPos.getX() + 1) - random.nextDouble() * (double)0.1f;
                    \u2603 = (double)blockPos.getY() + random.nextDouble();
                    \u2603 = (double)blockPos.getZ() + random.nextDouble();
                    world2.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                }
            }
            if (Blocks.fire.canCatchFire(world2, blockPos.north())) {
                for (n = 0; n < 2; ++n) {
                    d = (double)blockPos.getX() + random.nextDouble();
                    \u2603 = (double)blockPos.getY() + random.nextDouble();
                    \u2603 = (double)blockPos.getZ() + random.nextDouble() * (double)0.1f;
                    world2.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                }
            }
            if (Blocks.fire.canCatchFire(world2, blockPos.south())) {
                for (n = 0; n < 2; ++n) {
                    d = (double)blockPos.getX() + random.nextDouble();
                    \u2603 = (double)blockPos.getY() + random.nextDouble();
                    \u2603 = (double)(blockPos.getZ() + 1) - random.nextDouble() * (double)0.1f;
                    world2.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                }
            }
            if (!Blocks.fire.canCatchFire(world2, blockPos.up())) break block12;
            for (n = 0; n < 2; ++n) {
                d = (double)blockPos.getX() + random.nextDouble();
                \u2603 = (double)(blockPos.getY() + 1) - random.nextDouble() * (double)0.1f;
                \u2603 = (double)blockPos.getZ() + random.nextDouble();
                world2.spawnParticle(EnumParticleTypes.SMOKE_LARGE, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
            }
        }
    }

    @Override
    public MapColor getMapColor(IBlockState iBlockState) {
        return MapColor.tntColor;
    }

    @Override
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(AGE, n);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(AGE);
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, AGE, NORTH, EAST, SOUTH, WEST, UPPER, FLIP, ALT);
    }
}

