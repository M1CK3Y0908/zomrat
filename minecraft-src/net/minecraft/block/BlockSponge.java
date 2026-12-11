/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Tuple;
import net.minecraft.world.World;

public class BlockSponge
extends Block {
    public static final PropertyBool WET = PropertyBool.create("wet");

    protected BlockSponge() {
        super(Material.sponge);
        this.setDefaultState(this.blockState.getBaseState().withProperty(WET, false));
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public String getLocalizedName() {
        return StatCollector.translateToLocal(this.getUnlocalizedName() + ".dry.name");
    }

    @Override
    public int damageDropped(IBlockState iBlockState) {
        return iBlockState.getValue(WET) != false ? 1 : 0;
    }

    @Override
    public void onBlockAdded(World world, BlockPos blockPos, IBlockState iBlockState) {
        this.tryAbsorb(world, blockPos, iBlockState);
    }

    @Override
    public void onNeighborBlockChange(World world, BlockPos blockPos, IBlockState iBlockState, Block block) {
        this.tryAbsorb(world, blockPos, iBlockState);
        super.onNeighborBlockChange(world, blockPos, iBlockState, block);
    }

    protected void tryAbsorb(World world, BlockPos blockPos, IBlockState iBlockState) {
        if (!iBlockState.getValue(WET).booleanValue() && this.absorb(world, blockPos)) {
            world.setBlockState(blockPos, iBlockState.withProperty(WET, true), 2);
            world.playAuxSFX(2001, blockPos, Block.getIdFromBlock(Blocks.water));
        }
    }

    private boolean absorb(World world2, BlockPos blockPos) {
        LinkedList linkedList = Lists.newLinkedList();
        ArrayList \u26032 = Lists.newArrayList();
        linkedList.add(new Tuple<BlockPos, Integer>(blockPos, 0));
        int \u26033 = 0;
        while (!linkedList.isEmpty()) {
            Tuple tuple = (Tuple)linkedList.poll();
            BlockPos \u26034 = (BlockPos)tuple.getFirst();
            int \u26035 = (Integer)tuple.getSecond();
            for (EnumFacing enumFacing : EnumFacing.values()) {
                BlockPos blockPos2 = \u26034.offset(enumFacing);
                if (world2.getBlockState(blockPos2).getBlock().getMaterial() != Material.water) continue;
                world2.setBlockState(blockPos2, Blocks.air.getDefaultState(), 2);
                \u26032.add(blockPos2);
                ++\u26033;
                if (\u26035 >= 6) continue;
                linkedList.add(new Tuple<BlockPos, Integer>(blockPos2, \u26035 + 1));
            }
            if (\u26033 <= 64) continue;
            break;
        }
        for (BlockPos \u26034 : \u26032) {
            World world2;
            world2.notifyNeighborsOfStateChange(\u26034, Blocks.air);
        }
        return \u26033 > 0;
    }

    @Override
    public void getSubBlocks(Item item, CreativeTabs creativeTabs, List<ItemStack> list) {
        list.add(new ItemStack(item, 1, 0));
        list.add(new ItemStack(item, 1, 1));
    }

    @Override
    public IBlockState getStateFromMeta(int n) {
        return this.getDefaultState().withProperty(WET, (n & 1) == 1);
    }

    @Override
    public int getMetaFromState(IBlockState iBlockState) {
        return iBlockState.getValue(WET) != false ? 1 : 0;
    }

    @Override
    protected BlockState createBlockState() {
        return new BlockState(this, WET);
    }

    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, IBlockState iBlockState, Random random) {
        if (!iBlockState.getValue(WET).booleanValue()) {
            return;
        }
        EnumFacing enumFacing = EnumFacing.random(random);
        if (enumFacing == EnumFacing.UP || World.doesBlockHaveSolidTopSurface(world, blockPos.offset(enumFacing))) {
            return;
        }
        double \u26032 = blockPos.getX();
        double \u26033 = blockPos.getY();
        double \u26034 = blockPos.getZ();
        if (enumFacing == EnumFacing.DOWN) {
            \u26033 -= 0.05;
            \u26032 += random.nextDouble();
            \u26034 += random.nextDouble();
        } else {
            \u26033 += random.nextDouble() * 0.8;
            if (enumFacing.getAxis() == EnumFacing.Axis.X) {
                \u26034 += random.nextDouble();
                \u26032 = enumFacing == EnumFacing.EAST ? (\u26032 += 1.1) : (\u26032 += 0.05);
            } else {
                \u26032 += random.nextDouble();
                \u26034 = enumFacing == EnumFacing.SOUTH ? (\u26034 += 1.1) : (\u26034 += 0.05);
            }
        }
        world.spawnParticle(EnumParticleTypes.DRIP_WATER, \u26032, \u26033, \u26034, 0.0, 0.0, 0.0, new int[0]);
    }
}

