package zomrat.clientvisual.ui.clickgui.components;

import zomrat.clientvisual.font.EmojiManager;
import zomrat.clientvisual.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Mouse;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class EmojiPicker {
    private boolean isVisible = false;
    private float x, y, width, height;
    private List<String> emojiKeys;
    private int scrollOffset = 0;
    private static final int EMOJI_SIZE = 16;
    private static final int PADDING = 4;
    private static final int COLS = 4;

    public EmojiPicker() {
        this.emojiKeys = new ArrayList<>(EmojiManager.getEmojis().keySet());
        this.width = COLS * (EMOJI_SIZE + PADDING) + PADDING;
        int rows = (int) Math.ceil((double) emojiKeys.size() / COLS);
        this.height = Math.min(rows, 3) * (EMOJI_SIZE + PADDING) + PADDING; // Max 3 rows visible
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void toggle() {
        isVisible = !isVisible;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void draw(int mouseX, int mouseY) {
        if (!isVisible) return;
        
        // Background
        Gui.drawRect((int)x, (int)y, (int)(x + width), (int)(y + height), new Color(25, 25, 25, 220).getRGB());
        
        int row = 0;
        int col = 0;
        
        for (int i = scrollOffset; i < emojiKeys.size(); i++) {
            if (row >= 3) break; // Only show 3 rows
            
            String key = emojiKeys.get(i);
            float ex = x + PADDING + col * (EMOJI_SIZE + PADDING);
            float ey = y + PADDING + row * (EMOJI_SIZE + PADDING);
            
            // Hover effect
            boolean hovered = mouseX >= ex && mouseX <= ex + EMOJI_SIZE && mouseY >= ey && mouseY <= ey + EMOJI_SIZE;
            if (hovered) {
                Gui.drawRect((int)ex - 2, (int)ey - 2, (int)(ex + EMOJI_SIZE + 2), (int)(ey + EMOJI_SIZE + 2), new Color(255, 255, 255, 30).getRGB());
            }
            
            // Draw Emoji
            net.minecraft.client.renderer.GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(EmojiManager.getEmoji(key));
            Gui.drawModalRectWithCustomSizedTexture((int)ex, (int)ey, 0, 0, EMOJI_SIZE, EMOJI_SIZE, EMOJI_SIZE, EMOJI_SIZE);
            
            col++;
            if (col >= COLS) {
                col = 0;
                row++;
            }
        }
    }

    public String mouseClicked(int mouseX, int mouseY) {
        if (!isVisible) return null;
        
        // Check click outside
        if (mouseX < x || mouseX > x + width || mouseY < y || mouseY > y + height) {
            isVisible = false;
            return null;
        }

        int row = 0;
        int col = 0;
        
        for (int i = scrollOffset; i < emojiKeys.size(); i++) {
            if (row >= 3) break;
            
            String key = emojiKeys.get(i);
            float ex = x + PADDING + col * (EMOJI_SIZE + PADDING);
            float ey = y + PADDING + row * (EMOJI_SIZE + PADDING);
            
            if (mouseX >= ex && mouseX <= ex + EMOJI_SIZE && mouseY >= ey && mouseY <= ey + EMOJI_SIZE) {
                isVisible = false;
                return key; // return shortcode
            }
            
            col++;
            if (col >= COLS) {
                col = 0;
                row++;
            }
        }
        return null;
    }

    public void handleMouseInput() {
        if (!isVisible) return;
        int dWheel = Mouse.getDWheel();
        if (dWheel != 0) {
            if (dWheel > 0) {
                scrollOffset = Math.max(0, scrollOffset - COLS);
            } else {
                scrollOffset = Math.min(Math.max(0, emojiKeys.size() - COLS * 3), scrollOffset + COLS);
            }
        }
    }
}
