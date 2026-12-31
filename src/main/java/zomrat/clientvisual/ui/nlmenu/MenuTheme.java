package zomrat.clientvisual.ui.nlmenu;

/** Customer-approved colors in Java ARGB order. */
final class MenuTheme {
    static final int FRAME = 0xDB05080F;
    static final int PANEL = 0x700F0F14;
    static final int SHEET = 0xD112121A;
    /** Expanded submenu background: the sheet tint at 50% opacity so the blurred backdrop shows through. */
    static final int SUBMENU_SHEET = 0x8012121A;
    static final int SHEET_BORDER = 0x3C3C3C3C;
    static final int CARD = 0xB415151D;
    static final int CARD_BORDER = 0x3C3C3C3C;
    static final int CARD_LINE = 0x7824262E;
    static final int FIELD = 0x78212132;
    static final int FIELD_HOVERED = 0x78373746;
    static final int HOVER = 0x2E4D4D57;
    static final int ACTION = 0xFF000000;
    static final int ACTION_HOVERED = 0xFF181818;
    static final int TOGGLE_OFF = 0xFF05080F;
    static final int SLIDER_TRACK = 0x4A333845;
    static final int TEXT = 0xFFF2F2F2;
    static final int ITEM_TEXT = 0xFFBDBDC2;
    static final int CAPTION = 0xFF5C5E66;
    static final int MUTED = 0xC873737D;
    static final int ACCENT = 0xFF96A4FF;
    static final int ACCENT_HOVERED = 0xFF96A4FF;
    static final int ERROR = 0xFFFC8D8D;

    static final int GLASS_UNDERCOAT = Draw.alpha(FRAME, .58f);
    static final int CONTENT_FRAME = Draw.alpha(FRAME, .87f);
    static final int SHEET_UNDERCOAT = Draw.alpha(FRAME, .78f);
    static final int OUTSIDE_DIM = 0x50000000;
    static final int CHECKER_LIGHT = 0xffaaaaaa;
    static final int CHECKER_DARK = 0xff555555;
    static final int LILAC = 0xffb59df3;
    static final int PINK = 0xffef8fc8;
    static final int PALE_CYAN = 0xffb1e6ee;

    static final float FONT_TINY = 9;
    static final float FONT_SMALL = 11;
    static final float FONT_BODY = 13;
    static final float FONT_TITLE = 15;
    static final float FONT_CONTROL = 12;
    static final float ITEM_RADIUS = 5;

    private MenuTheme() { }
}
