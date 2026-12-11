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
 *  com.google.gson.JsonSyntaxException
 *  org.apache.commons.io.IOUtils
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.vector.Matrix4f
 */
package net.minecraft.client.shader;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.client.util.JsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Matrix4f;

public class ShaderGroup {
    private Framebuffer mainFramebuffer;
    private IResourceManager resourceManager;
    private String shaderGroupName;
    private final List<Shader> listShaders = Lists.newArrayList();
    private final Map<String, Framebuffer> mapFramebuffers = Maps.newHashMap();
    private final List<Framebuffer> listFramebuffers = Lists.newArrayList();
    private Matrix4f projectionMatrix;
    private int mainFramebufferWidth;
    private int mainFramebufferHeight;
    private float field_148036_j;
    private float field_148037_k;

    public ShaderGroup(TextureManager textureManager, IResourceManager iResourceManager, Framebuffer framebuffer, ResourceLocation resourceLocation) throws IOException, JsonSyntaxException {
        this.resourceManager = iResourceManager;
        this.mainFramebuffer = framebuffer;
        this.field_148036_j = 0.0f;
        this.field_148037_k = 0.0f;
        this.mainFramebufferWidth = framebuffer.framebufferWidth;
        this.mainFramebufferHeight = framebuffer.framebufferHeight;
        this.shaderGroupName = resourceLocation.toString();
        this.resetProjectionMatrix();
        this.parseGroup(textureManager, resourceLocation);
    }

    public void parseGroup(TextureManager textureManager, ResourceLocation resourceLocation) throws IOException, JsonSyntaxException {
        InputStream \u26032;
        block11: {
            JsonParser jsonParser = new JsonParser();
            \u26032 = null;
            try {
                int \u26034;
                JsonArray jsonArray;
                IResource iResource = this.resourceManager.getResource(resourceLocation);
                \u26032 = iResource.getInputStream();
                JsonObject \u26033 = jsonParser.parse(IOUtils.toString((InputStream)\u26032, (Charset)Charsets.UTF_8)).getAsJsonObject();
                if (JsonUtils.isJsonArray(\u26033, "targets")) {
                    jsonArray = \u26033.getAsJsonArray("targets");
                    \u26034 = 0;
                    for (JsonElement jsonElement : jsonArray) {
                        try {
                            this.initTarget(jsonElement);
                        }
                        catch (Exception exception) {
                            JsonException jsonException = JsonException.func_151379_a(exception);
                            jsonException.func_151380_a("targets[" + \u26034 + "]");
                            throw jsonException;
                        }
                        ++\u26034;
                    }
                }
                if (!JsonUtils.isJsonArray(\u26033, "passes")) break block11;
                jsonArray = \u26033.getAsJsonArray("passes");
                \u26034 = 0;
                for (JsonElement jsonElement : jsonArray) {
                    try {
                        this.parsePass(textureManager, jsonElement);
                    }
                    catch (Exception exception) {
                        JsonException jsonException = JsonException.func_151379_a(exception);
                        jsonException.func_151380_a("passes[" + \u26034 + "]");
                        throw jsonException;
                    }
                    ++\u26034;
                }
            }
            catch (Exception exception) {
                try {
                    JsonException jsonException = JsonException.func_151379_a(exception);
                    jsonException.func_151381_b(resourceLocation.getResourcePath());
                    throw jsonException;
                }
                catch (Throwable throwable) {
                    IOUtils.closeQuietly(\u26032);
                    throw throwable;
                }
            }
        }
        IOUtils.closeQuietly((InputStream)\u26032);
    }

