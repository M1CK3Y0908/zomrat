package arcadium.clientmain.accountmanager.gui;

import arcadium.clientmain.accountmanager.AccountManager;
import arcadium.clientmain.accountmanager.auth.Account;
import arcadium.clientmain.accountmanager.auth.MicrosoftAuth;
import arcadium.clientmain.accountmanager.auth.SessionManager;
import arcadium.clientmain.accountmanager.utils.Notification;
import arcadium.clientmain.accountmanager.utils.TextFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

/*
 * This file is derived from https://github.com/ksyzov/AccountManager.
 * Originally licensed under the GNU LGPL.
 *
 * This modified version is licensed under the GNU GPL v3.
 */
public class GuiAccountManager extends GuiScreen {
    private final GuiScreen previousScreen;

    private int windowX = -1;
    private int windowY = -1;
    private final int windowWidth = 400;
    private final int windowHeight = 250;
    private boolean isDragging = false;
    private int dragX = 0;
    private int dragY = 0;

    private GuiButton loginButton = null;
    private GuiButton deleteButton = null;
    private GuiButton cancelButton = null;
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

        buttonList.add(loginButton = new FlatButton(0, 0, 0, 95, 20, "Login"));
        buttonList.add(new FlatButton(1, 0, 0, 95, 20, "Add"));
        buttonList.add(new FlatButton(4, 0, 0, 95, 20, "Session"));

        buttonList.add(deleteButton = new FlatButton(2, 0, 0, 95, 20, "Delete"));
        buttonList.add(cancelButton = new FlatButton(3, 0, 0, 95, 20, "Cancel"));
        buttonList.add(new FlatButton(5, 0, 0, 95, 20, "Add Token"));

