/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockOre
extends Block {
    public BlockOre() {
        this(Material.rock.getMaterialMapColor());
    }

    public BlockOre(MapColor mapColor) {
        super(Material.rock, mapColor);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @Override
    public Item getItemDropped(IBlockState iBlockState, Random random, int n) {
        if (this == Blocks.coal_ore) {
            return Items.coal;
        }
        if (this == Blocks.diamond_ore) {
            return Items.diamond;
        }
        if (this == Blocks.lapis_ore) {
            return Items.dye;
        }
        if (this == Blocks.emerald_ore) {
            return Items.emerald;
        }
        if (this == Blocks.quartz_ore) {
            return Items.quartz;
        }
        return Item.getItemFromBlock(this);
    }

    @Override
    public int quantityDropped(Random random) {
        if (this == Blocks.lapis_ore) {
            return 4 + random.nextInt(5);
        }
        return 1;
    }

    @Override
    public int quantityDroppedWithBonus(int n, Random random2) {
        Random random2;
        if (n > 0 && Item.getItemFromBlock(this) != this.getItemDropped((IBlockState)this.getBlockState().getValidStates().iterator().next(), random2, n)) {
            int n2 = random2.nextInt(n + 2) - 1;
            if (n2 < 0) {
                n2 = 0;
            }
            return this.quantityDropped(random2) * (n2 + 1);
        }
        return this.quantityDropped(random2);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos blockPos, IBlockState iBlockState, float f, int n) {
        super.dropBlockAsItemWithChance(world, blockPos, iBlockState, f, n);
        if (this.getItemDropped(iBlockState, world.rand, n) != Item.getItemFromBlock(this)) {
            \u2603 = 0;
            if (this == Blocks.coal_ore) {
                \u2603 = MathHelper.getRandomIntegerInRange(world.rand, 0, 2);
            } else if (this == Blocks.diamond_ore) {
                \u2603 = MathHelper.getRandomIntegerInRange(world.rand, 3, 7);
            } else if (this == Blocks.emerald_ore) {
                \u2603 = MathHelper.getRandomIntegerInRange(world.rand, 3, 7);
            } else if (this == Blocks.lapis_ore) {
                \u2603 = MathHelper.getRandomIntegerInRange(world.rand, 2, 5);
            } else if (this == Blocks.quartz_ore) {
                \u2603 = MathHelper.getRandomIntegerInRange(world.rand, 2, 5);
            }
            this.dropXpOnBlockBreak(world, blockPos, \u2603);
        }
    }

    @Override
    public int getDamageValue(World world, BlockPos blockPos) {
        return 0;
    }

    @Override
    public int damageDropped(IBlockState iBlockState) {
        if (this == Blocks.lapis_ore) {
            return EnumDyeColor.BLUE.getDyeDamage();
        }
        return 0;
    }
}

