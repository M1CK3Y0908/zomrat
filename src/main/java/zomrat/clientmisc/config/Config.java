package zomrat.clientmisc.config;

import com.google.gson.*;
import zomrat.Zomrat;
import zomrat.clientmain.mixin.IAccessorMinecraft;
import zomrat.clientother.module.Module;
import zomrat.clientother.util.text.ChatUtil;
import zomrat.clientother.property.Property;
import zomrat.clientother.module.modules.HUD;
import net.minecraft.client.Minecraft;

import java.io.*;
import java.util.ArrayList;

public class Config {
    public static Minecraft mc = Minecraft.getMinecraft();
    public static Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public String name;
    public static String lastConfig;

    public Config(String name, boolean newConfig) {
        this.name = name;
        lastConfig = name;
        if (name.equals("!") || name.equals("default")) {
            this.name = "default";
        }
        if (newConfig) {
            ((IAccessorMinecraft) mc).getLogger().info(String.format("Initialized Local Config: %s", this.name));
        }
    }

    public void load() {
        try {
            String jsonString = zomrat.clientmisc.backend.WebClient.downloadConfig(this.name);
            if (jsonString == null || jsonString.isEmpty()) {
                ChatUtil.sendFormatted(String.format("%sLocal config not found (&c&o%s&r). Creating default config...&r", Zomrat.clientName, this.name));
                save();
                return;
            }

            JsonElement parsed = new JsonParser().parse(jsonString);
            if (parsed == null || !parsed.isJsonObject()) {
                ChatUtil.sendFormatted(String.format("%sInvalid config format (&c&o%s&r)&r", Zomrat.clientName, this.name));
                return;
            }

            JsonObject jsonObject = parsed.getAsJsonObject();
            for (Module module : Zomrat.moduleManager.modules.values()) {
                JsonElement moduleObj = jsonObject.get(module.getName());
                if (moduleObj != null && moduleObj.isJsonObject()) {
                    JsonObject object = moduleObj.getAsJsonObject();

                    ArrayList<Property<?>> list = Zomrat.propertyManager.properties.get(module.getClass());
                    if (list != null) {
                        for (Property<?> property : list) {
                            if (object.has(property.getName())) {
                                try {
                                    property.read(object);
                                } catch (Exception e) {
                                    ((IAccessorMinecraft) mc).getLogger().warn(String.format("Failed to load property %s for module %s", property.getName(), module.getName()));
                                }
                            }
                        }
                    }

                    if (object.has("toggled")) {
                        JsonElement toggled = object.get("toggled");
                        if (toggled != null && toggled.isJsonPrimitive()) {
                            module.setEnabled(toggled.getAsBoolean());
                        }
                    }

                    if (object.has("key")) {
                        JsonElement key = object.get("key");
                        if (key != null && key.isJsonPrimitive()) {
                            module.setKey(key.getAsInt());
                        }
                    }

                    if (object.has("hidden")) {
                        JsonElement hidden = object.get("hidden");
                        if (hidden != null && hidden.isJsonPrimitive()) {
                            module.setHidden(hidden.getAsBoolean());
                        }
                    }

                    if (object.has("hold")) {
                        JsonElement hold = object.get("hold");
                        if (hold != null && hold.isJsonPrimitive()) {
                            module.setHold(hold.getAsBoolean());
                        }
                    }
                }
            }

            // Load Lua Scripts Properties (with graceful fallback if script is missing)
            if (jsonObject.has("scripts") && jsonObject.get("scripts").isJsonObject()) {
                JsonObject scriptsObj = jsonObject.getAsJsonObject("scripts");
                for (java.util.Map.Entry<String, JsonElement> entry : scriptsObj.entrySet()) {
                    String scriptName = entry.getKey();
                    if (!entry.getValue().isJsonObject()) continue;
                    JsonObject scriptData = entry.getValue().getAsJsonObject();

                    zomrat.clientlua.LuaScript foundScript = null;
                    if (zomrat.clientlua.ScriptManager.getInstance() != null) {
                        for (zomrat.clientlua.LuaScript s : zomrat.clientlua.ScriptManager.getInstance().getScripts()) {
                            if (s.getName().equalsIgnoreCase(scriptName) || (s.getFile() != null && s.getFile().getName().equalsIgnoreCase(scriptName + ".lua"))) {
                                foundScript = s;
                                break;
                            }
                        }
                    }

                    if (foundScript != null) {
                        // Apply properties to existing script
                        for (Property<?> prop : foundScript.getProperties()) {
                            if (scriptData.has(prop.getName())) {
                                try {
                                    prop.read(scriptData);
                                } catch (Exception ignored) {}
                            }
                        }
                        if (scriptData.has("enabled")) {
                            foundScript.setEnabled(scriptData.get("enabled").getAsBoolean());
                        }
                    } else {
                        // Cache preset gracefully for when script is loaded later
                        ConfigManager.cacheScriptPreset(scriptName, scriptData);
                    }
                }
            }

            HUD hud = (HUD) Zomrat.moduleManager.getModule(HUD.class);
            if (hud != null && mc != null) {
                hud.clampAllToSafetyZone(new net.minecraft.client.gui.ScaledResolution(mc));
            }

            ChatUtil.sendFormatted(String.format("%sLocal config loaded (&a&o%s&r)&r", Zomrat.clientName, this.name));
        } catch (JsonSyntaxException e) {
            ChatUtil.sendFormatted(String.format("%sConfig has invalid JSON syntax (&c&o%s&r)&r", Zomrat.clientName, this.name));
            ((IAccessorMinecraft) mc).getLogger().error("JSON Syntax Error: " + e.getMessage());
        } catch (Exception e) {
            ((IAccessorMinecraft) mc).getLogger().error("Error loading config: " + e.getMessage());
            ChatUtil.sendFormatted(String.format("%sConfig couldn't be loaded (&c&o%s&r)&r", Zomrat.clientName, this.name));
        }
    }

