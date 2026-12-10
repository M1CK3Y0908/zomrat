package dev.m1ckey.zombies.render;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/**
 * OpenGL-backed {@link ProjectionManager.MatrixSource}.
 *
 * <p>Uses three direct buffers allocated once; the {@code glGetFloat} calls therefore never allocate.
 * Reading the matrices is a synchronous driver round-trip, which is exactly why it must happen once
 * per pass instead of once per entity (audit F-03).</p>
 *
 * <p>Render thread only.</p>
 */
public final class GlMatrixSource implements ProjectionManager.MatrixSource {

    private final FloatBuffer modelview = BufferUtils.createFloatBuffer(16);
    private final FloatBuffer projection = BufferUtils.createFloatBuffer(16);
    private final IntBuffer viewport = BufferUtils.createIntBuffer(16);

    @Override
    public boolean read(float[] modelviewOut, float[] projectionOut, int[] viewportOut) {
        try {
            GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, this.modelview);
            GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, this.projection);
            GL11.glGetInteger(GL11.GL_VIEWPORT, this.viewport);

            this.modelview.get(modelviewOut, 0, 16).rewind();
            this.projection.get(projectionOut, 0, 16).rewind();
            this.viewport.get(viewportOut, 0, 4).rewind();
            return true;
        } catch (Throwable problem) {
            System.err.println("[render] could not capture the projection matrices: " + problem);
            return false;
        }
    }
}
