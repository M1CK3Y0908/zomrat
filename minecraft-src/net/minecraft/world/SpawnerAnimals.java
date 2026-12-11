/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Sets
 */
package net.minecraft.world;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public final class SpawnerAnimals {
    private static final int MOB_COUNT_DIV = (int)Math.pow(17.0, 2.0);
    private final Set<ChunkCoordIntPair> eligibleChunksForSpawning = Sets.newHashSet();

    public int findChunksForSpawning(WorldServer worldServer, boolean bl, boolean bl2, boolean bl3) {
        Object \u260322;
        if (!bl && !bl2) {
            return 0;
        }
        this.eligibleChunksForSpawning.clear();
        int n = 0;
        for (Object \u260322 : worldServer.playerEntities) {
            if (((EntityPlayer)\u260322).isSpectator()) continue;
            int n2 = MathHelper.floor_double(((EntityPlayer)\u260322).posX / 16.0);
            \u2603 = MathHelper.floor_double(((EntityPlayer)\u260322).posZ / 16.0);
            \u2603 = 8;
            for (\u2603 = -\u2603; \u2603 <= \u2603; ++\u2603) {
                for (\u2603 = -\u2603; \u2603 <= \u2603; ++\u2603) {
                    \u2603 = \u2603 == -\u2603 || \u2603 == \u2603 || \u2603 == -\u2603 || \u2603 == \u2603 ? 1 : 0;
                    ChunkCoordIntPair chunkCoordIntPair = new ChunkCoordIntPair(\u2603 + n2, \u2603 + \u2603);
                    if (this.eligibleChunksForSpawning.contains(chunkCoordIntPair)) continue;
                    ++n;
                    if (\u2603 != 0 || !worldServer.getWorldBorder().contains(chunkCoordIntPair)) continue;
                    this.eligibleChunksForSpawning.add(chunkCoordIntPair);
                }
            }
        }
        int n3 = 0;
        \u260322 = worldServer.getSpawnPoint();
        for (EnumCreatureType enumCreatureType : EnumCreatureType.values()) {
            if (enumCreatureType.getPeacefulCreature() && !bl2 || !enumCreatureType.getPeacefulCreature() && !bl || enumCreatureType.getAnimal() && !bl3 || (\u2603 = worldServer.countEntities(enumCreatureType.getCreatureClass())) > (\u2603 = enumCreatureType.getMaxNumberOfCreature() * n / MOB_COUNT_DIV)) continue;
            block6: for (ChunkCoordIntPair chunkCoordIntPair : this.eligibleChunksForSpawning) {
                BlockPos blockPos = SpawnerAnimals.getRandomChunkPosition(worldServer, chunkCoordIntPair.chunkXPos, chunkCoordIntPair.chunkZPos);
                int \u26033 = blockPos.getX();
                int \u26034 = blockPos.getY();
                int \u26035 = blockPos.getZ();
                Block \u26036 = worldServer.getBlockState(blockPos).getBlock();
                if (\u26036.isNormalCube()) continue;
                int \u26037 = 0;
                block7: for (int i = 0; i < 3; ++i) {
                    \u2603 = \u26033;
                    \u2603 = \u26034;
                    \u2603 = \u26035;
                    \u2603 = 6;
                    BiomeGenBase.SpawnListEntry spawnListEntry = null;
                    IEntityLivingData \u26038 = null;
                    for (int j = 0; j < 4; ++j) {
                        BlockPos blockPos2 = new BlockPos(\u2603 += worldServer.rand.nextInt(\u2603) - worldServer.rand.nextInt(\u2603), \u2603 += worldServer.rand.nextInt(1) - worldServer.rand.nextInt(1), \u2603 += worldServer.rand.nextInt(\u2603) - worldServer.rand.nextInt(\u2603));
                        float \u26039 = (float)\u2603 + 0.5f;
                        float \u260310 = (float)\u2603 + 0.5f;
                        if (worldServer.isAnyPlayerWithinRangeAt(\u26039, \u2603, \u260310, 24.0) || ((Vec3i)\u260322).distanceSq(\u26039, \u2603, \u260310) < 576.0) continue;
                        if (spawnListEntry == null && (spawnListEntry = worldServer.getSpawnListEntryForTypeAt(enumCreatureType, blockPos2)) == null) continue block7;
                        if (!worldServer.canCreatureTypeSpawnHere(enumCreatureType, spawnListEntry, blockPos2) || !SpawnerAnimals.canCreatureTypeSpawnAtLocation(EntitySpawnPlacementRegistry.getPlacementForEntity(spawnListEntry.entityClass), worldServer, blockPos2)) continue;
                        try {
                            EntityLiving entityLiving = spawnListEntry.entityClass.getConstructor(World.class).newInstance(worldServer);
                        }
                        catch (Exception exception) {
                            exception.printStackTrace();
                            return n3;
                        }
                        entityLiving.setLocationAndAngles(\u26039, \u2603, \u260310, worldServer.rand.nextFloat() * 360.0f, 0.0f);
                        if (entityLiving.getCanSpawnHere() && entityLiving.isNotColliding()) {
                            \u26038 = entityLiving.onInitialSpawn(worldServer.getDifficultyForLocation(new BlockPos(entityLiving)), \u26038);
                            if (entityLiving.isNotColliding()) {
                                ++\u26037;
                                worldServer.spawnEntityInWorld(entityLiving);
                            }
                            if (\u26037 >= entityLiving.getMaxSpawnedInChunk()) continue block6;
                        }
                        n3 += \u26037;
                    }
                }
            }
        }
        return n3;
    }

    protected static BlockPos getRandomChunkPosition(World world, int n, int n2) {
        Chunk chunk = world.getChunkFromChunkCoords(n, n2);
        int \u26032 = n * 16 + world.rand.nextInt(16);
        int \u26033 = n2 * 16 + world.rand.nextInt(16);
        int \u26034 = MathHelper.roundUp(chunk.getHeight(new BlockPos(\u26032, 0, \u26033)) + 1, 16);
        int \u26035 = world.rand.nextInt(\u26034 > 0 ? \u26034 : chunk.getTopFilledSegment() + 16 - 1);
        return new BlockPos(\u26032, \u26035, \u26033);
    }

    public static boolean canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType spawnPlacementType, World world, BlockPos blockPos) {
        if (world.getWorldBorder().contains(blockPos)) {
            Block block = world.getBlockState(blockPos).getBlock();
            if (spawnPlacementType == EntityLiving.SpawnPlacementType.IN_WATER) {
                return block.getMaterial().isLiquid() && world.getBlockState(blockPos.down()).getBlock().getMaterial().isLiquid() && !world.getBlockState(blockPos.up()).getBlock().isNormalCube();
            }
            BlockPos \u26032 = blockPos.down();
            if (!World.doesBlockHaveSolidTopSurface(world, \u26032)) {
                return false;
            }
            \u2603 = world.getBlockState(\u26032).getBlock();
            boolean \u26033 = \u2603 != Blocks.bedrock && \u2603 != Blocks.barrier;
            return \u26033 && !block.isNormalCube() && !block.getMaterial().isLiquid() && !world.getBlockState(blockPos.up()).getBlock().isNormalCube();
        }
        return false;
    }

    public static void performWorldGenSpawning(World world, BiomeGenBase biomeGenBase, int n, int n2, int n3, int n4, Random random2) {
        List<BiomeGenBase.SpawnListEntry> list = biomeGenBase.getSpawnableList(EnumCreatureType.CREATURE);
        if (list.isEmpty()) {
            return;
        }
        while (random2.nextFloat() < biomeGenBase.getSpawningChance()) {
            BiomeGenBase.SpawnListEntry spawnListEntry = WeightedRandom.getRandomItem(world.rand, list);
            int \u26032 = spawnListEntry.minGroupCount + random2.nextInt(1 + spawnListEntry.maxGroupCount - spawnListEntry.minGroupCount);
            IEntityLivingData \u26033 = null;
            int \u26034 = n + random2.nextInt(n3);
            int \u26035 = n2 + random2.nextInt(n4);
            int \u26036 = \u26034;
            int \u26037 = \u26035;
            for (int i = 0; i < \u26032; ++i) {
                boolean bl = false;
                for (int j = 0; !bl && j < 4; ++j) {
                    Random random2;
                    BlockPos blockPos = world.getTopSolidOrLiquidBlock(new BlockPos(\u26034, 0, \u26035));
                    if (SpawnerAnimals.canCreatureTypeSpawnAtLocation(EntityLiving.SpawnPlacementType.ON_GROUND, world, blockPos)) {
                        try {
                            EntityLiving entityLiving = spawnListEntry.entityClass.getConstructor(World.class).newInstance(world);
                        }
                        catch (Exception exception) {
                            exception.printStackTrace();
                            continue;
                        }
                        entityLiving.setLocationAndAngles((float)\u26034 + 0.5f, blockPos.getY(), (float)\u26035 + 0.5f, random2.nextFloat() * 360.0f, 0.0f);
                        world.spawnEntityInWorld(entityLiving);
                        \u26033 = entityLiving.onInitialSpawn(world.getDifficultyForLocation(new BlockPos(entityLiving)), \u26033);
                        bl = true;
                    }
                    \u26034 += random2.nextInt(5) - random2.nextInt(5);
                    \u26035 += random2.nextInt(5) - random2.nextInt(5);
                    while (\u26034 < n || \u26034 >= n + n3 || \u26035 < n2 || \u26035 >= n2 + n3) {
                        \u26034 = \u26036 + random2.nextInt(5) - random2.nextInt(5);
                        \u26035 = \u26037 + random2.nextInt(5) - random2.nextInt(5);
                    }
                }
            }
        }
    }
}

