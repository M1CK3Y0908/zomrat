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
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureNetherBridgePieces;
import net.minecraft.world.gen.structure.StructureStart;

public class MapGenNetherBridge
extends MapGenStructure {
    private List<BiomeGenBase.SpawnListEntry> spawnList = Lists.newArrayList();

    public MapGenNetherBridge() {
        this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntityBlaze.class, 10, 2, 3));
        this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntityPigZombie.class, 5, 4, 4));
        this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntitySkeleton.class, 10, 4, 4));
        this.spawnList.add(new BiomeGenBase.SpawnListEntry(EntityMagmaCube.class, 3, 4, 4));
    }

    @Override
    public String getStructureName() {
        return "Fortress";
    }

    public List<BiomeGenBase.SpawnListEntry> getSpawnList() {
        return this.spawnList;
    }

    @Override
    protected boolean canSpawnStructureAtCoords(int n, int n2) {
        \u2603 = n >> 4;
        \u2603 = n2 >> 4;
        this.rand.setSeed((long)(\u2603 ^ \u2603 << 4) ^ this.worldObj.getSeed());
        this.rand.nextInt();
        if (this.rand.nextInt(3) != 0) {
            return false;
        }
        if (n != (\u2603 << 4) + 4 + this.rand.nextInt(8)) {
            return false;
        }
        return n2 == (\u2603 << 4) + 4 + this.rand.nextInt(8);
    }

    @Override
    protected StructureStart getStructureStart(int n, int n2) {
        return new Start(this.worldObj, this.rand, n, n2);
    }

    public static class Start
    extends StructureStart {
        public Start() {
        }

        public Start(World world, Random random, int n, int n2) {
            super(n, n2);
            StructureNetherBridgePieces.Start start = new StructureNetherBridgePieces.Start(random, (n << 4) + 2, (n2 << 4) + 2);
            this.components.add(start);
            start.buildComponent(start, this.components, random);
            List<StructureComponent> \u26032 = start.field_74967_d;
            while (!\u26032.isEmpty()) {
                int n3 = random.nextInt(\u26032.size());
                StructureComponent \u26033 = \u26032.remove(n3);
                \u26033.buildComponent(start, this.components, random);
            }
            this.updateBoundingBox();
            this.setRandomHeight(world, random, 48, 70);
        }
    }
}

