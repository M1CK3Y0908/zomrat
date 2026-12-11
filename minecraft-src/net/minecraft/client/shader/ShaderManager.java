/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Charsets
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  org.apache.commons.io.IOUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.shader;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.ShaderDefault;
import net.minecraft.client.shader.ShaderLinkHelper;
import net.minecraft.client.shader.ShaderLoader;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.client.util.JsonBlendingMode;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ShaderManager {
    private static final Logger logger = LogManager.getLogger();
    private static final ShaderDefault defaultShaderUniform = new ShaderDefault();
    private static ShaderManager staticShaderManager = null;
    private static int currentProgram = -1;
    private static boolean field_148000_e = true;
    private final Map<String, Object> shaderSamplers = Maps.newHashMap();
    private final List<String> samplerNames = Lists.newArrayList();
    private final List<Integer> shaderSamplerLocations = Lists.newArrayList();
    private final List<ShaderUniform> shaderUniforms = Lists.newArrayList();
    private final List<Integer> shaderUniformLocations = Lists.newArrayList();
    private final Map<String, ShaderUniform> mappedShaderUniforms = Maps.newHashMap();
    private final int program;
    private final String programFilename;
    private final boolean useFaceCulling;
    private boolean isDirty;
    private final JsonBlendingMode field_148016_p;
    private final List<Integer> attribLocations;
    private final List<String> attributes;
    private final ShaderLoader vertexShaderLoader;
    private final ShaderLoader fragmentShaderLoader;

    public ShaderManager(IResourceManager iResourceManager, String string) throws IOException {
        JsonParser jsonParser = new JsonParser();
        ResourceLocation \u26032 = new ResourceLocation("shaders/program/" + string + ".json");
        this.programFilename = string;
        InputStream \u26033 = null;
        try {
            JsonArray jsonArray;
            JsonArray jsonArray2;
            \u26033 = iResourceManager.getResource(\u26032).getInputStream();
            JsonObject jsonObject = jsonParser.parse(IOUtils.toString((InputStream)\u26033, (Charset)Charsets.UTF_8)).getAsJsonObject();
            String \u26034 = JsonUtils.getString(jsonObject, "vertex");
            String \u26035 = JsonUtils.getString(jsonObject, "fragment");
            JsonArray \u26036 = JsonUtils.getJsonArray(jsonObject, "samplers", null);
            if (\u26036 != null) {
                int n = 0;
                for (JsonElement object : \u26036) {
                    try {
                        this.parseSampler(object);
                    }
                    catch (Exception exception) {
                        JsonException jsonException = JsonException.func_151379_a(exception);
                        jsonException.func_151380_a("samplers[" + n + "]");
                        throw jsonException;
                    }
                    ++n;
                }
            }
            if ((jsonArray2 = JsonUtils.getJsonArray(jsonObject, "attributes", null)) != null) {
                int n = 0;
                this.attribLocations = Lists.newArrayListWithCapacity((int)jsonArray2.size());
                this.attributes = Lists.newArrayListWithCapacity((int)jsonArray2.size());
                for (JsonElement jsonElement : jsonArray2) {
                    try {
                        this.attributes.add(JsonUtils.getString(jsonElement, "attribute"));
                    }
                    catch (Exception exception) {
                        JsonException jsonException = JsonException.func_151379_a(exception);
                        jsonException.func_151380_a("attributes[" + n + "]");
                        throw jsonException;
                    }
                    ++n;
                }
            } else {
                this.attribLocations = null;
                this.attributes = null;
            }
            if ((jsonArray = JsonUtils.getJsonArray(jsonObject, "uniforms", null)) != null) {
                int n = 0;
                for (JsonElement jsonElement : jsonArray) {
                    try {
                        this.parseUniform(jsonElement);
                    }
                    catch (Exception exception) {
                        JsonException jsonException = JsonException.func_151379_a(exception);
                        jsonException.func_151380_a("uniforms[" + n + "]");
                        throw jsonException;
                    }
                    ++n;
                }
            }
            this.field_148016_p = JsonBlendingMode.func_148110_a(JsonUtils.getJsonObject(jsonObject, "blend", null));
            this.useFaceCulling = JsonUtils.getBoolean(jsonObject, "cull", true);
            this.vertexShaderLoader = ShaderLoader.loadShader(iResourceManager, ShaderLoader.ShaderType.VERTEX, \u26034);
            this.fragmentShaderLoader = ShaderLoader.loadShader(iResourceManager, ShaderLoader.ShaderType.FRAGMENT, \u26035);
            this.program = ShaderLinkHelper.getStaticShaderLinkHelper().createProgram();
            ShaderLinkHelper.getStaticShaderLinkHelper().linkProgram(this);
            this.setupUniforms();
            if (this.attributes != null) {
                for (String string2 : this.attributes) {
                    int n = OpenGlHelper.glGetAttribLocation(this.program, string2);
                    this.attribLocations.add(n);
                }
            }
        }
        catch (Exception exception) {
            try {
                JsonException jsonException = JsonException.func_151379_a(exception);
                jsonException.func_151381_b(\u26032.getResourcePath());
                throw jsonException;
            }
            catch (Throwable throwable) {
                IOUtils.closeQuietly(\u26033);
                throw throwable;
            }
        }
        IOUtils.closeQuietly((InputStream)\u26033);
        this.markDirty();
    }

    public void deleteShader() {
        ShaderLinkHelper.getStaticShaderLinkHelper().deleteShader(this);
    }

    public void endShader() {
        OpenGlHelper.glUseProgram(0);
        currentProgram = -1;
        staticShaderManager = null;
        field_148000_e = true;
        for (int i = 0; i < this.shaderSamplerLocations.size(); ++i) {
            if (this.shaderSamplers.get(this.samplerNames.get(i)) == null) continue;
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + i);
            GlStateManager.bindTexture(0);
        }
    }

    public void useShader() {
        this.isDirty = false;
        staticShaderManager = this;
        this.field_148016_p.func_148109_a();
        if (this.program != currentProgram) {
            OpenGlHelper.glUseProgram(this.program);
            currentProgram = this.program;
        }
        if (this.useFaceCulling) {
            GlStateManager.enableCull();
        } else {
            GlStateManager.disableCull();
        }
        for (int i = 0; i < this.shaderSamplerLocations.size(); ++i) {
            if (this.shaderSamplers.get(this.samplerNames.get(i)) == null) continue;
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit + i);
            GlStateManager.enableTexture2D();
            Object object = this.shaderSamplers.get(this.samplerNames.get(i));
            int \u26032 = -1;
            if (object instanceof Framebuffer) {
                \u26032 = ((Framebuffer)object).framebufferTexture;
            } else if (object instanceof ITextureObject) {
                \u26032 = ((ITextureObject)object).getGlTextureId();
            } else if (object instanceof Integer) {
                \u26032 = (Integer)object;
            }
            if (\u26032 == -1) continue;
            GlStateManager.bindTexture(\u26032);
            OpenGlHelper.glUniform1i(OpenGlHelper.glGetUniformLocation(this.program, this.samplerNames.get(i)), i);
        }
        for (ShaderUniform shaderUniform : this.shaderUniforms) {
            shaderUniform.upload();
        }
    }

    public void markDirty() {
        this.isDirty = true;
    }

    public ShaderUniform getShaderUniform(String string) {
        if (this.mappedShaderUniforms.containsKey(string)) {
            return this.mappedShaderUniforms.get(string);
        }
        return null;
    }

    public ShaderUniform getShaderUniformOrDefault(String string) {
        if (this.mappedShaderUniforms.containsKey(string)) {
            return this.mappedShaderUniforms.get(string);
        }
        return defaultShaderUniform;
    }

    private void setupUniforms() {
        int \u26032;
        int n = 0;
        \u2603 = 0;
        while (n < this.samplerNames.size()) {
            String string = this.samplerNames.get(n);
            \u26032 = OpenGlHelper.glGetUniformLocation(this.program, string);
            if (\u26032 == -1) {
                logger.warn("Shader " + this.programFilename + "could not find sampler named " + string + " in the specified shader program.");
                this.shaderSamplers.remove(string);
                this.samplerNames.remove(\u2603);
                --\u2603;
            } else {
                this.shaderSamplerLocations.add(\u26032);
            }
            ++n;
            ++\u2603;
        }
        for (ShaderUniform \u26033 : this.shaderUniforms) {
            string = \u26033.getShaderName();
            \u26032 = OpenGlHelper.glGetUniformLocation(this.program, string);
            if (\u26032 == -1) {
                logger.warn("Could not find uniform named " + string + " in the specified" + " shader program.");
                continue;
            }
            this.shaderUniformLocations.add(\u26032);
            \u26033.setUniformLocation(\u26032);
            this.mappedShaderUniforms.put(string, \u26033);
        }
    }

    private void parseSampler(JsonElement jsonElement) throws JsonException {
        JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "sampler");
        String \u26032 = JsonUtils.getString(jsonObject, "name");
        if (!JsonUtils.isString(jsonObject, "file")) {
            this.shaderSamplers.put(\u26032, null);
            this.samplerNames.add(\u26032);
            return;
        }
        this.samplerNames.add(\u26032);
    }

    public void addSamplerTexture(String string, Object object) {
        if (this.shaderSamplers.containsKey(string)) {
            this.shaderSamplers.remove(string);
        }
        this.shaderSamplers.put(string, object);
        this.markDirty();
    }

    private void parseUniform(JsonElement jsonElement) throws JsonException {
        Object \u260382;
        JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "uniform");
        String \u26032 = JsonUtils.getString(jsonObject, "name");
        int \u26033 = ShaderUniform.parseType(JsonUtils.getString(jsonObject, "type"));
        int \u26034 = JsonUtils.getInt(jsonObject, "count");
        float[] \u26035 = new float[Math.max(\u26034, 16)];
        JsonArray \u26036 = JsonUtils.getJsonArray(jsonObject, "values");
        if (\u26036.size() != \u26034 && \u26036.size() > 1) {
            throw new JsonException("Invalid amount of values specified (expected " + \u26034 + ", found " + \u26036.size() + ")");
        }
        int \u26037 = 0;
        for (Object \u260382 : \u26036) {
            try {
                \u26035[\u26037] = JsonUtils.getFloat((JsonElement)\u260382, "value");
            }
            catch (Exception exception) {
                JsonException jsonException = JsonException.func_151379_a(exception);
                jsonException.func_151380_a("values[" + \u26037 + "]");
                throw jsonException;
            }
            ++\u26037;
        }
        if (\u26034 > 1 && \u26036.size() == 1) {
            while (\u26037 < \u26034) {
                \u26035[\u26037] = \u26035[0];
                ++\u26037;
            }
        }
        int n = \u26034 > 1 && \u26034 <= 4 && \u26033 < 8 ? \u26034 - 1 : 0;
        \u260382 = new ShaderUniform(\u26032, \u26033 + n, \u26034, this);
        if (\u26033 <= 3) {
            ((ShaderUniform)\u260382).set((int)\u26035[0], (int)\u26035[1], (int)\u26035[2], (int)\u26035[3]);
        } else if (\u26033 <= 7) {
            ((ShaderUniform)\u260382).func_148092_b(\u26035[0], \u26035[1], \u26035[2], \u26035[3]);
        } else {
            ((ShaderUniform)\u260382).set(\u26035);
        }
        this.shaderUniforms.add((ShaderUniform)\u260382);
    }

    public ShaderLoader getVertexShaderLoader() {
        return this.vertexShaderLoader;
    }

    public ShaderLoader getFragmentShaderLoader() {
        return this.fragmentShaderLoader;
    }

    public int getProgram() {
        return this.program;
    }
}

