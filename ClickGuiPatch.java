import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class ClickGuiPatch {
    public static void main(String[] args) throws Exception {
        String path = "D:/Google/OpenArcadium-main/src/main/java/arcadium/ui/ClickGui.java";
        String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);

        // 1. Add ircScrollOffset
        content = content.replace("public static int rightTabIndex = 0; // 0 = Ann, 1 = IRC, 2 = Info\r\n", 
                                  "public static int rightTabIndex = 0; // 0 = Ann, 1 = IRC, 2 = Info\r\n    public static float ircScrollOffset = 0f;\r\n");

        // 2. Wrap text & Color persistence & Scroll Offset
        String oldWrap = 
"                        // Handle wrapping for messages\r\n" +
"                        List<String> wrapped = new ArrayList<>();\r\n" +
"                        StringBuilder currentLine = new StringBuilder();\r\n" +
"                        for (char c : formatted.toCharArray()) {\r\n" +
"                            if (font15.getStringWidth(currentLine.toString() + c) > annWidth - 20) {\r\n" +
"                                wrapped.add(currentLine.toString());\r\n" +
"                                currentLine = new StringBuilder(String.valueOf(c));\r\n" +
"                            } else {\r\n" +
"                                currentLine.append(c);\r\n" +
"                            }\r\n" +
"                        }\r\n" +
"                        if (currentLine.length() > 0) wrapped.add(currentLine.toString());\r\n" +
"                        \r\n" +
"                        for (int j = wrapped.size() - 1; j >= 0; j--) {\r\n" +
"                            if (msgY < annY + 35) break;\r\n" +
"                            float lineWidth = getMixedEmojiStringWidth(wrapped.get(j), font15);\r\n" +
"                            float lineX = isMe ? (annX + annWidth - 10 - lineWidth) : (annX + 10);\r\n" +
"                            drawMixedEmojiString(wrapped.get(j), lineX, msgY, font15);\r\n" +
"                            msgY -= 12;\r\n" +
"                        }";

        String newWrap =
"                        // Handle wrapping for messages\r\n" +
"                        List<String> wrapped = new ArrayList<>();\r\n" +
"                        StringBuilder currentLine = new StringBuilder();\r\n" +
"                        String lastColor = \"\";\r\n" +
"                        for (int k = 0; k < formatted.length(); k++) {\r\n" +
"                            char c = formatted.charAt(k);\r\n" +
"                            if (c == '\\u00A7' && k + 1 < formatted.length()) {\r\n" +
"                                lastColor = \"\\u00A7\" + formatted.charAt(k + 1);\r\n" +
"                                currentLine.append(c).append(formatted.charAt(k + 1));\r\n" +
"                                k++;\r\n" +
"                                continue;\r\n" +
"                            }\r\n" +
"                            if (font15.getStringWidth(currentLine.toString() + c) > annWidth - 20) {\r\n" +
"                                wrapped.add(currentLine.toString());\r\n" +
"                                currentLine = new StringBuilder(lastColor + c);\r\n" +
"                            } else {\r\n" +
"                                currentLine.append(c);\r\n" +
"                            }\r\n" +
"                        }\r\n" +
"                        if (currentLine.length() > 0) wrapped.add(currentLine.toString());\r\n" +
"                        \r\n" +
"                        for (int j = wrapped.size() - 1; j >= 0; j--) {\r\n" +
"                            if (msgY < annY + 35) break;\r\n" +
"                            if (msgY > inputY - 10) { msgY -= 12; continue; } // Clipping at bottom\r\n" +
"                            float lineWidth = getMixedEmojiStringWidth(wrapped.get(j), font15);\r\n" +
"                            float lineX = isMe ? (annX + annWidth - 10 - lineWidth) : (annX + 10);\r\n" +
"                            drawMixedEmojiString(wrapped.get(j), lineX, msgY, font15);\r\n" +
"                            msgY -= 12;\r\n" +
"                        }";

        content = content.replace(oldWrap, newWrap);
        
        // 3. Fix drawMixedEmojiString
        String oldEmoji = 
"    private void drawMixedEmojiString(String text, float x, float y, arcadium.font.UFontRenderer font) {\r\n" +
"        if (text == null) return;\r\n" +
"        Matcher m = EmojiManager.EMOJI_PATTERN.matcher(text);\r\n" +
"        float currentX = x;\r\n" +
"        int lastEnd = 0;\r\n" +
"        \r\n" +
"        while (m.find()) {\r\n" +
"            String textPart = text.substring(lastEnd, m.start());\r\n" +
"            if (!textPart.isEmpty()) {\r\n" +
"                font.drawString(textPart, currentX, y, -1);\r\n" +
"                currentX += font.getStringWidth(textPart);\r\n" +
"            }\r\n" +
"            \r\n" +
"            String shortcode = m.group(1);\r\n" +
"            if (EmojiManager.isEmoji(shortcode)) {\r\n" +
"                net.minecraft.client.renderer.GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);\r\n" +
"                net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(EmojiManager.getEmoji(shortcode));\r\n" +
"                net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture((int)currentX, (int)y - 2, 0, 0, 12, 12, 12, 12);\r\n" +
"                currentX += 13;\r\n" +
"            } else {\r\n" +
"                font.drawString(shortcode, currentX, y, -1);\r\n" +
"                currentX += font.getStringWidth(shortcode);\r\n" +
"            }\r\n" +
"            lastEnd = m.end();\r\n" +
"        }\r\n" +
"        \r\n" +
"        if (lastEnd < text.length()) {\r\n" +
"            font.drawString(text.substring(lastEnd), currentX, y, -1);\r\n" +
"        }\r\n" +
"    }";

        String newEmoji = 
"    private void drawMixedEmojiString(String text, float x, float y, arcadium.font.UFontRenderer font) {\r\n" +
"        if (text == null) return;\r\n" +
"        Matcher m = EmojiManager.EMOJI_PATTERN.matcher(text);\r\n" +
"        float currentX = x;\r\n" +
"        int lastEnd = 0;\r\n" +
"        String currentColor = \"\";\r\n" +
"        \r\n" +
"        while (m.find()) {\r\n" +
"            String textPart = text.substring(lastEnd, m.start());\r\n" +
"            if (!textPart.isEmpty()) {\r\n" +
"                font.drawString(currentColor + textPart, currentX, y, -1);\r\n" +
"                currentX += font.getStringWidth(currentColor + textPart);\r\n" +
"                int idx = textPart.lastIndexOf(\"\\u00A7\");\r\n" +
"                if (idx != -1 && idx + 1 < textPart.length()) {\r\n" +
"                    currentColor = \"\\u00A7\" + textPart.charAt(idx + 1);\r\n" +
"                }\r\n" +
"            }\r\n" +
"            \r\n" +
"            String shortcode = m.group(1);\r\n" +
"            if (EmojiManager.isEmoji(shortcode)) {\r\n" +
"                net.minecraft.client.renderer.GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);\r\n" +
"                net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(EmojiManager.getEmoji(shortcode));\r\n" +
"                net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture((int)currentX, (int)y - 2, 0, 0, 12, 12, 12, 12);\r\n" +
"                currentX += 13;\r\n" +
"            } else {\r\n" +
"                font.drawString(currentColor + shortcode, currentX, y, -1);\r\n" +
"                currentX += font.getStringWidth(currentColor + shortcode);\r\n" +
"                int idx = shortcode.lastIndexOf(\"\\u00A7\");\r\n" +
"                if (idx != -1 && idx + 1 < shortcode.length()) {\r\n" +
"                    currentColor = \"\\u00A7\" + shortcode.charAt(idx + 1);\r\n" +
"                }\r\n" +
"            }\r\n" +
"            lastEnd = m.end();\r\n" +
"        }\r\n" +
"        \r\n" +
"        if (lastEnd < text.length()) {\r\n" +
"            font.drawString(currentColor + text.substring(lastEnd), currentX, y, -1);\r\n" +
"        }\r\n" +
"    }";
        content = content.replace(oldEmoji, newEmoji);
        
        // 4. Update msgY to include ircScrollOffset
        content = content.replace("int msgY = inputY - 20;", "int msgY = inputY - 20 + (int)ircScrollOffset;");

        // 5. Update mouse scrolling
        String oldWheel = 
"        int wheel = Mouse.getDWheel();\r\n" +
"        if (wheel != 0) {\r\n" +
"            current.onScroll(mouseX, mouseY, wheel > 0 ? 1 : -1);\r\n" +
"        }";
        String newWheel = 
"        int wheel = Mouse.getDWheel();\r\n" +
"        if (wheel != 0) {\r\n" +
"            int annX = windowX + windowWidth + 4;\r\n" +
"            int annY = windowY;\r\n" +
"            int annWidth = 200;\r\n" +
"            int annHeight = windowHeight + 50 + 4;\r\n" +
"            if (rightTabIndex == 1 && mouseX >= annX && mouseX <= annX + annWidth && mouseY >= annY && mouseY <= annY + annHeight) {\r\n" +
"                ircScrollOffset += wheel > 0 ? 15 : -15;\r\n" +
"                if (ircScrollOffset < 0) ircScrollOffset = 0;\r\n" +
"            } else {\r\n" +
"                current.onScroll(mouseX, mouseY, wheel > 0 ? 1 : -1);\r\n" +
"            }\r\n" +
"        }";
        content = content.replace(oldWheel, newWheel);
        
        Files.write(Paths.get(path), content.getBytes(StandardCharsets.UTF_8));
    }
}
