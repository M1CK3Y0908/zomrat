package zomrat.clientvisual.ui.nlmenu;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import zomrat.Zomrat;
import zomrat.clientmisc.config.ConfigManager;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.module.modules.ESP;
import zomrat.clientother.module.modules.GuiModule;
import zomrat.clientother.module.modules.Rage;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import zomrat.clientother.util.KeyBindUtil;

import static zomrat.clientvisual.ui.nlmenu.MenuTheme.*;

/**
 * Neverlose menu — ported from PrismDeck 1.0.6 (menu shell, widgets, popups and input model),
 * wired to Zomrat's modules and properties.
 */
public final class NeverloseMenu extends GuiScreen {
    private static final float W = 800, H = 600;
    private static final float RAIL_WIDTH = 158, CORNER = 15;
    private static final float PANEL_RADIUS = 10, POPUP_RADIUS = 12;
    private static final float WEAPON_W = 148, WEAPON_COLLAPSED = 44, WEAPON_ROW_H = 34;
    private static final String[] WEAPON_SHORT = {"Gl", "Pi", "Ri", "Sh", "Fl", "So", "Sn", "Ro",
            "Da", "Ra", "GD", "Za", "El", "DB"};
    private static final String[] MENU_SCALE_LABELS = menuScaleLabels();
    private static final String[] DENSITY = {"Compact", "Default", "Spacious"};
    private static final String[] WEAPONS = {"Global", "Pistols", "Rifles", "Shotguns", "Flamethrowers",
            "Soakers", "Snipers", "Rocket Launchers", "Darts", "Rainbow", "Gold Diggers", "Zappers",
            "Elder", "Double Barrels"};
    private static final String[] WEAPON_KEYS = {"global", "pistol", "rifle", "shotgun", "flame", "soaker",
            "sniper", "rocket", "dart", "rainbow", "goldDigger", "zapper", "elder", "dbarrel"};
    private static final float ROW_H = 40;

    private enum Page {
        RAGE("Rage", MenuIcons.CROSSHAIRS), RENDER("Render", MenuIcons.IMAGE),
        PLAYER("Player", MenuIcons.USER), THEME("Theme", MenuIcons.LAYOUT),
        HUD("HUD", MenuIcons.GAUGE), CONFIGS("Configs", MenuIcons.FOLDER);

        final String title;
        final int symbol;

        Page(String title, int symbol) { this.title = title; this.symbol = symbol; }
    }

    private interface Pointer { void use(float x, float y); }
    private interface PopupContent { void draw(); }
    private interface RowWidget { void draw(Panel p); }

    private static final class Hotspot {
        final float x, y, w, h;
        final Pointer pointer;
        final boolean drag;

        Hotspot(float x, float y, float w, float h, Pointer pointer, boolean drag) {
            this.x = x; this.y = y; this.w = w; this.h = h;
            this.pointer = pointer; this.drag = drag;
        }

        boolean contains(float px, float py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private final class Popup {
        final float x, y, w, h;
        final PopupContent content;
        final long started = System.nanoTime();

        Popup(float x, float y, float w, float h, PopupContent content) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.content = content;
        }
    }

    private static final MenuSettings SETTINGS = new MenuSettings();

    static {
        SETTINGS.load();
    }

    static MenuSettings settings() { return SETTINGS; }
    private final List<Hotspot> hits = new ArrayList<>();
    private final Map<String, Float> animations = new HashMap<>();
    private final MenuTextEditor editor = new MenuTextEditor();

    private final Module rageModule;
    private final ClientTheme themeModule;
    private final List<Module> renderModules = new ArrayList<>();
    private final List<Module> playerModules = new ArrayList<>();

    private Page page = Page.RAGE;
    private Popup popup;
    private Hotspot dragging;
    private boolean capturingKey, captureClick, hoverPop;
    private Module bindTarget;
    private Consumer<String> editTarget;
    private String navigationQuery = "";
    private float fieldX, fieldY;
    private long opened, closing, lastFrame, pageChanged, previewStarted;
    private String previewTitle, previewText;
    private float pixelScale = 1, pixelOriginX, pixelOriginY, pointerX, pointerY;
    private boolean mouseEvent;
    private float popupScale = 1, popupShift, popupScroll, popupMaxScroll;
    private float alpha = 1, reveal = 1, closingFrom = 1, delta = 1f / 60;
    private float pageScroll, pageScrollTarget, pageMaxScroll;
    private float hue, saturation, value, colorAlpha;
    private String tip;
    private int selectedConfig = -1;
    private float hitOffsetY = 0;
    private List<String> configs = new ArrayList<>();

