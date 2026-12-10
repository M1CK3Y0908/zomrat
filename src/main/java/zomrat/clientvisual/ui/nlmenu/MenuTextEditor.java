package zomrat.clientvisual.ui.nlmenu;

import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

/** One-line edit field with proportional cursor placement and selection. */
final class MenuTextEditor {
    private static final int LIMIT = 32;
    private static final float FONT_SIZE = MenuTheme.FONT_SMALL;
    private static final Pattern NUMBER = Pattern.compile("-?[0-9]*(?:[.,][0-9]*)?");
    private String text = "";
    private int caret, anchor, first;
    private boolean focused, clicked;
    private long edited;
    private Consumer<String> numberCommit;

    boolean focused() { return focused; }
    boolean editingNumber() { return numberCommit != null; }
    void blur() { focused = false; numberCommit = null; first = caret = anchor = 0; }
    void finish() {
        if (numberCommit != null) numberCommit.accept(text);
        blur();
    }
    void deferBlur() { clicked = false; }
    void completeBlur(boolean hadFocus) { if (hadFocus && !clicked) finish(); }

    void focus(String value, float mouseX, float width) {
        numberCommit = null;
        placeCaret(value, mouseX, width);
    }

    void focusNumber(String value, float mouseX, float width, Consumer<String> commit) {
        if (editingNumber()) {
            placeCaret(text, mouseX, width);
        } else {
            text = value;
            focused = clicked = true;
            first = anchor = 0;
            caret = text.length();
            edited = System.nanoTime();
        }
        numberCommit = commit;
    }

    private void placeCaret(String value, float mouseX, float width) {
        text = value == null ? "" : value;
        focused = clicked = true;
        int pos = Math.min(first, text.length());
        int end = visibleEnd(text, pos, width);
        while (pos < end) {
            int next = text.offsetByCodePoints(pos, 1);
            float right = Draw.width(text.substring(first, next), FONT_SIZE);
            float left = Draw.width(text.substring(first, pos), FONT_SIZE);
            if (mouseX < (left + right) * .5f) break;
            pos = next;
        }
        caret = pos;
        if (!GuiScreen.isShiftKeyDown()) anchor = pos;
        edited = System.nanoTime();
    }

    void draw(String fallback, float x, float y, float width, float height, int color, int cursor, int selection) {
        String visible = focused ? text : fallback;
        if (focused) {
            first = Math.min(first, caret);
            while (first < caret && Draw.width(text.substring(first, caret), FONT_SIZE) > width - 2) {
                first = text.offsetByCodePoints(first, 1);
            }
            while (first > 0) {
                int previous = text.offsetByCodePoints(first, -1);
                if (Draw.width(text.substring(previous, caret), FONT_SIZE) > width - 2) break;
                first = previous;
            }
        }
        int start = focused ? first : 0;
        int end = visibleEnd(visible, start, width);
        float caretTop = y + (height - FONT_SIZE) / 2;
        if (focused && caret != anchor) {
            float l = offset(start, end, Math.min(caret, anchor));
            float r = offset(start, end, Math.max(caret, anchor));
            if (r > l) Draw.rect(x + l, caretTop, r - l, FONT_SIZE, selection);
        }
        Draw.textCenteredY(visible.substring(start, end), x, y, height, FONT_SIZE, color);
        if (focused && (System.nanoTime() - edited) / 520_000_000L % 2 == 0) {
            Draw.rect(x + offset(start, end, caret), caretTop, 1, FONT_SIZE, cursor);
        }
    }

    boolean key(char typed, int key, Consumer<String> save) {
        boolean shift = GuiScreen.isShiftKeyDown();
        boolean ctrl = GuiScreen.isCtrlKeyDown();
        int low = Math.min(caret, anchor), high = Math.max(caret, anchor);
        if (ctrl) {
            switch (key) {
                case Keyboard.KEY_A: anchor = 0; move(text.length(), true); return true;
                case Keyboard.KEY_C: if (high > low) GuiScreen.setClipboardString(text.substring(low, high)); return true;
                case Keyboard.KEY_X:
                    if (high > low) {
                        GuiScreen.setClipboardString(text.substring(low, high));
                        replace(low, high, "", save);
                    }
                    return true;
                case Keyboard.KEY_V: replace(low, high, sanitize(GuiScreen.getClipboardString()), save); return true;
                default: break;
            }
        }
        switch (key) {
            case Keyboard.KEY_RETURN:
            case Keyboard.KEY_NUMPADENTER:
            case Keyboard.KEY_TAB: finish(); return true;
            case Keyboard.KEY_HOME: move(0, shift); return true;
            case Keyboard.KEY_END: move(text.length(), shift); return true;
            case Keyboard.KEY_LEFT:
                move(!shift && low != high ? low : step(-1, ctrl), shift);
                return true;
            case Keyboard.KEY_RIGHT:
                move(!shift && low != high ? high : step(1, ctrl), shift);
                return true;
            case Keyboard.KEY_BACK: replace(low == high ? step(-1, ctrl) : low, high, "", save); return true;
            case Keyboard.KEY_DELETE: replace(low, low == high ? step(1, ctrl) : high, "", save); return true;
            default:
                if (typed >= 32 && !Character.isISOControl(typed) && !Character.isSurrogate(typed) && !ctrl) {
                    replace(low, high, String.valueOf(typed), save);
                    return true;
                }
                return false;
        }
    }

    private void replace(int start, int end, String value, Consumer<String> save) {
        int size = Math.min(value.length(), Math.max(0, LIMIT - text.length() + end - start));
        if (size > 0 && Character.isHighSurrogate(value.charAt(size - 1))) size--;
        String updated = text.substring(0, start) + value.substring(0, size) + text.substring(end);
        if (editingNumber() && !NUMBER.matcher(updated).matches()) return;
        if (!updated.equals(text)) {
            text = updated;
            if (!editingNumber() && save != null) save.accept(text);
        }
        move(start + size, false);
    }

    private void move(int index, boolean select) {
        caret = index;
        if (!select) anchor = index;
        edited = System.nanoTime();
    }

    private int step(int direction, boolean word) {
        int pos = caret;
        do {
            if (direction < 0 && pos == 0 || direction > 0 && pos >= text.length()) break;
            pos = text.offsetByCodePoints(pos, direction);
        } while (word && pos > 0 && pos < text.length() && !Character.isWhitespace(text.codePointAt(pos)));
        return pos;
    }

    private float offset(int start, int end, int index) {
        return Draw.width(text.substring(start, Math.max(start, Math.min(end, index))), FONT_SIZE);
    }

    private int visibleEnd(String str, int start, float width) {
        int end = start;
        while (end < str.length()) {
            int next = str.offsetByCodePoints(end, 1);
            if (Draw.width(str.substring(start, next), FONT_SIZE) > width) break;
            end = next;
        }
        return end;
    }

    private static String sanitize(String value) {
        if (value == null || value.isEmpty()) return "";
        StringBuilder result = new StringBuilder(LIMIT);
        for (int i = 0; i < value.length() && result.length() < LIMIT; ) {
            int cp = value.codePointAt(i);
            if (!Character.isISOControl(cp) && cp >= 32 && (cp < 0xd800 || cp > 0xdfff)) result.appendCodePoint(cp);
            i += Character.charCount(cp);
        }
        return result.toString();
    }
}
