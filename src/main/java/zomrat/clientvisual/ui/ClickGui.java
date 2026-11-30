package zomrat.clientvisual.ui;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientother.module.Module;
import zomrat.clientother.module.modules.*;
import zomrat.clientvisual.ui.clickgui.components.CategoryComponent;
import zomrat.clientvisual.ui.clickgui.components.RageCategoryComponent;

import zomrat.clientvisual.render.Animation;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import java.util.regex.Matcher;
import org.lwjgl.input.Keyboard;

import zomrat.clientother.util.text.I18n;

import java.awt.Color;
import java.io.File;
import java.util.*;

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

    public int getWindowX() { return windowX; }
    public void setWindowX(int windowX) { this.windowX = windowX; }
    public int getWindowY() { return windowY; }
    public void setWindowY(int windowY) { this.windowY = windowY; }
    
    public static boolean debugHudMode = false;
    public static String motdCache = null;
    
    // Tooltips
    public static String currentTooltip = null;
    private Animation tooltipAnim = new Animation(0, 0, 0.15f);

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
        categoryList.add(new zomrat.clientvisual.ui.clickgui.components.ThemeCategoryComponent("Theme", themeModules));
        categoryList.add(new zomrat.clientvisual.ui.clickgui.components.ConfigCategoryComponent("Configs"));
        categoryList.add(new zomrat.clientlua.gui.ScriptCategoryComponent("Scripts"));
    }

    public static ClickGui getInstance() {
        return instance;
    }

    public float getCustomScale() {
        int themeScaleSetting = zomrat.clientother.module.modules.ClientTheme.getInstance().clickGuiScale.getValue();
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
        
        motdCache = "Loading...";
        new Thread(() -> {
            try {
                String ann = zomrat.clientmisc.backend.WebClient.getAnnouncement();
                if (ann != null && !ann.isEmpty()) {
                    motdCache = ann;
                } else {
                    motdCache = "Failed to fetch announcement.";
                }
            } catch (Exception e) {
                motdCache = "Failed to fetch announcement.";
            }
        }).start();

        // Auto-sync local Lua scripts from directory
        try {
            zomrat.clientlua.ScriptManager.getInstance().scanScripts();
        } catch (Exception ignored) {}
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        float scale = getCustomScale();
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);
        
        if (isDragging) {
            windowX = mouseX - dragX;
            windowY = mouseY - dragY;
        }
        
        String tooltipToRender = currentTooltip;
        currentTooltip = null; // Reset for this frame
        
        openAnimation.update();
        float anim = openAnimation.getValue();
        if (!debugHudMode) {
            drawRect(0, 0, (int)(this.width / scale) + 100, (int)(this.height / scale) + 100, new Color(0, 0, 0, (int)(100 * anim)).getRGB());
        }
        
        GL11.glPushMatrix();
        GL11.glScalef(scale, scale, 1.0f);
        
        drawMainGui(mouseX, mouseY, anim);
        
        // Draw Debug HUD Button in bottom left
        int debugX = 10;
        int debugY = (int)(this.height / scale) - 60;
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
        tooltipAnim.setTarget((tooltipToRender != null && zomrat.clientother.module.modules.ClientTheme.getInstance().showTooltips.getValue()) ? 1 : 0);
        tooltipAnim.update();
        
        float tAnim = tooltipAnim.getValue();
        Runnable currentOverlay = overlayRenderHandler;
        overlayRenderHandler = null;
        
        if (currentOverlay != null) {
            currentOverlay.run();
        }

        if (tAnim > 0 && tooltipToRender != null) {
            zomrat.clientvisual.font.UFontRenderer font = zomrat.Zomrat.fontManager.getFont(36);
            int paddingX = 8;
            int paddingY = 8;
            float textWidth = font.getStringWidth(tooltipToRender);
            float boxWidth = textWidth + paddingX * 2;
            float boxHeight = 32;
            
            float tipX = mouseX + 12;
            float tipY = mouseY + 12;
            
            // Bounds check
            if (tipX + boxWidth > (this.width / scale)) {
                tipX = (this.width / scale) - boxWidth - 2;
            }
            if (tipY + boxHeight > (this.height / scale)) {
                tipY = (this.height / scale) - boxHeight - 2;
            }
            
            int alpha = (int)(240 * tAnim);
            int lineAlpha = (int)(255 * tAnim);
            int textAlpha = (int)(255 * tAnim);
            
            int bgColor = new Color(15, 15, 15, alpha).getRGB();
            int r = (themeColor >> 16) & 0xFF;
            int g = (themeColor >> 8) & 0xFF;
            int b = themeColor & 0xFF;
            int lineColor = new Color(r, g, b, lineAlpha).getRGB();
            int textColor = new Color(220, 220, 220, textAlpha).getRGB();
            
            // Draw Box
            net.minecraft.client.gui.Gui.drawRect((int)tipX, (int)tipY, (int)(tipX + boxWidth), (int)(tipY + boxHeight), bgColor);
            net.minecraft.client.gui.Gui.drawRect((int)tipX, (int)tipY, (int)tipX + 1, (int)(tipY + boxHeight), lineColor);
            
            font.drawString(tooltipToRender, tipX + paddingX, tipY + paddingY, textColor);
        }
        GL11.glPopMatrix();
    }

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
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY + 4 + navHeight - 1, windowX + windowWidth, windowY + 4 + navHeight, new Color(40, 40, 40).getRGB());

        int navY = windowY + 4;
        float navInnerHeight = navHeight;

        font48.drawString("Zomrat", windowX + 15, navY + (navInnerHeight / 2f) - (font48.getHeight() / 2f), themeColor);

        // Horizontal Nav Bar Items (Right-aligned)
        int currentX = windowX + windowWidth - 20;

        // Draw Edit HUD Button
        String hudText = zomrat.clientother.util.text.I18n.get("Edit HUD");
        float hudW = font36.getStringWidth(hudText);
        currentX -= hudW;
        boolean hudHovered = mouseX >= currentX - 5 && mouseX <= currentX + hudW + 5 && mouseY >= navY && mouseY <= navY + navHeight;
        font36.drawString(hudText, currentX, navY + (navInnerHeight / 2f) - (font36.getHeight() / 2f), hudHovered ? -1 : new Color(170, 170, 170).getRGB());

        // Draw Configs Button
        String configText = zomrat.clientother.util.text.I18n.get("Configs");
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
            net.minecraft.client.gui.Gui.drawRect(currentX, navY + navHeight - 3, currentX + (int)configW, navY + navHeight, catColor);
        }

        // Draw Theme Button
        String themeText = zomrat.clientother.util.text.I18n.get("Theme");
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
            net.minecraft.client.gui.Gui.drawRect(currentX, navY + navHeight - 3, currentX + (int)themeW, navY + navHeight, catColor);
        }

        // Draw normal categories
        for (int i = categoryList.size() - 1; i >= 0; i--) {
            CategoryComponent cat = categoryList.get(i);
            if (cat.getName().equals("Configs") || cat.getName().equals("Theme")) continue;
            
            String catName = zomrat.clientother.util.text.I18n.get(cat.getName());
            currentX -= 25;
            float nameW = font36.getStringWidth(catName);
            currentX -= nameW;
            
            boolean selected = (i == selectedCategory);
            boolean hovered = mouseX >= currentX - 5 && mouseX <= currentX + nameW + 5 && mouseY >= navY && mouseY <= navY + navHeight;
            
            int color = selected ? -1 : (hovered ? new Color(220, 220, 220).getRGB() : new Color(170, 170, 170).getRGB());
            font36.drawString(catName, currentX, navY + (navInnerHeight / 2f) - (font36.getHeight() / 2f), color);
            
            if (selected) {
                int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), i * 30L);
                net.minecraft.client.gui.Gui.drawRect(currentX, navY + navHeight - 3, currentX + (int)nameW, navY + navHeight, catColor);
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
        
        // Panel Background
        net.minecraft.client.gui.Gui.drawRect(windowX, panelY, windowX + windowWidth, panelY + panelH, new Color(16, 16, 16, 255).getRGB());
        // Left accent line
        net.minecraft.client.gui.Gui.drawRect(windowX, panelY, windowX + 4, panelY + panelH, themeColor);
        
        // Setup Avatar if needed
        if (zomrat.clientmisc.backend.WebClient.currentAvatarLocation == null && zomrat.clientmisc.backend.WebClient.currentAvatarImage != null) {
            net.minecraft.client.renderer.texture.DynamicTexture dynamicTexture = new net.minecraft.client.renderer.texture.DynamicTexture(zomrat.clientmisc.backend.WebClient.currentAvatarImage);
            zomrat.clientmisc.backend.WebClient.currentAvatarLocation = net.minecraft.client.Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("avatar_" + zomrat.clientmisc.backend.WebClient.currentUid, dynamicTexture);
        }
        
        // Draw Avatar
        if (zomrat.clientmisc.backend.WebClient.currentAvatarLocation != null) {
            net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(zomrat.clientmisc.backend.WebClient.currentAvatarLocation);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(windowX + 8, panelY + 5, 0, 0, 40, 40, 40, 40);
        }
        
        // Left Side: Username and UID
        String uname = zomrat.clientmisc.backend.WebClient.currentUsername != null ? zomrat.clientmisc.backend.WebClient.currentUsername : "";
        font36.drawString(uname, windowX + 56, panelY + 6, -1);
        font30.drawString(zomrat.clientother.util.text.I18n.get("UID: ") + zomrat.clientmisc.backend.WebClient.currentUid, windowX + 56, panelY + 28, new Color(160, 160, 160).getRGB());
        
        // Right Side: Role and Points
        String roleStr = zomrat.clientmisc.backend.WebClient.currentRole;
        if (roleStr == null || roleStr.isEmpty()) roleStr = zomrat.clientother.util.text.I18n.get("User");
        else roleStr = zomrat.clientother.util.text.I18n.get(roleStr);
        float roleWidth = font36.getStringWidth(roleStr);
        font36.drawString(roleStr, windowX + windowWidth - 10 - roleWidth, panelY + 6, themeColor);
        
        String pointsStr = zomrat.clientother.util.text.I18n.get("Pts: ") + zomrat.clientmisc.backend.WebClient.currentPoints;
        float pointsWidth = font30.getStringWidth(pointsStr);
        font30.drawString(pointsStr, windowX + windowWidth - 10 - pointsWidth, panelY + 28, new Color(255, 200, 50).getRGB());

        GL11.glPopMatrix();

        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            current.onScroll(mouseX, mouseY, wheel > 0 ? 1 : -1);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (overlayClickHandler != null && overlayClickHandler.get()) {
            return; // click was intercepted by overlay
        }
        
        float scale = getCustomScale();
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);
        // Debug button click
        int debugX = 10;
        int debugY = (int)(this.height / scale) - 30;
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

        String hudText = zomrat.clientother.util.text.I18n.get("Edit HUD");
        float hudW = font36.getStringWidth(hudText);
        currentX -= hudW;
        if (mouseX >= currentX - 5 && mouseX <= currentX + hudW + 5 && mouseY >= navY && mouseY <= navY + navHeight) {
            if (mouseButton == 0) {
                this.mc.displayGuiScreen(new GuiEditHUD());
                return;
            }
        }
        
        String configText = zomrat.clientother.util.text.I18n.get("Configs");
        currentX -= 25;
        float configW = font36.getStringWidth(configText);
        currentX -= configW;
        if (mouseX >= currentX - 5 && mouseX <= currentX + configW + 5 && mouseY >= navY && mouseY <= navY + navHeight) {
            if (mouseButton == 0) {
                for (int i = 0; i < categoryList.size(); i++) if (categoryList.get(i).getName().equals("Configs")) { selectedCategory = i; return; }
            }
        }
        
        String themeText = zomrat.clientother.util.text.I18n.get("Theme");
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
            
            String catName = zomrat.clientother.util.text.I18n.get(cat.getName());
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
    
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {

        if (keyCode == 1) {
            openAnimation.setTarget(0);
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

