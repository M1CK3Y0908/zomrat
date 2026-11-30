package zomrat.clientlua.api;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.render.RenderUtil;
import zomrat.clientvisual.shaders.RQShader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import org.lwjgl.opengl.GL11;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.awt.Color;

public class RenderAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();
    private static final int DEFAULT_FONT_SIZE = 18;

    private static UFontRenderer getClientFont(int size) {
        if (Zomrat.fontManager != null) {
            UFontRenderer font = Zomrat.fontManager.getFont(size > 0 ? size : DEFAULT_FONT_SIZE);
            if (font != null) return font;
        }
        return null;
    }

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        // ---------------------------------------------------------
        // 1. 2D Shapes & Geometry
        // ---------------------------------------------------------

        table.set("drawRect", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 4) {
                    int x1 = (int) LuaArgHelper.optDouble(args, 1, 0);
                    int y1 = (int) LuaArgHelper.optDouble(args, 2, 0);
                    int x2 = (int) LuaArgHelper.optDouble(args, 3, 0);
                    int y2 = (int) LuaArgHelper.optDouble(args, 4, 0);
                    int color = LuaArgHelper.optInt(args, 5, -1);
                    Gui.drawRect(x1, y1, x2, y2, color);
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawRoundedRect", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 5) {
                    float x = LuaArgHelper.optFloat(args, 1, 0);
                    float y = LuaArgHelper.optFloat(args, 2, 0);
                    float w = LuaArgHelper.optFloat(args, 3, 0);
                    float h = LuaArgHelper.optFloat(args, 4, 0);
                    float rad = LuaArgHelper.optFloat(args, 5, 4.0f);
                    int color = LuaArgHelper.optInt(args, 6, -1);
                    RQShader.draw(x, y, w, h, rad, new Color(color, true));
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawOutline", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 5) {
                    int x1 = (int) LuaArgHelper.optDouble(args, 1, 0);
                    int y1 = (int) LuaArgHelper.optDouble(args, 2, 0);
                    int x2 = (int) LuaArgHelper.optDouble(args, 3, 0);
                    int y2 = (int) LuaArgHelper.optDouble(args, 4, 0);
                    int width = LuaArgHelper.optInt(args, 5, 1);
                    int color = LuaArgHelper.optInt(args, 6, -1);
                    Gui.drawRect(x1, y1, x2, y1 + width, color);
                    Gui.drawRect(x1, y2 - width, x2, y2, color);
                    Gui.drawRect(x1, y1 + width, x1 + width, y2 - width, color);
                    Gui.drawRect(x2 - width, y1 + width, x2, y2 - width, color);
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawGradient", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 6) {
                    int x1 = (int) LuaArgHelper.optDouble(args, 1, 0);
                    int y1 = (int) LuaArgHelper.optDouble(args, 2, 0);
                    int x2 = (int) LuaArgHelper.optDouble(args, 3, 0);
                    int y2 = (int) LuaArgHelper.optDouble(args, 4, 0);
                    int color1 = LuaArgHelper.optInt(args, 5, -1);
                    int color2 = LuaArgHelper.optInt(args, 6, -1);
                    boolean vertical = LuaArgHelper.optBoolean(args, 7, true);

                    float a1 = (float)(color1 >> 24 & 255) / 255.0F;
                    float r1 = (float)(color1 >> 16 & 255) / 255.0F;
                    float g1 = (float)(color1 >> 8 & 255) / 255.0F;
                    float b1 = (float)(color1 & 255) / 255.0F;

                    float a2 = (float)(color2 >> 24 & 255) / 255.0F;
                    float r2 = (float)(color2 >> 16 & 255) / 255.0F;
                    float g2 = (float)(color2 >> 8 & 255) / 255.0F;
                    float b2 = (float)(color2 & 255) / 255.0F;

                    GlStateManager.disableTexture2D();
                    GlStateManager.enableBlend();
                    GlStateManager.disableAlpha();
                    GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                    GlStateManager.shadeModel(7425);

                    Tessellator tessellator = Tessellator.getInstance();
                    WorldRenderer worldrenderer = tessellator.getWorldRenderer();
                    worldrenderer.begin(7, DefaultVertexFormats.POSITION_COLOR);
                    if (vertical) {
                        worldrenderer.pos(x2, y1, 0.0D).color(r1, g1, b1, a1).endVertex();
                        worldrenderer.pos(x1, y1, 0.0D).color(r1, g1, b1, a1).endVertex();
                        worldrenderer.pos(x1, y2, 0.0D).color(r2, g2, b2, a2).endVertex();
                        worldrenderer.pos(x2, y2, 0.0D).color(r2, g2, b2, a2).endVertex();
                    } else {
                        worldrenderer.pos(x2, y1, 0.0D).color(r2, g2, b2, a2).endVertex();
                        worldrenderer.pos(x1, y1, 0.0D).color(r1, g1, b1, a1).endVertex();
                        worldrenderer.pos(x1, y2, 0.0D).color(r1, g1, b1, a1).endVertex();
                        worldrenderer.pos(x2, y2, 0.0D).color(r2, g2, b2, a2).endVertex();
                    }
                    tessellator.draw();

                    GlStateManager.shadeModel(7424);
                    GlStateManager.disableBlend();
                    GlStateManager.enableAlpha();
                    GlStateManager.enableTexture2D();
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawLine2D", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 4) {
                    float x1 = LuaArgHelper.optFloat(args, 1, 0);
                    float y1 = LuaArgHelper.optFloat(args, 2, 0);
                    float x2 = LuaArgHelper.optFloat(args, 3, 0);
                    float y2 = LuaArgHelper.optFloat(args, 4, 0);
                    float width = LuaArgHelper.optFloat(args, 5, 1.5f);
                    int color = LuaArgHelper.optInt(args, 6, -1);

                    float a = (float)(color >> 24 & 255) / 255.0F;
                    float r = (float)(color >> 16 & 255) / 255.0F;
                    float g = (float)(color >> 8 & 255) / 255.0F;
                    float b = (float)(color & 255) / 255.0F;

                    GL11.glPushMatrix();
                    GL11.glDisable(GL11.GL_TEXTURE_2D);
                    GL11.glEnable(GL11.GL_BLEND);
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                    GL11.glLineWidth(width);
                    GL11.glColor4f(r, g, b, a);
                    GL11.glBegin(GL11.GL_LINES);
                    GL11.glVertex2f(x1, y1);
                    GL11.glVertex2f(x2, y2);
                    GL11.glEnd();
                    GL11.glDisable(GL11.GL_BLEND);
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glPopMatrix();
                }
                return LuaValue.NIL;
            }
        });

        // ---------------------------------------------------------
        // 2. High-Definition Client Font Rendering (Direct Client Font Following)
        // ---------------------------------------------------------

        // Default drawString follows Client UFontRenderer!
        table.set("drawString", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 3) {
                    String text = LuaArgHelper.optString(args, 1, "");
                    float x = LuaArgHelper.optFloat(args, 2, 0);
                    float y = LuaArgHelper.optFloat(args, 3, 0);
                    int color = LuaArgHelper.optInt(args, 4, -1);

                    UFontRenderer font = getClientFont(DEFAULT_FONT_SIZE);
                    if (font != null) {
                        font.drawString(text, x, y, color);
                    } else if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawString(text, x, y, color, false);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawStringWithShadow", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 3) {
                    String text = LuaArgHelper.optString(args, 1, "");
                    float x = LuaArgHelper.optFloat(args, 2, 0);
                    float y = LuaArgHelper.optFloat(args, 3, 0);
                    int color = LuaArgHelper.optInt(args, 4, -1);

                    UFontRenderer font = getClientFont(DEFAULT_FONT_SIZE);
                    if (font != null) {
                        font.drawStringWithShadow(text, x, y, color);
                    } else if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawString(text, x, y, color, true);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawCenteredString", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 3) {
                    String text = LuaArgHelper.optString(args, 1, "");
                    float x = LuaArgHelper.optFloat(args, 2, 0);
                    float y = LuaArgHelper.optFloat(args, 3, 0);
                    int color = LuaArgHelper.optInt(args, 4, -1);
                    boolean shadow = LuaArgHelper.optBoolean(args, 5, false);

                    UFontRenderer font = getClientFont(DEFAULT_FONT_SIZE);
                    if (font != null) {
                        float width = font.getStringWidth(text);
                        if (shadow) font.drawStringWithShadow(text, x - width / 2.0f, y, color);
                        else font.drawString(text, x - width / 2.0f, y, color);
                    } else if (mc.fontRendererObj != null) {
                        int width = mc.fontRendererObj.getStringWidth(text);
                        mc.fontRendererObj.drawString(text, x - width / 2.0f, y, color, shadow);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawText", table.get("drawString"));
        table.set("drawTextWithShadow", table.get("drawStringWithShadow"));
        table.set("drawCenteredText", table.get("drawCenteredString"));

        // drawCustomFont(size, text, x, y, color) or drawCustomFont(fontName, size, text, x, y, color)
        table.set("drawCustomFont", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 4) {
                    LuaValue arg1 = LuaArgHelper.getArg(args, 1);
                    int size = DEFAULT_FONT_SIZE;
                    String text;
                    float x, y;
                    int color;

                    if (arg1.isint() || arg1.isnumber()) {
                        size = arg1.toint();
                        text = LuaArgHelper.optString(args, 2, "");
                        x = LuaArgHelper.optFloat(args, 3, 0);
                        y = LuaArgHelper.optFloat(args, 4, 0);
                        color = LuaArgHelper.optInt(args, 5, -1);
                    } else {
                        // fontName, size, text, x, y, color
                        String fontName = arg1.tojstring();
                        size = LuaArgHelper.optInt(args, 2, DEFAULT_FONT_SIZE);
                        text = LuaArgHelper.optString(args, 3, "");
                        x = LuaArgHelper.optFloat(args, 4, 0);
                        y = LuaArgHelper.optFloat(args, 5, 0);
                        color = LuaArgHelper.optInt(args, 6, -1);
                    }

                    UFontRenderer font = getClientFont(size);
                    if (font != null) {
                        font.drawString(text, x, y, color);
                    } else if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawString(text, x, y, color, false);
                    }
                }
                return LuaValue.NIL;
            }
        });

        // Minecraft original pixel font renderer
        table.set("drawMinecraftString", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 3) {
                    String text = LuaArgHelper.optString(args, 1, "");
                    float x = LuaArgHelper.optFloat(args, 2, 0);
                    float y = LuaArgHelper.optFloat(args, 3, 0);
                    int color = LuaArgHelper.optInt(args, 4, -1);
                    boolean shadow = LuaArgHelper.optBoolean(args, 5, false);
                    if (mc.fontRendererObj != null) {
                        mc.fontRendererObj.drawString(text, x, y, color, shadow);
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("getStringWidth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count == 1) {
                    String text = LuaArgHelper.optString(args, 1, "");
                    UFontRenderer font = getClientFont(DEFAULT_FONT_SIZE);
                    if (font != null) return LuaValue.valueOf(font.getStringWidth(text));
                    if (mc.fontRendererObj != null) return LuaValue.valueOf(mc.fontRendererObj.getStringWidth(text));
                } else if (count >= 2) {
                    LuaValue arg1 = LuaArgHelper.getArg(args, 1);
                    if (arg1.isint() || arg1.isnumber()) {
                        int size = arg1.toint();
                        String text = LuaArgHelper.optString(args, 2, "");
                        UFontRenderer font = getClientFont(size);
                        if (font != null) return LuaValue.valueOf(font.getStringWidth(text));
                    } else {
                        String text = arg1.tojstring();
                        int size = LuaArgHelper.optInt(args, 2, DEFAULT_FONT_SIZE);
                        UFontRenderer font = getClientFont(size);
                        if (font != null) return LuaValue.valueOf(font.getStringWidth(text));
                    }
                    if (mc.fontRendererObj != null) return LuaValue.valueOf(mc.fontRendererObj.getStringWidth(LuaArgHelper.optString(args, 1, "")));
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("getFontHeight", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int size = LuaArgHelper.optInt(args, 1, DEFAULT_FONT_SIZE);
                UFontRenderer font = getClientFont(size);
                if (font != null) {
                    return LuaValue.valueOf(font.FONT_HEIGHT);
                }
                return LuaValue.valueOf(mc.fontRendererObj != null ? mc.fontRendererObj.FONT_HEIGHT : 9);
            }
        });

        // ---------------------------------------------------------
        // 3. 3D World Space ESP & Boxes
        // ---------------------------------------------------------

        table.set("draw3DBox", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 6) {
                    double minX = LuaArgHelper.optDouble(args, 1, 0);
                    double minY = LuaArgHelper.optDouble(args, 2, 0);
                    double minZ = LuaArgHelper.optDouble(args, 3, 0);
                    double maxX = LuaArgHelper.optDouble(args, 4, 0);
                    double maxY = LuaArgHelper.optDouble(args, 5, 0);
                    double maxZ = LuaArgHelper.optDouble(args, 6, 0);
                    int color = LuaArgHelper.optInt(args, 7, -1);
                    float fillAlpha = LuaArgHelper.optFloat(args, 8, 0.2f);
                    float outlineAlpha = LuaArgHelper.optFloat(args, 9, 1.0f);
                    float lineWidth = LuaArgHelper.optFloat(args, 10, 2.0f);

                    double rX = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();
                    double rY = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosY();
                    double rZ = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();

                    AxisAlignedBB bb = new AxisAlignedBB(minX - rX, minY - rY, minZ - rZ, maxX - rX, maxY - rY, maxZ - rZ);

                    int redInt = (color >> 16 & 255);
                    int greenInt = (color >> 8 & 255);
                    int blueInt = (color & 255);

                    GL11.glPushMatrix();
                    GL11.glEnable(GL11.GL_BLEND);
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                    GL11.glDisable(GL11.GL_TEXTURE_2D);
                    GL11.glDisable(GL11.GL_DEPTH_TEST);
                    GL11.glDepthMask(false);

                    if (fillAlpha > 0) {
                        RenderUtil.drawFilledBox(bb, redInt, greenInt, blueInt);
                    }
                    if (outlineAlpha > 0) {
                        RenderUtil.drawBoundingBox(bb, redInt, greenInt, blueInt, (int)(outlineAlpha * 255), lineWidth);
                    }

                    GL11.glDepthMask(true);
                    GL11.glEnable(GL11.GL_DEPTH_TEST);
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glDisable(GL11.GL_BLEND);
                    GL11.glPopMatrix();
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawEntityESP", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 1) {
                    LuaValue entityVal = LuaArgHelper.getArg(args, 1);
                    if (entityVal.istable() && entityVal.get("getId").isfunction()) {
                        int id = entityVal.get("getId").call(entityVal).toint();
                        Entity entity = mc.theWorld != null ? mc.theWorld.getEntityByID(id) : null;
                        if (entity != null) {
                            int color = LuaArgHelper.optInt(args, 2, -1);
                            float fillAlpha = LuaArgHelper.optFloat(args, 3, 0.2f);
                            float outlineAlpha = LuaArgHelper.optFloat(args, 4, 1.0f);
                            float lineWidth = LuaArgHelper.optFloat(args, 5, 2.0f);

                            AxisAlignedBB bb = entity.getEntityBoundingBox();
                            if (bb != null) {
                                table.get("draw3DBox").invoke(LuaValue.varargsOf(new LuaValue[]{
                                    table,
                                    LuaValue.valueOf(bb.minX), LuaValue.valueOf(bb.minY), LuaValue.valueOf(bb.minZ),
                                    LuaValue.valueOf(bb.maxX), LuaValue.valueOf(bb.maxY), LuaValue.valueOf(bb.maxZ),
                                    LuaValue.valueOf(color), LuaValue.valueOf(fillAlpha), LuaValue.valueOf(outlineAlpha), LuaValue.valueOf(lineWidth)
                                }));
                            }
                        }
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("drawTracer", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 1 && mc.thePlayer != null) {
                    LuaValue entityVal = LuaArgHelper.getArg(args, 1);
                    if (entityVal.istable() && entityVal.get("getId").isfunction()) {
                        int id = entityVal.get("getId").call(entityVal).toint();
                        Entity entity = mc.theWorld != null ? mc.theWorld.getEntityByID(id) : null;
                        if (entity != null) {
                            float lineWidth = LuaArgHelper.optFloat(args, 2, 2.0f);
                            int color = LuaArgHelper.optInt(args, 3, -1);

                            double x = entity.posX - ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();
                            double y = entity.posY + entity.getEyeHeight() - ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosY();
                            double z = entity.posZ - ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();

                            float a = (float)(color >> 24 & 255) / 255.0F;
                            float r = (float)(color >> 16 & 255) / 255.0F;
                            float g = (float)(color >> 8 & 255) / 255.0F;
                            float b = (float)(color & 255) / 255.0F;

                            GL11.glPushMatrix();
                            GL11.glEnable(GL11.GL_BLEND);
                            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                            GL11.glDisable(GL11.GL_TEXTURE_2D);
                            GL11.glDisable(GL11.GL_DEPTH_TEST);
                            GL11.glDepthMask(false);
                            GL11.glLineWidth(lineWidth);
                            GL11.glColor4f(r, g, b, a);

                            GL11.glBegin(GL11.GL_LINES);
                            GL11.glVertex3d(0, mc.thePlayer.getEyeHeight(), 0);
                            GL11.glVertex3d(x, y, z);
                            GL11.glEnd();

                            GL11.glDepthMask(true);
                            GL11.glEnable(GL11.GL_DEPTH_TEST);
                            GL11.glEnable(GL11.GL_TEXTURE_2D);
                            GL11.glDisable(GL11.GL_BLEND);
                            GL11.glPopMatrix();
                        }
                    }
                }
                return LuaValue.NIL;
            }
        });

        // ---------------------------------------------------------
        // 4. Color Helpers & Utilities
        // ---------------------------------------------------------

        table.set("rgb", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int r = LuaArgHelper.optInt(args, 1, 255);
                int g = LuaArgHelper.optInt(args, 2, 255);
                int b = LuaArgHelper.optInt(args, 3, 255);
                return LuaValue.valueOf(new Color(r, g, b).getRGB());
            }
        });

        table.set("rgba", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int r = LuaArgHelper.optInt(args, 1, 255);
                int g = LuaArgHelper.optInt(args, 2, 255);
                int b = LuaArgHelper.optInt(args, 3, 255);
                int a = LuaArgHelper.optInt(args, 4, 255);
                return LuaValue.valueOf(new Color(r, g, b, a).getRGB());
            }
        });

        table.set("rainbow", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                float speed = LuaArgHelper.optFloat(args, 1, 1.0f);
                long offset = (long) LuaArgHelper.optDouble(args, 2, 0.0);
                float hue = (float) ((System.currentTimeMillis() * speed + offset) % 3600L) / 3600.0F;
                int rgb = Color.HSBtoRGB(hue, 0.8F, 1.0F);
                return LuaValue.valueOf(rgb);
            }
        });

        table.set("getThemeColor", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                long offset = (long) LuaArgHelper.optDouble(args, 1, 0.0);
                ClientTheme theme = ClientTheme.getInstance();
                return LuaValue.valueOf(theme != null ? theme.getColor(System.currentTimeMillis(), offset) : 0xFF3B82F6);
            }
        });

        // ---------------------------------------------------------
        // 5. 3D World-To-Screen & Advanced Shaders
        // ---------------------------------------------------------

        table.set("worldToScreen", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) < 3 || mc.getRenderManager() == null) return LuaValue.NIL;
                double x = LuaArgHelper.optDouble(args, 1, 0);
                double y = LuaArgHelper.optDouble(args, 2, 0);
                double z = LuaArgHelper.optDouble(args, 3, 0);

                double vx = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();
                double vy = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosY();
                double vz = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();

                java.nio.FloatBuffer modelView = net.minecraft.client.renderer.GLAllocation.createDirectFloatBuffer(16);
                java.nio.FloatBuffer projection = net.minecraft.client.renderer.GLAllocation.createDirectFloatBuffer(16);
                java.nio.IntBuffer viewport = net.minecraft.client.renderer.GLAllocation.createDirectIntBuffer(16);
                java.nio.FloatBuffer screenCoords = net.minecraft.client.renderer.GLAllocation.createDirectFloatBuffer(3);

                GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, modelView);
                GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projection);
                GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);

                net.minecraft.client.gui.ScaledResolution sr = new net.minecraft.client.gui.ScaledResolution(mc);
                if (org.lwjgl.util.glu.GLU.gluProject((float)(x - vx), (float)(y - vy), (float)(z - vz), modelView, projection, viewport, screenCoords)) {
                    float sx = screenCoords.get(0) / sr.getScaleFactor();
                    float sy = (org.lwjgl.opengl.Display.getHeight() - screenCoords.get(1)) / sr.getScaleFactor();
                    float depth = screenCoords.get(2);
                    if (depth >= 0.0f && depth <= 1.0f) {
                        LuaTable res = new LuaTable();
                        res.set("x", LuaValue.valueOf(sx));
                        res.set("y", LuaValue.valueOf(sy));
                        res.set("depth", LuaValue.valueOf(depth));
                        return res;
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("line3d", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) < 6 || mc.getRenderManager() == null) return LuaValue.NIL;
                double x1 = LuaArgHelper.optDouble(args, 1, 0);
                double y1 = LuaArgHelper.optDouble(args, 2, 0);
                double z1 = LuaArgHelper.optDouble(args, 3, 0);
                double x2 = LuaArgHelper.optDouble(args, 4, 0);
                double y2 = LuaArgHelper.optDouble(args, 5, 0);
                double z2 = LuaArgHelper.optDouble(args, 6, 0);
                float lineWidth = LuaArgHelper.optFloat(args, 7, 2.0f);
                int color = LuaArgHelper.optInt(args, 8, -1);

                double vx = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();
                double vy = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosY();
                double vz = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();

                float a = (float)(color >> 24 & 255) / 255.0F;
                float r = (float)(color >> 16 & 255) / 255.0F;
                float g = (float)(color >> 8 & 255) / 255.0F;
                float b = (float)(color & 255) / 255.0F;

                GL11.glPushMatrix();
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glDepthMask(false);
                GL11.glLineWidth(lineWidth);
                GL11.glColor4f(r, g, b, a);

                GL11.glBegin(GL11.GL_LINES);
                GL11.glVertex3d(x1 - vx, y1 - vy, z1 - vz);
                GL11.glVertex3d(x2 - vx, y2 - vy, z2 - vz);
                GL11.glEnd();

                GL11.glDepthMask(true);
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glPopMatrix();
                return LuaValue.NIL;
            }
        });

        table.set("drawItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (LuaArgHelper.getArgCount(args) >= 3 && mc.getRenderItem() != null) {
                    LuaValue itemVal = LuaArgHelper.getArg(args, 1);
                    float x = LuaArgHelper.optFloat(args, 2, 0);
                    float y = LuaArgHelper.optFloat(args, 3, 0);
                    float scale = LuaArgHelper.optFloat(args, 4, 1.0f);

                    net.minecraft.item.ItemStack stack = null;
                    if (itemVal.istable() && itemVal.get("getItemStack").isfunction()) {
                        Object obj = itemVal.get("getItemStack").call().touserdata();
                        if (obj instanceof net.minecraft.item.ItemStack) stack = (net.minecraft.item.ItemStack) obj;
                    }
                    if (stack != null) {
                        GlStateManager.pushMatrix();
                        if (scale != 1.0f) GlStateManager.scale(scale, scale, scale);
                        net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
                        mc.getRenderItem().renderItemIntoGUI(stack, (int)(x / scale), (int)(y / scale));
                        net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
                        GlStateManager.popMatrix();
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("blur", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                float radius = LuaArgHelper.optFloat(args, 1, 10.0f);
                float x = LuaArgHelper.optFloat(args, 2, 0);
                float y = LuaArgHelper.optFloat(args, 3, 0);
                float w = LuaArgHelper.optFloat(args, 4, 0);
                float h = LuaArgHelper.optFloat(args, 5, 0);
                if (w > 0 && h > 0) {
                    zomrat.clientvisual.shaders.GaussianBlurShader.renderBlur(radius, 1.0f, () -> {
                        net.minecraft.client.gui.Gui.drawRect((int)x, (int)y, (int)(x + w), (int)(y + h), -1);
                    });
                }
                return LuaValue.NIL;
            }
        });

        // ---------------------------------------------------------
        // Advanced 2D/3D Rendering Primitives
        // ---------------------------------------------------------
        table.set("drawCircleOutline", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                float cx = LuaArgHelper.optFloat(args, 1, 0);
                float cy = LuaArgHelper.optFloat(args, 2, 0);
                float radius = LuaArgHelper.optFloat(args, 3, 10);
                float lineWidth = LuaArgHelper.optFloat(args, 4, 1.5f);
                int color = LuaArgHelper.optInt(args, 5, -1);

                GL11.glPushMatrix();
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glEnable(GL11.GL_LINE_SMOOTH);
                GL11.glLineWidth(lineWidth);

                float a = (float)(color >> 24 & 255) / 255.0F;
                float r = (float)(color >> 16 & 255) / 255.0F;
                float g = (float)(color >> 8 & 255) / 255.0F;
                float b = (float)(color & 255) / 255.0F;
                GL11.glColor4f(r, g, b, a);

                GL11.glBegin(GL11.GL_LINE_LOOP);
                for (int i = 0; i <= 360; i += 6) {
                    double rad = Math.toRadians(i);
                    GL11.glVertex2d(cx + Math.cos(rad) * radius, cy + Math.sin(rad) * radius);
                }
                GL11.glEnd();

                GL11.glDisable(GL11.GL_LINE_SMOOTH);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glPopMatrix();
                return LuaValue.NIL;
            }
        });

        table.set("drawArc", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                float cx = LuaArgHelper.optFloat(args, 1, 0);
                float cy = LuaArgHelper.optFloat(args, 2, 0);
                float radius = LuaArgHelper.optFloat(args, 3, 10);
                float startAngle = LuaArgHelper.optFloat(args, 4, 0);
                float endAngle = LuaArgHelper.optFloat(args, 5, 360);
                float lineWidth = LuaArgHelper.optFloat(args, 6, 2.0f);
                int color = LuaArgHelper.optInt(args, 7, -1);

                GL11.glPushMatrix();
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glEnable(GL11.GL_LINE_SMOOTH);
                GL11.glLineWidth(lineWidth);

                float a = (float)(color >> 24 & 255) / 255.0F;
                float r = (float)(color >> 16 & 255) / 255.0F;
                float g = (float)(color >> 8 & 255) / 255.0F;
                float b = (float)(color & 255) / 255.0F;
                GL11.glColor4f(r, g, b, a);

                GL11.glBegin(GL11.GL_LINE_STRIP);
                for (float i = startAngle; i <= endAngle; i += 4) {
                    double rad = Math.toRadians(i);
                    GL11.glVertex2d(cx + Math.cos(rad) * radius, cy + Math.sin(rad) * radius);
                }
                GL11.glEnd();

                GL11.glDisable(GL11.GL_LINE_SMOOTH);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glPopMatrix();
                return LuaValue.NIL;
            }
        });

        table.set("drawBlockBox", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                double x = LuaArgHelper.optDouble(args, 1, 0);
                double y = LuaArgHelper.optDouble(args, 2, 0);
                double z = LuaArgHelper.optDouble(args, 3, 0);
                int color = LuaArgHelper.optInt(args, 4, -1);
                float fillAlpha = LuaArgHelper.optFloat(args, 5, 0.25f);
                float outlineAlpha = LuaArgHelper.optFloat(args, 6, 1.0f);
                float lineWidth = LuaArgHelper.optFloat(args, 7, 2.0f);

                double vx = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosX();
                double vy = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosY();
                double vz = ((zomrat.clientmain.mixin.IAccessorRenderManager) mc.getRenderManager()).getRenderPosZ();

                net.minecraft.util.AxisAlignedBB bb = new net.minecraft.util.AxisAlignedBB(x - vx, y - vy, z - vz, x + 1.0 - vx, y + 1.0 - vy, z + 1.0 - vz);

                int redInt = (color >> 16 & 255);
                int greenInt = (color >> 8 & 255);
                int blueInt = (color & 255);

                GL11.glPushMatrix();
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glDisable(GL11.GL_TEXTURE_2D);
                GL11.glDisable(GL11.GL_DEPTH_TEST);
                GL11.glDepthMask(false);

                if (fillAlpha > 0) {
                    RenderUtil.drawFilledBox(bb, redInt, greenInt, blueInt);
                }

                if (outlineAlpha > 0) {
                    RenderUtil.drawBoundingBox(bb, redInt, greenInt, blueInt, (int)(outlineAlpha * 255), lineWidth);
                }

                GL11.glDepthMask(true);
                GL11.glEnable(GL11.GL_DEPTH_TEST);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glPopMatrix();
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

