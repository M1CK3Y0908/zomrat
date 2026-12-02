package zomrat.clientvisual.ui.clickgui.style;

/**
 * FontAwesome glyph map used by the Neverlose style.
 *
 * <p>Neverlose's own icon layer is a mix of bundled SVGs ({@code nl_glyph_*}) and FontAwesome
 * fallbacks; every widget call in the binary takes the pair
 * {@code icon_button(id, svg, "fa_*")} (see {@code menu_reconstructed.cpp}), so FontAwesome is
 * the canonical fallback set. The client already ships FontAwesome, therefore the same glyph
 * codepoints are used here instead of raster assets.</p>
 */
public final class NeverloseIcons {

    private NeverloseIcons() {
    }

    /** Category rail. */
    public static final String RAGE = "\uF05B";        // crosshairs
    public static final String RENDER = "\uF06E";      // eye
    public static final String PLAYER = "\uF007";      // user
    public static final String THEME = "\uF53F";       // palette
    public static final String CONFIGS = "\uF07B";     // folder

    /** Widgets. */
    public static final String CHECK = "\uF00C";
    public static final String XMARK = "\uF00D";
    public static final String PLUS = "\uF067";
    public static final String MINUS = "\uF068";
    public static final String ANGLE_DOWN = "\uF107";
    public static final String ANGLE_UP = "\uF106";
    public static final String ANGLE_RIGHT = "\uF105";
    public static final String ANGLE_LEFT = "\uF104";
    public static final String SEARCH = "\uF002";
    public static final String TRASH = "\uF1F8";
    public static final String SAVE = "\uF0C7";
    public static final String REFRESH = "\uF021";
    public static final String FOLDER_OPEN = "\uF07C";
    public static final String SLIDERS = "\uF1DE";
    public static final String COG = "\uF013";
    public static final String BOLT = "\uF0E7";
    public static final String POWER = "\uF011";
    public static final String EYE = "\uF06E";
    public static final String CROSSHAIRS = "\uF05B";
    public static final String PALETTE = "\uF53F";
    public static final String TERMINAL = "\uF120";
    public static final String GAMEPAD = "\uF11B";
    public static final String MOUSE = "\uF245";       // mouse-pointer
    public static final String KEYBOARD = "\uF11C";
    public static final String CIRCLE = "\uF111";
    public static final String DOT_CIRCLE = "\uF192";

    /** Icon for a ClickGui category rail entry. */
    public static String forCategory(String categoryName) {
        if (categoryName == null) return CIRCLE;
        switch (categoryName) {
            case "Rage":
                return RAGE;
            case "Render":
                return RENDER;
            case "Player":
                return PLAYER;
            case "Theme":
                return THEME;
            case "Configs":
                return CONFIGS;
            default:
                return CIRCLE;
        }
    }
}
