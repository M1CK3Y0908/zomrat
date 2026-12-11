/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  org.apache.commons.lang3.Validate
 */
package net.minecraft.client.audio;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundList;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

public class SoundListSerializer
implements JsonDeserializer<SoundList> {
    public SoundList deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = JsonUtils.getJsonObject(jsonElement, "entry");
        SoundList \u26032 = new SoundList();
        \u26032.setReplaceExisting(JsonUtils.getBoolean(jsonObject, "replace", false));
        SoundCategory \u26033 = SoundCategory.getCategory(JsonUtils.getString(jsonObject, "category", SoundCategory.MASTER.getCategoryName()));
        \u26032.setSoundCategory(\u26033);
        Validate.notNull((Object)((Object)\u26033), (String)"Invalid category", (Object[])new Object[0]);
        if (jsonObject.has("sounds")) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "sounds");
            for (int i = 0; i < jsonArray.size(); ++i) {
                JsonElement jsonElement2 = jsonArray.get(i);
                SoundList.SoundEntry \u26034 = new SoundList.SoundEntry();
                if (JsonUtils.isString(jsonElement2)) {
                    \u26034.setSoundEntryName(JsonUtils.getString(jsonElement2, "sound"));
                } else {
                    JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonElement2, "sound");
                    \u26034.setSoundEntryName(JsonUtils.getString(jsonObject2, "name"));
                    if (jsonObject2.has("type")) {
                        SoundList.SoundEntry.Type type2 = SoundList.SoundEntry.Type.getType(JsonUtils.getString(jsonObject2, "type"));
                        Validate.notNull((Object)((Object)type2), (String)"Invalid type", (Object[])new Object[0]);
                        \u26034.setSoundEntryType(type2);
                    }
                    if (jsonObject2.has("volume")) {
                        float f = JsonUtils.getFloat(jsonObject2, "volume");
                        Validate.isTrue((f > 0.0f ? 1 : 0) != 0, (String)"Invalid volume", (Object[])new Object[0]);
                        \u26034.setSoundEntryVolume(f);
                    }
                    if (jsonObject2.has("pitch")) {
                        float f = JsonUtils.getFloat(jsonObject2, "pitch");
                        Validate.isTrue((f > 0.0f ? 1 : 0) != 0, (String)"Invalid pitch", (Object[])new Object[0]);
                        \u26034.setSoundEntryPitch(f);
                    }
                    if (jsonObject2.has("weight")) {
                        int n = JsonUtils.getInt(jsonObject2, "weight");
                        Validate.isTrue((n > 0 ? 1 : 0) != 0, (String)"Invalid weight", (Object[])new Object[0]);
                        \u26034.setSoundEntryWeight(n);
                    }
                    if (jsonObject2.has("stream")) {
                        \u26034.setStreaming(JsonUtils.getBoolean(jsonObject2, "stream"));
                    }
                }
                \u26032.getSoundList().add(\u26034);
            }
        }
        return \u26032;
    }

    public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        return this.deserialize(jsonElement, type, jsonDeserializationContext);
    }
}

