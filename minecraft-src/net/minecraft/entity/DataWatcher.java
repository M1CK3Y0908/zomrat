/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  org.apache.commons.lang3.ObjectUtils
 */
package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Rotations;
import org.apache.commons.lang3.ObjectUtils;

public class DataWatcher {
    private final Entity owner;
    private boolean isBlank = true;
    private static final Map<Class<?>, Integer> dataTypes = Maps.newHashMap();
    private final Map<Integer, WatchableObject> watchedObjects = Maps.newHashMap();
    private boolean objectChanged;
    private ReadWriteLock lock = new ReentrantReadWriteLock();

    public DataWatcher(Entity entity) {
        this.owner = entity;
    }

    public <T> void addObject(int n, T t) {
        Integer n2 = dataTypes.get(t.getClass());
        if (n2 == null) {
            throw new IllegalArgumentException("Unknown data type: " + t.getClass());
        }
        if (n > 31) {
            throw new IllegalArgumentException("Data value id is too big with " + n + "! (Max is " + 31 + ")");
        }
        if (this.watchedObjects.containsKey(n)) {
            throw new IllegalArgumentException("Duplicate id value for " + n + "!");
        }
        WatchableObject \u26032 = new WatchableObject(n2, n, t);
        this.lock.writeLock().lock();
        this.watchedObjects.put(n, \u26032);
        this.lock.writeLock().unlock();
        this.isBlank = false;
    }

    public void addObjectByDataType(int n, int n2) {
        WatchableObject watchableObject = new WatchableObject(n2, n, null);
        this.lock.writeLock().lock();
        this.watchedObjects.put(n, watchableObject);
        this.lock.writeLock().unlock();
        this.isBlank = false;
    }

    public byte getWatchableObjectByte(int n) {
        return (Byte)this.getWatchedObject(n).getObject();
    }

    public short getWatchableObjectShort(int n) {
        return (Short)this.getWatchedObject(n).getObject();
    }

    public int getWatchableObjectInt(int n) {
        return (Integer)this.getWatchedObject(n).getObject();
    }

    public float getWatchableObjectFloat(int n) {
        return ((Float)this.getWatchedObject(n).getObject()).floatValue();
    }

    public String getWatchableObjectString(int n) {
        return (String)this.getWatchedObject(n).getObject();
    }

    public ItemStack getWatchableObjectItemStack(int n) {
        return (ItemStack)this.getWatchedObject(n).getObject();
    }

