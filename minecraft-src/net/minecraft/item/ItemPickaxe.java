/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Sets
 */
package net.minecraft.item;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;

public class ItemPickaxe
extends ItemTool {
    private static final Set<Block> EFFECTIVE_ON = Sets.newHashSet((Object[])new Block[]{Blocks.activator_rail, Blocks.coal_ore, Blocks.cobblestone, Blocks.detector_rail, Blocks.diamond_block, Blocks.diamond_ore, Blocks.double_stone_slab, Blocks.golden_rail, Blocks.gold_block, Blocks.gold_ore, Blocks.ice, Blocks.iron_block, Blocks.iron_ore, Blocks.lapis_block, Blocks.lapis_ore, Blocks.lit_redstone_ore, Blocks.mossy_cobblestone, Blocks.netherrack, Blocks.packed_ice, Blocks.rail, Blocks.redstone_ore, Blocks.sandstone, Blocks.red_sandstone, Blocks.stone, Blocks.stone_slab});

    protected ItemPickaxe(Item.ToolMaterial toolMaterial) {
        super(2.0f, toolMaterial, EFFECTIVE_ON);
    }

    @Override
    public boolean canHarvestBlock(Block block) {
        if (block == Blocks.obsidian) {
            return this.toolMaterial.getHarvestLevel() == 3;
        }
        if (block == Blocks.diamond_block || block == Blocks.diamond_ore) {
            return this.toolMaterial.getHarvestLevel() >= 2;
        }
        if (block == Blocks.emerald_ore || block == Blocks.emerald_block) {
            return this.toolMaterial.getHarvestLevel() >= 2;
        }
        if (block == Blocks.gold_block || block == Blocks.gold_ore) {
            return this.toolMaterial.getHarvestLevel() >= 2;
        }
        if (block == Blocks.iron_block || block == Blocks.iron_ore) {
            return this.toolMaterial.getHarvestLevel() >= 1;
        }
        if (block == Blocks.lapis_block || block == Blocks.lapis_ore) {
            return this.toolMaterial.getHarvestLevel() >= 1;
        }
        if (block == Blocks.redstone_ore || block == Blocks.lit_redstone_ore) {
            return this.toolMaterial.getHarvestLevel() >= 2;
        }
        if (block.getMaterial() == Material.rock) {
            return true;
        }
        if (block.getMaterial() == Material.iron) {
            return true;
        }
        return block.getMaterial() == Material.anvil;
    }

    @Override
    public float getStrVsBlock(ItemStack itemStack, Block block) {
        if (block.getMaterial() == Material.iron || block.getMaterial() == Material.anvil || block.getMaterial() == Material.rock) {
            return this.efficiencyOnProperMaterial;
        }
        return super.getStrVsBlock(itemStack, block);
    }
}

