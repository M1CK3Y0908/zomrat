/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.AbstractIterator
 */
package net.minecraft.util;

import com.google.common.collect.AbstractIterator;
import java.util.Iterator;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.util.Vec3i;

public class BlockPos
extends Vec3i {
    public static final BlockPos ORIGIN = new BlockPos(0, 0, 0);
    private static final int NUM_X_BITS;
    private static final int NUM_Z_BITS;
    private static final int NUM_Y_BITS;
    private static final int Y_SHIFT;
    private static final int X_SHIFT;
    private static final long X_MASK;
    private static final long Y_MASK;
    private static final long Z_MASK;

    public BlockPos(int n, int n2, int n3) {
        super(n, n2, n3);
    }

    public BlockPos(double d, double d2, double d3) {
        super(d, d2, d3);
    }

    public BlockPos(Entity entity) {
        this(entity.posX, entity.posY, entity.posZ);
    }

    public BlockPos(Vec3 vec3) {
        this(vec3.xCoord, vec3.yCoord, vec3.zCoord);
    }

    public BlockPos(Vec3i vec3i) {
        this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    public BlockPos add(double d, double d2, double d3) {
        if (d == 0.0 && d2 == 0.0 && d3 == 0.0) {
            return this;
        }
        return new BlockPos((double)this.getX() + d, (double)this.getY() + d2, (double)this.getZ() + d3);
    }

    public BlockPos add(int n, int n2, int n3) {
        if (n == 0 && n2 == 0 && n3 == 0) {
            return this;
        }
        return new BlockPos(this.getX() + n, this.getY() + n2, this.getZ() + n3);
    }

    public BlockPos add(Vec3i vec3i) {
        if (vec3i.getX() == 0 && vec3i.getY() == 0 && vec3i.getZ() == 0) {
            return this;
        }
        return new BlockPos(this.getX() + vec3i.getX(), this.getY() + vec3i.getY(), this.getZ() + vec3i.getZ());
    }

    public BlockPos subtract(Vec3i vec3i) {
        if (vec3i.getX() == 0 && vec3i.getY() == 0 && vec3i.getZ() == 0) {
            return this;
        }
        return new BlockPos(this.getX() - vec3i.getX(), this.getY() - vec3i.getY(), this.getZ() - vec3i.getZ());
    }

    public BlockPos up() {
        return this.up(1);
    }

    public BlockPos up(int n) {
        return this.offset(EnumFacing.UP, n);
    }

    public BlockPos down() {
        return this.down(1);
    }

    public BlockPos down(int n) {
        return this.offset(EnumFacing.DOWN, n);
    }

    public BlockPos north() {
        return this.north(1);
    }

    public BlockPos north(int n) {
        return this.offset(EnumFacing.NORTH, n);
    }

    public BlockPos south() {
        return this.south(1);
    }

    public BlockPos south(int n) {
        return this.offset(EnumFacing.SOUTH, n);
    }

    public BlockPos west() {
        return this.west(1);
    }

    public BlockPos west(int n) {
        return this.offset(EnumFacing.WEST, n);
    }

    public BlockPos east() {
        return this.east(1);
    }

    public BlockPos east(int n) {
        return this.offset(EnumFacing.EAST, n);
    }

    public BlockPos offset(EnumFacing enumFacing) {
        return this.offset(enumFacing, 1);
    }

    public BlockPos offset(EnumFacing enumFacing, int n) {
        if (n == 0) {
            return this;
        }
        return new BlockPos(this.getX() + enumFacing.getFrontOffsetX() * n, this.getY() + enumFacing.getFrontOffsetY() * n, this.getZ() + enumFacing.getFrontOffsetZ() * n);
    }

    @Override
    public BlockPos crossProduct(Vec3i vec3i) {
        return new BlockPos(this.getY() * vec3i.getZ() - this.getZ() * vec3i.getY(), this.getZ() * vec3i.getX() - this.getX() * vec3i.getZ(), this.getX() * vec3i.getY() - this.getY() * vec3i.getX());
    }

    public long toLong() {
        return ((long)this.getX() & X_MASK) << X_SHIFT | ((long)this.getY() & Y_MASK) << Y_SHIFT | ((long)this.getZ() & Z_MASK) << 0;
    }

    public static BlockPos fromLong(long l) {
        int n = (int)(l << 64 - X_SHIFT - NUM_X_BITS >> 64 - NUM_X_BITS);
        \u2603 = (int)(l << 64 - Y_SHIFT - NUM_Y_BITS >> 64 - NUM_Y_BITS);
        \u2603 = (int)(l << 64 - NUM_Z_BITS >> 64 - NUM_Z_BITS);
        return new BlockPos(n, \u2603, \u2603);
    }

    public static Iterable<BlockPos> getAllInBox(BlockPos blockPos, BlockPos blockPos2) {
        \u2603 = new BlockPos(Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ()));
        \u2603 = new BlockPos(Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ()));
        return new Iterable<BlockPos>(){

            @Override
            public Iterator<BlockPos> iterator() {
                return new AbstractIterator<BlockPos>(){
                    private BlockPos lastReturned = null;

                    protected BlockPos computeNext() {
                        if (this.lastReturned == null) {
                            this.lastReturned = \u2603;
                            return this.lastReturned;
                        }
                        if (this.lastReturned.equals(\u2603)) {
                            return (BlockPos)this.endOfData();
                        }
                        int n = this.lastReturned.getX();
                        \u2603 = this.lastReturned.getY();
                        \u2603 = this.lastReturned.getZ();
                        if (n < \u2603.getX()) {
                            ++n;
                        } else if (\u2603 < \u2603.getY()) {
                            n = \u2603.getX();
                            ++\u2603;
                        } else if (\u2603 < \u2603.getZ()) {
                            n = \u2603.getX();
                            \u2603 = \u2603.getY();
                            ++\u2603;
                        }
                        this.lastReturned = new BlockPos(n, \u2603, \u2603);
                        return this.lastReturned;
                    }

                    protected /* synthetic */ Object computeNext() {
                        return this.computeNext();
                    }
                };
            }
        };
    }

    public static Iterable<MutableBlockPos> getAllInBoxMutable(BlockPos blockPos, BlockPos blockPos2) {
        \u2603 = new BlockPos(Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ()));
        \u2603 = new BlockPos(Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ()));
        return new Iterable<MutableBlockPos>(){

            @Override
            public Iterator<MutableBlockPos> iterator() {
                return new AbstractIterator<MutableBlockPos>(){
                    private MutableBlockPos theBlockPos = null;

                    protected MutableBlockPos computeNext() {
                        if (this.theBlockPos == null) {
                            this.theBlockPos = new MutableBlockPos(\u2603.getX(), \u2603.getY(), \u2603.getZ());
                            return this.theBlockPos;
                        }
                        if (this.theBlockPos.equals(\u2603)) {
                            return (MutableBlockPos)this.endOfData();
                        }
                        int n = this.theBlockPos.getX();
                        \u2603 = this.theBlockPos.getY();
                        \u2603 = this.theBlockPos.getZ();
                        if (n < \u2603.getX()) {
                            ++n;
                        } else if (\u2603 < \u2603.getY()) {
                            n = \u2603.getX();
                            ++\u2603;
                        } else if (\u2603 < \u2603.getZ()) {
                            n = \u2603.getX();
                            \u2603 = \u2603.getY();
                            ++\u2603;
                        }
                        this.theBlockPos.x = n;
                        this.theBlockPos.y = \u2603;
                        this.theBlockPos.z = \u2603;
                        return this.theBlockPos;
                    }

                    protected /* synthetic */ Object computeNext() {
                        return this.computeNext();
                    }
                };
            }
        };
    }

    @Override
    public /* synthetic */ Vec3i crossProduct(Vec3i vec3i) {
        return this.crossProduct(vec3i);
    }

    static {
        NUM_Z_BITS = NUM_X_BITS = 1 + MathHelper.calculateLogBaseTwo(MathHelper.roundUpToPowerOfTwo(30000000));
        NUM_Y_BITS = 64 - NUM_X_BITS - NUM_Z_BITS;
        Y_SHIFT = 0 + NUM_Z_BITS;
        X_SHIFT = Y_SHIFT + NUM_Y_BITS;
        X_MASK = (1L << NUM_X_BITS) - 1L;
        Y_MASK = (1L << NUM_Y_BITS) - 1L;
        Z_MASK = (1L << NUM_Z_BITS) - 1L;
    }

    public static final class MutableBlockPos
    extends BlockPos {
        private int x;
        private int y;
        private int z;

        public MutableBlockPos() {
            this(0, 0, 0);
        }

        public MutableBlockPos(int n, int n2, int n3) {
            super(0, 0, 0);
            this.x = n;
            this.y = n2;
            this.z = n3;
        }

        @Override
        public int getX() {
            return this.x;
        }

        @Override
        public int getY() {
            return this.y;
        }

        @Override
        public int getZ() {
            return this.z;
        }

        public MutableBlockPos set(int n, int n2, int n3) {
            this.x = n;
            this.y = n2;
            this.z = n3;
            return this;
        }

        @Override
        public /* synthetic */ Vec3i crossProduct(Vec3i vec3i) {
            return super.crossProduct(vec3i);
        }
    }
}

