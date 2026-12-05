package zomrat.clientvisual.ui;

import zomrat.Zomrat;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.render.Animation;
import zomrat.clientvisual.render.RenderUtil;
import zomrat.clientvisual.ui.clickgui.components.CategoryComponent;
import zomrat.clientvisual.ui.clickgui.components.ConfigCategoryComponent;
import zomrat.clientvisual.ui.clickgui.components.RageCategoryComponent;
import zomrat.clientvisual.ui.clickgui.components.ThemeCategoryComponent;
import zomrat.clientvisual.ui.clickgui.style.NeverloseAnim;
import zomrat.clientvisual.ui.clickgui.style.NeverloseIcons;
import zomrat.clientvisual.ui.clickgui.style.NeverloseRender;
import zomrat.clientvisual.ui.clickgui.style.NeverloseTheme;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.*;
import zomrat.clientother.util.text.I18n;

import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClickGui extends GuiScreen {

    public static Runnable overlayRenderHandler = null;
    public static java.util.function.Supplier<Boolean> overlayClickHandler = null;

    private static ClickGui instance;

    private final File configFile = new File("./config/Zomrat/", "clickgui.txt");
    private final ArrayList<CategoryComponent> categoryList;

    private int windowX;
    private int windowY;
    private final int windowWidth = 800;
    private final int windowHeight = 600;
    private int selectedCategory = 0;
    private final Animation openAnimation = new Animation(0, 0, 0.15f);

    private boolean isDragging = false;
    private int dragX = 0;
    private int dragY = 0;

    // ------------------------------------------------------------------
    // Neverlose V4 state
    // ------------------------------------------------------------------

    private final NeverloseAnim nlOpen = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlContent = new NeverloseAnim(1.0F);
    private final NeverloseAnim nlEditHudHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlDebugHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlSaveHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim nlCloseHover = new NeverloseAnim(0.0F);
    private final NeverloseAnim[] nlTabHover;
    private int nlLastCategory = -1;
    private long nlSaveFeedbackUntil = 0L;

    public int getWindowX() { return windowX; }
    public void setWindowX(int windowX) { this.windowX = windowX; }
    public int getWindowY() { return windowY; }
    public void setWindowY(int windowY) { this.windowY = windowY; }

    public static boolean debugHudMode = false;

    public static String motdCache = null;

    // Tooltips
    public static String currentTooltip = null;

    private final Animation tooltipAnim = new Animation(0, 0, 0.15f);

    public ClickGui() {
        instance = this;

        List<Module> combatModules = new ArrayList<>();
        combatModules.add(Zomrat.moduleManager.getModule(Rage.class));

        List<Module> movementModules = new ArrayList<>();

        List<Module> renderModules = new ArrayList<>();
        renderModules.add(Zomrat.moduleManager.getModule(ESP.class));
        renderModules.add(Zomrat.moduleManager.getModule(DownedESP.class));
        renderModules.add(Zomrat.moduleManager.getModule(DroppedPowerUpESP.class));
        renderModules.add(Zomrat.moduleManager.getModule(LastMobWarning.class));
        renderModules.add(Zomrat.moduleManager.getModule(Chams.class));
        renderModules.add(Zomrat.moduleManager.getModule(FullBright.class));
        renderModules.add(Zomrat.moduleManager.getModule(BulletTrails.class));
        renderModules.add(Zomrat.moduleManager.getModule(NameTags.class));
        renderModules.add(Zomrat.moduleManager.getModule(ViewClip.class));
        renderModules.add(Zomrat.moduleManager.getModule(NoHurtCam.class));
        renderModules.add(Zomrat.moduleManager.getModule(HUD.class));
        renderModules.add(Zomrat.moduleManager.getModule(GuiModule.class));
        renderModules.add(Zomrat.moduleManager.getModule(Radar.class));
        renderModules.add(Zomrat.moduleManager.getModule(BabyZombieWarning.class));
        renderModules.add(Zomrat.moduleManager.getModule(GhostTeammates.class));
        renderModules.add(Zomrat.moduleManager.getModule(NameHider.class));
        renderModules.add(Zomrat.moduleManager.getModule(SkinLayers3D.class));
        renderModules.add(Zomrat.moduleManager.getModule(ItemPhysics.class));
        renderModules.add(Zomrat.moduleManager.getModule(JumpCircles.class));
        renderModules.add(Zomrat.moduleManager.getModule(KillEffect.class));
        renderModules.add(Zomrat.moduleManager.getModule(TargetMarker.class));
        renderModules.add(Zomrat.moduleManager.getModule(BreadCrumbs.class));
        renderModules.add(Zomrat.moduleManager.getModule(HurtColor.class));
        renderModules.add(Zomrat.moduleManager.getModule(Ambience.class));
        renderModules.add(Zomrat.moduleManager.getModule(HighLight.class));
        renderModules.add(Zomrat.moduleManager.getModule(Crosshair.class));
        renderModules.add(Zomrat.moduleManager.getModule(ViewModel.class));
        renderModules.add(Zomrat.moduleManager.getModule(MotionCamera.class));

        List<Module> playerModules = new ArrayList<>();
        playerModules.add(Zomrat.moduleManager.getModule(AutoRevive.class));
        playerModules.add(Zomrat.moduleManager.getModule(FlameTrail.class));
        playerModules.add(Zomrat.moduleManager.getModule(PerspectiveFollowing.class));
        playerModules.add(Zomrat.moduleManager.getModule(FreeLook.class));
        playerModules.add(Zomrat.moduleManager.getModule(FreeCam.class));
        playerModules.add(Zomrat.moduleManager.getModule(HologramFixer.class));
        playerModules.add(Zomrat.moduleManager.getModule(AiAssistant.class));
        playerModules.add(Zomrat.moduleManager.getModule(ChatBypass.class));
        playerModules.add(Zomrat.moduleManager.getModule(VisualAntiAim.class));

        List<Module> themeModules = new ArrayList<>();
        themeModules.add(Zomrat.moduleManager.getModule(ClientTheme.class));

        Comparator<Module> comparator = Comparator.comparing(m -> m.getName().toLowerCase());
        combatModules.sort(comparator);
        movementModules.sort(comparator);
        renderModules.sort(comparator);
        playerModules.sort(comparator);

        this.categoryList = new ArrayList<>();
        categoryList.add(new RageCategoryComponent("Rage", combatModules));
        categoryList.add(new CategoryComponent("Render", renderModules));
        categoryList.add(new CategoryComponent("Player", playerModules));
        categoryList.add(new ThemeCategoryComponent("Theme", themeModules));
        categoryList.add(new ConfigCategoryComponent("Configs"));

        this.nlTabHover = new NeverloseAnim[categoryList.size()];
        for (int i = 0; i < nlTabHover.length; i++) {
            nlTabHover[i] = new NeverloseAnim(0.0F);
        }
    }

    public static ClickGui getInstance() {
        return instance;
    }

    public float getCustomScale() {
        int themeScaleSetting = ClientTheme.getInstance().clickGuiScale.getValue();
        float userScale = 1.0f;
        if (themeScaleSetting == 0) userScale = 0.5f;
        else if (themeScaleSetting == 1) userScale = 1.0f;
        else if (themeScaleSetting == 2) userScale = 1.5f;
        else if (themeScaleSetting == 3) userScale = 2.0f;
        return (1.0f / new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor()) * userScale;
    }

    @Override
    public void initGui() {
        super.initGui();
        float scale = getCustomScale();
        windowX = (int) ((this.width / scale - windowWidth) / 2);
        windowY = (int) ((this.height / scale - windowHeight) / 2);
        openAnimation.setValue(0);
        openAnimation.setTarget(1);

        nlOpen.snap(0.0F);
        nlOpen.set(1.0F, NeverloseTheme.ANIM_OPEN);
        nlContent.snap(1.0F);
        nlLastCategory = selectedCategory;

        motdCache = "Loading...";
        new Thread(() -> {
            try {
                String ann = zomrat.clientmisc.backend.WebClient.getAnnouncement();
                motdCache = (ann != null && !ann.isEmpty()) ? ann : "Failed to fetch announcement.";
            } catch (Exception e) {
                motdCache = "Failed to fetch announcement.";
            }
        }).start();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        float scale = getCustomScale();
        String tooltipToRender = currentTooltip;
        currentTooltip = null; // Reset for this frame

        if (ClientTheme.getInstance().isNeverloseClickGui()) {
            drawNeverloseScreen(mouseX, mouseY, tooltipToRender, scale);
            return;
        }

        openAnimation.update();
        float anim = openAnimation.getValue();

        if (!debugHudMode) {
            drawRect(0, 0, (int) (this.width / scale) + 100, (int) (this.height / scale) + 100,
                    new Color(0, 0, 0, (int) (100 * anim)).getRGB());
        }

        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, 1.0f);

        drawMainGui(mouseX, mouseY, anim);

        // Draw Debug HUD Button in bottom left
        int debugX = 10;
        int debugY = (int) (this.height / scale) - 60;
        int debugW = 160;
        int debugH = 40;
        boolean debugHovered = mouseX >= debugX && mouseX <= debugX + debugW && mouseY >= debugY && mouseY <= debugY + debugH;

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme.getColor(System.currentTimeMillis(), 0);

        net.minecraft.client.gui.Gui.drawRect(debugX, debugY, debugX + debugW, debugY + debugH, new Color(30, 30, 30, 255).getRGB());
        if (debugHovered) {
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY, debugX + debugW, debugY + debugH, new Color(50, 50, 50, 255).getRGB());
        }
        if (debugHudMode) {
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY + debugH - 2, debugX + debugW, debugY + debugH, themeColor);
            Zomrat.fontManager.getFont(36).drawString(I18n.get("Debug [ON]"), debugX + 16, debugY + 10, themeColor);
        } else {
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY + debugH - 2, debugX + debugW, debugY + debugH, new Color(15, 15, 15, 255).getRGB());
            Zomrat.fontManager.getFont(36).drawString(I18n.get("Debug"), debugX + 44, debugY + 10, new Color(170, 170, 170).getRGB());
        }

        // --- Tooltip Rendering ---
        tooltipAnim.setTarget((tooltipToRender != null && ClientTheme.getInstance().showTooltips.getValue()) ? 1 : 0);
        tooltipAnim.update();

        float tAnim = tooltipAnim.getValue();

        Runnable currentOverlay = overlayRenderHandler;
        overlayRenderHandler = null;
        if (currentOverlay != null) {
            currentOverlay.run();
        }

        if (tAnim > 0 && tooltipToRender != null) {
            UFontRenderer font = Zomrat.fontManager.getFont(36);
            int paddingX = 8;
            int paddingY = 8;
            float textWidth = font.getStringWidth(tooltipToRender);
            float boxWidth = textWidth + paddingX * 2;
            float boxHeight = 32;

            float tipX = mouseX + 12;
            float tipY = mouseY + 12;
            if (tipX + boxWidth > (this.width / scale)) tipX = (this.width / scale) - boxWidth - 2;
            if (tipY + boxHeight > (this.height / scale)) tipY = (this.height / scale) - boxHeight - 2;

            int alpha = (int) (240 * tAnim);
            int lineAlpha = (int) (255 * tAnim);
            int textAlpha = (int) (255 * tAnim);

            int bgColor = new Color(15, 15, 15, alpha).getRGB();
            int r = (themeColor >> 16) & 0xFF;
            int g = (themeColor >> 8) & 0xFF;
            int b = themeColor & 0xFF;
            int lineColor = new Color(r, g, b, lineAlpha).getRGB();
            int textColor = new Color(220, 220, 220, textAlpha).getRGB();

            net.minecraft.client.gui.Gui.drawRect((int) tipX, (int) tipY, (int) (tipX + boxWidth), (int) (tipY + boxHeight), bgColor);
            net.minecraft.client.gui.Gui.drawRect((int) tipX, (int) tipY, (int) tipX + 1, (int) (tipY + boxHeight), lineColor);
            font.drawString(tooltipToRender, tipX + paddingX, tipY + paddingY, textColor);
        }

        GL11.glPopMatrix();
    }

    // ==================================================================
    // Neverlose V4 renderer
    // ==================================================================

    private void drawNeverloseScreen(int mouseX, int mouseY, String tooltipToRender, float scale) {
        nlOpen.update();
        nlContent.update();

        float fade = nlOpen.get();
        float mx = mouseX / scale;
        float my = mouseY / scale;

        // menu_fade: the whole menu fades in over a dimmed backdrop
        net.minecraft.client.gui.Gui.drawRect(0, 0, (int) (this.width / scale) + 2, (int) (this.height / scale) + 2,
                new Color(0, 0, 0, (int) (110 * fade)).getRGB());

        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, 1.0F);

        // a very small scale-in, neverlose fades rather than pops
        float grow = 0.985F + 0.015F * fade;
        GL11.glTranslatef(windowX + windowWidth / 2.0F, windowY + windowHeight / 2.0F, 0.0F);
        GL11.glScalef(grow, grow, 1.0F);
        GL11.glTranslatef(-(windowX + windowWidth / 2.0F), -(windowY + windowHeight / 2.0F), 0.0F);

        NeverloseRender.setAlpha(fade);
        drawNeverloseWindow(mx, my);
        NeverloseRender.setAlpha(1.0F);

        // tooltip lives above everything and is not affected by the content fade
        if (tooltipToRender != null && ClientTheme.getInstance().showTooltips.getValue()) {
            drawNeverloseTooltip(tooltipToRender, mx, my);
        }

        GL11.glPopMatrix();

        // Overlay hooks (used by widgets that need to draw above the menu)
        Runnable currentOverlay = overlayRenderHandler;
        overlayRenderHandler = null;
        if (currentOverlay != null) currentOverlay.run();

        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            categoryList.get(selectedCategory).onScroll((int) mx, (int) my, wheel > 0 ? 1 : -1);
        }
    }

    private void drawNeverloseWindow(float mx, float my) {
        // frame + soft drop shadow, like the SDF shadow pass of the reference
        NeverloseRender.shadow(windowX - 6, windowY - 6, windowX + windowWidth + 6, windowY + windowHeight + 6,
                NeverloseTheme.RADIUS_WINDOW + 6, 16.0F, 0x99000000);
        NeverloseRender.smoothRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight,
                NeverloseTheme.RADIUS_WINDOW, NeverloseTheme.FRAME);

        // left sidebar panel + right main area
        drawNeverloseSidebar(mx, my);
        drawNeverloseHeader(mx, my);
        drawNeverloseContent(mx, my);
        drawNeverloseFooter(mx, my);

        // outer window 1px hairline
        NeverloseRender.outline(windowX, windowY, windowX + windowWidth, windowY + windowHeight,
                NeverloseTheme.RADIUS_WINDOW, NeverloseTheme.SHEET_BORDER);
    }

    // ---- right top bar -----------------------------------------------

    private float nlSaveBtnW() {
        return 66.0F;
    }

    private float nlSaveBtnH() {
        return 24.0F;
    }

    private float nlSaveBtnX() {
        return windowX + windowWidth - 16.0F - 24.0F - 8.0F - nlSaveBtnW();
    }

    private float nlSaveBtnY() {
        return windowY + (NeverloseTheme.HEADER_H - nlSaveBtnH()) / 2.0F;
    }

    private void drawNeverloseHeader(float mx, float my) {
        float barX = windowX + NeverloseTheme.SIDEBAR_W;
        float barW = windowWidth - NeverloseTheme.SIDEBAR_W;
        float centerY = windowY + NeverloseTheme.HEADER_H / 2.0F;

        // active tab title on the left of the top bar
        String catTitle = I18n.get(categoryList.get(selectedCategory).getName());
        NeverloseRender.smoothRect(barX + 14.0F, centerY - 6.0F, barX + 16.5F, centerY + 6.0F, 1.0F,
                NeverloseTheme.accent());
        NeverloseRender.textCenteredY(NeverloseTheme.bodyFont(), catTitle, barX + 24.0F,
                windowY, windowY + NeverloseTheme.HEADER_H, NeverloseTheme.TEXT);

        // Save button (Neverlose V4 top bar action)
        float saveX = nlSaveBtnX();
        float saveY = nlSaveBtnY();
        float saveW = nlSaveBtnW();
        float saveH = nlSaveBtnH();
        boolean hoveredSave = inside(mx, my, saveX, saveY, saveW, saveH);
        nlSaveHover.set(hoveredSave ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlSaveHover.update();
        float saveHover = nlSaveHover.get();
        boolean savedRecently = System.currentTimeMillis() < nlSaveFeedbackUntil;

        NeverloseRender.smoothRect(saveX, saveY, saveX + saveW, saveY + saveH,
                NeverloseTheme.RADIUS_FIELD,
                NeverloseTheme.mix(NeverloseTheme.ACTION, NeverloseTheme.ACTION_HOVERED, saveHover));
        NeverloseRender.outline(saveX, saveY, saveX + saveW, saveY + saveH,
                NeverloseTheme.RADIUS_FIELD,
                NeverloseTheme.mix(NeverloseTheme.SHEET_BORDER,
                        NeverloseTheme.withAlpha(NeverloseTheme.accent(), 0x77),
                        savedRecently ? 1.0F : saveHover));
        NeverloseRender.iconCentered(savedRecently ? NeverloseIcons.CHECK : NeverloseIcons.SAVE,
                saveX + 6.0F, saveY, saveH,
                savedRecently ? NeverloseTheme.accent()
                        : NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.TEXT, saveHover), 11);
        NeverloseRender.textCenteredY(NeverloseTheme.smallFont(),
                I18n.get(savedRecently ? "Saved" : "Save"), saveX + 24.0F, saveY, saveY + saveH,
                savedRecently ? NeverloseTheme.TEXT
                        : NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT, saveHover));

        // close chip
        float closeSize = 24.0F;
        float closeX = windowX + windowWidth - 16.0F - closeSize;
        float closeY = centerY - closeSize / 2.0F;
        boolean hoveredClose = inside(mx, my, closeX, closeY, closeSize, closeSize);
        nlCloseHover.set(hoveredClose ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlCloseHover.update();
        float closeHover = nlCloseHover.get();
        NeverloseRender.smoothRect(closeX, closeY, closeX + closeSize, closeY + closeSize,
                NeverloseTheme.RADIUS_FIELD,
                NeverloseTheme.mix(NeverloseTheme.FIELD, NeverloseTheme.FIELD_HOVERED, closeHover));
        NeverloseRender.outline(closeX, closeY, closeX + closeSize, closeY + closeSize,
                NeverloseTheme.RADIUS_FIELD, NeverloseTheme.SHEET_BORDER);
        NeverloseRender.iconCentered(NeverloseIcons.XMARK, closeX, closeY, closeSize,
                NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.TEXT, closeHover), 10);

        // header bottom hairline
        NeverloseRender.rect(barX, windowY + NeverloseTheme.HEADER_H,
                barX + barW, windowY + NeverloseTheme.HEADER_H + 1,
                NeverloseTheme.SHEET_BORDER);
    }

    // ---- sidebar -----------------------------------------------------

    private float nlRailX() {
        return windowX + 8.0F;
    }

    private float nlRailWidth() {
        return NeverloseTheme.SIDEBAR_W - 16.0F;
    }

    private float nlRailTop() {
        return windowY + NeverloseTheme.HEADER_H + 8.0F;
    }

    private String nlSectionCaption(int index) {
        switch (index) {
            case 0: return "Aimbot";
            case 1: return "Visuals";
            case 2: return "Miscellaneous";
            case 3: return "Settings";
            default: return null;
        }
    }

    private float nlTabY(int index) {
        float y = nlRailTop();
        for (int i = 0; i <= index; i++) {
            String caption = nlSectionCaption(i);
            if (caption != null) {
                if (i > 0) y += 8.0F;
                y += 16.0F;
            }
            if (i == index) return y;
            y += NeverloseTheme.TAB_H + NeverloseTheme.TAB_GAP;
        }
        return y;
    }

    /** Rows pinned to the bottom of the rail (above user profile): 0 = Debug, 1 = Edit HUD. */
    private float nlActionRowY(int indexFromBottom) {
        float base = windowY + windowHeight - NeverloseTheme.FOOTER_H - 8.0F;
        return base - (NeverloseTheme.TAB_H + NeverloseTheme.TAB_GAP) * (indexFromBottom + 1) + NeverloseTheme.TAB_GAP;
    }

    private void drawNeverloseSidebar(float mx, float my) {
        // full-height sidebar panel
        NeverloseRender.smoothRect(windowX, windowY, windowX + NeverloseTheme.SIDEBAR_W, windowY + windowHeight,
                NeverloseTheme.RADIUS_WINDOW, NeverloseTheme.PANEL);
        // right vertical hairline separating sidebar from content
        NeverloseRender.rect(windowX + NeverloseTheme.SIDEBAR_W, windowY,
                windowX + NeverloseTheme.SIDEBAR_W + 1, windowY + windowHeight,
                NeverloseTheme.SHEET_BORDER);

        // Neverlose V4 brand wordmark at top of sidebar
        UFontRenderer title = NeverloseTheme.titleFont();
        String brandLeft = "NEVER";
        String brandRight = "LOSE";
        float totalBrandW = NeverloseRender.textWidth(title, brandLeft) + NeverloseRender.textWidth(title, brandRight);
        float brandX = windowX + (NeverloseTheme.SIDEBAR_W - totalBrandW) * 0.5F;
        NeverloseRender.textCenteredY(title, brandLeft, brandX, windowY + 2.0F,
                windowY + NeverloseTheme.HEADER_H, NeverloseTheme.TEXT);
        NeverloseRender.textCenteredY(title, brandRight, brandX + NeverloseRender.textWidth(title, brandLeft),
                windowY + 2.0F, windowY + NeverloseTheme.HEADER_H, NeverloseTheme.accent());

        float railX = nlRailX();
        float railW = nlRailWidth();
        UFontRenderer small = NeverloseTheme.smallFont();
        UFontRenderer tiny = NeverloseTheme.tinyFont();

        for (int i = 0; i < categoryList.size(); i++) {
            CategoryComponent category = categoryList.get(i);
            float y = nlTabY(i);
            String caption = nlSectionCaption(i);
            if (caption != null) {
                NeverloseRender.text(tiny, I18n.get(caption), railX + 8.0F, y - 14.0F, NeverloseTheme.CAPTION);
            }

            boolean selected = i == selectedCategory;
            boolean hovered = inside(mx, my, railX, y, railW, NeverloseTheme.TAB_H) && !selected;

            nlTabHover[i].set(hovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
            nlTabHover[i].update();
            float hover = nlTabHover[i].get();

            if (selected) {
                NeverloseRender.smoothRect(railX, y, railX + railW, y + NeverloseTheme.TAB_H,
                        NeverloseTheme.RADIUS_FIELD, NeverloseTheme.CARD);
                NeverloseRender.outline(railX, y, railX + railW, y + NeverloseTheme.TAB_H,
                        NeverloseTheme.RADIUS_FIELD, NeverloseTheme.withAlpha(NeverloseTheme.CARD_BORDER, 0x44));
                // accent bar with soft glow on the left edge of the active tab
                NeverloseRender.accentBar(railX + 1, y + 5, railX + 3.5F, y + NeverloseTheme.TAB_H - 5,
                        1.2F, NeverloseTheme.accent());
            } else if (hover > 0.01F) {
                NeverloseRender.smoothRect(railX, y, railX + railW, y + NeverloseTheme.TAB_H,
                        NeverloseTheme.RADIUS_FIELD, NeverloseTheme.alpha(NeverloseTheme.HOVER, hover));
            }

            int iconColor = selected ? NeverloseTheme.accent()
                    : NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.ITEM_TEXT, hover);
            int labelColor = selected ? NeverloseTheme.TEXT
                    : NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT, hover);

            NeverloseRender.iconCentered(NeverloseIcons.forCategory(category.getName()),
                    railX + 10, y, NeverloseTheme.TAB_H, iconColor, 14);
            NeverloseRender.textCenteredY(small, I18n.get(category.getName()),
                    railX + 32, y, y + NeverloseTheme.TAB_H, labelColor);
        }

        // Edit HUD
        float editY = nlActionRowY(1);
        boolean editHovered = inside(mx, my, railX, editY, railW, NeverloseTheme.TAB_H);
        nlEditHudHover.set(editHovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlEditHudHover.update();
        drawRailAction(railX, railW, editY, NeverloseIcons.SLIDERS, I18n.get("Edit HUD"), nlEditHudHover.get());

        // Debug
        float debugY = nlActionRowY(0);
        boolean debugHovered = inside(mx, my, railX, debugY, railW, NeverloseTheme.TAB_H);
        nlDebugHover.set(debugHovered ? 1.0F : 0.0F, NeverloseTheme.ANIM_HOVER);
        nlDebugHover.update();
        float debugHover = nlDebugHover.get();
        drawRailAction(railX, railW, debugY, NeverloseIcons.TERMINAL,
                I18n.get(debugHudMode ? "Debug [ON]" : "Debug"), debugHover);
        if (debugHudMode) {
            NeverloseRender.smoothRect(railX + railW - 14, debugY + NeverloseTheme.TAB_H / 2.0F - 2,
                    railX + railW - 10, debugY + NeverloseTheme.TAB_H / 2.0F + 2, 2.0F, NeverloseTheme.accent());
        }

        drawNeverloseAnnouncement(railX, railW);
    }

    /** Announcement card in the empty part of the rail (neverlose shows its news panel there). */
    private void drawNeverloseAnnouncement(float railX, float railW) {
        ClientTheme theme = ClientTheme.getInstance();
        if (theme.showAnnouncement == null || !theme.showAnnouncement.getValue()) return;
        String text = motdCache;
        if (text == null || text.isEmpty() || "Loading...".equals(text)) return;

        UFontRenderer tiny = NeverloseTheme.tinyFont();
        UFontRenderer small = NeverloseTheme.smallFont();

        float boxX = railX + 6.0F;
        float boxW = railW - 12.0F;
        float boxY = nlTabY(categoryList.size()) + 12.0F;
        float available = (nlActionRowY(1) - 10.0F) - boxY;
        if (available < 60.0F) return;

        float lineHeight = small.getHeight() + 2.0F;
        int maxLines = (int) Math.max(0.0F, (available - 30.0F) / lineHeight);
        java.util.List<String> lines = wrap(small, text, boxW - 16.0F, maxLines);
        if (lines.isEmpty()) return;

        float boxBottom = boxY + 24.0F + lines.size() * lineHeight + 6.0F;

        NeverloseRender.smoothRect(boxX, boxY, boxX + boxW, boxBottom, NeverloseTheme.RADIUS_FIELD,
                NeverloseTheme.withAlpha(NeverloseTheme.CARD, 0xD2));
        NeverloseRender.outline(boxX, boxY, boxX + boxW, boxBottom, NeverloseTheme.RADIUS_FIELD,
                NeverloseTheme.withAlpha(NeverloseTheme.CARD_BORDER, 0x88));
        NeverloseRender.smoothRect(boxX + 8.0F, boxY + 10.0F, boxX + 10.0F, boxY + 16.0F, 1.0F,
                NeverloseTheme.accent());
        NeverloseRender.text(tiny, I18n.get("Announcement"), boxX + 16.0F, boxY + 8.0F, NeverloseTheme.CAPTION);

        float lineY = boxY + 24.0F;
        for (String line : lines) {
            NeverloseRender.text(small, line, boxX + 8.0F, lineY, NeverloseTheme.MUTED);
            lineY += lineHeight;
        }
    }

    /** Word wrap for the announcement card. */
    private static java.util.List<String> wrap(UFontRenderer font, String text, float maxWidth, int maxLines) {
        java.util.List<String> lines = new java.util.ArrayList<>();
        if (maxLines <= 0 || text == null) return lines;
        StringBuilder current = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (font.getStringWidth(candidate) > maxWidth && current.length() > 0) {
                lines.add(current.toString());
                current = new StringBuilder(word);
                if (lines.size() >= maxLines) break;
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (lines.size() < maxLines && current.length() > 0) {
            lines.add(NeverloseRender.trim(font, current.toString(), maxWidth));
        }
        return lines;
    }

    private void drawRailAction(float railX, float railW, float y, String icon, String label, float hover) {
        NeverloseRender.smoothRect(railX + 4, y, railX + railW - 4, y + NeverloseTheme.TAB_H,
                NeverloseTheme.RADIUS_FIELD, NeverloseTheme.alpha(NeverloseTheme.HOVER, hover * 0.85F));
        NeverloseRender.iconCentered(icon, railX + 12, y, NeverloseTheme.TAB_H,
                NeverloseTheme.mix(NeverloseTheme.MUTED, NeverloseTheme.TEXT, hover), 14);
        NeverloseRender.textCenteredY(NeverloseTheme.smallFont(), label, railX + 34, y,
                y + NeverloseTheme.TAB_H, NeverloseTheme.mix(NeverloseTheme.ITEM_TEXT, NeverloseTheme.TEXT, hover));
    }

    // ---- content -----------------------------------------------------

    private float nlContentX() {
        return windowX + NeverloseTheme.SIDEBAR_W + 1.0F;
    }

    private float nlContentY() {
        return windowY + NeverloseTheme.HEADER_H + 1.0F;
    }

    private float nlContentW() {
        return windowWidth - NeverloseTheme.SIDEBAR_W - 1.0F;
    }

    private float nlContentH() {
        return windowHeight - NeverloseTheme.HEADER_H - 1.0F;
    }

    private void drawNeverloseContent(float mx, float my) {
        float cx = nlContentX();
        float cy = nlContentY();
        float cw = nlContentW();
        float ch = nlContentH();

        // content sheet
        NeverloseRender.rect(cx, cy, cx + cw, cy + ch, NeverloseTheme.SHEET);
        // accent hairline across the top of the sheet — the reference's "accent bar"
        NeverloseRender.smoothRect(cx + 8, cy, cx + cw - 8, cy + 1.5F, 0.8F,
                NeverloseTheme.withAlpha(NeverloseTheme.accent(), 0x8A));

        if (nlLastCategory != selectedCategory) {
            nlLastCategory = selectedCategory;
            nlContent.snap(0.0F);
            nlContent.set(1.0F, NeverloseTheme.ANIM_CONTENT);
        }
        float contentAlpha = nlContent.get();

        CategoryComponent current = categoryList.get(selectedCategory);
        current.setLocation((int) cx, (int) cy);
        current.setSize((int) cw, (int) ch);

        NeverloseRender.scissorStart(cx, cy, cw, ch, getCustomScale());
        NeverloseRender.setAlpha(nlOpen.get() * contentAlpha);

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, (1.0F - contentAlpha) * 6.0F, 0.0F);
        current.update((int) mx, (int) my);
        current.render((int) mx, (int) my);
        GL11.glPopMatrix();

        NeverloseRender.setAlpha(nlOpen.get());
        NeverloseRender.scissorEnd();
    }

    // ---- sidebar bottom user plate -----------------------------------

    private void drawNeverloseFooter(float mx, float my) {
        float top = windowY + windowHeight - NeverloseTheme.FOOTER_H;
        NeverloseRender.rect(windowX + 8.0F, top,
                windowX + NeverloseTheme.SIDEBAR_W - 8.0F, top + 1,
                NeverloseTheme.SHEET_BORDER);

        float avatarSize = 26.0F;
        float avatarX = windowX + 10.0F;
        float avatarY = top + (NeverloseTheme.FOOTER_H - avatarSize) / 2.0F;

        if (zomrat.clientmisc.backend.WebClient.currentAvatarLocation == null
                && zomrat.clientmisc.backend.WebClient.currentAvatarImage != null) {
            net.minecraft.client.renderer.texture.DynamicTexture dynamicTexture =
                    new net.minecraft.client.renderer.texture.DynamicTexture(zomrat.clientmisc.backend.WebClient.currentAvatarImage);
            zomrat.clientmisc.backend.WebClient.currentAvatarLocation =
                    net.minecraft.client.Minecraft.getMinecraft().getTextureManager()
                            .getDynamicTextureLocation("avatar_" + zomrat.clientmisc.backend.WebClient.currentUid, dynamicTexture);
        }

        NeverloseRender.smoothRect(avatarX, avatarY, avatarX + avatarSize, avatarY + avatarSize,
                NeverloseTheme.RADIUS_CHIP, NeverloseTheme.FIELD);
        if (zomrat.clientmisc.backend.WebClient.currentAvatarLocation != null) {
            net.minecraft.client.Minecraft.getMinecraft().getTextureManager()
                    .bindTexture(zomrat.clientmisc.backend.WebClient.currentAvatarLocation);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture((int) avatarX, (int) avatarY, 0, 0,
                    (int) avatarSize, (int) avatarSize, avatarSize, avatarSize);
        } else {
            NeverloseRender.iconCentered(NeverloseIcons.PLAYER, avatarX, avatarY, avatarSize,
                    NeverloseTheme.MUTED, 14);
        }
        NeverloseRender.outline(avatarX, avatarY, avatarX + avatarSize, avatarY + avatarSize,
                NeverloseTheme.RADIUS_CHIP, NeverloseTheme.SHEET_BORDER);

        String username = zomrat.clientmisc.backend.WebClient.currentUsername != null
                ? zomrat.clientmisc.backend.WebClient.currentUsername : "User";
        UFontRenderer small = NeverloseTheme.smallFont();
        UFontRenderer tiny = NeverloseTheme.tinyFont();

        float textX = avatarX + avatarSize + 8.0F;
        float maxTextW = windowX + NeverloseTheme.SIDEBAR_W - 8.0F - textX;
        NeverloseRender.text(small, NeverloseRender.trim(small, username, maxTextW),
                textX, top + 9.0F, NeverloseTheme.TEXT);
        String subText = I18n.get("UID: ") + zomrat.clientmisc.backend.WebClient.currentUid;
        NeverloseRender.text(tiny, NeverloseRender.trim(tiny, subText, maxTextW),
                textX, top + 24.0F, NeverloseTheme.accent());
    }

    private void drawNeverloseTooltip(String text, float mx, float my) {
        UFontRenderer font = NeverloseTheme.smallFont();
        float padX = 9.0F;
        float padY = 6.0F;
        float width = font.getStringWidth(text) + padX * 2.0F + 5.0F;
        float height = font.getHeight() + padY * 2.0F;

        float x = mx + 14.0F;
        float y = my + 14.0F;
        float screenW = this.width / getCustomScale();
        float screenH = this.height / getCustomScale();
        if (x + width > screenW - 4) x = screenW - width - 4;
        if (y + height > screenH - 4) y = screenH - height - 4;
        if (x < 4) x = 4;
        if (y < 4) y = 4;

        NeverloseRender.shadow(x, y, x + width, y + height, NeverloseTheme.RADIUS_TOOLTIP, 8.0F, 0xCC000000);
        NeverloseRender.smoothRect(x, y, x + width, y + height, NeverloseTheme.RADIUS_TOOLTIP,
                NeverloseTheme.withAlpha(NeverloseTheme.SHEET, 0xF2));
        NeverloseRender.outline(x, y, x + width, y + height, NeverloseTheme.RADIUS_TOOLTIP, NeverloseTheme.SHEET_BORDER);
        NeverloseRender.smoothRect(x + 1, y + 5, x + 3, y + height - 5, 1.0F, NeverloseTheme.accent());
        NeverloseRender.text(font, text, x + padX + 4.0F, y + padY, NeverloseTheme.ITEM_TEXT);
    }

    private static boolean inside(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    // ==================================================================
    // Classic renderer (unchanged square layout)
    // ==================================================================

    private void drawMainGui(int mouseX, int mouseY, float anim) {
        GL11.glPushMatrix();
        GL11.glTranslatef(windowX + windowWidth / 2f, windowY + windowHeight / 2f, 0);
        GL11.glScalef(anim, anim, 1);
        GL11.glTranslatef(-(windowX + windowWidth / 2f), -(windowY + windowHeight / 2f), 0);

        UFontRenderer font48 = Zomrat.fontManager.getFont(36);
        UFontRenderer font36 = Zomrat.fontManager.getFont(36);
        UFontRenderer font30 = Zomrat.fontManager.getFont(36);

        int navHeight = font36.getHeight() * 2;

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme.getColor(System.currentTimeMillis(), 0);

        // Main Window Background (Square)
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new Color(16, 16, 16, 255).getRGB());
        // Top edge highlight (4px, no gaps)
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);
        // Nav bar bottom separator
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY + 4 + navHeight - 1,
                windowX + windowWidth, windowY + 4 + navHeight, new Color(40, 40, 40).getRGB());

        int navY = windowY + 4;
        float navInnerHeight = navHeight;

        font48.drawString("Zomrat", windowX + 15, navY + (navInnerHeight / 2f) - (font48.getHeight() / 2f), themeColor);

        // Horizontal Nav Bar Items (Right-aligned)
        int currentX = windowX + windowWidth - 20;

        String hudText = I18n.get("Edit HUD");
        float hudW = font36.getStringWidth(hudText);
        currentX -= hudW;
        boolean hudHovered = mouseX >= currentX - 5 && mouseX <= currentX + hudW + 5 && mouseY >= navY && mouseY <= navY + navHeight;
        font36.drawString(hudText, currentX, navY + (navInnerHeight / 2f) - (font36.getHeight() / 2f), hudHovered ? -1 : new Color(170, 170, 170).getRGB());

        String configText = I18n.get("Configs");
        currentX -= 25;
        float configW = font36.getStringWidth(configText);
        currentX -= configW;
        int configIndex = -1;
        for (int i = 0; i < categoryList.size(); i++) if (categoryList.get(i).getName().equals("Configs")) configIndex = i;
        boolean configSelected = (selectedCategory == configIndex);
        boolean configHovered = mouseX >= currentX - 5 && mouseX <= currentX + configW + 5 && mouseY >= navY && mouseY <= navY + navHeight;
        int configColor = configSelected ? -1 : (configHovered ? new Color(220, 220, 220).getRGB() : new Color(170, 170, 170).getRGB());
        font36.drawString(configText, currentX, navY + (navInnerHeight / 2f) - (font36.getHeight() / 2f), configColor);
        if (configSelected) {
            int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), configIndex * 30L);
            net.minecraft.client.gui.Gui.drawRect(currentX, navY + navHeight - 3, currentX + (int) configW, navY + navHeight, catColor);
        }

        String themeText = I18n.get("Theme");
        currentX -= 25;
        float themeW = font36.getStringWidth(themeText);
        currentX -= themeW;
        int themeIndex = -1;
        for (int i = 0; i < categoryList.size(); i++) if (categoryList.get(i).getName().equals("Theme")) themeIndex = i;
        boolean themeSelected = (selectedCategory == themeIndex);
        boolean themeHovered = mouseX >= currentX - 5 && mouseX <= currentX + themeW + 5 && mouseY >= navY && mouseY <= navY + navHeight;
        int themeColorCode = themeSelected ? -1 : (themeHovered ? new Color(220, 220, 220).getRGB() : new Color(170, 170, 170).getRGB());
        font36.drawString(themeText, currentX, navY + (navInnerHeight / 2f) - (font36.getHeight() / 2f), themeColorCode);
        if (themeSelected) {
            int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), themeIndex * 30L);
            net.minecraft.client.gui.Gui.drawRect(currentX, navY + navHeight - 3, currentX + (int) themeW, navY + navHeight, catColor);
        }

        for (int i = categoryList.size() - 1; i >= 0; i--) {
            CategoryComponent cat = categoryList.get(i);
            if (cat.getName().equals("Configs") || cat.getName().equals("Theme")) continue;

            String catName = I18n.get(cat.getName());
            currentX -= 25;
            float nameW = font36.getStringWidth(catName);
            currentX -= nameW;

            boolean selected = (i == selectedCategory);
            boolean hovered = mouseX >= currentX - 5 && mouseX <= currentX + nameW + 5 && mouseY >= navY && mouseY <= navY + navHeight;

            int color = selected ? -1 : (hovered ? new Color(220, 220, 220).getRGB() : new Color(170, 170, 170).getRGB());
            font36.drawString(catName, currentX, navY + (navInnerHeight / 2f) - (font36.getHeight() / 2f), color);

            if (selected) {
                int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), i * 30L);
                net.minecraft.client.gui.Gui.drawRect(currentX, navY + navHeight - 3, currentX + (int) nameW, navY + navHeight, catColor);
            }
        }

        // Draw Content
        CategoryComponent current = categoryList.get(selectedCategory);
        current.setLocation(windowX + 8, navY + navHeight + 8);
        current.setSize(windowWidth - 16, windowHeight - 4 - navHeight - 16);

        current.update(mouseX, mouseY);
        current.render(mouseX, mouseY);

        // Draw User Panel
        int panelY = windowY + windowHeight + 4;
        int panelH = 50;

        net.minecraft.client.gui.Gui.drawRect(windowX, panelY, windowX + windowWidth, panelY + panelH, new Color(16, 16, 16, 255).getRGB());
        net.minecraft.client.gui.Gui.drawRect(windowX, panelY, windowX + 4, panelY + panelH, themeColor);

        if (zomrat.clientmisc.backend.WebClient.currentAvatarLocation == null && zomrat.clientmisc.backend.WebClient.currentAvatarImage != null) {
            net.minecraft.client.renderer.texture.DynamicTexture dynamicTexture = new net.minecraft.client.renderer.texture.DynamicTexture(zomrat.clientmisc.backend.WebClient.currentAvatarImage);
            zomrat.clientmisc.backend.WebClient.currentAvatarLocation = net.minecraft.client.Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("avatar_" + zomrat.clientmisc.backend.WebClient.currentUid, dynamicTexture);
        }

        if (zomrat.clientmisc.backend.WebClient.currentAvatarLocation != null) {
            net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(zomrat.clientmisc.backend.WebClient.currentAvatarLocation);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(windowX + 8, panelY + 5, 0, 0, 40, 40, 40, 40);
        }

        String uname = zomrat.clientmisc.backend.WebClient.currentUsername != null ? zomrat.clientmisc.backend.WebClient.currentUsername : "";
        font36.drawString(uname, windowX + 56, panelY + 6, -1);
        font30.drawString(I18n.get("UID: ") + zomrat.clientmisc.backend.WebClient.currentUid, windowX + 56, panelY + 28, new Color(160, 160, 160).getRGB());

        String roleStr = zomrat.clientmisc.backend.WebClient.currentRole;
        if (roleStr == null || roleStr.isEmpty()) roleStr = I18n.get("User");
        else roleStr = I18n.get(roleStr);
        float roleWidth = font36.getStringWidth(roleStr);
        font36.drawString(roleStr, windowX + windowWidth - 10 - roleWidth, panelY + 6, themeColor);

        String pointsStr = I18n.get("Pts: ") + zomrat.clientmisc.backend.WebClient.currentPoints;
        float pointsWidth = font30.getStringWidth(pointsStr);
        font30.drawString(pointsStr, windowX + windowWidth - 10 - pointsWidth, panelY + 28, new Color(255, 200, 50).getRGB());

        GL11.glPopMatrix();

        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            current.onScroll(mouseX, mouseY, wheel > 0 ? 1 : -1);
        }
    }

    // ==================================================================
    // Input
    // ==================================================================

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (overlayClickHandler != null && overlayClickHandler.get()) {
            return; // click was intercepted by overlay
        }

        float scale = getCustomScale();
        int guiX = mouseX;
        int guiY = mouseY;
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);

        if (ClientTheme.getInstance().isNeverloseClickGui()) {
            mouseClickedNeverlose(mouseX, mouseY, mouseButton);
            return;
        }

        // Debug button click
        int debugX = 10;
        int debugY = (int) (this.height / scale) - 30;
        int debugW = 80;
        int debugH = 20;
        if (mouseX >= debugX && mouseX <= debugX + debugW && mouseY >= debugY && mouseY <= debugY + debugH) {
            if (mouseButton == 0) {
                debugHudMode = !debugHudMode;
                return;
            }
        }

        UFontRenderer font36 = Zomrat.fontManager.getFont(36);
        int navHeight = font36.getHeight() * 2;
        int navY = windowY + 4;

        if (mouseButton == 0 && mouseY >= navY && mouseY <= navY + navHeight && mouseX >= windowX && mouseX <= windowX + windowWidth) {
            isDragging = true;
            dragX = mouseX - windowX;
            dragY = mouseY - windowY;
        }

        int currentX = windowX + windowWidth - 20;

        String hudText = I18n.get("Edit HUD");
        float hudW = font36.getStringWidth(hudText);
        currentX -= hudW;
        if (mouseX >= currentX - 5 && mouseX <= currentX + hudW + 5 && mouseY >= navY && mouseY <= navY + navHeight) {
            if (mouseButton == 0) {
                this.mc.displayGuiScreen(new GuiEditHUD());
                return;
            }
        }

        String configText = I18n.get("Configs");
        currentX -= 25;
        float configW = font36.getStringWidth(configText);
        currentX -= configW;
        if (mouseX >= currentX - 5 && mouseX <= currentX + configW + 5 && mouseY >= navY && mouseY <= navY + navHeight) {
            if (mouseButton == 0) {
                for (int i = 0; i < categoryList.size(); i++) if (categoryList.get(i).getName().equals("Configs")) { selectedCategory = i; return; }
            }
        }

        String themeText = I18n.get("Theme");
        currentX -= 25;
        float themeW = font36.getStringWidth(themeText);
        currentX -= themeW;
        if (mouseX >= currentX - 5 && mouseX <= currentX + themeW + 5 && mouseY >= navY && mouseY <= navY + navHeight) {
            if (mouseButton == 0) {
                for (int i = 0; i < categoryList.size(); i++) if (categoryList.get(i).getName().equals("Theme")) { selectedCategory = i; return; }
            }
        }

        for (int i = categoryList.size() - 1; i >= 0; i--) {
            CategoryComponent cat = categoryList.get(i);
            if (cat.getName().equals("Configs") || cat.getName().equals("Theme")) continue;

            String catName = I18n.get(cat.getName());
            currentX -= 25;
            float nameW = font36.getStringWidth(catName);
            currentX -= nameW;

            if (mouseX >= currentX - 5 && mouseX <= currentX + nameW + 5 && mouseY >= navY && mouseY <= navY + navHeight) {
                if (mouseButton == 0) {
                    selectedCategory = i;
                    return;
                }
            }
        }

        CategoryComponent current = categoryList.get(selectedCategory);
        current.mousePressed(mouseX, mouseY, mouseButton);
    }

    private void mouseClickedNeverlose(int mx, int my, int button) {
        float railX = nlRailX();
        float railW = nlRailWidth();

        // top bar & sidebar logo: drag + save + close
        if (my >= windowY && my <= windowY + NeverloseTheme.HEADER_H) {
            float closeSize = 24.0F;
            float closeX = windowX + windowWidth - 16.0F - closeSize;
            float closeY = windowY + NeverloseTheme.HEADER_H / 2.0F - closeSize / 2.0F;
            if (inside(mx, my, closeX, closeY, closeSize, closeSize) && button == 0) {
                this.mc.displayGuiScreen(null);
                return;
            }
            if (inside(mx, my, nlSaveBtnX(), nlSaveBtnY(), nlSaveBtnW(), nlSaveBtnH()) && button == 0) {
                try {
                    zomrat.clientmisc.config.ConfigManager.saveConfig("default");
                    nlSaveFeedbackUntil = System.currentTimeMillis() + 1200L;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return;
            }
            if (button == 0 && mx >= windowX && mx <= windowX + windowWidth) {
                isDragging = true;
                dragX = mx - windowX;
                dragY = my - windowY;
            }
            return;
        }

        // left sidebar
        if (mx >= windowX && mx <= windowX + NeverloseTheme.SIDEBAR_W) {
            for (int i = 0; i < categoryList.size(); i++) {
                float y = nlTabY(i);
                if (inside(mx, my, railX, y, railW, NeverloseTheme.TAB_H)) {
                    if (button == 0 && selectedCategory != i) {
                        selectedCategory = i;
                    }
                    return;
                }
            }
            if (inside(mx, my, railX, nlActionRowY(1), railW, NeverloseTheme.TAB_H) && button == 0) {
                this.mc.displayGuiScreen(new GuiEditHUD());
                return;
            }
            if (inside(mx, my, railX, nlActionRowY(0), railW, NeverloseTheme.TAB_H) && button == 0) {
                debugHudMode = !debugHudMode;
                return;
            }
            return;
        }

        categoryList.get(selectedCategory).mousePressed(mx, my, button);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0) {
            isDragging = false;
        }
        float scale = getCustomScale();
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);
        categoryList.get(selectedCategory).mouseReleased(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (!isDragging) return;
        float scale = getCustomScale();
        int mx = (int) (mouseX / scale);
        int my = (int) (mouseY / scale);
        windowX = mx - dragX;
        windowY = my - dragY;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {
        if (keyCode == 1) {
            openAnimation.setTarget(0);
            nlOpen.set(0.0F, NeverloseTheme.ANIM_OPEN);
            this.mc.displayGuiScreen(null);
        } else {
            categoryList.get(selectedCategory).keyTyped(typedChar, keyCode);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
