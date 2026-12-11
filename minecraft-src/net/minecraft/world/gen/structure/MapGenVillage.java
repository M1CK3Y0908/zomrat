/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.gen.structure;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;
import net.minecraft.world.gen.structure.StructureVillagePieces;

public class MapGenVillage
extends MapGenStructure {
    public static final List<BiomeGenBase> villageSpawnBiomes = Arrays.asList(BiomeGenBase.plains, BiomeGenBase.desert, BiomeGenBase.savanna);
    private int terrainType;
    private int field_82665_g = 32;
    private int field_82666_h = 8;

    public MapGenVillage() {
    }

    public MapGenVillage(Map<String, String> map) {
        this();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (entry.getKey().equals("size")) {
                this.terrainType = MathHelper.parseIntWithDefaultAndMax(entry.getValue(), this.terrainType, 0);
                continue;
            }
            if (!entry.getKey().equals("distance")) continue;
            this.field_82665_g = MathHelper.parseIntWithDefaultAndMax(entry.getValue(), this.field_82665_g, this.field_82666_h + 1);
        }
    }

    @Override
    public String getStructureName() {
        return "Village";
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int \u260322, int n) {
        int n2;
        \u2603 = \u260322;
        n2 = n;
        if (\u260322 < 0) {
            \u260322 -= this.field_82665_g - 1;
        }
        if (n < 0) {
            n -= this.field_82665_g - 1;
        }
        \u2603 = \u260322 / this.field_82665_g;
        \u2603 = n / this.field_82665_g;
        Random random = this.worldObj.setRandomSeed(\u2603, \u2603, 10387312);
        \u2603 *= this.field_82665_g;
        \u2603 *= this.field_82665_g;
        int \u260322 = \u2603;
        n = n2;
        return \u260322 == (\u2603 += random.nextInt(this.field_82665_g - this.field_82666_h)) && n == (\u2603 += random.nextInt(this.field_82665_g - this.field_82666_h)) && (\u2603 = this.worldObj.getWorldChunkManager().areBiomesViable(\u260322 * 16 + 8, n * 16 + 8, 0, villageSpawnBiomes));
    }

    @Override
    protected StructureStart getStructureStart(int n, int n2) {
        return new Start(this.worldObj, this.rand, n, n2, this.terrainType);
    }

    public static class Start
    extends StructureStart {
        private boolean hasMoreThanTwoComponents;

        public Start() {
        }

        public Start(World world, Random random, int n, int n2, int n3) {
            super(n, n2);
            int n4;
            List<StructureVillagePieces.PieceWeight> list = StructureVillagePieces.getStructureVillageWeightedPieceList(random, n3);
            StructureVillagePieces.Start \u26032 = new StructureVillagePieces.Start(world.getWorldChunkManager(), 0, random, (n << 4) + 2, (n2 << 4) + 2, list, n3);
            this.components.add(\u26032);
            \u26032.buildComponent(\u26032, this.components, random);
            List<StructureComponent> \u26033 = \u26032.field_74930_j;
            List<StructureComponent> \u26034 = \u26032.field_74932_i;
            while (!\u26033.isEmpty() || !\u26034.isEmpty()) {
                Object \u26035;
                if (\u26033.isEmpty()) {
                    n4 = random.nextInt(\u26034.size());
                    \u26035 = \u26034.remove(n4);
                    ((StructureComponent)\u26035).buildComponent(\u26032, this.components, random);
                    continue;
                }
                n4 = random.nextInt(\u26033.size());
                \u26035 = \u26033.remove(n4);
                ((StructureComponent)\u26035).buildComponent(\u26032, this.components, random);
            }
            this.updateBoundingBox();
            n4 = 0;
            for (StructureComponent structureComponent : this.components) {
                if (structureComponent instanceof StructureVillagePieces.Road) continue;
                ++n4;
            }
            this.hasMoreThanTwoComponents = n4 > 2;
        }

        @Override
        public boolean isSizeableStructure() {
            return this.hasMoreThanTwoComponents;
        }

        @Override
        public void writeToNBT(NBTTagCompound nBTTagCompound) {
            super.writeToNBT(nBTTagCompound);
            nBTTagCompound.setBoolean("Valid", this.hasMoreThanTwoComponents);
        }

        @Override
        public void readFromNBT(NBTTagCompound nBTTagCompound) {
            super.readFromNBT(nBTTagCompound);
            this.hasMoreThanTwoComponents = nBTTagCompound.getBoolean("Valid");
        }
    }
}