    private WatchableObject getWatchedObject(int n) {
        this.lock.readLock().lock();
        try {
            WatchableObject watchableObject = this.watchedObjects.get(n);
        }
        catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Getting synched entity data");
            CrashReportCategory \u26032 = crashReport.makeCategory("Synched entity data");
            \u26032.addCrashSection("Data ID", n);
            throw new ReportedException(crashReport);
        }
        this.lock.readLock().unlock();
        return watchableObject;
    }

    public Rotations getWatchableObjectRotations(int n) {
        return (Rotations)this.getWatchedObject(n).getObject();
    }

    public <T> void updateObject(int n, T t) {
        WatchableObject watchableObject = this.getWatchedObject(n);
        if (ObjectUtils.notEqual(t, (Object)watchableObject.getObject())) {
            watchableObject.setObject(t);
            this.owner.onDataWatcherUpdate(n);
            watchableObject.setWatched(true);
            this.objectChanged = true;
        }
    }

    public void setObjectWatched(int n) {
        this.getWatchedObject(n).watched = true;
        this.objectChanged = true;
    }

    public boolean hasObjectChanged() {
        return this.objectChanged;
    }

    public static void writeWatchedListToPacketBuffer(List<WatchableObject> list, PacketBuffer packetBuffer2) throws IOException {
        PacketBuffer packetBuffer2;
        if (list != null) {
            for (WatchableObject watchableObject : list) {
                DataWatcher.writeWatchableObjectToPacketBuffer(packetBuffer2, watchableObject);
            }
        }
        packetBuffer2.writeByte(127);
    }

    public List<WatchableObject> getChanged() {
        ArrayList arrayList = null;
        if (this.objectChanged) {
            this.lock.readLock().lock();
            for (WatchableObject watchableObject : this.watchedObjects.values()) {
                if (!watchableObject.isWatched()) continue;
                watchableObject.setWatched(false);
                if (arrayList == null) {
                    arrayList = Lists.newArrayList();
                }
                arrayList.add(watchableObject);
            }
            this.lock.readLock().unlock();
        }
        this.objectChanged = false;
        return arrayList;
    }

    public void writeTo(PacketBuffer packetBuffer2) throws IOException {
        PacketBuffer packetBuffer2;
        this.lock.readLock().lock();
        for (WatchableObject watchableObject : this.watchedObjects.values()) {
            DataWatcher.writeWatchableObjectToPacketBuffer(packetBuffer2, watchableObject);
        }
        this.lock.readLock().unlock();
        packetBuffer2.writeByte(127);
    }

    public List<WatchableObject> getAllWatched() {
        ArrayList arrayList = null;
        this.lock.readLock().lock();
        for (WatchableObject watchableObject : this.watchedObjects.values()) {
            if (arrayList == null) {
                arrayList = Lists.newArrayList();
            }
            arrayList.add(watchableObject);
        }
        this.lock.readLock().unlock();
        return arrayList;
    }

    private static void writeWatchableObjectToPacketBuffer(PacketBuffer packetBuffer, WatchableObject watchableObject2) throws IOException {
        int n = (watchableObject2.getObjectType() << 5 | watchableObject2.getDataValueId() & 0x1F) & 0xFF;
        packetBuffer.writeByte(n);
        switch (watchableObject2.getObjectType()) {
            case 0: {
                packetBuffer.writeByte(((Byte)watchableObject2.getObject()).byteValue());
                break;
            }
            case 1: {
                packetBuffer.writeShort(((Short)watchableObject2.getObject()).shortValue());
                break;
            }
            case 2: {
                packetBuffer.writeInt((Integer)watchableObject2.getObject());
                break;
            }
            case 3: {
                packetBuffer.writeFloat(((Float)watchableObject2.getObject()).floatValue());
                break;
            }
            case 4: {
                packetBuffer.writeString((String)watchableObject2.getObject());
                break;
            }
            case 5: {
                ItemStack itemStack = (ItemStack)watchableObject2.getObject();
                packetBuffer.writeItemStackToBuffer(itemStack);
                break;
            }
            case 6: {
                WatchableObject watchableObject2;
                BlockPos \u26032 = (BlockPos)watchableObject2.getObject();
                packetBuffer.writeInt(\u26032.getX());
                packetBuffer.writeInt(\u26032.getY());
                packetBuffer.writeInt(\u26032.getZ());
                break;
            }
            case 7: {
                Rotations \u26033 = (Rotations)watchableObject2.getObject();
                packetBuffer.writeFloat(\u26033.getX());
                packetBuffer.writeFloat(\u26033.getY());
                packetBuffer.writeFloat(\u26033.getZ());
            }
        }
    }

    public static List<WatchableObject> readWatchedListFromPacketBuffer(PacketBuffer packetBuffer) throws IOException {
        ArrayList arrayList = null;
        byte \u26032 = packetBuffer.readByte();
        while (\u26032 != 127) {
            if (arrayList == null) {
                arrayList = Lists.newArrayList();
            }
            int n = (\u26032 & 0xE0) >> 5;
            \u2603 = \u26032 & 0x1F;
            WatchableObject \u26033 = null;
            switch (n) {
                case 0: {
                    \u26033 = new WatchableObject(n, \u2603, packetBuffer.readByte());
                    break;
                }
                case 1: {
                    \u26033 = new WatchableObject(n, \u2603, packetBuffer.readShort());
                    break;
                }
                case 2: {
                    \u26033 = new WatchableObject(n, \u2603, packetBuffer.readInt());
                    break;
                }
                case 3: {
                    \u26033 = new WatchableObject(n, \u2603, Float.valueOf(packetBuffer.readFloat()));
                    break;
                }
                case 4: {
                    \u26033 = new WatchableObject(n, \u2603, packetBuffer.readStringFromBuffer(Short.MAX_VALUE));
                    break;
                }
                case 5: {
                    \u26033 = new WatchableObject(n, \u2603, packetBuffer.readItemStackFromBuffer());
                    break;
                }
                case 6: {
                    \u2603 = packetBuffer.readInt();
                    \u2603 = packetBuffer.readInt();
                    \u2603 = packetBuffer.readInt();
                    \u26033 = new WatchableObject(n, \u2603, new BlockPos(\u2603, \u2603, \u2603));
                    break;
                }
                case 7: {
                    float f = packetBuffer.readFloat();
                    \u2603 = packetBuffer.readFloat();
                    \u2603 = packetBuffer.readFloat();
                    \u26033 = new WatchableObject(n, \u2603, new Rotations(f, \u2603, \u2603));
                }
            }
            arrayList.add(\u26033);
            \u26032 = packetBuffer.readByte();
        }
        return arrayList;
    }

    public void updateWatchedObjectsFromList(List<WatchableObject> list) {
        this.lock.writeLock().lock();
        for (WatchableObject watchableObject : list) {
            \u2603 = this.watchedObjects.get(watchableObject.getDataValueId());
            if (\u2603 == null) continue;
            \u2603.setObject(watchableObject.getObject());
            this.owner.onDataWatcherUpdate(watchableObject.getDataValueId());
        }
        this.lock.writeLock().unlock();
        this.objectChanged = true;
    }

    public boolean getIsBlank() {
        return this.isBlank;
    }

    public void func_111144_e() {
        this.objectChanged = false;
    }

    static {
        dataTypes.put(Byte.class, 0);
        dataTypes.put(Short.class, 1);
        dataTypes.put(Integer.class, 2);
        dataTypes.put(Float.class, 3);
        dataTypes.put(String.class, 4);
        dataTypes.put(ItemStack.class, 5);
        dataTypes.put(BlockPos.class, 6);
        dataTypes.put(Rotations.class, 7);
    }

    public static class WatchableObject {
        private final int objectType;
        private final int dataValueId;
        private Object watchedObject;
        private boolean watched;

        public WatchableObject(int n, int n2, Object object) {
            this.dataValueId = n2;
            this.watchedObject = object;
            this.objectType = n;
            this.watched = true;
        }

        public int getDataValueId() {
            return this.dataValueId;
        }

        public void setObject(Object object) {
            this.watchedObject = object;
        }

        public Object getObject() {
            return this.watchedObject;
        }

        public int getObjectType() {
            return this.objectType;
        }

        public boolean isWatched() {
            return this.watched;
        }

        public void setWatched(boolean bl) {
            this.watched = bl;
        }
    }
}

