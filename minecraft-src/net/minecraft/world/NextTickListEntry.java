/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world;

import net.minecraft.block.Block;
import net.minecraft.util.BlockPos;

public class NextTickListEntry
implements Comparable<NextTickListEntry> {
    private static long nextTickEntryID;
    private final Block block;
    public final BlockPos position;
    public long scheduledTime;
    public int priority;
    private long tickEntryID = nextTickEntryID++;

    public NextTickListEntry(BlockPos blockPos, Block block) {
        this.position = blockPos;
        this.block = block;
    }

    public boolean equals(Object object) {
        if (object instanceof NextTickListEntry) {
            NextTickListEntry nextTickListEntry = (NextTickListEntry)object;
            return this.position.equals(nextTickListEntry.position) && Block.isEqualTo(this.block, nextTickListEntry.block);
        }
        return false;
    }

    public int hashCode() {
        return this.position.hashCode();
    }

    public NextTickListEntry setScheduledTime(long l) {
        this.scheduledTime = l;
        return this;
    }

    public void setPriority(int n) {
        this.priority = n;
    }

    @Override
    public int compareTo(NextTickListEntry nextTickListEntry) {
        if (this.scheduledTime < nextTickListEntry.scheduledTime) {
            return -1;
        }
        if (this.scheduledTime > nextTickListEntry.scheduledTime) {
            return 1;
        }
        if (this.priority != nextTickListEntry.priority) {
            return this.priority - nextTickListEntry.priority;
        }
        if (this.tickEntryID < nextTickListEntry.tickEntryID) {
            return -1;
        }
        if (this.tickEntryID > nextTickListEntry.tickEntryID) {
            return 1;
        }
        return 0;
    }

    public String toString() {
        return Block.getIdFromBlock(this.block) + ": " + this.position + ", " + this.scheduledTime + ", " + this.priority + ", " + this.tickEntryID;
    }

    public Block getBlock() {
        return this.block;
    }

    @Override
    public /* synthetic */ int compareTo(Object object) {
        return this.compareTo((NextTickListEntry)object);
    }
}

