package zomrat.clientvisual.ui.nlmenu;

import net.minecraft.client.renderer.OpenGlHelper;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Backdrop captures for one menu frame. The shell samples the game scene captured before the
 * ClickGUI is drawn; an expanded submenu refreshes the capture after the ClickGUI is on screen so
 * its glass blurs the content directly behind it.
 */
final class BackdropBlur {
    private static final int FBO_BINDING = 0x8ca6;
    private static final int FBO = OpenGlHelper.GL_FRAMEBUFFER;
    private static final Target SCENE = new Target();
    private static final Target MASK = new Target();
    private static final Target[] PYRAMID = {new Target(), new Target(), new Target()};
    private static final IntBuffer VIEWPORT = BufferUtils.createIntBuffer(16);
    private static int downProgram, upProgram, glassProgram;
    private static int downStep, upStep, inverseSize, glassOpacity, sheetMask;
    private static int failedWidth, failedHeight;

    private BackdropBlur() {}

    /**
     * Captures and blurs the current framebuffer. Must run in the untransformed GUI projection:
     * once before the menu/shadows/HUD, and again after the ClickGUI is drawn if a submenu is open.
     */
    static boolean prepare(int width, int height, int guiScale, float menuScale) {
        // Backwards-compatible entry point: three levels, exactly the old behaviour.
        return prepare(width, height, guiScale, menuScale, PYRAMID.length);
    }

    /**
     * @param requestedLevels pyramid depth, clamped to the number of allocated targets
     *                        (3 = the original pass sequence)
     */
    static boolean prepare(int width, int height, int guiScale, float menuScale,
                           int requestedLevels) {
        if (width < 2 || height < 2 || !OpenGlHelper.framebufferSupported
                || !GLContext.getCapabilities().OpenGL21 || (width == failedWidth && height == failedHeight)) return false;
        State saved = new State();
        try {
            initPrograms();
            resize(width, height);
            OpenGlHelper.glBindFramebuffer(FBO, saved.framebuffer);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, SCENE.texture);
            GL11.glCopyTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);

