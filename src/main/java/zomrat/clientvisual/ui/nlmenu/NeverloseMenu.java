package zomrat.clientvisual.ui.nlmenu;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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
import zomrat.clientother.module.modules.VisualAntiAim;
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
    private static final float PANEL_RADIUS = 10, POPUP_RADIUS = 16;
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
        final float x, y, w, h, radius;
        final PopupContent content;
        final long started = System.nanoTime();

        Popup(float x, float y, float w, float h, float radius, PopupContent content) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.radius = radius; this.content = content;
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
    private int selectedConfig = -1;
    private float hitOffsetY = 0;
    private boolean glassReady;
    private float settingsAnchorX, settingsAnchorY;
    private String activeSettingsButton;
    private String pressedSlider;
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
        RagePresets.get().suspend(true);
        RagePresets.get().applySelected();
        if (selectedConfig < 0 && !configs.isEmpty()) selectedConfig = 0;
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    @Override public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        BackdropBlur.releaseTargets();
        RagePresets.get().captureSelected();
        RagePresets.get().suspend(false);
        RagePresets.get().saveNow();
        SETTINGS.saveNow();
        opened = 0;
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {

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
        pageScroll += (pageScrollTarget - pageScroll) * (SETTINGS.motion ? Math.min(1, delta * 16) : 1);

        try {
        if (mc.theWorld == null) drawDefaultBackground();
        glassReady = prepareBackdrop();
        Draw.invalidateState();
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
        } finally {
            GL11.glPopMatrix();
        }
        if (popup != null) {
            if (glassReady) {
                // The first capture only contains the game scene. Refresh it now that the ClickGUI
                // is rendered so the expanded submenu blurs the menu content behind it.
                glassReady = prepareBackdrop();
                Draw.invalidateState();
            }
            GL11.glPushMatrix();
            try {
                GL11.glTranslatef(pixelOriginX / guiDisplayScale(), pixelOriginY / guiDisplayScale(), 0);
                GL11.glScalef(pixelScale / guiDisplayScale(), pixelScale / guiDisplayScale(), 1);
                alpha = reveal * SETTINGS.opacity;
                hits.clear();
                drawPopup(now, popup);
            } finally {
                GL11.glPopMatrix();
            }
        }
        } finally {
            Draw.endFrame();
        }
    }

    private boolean prepareBackdrop() {
        return SETTINGS.blur && reveal > 0
                && BackdropBlur.prepare(mc.displayWidth, mc.displayHeight, (int) guiDisplayScale(),
                        pixelScale,
                        dev.m1ckey.zombies.render.BlurQuality
                                .fromStored(SETTINGS.blurQuality).pyramidLevels());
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
        if (glassReady) {
            BackdropBlur.surface(0, 0, W, H, CORNER, reveal, false);
            Draw.invalidateState();
        }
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
        Draw.text("Minecraft Zombies", 53, 31, 7, c(MUTED));
        Draw.rect(10, 56, 137, 1, c(SHEET_BORDER));
        Draw.text("AIMBOT", 16, 67, FONT_TINY, c(CAPTION));
        nav("Rage", Page.RAGE.symbol, 83, page == Page.RAGE, false, () -> select(Page.RAGE));
        Draw.text("COMMON", 16, 170, FONT_TINY, c(CAPTION));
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
        Draw.text(fit(profile(), FONT_CONTROL, 83), 50, accountY + 7, FONT_CONTROL, c(TEXT));
        Draw.text("Local settings", 50, accountY + 22, FONT_SMALL, c(MUTED));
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
        MenuIcons.draw(symbol, x + 9, y + 9f, 12, c(active ? accent() : ITEM_TEXT));
        if (active) Draw.textCenteredY(label, x + 31, y, 30, FONT_BODY, c(TEXT));
        else Draw.textCenteredY(label, x + 31, y, 30, FONT_BODY, c(ITEM_TEXT));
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
        Draw.textCenteredY(fit(config, FONT_CONTROL, 82), 215, 13, 30, FONT_CONTROL, c(Draw.mix(ITEM_TEXT, TEXT, over)));
        MenuIcons.chevron(297, 28, 3.5f, false, c(MUTED));
        click(169, 13, 143, 30, () -> { select(Page.CONFIGS); popup = null; });

        if (page == Page.RAGE) {
            String presetName = RagePresets.get().selectedName();
            over = hover("toolbar:preset", 327, 13, 132, 30);
            glass(327, 13, 132, 30, ITEM_RADIUS, FIELD,
                    Draw.mix(SHEET_BORDER, Draw.alpha(accentHovered(), .47f), over));
            MenuIcons.draw(MenuIcons.LIST_BOX, 337, 22, 11, c(Draw.mix(MUTED, TEXT, over)));
            Draw.textCenteredY(fit(presetName, FONT_CONTROL, 94), 354, 13, 30,
                    FONT_CONTROL, c(Draw.mix(ITEM_TEXT, TEXT, over)));
            MenuIcons.chevron(449, 28, 3.5f, false, c(MUTED));
            click(327, 13, 132, 30, this::presetPopup);
        } else {
            over = hover("toolbar:scale", 327, 13, 84, 30);
            glass(327, 13, 84, 30, ITEM_RADIUS, FIELD,
                    Draw.mix(SHEET_BORDER, Draw.alpha(accentHovered(), .47f), over));
            Draw.textCenteredY(MenuSettings.MENU_SCALES[menuScaleIndex()] + "%", 340, 13, 30, FONT_CONTROL,
                    c(Draw.mix(ITEM_TEXT, TEXT, over)));
            MenuIcons.chevron(395, 28, 3.5f, false, c(MUTED));
            click(327, 13, 84, 30, this::scalePopup);
        }
        iconButton(MenuIcons.SEARCH, W - 40, 14, this::navigationPopup);
    }

    private void iconButton(int symbol, float x, float y, Runnable callback) {
        Draw.round(x, y, 32, 20, 5, c(ACTION));
        Draw.outline(x, y, 32, 20, 5, .8f, c(SHEET_BORDER));
        MenuIcons.draw(symbol, x + 10, y + 3, 14, c(ITEM_TEXT));
        click(x, y, 32, 20, callback);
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
    private void navigationPopup() {
        float w = 240, x = W - w - 13, y = 47;
        navigationQuery = "";
        showPopup(x, y, w, 200, () -> {
            Draw.text("Find a page", x + 12, y + 9, FONT_BODY, c(TEXT));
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
        Draw.textCenteredY(label, x + 10, y, h, FONT_CONTROL, c(checked ? TEXT : Draw.mix(ITEM_TEXT, TEXT, hover)));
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
    /** Neverlose weapon sidebar: 34px rows, selected card + accent bar, collapsible to abbreviations. */
    /** Single-column variant of flow() used next to the weapon sidebar. */
    /** Same tab logic as the Classic Rage category: global row set, or one weapon's range/smooth/delay rows. */


    /** Everything except MAIN, limited to the preset weapon (or the global rows). */
    private void presetPopup() {
        List<RagePresets.Preset> presets = RagePresets.get().all();
        RagePresets.Preset selected = RagePresets.get().selected();
        float w = 200, h = Math.min(H - 60, 34 + (presets.size() + 1) * 29);
        float x = 167 + (W - 24 - 167 - w) * .5f;
        float y = Math.max(60, 84 + (H - 84 - h) * .5f);
        showPopup(x, y, w, h, () -> {
            Draw.text("Weapon Presets", x + 12, y + 9, FONT_BODY, c(TEXT));
            for (int i = 0; i < presets.size(); i++) {
                RagePresets.Preset preset = presets.get(i);
                float rowX = x + 5, rowY = y + 30 + i * 29, rowW = w - 10;
                boolean active = preset == selected;
                float over = hover("preset:" + preset.name, rowX, rowY, rowW, 28);
                float rowRadius = 10;
                if (active) Draw.round(rowX, rowY, rowW, 28, rowRadius, c(CARD));
                else if (over > .01f) Draw.round(rowX, rowY, rowW, 28, rowRadius, c(Draw.alpha(HOVER, .85f * over)));
                MenuIcons.draw(MenuIcons.CROSSHAIRS, rowX + 7, rowY + 9, 10, c(active ? accent() : ITEM_TEXT));
                Draw.textCenteredY(fit(preset.name, FONT_CONTROL, rowW - 44), rowX + 23, rowY, 28, FONT_CONTROL,
                        c(active ? TEXT : Draw.mix(ITEM_TEXT, TEXT, over)));
                if (!"global".equals(preset.weapon)) {
                    MenuIcons.draw(MenuIcons.CLOSE, rowX + rowW - 19, rowY + 9, 10, c(MUTED));
                    click(rowX + rowW - 24, rowY + 4, 22, 20, () -> {
                        RagePresets.get().delete(preset);
                        popup = null;
                    });
                }
                click(rowX, rowY, rowW, 28, () -> {
                    RagePresets.get().selectPreset(preset);
                    popup = null;
                });
            }
            float addY = y + 30 + presets.size() * 29;
            float addHover = hover("preset:add", x + 5, addY, w - 10, 28);
            MenuIcons.draw(MenuIcons.PLUS, x + 12, addY + 9, 10, c(MUTED));
            Draw.textCenteredY("Add preset", x + 28, addY, 28, FONT_CONTROL,
                    c(Draw.mix(ITEM_TEXT, TEXT, addHover)));
            click(x + 5, addY, w - 10, 28, this::weaponPickerPopup);
        });
    }

    private void weaponPickerPopup() {
        List<String> missing = new ArrayList<>();
        for (String key : WEAPON_KEYS) {
            if ("global".equals(key)) continue;
            if (!RagePresets.get().hasPresetFor(key)) missing.add(key);
        }
        if (missing.isEmpty()) {
            message("Preset", "Every weapon already has a preset.");
            return;
        }
        float w = 200, h = Math.min(H - 60, 34 + missing.size() * 29);
        float x = 167 + (W - 24 - 167 - w) * .5f;
        float y = Math.max(60, 84 + (H - 84 - h) * .5f);
        showPopup(x, y, w, h, () -> {
            Draw.text("Add Preset", x + 12, y + 9, FONT_BODY, c(TEXT));
            for (int i = 0; i < missing.size(); i++) {
                String key = missing.get(i);
                popupLink(RagePresets.weaponLabel(key), x + 5, y + 30 + i * 29, w - 10, 28, false, () -> {
                    RagePresets.get().create(key);
                    popup = null;
                });
            }
        });
    }
    private void switchRowSettings(Panel p, String name, boolean enabled, Runnable change, Runnable settings) {
        Row r = p.row(name);
        Draw.textCenteredY(fit(name, FONT_BODY, r.w - 100), r.x + 12, r.y, ROW_H, FONT_BODY,
                c(enabled ? TEXT : ITEM_TEXT));
        // Neverlose "more settings": transparent 24x24 squircle, brighter while expanded.
        float buttonSize = 24, buttonRadius = 5;
        float buttonX = r.x + r.w - 76, buttonY = r.y + 8;
        boolean active = popup != null && name.equals(activeSettingsButton);
        float over = hover("row:settings:" + name, buttonX, buttonY, buttonSize, buttonSize);
        if (active) {
            Draw.round(buttonX, buttonY, buttonSize, buttonSize, buttonRadius,
                    c(Draw.alpha(0xFFFFFFFF, .11f)));
        } else if (over > .01f) {
            Draw.round(buttonX, buttonY, buttonSize, buttonSize, buttonRadius,
                    c(Draw.alpha(0xFFFFFFFF, .06f * over)));
        }
        MenuIcons.draw(MenuIcons.ELLIPSIS, buttonX + 6, buttonY + 6, 12,
                c(Draw.mix(MUTED, TEXT, Math.max(over, active ? 1 : 0))));
        switchAt(r, enabled, change);
        click(buttonX, buttonY, buttonSize, buttonSize, () -> {
            settingsAnchorX = buttonX + buttonSize;
            settingsAnchorY = buttonY + buttonSize * .5f;
            activeSettingsButton = name;
            settings.run();
        });
        click(r.x + 5, r.y + 2, r.w - 84, 32, change);
    }

    /** Neverlose-style "more options" popup: header, flat 34px rows, right-aligned line controls. */
    private void swapSettingsPopup() {
        Rage rage = (Rage) rageModule;
        float w = 326, h = 84;
        float anchorX = settingsAnchorX + 8;
        if (anchorX + w > W - 12) anchorX = settingsAnchorX - 24 - 8 - w;
        final float x = anchorX;
        final float y = Math.max(60, Math.min(H - h - 10, settingsAnchorY - h * .5f));
        showPopup(x, y, w, h, 20, () -> {
            float frameX = x + 13, frameY = y + 30, frameW = w - 26, frameH = 42;
            float rowX = frameX + 4, rowY = frameY + 4, rowW = frameW - 8;
            Draw.text(fit("Auto Swap", FONT_BODY, rowW - 20), rowX + 10, y + 9, FONT_BODY, c(TEXT));
            glass(frameX, frameY, frameW, frameH, 12, CARD, CARD_BORDER);
            float over = hover("popup:row:auto-swap", rowX, rowY, rowW, 34);
            if (over > .01f) {
                Draw.round(rowX, rowY, rowW, 34, ITEM_RADIUS, c(Draw.alpha(0xFFFFFFFF, .06f * over)));
            }
            float minimum = rage.swapSpeed.getMinimum(), maximum = rage.swapSpeed.getMaximum();
            popupSlider(rowX + 10, rowY, rowW - 20, "Swap Delay", minimum, maximum,
                    rage.swapSpeed.getValue(), n -> rage.swapSpeed.setValue(minimum + n * (maximum - minimum)));
        });
    }

    /** Line slider without a knob; while held it prints the value at the end of the filled track. */
    private void popupSlider(float x, float y, float w, String label, float minimum, float maximum,
                             float value, Consumer<Float> change) {
        Draw.textCenteredY(label, x, y, 34, FONT_BODY, c(ITEM_TEXT));
        float track = 110, tx = x + w - track, ty = y + 15;
        String id = "popup:slider:" + label + '@' + tx + '/' + ty;
        float amount = maximum > minimum ? clamp((value - minimum) / (maximum - minimum)) : 0;
        float t = animate(id, amount, 90);
        Draw.round(tx, ty, track, 4, 2, c(SLIDER_TRACK));
        if (t > .002f) {
            Draw.round(tx, ty, track * t, 4, 2, c(accent()));
        }
        if (id.equals(pressedSlider)) {
            String text = Integer.toString(Math.round(value));
            float valueX = Math.min(tx + track - Draw.width(text, FONT_SMALL), tx + track * t + 5);
            Draw.textCenteredY(text, valueX, y, 34, FONT_SMALL, c(TEXT));
        }
        register(tx - 6, y, track + 12, 34, (px, py) -> {
            pressedSlider = id;
            change.accept(clamp((px - tx) / track));
            changed();
        }, true);
    }
    private String currentWeaponKey() {
        RagePresets.Preset preset = RagePresets.get().selected();
        return preset == null || preset.weapon == null ? "global" : preset.weapon;
    }

    private Property<?> rageProperty(String name) {
        List<Property<?>> properties = Zomrat.propertyManager.properties.get(Rage.class);
        if (properties == null) return null;
        for (Property<?> property : properties) {
            if (property.getName().equals(name)) return property;
        }
        return null;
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
    private void notFoundRow(Panel p, String text) {
        Row row = p.row(text);
        row.title(20);
        Draw.textCenteredY(text, row.x + 12, row.y, ROW_H, FONT_SMALL, c(MUTED));
    }

    private void configRow(Panel p, String name, int index) {
        Row r = p.row(name);
        boolean active = index == selectedConfig;
        r.title(58);
        Draw.textCenteredY(fit(name, FONT_CONTROL, r.w - 70), r.x + 12, r.y, ROW_H, FONT_CONTROL, c(active ? TEXT : ITEM_TEXT));
        click(r.x + 5, r.y + 2, r.w - 10, 32, () -> {
            selectedConfig = index;
            ConfigManager.loadConfig(name);
            message("Configuration", "\"" + name + "\" loaded.");
        });
    }
    // ------------------------------------------------------------------
    // panels and rows
    // ------------------------------------------------------------------
    private static final float COLUMN_GAP = 10, PANEL_GAP = 34;

    /** Row-major responsive grid: columns widen/narrow with the content area and the next row starts below the tallest panel. */
    private final class Grid {
        private final float left = 167;
        private final float width = W - 167 - 24;
        private final int columns = width >= 560 ? 2 : 1;
        private final float columnWidth = (width - COLUMN_GAP * (columns - 1)) / columns;
        private final float[] used = new float[columns];
        private int column;
        private float bottom;

        Panel add(String title, int rows) {
            float y = 84 + used[column];
            if (used[column] > 0) y += PANEL_GAP;
            float x = left + column * (columnWidth + COLUMN_GAP);
            Panel panel = panelAt(title, x, y, columnWidth, rows);
            float height = Math.max(1, rows) * ROW_H;
            used[column] = y - 84 + height;
            bottom = Math.max(bottom, y + height);
            column++;
            if (column >= columns) column = 0;
            return panel;
        }

        float bottom() {
            return bottom;
        }
    }

    private void flow(String title, List<RowWidget> rows) {
        int perPanel = 6;
        int panels = Math.max(1, (rows.size() + perPanel - 1) / perPanel);
        Grid grid = new Grid();
        for (int panelIndex = 0; panelIndex < panels; panelIndex++) {
            int start = panelIndex * perPanel;
            int count = Math.min(perPanel, rows.size() - start);
            String caption = panelIndex == 0 ? title : title + " " + (panelIndex + 1);
            Panel p = grid.add(caption, count);
            for (int i = 0; i < count; i++) {
                rows.get(start + i).draw(p);
            }
        }
        pageMaxScroll = Math.max(0, grid.bottom() - (H - 24));
    }

    private void ragePage() {
        if (rageModule == null) return;
        Rage rage = (Rage) rageModule;
        Grid grid = new Grid();
        Panel main = grid.add("MAIN", 7);
        switchRow(main, "Enabled", rage.isEnabled(), () -> {
            rage.toggle();
            changed();
        });
        propertyRow(main, rage.silentAim, "Silent Aim");
        propertyRow(main, rage.autoFire, "Automatic Fire");
        propertyRow(main, rage.fov, "Field of View");
        switchRowSettings(main, "Auto Swap", rage.swap.getValue(), () -> {
            rage.swap.setValue(!rage.swap.getValue());
            changed();
        }, this::swapSettingsPopup);
        propertyRow(main, rage.swapSpeed, "Swap Delay");
        propertyRow(main, rage.movementFix, "Movement Fix");

        Panel other = grid.add("OTHER", 5);
        propertyRow(other, rage.wallCheck, "Wall Check");
        propertyRow(other, rage.quadraticRandom, "Quadratic Random");
        propertyRow(other, rage.aimJitter, "Aim Jitter");
        propertyRow(other, rage.humanized, "Humanized");
        propertyRow(other, rage.predictDelay, "Predict Delay");

        String weapon = currentWeaponKey();
        Panel selection = grid.add("SELECTION", 5);
        propertyRow(selection, rageProperty(weapon + "Hitbox"), "Hitboxes");
        propertyRow(selection, rageProperty(weapon + "Range"), "Range");
        propertyRow(selection, rageProperty(weapon + "Smooth"), "Smooth");
        propertyRow(selection, rageProperty(weapon + "Delay"), "Delay");
        propertyRow(selection, rageProperty(weapon + "Prediction"), "Prediction");

        VisualAntiAim antiAim = (VisualAntiAim) Zomrat.moduleManager.getModule(VisualAntiAim.class);
        if (antiAim != null) {
            Panel anti = grid.add("ANTI-AIM", 6);
            switchRow(anti, "Enabled", antiAim.isEnabled(), () -> {
                antiAim.toggle();
                changed();
            });
            propertyRow(anti, antiAim.yawMode, "Yaw");
            propertyRow(anti, antiAim.pitchMode, "Pitch");
            propertyRow(anti, antiAim.spinSpeed, "Spin Speed");
            propertyRow(anti, antiAim.jitterRange, "Jitter Range");
            propertyRow(anti, antiAim.bodySync, "Body Sync");
        }
        pageMaxScroll = Math.max(0, grid.bottom() - (H - 24));
    }

    private void configsPage() {
        Grid grid = new Grid();
        Panel actions = grid.add("ACTIONS", 4);
        action(actions.row("Save current"), "Save", this::saveCurrentConfig);
        action(actions.row("Save as new"), "Create", this::newConfigPopup);
        action(actions.row("Delete selected"), "Delete", this::deleteSelectedConfig);
        action(actions.row("Refresh list"), "Refresh", () -> {
            configs = ConfigManager.getConfigs();
            if (selectedConfig >= configs.size()) selectedConfig = configs.size() - 1;
            message("Configurations", "The preset list was refreshed.");
        });
        if (configs.isEmpty()) {
            Panel p = grid.add("PRESETS", 1);
            notFoundRow(p, "No configurations yet");
        } else {
            int index = 0;
            int slot = 0;
            while (index < configs.size()) {
                int count = Math.min(6, configs.size() - index);
                Panel p = grid.add(slot == 0 ? "PRESETS" : "PRESETS " + (slot + 1), count);
                for (int i = 0; i < count; i++) {
                    configRow(p, configs.get(index + i), index + i);
                }
                index += count;
                slot++;
            }
        }
        pageMaxScroll = Math.max(0, grid.bottom() - (H - 24));
    }

    private Panel panelAt(String title, float x, float y, float w, int rows) {
        Draw.text(title, x + 11, y - 16, FONT_TINY, c(CAPTION));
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
            Draw.textCenteredY(fit(name, FONT_BODY, w - reserved - 26), x + 12, y, ROW_H, FONT_BODY, c(ITEM_TEXT));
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
        Draw.textCenteredY(fit(module.getName(), FONT_BODY, r.w - 82), r.x + 12, r.y, ROW_H, FONT_BODY,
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
        // Neverlose switch: 29x18 track, radius 9, 14px knob travelling from x=2 to x=13.
        float x = r.right(29), y = r.y + 11;
        float t = animate("switch:" + r.name + '@' + x + '/' + y, enabled ? 1 : 0, 180);
        Draw.round(x, y, 29, 18, 9, c(Draw.mix(0xFF1D212B, accent(), t)));
        Draw.round(x + 2 + 11 * t, y + 2, 14, 14, 7, c(Draw.mix(0xFF85909C, 0xFFF8F9FC, t)));
        click(x - 5, y - 6, 39, 30, change);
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
        glass(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT, ITEM_RADIUS,
                Draw.mix(FIELD, FIELD_HOVERED, over * .6f), active ? accent() : SHEET_BORDER);
        float value = minimum + amount * (maximum - minimum);
        boolean degrees = "°".equals(suffix);
        String number = degrees ? Float.toString(Math.round(value * 10) / 10f) : Integer.toString(Math.round(value));
        if (active) {
            editor.draw(number, x + 6, y, SLIDER_VALUE_WIDTH - 12, SLIDER_VALUE_HEIGHT, c(TEXT), c(accent()), c(HOVER));
        } else {
            String label = number + suffix;
            float left = x + (SLIDER_VALUE_WIDTH - Draw.width(label, FONT_CONTROL)) / 2;
            Draw.textCenteredY(label, left, y, SLIDER_VALUE_HEIGHT, FONT_CONTROL, c(ITEM_TEXT));
        }
        register(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT, (px, py) -> {
            fieldX = x;
            fieldY = y;
            editTarget = null;
            editor.focusNumber(number, px - x - 6, SLIDER_VALUE_WIDTH - 12,
                    typed -> commitSliderValue(typed, minimum, maximum, degrees, change));
        }, false);
    }

    /** Unit shown next to a numeric value; hidden while the field is being edited. */
    private static String unitFor(String name) {
        if (name == null) return "";
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.contains("delay") || lower.contains("(ms)")) return "ms";
        if ("fov".equalsIgnoreCase(name)) return "°";
        return "";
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
        glass(x, y, SLIDER_VALUE_WIDTH, SLIDER_VALUE_HEIGHT, ITEM_RADIUS,
                Draw.mix(FIELD, FIELD_HOVERED, over * .6f), active ? accent() : SHEET_BORDER);
        float value = minimum + amount * (maximum - minimum);
        String number = String.format(Locale.ROOT, "%." + decimals + "f", value);
        if (active) {
            editor.draw(number, x + 6, y, SLIDER_VALUE_WIDTH - 12, SLIDER_VALUE_HEIGHT, c(TEXT), c(accent()), c(HOVER));
        } else {
            String label = number + suffix;
            float left = x + (SLIDER_VALUE_WIDTH - Draw.width(label, FONT_CONTROL)) / 2;
            Draw.textCenteredY(label, left, y, SLIDER_VALUE_HEIGHT, FONT_CONTROL, c(ITEM_TEXT));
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
        float x = r.right(w), y = r.y + 7, height = 21;
        float over = hover("select:" + r.name, x, y, w, height);
        glass(x, y, w, height, ITEM_RADIUS, Draw.mix(FIELD, FIELD_HOVERED, over * .6f), SHEET_BORDER);
        Draw.textCenteredY(fit(label, FONT_CONTROL, w - 25), x + 8, y, height, FONT_CONTROL,
                c(Draw.mix(ITEM_TEXT, TEXT, over)));
        MenuIcons.chevron(x + w - 9, y + height * .5f, 4, false, c(Draw.mix(ITEM_TEXT, TEXT, over)));
        click(x, y - 4, w, 31, callback);
    }

    private void choices(Row r, String[] values, int initial, IntConsumer change) {
        float controlWidth = r.w > 250 ? 134 : 104;
        float x = r.right(controlWidth);
        float rowHeight = 32, height = values.length * rowHeight + 8;
        // The popup shares the control's left edge and its vertical centre.
        float centre = r.y + 7 + 10.5f;
        float y = Math.max(60, Math.min(H - height - 10, centre - height * .5f));
        int[] selected = {initial};
        showPopup(x, y, controlWidth, height, () -> {
            Draw.rect(x + 16, y + 1, controlWidth - 32, 1, c(0x16FFFFFF));
            for (int i = 0; i < values.length; i++) {
                final int index = i;
                float top = y + 4 + i * rowHeight;
                boolean on = selected[0] == i;
                float hover = hover("combo:" + r.name + ':' + i, x + 4, top, controlWidth - 8, rowHeight);
                // Neverlose popup metrics: 16px sheet radius, 10px option radius, 4px gap.
                float insetX = 4, insetY = 2, highlightRadius = 10;
                if (on) {
                    Draw.round(x + insetX, top + insetY, controlWidth - insetX * 2, rowHeight - insetY * 2,
                            highlightRadius, c(Draw.alpha(0xFFFFFFFF, .05f)));
                }
                if (hover > .01f) {
                    Draw.round(x + insetX, top + insetY, controlWidth - insetX * 2, rowHeight - insetY * 2,
                            highlightRadius, c(Draw.alpha(0xFFFFFFFF, .06f * hover)));
                }
                Draw.textCenteredY(fit(values[i], FONT_CONTROL, controlWidth - 24), x + 12, top, rowHeight,
                        FONT_CONTROL, c(on ? TEXT : Draw.mix(ITEM_TEXT, TEXT, hover)));
                click(x + 4, top, controlWidth - 8, rowHeight, () -> {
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
            Draw.textCenteredY("Primary", x + 97, y + 12, 30, FONT_CONTROL, c(TEXT));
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
            Draw.textCenteredY("HEX", sx + 2, y + 327, 30, FONT_SMALL, c(ITEM_TEXT));
            glass(sx + 98, y + 327, 126, 30, 7, FIELD, SHEET_BORDER);
            String hex = String.format(Locale.ROOT, "#%06X%02X", rgb, Math.round(colorAlpha * 255));
            if (colorAlpha < 1) checker(sx + 106, y + 334, 16, 16, 4);
            Draw.round(sx + 106, y + 334, 16, 16, 5, c(pickerColor()));
            Draw.textCenteredY(hex, sx + 130, y + 327, 30, FONT_SMALL, c(TEXT));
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
        control(x, y, w, 23);
        Draw.textCenteredY(label, x + (w - Draw.width(label, FONT_CONTROL)) * .5f, y, 23, FONT_CONTROL,
                c(ITEM_TEXT));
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
        else Draw.textCenteredY(fit(text, FONT_CONTROL, w - 15), x + 7, y, 23, FONT_CONTROL,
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
        propertyRow(p, property, null);
    }

    private void propertyRow(Panel p, Property<?> property, String label) {
        if (property == null) return;
        String name = label != null ? label : property.getName();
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
            sliderF(p.row(name), amount, min, max, unitFor(name), decimals,
                    n -> floatProperty.setValue(min + n * (max - min)));
        } else if (property instanceof IntProperty) {
            IntProperty intProperty = (IntProperty) property;
            int min = intProperty.getMinimum();
            int max = intProperty.getMaximum();
            int value = intProperty.getValue();
            float amount = max > min ? Math.max(0, Math.min(1, (value - min) / (float) (max - min))) : 0;
            slider(p.row(name), amount, min, max, unitFor(name), n -> intProperty.setValue(Math.round(min + n * (max - min))));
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
            sliderF(p.row(name + " Min"), value, minimum, maximum, unitFor(name), 1,
                    n -> bounds.setMin(minimum + n * (maximum - minimum)));
            float valueMax = (bounds.getMax() - minimum) / Math.max(0.0001f, maximum - minimum);
            sliderF(p.row(name + " Max"), valueMax, minimum, maximum, unitFor(name), 1,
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
            Draw.text(fit(module.getName(), FONT_BODY, w - 90), x + 13, y + 8, FONT_BODY, c(TEXT));
            iconButton(MenuIcons.CLOSE, x + w - 37, y + 6, () -> popup = null);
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
        float x = 151, w = 224, h = 365, y = H - h - 10;
        showPopup(x, y, w, h, () -> {
            avatar(x + 17, y + 15, 38);
            Draw.text(fit(profile(), FONT_BODY, 144), x + 65, y + 12, FONT_BODY, c(TEXT));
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
            switcher(new Row("Blur", x, y + 316, w), SETTINGS.blur, () -> SETTINGS.blur = !SETTINGS.blur);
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
            Draw.text("New configuration", x + 13, y + 10, FONT_BODY, c(TEXT));
            entry(x + 12, y + 44, w - 24, name[0], "Configuration name", s -> name[0] = s);
            float bw = (w - 34) / 2f;
            action(new Row("Create", x, y + 78, w / 2f + 4), "Create", () -> {
                if (name[0] == null || name[0].trim().isEmpty()) return;
                ConfigManager.saveConfig(name[0].trim());
                configs = ConfigManager.getConfigs();
        RagePresets.get().suspend(true);
        RagePresets.get().applySelected();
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
        RagePresets.get().suspend(true);
        RagePresets.get().applySelected();
        selectedConfig = Math.min(selectedConfig, configs.size() - 1);
        message("Configuration", "\"" + name + "\" deleted.");
    }

    private void popupDivider(float x, float y, float w) { Draw.rect(x + 1, y, w - 2, 1, c(CARD_LINE)); }

    private void showPopup(float x, float y, float w, float h, PopupContent content) {
        showPopup(x, y, w, h, POPUP_RADIUS, content);
    }

    private void showPopup(float x, float y, float w, float h, float radius, PopupContent content) {
        editor.blur();
        capturingKey = false;
        popupScale = 1;
        popupShift = 0;
        popupScroll = 0;
        popup = new Popup(x, y, w, h, radius, content);
    }

    private void drawPopup(long now, Popup p) {
        float progress = SETTINGS.motion ? ease(now, p.started, 130) : 1;
        popupScale = 1;
        popupShift = 0;
        alpha = reveal * SETTINGS.opacity * progress;
        float oldX = pointerX, oldY = pointerY;
        pointerX = popupX(oldX);
        pointerY = popupY(oldY);
        hoverPop = true;
        try {
            Draw.shadowOutside(p.x, p.y, p.w, p.h, p.radius, 12, c(0xba000000));
            submenuSheet(p.x, p.y, p.w, p.h, p.radius, reveal * progress);
            p.content.draw();
        } finally {
            hoverPop = false;
            pointerX = oldX;
            pointerY = oldY;
        }
    }
    /** Expanded submenu surface: blurred backdrop behind a 50%-opaque sheet and its hairline border. */
    private void submenuSheet(float x, float y, float w, float h, float radius, float visibility) {
        if (glassReady) {
            BackdropBlur.surface(x, y, w, h, radius, visibility, true);
            Draw.invalidateState();
        }
        glass(x, y, w, h, radius, SUBMENU_SHEET, SHEET_BORDER);
    }
    private void sheet(float x, float y, float w, float h, float radius, float visibility) {
        if (glassReady) {
            BackdropBlur.surface(x, y, w, h, radius, visibility, true);
            Draw.invalidateState();
        }
        Draw.round(x, y, w, h, radius, c(SHEET_UNDERCOAT));
        glass(x, y, w, h, radius, SHEET, SHEET_BORDER);
    }

    private void control(float x, float y, float w, float h) {
        Draw.round(x, y, w, h, ITEM_RADIUS, c(ACTION));
        Draw.outline(x, y, w, h, ITEM_RADIUS, .8f, c(SHEET_BORDER));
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
        if (button == 0) {
            dragging = null;
            pressedSlider = null;
        }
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
        RagePresets.get().captureSelected();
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
        float x = W - 276, y = H - 69;
        float previous = alpha;
        alpha *= fade;
        Draw.shadowOutside(x, y, 261, 51, 11, 10, c(0x9d000000));
        sheet(x, y, 261, 51, 11, reveal * fade);
        MenuIcons.draw(MenuIcons.INFO, x + 10, y + 10, 11, c(accent()));
        Draw.textCenteredY(previewTitle, x + 28, y + 3, 22, FONT_BODY, c(TEXT));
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
