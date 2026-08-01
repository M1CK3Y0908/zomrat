package arcadium.ui;

import arcadium.Arcadium;
import arcadium.font.UFontRenderer;
import arcadium.module.Module;
import arcadium.module.modules.*;
import arcadium.ui.components.CategoryComponent;
import arcadium.ui.components.RageBotCategoryComponent;
import arcadium.ui.components.ArsenalCategoryComponent;
import arcadium.util.Animation;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.io.File;
import java.util.*;

public class ClickGui extends GuiScreen {
    private static ClickGui instance;
    private final File configFile = new File("./config/Arcadium/", "clickgui.txt");
    private final ArrayList<CategoryComponent> categoryList;

    private int windowX;
    private int windowY;
    private final int windowWidth = 450;
    private final int windowHeight = 320;
    private int selectedCategory = 0;
    private final Animation openAnimation = new Animation(0, 0, 0.15f);

    public int getWindowX() { return windowX; }
    public void setWindowX(int windowX) { this.windowX = windowX; }
    public int getWindowY() { return windowY; }
    public void setWindowY(int windowY) { this.windowY = windowY; }
    
    public static boolean debugHudMode = false;
    public static String motdCache = null;

    public ClickGui() {
        instance = this;

        List<Module> combatModules = new ArrayList<>();
        combatModules.add(Arcadium.moduleManager.getModule(RageBot.class));

        List<Module> movementModules = new ArrayList<>();

        List<Module> renderModules = new ArrayList<>();
        renderModules.add(Arcadium.moduleManager.getModule(ESP.class));
        renderModules.add(Arcadium.moduleManager.getModule(TeamESP.class));
        renderModules.add(Arcadium.moduleManager.getModule(DownedESP.class));
        renderModules.add(Arcadium.moduleManager.getModule(ItemESP.class));
        renderModules.add(Arcadium.moduleManager.getModule(Chams.class));
        renderModules.add(Arcadium.moduleManager.getModule(FullBright.class));
        renderModules.add(Arcadium.moduleManager.getModule(Tracers.class));
        renderModules.add(Arcadium.moduleManager.getModule(BulletTrails.class));
        renderModules.add(Arcadium.moduleManager.getModule(NameTags.class));
        renderModules.add(Arcadium.moduleManager.getModule(ViewClip.class));
        renderModules.add(Arcadium.moduleManager.getModule(NoHurtCam.class));
        renderModules.add(Arcadium.moduleManager.getModule(HUD.class));
        renderModules.add(Arcadium.moduleManager.getModule(GuiModule.class));
        renderModules.add(Arcadium.moduleManager.getModule(Radar.class));
        renderModules.add(Arcadium.moduleManager.getModule(BabyZombieWarning.class));

        List<Module> playerModules = new ArrayList<>();
        playerModules.add(Arcadium.moduleManager.getModule(AutoRevive.class));

        List<Module> themeModules = new ArrayList<>();
        themeModules.add(Arcadium.moduleManager.getModule(ClientTheme.class));

        Comparator<Module> comparator = Comparator.comparing(m -> m.getName().toLowerCase());
        combatModules.sort(comparator);
        movementModules.sort(comparator);
        renderModules.sort(comparator);
        playerModules.sort(comparator);

        this.categoryList = new ArrayList<>();
        categoryList.add(new RageBotCategoryComponent("RageBot", combatModules));
        categoryList.add(new ArsenalCategoryComponent("Arsenal", movementModules));
        categoryList.add(new CategoryComponent("Render", renderModules));
        categoryList.add(new CategoryComponent("Player", playerModules));
        categoryList.add(new arcadium.ui.components.ThemeCategoryComponent("Theme", themeModules));
        categoryList.add(new arcadium.ui.components.ConfigCategoryComponent("Configs"));
    }

    public static ClickGui getInstance() {
        return instance;
    }

