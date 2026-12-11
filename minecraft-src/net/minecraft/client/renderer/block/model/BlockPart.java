/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  org.lwjgl.util.vector.Vector3f
 */
package net.minecraft.client.renderer.block.model;

import com.google.common.collect.Maps;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.BlockPartRotation;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.MathHelper;
import org.lwjgl.util.vector.Vector3f;

public class BlockPart {
    public final Vector3f positionFrom;
    public final Vector3f positionTo;
    public final Map<EnumFacing, BlockPartFace> mapFaces;
    public final BlockPartRotation partRotation;
    public final boolean shade;

    public BlockPart(Vector3f vector3f, Vector3f vector3f2, Map<EnumFacing, BlockPartFace> map, BlockPartRotation blockPartRotation, boolean bl) {
        this.positionFrom = vector3f;
        this.positionTo = vector3f2;
        this.mapFaces = map;
        this.partRotation = blockPartRotation;
        this.shade = bl;
        this.setDefaultUvs();
    }

    private void setDefaultUvs() {
        for (Map.Entry<EnumFacing, BlockPartFace> entry : this.mapFaces.entrySet()) {
            float[] fArray = this.getFaceUvs(entry.getKey());
            entry.getValue().blockFaceUV.setUvs(fArray);
        }
    }

    private float[] getFaceUvs(EnumFacing enumFacing) {
        float[] fArray;
        switch (enumFacing) {
            case DOWN: 
            case UP: {
                fArray = new float[]{this.positionFrom.x, this.positionFrom.z, this.positionTo.x, this.positionTo.z};
                break;
            }
            case NORTH: 
            case SOUTH: {
                fArray = new float[]{this.positionFrom.x, 16.0f - this.positionTo.y, this.positionTo.x, 16.0f - this.positionFrom.y};
                break;
            }
            case WEST: 
            case EAST: {
                fArray = new float[]{this.positionFrom.z, 16.0f - this.positionTo.y, this.positionTo.z, 16.0f - this.positionFrom.y};
                break;
            }
            default: {
                throw new NullPointerException();
            }
        }
        return fArray;
    }

    static class Deserializer
    implements JsonDeserializer<BlockPart> {
        Deserializer() {
        }

        public BlockPart deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            Vector3f \u26032 = this.parsePositionFrom(jsonObject);
            Vector3f \u26033 = this.parsePositionTo(jsonObject);
            BlockPartRotation \u26034 = this.parseRotation(jsonObject);
            Map<EnumFacing, BlockPartFace> \u26035 = this.parseFacesCheck(jsonDeserializationContext, jsonObject);
            if (jsonObject.has("shade") && !JsonUtils.isBoolean(jsonObject, "shade")) {
                throw new JsonParseException("Expected shade to be a Boolean");
            }
            boolean \u26036 = JsonUtils.getBoolean(jsonObject, "shade", true);
            return new BlockPart(\u26032, \u26033, \u26035, \u26034, \u26036);
        }

        private BlockPartRotation parseRotation(JsonObject jsonObject) {
            BlockPartRotation \u26036 = null;
            if (jsonObject.has("rotation")) {
                JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "rotation");
                Vector3f \u26032 = this.parsePosition(jsonObject2, "origin");
                \u26032.scale(0.0625f);
                EnumFacing.Axis \u26033 = this.parseAxis(jsonObject2);
                float \u26034 = this.parseAngle(jsonObject2);
                boolean \u26035 = JsonUtils.getBoolean(jsonObject2, "rescale", false);
                \u26036 = new BlockPartRotation(\u26032, \u26033, \u26034, \u26035);
            }
            return \u26036;
        }

        private float parseAngle(JsonObject jsonObject) {
            float f = JsonUtils.getFloat(jsonObject, "angle");
            if (f != 0.0f && MathHelper.abs(f) != 22.5f && MathHelper.abs(f) != 45.0f) {
                throw new JsonParseException("Invalid rotation " + f + " found, only -45/-22.5/0/22.5/45 allowed");
            }
            return f;
        }

        private EnumFacing.Axis parseAxis(JsonObject jsonObject) {
            String string = JsonUtils.getString(jsonObject, "axis");
            EnumFacing.Axis \u26032 = EnumFacing.Axis.byName(string.toLowerCase());
            if (\u26032 == null) {
                throw new JsonParseException("Invalid rotation axis: " + string);
            }
            return \u26032;
        }

        private Map<EnumFacing, BlockPartFace> parseFacesCheck(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            Map<EnumFacing, BlockPartFace> map = this.parseFaces(jsonDeserializationContext, jsonObject);
            if (map.isEmpty()) {
                throw new JsonParseException("Expected between 1 and 6 unique faces, got 0");
            }
            return map;
        }

        private Map<EnumFacing, BlockPartFace> parseFaces(JsonDeserializationContext jsonDeserializationContext, JsonObject jsonObject) {
            EnumMap enumMap = Maps.newEnumMap(EnumFacing.class);
            JsonObject \u26032 = JsonUtils.getJsonObject(jsonObject, "faces");
            for (Map.Entry entry : \u26032.entrySet()) {
                EnumFacing enumFacing = this.parseEnumFacing((String)entry.getKey());
                enumMap.put(enumFacing, (BlockPartFace)jsonDeserializationContext.deserialize((JsonElement)entry.getValue(), BlockPartFace.class));
            }
            return enumMap;
        }

        private EnumFacing parseEnumFacing(String string) {
            EnumFacing enumFacing = EnumFacing.byName(string);
            if (enumFacing == null) {
                throw new JsonParseException("Unknown facing: " + string);
            }
            return enumFacing;
        }

        private Vector3f parsePositionTo(JsonObject jsonObject) {
            Vector3f vector3f = this.parsePosition(jsonObject, "to");
            if (vector3f.x < -16.0f || vector3f.y < -16.0f || vector3f.z < -16.0f || vector3f.x > 32.0f || vector3f.y > 32.0f || vector3f.z > 32.0f) {
                throw new JsonParseException("'to' specifier exceeds the allowed boundaries: " + vector3f);
            }
            return vector3f;
        }

        private Vector3f parsePositionFrom(JsonObject jsonObject) {
            Vector3f vector3f = this.parsePosition(jsonObject, "from");
            if (vector3f.x < -16.0f || vector3f.y < -16.0f || vector3f.z < -16.0f || vector3f.x > 32.0f || vector3f.y > 32.0f || vector3f.z > 32.0f) {
                throw new JsonParseException("'from' specifier exceeds the allowed boundaries: " + vector3f);
            }
            return vector3f;
        }

        private Vector3f parsePosition(JsonObject jsonObject, String string) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, string);
            if (jsonArray.size() != 3) {
                throw new JsonParseException("Expected 3 " + string + " values, found: " + jsonArray.size());
            }
            float[] \u26032 = new float[3];
            for (int i = 0; i < \u26032.length; ++i) {
                \u26032[i] = JsonUtils.getFloat(jsonArray.get(i), string + "[" + i + "]");
            }
            return new Vector3f(\u26032[0], \u26032[1], \u26032[2]);
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }
    }
}