            float guiWidth = width / (float) guiScale, guiHeight = height / (float) guiScale;
            Target input = SCENE;
            int levels = Math.max(1, Math.min(PYRAMID.length, requestedLevels));
            GL20.glUseProgram(downProgram);
            for (int level = 0; level < levels; level++) {
                filter(input, PYRAMID[level], downStep, 1.35f * menuScale, guiWidth, guiHeight);
                input = PYRAMID[level];
            }
            GL20.glUseProgram(upProgram);
            for (int level = levels - 2; level >= 0; level--) {
                filter(input, PYRAMID[level], upStep, 2.25f * menuScale, guiWidth, guiHeight);
                input = PYRAMID[level];
            }
            // The original capture is no longer sampled. Reuse its full-resolution target for the last upsample.
            filter(input, SCENE, upStep, 2.25f * menuScale, guiWidth, guiHeight);
            return true;
        } catch (RuntimeException issue) {
            releaseTargets();
            failedWidth = width;
            failedHeight = height;
            LogManager.getLogger("PrismDeck").warn("Menu glass unavailable at " + width + "x" + height, issue);
            return false;
        } finally {
            saved.restore();
        }
    }

    /** Window coverage stays in alpha. A sheet adds its own coverage in red under its live transform. */
    static void surface(float x, float y, float width, float height, float radius, float opacity, boolean sheet) {
        if (opacity <= 0) return;
        Draw.invalidateState();
        State saved = new State();
        try {
            MASK.bind();
            GL20.glUseProgram(0);
            GL13.glActiveTexture(GL13.GL_TEXTURE1);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glColorMask(true, true, true, true);
            GL11.glClearColor(0, 0, 0, 0);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
            if (sheet) {
                GL11.glColorMask(true, false, false, false);
            } else {
                GL11.glColorMask(false, false, false, true);
            }
            // Inset the coverage by the feather radius so the soft rim never spills
            // outside the sheet/window outline (that used to look like a white edge).
            float inset = 1.0f;
            Draw.round(x + inset, y + inset, width - inset * 2, height - inset * 2,
                    Math.max(0, radius - inset), 0xffffffff);
            GL11.glColorMask(true, true, true, true);
            saved.destination();
            GL20.glUseProgram(glassProgram);
            GL20.glUniform2f(inverseSize, 1f / SCENE.width, 1f / SCENE.height);
            GL20.glUniform1f(glassOpacity, opacity);
            GL20.glUniform1f(sheetMask, sheet ? 1f : 0f);
            GL13.glActiveTexture(GL13.GL_TEXTURE1);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, MASK.texture);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, SCENE.texture);
            GL11.glEnable(GL11.GL_BLEND);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA,
                    GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            // Include Draw.round's antialiased rim. Only nonzero coverage in MASK contributes.
            quad(x - 1, y - 1, x + width + 1, y + height + 1);
        } finally {
            saved.restore();
            Draw.invalidateState();
        }
    }

    private static void filter(Target input, Target output, int step, float spread, float guiWidth, float guiHeight) {
        output.bind();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, input.texture);
        GL20.glUniform2f(step, spread / output.width, spread / output.height);
        quad(0, 0, guiWidth, guiHeight);
    }

    private static void quad(float left, float top, float right, float bottom) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0, 1); GL11.glVertex2f(left, top);
        GL11.glTexCoord2f(0, 0); GL11.glVertex2f(left, bottom);
        GL11.glTexCoord2f(1, 0); GL11.glVertex2f(right, bottom);
        GL11.glTexCoord2f(1, 1); GL11.glVertex2f(right, top);
        GL11.glEnd();
    }

    private static void resize(int width, int height) {
        if (SCENE.width == width && SCENE.height == height) return;
        releaseTargets();
        SCENE.create(width, height);
        MASK.create(width, height);
        for (Target level : PYRAMID) {
            width = (width + 1) / 2;
            height = (height + 1) / 2;
            level.create(width, height);
        }
    }

    static void releaseTargets() {
        SCENE.delete();
        MASK.delete();
        for (Target level : PYRAMID) level.delete();
        failedWidth = failedHeight = 0;
    }

    private static final class Target {
        int framebuffer, texture, width, height;

        void create(int w, int h) {
            width = w;
            height = h;
            texture = GL11.glGenTextures();
            GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL14.GL_MIRRORED_REPEAT);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL14.GL_MIRRORED_REPEAT);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, w, h, 0, GL11.GL_RGBA,
                    GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
            framebuffer = OpenGlHelper.glGenFramebuffers();
            bind();
            OpenGlHelper.glFramebufferTexture2D(FBO, OpenGlHelper.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, texture, 0);
            if (OpenGlHelper.glCheckFramebufferStatus(FBO) != OpenGlHelper.GL_FRAMEBUFFER_COMPLETE) {
                throw new IllegalStateException("Incomplete menu glass target " + w + "x" + h);
            }
        }

        void bind() {
            OpenGlHelper.glBindFramebuffer(FBO, framebuffer);
            GL11.glViewport(0, 0, width, height);
        }

        void delete() {
            if (framebuffer != 0) OpenGlHelper.glDeleteFramebuffers(framebuffer);
            if (texture != 0) GL11.glDeleteTextures(texture);
            framebuffer = texture = width = height = 0;
        }
    }

    /** Raw GL calls remain scoped together so Minecraft's cached bindings and enables stay valid. */
    private static final class State {
        final int framebuffer = GL11.glGetInteger(FBO_BINDING);
        final int program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        final int unit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        final boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

        State() {
            VIEWPORT.clear();
            GL11.glGetInteger(GL11.GL_VIEWPORT, VIEWPORT);
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            GL13.glActiveTexture(GL13.GL_TEXTURE0);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_STENCIL_TEST);
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glDepthMask(false);
            GL11.glColorMask(true, true, true, true);
            GL14.glBlendEquation(GL14.GL_FUNC_ADD);
        }

        void destination() {
            OpenGlHelper.glBindFramebuffer(FBO, framebuffer);
            GL11.glViewport(VIEWPORT.get(0), VIEWPORT.get(1), VIEWPORT.get(2), VIEWPORT.get(3));
            if (scissor) GL11.glEnable(GL11.GL_SCISSOR_TEST);
        }

        void restore() {
            OpenGlHelper.glBindFramebuffer(FBO, framebuffer);
            GL20.glUseProgram(program);
            GL11.glPopAttrib();
            GL13.glActiveTexture(unit);
        }
    }

    private static void initPrograms() {
        if (glassProgram != 0) return;
        int vertex = shader(GL20.GL_VERTEX_SHADER, "glass.vsh");
        try {
            downProgram = program(vertex, "down.fsh");
            upProgram = program(vertex, "up.fsh");
            glassProgram = program(vertex, "glass.fsh");
            downStep = GL20.glGetUniformLocation(downProgram, "sampleStep");
            upStep = GL20.glGetUniformLocation(upProgram, "sampleStep");
            inverseSize = GL20.glGetUniformLocation(glassProgram, "inverseSize");
            glassOpacity = GL20.glGetUniformLocation(glassProgram, "opacity");
            sheetMask = GL20.glGetUniformLocation(glassProgram, "sheetMask");
            GL20.glUseProgram(glassProgram);
            GL20.glUniform1i(GL20.glGetUniformLocation(glassProgram, "mask"), 1);
            // All scene samplers use the GLSL default texture unit zero.
        } catch (RuntimeException error) {
            if (downProgram != 0) GL20.glDeleteProgram(downProgram);
            if (upProgram != 0) GL20.glDeleteProgram(upProgram);
            if (glassProgram != 0) GL20.glDeleteProgram(glassProgram);
            downProgram = upProgram = glassProgram = 0;
            throw error;
        } finally {
            GL20.glDeleteShader(vertex);
        }
    }

    private static int program(int vertex, String name) {
        int fragment = shader(GL20.GL_FRAGMENT_SHADER, name);
        int handle = GL20.glCreateProgram();
        try {
            GL20.glAttachShader(handle, vertex);
            GL20.glAttachShader(handle, fragment);
            GL20.glLinkProgram(handle);
            if (GL20.glGetProgrami(handle, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
                throw new IllegalStateException(name + ": " + GL20.glGetProgramInfoLog(handle, 4096));
            }
            return handle;
        } catch (RuntimeException issue) {
            GL20.glDeleteProgram(handle);
            throw issue;
        } finally {
            GL20.glDeleteShader(fragment);
        }
    }

    private static int shader(int type, String name) {
        InputStream stream = BackdropBlur.class.getResourceAsStream("/assets/zomrat/shaders/" + name);
        if (stream == null) throw new IllegalStateException("Missing menu shader " + name);
        StringBuilder source = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) source.append(line).append('\n');
        } catch (IOException error) {
            throw new IllegalStateException(name, error);
        }
        int handle = GL20.glCreateShader(type);
        GL20.glShaderSource(handle, source);
        GL20.glCompileShader(handle);
        if (GL20.glGetShaderi(handle, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            String log = GL20.glGetShaderInfoLog(handle, 4096);
            GL20.glDeleteShader(handle);
            throw new IllegalStateException(name + ": " + log);
        }
        return handle;
    }
}
