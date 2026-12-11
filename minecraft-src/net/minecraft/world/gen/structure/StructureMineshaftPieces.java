/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

public class StructureMineshaftPieces {
    private static final List<WeightedRandomChestContent> CHEST_CONTENT_WEIGHT_LIST = Lists.newArrayList((Object[])new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10), new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5), new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5), new WeightedRandomChestContent(Items.dye, EnumDyeColor.BLUE.getDyeDamage(), 4, 9, 5), new WeightedRandomChestContent(Items.diamond, 0, 1, 2, 3), new WeightedRandomChestContent(Items.coal, 0, 3, 8, 10), new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15), new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 1), new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.rail), 0, 4, 8, 1), new WeightedRandomChestContent(Items.melon_seeds, 0, 2, 4, 10), new WeightedRandomChestContent(Items.pumpkin_seeds, 0, 2, 4, 10), new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 3), new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1)});

    public static void registerStructurePieces() {
        MapGenStructureIO.registerStructureComponent(Corridor.class, "MSCorridor");
        MapGenStructureIO.registerStructureComponent(Cross.class, "MSCrossing");
        MapGenStructureIO.registerStructureComponent(Room.class, "MSRoom");
        MapGenStructureIO.registerStructureComponent(Stairs.class, "MSStairs");
    }

    private static StructureComponent func_175892_a(List<StructureComponent> list2, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
        int n5;
        n5 = random.nextInt(100);
        if (n5 >= 80) {
            StructureBoundingBox structureBoundingBox = Cross.func_175813_a(list2, random, n, n2, n3, enumFacing);
            if (structureBoundingBox != null) {
                return new Cross(n4, random, structureBoundingBox, enumFacing);
            }
        } else if (n5 >= 70) {
            StructureBoundingBox structureBoundingBox = Stairs.func_175812_a(list2, random, n, n2, n3, enumFacing);
            if (structureBoundingBox != null) {
                return new Stairs(n4, random, structureBoundingBox, enumFacing);
            }
        } else {
            List<StructureComponent> list2;
            StructureBoundingBox \u26032 = Corridor.func_175814_a(list2, random, n, n2, n3, enumFacing);
            if (\u26032 != null) {
                return new Corridor(n4, random, \u26032, enumFacing);
            }
        }
        return null;
    }

    private static StructureComponent func_175890_b(StructureComponent structureComponent, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
        if (n4 > 8) {
            return null;
        }
        if (Math.abs(n - structureComponent.getBoundingBox().minX) > 80 || Math.abs(n3 - structureComponent.getBoundingBox().minZ) > 80) {
            return null;
        }
        StructureComponent structureComponent2 = StructureMineshaftPieces.func_175892_a(list, random, n, n2, n3, enumFacing, n4 + 1);
        if (structureComponent2 != null) {
            list.add(structureComponent2);
            structureComponent2.buildComponent(structureComponent, list, random);
        }
        return structureComponent2;
    }

    public static class Stairs
    extends StructureComponent {
        public Stairs() {
        }

        public Stairs(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.boundingBox = structureBoundingBox;
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
        }

        public static StructureBoundingBox func_175812_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
            StructureBoundingBox structureBoundingBox = new StructureBoundingBox(n, n2 - 5, n3, n, n2 + 2, n3);
            switch (enumFacing) {
                case NORTH: {
                    structureBoundingBox.maxX = n + 2;
                    structureBoundingBox.minZ = n3 - 8;
                    break;
                }
                case SOUTH: {
                    structureBoundingBox.maxX = n + 2;
                    structureBoundingBox.maxZ = n3 + 8;
                    break;
                }
                case WEST: {
                    structureBoundingBox.minX = n - 8;
                    structureBoundingBox.maxZ = n3 + 2;
                    break;
                }
                case EAST: {
                    structureBoundingBox.maxX = n + 8;
                    structureBoundingBox.maxZ = n3 + 2;
                }
            }
            if (StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return structureBoundingBox;
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            int n = this.getComponentType();
            if (this.coordBaseMode != null) {
                switch (this.coordBaseMode) {
                    case NORTH: {
                        StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, n);
                        break;
                    }
                    case SOUTH: {
                        StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n);
                        break;
                    }
                    case WEST: {
                        StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.WEST, n);
                        break;
                    }
                    case EAST: {
                        StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ, EnumFacing.EAST, n);
                    }
                }
            }
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithBlocks(world, structureBoundingBox, 0, 5, 0, 2, 7, 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 7, 2, 2, 8, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            for (int i = 0; i < 5; ++i) {
                this.fillWithBlocks(world, structureBoundingBox, 0, 5 - i - (i < 4 ? 1 : 0), 2 + i, 2, 7 - i, 2 + i, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            return true;
        }
    }

    public static class Cross
    extends StructureComponent {
        private EnumFacing corridorDirection;
        private boolean isMultipleFloors;

        public Cross() {
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            nBTTagCompound.setBoolean("tf", this.isMultipleFloors);
            nBTTagCompound.setInteger("D", this.corridorDirection.getHorizontalIndex());
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            this.isMultipleFloors = nBTTagCompound.getBoolean("tf");
            this.corridorDirection = EnumFacing.getHorizontal(nBTTagCompound.getInteger("D"));
        }

        public Cross(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.corridorDirection = enumFacing;
            this.boundingBox = structureBoundingBox;
            this.isMultipleFloors = structureBoundingBox.getYSize() > 3;
        }

        public static StructureBoundingBox func_175813_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
            StructureBoundingBox structureBoundingBox = new StructureBoundingBox(n, n2, n3, n, n2 + 2, n3);
            if (random.nextInt(4) == 0) {
                structureBoundingBox.maxY += 4;
            }
            switch (enumFacing) {
                case NORTH: {
                    structureBoundingBox.minX = n - 1;
                    structureBoundingBox.maxX = n + 3;
                    structureBoundingBox.minZ = n3 - 4;
                    break;
                }
                case SOUTH: {
                    structureBoundingBox.minX = n - 1;
                    structureBoundingBox.maxX = n + 3;
                    structureBoundingBox.maxZ = n3 + 4;
                    break;
                }
                case WEST: {
                    structureBoundingBox.minX = n - 4;
                    structureBoundingBox.minZ = n3 - 1;
                    structureBoundingBox.maxZ = n3 + 3;
                    break;
                }
                case EAST: {
                    structureBoundingBox.maxX = n + 4;
                    structureBoundingBox.minZ = n3 - 1;
                    structureBoundingBox.maxZ = n3 + 3;
                }
            }
            if (StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return structureBoundingBox;
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            int n = this.getComponentType();
            switch (this.corridorDirection) {
                case NORTH: {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, n);
                    break;
                }
                case SOUTH: {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, n);
                    break;
                }
                case WEST: {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.WEST, n);
                    break;
                }
                case EAST: {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n);
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, EnumFacing.EAST, n);
                }
            }
            if (this.isMultipleFloors) {
                if (random.nextBoolean()) {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ - 1, EnumFacing.NORTH, n);
                }
                if (random.nextBoolean()) {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, EnumFacing.WEST, n);
                }
                if (random.nextBoolean()) {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.minZ + 1, EnumFacing.EAST, n);
                }
                if (random.nextBoolean()) {
                    StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + 1, this.boundingBox.minY + 3 + 1, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n);
                }
            }
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            if (this.isMultipleFloors) {
                this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ, this.boundingBox.maxX - 1, this.boundingBox.minY + 3 - 1, this.boundingBox.maxZ, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ + 1, this.boundingBox.maxX, this.boundingBox.minY + 3 - 1, this.boundingBox.maxZ - 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX + 1, this.boundingBox.maxY - 2, this.boundingBox.minZ, this.boundingBox.maxX - 1, this.boundingBox.maxY, this.boundingBox.maxZ, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX, this.boundingBox.maxY - 2, this.boundingBox.minZ + 1, this.boundingBox.maxX, this.boundingBox.maxY, this.boundingBox.maxZ - 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX + 1, this.boundingBox.minY + 3, this.boundingBox.minZ + 1, this.boundingBox.maxX - 1, this.boundingBox.minY + 3, this.boundingBox.maxZ - 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            } else {
                this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ, this.boundingBox.maxX - 1, this.boundingBox.maxY, this.boundingBox.maxZ, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ + 1, this.boundingBox.maxX, this.boundingBox.maxY, this.boundingBox.maxZ - 1, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.minZ + 1, this.boundingBox.minX + 1, this.boundingBox.maxY, this.boundingBox.minZ + 1, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX + 1, this.boundingBox.minY, this.boundingBox.maxZ - 1, this.boundingBox.minX + 1, this.boundingBox.maxY, this.boundingBox.maxZ - 1, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.maxX - 1, this.boundingBox.minY, this.boundingBox.minZ + 1, this.boundingBox.maxX - 1, this.boundingBox.maxY, this.boundingBox.minZ + 1, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.maxX - 1, this.boundingBox.minY, this.boundingBox.maxZ - 1, this.boundingBox.maxX - 1, this.boundingBox.maxY, this.boundingBox.maxZ - 1, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
            for (int i = this.boundingBox.minX; i <= this.boundingBox.maxX; ++i) {
                for (\u2603 = this.boundingBox.minZ; \u2603 <= this.boundingBox.maxZ; ++\u2603) {
                    if (this.getBlockStateFromPos(world, i, this.boundingBox.minY - 1, \u2603, structureBoundingBox).getBlock().getMaterial() != Material.air) continue;
                    this.setBlockState(world, Blocks.planks.getDefaultState(), i, this.boundingBox.minY - 1, \u2603, structureBoundingBox);
                }
            }
            return true;
        }
    }

    public static class Corridor
    extends StructureComponent {
        private boolean hasRails;
        private boolean hasSpiders;
        private boolean spawnerPlaced;
        private int sectionCount;

        public Corridor() {
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            nBTTagCompound.setBoolean("hr", this.hasRails);
            nBTTagCompound.setBoolean("sc", this.hasSpiders);
            nBTTagCompound.setBoolean("hps", this.spawnerPlaced);
            nBTTagCompound.setInteger("Num", this.sectionCount);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            this.hasRails = nBTTagCompound.getBoolean("hr");
            this.hasSpiders = nBTTagCompound.getBoolean("sc");
            this.spawnerPlaced = nBTTagCompound.getBoolean("hps");
            this.sectionCount = nBTTagCompound.getInteger("Num");
        }

        public Corridor(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.boundingBox = structureBoundingBox;
            this.hasRails = random.nextInt(3) == 0;
            this.hasSpiders = !this.hasRails && random.nextInt(23) == 0;
            this.sectionCount = this.coordBaseMode == EnumFacing.NORTH || this.coordBaseMode == EnumFacing.SOUTH ? structureBoundingBox.getZSize() / 5 : structureBoundingBox.getXSize() / 5;
        }

        public static StructureBoundingBox func_175814_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
            int n4;
            StructureBoundingBox structureBoundingBox = new StructureBoundingBox(n, n2, n3, n, n2 + 2, n3);
            for (n4 = random.nextInt(3) + 2; n4 > 0; --n4) {
                \u2603 = n4 * 5;
                switch (enumFacing) {
                    case NORTH: {
                        structureBoundingBox.maxX = n + 2;
                        structureBoundingBox.minZ = n3 - (\u2603 - 1);
                        break;
                    }
                    case SOUTH: {
                        structureBoundingBox.maxX = n + 2;
                        structureBoundingBox.maxZ = n3 + (\u2603 - 1);
                        break;
                    }
                    case WEST: {
                        structureBoundingBox.minX = n - (\u2603 - 1);
                        structureBoundingBox.maxZ = n3 + 2;
                        break;
                    }
                    case EAST: {
                        structureBoundingBox.maxX = n + (\u2603 - 1);
                        structureBoundingBox.maxZ = n3 + 2;
                    }
                }
                if (StructureComponent.findIntersecting(list, structureBoundingBox) == null) break;
            }
            if (n4 > 0) {
                return structureBoundingBox;
            }
            return null;
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            block25: {
                int n = this.getComponentType();
                \u2603 = random.nextInt(4);
                if (this.coordBaseMode != null) {
                    switch (this.coordBaseMode) {
                        case NORTH: {
                            if (\u2603 <= 1) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ - 1, this.coordBaseMode, n);
                                break;
                            }
                            if (\u2603 == 2) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ, EnumFacing.WEST, n);
                                break;
                            }
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ, EnumFacing.EAST, n);
                            break;
                        }
                        case SOUTH: {
                            if (\u2603 <= 1) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.maxZ + 1, this.coordBaseMode, n);
                                break;
                            }
                            if (\u2603 == 2) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.maxZ - 3, EnumFacing.WEST, n);
                                break;
                            }
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.maxZ - 3, EnumFacing.EAST, n);
                            break;
                        }
                        case WEST: {
                            if (\u2603 <= 1) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ, this.coordBaseMode, n);
                                break;
                            }
                            if (\u2603 == 2) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ - 1, EnumFacing.NORTH, n);
                                break;
                            }
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n);
                            break;
                        }
                        case EAST: {
                            if (\u2603 <= 1) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ, this.coordBaseMode, n);
                                break;
                            }
                            if (\u2603 == 2) {
                                StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX - 3, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.minZ - 1, EnumFacing.NORTH, n);
                                break;
                            }
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX - 3, this.boundingBox.minY - 1 + random.nextInt(3), this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n);
                        }
                    }
                }
                if (n >= 8) break block25;
                if (this.coordBaseMode == EnumFacing.NORTH || this.coordBaseMode == EnumFacing.SOUTH) {
                    \u2603 = this.boundingBox.minZ + 3;
                    while (\u2603 + 3 <= this.boundingBox.maxZ) {
                        \u2603 = random.nextInt(5);
                        if (\u2603 == 0) {
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY, \u2603, EnumFacing.WEST, n + 1);
                        } else if (\u2603 == 1) {
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY, \u2603, EnumFacing.EAST, n + 1);
                        }
                        \u2603 += 5;
                    }
                } else {
                    \u2603 = this.boundingBox.minX + 3;
                    while (\u2603 + 3 <= this.boundingBox.maxX) {
                        \u2603 = random.nextInt(5);
                        if (\u2603 == 0) {
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, \u2603, this.boundingBox.minY, this.boundingBox.minZ - 1, EnumFacing.NORTH, n + 1);
                        } else if (\u2603 == 1) {
                            StructureMineshaftPieces.func_175890_b(structureComponent, list, random, \u2603, this.boundingBox.minY, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n + 1);
                        }
                        \u2603 += 5;
                    }
                }
            }
        }

        @Override
        protected boolean generateChestContents(World world, StructureBoundingBox structureBoundingBox, Random random, int n, int n2, int n3, List<WeightedRandomChestContent> list, int n4) {
            BlockPos blockPos = new BlockPos(this.getXWithOffset(n, n3), this.getYWithOffset(n2), this.getZWithOffset(n, n3));
            if (structureBoundingBox.isVecInside(blockPos) && world.getBlockState(blockPos).getBlock().getMaterial() == Material.air) {
                int n5 = random.nextBoolean() ? 1 : 0;
                world.setBlockState(blockPos, Blocks.rail.getStateFromMeta(this.getMetadataWithOffset(Blocks.rail, n5)), 2);
                EntityMinecartChest \u26032 = new EntityMinecartChest(world, (float)blockPos.getX() + 0.5f, (float)blockPos.getY() + 0.5f, (float)blockPos.getZ() + 0.5f);
                WeightedRandomChestContent.generateChestContents(random, list, \u26032, n4);
                world.spawnEntityInWorld(\u26032);
                return true;
            }
            return false;
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            int n;
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            boolean bl = false;
            int \u26032 = 2;
            \u2603 = false;
            int \u26033 = 2;
            int \u26034 = this.sectionCount * 5 - 1;
            this.fillWithBlocks(world, structureBoundingBox, 0, 0, 0, 2, 1, \u26034, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.func_175805_a(world, structureBoundingBox, random, 0.8f, 0, 2, 0, 2, 2, \u26034, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            if (this.hasSpiders) {
                this.func_175805_a(world, structureBoundingBox, random, 0.6f, 0, 0, 0, 2, 1, \u26034, Blocks.web.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            for (n = 0; n < this.sectionCount; ++n) {
                \u2603 = 2 + n * 5;
                this.fillWithBlocks(world, structureBoundingBox, 0, 0, \u2603, 0, 1, \u2603, Blocks.oak_fence.getDefaultState(), Blocks.air.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 2, 0, \u2603, 2, 1, \u2603, Blocks.oak_fence.getDefaultState(), Blocks.air.getDefaultState(), false);
                if (random.nextInt(4) == 0) {
                    this.fillWithBlocks(world, structureBoundingBox, 0, 2, \u2603, 0, 2, \u2603, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
                    this.fillWithBlocks(world, structureBoundingBox, 2, 2, \u2603, 2, 2, \u2603, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
                } else {
                    this.fillWithBlocks(world, structureBoundingBox, 0, 2, \u2603, 2, 2, \u2603, Blocks.planks.getDefaultState(), Blocks.air.getDefaultState(), false);
                }
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 0, 2, \u2603 - 1, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 2, 2, \u2603 - 1, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 0, 2, \u2603 + 1, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 2, 2, \u2603 + 1, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05f, 0, 2, \u2603 - 2, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05f, 2, 2, \u2603 - 2, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05f, 0, 2, \u2603 + 2, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05f, 2, 2, \u2603 + 2, Blocks.web.getDefaultState());
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05f, 1, 2, \u2603 - 1, Blocks.torch.getStateFromMeta(EnumFacing.UP.getIndex()));
                this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.05f, 1, 2, \u2603 + 1, Blocks.torch.getStateFromMeta(EnumFacing.UP.getIndex()));
                if (random.nextInt(100) == 0) {
                    this.generateChestContents(world, structureBoundingBox, random, 2, 0, \u2603 - 1, WeightedRandomChestContent.func_177629_a(CHEST_CONTENT_WEIGHT_LIST, Items.enchanted_book.getRandom(random)), 3 + random.nextInt(4));
                }
                if (random.nextInt(100) == 0) {
                    this.generateChestContents(world, structureBoundingBox, random, 0, 0, \u2603 + 1, WeightedRandomChestContent.func_177629_a(CHEST_CONTENT_WEIGHT_LIST, Items.enchanted_book.getRandom(random)), 3 + random.nextInt(4));
                }
                if (!this.hasSpiders || this.spawnerPlaced) continue;
                \u2603 = this.getYWithOffset(0);
                \u2603 = \u2603 - 1 + random.nextInt(3);
                \u26036 = this.getXWithOffset(1, \u2603);
                BlockPos blockPos = new BlockPos(\u26036, \u2603, \u2603 = this.getZWithOffset(1, \u2603));
                if (!structureBoundingBox.isVecInside(blockPos)) continue;
                this.spawnerPlaced = true;
                world.setBlockState(blockPos, Blocks.mob_spawner.getDefaultState(), 2);
                TileEntity \u26035 = world.getTileEntity(blockPos);
                if (!(\u26035 instanceof TileEntityMobSpawner)) continue;
                ((TileEntityMobSpawner)\u26035).getSpawnerBaseLogic().setEntityName("CaveSpider");
            }
            for (n = 0; n <= 2; ++n) {
                for (\u2603 = 0; \u2603 <= \u26034; ++\u2603) {
                    \u2603 = -1;
                    IBlockState iBlockState = this.getBlockStateFromPos(world, n, \u2603, \u2603, structureBoundingBox);
                    if (iBlockState.getBlock().getMaterial() != Material.air) continue;
                    int \u26036 = -1;
                    this.setBlockState(world, Blocks.planks.getDefaultState(), n, \u26036, \u2603, structureBoundingBox);
                }
            }
            if (this.hasRails) {
                for (n = 0; n <= \u26034; ++n) {
                    IBlockState iBlockState = this.getBlockStateFromPos(world, 1, -1, n, structureBoundingBox);
                    if (iBlockState.getBlock().getMaterial() == Material.air || !iBlockState.getBlock().isFullBlock()) continue;
                    this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.7f, 1, 0, n, Blocks.rail.getStateFromMeta(this.getMetadataWithOffset(Blocks.rail, 0)));
                }
            }
            return true;
        }
    }

    public static class Room
    extends StructureComponent {
        private List<StructureBoundingBox> roomsLinkedToTheRoom = Lists.newLinkedList();

        public Room() {
        }

        public Room(int n, Random random, int n2, int n3) {
            super(n);
            this.boundingBox = new StructureBoundingBox(n2, 50, n3, n2 + 7 + random.nextInt(6), 54 + random.nextInt(6), n3 + 7 + random.nextInt(6));
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            int n;
            StructureBoundingBox \u26032;
            StructureComponent structureComponent2;
            int n2 = this.getComponentType();
            \u2603 = this.boundingBox.getYSize() - 3 - 1;
            if (\u2603 <= 0) {
                \u2603 = 1;
            }
            for (n = 0; n < this.boundingBox.getXSize() && (n += random.nextInt(this.boundingBox.getXSize())) + 3 <= this.boundingBox.getXSize(); n += 4) {
                structureComponent2 = StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + n, this.boundingBox.minY + random.nextInt(\u2603) + 1, this.boundingBox.minZ - 1, EnumFacing.NORTH, n2);
                if (structureComponent2 == null) continue;
                \u26032 = structureComponent2.getBoundingBox();
                this.roomsLinkedToTheRoom.add(new StructureBoundingBox(\u26032.minX, \u26032.minY, this.boundingBox.minZ, \u26032.maxX, \u26032.maxY, this.boundingBox.minZ + 1));
            }
            for (n = 0; n < this.boundingBox.getXSize() && (n += random.nextInt(this.boundingBox.getXSize())) + 3 <= this.boundingBox.getXSize(); n += 4) {
                structureComponent2 = StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX + n, this.boundingBox.minY + random.nextInt(\u2603) + 1, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, n2);
                if (structureComponent2 == null) continue;
                \u26032 = structureComponent2.getBoundingBox();
                this.roomsLinkedToTheRoom.add(new StructureBoundingBox(\u26032.minX, \u26032.minY, this.boundingBox.maxZ - 1, \u26032.maxX, \u26032.maxY, this.boundingBox.maxZ));
            }
            for (n = 0; n < this.boundingBox.getZSize() && (n += random.nextInt(this.boundingBox.getZSize())) + 3 <= this.boundingBox.getZSize(); n += 4) {
                structureComponent2 = StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.minX - 1, this.boundingBox.minY + random.nextInt(\u2603) + 1, this.boundingBox.minZ + n, EnumFacing.WEST, n2);
                if (structureComponent2 == null) continue;
                \u26032 = structureComponent2.getBoundingBox();
                this.roomsLinkedToTheRoom.add(new StructureBoundingBox(this.boundingBox.minX, \u26032.minY, \u26032.minZ, this.boundingBox.minX + 1, \u26032.maxY, \u26032.maxZ));
            }
            for (n = 0; n < this.boundingBox.getZSize() && (n += random.nextInt(this.boundingBox.getZSize())) + 3 <= this.boundingBox.getZSize(); n += 4) {
                structureComponent2 = StructureMineshaftPieces.func_175890_b(structureComponent, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY + random.nextInt(\u2603) + 1, this.boundingBox.minZ + n, EnumFacing.EAST, n2);
                if (structureComponent2 == null) continue;
                \u26032 = structureComponent2.getBoundingBox();
                this.roomsLinkedToTheRoom.add(new StructureBoundingBox(this.boundingBox.maxX - 1, \u26032.minY, \u26032.minZ, this.boundingBox.maxX, \u26032.maxY, \u26032.maxZ));
            }
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX, this.boundingBox.minY, this.boundingBox.minZ, this.boundingBox.maxX, this.boundingBox.minY, this.boundingBox.maxZ, Blocks.dirt.getDefaultState(), Blocks.air.getDefaultState(), true);
            this.fillWithBlocks(world, structureBoundingBox, this.boundingBox.minX, this.boundingBox.minY + 1, this.boundingBox.minZ, this.boundingBox.maxX, Math.min(this.boundingBox.minY + 3, this.boundingBox.maxY), this.boundingBox.maxZ, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            for (StructureBoundingBox structureBoundingBox2 : this.roomsLinkedToTheRoom) {
                this.fillWithBlocks(world, structureBoundingBox, structureBoundingBox2.minX, structureBoundingBox2.maxY - 2, structureBoundingBox2.minZ, structureBoundingBox2.maxX, structureBoundingBox2.maxY, structureBoundingBox2.maxZ, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            this.randomlyRareFillWithBlocks(world, structureBoundingBox, this.boundingBox.minX, this.boundingBox.minY + 4, this.boundingBox.minZ, this.boundingBox.maxX, this.boundingBox.maxY, this.boundingBox.maxZ, Blocks.air.getDefaultState(), false);
            return true;
        }

        @Override
        public void func_181138_a(int n, int n2, int n3) {
            super.func_181138_a(n, n2, n3);
            for (StructureBoundingBox structureBoundingBox : this.roomsLinkedToTheRoom) {
                structureBoundingBox.offset(n, n2, n3);
            }
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound2) {
            NBTTagCompound nBTTagCompound2;
            NBTTagList nBTTagList = new NBTTagList();
            for (StructureBoundingBox structureBoundingBox : this.roomsLinkedToTheRoom) {
                nBTTagList.appendTag(structureBoundingBox.toNBTTagIntArray());
            }
            nBTTagCompound2.setTag("Entrances", nBTTagList);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            NBTTagList nBTTagList = nBTTagCompound.getTagList("Entrances", 11);
            for (int i = 0; i < nBTTagList.tagCount(); ++i) {
                this.roomsLinkedToTheRoom.add(new StructureBoundingBox(nBTTagList.getIntArrayAt(i)));
            }
        }
    }
}

