/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.Reader;
import java.io.StringReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPart;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemTransformVec3f;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModelBlock {
    private static final Logger LOGGER = LogManager.getLogger();
    static final Gson SERIALIZER = new GsonBuilder().registerTypeAdapter(ModelBlock.class, (Object)new Deserializer()).registerTypeAdapter(BlockPart.class, (Object)new BlockPart.Deserializer()).registerTypeAdapter(BlockPartFace.class, (Object)new BlockPartFace.Deserializer()).registerTypeAdapter(BlockFaceUV.class, (Object)new BlockFaceUV.Deserializer()).registerTypeAdapter(ItemTransformVec3f.class, (Object)new ItemTransformVec3f.Deserializer()).registerTypeAdapter(ItemCameraTransforms.class, (Object)new ItemCameraTransforms.Deserializer()).create();
    private final List<BlockPart> elements;
    private final boolean gui3d;
    private final boolean ambientOcclusion;
    private ItemCameraTransforms cameraTransforms;
    public String name = "";
    protected final Map<String, String> textures;
    protected ModelBlock parent;
    protected ResourceLocation parentLocation;

    public static ModelBlock deserialize(Reader reader) {
        return (ModelBlock)SERIALIZER.fromJson(reader, ModelBlock.class);
    }

    public static ModelBlock deserialize(String string) {
        return ModelBlock.deserialize(new StringReader(string));
    }

    protected ModelBlock(List<BlockPart> list, Map<String, String> map, boolean bl, boolean bl2, ItemCameraTransforms itemCameraTransforms) {
        this(null, list, map, bl, bl2, itemCameraTransforms);
    }

    protected ModelBlock(ResourceLocation resourceLocation, Map<String, String> map, boolean bl, boolean bl2, ItemCameraTransforms itemCameraTransforms) {
        this(resourceLocation, Collections.emptyList(), map, bl, bl2, itemCameraTransforms);
    }

    private ModelBlock(ResourceLocation resourceLocation, List<BlockPart> list, Map<String, String> map, boolean bl, boolean bl2, ItemCameraTransforms itemCameraTransforms) {
        this.elements = list;
        this.ambientOcclusion = bl;
        this.gui3d = bl2;
        this.textures = map;
        this.parentLocation = resourceLocation;
        this.cameraTransforms = itemCameraTransforms;
    }

    public List<BlockPart> getElements() {
        if (this.hasParent()) {
            return this.parent.getElements();
        }
        return this.elements;
    }

    private boolean hasParent() {
        return this.parent != null;
    }

    public boolean isAmbientOcclusion() {
        if (this.hasParent()) {
            return this.parent.isAmbientOcclusion();
        }
        return this.ambientOcclusion;
    }

    public boolean isGui3d() {
        return this.gui3d;
    }

    public boolean isResolved() {
        return this.parentLocation == null || this.parent != null && this.parent.isResolved();
    }

    public void getParentFromMap(Map<ResourceLocation, ModelBlock> map) {
        if (this.parentLocation != null) {
            this.parent = map.get(this.parentLocation);
        }
    }

    public boolean isTexturePresent(String string) {
        return !"missingno".equals(this.resolveTextureName(string));
    }

    public String resolveTextureName(String string) {
        if (!this.startsWithHash(string)) {
            string = '#' + string;
        }
        return this.resolveTextureName(string, new Bookkeep(this));
    }

    private String resolveTextureName(String string2, Bookkeep bookkeep) {
        String string2;
        if (this.startsWithHash(string2)) {
            if (this == bookkeep.modelExt) {
                LOGGER.warn("Unable to resolve texture due to upward reference: " + string2 + " in " + this.name);
                return "missingno";
            }
            String string3 = this.textures.get(string2.substring(1));
            if (string3 == null && this.hasParent()) {
                string3 = this.parent.resolveTextureName(string2, bookkeep);
            }
            bookkeep.modelExt = this;
            if (string3 != null && this.startsWithHash(string3)) {
                string3 = bookkeep.model.resolveTextureName(string3, bookkeep);
            }
            if (string3 == null || this.startsWithHash(string3)) {
                return "missingno";
            }
            return string3;
        }
        return string2;
    }

    private boolean startsWithHash(String string) {
        return string.charAt(0) == '#';
    }

    public ResourceLocation getParentLocation() {
        return this.parentLocation;
    }

    public ModelBlock getRootModel() {
        return this.hasParent() ? this.parent.getRootModel() : this;
    }

    public ItemCameraTransforms getAllTransforms() {
        ItemTransformVec3f itemTransformVec3f = this.getTransform(ItemCameraTransforms.TransformType.THIRD_PERSON);
        \u2603 = this.getTransform(ItemCameraTransforms.TransformType.FIRST_PERSON);
        \u2603 = this.getTransform(ItemCameraTransforms.TransformType.HEAD);
        \u2603 = this.getTransform(ItemCameraTransforms.TransformType.GUI);
        \u2603 = this.getTransform(ItemCameraTransforms.TransformType.GROUND);
        \u2603 = this.getTransform(ItemCameraTransforms.TransformType.FIXED);
        return new ItemCameraTransforms(itemTransformVec3f, \u2603, \u2603, \u2603, \u2603, \u2603);
    }

    private ItemTransformVec3f getTransform(ItemCameraTransforms.TransformType transformType) {
        if (this.parent != null && !this.cameraTransforms.func_181687_c(transformType)) {
            return this.parent.getTransform(transformType);
        }
        return this.cameraTransforms.getTransform(transformType);
    }

    public static void checkModelHierarchy(Map<ResourceLocation, ModelBlock> map) {
        for (ModelBlock modelBlock : map.values()) {
            try {
                \u2603 = modelBlock.parent;
                \u2603 = \u2603.parent;
                while (\u2603 != \u2603) {
                    \u2603 = \u2603.parent;
                    \u2603 = \u2603.parent.parent;
                }
                throw new LoopException();
            }
            catch (NullPointerException nullPointerException) {
            }
        }
    }

    public static class LoopException
    extends RuntimeException {
    }

    public static class Deserializer
    implements JsonDeserializer<ModelBlock> {
        public ModelBlock deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            List<BlockPart> \u26032 = this.getModelElements(jsonDeserializationContext, jsonObject);
            String \u26033 = this.getParent(jsonObject);
            boolean \u26034 = StringUtils.isEmpty((CharSequence)\u26033);
            boolean \u26035 = \u26032.isEmpty();
            if (\u26035 && \u26034) {
                throw new JsonParseException("BlockModel requires either elements or parent, found neither");
            }
            if (!\u26034 && !\u26035) {
                throw new JsonParseException("BlockModel requires either elements or parent, found both");
            }
            Map<String, String> \u26036 = this.getTextures(jsonObject);
            boolean \u26037 = this.getAmbientOcclusionEnabled(jsonObject);
            ItemCameraTransforms \u26038 = ItemCameraTransforms.DEFAULT;
            if (jsonObject.has("display")) {
                \u2603 = JsonUtils.getJsonObject(jsonObject, "display");
                \u26038 = (ItemCameraTransforms)jsonDeserializationContext.deserialize((JsonElement)\u2603, ItemCameraTransforms.class);
            }
            if (\u26035) {
                return new ModelBlock(new ResourceLocation(\u26033), \u26036, \u26037, true, \u26038);
            }
            return new ModelBlock(\u26032, \u26036, \u26037, true, \u26038);
        }

        private Map<String, String> getTextures(JsonObject jsonObject) {
            HashMap hashMap = Maps.newHashMap();
            if (jsonObject.has("textures")) {
                JsonObject jsonObject2 = jsonObject.getAsJsonObject("textures");
                for (Map.Entry entry : jsonObject2.entrySet()) {
                    hashMap.put(entry.getKey(), ((JsonElement)entry.getValue()).getAsString());
                }
            }
            return hashMap;
        }

        private String getParent(JsonObject jsonObject) {
            return JsonUtils.getString(jsonObject, "parent", "");
        }

        protected boolean getAmbientOcclusionEnabled(JsonObject jsonObject) {
            return JsonUtils.getBoolean(jsonObject, "ambientocclusion", true);
        }

        protected List<BlockPart> getModelElements(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            ArrayList arrayList = Lists.newArrayList();
            if (jsonObject.has("elements")) {
                for (JsonElement jsonElement : JsonUtils.getJsonArray(jsonObject, "elements")) {
                    arrayList.add((BlockPart)jsonDeserializationContext.deserialize(jsonElement, BlockPart.class));
                }
            }
            return arrayList;
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }
    }

    static final class Bookkeep {
        public final ModelBlock model;
        public ModelBlock modelExt;

        private Bookkeep(ModelBlock modelBlock) {
            this.model = modelBlock;
        }
    }
}

