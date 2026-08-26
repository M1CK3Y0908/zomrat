package arcadium.clientvisual.skins;

import org.lwjgl.util.vector.Vector3f;

public enum Direction {
    DOWN(0, 1, -1, "down", AxisDirection.NEGATIVE, Axis.Y, new Vector3f(0.0F, -1.0F, 0.0F)),
    UP(1, 0, -1, "up", AxisDirection.POSITIVE, Axis.Y, new Vector3f(0.0F, 1.0F, 0.0F)),
    NORTH(2, 3, 2, "north", AxisDirection.NEGATIVE, Axis.Z, new Vector3f(0.0F, 0.0F, -1.0F)),
    SOUTH(3, 2, 0, "south", AxisDirection.POSITIVE, Axis.Z, new Vector3f(0.0F, 0.0F, 1.0F)),
    WEST(4, 5, 1, "west", AxisDirection.NEGATIVE, Axis.X, new Vector3f(-1.0F, 0.0F, 0.0F)),
    EAST(5, 4, 3, "east", AxisDirection.POSITIVE, Axis.X, new Vector3f(1.0F, 0.0F, 0.0F));

    private final int id;
    private final int opposite;
    private final int horizontalId;
    private final String name;
    private final Axis axis;
    private final AxisDirection axisDirection;
    private final Vector3f normal;

    Direction(int id, int opposite, int horizontalId, String name, AxisDirection axisDirection, Axis axis, Vector3f normal) {
        this.id = id;
        this.opposite = opposite;
        this.horizontalId = horizontalId;
        this.name = name;
        this.axis = axis;
        this.axisDirection = axisDirection;
        this.normal = normal;
    }

    public Vector3f step() {
        return new Vector3f(this.normal.x, this.normal.y, this.normal.z);
    }

    public enum Axis {
        X, Y, Z
    }

    public enum AxisDirection {
        POSITIVE(1), NEGATIVE(-1);
        private final int step;
        AxisDirection(int step) { this.step = step; }
        public int getStep() { return this.step; }
    }
}
