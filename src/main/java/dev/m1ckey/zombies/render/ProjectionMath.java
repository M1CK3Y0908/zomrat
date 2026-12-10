package dev.m1ckey.zombies.render;

/**
 * Pure projection math: the exact arithmetic of {@code gluProject}, without OpenGL.
 *
 * <p>Kept separate from the GL capture so it can be tested headlessly and reused by every renderer.
 * The output is window coordinates in the OpenGL convention (origin bottom-left); converting to
 * Minecraft's GUI space is the caller's job, exactly as the legacy code did with
 * {@code (Display.getHeight() - y) / scale}.</p>
 */
public final class ProjectionMath {

    private ProjectionMath() {
    }

    /**
     * Projects a point through modelview and projection.
     *
     * @param out receives {winX, winY, winZ}; must be at least length 3
     * @return false when the point is degenerate (clip w == 0, i.e. on the eye plane)
     */
    public static boolean project(float[] modelview, float[] projection, int[] viewport,
                                  float x, float y, float z, float[] out) {
        // eye = modelview * (x, y, z, 1)   [column-major]
        float ex = modelview[0] * x + modelview[4] * y + modelview[8] * z + modelview[12];
        float ey = modelview[1] * x + modelview[5] * y + modelview[9] * z + modelview[13];
        float ez = modelview[2] * x + modelview[6] * y + modelview[10] * z + modelview[14];
        float ew = modelview[3] * x + modelview[7] * y + modelview[11] * z + modelview[15];

        // clip = projection * eye
        float cx = projection[0] * ex + projection[4] * ey + projection[8] * ez + projection[12] * ew;
        float cy = projection[1] * ex + projection[5] * ey + projection[9] * ez + projection[13] * ew;
        float cz = projection[2] * ex + projection[6] * ey + projection[10] * ez + projection[14] * ew;
        float cw = projection[3] * ex + projection[7] * ey + projection[11] * ez + projection[15] * ew;

        if (cw == 0.0F) {
            return false;
        }
        float inverseW = 1.0F / cw;
        float ndcX = cx * inverseW;
        float ndcY = cy * inverseW;
        float ndcZ = cz * inverseW;

        out[0] = viewport[0] + (1.0F + ndcX) * viewport[2] * 0.5F;
        out[1] = viewport[1] + (1.0F + ndcY) * viewport[3] * 0.5F;
        out[2] = (1.0F + ndcZ) * 0.5F;
        return true;
    }

    /** {@code clip = projection * modelview}, column-major. */
    public static void multiply(float[] projection, float[] modelview, float[] out) {
        for (int column = 0; column < 4; column++) {
            int c = column * 4;
            for (int row = 0; row < 4; row++) {
                out[c + row] = projection[row] * modelview[c]
                        + projection[4 + row] * modelview[c + 1]
                        + projection[8 + row] * modelview[c + 2]
                        + projection[12 + row] * modelview[c + 3];
            }
        }
    }
}
