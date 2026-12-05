package zomrat.clientvisual.ui.clickgui.style;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientvisual.font.UFontRenderer;

/**
 * Neverlose V4 look &amp; feel.
 *
 * <p>Every colour below is the exact default from neverlose's own theme table. The table lives in
 * the shipped PE at {@code .text:0x33C4D0} and is a {@code { const char* slot; ImU32 colour; }}
 * array of 21 entries that is copied into the menu state on startup; the values below are the
 * decoded {@code IM_COL32} (0xAABBGGRR) constants that the initialiser pulls out of
 * {@code .data} (0x9F54BC, 0x9F3BDC, 0x960EB8, ... 0x960F60). They are written here as ARGB so
 * they can be handed straight to Minecraft's renderer.</p>
 *
 * <p>Geometry follows neverlose's rectangle primitives documented in its shader
 * ({@code neverwin_sdf_shadow}, .rdata string "neverlose's rect distance (0xf3d2c0)"):
 * a superellipse of exponent {@code n = 2 + 3.6 * smoothing} whose radius is divided by
 * {@code max(1 - 0.6 * smoothing, 0.01)}. {@code smoothing == 0} is an ordinary rounded
 * rectangle, which matches ImGui's {@code AddRectFilled} path exactly.</p>
 */
public final class NeverloseTheme {

    private NeverloseTheme() {
    }

    // ---------------------------------------------------------------------
    // Palette — decoded from neverlose's default theme ("nl_style_swatch")
    // ---------------------------------------------------------------------

    /** Menu frame: the outer window plate. {@code #05080F} @ 86% (raw DB0F0805). */
    public static final int FRAME = 0xDB05080F;
    /** Panel slot: the translucent body behind groups. {@code #0F0F14} @ 44% (raw 70140F0F). */
    public static final int PANEL = 0x700F0F14;
    /** Sheet slot: the content plate. {@code #12121A} @ 82% (raw D11A1212). */
    public static final int SHEET = 0xD112121A;
    /** 1px hairline drawn on every framed surface. {@code #3C3C3C} @ 24% (raw 3C3C3C3C). */
    public static final int SHEET_BORDER = 0x3C3C3C3C;
    /** Card slot: a module row. {@code #15151D} @ 71% (raw B41D1515). */
    public static final int CARD = 0xB415151D;
    /** Card border slot (same value as the sheet hairline). */
    public static final int CARD_BORDER = 0x3C3C3C3C;
    /** Card divider line. {@code #24262E} @ 47% (raw 782E2624). */
    public static final int CARD_LINE = 0x7824262E;
    /** Input field background. {@code #212132} @ 47% (raw 78322121). */
    public static final int FIELD = 0x78212132;
    /** Input field hover background. {@code #373746} @ 47% (raw 78463737). */
    public static final int FIELD_HOVERED = 0x78373746;
    /** Row hover wash. {@code #4D4D57} @ 18% (raw 2E574D4D). */
    public static final int HOVER = 0x2E4D4D57;
    /** Action button background. {@code #000000} (raw FF000000). */
    public static final int ACTION = 0xFF000000;
    /** Action button hover background. {@code #181818} (raw FF181818). */
    public static final int ACTION_HOVERED = 0xFF181818;
    /** Toggle track while off. {@code #05080F} (raw FF0F0805). */
    public static final int TOGGLE_OFF = 0xFF05080F;
    /** Slider rail. {@code #333845} @ 29% (raw 4A453833). */
    public static final int SLIDER_TRACK = 0x4A333845;
    /** Primary text. {@code #F2F2F2} (raw FFF2F2F2). */
    public static final int TEXT = 0xFFF2F2F2;
    /** Item text: the everyday label colour. {@code #BDBDC2} (raw FFC2BDBD). */
    public static final int ITEM_TEXT = 0xFFBDBDC2;
    /** Caption / section heading. {@code #5C5E66} (raw FF665E5C). */
    public static final int CAPTION = 0xFF5C5E66;
    /** Muted secondary text. {@code #73737D} @ 78% (raw C87D7373). */
    public static final int MUTED = 0xC873737D;
    /** Error / validation. {@code #FC8D8D} (raw FF8D8DFC). */
    public static final int ERROR = 0xFFFC8D8D;

    /**
     * Accent fallback. The theme table's accent slot defaults to {@code #4F7DFF} (raw FFFF7D4F) —
     * the same blue family as the client's chat tag colour {@code #96A4FF} found in the binary.
     * The live GUI keeps using {@link ClientTheme}'s animated accent, this is only the seed.
     */
    public static final int ACCENT = 0xFF4F7DFF;

    // ---------------------------------------------------------------------
    // Geometry
    // ---------------------------------------------------------------------

    /** Window corner radius (neverlose draws its frame at 6px with smoothing). */
    public static final float RADIUS_WINDOW = 6.0F;
    /** Sheet / group radius. */
    public static final float RADIUS_SHEET = 5.0F;
    /** Module card radius. */
    public static final float RADIUS_CARD = 5.0F;
    /** Field (combo / input) radius. */
    public static final float RADIUS_FIELD = 4.0F;
    /** Small chip / swatch radius. */
    public static final float RADIUS_CHIP = 3.0F;
    /** Tooltip radius. */
    public static final float RADIUS_TOOLTIP = 4.0F;

    /** Superellipse smoothing. 0 -> plain rounded rect, 1 -> very soft "squircle". */
    public static final float SMOOTHING = 0.35F;

    public static final int BORDER = 1;

