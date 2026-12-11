/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonPrimitive
 *  com.google.gson.JsonSerializationContext
 *  com.google.gson.JsonSerializer
 *  com.google.gson.TypeAdapterFactory
 */
package net.minecraft.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.TypeAdapterFactory;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import net.minecraft.util.ChatComponentScore;
import net.minecraft.util.ChatComponentSelector;
import net.minecraft.util.ChatComponentStyle;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumTypeAdapterFactory;
import net.minecraft.util.JsonUtils;

public interface IChatComponent
extends Iterable<IChatComponent> {
    public IChatComponent setChatStyle(ChatStyle var1);

    public ChatStyle getChatStyle();

    public IChatComponent appendText(String var1);

    public IChatComponent appendSibling(IChatComponent var1);

    public String getUnformattedTextForChat();

    public String getUnformattedText();

    public String getFormattedText();

    public List<IChatComponent> getSiblings();

    public IChatComponent createCopy();

    public static class Serializer
    implements JsonDeserializer<IChatComponent>,
    JsonSerializer<IChatComponent> {
        private static final Gson GSON;

        /*
         * WARNING - void declaration
         * Enabled force condition propagation
         * Lifted jumps to return sites
         */
        public IChatComponent deserialize(JsonElement jsonElement2, Type type, JsonDeserializationContext jsonDeserializationContext2) throws JsonParseException {
            void var5_14;
            JsonElement jsonElement2;
            if (jsonElement2.isJsonPrimitive()) {
                return new ChatComponentText(jsonElement2.getAsString());
            }
            if (jsonElement2.isJsonObject()) {
                JsonDeserializationContext jsonDeserializationContext2;
                void var5_12;
                String string;
                JsonObject jsonObject = jsonElement2.getAsJsonObject();
                if (jsonObject.has("text")) {
                    ChatComponentText chatComponentText = new ChatComponentText(jsonObject.get("text").getAsString());
                } else if (jsonObject.has("translate")) {
                    string = jsonObject.get("translate").getAsString();
                    if (jsonObject.has("with")) {
                        JsonArray jsonArray = jsonObject.getAsJsonArray("with");
                        Object[] \u26032 = new Object[jsonArray.size()];
                        for (int i = 0; i < \u26032.length; ++i) {
                            \u26032[i] = this.deserialize(jsonArray.get(i), type, jsonDeserializationContext2);
                            if (!(\u26032[i] instanceof ChatComponentText) || !(\u2603 = (ChatComponentText)\u26032[i]).getChatStyle().isEmpty() || !\u2603.getSiblings().isEmpty()) continue;
                            \u26032[i] = \u2603.getChatComponentText_TextValue();
                        }
                        ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(string, \u26032);
                    } else {
                        ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(string, new Object[0]);
                    }
                } else if (jsonObject.has("score")) {
                    string = jsonObject.getAsJsonObject("score");
                    if (!string.has("name") || !string.has("objective")) throw new JsonParseException("A score component needs a least a name and an objective");
                    ChatComponentScore chatComponentScore = new ChatComponentScore(JsonUtils.getString((JsonObject)string, "name"), JsonUtils.getString((JsonObject)string, "objective"));
                    if (string.has("value")) {
                        chatComponentScore.setValue(JsonUtils.getString((JsonObject)string, "value"));
                    }
                } else {
                    if (!jsonObject.has("selector")) throw new JsonParseException("Don't know how to turn " + jsonElement2.toString() + " into a Component");
                    ChatComponentSelector chatComponentSelector = new ChatComponentSelector(JsonUtils.getString(jsonObject, "selector"));
                }
                if (jsonObject.has("extra")) {
                    string = jsonObject.getAsJsonArray("extra");
                    if (string.size() <= 0) throw new JsonParseException("Unexpected empty array of components");
                    for (int i = 0; i < string.size(); ++i) {
                        var5_12.appendSibling(this.deserialize(string.get(i), type, jsonDeserializationContext2));
                    }
                }
                var5_12.setChatStyle((ChatStyle)jsonDeserializationContext2.deserialize(jsonElement2, ChatStyle.class));
                return var5_12;
            }
            if (!jsonElement2.isJsonArray()) throw new JsonParseException("Don't know how to turn " + jsonElement2.toString() + " into a Component");
            JsonArray \u26033 = jsonElement2.getAsJsonArray();
            Object var5_13 = null;
            for (JsonElement jsonElement3 : \u26033) {
                IChatComponent iChatComponent = this.deserialize(jsonElement3, jsonElement3.getClass(), jsonDeserializationContext2);
                if (var5_14 == null) {
                    IChatComponent iChatComponent2 = iChatComponent;
                    continue;
                }
                var5_14.appendSibling(iChatComponent);
            }
            return var5_14;
        }

        private void serializeChatStyle(ChatStyle chatStyle, JsonObject jsonObject, JsonSerializationContext jsonSerializationContext) {
            JsonElement jsonElement = jsonSerializationContext.serialize((Object)chatStyle);
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject2 = (JsonObject)jsonElement;
                for (Map.Entry entry : jsonObject2.entrySet()) {
                    jsonObject.add((String)entry.getKey(), (JsonElement)entry.getValue());
                }
            }
        }

        public JsonElement serialize(IChatComponent iChatComponent2, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject \u26033;
            ChatComponentStyle chatComponentStyle;
            if (iChatComponent2 instanceof ChatComponentText && iChatComponent2.getChatStyle().isEmpty() && iChatComponent2.getSiblings().isEmpty()) {
                return new JsonPrimitive(((ChatComponentText)iChatComponent2).getChatComponentText_TextValue());
            }
            JsonObject jsonObject = new JsonObject();
            if (!iChatComponent2.getChatStyle().isEmpty()) {
                this.serializeChatStyle(iChatComponent2.getChatStyle(), jsonObject, jsonSerializationContext);
            }
            if (!iChatComponent2.getSiblings().isEmpty()) {
                JsonArray object = new JsonArray();
                for (IChatComponent iChatComponent : iChatComponent2.getSiblings()) {
                    object.add(this.serialize(iChatComponent, iChatComponent.getClass(), jsonSerializationContext));
                }
                jsonObject.add("extra", (JsonElement)object);
            }
            if (iChatComponent2 instanceof ChatComponentText) {
                jsonObject.addProperty("text", ((ChatComponentText)iChatComponent2).getChatComponentText_TextValue());
            } else if (iChatComponent2 instanceof ChatComponentTranslation) {
                chatComponentStyle = (ChatComponentTranslation)iChatComponent2;
                jsonObject.addProperty("translate", ((ChatComponentTranslation)chatComponentStyle).getKey());
                if (((ChatComponentTranslation)chatComponentStyle).getFormatArgs() != null && ((ChatComponentTranslation)chatComponentStyle).getFormatArgs().length > 0) {
                    \u26033 = new JsonArray();
                    for (Object object2 : ((ChatComponentTranslation)chatComponentStyle).getFormatArgs()) {
                        if (object2 instanceof IChatComponent) {
                            \u26033.add(this.serialize((IChatComponent)object2, object2.getClass(), jsonSerializationContext));
                            continue;
                        }
                        \u26033.add((JsonElement)new JsonPrimitive(String.valueOf(object2)));
                    }
                    jsonObject.add("with", (JsonElement)\u26033);
                }
            } else if (iChatComponent2 instanceof ChatComponentScore) {
                chatComponentStyle = (ChatComponentScore)iChatComponent2;
                \u26033 = new JsonObject();
                \u26033.addProperty("name", ((ChatComponentScore)chatComponentStyle).getName());
                \u26033.addProperty("objective", ((ChatComponentScore)chatComponentStyle).getObjective());
                \u26033.addProperty("value", ((ChatComponentScore)chatComponentStyle).getUnformattedTextForChat());
                jsonObject.add("score", (JsonElement)\u26033);
            } else if (iChatComponent2 instanceof ChatComponentSelector) {
                chatComponentStyle = (ChatComponentSelector)iChatComponent2;
                jsonObject.addProperty("selector", ((ChatComponentSelector)chatComponentStyle).getSelector());
            } else {
                throw new IllegalArgumentException("Don't know how to serialize " + iChatComponent2 + " as a Component");
            }
            return jsonObject;
        }

        public static String componentToJson(IChatComponent iChatComponent) {
            return GSON.toJson((Object)iChatComponent);
        }

        public static IChatComponent jsonToComponent(String string) {
            return (IChatComponent)GSON.fromJson(string, IChatComponent.class);
        }

        public /* synthetic */ JsonElement serialize(Object object, Type type, JsonSerializationContext jsonSerializationContext) {
            return this.serialize((IChatComponent)object, type, jsonSerializationContext);
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }

        static {
            GsonBuilder gsonBuilder = new GsonBuilder();
            gsonBuilder.registerTypeHierarchyAdapter(IChatComponent.class, (Object)new Serializer());
            gsonBuilder.registerTypeHierarchyAdapter(ChatStyle.class, (Object)new ChatStyle.Serializer());
            gsonBuilder.registerTypeAdapterFactory((TypeAdapterFactory)new EnumTypeAdapterFactory());
            GSON = gsonBuilder.create();
        }
    }
}