    public void save() {
        try {
            JsonObject object = new JsonObject();

            // Save Modules
            for (Module module : Zomrat.moduleManager.modules.values()) {
                JsonObject moduleObject = new JsonObject();
                moduleObject.addProperty("toggled", module.isEnabled());
                moduleObject.addProperty("key", module.getKey());
                moduleObject.addProperty("hidden", module.isHidden());
                moduleObject.addProperty("hold", module.isHold());

                ArrayList<Property<?>> list = Zomrat.propertyManager.properties.get(module.getClass());
                if (list != null) {
                    for (Property<?> property : list) {
                        try {
                            property.write(moduleObject);
                        } catch (Exception e) {
                            ((IAccessorMinecraft) mc).getLogger().warn(String.format("Failed to save property %s for module %s", property.getName(), module.getName()));
                        }
                    }
                }
                object.add(module.getName(), moduleObject);
            }

            // Save Lua Scripts and their dynamic properties
            if (zomrat.clientlua.ScriptManager.getInstance() != null) {
                JsonObject scriptsObj = new JsonObject();
                for (zomrat.clientlua.LuaScript script : zomrat.clientlua.ScriptManager.getInstance().getScripts()) {
                    JsonObject scriptData = new JsonObject();
                    scriptData.addProperty("enabled", script.isEnabled());
                    for (Property<?> prop : script.getProperties()) {
                        try {
                            prop.write(scriptData);
                        } catch (Exception ignored) {}
                    }
                    scriptsObj.add(script.getName(), scriptData);
                }
                object.add("scripts", scriptsObj);
            }

            String jsonString = gson.toJson(object);
            boolean success = zomrat.clientmisc.backend.WebClient.uploadConfig(this.name, jsonString);
            
            if (success) {
                ChatUtil.sendFormatted(String.format("%sLocal config saved (&a&o%s&r)&r", Zomrat.clientName, this.name));
            } else {
                ChatUtil.sendFormatted(String.format("%sLocal config couldn't be saved (&c&o%s&r)&r", Zomrat.clientName, this.name));
            }
        } catch (Exception e) {
            ((IAccessorMinecraft) mc).getLogger().error("Error saving config: " + e.getMessage());
            ChatUtil.sendFormatted(String.format("%sConfig couldn't be saved (&c&o%s&r)&r", Zomrat.clientName, this.name));
        }
    }
}
