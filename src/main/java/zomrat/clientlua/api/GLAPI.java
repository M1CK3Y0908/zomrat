package zomrat.clientlua.api;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class GLAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        // 1. Matrix Operations
        table.set("pushMatrix", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glPushMatrix(); return LuaValue.NIL; } });
        table.set("popMatrix", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glPopMatrix(); return LuaValue.NIL; } });
        table.set("translate", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glTranslated(LuaArgHelper.optDouble(a, 1, 0), LuaArgHelper.optDouble(a, 2, 0), LuaArgHelper.optDouble(a, 3, 0));
                return LuaValue.NIL;
            }
        });
        table.set("rotate", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glRotated(LuaArgHelper.optDouble(a, 1, 0), LuaArgHelper.optDouble(a, 2, 0), LuaArgHelper.optDouble(a, 3, 0), LuaArgHelper.optDouble(a, 4, 1));
                return LuaValue.NIL;
            }
        });
        table.set("scale", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glScaled(LuaArgHelper.optDouble(a, 1, 1), LuaArgHelper.optDouble(a, 2, 1), LuaArgHelper.optDouble(a, 3, 1));
                return LuaValue.NIL;
            }
        });

        // 2. States & Capabilities
        table.set("enable", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glEnable(LuaArgHelper.optInt(a, 1, 0)); return LuaValue.NIL; } });
        table.set("disable", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glDisable(LuaArgHelper.optInt(a, 1, 0)); return LuaValue.NIL; } });

        table.set("enableBlend", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glEnable(GL11.GL_BLEND); return LuaValue.NIL; } });
        table.set("disableBlend", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glDisable(GL11.GL_BLEND); return LuaValue.NIL; } });
        table.set("enableDepth", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glEnable(GL11.GL_DEPTH_TEST); return LuaValue.NIL; } });
        table.set("disableDepth", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glDisable(GL11.GL_DEPTH_TEST); return LuaValue.NIL; } });
        table.set("enableTexture2D", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glEnable(GL11.GL_TEXTURE_2D); return LuaValue.NIL; } });
        table.set("disableTexture2D", new VarArgFunction() { @Override public Varargs invoke(Varargs a) { GL11.glDisable(GL11.GL_TEXTURE_2D); return LuaValue.NIL; } });

        table.set("blendFunc", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int src = LuaArgHelper.optInt(a, 1, GL11.GL_SRC_ALPHA);
                int dst = LuaArgHelper.optInt(a, 2, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glBlendFunc(src, dst);
                return LuaValue.NIL;
            }
        });

        // 3. Color, Line & Point
        table.set("color4f", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glColor4f(LuaArgHelper.optFloat(a, 1, 1.0f), LuaArgHelper.optFloat(a, 2, 1.0f), LuaArgHelper.optFloat(a, 3, 1.0f), LuaArgHelper.optFloat(a, 4, 1.0f));
                return LuaValue.NIL;
            }
        });
        table.set("color3f", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glColor3f(LuaArgHelper.optFloat(a, 1, 1.0f), LuaArgHelper.optFloat(a, 2, 1.0f), LuaArgHelper.optFloat(a, 3, 1.0f));
                return LuaValue.NIL;
            }
        });
        table.set("color", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int c = LuaArgHelper.optInt(a, 1, -1);
                float alpha = (float) (c >> 24 & 255) / 255.0F;
                float red = (float) (c >> 16 & 255) / 255.0F;
                float green = (float) (c >> 8 & 255) / 255.0F;
                float blue = (float) (c & 255) / 255.0F;
                GL11.glColor4f(red, green, blue, alpha);
                return LuaValue.NIL;
            }
        });
        table.set("lineWidth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glLineWidth(LuaArgHelper.optFloat(a, 1, 1.0f));
                return LuaValue.NIL;
            }
        });
        table.set("pointSize", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glPointSize(LuaArgHelper.optFloat(a, 1, 1.0f));
                return LuaValue.NIL;
            }
        });

        // 4. Primitive Vertex Stream
        table.set("begin", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glBegin(LuaArgHelper.optInt(a, 1, GL11.GL_LINES));
                return LuaValue.NIL;
            }
        });
        table.set("glEnd", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glEnd();
                return LuaValue.NIL;
            }
        });
        table.set("vertex2d", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glVertex2d(LuaArgHelper.optDouble(a, 1, 0), LuaArgHelper.optDouble(a, 2, 0));
                return LuaValue.NIL;
            }
        });
        table.set("vertex3d", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glVertex3d(LuaArgHelper.optDouble(a, 1, 0), LuaArgHelper.optDouble(a, 2, 0), LuaArgHelper.optDouble(a, 3, 0));
                return LuaValue.NIL;
            }
        });
        table.set("texCoord2d", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glTexCoord2d(LuaArgHelper.optDouble(a, 1, 0), LuaArgHelper.optDouble(a, 2, 0));
                return LuaValue.NIL;
            }
        });

        // 5. Scissor & Stencil
        table.set("scissor", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (LuaArgHelper.getArgCount(a) >= 4) {
                    double x = LuaArgHelper.optDouble(a, 1, 0);
                    double y = LuaArgHelper.optDouble(a, 2, 0);
                    double w = LuaArgHelper.optDouble(a, 3, 0);
                    double h = LuaArgHelper.optDouble(a, 4, 0);
                    ScaledResolution sr = new ScaledResolution(mc);
                    int scale = sr.getScaleFactor();
                    GL11.glScissor((int) (x * scale), (int) ((sr.getScaledHeight() - (y + h)) * scale), (int) (w * scale), (int) (h * scale));
                }
                return LuaValue.NIL;
            }
        });

        table.set("stencilWrite", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                mc.getFramebuffer().bindFramebuffer(false);
                GL11.glEnable(GL11.GL_STENCIL_TEST);
                GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
                GL11.glStencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
                GL11.glStencilOp(GL11.GL_REPLACE, GL11.GL_REPLACE, GL11.GL_REPLACE);
                GL11.glColorMask(false, false, false, false);
                return LuaValue.NIL;
            }
        });

        table.set("stencilErase", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glColorMask(true, true, true, true);
                GL11.glStencilFunc(GL11.GL_EQUAL, 1, 0xFF);
                GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_KEEP);
                return LuaValue.NIL;
            }
        });

        table.set("stencilEnd", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                GL11.glDisable(GL11.GL_STENCIL_TEST);
                return LuaValue.NIL;
            }
        });

        // 6. Common GL Constants
        table.set("GL_LINES", LuaValue.valueOf(GL11.GL_LINES));
        table.set("GL_LINE_STRIP", LuaValue.valueOf(GL11.GL_LINE_STRIP));
        table.set("GL_LINE_LOOP", LuaValue.valueOf(GL11.GL_LINE_LOOP));
        table.set("GL_TRIANGLES", LuaValue.valueOf(GL11.GL_TRIANGLES));
        table.set("GL_TRIANGLE_STRIP", LuaValue.valueOf(GL11.GL_TRIANGLE_STRIP));
        table.set("GL_TRIANGLE_FAN", LuaValue.valueOf(GL11.GL_TRIANGLE_FAN));
        table.set("GL_QUADS", LuaValue.valueOf(GL11.GL_QUADS));
        table.set("GL_QUAD_STRIP", LuaValue.valueOf(GL11.GL_QUAD_STRIP));
        table.set("GL_POLYGON", LuaValue.valueOf(GL11.GL_POLYGON));

        table.set("GL_SRC_ALPHA", LuaValue.valueOf(GL11.GL_SRC_ALPHA));
        table.set("GL_ONE_MINUS_SRC_ALPHA", LuaValue.valueOf(GL11.GL_ONE_MINUS_SRC_ALPHA));
        table.set("GL_BLEND", LuaValue.valueOf(GL11.GL_BLEND));
        table.set("GL_DEPTH_TEST", LuaValue.valueOf(GL11.GL_DEPTH_TEST));
        table.set("GL_TEXTURE_2D", LuaValue.valueOf(GL11.GL_TEXTURE_2D));
        table.set("GL_SCISSOR_TEST", LuaValue.valueOf(GL11.GL_SCISSOR_TEST));

        return table;
    }
}