    public NeverloseMenu() {
        this.rageModule = Zomrat.moduleManager.getModule(Rage.class);
        this.themeModule = (ClientTheme) Zomrat.moduleManager.getModule(ClientTheme.class);
        renderModules.add(Zomrat.moduleManager.getModule(ESP.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.NameTags.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.Chams.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.FullBright.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.BulletTrails.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.ViewClip.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.NoHurtCam.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.HUD.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.GuiModule.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.Radar.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.BabyZombieWarning.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.GhostTeammates.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.NameHider.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.SkinLayers3D.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.ItemPhysics.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.JumpCircles.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.KillEffect.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.TargetMarker.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.BreadCrumbs.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.HurtColor.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.Ambience.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.HighLight.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.Crosshair.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.ViewModel.class));
        renderModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.MotionCamera.class));

        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.AutoRevive.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.FlameTrail.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.PerspectiveFollowing.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.FreeLook.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.FreeCam.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.HologramFixer.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.AiAssistant.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.ChatBypass.class));
        playerModules.add(Zomrat.moduleManager.getModule(zomrat.clientother.module.modules.VisualAntiAim.class));
    }

    // ------------------------------------------------------------------
    // lifecycle
    // ------------------------------------------------------------------

    @Override public void initGui() {
        dragging = null;
        hits.clear();
        if (opened != 0) return;
        opened = System.nanoTime();
        closing = 0;
        popup = null;
        editor.blur();
        Keyboard.enableRepeatEvents(true);
        configs = ConfigManager.getConfigs();
        RagePresets.get().applyOnFirstOpen(weaponKey());
        if (selectedConfig < 0 && !configs.isEmpty()) selectedConfig = 0;
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    @Override public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        RagePresets.get().capture(weaponKey());
        RagePresets.get().saveNow();
        SETTINGS.saveNow();
        opened = 0;
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Switching back to the Classic style takes effect on the next frame.
        zomrat.clientother.module.modules.ClientTheme theme = zomrat.clientother.module.modules.ClientTheme.getInstance();
        if (theme == null || !theme.isNeverloseClickGui()) {
            mc.displayGuiScreen(new zomrat.clientvisual.ui.ClickGui());
            return;
        }
        long now = System.nanoTime();
        if (closing != 0 && (!SETTINGS.motion || now - closing >= 140_000_000L)) {
            mc.displayGuiScreen(null);
            return;
        }
        delta = lastFrame == 0 ? 1f / 60 : Math.min(.075f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;
        reveal = !SETTINGS.motion ? 1 : closing == 0 ? ease(now, opened, 220) : closingFrom * (1 - ease(now, closing, 140));
        pixelScale = MenuSettings.MENU_SCALES[menuScaleIndex()] / 100f;
        pixelOriginX = (mc.displayWidth - W * pixelScale) * .5f;
        pixelOriginY = (mc.displayHeight - H * pixelScale) * .5f;
        pointerX = Mouse.isCreated() ? pixelToMenuX(Mouse.getX() + .5f) : logicalX(mouseX);
        pointerY = Mouse.isCreated() ? pixelToMenuY(mc.displayHeight - Mouse.getY() - .5f) : logicalY(mouseY);
        hits.clear();
        tip = null;
        pageScroll += (pageScrollTarget - pageScroll) * (SETTINGS.motion ? Math.min(1, delta * 16) : 1);

        try {
        if (mc.theWorld == null) drawDefaultBackground();
        Draw.beginFrame();
        alpha = reveal * SETTINGS.opacity;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(pixelOriginX / guiDisplayScale(), pixelOriginY / guiDisplayScale(), 0);
            GL11.glScalef(pixelScale / guiDisplayScale(), pixelScale / guiDisplayScale(), 1);
            float extent = 2 * Math.max(mc.displayWidth, mc.displayHeight) / pixelScale;
            Draw.dimOutside(0, 0, W, H, CORNER, extent, Draw.alpha(OUTSIDE_DIM, reveal));
            Draw.shadowOutside(0, 0, W, H, CORNER, c(0x90000000));
        } finally {
            GL11.glPopMatrix();
        }
        if (mc.theWorld != null) WatermarkRenderer.render(true);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(pixelOriginX / guiDisplayScale(), pixelOriginY / guiDisplayScale(), 0);
            GL11.glScalef(pixelScale / guiDisplayScale(), pixelScale / guiDisplayScale(), 1);
            alpha = reveal * SETTINGS.opacity;
            drawShell();
            drawNavigation();
            drawToolbar();
            float steady = alpha;
            alpha *= SETTINGS.motion ? .32f + .68f * ease(now, pageChanged, 160) : 1;
            drawPage(now);
            alpha = steady;
            if (popup == null) drawPreviewToast(now);
            if (popup != null) {
                hits.clear();
                drawPopup(now, popup);
            }
            if (tip != null && popup == null) drawTooltip();
        } finally {
            GL11.glPopMatrix();
        }
        } finally {
            Draw.endFrame();
        }
    }

    private float displayScaleValue;
    private long displayScaleFrame = -1;

    private float guiDisplayScale() {
        if (displayScaleFrame != lastFrame) {
            displayScaleFrame = lastFrame;
            displayScaleValue = new ScaledResolution(mc).getScaleFactor();
        }
        return displayScaleValue;
    }

    private void drawShell() {
        Draw.round(0, 0, W, H, CORNER, c(GLASS_UNDERCOAT));
        Draw.round(0, 0, W, H, CORNER, c(PANEL));
        Draw.round(RAIL_WIDTH, 0, W - RAIL_WIDTH, H, CORNER, c(CONTENT_FRAME));
        Draw.rect(RAIL_WIDTH, 56, W - RAIL_WIDTH - 12, 1, c(CARD_LINE));
        Draw.outline(0, 0, W, H, CORNER, .8f, c(SHEET_BORDER));
    }

    // ------------------------------------------------------------------
    // navigation
    // ------------------------------------------------------------------

    private void drawNavigation() {
        logo(15, 12, 30);
        Draw.bold("Zomrat", 53, 11, FONT_TITLE, c(TEXT));
        Draw.text("Minecraft Zombies", 53, 31, FONT_TINY, c(MUTED));
        Draw.rect(10, 56, 137, 1, c(SHEET_BORDER));
        Draw.bold("AIMBOT", 16, 67, FONT_TINY, c(CAPTION));
        nav("Rage", Page.RAGE.symbol, 83, page == Page.RAGE, false, () -> select(Page.RAGE));
        Draw.bold("COMMON", 16, 170, FONT_TINY, c(CAPTION));
        nav("Render", Page.RENDER.symbol, 182, page == Page.RENDER, false, () -> select(Page.RENDER));
        nav("Player", Page.PLAYER.symbol, 218, page == Page.PLAYER, false, () -> select(Page.PLAYER));
        nav("Theme", Page.THEME.symbol, 254, page == Page.THEME, false, () -> select(Page.THEME));
        nav("HUD", Page.HUD.symbol, 290, page == Page.HUD, false, () -> select(Page.HUD));
        nav("Configs", Page.CONFIGS.symbol, 326, page == Page.CONFIGS, false, () -> select(Page.CONFIGS));

        float accountY = H - 50;
        Draw.rect(10, accountY - 8, 137, 1, c(SHEET_BORDER));
        float hover = hover("account", 8, accountY, 141, 41);
        Draw.round(8, accountY, 141, 41, 9, c(Draw.alpha(HOVER, hover)));
        avatar(15, accountY + 9, 28);
        Draw.bold(fit(profile(), FONT_SMALL, 83), 50, accountY + 7, FONT_SMALL, c(TEXT));
        Draw.text("Local settings", 50, accountY + 22, FONT_TINY, c(MUTED));
        MenuIcons.right(141, accountY + 23, c(ITEM_TEXT));
        click(8, accountY, 141, 41, this::profilePopup);
    }

    private void logo(float x, float y, float size) {
        Draw.round(x, y, size, size, 7, c(ACTION));
        float textSize = size * .52f;
        Draw.bold("ZR", x + (size - Draw.boldWidth("ZR", textSize)) * .5f, y + size * .21f, textSize, c(TEXT));
    }

    private void avatar(float x, float y, float size) {
        Draw.round(x, y, size, size, size / 2, c(ACTION));
        String code = profile().trim();
        int end = code.offsetByCodePoints(0, Math.min(2, code.codePointCount(0, code.length())));
        String initials = code.substring(0, end).toUpperCase(Locale.ROOT);
        float font = size * .38f;
        Draw.bold(initials, x + (size - Draw.boldWidth(initials, font)) / 2, y + size * .25f, font, c(TEXT));
        Draw.outline(x, y, size, size, size / 2, 1, c(SHEET_BORDER));
    }

    private void nav(String label, int symbol, float y, boolean active, boolean nested, Runnable callback) {
        float x = nested ? 21 : 8;
        float w = 150 - x;
        float fade = animate("nav:" + label, active ? 1 : hovered(x, y, w, 30) ? .55f : 0);
        Draw.round(x, y, w, 30, ITEM_RADIUS, c(Draw.alpha(HOVER, fade)));
        MenuIcons.draw(symbol, x + 9, y + 7.5f, 15, c(active ? accent() : ITEM_TEXT));
        if (active) Draw.boldCenteredY(label, x + 31, y, 30, FONT_SMALL, c(TEXT));
        else Draw.textCenteredY(label, x + 31, y, 30, FONT_SMALL, c(ITEM_TEXT));
        click(x, y, w, 30, callback);
    }

    // ------------------------------------------------------------------
    // toolbar
    // ------------------------------------------------------------------

    private String activeConfigName() {
        if (selectedConfig >= 0 && selectedConfig < configs.size()) return configs.get(selectedConfig);
        return configs.isEmpty() ? "Default" : configs.get(0);
    }

    private void drawToolbar() {
        String config = activeConfigName();
        float over = hover("toolbar:config", 169, 13, 143, 30);
        glass(169, 13, 143, 30, ITEM_RADIUS, Draw.mix(ACTION, ACTION_HOVERED, over), SHEET_BORDER);
        MenuIcons.draw(MenuIcons.SAVE, 179, 22, 11, c(TEXT));
        Draw.rect(203, 17, 1, 22, c(SHEET_BORDER));
        Draw.boldCenteredY(fit(config, FONT_SMALL, 82), 215, 13, 30, FONT_SMALL, c(Draw.mix(ITEM_TEXT, TEXT, over)));
        MenuIcons.chevron(297, 28, 3.5f, false, c(MUTED));
        click(169, 13, 143, 30, () -> { select(Page.CONFIGS); popup = null; });

        if (page == Page.RAGE) {
            over = hover("toolbar:weapon", 327, 13, 132, 30);
            glass(327, 13, 132, 30, ITEM_RADIUS, FIELD,
                    Draw.mix(SHEET_BORDER, Draw.alpha(accentHovered(), .47f), over));
            MenuIcons.draw(MenuIcons.CROSSHAIRS, 337, 22, 11, c(Draw.mix(MUTED, TEXT, over)));
            Draw.textCenteredY(fit("枪械 " + WEAPONS[SETTINGS.rageWeapon], FONT_SMALL, 94), 354, 13, 30,
                    FONT_SMALL, c(Draw.mix(ITEM_TEXT, TEXT, over)));
            MenuIcons.chevron(449, 28, 3.5f, false, c(MUTED));
            click(327, 13, 132, 30, this::weaponPopup);
        } else {
            over = hover("toolbar:scale", 327, 13, 84, 30);
            glass(327, 13, 84, 30, ITEM_RADIUS, FIELD,
                    Draw.mix(SHEET_BORDER, Draw.alpha(accentHovered(), .47f), over));
            Draw.textCenteredY(MenuSettings.MENU_SCALES[menuScaleIndex()] + "%", 340, 13, 30, FONT_SMALL,
                    c(Draw.mix(ITEM_TEXT, TEXT, over)));
            MenuIcons.chevron(395, 28, 3.5f, false, c(MUTED));
            click(327, 13, 84, 30, this::scalePopup);
        }
        iconButton(MenuIcons.SEARCH, W - 40, 14, "Find a page", this::navigationPopup);
    }

    private void iconButton(int symbol, float x, float y, String label, Runnable callback) {
        float hover = hover("icon:" + label, x, y, 26, 27);
        Draw.round(x, y, 26, 27, ITEM_RADIUS, c(Draw.alpha(HOVER, hover)));
        MenuIcons.draw(symbol, x + 6, y + 7, 14, c(Draw.mix(ITEM_TEXT, TEXT, hover)));
        if (popup == null && hovered(x, y, 26, 27)) tip = label;
        click(x, y, 26, 27, callback);
    }

    private void scalePopup() {
        float x = 326, y = 42;
        showPopup(x, y, 116, 100, () -> {
            for (int i = 0; i < MenuSettings.MENU_SCALES.length; i++) {
                final int index = i;
                popupLink(MenuSettings.MENU_SCALES[i] + "%", x + 5, y + 6 + i * 29, 106, 28,
                        menuScaleIndex() == i, () -> {
                            setMenuScaleIndex(index);
                            popup = null;
                        });
            }
        });
    }

    private void weaponPopup() {
        float x = 326, y = 42, w = 150;
        showPopup(x, y, w, WEAPONS.length * 29 + 12, () -> {
            for (int i = 0; i < WEAPONS.length; i++) {
                final int index = i;
                popupLink(WEAPONS[i], x + 5, y + 6 + i * 29, w - 10, 28, SETTINGS.rageWeapon == i, () -> {
                    selectWeapon(index);
                    popup = null;
                });
            }
        });
    }
    private void navigationPopup() {
        float w = 240, x = W - w - 13, y = 47;
        navigationQuery = "";
        showPopup(x, y, w, 200, () -> {
            Draw.bold("Find a page", x + 12, y + 9, FONT_BODY, c(TEXT));
            entry(x + 9, y + 35, w - 18, navigationQuery, "Search", s -> navigationQuery = s);
            String query = navigationQuery.trim().toLowerCase(Locale.ROOT);
            int count = 0;
            for (Page result : Page.values()) {
                if (!result.title.toLowerCase(Locale.ROOT).contains(query)) continue;
                popupLink(result.title, x + 8, y + 64 + count++ * 26, w - 16, 25, result == page, () -> {
                    select(result);
                    popup = null;
                    editor.blur();
                });
            }
            if (count == 0) Draw.text("No matching pages", x + 13, y + 75, 13, c(MUTED));
        });
        editTarget = s -> navigationQuery = s;
        fieldX = x + 9;
        fieldY = y + 35;
        editor.focus("", 0, 210);
    }

    private void popupLink(String label, float x, float y, float w, float h, boolean checked, Runnable callback) {
        float hover = hover("pop:" + label, x, y, w, h);
        if (checked) MenuIcons.draw(MenuIcons.CHECK, x + 7, y + 8, 12, c(accent()));
        Draw.textCenteredY(label, x + 24, y, h, FONT_SMALL, c(checked ? TEXT : Draw.mix(ITEM_TEXT, TEXT, hover)));
        click(x, y, w, h, callback);
    }

    // ------------------------------------------------------------------
    // pages
    // ------------------------------------------------------------------

    private void drawPage(long now) {
        pageScrollTarget = Math.max(0, Math.min(pageMaxScroll, pageScrollTarget));
        clipMenu(RAIL_WIDTH + 1, 57, W - RAIL_WIDTH - 2, H - 58);
        GL11.glPushMatrix();
        GL11.glTranslatef(0, -pageScroll, 0);
        hitOffsetY = -pageScroll;
        pageMaxScroll = 0;
        switch (page) {
            case RAGE: ragePage(); break;
            case RENDER: modulePage("RENDER", renderModules); break;
            case PLAYER: modulePage("PLAYER", playerModules); break;
            case THEME: themePage(); break;
            case HUD: hudPage(); break;
            case CONFIGS: configsPage(); break;
        }
        GL11.glPopMatrix();
        hitOffsetY = 0;
        if (page == Page.RAGE) {
            float sidebar = SETTINGS.weaponCollapsed ? WEAPON_COLLAPSED : WEAPON_W;
            weaponSidebar(167, 84, sidebar);
        }
        unclipMenu();
        if (pageMaxScroll > 1) scrollbar();
    }

    private void clipMenu(float x, float y, float w, float h) {
        float s = pixelScale;
        int left = (int) Math.floor(pixelOriginX + x * s);
        int right = (int) Math.ceil(pixelOriginX + (x + w) * s);
        int bottom = (int) Math.floor(mc.displayHeight - (pixelOriginY + (y + h) * s));
        int top = (int) Math.ceil(mc.displayHeight - (pixelOriginY + y * s));
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(left, bottom, Math.max(0, right - left), Math.max(0, top - bottom));
    }

    private void unclipMenu() {
        GL11.glPopAttrib();
    }

    private void scrollbar() {
        float x = W - 7;
        float trackTop = 64, trackBottom = H - 8;
        float ratio = (H - 64) / (H - 64 + pageMaxScroll);
        float barHeight = Math.max(28, (trackBottom - trackTop) * ratio);
        float progress = pageMaxScroll <= 0 ? 0 : Math.min(1, pageScroll / pageMaxScroll);
        float y = trackTop + (trackBottom - trackTop - barHeight) * progress;
        Draw.round(x, trackTop, 2, trackBottom - trackTop, 1, c(Draw.alpha(SHEET_BORDER, .35f)));
        Draw.round(x, y, 2, barHeight, 1, c(Draw.alpha(accent(), .7f)));
    }

    private List<Property<?>> visibleProperties(Module module) {
        List<Property<?>> list = new ArrayList<>();
        if (module == null) return list;
        List<Property<?>> properties = Zomrat.propertyManager.properties.get(module.getClass());
        if (properties == null) return list;
        for (Property<?> property : properties) {
            if (property.isVisible()) list.add(property);
        }
        return list;
    }

    private void ragePage() {
        List<RowWidget> rows = new ArrayList<>();
        if (rageModule != null) {
            rows.add(p -> switchRow(p, "Enabled", rageModule.isEnabled(), () -> {
                rageModule.toggle();
                changed();
            }));
            for (Property<?> property : rageProperties()) {
                rows.add(p -> propertyRow(p, property));
            }
        }
        float sidebar = SETTINGS.weaponCollapsed ? WEAPON_COLLAPSED : WEAPON_W;
        float x = 167 + sidebar + 14;
        float width = W - 24 - x;
        presetPanel(x, width);
        flowIn(x, width, "RAGE", rows, 84 + 4 * ROW_H + 34);
    }

    /** Neverlose weapon sidebar: 34px rows, selected card + accent bar, collapsible to abbreviations. */
    private void weaponSidebar(float x, float y, float w) {
        boolean collapsed = SETTINGS.weaponCollapsed;
        Draw.bold(collapsed ? "WP" : "WEAPON PRESETS", x + 11, y - 16, FONT_TINY, c(CAPTION));
        if (!collapsed && hovered(x + 8, y - 22, w - 34, 20)) tip = "Per-weapon aimbot settings";
        float toggle = hover("weapons:toggle", x + w - 26, y - 24, 22, 22);
        MenuIcons.chevron(x + w - 16, y - 11, 3.5f, !collapsed, c(Draw.mix(MUTED, TEXT, toggle)));
        click(x + w - 26, y - 24, 22, 22, () -> {
            SETTINGS.weaponCollapsed = !collapsed;
            SETTINGS.save();
        });
        glass(x, y, w, WEAPONS.length * WEAPON_ROW_H + 10, PANEL_RADIUS, CARD, CARD_BORDER);
        for (int i = 0; i < WEAPONS.length; i++) {
            final int index = i;
            float rowY = y + 5 + i * WEAPON_ROW_H;
            boolean selected = SETTINGS.rageWeapon == i;
            float over = hover("weapon:" + i, x + 4, rowY, w - 8, 30);
            if (selected) {
                Draw.round(x + 4, rowY, w - 8, 30, ITEM_RADIUS, c(FIELD));
                Draw.round(x + 9, rowY + 6, 2.5f, 18, 1.25f, c(accent()));
            } else if (over > .01f) {
                Draw.round(x + 4, rowY, w - 8, 30, ITEM_RADIUS,
                        c(Draw.alpha(HOVER, .85f * over)));
            }
            if (collapsed) {
                String shortName = WEAPON_SHORT[i];
                Draw.textCenteredY(shortName,
                        x + (w - Draw.width(shortName, FONT_SMALL)) * .5f, rowY, 30, FONT_SMALL,
                        c(selected ? TEXT : ITEM_TEXT));
            } else {
                Draw.textCenteredY(fit(WEAPONS[i], FONT_SMALL, w - 34), x + 16, rowY, 30, FONT_SMALL,
                        c(selected ? TEXT : ITEM_TEXT));
            }
            click(x + 4, rowY, w - 8, 30, () -> selectWeapon(index));
        }
    }

    private void selectWeapon(int index) {
        if (SETTINGS.rageWeapon == index) return;
        RagePresets.get().capture(weaponKey());
        SETTINGS.rageWeapon = index;
        SETTINGS.save();
        RagePresets.get().applyActive(weaponKey());
        pageScroll = 0;
        pageScrollTarget = 0;
    }

    private String weaponKey() {
        return WEAPON_KEYS[Math.max(0, Math.min(WEAPON_KEYS.length - 1, SETTINGS.rageWeapon))];
    }

    /** Single-column variant of flow() used next to the weapon sidebar. */
    private void flowIn(float x, float width, String title, List<RowWidget> rows, float startY) {
        int perPanel = 6;
        int panels = Math.max(1, (rows.size() + perPanel - 1) / perPanel);
        float bottom = 0;
        for (int panelIndex = 0; panelIndex < panels; panelIndex++) {
            int start = panelIndex * perPanel;
            int count = Math.min(perPanel, rows.size() - start);
            String caption = panelIndex == 0 ? title : title + " " + (panelIndex + 1);
            float y = startY + panelIndex * (6 * ROW_H + 34);
            Panel p = panelAt(caption, x, y, width, count);
            for (int i = 0; i < count; i++) {
                rows.get(start + i).draw(p);
            }
            bottom = Math.max(bottom, y + Math.max(1, count) * ROW_H);
        }
        pageMaxScroll = Math.max(0, bottom - (H - 24));
    }

    private void presetPanel(float x, float width) {
        Panel p = panelAt("PRESETS", x, 84, width, 4);
        String weapon = weaponKey();
        List<RagePresets.Preset> presets = RagePresets.get().forWeapon(weapon);
        RagePresets.Preset active = RagePresets.get().activePreset(weapon);
        String[] names = new String[presets.size() + 1];
        names[0] = "None";
        for (int i = 0; i < presets.size(); i++) names[i + 1] = presets.get(i).name;
        int index = active == null ? 0 : presets.indexOf(active) + 1;
        select(p.row("Preset"), names, index, n -> {
            if (n == 0) RagePresets.get().clearActive(weapon);
            else RagePresets.get().select(weapon, presets.get(n - 1).name);
        });
        action(p.row("Create preset"), "Create", this::createPresetPopup);
        action(p.row("Rename preset"), "Rename", this::renamePresetPopup);
        action(p.row("Delete preset"), "Delete", this::deletePreset);
    }

    private void createPresetPopup() {
        String weapon = weaponKey();
        float x = 250, y = 200, w = 300, h = 120;
        final String[] name = {"Preset " + (RagePresets.get().forWeapon(weapon).size() + 1)};
        showPopup(x, y, w, h, () -> {
            Draw.bold("New weapon preset", x + 13, y + 10, FONT_BODY, c(TEXT));
            Draw.text("Weapon: " + WEAPONS[SETTINGS.rageWeapon], x + 13, y + 27, FONT_TINY, c(MUTED));
            entry(x + 12, y + 44, w - 24, name[0], "Preset name", s -> name[0] = s);
            action(new Row("Create", x, y + 78, w / 2f + 4), "Create", () -> {
                if (name[0] == null || name[0].trim().isEmpty()) return;
                RagePresets.Preset preset = RagePresets.get().create(weapon, name[0].trim());
                popup = null;
                message("Preset", "Created \"" + preset.name + "\" for " + WEAPONS[SETTINGS.rageWeapon] + ".");
            });
            action(new Row("Cancel", x + w / 2f, y + 78, w / 2f), "Cancel", () -> popup = null);
        });
        editTarget = s -> name[0] = s;
        fieldX = x + 12;
        fieldY = y + 44;
        editor.focus(name[0], name[0].length(), w - 24);
    }

    private void renamePresetPopup() {
        String weapon = weaponKey();
        RagePresets.Preset active = RagePresets.get().activePreset(weapon);
        if (active == null) {
            message("Preset", "Select a preset first.");
            return;
        }
        float x = 250, y = 200, w = 300, h = 120;
        final String[] name = {active.name};
        showPopup(x, y, w, h, () -> {
            Draw.bold("Rename preset", x + 13, y + 10, FONT_BODY, c(TEXT));
            Draw.text("Weapon: " + WEAPONS[SETTINGS.rageWeapon], x + 13, y + 27, FONT_TINY, c(MUTED));
            entry(x + 12, y + 44, w - 24, name[0], "Preset name", s -> name[0] = s);
            action(new Row("Rename", x, y + 78, w / 2f + 4), "Rename", () -> {
                if (name[0] == null || name[0].trim().isEmpty()) return;
                RagePresets.get().rename(active, name[0].trim());
                popup = null;
                message("Preset", "Renamed to \"" + active.name + "\".");
            });
            action(new Row("Cancel", x + w / 2f, y + 78, w / 2f), "Cancel", () -> popup = null);
        });
        editTarget = s -> name[0] = s;
        fieldX = x + 12;
        fieldY = y + 44;
        editor.focus(name[0], name[0].length(), w - 24);
    }

    private void deletePreset() {
        String weapon = weaponKey();
        RagePresets.Preset active = RagePresets.get().activePreset(weapon);
        if (active == null) {
            message("Preset", "Select a preset first.");
            return;
        }
        RagePresets.get().delete(active);
        message("Preset", "Deleted \"" + active.name + "\".");
    }
    /** Same tab logic as the Classic Rage category: global row set, or one weapon's range/smooth/delay rows. */
    private List<Property<?>> rageProperties() {
        List<Property<?>> result = new ArrayList<>();
        String prefix = WEAPON_KEYS[Math.max(0, Math.min(WEAPON_KEYS.length - 1, SETTINGS.rageWeapon))];
        for (Property<?> property : visibleProperties(rageModule)) {
            String name = property.getName();
            boolean weaponSpecific = name.endsWith("Range") || name.endsWith("Smooth") || name.endsWith("Delay")
                    || name.endsWith("Hitbox") || name.endsWith("Prediction") || name.endsWith("SwapRange");
            if (name.equals("FireDelay(ms)") || name.equals("PredictDelay(ms)") || name.equals("SwapDelay(ms)")
                    || name.equals("Prediction")) {
                weaponSpecific = false;
            }
            if (SETTINGS.rageWeapon == 0) {
                if (!weaponSpecific || name.startsWith("global")) result.add(property);
            } else if (weaponSpecific && name.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))) {
                result.add(property);
            }
        }
        return result;
    }
    private void modulePage(String title, List<Module> modules) {
        List<RowWidget> rows = new ArrayList<>();
        for (Module module : modules) {
            if (module == null) continue;
            rows.add(p -> moduleRow(p, module));
        }
        flow(title, rows);
    }

    private void themePage() {
        List<RowWidget> rows = new ArrayList<>();
        for (Property<?> property : visibleProperties(themeModule)) {
            rows.add(p -> propertyRow(p, property));
        }
        flow("THEME", rows);
    }
    private static final String[] POSITIONS = {"Top-Right", "Top-Left", "Bottom-Right", "Bottom-Left",
            "Top-Center", "Bottom-Center"};
    private static final float[][] POSITION_XY = {{1, 0}, {0, 0}, {1, 1}, {0, 1}, {.5f, 0}, {.5f, 1}};
    private static final String[] WATERMARK_FIELDS = {"FPS", "Time", "Profile", "Brand", "Username",
            "Ping", "Speed", "CPU", "Memory", "Custom"};

    private int positionIndex() {
        for (int i = 0; i < POSITION_XY.length; i++) {
            if (Math.abs(POSITION_XY[i][0] - SETTINGS.watermarkX) < .01F
                    && Math.abs(POSITION_XY[i][1] - SETTINGS.watermarkY) < .01F) return i;
        }
        return 0;
    }

    private void hudPage() {
        List<RowWidget> rows = new ArrayList<>();
        rows.add(p -> switchRow(p, "Watermark", SETTINGS.watermarkEnabled, () -> {
            SETTINGS.watermarkEnabled = !SETTINGS.watermarkEnabled;
            changed();
        }));
        rows.add(p -> select(p.row("Position"), POSITIONS, positionIndex(), n -> {
            SETTINGS.watermarkX = POSITION_XY[n][0];
            SETTINGS.watermarkY = POSITION_XY[n][1];
            changed();
        }));
        rows.add(p -> select(p.row("Density"), DENSITY, SETTINGS.style, n -> {
            SETTINGS.style = n;
            changed();
        }));
        rows.add(p -> slider(p.row("Opacity"), (SETTINGS.watermarkOpacity - .25F) / .75F, 25, 100, "%",
                n -> SETTINGS.watermarkOpacity = .25F + .75F * n));
        rows.add(p -> slider(p.row("Scale"), (SETTINGS.watermarkScale - .25F) / 1.75F, 25, 200, "%",
                n -> SETTINGS.watermarkScale = .25F + 1.75F * n));
        rows.add(p -> colorRow(p.row("Color"),
                SETTINGS.watermarkColor == 0 ? accent() : SETTINGS.watermarkColor, 0,
                n -> SETTINGS.watermarkColor = n, () -> SETTINGS.watermarkColor = 0));
        rows.add(p -> entryRow(p.row("Custom text"), SETTINGS.watermarkText, "Optional text",
                s -> SETTINGS.watermarkText = s));
        for (int i = 0; i < WATERMARK_FIELDS.length; i++) {
            final int bit = i;
            rows.add(p -> switcher(p.row(WATERMARK_FIELDS[bit]),
                    (SETTINGS.watermarkFields & (1 << bit)) != 0,
                    () -> {
                        SETTINGS.watermarkFields ^= 1 << bit;
                        changed();
                    }));
        }
        flow("WATERMARK", rows);
    }

    private void configsPage() {
        Panel actions = panel("ACTIONS", 1, 0, 4);
        action(actions.row("Save current"), "Save", this::saveCurrentConfig);
        action(actions.row("Save as new"), "Create", this::newConfigPopup);
        action(actions.row("Delete selected"), "Delete", this::deleteSelectedConfig);
        action(actions.row("Refresh list"), "Refresh", () -> {
            configs = ConfigManager.getConfigs();
        RagePresets.get().applyOnFirstOpen(weaponKey());
            if (selectedConfig >= configs.size()) selectedConfig = configs.size() - 1;
            message("Configurations", "The preset list was refreshed.");
        });

        // Presets flow in the left column, then continue on the right below ACTIONS.
        int[][] slots = {{0, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}, {0, 3}};
        int index = 0;
        float bottom = 0;
        if (configs.isEmpty()) {
            Panel p = panel("PRESETS", 0, 0, 1);
            notFoundRow(p, "No configurations yet");
            pageMaxScroll = 0;
            return;
        }
        for (int slot = 0; slot < slots.length && index < configs.size(); slot++) {
            int count = Math.min(6, configs.size() - index);
            Panel p = panel(slot == 0 ? "PRESETS" : "PRESETS " + (slot + 1), slots[slot][0], slots[slot][1], count);
            for (int i = 0; i < count; i++) {
                configRow(p, configs.get(index + i), index + i);
            }
            index += count;
            bottom = Math.max(bottom, panelBottom(slots[slot][0], slots[slot][1], count));
        }
        pageMaxScroll = Math.max(0, bottom - (H - 24));
    }

    private void notFoundRow(Panel p, String text) {
        Row row = p.row(text);
        row.title(20);
        Draw.textCenteredY(text, row.x + 12, row.y, ROW_H, FONT_SMALL, c(MUTED));
    }

    private void configRow(Panel p, String name, int index) {
        Row r = p.row(name);
        boolean active = index == selectedConfig;
        r.title(58);
        Draw.textCenteredY(fit(name, FONT_SMALL, r.w - 70), r.x + 12, r.y, ROW_H, FONT_SMALL, c(active ? TEXT : ITEM_TEXT));
        if (active) MenuIcons.draw(MenuIcons.CHECK, r.x + r.w - 30, r.y + 13, 11, c(accent()));
        click(r.x + 5, r.y + 2, r.w - 10, 32, () -> {
            selectedConfig = index;
            ConfigManager.loadConfig(name);
            message("Configuration", "\"" + name + "\" loaded.");
        });
    }

    private void flow(String title, List<RowWidget> rows) {
        int perPanel = 6;
        int panels = Math.max(1, (rows.size() + perPanel - 1) / perPanel);
        float bottom = 0;
        for (int panelIndex = 0; panelIndex < panels; panelIndex++) {
            int column = panelIndex % 2;
            int tier = panelIndex / 2;
            int start = panelIndex * perPanel;
            int count = Math.min(perPanel, rows.size() - start);
            String caption = panelIndex == 0 ? title : title + " " + (panelIndex + 1);
            Panel p = panel(caption, column, tier, count);
            for (int i = 0; i < count; i++) {
                rows.get(start + i).draw(p);
            }
            bottom = Math.max(bottom, panelBottom(column, tier, count));
        }
        pageMaxScroll = Math.max(0, bottom - (H - 24));
    }

    private float panelY(int tier) {
        return 84 + tier * (6 * ROW_H + 34);
    }

    private float panelBottom(int column, int tier, int rows) {
        return panelY(tier) + Math.max(1, rows) * ROW_H;
    }

    // ------------------------------------------------------------------
    // panels and rows
    // ------------------------------------------------------------------

    private Panel panel(String title, int column, int tier, int rows) {
        float x = column == 0 ? 167 : 484;
        float w = column == 0 ? 307 : 303;
        return panelAt(title, x, panelY(tier), w, rows);
    }

    private Panel panelAt(String title, float x, float y, float w, int rows) {
        Draw.bold(title, x + 11, y - 16, FONT_TINY, c(CAPTION));
        glass(x, y, w, Math.max(1, rows) * ROW_H - 1, PANEL_RADIUS, CARD, CARD_BORDER);
        return new Panel(x, y, w);
    }

    private final class Panel {
        private final float x, y, w;
        private int count;

        Panel(float x, float y, float w) { this.x = x; this.y = y; this.w = w; }

        Row row(String name) {
            float top = y + count * ROW_H;
            if (count > 0) Draw.rect(x + 11, top, w - 22, 1f, c(Draw.mix(CARD_LINE, SHEET_BORDER, .35f)));
            count++;
            return new Row(name, x, top, w);
        }
    }

    private final class Row {
        final String name;
        final float x, y, w;

        Row(String name, float x, float y, float w) {
            this.name = name; this.x = x; this.y = y; this.w = w;
        }

        void title(float reserved) {
            Draw.textCenteredY(fit(name, FONT_SMALL, w - reserved - 26), x + 12, y, ROW_H, FONT_SMALL, c(ITEM_TEXT));
        }

        float right(float width) { return x + w - 11 - width; }
    }

    // ------------------------------------------------------------------
    // widgets
    // ------------------------------------------------------------------

    private void switchRow(Panel p, String name, boolean enabled, Runnable change) {
        switcher(p.row(name), enabled, change);
    }

    private void moduleRow(Panel p, Module module) {
        Row r = p.row(module.getName());
        r.title(56);
        Draw.textCenteredY(fit(module.getName(), FONT_SMALL, r.w - 82), r.x + 12, r.y, ROW_H, FONT_SMALL,
                c(module.isEnabled() ? TEXT : ITEM_TEXT));
        MenuIcons.right(r.x + r.w - 56, r.y + 18.5f, c(MUTED));
        click(r.x + 5, r.y + 2, r.w - 42, 32, () -> moduleSettingsPopup(module));
        switchAt(r, module.isEnabled(), () -> {
            module.toggle();
            changed();
        });
    }

    private void switcher(Row r, boolean enabled, Runnable change) {
        r.title(33);
        switchAt(r, enabled, change);
        click(r.x + 5, r.y + 2, r.w - 10, 32, change);
    }

    private void switchAt(Row r, boolean enabled, Runnable change) {
        float x = r.right(30), y = r.y + 10.5f;
        float t = animate("switch:" + r.name + '@' + x + '/' + y, enabled ? 1 : 0, 180);
        Draw.round(x, y, 30, 16, 8, c(Draw.mix(TOGGLE_OFF, accent(), t)));
        Draw.outline(x, y, 30, 16, 8, .8f, c(Draw.mix(CARD_BORDER, Draw.alpha(accentHovered(), .65f), t)));
        Draw.round(x + 2 + 14 * t, y + 2, 12, 12, 6, c(Draw.mix(CAPTION, TEXT, t)));
        click(x - 2, r.y + 7, 34, 23, change);
    }

    private static final float SLIDER_VALUE_WIDTH = 45;
    private static final float SLIDER_VALUE_HEIGHT = 19;

    private void slider(Row r, float amount, int minimum, int maximum, String suffix, Consumer<Float> change) {
        float total = r.w > 250 ? 134 : 104;
        r.title(total);
        float x = r.right(total), y = r.y + 18.5f;
        float track = total - SLIDER_VALUE_WIDTH - 10;
        String id = "slider:" + r.name + '@' + x + '/' + y;
        float t = animate(id, amount, 90);
        Draw.round(x, y - 2, track, 4, 2, c(SLIDER_TRACK));
        if (t > .002f) {
            float filled = track * t;
            Draw.glowOutside(x, y - 2, filled, 4, 2, c(Draw.alpha(accent(), .20f * clamp(filled / 6))));
            Draw.round(x, y - 2, filled, 4, 2, c(accent()));
        }
        float thumbX = x + track * t;
        float radius = 3.5f + .5f * hover(id + ":thumb", thumbX - 6, y - 7, 12, 14);
        Draw.round(thumbX - radius, y - radius, 2 * radius, 2 * radius, radius, c(TEXT));
        register(x - 6, r.y + 3, track + 12, 31, (px, py) -> {
            change.accept(clamp((px - x) / track));
            changed();
        }, true);
        sliderValue(x + track + 10, r.y + 9, amount, minimum, maximum, suffix, change);
    }

    private void sliderValue(float x, float y, float amount, int minimum, int maximum, String suffix,
                             Consumer<Float> change) {
        boolean active = editor.editingNumber() && x == fieldX && y == fieldY;
        float over = hover("value:" + x + '/' + y, x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT);
        int outline = fieldBorder(over);
        glass(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT, ITEM_RADIUS, FIELD, active ? accent() : outline);
        float value = minimum + amount * (maximum - minimum);
        boolean degrees = "°".equals(suffix);
        String number = degrees ? Float.toString(Math.round(value * 10) / 10f) : Integer.toString(Math.round(value));
        if (active) {
            editor.draw(number, x + 6, y, SLIDER_VALUE_WIDTH - 12, SLIDER_VALUE_HEIGHT, c(TEXT), c(accent()), c(HOVER));
        } else {
            String label = number + suffix;
            float left = x + (SLIDER_VALUE_WIDTH - Draw.width(label, FONT_TINY)) / 2;
            Draw.textCenteredY(label, left, y, SLIDER_VALUE_HEIGHT, FONT_TINY, c(Draw.mix(ITEM_TEXT, TEXT, over)));
            if (popup == null && hovered(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT)) tip = "Click to enter a value";
        }
        register(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT, (px, py) -> {
            fieldX = x;
            fieldY = y;
            editTarget = null;
            editor.focusNumber(number, px - x - 6, SLIDER_VALUE_WIDTH - 12,
                    typed -> commitSliderValue(typed, minimum, maximum, degrees, change));
        }, false);
    }

    private void commitSliderValue(String text, int minimum, int maximum, boolean degrees, Consumer<Float> change) {
        try {
            double typed = Double.parseDouble(text.replace(',', '.'));
            if (!Double.isFinite(typed)) return;
            double bounded = Math.max(minimum, Math.min(maximum, typed));
            int precision = degrees ? 10 : 1;
            float value = Math.round(bounded * precision) / (float) precision;
            change.accept((value - minimum) / (maximum - minimum));
            changed();
        } catch (NumberFormatException ignored) {
            // incomplete input keeps the current value
        }
    }

    // Float-friendly slider used by properties with fractional ranges (0.5 – 1.5 etc.).
    private void sliderF(Row r, float amount, float minimum, float maximum, String suffix, int decimals,
                         Consumer<Float> change) {
        float total = r.w > 250 ? 134 : 104;
        r.title(total);
        float x = r.right(total), y = r.y + 18.5f;
        float track = total - SLIDER_VALUE_WIDTH - 10;
        String id = "slider:" + r.name + '@' + x + '/' + y;
        float t = animate(id, amount, 90);
        Draw.round(x, y - 2, track, 4, 2, c(SLIDER_TRACK));
        if (t > .002f) {
            float filled = track * t;
            Draw.glowOutside(x, y - 2, filled, 4, 2, c(Draw.alpha(accent(), .20f * clamp(filled / 6))));
            Draw.round(x, y - 2, filled, 4, 2, c(accent()));
        }
        float thumbX = x + track * t;
        float radius = 3.5f + .5f * hover(id + ":thumb", thumbX - 6, y - 7, 12, 14);
        Draw.round(thumbX - radius, y - radius, 2 * radius, 2 * radius, radius, c(TEXT));
        register(x - 6, r.y + 3, track + 12, 31, (px, py) -> {
            change.accept(clamp((px - x) / track));
            changed();
        }, true);
        sliderValueF(x + track + 10, r.y + 9, amount, minimum, maximum, suffix, decimals, change);
    }

    private void sliderValueF(float x, float y, float amount, float minimum, float maximum, String suffix,
                              int decimals, Consumer<Float> change) {
        boolean active = editor.editingNumber() && x == fieldX && y == fieldY;
        float over = hover("value:" + x + '/' + y, x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT);
        glass(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT, ITEM_RADIUS, FIELD, active ? accent() : fieldBorder(over));
        float value = minimum + amount * (maximum - minimum);
        String number = String.format(Locale.ROOT, "%." + decimals + "f", value);
        if (active) {
            editor.draw(number, x + 6, y, SLIDER_VALUE_WIDTH - 12, SLIDER_VALUE_HEIGHT, c(TEXT), c(accent()), c(HOVER));
        } else {
            String label = number + suffix;
            float left = x + (SLIDER_VALUE_WIDTH - Draw.width(label, FONT_TINY)) / 2;
            Draw.textCenteredY(label, left, y, SLIDER_VALUE_HEIGHT, FONT_TINY, c(Draw.mix(ITEM_TEXT, TEXT, over)));
            if (popup == null && hovered(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT)) tip = "Click to enter a value";
        }
        register(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT, (px, py) -> {
            fieldX = x;
            fieldY = y;
            editTarget = null;
            editor.focusNumber(number, px - x - 6, SLIDER_VALUE_WIDTH - 12,
                    typed -> commitSliderValueF(typed, minimum, maximum, decimals, change));
        }, false);
    }

    private void commitSliderValueF(String text, float minimum, float maximum, int decimals, Consumer<Float> change) {
        try {
            double typed = Double.parseDouble(text.replace(',', '.'));
            if (!Double.isFinite(typed)) return;
            double bounded = Math.max(minimum, Math.min(maximum, typed));
            float precision = (float) Math.pow(10, decimals);
            float value = Math.round(bounded * precision) / precision;
            change.accept((value - minimum) / Math.max(0.0001f, maximum - minimum));
            changed();
        } catch (NumberFormatException ignored) {
            // incomplete input keeps the current value
        }
    }
    private int fieldBorder(float hover) {
        return Draw.mix(SHEET_BORDER, Draw.alpha(accentHovered(), .47f), hover);
    }

    private void select(Row r, String[] items, int selected, IntConsumer change) {
        int index = Math.max(0, Math.min(items.length - 1, selected));
        selector(r, items[index], () -> choices(r, items, index, change));
    }

    private void selector(Row r, String label, Runnable callback) {
        float w = r.w > 250 ? 134 : 104;
        r.title(w);
        float x = r.right(w), y = r.y + 7;
        float over = hover("select:" + r.name, x, y, w, 23);
        glass(x, y + 1.5f, w, 20, ITEM_RADIUS, FIELD, fieldBorder(over));
        Draw.textCenteredY(fit(label, FONT_SMALL, w - 25), x + 8, y, 23, FONT_SMALL, c(Draw.mix(ITEM_TEXT, TEXT, over)));
        MenuIcons.chevron(x + w - 9, y + 11.5f, 4, false, c(ITEM_TEXT));
        click(x, y - 4, w, 31, callback);
    }

    private void choices(Row r, String[] values, int initial, IntConsumer change) {
        float x = r.right(r.w > 250 ? 134 : 104);
        float popupHeight = values.length * 29 + 12;
        float y = Math.max(6, Math.min(H - popupHeight - 6, r.y + 18 - popupHeight / 2));
        int[] selected = {initial};
        showPopup(x, y, 134, popupHeight, () -> {
            for (int i = 0; i < values.length; i++) {
                final int index = i;
                float top = y + 6 + i * 29;
                boolean on = selected[0] == i;
                float hover = hover("item:" + values[i], x + 5, top, 124, 28);
                if (on) MenuIcons.draw(MenuIcons.CHECK, x + 11, top + 8.5f, 11, c(accent()));
                Draw.textCenteredY(fit(values[i], FONT_SMALL, 92), x + 28, top, 28, FONT_SMALL,
                        c(on ? TEXT : Draw.mix(ITEM_TEXT, TEXT, hover)));
                click(x + 5, top, 124, 28, () -> {
                    selected[0] = index;
                    change.accept(index);
                    changed();
                    popup = null;
                });
            }
        });
    }

    private void colorRow(Row r, int current, int resetColor, IntConsumer update, Runnable reset) {
        r.title(29);
        float x = r.right(29), y = r.y + 8;
        if ((current >>> 24) < 255) checker(x, y, 29, 21, 4);
        Draw.round(x, y, 29, 21, ITEM_RADIUS, c(current));
        Draw.outline(x, y, 29, 21, ITEM_RADIUS, .8f, c(SHEET_BORDER));
        click(r.x + 5, r.y + 2, r.w - 10, 32, () -> picker(x + 29 - 250, y + 24, current, resetColor, update, reset));
    }

    private void picker(float anchorX, float anchorY, int current, int resetColor, IntConsumer update, Runnable reset) {
        setPickerColor(current);
        float x = Math.max(5, Math.min(W - 255, anchorX));
        float y = Math.max(5, Math.min(H - 379, anchorY));
        showPopup(x, y, 250, 374, () -> {
            Draw.round(x + 67, y + 12, 80, 30, 7, c(FIELD));
            Draw.round(x + 74, y + 19, 16, 16, 6, c(pickerColor()));
            Draw.textCenteredY("Primary", x + 97, y + 12, 30, FONT_SMALL, c(TEXT));
            Draw.round(x + 160, y + 19, 16, 16, 6, c(resetColor));
            if (hovered(x + 153, y + 12, 30, 30)) Draw.outline(x + 154, y + 13, 28, 28, 8, 1, c(MUTED));
            click(x + 153, y + 12, 30, 30, () -> {
                setPickerColor(resetColor);
                reset.run();
                changed();
            });

            float sx = x + 13, sy = y + 55, sw = 224, sh = 196;
            int pure = Color.HSBtoRGB(hue, 1, 1);
            Draw.gradient(sx, sy, sw, sh, 7, c(0xffffffff), c(pure), false);
            Draw.gradient(sx, sy, sw, sh, 7, 0x00000000, c(ACTION), true);
            Draw.outline(sx, sy, sw, sh, 7, .8f, c(SHEET_BORDER));
            float cursorX = sx + saturation * sw - 6, cursorY = sy + (1 - value) * sh - 6;
            Draw.shadow(cursorX, cursorY, 12, 12, 6, c(0xb0000000));
            Draw.round(cursorX, cursorY, 12, 12, 6, c(pickerColor() | 0xff000000));
            Draw.outline(cursorX, cursorY, 12, 12, 6, 2, c(TEXT));
            register(sx, sy, sw, sh, (px, py) -> {
                saturation = clamp((px - sx) / sw);
                value = 1 - clamp((py - sy) / sh);
                setColor(update);
            }, true);

            float hy = y + 267;
            for (int i = 0; i < 6; i++) {
                Draw.gradient(sx + sw * i / 6, hy, sw / 6f, 11, 0,
                        c(Color.HSBtoRGB(i / 6f, 1, 1)), c(Color.HSBtoRGB((i + 1) / 6f, 1, 1)), false);
            }
            Draw.round(sx + hue * sw - 4, hy - 3, 8, 17, 3, c(TEXT));
            Draw.round(sx + hue * sw - 2, hy - 1, 4, 13, 2, c(pure));
            register(sx - 3, hy - 5, sw + 6, 21, (px, py) -> { hue = clamp((px - sx) / sw); setColor(update); }, true);

            float ay = y + 291;
            checker(sx, ay, sw, 11, 3);
            int rgb = pickerColor() & 0xffffff;
            Draw.gradient(sx, ay, sw, 11, 3, rgb, c(rgb | 0xff000000), false);
            Draw.round(sx + colorAlpha * sw - 7, ay - 2, 14, 14, 7, c(TEXT));
            Draw.round(sx + colorAlpha * sw - 5, ay, 10, 10, 5, c(rgb | 0xff000000));
            register(sx - 3, ay - 5, sw + 6, 21, (px, py) -> {
                colorAlpha = clamp((px - sx) / sw);
                setColor(update);
            }, true);

            Draw.rect(sx, y + 319, 224, 1, c(SHEET_BORDER));
            Draw.textCenteredY("HEX", sx + 2, y + 327, 30, FONT_TINY, c(ITEM_TEXT));
            glass(sx + 98, y + 327, 126, 30, 7, FIELD, SHEET_BORDER);
            String hex = String.format(Locale.ROOT, "#%06X%02X", rgb, Math.round(colorAlpha * 255));
            if (colorAlpha < 1) checker(sx + 106, y + 334, 16, 16, 4);
            Draw.round(sx + 106, y + 334, 16, 16, 5, c(pickerColor()));
            Draw.textCenteredY(hex, sx + 130, y + 327, 30, FONT_TINY, c(TEXT));
        });
    }

    private void setPickerColor(int color) {
        float[] hsv = Color.RGBtoHSB(color >> 16 & 255, color >> 8 & 255, color & 255, null);
        hue = hsv[0]; saturation = hsv[1]; value = hsv[2]; colorAlpha = (color >>> 24) / 255f;
    }

    private int pickerColor() {
        return Math.round(colorAlpha * 255) << 24 | Color.HSBtoRGB(hue, saturation, value) & 0xffffff;
    }

    private void setColor(IntConsumer update) {
        update.accept(pickerColor());
        changed();
    }

    private void checker(float x, float y, float w, float h, float radius) {
        Draw.round(x, y, w, h, radius, c(CHECKER_LIGHT));
        int size = 5;
        for (int row = 0; row < h; row += size) {
            for (int col = 0; col < w; col += size) {
                if (((row + col) / size & 1) == 0) {
                    float cw = Math.min(w - col, size), ch = Math.min(h - row, size);
                    if ((row >= radius && row + ch <= h - radius) || (col >= radius && col + cw <= w - radius)) {
                        Draw.rect(x + col, y + row, cw, ch, c(CHECKER_DARK));
                    } else {
                        for (float stripe = row; stripe < row + ch; stripe++) {
                            float vertical = Math.max(0, radius - Math.min(stripe + .5f, h - stripe - .5f));
                            float inset = radius - (float) Math.sqrt(Math.max(0, radius * radius - vertical * vertical));
                            float l = Math.max(col, inset), r = Math.min(col + cw, w - inset);
                            if (r > l) Draw.rect(x + l, y + stripe, r - l, Math.min(1, row + ch - stripe), c(CHECKER_DARK));
                        }
                    }
                }
            }
        }
    }

    private void action(Row r, String label, Runnable callback) {
        float w = r.w > 250 ? 126 : 104;
        r.title(w);
        float x = r.right(w), y = r.y + 7;
        float hover = hover("button:" + r.name, x, y, w, 23);
        control(x, y, w, 23, hover);
        Draw.textCenteredY(label, x + (w - Draw.width(label, FONT_SMALL)) * .5f, y, 23, FONT_SMALL,
                c(Draw.mix(ITEM_TEXT, TEXT, hover)));
        click(x, y - 4, w, 31, callback);
    }

    private void entryRow(Row r, String value, String placeholder, Consumer<String> update) {
        float w = r.w > 250 ? 134 : 104;
        r.title(w);
        entry(r.right(w), r.y + 7, w, value, placeholder, update);
    }

    private void entry(float x, float y, float w, String value, String placeholder, Consumer<String> update) {
        boolean active = editor.focused() && x == fieldX && y == fieldY;
        float hover = hover("input:" + x + '/' + y, x, y, w, 23);
        glass(x, y, w, 23, ITEM_RADIUS, Draw.mix(FIELD, FIELD_HOVERED, hover), active ? accent() : fieldBorder(hover));
        String text = value == null || value.isEmpty() ? placeholder : value;
        if (active) editor.draw(text, x + 7, y, w - 15, 23, c(TEXT), c(accent()), c(HOVER));
        else Draw.textCenteredY(fit(text, FONT_SMALL, w - 15), x + 7, y, 23, FONT_SMALL,
                c(value == null || value.isEmpty() ? MUTED : TEXT));
        register(x, y - 4, w, 31, (px, py) -> {
            editTarget = typed -> {
                update.accept(typed);
                changed();
            };
            fieldX = x;
            fieldY = y;
            editor.focus(value, px - x - 7, w - 15);
        }, false);
    }

    private void keyRow(Row r, Module module) {
        String name = KeyBindUtil.getKeyName(module.getKey());
        action(r, capturingKey && bindTarget == module ? "Press a key..." : name == null ? "Unbound" : name, () -> {
            captureClick = true;
            bindTarget = module;
            capturingKey = !capturingKey;
        });
    }

    // ------------------------------------------------------------------
    // property binding
    // ------------------------------------------------------------------

    private void propertyRow(Panel p, Property<?> property) {
        String name = property.getName();
        if (property instanceof BooleanProperty) {
            BooleanProperty booleanProperty = (BooleanProperty) property;
            switcher(p.row(name), booleanProperty.getValue(), () -> {
                booleanProperty.setValue(!booleanProperty.getValue());
                changed();
            });
        } else if (property instanceof FloatProperty) {
            FloatProperty floatProperty = (FloatProperty) property;
            float min = floatProperty.getMinimum();
            float max = floatProperty.getMaximum();
            float value = floatProperty.getValue();
            float amount = max > min ? Math.max(0, Math.min(1, (value - min) / (max - min))) : 0;
            float range = Math.max(0.0001f, max - min);
            int decimals = range < 5 ? 2 : range < 50 ? 1 : 0;
            sliderF(p.row(name), amount, min, max, "", decimals,
                    n -> floatProperty.setValue(min + n * (max - min)));
        } else if (property instanceof IntProperty) {
            IntProperty intProperty = (IntProperty) property;
            int min = intProperty.getMinimum();
            int max = intProperty.getMaximum();
            int value = intProperty.getValue();
            float amount = max > min ? Math.max(0, Math.min(1, (value - min) / (float) (max - min))) : 0;
            slider(p.row(name), amount, min, max, "", n -> intProperty.setValue(Math.round(min + n * (max - min))));
        } else if (property instanceof PercentProperty) {
            PercentProperty percentProperty = (PercentProperty) property;
            int min = percentProperty.getMinimum();
            int max = percentProperty.getMaximum();
            int value = percentProperty.getValue();
            float amount = max > min ? Math.max(0, Math.min(1, (value - min) / (float) (max - min))) : 0;
            slider(p.row(name), amount, min, max, "%", n -> percentProperty.setValue(Math.round(min + n * (max - min))));
        } else if (property instanceof ModeProperty) {
            ModeProperty modeProperty = (ModeProperty) property;
            select(p.row(name), modeProperty.getModes(), modeProperty.getValue(), modeProperty::setValue);
        } else if (property instanceof ColorProperty) {
            ColorProperty colorProperty = (ColorProperty) property;
            colorRow(p.row(name), colorProperty.getValue(), 0xFFFFFFFF,
                    n -> colorProperty.setValue(n), () -> colorProperty.setValue(0xFFFFFFFF));
        } else if (property instanceof TextProperty) {
            TextProperty textProperty = (TextProperty) property;
            entryRow(p.row(name), textProperty.getValue(), "", textProperty::setValue);
        } else if (property instanceof BoundsProperty) {
            BoundsProperty bounds = (BoundsProperty) property;
            float minimum = bounds.getMinimum();
            float maximum = bounds.getMaximum();
            float value = (bounds.getMin() - minimum) / Math.max(0.0001f, maximum - minimum);
            sliderF(p.row(name + " Min"), value, minimum, maximum, "", 1,
                    n -> bounds.setMin(minimum + n * (maximum - minimum)));
            float valueMax = (bounds.getMax() - minimum) / Math.max(0.0001f, maximum - minimum);
            sliderF(p.row(name + " Max"), valueMax, minimum, maximum, "", 1,
                    n -> bounds.setMax(minimum + n * (maximum - minimum)));
        }
    }

    // ------------------------------------------------------------------
    // popups
    // ------------------------------------------------------------------

    private void moduleSettingsPopup(Module module) {
        List<Property<?>> properties = visibleProperties(module);
        int rows = 1 + properties.size() + 2;
        float w = 331;
        float contentHeight = rows * ROW_H + 12;
        float h = Math.min(H - 20, contentHeight + 36);
        float x = Math.max(6, Math.min(W - w - 6, 340));
        float y = Math.max(6, Math.min(H - h - 6, 24));
        popupScroll = 0;
        popupMaxScroll = Math.max(0, contentHeight - (h - 36));
        showPopup(x, y, w, h, () -> {
            Draw.bold(fit(module.getName(), FONT_BODY, w - 90), x + 13, y + 8, FONT_BODY, c(TEXT));
            iconButton(MenuIcons.CLOSE, x + w - 37, y + 6, "Close", () -> popup = null);
            clipMenu(x + 6, y + 30, w - 12, h - 34);
            GL11.glPushMatrix();
            GL11.glTranslatef(0, -popupScroll, 0);
            hitOffsetY = -popupScroll;
            Panel p = new Panel(x + 8, y + 36, w - 16);
            switcher(p.row("Enabled"), module.isEnabled(), () -> {
                module.toggle();
                changed();
            });
            for (Property<?> property : properties) {
                propertyRow(p, property);
            }
            keyRow(p.row("Keybind"), module);
            switcher(p.row("Hold"), module.isHold(), () -> {
                module.setHold(!module.isHold());
                changed();
            });
            GL11.glPopMatrix();
            hitOffsetY = 0;
            unclipMenu();
        });
    }

    private void profilePopup() {
        float x = 151, w = 224, h = 330, y = H - h - 10;
        showPopup(x, y, w, h, () -> {
            avatar(x + 17, y + 15, 38);
            Draw.bold(fit(profile(), FONT_BODY, 144), x + 65, y + 12, FONT_BODY, c(TEXT));
            Draw.text("Local profile", x + 65, y + 31, 12, c(MUTED));
            popupDivider(x + 12, y + 62, w - 24);
            entryRow(new Row("Name", x, y + 65, w), SETTINGS.profileName, "Player", s -> {
                SETTINGS.profileName = s;
                changed();
            });
            keyRow(new Row("Shortcut", x, y + 100, w), Zomrat.moduleManager.getModule(GuiModule.class));
            select(new Row("Menu Scale", x, y + 135, w), MENU_SCALE_LABELS, menuScaleIndex(), this::setMenuScaleIndex);
            select(new Row("Density", x, y + 170, w), DENSITY, SETTINGS.style, n -> SETTINGS.style = n);
            slider(new Row("Opacity", x, y + 205, w), (SETTINGS.opacity - .35f) / .65f, 35, 100, "%",
                    n -> SETTINGS.opacity = .35f + .65f * n);
            colorRow(new Row("Style", x, y + 240, w), accent(), MenuSettings.DEFAULT_ACCENT,
                    n -> setAccent(n), () -> setAccent(MenuSettings.DEFAULT_ACCENT));
            popupDivider(x + 12, y + 279, w - 24);
            switcher(new Row("Animations", x, y + 281, w), SETTINGS.motion, () -> SETTINGS.motion = !SETTINGS.motion);
        });
    }

    private void setAccent(int color) {
        SETTINGS.accent = color;
        if (themeModule != null) {
            themeModule.colorMode.setValue(0);
            themeModule.color.setValue(0xFF000000 | (color & 0xFFFFFF));
        }
        changed();
    }

    private void newConfigPopup() {
        float x = 250, y = 200, w = 300, h = 120;
        final String[] name = {""};
        showPopup(x, y, w, h, () -> {
            Draw.bold("New configuration", x + 13, y + 10, FONT_BODY, c(TEXT));
            entry(x + 12, y + 44, w - 24, name[0], "Configuration name", s -> name[0] = s);
            float bw = (w - 34) / 2f;
            action(new Row("Create", x, y + 78, w / 2f + 4), "Create", () -> {
                if (name[0] == null || name[0].trim().isEmpty()) return;
                ConfigManager.saveConfig(name[0].trim());
                configs = ConfigManager.getConfigs();
        RagePresets.get().applyOnFirstOpen(weaponKey());
                selectedConfig = configs.indexOf(name[0].trim());
                popup = null;
                message("Configuration", "Saved \"" + name[0].trim() + "\".");
            });
            action(new Row("Cancel", x + w / 2f, y + 78, w / 2f), "Cancel", () -> popup = null);
        });
        editTarget = s -> name[0] = s;
        fieldX = x + 12;
        fieldY = y + 44;
        editor.focus("", 0, w - 24);
    }

    private void saveCurrentConfig() {
        String name = activeConfigName();
        ConfigManager.saveConfig(name);
        message("Configuration", "\"" + name + "\" saved.");
    }

    private void deleteSelectedConfig() {
        if (selectedConfig < 0 || selectedConfig >= configs.size()) return;
        String name = configs.get(selectedConfig);
        ConfigManager.deleteConfig(name);
        configs = ConfigManager.getConfigs();
        RagePresets.get().applyOnFirstOpen(weaponKey());
        selectedConfig = Math.min(selectedConfig, configs.size() - 1);
        message("Configuration", "\"" + name + "\" deleted.");
    }

    private void popupDivider(float x, float y, float w) { Draw.rect(x + 1, y, w - 2, 1, c(CARD_LINE)); }

    private void showPopup(float x, float y, float w, float h, PopupContent content) {
        editor.blur();
        capturingKey = false;
        popupScale = 1;
        popupShift = 0;
        popupScroll = 0;
        popup = new Popup(x, y, w, h, content);
    }

    private void drawPopup(long now, Popup p) {
        float progress = SETTINGS.motion ? ease(now, p.started, 130) : 1;
        popupScale = .975f + .025f * progress;
        popupShift = 5 * (1 - progress);
        alpha = reveal * SETTINGS.opacity * progress;
        float cx = p.x + p.w * .5f, cy = p.y + p.h * .5f;
        float oldX = pointerX, oldY = pointerY;
        pointerX = popupX(oldX);
        pointerY = popupY(oldY);
        hoverPop = true;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(cx, cy + popupShift, 0);
            GL11.glScalef(popupScale, popupScale, 1);
            GL11.glTranslatef(-cx, -cy, 0);
            Draw.shadowOutside(p.x, p.y, p.w, p.h, POPUP_RADIUS, 12, c(0xba000000));
            sheet(p.x, p.y, p.w, p.h, POPUP_RADIUS, reveal * progress);
            p.content.draw();
        } finally {
            GL11.glPopMatrix();
            hoverPop = false;
            pointerX = oldX;
            pointerY = oldY;
        }
    }

    private void drawTooltip() {
        float w = Draw.width(tip, FONT_SMALL) + 18;
        float x = Math.max(0, Math.min(W - w, pointerX - w * .5f));
        float y = pointerY > H - 42 ? pointerY - 25 : pointerY + 16;
        Draw.shadowOutside(x, y, w, 22, ITEM_RADIUS, 8, c(0xcc000000));
        sheet(x, y, w, 22, ITEM_RADIUS, reveal);
        Draw.textCenteredY(tip, x + 9, y, 22, FONT_SMALL, c(ITEM_TEXT));
    }

    private void sheet(float x, float y, float w, float h, float radius, float visibility) {
        Draw.round(x, y, w, h, radius, c(SHEET_UNDERCOAT));
        glass(x, y, w, h, radius, SHEET, SHEET_BORDER);
    }

    private void control(float x, float y, float w, float h, float hover) {
        Draw.round(x, y, w, h, ITEM_RADIUS, c(Draw.mix(ACTION, ACTION_HOVERED, hover)));
        Draw.outline(x, y, w, h, ITEM_RADIUS, .8f,
                c(Draw.mix(SHEET_BORDER, Draw.alpha(accentHovered(), .40f), hover)));
    }

    private void glass(float x, float y, float w, float h, float r, int fill, int border) {
        Draw.round(x, y, w, h, r, c(fill));
        Draw.outline(x, y, w, h, r, .8f, c(border));
    }

    private void select(Page next) {
        if (page != next) {
            page = next;
            pageChanged = System.nanoTime();
            pageScroll = pageScrollTarget = 0;
            popup = null;
            capturingKey = false;
            editor.blur();
        }
    }

    private void click(float x, float y, float w, float h, Runnable callback) {
        register(x, y, w, h, (px, py) -> callback.run(), false);
    }

    private void register(float x, float y, float w, float h, Pointer callback, boolean drag) {
        hits.add(new Hotspot(x, y + hitOffsetY, w, h, callback, drag));
    }

    // ------------------------------------------------------------------
    // input
    // ------------------------------------------------------------------

    @Override public void handleMouseInput() throws java.io.IOException {
        int wheel = Mouse.getEventDWheel();
        mouseEvent = true;
        try {
            super.handleMouseInput();
        } finally {
            mouseEvent = false;
        }
        if (wheel != 0) {
            if (popup != null && popupMaxScroll > 0) {
                popupScroll = Math.max(0, Math.min(popupMaxScroll, popupScroll - wheel / 120f * 22));
            } else if (popup == null) {
                pageScrollTarget = Math.max(0, Math.min(pageMaxScroll, pageScrollTarget - wheel / 120f * 36));
            }
        }
    }

    @Override protected void mouseClicked(int x, int y, int button) {
        if (button != 0 || closing != 0 || hits.isEmpty()) return;
        float px = popupX(logicalX(x)), py = popupY(logicalY(y));
        if (editor.editingNumber() && (px < fieldX || px >= fieldX + SLIDER_VALUE_WIDTH
                || py < fieldY || py >= fieldY + SLIDER_VALUE_HEIGHT)) editor.finish();
        boolean hadEditor = editor.focused();
        captureClick = false;
        editor.deferBlur();
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hotspot hit = hits.get(i);
            if (!hit.contains(px, py)) continue;
            if (hit.drag) dragging = hit;
            hit.pointer.use(px, py);
            if (!captureClick) {
                capturingKey = false;
                bindTarget = null;
            }
            editor.completeBlur(hadEditor);
            return;
        }
        editor.completeBlur(hadEditor);
        if (popup != null) {
            if (px < popup.x || py < popup.y || px > popup.x + popup.w || py > popup.y + popup.h) popup = null;
            capturingKey = false;
        } else if (px < 0 || py < 0 || px > W || py > H) {
            beginClose();
        } else {
            capturingKey = false;
        }
    }

    @Override protected void mouseClickMove(int x, int y, int button, long elapsed) {
        if (button != 0 || dragging == null) return;
        dragging.pointer.use(popupX(logicalX(x)), popupY(logicalY(y)));
    }

    @Override protected void mouseReleased(int x, int y, int button) {
        if (button == 0) dragging = null;
    }

    @Override protected void keyTyped(char typed, int key) {
        if (closing != 0) return;
        if (capturingKey) {
            if (key != Keyboard.KEY_ESCAPE && key != Keyboard.KEY_NONE) {
                if (bindTarget != null) bindTarget.setKey(key);
                else if (themeModule != null) Zomrat.moduleManager.getModule(GuiModule.class).setKey(key);
            }
            capturingKey = false;
            bindTarget = null;
            return;
        }
        if (isCtrlKeyDown()) {
            boolean smaller = key == Keyboard.KEY_MINUS || key == Keyboard.KEY_SUBTRACT;
            boolean larger = key == Keyboard.KEY_EQUALS || key == Keyboard.KEY_ADD;
            if (smaller || larger) {
                if (!Keyboard.isRepeatEvent()) setMenuScaleIndex(menuScaleIndex() + (smaller ? -1 : 1));
                return;
            }
        }
        if (key == Keyboard.KEY_ESCAPE && editor.focused()) editor.blur();
        else if (editor.focused() && editor.key(typed, key, editTarget)) return;
        else if (key == Keyboard.KEY_ESCAPE && popup != null) popup = null;
        else if (key == Keyboard.KEY_ESCAPE && !Keyboard.isRepeatEvent()) beginClose();
    }

    private void beginClose() {
        if (closing == 0) {
            closingFrom = reveal;
            closing = System.nanoTime();
        }
    }

    private float hover(String id, float x, float y, float w, float h) {
        return animate(id, hovered(x, y, w, h) ? 1 : 0);
    }

    private boolean hovered(float x, float y, float w, float h) {
        return (popup == null || hoverPop) && pointerX >= x && pointerX < x + w && pointerY >= y && pointerY < y + h;
    }

    private float animate(String id, float target) { return animate(id, target, 120); }

    private float animate(String id, float target, int durationMs) {
        Float previous = animations.get(id);
        float t = previous == null || !SETTINGS.motion ? target : previous
                + (target - previous) * (1 - (float) Math.exp(-3000 * delta / durationMs));
        animations.put(id, t);
        return t;
    }

    private int menuScaleIndex() {
        for (int i = 0; i < MenuSettings.MENU_SCALES.length; i++) {
            if (MenuSettings.MENU_SCALES[i] == SETTINGS.menuScale) return i;
        }
        return 2;
    }

    private static String[] menuScaleLabels() {
        String[] labels = new String[MenuSettings.MENU_SCALES.length];
        for (int i = 0; i < labels.length; i++) labels[i] = MenuSettings.MENU_SCALES[i] + "%";
        return labels;
    }

    private void setMenuScaleIndex(int index) {
        int next = MenuSettings.MENU_SCALES[Math.max(0, Math.min(MenuSettings.MENU_SCALES.length - 1, index))];
        if (SETTINGS.menuScale != next) {
            SETTINGS.menuScale = next;
            changed();
        }
    }

    private float logicalX(int x) { return pixelToMenuX(mousePixelX(x)); }
    private float logicalY(int y) { return pixelToMenuY(mousePixelY(y)); }

    private float mousePixelX(int x) {
        return mouseEvent ? Mouse.getEventX() + .5f : (x + .5f) * mc.displayWidth / width;
    }

    private float mousePixelY(int y) {
        return mouseEvent ? mc.displayHeight - Mouse.getEventY() - .5f : (y + .5f) * mc.displayHeight / height;
    }

    private float pixelToMenuX(float pixel) { return (pixel - pixelOriginX) / pixelScale; }
    private float pixelToMenuY(float pixel) { return (pixel - pixelOriginY) / pixelScale; }

    private float popupX(float x) {
        if (popup == null) return x;
        float center = popup.x + popup.w * .5f;
        return center + (x - center) / popupScale;
    }

    private float popupY(float y) {
        if (popup == null) return y;
        float center = popup.y + popup.h * .5f;
        return center + (y - center - popupShift) / popupScale;
    }

    private int c(int color) { return Draw.alpha(color, alpha); }
    private int accent() { return SETTINGS.accent; }
    private int accentHovered() { return SETTINGS.accent == ACCENT ? ACCENT_HOVERED : SETTINGS.accent; }
    private int density() { return Math.max(0, Math.min(DENSITY.length - 1, SETTINGS.style)); }

    private String profile() {
        if (SETTINGS.profileName == null || SETTINGS.profileName.trim().isEmpty()) return "Player";
        return SETTINGS.profileName;
    }

    private void changed() {
        RagePresets.get().capture(weaponKey());
        SETTINGS.save();
    }

    private void message(String title, String text) {
        previewTitle = title;
        previewText = text;
        previewStarted = System.nanoTime();
    }

    private void drawPreviewToast(long now) {
        float elapsed = (now - previewStarted) / 1_000_000_000f;
        if (previewStarted == 0 || elapsed >= 3.2f) return;
        float fade = SETTINGS.motion ? Math.min(clamp(elapsed * 9), clamp((3.2f - elapsed) * 4)) : 1;
        float x = W - 276 + (1 - fade) * 10, y = H - 69;
        float previous = alpha;
        alpha *= fade;
        Draw.shadowOutside(x, y, 261, 51, 11, 10, c(0x9d000000));
        sheet(x, y, 261, 51, 11, reveal * fade);
        MenuIcons.draw(MenuIcons.INFO, x + 10, y + 10, 11, c(accent()));
        Draw.boldCenteredY(previewTitle, x + 28, y + 3, 22, FONT_BODY, c(TEXT));
        Draw.text(fit(previewText, 12, 225), x + 28, y + 27, 12, c(MUTED));
        alpha = previous;
    }

    private static String fit(String s, float font, float width) {
        if (s == null) return "";
        if (Draw.width(s, font) <= width) return s;
        int length = s.length();
        while (length > 0 && Draw.width(s.substring(0, length) + "…", font) > width) length--;
        return s.substring(0, length) + "…";
    }

    private static float ease(long time, long start, long durationMs) {
        float t = 1 - clamp((time - start) / (durationMs * 1_000_000f));
        return 1 - t * t * t;
    }

    private static float clamp(float value) { return Math.max(0, Math.min(1, value)); }
}
