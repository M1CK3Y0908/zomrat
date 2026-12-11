/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Iterators
 *  com.google.common.collect.Maps
 */
package net.minecraft.util;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3i;

public enum EnumFacing implements IStringSerializable
{
    DOWN(0, 1, -1, "down", AxisDirection.NEGATIVE, Axis.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "up", AxisDirection.POSITIVE, Axis.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "north", AxisDirection.NEGATIVE, Axis.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "south", AxisDirection.POSITIVE, Axis.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "west", AxisDirection.NEGATIVE, Axis.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "east", AxisDirection.POSITIVE, Axis.X, new Vec3i(1, 0, 0));

    private final int index;
    private final int opposite;
    private final int horizontalIndex;
    private final String name;
    private final Axis axis;
    private final AxisDirection axisDirection;
    private final Vec3i directionVec;
    private static final EnumFacing[] VALUES;
    private static final EnumFacing[] HORIZONTALS;
    private static final Map<String, EnumFacing> NAME_LOOKUP;

    private EnumFacing(int n2, int n3, int n4, String string2, AxisDirection axisDirection, Axis axis, Vec3i vec3i) {
        this.index = n2;
        this.horizontalIndex = n4;
        this.opposite = n3;
        this.name = string2;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.directionVec = vec3i;
    }

    public int getIndex() {
        return this.index;
    }

    public int getHorizontalIndex() {
        return this.horizontalIndex;
    }

    public AxisDirection getAxisDirection() {
        return this.axisDirection;
    }

    public EnumFacing getOpposite() {
        return EnumFacing.getFront(this.opposite);
    }

    public EnumFacing rotateAround(Axis axis) {
        switch (axis) {
            case X: {
                if (this == WEST || this == EAST) {
                    return this;
                }
                return this.rotateX();
            }
            case Y: {
                if (this == UP || this == DOWN) {
                    return this;
                }
                return this.rotateY();
            }
            case Z: {
                if (this == NORTH || this == SOUTH) {
                    return this;
                }
                return this.rotateZ();
            }
        }
        throw new IllegalStateException("Unable to get CW facing for axis " + axis);
    }

    public EnumFacing rotateY() {
        switch (this) {
            case NORTH: {
                return EAST;
            }
            case EAST: {
                return SOUTH;
            }
            case SOUTH: {
                return WEST;
            }
            case WEST: {
                return NORTH;
            }
        }
        throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
    }

    private EnumFacing rotateX() {
        switch (this) {
            case UP: {
                return NORTH;
            }
            case NORTH: {
                return DOWN;
            }
            case DOWN: {
                return SOUTH;
            }
            case SOUTH: {
                return UP;
            }
        }
        throw new IllegalStateException("Unable to get X-rotated facing of " + this);
    }

    private EnumFacing rotateZ() {
        switch (this) {
            case UP: {
                return EAST;
            }
            case EAST: {
                return DOWN;
            }
            case DOWN: {
                return WEST;
            }
            case WEST: {
                return UP;
            }
        }
        throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
    }

    public EnumFacing rotateYCCW() {
        switch (this) {
            case NORTH: {
                return WEST;
            }
            case EAST: {
                return NORTH;
            }
            case SOUTH: {
                return EAST;
            }
            case WEST: {
                return SOUTH;
            }
        }
        throw new IllegalStateException("Unable to get CCW facing of " + this);
    }

    public int getFrontOffsetX() {
        if (this.axis == Axis.X) {
            return this.axisDirection.getOffset();
        }
        return 0;
    }

    public int getFrontOffsetY() {
        if (this.axis == Axis.Y) {
            return this.axisDirection.getOffset();
        }
        return 0;
    }

    public int getFrontOffsetZ() {
        if (this.axis == Axis.Z) {
            return this.axisDirection.getOffset();
        }
        return 0;
    }

    public String getName2() {
        return this.name;
    }

    public Axis getAxis() {
        return this.axis;
    }

    public static EnumFacing byName(String string) {
        if (string == null) {
            return null;
        }
        return NAME_LOOKUP.get(string.toLowerCase());
    }

    public static EnumFacing getFront(int n) {
        return VALUES[MathHelper.abs_int(n % VALUES.length)];
    }

    public static EnumFacing getHorizontal(int n) {
        return HORIZONTALS[MathHelper.abs_int(n % HORIZONTALS.length)];
    }

    public static EnumFacing fromAngle(double d) {
        return EnumFacing.getHorizontal(MathHelper.floor_double(d / 90.0 + 0.5) & 3);
    }

    public static EnumFacing random(Random random) {
        return EnumFacing.values()[random.nextInt(EnumFacing.values().length)];
    }

