package zomrat.clientvisual.ui.accountmanager.gui;

import zomrat.Zomrat;
import zomrat.clientvisual.ui.accountmanager.AccountManager;
import zomrat.clientvisual.ui.accountmanager.auth.Account;
import zomrat.clientvisual.ui.accountmanager.auth.MicrosoftAuth;
import zomrat.clientvisual.ui.accountmanager.auth.SessionManager;
import zomrat.clientvisual.ui.accountmanager.utils.Notification;
import zomrat.clientvisual.ui.accountmanager.utils.TextFormatting;
import zomrat.clientother.module.modules.ClientTheme;
import zomrat.clientother.util.text.I18n;
import zomrat.clientvisual.font.UFontRenderer;
import zomrat.clientvisual.shaders.GaussianBlurShader;
import zomrat.clientvisual.shaders.RQShader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MathHelper;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.awt.Color;
import java.io.IOException;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public class GuiAccountManager extends GuiScreen {
    private final GuiScreen previousScreen;

    private int windowX = -1;
    private int windowY = -1;
    private final int windowWidth = 460;
    private final int windowHeight = 290;
    private boolean isDragging = false;
    private int dragX = 0;
    private int dragY = 0;

    private FlatButton loginButton = null;
    private FlatButton deleteButton = null;
    private FlatButton cancelButton = null;
    private FlatButton addMsButton = null;
    private FlatButton sessionButton = null;
    private FlatButton addTokenButton = null;

    private GuiAccountList guiAccountList = null;
    private Notification notification = null;
    private int selectedAccount = -1;
    private ExecutorService executor = null;
    private CompletableFuture<Void> task = null;

    public GuiAccountManager(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
    }

    public GuiAccountManager(GuiScreen previousScreen, Notification notification) {
        this.previousScreen = previousScreen;
        this.notification = notification;
    }

    @Override
    public void initGui() {
        AccountManager.load();
        Keyboard.enableRepeatEvents(true);

        if (windowX == -1) {
            windowX = (this.width - windowWidth) / 2;
            windowY = (this.height - windowHeight) / 2;
        }

        buttonList.clear();

        // Proportional & exact button spacing based on windowWidth
        int btnGap = 8;
        int totalBtnWidth = windowWidth - 32;
        int btnW4 = (totalBtnWidth - btnGap * 3) / 4;
        int btnW2 = (totalBtnWidth - btnGap) / 2;
        int btnY1 = windowY + windowHeight - 60;
        int btnY2 = windowY + windowHeight - 30;
        int btnH = 24;

        // Row 1: Login (Primary), Microsoft Login, Add Token, Session Login
        buttonList.add(loginButton = new FlatButton(0, windowX + 16, btnY1, btnW4, btnH, "Login", true));
        buttonList.add(addMsButton = new FlatButton(1, windowX + 16 + (btnW4 + btnGap) * 1, btnY1, btnW4, btnH, "Microsoft Login"));
        buttonList.add(addTokenButton = new FlatButton(5, windowX + 16 + (btnW4 + btnGap) * 2, btnY1, btnW4, btnH, "Add Token"));
        buttonList.add(sessionButton = new FlatButton(4, windowX + 16 + (btnW4 + btnGap) * 3, btnY1, btnW4, btnH, "Session Login"));

        // Row 2: Delete, Cancel
        buttonList.add(deleteButton = new FlatButton(2, windowX + 16, btnY2, btnW2, btnH, "Delete"));
        buttonList.add(cancelButton = new FlatButton(3, windowX + 16 + btnW2 + btnGap, btnY2, btnW2, btnH, "Cancel"));

        guiAccountList = new GuiAccountList(mc);
        guiAccountList.registerScrollButtons(11, 12);
        updateScreen();
    }

    private void updateButtonPositions() {
        int btnGap = 8;
        int totalBtnWidth = windowWidth - 32;
        int btnW4 = (totalBtnWidth - btnGap * 3) / 4;
        int btnW2 = (totalBtnWidth - btnGap) / 2;
        int btnY1 = windowY + windowHeight - 60;
        int btnY2 = windowY + windowHeight - 30;
        int btnH = 24;

        if (loginButton != null) {
            loginButton.xPosition = windowX + 16;
            loginButton.yPosition = btnY1;
            loginButton.width = btnW4;
            loginButton.height = btnH;
        }
        if (addMsButton != null) {
            addMsButton.xPosition = windowX + 16 + (btnW4 + btnGap) * 1;
            addMsButton.yPosition = btnY1;
            addMsButton.width = btnW4;
            addMsButton.height = btnH;
        }
        if (addTokenButton != null) {
            addTokenButton.xPosition = windowX + 16 + (btnW4 + btnGap) * 2;
            addTokenButton.yPosition = btnY1;
            addTokenButton.width = btnW4;
            addTokenButton.height = btnH;
        }
        if (sessionButton != null) {
            sessionButton.xPosition = windowX + 16 + (btnW4 + btnGap) * 3;
            sessionButton.yPosition = btnY1;
            sessionButton.width = btnW4;
            sessionButton.height = btnH;
        }
        if (deleteButton != null) {
            deleteButton.xPosition = windowX + 16;
            deleteButton.yPosition = btnY2;
            deleteButton.width = btnW2;
            deleteButton.height = btnH;
        }
        if (cancelButton != null) {
            cancelButton.xPosition = windowX + 16 + btnW2 + btnGap;
            cancelButton.yPosition = btnY2;
            cancelButton.width = btnW2;
            cancelButton.height = btnH;
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);

        if (task != null && !task.isDone()) {
            task.cancel(true);
            if (executor != null) executor.shutdownNow();
        }
    }

    @Override
    public void updateScreen() {
        if (loginButton != null && deleteButton != null) {
            loginButton.enabled = deleteButton.enabled = selectedAccount >= 0 && selectedAccount < AccountManager.accounts.size();
            if (task != null && !task.isDone()) {
                loginButton.enabled = false;
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float renderPartialTicks) {
        if (isDragging) {
            windowX = mouseX - dragX;
            windowY = mouseY - dragY;
        }
        updateButtonPositions();

        // 1. Draw previous background screen if present
        if (this.previousScreen != null) {
            this.previousScreen.drawScreen(0, 0, renderPartialTicks);
        }

        // 2. Translucent dark overlay
        Gui.drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, 130).getRGB());

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : new Color(0, 150, 255).getRGB();

        // Window Background
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new Color(16, 16, 16, 255).getRGB());
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);
        Gui.drawRect(windowX, windowY + 34, windowX + windowWidth, windowY + 35, new Color(40, 40, 40).getRGB());

        UFontRenderer fontTitle = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(22) : null;
        UFontRenderer fontSmall = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(18) : null;

        // 4. Header Bar - Mathematically vertically centered in 30px content height
        float headerContentY = windowY + 4;
        float headerContentH = 30.0f;

        if (fontTitle != null) {
            String title = "Zomrat " + I18n.get("Account Manager");
            float titleY = headerContentY + (headerContentH - fontTitle.getHeight()) / 2.0f;
            fontTitle.drawString(title, windowX + 16, titleY, themeColor);

            // Account Count Chip
            if (fontSmall != null) {
                String countText = AccountManager.accounts.size() + " " + (AccountManager.accounts.size() <= 1 ? I18n.get("Account") : I18n.get("Accounts"));
                float chipX = windowX + 16 + fontTitle.getStringWidth(title) + 10;
                float chipY = headerContentY + (headerContentH - fontSmall.getHeight()) / 2.0f;
                fontSmall.drawString(countText, chipX, chipY, new Color(170, 170, 180).getRGB());
            }
        }

        // Active Session Badge on Right - Mathematically vertically centered
        if (fontSmall != null) {
            String curUser = SessionManager.get() != null ? SessionManager.get().getUsername() : "None";
            String curLabel = I18n.get("ACTIVE") + ": " + curUser;
            float curW = fontSmall.getStringWidth(curLabel);
            float curX = windowX + windowWidth - curW - 16;
            float curY = headerContentY + (headerContentH - fontSmall.getHeight()) / 2.0f;

            fontSmall.drawString(curLabel, curX, curY, new Color(80, 230, 120).getRGB());
        }

        // 5. Account List
        if (guiAccountList != null) {
            guiAccountList.left = windowX + 12;
            guiAccountList.right = windowX + windowWidth - 12;
            guiAccountList.top = windowY + 38;
            guiAccountList.bottom = windowY + windowHeight - 68;
            guiAccountList.drawScreen(mouseX, mouseY, renderPartialTicks);
        }

        // 6. Buttons
        super.drawScreen(mouseX, mouseY, renderPartialTicks);

        // 7. Toast Notification
        if (notification != null && !notification.isExpired()) {
            String notificationText = notification.getMessage();
            UFontRenderer fontToast = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(18) : null;
            if (fontToast != null) {
                float textW = fontToast.getStringWidth(notificationText);
                float toastW = textW + 24;
                float toastH = 24;
                float toastX = windowX + (windowWidth - toastW) / 2.0f;
                float toastY = windowY + windowHeight - 96;

                Gui.drawRect((int) toastX, (int) toastY, (int) (toastX + toastW), (int) (toastY + toastH), new Color(20, 20, 20, 245).getRGB());
                Gui.drawRect((int) toastX, (int) (toastY + toastH - 2), (int) (toastX + toastW), (int) (toastY + toastH), themeColor);
                float toastTextY = toastY + (toastH - fontToast.getHeight()) / 2.0f;
                fontToast.drawString(notificationText, toastX + 12, toastTextY, -1);
            }
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        if (guiAccountList != null) {
            guiAccountList.handleMouseInput();
        }
        super.handleMouseInput();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            if (mouseY >= windowY && mouseY <= windowY + 34 && mouseX >= windowX && mouseX <= windowX + windowWidth) {
                isDragging = true;
                dragX = mouseX - windowX;
                dragY = mouseY - windowY;
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (state == 0) {
            isDragging = false;
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        switch (keyCode) {
            case Keyboard.KEY_UP: {
                if (selectedAccount > 0) {
                    --selectedAccount;
                    if (isCtrlKeyDown()) {
                        Collections.swap(AccountManager.accounts, selectedAccount, selectedAccount + 1);
                        AccountManager.save();
                    }
                    updateScreen();
                }
            }
            break;
            case Keyboard.KEY_DOWN: {
                if (selectedAccount < AccountManager.accounts.size() - 1) {
                    ++selectedAccount;
                    if (isCtrlKeyDown()) {
                        Collections.swap(AccountManager.accounts, selectedAccount, selectedAccount - 1);
                        AccountManager.save();
                    }
                    updateScreen();
                }
            }
            break;
            case Keyboard.KEY_RETURN: {
                actionPerformed(loginButton);
            }
            break;
            case Keyboard.KEY_DELETE: {
                actionPerformed(deleteButton);
            }
            break;
            case Keyboard.KEY_ESCAPE: {
                actionPerformed(cancelButton);
            }
            break;
        }

        if (isKeyComboCtrlC(keyCode) && selectedAccount >= 0 && selectedAccount < AccountManager.accounts.size()) {
            setClipboardString(AccountManager.accounts.get(selectedAccount).getUsername());
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null || !button.enabled) return;

        switch (button.id) {
            case 0: { // Login
                if (selectedAccount < 0 || selectedAccount >= AccountManager.accounts.size()) return;
                if (task == null || task.isDone()) {
                    if (executor == null) {
                        executor = Executors.newSingleThreadExecutor();
                    }
                    Account account = AccountManager.accounts.get(selectedAccount);
                    String username = StringUtils.isBlank(account.getUsername()) ? "???" : account.getUsername();
                    AtomicReference<String> refreshToken = new AtomicReference<>("");
                    AtomicReference<String> accessToken = new AtomicReference<>("");
                    notification = new Notification(TextFormatting.translate(String.format(
                            "&7Fetching your Minecraft profile... (%s)&r", username
                    )), -1L);
                    MicrosoftAuth.CLIENT_ID = account.getClientId();
                    MicrosoftAuth.SCOPE = account.getScope();
                    task = MicrosoftAuth.login(account.getAccessToken(), executor)
                            .handle((session, error) -> {
                                if (session != null) {
                                    account.setUsername(session.getUsername());
                                    AccountManager.save();
                                    SessionManager.set(session);
                                    notification = new Notification(TextFormatting.translate(String.format(
                                            "&aSuccessful login! (%s)&r", account.getUsername()
                                    )), 5000L);
                                    return true;
                                }
                                return false;
                            })
                            .thenComposeAsync(completed -> {
                                if (completed) {
                                    throw new NoSuchElementException();
                                }
                                notification = new Notification(TextFormatting.translate(String.format(
                                        "&7Refreshing Microsoft access tokens... (%s)&r", username
                                    )), -1L);
                                return MicrosoftAuth.refreshMSAccessTokens(account.getRefreshToken(), executor);
                            })
                            .thenComposeAsync(msAccessTokens -> {
                                notification = new Notification(TextFormatting.translate(String.format(
                                        "&7Acquiring Xbox access token... (%s)&r", username
                                )), -1L);
                                refreshToken.set(msAccessTokens.get("refresh_token"));
                                return MicrosoftAuth.acquireXboxAccessToken(msAccessTokens.get("access_token"), executor);
                            })
                            .thenComposeAsync(xboxAccessToken -> {
                                notification = new Notification(TextFormatting.translate(String.format(
                                        "&7Acquiring Xbox XSTS token... (%s)&r", username
                                )), -1L);
                                return MicrosoftAuth.acquireXboxXstsToken(xboxAccessToken, executor);
                            })
                            .thenComposeAsync(xboxXstsData -> {
                                notification = new Notification(TextFormatting.translate(String.format(
                                        "&7Acquiring Minecraft access token... (%s)&r", username
                                )), -1L);
                                return MicrosoftAuth.acquireMCAccessToken(
                                        xboxXstsData.get("Token"), xboxXstsData.get("uhs"), executor
                                );
                            })
                            .thenComposeAsync(mcToken -> {
                                notification = new Notification(TextFormatting.translate(String.format(
                                        "&7Fetching your Minecraft profile... (%s)&r", username
                                )), -1L);
                                accessToken.set(mcToken);
                                return MicrosoftAuth.login(mcToken, executor);
                            })
                            .thenAccept(session -> {
                                account.setRefreshToken(refreshToken.get());
                                account.setAccessToken(accessToken.get());
                                account.setUsername(session.getUsername());
                                AccountManager.save();
                                SessionManager.set(session);
                                notification = new Notification(TextFormatting.translate(String.format(
                                        "&aSuccessful login! (%s)&r", account.getUsername()
                                )), 5000L);
                            })
                            .exceptionally(error -> {
                                if (!(error.getCause() instanceof NoSuchElementException)) {
                                    notification = new Notification(TextFormatting.translate(String.format(
                                            "&c%s (%s)&r", error.getMessage(), username
                                    )), 5000L);
                                }
                                return null;
                            });
                }
            }
            break;
            case 1: { // Add Microsoft
                mc.displayGuiScreen(new GuiMicrosoftAuth(this));
            }
            break;
            case 2: { // Delete
                if (selectedAccount >= 0 && selectedAccount < AccountManager.accounts.size()) {
                    AccountManager.accounts.remove(selectedAccount);
                    AccountManager.save();
                    selectedAccount = -1;
                    updateScreen();
                }
            }
            break;
            case 3: { // Cancel
                mc.displayGuiScreen(previousScreen);
            }
            break;
            case 4: { // Session Login
                mc.displayGuiScreen(new GuiSessionLogin(this));
            }
            break;
            case 5: { // Add Token
                mc.displayGuiScreen(new GuiAddToken(this));
            }
            break;
            default: {
                if (guiAccountList != null) {
                    guiAccountList.actionPerformed(button);
                }
            }
        }
    }

    class GuiAccountList extends GuiSlot {
        public GuiAccountList(Minecraft mc) {
            super(
                    mc, GuiAccountManager.this.width, GuiAccountManager.this.height,
                    GuiAccountManager.this.windowY + 36, GuiAccountManager.this.windowY + GuiAccountManager.this.windowHeight - 64, 30
            );
        }

        @Override
        protected int getSize() {
            return AccountManager.accounts.size();
        }

        @Override
        protected boolean isSelected(int slotIndex) {
            return slotIndex == GuiAccountManager.this.selectedAccount;
        }

        @Override
        protected int getScrollBarX() {
            return GuiAccountManager.this.windowX + GuiAccountManager.this.windowWidth - 18;
        }

        @Override
        public int getListWidth() {
            return GuiAccountManager.this.windowWidth - 36;
        }

        @Override
        protected int getContentHeight() {
            return AccountManager.accounts.size() * 30;
        }

        @Override
        protected void elementClicked(int slotIndex, boolean isDoubleClick, int mouseX, int mouseY) {
            GuiAccountManager.this.selectedAccount = slotIndex;
            GuiAccountManager.this.updateScreen();
            if (isDoubleClick) {
                GuiAccountManager.this.actionPerformed(loginButton);
            }
        }

        @Override
        protected void drawBackground() {
        }

        @Override
        public void drawScreen(int mouseXIn, int mouseYIn, float partialTicks) {
            this.mouseX = mouseXIn;
            this.mouseY = mouseYIn;
            int i = this.getScrollBarX();
            int j = i + 5;
            this.bindAmountScrolled();

            int scale = new ScaledResolution(this.mc).getScaleFactor();
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            int scissorWidth = (this.right - this.left) * scale;
            int scissorHeight = (this.bottom - this.top) * scale;
            GL11.glScissor(this.left * scale, this.mc.displayHeight - this.bottom * scale, scissorWidth, scissorHeight);

            int boxWidth = this.right - this.left;
            int k = this.left + boxWidth / 2 - this.getListWidth() / 2;
            int l = this.top + 2 - (int) this.amountScrolled;

            if (this.hasListHeader) {
                this.drawListHeader(k, l, net.minecraft.client.renderer.Tessellator.getInstance());
            }

            this.drawSelectionBox(k, l, mouseXIn, mouseYIn);

            GL11.glDisable(GL11.GL_SCISSOR_TEST);

            // Custom Sleek Scrollbar
            int maxScroll = this.func_148135_f();
            if (maxScroll > 0) {
                ClientTheme theme = ClientTheme.getInstance();
                int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : 0xFF0099FF;

                int trackHeight = this.bottom - this.top;
                int barHeight = MathHelper.clamp_int(trackHeight * trackHeight / this.getContentHeight(), 24, trackHeight - 8);
                int barY = (int) this.amountScrolled * (trackHeight - barHeight) / maxScroll + this.top;
                if (barY < this.top) barY = this.top;

                Gui.drawRect(i, this.top, j, this.bottom, 0x55000000);
                Gui.drawRect(i, barY, j, barY + barHeight, themeColor);
            }
            this.func_148142_b(mouseXIn, mouseYIn);
        }

        @Override
        protected void drawSlot(int entryID, int x, int y, int k, int mouseXIn, int mouseYIn) {
            UFontRenderer fontUser = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(22) : null;
            UFontRenderer fontBadge = Zomrat.fontManager != null ? Zomrat.fontManager.getFont(16) : null;
            if (fontUser == null || entryID < 0 || entryID >= AccountManager.accounts.size()) return;

            Account account = AccountManager.accounts.get(entryID);
            ClientTheme theme = ClientTheme.getInstance();
            int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), entryID * 20L) : new Color(0, 150, 255).getRGB();

            boolean isSelected = isSelected(entryID);
            boolean isHovered = mouseXIn >= x && mouseXIn <= x + getListWidth() && mouseYIn >= y && mouseYIn <= y + 26;
            boolean isActiveSession = (SessionManager.get() != null && account.getAccessToken() != null && account.getAccessToken().equals(SessionManager.get().getToken()))
                    || (SessionManager.get() != null && account.getUsername() != null && account.getUsername().equalsIgnoreCase(SessionManager.get().getUsername()));

            int cardWidth = getListWidth();
            int cardHeight = 26;

            // Draw Card Background
            int cardBg = isSelected ? new Color(45, 45, 45, 255).getRGB() : (isHovered ? new Color(35, 35, 35, 255).getRGB() : new Color(24, 24, 24, 255).getRGB());
            Gui.drawRect(x, y, x + cardWidth, y + cardHeight, cardBg);
            if (isSelected) {
                Gui.drawRect(x, y, x + 2, y + cardHeight, themeColor);
            }

            // Account Type Icon / Index Tag
            if (fontBadge != null) {
                String typeBadge = account.getRefreshToken() != null && !account.getRefreshToken().isEmpty() ? "MS" : "TOKEN";
                float badgeX = x + 10;
                float badgeY = y + (cardHeight - fontBadge.getHeight()) / 2.0f;
                fontBadge.drawString(typeBadge, badgeX, badgeY, new Color(120, 180, 255).getRGB());
            }

            // Username
            String username = account.getUsername();
            if (StringUtils.isBlank(username)) {
                username = "???";
            }
            int nameColor = isActiveSession ? new Color(80, 240, 130).getRGB() : (isSelected ? -1 : new Color(220, 220, 220).getRGB());
            float userY = y + (cardHeight - fontUser.getHeight()) / 2.0f;
            fontUser.drawString(username, x + 50, userY, nameColor);

            // Active Session Tag
            if (isActiveSession && fontBadge != null) {
                String actTag = I18n.get("ACTIVE");
                float actX = x + 50 + fontUser.getStringWidth(username) + 8;
                float actY = y + (cardHeight - fontBadge.getHeight()) / 2.0f;
                fontBadge.drawString(actTag, actX, actY, new Color(90, 240, 140).getRGB());
            }

            // Unban / Ban Status Badge on Right Side
            if (fontBadge != null) {
                long currentTime = System.currentTimeMillis();
                long unbanTime = account.getUnban();
                String unbanText;
                int badgeColor;

                if (unbanTime < 0L) {
                    unbanText = "✖ " + I18n.get("BANNED");
                    badgeColor = new Color(255, 90, 90).getRGB();
                } else if (unbanTime <= currentTime) {
                    unbanText = "✔ " + I18n.get("CLEAN");
                    badgeColor = new Color(90, 230, 120).getRGB();
                } else {
                    long diff = unbanTime - currentTime;
                    long s = (diff / 1000L) % 60L;
                    long m = (diff / 60000L) % 60L;
                    long h = (diff / 3600000L) % 24L;
                    long d = (diff / 86400000L);
                    String timeStr = String.format("%s%s%s%s",
                            d > 0L ? String.format("%dd ", d) : "",
                            h > 0L ? String.format("%dh ", h) : "",
                            m > 0L ? String.format("%dm ", m) : "",
                            s > 0L ? String.format("%ds", s) : "").trim();
                    unbanText = "✖ " + timeStr;
                    badgeColor = new Color(255, 140, 90).getRGB();
                }

                float unbanW = fontBadge.getStringWidth(unbanText);
                float unbanX = x + cardWidth - unbanW - 12;
                float unbanY = y + (cardHeight - fontBadge.getHeight()) / 2.0f;

                fontBadge.drawString(unbanText, unbanX, unbanY, badgeColor);
            }
        }
    }
}

