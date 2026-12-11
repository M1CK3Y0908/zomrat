/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.feature;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGeneratorBonusChest
extends WorldGenerator {
    private final List<WeightedRandomChestContent> chestItems;
    private final int itemsToGenerateInBonusChest;

    public WorldGeneratorBonusChest(List<WeightedRandomChestContent> list, int n) {
        this.chestItems = list;
        this.itemsToGenerateInBonusChest = n;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        while (((\u2603 = world.getBlockState(blockPos).getBlock()).getMaterial() == Material.air || \u2603.getMaterial() == Material.leaves) && blockPos.getY() > 1) {
            blockPos = blockPos.down();
        }
        if (blockPos.getY() < 1) {
            return false;
        }
        blockPos = blockPos.up();
        for (int i = 0; i < 4; ++i) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(4) - random.nextInt(4), random.nextInt(3) - random.nextInt(3), random.nextInt(4) - random.nextInt(4));
            if (!world.isAirBlock(blockPos2) || !World.doesBlockHaveSolidTopSurface(world, blockPos2.down())) continue;
            world.setBlockState(blockPos2, Blocks.chest.getDefaultState(), 2);
            TileEntity \u26032 = world.getTileEntity(blockPos2);
            if (\u26032 instanceof TileEntityChest) {
                WeightedRandomChestContent.generateChestContents(random, this.chestItems, (TileEntityChest)\u26032, this.itemsToGenerateInBonusChest);
            }
            \u2603 = blockPos2.east();
            \u2603 = blockPos2.west();
            \u2603 = blockPos2.north();
            \u2603 = blockPos2.south();
            if (world.isAirBlock(\u2603) && World.doesBlockHaveSolidTopSurface(world, \u2603.down())) {
                world.setBlockState(\u2603, Blocks.torch.getDefaultState(), 2);
            }
            if (world.isAirBlock(\u2603) && World.doesBlockHaveSolidTopSurface(world, \u2603.down())) {
                world.setBlockState(\u2603, Blocks.torch.getDefaultState(), 2);
            }
            if (world.isAirBlock(\u2603) && World.doesBlockHaveSolidTopSurface(world, \u2603.down())) {
                world.setBlockState(\u2603, Blocks.torch.getDefaultState(), 2);
            }
            if (world.isAirBlock(\u2603) && World.doesBlockHaveSolidTopSurface(world, \u2603.down())) {
                world.setBlockState(\u2603, Blocks.torch.getDefaultState(), 2);
            }
            return true;
        }
        return false;
    }
}