        guiAccountList = new GuiAccountList(mc);
        guiAccountList.registerScrollButtons(11, 12);
        updateButtonPositions();
        updateScreen();
    }

    private void updateButtonPositions() {
        if (loginButton != null) {
            loginButton.xPosition = windowX + windowWidth / 2 - 150;
            loginButton.yPosition = windowY + windowHeight - 52;
            
            for (GuiButton btn : buttonList) {
                if (btn.id == 1) {
                    btn.xPosition = windowX + windowWidth / 2 - 50;
                    btn.yPosition = windowY + windowHeight - 52;
                } else if (btn.id == 4) {
                    btn.xPosition = windowX + windowWidth / 2 + 50;
                    btn.yPosition = windowY + windowHeight - 52;
                } else if (btn.id == 2) {
                    btn.xPosition = windowX + windowWidth / 2 - 150;
                    btn.yPosition = windowY + windowHeight - 28;
                } else if (btn.id == 3) {
                    btn.xPosition = windowX + windowWidth / 2 + 50;
                    btn.yPosition = windowY + windowHeight - 28;
                } else if (btn.id == 5) {
                    btn.xPosition = windowX + windowWidth / 2 - 50;
                    btn.yPosition = windowY + windowHeight - 28;
                }
            }
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);

        if (task != null && !task.isDone()) {
            task.cancel(true);
            executor.shutdownNow();
        }
    }

    @Override
    public void updateScreen() {
        if (loginButton != null && deleteButton != null) {
            loginButton.enabled = deleteButton.enabled = selectedAccount >= 0;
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

        // Draw parent screen in background
        if (this.previousScreen != null) {
            this.previousScreen.drawScreen(0, 0, renderPartialTicks);
        }
        
        // Dark translucent overlay
        Gui.drawRect(0, 0, this.width, this.height, new java.awt.Color(0, 0, 0, 150).getRGB());
        
        // Draw Window Background
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new java.awt.Color(16, 16, 16, 255).getRGB());
        
        // Draw Top Bar (ClickGUI style)
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);

        // Title
        arcadium.clientvisual.font.UFontRenderer font = arcadium.Arcadium.fontManager.getFont(36);
        font.drawString(
                TextFormatting.translate(String.format("&rAccount Manager &8(&7%s&8)&r", AccountManager.accounts.size())),
                windowX + 8, windowY + 8, -1
        );

        if (guiAccountList != null) {
            // Update guiAccountList bounds relative to window
            guiAccountList.left = windowX + 4;
            guiAccountList.right = windowX + windowWidth - 4;
            guiAccountList.top = windowY + 28;
            guiAccountList.bottom = windowY + windowHeight - 64;
            // Draw list
            guiAccountList.drawScreen(mouseX, mouseY, renderPartialTicks);
        }

        super.drawScreen(mouseX, mouseY, renderPartialTicks);

        if (notification != null && !notification.isExpired()) {
            String notificationText = notification.getMessage();
            int nx = windowX + windowWidth / 2;
            int ny = windowY + windowHeight - 78;
            float textWidth = font.getStringWidth(notificationText);
            Gui.drawRect(
                    (int)(nx - textWidth / 2 - 3), ny - 3,
                    (int)(nx + textWidth / 2 + 3), (int)(ny + font.getHeight() + 3),
                    0x64000000
            );
            font.drawString(
                    notification.getMessage(),
                    nx - textWidth / 2.0f, ny, -1
            );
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
            if (mouseY >= windowY && mouseY <= windowY + 28 && mouseX >= windowX && mouseX <= windowX + windowWidth) {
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

        if (isKeyComboCtrlC(keyCode) && selectedAccount >= 0) {
            setClipboardString(AccountManager.accounts.get(selectedAccount).getUsername());
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null) {
            return;
        }

        if (button.enabled) {
            switch (button.id) {
                case 0: { // Login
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
                case 1: { // Add
                    mc.displayGuiScreen(new GuiMicrosoftAuth(previousScreen));
                }
                break;
                case 2: { // Delete
                    if (selectedAccount > -1 && selectedAccount < AccountManager.accounts.size()) {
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
                case 4:{
                    mc.displayGuiScreen(new GuiSessionLogin(this));
                }
                break;
                case 5:{
                    mc.displayGuiScreen(new GuiAddToken(this));
                }
                break;
                default: {
                    guiAccountList.actionPerformed(button);
                }
            }
        }
    }

    class GuiAccountList extends GuiSlot {
        public GuiAccountList(Minecraft mc) {
            super(
                    mc, GuiAccountManager.this.width, GuiAccountManager.this.height,
                    GuiAccountManager.this.windowY + 28, GuiAccountManager.this.windowY + GuiAccountManager.this.windowHeight - 64, 24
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
            return GuiAccountManager.this.windowX + GuiAccountManager.this.windowWidth - 12;
        }

        @Override
        public int getListWidth() {
            return (150 + 4) * 2;
        }

        @Override
        protected int getContentHeight() {
            return AccountManager.accounts.size() * 16;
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
            int j = i + 6;
            this.bindAmountScrolled();
            
            // Enable Scissor Test for clipping list inside the window bounds
            int scale = new net.minecraft.client.gui.ScaledResolution(this.mc).getScaleFactor();
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
            int scissorWidth = (this.right - this.left) * scale;
            int scissorHeight = (this.bottom - this.top) * scale;
            org.lwjgl.opengl.GL11.glScissor(this.left * scale, this.mc.displayHeight - this.bottom * scale, scissorWidth, scissorHeight);
            
            int boxWidth = this.right - this.left;
            int k = this.left + boxWidth / 2 - this.getListWidth() / 2;
            int l = this.top + 4 - (int)this.amountScrolled;

            if (this.hasListHeader) {
                this.drawListHeader(k, l, net.minecraft.client.renderer.Tessellator.getInstance());
            }

            this.drawSelectionBox(k, l, mouseXIn, mouseYIn);
            
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);

            // Draw Scrollbar
            int i1 = this.func_148135_f();
            if (i1 > 0) {
                int j1 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
                j1 = net.minecraft.util.MathHelper.clamp_int(j1, 32, this.bottom - this.top - 8);
                int k1 = (int)this.amountScrolled * (this.bottom - this.top - j1) / i1 + this.top;
                if (k1 < this.top) k1 = this.top;
                Gui.drawRect(i, this.top, j, this.bottom, 0xFF000000);
                Gui.drawRect(i, k1, j, k1 + j1, 0xFF808080);
                Gui.drawRect(i, k1, j - 1, k1 + j1 - 1, 0xFFC0C0C0);
            }
            this.func_148142_b(mouseXIn, mouseYIn);
        }

        @Override
        protected void drawSlot(int entryID, int x, int y, int k, int mouseXIn, int mouseYIn) {
            arcadium.clientvisual.font.UFontRenderer fr = arcadium.Arcadium.fontManager.getFont(36);
            Account account = AccountManager.accounts.get(entryID);

            String username = account.getUsername();
            if (StringUtils.isBlank(username)) {
                username = "&7&l?";
            } else if (account.getAccessToken().equals(SessionManager.get().getToken())) {
                username = String.format("&a&l%s", username);
            } else if (username.equals(SessionManager.get().getUsername())) {
                username = String.format("&a%s", username);
            }
            username = TextFormatting.translate(
                    String.format("&r%s&r", username)
            );
            fr.drawString(
                    username, x + 2, y + 2, -1
            );

            long currentTime = System.currentTimeMillis();
            long unbanTime = account.getUnban();
            String unban;
            if (unbanTime < 0L) {
                unban = "&4&l\u2718";
            } else if (unbanTime <= currentTime) {
                unban = "&2&l\u2714";
            } else {
                long diff = unbanTime - currentTime;
                long s = (diff / 1000L) % 60L;
                long m = (diff / 60000L) % 60L;
                long h = (diff / 3600000L) % 24L;
                long d = (diff / 86400000L);
                unban = String.format(
                        "%s%s%s%s",
                        d > 0L ? String.format("%dd", d) : "",
                        h > 0L ? String.format(" %dh", h) : "",
                        m > 0L ? String.format(" %dm", m) : "",
                        s > 0L ? String.format(" %ds", s) : ""
                );
                unban = unban.trim();
                unban = String.format("%s &c&l\u2718", unban);
            }
            unban = TextFormatting.translate(
                    String.format("&r%s&r", unban)
            );
            fr.drawString(
                    unban, x + getListWidth() - 5 - fr.getStringWidth(unban), y + 2, -1
            );
        }
    }
}
