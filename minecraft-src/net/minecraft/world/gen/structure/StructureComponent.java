/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemDoor;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;

public abstract class StructureComponent {
    protected StructureBoundingBox boundingBox;
    protected EnumFacing coordBaseMode;
    protected int componentType;

    public StructureComponent() {
    }

    protected StructureComponent(int n) {
        this.componentType = n;
    }

    public NBTTagCompound createStructureBaseNBT() {
        NBTTagCompound nBTTagCompound = new NBTTagCompound();
        nBTTagCompound.setString("id", MapGenStructureIO.getStructureComponentName(this));
        nBTTagCompound.setTag("BB", this.boundingBox.toNBTTagIntArray());
        nBTTagCompound.setInteger("O", this.coordBaseMode == null ? -1 : this.coordBaseMode.getHorizontalIndex());
        nBTTagCompound.setInteger("GD", this.componentType);
        this.writeStructureToNBT(nBTTagCompound);
        return nBTTagCompound;
    }

    protected abstract void writeStructureToNBT(NBTTagCompound var1);

    public void readStructureBaseNBT(World world, NBTTagCompound nBTTagCompound) {
        if (nBTTagCompound.hasKey("BB")) {
            this.boundingBox = new StructureBoundingBox(nBTTagCompound.getIntArray("BB"));
        }
        this.coordBaseMode = (\u2603 = nBTTagCompound.getInteger("O")) == -1 ? null : EnumFacing.getHorizontal(\u2603);
        this.componentType = nBTTagCompound.getInteger("GD");
        this.readStructureFromNBT(nBTTagCompound);
    }

    protected abstract void readStructureFromNBT(NBTTagCompound var1);

