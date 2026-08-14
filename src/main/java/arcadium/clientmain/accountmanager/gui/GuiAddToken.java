package arcadium.clientmain.accountmanager.gui;

import arcadium.clientmain.accountmanager.AccountManager;
import arcadium.clientmain.accountmanager.auth.Account;
import arcadium.clientmain.accountmanager.auth.MicrosoftAuth;
import arcadium.clientmain.accountmanager.auth.SessionManager;
import arcadium.clientmain.accountmanager.utils.Notification;
import arcadium.clientmain.accountmanager.utils.TextFormatting;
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
        
        int windowWidth = 320;
        int windowHeight = 150;
        int windowX = (sr.getScaledWidth() - windowWidth) / 2;
        int windowY = (sr.getScaledHeight() - windowHeight) / 2;
        
        tokenField = new GuiTextField(1, mc.fontRendererObj, windowX + 20, windowY + 60, windowWidth - 40, 20);
        tokenField.setMaxStringLength(32767);
        tokenField.setFocused(true);

        buttonList.add(openButton = new FlatButton(998, windowX + windowWidth / 2 - 100, windowY + windowHeight - 40, 200, 20, "Add"));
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
        font.drawString("Add Token", windowX + 8, windowY + 12, -1);
        
        tokenField.drawTextBox();

        if (status != null) {
            float sWidth = smallFont.getStringWidth(status);
            smallFont.drawString(
                    status,
                    width / 2.0f - sWidth / 2.0f, windowY + windowHeight - 62, -1
            );
        }

        if (cause != null) {
            String causeText = TextFormatting.translate(cause);
            float cWidth = font.getStringWidth(causeText);
            Gui.drawRect(
                    (int)(width / 2 - cWidth / 2 - 3), windowY + windowHeight - 65,
                    (int)(width / 2 + cWidth / 2 + 3), (int)(windowY + windowHeight - 65 + font.getHeight() + 3),
                    0x64000000
            );
            font.drawString(
                    causeText,
                    width / 2.0f - cWidth / 2.0f, windowY + windowHeight - 62, -1
            );
        }
        
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        tokenField.textboxKeyTyped(typedChar, keyCode);
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if(task == null || task.isDone() || task.isCancelled() || task.isCompletedExceptionally()){
                mc.displayGuiScreen(previousScreen);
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
