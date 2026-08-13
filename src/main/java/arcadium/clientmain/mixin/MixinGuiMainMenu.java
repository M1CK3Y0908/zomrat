package arcadium.clientmain.mixin;

import net.minecraft.client.Minecraft;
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
                    announcementCache = arcadium.clientmisc.auth.WebClient.getAnnouncement();
                } catch (Exception e) {
                    announcementCache = "Failed to fetch announcement.";
                }
            }).start();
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
    }
}

