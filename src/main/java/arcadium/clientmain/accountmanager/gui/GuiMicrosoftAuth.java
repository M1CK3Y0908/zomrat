package arcadium.clientmain.accountmanager.gui;

import arcadium.clientmain.accountmanager.AccountManager;
import arcadium.clientmain.accountmanager.auth.Account;
import arcadium.clientmain.accountmanager.auth.MicrosoftAuth;
import arcadium.clientmain.accountmanager.auth.SessionManager;
import arcadium.clientmain.accountmanager.utils.Notification;
import arcadium.clientmain.accountmanager.utils.SystemUtils;
import arcadium.clientmain.accountmanager.utils.TextFormatting;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.apache.commons.lang3.RandomStringUtils;
import org.lwjgl.input.Keyboard;

import java.net.URI;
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
public class GuiMicrosoftAuth extends GuiScreen {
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

    public GuiMicrosoftAuth(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
        this.state = RandomStringUtils.randomAlphanumeric(8);
    }

    @Override
    public void initGui() {
        buttonList.clear();
        
        int windowWidth = 320;
        int windowHeight = 150;
        int windowX = (this.width - windowWidth) / 2;
        int windowY = (this.height - windowHeight) / 2;
        
        buttonList.add(openButton = new FlatButton(
                0,
                windowX + windowWidth / 2 - 75 - 2,
                windowY + windowHeight - 40,
                75,
                20,
                "Open"
        ));
        buttonList.add(cancelButton = new FlatButton(
                1,
                windowX + windowWidth / 2 + 2,
                windowY + windowHeight - 40,
                75,
                20,
                "Cancel"
        ));

        if (task == null) {
            MicrosoftAuth.CLIENT_ID = "42a60a84-599d-44b2-a7c6-b00cdef1d6a2";
            MicrosoftAuth.SCOPE = "XboxLive.signin XboxLive.offline_access";
            URI url = MicrosoftAuth.getMSAuthLink(state);
            SystemUtils.setClipboard(url != null ? url.toString() : "");
            status = "&fLogin link has been copied to the clipboard!&r";

            if (executor == null) {
                executor = Executors.newSingleThreadExecutor();
            }
            AtomicReference<String> refreshToken = new AtomicReference<>("");
            AtomicReference<String> accessToken = new AtomicReference<>("");
            task = MicrosoftAuth.acquireMSAuthCode(state, executor)
                    .thenComposeAsync(msAuthCode -> {
                        openButtonEnabled = false;
                        status = "&fAcquiring Microsoft access tokens&r";
                        return MicrosoftAuth.acquireMSAccessTokens(msAuthCode, executor);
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
                                refreshToken.get(), accessToken.get(), session.getUsername(), session.getPlayerID(), "42a60a84-599d-44b2-a7c6-b00cdef1d6a2","XboxLive.signin XboxLive.offline_access"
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
                        return null;
                    });
        }
    }

    @Override
    public void onGuiClosed() {
        if (task != null && !task.isDone()) {
            task.cancel(true);
            executor.shutdownNow();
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
        
        int windowWidth = 320;
        int windowHeight = 150;
        int windowX = (width - windowWidth) / 2;
        int windowY = (height - windowHeight) / 2;

        Gui.drawRect(0, 0, this.width, this.height, new java.awt.Color(0, 0, 0, 150).getRGB());
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new java.awt.Color(16, 16, 16, 255).getRGB());
        
        int themeColor = arcadium.clientother.module.modules.ClientTheme.getInstance().getColor(System.currentTimeMillis(), 0);
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);

        arcadium.clientvisual.font.UFontRenderer font = arcadium.Arcadium.fontManager.getFont(36);
        arcadium.clientvisual.font.UFontRenderer smallFont = arcadium.Arcadium.fontManager.getFont(20);
        font.drawString("Microsoft Authentication", windowX + 8, windowY + 12, -1);
        
        if (status != null) {
            String translatedStatus = TextFormatting.translate(status);
            float sWidth = smallFont.getStringWidth(translatedStatus);
            smallFont.drawString(
                    translatedStatus,
                    width / 2.0f - sWidth / 2.0f, windowY + windowHeight / 2.0f - 10, -1
            );
        }

        if (cause != null) {
            String causeText = TextFormatting.translate(cause);
            float cWidth = smallFont.getStringWidth(causeText);
            Gui.drawRect(
                    (int)(width / 2 - cWidth / 2 - 3), windowY + windowHeight - 65,
                    (int)(width / 2 + cWidth / 2 + 3), (int)(windowY + windowHeight - 65 + smallFont.getHeight() + 3),
                    0x64000000
            );
            smallFont.drawString(
                    causeText,
                    width / 2.0f - cWidth / 2.0f, windowY + windowHeight - 62, -1
            );
        }
        
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            actionPerformed(cancelButton);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null) {
            return;
        }

        if (button.enabled) {
            switch (button.id) {
                case 0: { // Open
                    SystemUtils.openWebLink(MicrosoftAuth.getMSAuthLink(state));
                }
                break;
                case 1: { // Cancel
                    mc.displayGuiScreen(new GuiAccountManager(previousScreen));
                }
                break;
            }
        }
    }
}
