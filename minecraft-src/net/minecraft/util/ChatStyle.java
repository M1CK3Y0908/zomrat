/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonPrimitive
 *  com.google.gson.JsonSerializationContext
 *  com.google.gson.JsonSerializer
 */
package net.minecraft.util;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class ChatStyle {
    private ChatStyle parentStyle;
    private EnumChatFormatting color;
    private Boolean bold;
    private Boolean italic;
    private Boolean underlined;
    private Boolean strikethrough;
    private Boolean obfuscated;
    private ClickEvent chatClickEvent;
    private HoverEvent chatHoverEvent;
    private String insertion;
    private static final ChatStyle rootStyle = new ChatStyle(){

        @Override
        public EnumChatFormatting getColor() {
            return null;
        }

        @Override
        public boolean getBold() {
            return false;
        }

        @Override
        public boolean getItalic() {
            return false;
        }

        @Override
        public boolean getStrikethrough() {
            return false;
        }

        @Override
        public boolean getUnderlined() {
            return false;
        }

        @Override
        public boolean getObfuscated() {
            return false;
        }

        @Override
        public ClickEvent getChatClickEvent() {
            return null;
        }

        @Override
        public HoverEvent getChatHoverEvent() {
            return null;
        }

        @Override
        public String getInsertion() {
            return null;
        }

        @Override
        public ChatStyle setColor(EnumChatFormatting enumChatFormatting) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setBold(Boolean bl) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setItalic(Boolean bl) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setStrikethrough(Boolean bl) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setUnderlined(Boolean bl) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setObfuscated(Boolean bl) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setChatClickEvent(ClickEvent clickEvent) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setChatHoverEvent(HoverEvent hoverEvent) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ChatStyle setParentStyle(ChatStyle chatStyle) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            return "Style.ROOT";
        }

        @Override
        public ChatStyle createShallowCopy() {
            return this;
        }

        @Override
        public ChatStyle createDeepCopy() {
            return this;
        }

        @Override
        public String getFormattingCode() {
            return "";
        }
    };

    public EnumChatFormatting getColor() {
        return this.color == null ? this.getParent().getColor() : this.color;
    }

    public boolean getBold() {
        return this.bold == null ? this.getParent().getBold() : this.bold.booleanValue();
    }

    public boolean getItalic() {
        return this.italic == null ? this.getParent().getItalic() : this.italic.booleanValue();
    }

    public boolean getStrikethrough() {
        return this.strikethrough == null ? this.getParent().getStrikethrough() : this.strikethrough.booleanValue();
    }

    public boolean getUnderlined() {
        return this.underlined == null ? this.getParent().getUnderlined() : this.underlined.booleanValue();
    }

    public boolean getObfuscated() {
        return this.obfuscated == null ? this.getParent().getObfuscated() : this.obfuscated.booleanValue();
    }

    public boolean isEmpty() {
        return this.bold == null && this.italic == null && this.strikethrough == null && this.underlined == null && this.obfuscated == null && this.color == null && this.chatClickEvent == null && this.chatHoverEvent == null;
    }

    public ClickEvent getChatClickEvent() {
        return this.chatClickEvent == null ? this.getParent().getChatClickEvent() : this.chatClickEvent;
    }

    public HoverEvent getChatHoverEvent() {
        return this.chatHoverEvent == null ? this.getParent().getChatHoverEvent() : this.chatHoverEvent;
    }

    public String getInsertion() {
        return this.insertion == null ? this.getParent().getInsertion() : this.insertion;
    }

    public ChatStyle setColor(EnumChatFormatting enumChatFormatting) {
        this.color = enumChatFormatting;
        return this;
    }

    public ChatStyle setBold(Boolean bl) {
        this.bold = bl;
        return this;
    }

    public ChatStyle setItalic(Boolean bl) {
        this.italic = bl;
        return this;
    }

    public ChatStyle setStrikethrough(Boolean bl) {
        this.strikethrough = bl;
        return this;
    }

    public ChatStyle setUnderlined(Boolean bl) {
        this.underlined = bl;
        return this;
    }

    public ChatStyle setObfuscated(Boolean bl) {
        this.obfuscated = bl;
        return this;
    }

    public ChatStyle setChatClickEvent(ClickEvent clickEvent) {
        this.chatClickEvent = clickEvent;
        return this;
    }

    public ChatStyle setChatHoverEvent(HoverEvent hoverEvent) {
        this.chatHoverEvent = hoverEvent;
        return this;
    }

    public ChatStyle setInsertion(String string) {
        this.insertion = string;
        return this;
    }

    public ChatStyle setParentStyle(ChatStyle chatStyle) {
        this.parentStyle = chatStyle;
        return this;
    }

    public String getFormattingCode() {
        if (this.isEmpty()) {
            if (this.parentStyle != null) {
                return this.parentStyle.getFormattingCode();
            }
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder();
        if (this.getColor() != null) {
            stringBuilder.append((Object)this.getColor());
        }
        if (this.getBold()) {
            stringBuilder.append((Object)EnumChatFormatting.BOLD);
        }
        if (this.getItalic()) {
            stringBuilder.append((Object)EnumChatFormatting.ITALIC);
        }
        if (this.getUnderlined()) {
            stringBuilder.append((Object)EnumChatFormatting.UNDERLINE);
        }
        if (this.getObfuscated()) {
            stringBuilder.append((Object)EnumChatFormatting.OBFUSCATED);
        }
        if (this.getStrikethrough()) {
            stringBuilder.append((Object)EnumChatFormatting.STRIKETHROUGH);
        }
        return stringBuilder.toString();
    }

    private ChatStyle getParent() {
        return this.parentStyle == null ? rootStyle : this.parentStyle;
    }

    public String toString() {
        return "Style{hasParent=" + (this.parentStyle != null) + ", color=" + (Object)((Object)this.color) + ", bold=" + this.bold + ", italic=" + this.italic + ", underlined=" + this.underlined + ", obfuscated=" + this.obfuscated + ", clickEvent=" + this.getChatClickEvent() + ", hoverEvent=" + this.getChatHoverEvent() + ", insertion=" + this.getInsertion() + '}';
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object instanceof ChatStyle) {
            ChatStyle chatStyle = (ChatStyle)object;
            return this.getBold() == chatStyle.getBold() && this.getColor() == chatStyle.getColor() && this.getItalic() == chatStyle.getItalic() && this.getObfuscated() == chatStyle.getObfuscated() && this.getStrikethrough() == chatStyle.getStrikethrough() && this.getUnderlined() == chatStyle.getUnderlined() && (this.getChatClickEvent() != null ? this.getChatClickEvent().equals(chatStyle.getChatClickEvent()) : chatStyle.getChatClickEvent() == null) && (this.getChatHoverEvent() != null ? this.getChatHoverEvent().equals(chatStyle.getChatHoverEvent()) : chatStyle.getChatHoverEvent() == null) && (this.getInsertion() != null ? this.getInsertion().equals(chatStyle.getInsertion()) : chatStyle.getInsertion() == null);
        }
        return false;
    }

    public int hashCode() {
        int n = this.color.hashCode();
        n = 31 * n + this.bold.hashCode();
        n = 31 * n + this.italic.hashCode();
        n = 31 * n + this.underlined.hashCode();
        n = 31 * n + this.strikethrough.hashCode();
        n = 31 * n + this.obfuscated.hashCode();
        n = 31 * n + this.chatClickEvent.hashCode();
        n = 31 * n + this.chatHoverEvent.hashCode();
        n = 31 * n + this.insertion.hashCode();
        return n;
    }

    public ChatStyle createShallowCopy() {
        ChatStyle chatStyle = new ChatStyle();
        chatStyle.bold = this.bold;
        chatStyle.italic = this.italic;
        chatStyle.strikethrough = this.strikethrough;
        chatStyle.underlined = this.underlined;
        chatStyle.obfuscated = this.obfuscated;
        chatStyle.color = this.color;
        chatStyle.chatClickEvent = this.chatClickEvent;
        chatStyle.chatHoverEvent = this.chatHoverEvent;
        chatStyle.parentStyle = this.parentStyle;
        chatStyle.insertion = this.insertion;
        return chatStyle;
    }

    public ChatStyle createDeepCopy() {
        ChatStyle chatStyle = new ChatStyle();
        chatStyle.setBold(this.getBold());
        chatStyle.setItalic(this.getItalic());
        chatStyle.setStrikethrough(this.getStrikethrough());
        chatStyle.setUnderlined(this.getUnderlined());
        chatStyle.setObfuscated(this.getObfuscated());
        chatStyle.setColor(this.getColor());
        chatStyle.setChatClickEvent(this.getChatClickEvent());
        chatStyle.setChatHoverEvent(this.getChatHoverEvent());
        chatStyle.setInsertion(this.getInsertion());
        return chatStyle;
    }

    public static class Serializer
    implements JsonDeserializer<ChatStyle>,
    JsonSerializer<ChatStyle> {
        public ChatStyle deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (jsonElement.isJsonObject()) {
                Object \u26034;
                ClickEvent.Action \u26033;
                ChatStyle chatStyle = new ChatStyle();
                JsonObject \u26032 = jsonElement.getAsJsonObject();
                if (\u26032 == null) {
                    return null;
                }
                if (\u26032.has("bold")) {
                    chatStyle.bold = \u26032.get("bold").getAsBoolean();
                }
                if (\u26032.has("italic")) {
                    chatStyle.italic = \u26032.get("italic").getAsBoolean();
                }
                if (\u26032.has("underlined")) {
                    chatStyle.underlined = \u26032.get("underlined").getAsBoolean();
                }
                if (\u26032.has("strikethrough")) {
                    chatStyle.strikethrough = \u26032.get("strikethrough").getAsBoolean();
                }
                if (\u26032.has("obfuscated")) {
                    chatStyle.obfuscated = \u26032.get("obfuscated").getAsBoolean();
                }
                if (\u26032.has("color")) {
                    chatStyle.color = (EnumChatFormatting)((Object)jsonDeserializationContext.deserialize(\u26032.get("color"), EnumChatFormatting.class));
                }
                if (\u26032.has("insertion")) {
                    chatStyle.insertion = \u26032.get("insertion").getAsString();
                }
                if (\u26032.has("clickEvent") && (\u2603 = \u26032.getAsJsonObject("clickEvent")) != null) {
                    JsonPrimitive jsonPrimitive = \u2603.getAsJsonPrimitive("action");
                    \u26033 = jsonPrimitive == null ? null : ClickEvent.Action.getValueByCanonicalName(jsonPrimitive.getAsString());
                    \u26034 = \u2603.getAsJsonPrimitive("value");
                    String string = \u2603 = \u26034 == null ? null : \u26034.getAsString();
                    if (\u26033 != null && \u2603 != null && \u26033.shouldAllowInChat()) {
                        chatStyle.chatClickEvent = new ClickEvent(\u26033, \u2603);
                    }
                }
                if (\u26032.has("hoverEvent") && (\u2603 = \u26032.getAsJsonObject("hoverEvent")) != null) {
                    jsonPrimitive = \u2603.getAsJsonPrimitive("action");
                    \u26033 = jsonPrimitive == null ? null : HoverEvent.Action.getValueByCanonicalName(jsonPrimitive.getAsString());
                    \u26034 = (IChatComponent)jsonDeserializationContext.deserialize(\u2603.get("value"), IChatComponent.class);
                    if (\u26033 != null && \u26034 != null && ((HoverEvent.Action)((Object)\u26033)).shouldAllowInChat()) {
                        chatStyle.chatHoverEvent = new HoverEvent((HoverEvent.Action)((Object)\u26033), (IChatComponent)\u26034);
                    }
                }
                return chatStyle;
            }
            return null;
        }

        public JsonElement serialize(ChatStyle chatStyle, Type type, JsonSerializationContext jsonSerializationContext) {
            if (chatStyle.isEmpty()) {
                return null;
            }
            JsonObject jsonObject = new JsonObject();
            if (chatStyle.bold != null) {
                jsonObject.addProperty("bold", chatStyle.bold);
            }
            if (chatStyle.italic != null) {
                jsonObject.addProperty("italic", chatStyle.italic);
            }
            if (chatStyle.underlined != null) {
                jsonObject.addProperty("underlined", chatStyle.underlined);
            }
            if (chatStyle.strikethrough != null) {
                jsonObject.addProperty("strikethrough", chatStyle.strikethrough);
            }
            if (chatStyle.obfuscated != null) {
                jsonObject.addProperty("obfuscated", chatStyle.obfuscated);
            }
            if (chatStyle.color != null) {
                jsonObject.add("color", jsonSerializationContext.serialize((Object)chatStyle.color));
            }
            if (chatStyle.insertion != null) {
                jsonObject.add("insertion", jsonSerializationContext.serialize((Object)chatStyle.insertion));
            }
            if (chatStyle.chatClickEvent != null) {
                \u2603 = new JsonObject();
                \u2603.addProperty("action", chatStyle.chatClickEvent.getAction().getCanonicalName());
                \u2603.addProperty("value", chatStyle.chatClickEvent.getValue());
                jsonObject.add("clickEvent", (JsonElement)\u2603);
            }
            if (chatStyle.chatHoverEvent != null) {
                \u2603 = new JsonObject();
                \u2603.addProperty("action", chatStyle.chatHoverEvent.getAction().getCanonicalName());
                \u2603.add("value", jsonSerializationContext.serialize((Object)chatStyle.chatHoverEvent.getValue()));
                jsonObject.add("hoverEvent", (JsonElement)\u2603);
            }
            return jsonObject;
        }

        public /* synthetic */ JsonElement serialize(Object object, Type type, JsonSerializationContext jsonSerializationContext) {
            return this.serialize((ChatStyle)object, type, jsonSerializationContext);
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }
    }
}

