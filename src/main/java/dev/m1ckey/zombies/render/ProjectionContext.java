package dev.m1ckey.zombies.render;

/**
 * Immutable snapshot of the matrices and viewport for one render pass.
 *
 * <p>Captured once per pass; every projection in that pass reuses it. This is the fix for audit
 * finding F-03: the legacy {@code projectToScreen} re-read the modelview, projection and viewport
 * from OpenGL <b>inside</b> the eight-corner loop, i.e. 24 synchronous state queries per entity.</p>
 *
 * <p>Matrices are the raw column-major {@code float[16]} OpenGL layout (as produced by
 * {@code glGetFloat}).</p>
 */
public final class ProjectionContext {

    public static final int MATRIX_SIZE = 16;
    public static final int VIEWPORT_SIZE = 4;

    private final float[] modelview;
    private final float[] projection;
    private final int[] viewport;
    private final double cameraX;
    private final double cameraY;
    private final double cameraZ;
    private final int epoch;

    public ProjectionContext() {
        this.modelview = new float[MATRIX_SIZE];
        this.projection = new float[MATRIX_SIZE];
        this.viewport = new int[VIEWPORT_SIZE];
        this.cameraX = 0.0D;
        this.cameraY = 0.0D;
        this.cameraZ = 0.0D;
        this.epoch = -1;
    }

    private ProjectionContext(float[] modelview, float[] projection, int[] viewport,
                              double cameraX, double cameraY, double cameraZ, int epoch) {
        this.modelview = modelview.clone();
        this.projection = projection.clone();
        this.viewport = viewport.clone();
        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.cameraZ = cameraZ;
        this.epoch = epoch;
    }

    /** Mutable-in-place capture buffer used by the manager to avoid per-pass allocation. */
    public static final class Buffer {
        final float[] modelview = new float[MATRIX_SIZE];
        final float[] projection = new float[MATRIX_SIZE];
        final int[] viewport = new int[VIEWPORT_SIZE];
        double cameraX;
        double cameraY;
        double cameraZ;
        int epoch = -1;
    }

    static ProjectionContext from(Buffer buffer) {
        return new ProjectionContext(buffer.modelview, buffer.projection, buffer.viewport,
                buffer.cameraX, buffer.cameraY, buffer.cameraZ, buffer.epoch);
    }

    /** Builds a context from explicit matrices (tests, and non-GL matrix sources). */
    public static ProjectionContext of(float[] modelview, float[] projection, int[] viewport,
                                       double cameraX, double cameraY, double cameraZ, int epoch) {
        return new ProjectionContext(modelview, projection, viewport, cameraX, cameraY, cameraZ, epoch);
    }

    public float[] modelview() {
        return this.modelview;
    }

    public float[] projection() {
        return this.projection;
    }

    public int[] viewport() {
        return this.viewport;
    }

    public double cameraX() {
        return this.cameraX;
    }

    public double cameraY() {
        return this.cameraY;
    }

    public double cameraZ() {
        return this.cameraZ;
    }

    public int epoch() {
        return this.epoch;
    }
}
