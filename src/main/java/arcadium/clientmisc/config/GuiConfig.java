package arcadium.clientmisc.config;

import com.google.gson.*;
import arcadium.Arcadium;
import arcadium.clientmain.mixin.IAccessorMinecraft;
import arcadium.clientother.module.modules.GuiModule;
import arcadium.clientother.module.modules.HUD;
import net.minecraft.client.Minecraft;

import java.io.*;

public class GuiConfig {
    public static Minecraft mc = Minecraft.getMinecraft();
    public static Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public static File file = new File("./config/Arcadium/gui.arc");

    public static void init() {
        load();
    }

    public static void load() {
        try {
            if (!file.exists()) {
                save();
                return;
            }

            JsonElement parsed = new JsonParser().parse(new BufferedReader(new FileReader(file)));
            if (parsed == null || !parsed.isJsonObject()) return;
            JsonObject jsonObject = parsed.getAsJsonObject();

            HUD hud = (HUD) Arcadium.moduleManager.getModule(HUD.class);
            if (hud != null && jsonObject.has("HUD")) {
                JsonObject hudObj = jsonObject.getAsJsonObject("HUD");
                if (hudObj.has("rageBotX")) hud.rageBotX.setValue(hudObj.get("rageBotX").getAsInt());
                if (hudObj.has("rageBotY")) hud.rageBotY.setValue(hudObj.get("rageBotY").getAsInt());
                if (hudObj.has("goldX")) hud.goldX.setValue(hudObj.get("goldX").getAsInt());
                if (hudObj.has("goldY")) hud.goldY.setValue(hudObj.get("goldY").getAsInt());
                if (hudObj.has("zombiesInfoX")) hud.zombiesInfoX.setValue(hudObj.get("zombiesInfoX").getAsInt());
                if (hudObj.has("zombiesInfoY")) hud.zombiesInfoY.setValue(hudObj.get("zombiesInfoY").getAsInt());
                if (hudObj.has("targetHUDX")) hud.targetHUDX.setValue(hudObj.get("targetHUDX").getAsInt());
                if (hudObj.has("targetHUDY")) hud.targetHUDY.setValue(hudObj.get("targetHUDY").getAsInt());
                if (hudObj.has("watermarkX")) hud.watermarkX.setValue(hudObj.get("watermarkX").getAsInt());
                if (hudObj.has("watermarkY")) hud.watermarkY.setValue(hudObj.get("watermarkY").getAsInt());
            }

            if (jsonObject.has("ClickGui")) {
                JsonObject guiObj = jsonObject.getAsJsonObject("ClickGui");
                if (guiObj.has("windowX")) arcadium.clientvisual.ui.ClickGui.getInstance().setWindowX(guiObj.get("windowX").getAsInt());
                if (guiObj.has("windowY")) arcadium.clientvisual.ui.ClickGui.getInstance().setWindowY(guiObj.get("windowY").getAsInt());
            }

        } catch (Exception e) {
            ((IAccessorMinecraft) mc).getLogger().error("Error loading gui config: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            JsonObject object = new JsonObject();
            
            HUD hud = (HUD) Arcadium.moduleManager.getModule(HUD.class);
            if (hud != null) {
                JsonObject hudObj = new JsonObject();
                hudObj.addProperty("rageBotX", hud.rageBotX.getValue());
                hudObj.addProperty("rageBotY", hud.rageBotY.getValue());
                hudObj.addProperty("goldX", hud.goldX.getValue());
                hudObj.addProperty("goldY", hud.goldY.getValue());
                hudObj.addProperty("zombiesInfoX", hud.zombiesInfoX.getValue());
                hudObj.addProperty("zombiesInfoY", hud.zombiesInfoY.getValue());
                hudObj.addProperty("targetHUDX", hud.targetHUDX.getValue());
                hudObj.addProperty("targetHUDY", hud.targetHUDY.getValue());
                hudObj.addProperty("watermarkX", hud.watermarkX.getValue());
                hudObj.addProperty("watermarkY", hud.watermarkY.getValue());
                object.add("HUD", hudObj);
            }

            if (arcadium.clientvisual.ui.ClickGui.getInstance() != null) {
                JsonObject guiObj = new JsonObject();
                guiObj.addProperty("windowX", arcadium.clientvisual.ui.ClickGui.getInstance().getWindowX());
                guiObj.addProperty("windowY", arcadium.clientvisual.ui.ClickGui.getInstance().getWindowY());
                object.add("ClickGui", guiObj);
            }

            PrintWriter printWriter = new PrintWriter(new FileWriter(file));
            printWriter.println(gson.toJson(object));
            printWriter.close();
        } catch (IOException e) {
            ((IAccessorMinecraft) mc).getLogger().error("Error saving gui config: " + e.getMessage());
        }
    }
}
