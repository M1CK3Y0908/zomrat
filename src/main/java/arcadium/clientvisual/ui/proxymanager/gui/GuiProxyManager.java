package arcadium.clientvisual.ui.proxymanager.gui;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.ClientTheme;
import arcadium.clientother.util.text.I18n;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientvisual.ui.accountmanager.gui.FlatButton;
import arcadium.clientvisual.ui.accountmanager.utils.Notification;
import dev.vonrommel.org.model.Entrance;
import dev.vonrommel.org.model.SessionStatus;
import dev.vonrommel.org.model.UserProfile;
import dev.vonrommel.org.mod.config.FisProxyConfig;
import dev.vonrommel.org.mod.service.FisProxyManager;
import dev.vonrommel.org.mod.service.McServerHelper;
import dev.vonrommel.org.mod.service.NodePingService;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class GuiProxyManager extends GuiScreen {
    private final GuiScreen previousScreen;
    private Notification notification = null;

    private final int windowWidth = 580;
    private final int windowHeight = 390;
    private int windowX = -1;
    private int windowY = -1;
    private boolean isDragging = false;
    private int dragX = 0;
    private int dragY = 0;

    // Scrolling state for the Node List
    private int scrollAmount = 0;
    private boolean isDraggingScrollbar = false;
    private int dragScrollStartY = 0;
    private int dragScrollStartAmount = 0;
    private long lastRowClickTime = 0L;
    private int lastClickedIndex = -1;

    private FlatButton startButton;
    private FlatButton changeIpButton;
    private FlatButton stopButton;
    private FlatButton refreshButton;
    private FlatButton backButton;
    private FlatButton tokenButton;

    public GuiProxyManager(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
    }

    public GuiProxyManager(GuiScreen previousScreen, Notification notification) {
        this.previousScreen = previousScreen;
        this.notification = notification;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);

        if (windowX == -1) {
            windowX = (this.width - windowWidth) / 2;
            windowY = (this.height - windowHeight) / 2;
        }

        buttonList.clear();

        // Top right: Token settings
        buttonList.add(tokenButton = new FlatButton(200, windowX + windowWidth - 106, windowY + 7, 90, 22, "Token Settings"));

        // Bottom Action buttons (5 evenly spaced buttons)
        int btnGap = 8;
        int totalBtnWidth = windowWidth - 32;
        int btnW = (totalBtnWidth - btnGap * 4) / 5;
        int btnY = windowY + windowHeight - 34;
        int btnH = 24;

        buttonList.add(startButton = new FlatButton(201, windowX + 16, btnY, btnW, btnH, "Start Proxy"));
        buttonList.add(changeIpButton = new FlatButton(202, windowX + 16 + (btnW + btnGap) * 1, btnY, btnW, btnH, "Change IP"));
        buttonList.add(stopButton = new FlatButton(203, windowX + 16 + (btnW + btnGap) * 2, btnY, btnW, btnH, "Stop Proxy"));
        buttonList.add(refreshButton = new FlatButton(204, windowX + 16 + (btnW + btnGap) * 3, btnY, btnW, btnH, "Refresh"));
        buttonList.add(backButton = new FlatButton(205, windowX + 16 + (btnW + btnGap) * 4, btnY, btnW, btnH, "Back"));

        if (FisProxyConfig.getInstance().hasApiToken()) {
            FisProxyManager.getInstance().refreshAll(null, null);
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    public void showNotification(String message) {
        this.notification = new Notification(message, 3500L);
    }

    private void updateButtonPositions() {
        int btnGap = 8;
        int totalBtnWidth = windowWidth - 32;
        int btnW = (totalBtnWidth - btnGap * 4) / 5;
        int btnY = windowY + windowHeight - 34;
        int btnH = 24;

        boolean busy = FisProxyManager.getInstance().isBusy();
        boolean running = FisProxyManager.getInstance().isRunning();

        if (tokenButton != null) {
            tokenButton.xPosition = windowX + windowWidth - 106;
            tokenButton.yPosition = windowY + 7;
        }
        if (startButton != null) {
            startButton.xPosition = windowX + 16;
            startButton.yPosition = btnY;
            startButton.width = btnW;
            startButton.height = btnH;
            startButton.enabled = !busy && !running;
        }
        if (changeIpButton != null) {
            changeIpButton.xPosition = windowX + 16 + (btnW + btnGap) * 1;
            changeIpButton.yPosition = btnY;
            changeIpButton.width = btnW;
            changeIpButton.height = btnH;
            changeIpButton.enabled = !busy && running;
        }
        if (stopButton != null) {
            stopButton.xPosition = windowX + 16 + (btnW + btnGap) * 2;
            stopButton.yPosition = btnY;
            stopButton.width = btnW;
            stopButton.height = btnH;
            stopButton.enabled = !busy && running;
        }
        if (refreshButton != null) {
            refreshButton.xPosition = windowX + 16 + (btnW + btnGap) * 3;
            refreshButton.yPosition = btnY;
            refreshButton.width = btnW;
            refreshButton.height = btnH;
            refreshButton.enabled = !busy;
        }
        if (backButton != null) {
            backButton.xPosition = windowX + 16 + (btnW + btnGap) * 4;
            backButton.yPosition = btnY;
            backButton.width = btnW;
            backButton.height = btnH;
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int dWheel = Mouse.getEventDWheel();
        if (dWheel != 0) {
            List<Entrance> entrances = FisProxyManager.getInstance().getEntrances();
            int contentH = entrances.size() * 32;
            int viewportH = windowHeight - 126 - 62;
            int maxScroll = Math.max(0, contentH - viewportH);
            if (dWheel > 0) {
                scrollAmount = Math.max(0, scrollAmount - 28);
            } else {
                scrollAmount = Math.min(maxScroll, scrollAmount + 28);
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (isDragging) {
            windowX = mouseX - dragX;
            windowY = mouseY - dragY;
        }
        updateButtonPositions();

        if (this.previousScreen != null) {
            this.previousScreen.drawScreen(0, 0, partialTicks);
        }

        // Dark overlay
        Gui.drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, 140).getRGB());

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : new Color(0, 150, 255).getRGB();

        // Main Window Frame (Shadow/Border)
        Gui.drawRect(windowX - 1, windowY - 1, windowX + windowWidth + 1, windowY + windowHeight + 1, new Color(45, 45, 48, 255).getRGB());
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new Color(18, 18, 20, 255).getRGB());
        // Header top accent line
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 3, themeColor);
        // Header divider
        Gui.drawRect(windowX, windowY + 35, windowX + windowWidth, windowY + 36, new Color(38, 38, 42).getRGB());

        UFontRenderer fontTitle = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(22) : null;
        UFontRenderer fontSmall = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(18) : null;
        UFontRenderer fontTiny = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;

        // 1. Header Bar Title
        float headerContentY = windowY + 3;
        float headerContentH = 32.0f;
        if (fontTitle != null) {
            String titleBrand = "Arcadium";
            String titleDivider = " X ";
            String titleProduct = "FisPorxy";
            float titleY = headerContentY + (headerContentH - fontTitle.getHeight()) / 2.0f;
            float curX = windowX + 16;
            fontTitle.drawString(titleBrand, curX, titleY, themeColor);
            curX += fontTitle.getStringWidth(titleBrand);
            fontTitle.drawString(titleDivider, curX, titleY, new Color(150, 150, 155).getRGB());
            curX += fontTitle.getStringWidth(titleDivider);
            fontTitle.drawString(titleProduct, curX, titleY, 0xFFFFFFFF);
        }

        // 2. Top Stats Cards (3 Containers)
        int cardGap = 8;
        int totalCardW = windowWidth - 32;
        int cardW = (totalCardW - cardGap * 2) / 3;
        int cardY = windowY + 44;
        int cardH = 46;

        SessionStatus sessionStatus = FisProxyManager.getInstance().getSessionStatus();
        UserProfile profile = FisProxyManager.getInstance().getUserProfile();
        boolean isRunning = FisProxyManager.getInstance().isRunning();
        boolean isBusy = FisProxyManager.getInstance().isBusy();

        // Card 1: Running Status
        int c1X = windowX + 16;
        Gui.drawRect(c1X, cardY, c1X + cardW, cardY + cardH, new Color(24, 24, 28, 255).getRGB());
        Gui.drawRect(c1X, cardY, c1X + 3, cardY + cardH, isRunning ? new Color(80, 230, 120).getRGB() : (isBusy ? new Color(255, 200, 80).getRGB() : new Color(120, 120, 130).getRGB()));
        if (fontSmall != null) {
            String stText = isRunning ? "● " + I18n.get("RUNNING") : (isBusy ? "⏳ " + I18n.get("CONNECTING") : "○ " + I18n.get("IDLE"));
            int stColor = isRunning ? new Color(80, 240, 130).getRGB() : (isBusy ? new Color(255, 210, 80).getRGB() : new Color(160, 160, 170).getRGB());
            fontSmall.drawString(stText, c1X + 10, cardY + 8, stColor);
        }
        if (fontTiny != null) {
            String sid = I18n.get("No active session");
            if (isRunning) {
                if (sessionStatus != null && sessionStatus.session() != null && sessionStatus.session().containsKey("id")) {
                    sid = "ID: " + sessionStatus.session().get("id");
                } else if (sessionStatus != null && !sessionStatus.address().isEmpty()) {
                    sid = sessionStatus.address();
                } else {
                    sid = I18n.get("Session active");
                }
            } else if (isBusy) {
                sid = FisProxyManager.getInstance().getStatusMessage();
            }
            if (sid.length() > 30) sid = sid.substring(0, 28) + "...";
            fontTiny.drawString(sid, c1X + 10, cardY + 28, new Color(140, 140, 150).getRGB());
        }

        // Card 2: Service Points & Pass
        int c2X = c1X + cardW + cardGap;
        Gui.drawRect(c2X, cardY, c2X + cardW, cardY + cardH, new Color(24, 24, 28, 255).getRGB());
        if (fontTiny != null) {
            fontTiny.drawString(I18n.get("Service Point & Pass"), c2X + 10, cardY + 7, new Color(150, 150, 160).getRGB());
        }
        if (fontSmall != null) {
            String pts = (profile != null && profile.balances() != null) ? profile.balances().servicePoint() : "0.00";
            String pass = (profile != null && profile.balances() != null) ? profile.balances().subscriptionPass() : "0";
            String balanceStr = pts + " Pts | " + pass + " Pass";
            fontSmall.drawString(balanceStr, c2X + 10, cardY + 26, new Color(255, 215, 80).getRGB());
        }

        // Card 3: NFA Coin
        int c3X = c2X + cardW + cardGap;
        Gui.drawRect(c3X, cardY, c3X + cardW, cardY + cardH, new Color(24, 24, 28, 255).getRGB());
        if (fontTiny != null) {
            fontTiny.drawString(I18n.get("NFA Coin Balance"), c3X + 10, cardY + 7, new Color(150, 150, 160).getRGB());
        }
        if (fontSmall != null) {
            String coin = (profile != null && profile.balances() != null) ? profile.balances().nfaCoin() : "0";
            String coinStr = coin + " Coins";
            fontSmall.drawString(coinStr, c3X + 10, cardY + 26, new Color(100, 200, 255).getRGB());
        }

        // 3. Services Horizontal Selector
        int svcY = windowY + 98;
        if (fontTiny != null) {
            fontTiny.drawString(I18n.get("Select Service:"), windowX + 16, svcY + 4, new Color(170, 170, 180).getRGB());
        }
        drawServiceSelector(mouseX, mouseY, svcY, themeColor);

        // 4. Entrances Scrolled List
        int listX = windowX + 16;
        int listY = windowY + 126;
        int listW = windowWidth - 32;
        int listH = windowHeight - 126 - 62;
        drawEntranceList(mouseX, mouseY, listX, listY, listW, listH, themeColor);

        // 5. Options Checkboxes (Auto NFA)
        int optY = windowY + windowHeight - 56;
        drawOptionsRow(mouseX, mouseY, optY, themeColor);

        // 6. Draw Buttons
        super.drawScreen(mouseX, mouseY, partialTicks);

        // 7. Toast Notification
        if (notification != null && !notification.isExpired()) {
            String notificationText = notification.getMessage();
            UFontRenderer fontToast = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(18) : null;
            if (fontToast != null) {
                float textW = fontToast.getStringWidth(notificationText);
                float toastW = textW + 28;
                float toastH = 24;
                float toastX = windowX + (windowWidth - toastW) / 2.0f;
                float toastY = windowY + windowHeight - 92;

                Gui.drawRect((int) toastX, (int) toastY, (int) (toastX + toastW), (int) (toastY + toastH), new Color(20, 20, 24, 245).getRGB());
                Gui.drawRect((int) toastX, (int) (toastY + toastH - 2), (int) (toastX + toastW), (int) (toastY + toastH), themeColor);
                float toastTextY = toastY + (toastH - fontToast.getHeight()) / 2.0f;
                fontToast.drawString(notificationText, toastX + 14, toastTextY, -1);
            }
        }
    }

    private void drawServiceSelector(int mouseX, int mouseY, int svcY, int themeColor) {
        List<Map<String, Object>> services = FisProxyManager.getInstance().getAvailableServices();
        UFontRenderer fontTiny = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;
        if (fontTiny == null) return;

        float startX = windowX + 16 + fontTiny.getStringWidth(I18n.get("Select Service:")) + 8;
        String curSelectedId = FisProxyConfig.getInstance().getServiceId();

        if (services == null || services.isEmpty()) {
            fontTiny.drawString(I18n.get("No services available"), startX, svcY + 4, new Color(130, 130, 130).getRGB());
            return;
        }

        for (Map<String, Object> s : services) {
            String id = String.valueOf(s.get("id"));
            String name = null;
            if (s.containsKey("name") && s.get("name") != null && !String.valueOf(s.get("name")).trim().isEmpty()) {
                name = String.valueOf(s.get("name")).trim();
            } else if (s.containsKey("title") && s.get("title") != null && !String.valueOf(s.get("title")).trim().isEmpty()) {
                name = String.valueOf(s.get("title")).trim();
            } else if (s.containsKey("display_name") && s.get("display_name") != null && !String.valueOf(s.get("display_name")).trim().isEmpty()) {
                name = String.valueOf(s.get("display_name")).trim();
            } else {
                name = id.equalsIgnoreCase("default") ? "Default" : id;
            }

            float textW = fontTiny.getStringWidth(name);
            float tabW = textW + 16;
            float tabH = 20;

            boolean isSelected = id.equalsIgnoreCase(curSelectedId);
            boolean isHovered = mouseX >= startX && mouseX <= startX + tabW && mouseY >= svcY && mouseY <= svcY + tabH;

            // Direct switch background styling (darker when selected, clear text without any overlay)
            int bg = isSelected ? new Color(38, 38, 42, 255).getRGB() : (isHovered ? new Color(30, 30, 34, 255).getRGB() : new Color(22, 22, 24, 255).getRGB());
            Gui.drawRect((int) startX, svcY, (int) (startX + tabW), (int) (svcY + tabH), bg);

            if (isSelected) {
                // Subtle theme indicator line at bottom
                Gui.drawRect((int) startX, (int) (svcY + tabH - 2), (int) (startX + tabW), (int) (svcY + tabH), themeColor);
            }

            int textColor = isSelected ? 0xFFFFFFFF : (isHovered ? new Color(220, 220, 230).getRGB() : new Color(160, 160, 170).getRGB());
            float textX = startX + (tabW - textW) / 2.0f;
            float textY = svcY + (tabH - fontTiny.getHeight()) / 2.0f;
            fontTiny.drawString(name, textX, textY, textColor);

            startX += tabW + 6;
            if (startX > windowX + windowWidth - 20) break;
        }
    }

    private void drawEntranceList(int mouseX, int mouseY, int listX, int listY, int listW, int listH, int themeColor) {
        List<Entrance> entrances = FisProxyManager.getInstance().getEntrances();
        int contentH = entrances.size() * 32;
        int maxScroll = Math.max(0, contentH - listH);
        scrollAmount = Math.max(0, Math.min(scrollAmount, maxScroll));

        // Update scrollbar drag
        if (isDraggingScrollbar) {
            int trackH = listH;
            int thumbH = Math.max(20, (int) ((float) listH * listH / Math.max(1, contentH)));
            int maxThumbTravel = trackH - thumbH;
            if (maxThumbTravel > 0) {
                int deltaY = mouseY - dragScrollStartY;
                float scrollPercent = (float) deltaY / (float) maxThumbTravel;
                scrollAmount = Math.max(0, Math.min(maxScroll, dragScrollStartAmount + (int) (scrollPercent * maxScroll)));
            }
        }

        // Draw List Background Frame
        Gui.drawRect(listX, listY, listX + listW, listY + listH, new Color(14, 14, 16, 255).getRGB());
        Gui.drawRect(listX, listY, listX + listW, listY + 1, new Color(30, 30, 34).getRGB());
        Gui.drawRect(listX, listY + listH - 1, listX + listW, listY + listH, new Color(30, 30, 34).getRGB());

        UFontRenderer fontSmall = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(18) : null;
        UFontRenderer fontTiny = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;

        if (entrances.isEmpty()) {
            if (fontSmall != null) {
                boolean isBusy = FisProxyManager.getInstance().isBusy();
                boolean isRunning = FisProxyManager.getInstance().isRunning();
                String emptyMsg;
                if (isBusy) {
                    emptyMsg = I18n.get("Loading data...");
                } else if (!isRunning) {
                    emptyMsg = I18n.get("Proxy session is not active. Click 'Start Proxy' below to connect.");
                } else {
                    emptyMsg = I18n.get("No entrance nodes available.");
                }
                float msgW = fontSmall.getStringWidth(emptyMsg);
                float msgX = listX + (listW - msgW) / 2.0f;
                float msgY = listY + (listH - fontSmall.getHeight()) / 2.0f;
                fontSmall.drawString(emptyMsg, msgX, msgY, new Color(130, 130, 140).getRGB());
            }
            return;
        }

        // Enable Scissor for smooth content clipping
        ScaledResolution res = new ScaledResolution(mc);
        int scale = res.getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(listX * scale, (mc.displayHeight - (listY + listH) * scale), listW * scale, listH * scale);

        int itemW = listW - (maxScroll > 0 ? 10 : 4);

        for (int i = 0; i < entrances.size(); i++) {
            Entrance e = entrances.get(i);
            int rowY = listY + 2 + i * 32 - scrollAmount;
            if (rowY + 30 < listY || rowY > listY + listH) continue;

            int rowX = listX + 2;
            int rowH = 28;

            boolean isHovered = mouseX >= rowX && mouseX <= rowX + itemW && mouseY >= rowY && mouseY <= rowY + rowH && mouseY >= listY && mouseY <= listY + listH;

            // Row Card Background
            int bg = isHovered ? new Color(30, 30, 34, 255).getRGB() : new Color(22, 22, 25, 255).getRGB();
            Gui.drawRect(rowX, rowY, rowX + itemW, rowY + rowH, bg);
            Gui.drawRect(rowX, rowY, rowX + itemW, rowY + 1, new Color(38, 38, 42).getRGB());
            Gui.drawRect(rowX, rowY + rowH - 1, rowX + itemW, rowY + rowH, new Color(38, 38, 42).getRGB());

            // 1. Region Title & Address
            if (fontSmall != null && fontTiny != null) {
                String region = e.region() != null && !e.region().isEmpty() ? e.region() : "Entrance Node";
                String addressText = e.fullAddress();

                fontSmall.drawString(region, rowX + 8, rowY + 4, 0xFFFFFFFF);
                fontTiny.drawString(addressText, rowX + 8, rowY + 16, new Color(140, 140, 150).getRGB());
            }

            // 2. Ping Latency Indicator
            Long ping = NodePingService.getInstance().getPing(e.fullAddress());
            String pingText;
            int pingColor;
            if (ping == null || ping == -1L) {
                pingText = "...";
                pingColor = new Color(150, 150, 160).getRGB();
            } else if (ping == -2L) {
                pingText = I18n.get("Timeout");
                pingColor = new Color(255, 80, 80).getRGB();
            } else {
                pingText = ping + "ms";
                if (ping < 80) pingColor = new Color(80, 230, 120).getRGB();
                else if (ping < 160) pingColor = new Color(255, 200, 80).getRGB();
                else pingColor = new Color(255, 110, 80).getRGB();
            }

            int connectBtnW = 56;
            int addBtnW = 84;
            int btnH = 20;
            int btnY = rowY + 4;

            int addX = rowX + itemW - addBtnW - 6;
            int connectX = addX - connectBtnW - 6;

            if (fontTiny != null) {
                float pingW = fontTiny.getStringWidth(pingText);
                float pingX = connectX - pingW - 12;
                fontTiny.drawString(pingText, pingX, rowY + (rowH - fontTiny.getHeight()) / 2.0f, pingColor);
            }

            // 3. Mini Action Buttons (Centered text & clean hover states)
            boolean connectHover = mouseX >= connectX && mouseX <= connectX + connectBtnW && mouseY >= btnY && mouseY <= btnY + btnH && mouseY >= listY && mouseY <= listY + listH;
            boolean addHover = mouseX >= addX && mouseX <= addX + addBtnW && mouseY >= btnY && mouseY <= btnY + btnH && mouseY >= listY && mouseY <= listY + listH;

            // [Connect] Button
            int cBg = connectHover ? new Color(45, 45, 50, 255).getRGB() : new Color(32, 32, 36, 255).getRGB();
            Gui.drawRect(connectX, btnY, connectX + connectBtnW, btnY + btnH, cBg);
            Gui.drawRect(connectX, btnY, connectX + connectBtnW, btnY + 1, connectHover ? themeColor : new Color(50, 50, 56).getRGB());
            Gui.drawRect(connectX, btnY + btnH - 1, connectX + connectBtnW, btnY + btnH, connectHover ? themeColor : new Color(50, 50, 56).getRGB());
            Gui.drawRect(connectX, btnY, connectX + 1, btnY + btnH, connectHover ? themeColor : new Color(50, 50, 56).getRGB());
            Gui.drawRect(connectX + connectBtnW - 1, btnY, connectX + connectBtnW, btnY + btnH, connectHover ? themeColor : new Color(50, 50, 56).getRGB());

            String cLabel = I18n.get("Connect");
            drawAutoFitCenteredButtonText(cLabel, connectX, btnY, connectBtnW, btnH, 16, connectHover ? 0xFFFFFFFF : new Color(200, 200, 210).getRGB());

            // [Add Server] Button
            int aBg = addHover ? new Color(45, 45, 50, 255).getRGB() : new Color(32, 32, 36, 255).getRGB();
            Gui.drawRect(addX, btnY, addX + addBtnW, btnY + btnH, aBg);
            Gui.drawRect(addX, btnY, addX + addBtnW, btnY + 1, addHover ? themeColor : new Color(50, 50, 56).getRGB());
            Gui.drawRect(addX, btnY + btnH - 1, addX + addBtnW, btnY + btnH, addHover ? themeColor : new Color(50, 50, 56).getRGB());
            Gui.drawRect(addX, btnY, addX + 1, btnY + btnH, addHover ? themeColor : new Color(50, 50, 56).getRGB());
            Gui.drawRect(addX + addBtnW - 1, btnY, addX + addBtnW, btnY + btnH, addHover ? themeColor : new Color(50, 50, 56).getRGB());

            String aLabel = I18n.get("Add Server");
            drawAutoFitCenteredButtonText(aLabel, addX, btnY, addBtnW, btnH, 16, addHover ? 0xFFFFFFFF : new Color(200, 200, 210).getRGB());
        }

        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        // Scrollbar
        if (maxScroll > 0) {
            int barX = listX + listW - 6;
            int barW = 4;
            int trackH = listH;
            int thumbH = Math.max(20, (int) ((float) listH * listH / (float) contentH));
            int thumbY = listY + (int) ((float) scrollAmount / (float) maxScroll * (trackH - thumbH));

            Gui.drawRect(barX, listY, barX + barW, listY + trackH, new Color(20, 20, 24, 180).getRGB());
            Gui.drawRect(barX, thumbY, barX + barW, thumbY + thumbH, isDraggingScrollbar ? new Color(140, 140, 150).getRGB() : new Color(80, 80, 90).getRGB());
        }
    }

    private void drawOptionsRow(int mouseX, int mouseY, int optY, int themeColor) {
        UFontRenderer fontTiny = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;
        if (fontTiny == null) return;

        int boxSize = 12;

        // Option 1: Auto NFA (monochrome)
        int o1X = windowX + 16;
        boolean autoNfa = FisProxyConfig.getInstance().isAutoNfa();
        Gui.drawRect(o1X, optY, o1X + boxSize, optY + boxSize, new Color(28, 28, 32, 255).getRGB());
        int border1 = new Color(75, 75, 80).getRGB();
        Gui.drawRect(o1X, optY, o1X + boxSize, optY + 1, border1);
        Gui.drawRect(o1X, optY + boxSize - 1, o1X + boxSize, optY + boxSize, border1);
        Gui.drawRect(o1X, optY + 1, o1X + 1, optY + boxSize, border1);
        Gui.drawRect(o1X + boxSize - 1, optY, o1X + boxSize, optY + boxSize, border1);
        if (autoNfa) {
            Gui.drawRect(o1X + 2, optY + 2, o1X + boxSize - 2, optY + boxSize - 2, new Color(210, 210, 220, 255).getRGB());
        }
        fontTiny.drawString(I18n.get("Auto NFA"), o1X + boxSize + 6, optY + (boxSize - fontTiny.getHeight()) / 2.0f, new Color(200, 200, 210).getRGB());
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        // Drag Window Header
        if (mouseButton == 0 && mouseX >= windowX && mouseX <= windowX + windowWidth - 110 && mouseY >= windowY && mouseY <= windowY + 34) {
            isDragging = true;
            dragX = mouseX - windowX;
            dragY = mouseY - windowY;
        }

        // Service Selector Clicks
        int svcY = windowY + 98;
        if (mouseButton == 0 && mouseY >= svcY && mouseY <= svcY + 20) {
            List<Map<String, Object>> services = FisProxyManager.getInstance().getAvailableServices();
            UFontRenderer fontTiny = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;
            if (fontTiny != null && services != null) {
                float startX = windowX + 16 + fontTiny.getStringWidth(I18n.get("Select Service:")) + 8;
                for (Map<String, Object> s : services) {
                    String id = String.valueOf(s.get("id"));
                    String name = null;
                    if (s.containsKey("name") && s.get("name") != null && !String.valueOf(s.get("name")).trim().isEmpty()) {
                        name = String.valueOf(s.get("name")).trim();
                    } else if (s.containsKey("title") && s.get("title") != null && !String.valueOf(s.get("title")).trim().isEmpty()) {
                        name = String.valueOf(s.get("title")).trim();
                    } else if (s.containsKey("display_name") && s.get("display_name") != null && !String.valueOf(s.get("display_name")).trim().isEmpty()) {
                        name = String.valueOf(s.get("display_name")).trim();
                    } else {
                        name = id.equalsIgnoreCase("default") ? "Default" : id;
                    }

                    float tabW = fontTiny.getStringWidth(name) + 16;
                    if (mouseX >= startX && mouseX <= startX + tabW) {
                        FisProxyConfig.getInstance().setServiceId(id);
                        FisProxyConfig.getInstance().save();
                        FisProxyManager.getInstance().refreshAll(null, null);
                        break;
                    }
                    startX += tabW + 6;
                }
            }
        }

        // Entrance List Clicks
        int listX = windowX + 16;
        int listY = windowY + 126;
        int listW = windowWidth - 32;
        int listH = windowHeight - 126 - 62;

        if (mouseX >= listX && mouseX <= listX + listW && mouseY >= listY && mouseY <= listY + listH) {
            List<Entrance> entrances = FisProxyManager.getInstance().getEntrances();
            int contentH = entrances.size() * 32;
            int maxScroll = Math.max(0, contentH - listH);

            // Check scrollbar drag start
            if (maxScroll > 0 && mouseX >= listX + listW - 10) {
                isDraggingScrollbar = true;
                dragScrollStartY = mouseY;
                dragScrollStartAmount = scrollAmount;
            } else {
                int itemW = listW - (maxScroll > 0 ? 10 : 4);
                int clickedIndex = (mouseY - listY + scrollAmount) / 32;

                if (clickedIndex >= 0 && clickedIndex < entrances.size()) {
                    Entrance e = entrances.get(clickedIndex);
                    int rowY = listY + 2 + clickedIndex * 32 - scrollAmount;
                    int rowX = listX + 2;
                    int rowH = 28;

                    int connectBtnW = 56;
                    int addBtnW = 84;
                    int btnH = 20;
                    int btnY = rowY + 4;

                    int addX = rowX + itemW - addBtnW - 6;
                    int connectX = addX - connectBtnW - 6;

                    if (mouseButton == 0 && mouseX >= connectX && mouseX <= connectX + connectBtnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                        // Direct connect
                        mc.displayGuiScreen(new GuiConnecting(this, mc, new ServerData("FisProxy [" + e.region() + "]", e.fullAddress(), false)));
                        return;
                    } else if (mouseButton == 0 && mouseX >= addX && mouseX <= addX + addBtnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                        // Add to Multiplayer Server List
                        boolean ok = McServerHelper.addOrUpdateServerList(e.fullAddress(), "FisProxy [" + e.region() + "]");
                        if (ok) {
                            showNotification(I18n.get("Added to Multiplayer server list!"));
                        }
                        return;
                    } else {
                        // Double click detection on entire row
                        long now = System.currentTimeMillis();
                        if (clickedIndex == lastClickedIndex && now - lastRowClickTime < 350L) {
                            mc.displayGuiScreen(new GuiConnecting(this, mc, new ServerData("FisProxy [" + e.region() + "]", e.fullAddress(), false)));
                            return;
                        }
                        lastClickedIndex = clickedIndex;
                        lastRowClickTime = now;
                    }
                }
            }
        }

        // Options Clicks
        int optY = windowY + windowHeight - 56;
        int o1X = windowX + 16;

        if (mouseButton == 0 && mouseX >= o1X && mouseX <= o1X + 120 && mouseY >= optY - 2 && mouseY <= optY + 14) {
            boolean next = !FisProxyConfig.getInstance().isAutoNfa();
            FisProxyConfig.getInstance().setAutoNfa(next);
            FisProxyConfig.getInstance().save();
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (state == 0) {
            isDragging = false;
            isDraggingScrollbar = false;
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(previousScreen);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null) return;

        if (button.id == 205) { // Back
            mc.displayGuiScreen(previousScreen);
            return;
        }

        if (button.id == 200) { // Token Settings
            mc.displayGuiScreen(new GuiSetProxyToken(this));
            return;
        }

        if (FisProxyManager.getInstance().isBusy()) return;

        if (button.id == 201) { // Start Proxy
            showNotification(I18n.get("Starting proxy session..."));
            FisProxyManager.getInstance().startSession(
                    FisProxyConfig.getInstance().getServiceId(),
                    FisProxyConfig.getInstance().getTarget(),
                    FisProxyConfig.getInstance().isAutoNfa(),
                    () -> showNotification(I18n.get("Proxy started successfully!")),
                    err -> showNotification("§c" + err)
            );
        } else if (button.id == 202) { // Change IP
            showNotification(I18n.get("Changing egress IP..."));
            FisProxyManager.getInstance().changeIp(
                    () -> showNotification(I18n.get("Egress IP changed successfully!")),
                    err -> showNotification("§c" + err)
            );
        } else if (button.id == 203) { // Stop Proxy
            showNotification(I18n.get("Stopping proxy session..."));
            FisProxyManager.getInstance().stopSession(
                    res -> {
                        String msg = String.format(I18n.get("Proxy stopped. Duration: %d min, Cost: %s Pts"), res.duration(), res.deduction());
                        showNotification(msg);
                    },
                    err -> showNotification("§c" + err)
            );
        } else if (button.id == 204) { // Refresh
            showNotification(I18n.get("Refreshing..."));
            FisProxyManager.getInstance().refreshAll(
                    () -> showNotification(I18n.get("Refreshed successfully")),
                    err -> showNotification("§c" + err)
            );
        }
    }

    private void drawAutoFitCenteredButtonText(String text, float btnX, float btnY, float btnW, float btnH, int maxFontSize, int color) {
        if (text == null || text.isEmpty()) return;
        int size = maxFontSize;
        UFontRenderer font = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(size) : null;
        if (font == null) return;
        while (size > 10 && font.getStringWidth(text) > (btnW - 6)) {
            size -= 2;
            font = Arcadium.fontManager.getFont(size);
        }
        float drawX = btnX + (btnW - font.getStringWidth(text)) / 2.0f;
        float drawY = btnY + (btnH - font.getHeight()) / 2.0f;
        font.drawString(text, drawX, drawY, color);
    }

    private void drawAutoFitString(String text, float x, float y, float maxW, int maxFontSize, int color, boolean center) {
        if (text == null || text.isEmpty()) return;
        int size = maxFontSize;
        UFontRenderer font = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(size) : null;
        if (font == null) return;
        while (size > 10 && font.getStringWidth(text) > maxW) {
            size -= 2;
            font = Arcadium.fontManager.getFont(size);
        }
        float drawX = center ? x + (maxW - font.getStringWidth(text)) / 2.0f : x;
        font.drawString(text, drawX, y, color);
    }
}