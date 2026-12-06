package zomrat.clientvisual.ui.nlmenu;

/**
 * Local state of the Neverlose menu (ported from PrismDeck 1.0.6).
 * Accent/opacity/motion/scale mirror PrismDeck's Settings fields that the menu itself edits.
 */
final class MenuSettings {
    static final int DEFAULT_ACCENT = MenuTheme.ACCENT;
    static final int[] MENU_SCALES = {50, 75, 100, 125, 150};

    int accent = DEFAULT_ACCENT;
    int menuScale = 100;
    float opacity = 1.0f;
    boolean motion = true;
    boolean blur = false;
    String profileName = "Local profile";
    int style = 1;
    int page = 0;
}
