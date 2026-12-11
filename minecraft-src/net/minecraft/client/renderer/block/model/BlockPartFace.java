/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 */
package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.JsonUtils;

public class BlockPartFace {
    public static final EnumFacing FACING_DEFAULT = null;
    public final EnumFacing cullFace;
    public final int tintIndex;
    public final String texture;
    public final BlockFaceUV blockFaceUV;

    public BlockPartFace(EnumFacing enumFacing, int n, String string, BlockFaceUV blockFaceUV) {
        this.cullFace = enumFacing;
        this.tintIndex = n;
        this.texture = string;
        this.blockFaceUV = blockFaceUV;
    }

    static class Deserializer
    implements JsonDeserializer<BlockPartFace> {
        Deserializer() {
        }

        public BlockPartFace deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            EnumFacing \u26032 = this.parseCullFace(jsonObject);
            int \u26033 = this.parseTintIndex(jsonObject);
            String \u26034 = this.parseTexture(jsonObject);
            BlockFaceUV \u26035 = (BlockFaceUV)jsonDeserializationContext.deserialize((JsonElement)jsonObject, BlockFaceUV.class);
            return new BlockPartFace(\u26032, \u26033, \u26034, \u26035);
        }

        protected int parseTintIndex(JsonObject jsonObject) {
            return JsonUtils.getInt(jsonObject, "tintindex", -1);
        }

        private String parseTexture(JsonObject jsonObject) {
            return JsonUtils.getString(jsonObject, "texture");
        }

        private EnumFacing parseCullFace(JsonObject jsonObject) {
            String string = JsonUtils.getString(jsonObject, "cullface", "");
            return EnumFacing.byName(string);
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }
    }
}

