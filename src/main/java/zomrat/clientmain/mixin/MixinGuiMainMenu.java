package zomrat.clientmain.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiMainMenu.class)
public abstract class MixinGuiMainMenu extends GuiScreen {
    private static String announcementCache = null;
    private static boolean fetching = false;

    @Inject(method = "initGui", at = @At("HEAD"))
    private void onInitGui(CallbackInfo ci) {
        // Now handled by FMLLoadingPlugin Pre-launch GUI
        if (announcementCache == null && !fetching) {
            fetching = true;
            new Thread(() -> {
                try {
                    announcementCache = zomrat.clientmisc.backend.WebClient.getAnnouncement();
                } catch (Exception e) {
                    announcementCache = "Failed to fetch announcement.";
                }
            }).start();
        }
    }
    
    @Inject(method = "initGui", at = @At("RETURN"))
    private void onInitGuiReturn(CallbackInfo ci) {
        int j = this.height / 4 + 36;
        
        // 移除 Realms
        this.buttonList.removeIf(b -> {
            if (b instanceof GuiButton) {
                return ((GuiButton) b).id == 14;
            }
            return false;
        });
        
        for (Object obj : this.buttonList) {
            if (obj instanceof GuiButton) {
                GuiButton button = (GuiButton) obj;
                if (button.id == 1) {
                    button.yPosition = j;
                } else if (button.id == 2) {
                    button.yPosition = j + 24;
                } else if (button.id == 6) {
                    // Mods button
                    button.xPosition = this.width / 2 - 100;
                    button.yPosition = j + 24 * 4;
                    button.width = 200;
                } else if (button.id == 0 || button.id == 4) {
                    // Options and Quit
                    button.yPosition = j + 24 * 5;
                }
            }
        }
        
        // Account Manager (id 69)
        String accManagerText = zomrat.clientother.util.text.I18n.getForGameLanguage("Account Manager");
        this.buttonList.add(new GuiButton(69, this.width / 2 - 100, j + 24 * 2, 200, 20, accManagerText));

        // Proxy (id 70)
        String proxyText = zomrat.clientother.util.text.I18n.getForGameLanguage("Proxy");
        this.buttonList.add(new GuiButton(70, this.width / 2 - 100, j + 24 * 3, 200, 20, proxyText));
    }
    
    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void onActionPerformed(GuiButton button, CallbackInfo ci) {
        if (button.id == 69) {
            Minecraft.getMinecraft().displayGuiScreen(new zomrat.clientvisual.ui.accountmanager.gui.GuiAccountManager(this));
            ci.cancel();
        } else if (button.id == 70) {
            dev.vonrommel.org.mod.config.FisProxyConfig cfg = dev.vonrommel.org.mod.config.FisProxyConfig.getInstance();
            cfg.load();
            if (cfg.hasApiToken()) {
                Minecraft.getMinecraft().displayGuiScreen(new zomrat.clientvisual.ui.proxymanager.gui.GuiProxyManager(this));
            } else {
                Minecraft.getMinecraft().displayGuiScreen(new zomrat.clientvisual.ui.proxymanager.gui.GuiSetProxyToken(this));
            }
            ci.cancel();
        }
    }

    @Inject(method = "drawScreen", at = @At("RETURN"))
    private void onDrawScreen(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        if (announcementCache != null && !announcementCache.isEmpty()) {
            String[] lines = announcementCache.split("\n");
            int y = 5;
            for (String line : lines) {
                Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(line, 5, y, -1);
                y += Minecraft.getMinecraft().fontRendererObj.FONT_HEIGHT + 2;
            }
        }
        
        zomrat.clientvisual.ui.accountmanager.AccountManager.load();
        String un = zomrat.clientvisual.ui.accountmanager.auth.SessionManager.get().getUsername();
        String color = "&a"; // Default Green (Active)
        
        for (zomrat.clientvisual.ui.accountmanager.auth.Account acc : zomrat.clientvisual.ui.accountmanager.AccountManager.accounts) {
            if (acc.getUsername().equals(un)) {
                if (acc.getUnban() >= 0 && acc.getUnban() > System.currentTimeMillis()) {
                    color = "&c"; // Banned
                } else if (acc.getUnban() >= 0) {
                    color = "&2"; // Unbanned
                }
                break;
            }
        }
        
        String text = zomrat.clientvisual.ui.accountmanager.utils.TextFormatting.translate(
                String.format("%s%s&r", color, un)
        );
        
        int j = this.height / 4 + 36;
        int textY = j - 13;
        int textX = this.width / 2 - Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) / 2;
        Minecraft.getMinecraft().fontRendererObj.drawStringWithShadow(text, textX, textY, -1);
    }
}

