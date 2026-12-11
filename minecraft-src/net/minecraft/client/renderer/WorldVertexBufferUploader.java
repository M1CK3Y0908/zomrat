/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.client.renderer;

import java.nio.ByteBuffer;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import org.lwjgl.opengl.GL11;

public class WorldVertexBufferUploader {
    public void draw(WorldRenderer worldRenderer2) {
        WorldRenderer worldRenderer2;
        if (worldRenderer2.getVertexCount() > 0) {
            int \u26037;
            Object \u26035;
            VertexFormat vertexFormat = worldRenderer2.getVertexFormat();
            int \u26032 = vertexFormat.getNextOffset();
            ByteBuffer \u26033 = worldRenderer2.getByteBuffer();
            List<VertexFormatElement> \u26034 = vertexFormat.getElements();
            block12: for (int i = 0; i < \u26034.size(); ++i) {
                VertexFormatElement vertexFormatElement = \u26034.get(i);
                \u26035 = vertexFormatElement.getUsage();
                int \u26036 = vertexFormatElement.getType().getGlConstant();
                \u26037 = vertexFormatElement.getIndex();
                \u26033.position(vertexFormat.getOffset(i));
                switch (1.field_178958_a[((Enum)\u26035).ordinal()]) {
                    case 1: {
                        GL11.glVertexPointer((int)vertexFormatElement.getElementCount(), (int)\u26036, (int)\u26032, (ByteBuffer)\u26033);
                        GL11.glEnableClientState((int)32884);
                        continue block12;
                    }
                    case 2: {
                        OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + \u26037);
                        GL11.glTexCoordPointer((int)vertexFormatElement.getElementCount(), (int)\u26036, (int)\u26032, (ByteBuffer)\u26033);
                        GL11.glEnableClientState((int)32888);
                        OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                        continue block12;
                    }
                    case 3: {
                        GL11.glColorPointer((int)vertexFormatElement.getElementCount(), (int)\u26036, (int)\u26032, (ByteBuffer)\u26033);
                        GL11.glEnableClientState((int)32886);
                        continue block12;
                    }
                    case 4: {
                        GL11.glNormalPointer((int)\u26036, (int)\u26032, (ByteBuffer)\u26033);
                        GL11.glEnableClientState((int)32885);
                    }
                }
            }
            GL11.glDrawArrays((int)worldRenderer2.getDrawMode(), (int)0, (int)worldRenderer2.getVertexCount());
            int n = \u26034.size();
            block13: for (i = 0; i < n; ++i) {
                \u26035 = \u26034.get(i);
                VertexFormatElement.EnumUsage enumUsage = ((VertexFormatElement)\u26035).getUsage();
                \u26037 = ((VertexFormatElement)\u26035).getIndex();
                switch (enumUsage) {
                    case POSITION: {
                        GL11.glDisableClientState((int)32884);
                        continue block13;
                    }
                    case UV: {
                        OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit + \u26037);
                        GL11.glDisableClientState((int)32888);
                        OpenGlHelper.setClientActiveTexture(OpenGlHelper.defaultTexUnit);
                        continue block13;
                    }
                    case COLOR: {
                        GL11.glDisableClientState((int)32886);
                        GlStateManager.resetColor();
                        continue block13;
                    }
                    case NORMAL: {
                        GL11.glDisableClientState((int)32885);
                    }
                }
            }
        }
        worldRenderer2.reset();
    }
}

