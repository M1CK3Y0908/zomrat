package arcadium.clientvisual.ui.proxymanager.gui;

import arcadium.Arcadium;
import arcadium.clientother.module.modules.ClientTheme;
import arcadium.clientother.util.text.I18n;
import arcadium.clientvisual.font.UFontRenderer;
import arcadium.clientvisual.ui.accountmanager.gui.FlatButton;
import arcadium.clientvisual.ui.accountmanager.utils.Notification;
import dev.vonrommel.org.Client;
import dev.vonrommel.org.model.UserProfile;
import dev.vonrommel.org.mod.config.FisProxyConfig;
import dev.vonrommel.org.mod.service.FisProxyManager;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.awt.Color;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GuiSetProxyToken extends GuiScreen {
    private final GuiScreen previousScreen;
    private GuiTextField tokenField;
    private FlatButton confirmButton;
    private FlatButton cancelButton;

    private boolean saveToDisk = true;
    private String status = null;
    private boolean verifying = false;
    private ExecutorService executor = null;

    public GuiSetProxyToken(GuiScreen previousScreen) {
        this.previousScreen = previousScreen;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        int windowWidth = 360;
        int windowHeight = 180;
        int windowX = (width - windowWidth) / 2;
        int windowY = (height - windowHeight) / 2;

        tokenField = new GuiTextField(1, mc.fontRendererObj, windowX + 20, windowY + 56, windowWidth - 40, 22);
        tokenField.setMaxStringLength(32767);
        tokenField.setFocused(true);
        if (FisProxyConfig.getInstance().hasApiToken()) {
            tokenField.setText(FisProxyConfig.getInstance().getApiToken());
        }

        buttonList.clear();
        int btnW = (windowWidth - 48) / 2;
        buttonList.add(confirmButton = new FlatButton(101, windowX + 20, windowY + windowHeight - 36, btnW, 24, "Confirm"));
        buttonList.add(cancelButton = new FlatButton(102, windowX + 28 + btnW, windowY + windowHeight - 36, btnW, 24, "Cancel"));
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.previousScreen != null) {
            this.previousScreen.drawScreen(0, 0, partialTicks);
        }

        int windowWidth = 360;
        int windowHeight = 180;
        int windowX = (width - windowWidth) / 2;
        int windowY = (height - windowHeight) / 2;

        ClientTheme theme = ClientTheme.getInstance();
        int themeColor = theme != null ? theme.getColor(System.currentTimeMillis(), 0) : new Color(0, 150, 255).getRGB();

        // Dark overlay & window frame
        Gui.drawRect(0, 0, this.width, this.height, new Color(0, 0, 0, 140).getRGB());
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + windowHeight, new Color(16, 16, 16, 255).getRGB());
        Gui.drawRect(windowX, windowY, windowX + windowWidth, windowY + 4, themeColor);
        Gui.drawRect(windowX, windowY + 34, windowX + windowWidth, windowY + 35, new Color(40, 40, 40).getRGB());

        UFontRenderer fontTitle = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(22) : null;
        UFontRenderer fontSmall = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(18) : null;
        UFontRenderer fontTiny = Arcadium.fontManager != null ? Arcadium.fontManager.getFont(16) : null;

        // Header Title
        if (fontTitle != null) {
            String titleBrand = "Arcadium";
            String titleDivider = " X ";
            String titleProduct = "FisPorxy " + I18n.get("Token Settings");
            float titleY = (windowY + 4) + (30.0f - fontTitle.getHeight()) / 2.0f;
            float curX = windowX + 16;
            fontTitle.drawString(titleBrand, curX, titleY, themeColor);
            curX += fontTitle.getStringWidth(titleBrand);
            fontTitle.drawString(titleDivider, curX, titleY, new Color(150, 150, 155).getRGB());
            curX += fontTitle.getStringWidth(titleDivider);
            fontTitle.drawString(titleProduct, curX, titleY, 0xFFFFFFFF);
        }

        // Prompt / Status message
        if (fontSmall != null) {
            String prompt = (status != null && !status.isEmpty()) ? status : I18n.get("Enter FisProxy API Token below:");
            int pColor = (status != null && (status.startsWith("§c") || status.startsWith("&c") || status.contains("Error") || status.contains("Failed")))
                    ? new Color(255, 100, 100).getRGB()
                    : new Color(180, 180, 190).getRGB();
            fontSmall.drawString(prompt, windowX + 20, windowY + 40, pColor);
        }

        // Token Input
        tokenField.drawTextBox();

        // Save to local checkbox (monochrome style matching account manager)
        int checkX = windowX + 20;
        int checkY = windowY + 86;
        int boxSize = 12;

        Gui.drawRect(checkX, checkY, checkX + boxSize, checkY + boxSize, new Color(30, 30, 30, 255).getRGB());
        int borderColor = new Color(75, 75, 75).getRGB();
        Gui.drawRect(checkX, checkY, checkX + boxSize, checkY + 1, borderColor);
        Gui.drawRect(checkX, checkY + boxSize - 1, checkX + boxSize, checkY + boxSize, borderColor);
        Gui.drawRect(checkX, checkY + 1, checkX + 1, checkY + boxSize - 1, borderColor);
        Gui.drawRect(checkX + boxSize - 1, checkY, checkX + boxSize, checkY + boxSize, borderColor);

        if (saveToDisk) {
            Gui.drawRect(checkX + 2, checkY + 2, checkX + boxSize - 2, checkY + boxSize - 2, new Color(200, 200, 200, 255).getRGB());
        }

        if (fontTiny != null) {
            String saveLabel = I18n.get("Save to Local") + " (C:\\arc.yuzaki.xyz\\Porxy\\Porxy.json)";
            float labelY = checkY + (boxSize - fontTiny.getHeight()) / 2.0f;
            fontTiny.drawString(saveLabel, checkX + boxSize + 6, labelY, new Color(200, 200, 200).getRGB());
        }

        if (confirmButton != null) {
            confirmButton.enabled = !verifying;
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        int windowWidth = 360;
        int windowHeight = 180;
        int windowX = (width - windowWidth) / 2;
        int windowY = (height - windowHeight) / 2;

        int checkX = windowX + 20;
        int checkY = windowY + 86;
        if (mouseX >= checkX && mouseX <= checkX + 280 && mouseY >= checkY - 2 && mouseY <= checkY + 14) {
            saveToDisk = !saveToDisk;
        }

        tokenField.mouseClicked(mouseX, mouseY, mouseButton);
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        tokenField.textboxKeyTyped(typedChar, keyCode);
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if (!verifying) {
                mc.displayGuiScreen(previousScreen);
            }
        } else if (keyCode == Keyboard.KEY_RETURN) {
            if (confirmButton != null && confirmButton.enabled) {
                actionPerformed(confirmButton);
            }
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == null) return;

        if (button.id == 102) { // Cancel
            mc.displayGuiScreen(previousScreen);
            return;
        }

        if (verifying) return;

        if (button.id == 101) { // Confirm
            String inputToken = tokenField.getText();
            if (inputToken == null || inputToken.trim().isEmpty()) {
                status = I18n.get("Token cannot be empty.");
                return;
            }
            final String token = inputToken.trim();
            verifying = true;
            status = I18n.get("Verifying token...");

            if (executor == null) executor = Executors.newSingleThreadExecutor();

            CompletableFuture.supplyAsync(() -> {
                try {
                    Client client = new Client(token);
                    UserProfile profile = client.me();
                    return profile;
                } catch (Exception e) {
                    throw new RuntimeException(FisProxyManager.extractErrorMessage(e));
                }
            }, executor).thenAccept(profile -> {
                verifying = false;
                FisProxyConfig.getInstance().setApiToken(token);
                FisProxyConfig.getInstance().setSaveToDisk(saveToDisk);
                FisProxyConfig.getInstance().save();
                FisProxyManager.getInstance().setApiToken(token);
                mc.addScheduledTask(() -> {
                    mc.displayGuiScreen(new GuiProxyManager(previousScreen, new Notification(I18n.get("Token verified successfully!"), 3500L)));
                });
            }).exceptionally(err -> {
                verifying = false;
                String msg = err.getCause() != null ? err.getCause().getMessage() : err.getMessage();
                status = "§c" + msg;
                return null;
            });
        } else if (button.id == 102) { // Cancel
            mc.displayGuiScreen(previousScreen);
        }
    }
}
