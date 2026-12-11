/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

public class IntHashMap<V> {
    private transient Entry<V>[] slots = new Entry[16];
    private transient int count;
    private int threshold = 12;
    private final float growFactor;

    public IntHashMap() {
        this.growFactor = 0.75f;
    }

    private static int computeHash(int n) {
        n ^= n >>> 20 ^ n >>> 12;
        return n ^ n >>> 7 ^ n >>> 4;
    }

    private static int getSlotIndex(int n, int n2) {
        return n & n2 - 1;
    }

    public V lookup(int n) {
        \u2603 = IntHashMap.computeHash(n);
        Entry<V> entry = this.slots[IntHashMap.getSlotIndex(\u2603, this.slots.length)];
        while (entry != null) {
            if (entry.hashEntry == n) {
                return entry.valueEntry;
            }
            entry = entry.nextEntry;
        }
        return null;
    }

    public boolean containsItem(int n) {
        return this.lookupEntry(n) != null;
    }

    final Entry<V> lookupEntry(int n) {
        \u2603 = IntHashMap.computeHash(n);
        Entry<V> entry = this.slots[IntHashMap.getSlotIndex(\u2603, this.slots.length)];
        while (entry != null) {
            if (entry.hashEntry == n) {
                return entry;
            }
            entry = entry.nextEntry;
        }
        return null;
    }

    public void addKey(int n, V v) {
        int n2 = IntHashMap.computeHash(n);
        \u2603 = IntHashMap.getSlotIndex(n2, this.slots.length);
        Entry<V> \u26032 = this.slots[\u2603];
        while (\u26032 != null) {
            if (\u26032.hashEntry == n) {
                \u26032.valueEntry = v;
                return;
            }
            \u26032 = \u26032.nextEntry;
        }
        this.insert(n2, n, v, \u2603);
    }

    private void grow(int n) {
        Entry<V>[] entryArray = this.slots;
        int \u26032 = entryArray.length;
        if (\u26032 == 0x40000000) {
            this.threshold = Integer.MAX_VALUE;
            return;
        }
        Entry[] \u26033 = new Entry[n];
        this.copyTo(\u26033);
        this.slots = \u26033;
        this.threshold = (int)((float)n * this.growFactor);
    }

    private void copyTo(Entry<V>[] entryArray) {
        \u2603 = this.slots;
        int n = entryArray.length;
        for (\u2603 = 0; \u2603 < \u2603.length; ++\u2603) {
            Entry<V> entry = \u2603[\u2603];
            if (entry == null) continue;
            \u2603[\u2603] = null;
            do {
                \u2603 = entry.nextEntry;
                int n2 = IntHashMap.getSlotIndex(entry.slotHash, n);
                entry.nextEntry = entryArray[n2];
                entryArray[n2] = entry;
            } while ((entry = \u2603) != null);
        }
    }

    public V removeObject(int n) {
        Entry<V> entry = this.removeEntry(n);
        return entry == null ? null : (V)entry.valueEntry;
    }

    final Entry<V> removeEntry(int n) {
        \u2603 = IntHashMap.computeHash(n);
        \u2603 = IntHashMap.getSlotIndex(\u2603, this.slots.length);
        Entry<V> entry = \u2603 = this.slots[\u2603];
        while (entry != null) {
            \u2603 = entry.nextEntry;
            if (entry.hashEntry == n) {
                --this.count;
                if (\u2603 == entry) {
                    this.slots[\u2603] = \u2603;
                } else {
                    \u2603.nextEntry = \u2603;
                }
                return entry;
            }
            \u2603 = entry;
            entry = \u2603;
        }
        return entry;
    }

    public void clearMap() {
        Entry<V>[] entryArray = this.slots;
        for (int i = 0; i < entryArray.length; ++i) {
            entryArray[i] = null;
        }
        this.count = 0;
    }

    private void insert(int n, int n2, V v, int n3) {
        Entry<V> entry = this.slots[n3];
        this.slots[n3] = new Entry<V>(n, n2, v, entry);
        if (this.count++ >= this.threshold) {
            this.grow(2 * this.slots.length);
        }
    }

    static class Entry<V> {
        final int hashEntry;
        V valueEntry;
        Entry<V> nextEntry;
        final int slotHash;

        Entry(int n, int n2, V v, Entry<V> entry) {
            this.valueEntry = v;
            this.nextEntry = entry;
            this.hashEntry = n2;
            this.slotHash = n;
        }

        public final int getHash() {
            return this.hashEntry;
        }

        public final V getValue() {
            return this.valueEntry;
        }

        public final boolean equals(Object object) {
            if (!(object instanceof Entry)) {
                return false;
            }
            Entry entry = (Entry)object;
            Integer \u26032 = this.getHash();
            return (\u26032 == (\u2603 = Integer.valueOf(entry.getHash())) || \u26032 != null && ((Object)\u26032).equals(\u2603)) && ((\u2603 = this.getValue()) == (\u2603 = entry.getValue()) || \u2603 != null && \u2603.equals(\u2603));
        }

        public final int hashCode() {
            return IntHashMap.computeHash(this.hashEntry);
        }

        public final String toString() {
            return this.getHash() + "=" + this.getValue();
        }
    }
}

