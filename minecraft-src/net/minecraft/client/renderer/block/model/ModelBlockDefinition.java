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
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;

public class ModelBlockDefinition {
    static final Gson GSON = new GsonBuilder().registerTypeAdapter(ModelBlockDefinition.class, (Object)new Deserializer()).registerTypeAdapter(Variant.class, (Object)new Variant.Deserializer()).create();
    private final Map<String, Variants> mapVariants = Maps.newHashMap();

    public static ModelBlockDefinition parseFromReader(Reader reader) {
        return (ModelBlockDefinition)GSON.fromJson(reader, ModelBlockDefinition.class);
    }

    public ModelBlockDefinition(Collection<Variants> collection) {
        for (Variants variants : collection) {
            this.mapVariants.put(variants.name, variants);
        }
    }

    public ModelBlockDefinition(List<ModelBlockDefinition> list) {
        for (ModelBlockDefinition modelBlockDefinition : list) {
            this.mapVariants.putAll(modelBlockDefinition.mapVariants);
        }
    }

    public Variants getVariants(String string) {
        Variants variants = this.mapVariants.get(string);
        if (variants == null) {
            throw new MissingVariantException();
        }
        return variants;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object instanceof ModelBlockDefinition) {
            ModelBlockDefinition modelBlockDefinition = (ModelBlockDefinition)object;
            return this.mapVariants.equals(modelBlockDefinition.mapVariants);
        }
        return false;
    }

    public int hashCode() {
        return this.mapVariants.hashCode();
    }

    public class MissingVariantException
    extends RuntimeException {
        protected MissingVariantException() {
        }
    }

    public static class Deserializer
    implements JsonDeserializer<ModelBlockDefinition> {
        public ModelBlockDefinition deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            List<Variants> \u26032 = this.parseVariantsList(jsonDeserializationContext, jsonObject);
            return new ModelBlockDefinition((Collection<Variants>)\u26032);
        }

        protected List<Variants> parseVariantsList(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            \u2603 = JsonUtils.getJsonObject(jsonObject, "variants");
            ArrayList arrayList = Lists.newArrayList();
            for (Map.Entry entry : \u2603.entrySet()) {
                arrayList.add(this.parseVariants(jsonDeserializationContext, entry));
            }
            return arrayList;
        }

        protected Variants parseVariants(JsonDeserializationContext jsonDeserializationContext2, Map.Entry<String, JsonElement> entry) {
            String string = entry.getKey();
            ArrayList \u26032 = Lists.newArrayList();
            JsonElement \u26033 = entry.getValue();
            if (\u26033.isJsonArray()) {
                for (JsonElement jsonElement : \u26033.getAsJsonArray()) {
                    \u26032.add((Variant)jsonDeserializationContext2.deserialize(jsonElement, Variant.class));
                }
            } else {
                JsonDeserializationContext jsonDeserializationContext2;
                \u26032.add((Variant)jsonDeserializationContext2.deserialize(\u26033, Variant.class));
            }
            return new Variants(string, \u26032);
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }
    }

    public static class Variant {
        private final ResourceLocation modelLocation;
        private final ModelRotation modelRotation;
        private final boolean uvLock;
        private final int weight;

        public Variant(ResourceLocation resourceLocation, ModelRotation modelRotation, boolean bl, int n) {
            this.modelLocation = resourceLocation;
            this.modelRotation = modelRotation;
            this.uvLock = bl;
            this.weight = n;
        }

        public ResourceLocation getModelLocation() {
            return this.modelLocation;
        }

        public ModelRotation getRotation() {
            return this.modelRotation;
        }

        public boolean isUvLocked() {
            return this.uvLock;
        }

        public int getWeight() {
            return this.weight;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object instanceof Variant) {
                Variant variant = (Variant)object;
                return this.modelLocation.equals(variant.modelLocation) && this.modelRotation == variant.modelRotation && this.uvLock == variant.uvLock;
            }
            return false;
        }

        public int hashCode() {
            int n = this.modelLocation.hashCode();
            n = 31 * n + (this.modelRotation != null ? this.modelRotation.hashCode() : 0);
            n = 31 * n + (this.uvLock ? 1 : 0);
            return n;
        }

        public static class Deserializer
        implements JsonDeserializer<Variant> {
            public Variant deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                String \u26032 = this.parseModel(jsonObject);
                ModelRotation \u26033 = this.parseRotation(jsonObject);
                boolean \u26034 = this.parseUvLock(jsonObject);
                int \u26035 = this.parseWeight(jsonObject);
                return new Variant(this.makeModelLocation(\u26032), \u26033, \u26034, \u26035);
            }

            private ResourceLocation makeModelLocation(String string) {
                ResourceLocation resourceLocation = new ResourceLocation(string);
                resourceLocation = new ResourceLocation(resourceLocation.getResourceDomain(), "block/" + resourceLocation.getResourcePath());
                return resourceLocation;
            }

            private boolean parseUvLock(JsonObject jsonObject) {
                return JsonUtils.getBoolean(jsonObject, "uvlock", false);
            }

            protected ModelRotation parseRotation(JsonObject jsonObject) {
                int n = JsonUtils.getInt(jsonObject, "x", 0);
                ModelRotation \u26032 = ModelRotation.getModelRotation(n, \u2603 = JsonUtils.getInt(jsonObject, "y", 0));
                if (\u26032 == null) {
                    throw new JsonParseException("Invalid BlockModelRotation x: " + n + ", y: " + \u2603);
                }
                return \u26032;
            }

            protected String parseModel(JsonObject jsonObject) {
                return JsonUtils.getString(jsonObject, "model");
            }

            protected int parseWeight(JsonObject jsonObject) {
                return JsonUtils.getInt(jsonObject, "weight", 1);
            }

            public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
                return this.deserialize(jsonElement, type, jsonDeserializationContext);
            }
        }
    }

    public static class Variants {
        private final String name;
        private final List<Variant> listVariants;

        public Variants(String string, List<Variant> list) {
            this.name = string;
            this.listVariants = list;
        }

        public List<Variant> getVariants() {
            return this.listVariants;
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof Variants)) {
                return false;
            }
            Variants variants = (Variants)object;
            if (!this.name.equals(variants.name)) {
                return false;
            }
            return this.listVariants.equals(variants.listVariants);
        }

        public int hashCode() {
            int n = this.name.hashCode();
            n = 31 * n + this.listVariants.hashCode();
            return n;
        }
    }
}

