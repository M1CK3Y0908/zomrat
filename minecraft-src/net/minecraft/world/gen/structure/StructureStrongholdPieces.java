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
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.BlockStoneBrick;
import net.minecraft.block.BlockStoneSlab;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

public class StructureStrongholdPieces {
    private static final PieceWeight[] pieceWeightArray = new PieceWeight[]{new PieceWeight(Straight.class, 40, 0), new PieceWeight(Prison.class, 5, 5), new PieceWeight(LeftTurn.class, 20, 0), new PieceWeight(RightTurn.class, 20, 0), new PieceWeight(RoomCrossing.class, 10, 6), new PieceWeight(StairsStraight.class, 5, 5), new PieceWeight(Stairs.class, 5, 5), new PieceWeight(Crossing.class, 5, 4), new PieceWeight(ChestCorridor.class, 5, 4), new PieceWeight(Library.class, 10, 2){

        @Override
        public boolean canSpawnMoreStructuresOfType(int n) {
            return super.canSpawnMoreStructuresOfType(n) && n > 4;
        }
    }, new PieceWeight(PortalRoom.class, 20, 1){

        @Override
        public boolean canSpawnMoreStructuresOfType(int n) {
            return super.canSpawnMoreStructuresOfType(n) && n > 5;
        }
    }};
    private static List<PieceWeight> structurePieceList;
    private static Class<? extends Stronghold> strongComponentType;
    static int totalWeight;
    private static final Stones strongholdStones;

    public static void registerStrongholdPieces() {
        MapGenStructureIO.registerStructureComponent(ChestCorridor.class, "SHCC");
        MapGenStructureIO.registerStructureComponent(Corridor.class, "SHFC");
        MapGenStructureIO.registerStructureComponent(Crossing.class, "SH5C");
        MapGenStructureIO.registerStructureComponent(LeftTurn.class, "SHLT");
        MapGenStructureIO.registerStructureComponent(Library.class, "SHLi");
        MapGenStructureIO.registerStructureComponent(PortalRoom.class, "SHPR");
        MapGenStructureIO.registerStructureComponent(Prison.class, "SHPH");
        MapGenStructureIO.registerStructureComponent(RightTurn.class, "SHRT");
        MapGenStructureIO.registerStructureComponent(RoomCrossing.class, "SHRC");
        MapGenStructureIO.registerStructureComponent(Stairs.class, "SHSD");
        MapGenStructureIO.registerStructureComponent(Stairs2.class, "SHStart");
        MapGenStructureIO.registerStructureComponent(Straight.class, "SHS");
        MapGenStructureIO.registerStructureComponent(StairsStraight.class, "SHSSD");
    }

    public static void prepareStructurePieces() {
        structurePieceList = Lists.newArrayList();
        for (PieceWeight pieceWeight : pieceWeightArray) {
            pieceWeight.instancesSpawned = 0;
            structurePieceList.add(pieceWeight);
        }
        strongComponentType = null;
    }

    private static boolean canAddStructurePieces() {
        boolean bl = false;
        totalWeight = 0;
        for (PieceWeight pieceWeight2 : structurePieceList) {
            PieceWeight pieceWeight2;
            if (pieceWeight2.instancesLimit > 0 && pieceWeight2.instancesSpawned < pieceWeight2.instancesLimit) {
                bl = true;
            }
            totalWeight += pieceWeight2.pieceWeight;
        }
        return bl;
    }

    private static Stronghold func_175954_a(Class<? extends Stronghold> clazz, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
        Stronghold stronghold = null;
        if (clazz == Straight.class) {
            stronghold = Straight.func_175862_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == Prison.class) {
            stronghold = Prison.func_175860_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == LeftTurn.class) {
            stronghold = LeftTurn.func_175867_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == RightTurn.class) {
            stronghold = RightTurn.func_175867_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == RoomCrossing.class) {
            stronghold = RoomCrossing.func_175859_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == StairsStraight.class) {
            stronghold = StairsStraight.func_175861_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == Stairs.class) {
            stronghold = Stairs.func_175863_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == Crossing.class) {
            stronghold = Crossing.func_175866_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == ChestCorridor.class) {
            stronghold = ChestCorridor.func_175868_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == Library.class) {
            stronghold = Library.func_175864_a(list, random, n, n2, n3, enumFacing, n4);
        } else if (clazz == PortalRoom.class) {
            stronghold = PortalRoom.func_175865_a(list, random, n, n2, n3, enumFacing, n4);
        }
        return stronghold;
    }

    private static Stronghold func_175955_b(Stairs2 stairs2, List<StructureComponent> list2, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
        List<StructureComponent> list2;
        if (!StructureStrongholdPieces.canAddStructurePieces()) {
            return null;
        }
        if (strongComponentType != null) {
            Stronghold stronghold = StructureStrongholdPieces.func_175954_a(strongComponentType, list2, random, n, n2, n3, enumFacing, n4);
            strongComponentType = null;
            if (stronghold != null) {
                return stronghold;
            }
        }
        int n5 = 0;
        block0: while (n5 < 5) {
            ++n5;
            \u2603 = random.nextInt(totalWeight);
            for (PieceWeight pieceWeight : structurePieceList) {
                if ((\u2603 -= pieceWeight.pieceWeight) >= 0) continue;
                if (!pieceWeight.canSpawnMoreStructuresOfType(n4) || pieceWeight == stairs2.strongholdPieceWeight) continue block0;
                Stronghold stronghold = StructureStrongholdPieces.func_175954_a(pieceWeight.pieceClass, list2, random, n, n2, n3, enumFacing, n4);
                if (stronghold == null) continue;
                ++pieceWeight.instancesSpawned;
                stairs2.strongholdPieceWeight = pieceWeight;
                if (!pieceWeight.canSpawnMoreStructures()) {
                    structurePieceList.remove(pieceWeight);
                }
                return stronghold;
            }
        }
        StructureBoundingBox \u26032 = Corridor.func_175869_a(list2, random, n, n2, n3, enumFacing);
        if (\u26032 != null && \u26032.minY > 1) {
            return new Corridor(n4, random, \u26032, enumFacing);
        }
        return null;
    }

