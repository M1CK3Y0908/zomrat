/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.BufferUtils
 *  org.lwjgl.opengl.GL11
 */
package net.minecraft.util;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.File;
import java.nio.IntBuffer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.event.ClickEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class ScreenShotHelper {
    private static final Logger logger = LogManager.getLogger();
    private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
    private static IntBuffer pixelBuffer;
    private static int[] pixelValues;

    public static IChatComponent saveScreenshot(File file, int n, int n2, Framebuffer framebuffer) {
        return ScreenShotHelper.saveScreenshot(file, null, n, n2, framebuffer);
    }

    public static IChatComponent saveScreenshot(File file, String string, int n3, int n2, Framebuffer framebuffer) {
        try {
            int n3;
            File file2 = new File(file, "screenshots");
            file2.mkdir();
            if (OpenGlHelper.isFramebufferEnabled()) {
                n3 = framebuffer.framebufferTextureWidth;
                n2 = framebuffer.framebufferTextureHeight;
            }
            \u2603 = n3 * n2;
            if (pixelBuffer == null || pixelBuffer.capacity() < \u2603) {
                pixelBuffer = BufferUtils.createIntBuffer((int)\u2603);
                pixelValues = new int[\u2603];
            }
            GL11.glPixelStorei((int)3333, (int)1);
            GL11.glPixelStorei((int)3317, (int)1);
            pixelBuffer.clear();
            if (OpenGlHelper.isFramebufferEnabled()) {
                GlStateManager.bindTexture(framebuffer.framebufferTexture);
                GL11.glGetTexImage((int)3553, (int)0, (int)32993, (int)33639, (IntBuffer)pixelBuffer);
            } else {
                GL11.glReadPixels((int)0, (int)0, (int)n3, (int)n2, (int)32993, (int)33639, (IntBuffer)pixelBuffer);
            }
            pixelBuffer.get(pixelValues);
            TextureUtil.processPixelValues(pixelValues, n3, n2);
            BufferedImage \u26032 = null;
            if (OpenGlHelper.isFramebufferEnabled()) {
                \u26032 = new BufferedImage(framebuffer.framebufferWidth, framebuffer.framebufferHeight, 1);
                for (\u2603 = \u2603 = framebuffer.framebufferTextureHeight - framebuffer.framebufferHeight; \u2603 < framebuffer.framebufferTextureHeight; ++\u2603) {
                    for (\u2603 = 0; \u2603 < framebuffer.framebufferWidth; ++\u2603) {
                        \u26032.setRGB(\u2603, \u2603 - \u2603, pixelValues[\u2603 * framebuffer.framebufferTextureWidth + \u2603]);
                    }
                }
            } else {
                \u26032 = new BufferedImage(n3, n2, 1);
                \u26032.setRGB(0, 0, n3, n2, pixelValues, 0, n3);
            }
            File \u26033 = string == null ? ScreenShotHelper.getTimestampedPNGFileForDirectory(file2) : new File(file2, string);
            ImageIO.write((RenderedImage)\u26032, "png", \u26033);
            ChatComponentText \u26034 = new ChatComponentText(\u26033.getName());
            \u26034.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, \u26033.getAbsolutePath()));
            \u26034.getChatStyle().setUnderlined(true);
            return new ChatComponentTranslation("screenshot.success", \u26034);
        }
        catch (Exception exception) {
            logger.warn("Couldn't save screenshot", (Throwable)exception);
            return new ChatComponentTranslation("screenshot.failure", exception.getMessage());
        }
    }

    private static File getTimestampedPNGFileForDirectory(File file) {
        String string = dateFormat.format(new Date()).toString();
        int \u26032 = 1;
        while ((\u2603 = new File(file, string + (\u26032 == 1 ? "" : "_" + \u26032) + ".png")).exists()) {
            ++\u26032;
        }
        return \u2603;
    }
}