    public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
    }

    public abstract boolean addComponentParts(World var1, Random var2, StructureBoundingBox var3);

    public StructureBoundingBox getBoundingBox() {
        return this.boundingBox;
    }

    public int getComponentType() {
        return this.componentType;
    }

    public static StructureComponent findIntersecting(List<StructureComponent> list, StructureBoundingBox structureBoundingBox) {
        for (StructureComponent structureComponent : list) {
            if (structureComponent.getBoundingBox() == null || !structureComponent.getBoundingBox().intersectsWith(structureBoundingBox)) continue;
            return structureComponent;
        }
        return null;
    }

    public BlockPos getBoundingBoxCenter() {
        return new BlockPos(this.boundingBox.getCenter());
    }

    protected boolean isLiquidInStructureBoundingBox(World world, StructureBoundingBox structureBoundingBox) {
        int n = Math.max(this.boundingBox.minX - 1, structureBoundingBox.minX);
        \u2603 = Math.max(this.boundingBox.minY - 1, structureBoundingBox.minY);
        \u2603 = Math.max(this.boundingBox.minZ - 1, structureBoundingBox.minZ);
        \u2603 = Math.min(this.boundingBox.maxX + 1, structureBoundingBox.maxX);
        \u2603 = Math.min(this.boundingBox.maxY + 1, structureBoundingBox.maxY);
        \u2603 = Math.min(this.boundingBox.maxZ + 1, structureBoundingBox.maxZ);
        BlockPos.MutableBlockPos \u26032 = new BlockPos.MutableBlockPos();
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                if (world.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }
                if (!world.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock().getMaterial().isLiquid()) continue;
                return true;
            }
        }
        for (\u2603 = n; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                if (world.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }
                if (!world.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock().getMaterial().isLiquid()) continue;
                return true;
            }
        }
        for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
            for (\u2603 = \u2603; \u2603 <= \u2603; ++\u2603) {
                if (world.getBlockState(\u26032.set(n, \u2603, \u2603)).getBlock().getMaterial().isLiquid()) {
                    return true;
                }
                if (!world.getBlockState(\u26032.set(\u2603, \u2603, \u2603)).getBlock().getMaterial().isLiquid()) continue;
                return true;
            }
        }
        return false;
    }

    protected int getXWithOffset(int n, int n2) {
        if (this.coordBaseMode == null) {
            return n;
        }
        switch (this.coordBaseMode) {
            case NORTH: 
            case SOUTH: {
                return this.boundingBox.minX + n;
            }
            case WEST: {
                return this.boundingBox.maxX - n2;
            }
            case EAST: {
                return this.boundingBox.minX + n2;
            }
        }
        return n;
    }

    protected int getYWithOffset(int n) {
        if (this.coordBaseMode == null) {
            return n;
        }
        return n + this.boundingBox.minY;
    }

    protected int getZWithOffset(int n, int n2) {
        if (this.coordBaseMode == null) {
            return n2;
        }
        switch (this.coordBaseMode) {
            case NORTH: {
                return this.boundingBox.maxZ - n2;
            }
            case SOUTH: {
                return this.boundingBox.minZ + n2;
            }
            case WEST: 
            case EAST: {
                return this.boundingBox.minZ + n;
            }
        }
        return n2;
    }

    protected int getMetadataWithOffset(Block block2, int n) {
        Block block2;
        if (block2 == Blocks.rail) {
            if (this.coordBaseMode == EnumFacing.WEST || this.coordBaseMode == EnumFacing.EAST) {
                if (n == 1) {
                    return 0;
                }
                return 1;
            }
        } else if (block2 instanceof BlockDoor) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
                if (n == 0) {
                    return 2;
                }
                if (n == 2) {
                    return 0;
                }
            } else {
                if (this.coordBaseMode == EnumFacing.WEST) {
                    return n + 1 & 3;
                }
                if (this.coordBaseMode == EnumFacing.EAST) {
                    return n + 3 & 3;
                }
            }
        } else if (block2 == Blocks.stone_stairs || block2 == Blocks.oak_stairs || block2 == Blocks.nether_brick_stairs || block2 == Blocks.stone_brick_stairs || block2 == Blocks.sandstone_stairs) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
                if (n == 2) {
                    return 3;
                }
                if (n == 3) {
                    return 2;
                }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
                if (n == 0) {
                    return 2;
                }
                if (n == 1) {
                    return 3;
                }
                if (n == 2) {
                    return 0;
                }
                if (n == 3) {
                    return 1;
                }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
                if (n == 0) {
                    return 2;
                }
                if (n == 1) {
                    return 3;
                }
                if (n == 2) {
                    return 1;
                }
                if (n == 3) {
                    return 0;
                }
            }
        } else if (block2 == Blocks.ladder) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
                if (n == EnumFacing.NORTH.getIndex()) {
                    return EnumFacing.SOUTH.getIndex();
                }
                if (n == EnumFacing.SOUTH.getIndex()) {
                    return EnumFacing.NORTH.getIndex();
                }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
                if (n == EnumFacing.NORTH.getIndex()) {
                    return EnumFacing.WEST.getIndex();
                }
                if (n == EnumFacing.SOUTH.getIndex()) {
                    return EnumFacing.EAST.getIndex();
                }
                if (n == EnumFacing.WEST.getIndex()) {
                    return EnumFacing.NORTH.getIndex();
                }
                if (n == EnumFacing.EAST.getIndex()) {
                    return EnumFacing.SOUTH.getIndex();
                }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
                if (n == EnumFacing.NORTH.getIndex()) {
                    return EnumFacing.EAST.getIndex();
                }
                if (n == EnumFacing.SOUTH.getIndex()) {
                    return EnumFacing.WEST.getIndex();
                }
                if (n == EnumFacing.WEST.getIndex()) {
                    return EnumFacing.NORTH.getIndex();
                }
                if (n == EnumFacing.EAST.getIndex()) {
                    return EnumFacing.SOUTH.getIndex();
                }
            }
        } else if (block2 == Blocks.stone_button) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
                if (n == 3) {
                    return 4;
                }
                if (n == 4) {
                    return 3;
                }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
                if (n == 3) {
                    return 1;
                }
                if (n == 4) {
                    return 2;
                }
                if (n == 2) {
                    return 3;
                }
                if (n == 1) {
                    return 4;
                }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
                if (n == 3) {
                    return 2;
                }
                if (n == 4) {
                    return 1;
                }
                if (n == 2) {
                    return 3;
                }
                if (n == 1) {
                    return 4;
                }
            }
        } else if (block2 == Blocks.tripwire_hook || block2 instanceof BlockDirectional) {
            EnumFacing enumFacing = EnumFacing.getHorizontal(n);
            if (this.coordBaseMode == EnumFacing.SOUTH) {
                if (enumFacing == EnumFacing.SOUTH || enumFacing == EnumFacing.NORTH) {
                    return enumFacing.getOpposite().getHorizontalIndex();
                }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
                if (enumFacing == EnumFacing.NORTH) {
                    return EnumFacing.WEST.getHorizontalIndex();
                }
                if (enumFacing == EnumFacing.SOUTH) {
                    return EnumFacing.EAST.getHorizontalIndex();
                }
                if (enumFacing == EnumFacing.WEST) {
                    return EnumFacing.NORTH.getHorizontalIndex();
                }
                if (enumFacing == EnumFacing.EAST) {
                    return EnumFacing.SOUTH.getHorizontalIndex();
                }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
                if (enumFacing == EnumFacing.NORTH) {
                    return EnumFacing.EAST.getHorizontalIndex();
                }
                if (enumFacing == EnumFacing.SOUTH) {
                    return EnumFacing.WEST.getHorizontalIndex();
                }
                if (enumFacing == EnumFacing.WEST) {
                    return EnumFacing.NORTH.getHorizontalIndex();
                }
                if (enumFacing == EnumFacing.EAST) {
                    return EnumFacing.SOUTH.getHorizontalIndex();
                }
            }
        } else if (block2 == Blocks.piston || block2 == Blocks.sticky_piston || block2 == Blocks.lever || block2 == Blocks.dispenser) {
            if (this.coordBaseMode == EnumFacing.SOUTH) {
                if (n == EnumFacing.NORTH.getIndex() || n == EnumFacing.SOUTH.getIndex()) {
                    return EnumFacing.getFront(n).getOpposite().getIndex();
                }
            } else if (this.coordBaseMode == EnumFacing.WEST) {
                if (n == EnumFacing.NORTH.getIndex()) {
                    return EnumFacing.WEST.getIndex();
                }
                if (n == EnumFacing.SOUTH.getIndex()) {
                    return EnumFacing.EAST.getIndex();
                }
                if (n == EnumFacing.WEST.getIndex()) {
                    return EnumFacing.NORTH.getIndex();
                }
                if (n == EnumFacing.EAST.getIndex()) {
                    return EnumFacing.SOUTH.getIndex();
                }
            } else if (this.coordBaseMode == EnumFacing.EAST) {
                if (n == EnumFacing.NORTH.getIndex()) {
                    return EnumFacing.EAST.getIndex();
                }
                if (n == EnumFacing.SOUTH.getIndex()) {
                    return EnumFacing.WEST.getIndex();
                }
                if (n == EnumFacing.WEST.getIndex()) {
                    return EnumFacing.NORTH.getIndex();
                }
                if (n == EnumFacing.EAST.getIndex()) {
                    return EnumFacing.SOUTH.getIndex();
                }
            }
        }
        return n;
    }

    protected void setBlockState(World world, IBlockState iBlockState, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
        BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
        if (!structureBoundingBox.isVecInside(blockPos)) {
            return;
        }
        world.setBlockState(blockPos, iBlockState, 2);
    }

    protected IBlockState getBlockStateFromPos(World world, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
        int n4 = this.getXWithOffset(n, n3);
        BlockPos \u26032 = new BlockPos(n4, \u2603 = this.getYWithOffset(n2), \u2603 = this.getZWithOffset(n, n3));
        if (!structureBoundingBox.isVecInside(\u26032)) {
            return Blocks.air.getDefaultState();
        }
        return world.getBlockState(\u26032);
    }

    protected void fillWithAir(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6) {
        for (\u2603 = n2; \u2603 <= n5; ++\u2603) {
            for (\u2603 = n; \u2603 <= n4; ++\u2603) {
                for (\u2603 = n3; \u2603 <= n6; ++\u2603) {
                    this.setBlockState(world, Blocks.air.getDefaultState(), \u2603, \u2603, \u2603, structureBoundingBox);
                }
            }
        }
    }

    protected void fillWithBlocks(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, IBlockState iBlockState, IBlockState iBlockState2, boolean bl) {
        for (int i = n2; i <= n5; ++i) {
            for (\u2603 = n; \u2603 <= n4; ++\u2603) {
                for (\u2603 = n3; \u2603 <= n6; ++\u2603) {
                    if (bl && this.getBlockStateFromPos(world, \u2603, i, \u2603, structureBoundingBox).getBlock().getMaterial() == Material.air) continue;
                    if (i == n2 || i == n5 || \u2603 == n || \u2603 == n4 || \u2603 == n3 || \u2603 == n6) {
                        this.setBlockState(world, iBlockState, \u2603, i, \u2603, structureBoundingBox);
                        continue;
                    }
                    this.setBlockState(world, iBlockState2, \u2603, i, \u2603, structureBoundingBox);
                }
            }
        }
    }

    protected void fillWithRandomizedBlocks(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, boolean bl, Random random, BlockSelector blockSelector) {
        for (int i = n2; i <= n5; ++i) {
            for (\u2603 = n; \u2603 <= n4; ++\u2603) {
                for (\u2603 = n3; \u2603 <= n6; ++\u2603) {
                    if (bl && this.getBlockStateFromPos(world, \u2603, i, \u2603, structureBoundingBox).getBlock().getMaterial() == Material.air) continue;
                    blockSelector.selectBlocks(random, \u2603, i, \u2603, i == n2 || i == n5 || \u2603 == n || \u2603 == n4 || \u2603 == n3 || \u2603 == n6);
                    this.setBlockState(world, blockSelector.getBlockState(), \u2603, i, \u2603, structureBoundingBox);
                }
            }
        }
    }

    protected void func_175805_a(World world, StructureBoundingBox structureBoundingBox, Random random, float f, int n, int n2, int n3, int n4, int n5, int n6, IBlockState iBlockState, IBlockState iBlockState2, boolean bl) {
        for (int i = n2; i <= n5; ++i) {
            for (\u2603 = n; \u2603 <= n4; ++\u2603) {
                for (\u2603 = n3; \u2603 <= n6; ++\u2603) {
                    if (random.nextFloat() > f || bl && this.getBlockStateFromPos(world, \u2603, i, \u2603, structureBoundingBox).getBlock().getMaterial() == Material.air) continue;
                    if (i == n2 || i == n5 || \u2603 == n || \u2603 == n4 || \u2603 == n3 || \u2603 == n6) {
                        this.setBlockState(world, iBlockState, \u2603, i, \u2603, structureBoundingBox);
                        continue;
                    }
                    this.setBlockState(world, iBlockState2, \u2603, i, \u2603, structureBoundingBox);
                }
            }
        }
    }

    protected void randomlyPlaceBlock(World world, StructureBoundingBox structureBoundingBox, Random random, float f, int n, int n2, int n3, IBlockState iBlockState) {
        if (random.nextFloat() < f) {
            this.setBlockState(world, iBlockState, n, n2, n3, structureBoundingBox);
        }
    }

    protected void randomlyRareFillWithBlocks(World world, StructureBoundingBox structureBoundingBox, int n, int n2, int n3, int n4, int n5, int n6, IBlockState iBlockState, boolean bl) {
        float f = n4 - n + 1;
        \u2603 = n5 - n2 + 1;
        \u2603 = n6 - n3 + 1;
        \u2603 = (float)n + f / 2.0f;
        \u2603 = (float)n3 + \u2603 / 2.0f;
        for (int i = n2; i <= n5; ++i) {
            float f2 = (float)(i - n2) / \u2603;
            for (int j = n; j <= n4; ++j) {
                float f3 = ((float)j - \u2603) / (f * 0.5f);
                for (int k = n3; k <= n6; ++k) {
                    float f4 = ((float)k - \u2603) / (\u2603 * 0.5f);
                    if (bl && this.getBlockStateFromPos(world, j, i, k, structureBoundingBox).getBlock().getMaterial() == Material.air || !((\u2603 = f3 * f3 + f2 * f2 + f4 * f4) <= 1.05f)) continue;
                    this.setBlockState(world, iBlockState, j, i, k, structureBoundingBox);
                }
            }
        }
    }

    protected void clearCurrentPositionBlocksUpwards(World world, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
        BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
        if (!structureBoundingBox.isVecInside(blockPos)) {
            return;
        }
        while (!world.isAirBlock(blockPos) && blockPos.getY() < 255) {
            world.setBlockState(blockPos, Blocks.air.getDefaultState(), 2);
            blockPos = blockPos.up();
        }
    }

    protected void replaceAirAndLiquidDownwards(World world, IBlockState iBlockState, int n, int n2, int n3, StructureBoundingBox structureBoundingBox) {
        int n4 = this.getXWithOffset(n, n3);
        if (!structureBoundingBox.isVecInside(new BlockPos(n4, \u2603 = this.getYWithOffset(n2), \u2603 = this.getZWithOffset(n, n3)))) {
            return;
        }
        while ((world.isAirBlock(new BlockPos(n4, \u2603, \u2603)) || world.getBlockState(new BlockPos(n4, \u2603, \u2603)).getBlock().getMaterial().isLiquid()) && \u2603 > 1) {
            world.setBlockState(new BlockPos(n4, \u2603, \u2603), iBlockState, 2);
            --\u2603;
        }
    }

    protected boolean generateChestContents(World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, List<WeightedRandomChestContent> list, int n4) {
        BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
        if (structureBoundingBox.isVecInside(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.chest) {
            IBlockState iBlockState = Blocks.chest.getDefaultState();
            world.setBlockState(blockPos, Blocks.chest.correctFacing(world, blockPos, iBlockState), 2);
            TileEntity \u26032 = world.getTileEntity(blockPos);
            if (\u26032 instanceof TileEntityChest) {
                WeightedRandomChestContent.generateChestContents(random, list, (TileEntityChest)\u26032, n4);
            }
            return true;
        }
        return false;
    }

    protected boolean generateDispenserContents(World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, int n4, List<WeightedRandomChestContent> list, int n5) {
        BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
        if (structureBoundingBox.isVecInside(blockPos) && world.getBlockState(blockPos).getBlock() != Blocks.dispenser) {
            world.setBlockState(blockPos, Blocks.dispenser.getStateFromMeta(this.getMetadataWithOffset(Blocks.dispenser, n4)), 2);
            TileEntity tileEntity = world.getTileEntity(blockPos);
            if (tileEntity instanceof TileEntityDispenser) {
                WeightedRandomChestContent.generateDispenserContents(random, list, (TileEntityDispenser)tileEntity, n5);
            }
            return true;
        }
        return false;
    }

    protected void placeDoorCurrentPosition(World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
        BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
        if (structureBoundingBox.isVecInside(blockPos)) {
            ItemDoor.placeDoor(world, blockPos, enumFacing.rotateYCCW(), Blocks.oak_door);
        }
    }

    public void func_181138_a(int n, int n2, int n3) {
        this.boundingBox.offset(n, n2, n3);
    }

    public static abstract class BlockSelector {
        protected IBlockState blockstate = Blocks.air.getDefaultState();

        protected BlockSelector() {
        }

        public abstract void selectBlocks(Random var1, int var2, int var3, int var4, boolean var5);

        public IBlockState getBlockState() {
            return this.blockstate;
        }
    }
}

