package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.render.ProjectionManager;
import dev.m1ckey.zombies.render.ScreenBounds;

/**
 * Numerical parity for the ESP projection replacement.
 *
 * <p>{@link ProjectionManager#projectBounds} is compared against an independent, double-precision
 * reference implementation of the legacy {@code gluProject} path (written directly in this test, not
 * reusing the production maths). The comparison covers the three things the ESP migration could get
 * wrong: corner enumeration, the {@code 0 <= z < 1} clip rule, and camera-relative coordinates.</p>
 */
public final class EspProjectionParityTest {

    private static final float[] PERSPECTIVE = perspective(70.0F, 16.0F / 9.0F, 0.05F, 512.0F);
    private static final int[] VIEWPORT = {0, 0, 1920, 1080};
    private static final float[] MODELVIEW = viewBobbingFreeCamera(0.37F, 22.5F);

    private static int passed;
    private static int failed;

    private EspProjectionParityTest() {
    }

    public static void main(String[] args) {
        parity("visible box", -2.0, 60.0, -1.0, 2.0, 63.0, 1.5);
        parity("box at the camera", -0.4, 64.0, -0.4, 0.4, 66.0, 0.4);
        parity("box behind the camera", -2.0, 60.0, 40.0, 2.0, 63.0, 45.0);
        parity("box straddling the near plane", -30.0, 55.0, -2.0, -25.0, 60.0, 2.0);
        parity("far box", 200.0, 60.0, 200.0, 204.0, 63.0, 204.0);

        System.out.println();
        System.out.println("esp projection parity: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void parity(String label, double minX, double minY, double minZ,
                               double maxX, double maxY, double maxZ) {
        ProjectionManager manager = new ProjectionManager(new ProjectionManager.MatrixSource() {
            @Override
            public boolean read(float[] modelviewOut, float[] projectionOut, int[] viewportOut) {
                System.arraycopy(MODELVIEW, 0, modelviewOut, 0, 16);
                System.arraycopy(PERSPECTIVE, 0, projectionOut, 0, 16);
                System.arraycopy(VIEWPORT, 0, viewportOut, 0, 4);
                return true;
            }
        });
        // The modelview places the camera at the origin, so the camera position passed to the manager
        // is the world-space camera location the legacy code subtracted (renderPos).
        double cameraX = 0.37;
        double cameraY = 22.5;
        double cameraZ = 0.0;
        manager.beginPass(1, cameraX, cameraY, cameraZ);

        ScreenBounds bounds = new ScreenBounds();
        manager.projectBounds(minX, minY, minZ, maxX, maxY, maxZ, bounds);

        Reference reference = reference(minX, minY, minZ, maxX, maxY, maxZ, cameraX, cameraY, cameraZ);

        eq(label + ": visibility agrees", reference.visible, bounds.isVisible());
        eq(label + ": projected corner count agrees", reference.corners, bounds.projectedCorners());
        if (reference.visible && bounds.isVisible()) {
            near(label + ": min x", reference.minX, bounds.minX());
            near(label + ": min y", reference.minY, bounds.minY());
            near(label + ": max x", reference.maxX, bounds.maxX());
            near(label + ": max y", reference.maxY, bounds.maxY());
        }
    }

    // ------------------------------------------------------------------ independent reference

    private static final class Reference {
        boolean visible;
        int corners;
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
    }

    private static Reference reference(double minX, double minY, double minZ,
                                       double maxX, double maxY, double maxZ,
                                       double cameraX, double cameraY, double cameraZ) {
        Reference out = new Reference();
        double[] mv = new double[16];
        double[] proj = new double[16];
        for (int i = 0; i < 16; i++) {
            mv[i] = MODELVIEW[i];
            proj[i] = PERSPECTIVE[i];
        }
        for (int corner = 0; corner < 8; corner++) {
            double x = (corner & 1) == 0 ? minX : maxX;
            double y = (corner & 2) == 0 ? minY : maxY;
            double z = (corner & 4) == 0 ? minZ : maxZ;
            double[] win = new double[3];
            if (!project(mv, proj, x - cameraX, y - cameraY, z - cameraZ, win)) {
                continue;
            }
            if (!(win[2] >= 0.0) || !(win[2] < 1.0)) {
                continue;
            }
            out.visible = true;
            out.corners++;
            out.minX = Math.min(out.minX, win[0]);
            out.minY = Math.min(out.minY, win[1]);
            out.maxX = Math.max(out.maxX, win[0]);
            out.maxY = Math.max(out.maxY, win[1]);
        }
        return out;
    }

    /** Textbook gluProject in double precision, written independently of the production code. */
    private static boolean project(double[] mv, double[] proj, double x, double y, double z, double[] out) {
        double[] eye = new double[4];
        for (int row = 0; row < 4; row++) {
            eye[row] = mv[row] * x + mv[4 + row] * y + mv[8 + row] * z + mv[12 + row];
        }
        double[] clip = new double[4];
        for (int row = 0; row < 4; row++) {
            clip[row] = proj[row] * eye[0] + proj[4 + row] * eye[1] + proj[8 + row] * eye[2]
                    + proj[12 + row] * eye[3];
        }
        if (clip[3] == 0.0) {
            return false;
        }
        double inverseW = 1.0 / clip[3];
        out[0] = VIEWPORT[0] + (1.0 + clip[0] * inverseW) * VIEWPORT[2] * 0.5;
        out[1] = VIEWPORT[1] + (1.0 + clip[1] * inverseW) * VIEWPORT[3] * 0.5;
        out[2] = (1.0 + clip[2] * inverseW) * 0.5;
        return true;
    }

    // ------------------------------------------------------------------ matrices

    private static float[] perspective(float fovDegrees, float aspect, float near, float far) {
        float[] matrix = new float[16];
        float f = 1.0F / (float) Math.tan(Math.toRadians(fovDegrees) / 2.0);
        matrix[0] = f / aspect;
        matrix[5] = f;
        matrix[10] = (far + near) / (near - far);
        matrix[11] = -1.0F;
        matrix[14] = (2.0F * far * near) / (near - far);
        return matrix;
    }

    /** Camera-relative modelview (camera at the origin, looking down -Z with a slight yaw). */
    private static float[] viewBobbingFreeCamera(float yawDegrees, float eyeHeight) {
        double yaw = Math.toRadians(yawDegrees);
        float cos = (float) Math.cos(yaw);
        float sin = (float) Math.sin(yaw);
        float[] matrix = new float[16];
        matrix[0] = cos;
        matrix[2] = -sin;
        matrix[5] = 1.0F;
        matrix[8] = sin;
        matrix[10] = cos;
        matrix[12] = 0.0F;
        matrix[13] = -eyeHeight;
        matrix[14] = 0.0F;
        matrix[15] = 1.0F;
        return matrix;
    }

    // ------------------------------------------------------------------ assertions

    private static void near(String name, double expected, double actual) {
        // The production path is float (it mirrors what OpenGL returns); the reference is double.
        // Absolute 1e-3 px is therefore only meaningful for on-screen magnitudes, so the tolerance is
        // relative beyond that: 1e-3 px absolute plus 1e-6 of the magnitude.
        double tolerance = 1.0E-3 + 1.0E-6 * Math.abs(expected);
        if (Math.abs(expected - actual) <= tolerance) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual
                    + ", tolerance " + tolerance + ")");
        }
    }

    private static void eq(String name, Object expected, Object actual) {
        boolean equal = expected == null ? actual == null : expected.equals(actual);
        if (equal) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
