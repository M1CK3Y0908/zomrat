package dev.m1ckey.zombies.render;

/**
 * Central projection and visibility service for one render pass.
 *
 * <p>Contract:</p>
 * <ul>
 *   <li>{@link #beginPass(int, double, double, double)} captures the matrices and viewport <b>once</b>
 *       per epoch; later calls in the same epoch are free.</li>
 *   <li>All projections reuse that capture, so a frame with N entities performs the GL state queries
 *       once instead of 24·N times (audit F-03).</li>
 *   <li>Visibility uses {@link FrustumPlanes} with primitive bounds, so no {@code AxisAlignedBB} is
 *       allocated per test (audit F-04).</li>
 *   <li>Results are written into caller-owned {@link ScreenBounds}; projecting allocates nothing.</li>
 * </ul>
 *
 * <p>The matrix source is injectable so the manager can be exercised without a GL context.</p>
 */
public final class ProjectionManager {

    /** Where the matrices come from: OpenGL in game, a synthetic source in tests. */
    public interface MatrixSource {
        boolean read(float[] modelview, float[] projection, int[] viewport);
    }

    private final MatrixSource source;
    private final ProjectionContext.Buffer buffer = new ProjectionContext.Buffer();
    private final FrustumPlanes frustum = new FrustumPlanes();
    private final float[] projected = new float[3];

    private ProjectionContext context;
    private int captures;

    public ProjectionManager(MatrixSource source) {
        if (source == null) {
            throw new IllegalArgumentException("source == null");
        }
        this.source = source;
    }

    /**
     * Captures the pass state if the epoch changed.
     *
     * @return true when a valid context is available for this pass
     */
    public boolean beginPass(int epoch, double cameraX, double cameraY, double cameraZ) {
        if (this.context != null && this.buffer.epoch == epoch) {
            // Camera position may move within an epoch (view bobbing is applied before the capture).
            this.buffer.cameraX = cameraX;
            this.buffer.cameraY = cameraY;
            this.buffer.cameraZ = cameraZ;
            return true;
        }
        if (!this.source.read(this.buffer.modelview, this.buffer.projection, this.buffer.viewport)) {
            return false;
        }
        this.buffer.epoch = epoch;
        this.buffer.cameraX = cameraX;
        this.buffer.cameraY = cameraY;
        this.buffer.cameraZ = cameraZ;
        this.context = ProjectionContext.from(this.buffer);
        this.frustum.update(this.context.projection(), this.context.modelview());
        this.captures++;
        return true;
    }

    public ProjectionContext context() {
        return this.context;
    }

    public FrustumPlanes frustum() {
        return this.frustum;
    }

    /** Number of GL captures performed (one per pass); exposed for the P4-2 counter. */
    public int captureCount() {
        return this.captures;
    }

    /**
     * Camera-space visibility test for an axis-aligned box.
     *
     * @return false when no context has been captured yet
     */
    public boolean isVisible(double minX, double minY, double minZ,
                             double maxX, double maxY, double maxZ) {
        ProjectionContext current = this.context;
        if (current == null) {
            return false;
        }
        return this.frustum.isVisible(minX, minY, minZ, maxX, maxY, maxZ,
                current.cameraX(), current.cameraY(), current.cameraZ());
    }

    /**
     * Projects a world position to window coordinates.
     *
     * @param out receives {winX, winY, winZ}
     * @return false when there is no context or the point is degenerate
     */
    public boolean project(double worldX, double worldY, double worldZ, float[] out) {
        ProjectionContext current = this.context;
        if (current == null) {
            return false;
        }
        return ProjectionMath.project(current.modelview(), current.projection(), current.viewport(),
                (float) (worldX - current.cameraX()),
                (float) (worldY - current.cameraY()),
                (float) (worldZ - current.cameraZ()),
                out);
    }

    /**
     * Projects the eight corners of a world-space box and accumulates the screen rectangle.
     *
     * <p>Same clip rule as the legacy code: a corner contributes only when
     * {@code 0 <= winZ < 1}.</p>
     *
     * @param out reset and filled with the result
     */
    public void projectBounds(double minX, double minY, double minZ,
                              double maxX, double maxY, double maxZ, ScreenBounds out) {
        out.reset();
        for (int corner = 0; corner < 8; corner++) {
            double x = (corner & 1) == 0 ? minX : maxX;
            double y = (corner & 2) == 0 ? minY : maxY;
            double z = (corner & 4) == 0 ? minZ : maxZ;
            if (this.project(x, y, z, this.projected)) {
                out.accumulate(this.projected[0], this.projected[1], this.projected[2]);
            }
        }
    }
}
