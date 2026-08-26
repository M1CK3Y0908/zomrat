package arcadium.clientvisual.shaders;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.FloatBuffer;

public class ShaderUtil {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static int createProgram(String fragPath, String vertPath) {
        String fragSource = getShaderSource(fragPath);
        String vertSource = getShaderSource(vertPath);

        int programId = GL20.glCreateProgram();
        int vertShader = compileShader(GL20.GL_VERTEX_SHADER, vertSource);
        int fragShader = compileShader(GL20.GL_FRAGMENT_SHADER, fragSource);

        if (vertShader == -1 || fragShader == -1) {
            return -1;
        }

        GL20.glAttachShader(programId, vertShader);
        GL20.glAttachShader(programId, fragShader);
        GL20.glLinkProgram(programId);

        int linked = GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS);
        if (linked == 0) {
            String log = GL20.glGetProgramInfoLog(programId, 4096);
            System.err.println("[Arcadium Shaders] Failed to link shader program: " + fragPath + " | " + vertPath + "\n" + log);
            return -1;
        }

        GL20.glDeleteShader(vertShader);
        GL20.glDeleteShader(fragShader);
        return programId;
    }

    private static int compileShader(int type, String source) {
        int shaderId = GL20.glCreateShader(type);
        GL20.glShaderSource(shaderId, source);
        GL20.glCompileShader(shaderId);

        int compiled = GL20.glGetShaderi(shaderId, GL20.GL_COMPILE_STATUS);
        if (compiled == 0) {
            String log = GL20.glGetShaderInfoLog(shaderId, 4096);
            System.err.println("[Arcadium Shaders] Shader compilation failed:\n" + log);
            GL20.glDeleteShader(shaderId);
            return -1;
        }
        return shaderId;
    }

    public static String getShaderSource(String path) {
        try {
            ResourceLocation loc = new ResourceLocation("arcadium", "shaders/" + path);
            InputStream is = mc.getResourceManager().getResource(loc).getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
            return sb.toString();
        } catch (Exception e) {
            return getFallbackSource(path);
        }
    }

    private static String getFallbackSource(String name) {
        if ("vertex.vsh".equals(name)) {
            return "#version 120\nvoid main() { gl_TexCoord[0] = gl_MultiTexCoord0; gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex; }";
        }
        if ("rq.frag".equals(name)) {
            return "#version 120\nuniform vec2 u_size;\nuniform float u_radius;\nuniform vec4 u_color;\nuniform vec4 u_edges;\nvoid main() {\n    vec2 tex_coord = gl_TexCoord[0].st;\n    if ((tex_coord.x < 0.5 && tex_coord.y < 0.5 && u_edges.x == 0.0) || (tex_coord.x > 0.5 && tex_coord.y < 0.5 && u_edges.y == 0.0) || (tex_coord.x > 0.5 && tex_coord.y > 0.5 && u_edges.z == 0.0) || (tex_coord.x < 0.5 && tex_coord.y > 0.5 && u_edges.w == 0.0)) {\n        gl_FragColor = u_color;\n    } else {\n        vec2 position = (abs(tex_coord - 0.5) + 0.5) * u_size;\n        float distance = length(max(position - u_size + u_radius, 0.0)) - u_radius + 0.5;\n        gl_FragColor = vec4(u_color.rgb, u_color.a * smoothstep(1.0, 0.0, distance));\n    }\n}";
        }
        if ("roq.frag".equals(name)) {
            return "#version 120\nuniform vec2 u_size;\nuniform float u_radius;\nuniform float u_border_size;\nuniform vec4 u_color;\nvoid main() {\n    vec2 position = (abs(gl_TexCoord[0].st - 0.5) + 0.5) * u_size;\n    float distance = length(max(position - u_size + u_radius + u_border_size, 0.0)) - u_radius + 0.5;\n    gl_FragColor = vec4(u_color.rgb, u_color.a * (smoothstep(0.0, 1.0, distance) - smoothstep(0.0, 1.0, distance - u_border_size)));\n}";
        }
        if ("blur.frag".equals(name)) {
            return "#version 120\nuniform sampler2D u_diffuse_sampler;\nuniform sampler2D u_other_sampler;\nuniform vec2 u_texel_size;\nuniform vec2 u_direction;\nuniform float u_radius;\nuniform float u_kernel[128];\nvoid main() {\n    vec2 uv = gl_TexCoord[0].st;\n    float alpha = texture2D(u_other_sampler, uv).a;\n    if (u_direction.x == 0.0 && alpha == 0.0) discard;\n    vec4 pixel_color = texture2D(u_diffuse_sampler, uv) * u_kernel[0];\n    for (float f = 1.0; f <= u_radius; f += 1.0) {\n        vec2 offset = f * u_texel_size * u_direction;\n        pixel_color += texture2D(u_diffuse_sampler, uv - offset) * u_kernel[int(f)];\n        pixel_color += texture2D(u_diffuse_sampler, uv + offset) * u_kernel[int(f)];\n    }\n    gl_FragColor = vec4(pixel_color.rgb, u_direction.x == 0.0 ? alpha : 1.0);\n}";
        }
        if ("bloom.frag".equals(name)) {
            return "#version 120\nuniform sampler2D u_diffuse_sampler;\nuniform sampler2D u_other_sampler;\nuniform vec2 u_texel_size;\nuniform vec2 u_direction;\nuniform float u_radius;\nuniform float u_kernel[128];\nvoid main() {\n    vec2 uv = gl_TexCoord[0].st;\n    if (u_direction.x == 0.0 && texture2D(u_other_sampler, uv).a > 0.0) discard;\n    vec4 kernel = texture2D(u_diffuse_sampler, uv);\n    vec4 pixel_color = kernel * u_kernel[0];\n    pixel_color.rgb *= pixel_color.a;\n    for (float f = 1.0; f <= u_radius; f += 1.0) {\n        vec2 offset = (u_texel_size * u_direction) * f;\n        vec4 left = texture2D(u_diffuse_sampler, uv - offset);\n        vec4 right = texture2D(u_diffuse_sampler, uv + offset);\n        left.rgb *= left.a;\n        right.rgb *= right.a;\n        pixel_color = pixel_color + (left + right) * u_kernel[int(f)];\n    }\n    if (pixel_color.a > 0.0) pixel_color.rgb /= pixel_color.a;\n    gl_FragColor = pixel_color;\n}";
        }
        return "";
    }

    public static void uniform1i(int program, String name, int val) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform1i(loc, val);
    }

    public static void uniform1f(int program, String name, float val) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform1f(loc, val);
    }

    public static void uniform2f(int program, String name, float x, float y) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform2f(loc, x, y);
    }

    public static void uniform4f(int program, String name, float x, float y, float z, float w) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform4f(loc, x, y, z, w);
    }

    public static void uniformFB(int program, String name, FloatBuffer buffer) {
        int loc = GL20.glGetUniformLocation(program, name);
        if (loc != -1) GL20.glUniform1(loc, buffer);
    }

    public static void drawQuad(float x, float y, float width, float height) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex2f(x, y + height);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex2f(x + width, y + height);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex2f(x + width, y);
        GL11.glEnd();
    }

    public static void drawFullScreenQuad() {
        ScaledResolution sr = new ScaledResolution(mc);
        float width = (float) sr.getScaledWidth_double();
        float height = (float) sr.getScaledHeight_double();

        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex2f(0.0F, 0.0F);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex2f(0.0F, height);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex2f(width, height);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex2f(width, 0.0F);
        GL11.glEnd();
    }
}
