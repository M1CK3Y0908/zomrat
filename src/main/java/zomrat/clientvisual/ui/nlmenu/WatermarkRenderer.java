package zomrat.clientvisual.ui.nlmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import zomrat.clientmisc.event.EventTarget;
import zomrat.clientmisc.event.impl.Render2DEvent;


/**
 * Draws the ported PrismDeck watermark as a HUD element while the Neverlose ClickGui style is active.
 */
public final class WatermarkRenderer {
    private static final int INSET = 7;
    private static final HudWatermark WATERMARK = new HudWatermark();

    @EventTarget
    public void onRender2D(Render2DEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen instanceof NeverloseMenu) return; // the menu draws its own preview
        render(false);
    }

    /** @param preview true while the ClickGui is open (shows the placeholder when no field is enabled) */
    /** True while the ported watermark is drawn (used to hide the legacy HUD watermark). */
    public static boolean active() {
        MenuSettings settings = NeverloseMenu.settings();
        return settings != null && settings.watermarkEnabled;
    }

    public static void render(boolean preview) {
        Minecraft mc = Minecraft.getMinecraft();
        MenuSettings settings = NeverloseMenu.settings();
        if (settings == null || !settings.watermarkEnabled) return;

        int guiScale = new ScaledResolution(mc).getScaleFactor();
        int width = mc.displayWidth, height = mc.displayHeight;
        WATERMARK.refresh(System.nanoTime(), settings);
        float localWidth = WATERMARK.width();
        float localHeight = WATERMARK.height();
        float scale = settings.watermarkScale;
        float availableWidth = Math.max(1, width - 2f * INSET);
        float availableHeight = Math.max(1, height - 2f * INSET);
        float travelX = Math.max(0, availableWidth - (float) Math.ceil(localWidth * scale));
        float travelY = Math.max(0, availableHeight - (float) Math.ceil(localHeight * scale));
        float x = INSET + Math.round(travelX * settings.watermarkX);
        float y = INSET + Math.round(travelY * settings.watermarkY);
        int accent = settings.watermarkColor == 0 ? settings.accent : settings.watermarkColor;

        Draw.beginFrame();
        GlStateManager.pushMatrix();
        try {
            // Minecraft's overlay projection already multiplies GUI coordinates by guiScale.
            GlStateManager.translate(x / guiScale, y / guiScale, 0);
            GlStateManager.scale(scale / guiScale, scale / guiScale, 1);
            WATERMARK.render(localWidth, localHeight, settings.watermarkOpacity, accent);
        } finally {
            GlStateManager.popMatrix();
            Draw.endFrame();
        }
    }
}
