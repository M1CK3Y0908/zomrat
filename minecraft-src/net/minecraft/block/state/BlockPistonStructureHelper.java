/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.block.state;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BlockPistonStructureHelper {
    private final World world;
    private final BlockPos pistonPos;
    private final BlockPos blockToMove;
    private final EnumFacing moveDirection;
    private final List<BlockPos> toMove = Lists.newArrayList();
    private final List<BlockPos> toDestroy = Lists.newArrayList();

    public BlockPistonStructureHelper(World world, BlockPos blockPos, EnumFacing enumFacing, boolean bl) {
        this.world = world;
        this.pistonPos = blockPos;
        if (bl) {
            this.moveDirection = enumFacing;
            this.blockToMove = blockPos.offset(enumFacing);
        } else {
            this.moveDirection = enumFacing.getOpposite();
            this.blockToMove = blockPos.offset(enumFacing, 2);
        }
    }

    public boolean canMove() {
        this.toMove.clear();
        this.toDestroy.clear();
        Block block = this.world.getBlockState(this.blockToMove).getBlock();
        if (!BlockPistonBase.canPush(block, this.world, this.blockToMove, this.moveDirection, false)) {
            if (block.getMobilityFlag() != 1) {
                return false;
            }
            this.toDestroy.add(this.blockToMove);
            return true;
        }
        if (!this.func_177251_a(this.blockToMove)) {
            return false;
        }
        for (int i = 0; i < this.toMove.size(); ++i) {
            BlockPos blockPos = this.toMove.get(i);
            if (this.world.getBlockState(blockPos).getBlock() != Blocks.slime_block || this.func_177250_b(blockPos)) continue;
            return false;
        }
        return true;
    }

    private boolean func_177251_a(BlockPos blockPos) {
        int n;
        Block \u26034 = this.world.getBlockState(blockPos).getBlock();
        if (\u26034.getMaterial() == Material.air) {
            return true;
        }
        if (!BlockPistonBase.canPush(\u26034, this.world, blockPos, this.moveDirection, false)) {
            return true;
        }
        if (blockPos.equals(this.pistonPos)) {
            return true;
        }
        if (this.toMove.contains(blockPos)) {
            return true;
        }
        int \u26032 = 1;
        if (\u26032 + this.toMove.size() > 12) {
            return false;
        }
        while (\u26034 == Blocks.slime_block && (\u26034 = this.world.getBlockState(\u2603 = blockPos.offset(this.moveDirection.getOpposite(), \u26032)).getBlock()).getMaterial() != Material.air && BlockPistonBase.canPush(\u26034, this.world, \u2603, this.moveDirection, false) && !\u2603.equals(this.pistonPos)) {
            if (++\u26032 + this.toMove.size() <= 12) continue;
            return false;
        }
        int \u26033 = 0;
        for (n = \u26032 - 1; n >= 0; --n) {
            this.toMove.add(blockPos.offset(this.moveDirection.getOpposite(), n));
            ++\u26033;
        }
        n = 1;
        while (true) {
            BlockPos blockPos2;
            if ((\u2603 = this.toMove.indexOf(blockPos2 = blockPos.offset(this.moveDirection, n))) > -1) {
                this.func_177255_a(\u26033, \u2603);
                for (\u2603 = 0; \u2603 <= \u2603 + \u26033; ++\u2603) {
                    BlockPos blockPos3 = this.toMove.get(\u2603);
                    if (this.world.getBlockState(blockPos3).getBlock() != Blocks.slime_block || this.func_177250_b(blockPos3)) continue;
                    return false;
                }
                return true;
            }
            \u26034 = this.world.getBlockState(blockPos2).getBlock();
            if (\u26034.getMaterial() == Material.air) {
                return true;
            }
            if (!BlockPistonBase.canPush(\u26034, this.world, blockPos2, this.moveDirection, true) || blockPos2.equals(this.pistonPos)) {
                return false;
            }
            if (\u26034.getMobilityFlag() == 1) {
                this.toDestroy.add(blockPos2);
                return true;
            }
            if (this.toMove.size() >= 12) {
                return false;
            }
            this.toMove.add(blockPos2);
            ++\u26033;
            ++n;
        }
    }

    private void func_177255_a(int n, int n2) {
        ArrayList arrayList = Lists.newArrayList();
        \u2603 = Lists.newArrayList();
        \u2603 = Lists.newArrayList();
        arrayList.addAll(this.toMove.subList(0, n2));
        \u2603.addAll(this.toMove.subList(this.toMove.size() - n, this.toMove.size()));
        \u2603.addAll(this.toMove.subList(n2, this.toMove.size() - n));
        this.toMove.clear();
        this.toMove.addAll(arrayList);
        this.toMove.addAll(\u2603);
        this.toMove.addAll(\u2603);
    }

    private boolean func_177250_b(BlockPos blockPos) {
        for (EnumFacing enumFacing : EnumFacing.values()) {
            if (enumFacing.getAxis() == this.moveDirection.getAxis() || this.func_177251_a(blockPos.offset(enumFacing))) continue;
            return false;
        }
        return true;
    }

    public List<BlockPos> getBlocksToMove() {
        return this.toMove;
    }

    public List<BlockPos> getBlocksToDestroy() {
        return this.toDestroy;
    }
}

