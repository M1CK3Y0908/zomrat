package zomrat.clientvisual.ui.nlmenu;

/** Font Awesome Free 6.7.2 Solid glyph assignments for the local UI. */
final class MenuIcons {
    static final int CROSSHAIRS = 0;
    static final int MOUSE = 1;
    static final int IMAGE = 2;
    static final int GLOBE = 3;
    static final int LAYERS = 4;
    static final int LIST_BOX = 5;
    static final int LAYOUT = 6;
    static final int FOLDER = 7;
    static final int USER = 8;
    static final int CLOSE = 9;
    static final int CHECK = 10;
    static final int SAVE = 11;
    static final int SEARCH = 12;
    static final int BELL = 13;
    static final int KEYBOARD = 14;
    static final int LIST = 15;
    static final int CLOCK = 16;
    static final int BULLSEYE = 17;
    static final int PLUS = 18;
    static final int MINUS = 19;
    static final int INFO = 20;
    static final int GEAR = 21;
    static final int UPLOAD = 22;
    static final int USER_MINUS = 23;
    static final int HEART = 24;
    static final int SHIELD = 25;
    static final int CHART = 26;
    static final int GAUGE = 27;
    static final int NETWORK = 28;
    static final int CPU = 29;
    static final int MEMORY = 30;
    static final int ELLIPSIS = 31;

    private static final int[] GLYPHS = {
        0xf05b, // crosshairs
        0xf8cc, // computer-mouse
        0xf03e, // image
        0xf57d, // earth-americas
        0xf5fd, // layer-group
        0xf022, // rectangle-list
        0xf0db, // table-columns
        0xf07c, // folder-open
        0xf007, // user
        0xf00d, // xmark
        0xf00c, // check
        0xf0c7, // floppy-disk
        0xf002, // magnifying-glass
        0xf0f3, // bell
        0xf11c, // keyboard
        0xf03a, // list
        0xf017, // clock
        0xf140, // bullseye
        0xf067, // plus
        0xf068, // minus
        0xf05a, // circle-info
        0xf013, // gear
        0xf093, // upload
        0xf503, // user-minus
        0xf004, // heart
        0xf132, // shield
        0xf080, // chart-bar
        0xf625, // gauge-high
        0xf6ff, // network-wired
        0xf2db, // microchip
        0xf538, // memory
        0xf141  // ellipsis
    };
    private static final int ANGLE_UP = 0xf106;
    private static final int ANGLE_DOWN = 0xf107;
    private static final int ANGLE_RIGHT = 0xf105;
    private static final FontAtlas FONT = new FontAtlas(
            "/assets/zomrat/fonts/nl/fa-solid-900.ttf");

    private MenuIcons() { }

    static void draw(int symbol, float x, float y, float size, int color) {
        FONT.drawIcon(GLYPHS[symbol], x, y, size, color);
    }

    static void chevron(float x, float y, float radius, boolean up, int color) {
        FONT.drawIcon(up ? ANGLE_UP : ANGLE_DOWN, x - radius, y - radius, 2 * radius, color);
    }

    static void right(float x, float y, int color) {
        FONT.drawIcon(ANGLE_RIGHT, x - 4, y - 4, 8, color);
    }
}
