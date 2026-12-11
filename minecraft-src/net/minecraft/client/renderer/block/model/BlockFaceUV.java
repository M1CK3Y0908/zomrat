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
 */
package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;

public class BlockFaceUV {
    public float[] uvs;
    public final int rotation;

    public BlockFaceUV(float[] fArray, int n) {
        this.uvs = fArray;
        this.rotation = n;
    }

    public float func_178348_a(int n) {
        if (this.uvs == null) {
            throw new NullPointerException("uvs");
        }
        \u2603 = this.func_178347_d(n);
        return \u2603 == 0 || \u2603 == 1 ? this.uvs[0] : this.uvs[2];
    }

    public float func_178346_b(int n) {
        if (this.uvs == null) {
            throw new NullPointerException("uvs");
        }
        \u2603 = this.func_178347_d(n);
        return \u2603 == 0 || \u2603 == 3 ? this.uvs[1] : this.uvs[3];
    }

    private int func_178347_d(int n) {
        return (n + this.rotation / 90) % 4;
    }

    public int func_178345_c(int n) {
        return (n + (4 - this.rotation / 90)) % 4;
    }

    public void setUvs(float[] fArray) {
        if (this.uvs == null) {
            this.uvs = fArray;
        }
    }

    static class Deserializer
    implements JsonDeserializer<BlockFaceUV> {
        Deserializer() {
        }

        public BlockFaceUV deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            float[] \u26032 = this.parseUV(jsonObject);
            int \u26033 = this.parseRotation(jsonObject);
            return new BlockFaceUV(\u26032, \u26033);
        }

        protected int parseRotation(JsonObject jsonObject) {
            int n = JsonUtils.getInt(jsonObject, "rotation", 0);
            if (n < 0 || n % 90 != 0 || n / 90 > 3) {
                throw new JsonParseException("Invalid rotation " + n + " found, only 0/90/180/270 allowed");
            }
            return n;
        }

        private float[] parseUV(JsonObject jsonObject) {
            if (!jsonObject.has("uv")) {
                return null;
            }
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "uv");
            if (jsonArray.size() != 4) {
                throw new JsonParseException("Expected 4 uv values, found: " + jsonArray.size());
            }
            float[] \u26032 = new float[4];
            for (int i = 0; i < \u26032.length; ++i) {
                \u26032[i] = JsonUtils.getFloat(jsonArray.get(i), "uv[" + i + "]");
            }
            return \u26032;
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }
    }
}

