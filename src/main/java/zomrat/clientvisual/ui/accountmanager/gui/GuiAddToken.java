package zomrat.clientvisual.ui.accountmanager.gui;

import zomrat.clientvisual.ui.accountmanager.AccountManager;
import zomrat.clientvisual.ui.accountmanager.auth.Account;
import zomrat.clientvisual.ui.accountmanager.auth.MicrosoftAuth;
import zomrat.clientvisual.ui.accountmanager.auth.SessionManager;
import zomrat.clientvisual.ui.accountmanager.utils.Notification;
import zomrat.clientvisual.ui.accountmanager.utils.TextFormatting;
import zomrat.clientother.module.modules.ClientTheme;
import net.minecraft.client.gui.*;
import org.apache.commons.lang3.RandomStringUtils;
import org.lwjgl.input.Keyboard;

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
public class GuiAddToken extends GuiScreen {
    private final GuiScreen previousScreen;
    private final String state;

    private GuiButton openButton = null;
    private boolean openButtonEnabled = true;
    private GuiButton cancelButton = null;
    private String status = null;
    private String cause = null;
    private ExecutorService executor = null;
    private CompletableFuture<Void> task = null;
    private boolean success = false;
    private GuiTextField tokenField;

    public GuiAddToken(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
        this.state = RandomStringUtils.randomAlphanumeric(8);
    }

    @Override
    public void initGui() {
        buttonList.clear();
        Keyboard.enableRepeatEvents(true);
        ScaledResolution sr = new ScaledResolution(mc);
        
        int windowWidth = 340;
        int windowHeight = 160;
        int windowX = (sr.getScaledWidth() - windowWidth) / 2;
        int windowY = (sr.getScaledHeight() - windowHeight) / 2;
        
        tokenField = new GuiTextField(1, mc.fontRendererObj, windowX + 20, windowY + 58, windowWidth - 40, 22);
        tokenField.setMaxStringLength(32767);
        tokenField.setFocused(true);

        buttonList.add(openButton = new FlatButton(998, windowX + 20, windowY + windowHeight - 40, 145, 22, "Add", true));
        buttonList.add(cancelButton = new FlatButton(999, windowX + 175, windowY + windowHeight - 40, 145, 22, "Cancel"));
    }

    @Override
    public void onGuiClosed() {
        if (task != null && !task.isDone()) {
            task.cancel(true);
            if (executor != null) executor.shutdownNow();
        }
    }

    @Override
    public void updateScreen() {
        if (success) {
            mc.displayGuiScreen(new GuiAccountManager(
                    previousScreen,
                    new Notification(
                            TextFormatting.translate(String.format(
                                    "&aSuccessful login! (%s)&r",
                                    SessionManager.get().getUsername()
                            )),
                            5000L
                    )
            ));
            success = false;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (openButton != null) {
            openButton.enabled = openButtonEnabled;
        }
        
        if (this.previousScreen != null) {
            this.previousScreen.drawScreen(0, 0, partialTicks);
        }
        
        int windowWidth = 340;
        int windowHeight = 160;
        int windowX = (width - windowWidth) / 2;
        int windowY = (height - windowHeight) / 2;

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : new java.awt.Color(0, 150, 255).getRGB();

        Gui.drawRect(0, 0, this.width, this.height, new java.awt.Color(0, 0, 0, 140).getRGB());

        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new java.awt.Color(16, 16, 16, 255).getRGB());
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);
        Gui.drawRect(windowX, windowY + 34, windowX + windowWidth, windowY + 35, new java.awt.Color(40, 40, 40).getRGB());

        zomrat.clientvisual.font.UFontRenderer font = zomrat.Zomrat.fontManager != null ? zomrat.Zomrat.fontManager.getFont(22) : null;
        zomrat.clientvisual.font.UFontRenderer smallFont = zomrat.Zomrat.fontManager != null ? zomrat.Zomrat.fontManager.getFont(18) : null;

        if (font != null) {
            String title = "Zomrat " + zomrat.clientother.util.text.I18n.get("Add Token");
            float titleY = (windowY + 4) + (30.0f - font.getHeight()) / 2.0f;
            font.drawString(title, windowX + 16, titleY, themeColor);
        }

