/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  org.lwjgl.util.vector.Vector3f
 */
package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPart;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.util.vector.Vector3f;

public class ItemModelGenerator {
    public static final List<String> LAYERS = Lists.newArrayList((Object[])new String[]{"layer0", "layer1", "layer2", "layer3", "layer4"});

    public ModelBlock makeItemModel(TextureMap textureMap, ModelBlock modelBlock) {
        HashMap hashMap = Maps.newHashMap();
        ArrayList \u26032 = Lists.newArrayList();
        for (int i = 0; i < LAYERS.size() && modelBlock.isTexturePresent(\u2603 = LAYERS.get(i)); ++i) {
            String string = modelBlock.resolveTextureName(\u2603);
            hashMap.put(\u2603, string);
            TextureAtlasSprite \u26033 = textureMap.getAtlasSprite(new ResourceLocation(string).toString());
            \u26032.addAll(this.func_178394_a(i, \u2603, \u26033));
        }
        if (\u26032.isEmpty()) {
            return null;
        }
        hashMap.put("particle", modelBlock.isTexturePresent("particle") ? modelBlock.resolveTextureName("particle") : (String)hashMap.get("layer0"));
        return new ModelBlock(\u26032, (Map<String, String>)hashMap, false, false, modelBlock.getAllTransforms());
    }

    private List<BlockPart> func_178394_a(int n, String string, TextureAtlasSprite textureAtlasSprite) {
        HashMap hashMap = Maps.newHashMap();
        hashMap.put(EnumFacing.SOUTH, new BlockPartFace(null, n, string, new BlockFaceUV(new float[]{0.0f, 0.0f, 16.0f, 16.0f}, 0)));
        hashMap.put(EnumFacing.NORTH, new BlockPartFace(null, n, string, new BlockFaceUV(new float[]{16.0f, 0.0f, 0.0f, 16.0f}, 0)));
        ArrayList \u26032 = Lists.newArrayList();
        \u26032.add(new BlockPart(new Vector3f(0.0f, 0.0f, 7.5f), new Vector3f(16.0f, 16.0f, 8.5f), hashMap, null, true));
        \u26032.addAll(this.func_178397_a(textureAtlasSprite, string, n));
        return \u26032;
    }

    private List<BlockPart> func_178397_a(TextureAtlasSprite textureAtlasSprite, String string, int n) {
        float f = textureAtlasSprite.getIconWidth();
        \u2603 = textureAtlasSprite.getIconHeight();
        ArrayList \u26032 = Lists.newArrayList();
        for (Span span : this.func_178393_a(textureAtlasSprite)) {
            float f2 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = 0.0f;
            \u2603 = span.func_178385_b();
            \u2603 = span.func_178384_c();
            \u2603 = span.func_178381_d();
            SpanFacing \u26033 = span.func_178383_a();
            switch (\u26033) {
                case UP: {
                    f2 = \u2603 = \u2603;
                    \u2603 = \u2603 = \u2603 + 1.0f;
                    \u2603 = \u2603 = \u2603;
                    \u2603 = \u2603 = \u2603;
                    \u2603 = 16.0f / f;
                    \u2603 = 16.0f / (\u2603 - 1.0f);
                    break;
                }
                case DOWN: {
                    \u2603 = \u2603 = \u2603;
                    f2 = \u2603 = \u2603;
                    \u2603 = \u2603 = \u2603 + 1.0f;
                    \u2603 = \u2603 + 1.0f;
                    \u2603 = \u2603 + 1.0f;
                    \u2603 = 16.0f / f;
                    \u2603 = 16.0f / (\u2603 - 1.0f);
                    break;
                }
                case LEFT: {
                    f2 = \u2603 = \u2603;
                    \u2603 = \u2603 = \u2603;
                    \u2603 = \u2603 = \u2603;
                    \u2603 = \u2603 = \u2603 + 1.0f;
                    \u2603 = 16.0f / (f - 1.0f);
                    \u2603 = 16.0f / \u2603;
                    break;
                }
                case RIGHT: {
                    \u2603 = \u2603 = \u2603;
                    f2 = \u2603 + 1.0f;
                    \u2603 = \u2603 + 1.0f;
                    \u2603 = \u2603 = \u2603;
                    \u2603 = \u2603 = \u2603 + 1.0f;
                    \u2603 = 16.0f / (f - 1.0f);
                    \u2603 = 16.0f / \u2603;
                }
            }
            \u2603 = 16.0f / f;
            \u2603 = 16.0f / \u2603;
            f2 *= \u2603;
            \u2603 *= \u2603;
            \u2603 *= \u2603;
            \u2603 *= \u2603;
            \u2603 = 16.0f - \u2603;
            \u2603 = 16.0f - \u2603;
            HashMap \u26034 = Maps.newHashMap();
            \u26034.put(\u26033.getFacing(), new BlockPartFace(null, n, string, new BlockFaceUV(new float[]{\u2603 *= \u2603, \u2603 *= \u2603, \u2603 *= \u2603, \u2603 *= \u2603}, 0)));
            switch (\u26033) {
                case UP: {
                    \u26032.add(new BlockPart(new Vector3f(f2, \u2603, 7.5f), new Vector3f(\u2603, \u2603, 8.5f), \u26034, null, true));
                    break;
                }
                case DOWN: {
                    \u26032.add(new BlockPart(new Vector3f(f2, \u2603, 7.5f), new Vector3f(\u2603, \u2603, 8.5f), \u26034, null, true));
                    break;
                }
                case LEFT: {
                    \u26032.add(new BlockPart(new Vector3f(f2, \u2603, 7.5f), new Vector3f(f2, \u2603, 8.5f), \u26034, null, true));
                    break;
                }
                case RIGHT: {
                    \u26032.add(new BlockPart(new Vector3f(\u2603, \u2603, 7.5f), new Vector3f(\u2603, \u2603, 8.5f), \u26034, null, true));
                }
            }
        }
        return \u26032;
    }

