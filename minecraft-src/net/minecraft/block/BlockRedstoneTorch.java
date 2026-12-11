/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneTorch
extends BlockTorch {
    private static Map<World, List<Toggle>> toggles = Maps.newHashMap();
    private final boolean isOn;

    private boolean isBurnedOut(World world, BlockPos blockPos, boolean bl) {
        if (!toggles.containsKey(world)) {
            toggles.put(world, Lists.newArrayList());
        }
        List<Toggle> list = toggles.get(world);
        if (bl) {
            list.add(new Toggle(blockPos, world.getTotalWorldTime()));
        }
        int \u26032 = 0;
        for (int i = 0; i < list.size(); ++i) {
            Toggle toggle = list.get(i);
            if (!toggle.pos.equals(blockPos) || ++\u26032 < 8) continue;
            return true;
        }
        return false;
    }

    protected BlockRedstoneTorch(boolean bl) {
        this.isOn = bl;
        this.setTickRandomly(true);
        this.setCreativeTab(null);
    }

    @Override
    public int tickRate(World world) {
        return 2;
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.isOn) {
            for (EnumFacing enumFacing : EnumFacing.values()) {
                world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
            }
        }
    }

    @Override
    public void breakBlock(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (this.isOn) {
            for (EnumFacing enumFacing : EnumFacing.values()) {
                world.notifyNeighborsOfStateChange(blockPos.offset(enumFacing), this);
            }
        }
    }

    @Override
    public int getWeakPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (this.isOn && iBlockState.getValue(FACING) != enumFacing) {
            return 15;
        }
        return 0;
    }

    private boolean shouldBeOff(World world, BlockPos blockPos, IBlockState iBlockState) {
        EnumFacing enumFacing = iBlockState.getValue(FACING).getOpposite();
        return world.isSidePowered(blockPos.offset(enumFacing), enumFacing);
    }

    @Override
    public void randomTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
    }

    @Override
    public void updateTick(World world2, BlockPos blockPos, IBlockState iBlockState, Random random) {
        boolean bl = this.shouldBeOff(world2, blockPos, iBlockState);
        List<Toggle> \u26032 = toggles.get(world2);
        while (\u26032 != null && !\u26032.isEmpty() && world2.getTotalWorldTime() - \u26032.get((int)0).time > 60L) {
            \u26032.remove(0);
        }
        if (this.isOn) {
            if (bl) {
                world2.setBlockState(blockPos, Blocks.unlit_redstone_torch.getDefaultState().withProperty(FACING, iBlockState.getValue(FACING)), 3);
                if (this.isBurnedOut(world2, blockPos, true)) {
                    World world2;
                    world2.playSoundEffect((float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.5f, (float)blockPos.getZ() + 0.5f, "random.fizz", 0.5f, 2.6f + (world2.rand.nextFloat() - world2.rand.nextFloat()) * 0.8f);
                    for (int i = 0; i < 5; ++i) {
                        double d = (double)blockPos.getX() + random.nextDouble() * 0.6 + 0.2;
                        \u2603 = (double)blockPos.getY() + random.nextDouble() * 0.6 + 0.2;
                        \u2603 = (double)blockPos.getZ() + random.nextDouble() * 0.6 + 0.2;
                        world2.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
                    }
                    world2.scheduleUpdate(blockPos, world2.getBlockState(blockPos).getBlock(), 160);
                }
            }
        } else if (!bl && !this.isBurnedOut(world2, blockPos, false)) {
            world2.setBlockState(blockPos, Blocks.redstone_torch.getDefaultState().withProperty(FACING, iBlockState.getValue(FACING)), 3);
        }
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        if (this.onNeighborChangeInternal(world, blockPos, iBlockState)) {
            return;
        }
        if (this.isOn == this.shouldBeOff(world, blockPos, iBlockState)) {
            world.scheduleUpdate(blockPos, this, this.tickRate(world));
        }
    }

    @Override
    public int getStrongPower(IBlockAccess iBlockAccess, BlockPos blockPos, IBlockState iBlockState, EnumFacing enumFacing) {
        if (enumFacing == EnumFacing.DOWN) {
            return this.getWeakPower(iBlockAccess, blockPos, iBlockState, enumFacing);
        }
        return 0;
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        return Item.getItemFromBlock(Blocks.redstone_torch);
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (!this.isOn) {
            return;
        }
        double d = (double)blockPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
        \u2603 = (double)blockPos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
        \u2603 = (double)blockPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
        EnumFacing \u26032 = iBlockState.getValue(FACING);
        if (\u26032.getAxis().isHorizontal()) {
            EnumFacing enumFacing = \u26032.getOpposite();
            double \u26033 = 0.27;
            d += 0.27 * (double)enumFacing.getFrontOffsetX();
            \u2603 += 0.22;
            \u2603 += 0.27 * (double)enumFacing.getFrontOffsetZ();
        }
        world.spawnParticle(EnumParticleTypes.REDSTONE, d, \u2603, \u2603, 0.0, 0.0, 0.0, new int[0]);
    }

    @Override
    public Item getItem(World world, BlockPos blockPos) {
        return Item.getItemFromBlock(Blocks.redstone_torch);
    }

    @Override
    public boolean isAssociatedBlock(Block block) {
        return block == Blocks.unlit_redstone_torch || block == Blocks.redstone_torch;
    }

    static class Toggle {
        BlockPos pos;
        long time;

        public Toggle(BlockPos blockPos, long l) {
            this.pos = blockPos;
            this.time = l;
        }
    }
}

