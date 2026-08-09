package arcadium.clientvisual.ui;

import arcadium.Arcadium;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientother.module.Module;
import arcadium.clientother.module.modules.*;
import arcadium.clientvisual.ui.clickgui.components.CategoryComponent;
import arcadium.clientvisual.ui.clickgui.components.RageBotCategoryComponent;
import arcadium.clientvisual.ui.clickgui.components.ArsenalCategoryComponent;
import arcadium.clientother.util.render.Animation;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import arcadium.clientvisual.ui.clickgui.components.EmojiPicker;
import arcadium.clientother.util.font.EmojiManager;
import java.util.regex.Matcher;
import org.lwjgl.input.Keyboard;

import arcadium.clientother.util.text.I18n;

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
    public static int rightTabIndex = 0; // 0 = Ann, 1 = IRC, 2 = Info
    public static float ircScrollOffset = 0f;
    
    // Tooltips
    public static String currentTooltip = null;
    private Animation tooltipAnim = new Animation(0, 0, 0.15f);
    
    private net.minecraft.client.gui.GuiTextField ircInput;
    private EmojiPicker emojiPicker;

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
        categoryList.add(new arcadium.clientvisual.ui.clickgui.components.ThemeCategoryComponent("Theme", themeModules));
        categoryList.add(new arcadium.clientvisual.ui.clickgui.components.ConfigCategoryComponent("Configs"));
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
        
        motdCache = "Loading...";
        new Thread(() -> {
            try {
                String ann = arcadium.clientmisc.auth.WebClient.getAnnouncement();
                if (ann != null && !ann.isEmpty()) {
                    motdCache = ann;
                } else {
                    motdCache = "Failed to fetch announcement.";
                }
            } catch (Exception e) {
                motdCache = "Failed to fetch announcement.";
            }
        }).start();

        ircInput = new net.minecraft.client.gui.GuiTextField(0, mc.fontRendererObj, 0, 0, 0, 0);
        ircInput.setMaxStringLength(256);
        ircInput.setEnableBackgroundDrawing(false);
        
        if (EmojiManager.getEmojis().isEmpty()) {
            EmojiManager.init();
        }
        emojiPicker = new EmojiPicker();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        String tooltipToRender = currentTooltip;
        currentTooltip = null; // Reset for this frame
        
        openAnimation.update();
        float anim = openAnimation.getValue();
        if (!debugHudMode) {
            drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, (int)(100 * anim)).getRGB());
        }
        drawMainGui(mouseX, mouseY, anim);
        
        if (arcadium.clientother.module.modules.ClientTheme.getInstance().showAnnouncement.getValue() && rightTabIndex == 1) {
            if (ircInput != null) {
                String text = ircInput.getText();
                if (ircInput.isFocused() && (System.currentTimeMillis() / 500) % 2 == 0) {
                    text += "_";
                }
                arcadium.clientvisual.font.UFontRenderer font = arcadium.Arcadium.fontManager.getFont(15);
                float maxW = ircInput.width;
                String renderText = text;
                while (font.getStringWidth(renderText) > maxW && renderText.length() > 0) {
                    renderText = renderText.substring(1);
                }
                font.drawString(renderText, ircInput.xPosition, ircInput.yPosition, new Color(200, 200, 200).getRGB());
            }
            if (emojiPicker != null && emojiPicker.isVisible()) {
                emojiPicker.draw(mouseX, mouseY);
            }
        }
        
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
            int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY + debugH - 1, debugX + debugW, debugY + debugH, themeColor);
            Arcadium.fontManager.getFont(18).drawString(I18n.get("Debug [ON]"), debugX + 8, debugY + 5, themeColor);
        } else {
            net.minecraft.client.gui.Gui.drawRect(debugX, debugY + debugH - 1, debugX + debugW, debugY + debugH, new Color(15, 15, 15, 255).getRGB());
            Arcadium.fontManager.getFont(18).drawString(I18n.get("Debug"), debugX + 22, debugY + 5, new Color(170, 170, 170).getRGB());
        }
        
        // --- Tooltip Rendering ---
        tooltipAnim.setTarget((tooltipToRender != null && arcadium.clientother.module.modules.ClientTheme.getInstance().showTooltips.getValue()) ? 1 : 0);
        tooltipAnim.update();
        
        float tAnim = tooltipAnim.getValue();
        if (tAnim > 0 && tooltipToRender != null) {
            arcadium.clientvisual.font.UFontRenderer font = arcadium.Arcadium.fontManager.getFont(16);
            int paddingX = 4;
            int paddingY = 4;
            float textWidth = font.getStringWidth(tooltipToRender);
            float boxWidth = textWidth + paddingX * 2;
            float boxHeight = 16;
            
            float tipX = mouseX + 12;
            float tipY = mouseY + 12;
            
            // Bounds check
            if (tipX + boxWidth > this.width) {
                tipX = this.width - boxWidth - 2;
            }
            if (tipY + boxHeight > this.height) {
                tipY = this.height - boxHeight - 2;
            }
            
            int alpha = (int)(240 * tAnim);
            int lineAlpha = (int)(255 * tAnim);
            int textAlpha = (int)(255 * tAnim);
            
            int bgColor = new Color(15, 15, 15, alpha).getRGB();
            int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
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
            float textY = catY + 8;
            float iconY = textY + font18.getHeight() / 2.0f - iconFont.getHeight() / 2.0f - 2.0f;
            float iconX = windowX + 20 - iconFont.getStringWidth(icon) / 2.0f;
            iconFont.drawString(icon, iconX, iconY, color);
            font18.drawString(I18n.get(cat.getName()), windowX + 35, textY, color);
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
        String themeIcon = "\uf53f";
        float themeTextY = themeBtnY + 8;
        float themeIconY = themeTextY + font18.getHeight() / 2.0f - iconFont.getHeight() / 2.0f - 2.0f;
        float themeIconX = btnX + 20 - iconFont.getStringWidth(themeIcon) / 2.0f;
        iconFont.drawString(themeIcon, themeIconX, themeIconY, -1);
        font18.drawString(I18n.get("Theme"), btnX + 35, themeTextY, -1);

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
        String configIcon = "\uf013";
        float configTextY = configBtnY + 8;
        float configIconY = configTextY + font18.getHeight() / 2.0f - iconFont.getHeight() / 2.0f - 2.0f;
        float configIconX = btnX + 20 - iconFont.getStringWidth(configIcon) / 2.0f;
        iconFont.drawString(configIcon, configIconX, configIconY, -1);
        font18.drawString(I18n.get("Configs"), btnX + 35, configTextY, -1);

        // Draw Edit HUD Button
        boolean btnHovered = mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight;
        net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + btnHeight, new Color(30, 30, 30, 255).getRGB());
        if (btnHovered) {
            net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + btnHeight, new Color(50, 50, 50, 255).getRGB());
        }
        net.minecraft.client.gui.Gui.drawRect(btnX, btnY, btnX + btnWidth, btnY + 1, new Color(15, 15, 15, 255).getRGB()); // Separator
        String hudIcon = "\uf044";
        float hudTextY = btnY + 8;
        float hudIconY = hudTextY + font18.getHeight() / 2.0f - iconFont.getHeight() / 2.0f - 2.0f;
        float hudIconX = btnX + 20 - iconFont.getStringWidth(hudIcon) / 2.0f;
        iconFont.drawString(hudIcon, hudIconX, hudIconY, -1);
        font18.drawString(I18n.get("Edit HUD"), btnX + 35, hudTextY, -1);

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
        if (arcadium.clientmisc.auth.WebClient.currentAvatarLocation == null && arcadium.clientmisc.auth.WebClient.currentAvatarImage != null) {
            net.minecraft.client.renderer.texture.DynamicTexture dynamicTexture = new net.minecraft.client.renderer.texture.DynamicTexture(arcadium.clientmisc.auth.WebClient.currentAvatarImage);
            arcadium.clientmisc.auth.WebClient.currentAvatarLocation = net.minecraft.client.Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("avatar_" + arcadium.clientmisc.auth.WebClient.currentUid, dynamicTexture);
        }
        
        // Draw Avatar
        if (arcadium.clientmisc.auth.WebClient.currentAvatarLocation != null) {
            net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(arcadium.clientmisc.auth.WebClient.currentAvatarLocation);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(windowX + 4, panelY + 4, 0, 0, 24, 24, 24, 24);
        }
        
        // Left Side: Username and UID
        font18 = Arcadium.fontManager.getFont(18);
        UFontRenderer font15 = Arcadium.fontManager.getFont(15);
        String uname = arcadium.clientmisc.auth.WebClient.currentUsername != null ? arcadium.clientmisc.auth.WebClient.currentUsername : "";
        font18.drawString(uname, windowX + 32, panelY + 2, themeColor);
        font15.drawString(I18n.get("UID: ") + arcadium.clientmisc.auth.WebClient.currentUid, windowX + 32, panelY + 18, themeColor);
        
        // Right Side: Role and Points
        String roleStr = arcadium.clientmisc.auth.WebClient.currentRole;
        if (roleStr == null || roleStr.isEmpty()) roleStr = I18n.get("User");
        else roleStr = I18n.get(roleStr);
        float roleWidth = font18.getStringWidth(roleStr);
        font18.drawString(roleStr, windowX + windowWidth - 4 - roleWidth, panelY + 2, themeColor);
        
        String pointsStr = I18n.get("Pts: ") + arcadium.clientmisc.auth.WebClient.currentPoints;
        float pointsWidth = font15.getStringWidth(pointsStr);
        font15.drawString(pointsStr, windowX + windowWidth - 4 - pointsWidth, panelY + 18, themeColor);

        // Draw Announcement / IRC Window
        if (arcadium.clientother.module.modules.ClientTheme.getInstance().showAnnouncement.getValue()) {
            int annX = windowX + windowWidth + 4;
            int annY = windowY;
            int annWidth = 200;
            int annHeight = windowHeight + panelH + 4;
            
            net.minecraft.client.gui.Gui.drawRect(annX, annY, annX + annWidth, annY + annHeight, new Color(20, 20, 20, 240).getRGB());
            net.minecraft.client.gui.Gui.drawRect(annX, annY, annX + annWidth, annY + 2, themeColor);
            
            // Toggle Buttons
            int toggleY = annY + 12;
            String btnAnn = arcadium.clientother.util.text.I18n.get("Announcement");
            String btnIrc = arcadium.clientother.util.text.I18n.get("IRC Chat");
            String btnInfo = arcadium.clientother.util.text.I18n.get("Info");
            
            float btnAnnWidth = font18.getStringWidth(btnAnn);
            float btnIrcWidth = font18.getStringWidth(btnIrc);
            float btnInfoWidth = font18.getStringWidth(btnInfo);
            
            // Ann button
            font18.drawString(btnAnn, annX + 15, toggleY, rightTabIndex == 0 ? themeColor : new Color(170, 170, 170).getRGB());
            // Separator
            font18.drawString("|", annX + 15 + btnAnnWidth + 6, toggleY, new Color(100, 100, 100).getRGB());
            // IRC button
            font18.drawString(btnIrc, annX + 15 + btnAnnWidth + 14, toggleY, rightTabIndex == 1 ? themeColor : new Color(170, 170, 170).getRGB());
            // Separator 2
            font18.drawString("|", annX + 15 + btnAnnWidth + 14 + btnIrcWidth + 6, toggleY, new Color(100, 100, 100).getRGB());
            // Info button
            font18.drawString(btnInfo, annX + 15 + btnAnnWidth + 14 + btnIrcWidth + 14, toggleY, rightTabIndex == 2 ? themeColor : new Color(170, 170, 170).getRGB());
            
            net.minecraft.client.gui.Gui.drawRect(annX + 10, annY + 30, annX + annWidth - 10, annY + 31, new Color(40, 40, 40, 255).getRGB());
            
            if (rightTabIndex == 0) {
                if (motdCache != null) {
                    StringBuilder currentLine = new StringBuilder();
                    int textY = annY + 45;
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
                    font18.drawString(I18n.get("Loading..."), annX + 10, annY + 45, new Color(170, 170, 170).getRGB());
                }
            } else if (rightTabIndex == 1) {
                // IRC Mode
                int inputH = 20;
                int inputY = annY + annHeight - inputH - 5;
                
                net.minecraft.client.gui.Gui.drawRect(annX + 10, inputY - 5, annX + annWidth - 10, inputY - 4, new Color(40, 40, 40, 255).getRGB());
                
                // Draw chat history
                int msgY = inputY - 20 + (int)ircScrollOffset;
                arcadium.clientmisc.auth.WsClient wsClient = arcadium.clientmisc.auth.WsClient.getInstance();
                if (wsClient != null) {
                    List<arcadium.clientmisc.auth.WsClient.IrcMessage> msgs = wsClient.ircMessages;
                    for (int i = msgs.size() - 1; i >= 0; i--) {
                        if (msgY < annY + 35) break;
                        arcadium.clientmisc.auth.WsClient.IrcMessage msg = msgs.get(i);
                        
                        String rolePrefix = "";
                        if ("Dev".equalsIgnoreCase(msg.role) || "Developer".equalsIgnoreCase(msg.role)) rolePrefix = "\u00A7c";
                        else if ("Admin".equalsIgnoreCase(msg.role)) rolePrefix = "\u00A79";
                        else rolePrefix = "\u00A7a";
                        
                        boolean isMe = msg.username.equals(arcadium.clientmisc.auth.WebClient.currentUsername);
                        
                        String formatted;
                        if (isMe) {
                            formatted = msg.message + " \u00A78: " + rolePrefix + msg.username + "\u00A7r";
                        } else {
                            formatted = rolePrefix + msg.username + "\u00A7r: " + msg.message;
                        }
                        
                        // Handle wrapping for messages
                        List<String> wrapped = new ArrayList<>();
                        StringBuilder currentLine = new StringBuilder();
                        String lastColor = "";
                        for (int k = 0; k < formatted.length(); k++) {
                            char c = formatted.charAt(k);
                            if (c == '\u00A7' && k + 1 < formatted.length()) {
                                lastColor = "\u00A7" + formatted.charAt(k + 1);
                                currentLine.append(c).append(formatted.charAt(k + 1));
                                k++;
                                continue;
                            }
                            if (font15.getStringWidth(currentLine.toString() + c) > annWidth - 20) {
                                wrapped.add(currentLine.toString());
                                currentLine = new StringBuilder(lastColor + c);
                            } else {
                                currentLine.append(c);
                            }
                        }
                        if (currentLine.length() > 0) wrapped.add(currentLine.toString());
                        
                        for (int j = wrapped.size() - 1; j >= 0; j--) {
                            if (msgY < annY + 35) break;
                            if (msgY > inputY - 10) { msgY -= 12; continue; } // Clipping at bottom
                            float lineWidth = getMixedEmojiStringWidth(wrapped.get(j), font15);
                            float lineX = isMe ? (annX + annWidth - 10 - lineWidth) : (annX + 10);
                            drawMixedEmojiString(wrapped.get(j), lineX, msgY, font15);
                            msgY -= 12;
                        }
                        msgY -= 4; // Spacing between messages
                    }
                }
                
                if (ircInput != null) {
                    ircInput.xPosition = annX + 14;
                    ircInput.yPosition = inputY + 6;
                    // Send button properties
                    int sendBtnX = annX + annWidth - 35;
                    int sendBtnW = 25;
                    
                    // Emoji Button properties
                    int emojiBtnX = sendBtnX - 20;
                    int emojiBtnY = inputY;
                    int emojiBtnW = 20;
                    int emojiBtnH = inputH;
                    
                    ircInput.width = (emojiBtnX - 5) - ircInput.xPosition; // Leave space for both buttons
                    ircInput.height = inputH;
                    
                    // Draw Emoji Button
                    boolean hoverEmoji = mouseX >= emojiBtnX && mouseX <= emojiBtnX + emojiBtnW && mouseY >= emojiBtnY && mouseY <= emojiBtnY + emojiBtnH;
                    net.minecraft.client.gui.Gui.drawRect(emojiBtnX, emojiBtnY, emojiBtnX + emojiBtnW, emojiBtnY + emojiBtnH, hoverEmoji ? new Color(50, 50, 50, 255).getRGB() : new Color(30, 30, 30, 255).getRGB());
                    iconFont.drawString("\uf118", emojiBtnX + 3, emojiBtnY + 5, -1);
                    
                    if (emojiPicker != null) {
                        emojiPicker.setPosition(emojiBtnX - 70, emojiBtnY - 65);
                    }
                }
                
                // Send button
                int sendBtnX = annX + annWidth - 35;
                int sendBtnY = inputY;
                int sendBtnW = 25;
                int sendBtnH = inputH;
                boolean sendHover = mouseX >= sendBtnX && mouseX <= sendBtnX + sendBtnW && mouseY >= sendBtnY && mouseY <= sendBtnY + sendBtnH;
                net.minecraft.client.gui.Gui.drawRect(sendBtnX, sendBtnY, sendBtnX + sendBtnW, sendBtnY + sendBtnH, sendHover ? new Color(50, 50, 50, 255).getRGB() : new Color(30, 30, 30, 255).getRGB());
                iconFont.drawString("\uf1d8", sendBtnX + 5, sendBtnY + 5, -1);
            } else if (rightTabIndex == 2) {
                // Info Mode
                int logoSize = 64;
                int logoX = annX + (annWidth - logoSize) / 2;
                int logoY = annY + 50;
                
                net.minecraft.client.renderer.GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
                mc.getTextureManager().bindTexture(new net.minecraft.util.ResourceLocation("arcadium/logo.png"));
                net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(logoX, logoY, 0, 0, logoSize, logoSize, logoSize, logoSize);
                
                int textY = logoY + logoSize + 20;
                String vStr = arcadium.clientother.util.text.I18n.get("Version: ") + arcadium.Arcadium.version;
                String clStr = arcadium.clientother.util.text.I18n.get("Client Dev: ") + arcadium.Arcadium.CL_DEV;
                String fdStr = arcadium.clientother.util.text.I18n.get("Frontend Dev: ") + arcadium.Arcadium.FD_DEV;
                String bkStr = arcadium.clientother.util.text.I18n.get("Backend Dev: ") + arcadium.Arcadium.BK_DEV;
                
                font18.drawString(vStr, annX + (annWidth - font18.getStringWidth(vStr)) / 2, textY, -1);
                textY += 16;
                font15.drawString(clStr, annX + (annWidth - font15.getStringWidth(clStr)) / 2, textY, new Color(170, 170, 170).getRGB());
                textY += 12;
                font15.drawString(fdStr, annX + (annWidth - font15.getStringWidth(fdStr)) / 2, textY, new Color(170, 170, 170).getRGB());
                textY += 12;
                font15.drawString(bkStr, annX + (annWidth - font15.getStringWidth(bkStr)) / 2, textY, new Color(170, 170, 170).getRGB());
            }
        }

        GL11.glPopMatrix();

        int wheel = Mouse.getDWheel();
        if (wheel != 0) {
            int annX = windowX + windowWidth + 4;
            int annY = windowY;
            int annWidth = 200;
            int annHeight = windowHeight + 50 + 4;
            if (rightTabIndex == 1 && mouseX >= annX && mouseX <= annX + annWidth && mouseY >= annY && mouseY <= annY + annHeight) {
                ircScrollOffset += wheel > 0 ? 15 : -15;
                if (ircScrollOffset < 0) ircScrollOffset = 0;
            } else {
                current.onScroll(mouseX, mouseY, wheel > 0 ? 1 : -1);
            }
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

        // Handle Announcement / IRC toggle
        if (arcadium.clientother.module.modules.ClientTheme.getInstance().showAnnouncement.getValue()) {
            int panelH = 32;
            int annX = windowX + windowWidth + 4;
            int annY = windowY;
            int annWidth = 200;
            int annHeight = windowHeight + panelH + 4;
            
            int toggleY = annY + 12;
            UFontRenderer font18 = Arcadium.fontManager.getFont(18);
            String btnAnn = arcadium.clientother.util.text.I18n.get("Announcement");
            String btnIrc = arcadium.clientother.util.text.I18n.get("IRC Chat");
            String btnInfo = arcadium.clientother.util.text.I18n.get("Info");
            float btnAnnWidth = font18.getStringWidth(btnAnn);
            float btnIrcWidth = font18.getStringWidth(btnIrc);
            float btnInfoWidth = font18.getStringWidth(btnInfo);
            
            if (mouseY >= toggleY && mouseY <= toggleY + 15) {
                if (mouseX >= annX + 15 && mouseX <= annX + 15 + btnAnnWidth) {
                    rightTabIndex = 0;
                } else if (mouseX >= annX + 15 + btnAnnWidth + 14 && mouseX <= annX + 15 + btnAnnWidth + 14 + btnIrcWidth) {
                    rightTabIndex = 1;
                } else if (mouseX >= annX + 15 + btnAnnWidth + 14 + btnIrcWidth + 14 && mouseX <= annX + 15 + btnAnnWidth + 14 + btnIrcWidth + 14 + btnInfoWidth) {
                    rightTabIndex = 2;
                }
            }
            
            if (rightTabIndex == 1) {
                if (emojiPicker != null && emojiPicker.isVisible()) {
                    String clickedEmoji = emojiPicker.mouseClicked(mouseX, mouseY);
                    if (clickedEmoji != null) {
                        if (ircInput != null) {
                            ircInput.setText(ircInput.getText() + clickedEmoji);
                        }
                        return;
                    }
                }
                
                int inputH = 20;
                int inputY = annY + annHeight - inputH - 5;
                
                int sendBtnX = annX + annWidth - 35;
                int emojiBtnX = sendBtnX - 20;
                
                if (mouseX >= emojiBtnX && mouseX <= emojiBtnX + 20 && mouseY >= inputY && mouseY <= inputY + inputH) {
                    if (emojiPicker != null) emojiPicker.toggle();
                    return;
                }
                
                if (ircInput != null) {
                    ircInput.mouseClicked(mouseX, mouseY, mouseButton);
                }
                
                // inputH, inputY, and sendBtnX already defined above
                int sendBtnY = inputY;
                int sendBtnW = 25;
                int sendBtnH = inputH;
                if (mouseX >= sendBtnX && mouseX <= sendBtnX + sendBtnW && mouseY >= sendBtnY && mouseY <= sendBtnY + sendBtnH) {
                    sendIrcMessage();
                }
            }
        }
    }
    
    private void sendIrcMessage() {
        if (ircInput != null && !ircInput.getText().isEmpty()) {
            arcadium.clientmisc.auth.WsClient.getInstance().sendIrcMessage(ircInput.getText());
            ircInput.setText("");
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        categoryList.get(selectedCategory).mouseReleased(mouseX, mouseY, mouseButton);
    }
    
    @Override
    protected void keyTyped(char typedChar, int keyCode) throws java.io.IOException {
        if (rightTabIndex == 1 && ircInput != null && ircInput.isFocused()) {
            ircInput.textboxKeyTyped(typedChar, keyCode);
            if (keyCode == 28) { // Enter key
                sendIrcMessage();
            }
            if (keyCode != 1) return; // Allow escape to close GUI even if focused
        }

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

    private float getMixedEmojiStringWidth(String text, arcadium.clientvisual.font.UFontRenderer font) {
        if (text == null) return 0;
        Matcher m = EmojiManager.EMOJI_PATTERN.matcher(text);
        float width = 0;
        int lastEnd = 0;
        
        while (m.find()) {
            String textPart = text.substring(lastEnd, m.start());
            if (!textPart.isEmpty()) {
                width += font.getStringWidth(textPart);
            }
            
            String shortcode = m.group(1);
            if (EmojiManager.isEmoji(shortcode)) {
                width += 13;
            } else {
                width += font.getStringWidth(shortcode);
            }
            lastEnd = m.end();
        }
        
        if (lastEnd < text.length()) {
            width += font.getStringWidth(text.substring(lastEnd));
        }
        return width;
    }

    private void drawMixedEmojiString(String text, float x, float y, arcadium.clientvisual.font.UFontRenderer font) {
        if (text == null) return;
        Matcher m = EmojiManager.EMOJI_PATTERN.matcher(text);
        float currentX = x;
        int lastEnd = 0;
        String currentColor = "";
        
        while (m.find()) {
            String textPart = text.substring(lastEnd, m.start());
            if (!textPart.isEmpty()) {
                font.drawString(currentColor + textPart, currentX, y, -1);
                currentX += font.getStringWidth(currentColor + textPart);
                int idx = textPart.lastIndexOf("\u00A7");
                if (idx != -1 && idx + 1 < textPart.length()) {
                    currentColor = "\u00A7" + textPart.charAt(idx + 1);
                }
            }
            
            String shortcode = m.group(1);
            if (EmojiManager.isEmoji(shortcode)) {
                net.minecraft.client.renderer.GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                net.minecraft.client.Minecraft.getMinecraft().getTextureManager().bindTexture(EmojiManager.getEmoji(shortcode));
                net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture((int)currentX, (int)y - 2, 0, 0, 12, 12, 12, 12);
                currentX += 13;
            } else {
                font.drawString(currentColor + shortcode, currentX, y, -1);
                currentX += font.getStringWidth(currentColor + shortcode);
                int idx = shortcode.lastIndexOf("\u00A7");
                if (idx != -1 && idx + 1 < shortcode.length()) {
                    currentColor = "\u00A7" + shortcode.charAt(idx + 1);
                }
            }
            lastEnd = m.end();
        }
        
        if (lastEnd < text.length()) {
            font.drawString(currentColor + text.substring(lastEnd), currentX, y, -1);
        }
    }

    @Override
    public void handleMouseInput() throws java.io.IOException {
        super.handleMouseInput();
        
        if (emojiPicker != null && emojiPicker.isVisible()) {
            emojiPicker.handleMouseInput();
        }
    }
}