    @Override
    public void initGui() {
        super.initGui();
        windowX = (this.width - windowWidth) / 2;
        windowY = (this.height - windowHeight) / 2;
        openAnimation.setValue(0);
        openAnimation.setTarget(1);
        
        if (motdCache == null) {
            new Thread(() -> {
                try {
                    java.net.URL url = new java.net.URL(arcadium.auth.WebClient.API_BASE + "/client/status");
                    java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    if (conn.getResponseCode() == 200) {
                        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream(), "utf-8"));
                        StringBuilder response = new StringBuilder();
                        String line;
                        while ((line = br.readLine()) != null) response.append(line.trim());
                        com.google.gson.JsonObject res = new com.google.gson.JsonParser().parse(response.toString()).getAsJsonObject();
                        if (res.has("success") && res.get("success").getAsBoolean()) {
                            com.google.gson.JsonObject settings = res.getAsJsonObject("settings");
                            if (settings.has("motd")) {
                                motdCache = settings.get("motd").getAsString();
                            }
                        }
                    }
                } catch (Exception e) {}
                if (motdCache == null) motdCache = "Failed to fetch announcement.";
            }).start();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        openAnimation.update();
        float anim = openAnimation.getValue();
        if (!debugHudMode) {
            drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, (int)(100 * anim)).getRGB());
        }
        drawMainGui(mouseX, mouseY, anim);
        
        // Draw Debug HUD Button in bottom left
        int debugX = 10;
        int debugY = this.height - 30;
        int debugW = 80;
        int debugH = 20;
        boolean debugHovered = mouseX >= debugX && mouseX <= debugX + debugW && mouseY >= debugY && mouseY <= debugY + debugH;
        
        net.minecraft.client.gui.Gui.drawRect(debugX, debugY, debugX + debugW, debugY + debugH, new Color(30, 30, 30, 255).getRGB());
        if (debugHovered) {
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY, debugX + debugW, debugY + debugH, new Color(50, 50, 50, 255).getRGB());
        }
        if (debugHudMode) {
            int themeColor = arcadium.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY + debugH - 1, debugX + debugW, debugY + debugH, themeColor);
            Arcadium.fontManager.getFont(18).drawString("Debug [ON]", debugX + 8, debugY + 5, themeColor);
        } else {
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY + debugH - 1, debugX + debugW, debugY + debugH, new Color(15, 15, 15, 255).getRGB());
            Arcadium.fontManager.getFont(18).drawString("Debug", debugX + 22, debugY + 5, new Color(170, 170, 170).getRGB());
        }
    }

    private void drawMainGui(int mouseX, int mouseY, float anim) {
        GL11.glPushMatrix();
        GL11.glTranslatef(windowX + windowWidth / 2f, windowY + windowHeight / 2f, 0);
        GL11.glScalef(anim, anim, 1);
        GL11.glTranslatef(-(windowX + windowWidth / 2f), -(windowY + windowHeight / 2f), 0);

        int sidebarWidth = 100;

        // Main Window Background (Square)
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new Color(20, 20, 20, 240).getRGB());
        
        // Sidebar Background (Square)
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + sidebarWidth, windowY + windowHeight, new Color(15, 15, 15, 255).getRGB());
        
        // Top edge highlight
        net.minecraft.client.gui.Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 2, ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0));

        UFontRenderer font24 = Arcadium.fontManager.getFont(24);
        UFontRenderer font18 = Arcadium.fontManager.getFont(18);
        UFontRenderer iconFont = Arcadium.fontManager.getIconFont(20);

        font24.drawString("Arcadium", windowX + 15, windowY + 15, ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0));
        
        int catY = windowY + 50;
        for (int i = 0; i < categoryList.size(); i++) {
            CategoryComponent cat = categoryList.get(i);
            if (cat.getName().equals("Configs") || cat.getName().equals("Theme")) continue;
            
            boolean selected = (i == selectedCategory);
            
            if (selected) {
                int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), i * 30L);
                net.minecraft.client.gui.Gui.drawRect(windowX + 5, catY, windowX + sidebarWidth - 5, catY + 25, new Color(40, 40, 40, 200).getRGB());
                net.minecraft.client.gui.Gui.drawRect(windowX + 5, catY + 5, windowX + 7, catY + 20, catColor);
            }
            
            String icon = "";
            switch (cat.getName()) {
                case "RageBot": icon = "\uf05b"; break;
                case "Arsenal": icon = "\uf0e7"; break;
                case "Render": icon = "\uf06e"; break;
                case "Player": icon = "\uf007"; break;
            }
            
            int color = selected ? -1 : new Color(170, 170, 170).getRGB();
            iconFont.drawString(icon, windowX + 15, catY + 5, color);
            font18.drawString(cat.getName(), windowX + 35, catY + 5, color);
            catY += 30;
        }

        // Draw Edit HUD Button
        int btnWidth = 100;
        int btnHeight = 25;
        int btnX = windowX;
        int btnY = windowY + windowHeight - btnHeight;
        
        // Draw Theme Button
        int themeBtnY = btnY - (btnHeight * 2);
        boolean themeBtnHovered = mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= themeBtnY && mouseY <= themeBtnY + btnHeight;
        int themeIndex = -1;
        for (int i = 0; i < categoryList.size(); i++) {
            if (categoryList.get(i).getName().equals("Theme")) {
                themeIndex = i;
                break;
            }
        }
        boolean themeSelected = (selectedCategory == themeIndex);

        net.minecraft.client.gui.Gui.drawRect(btnX, themeBtnY, btnX + btnWidth, themeBtnY + btnHeight, new Color(30, 30, 30, 255).getRGB());
        if (themeBtnHovered || themeSelected) {
            net.minecraft.client.gui.Gui.drawRect(btnX, themeBtnY, btnX + btnWidth, themeBtnY + btnHeight, new Color(50, 50, 50, 255).getRGB());
        }
        net.minecraft.client.gui.Gui.drawRect(btnX, themeBtnY, btnX + btnWidth, themeBtnY + 1, new Color(15, 15, 15, 255).getRGB()); // Separator
        if (themeSelected) {
            int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), themeIndex * 30L);
            net.minecraft.client.gui.Gui.drawRect(windowX + 5, themeBtnY + 5, windowX + 7, themeBtnY + 20, catColor);
        }
        iconFont.drawString("\uf53f", btnX + 10, themeBtnY + 7, -1);
        font18.drawString("Theme", btnX + 30, themeBtnY + 7, -1);

        // Draw Configs Button
        int configBtnY = btnY - btnHeight;
        boolean configBtnHovered = mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= configBtnY && mouseY <= configBtnY + btnHeight;
        int configIndex = -1;
        for (int i = 0; i < categoryList.size(); i++) {
            if (categoryList.get(i).getName().equals("Configs")) {
                configIndex = i;
                break;
            }
        }
        boolean configSelected = (selectedCategory == configIndex);

        net.minecraft.client.gui.Gui.drawRect(btnX, configBtnY, btnX + btnWidth, configBtnY + btnHeight, new Color(30, 30, 30, 255).getRGB());
        if (configBtnHovered || configSelected) {
            net.minecraft.client.gui.Gui.drawRect(btnX, configBtnY, btnX + btnWidth, configBtnY + btnHeight, new Color(50, 50, 50, 255).getRGB());
        }
        net.minecraft.client.gui.Gui.drawRect(btnX, configBtnY, btnX + btnWidth, configBtnY + 1, new Color(15, 15, 15, 255).getRGB()); // Separator
        if (configSelected) {
            int catColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), configIndex * 30L);
            net.minecraft.client.gui.Gui.drawRect(windowX + 5, configBtnY + 5, windowX + 7, configBtnY + 20, catColor);
        }
        iconFont.drawString("\uf013", btnX + 10, configBtnY + 7, -1);
        font18.drawString("Configs", btnX + 30, configBtnY + 7, -1);

        // Draw Edit HUD Button
        boolean btnHovered = mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight;
        net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + btnHeight, new Color(30, 30, 30, 255).getRGB());
        if (btnHovered) {
            net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + btnHeight, new Color(50, 50, 50, 255).getRGB());
        }
        net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + 1, new Color(15, 15, 15, 255).getRGB()); // Separator
        iconFont.drawString("\uf044", btnX + 10, btnY + 7, -1);
        font18.drawString("Edit HUD", btnX + 30, btnY + 7, -1);

        // Draw Content
        CategoryComponent current = categoryList.get(selectedCategory);
        current.setLocation(windowX + sidebarWidth + 8, windowY + 8);
        current.setSize(windowWidth - sidebarWidth - 16, windowHeight - 16);
        
        current.update(mouseX, mouseY);
        current.render(mouseX, mouseY);

        // Draw User Panel
        int panelY = windowY + windowHeight + 4;
        int panelH = 32;
        
        // Panel Background
        net.minecraft.client.gui.Gui.drawRect(windowX, panelY, windowX + windowWidth, panelY + panelH, new Color(20, 20, 20, 240).getRGB());
        
        // Left accent line
        int themeColor = ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        net.minecraft.client.gui.Gui.drawRect(windowX, panelY, windowX + 2, panelY + panelH, themeColor);
        
        // Setup Avatar if needed
        if (arcadium.auth.WebClient.currentAvatarLocation == null && arcadium.auth.WebClient.currentAvatarImage != null) {
            net.minecraft.client.renderer.texture.DynamicTexture dynamicTexture = new net.minecraft.client.renderer.texture.DynamicTexture(arcadium.auth.WebClient.currentAvatarImage);
            arcadium.auth.WebClient.currentAvatarLocation = net.minecraft.client.Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("avatar_" + arcadium.auth.WebClient.currentUid, dynamicTexture);
        }
        
        // Draw Avatar
        if (arcadium.auth.WebClient.currentAvatarLocation != null) {
            net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(arcadium.auth.WebClient.currentAvatarLocation);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(windowX + 4, panelY + 4, 0, 0, 24, 24, 24, 24);
        }
        
        // Left Side: Username and UID
        font18 = Arcadium.fontManager.getFont(18);
        UFontRenderer font15 = Arcadium.fontManager.getFont(15);
        String uname = arcadium.auth.WebClient.currentUsername != null ? arcadium.auth.WebClient.currentUsername : "";
        font18.drawString(uname, windowX + 32, panelY + 2, themeColor);
        font15.drawString("UID: " + arcadium.auth.WebClient.currentUid, windowX + 32, panelY + 18, themeColor);
        
        // Right Side: Role and Points
        String roleStr = arcadium.auth.WebClient.currentRole;
        if (roleStr == null || roleStr.isEmpty()) roleStr = "User";
        float roleWidth = font18.getStringWidth(roleStr);
        font18.drawString(roleStr, windowX + windowWidth - 4 - roleWidth, panelY + 2, themeColor);
        
        String pointsStr = "Pts: " + arcadium.auth.WebClient.currentPoints;
        float pointsWidth = font15.getStringWidth(pointsStr);
        font15.drawString(pointsStr, windowX + windowWidth - 4 - pointsWidth, panelY + 18, themeColor);

        // Draw Announcement Window
        if (arcadium.module.modules.ClientTheme.getInstance().showAnnouncement.getValue()) {
            int annX = windowX + windowWidth + 4;
            int annY = windowY;
            int annWidth = 200;
            int annHeight = windowHeight + panelH + 4;
            
            net.minecraft.client.gui.Gui.drawRect(annX, annY, annX + annWidth, annY + annHeight, new Color(20, 20, 20, 240).getRGB());
            net.minecraft.client.gui.Gui.drawRect(annX, annY, annX + annWidth, annY + 2, themeColor);
            
            font24.drawString("Announcement", annX + 10, annY + 15, themeColor);
            net.minecraft.client.gui.Gui.drawRect(annX + 10, annY + 40, annX + annWidth - 10, annY + 41, new Color(40, 40, 40, 255).getRGB());
            
            if (motdCache != null) {
                StringBuilder currentLine = new StringBuilder();
                int textY = annY + 55;
                for (int i = 0; i < motdCache.length(); i++) {
                    char c = motdCache.charAt(i);
                    if (c == '\n') {
                        font18.drawString(currentLine.toString(), annX + 10, textY, -1);
                        textY += 15;
                        currentLine = new StringBuilder();
                        continue;
                    }
                    if (font18.getStringWidth(currentLine.toString() + c) > annWidth - 20) {
                        font18.drawString(currentLine.toString(), annX + 10, textY, -1);
                        textY += 15;
                        currentLine = new StringBuilder(String.valueOf(c));
                    } else {
                        currentLine.append(c);
                    }
                }
                if (currentLine.length() > 0) {
                    font18.drawString(currentLine.toString(), annX + 10, textY, -1);
                }
            } else {
                font18.drawString("Loading...", annX + 10, annY + 55, new Color(170, 170, 170).getRGB());
            }
        }

        GL11.glPopMatrix();

        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            current.onScroll(mouseX, mouseY, wheel > 0 ? 1 : -1);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        // Debug button click
        int debugX = 10;
        int debugY = this.height - 30;
        int debugW = 80;
        int debugH = 20;
        if (mouseX >= debugX && mouseX <= debugX + debugW && mouseY >= debugY && mouseY <= debugY + debugH) {
            if (mouseButton == 0) {
                debugHudMode = !debugHudMode;
                return;
            }
        }
        
        int btnWidth = 100;
        int btnHeight = 25;
        int btnX = windowX;
        int btnY = windowY + windowHeight - btnHeight;
        if (mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
            if (mouseButton == 0) {
                this.mc.displayGuiScreen(new GuiEditHUD());
                return;
            }
        }

        int catY = windowY + 50;
        for (int i = 0; i < categoryList.size(); i++) {
            if (categoryList.get(i).getName().equals("Configs") || categoryList.get(i).getName().equals("Theme")) continue;
            if (mouseX >= windowX && mouseX <= windowX + 100 && mouseY >= catY && mouseY <= catY + 25) {
                selectedCategory = i;
                return;
            }
            catY += 30;
        }

        int themeBtnY = btnY - (btnHeight * 2);
        if (mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= themeBtnY && mouseY <= themeBtnY + btnHeight) {
            if (mouseButton == 0) {
                for (int i = 0; i < categoryList.size(); i++) {
                    if (categoryList.get(i).getName().equals("Theme")) {
                        selectedCategory = i;
                        return;
                    }
                }
            }
        }

        int configBtnY = btnY - btnHeight;
        if (mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= configBtnY && mouseY <= configBtnY + btnHeight) {
            if (mouseButton == 0) {
                for (int i = 0; i < categoryList.size(); i++) {
                    if (categoryList.get(i).getName().equals("Configs")) {
                        selectedCategory = i;
                        return;
                    }
                }
            }
        }

        CategoryComponent current = categoryList.get(selectedCategory);
        current.mousePressed(mouseX, mouseY, mouseButton);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        categoryList.get(selectedCategory).mouseReleased(mouseX, mouseY, mouseButton);
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) {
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
