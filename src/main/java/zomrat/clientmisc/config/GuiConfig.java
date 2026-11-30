package zomrat.clientmisc.config;

import com.google.gson.*;
import zomrat.Zomrat;
import zomrat.clientmain.mixin.IAccessorMinecraft;
import zomrat.clientother.module.modules.GuiModule;
import zomrat.clientother.module.modules.HUD;
import net.minecraft.client.Minecraft;

import java.io.*;

public class GuiConfig {
    public static Minecraft mc = Minecraft.getMinecraft();
    public static Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public static File file = new File("./config/Zomrat/gui.arc");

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

            HUD hud = (HUD) Zomrat.moduleManager.getModule(HUD.class);
            if (hud != null && jsonObject.has("HUD")) {
                JsonObject hudObj = jsonObject.getAsJsonObject("HUD");
                if (hudObj.has("rageX")) hud.rageX.setValue(hudObj.get("rageX").getAsInt());
                if (hudObj.has("rageY")) hud.rageY.setValue(hudObj.get("rageY").getAsInt());
                if (hudObj.has("goldX")) hud.goldX.setValue(hudObj.get("goldX").getAsInt());
                if (hudObj.has("goldY")) hud.goldY.setValue(hudObj.get("goldY").getAsInt());
                if (hudObj.has("zombiesInfoX")) hud.zombiesInfoX.setValue(hudObj.get("zombiesInfoX").getAsInt());
                if (hudObj.has("zombiesInfoY")) hud.zombiesInfoY.setValue(hudObj.get("zombiesInfoY").getAsInt());
                if (hudObj.has("spawnTimesX")) hud.spawnTimesX.setValue(hudObj.get("spawnTimesX").getAsInt());
                if (hudObj.has("spawnTimesY")) hud.spawnTimesY.setValue(hudObj.get("spawnTimesY").getAsInt());
                if (hudObj.has("alienSpawnOrderX")) hud.alienSpawnOrderX.setValue(hudObj.get("alienSpawnOrderX").getAsInt());
                if (hudObj.has("alienSpawnOrderY")) hud.alienSpawnOrderY.setValue(hudObj.get("alienSpawnOrderY").getAsInt());
                if (hudObj.has("speedrunTimerX")) hud.speedrunTimerX.setValue(hudObj.get("speedrunTimerX").getAsInt());
                if (hudObj.has("speedrunTimerY")) hud.speedrunTimerY.setValue(hudObj.get("speedrunTimerY").getAsInt());
                if (hudObj.has("dpsX")) hud.dpsX.setValue(hudObj.get("dpsX").getAsInt());
                if (hudObj.has("dpsY")) hud.dpsY.setValue(hudObj.get("dpsY").getAsInt());
                if (hudObj.has("targetHUDX")) hud.targetHUDX.setValue(hudObj.get("targetHUDX").getAsInt());
                if (hudObj.has("targetHUDY")) hud.targetHUDY.setValue(hudObj.get("targetHUDY").getAsInt());
                if (hudObj.has("watermarkX")) hud.watermarkX.setValue(hudObj.get("watermarkX").getAsInt());
                if (hudObj.has("watermarkY")) hud.watermarkY.setValue(hudObj.get("watermarkY").getAsInt());
                if (hudObj.has("powerUpX")) hud.powerUpX.setValue(hudObj.get("powerUpX").getAsInt());
                if (hudObj.has("powerUpY")) hud.powerUpY.setValue(hudObj.get("powerUpY").getAsInt());

                if (mc != null) {
                    hud.clampAllToSafetyZone(new net.minecraft.client.gui.ScaledResolution(mc));
                }
            }

            if (jsonObject.has("ClickGui")) {
                JsonObject guiObj = jsonObject.getAsJsonObject("ClickGui");
                if (guiObj.has("windowX")) zomrat.clientvisual.ui.ClickGui.getInstance().setWindowX(guiObj.get("windowX").getAsInt());
                if (guiObj.has("windowY")) zomrat.clientvisual.ui.ClickGui.getInstance().setWindowY(guiObj.get("windowY").getAsInt());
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
            
            HUD hud = (HUD) Zomrat.moduleManager.getModule(HUD.class);
            if (hud != null) {
                JsonObject hudObj = new JsonObject();
                hudObj.addProperty("rageX", hud.rageX.getValue());
                hudObj.addProperty("rageY", hud.rageY.getValue());
                hudObj.addProperty("goldX", hud.goldX.getValue());
                hudObj.addProperty("goldY", hud.goldY.getValue());
                hudObj.addProperty("zombiesInfoX", hud.zombiesInfoX.getValue());
                hudObj.addProperty("zombiesInfoY", hud.zombiesInfoY.getValue());
                hudObj.addProperty("spawnTimesX", hud.spawnTimesX.getValue());
                hudObj.addProperty("spawnTimesY", hud.spawnTimesY.getValue());
                hudObj.addProperty("alienSpawnOrderX", hud.alienSpawnOrderX.getValue());
                hudObj.addProperty("alienSpawnOrderY", hud.alienSpawnOrderY.getValue());
                hudObj.addProperty("speedrunTimerX", hud.speedrunTimerX.getValue());
                hudObj.addProperty("speedrunTimerY", hud.speedrunTimerY.getValue());
                hudObj.addProperty("dpsX", hud.dpsX.getValue());
                hudObj.addProperty("dpsY", hud.dpsY.getValue());
                hudObj.addProperty("targetHUDX", hud.targetHUDX.getValue());
                hudObj.addProperty("targetHUDY", hud.targetHUDY.getValue());
                hudObj.addProperty("watermarkX", hud.watermarkX.getValue());
                hudObj.addProperty("watermarkY", hud.watermarkY.getValue());
                hudObj.addProperty("powerUpX", hud.powerUpX.getValue());
                hudObj.addProperty("powerUpY", hud.powerUpY.getValue());
                object.add("HUD", hudObj);
            }

            if (zomrat.clientvisual.ui.ClickGui.getInstance() != null) {
                JsonObject guiObj = new JsonObject();
                guiObj.addProperty("windowX", zomrat.clientvisual.ui.ClickGui.getInstance().getWindowX());
                guiObj.addProperty("windowY", zomrat.clientvisual.ui.ClickGui.getInstance().getWindowY());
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
