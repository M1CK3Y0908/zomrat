/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.biome;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenIcePath;
import net.minecraft.world.gen.feature.WorldGenIceSpike;
import net.minecraft.world.gen.feature.WorldGenTaiga2;

public class BiomeGenSnow
extends BiomeGenBase {
    private boolean field_150615_aC;
    private WorldGenIceSpike field_150616_aD = new WorldGenIceSpike();
    private WorldGenIcePath field_150617_aE = new WorldGenIcePath(4);

    public BiomeGenSnow(int n, boolean bl) {
        super(n);
        this.field_150615_aC = bl;
        if (bl) {
            this.topBlock = Blocks.snow.getDefaultState();
        }
        this.spawnableCreatureList.clear();
    }

    @Override
    public void decorate(World world2, Random random, BlockPos blockPos) {
        World world2;
        if (this.field_150615_aC) {
            int n;
            for (n = 0; n < 3; ++n) {
                \u2603 = random.nextInt(16) + 8;
                \u2603 = random.nextInt(16) + 8;
                this.field_150616_aD.generate(world2, random, world2.getHeight(blockPos.add(\u2603, 0, \u2603)));
            }
            for (n = 0; n < 2; ++n) {
                \u2603 = random.nextInt(16) + 8;
                \u2603 = random.nextInt(16) + 8;
                this.field_150617_aE.generate(world2, random, world2.getHeight(blockPos.add(\u2603, 0, \u2603)));
            }
        }
        super.decorate(world2, random, blockPos);
    }

    @Override
    public WorldGenAbstractTree genBigTreeChance(Random random) {
        return new WorldGenTaiga2(false);
    }

    @Override
    protected BiomeGenBase createMutatedBiome(int n) {
        BiomeGenBase biomeGenBase = new BiomeGenSnow(n, true).func_150557_a(0xD2FFFF, true).setBiomeName(this.biomeName + " Spikes").setEnableSnow().setTemperatureRainfall(0.0f, 0.5f).setHeight(new BiomeGenBase.Height(this.minHeight + 0.1f, this.maxHeight + 0.1f));
        biomeGenBase.minHeight = this.minHeight + 0.3f;
        biomeGenBase.maxHeight = this.maxHeight + 0.4f;
        return biomeGenBase;
    }
}

