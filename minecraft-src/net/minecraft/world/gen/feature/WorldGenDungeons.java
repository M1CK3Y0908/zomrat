/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldGenDungeons
extends WorldGenerator {
    private static final Logger field_175918_a = LogManager.getLogger();
    private static final String[] SPAWNERTYPES = new String[]{"Skeleton", "Zombie", "Zombie", "Spider"};
    private static final List<WeightedRandomChestContent> CHESTCONTENT = Lists.newArrayList((Object[])new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10), new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 4, 10), new WeightedRandomChestContent(Items.bread, 0, 1, 1, 10), new WeightedRandomChestContent(Items.wheat, 0, 1, 4, 10), new WeightedRandomChestContent(Items.gunpowder, 0, 1, 4, 10), new WeightedRandomChestContent(Items.string, 0, 1, 4, 10), new WeightedRandomChestContent(Items.bucket, 0, 1, 1, 10), new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1), new WeightedRandomChestContent(Items.redstone, 0, 1, 4, 10), new WeightedRandomChestContent(Items.record_13, 0, 1, 1, 4), new WeightedRandomChestContent(Items.record_cat, 0, 1, 1, 4), new WeightedRandomChestContent(Items.name_tag, 0, 1, 1, 10), new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 2), new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5), new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1)});

    @Override
    public boolean generate(World world2, Random random, BlockPos blockPos) {
        int n;
        BlockPos blockPos2;
        int n2 = 3;
        \u2603 = random.nextInt(2) + 2;
        \u2603 = -\u2603 - 1;
        \u2603 = \u2603 + 1;
        \u2603 = -1;
        \u2603 = 4;
        \u2603 = random.nextInt(2) + 2;
        \u2603 = -\u2603 - 1;
        \u2603 = \u2603 + 1;
        \u2603 = 0;
        for (n = \u2603; n <= \u2603; ++n) {
            for (\u2603 = -1; \u2603 <= 4; ++\u2603) {
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    blockPos2 = blockPos.add(n, \u2603, \u2603);
                    Material \u26032 = world2.getBlockState(blockPos2).getBlock().getMaterial();
                    boolean \u26033 = \u26032.isSolid();
                    if (\u2603 == -1 && !\u26033) {
                        return false;
                    }
                    if (\u2603 == 4 && !\u26033) {
                        return false;
                    }
                    if (n != \u2603 && n != \u2603 && \u2603 != \u2603 && \u2603 != \u2603 || \u2603 != 0 || !world2.isAirBlock(blockPos2) || !world2.isAirBlock(blockPos2.up())) continue;
                    ++\u2603;
                }
            }
        }
        if (\u2603 < 1 || \u2603 > 5) {
            return false;
        }
        for (n = \u2603; n <= \u2603; ++n) {
            for (\u2603 = 3; \u2603 >= -1; --\u2603) {
                for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                    blockPos2 = blockPos.add(n, \u2603, \u2603);
                    if (n == \u2603 || \u2603 == -1 || \u2603 == \u2603 || n == \u2603 || \u2603 == 4 || \u2603 == \u2603) {
                        if (blockPos2.getY() >= 0 && !world2.getBlockState(blockPos2.down()).getBlock().getMaterial().isSolid()) {
                            world2.setBlockToAir(blockPos2);
                            continue;
                        }
                        if (!world2.getBlockState(blockPos2).getBlock().getMaterial().isSolid() || world2.getBlockState(blockPos2).getBlock() == Blocks.chest) continue;
                        if (\u2603 == -1 && random.nextInt(4) != 0) {
                            world2.setBlockState(blockPos2, Blocks.mossy_cobblestone.getDefaultState(), 2);
                            continue;
                        }
                        world2.setBlockState(blockPos2, Blocks.cobblestone.getDefaultState(), 2);
                        continue;
                    }
                    if (world2.getBlockState(blockPos2).getBlock() == Blocks.chest) continue;
                    world2.setBlockToAir(blockPos2);
                }
            }
        }
        block6: for (n = 0; n < 2; ++n) {
            for (\u2603 = 0; \u2603 < 3; ++\u2603) {
                World world2;
                Object \u260362;
                \u2603 = blockPos.getX() + random.nextInt(\u2603 * 2 + 1) - \u2603;
                BlockPos blockPos3 = new BlockPos(\u2603, \u2603 = blockPos.getY(), \u2603 = blockPos.getZ() + random.nextInt(\u2603 * 2 + 1) - \u2603);
                if (!world2.isAirBlock(blockPos3)) continue;
                int \u26034 = 0;
                for (Object \u260362 : EnumFacing.Plane.HORIZONTAL) {
                    if (!world2.getBlockState(blockPos3.offset((EnumFacing)\u260362)).getBlock().getMaterial().isSolid()) continue;
                    ++\u26034;
                }
                if (\u26034 != 1) continue;
                world2.setBlockState(blockPos3, Blocks.chest.correctFacing(world2, blockPos3, Blocks.chest.getDefaultState()), 2);
                List<WeightedRandomChestContent> \u26035 = WeightedRandomChestContent.func_177629_a(CHESTCONTENT, Items.enchanted_book.getRandom(random));
                \u260362 = world2.getTileEntity(blockPos3);
                if (!(\u260362 instanceof TileEntityChest)) continue block6;
                WeightedRandomChestContent.generateChestContents(random, \u26035, (TileEntityChest)\u260362, 8);
                continue block6;
            }
        }
        world2.setBlockState(blockPos, Blocks.mob_spawner.getDefaultState(), 2);
        TileEntity tileEntity = world2.getTileEntity(blockPos);
        if (tileEntity instanceof TileEntityMobSpawner) {
            ((TileEntityMobSpawner)tileEntity).getSpawnerBaseLogic().setEntityName(this.pickMobSpawner(random));
        } else {
            field_175918_a.error("Failed to fetch mob spawner entity at (" + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ() + ")");
        }
        return true;
    }

    private String pickMobSpawner(Random random) {
        return SPAWNERTYPES[random.nextInt(SPAWNERTYPES.length)];
    }
}