    private static StructureComponent func_175953_c(Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
        if (n4 > 50) {
            return null;
        }
        if (Math.abs(n - stairs2.getBoundingBox().minX) > 112 || Math.abs(n3 - stairs2.getBoundingBox().minZ) > 112) {
            return null;
        }
        Stronghold stronghold = StructureStrongholdPieces.func_175955_b(stairs2, list, random, n, n2, n3, enumFacing, n4 + 1);
        if (stronghold != null) {
            list.add(stronghold);
            stairs2.field_75026_c.add(stronghold);
        }
        return stronghold;
    }

    static {
        strongholdStones = new Stones();
    }

    static class Stones
    extends StructureComponent.BlockSelector {
        private Stones() {
        }

        @Override
        public void selectBlocks(Random random, int n, int n2, int n3, boolean bl) {
            this.blockstate = bl ? ((\u2603 = random.nextFloat()) < 0.2f ? Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.CRACKED_META) : (\u2603 < 0.5f ? Blocks.stonebrick.getStateFromMeta(BlockStoneBrick.MOSSY_META) : (\u2603 < 0.55f ? Blocks.monster_egg.getStateFromMeta(BlockSilverfish.EnumType.STONEBRICK.getMetadata()) : Blocks.stonebrick.getDefaultState()))) : Blocks.air.getDefaultState();
        }
    }

    public static class PortalRoom
    extends Stronghold {
        private boolean hasSpawner;

        public PortalRoom() {
        }

        public PortalRoom(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.boundingBox = structureBoundingBox;
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setBoolean("Mob", this.hasSpawner);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.hasSpawner = nBTTagCompound.getBoolean("Mob");
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            if (structureComponent != null) {
                ((Stairs2)structureComponent).strongholdPortalRoom = this;
            }
        }

        public static PortalRoom func_175865_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 11, 8, 16, enumFacing);
            if (!PortalRoom.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new PortalRoom(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 10, 7, 15, false, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, Stronghold.Door.GRATES, 4, 1, 0);
            int n = 6;
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, n, 1, 1, n, 14, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 9, n, 1, 9, n, 14, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, n, 1, 8, n, 2, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 2, n, 14, 8, n, 14, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 1, 1, 2, 1, 4, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 8, 1, 1, 9, 1, 4, false, random, strongholdStones);
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 1, 1, 1, 3, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 9, 1, 1, 9, 1, 3, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 3, 1, 8, 7, 1, 12, false, random, strongholdStones);
            this.fillWithBlocks(world, structureBoundingBox, 4, 1, 9, 6, 1, 11, Blocks.flowing_lava.getDefaultState(), Blocks.flowing_lava.getDefaultState(), false);
            for (\u2603 = 3; \u2603 < 14; \u2603 += 2) {
                this.fillWithBlocks(world, structureBoundingBox, 0, 3, \u2603, 0, 4, \u2603, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 10, 3, \u2603, 10, 4, \u2603, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
            }
            for (\u2603 = 2; \u2603 < 9; \u2603 += 2) {
                this.fillWithBlocks(world, structureBoundingBox, \u2603, 3, 15, \u2603, 4, 15, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
            }
            \u2603 = this.getMetadataWithOffset(Blocks.stone_brick_stairs, 3);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 5, 6, 1, 7, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 2, 6, 6, 2, 7, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 3, 7, 6, 3, 7, false, random, strongholdStones);
            for (\u2603 = 4; \u2603 <= 6; ++\u2603) {
                this.setBlockState(world, Blocks.stone_brick_stairs.getStateFromMeta(\u2603), \u2603, 1, 4, structureBoundingBox);
                this.setBlockState(world, Blocks.stone_brick_stairs.getStateFromMeta(\u2603), \u2603, 2, 5, structureBoundingBox);
                this.setBlockState(world, Blocks.stone_brick_stairs.getStateFromMeta(\u2603), \u2603, 3, 6, structureBoundingBox);
            }
            \u2603 = EnumFacing.NORTH.getHorizontalIndex();
            \u2603 = EnumFacing.SOUTH.getHorizontalIndex();
            \u2603 = EnumFacing.EAST.getHorizontalIndex();
            \u2603 = EnumFacing.WEST.getHorizontalIndex();
            if (this.coordBaseMode != null) {
                switch (this.coordBaseMode) {
                    case SOUTH: {
                        \u2603 = EnumFacing.SOUTH.getHorizontalIndex();
                        \u2603 = EnumFacing.NORTH.getHorizontalIndex();
                        break;
                    }
                    case EAST: {
                        \u2603 = EnumFacing.EAST.getHorizontalIndex();
                        \u2603 = EnumFacing.WEST.getHorizontalIndex();
                        \u2603 = EnumFacing.SOUTH.getHorizontalIndex();
                        \u2603 = EnumFacing.NORTH.getHorizontalIndex();
                        break;
                    }
                    case WEST: {
                        \u2603 = EnumFacing.WEST.getHorizontalIndex();
                        \u2603 = EnumFacing.EAST.getHorizontalIndex();
                        \u2603 = EnumFacing.SOUTH.getHorizontalIndex();
                        \u2603 = EnumFacing.NORTH.getHorizontalIndex();
                    }
                }
            }
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 4, 3, 8, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 5, 3, 8, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 6, 3, 8, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 4, 3, 12, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 5, 3, 12, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 6, 3, 12, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 3, 3, 9, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 3, 3, 10, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 3, 3, 11, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 7, 3, 9, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 7, 3, 10, structureBoundingBox);
            this.setBlockState(world, Blocks.end_portal_frame.getStateFromMeta(\u2603).withProperty(BlockEndPortalFrame.EYE, random.nextFloat() > 0.9f), 7, 3, 11, structureBoundingBox);
            if (!this.hasSpawner) {
                n = this.getYWithOffset(3);
                BlockPos blockPos = new BlockPos(this.getXWithOffset(5, 6), n, this.getZWithOffset(5, 6));
                if (structureBoundingBox.isVecInside(blockPos)) {
                    this.hasSpawner = true;
                    world.setBlockState(blockPos, Blocks.mob_spawner.getDefaultState(), 2);
                    TileEntity tileEntity = world.getTileEntity(blockPos);
                    if (tileEntity instanceof TileEntityMobSpawner) {
                        ((TileEntityMobSpawner)tileEntity).getSpawnerBaseLogic().setEntityName("Silverfish");
                    }
                }
            }
            return true;
        }
    }

    public static class Crossing
    extends Stronghold {
        private boolean field_74996_b;
        private boolean field_74997_c;
        private boolean field_74995_d;
        private boolean field_74999_h;

        public Crossing() {
        }

        public Crossing(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
            this.field_74996_b = random.nextBoolean();
            this.field_74997_c = random.nextBoolean();
            this.field_74995_d = random.nextBoolean();
            this.field_74999_h = random.nextInt(3) > 0;
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setBoolean("leftLow", this.field_74996_b);
            nBTTagCompound.setBoolean("leftHigh", this.field_74997_c);
            nBTTagCompound.setBoolean("rightLow", this.field_74995_d);
            nBTTagCompound.setBoolean("rightHigh", this.field_74999_h);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.field_74996_b = nBTTagCompound.getBoolean("leftLow");
            this.field_74997_c = nBTTagCompound.getBoolean("leftHigh");
            this.field_74995_d = nBTTagCompound.getBoolean("rightLow");
            this.field_74999_h = nBTTagCompound.getBoolean("rightHigh");
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            int n = 3;
            \u2603 = 5;
            if (this.coordBaseMode == EnumFacing.WEST || this.coordBaseMode == EnumFacing.NORTH) {
                n = 8 - n;
                \u2603 = 8 - \u2603;
            }
            this.getNextComponentNormal((Stairs2)structureComponent, list, random, 5, 1);
            if (this.field_74996_b) {
                this.getNextComponentX((Stairs2)structureComponent, list, random, n, 1);
            }
            if (this.field_74997_c) {
                this.getNextComponentX((Stairs2)structureComponent, list, random, \u2603, 7);
            }
            if (this.field_74995_d) {
                this.getNextComponentZ((Stairs2)structureComponent, list, random, n, 1);
            }
            if (this.field_74999_h) {
                this.getNextComponentZ((Stairs2)structureComponent, list, random, \u2603, 7);
            }
        }

        public static Crossing func_175866_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -3, 0, 10, 9, 11, enumFacing);
            if (!Crossing.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new Crossing(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 9, 8, 10, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 4, 3, 0);
            if (this.field_74996_b) {
                this.fillWithBlocks(world, structureBoundingBox, 0, 3, 1, 0, 5, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            if (this.field_74995_d) {
                this.fillWithBlocks(world, structureBoundingBox, 9, 3, 1, 9, 5, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            if (this.field_74997_c) {
                this.fillWithBlocks(world, structureBoundingBox, 0, 5, 7, 0, 7, 9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            if (this.field_74999_h) {
                this.fillWithBlocks(world, structureBoundingBox, 9, 5, 7, 9, 7, 9, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            this.fillWithBlocks(world, structureBoundingBox, 5, 1, 10, 7, 3, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 2, 1, 8, 2, 6, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 5, 4, 4, 9, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 8, 1, 5, 8, 4, 9, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 4, 7, 3, 4, 9, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 1, 3, 5, 3, 3, 6, false, random, strongholdStones);
            this.fillWithBlocks(world, structureBoundingBox, 1, 3, 4, 3, 3, 4, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 1, 4, 6, 3, 4, 6, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 5, 1, 7, 7, 1, 8, false, random, strongholdStones);
            this.fillWithBlocks(world, structureBoundingBox, 5, 1, 9, 7, 1, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 2, 7, 7, 2, 7, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 4, 5, 7, 4, 5, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 8, 5, 7, 8, 5, 9, Blocks.stone_slab.getDefaultState(), Blocks.stone_slab.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 5, 7, 7, 5, 9, Blocks.double_stone_slab.getDefaultState(), Blocks.double_stone_slab.getDefaultState(), false);
            this.setBlockState(world, Blocks.torch.getDefaultState(), 6, 5, 6, structureBoundingBox);
            return true;
        }
    }

    public static class Library
    extends Stronghold {
        private static final List<WeightedRandomChestContent> strongholdLibraryChestContents = Lists.newArrayList((Object[])new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.book, 0, 1, 3, 20), new WeightedRandomChestContent(Items.paper, 0, 2, 7, 20), new WeightedRandomChestContent(Items.map, 0, 1, 1, 1), new WeightedRandomChestContent(Items.compass, 0, 1, 1, 1)});
        private boolean isLargeRoom;

        public Library() {
        }

        public Library(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
            this.isLargeRoom = structureBoundingBox.getYSize() > 6;
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setBoolean("Tall", this.isLargeRoom);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.isLargeRoom = nBTTagCompound.getBoolean("Tall");
        }

        public static Library func_175864_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 14, 11, 15, enumFacing);
            if (!(Library.canStrongholdGoDeeper(structureBoundingBox) && StructureComponent.findIntersecting(list, structureBoundingBox) == null || Library.canStrongholdGoDeeper(structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 14, 6, 15, enumFacing)) && StructureComponent.findIntersecting(list, structureBoundingBox) == null)) {
                return null;
            }
            return new Library(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            int n = 11;
            if (!this.isLargeRoom) {
                n = 6;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 13, n - 1, 14, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 4, 1, 0);
            this.func_175805_a(world, structureBoundingBox, random, 0.07f, 2, 1, 1, 11, 4, 13, Blocks.web.getDefaultState(), Blocks.web.getDefaultState(), false);
            boolean \u26032 = true;
            \u2603 = 12;
            for (\u2603 = 1; \u2603 <= 13; ++\u2603) {
                if ((\u2603 - 1) % 4 == 0) {
                    this.fillWithBlocks(world, structureBoundingBox, 1, 1, \u2603, 1, 4, \u2603, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                    this.fillWithBlocks(world, structureBoundingBox, 12, 1, \u2603, 12, 4, \u2603, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                    this.setBlockState(world, Blocks.torch.getDefaultState(), 2, 3, \u2603, structureBoundingBox);
                    this.setBlockState(world, Blocks.torch.getDefaultState(), 11, 3, \u2603, structureBoundingBox);
                    if (!this.isLargeRoom) continue;
                    this.fillWithBlocks(world, structureBoundingBox, 1, 6, \u2603, 1, 9, \u2603, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                    this.fillWithBlocks(world, structureBoundingBox, 12, 6, \u2603, 12, 9, \u2603, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                    continue;
                }
                this.fillWithBlocks(world, structureBoundingBox, 1, 1, \u2603, 1, 4, \u2603, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 12, 1, \u2603, 12, 4, \u2603, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                if (!this.isLargeRoom) continue;
                this.fillWithBlocks(world, structureBoundingBox, 1, 6, \u2603, 1, 9, \u2603, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 12, 6, \u2603, 12, 9, \u2603, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
            }
            for (\u2603 = 3; \u2603 < 12; \u2603 += 2) {
                this.fillWithBlocks(world, structureBoundingBox, 3, 1, \u2603, 4, 3, \u2603, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 6, 1, \u2603, 7, 3, \u2603, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 9, 1, \u2603, 10, 3, \u2603, Blocks.bookshelf.getDefaultState(), Blocks.bookshelf.getDefaultState(), false);
            }
            if (this.isLargeRoom) {
                this.fillWithBlocks(world, structureBoundingBox, 1, 5, 1, 3, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 10, 5, 1, 12, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 4, 5, 1, 9, 5, 2, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 4, 5, 12, 9, 5, 13, Blocks.planks.getDefaultState(), Blocks.planks.getDefaultState(), false);
                this.setBlockState(world, Blocks.planks.getDefaultState(), 9, 5, 11, structureBoundingBox);
                this.setBlockState(world, Blocks.planks.getDefaultState(), 8, 5, 11, structureBoundingBox);
                this.setBlockState(world, Blocks.planks.getDefaultState(), 9, 5, 10, structureBoundingBox);
                this.fillWithBlocks(world, structureBoundingBox, 3, 6, 2, 3, 6, 12, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 10, 6, 2, 10, 6, 10, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 4, 6, 2, 9, 6, 2, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
                this.fillWithBlocks(world, structureBoundingBox, 4, 6, 12, 8, 6, 12, Blocks.oak_fence.getDefaultState(), Blocks.oak_fence.getDefaultState(), false);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 9, 6, 11, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 8, 6, 11, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), 9, 6, 10, structureBoundingBox);
                \u2603 = this.getMetadataWithOffset(Blocks.ladder, 3);
                this.setBlockState(world, Blocks.ladder.getStateFromMeta(\u2603), 10, 1, 13, structureBoundingBox);
                this.setBlockState(world, Blocks.ladder.getStateFromMeta(\u2603), 10, 2, 13, structureBoundingBox);
                this.setBlockState(world, Blocks.ladder.getStateFromMeta(\u2603), 10, 3, 13, structureBoundingBox);
                this.setBlockState(world, Blocks.ladder.getStateFromMeta(\u2603), 10, 4, 13, structureBoundingBox);
                this.setBlockState(world, Blocks.ladder.getStateFromMeta(\u2603), 10, 5, 13, structureBoundingBox);
                this.setBlockState(world, Blocks.ladder.getStateFromMeta(\u2603), 10, 6, 13, structureBoundingBox);
                this.setBlockState(world, Blocks.ladder.getStateFromMeta(\u2603), 10, 7, 13, structureBoundingBox);
                \u2603 = 7;
                \u2603 = 7;
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603 - 1, 9, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603, 9, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603 - 1, 8, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603, 8, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603 - 1, 7, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603, 7, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603 - 2, 7, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603 + 1, 7, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603 - 1, 7, \u2603 - 1, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603 - 1, 7, \u2603 + 1, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603, 7, \u2603 - 1, structureBoundingBox);
                this.setBlockState(world, Blocks.oak_fence.getDefaultState(), \u2603, 7, \u2603 + 1, structureBoundingBox);
                this.setBlockState(world, Blocks.torch.getDefaultState(), \u2603 - 2, 8, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.torch.getDefaultState(), \u2603 + 1, 8, \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.torch.getDefaultState(), \u2603 - 1, 8, \u2603 - 1, structureBoundingBox);
                this.setBlockState(world, Blocks.torch.getDefaultState(), \u2603 - 1, 8, \u2603 + 1, structureBoundingBox);
                this.setBlockState(world, Blocks.torch.getDefaultState(), \u2603, 8, \u2603 - 1, structureBoundingBox);
                this.setBlockState(world, Blocks.torch.getDefaultState(), \u2603, 8, \u2603 + 1, structureBoundingBox);
            }
            this.generateChestContents(world, structureBoundingBox, random, 3, 3, 5, WeightedRandomChestContent.func_177629_a(strongholdLibraryChestContents, Items.enchanted_book.getRandom(random, 1, 5, 2)), 1 + random.nextInt(4));
            if (this.isLargeRoom) {
                this.setBlockState(world, Blocks.air.getDefaultState(), 12, 9, 1, structureBoundingBox);
                this.generateChestContents(world, structureBoundingBox, random, 12, 8, 1, WeightedRandomChestContent.func_177629_a(strongholdLibraryChestContents, Items.enchanted_book.getRandom(random, 1, 5, 2)), 1 + random.nextInt(4));
            }
            return true;
        }
    }

    public static class Prison
    extends Stronghold {
        public Prison() {
        }

        public Prison(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            this.getNextComponentNormal((Stairs2)structureComponent, list, random, 1, 1);
        }

        public static Prison func_175860_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 9, 5, 11, enumFacing);
            if (!Prison.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new Prison(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 8, 4, 10, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 1, 1, 0);
            this.fillWithBlocks(world, structureBoundingBox, 1, 1, 10, 3, 3, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 1, 4, 3, 1, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 3, 4, 3, 3, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 7, 4, 3, 7, false, random, strongholdStones);
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 4, 1, 9, 4, 3, 9, false, random, strongholdStones);
            this.fillWithBlocks(world, structureBoundingBox, 4, 1, 4, 4, 3, 6, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
            this.fillWithBlocks(world, structureBoundingBox, 5, 1, 5, 7, 3, 5, Blocks.iron_bars.getDefaultState(), Blocks.iron_bars.getDefaultState(), false);
            this.setBlockState(world, Blocks.iron_bars.getDefaultState(), 4, 3, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.iron_bars.getDefaultState(), 4, 3, 8, structureBoundingBox);
            this.setBlockState(world, Blocks.iron_door.getStateFromMeta(this.getMetadataWithOffset(Blocks.iron_door, 3)), 4, 1, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.iron_door.getStateFromMeta(this.getMetadataWithOffset(Blocks.iron_door, 3) + 8), 4, 2, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.iron_door.getStateFromMeta(this.getMetadataWithOffset(Blocks.iron_door, 3)), 4, 1, 8, structureBoundingBox);
            this.setBlockState(world, Blocks.iron_door.getStateFromMeta(this.getMetadataWithOffset(Blocks.iron_door, 3) + 8), 4, 2, 8, structureBoundingBox);
            return true;
        }
    }

    public static class RoomCrossing
    extends Stronghold {
        private static final List<WeightedRandomChestContent> strongholdRoomCrossingChestContents = Lists.newArrayList((Object[])new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10), new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5), new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5), new WeightedRandomChestContent(Items.coal, 0, 3, 8, 10), new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15), new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15), new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 1)});
        protected int roomType;

        public RoomCrossing() {
        }

        public RoomCrossing(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
            this.roomType = random.nextInt(5);
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setInteger("Type", this.roomType);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.roomType = nBTTagCompound.getInteger("Type");
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            this.getNextComponentNormal((Stairs2)structureComponent, list, random, 4, 1);
            this.getNextComponentX((Stairs2)structureComponent, list, random, 1, 4);
            this.getNextComponentZ((Stairs2)structureComponent, list, random, 1, 4);
        }

        public static RoomCrossing func_175859_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -4, -1, 0, 11, 7, 11, enumFacing);
            if (!RoomCrossing.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new RoomCrossing(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world2, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world2, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world2, structureBoundingBox, 0, 0, 0, 10, 6, 10, true, random, strongholdStones);
            this.placeDoor(world2, random, structureBoundingBox, this.field_143013_d, 4, 1, 0);
            this.fillWithBlocks(world2, structureBoundingBox, 4, 1, 10, 6, 3, 10, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world2, structureBoundingBox, 0, 1, 4, 0, 3, 6, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            this.fillWithBlocks(world2, structureBoundingBox, 10, 1, 4, 10, 3, 6, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            switch (this.roomType) {
                default: {
                    break;
                }
                case 0: {
                    this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 5, 1, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 5, 2, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 5, 3, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.torch.getDefaultState(), 4, 3, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.torch.getDefaultState(), 6, 3, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.torch.getDefaultState(), 5, 3, 4, structureBoundingBox);
                    this.setBlockState(world2, Blocks.torch.getDefaultState(), 5, 3, 6, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 4, 1, 4, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 4, 1, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 4, 1, 6, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 6, 1, 4, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 6, 1, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 6, 1, 6, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 5, 1, 4, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stone_slab.getDefaultState(), 5, 1, 6, structureBoundingBox);
                    break;
                }
                case 1: {
                    World world2;
                    for (int i = 0; i < 5; ++i) {
                        this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 3, 1, 3 + i, structureBoundingBox);
                        this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 7, 1, 3 + i, structureBoundingBox);
                        this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 3 + i, 1, 3, structureBoundingBox);
                        this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 3 + i, 1, 7, structureBoundingBox);
                    }
                    this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 5, 1, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 5, 2, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.stonebrick.getDefaultState(), 5, 3, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.flowing_water.getDefaultState(), 5, 4, 5, structureBoundingBox);
                    break;
                }
                case 2: {
                    int n;
                    World world2;
                    for (n = 1; n <= 9; ++n) {
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 1, 3, n, structureBoundingBox);
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 9, 3, n, structureBoundingBox);
                    }
                    for (n = 1; n <= 9; ++n) {
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), n, 3, 1, structureBoundingBox);
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), n, 3, 9, structureBoundingBox);
                    }
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 5, 1, 4, structureBoundingBox);
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 5, 1, 6, structureBoundingBox);
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 5, 3, 4, structureBoundingBox);
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 5, 3, 6, structureBoundingBox);
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 4, 1, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 6, 1, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 4, 3, 5, structureBoundingBox);
                    this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 6, 3, 5, structureBoundingBox);
                    for (n = 1; n <= 3; ++n) {
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 4, n, 4, structureBoundingBox);
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 6, n, 4, structureBoundingBox);
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 4, n, 6, structureBoundingBox);
                        this.setBlockState(world2, Blocks.cobblestone.getDefaultState(), 6, n, 6, structureBoundingBox);
                    }
                    this.setBlockState(world2, Blocks.torch.getDefaultState(), 5, 3, 5, structureBoundingBox);
                    for (n = 2; n <= 8; ++n) {
                        this.setBlockState(world2, Blocks.planks.getDefaultState(), 2, 3, n, structureBoundingBox);
                        this.setBlockState(world2, Blocks.planks.getDefaultState(), 3, 3, n, structureBoundingBox);
                        if (n <= 3 || n >= 7) {
                            this.setBlockState(world2, Blocks.planks.getDefaultState(), 4, 3, n, structureBoundingBox);
                            this.setBlockState(world2, Blocks.planks.getDefaultState(), 5, 3, n, structureBoundingBox);
                            this.setBlockState(world2, Blocks.planks.getDefaultState(), 6, 3, n, structureBoundingBox);
                        }
                        this.setBlockState(world2, Blocks.planks.getDefaultState(), 7, 3, n, structureBoundingBox);
                        this.setBlockState(world2, Blocks.planks.getDefaultState(), 8, 3, n, structureBoundingBox);
                    }
                    this.setBlockState(world2, Blocks.ladder.getStateFromMeta(this.getMetadataWithOffset(Blocks.ladder, EnumFacing.WEST.getIndex())), 9, 1, 3, structureBoundingBox);
                    this.setBlockState(world2, Blocks.ladder.getStateFromMeta(this.getMetadataWithOffset(Blocks.ladder, EnumFacing.WEST.getIndex())), 9, 2, 3, structureBoundingBox);
                    this.setBlockState(world2, Blocks.ladder.getStateFromMeta(this.getMetadataWithOffset(Blocks.ladder, EnumFacing.WEST.getIndex())), 9, 3, 3, structureBoundingBox);
                    this.generateChestContents(world2, structureBoundingBox, random, 3, 4, 8, WeightedRandomChestContent.func_177629_a(strongholdRoomCrossingChestContents, Items.enchanted_book.getRandom(random)), 1 + random.nextInt(4));
                }
            }
            return true;
        }
    }

    public static class RightTurn
    extends LeftTurn {
        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            if (this.coordBaseMode == EnumFacing.NORTH || this.coordBaseMode == EnumFacing.EAST) {
                this.getNextComponentZ((Stairs2)structureComponent, list, random, 1, 1);
            } else {
                this.getNextComponentX((Stairs2)structureComponent, list, random, 1, 1);
            }
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 4, 4, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 1, 1, 0);
            if (this.coordBaseMode == EnumFacing.NORTH || this.coordBaseMode == EnumFacing.EAST) {
                this.fillWithBlocks(world, structureBoundingBox, 4, 1, 1, 4, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            } else {
                this.fillWithBlocks(world, structureBoundingBox, 0, 1, 1, 0, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            return true;
        }
    }

    public static class LeftTurn
    extends Stronghold {
        public LeftTurn() {
        }

        public LeftTurn(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            if (this.coordBaseMode == EnumFacing.NORTH || this.coordBaseMode == EnumFacing.EAST) {
                this.getNextComponentX((Stairs2)structureComponent, list, random, 1, 1);
            } else {
                this.getNextComponentZ((Stairs2)structureComponent, list, random, 1, 1);
            }
        }

        public static LeftTurn func_175867_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 5, enumFacing);
            if (!LeftTurn.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new LeftTurn(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 4, 4, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 1, 1, 0);
            if (this.coordBaseMode == EnumFacing.NORTH || this.coordBaseMode == EnumFacing.EAST) {
                this.fillWithBlocks(world, structureBoundingBox, 0, 1, 1, 0, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            } else {
                this.fillWithBlocks(world, structureBoundingBox, 4, 1, 1, 4, 3, 3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            return true;
        }
    }

    public static class StairsStraight
    extends Stronghold {
        public StairsStraight() {
        }

        public StairsStraight(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            this.getNextComponentNormal((Stairs2)structureComponent, list, random, 1, 1);
        }

        public static StairsStraight func_175861_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -7, 0, 5, 11, 8, enumFacing);
            if (!StairsStraight.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new StairsStraight(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 10, 7, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 1, 7, 0);
            this.placeDoor(world, random, structureBoundingBox, Stronghold.Door.OPENING, 1, 1, 7);
            int n = this.getMetadataWithOffset(Blocks.stone_stairs, 2);
            for (\u2603 = 0; \u2603 < 6; ++\u2603) {
                this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 1, 6 - \u2603, 1 + \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 2, 6 - \u2603, 1 + \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.stone_stairs.getStateFromMeta(n), 3, 6 - \u2603, 1 + \u2603, structureBoundingBox);
                if (\u2603 >= 5) continue;
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 5 - \u2603, 1 + \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 5 - \u2603, 1 + \u2603, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 5 - \u2603, 1 + \u2603, structureBoundingBox);
            }
            return true;
        }
    }

    public static class ChestCorridor
    extends Stronghold {
        private static final List<WeightedRandomChestContent> strongholdChestContents = Lists.newArrayList((Object[])new WeightedRandomChestContent[]{new WeightedRandomChestContent(Items.ender_pearl, 0, 1, 1, 10), new WeightedRandomChestContent(Items.diamond, 0, 1, 3, 3), new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 5, 10), new WeightedRandomChestContent(Items.gold_ingot, 0, 1, 3, 5), new WeightedRandomChestContent(Items.redstone, 0, 4, 9, 5), new WeightedRandomChestContent(Items.bread, 0, 1, 3, 15), new WeightedRandomChestContent(Items.apple, 0, 1, 3, 15), new WeightedRandomChestContent(Items.iron_pickaxe, 0, 1, 1, 5), new WeightedRandomChestContent(Items.iron_sword, 0, 1, 1, 5), new WeightedRandomChestContent(Items.iron_chestplate, 0, 1, 1, 5), new WeightedRandomChestContent(Items.iron_helmet, 0, 1, 1, 5), new WeightedRandomChestContent(Items.iron_leggings, 0, 1, 1, 5), new WeightedRandomChestContent(Items.iron_boots, 0, 1, 1, 5), new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1), new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 1), new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 1), new WeightedRandomChestContent(Items.golden_horse_armor, 0, 1, 1, 1), new WeightedRandomChestContent(Items.diamond_horse_armor, 0, 1, 1, 1)});
        private boolean hasMadeChest;

        public ChestCorridor() {
        }

        public ChestCorridor(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setBoolean("Chest", this.hasMadeChest);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.hasMadeChest = nBTTagCompound.getBoolean("Chest");
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            this.getNextComponentNormal((Stairs2)structureComponent, list, random, 1, 1);
        }

        public static ChestCorridor func_175868_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 7, enumFacing);
            if (!ChestCorridor.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new ChestCorridor(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox2) {
            StructureBoundingBox structureBoundingBox2;
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox2)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox2, 0, 0, 0, 4, 4, 6, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox2, this.field_143013_d, 1, 1, 0);
            this.placeDoor(world, random, structureBoundingBox2, Stronghold.Door.OPENING, 1, 1, 6);
            this.fillWithBlocks(world, structureBoundingBox2, 3, 1, 2, 3, 1, 4, Blocks.stonebrick.getDefaultState(), Blocks.stonebrick.getDefaultState(), false);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 1, 1, structureBoundingBox2);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 1, 5, structureBoundingBox2);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 2, 2, structureBoundingBox2);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 3, 2, 4, structureBoundingBox2);
            for (int i = 2; i <= 4; ++i) {
                this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.SMOOTHBRICK.getMetadata()), 2, 1, i, structureBoundingBox2);
            }
            if (!this.hasMadeChest && structureBoundingBox2.isVecInside(new BlockPos(this.getXWithOffset(3, 3), this.getYWithOffset(2), this.getZWithOffset(3, 3)))) {
                this.hasMadeChest = true;
                this.generateChestContents(world, structureBoundingBox2, random, 3, 2, 3, WeightedRandomChestContent.func_177629_a(strongholdChestContents, Items.enchanted_book.getRandom(random)), 2 + random.nextInt(2));
            }
            return true;
        }
    }

    public static class Straight
    extends Stronghold {
        private boolean expandsX;
        private boolean expandsZ;

        public Straight() {
        }

        public Straight(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
            this.expandsX = random.nextInt(2) == 0;
            this.expandsZ = random.nextInt(2) == 0;
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setBoolean("Left", this.expandsX);
            nBTTagCompound.setBoolean("Right", this.expandsZ);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.expandsX = nBTTagCompound.getBoolean("Left");
            this.expandsZ = nBTTagCompound.getBoolean("Right");
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            this.getNextComponentNormal((Stairs2)structureComponent, list, random, 1, 1);
            if (this.expandsX) {
                this.getNextComponentX((Stairs2)structureComponent, list, random, 1, 2);
            }
            if (this.expandsZ) {
                this.getNextComponentZ((Stairs2)structureComponent, list, random, 1, 2);
            }
        }

        public static Straight func_175862_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 7, enumFacing);
            if (!Straight.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new Straight(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 4, 6, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 1, 1, 0);
            this.placeDoor(world, random, structureBoundingBox, Stronghold.Door.OPENING, 1, 1, 6);
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 1, 2, 1, Blocks.torch.getDefaultState());
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 3, 2, 1, Blocks.torch.getDefaultState());
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 1, 2, 5, Blocks.torch.getDefaultState());
            this.randomlyPlaceBlock(world, structureBoundingBox, random, 0.1f, 3, 2, 5, Blocks.torch.getDefaultState());
            if (this.expandsX) {
                this.fillWithBlocks(world, structureBoundingBox, 0, 1, 2, 0, 3, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            if (this.expandsZ) {
                this.fillWithBlocks(world, structureBoundingBox, 4, 1, 2, 4, 3, 4, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
            }
            return true;
        }
    }

    public static class Stairs2
    extends Stairs {
        public PieceWeight strongholdPieceWeight;
        public PortalRoom strongholdPortalRoom;
        public List<StructureComponent> field_75026_c = Lists.newArrayList();

        public Stairs2() {
        }

        public Stairs2(int n, Random random, int n2, int n3) {
            super(0, random, n2, n3);
        }

        @Override
        public BlockPos getBoundingBoxCenter() {
            if (this.strongholdPortalRoom != null) {
                return this.strongholdPortalRoom.getBoundingBoxCenter();
            }
            return super.getBoundingBoxCenter();
        }
    }

    public static class Stairs
    extends Stronghold {
        private boolean field_75024_a;

        public Stairs() {
        }

        public Stairs(int n, Random random, int n2, int n3) {
            super(n);
            this.field_75024_a = true;
            this.coordBaseMode = EnumFacing.Plane.HORIZONTAL.random(random);
            this.field_143013_d = Stronghold.Door.OPENING;
            switch (this.coordBaseMode) {
                case NORTH: 
                case SOUTH: {
                    this.boundingBox = new StructureBoundingBox(n2, 64, n3, n2 + 5 - 1, 74, n3 + 5 - 1);
                    break;
                }
                default: {
                    this.boundingBox = new StructureBoundingBox(n2, 64, n3, n2 + 5 - 1, 74, n3 + 5 - 1);
                }
            }
        }

        public Stairs(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.field_75024_a = false;
            this.coordBaseMode = enumFacing;
            this.field_143013_d = this.getRandomDoor(random);
            this.boundingBox = structureBoundingBox;
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setBoolean("Source", this.field_75024_a);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.field_75024_a = nBTTagCompound.getBoolean("Source");
        }

        @Override
        public void buildComponent(StructureComponent structureComponent, List<StructureComponent> list, Random random) {
            if (this.field_75024_a) {
                strongComponentType = Crossing.class;
            }
            this.getNextComponentNormal((Stairs2)structureComponent, list, random, 1, 1);
        }

        public static Stairs func_175863_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing, int n4) {
            StructureBoundingBox structureBoundingBox = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -7, 0, 5, 11, 5, enumFacing);
            if (!Stairs.canStrongholdGoDeeper(structureBoundingBox) || StructureComponent.findIntersecting(list, structureBoundingBox) != null) {
                return null;
            }
            return new Stairs(n4, random, structureBoundingBox, enumFacing);
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            this.fillWithRandomizedBlocks(world, structureBoundingBox, 0, 0, 0, 4, 10, 4, true, random, strongholdStones);
            this.placeDoor(world, random, structureBoundingBox, this.field_143013_d, 1, 7, 0);
            this.placeDoor(world, random, structureBoundingBox, Stronghold.Door.OPENING, 1, 1, 4);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 6, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 5, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 6, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 5, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 4, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 5, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 4, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 3, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 3, 4, 3, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 3, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 2, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 3, 3, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 2, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 1, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 2, 1, structureBoundingBox);
            this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 1, 2, structureBoundingBox);
            this.setBlockState(world, Blocks.stone_slab.getStateFromMeta(BlockStoneSlab.EnumType.STONE.getMetadata()), 1, 1, 3, structureBoundingBox);
            return true;
        }
    }

    public static class Corridor
    extends Stronghold {
        private int field_74993_a;

        public Corridor() {
        }

        public Corridor(int n, Random random, StructureBoundingBox structureBoundingBox, EnumFacing enumFacing) {
            super(n);
            this.coordBaseMode = enumFacing;
            this.boundingBox = structureBoundingBox;
            this.field_74993_a = enumFacing == EnumFacing.NORTH || enumFacing == EnumFacing.SOUTH ? structureBoundingBox.getZSize() : structureBoundingBox.getXSize();
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            super.writeStructureToNBT(nBTTagCompound);
            nBTTagCompound.setInteger("Steps", this.field_74993_a);
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            super.readStructureFromNBT(nBTTagCompound);
            this.field_74993_a = nBTTagCompound.getInteger("Steps");
        }

        public static StructureBoundingBox func_175869_a(List<StructureComponent> list, Random random, int n, int n2, int n3, EnumFacing enumFacing) {
            int n4 = 3;
            StructureBoundingBox \u26032 = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, 4, enumFacing);
            StructureComponent \u26033 = StructureComponent.findIntersecting(list, \u26032);
            if (\u26033 == null) {
                return null;
            }
            if (\u26033.getBoundingBox().minY == \u26032.minY) {
                for (\u2603 = 3; \u2603 >= 1; --\u2603) {
                    \u26032 = StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, \u2603 - 1, enumFacing);
                    if (\u26033.getBoundingBox().intersectsWith(\u26032)) continue;
                    return StructureBoundingBox.getComponentToAddBoundingBox(n, n2, n3, -1, -1, 0, 5, 5, \u2603, enumFacing);
                }
            }
            return null;
        }

        @Override
        public boolean addComponentParts(World world, Random random, StructureBoundingBox structureBoundingBox) {
            if (this.isLiquidInStructureBoundingBox(world, structureBoundingBox)) {
                return false;
            }
            for (int i = 0; i < this.field_74993_a; ++i) {
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 0, 0, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 0, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 0, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 0, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 4, 0, i, structureBoundingBox);
                for (\u2603 = 1; \u2603 <= 3; ++\u2603) {
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 0, \u2603, i, structureBoundingBox);
                    this.setBlockState(world, Blocks.air.getDefaultState(), 1, \u2603, i, structureBoundingBox);
                    this.setBlockState(world, Blocks.air.getDefaultState(), 2, \u2603, i, structureBoundingBox);
                    this.setBlockState(world, Blocks.air.getDefaultState(), 3, \u2603, i, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 4, \u2603, i, structureBoundingBox);
                }
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 0, 4, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 1, 4, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 2, 4, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 3, 4, i, structureBoundingBox);
                this.setBlockState(world, Blocks.stonebrick.getDefaultState(), 4, 4, i, structureBoundingBox);
            }
            return true;
        }
    }

    static abstract class Stronghold
    extends StructureComponent {
        protected Door field_143013_d = Door.OPENING;

        public Stronghold() {
        }

        protected Stronghold(int n) {
            super(n);
        }

        @Override
        protected void writeStructureToNBT(NBTTagCompound nBTTagCompound) {
            nBTTagCompound.setString("EntryDoor", this.field_143013_d.name());
        }

        @Override
        protected void readStructureFromNBT(NBTTagCompound nBTTagCompound) {
            this.field_143013_d = Door.valueOf(nBTTagCompound.getString("EntryDoor"));
        }

        protected void placeDoor(World world, Random random, StructureBoundingBox structureBoundingBox, Door door, int n, int n2, int n3) {
            switch (door) {
                default: {
                    this.fillWithBlocks(world, structureBoundingBox, n, n2, n3, n + 3 - 1, n2 + 3 - 1, n3, Blocks.air.getDefaultState(), Blocks.air.getDefaultState(), false);
                    break;
                }
                case WOOD_DOOR: {
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 1, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.oak_door.getDefaultState(), n + 1, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.oak_door.getStateFromMeta(8), n + 1, n2 + 1, n3, structureBoundingBox);
                    break;
                }
                case GRATES: {
                    this.setBlockState(world, Blocks.air.getDefaultState(), n + 1, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.air.getDefaultState(), n + 1, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 1, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 2, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 2, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_bars.getDefaultState(), n + 2, n2, n3, structureBoundingBox);
                    break;
                }
                case IRON_DOOR: {
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 1, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stonebrick.getDefaultState(), n + 2, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_door.getDefaultState(), n + 1, n2, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.iron_door.getStateFromMeta(8), n + 1, n2 + 1, n3, structureBoundingBox);
                    this.setBlockState(world, Blocks.stone_button.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_button, 4)), n + 2, n2 + 1, n3 + 1, structureBoundingBox);
                    this.setBlockState(world, Blocks.stone_button.getStateFromMeta(this.getMetadataWithOffset(Blocks.stone_button, 3)), n + 2, n2 + 1, n3 - 1, structureBoundingBox);
                }
            }
        }

        protected Door getRandomDoor(Random random) {
            int n = random.nextInt(5);
            switch (n) {
                default: {
                    return Door.OPENING;
                }
                case 2: {
                    return Door.WOOD_DOOR;
                }
                case 3: {
                    return Door.GRATES;
                }
                case 4: 
            }
            return Door.IRON_DOOR;
        }

        protected StructureComponent getNextComponentNormal(Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2) {
            if (this.coordBaseMode != null) {
                switch (this.coordBaseMode) {
                    case NORTH: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX + n, this.boundingBox.minY + n2, this.boundingBox.minZ - 1, this.coordBaseMode, this.getComponentType());
                    }
                    case SOUTH: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX + n, this.boundingBox.minY + n2, this.boundingBox.maxZ + 1, this.coordBaseMode, this.getComponentType());
                    }
                    case WEST: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX - 1, this.boundingBox.minY + n2, this.boundingBox.minZ + n, this.coordBaseMode, this.getComponentType());
                    }
                    case EAST: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY + n2, this.boundingBox.minZ + n, this.coordBaseMode, this.getComponentType());
                    }
                }
            }
            return null;
        }

        protected StructureComponent getNextComponentX(Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2) {
            if (this.coordBaseMode != null) {
                switch (this.coordBaseMode) {
                    case NORTH: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX - 1, this.boundingBox.minY + n, this.boundingBox.minZ + n2, EnumFacing.WEST, this.getComponentType());
                    }
                    case SOUTH: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX - 1, this.boundingBox.minY + n, this.boundingBox.minZ + n2, EnumFacing.WEST, this.getComponentType());
                    }
                    case WEST: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX + n2, this.boundingBox.minY + n, this.boundingBox.minZ - 1, EnumFacing.NORTH, this.getComponentType());
                    }
                    case EAST: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX + n2, this.boundingBox.minY + n, this.boundingBox.minZ - 1, EnumFacing.NORTH, this.getComponentType());
                    }
                }
            }
            return null;
        }

        protected StructureComponent getNextComponentZ(Stairs2 stairs2, List<StructureComponent> list, Random random, int n, int n2) {
            if (this.coordBaseMode != null) {
                switch (this.coordBaseMode) {
                    case NORTH: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY + n, this.boundingBox.minZ + n2, EnumFacing.EAST, this.getComponentType());
                    }
                    case SOUTH: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.maxX + 1, this.boundingBox.minY + n, this.boundingBox.minZ + n2, EnumFacing.EAST, this.getComponentType());
                    }
                    case WEST: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX + n2, this.boundingBox.minY + n, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, this.getComponentType());
                    }
                    case EAST: {
                        return StructureStrongholdPieces.func_175953_c(stairs2, list, random, this.boundingBox.minX + n2, this.boundingBox.minY + n, this.boundingBox.maxZ + 1, EnumFacing.SOUTH, this.getComponentType());
                    }
                }
            }
            return null;
        }

        protected static boolean canStrongholdGoDeeper(StructureBoundingBox structureBoundingBox) {
            return structureBoundingBox != null && structureBoundingBox.minY > 10;
        }

        public static enum Door {
            OPENING,
            WOOD_DOOR,
            GRATES,
            IRON_DOOR;

        }
    }

    static class PieceWeight {
        public Class<? extends Stronghold> pieceClass;
        public final int pieceWeight;
        public int instancesSpawned;
        public int instancesLimit;

        public PieceWeight(Class<? extends Stronghold> clazz, int n, int n2) {
            this.pieceClass = clazz;
            this.pieceWeight = n;
            this.instancesLimit = n2;
        }

        public boolean canSpawnMoreStructuresOfType(int n) {
            return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
        }

        public boolean canSpawnMoreStructures() {
            return this.instancesLimit == 0 || this.instancesSpawned < this.instancesLimit;
        }
    }
}