    private List<Span> func_178393_a(TextureAtlasSprite textureAtlasSprite) {
        int n = textureAtlasSprite.getIconWidth();
        \u2603 = textureAtlasSprite.getIconHeight();
        ArrayList \u26032 = Lists.newArrayList();
        for (\u2603 = 0; \u2603 < textureAtlasSprite.getFrameCount(); ++\u2603) {
            int[] nArray = textureAtlasSprite.getFrameTextureData(\u2603)[0];
            for (int i = 0; i < \u2603; ++i) {
                for (\u2603 = 0; \u2603 < n; ++\u2603) {
                    boolean bl = !this.func_178391_a(nArray, \u2603, i, n, \u2603);
                    this.func_178396_a(SpanFacing.UP, \u26032, nArray, \u2603, i, n, \u2603, bl);
                    this.func_178396_a(SpanFacing.DOWN, \u26032, nArray, \u2603, i, n, \u2603, bl);
                    this.func_178396_a(SpanFacing.LEFT, \u26032, nArray, \u2603, i, n, \u2603, bl);
                    this.func_178396_a(SpanFacing.RIGHT, \u26032, nArray, \u2603, i, n, \u2603, bl);
                }
            }
        }
        return \u26032;
    }

    private void func_178396_a(SpanFacing spanFacing, List<Span> list, int[] nArray, int n, int n2, int n3, int n4, boolean bl) {
        boolean bl2 = \u2603 = this.func_178391_a(nArray, n + spanFacing.func_178372_b(), n2 + spanFacing.func_178371_c(), n3, n4) && bl;
        if (\u2603) {
            this.func_178395_a(list, spanFacing, n, n2);
        }
    }

    private void func_178395_a(List<Span> list, SpanFacing spanFacing, int n, int n2) {
        Span span = null;
        for (Span span2 : list) {
            if (span2.func_178383_a() != spanFacing) continue;
            int n3 = \u2603 = spanFacing.func_178369_d() ? n2 : n;
            if (span2.func_178381_d() != \u2603) continue;
            span = span2;
            break;
        }
        int \u26032 = spanFacing.func_178369_d() ? n2 : n;
        int n4 = \u2603 = spanFacing.func_178369_d() ? n : n2;
        if (span == null) {
            list.add(new Span(spanFacing, \u2603, \u26032));
        } else {
            span.func_178382_a(\u2603);
        }
    }

    private boolean func_178391_a(int[] nArray, int n, int n2, int n3, int n4) {
        if (n < 0 || n2 < 0 || n >= n3 || n2 >= n4) {
            return true;
        }
        return (nArray[n2 * n3 + n] >> 24 & 0xFF) == 0;
    }

    static class Span {
        private final SpanFacing spanFacing;
        private int field_178387_b;
        private int field_178388_c;
        private final int field_178386_d;

        public Span(SpanFacing spanFacing, int n, int n2) {
            this.spanFacing = spanFacing;
            this.field_178387_b = n;
            this.field_178388_c = n;
            this.field_178386_d = n2;
        }

        public void func_178382_a(int n) {
            if (n < this.field_178387_b) {
                this.field_178387_b = n;
            } else if (n > this.field_178388_c) {
                this.field_178388_c = n;
            }
        }

        public SpanFacing func_178383_a() {
            return this.spanFacing;
        }

        public int func_178385_b() {
            return this.field_178387_b;
        }

        public int func_178384_c() {
            return this.field_178388_c;
        }

        public int func_178381_d() {
            return this.field_178386_d;
        }
    }

    static enum SpanFacing {
        UP(EnumFacing.UP, 0, -1),
        DOWN(EnumFacing.DOWN, 0, 1),
        LEFT(EnumFacing.EAST, -1, 0),
        RIGHT(EnumFacing.WEST, 1, 0);

        private final EnumFacing facing;
        private final int field_178373_f;
        private final int field_178374_g;

        private SpanFacing(EnumFacing enumFacing, int n2, int n3) {
            this.facing = enumFacing;
            this.field_178373_f = n2;
            this.field_178374_g = n3;
        }

        public EnumFacing getFacing() {
            return this.facing;
        }

        public int func_178372_b() {
            return this.field_178373_f;
        }

        public int func_178371_c() {
            return this.field_178374_g;
        }

        private boolean func_178369_d() {
            return this == DOWN || this == UP;
        }
    }
}