    private void initTarget(JsonElement jsonElement) throws JsonException {
        if (JsonUtils.isString(jsonElement)) {
            this.addFramebuffer(jsonElement.getAsString(), this.mainFramebufferWidth, this.mainFramebufferHeight);
        } else {
            JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "target");
            String \u26032 = JsonUtils.getString(jsonObject, "name");
            int \u26033 = JsonUtils.getInt(jsonObject, "width", this.mainFramebufferWidth);
            int \u26034 = JsonUtils.getInt(jsonObject, "height", this.mainFramebufferHeight);
            if (this.mapFramebuffers.containsKey(\u26032)) {
                throw new JsonException(\u26032 + " is already defined");
            }
            this.addFramebuffer(\u26032, \u26033, \u26034);
        }
    }

    private void parsePass(TextureManager textureManager, JsonElement jsonElement) throws IOException {
        JsonArray jsonArray;
        Object \u260310;
        JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "pass");
        String \u26032 = JsonUtils.getString(jsonObject, "name");
        String \u26033 = JsonUtils.getString(jsonObject, "intarget");
        String \u26034 = JsonUtils.getString(jsonObject, "outtarget");
        Framebuffer \u26035 = this.getFramebuffer(\u26033);
        Framebuffer \u26036 = this.getFramebuffer(\u26034);
        if (\u26035 == null) {
            throw new JsonException("Input target '" + \u26033 + "' does not exist");
        }
        if (\u26036 == null) {
            throw new JsonException("Output target '" + \u26034 + "' does not exist");
        }
        Shader \u26037 = this.addShader(\u26032, \u26035, \u26036);
        JsonArray \u26038 = JsonUtils.getJsonArray(jsonObject, "auxtargets", null);
        if (\u26038 != null) {
            int n = 0;
            for (Object object : \u26038) {
                block15: {
                    Object \u26039;
                    try {
                        JsonObject jsonObject2 = JsonUtils.getJsonObject((JsonElement)object, "auxtarget");
                        \u26039 = JsonUtils.getString(jsonObject2, "name");
                        \u260310 = JsonUtils.getString(jsonObject2, "id");
                        Framebuffer \u260311 = this.getFramebuffer((String)\u260310);
                        if (\u260311 == null) {
                            ResourceLocation resourceLocation = new ResourceLocation("textures/effect/" + (String)\u260310 + ".png");
                            try {
                                this.resourceManager.getResource(resourceLocation);
                            }
                            catch (FileNotFoundException \u260312) {
                                throw new JsonException("Render target or texture '" + (String)\u260310 + "' does not exist");
                            }
                            textureManager.bindTexture(resourceLocation);
                            ITextureObject \u260313 = textureManager.getTexture(resourceLocation);
                            int \u260314 = JsonUtils.getInt(jsonObject2, "width");
                            int \u260315 = JsonUtils.getInt(jsonObject2, "height");
                            boolean \u260316 = JsonUtils.getBoolean(jsonObject2, "bilinear");
                            if (\u260316) {
                                GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
                                GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
                            } else {
                                GL11.glTexParameteri((int)3553, (int)10241, (int)9728);
                                GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
                            }
                            \u26037.addAuxFramebuffer((String)\u26039, \u260313.getGlTextureId(), \u260314, \u260315);
                            break block15;
                        }
                        \u26037.addAuxFramebuffer((String)\u26039, \u260311, \u260311.framebufferTextureWidth, \u260311.framebufferTextureHeight);
                    }
                    catch (Exception exception) {
                        \u26039 = JsonException.func_151379_a(exception);
                        ((JsonException)\u26039).func_151380_a("auxtargets[" + n + "]");
                        throw \u26039;
                    }
                }
                ++n;
            }
        }
        if ((jsonArray = JsonUtils.getJsonArray(jsonObject, "uniforms", null)) != null) {
            int n = 0;
            for (JsonObject jsonObject2 : jsonArray) {
                try {
                    this.initUniform((JsonElement)jsonObject2);
                }
                catch (Exception exception) {
                    \u260310 = JsonException.func_151379_a(exception);
                    ((JsonException)\u260310).func_151380_a("uniforms[" + n + "]");
                    throw \u260310;
                }
                ++n;
            }
        }
    }

    private void initUniform(JsonElement jsonElement) throws JsonException {
        JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "uniform");
        String \u26032 = JsonUtils.getString(jsonObject, "name");
        ShaderUniform \u26033 = this.listShaders.get(this.listShaders.size() - 1).getShaderManager().getShaderUniform(\u26032);
        if (\u26033 == null) {
            throw new JsonException("Uniform '" + \u26032 + "' does not exist");
        }
        float[] \u26034 = new float[4];
        int \u26035 = 0;
        JsonArray \u26036 = JsonUtils.getJsonArray(jsonObject, "values");
        for (JsonElement jsonElement2 : \u26036) {
            try {
                \u26034[\u26035] = JsonUtils.getFloat(jsonElement2, "value");
            }
            catch (Exception exception) {
                JsonException jsonException = JsonException.func_151379_a(exception);
                jsonException.func_151380_a("values[" + \u26035 + "]");
                throw jsonException;
            }
            ++\u26035;
        }
        switch (\u26035) {
            case 0: {
                break;
            }
            case 1: {
                \u26033.set(\u26034[0]);
                break;
            }
            case 2: {
                \u26033.set(\u26034[0], \u26034[1]);
                break;
            }
            case 3: {
                \u26033.set(\u26034[0], \u26034[1], \u26034[2]);
                break;
            }
            case 4: {
                \u26033.set(\u26034[0], \u26034[1], \u26034[2], \u26034[3]);
            }
        }
    }

    public Framebuffer getFramebufferRaw(String string) {
        return this.mapFramebuffers.get(string);
    }

    public void addFramebuffer(String string, int n, int n2) {
        Framebuffer framebuffer = new Framebuffer(n, n2, true);
        framebuffer.setFramebufferColor(0.0f, 0.0f, 0.0f, 0.0f);
        this.mapFramebuffers.put(string, framebuffer);
        if (n == this.mainFramebufferWidth && n2 == this.mainFramebufferHeight) {
            this.listFramebuffers.add(framebuffer);
        }
    }

    public void deleteShaderGroup() {
        for (Framebuffer framebuffer : this.mapFramebuffers.values()) {
            framebuffer.deleteFramebuffer();
        }
        for (Shader shader : this.listShaders) {
            shader.deleteShader();
        }
        this.listShaders.clear();
    }

    public Shader addShader(String string, Framebuffer framebuffer, Framebuffer framebuffer2) throws IOException {
        Shader shader = new Shader(this.resourceManager, string, framebuffer, framebuffer2);
        this.listShaders.add(this.listShaders.size(), shader);
        return shader;
    }

    private void resetProjectionMatrix() {
        this.projectionMatrix = new Matrix4f();
        this.projectionMatrix.setIdentity();
        this.projectionMatrix.m00 = 2.0f / (float)this.mainFramebuffer.framebufferTextureWidth;
        this.projectionMatrix.m11 = 2.0f / (float)(-this.mainFramebuffer.framebufferTextureHeight);
        this.projectionMatrix.m22 = -0.0020001999f;
        this.projectionMatrix.m33 = 1.0f;
        this.projectionMatrix.m03 = -1.0f;
        this.projectionMatrix.m13 = 1.0f;
        this.projectionMatrix.m23 = -1.0001999f;
    }

    public void createBindFramebuffers(int n, int n2) {
        this.mainFramebufferWidth = this.mainFramebuffer.framebufferTextureWidth;
        this.mainFramebufferHeight = this.mainFramebuffer.framebufferTextureHeight;
        this.resetProjectionMatrix();
        for (Shader shader : this.listShaders) {
            shader.setProjectionMatrix(this.projectionMatrix);
        }
        for (Framebuffer framebuffer : this.listFramebuffers) {
            framebuffer.createBindFramebuffer(n, n2);
        }
    }

    public void loadShaderGroup(float f) {
        if (f < this.field_148037_k) {
            this.field_148036_j += 1.0f - this.field_148037_k;
            this.field_148036_j += f;
        } else {
            this.field_148036_j += f - this.field_148037_k;
        }
        this.field_148037_k = f;
        while (this.field_148036_j > 20.0f) {
            this.field_148036_j -= 20.0f;
        }
        for (Shader shader : this.listShaders) {
            shader.loadShader(this.field_148036_j / 20.0f);
        }
    }

    public final String getShaderGroupName() {
        return this.shaderGroupName;
    }

    private Framebuffer getFramebuffer(String string) {
        if (string == null) {
            return null;
        }
        if (string.equals("minecraft:main")) {
            return this.mainFramebuffer;
        }
        return this.mapFramebuffers.get(string);
    }
}

