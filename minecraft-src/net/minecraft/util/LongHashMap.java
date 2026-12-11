/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

public class LongHashMap<V> {
    private transient Entry<V>[] hashArray = new Entry[4096];
    private transient int numHashElements;
    private int mask = this.hashArray.length - 1;
    private int capacity = 3072;
    private final float percentUseable;
    private volatile transient int modCount;

    public LongHashMap() {
        this.percentUseable = 0.75f;
    }

    private static int getHashedKey(long l) {
        return LongHashMap.hash((int)(l ^ l >>> 32));
    }

    private static int hash(int n) {
        n ^= n >>> 20 ^ n >>> 12;
        return n ^ n >>> 7 ^ n >>> 4;
    }

    private static int getHashIndex(int n, int n2) {
        return n & n2;
    }

    public int getNumHashElements() {
        return this.numHashElements;
    }

    public V getValueByKey(long l) {
        int n = LongHashMap.getHashedKey(l);
        Entry<V> \u26032 = this.hashArray[LongHashMap.getHashIndex(n, this.mask)];
        while (\u26032 != null) {
            if (\u26032.key == l) {
                return \u26032.value;
            }
            \u26032 = \u26032.nextEntry;
        }
        return null;
    }

    public boolean containsItem(long l) {
        return this.getEntry(l) != null;
    }

    final Entry<V> getEntry(long l) {
        int n = LongHashMap.getHashedKey(l);
        Entry<V> \u26032 = this.hashArray[LongHashMap.getHashIndex(n, this.mask)];
        while (\u26032 != null) {
            if (\u26032.key == l) {
                return \u26032;
            }
            \u26032 = \u26032.nextEntry;
        }
        return null;
    }

    public void add(long l, V v) {
        int n = LongHashMap.getHashedKey(l);
        \u2603 = LongHashMap.getHashIndex(n, this.mask);
        Entry<V> \u26032 = this.hashArray[\u2603];
        while (\u26032 != null) {
            if (\u26032.key == l) {
                \u26032.value = v;
                return;
            }
            \u26032 = \u26032.nextEntry;
        }
        ++this.modCount;
        this.createKey(n, l, v, \u2603);
    }

    private void resizeTable(int n) {
        Entry<V>[] entryArray = this.hashArray;
        int \u26032 = entryArray.length;
        if (\u26032 == 0x40000000) {
            this.capacity = Integer.MAX_VALUE;
            return;
        }
        Entry[] \u26033 = new Entry[n];
        this.copyHashTableTo(\u26033);
        this.hashArray = \u26033;
        this.mask = this.hashArray.length - 1;
        this.capacity = (int)((float)n * this.percentUseable);
    }

    private void copyHashTableTo(Entry<V>[] entryArray) {
        \u2603 = this.hashArray;
        int n = entryArray.length;
        for (\u2603 = 0; \u2603 < \u2603.length; ++\u2603) {
            Entry<V> entry = \u2603[\u2603];
            if (entry == null) continue;
            \u2603[\u2603] = null;
            do {
                \u2603 = entry.nextEntry;
                int n2 = LongHashMap.getHashIndex(entry.hash, n - 1);
                entry.nextEntry = entryArray[n2];
                entryArray[n2] = entry;
            } while ((entry = \u2603) != null);
        }
    }

    public V remove(long l) {
        Entry<V> entry = this.removeKey(l);
        return entry == null ? null : (V)entry.value;
    }

    final Entry<V> removeKey(long l) {
        int n = LongHashMap.getHashedKey(l);
        \u2603 = LongHashMap.getHashIndex(n, this.mask);
        Entry<V> \u26032 = \u2603 = this.hashArray[\u2603];
        while (\u26032 != null) {
            Entry entry = \u26032.nextEntry;
            if (\u26032.key == l) {
                ++this.modCount;
                --this.numHashElements;
                if (\u2603 == \u26032) {
                    this.hashArray[\u2603] = entry;
                } else {
                    \u2603.nextEntry = entry;
                }
                return \u26032;
            }
            \u2603 = \u26032;
            \u26032 = entry;
        }
        return \u26032;
    }

    private void createKey(int n, long l, V v, int n2) {
        Entry<V> entry = this.hashArray[n2];
        this.hashArray[n2] = new Entry<V>(n, l, v, entry);
        if (this.numHashElements++ >= this.capacity) {
            this.resizeTable(2 * this.hashArray.length);
        }
    }

    static class Entry<V> {
        final long key;
        V value;
        Entry<V> nextEntry;
        final int hash;

        Entry(int n, long l, V v, Entry<V> entry) {
            this.value = v;
            this.nextEntry = entry;
            this.key = l;
            this.hash = n;
        }

        public final long getKey() {
            return this.key;
        }

        public final V getValue() {
            return this.value;
        }

        public final boolean equals(Object object) {
            if (!(object instanceof Entry)) {
                return false;
            }
            Entry entry = (Entry)object;
            Long \u26032 = this.getKey();
            return (\u26032 == (\u2603 = Long.valueOf(entry.getKey())) || \u26032 != null && ((Object)\u26032).equals(\u2603)) && ((\u2603 = this.getValue()) == (\u2603 = entry.getValue()) || \u2603 != null && \u2603.equals(\u2603));
        }

        public final int hashCode() {
            return LongHashMap.getHashedKey(this.key);
        }

        public final String toString() {
            return this.getKey() + "=" + this.getValue();
        }
    }
}