    public static EnumFacing getFacingFromVector(float f, float f2, float f3) {
        EnumFacing \u26033 = NORTH;
        float \u26032 = Float.MIN_VALUE;
        for (EnumFacing enumFacing : EnumFacing.values()) {
            float f4 = f * (float)enumFacing.directionVec.getX() + f2 * (float)enumFacing.directionVec.getY() + f3 * (float)enumFacing.directionVec.getZ();
            if (!(f4 > \u26032)) continue;
            \u26032 = f4;
            \u26033 = enumFacing;
        }
        return \u26033;
    }

    public String toString() {
        return this.name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public static EnumFacing getFacingFromAxis(AxisDirection axisDirection2, Axis axis) {
        AxisDirection axisDirection2;
        for (EnumFacing enumFacing : EnumFacing.values()) {
            if (enumFacing.getAxisDirection() != axisDirection2 || enumFacing.getAxis() != axis) continue;
            return enumFacing;
        }
        throw new IllegalArgumentException("No such direction: " + (Object)((Object)axisDirection2) + " " + axis);
    }

    public Vec3i getDirectionVec() {
        return this.directionVec;
    }

    static {
        VALUES = new EnumFacing[6];
        HORIZONTALS = new EnumFacing[4];
        NAME_LOOKUP = Maps.newHashMap();
        EnumFacing[] enumFacingArray = EnumFacing.values();
        int \u26032 = enumFacingArray.length;
        for (int i = 0; i < \u26032; ++i) {
            EnumFacing.VALUES[\u2603.index] = \u2603 = enumFacingArray[i];
            if (\u2603.getAxis().isHorizontal()) {
                EnumFacing.HORIZONTALS[\u2603.horizontalIndex] = \u2603;
            }
            NAME_LOOKUP.put(\u2603.getName2().toLowerCase(), \u2603);
        }
    }

    public static enum Plane implements Predicate<EnumFacing>,
    Iterable<EnumFacing>
    {
        HORIZONTAL,
        VERTICAL;


        public EnumFacing[] facings() {
            switch (this) {
                case HORIZONTAL: {
                    return new EnumFacing[]{NORTH, EAST, SOUTH, WEST};
                }
                case VERTICAL: {
                    return new EnumFacing[]{UP, DOWN};
                }
            }
            throw new Error("Someone's been tampering with the universe!");
        }

        public EnumFacing random(Random random) {
            EnumFacing[] enumFacingArray = this.facings();
            return enumFacingArray[random.nextInt(enumFacingArray.length)];
        }

        public boolean apply(EnumFacing enumFacing) {
            return enumFacing != null && enumFacing.getAxis().getPlane() == this;
        }

        @Override
        public Iterator<EnumFacing> iterator() {
            return Iterators.forArray((Object[])this.facings());
        }

        public /* synthetic */ boolean apply(Object object) {
            return this.apply((EnumFacing)object);
        }
    }

    public static enum AxisDirection {
        POSITIVE(1, "Towards positive"),
        NEGATIVE(-1, "Towards negative");

        private final int offset;
        private final String description;

        private AxisDirection(int n2, String string2) {
            this.offset = n2;
            this.description = string2;
        }

        public int getOffset() {
            return this.offset;
        }

        public String toString() {
            return this.description;
        }
    }

    public static enum Axis implements Predicate<EnumFacing>,
    IStringSerializable
    {
        X("x", Plane.HORIZONTAL),
        Y("y", Plane.VERTICAL),
        Z("z", Plane.HORIZONTAL);

        private static final Map<String, Axis> NAME_LOOKUP;
        private final String name;
        private final Plane plane;

        private Axis(String string2, Plane plane) {
            this.name = string2;
            this.plane = plane;
        }

        public static Axis byName(String string) {
            if (string == null) {
                return null;
            }
            return NAME_LOOKUP.get(string.toLowerCase());
        }

        public String getName2() {
            return this.name;
        }

        public boolean isVertical() {
            return this.plane == Plane.VERTICAL;
        }

        public boolean isHorizontal() {
            return this.plane == Plane.HORIZONTAL;
        }

        public String toString() {
            return this.name;
        }

        public boolean apply(EnumFacing enumFacing) {
            return enumFacing != null && enumFacing.getAxis() == this;
        }

        public Plane getPlane() {
            return this.plane;
        }

        @Override
        public String getName() {
            return this.name;
        }

        public /* synthetic */ boolean apply(Object object) {
            return this.apply((EnumFacing)object);
        }

        static {
            NAME_LOOKUP = Maps.newHashMap();
            for (Axis axis : Axis.values()) {
                NAME_LOOKUP.put(axis.getName2().toLowerCase(), axis);
            }
        }
    }
}

