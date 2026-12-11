/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 *  org.apache.commons.io.IOUtils
 *  org.apache.commons.lang3.StringUtils
 *  org.lwjgl.BufferUtils
 */
package net.minecraft.client.shader;

import com.google.common.collect.Maps;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Map;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.shader.ShaderManager;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.BufferUtils;

public class ShaderLoader {
    private final ShaderType shaderType;
    private final String shaderFilename;
    private int shader;
    private int shaderAttachCount = 0;

    private ShaderLoader(ShaderType shaderType, int n, String string) {
        this.shaderType = shaderType;
        this.shader = n;
        this.shaderFilename = string;
    }

    public void attachShader(ShaderManager shaderManager) {
        ++this.shaderAttachCount;
        OpenGlHelper.glAttachShader(shaderManager.getProgram(), this.shader);
    }

    public void deleteShader(ShaderManager shaderManager) {
        --this.shaderAttachCount;
        if (this.shaderAttachCount <= 0) {
            OpenGlHelper.glDeleteShader(this.shader);
            this.shaderType.getLoadedShaders().remove(this.shaderFilename);
        }
    }

    public String getShaderFilename() {
        return this.shaderFilename;
    }

    public static ShaderLoader loadShader(IResourceManager iResourceManager, ShaderType shaderType, String string) throws IOException {
        ShaderLoader shaderLoader = shaderType.getLoadedShaders().get(string);
        if (shaderLoader == null) {
            ResourceLocation resourceLocation = new ResourceLocation("shaders/program/" + string + shaderType.getShaderExtension());
            BufferedInputStream \u26032 = new BufferedInputStream(iResourceManager.getResource(resourceLocation).getInputStream());
            byte[] \u26033 = ShaderLoader.toByteArray(\u26032);
            ByteBuffer \u26034 = BufferUtils.createByteBuffer((int)\u26033.length);
            \u26034.put(\u26033);
            \u26034.position(0);
            int \u26035 = OpenGlHelper.glCreateShader(shaderType.getShaderMode());
            OpenGlHelper.glShaderSource(\u26035, \u26034);
            OpenGlHelper.glCompileShader(\u26035);
            if (OpenGlHelper.glGetShaderi(\u26035, OpenGlHelper.GL_COMPILE_STATUS) == 0) {
                String string2 = StringUtils.trim((String)OpenGlHelper.glGetShaderInfoLog(\u26035, 32768));
                JsonException \u26036 = new JsonException("Couldn't compile " + shaderType.getShaderName() + " program: " + string2);
                \u26036.func_151381_b(resourceLocation.getResourcePath());
                throw \u26036;
            }
            shaderLoader = new ShaderLoader(shaderType, \u26035, string);
            shaderType.getLoadedShaders().put(string, shaderLoader);
        }
        return shaderLoader;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected static byte[] toByteArray(BufferedInputStream bufferedInputStream) throws IOException {
        try {
            byte[] byArray = IOUtils.toByteArray((InputStream)bufferedInputStream);
            return byArray;
        }
        finally {
            bufferedInputStream.close();
        }
    }

    public static enum ShaderType {
        VERTEX("vertex", ".vsh", OpenGlHelper.GL_VERTEX_SHADER),
        FRAGMENT("fragment", ".fsh", OpenGlHelper.GL_FRAGMENT_SHADER);

        private final String shaderName;
        private final String shaderExtension;
        private final int shaderMode;
        private final Map<String, ShaderLoader> loadedShaders = Maps.newHashMap();

        private ShaderType(String string2, String string3, int n2) {
            this.shaderName = string2;
            this.shaderExtension = string3;
            this.shaderMode = n2;
        }

        public String getShaderName() {
            return this.shaderName;
        }

        protected String getShaderExtension() {
            return this.shaderExtension;
        }

        protected int getShaderMode() {
            return this.shaderMode;
        }

        protected Map<String, ShaderLoader> getLoadedShaders() {
            return this.loadedShaders;
        }
    }
}

