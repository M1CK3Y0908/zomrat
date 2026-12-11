/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.client.gui;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec4b;
import net.minecraft.world.storage.MapData;

public class MapItemRenderer {
    private static final ResourceLocation mapIcons = new ResourceLocation("textures/map/map_icons.png");
    private final TextureManager textureManager;
    private final Map<String, Instance> loadedMaps = Maps.newHashMap();

    public MapItemRenderer(TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void updateMapTexture(MapData mapData) {
        this.getMapRendererInstance(mapData).updateMapTexture();
    }

    public void renderMap(MapData mapData, boolean bl) {
        this.getMapRendererInstance(mapData).render(bl);
    }

    private Instance getMapRendererInstance(MapData mapData) {
        Instance instance = this.loadedMaps.get(mapData.mapName);
        if (instance == null) {
            instance = new Instance(mapData);
            this.loadedMaps.put(mapData.mapName, instance);
        }
        return instance;
    }

    public void clearLoadedMaps() {
        for (Instance instance : this.loadedMaps.values()) {
            this.textureManager.deleteTexture(instance.location);
        }
        this.loadedMaps.clear();
    }

    class Instance {
        private final MapData mapData;
        private final DynamicTexture mapTexture;
        private final ResourceLocation location;
        private final int[] mapTextureData;

        private Instance(MapData mapData) {
            this.mapData = mapData;
            this.mapTexture = new DynamicTexture(128, 128);
            this.mapTextureData = this.mapTexture.getTextureData();
            this.location = MapItemRenderer.this.textureManager.getDynamicTextureLocation("map/" + mapData.mapName, this.mapTexture);
            for (int i = 0; i < this.mapTextureData.length; ++i) {
                this.mapTextureData[i] = 0;
            }
        }

        private void updateMapTexture() {
            for (int i = 0; i < 16384; ++i) {
                \u2603 = this.mapData.colors[i] & 0xFF;
                this.mapTextureData[i] = \u2603 / 4 == 0 ? (i + i / 128 & 1) * 8 + 16 << 24 : MapColor.mapColorArray[\u2603 / 4].getMapColor(\u2603 & 3);
            }
            this.mapTexture.updateDynamicTexture();
        }

        private void render(boolean bl) {
            int n = 0;
            \u2603 = 0;
            Tessellator \u26032 = Tessellator.getInstance();
            WorldRenderer \u26033 = \u26032.getWorldRenderer();
            float \u26034 = 0.0f;
            MapItemRenderer.this.textureManager.bindTexture(this.location);
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(1, 771, 0, 1);
            GlStateManager.disableAlpha();
            \u26033.begin(7, DefaultVertexFormats.POSITION_TEX);
            \u26033.pos((float)(n + 0) + \u26034, (float)(\u2603 + 128) - \u26034, -0.01f).tex(0.0, 1.0).endVertex();
            \u26033.pos((float)(n + 128) - \u26034, (float)(\u2603 + 128) - \u26034, -0.01f).tex(1.0, 1.0).endVertex();
            \u26033.pos((float)(n + 128) - \u26034, (float)(\u2603 + 0) + \u26034, -0.01f).tex(1.0, 0.0).endVertex();
            \u26033.pos((float)(n + 0) + \u26034, (float)(\u2603 + 0) + \u26034, -0.01f).tex(0.0, 0.0).endVertex();
            \u26032.draw();
            GlStateManager.enableAlpha();
            GlStateManager.disableBlend();
            MapItemRenderer.this.textureManager.bindTexture(mapIcons);
            \u2603 = 0;
            for (Vec4b vec4b : this.mapData.mapDecorations.values()) {
                if (bl && vec4b.func_176110_a() != 1) continue;
                GlStateManager.pushMatrix();
                GlStateManager.translate((float)n + (float)vec4b.func_176112_b() / 2.0f + 64.0f, (float)\u2603 + (float)vec4b.func_176113_c() / 2.0f + 64.0f, -0.02f);
                GlStateManager.rotate((float)(vec4b.func_176111_d() * 360) / 16.0f, 0.0f, 0.0f, 1.0f);
                GlStateManager.scale(4.0f, 4.0f, 3.0f);
                GlStateManager.translate(-0.125f, 0.125f, 0.0f);
                byte by = vec4b.func_176110_a();
                float \u26035 = (float)(by % 4 + 0) / 4.0f;
                float \u26036 = (float)(by / 4 + 0) / 4.0f;
                float \u26037 = (float)(by % 4 + 1) / 4.0f;
                float \u26038 = (float)(by / 4 + 1) / 4.0f;
                \u26033.begin(7, DefaultVertexFormats.POSITION_TEX);
                float \u26039 = -0.001f;
                \u26033.pos(-1.0, 1.0, (float)\u2603 * -0.001f).tex(\u26035, \u26036).endVertex();
                \u26033.pos(1.0, 1.0, (float)\u2603 * -0.001f).tex(\u26037, \u26036).endVertex();
                \u26033.pos(1.0, -1.0, (float)\u2603 * -0.001f).tex(\u26037, \u26038).endVertex();
                \u26033.pos(-1.0, -1.0, (float)\u2603 * -0.001f).tex(\u26035, \u26038).endVertex();
                \u26032.draw();
                GlStateManager.popMatrix();
                ++\u2603;
            }
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0f, 0.0f, -0.04f);
            GlStateManager.scale(1.0f, 1.0f, 1.0f);
            GlStateManager.popMatrix();
        }
    }
}

