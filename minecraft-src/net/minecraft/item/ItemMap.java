/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashMultiset
 *  com.google.common.collect.Iterables
 *  com.google.common.collect.Multiset
 *  com.google.common.collect.Multisets
 */
package net.minecraft.item;

import com.google.common.collect.HashMultiset;
import com.google.common.collect.Iterables;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockStone;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;

public class ItemMap
extends ItemMapBase {
    protected ItemMap() {
        this.setHasSubtypes(true);
    }

    public static MapData loadMapData(int n, World world) {
        String string = "map_" + n;
        MapData \u26032 = (MapData)world.loadItemData(MapData.class, string);
        if (\u26032 == null) {
            \u26032 = new MapData(string);
            world.setItemData(string, \u26032);
        }
        return \u26032;
    }

    public MapData getMapData(ItemStack itemStack, World world) {
        String string = "map_" + itemStack.getMetadata();
        MapData \u26032 = (MapData)world.loadItemData(MapData.class, string);
        if (\u26032 == null && !world.isRemote) {
            itemStack.setItemDamage(world.getUniqueDataId("map"));
            string = "map_" + itemStack.getMetadata();
            \u26032 = new MapData(string);
            \u26032.scale = (byte)3;
            \u26032.calculateMapCenter(world.getWorldInfo().getSpawnX(), world.getWorldInfo().getSpawnZ(), \u26032.scale);
            \u26032.dimension = (byte)world.provider.getDimensionId();
            \u26032.markDirty();
            world.setItemData(string, \u26032);
        }
        return \u26032;
    }

    public void updateMapData(World world, Entity entity, MapData mapData) {
        if (world.provider.getDimensionId() != mapData.dimension || !(entity instanceof EntityPlayer)) {
            return;
        }
        int n = 1 << mapData.scale;
        \u2603 = mapData.xCenter;
        \u2603 = mapData.zCenter;
        \u2603 = MathHelper.floor_double(entity.posX - (double)\u2603) / n + 64;
        \u2603 = MathHelper.floor_double(entity.posZ - (double)\u2603) / n + 64;
        \u2603 = 128 / n;
        if (world.provider.getHasNoSky()) {
            \u2603 /= 2;
        }
        MapData.MapInfo \u26032 = mapData.getMapInfo((EntityPlayer)entity);
        ++\u26032.field_82569_d;
        boolean \u26033 = false;
        for (\u2603 = \u2603 - \u2603 + 1; \u2603 < \u2603 + \u2603; ++\u2603) {
            if ((\u2603 & 0xF) != (\u26032.field_82569_d & 0xF) && !\u26033) continue;
            \u26033 = false;
            double \u260313 = 0.0;
            for (int i = \u2603 - \u2603 - 1; i < \u2603 + \u2603; ++i) {
                if (\u2603 < 0 || i < -1 || \u2603 >= 128 || i >= 128) continue;
                \u2603 = \u2603 - \u2603;
                \u2603 = i - \u2603;
                boolean bl = \u2603 * \u2603 + \u2603 * \u2603 > (\u2603 - 2) * (\u2603 - 2);
                int \u26034 = (\u2603 / n + \u2603 - 64) * n;
                int \u26035 = (\u2603 / n + i - 64) * n;
                HashMultiset \u26036 = HashMultiset.create();
                Chunk \u26037 = world.getChunkFromBlockCoords(new BlockPos(\u26034, 0, \u26035));
                if (\u26037.isEmpty()) continue;
                int \u26038 = \u26034 & 0xF;
                int \u26039 = \u26035 & 0xF;
                int \u260310 = 0;
                double \u260311 = 0.0;
                if (world.provider.getHasNoSky()) {
                    int n2 = \u26034 + \u26035 * 231871;
                    if (((n2 = n2 * n2 * 31287121 + n2 * 11) >> 20 & 1) == 0) {
                        \u26036.add((Object)Blocks.dirt.getMapColor(Blocks.dirt.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT)), 10);
                    } else {
                        \u26036.add((Object)Blocks.stone.getMapColor(Blocks.stone.getDefaultState().withProperty(BlockStone.VARIANT, BlockStone.EnumType.STONE)), 100);
                    }
                    \u260311 = 100.0;
                } else {
                    BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
                    for (int j = 0; j < n; ++j) {
                        for (\u2603 = 0; \u2603 < n; ++\u2603) {
                            int n3;
                            n3 = \u26037.getHeightValue(j + \u26038, \u2603 + \u26039) + 1;
                            IBlockState iBlockState = Blocks.air.getDefaultState();
                            if (n3 > 1) {
                                while ((iBlockState = \u26037.getBlockState(mutableBlockPos.set(j + \u26038, --n3, \u2603 + \u26039))).getBlock().getMapColor(iBlockState) == MapColor.airColor && n3 > 0) {
                                }
                                if (n3 > 0 && iBlockState.getBlock().getMaterial().isLiquid()) {
                                    int n4 = n3 - 1;
                                    do {
                                        Block block = \u26037.getBlock(j + \u26038, n4--, \u2603 + \u26039);
                                        ++\u260310;
                                    } while (n4 > 0 && block.getMaterial().isLiquid());
                                }
                            }
                            \u260311 += (double)n3 / (double)(n * n);
                            \u26036.add((Object)iBlockState.getBlock().getMapColor(iBlockState));
                        }
                    }
                }
                \u260310 /= n * n;
                double \u260312 = (\u260311 - \u260313) * 4.0 / (double)(n + 4) + ((double)(\u2603 + i & 1) - 0.5) * 0.4;
                \u2603 = 1;
                if (\u260312 > 0.6) {
                    \u2603 = 2;
                }
                if (\u260312 < -0.6) {
                    \u2603 = 0;
                }
                if ((\u2603 = (MapColor)Iterables.getFirst((Iterable)Multisets.copyHighestCountFirst((Multiset)\u26036), (Object)MapColor.airColor)) == MapColor.waterColor) {
                    \u260312 = (double)\u260310 * 0.1 + (double)(\u2603 + i & 1) * 0.2;
                    \u2603 = 1;
                    if (\u260312 < 0.5) {
                        \u2603 = 2;
                    }
                    if (\u260312 > 0.9) {
                        \u2603 = 0;
                    }
                }
                \u260313 = \u260311;
                if (i < 0 || \u2603 * \u2603 + \u2603 * \u2603 >= \u2603 * \u2603 || bl && (\u2603 + i & 1) == 0 || (\u2603 = mapData.colors[\u2603 + i * 128]) == (n4 = (int)((byte)(\u2603.colorIndex * 4 + \u2603)))) continue;
                mapData.colors[\u2603 + i * 128] = n4;
                mapData.updateMapData(\u2603, i);
                \u26033 = true;
            }
        }
    }

    @Override
    public void onUpdate(ItemStack itemStack, World world, Entity entity, int n, boolean bl2) {
        boolean bl2;
        if (world.isRemote) {
            return;
        }
        MapData mapData = this.getMapData(itemStack, world);
        if (entity instanceof EntityPlayer) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            mapData.updateVisiblePlayers(entityPlayer, itemStack);
        }
        if (bl2) {
            this.updateMapData(world, entity, mapData);
        }
    }

    @Override
    public Packet createMapDataPacket(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        return this.getMapData(itemStack, world).getMapPacket(itemStack, world, entityPlayer);
    }

    @Override
    public void onCreated(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        if (itemStack.hasTagCompound() && itemStack.getTagCompound().getBoolean("map_is_scaling")) {
            MapData mapData = Items.filled_map.getMapData(itemStack, world);
            itemStack.setItemDamage(world.getUniqueDataId("map"));
            \u2603 = new MapData("map_" + itemStack.getMetadata());
            \u2603.scale = (byte)(mapData.scale + 1);
            if (\u2603.scale > 4) {
                \u2603.scale = (byte)4;
            }
            \u2603.calculateMapCenter(mapData.xCenter, mapData.zCenter, \u2603.scale);
            \u2603.dimension = mapData.dimension;
            \u2603.markDirty();
            world.setItemData("map_" + itemStack.getMetadata(), \u2603);
        }
    }

    @Override
    public void addInformation(ItemStack itemStack, EntityPlayer entityPlayer, List<String> list, boolean bl) {
        MapData mapData = this.getMapData(itemStack, entityPlayer.worldObj);
        if (bl) {
            if (mapData == null) {
                list.add("Unknown map");
            } else {
                list.add("Scaling at 1:" + (1 << mapData.scale));
                list.add("(Level " + mapData.scale + "/" + 4 + ")");
            }
        }
    }
}

