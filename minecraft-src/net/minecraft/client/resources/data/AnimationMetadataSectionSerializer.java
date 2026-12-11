/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonPrimitive
 *  com.google.gson.JsonSerializationContext
 *  com.google.gson.JsonSerializer
 *  org.apache.commons.lang3.Validate
 */
package net.minecraft.client.resources.data;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import net.minecraft.client.resources.data.AnimationFrame;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.BaseMetadataSectionSerializer;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

public class AnimationMetadataSectionSerializer
extends BaseMetadataSectionSerializer<AnimationMetadataSection>
implements JsonSerializer<AnimationMetadataSection> {
    public AnimationMetadataSection deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        ArrayList arrayList = Lists.newArrayList();
        JsonObject \u26032 = JsonUtils.getJsonObject(jsonElement, "metadata section");
        int \u26033 = JsonUtils.getInt(\u26032, "frametime", 1);
        if (\u26033 != 1) {
            Validate.inclusiveBetween((long)1L, (long)Integer.MAX_VALUE, (long)\u26033, (String)"Invalid default frame time");
        }
        if (\u26032.has("frames")) {
            try {
                JsonArray jsonArray = JsonUtils.getJsonArray(\u26032, "frames");
                for (int i = 0; i < jsonArray.size(); ++i) {
                    JsonElement jsonElement2 = jsonArray.get(i);
                    AnimationFrame \u26034 = this.parseAnimationFrame(i, jsonElement2);
                    if (\u26034 == null) continue;
                    arrayList.add(\u26034);
                }
            }
            catch (ClassCastException classCastException) {
                throw new JsonParseException("Invalid animation->frames: expected array, was " + \u26032.get("frames"), (Throwable)classCastException);
            }
        }
        int n = JsonUtils.getInt(\u26032, "width", -1);
        i = JsonUtils.getInt(\u26032, "height", -1);
        if (n != -1) {
            Validate.inclusiveBetween((long)1L, (long)Integer.MAX_VALUE, (long)n, (String)"Invalid width");
        }
        if (i != -1) {
            Validate.inclusiveBetween((long)1L, (long)Integer.MAX_VALUE, (long)i, (String)"Invalid height");
        }
        boolean \u26035 = JsonUtils.getBoolean(\u26032, "interpolate", false);
        return new AnimationMetadataSection(arrayList, n, i, \u26033, \u26035);
    }

    private AnimationFrame parseAnimationFrame(int n, JsonElement jsonElement) {
        if (jsonElement.isJsonPrimitive()) {
            return new AnimationFrame(JsonUtils.getInt(jsonElement, "frames[" + n + "]"));
        }
        if (jsonElement.isJsonObject()) {
            JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "frames[" + n + "]");
            int \u26032 = JsonUtils.getInt(jsonObject, "time", -1);
            if (jsonObject.has("time")) {
                Validate.inclusiveBetween((long)1L, (long)Integer.MAX_VALUE, (long)\u26032, (String)"Invalid frame time");
            }
            int \u26033 = JsonUtils.getInt(jsonObject, "index");
            Validate.inclusiveBetween((long)0L, (long)Integer.MAX_VALUE, (long)\u26033, (String)"Invalid frame index");
            return new AnimationFrame(\u26033, \u26032);
        }
        return null;
    }

    public JsonElement serialize(AnimationMetadataSection animationMetadataSection, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("frametime", (Number)animationMetadataSection.getFrameTime());
        if (animationMetadataSection.getFrameWidth() != -1) {
            jsonObject.addProperty("width", (Number)animationMetadataSection.getFrameWidth());
        }
        if (animationMetadataSection.getFrameHeight() != -1) {
            jsonObject.addProperty("height", (Number)animationMetadataSection.getFrameHeight());
        }
        if (animationMetadataSection.getFrameCount() > 0) {
            JsonArray jsonArray = new JsonArray();
            for (int i = 0; i < animationMetadataSection.getFrameCount(); ++i) {
                if (animationMetadataSection.frameHasTime(i)) {
                    JsonObject jsonObject2 = new JsonObject();
                    jsonObject2.addProperty("index", (Number)animationMetadataSection.getFrameIndex(i));
                    jsonObject2.addProperty("time", (Number)animationMetadataSection.getFrameTimeSingle(i));
                    jsonArray.add((JsonElement)jsonObject2);
                    continue;
                }
                jsonArray.add((JsonElement)new JsonPrimitive((Number)animationMetadataSection.getFrameIndex(i)));
            }
            jsonObject.add("frames", (JsonElement)jsonArray);
        }
        return jsonObject;
    }

    @Override
    public String getSectionName() {
        return "animation";
    }

    public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        return this.deserialize(jsonElement, type, jsonDeserializationContext);
    }

    public /* synthetic */ JsonElement serialize(Object object, Type type, JsonSerializationContext jsonSerializationContext) {
        return this.serialize((AnimationMetadataSection)object, type, jsonSerializationContext);
    }
}

