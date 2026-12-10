package dev.m1ckey.zombies.test;

import dev.m1ckey.zombies.render.FrustumPlanes;
import dev.m1ckey.zombies.render.ProjectionContext;
import dev.m1ckey.zombies.render.ProjectionManager;
import dev.m1ckey.zombies.render.ProjectionMath;
import dev.m1ckey.zombies.render.ScreenBounds;

/**
 * Phase 4a fixtures: projection math and frustum extraction, verified without an OpenGL context.
 *
 * <p>These pin the arithmetic that replaces {@code gluProject} + {@code Frustum} in the ESP path, and
 * the per-pass capture behaviour that removes the 24 GL queries per entity (audit F-03/F-04).</p>
 */
public final class RenderMathTest {

    private static int passed;
    private static int failed;

    private RenderMathTest() {
    }

    public static void main(String[] args) {
        identityProjection();
        degenerateProjection();
        quadraticClippingRules();
        identityFrustum();
        cameraShiftedFrustum();
        perspectiveFrustum();
        managerCaptureOncePerPass();
        managerBoundsProjection();
        managerWithoutCapture();
        managerCameraTranslation();

        System.out.println();
        System.out.println("render math: passed " + passed + ", failed " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    // ------------------------------------------------------------------ projection

    private static void identityProjection() {
        float[] identity = identity();
        int[] viewport = {0, 0, 800, 600};
        float[] out = new float[3];

        check("project: origin maps to screen centre", ProjectionMath.project(identity, identity, viewport, 0, 0, 0, out));
        near("project: centre x", 400.0F, out[0]);
        near("project: centre y", 300.0F, out[1]);
        near("project: centre depth", 0.5F, out[2]);

        ProjectionMath.project(identity, identity, viewport, 1, 1, 0, out);
        near("project: +1,+1 is the top right corner", 800.0F, out[0]);
        near("project: +1,+1 y", 600.0F, out[1]);

        ProjectionMath.project(identity, identity, viewport, 0, 0, 1, out);
        near("project: far plane maps to depth 1", 1.0F, out[2]);
        ProjectionMath.project(identity, identity, viewport, 0, 0, -0.5F, out);
        near("project: near half maps to 0.25", 0.25F, out[2]);

        int[] offsetViewport = {100, 50, 800, 600};
        ProjectionMath.project(identity, identity, offsetViewport, 0, 0, 0, out);
        near("project: viewport offset x", 500.0F, out[0]);
        near("project: viewport offset y", 350.0F, out[1]);
    }

    private static void degenerateProjection() {
        float[] zero = new float[16];
        float[] identity = identity();
        float[] out = new float[3];
        check("project: zero matrix is degenerate", !ProjectionMath.project(zero, identity, new int[]{0, 0, 1, 1}, 0, 0, 0, out));
    }

    private static void quadraticClippingRules() {
        ScreenBounds bounds = new ScreenBounds();
        bounds.reset();
        bounds.accumulate(10, 10, 1.0F);
        check("clip: far plane (depth == 1) is rejected", !bounds.isVisible());
        bounds.accumulate(10, 10, -0.0001F);
        check("clip: behind the near plane is rejected", !bounds.isVisible());
        bounds.accumulate(10, 10, 0.0F);
        check("clip: near plane (depth == 0) is accepted", bounds.isVisible());
        bounds.accumulate(20, 20, 0.999F);
        eq("clip: two corners accumulated", 2, bounds.projectedCorners());
        near("clip: bounds min x", 10.0F, (float) bounds.minX());
        near("clip: bounds max x", 20.0F, (float) bounds.maxX());
    }

    // ------------------------------------------------------------------ frustum

    private static void identityFrustum() {
        FrustumPlanes frustum = new FrustumPlanes();
        float[] identity = identity();
        frustum.update(identity, identity);

        check("frustum: box around the origin is visible",
                frustum.isVisible(-0.5, -0.5, -0.5, 0.5, 0.5, 0.5, 0, 0, 0));
        check("frustum: box beyond +x is culled",
                !frustum.isVisible(2, -0.5, -0.5, 3, 0.5, 0.5, 0, 0, 0));
        check("frustum: box beyond -x is culled",
                !frustum.isVisible(-3, -0.5, -0.5, -2, 0.5, 0.5, 0, 0, 0));
        check("frustum: box beyond +y is culled",
                !frustum.isVisible(-0.5, 2, -0.5, 0.5, 3, 0.5, 0, 0, 0));
        check("frustum: box beyond -z is culled",
                !frustum.isVisible(-0.5, -0.5, -3, 0.5, 0.5, -2, 0, 0, 0));
        check("frustum: box crossing the boundary is visible",
                frustum.isVisible(0.9, 0.9, -0.5, 1.5, 1.5, 0.5, 0, 0, 0));
    }

    private static void cameraShiftedFrustum() {
        FrustumPlanes frustum = new FrustumPlanes();
        float[] identity = identity();
        frustum.update(identity, identity);

        check("frustum: box at the camera is visible with camera offset",
                frustum.isVisible(9.5, -0.5, -0.5, 10.5, 0.5, 0.5, 10, 0, 0));
        check("frustum: box far behind the camera is culled",
                !frustum.isVisible(-0.5, -0.5, -0.5, 0.5, 0.5, 0.5, 10, 0, 0));
    }

    private static void perspectiveFrustum() {
        FrustumPlanes frustum = new FrustumPlanes();
        float[] projection = perspective(70.0F, 16.0F / 9.0F, 0.05F, 512.0F);
        frustum.update(projection, identity());

        check("frustum: box in front of the camera is visible",
                frustum.isVisible(-0.5, -0.5, -5.5, 0.5, 0.5, -4.5, 0, 0, 0));
        check("frustum: box behind the camera is culled",
                !frustum.isVisible(-0.5, -0.5, 4.5, 0.5, 0.5, 5.5, 0, 0, 0));
        check("frustum: box inside the near plane is culled",
                !frustum.isVisible(-0.01, -0.01, -0.02, 0.01, 0.01, -0.01, 0, 0, 0));
        check("frustum: box beyond the far plane is culled",
                !frustum.isVisible(-0.5, -0.5, -600, 0.5, 0.5, -599, 0, 0, 0));
        check("frustum: box far to the side is culled",
                !frustum.isVisible(100, -0.5, -5.5, 101, 0.5, -4.5, 0, 0, 0));
    }

    // ------------------------------------------------------------------ manager

    private static void managerCaptureOncePerPass() {
        CountingSource source = new CountingSource(identity(), identity(), new int[]{0, 0, 800, 600});
        ProjectionManager manager = new ProjectionManager(source);

        manager.beginPass(1, 0, 0, 0);
        eq("manager: first pass captures once", 1, source.reads);
        manager.beginPass(1, 0, 0, 0);
        manager.beginPass(1, 0, 0, 0);
        eq("manager: same epoch does not recapture", 1, source.reads);
        manager.beginPass(2, 0, 0, 0);
        eq("manager: new epoch recaptures", 2, source.reads);
        eq("manager: capture counter matches", 2, manager.captureCount());
    }

    private static void managerBoundsProjection() {
        ProjectionManager manager = new ProjectionManager(
                new CountingSource(identity(), identity(), new int[]{0, 0, 800, 600}));
        manager.beginPass(7, 0, 0, 0);

        ScreenBounds bounds = new ScreenBounds();
        manager.projectBounds(-0.5, -0.5, -0.5, 0.5, 0.5, 0.5, bounds);
        check("manager: bounds visible", bounds.isVisible());
        near("manager: bounds min x", 200.0F, (float) bounds.minX());
        near("manager: bounds max x", 600.0F, (float) bounds.maxX());
        near("manager: bounds min y", 150.0F, (float) bounds.minY());
        near("manager: bounds max y", 450.0F, (float) bounds.maxY());
        eq("manager: eight corners projected", 8, bounds.projectedCorners());

        check("manager: visibility agrees with the frustum",
                manager.isVisible(-0.5, -0.5, -0.5, 0.5, 0.5, 0.5));
        check("manager: far box is not visible",
                !manager.isVisible(50, 0, 0, 51, 1, 1));
    }

    private static void managerWithoutCapture() {
        ProjectionManager failing = new ProjectionManager(new ProjectionManager.MatrixSource() {
            @Override
            public boolean read(float[] modelview, float[] projection, int[] viewport) {
                return false;
            }
        });
        check("manager: failed capture is reported", !failing.beginPass(1, 0, 0, 0));
        float[] out = new float[3];
        check("manager: no context means no projection", !failing.project(0, 0, 0, out));
        check("manager: no context means not visible", !failing.isVisible(0, 0, 0, 1, 1, 1));
    }

    private static void managerCameraTranslation() {
        ProjectionManager manager = new ProjectionManager(
                new CountingSource(identity(), identity(), new int[]{0, 0, 800, 600}));
        manager.beginPass(1, 10, 5, -3);
        float[] out = new float[3];
        check("manager: point at the camera centre projects", manager.project(10, 5, -3, out));
        near("manager: camera-relative centre x", 400.0F, out[0]);
        near("manager: camera-relative centre y", 300.0F, out[1]);

        ProjectionContext context = manager.context();
        near("manager: context camera x", 10.0F, (float) context.cameraX());
        eq("manager: context epoch", 1, context.epoch());
    }

    // ------------------------------------------------------------------ helpers

    private static final class CountingSource implements ProjectionManager.MatrixSource {
        final float[] modelview;
        final float[] projection;
        final int[] viewport;
        int reads;

        CountingSource(float[] modelview, float[] projection, int[] viewport) {
            this.modelview = modelview;
            this.projection = projection;
            this.viewport = viewport;
        }

        @Override
        public boolean read(float[] modelviewOut, float[] projectionOut, int[] viewportOut) {
            this.reads++;
            System.arraycopy(this.modelview, 0, modelviewOut, 0, 16);
            System.arraycopy(this.projection, 0, projectionOut, 0, 16);
            System.arraycopy(this.viewport, 0, viewportOut, 0, 4);
            return true;
        }
    }

    private static float[] identity() {
        float[] matrix = new float[16];
        matrix[0] = 1.0F;
        matrix[5] = 1.0F;
        matrix[10] = 1.0F;
        matrix[15] = 1.0F;
        return matrix;
    }

    /** Column-major perspective matrix, the same layout OpenGL returns. */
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

    private static void near(String name, float expected, float actual) {
        check(name + " (~" + expected + ", got " + actual + ")", Math.abs(expected - actual) <= 0.01F);
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  ok   " + name);
        } else {
            failed++;
            System.out.println("  FAIL " + name);
        }
    }

    private static void eq(String name, Object expected, Object actual) {
        boolean equal = expected == null ? actual == null : expected.equals(actual);
        if (equal) {
            passed++;
            System.out.println("  ok   " + name + " = " + actual);
        } else {
            failed++;
            System.out.println("  FAIL " + name + " (expected " + expected + ", got " + actual + ")");
        }
    }
}
