package dev.m1ckey.zombies.render;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

/**
 * Small helpers for the "change it, then always put it back" rule.
 *
 * <p>Two families of state need restoring around a render pass:</p>
 * <ul>
 *   <li><b>OpenGL</b> state - handled with {@code glPushAttrib}/{@code glPopAttrib} plus explicit
 *       restore of bindings (framebuffer, texture unit, program) which attrib stacks do not cover;</li>
 *   <li><b>Java-side flags</b> - {@code gameSettings.entityShadows} and {@code entity.setInvisible()}
 *       cannot be restored by GL, which is exactly how the legacy ESP outline path leaked state on an
 *       exception. {@link FlagGuard} makes that mechanical.</li>
 * </ul>
 */
public final class RenderStateManager {

    private RenderStateManager() {
    }

    /** Pushes the whole GL attribute set. Always pair with {@link #popAttrib()} in a finally block. */
    public static void pushAttrib() {
        org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ALL_ATTRIB_BITS);
    }

    public static void popAttrib() {
        org.lwjgl.opengl.GL11.glPopAttrib();
    }

    /** Temporarily disables entity shadows; restores the previous value on close. */
    public static FlagGuard shadowsOff(Minecraft mc) {
        if (mc == null || mc.gameSettings == null) {
            return FlagGuard.open(noopFlag(false));
        }
        return FlagGuard.open(new BooleanFlag() {
            @Override
            public boolean get() {
                return mc.gameSettings.entityShadows;
            }

            @Override
            public void set(boolean value) {
                mc.gameSettings.entityShadows = value;
            }
        }, false);
    }

    /** Temporarily forces an entity visible; restores the previous value on close. */
    public static FlagGuard visible(Entity entity) {
        if (entity == null) {
            return FlagGuard.open(noopFlag(false));
        }
        return FlagGuard.open(new BooleanFlag() {
            @Override
            public boolean get() {
                return !entity.isInvisible();
            }

            @Override
            public void set(boolean value) {
                entity.setInvisible(!value);
            }
        }, true);
    }

    private static BooleanFlag noopFlag(boolean value) {
        return new BooleanFlag() {
            private boolean current = value;

            @Override
            public boolean get() {
                return this.current;
            }

            @Override
            public void set(boolean next) {
                this.current = next;
            }
        };
    }
}
