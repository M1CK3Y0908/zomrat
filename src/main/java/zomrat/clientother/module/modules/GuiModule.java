package zomrat.clientother.module.modules;

import zomrat.clientother.module.Module;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

import java.awt.Desktop;
import java.net.URI;

public class GuiModule extends Module {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public GuiModule() {
        super("ClickGUI", false);
        setKey(Keyboard.KEY_RSHIFT);
    }

    @Override
    public void onEnabled() {
        setEnabled(false);
        if (mc.currentScreen == null) {
            if (zomrat.clientother.module.modules.ClientTheme.getInstance() != null
                    && zomrat.clientother.module.modules.ClientTheme.getInstance().isNeverloseClickGui()) {
                mc.displayGuiScreen(new zomrat.clientvisual.ui.nlmenu.NeverloseMenu());
            } else {
                mc.displayGuiScreen(new zomrat.clientvisual.ui.ClickGui());
            }
        }
    }
}