    /** Horizontal padding inside the content plate. */
    public static final int PAD = 12;
    /** Left navigation rail width (holds logo, grouped tabs, and user card). */
    public static final int SIDEBAR_W = 164;
    /** Right top bar height. */
    public static final int HEADER_H = 46;
    /** Sidebar bottom user plate height. */
    public static final int FOOTER_H = 44;
    /** One navigation entry. */
    public static final int TAB_H = 30;
    /** Gap between navigation entries. */
    public static final int TAB_GAP = 2;
    /** Group box header height. */
    public static final int GROUP_HEADER_H = 28;
    /** Horizontal / vertical gap between two-column group boxes. */
    public static final int COL_GAP = 10;
    public static final int GROUP_GAP = 10;
    /** Module card header height. */
    public static final int MODULE_H = 28;
    /** Gap between module cards. */
    public static final int MODULE_GAP = 10;
    /** One setting row inside a group box. */
    public static final int SETTING_H = 24;
    /** Toggle switch. */
    public static final int TOGGLE_W = 24;
    public static final int TOGGLE_H = 12;

    // ---------------------------------------------------------------------
    // Typography
    //
    // neverlose's menu renders with ImGui's built-in font atlas at 13px (the DLL embeds
    // ProggyClean/ProggyForever and never calls AddFontFromFileTTF for the menu, so the stock
    // 13px atlas is what is on screen). UFontRenderer sizes are 2x the rendered height, so the
    // trio below maps to 13 / 15 / 17 rendered pixels — the reference metric.
    // ---------------------------------------------------------------------

    public static final int FONT_TINY = 22;   // 11px — captions inside chips
    public static final int FONT_SMALL = 26;  // 13px — the neverlose default text size
    public static final int FONT_BODY = 30;   // 15px — module / row labels
    public static final int FONT_TITLE = 34;  // 17px — headers, logo

    /** Icon atlas sizes (FontAwesome, the same glyph set neverlose falls back to via `fa_*`). */
    public static final int ICON_SMALL = 18;
    public static final int ICON = 26;
    public static final int ICON_LARGE = 32;

    // ---------------------------------------------------------------------
    // Animation timings (milliseconds) — neverlose fades its widgets
    // (`menu_fade`, `header_tab_fade`, `tab_hover`, `row_hover`, `glyph_hover`, `media_fade`).
    // ---------------------------------------------------------------------

    public static final int ANIM_OPEN = 220;
    public static final int ANIM_TAB = 200;
    public static final int ANIM_CONTENT = 160;
    public static final int ANIM_HOVER = 120;
    public static final int ANIM_TOGGLE = 180;
    public static final int ANIM_SLIDER = 90;

    // ---------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------

    public static UFontRenderer titleFont() {
        return Zomrat.fontManager.getFont(FONT_TITLE);
    }

    public static UFontRenderer bodyFont() {
        return Zomrat.fontManager.getFont(FONT_BODY);
    }

    public static UFontRenderer smallFont() {
        return Zomrat.fontManager.getFont(FONT_SMALL);
    }

    public static UFontRenderer tinyFont() {
        return Zomrat.fontManager.getFont(FONT_TINY);
    }

    public static UFontRenderer iconFont(int px) {
        return Zomrat.fontManager.getIconFont(px * 2);
    }

    /** True when the ClickGui currently renders with this style. */
    public static boolean active() {
        ClientTheme theme = ClientTheme.getInstance();
        return theme != null && theme.isNeverloseClickGui();
    }

    /** Height of one setting row inside an expanded module. */
    public static int settingRowHeight() {
        return active() ? SETTING_H : Zomrat.fontManager.getFont(36).getHeight() * 2;
    }

    /** The live theme accent (follows the client colour mode / rainbow animation). */
    public static int accent() {
        return accent(0L);
    }

    public static int accent(long offset) {
        ClientTheme theme = ClientTheme.getInstance();
        if (theme == null) return ACCENT;
        int rgb = theme.getColor(System.currentTimeMillis(), offset);
        return 0xFF000000 | (rgb & 0x00FFFFFF);
    }

    /** Accent lifted by 12% — used for hover/pressed states of accent surfaces. */
    public static int accentHover() {
        return brighter(accent(), 0.12F);
    }

    // ---------------------------------------------------------------------
    // Colour maths (ARGB)
    // ---------------------------------------------------------------------

    public static int alpha(int argb, float multiplier) {
        int a = (int) (((argb >>> 24) & 0xFF) * multiplier);
        if (a < 0) a = 0;
        if (a > 255) a = 255;
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int withAlpha(int argb, int a) {
        if (a < 0) a = 0;
        if (a > 255) a = 255;
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int mix(int from, int to, float t) {
        if (t <= 0.0F) return from;
        if (t >= 1.0F) return to;
        int a = lerpChannel(from >>> 24, to >>> 24, t);
        int r = lerpChannel(from >>> 16 & 0xFF, to >>> 16 & 0xFF, t);
        int g = lerpChannel(from >>> 8 & 0xFF, to >>> 8 & 0xFF, t);
        int b = lerpChannel(from & 0xFF, to & 0xFF, t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int lerpChannel(int a, int b, float t) {
        return Math.max(0, Math.min(255, Math.round(a + (b - a) * t)));
    }

    public static int brighter(int argb, float amount) {
        int r = Math.min(255, (int) ((argb >>> 16 & 0xFF) + 255 * amount));
        int g = Math.min(255, (int) ((argb >>> 8 & 0xFF) + 255 * amount));
        int b = Math.min(255, (int) ((argb & 0xFF) + 255 * amount));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    public static int darker(int argb, float amount) {
        int r = Math.max(0, (int) ((argb >>> 16 & 0xFF) - 255 * amount));
        int g = Math.max(0, (int) ((argb >>> 8 & 0xFF) - 255 * amount));
        int b = Math.max(0, (int) ((argb & 0xFF) - 255 * amount));
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }
}
