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

