/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 */
package net.minecraft.world.storage;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S34PacketMaps;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;
import net.minecraft.util.Vec4b;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

public class MapData
extends WorldSavedData {
    public int xCenter;
    public int zCenter;
    public byte dimension;
    public byte scale;
    public byte[] colors = new byte[16384];
    public List<MapInfo> playersArrayList = Lists.newArrayList();
    private Map<EntityPlayer, MapInfo> playersHashMap = Maps.newHashMap();
    public Map<String, Vec4b> mapDecorations = Maps.newLinkedHashMap();

    public MapData(String string) {
        super(string);
    }

    public void calculateMapCenter(double d, double d2, int n) {
        \u2603 = 128 * (1 << n);
        \u2603 = MathHelper.floor_double((d + 64.0) / (double)\u2603);
        \u2603 = MathHelper.floor_double((d2 + 64.0) / (double)\u2603);
        this.xCenter = \u2603 * \u2603 + \u2603 / 2 - 64;
        this.zCenter = \u2603 * \u2603 + \u2603 / 2 - 64;
    }

    @Override
    public void readFromNBT(NBTTagCompound nBTTagCompound) {
        this.dimension = nBTTagCompound.getByte("dimension");
        this.xCenter = nBTTagCompound.getInteger("xCenter");
        this.zCenter = nBTTagCompound.getInteger("zCenter");
        this.scale = nBTTagCompound.getByte("scale");
        this.scale = (byte)MathHelper.clamp_int(this.scale, 0, 4);
        int n = nBTTagCompound.getShort("width");
        \u2603 = nBTTagCompound.getShort("height");
        if (n == 128 && \u2603 == 128) {
            this.colors = nBTTagCompound.getByteArray("colors");
        } else {
            byte[] byArray = nBTTagCompound.getByteArray("colors");
            this.colors = new byte[16384];
            int \u26032 = (128 - n) / 2;
            int \u26033 = (128 - \u2603) / 2;
            for (int i = 0; i < \u2603; ++i) {
                \u2603 = i + \u26033;
                if (\u2603 < 0 && \u2603 >= 128) continue;
                for (\u2603 = 0; \u2603 < n; ++\u2603) {
                    \u2603 = \u2603 + \u26032;
                    if (\u2603 < 0 && \u2603 >= 128) continue;
                    this.colors[\u2603 + \u2603 * 128] = byArray[\u2603 + i * n];
                }
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nBTTagCompound) {
        nBTTagCompound.setByte("dimension", this.dimension);
        nBTTagCompound.setInteger("xCenter", this.xCenter);
        nBTTagCompound.setInteger("zCenter", this.zCenter);
        nBTTagCompound.setByte("scale", this.scale);
        nBTTagCompound.setShort("width", (short)128);
        nBTTagCompound.setShort("height", (short)128);
        nBTTagCompound.setByteArray("colors", this.colors);
    }

    public void updateVisiblePlayers(EntityPlayer entityPlayer2, ItemStack itemStack2) {
        ItemStack itemStack2;
        Object \u26032;
        EntityPlayer entityPlayer2;
        if (!this.playersHashMap.containsKey(entityPlayer2)) {
            MapInfo mapInfo = new MapInfo(entityPlayer2);
            this.playersHashMap.put(entityPlayer2, mapInfo);
            this.playersArrayList.add(mapInfo);
        }
        if (!entityPlayer2.inventory.hasItemStack(itemStack2)) {
            this.mapDecorations.remove(entityPlayer2.getName());
        }
        for (int i = 0; i < this.playersArrayList.size(); ++i) {
            \u26032 = this.playersArrayList.get(i);
            if (((MapInfo)\u26032).entityplayerObj.isDead || !((MapInfo)\u26032).entityplayerObj.inventory.hasItemStack(itemStack2) && !itemStack2.isOnItemFrame()) {
                this.playersHashMap.remove(((MapInfo)\u26032).entityplayerObj);
                this.playersArrayList.remove(\u26032);
                continue;
            }
            if (itemStack2.isOnItemFrame() || ((MapInfo)\u26032).entityplayerObj.dimension != this.dimension) continue;
            this.updateDecorations(0, ((MapInfo)\u26032).entityplayerObj.worldObj, ((MapInfo)\u26032).entityplayerObj.getName(), ((MapInfo)\u26032).entityplayerObj.posX, ((MapInfo)\u26032).entityplayerObj.posZ, ((MapInfo)\u26032).entityplayerObj.rotationYaw);
        }
        if (itemStack2.isOnItemFrame()) {
            EntityItemFrame entityItemFrame = itemStack2.getItemFrame();
            \u26032 = entityItemFrame.getHangingPosition();
            this.updateDecorations(1, entityPlayer2.worldObj, "frame-" + entityItemFrame.getEntityId(), ((Vec3i)\u26032).getX(), ((Vec3i)\u26032).getZ(), entityItemFrame.facingDirection.getHorizontalIndex() * 90);
        }
        if (itemStack2.hasTagCompound() && itemStack2.getTagCompound().hasKey("Decorations", 9)) {
            NBTTagList \u26033 = itemStack2.getTagCompound().getTagList("Decorations", 10);
            for (int i = 0; i < \u26033.tagCount(); ++i) {
                NBTTagCompound nBTTagCompound = \u26033.getCompoundTagAt(i);
                if (this.mapDecorations.containsKey(nBTTagCompound.getString("id"))) continue;
                this.updateDecorations(nBTTagCompound.getByte("type"), entityPlayer2.worldObj, nBTTagCompound.getString("id"), nBTTagCompound.getDouble("x"), nBTTagCompound.getDouble("z"), nBTTagCompound.getDouble("rot"));
            }
        }
    }

    private void updateDecorations(int n, World world, String string, double d, double d2, double d3) {
        byte \u26036;
        int n2 = 1 << this.scale;
        float \u26032 = (float)(d - (double)this.xCenter) / (float)n2;
        float \u26033 = (float)(d2 - (double)this.zCenter) / (float)n2;
        byte \u26034 = (byte)((double)(\u26032 * 2.0f) + 0.5);
        byte \u26035 = (byte)((double)(\u26033 * 2.0f) + 0.5);
        \u2603 = 63;
        if (\u26032 >= (float)(-\u2603) && \u26033 >= (float)(-\u2603) && \u26032 <= (float)\u2603 && \u26033 <= (float)\u2603) {
            \u26036 = (byte)((d3 += d3 < 0.0 ? -8.0 : 8.0) * 16.0 / 360.0);
            if (this.dimension < 0) {
                int n3 = (int)(world.getWorldInfo().getWorldTime() / 10L);
                \u26036 = (byte)(n3 * n3 * 34187121 + n3 * 121 >> 15 & 0xF);
            }
        } else if (Math.abs(\u26032) < 320.0f && Math.abs(\u26033) < 320.0f) {
            n = 6;
            \u26036 = 0;
            if (\u26032 <= (float)(-\u2603)) {
                \u26034 = (byte)((double)(\u2603 * 2) + 2.5);
            }
            if (\u26033 <= (float)(-\u2603)) {
                \u26035 = (byte)((double)(\u2603 * 2) + 2.5);
            }
            if (\u26032 >= (float)\u2603) {
                \u26034 = (byte)(\u2603 * 2 + 1);
            }
            if (\u26033 >= (float)\u2603) {
                \u26035 = (byte)(\u2603 * 2 + 1);
            }
        } else {
            this.mapDecorations.remove(string);
            return;
        }
        this.mapDecorations.put(string, new Vec4b((byte)n, \u26034, \u26035, \u26036));
    }

    public Packet getMapPacket(ItemStack itemStack, World world, EntityPlayer entityPlayer) {
        MapInfo mapInfo = this.playersHashMap.get(entityPlayer);
        if (mapInfo == null) {
            return null;
        }
        return mapInfo.getPacket(itemStack);
    }

    public void updateMapData(int n, int n2) {
        super.markDirty();
        for (MapInfo mapInfo : this.playersArrayList) {
            mapInfo.update(n, n2);
        }
    }

    public MapInfo getMapInfo(EntityPlayer entityPlayer) {
        MapInfo mapInfo = this.playersHashMap.get(entityPlayer);
        if (mapInfo == null) {
            mapInfo = new MapInfo(entityPlayer);
            this.playersHashMap.put(entityPlayer, mapInfo);
            this.playersArrayList.add(mapInfo);
        }
        return mapInfo;
    }

    public class MapInfo {
        public final EntityPlayer entityplayerObj;
        private boolean field_176105_d = true;
        private int minX = 0;
        private int minY = 0;
        private int maxX = 127;
        private int maxY = 127;
        private int field_176109_i;
        public int field_82569_d;

        public MapInfo(EntityPlayer entityPlayer) {
            this.entityplayerObj = entityPlayer;
        }

        public Packet getPacket(ItemStack itemStack) {
            if (this.field_176105_d) {
                this.field_176105_d = false;
                return new S34PacketMaps(itemStack.getMetadata(), MapData.this.scale, MapData.this.mapDecorations.values(), MapData.this.colors, this.minX, this.minY, this.maxX + 1 - this.minX, this.maxY + 1 - this.minY);
            }
            if (this.field_176109_i++ % 5 == 0) {
                return new S34PacketMaps(itemStack.getMetadata(), MapData.this.scale, MapData.this.mapDecorations.values(), MapData.this.colors, 0, 0, 0, 0);
            }
            return null;
        }

        public void update(int n, int n2) {
            if (this.field_176105_d) {
                this.minX = Math.min(this.minX, n);
                this.minY = Math.min(this.minY, n2);
                this.maxX = Math.max(this.maxX, n);
                this.maxY = Math.max(this.maxY, n2);
            } else {
                this.field_176105_d = true;
                this.minX = n;
                this.minY = n2;
                this.maxX = n;
                this.maxY = n2;
            }
        }
    }
}