        if (smallFont != null) {
            String prompt = (status != null && !status.isEmpty()) ? status : zomrat.clientother.util.text.I18n.get("Enter Microsoft Refresh Token below:");
            int pColor = (status != null && status.startsWith("&c")) ? new java.awt.Color(255, 100, 100).getRGB() : new java.awt.Color(180, 180, 190).getRGB();
            smallFont.drawString(TextFormatting.translate(prompt), windowX + 20, windowY + 42, pColor);
        }
        
        tokenField.drawTextBox();

        if (cause != null && smallFont != null) {
            String causeText = TextFormatting.translate(cause);
            float cWidth = smallFont.getStringWidth(causeText);
            float cy = windowY + 86;
            Gui.drawRect((int)(width / 2 - cWidth / 2 - 4), (int)(cy - 3), (int)(width / 2 + cWidth / 2 + 4), (int)(cy + smallFont.getHeight() + 3), 0x99440000);
            smallFont.drawString(causeText, width / 2.0f - cWidth / 2.0f, cy, new java.awt.Color(255, 100, 100).getRGB());
        }
        
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        tokenField.textboxKeyTyped(typedChar, keyCode);
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if (task == null || task.isDone() || task.isCancelled() || task.isCompletedExceptionally()) {
                mc.displayGuiScreen(previousScreen);
            }
        } else if (keyCode == Keyboard.KEY_RETURN) {
            for (GuiButton btn : buttonList) {
                if (btn.id == 998) {
                    actionPerformed(btn);
                    break;
                }
            }
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null) {
            return;
        }

        if (button.enabled) {
            if (button.id == 998) {
                if (task == null) {
                    if (executor == null) {
                        executor = Executors.newSingleThreadExecutor();
                    }
                    AtomicReference<String> refreshToken = new AtomicReference<>("");
                    AtomicReference<String> accessToken = new AtomicReference<>("");
                    MicrosoftAuth.CLIENT_ID = "00000000402b5328";
                    MicrosoftAuth.SCOPE = "service::user.auth.xboxlive.com::MBI_SSL";
                    task = MicrosoftAuth.login(tokenField.getText(), executor)
                            .handle((session, error) -> session != null)
                            .thenComposeAsync(completed -> {
                                if (completed) {
                                    throw new NoSuchElementException();
                                }
                                status = "&7Refreshing Microsoft access tokens...&r";
                                return MicrosoftAuth.refreshMSAccessTokens(tokenField.getText(), executor);
                            })
                            .thenComposeAsync(msAccessTokens -> {
                                status = "&fAcquiring Xbox access token&r";
                                refreshToken.set(msAccessTokens.get("refresh_token"));
                                return MicrosoftAuth.acquireXboxAccessToken(msAccessTokens.get("access_token"), executor);
                            })
                            .thenComposeAsync(xboxAccessToken -> {
                                status = "&fAcquiring Xbox XSTS token&r";
                                return MicrosoftAuth.acquireXboxXstsToken(xboxAccessToken, executor);
                            })
                            .thenComposeAsync(xboxXstsData -> {
                                status = "&fAcquiring Minecraft access token&r";
                                return MicrosoftAuth.acquireMCAccessToken(
                                        xboxXstsData.get("Token"), xboxXstsData.get("uhs"), executor
                                );
                            })
                            .thenComposeAsync(mcToken -> {
                                status = "&fFetching your Minecraft profile&r";
                                accessToken.set(mcToken);
                                return MicrosoftAuth.login(mcToken, executor);
                            })
                            .thenAccept(session -> {
                                status = null;
                                Account acc = new Account(
                                        refreshToken.get(), accessToken.get(), session.getUsername(), session.getPlayerID(), "00000000402b5328","service::user.auth.xboxlive.com::MBI_SSL"
                                );
                                for (Account account : AccountManager.accounts) {
                                    if (acc.getUsername().equals(account.getUsername())) {
                                        acc.setUnban(account.getUnban());
                                        break;
                                    }
                                }
                                AccountManager.accounts.add(acc);
                                AccountManager.save();
                                SessionManager.set(session);
                                success = true;
                            })
                            .exceptionally(error -> {
                                openButtonEnabled = false;
                                status = String.format("&c%s&r", error.getMessage());
                                cause = String.format("&c%s&r", error.getCause().getMessage());
                                task.cancel(true);
                                task = null;
                                return null;
                            });
                }
            }
        }
    }
}
