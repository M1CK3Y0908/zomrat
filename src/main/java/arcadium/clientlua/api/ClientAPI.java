package arcadium.clientlua.api;

import arcadium.Arcadium;
import arcadium.clientmain.mixin.IAccessorMinecraft;
import arcadium.clientother.module.Module;
import arcadium.clientother.property.Property;
import arcadium.clientother.util.KeyBindUtil;
import arcadium.clientother.util.SoundUtil;
import arcadium.clientother.util.text.ChatUtil;
import arcadium.clientlua.property.LuaPropertyAdapter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;

public class ClientAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("chat", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String msg = LuaArgHelper.optString(args, 1, "");
                ChatUtil.sendFormatted("&7[&cArcadium-Lua&7]&r " + msg);
                return LuaValue.NIL;
            }
        });

        table.set("sendChat", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String msg = LuaArgHelper.optString(args, 1, "");
                ChatUtil.sendMessage(msg);
                return LuaValue.NIL;
            }
        });

        table.set("playSound", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String soundName = LuaArgHelper.optString(args, 1, "");
                if (!soundName.isEmpty()) {
                    SoundUtil.playSound(soundName);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getFPS", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(Minecraft.getDebugFPS());
            }
        });

        table.set("getPing", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.getNetHandler() != null) {
                    net.minecraft.client.network.NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
                    if (info != null) return LuaValue.valueOf(info.getResponseTime());
                }
                return LuaValue.valueOf(0);
            }
        });

        table.set("getServerIP", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.getCurrentServerData() != null) {
                    return LuaValue.valueOf(mc.getCurrentServerData().serverIP);
                }
                return LuaValue.valueOf("Singleplayer");
            }
        });

        table.set("isInSingleplayer", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.isSingleplayer());
            }
        });

        table.set("getScreenWidth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ScaledResolution sr = new ScaledResolution(mc);
                return LuaValue.valueOf(sr.getScaledWidth());
            }
        });

        table.set("getScreenHeight", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ScaledResolution sr = new ScaledResolution(mc);
                return LuaValue.valueOf(sr.getScaledHeight());
            }
        });

        table.set("getScaleFactor", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ScaledResolution sr = new ScaledResolution(mc);
                return LuaValue.valueOf(sr.getScaleFactor());
            }
        });

        table.set("getClipboard", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                try {
                    return LuaValue.valueOf((String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor));
                } catch (Exception e) {
                    return LuaValue.valueOf("");
                }
            }
        });

        table.set("setClipboard", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String text = LuaArgHelper.optString(args, 1, "");
                try {
                    StringSelection sel = new StringSelection(text);
                    Toolkit.getDefaultToolkit().getSystemClipboard().setContents(sel, null);
                } catch (Exception ignored) {}
                return LuaValue.NIL;
            }
        });

        table.set("isKeyDown", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaValue keyVal = LuaArgHelper.getArg(args, 1);
                if (keyVal.isint()) {
                    return LuaValue.valueOf(Keyboard.isKeyDown(keyVal.toint()));
                } else if (keyVal.isstring()) {
                    int code = Keyboard.getKeyIndex(keyVal.tojstring().toUpperCase());
                    return LuaValue.valueOf(code != 0 && Keyboard.isKeyDown(code));
                }
                return LuaValue.FALSE;
            }
        });

        table.set("setTimerSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                double speed = LuaArgHelper.optDouble(args, 1, 1.0);
                try {
                    if (mc instanceof IAccessorMinecraft) {
                        ((IAccessorMinecraft) mc).getTimer().timerSpeed = (float) speed;
                    }
                } catch (Exception ignored) {}
                return LuaValue.NIL;
            }
        });

        table.set("resetTimerSpeed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                try {
                    if (mc instanceof IAccessorMinecraft) {
                        ((IAccessorMinecraft) mc).getTimer().timerSpeed = 1.0F;
                    }
                } catch (Exception ignored) {}
                return LuaValue.NIL;
            }
        });

        table.set("getGamma", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.gameSettings.gammaSetting);
            }
        });

        table.set("setGamma", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                mc.gameSettings.gammaSetting = LuaArgHelper.optFloat(args, 1, 1.0f);
                return LuaValue.NIL;
            }
        });

        table.set("getFOV", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.gameSettings.fovSetting);
            }
        });

        table.set("setFOV", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                mc.gameSettings.fovSetting = LuaArgHelper.optFloat(args, 1, 70.0f);
                return LuaValue.NIL;
            }
        });

        table.set("getModule", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String modName = LuaArgHelper.optString(args, 1, "");
                if (Arcadium.moduleManager != null && !modName.isEmpty()) {
                    Module mod = Arcadium.moduleManager.getModule(modName);
                    if (mod != null) {
                        LuaTable modTable = new LuaTable();
                        modTable.set("getName", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(mod.getName()); }
                        });
                        modTable.set("isEnabled", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(mod.isEnabled()); }
                        });
                        modTable.set("setEnabled", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) {
                                boolean state = LuaArgHelper.optBoolean(a, 1, true);
                                mod.setEnabled(state);
                                return LuaValue.NIL;
                            }
                        });
                        modTable.set("toggle", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) {
                                return LuaValue.valueOf(mod.toggle());
                            }
                        });
                        modTable.set("getProperty", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) {
                                String propName = LuaArgHelper.optString(a, 1, "");
                                if (Arcadium.propertyManager != null && !propName.isEmpty()) {
                                    Property<?> p = Arcadium.propertyManager.getProperty(mod, propName);
                                    if (p != null) return LuaPropertyAdapter.wrap(p);
                                }
                                return LuaValue.NIL;
                            }
                        });
                        return modTable;
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("isFriend", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                return LuaValue.valueOf(Arcadium.friendManager != null && !name.isEmpty() && Arcadium.friendManager.isFriend(name));
            }
        });

        table.set("addFriend", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Arcadium.friendManager != null && !name.isEmpty()) {
                    Arcadium.friendManager.add(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("removeFriend", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Arcadium.friendManager != null && !name.isEmpty()) {
                    Arcadium.friendManager.remove(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("isTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                return LuaValue.valueOf(Arcadium.targetManager != null && !name.isEmpty() && Arcadium.targetManager.isFriend(name));
            }
        });

        table.set("addTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Arcadium.targetManager != null && !name.isEmpty()) {
                    Arcadium.targetManager.add(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("removeTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Arcadium.targetManager != null && !name.isEmpty()) {
                    Arcadium.targetManager.remove(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("i18n", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String key = LuaArgHelper.optString(args, 1, "");
                return LuaValue.valueOf(arcadium.clientother.util.text.I18n.get(key));
            }
        });

        table.set("translate", table.get("i18n"));

        table.set("isChinese", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                arcadium.clientother.module.modules.ClientTheme theme = arcadium.clientother.module.modules.ClientTheme.getInstance();
                return LuaValue.valueOf(theme != null && theme.languageMode != null && theme.languageMode.getValue() == 1);
            }
        });

        table.set("getLanguage", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                arcadium.clientother.module.modules.ClientTheme theme = arcadium.clientother.module.modules.ClientTheme.getInstance();
                return LuaValue.valueOf(theme != null && theme.languageMode != null && theme.languageMode.getValue() == 1 ? "zh_CN" : "en_US");
            }
        });

        return table;
    }
}

