package dev.m1ckey.zombies.render;

/**
 * View-frustum planes extracted from the current projection/modelview pair.
 *
 * <p>Replaces 1.8.9's {@code Frustum}/{@code ClippingHelperImpl} in the new render path so visibility
 * can be tested with primitive bounds, without allocating an {@code AxisAlignedBB} per test and
 * without a GL call per entity (audit findings F-03/F-04).</p>
 *
 * <p>The extraction is the standard Gribb-Hartmann method, which is also what
 * {@code ClippingHelperImpl.init()} does, so the plane set is equivalent to the vanilla one. Boxes are
 * tested in camera space (world position minus camera), matching vanilla's
 * {@code Frustum.isBoxInFrustum}.</p>
 */
public final class FrustumPlanes {

    private static final int PLANE_COUNT = 6;
    private static final float[] CLIP = new float[16];

    private final float[] planes = new float[24];

    /**
     * Recomputes the six planes.
     *
     * @param projection column-major projection matrix
     * @param modelview  column-major modelview matrix
     */
    public void update(float[] projection, float[] modelview) {
        ProjectionMath.multiply(projection, modelview, CLIP);
        // Column-major clip matrix: element (row r, column c) is CLIP[c * 4 + r].
        // plane = row3 + sign * row(axis); row3 is the w row (r = 3).
        setPlane(0, 0, 1);  // left   = row3 + row0
        setPlane(1, 0, -1); // right  = row3 - row0
        setPlane(2, 1, 1);  // bottom = row3 + row1
        setPlane(3, 1, -1); // top    = row3 - row1
        setPlane(4, 2, 1);  // near   = row3 + row2
        setPlane(5, 2, -1); // far    = row3 - row2
    }

    /**
     * @param index plane slot 0..5
     * @param axis  0 = x, 1 = y, 2 = z (the row combined with the w row)
     * @param sign  +1 or -1
     */
    private void setPlane(int index, int axis, int sign) {
        int base = index * 4;
        for (int column = 0; column < 4; column++) {
            int offset = column * 4;
            this.planes[base + column] = CLIP[offset + 3] + sign * CLIP[offset + axis];
        }
        float a = this.planes[base];
        float b = this.planes[base + 1];
        float c = this.planes[base + 2];
        float length = (float) Math.sqrt(a * a + b * b + c * c);
        if (length > 0.0F) {
            float inverse = 1.0F / length;
            this.planes[base] = a * inverse;
            this.planes[base + 1] = b * inverse;
            this.planes[base + 2] = c * inverse;
            this.planes[base + 3] = this.planes[base + 3] * inverse;
        }
    }

    /**
     * Tests an axis-aligned box against the frustum.
     *
     * @param cameraX camera position; coordinates are shifted into camera space like vanilla does
     */
    public boolean isVisible(double minX, double minY, double minZ,
                             double maxX, double maxY, double maxZ,
                             double cameraX, double cameraY, double cameraZ) {
        double x1 = minX - cameraX;
        double y1 = minY - cameraY;
        double z1 = minZ - cameraZ;
        double x2 = maxX - cameraX;
        double y2 = maxY - cameraY;
        double z2 = maxZ - cameraZ;

        for (int plane = 0; plane < PLANE_COUNT; plane++) {
            int base = plane * 4;
            float a = this.planes[base];
            float b = this.planes[base + 1];
            float c = this.planes[base + 2];
            float d = this.planes[base + 3];
            // Positive vertex: the corner furthest along the plane normal.
            double px = a >= 0.0F ? x2 : x1;
            double py = b >= 0.0F ? y2 : y1;
            double pz = c >= 0.0F ? z2 : z1;
            if (a * px + b * py + c * pz + d < 0.0D) {
                return false;
            }
        }
        return true;
    }

    /** Exposed for tests: plane {@code index} as {a,b,c,d}. */
    public float[] plane(int index) {
        float[] copy = new float[4];
        System.arraycopy(this.planes, index * 4, copy, 0, 4);
        return copy;
    }
}
