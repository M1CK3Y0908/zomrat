package zomrat.clientlua.api;

import zomrat.Zomrat;
import zomrat.clientmain.mixin.IAccessorMinecraft;
import zomrat.clientother.module.Module;
import zomrat.clientother.property.Property;
import zomrat.clientother.util.KeyBindUtil;
import zomrat.clientother.util.SoundUtil;
import zomrat.clientother.util.text.ChatUtil;
import zomrat.clientlua.property.LuaPropertyAdapter;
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
                ChatUtil.sendFormatted("&7[&cZomrat-Lua&7]&r " + msg);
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

        // ---------------------------------------------------------
        // User Identity & Cloud Information (Safe Sandbox - No Token Leak)
        // ---------------------------------------------------------
        table.set("getUser", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable user = new LuaTable();
                user.set("username", LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentUsername != null ? zomrat.clientmisc.backend.WebClient.currentUsername : ""));
                user.set("uid", LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentUid));
                user.set("role", LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentRole != null ? zomrat.clientmisc.backend.WebClient.currentRole : "User"));
                user.set("group", user.get("role"));
                user.set("points", LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentPoints));
                user.set("isLoggedIn", LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.isLoggedIn));
                String avatarUrl = zomrat.clientmisc.backend.WebClient.currentUsername != null && !zomrat.clientmisc.backend.WebClient.currentUsername.isEmpty()
                        ? zomrat.clientmisc.backend.WebClient.getAvatarUrl(zomrat.clientmisc.backend.WebClient.currentUsername) : "";
                user.set("avatarUrl", LuaValue.valueOf(avatarUrl));
                return user;
            }
        });

        table.set("getUsername", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentUsername != null ? zomrat.clientmisc.backend.WebClient.currentUsername : "");
            }
        });

        table.set("getUID", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentUid);
            }
        });

        table.set("getRole", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentRole != null ? zomrat.clientmisc.backend.WebClient.currentRole : "User");
            }
        });

        table.set("getGroup", table.get("getRole"));

        table.set("getPoints", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.currentPoints);
            }
        });

        table.set("isLoggedIn", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientmisc.backend.WebClient.isLoggedIn);
            }
        });

        table.set("getAvatarUrl", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String u = LuaArgHelper.optString(args, 1, zomrat.clientmisc.backend.WebClient.currentUsername);
                return LuaValue.valueOf(u != null && !u.isEmpty() ? zomrat.clientmisc.backend.WebClient.getAvatarUrl(u) : "");
            }
        });

        // ---------------------------------------------------------
        // ClickGUI & Theme Controls
        // ---------------------------------------------------------
        table.set("openClickGui", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                mc.addScheduledTask(() -> {
                    mc.displayGuiScreen(zomrat.clientvisual.ui.ClickGui.getInstance());
                });
                return LuaValue.NIL;
            }
        });

        table.set("closeClickGui", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                mc.addScheduledTask(() -> {
                    if (mc.currentScreen instanceof zomrat.clientvisual.ui.ClickGui) {
                        mc.displayGuiScreen(null);
                    }
                });
                return LuaValue.NIL;
            }
        });

        table.set("isClickGuiOpen", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.currentScreen instanceof zomrat.clientvisual.ui.ClickGui);
            }
        });

        table.set("getThemeName", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                zomrat.clientother.module.modules.ClientTheme theme = zomrat.clientother.module.modules.ClientTheme.getInstance();
                return LuaValue.valueOf(theme != null && theme.colorMode != null ? theme.colorMode.getModeString() : "Default");
            }
        });

        table.set("getModules", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable list = new LuaTable();
                if (Zomrat.moduleManager != null) {
                    int i = 1;
                    for (Module mod : Zomrat.moduleManager.modules.values()) {
                        list.set(i++, LuaValue.valueOf(mod.getName()));
                    }
                }
                return list;
            }
        });

        table.set("getModule", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String modName = LuaArgHelper.optString(args, 1, "");
                if (Zomrat.moduleManager != null && !modName.isEmpty()) {
                    Module mod = Zomrat.moduleManager.getModule(modName);
                    if (mod != null) {
                        LuaTable modTable = new LuaTable();
                        modTable.set("getName", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(mod.getName()); }
                        });
                        modTable.set("getDescription", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(mod.getDescription()); }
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
                        modTable.set("getKey", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) { return LuaValue.valueOf(mod.getKey()); }
                        });
                        modTable.set("setKey", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) {
                                mod.setKey(LuaArgHelper.optInt(a, 1, 0));
                                return LuaValue.NIL;
                            }
                        });
                        modTable.set("getProperties", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) {
                                LuaTable propList = new LuaTable();
                                if (Zomrat.propertyManager != null) {
                                    java.util.List<Property<?>> list = Zomrat.propertyManager.properties.get(mod.getClass());
                                    if (list != null) {
                                        int idx = 1;
                                        for (Property<?> p : list) {
                                            propList.set(idx++, LuaPropertyAdapter.wrap(p));
                                        }
                                    }
                                }
                                return propList;
                            }
                        });
                        modTable.set("getProperty", new VarArgFunction() {
                            @Override public Varargs invoke(Varargs a) {
                                String propName = LuaArgHelper.optString(a, 1, "");
                                if (Zomrat.propertyManager != null && !propName.isEmpty()) {
                                    Property<?> p = Zomrat.propertyManager.getProperty(mod, propName);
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

        table.set("loadConfig", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String cfg = LuaArgHelper.optString(args, 1, "default");
                new zomrat.clientmisc.config.Config(cfg, false).load();
                return LuaValue.NIL;
            }
        });

        table.set("saveConfig", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String cfg = LuaArgHelper.optString(args, 1, "default");
                new zomrat.clientmisc.config.Config(cfg, false).save();
                return LuaValue.NIL;
            }
        });

        table.set("isFriend", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                return LuaValue.valueOf(Zomrat.friendManager != null && !name.isEmpty() && Zomrat.friendManager.isFriend(name));
            }
        });

        table.set("addFriend", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Zomrat.friendManager != null && !name.isEmpty()) {
                    Zomrat.friendManager.add(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("removeFriend", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Zomrat.friendManager != null && !name.isEmpty()) {
                    Zomrat.friendManager.remove(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("isTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                return LuaValue.valueOf(Zomrat.targetManager != null && !name.isEmpty() && Zomrat.targetManager.isFriend(name));
            }
        });

        table.set("addTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Zomrat.targetManager != null && !name.isEmpty()) {
                    Zomrat.targetManager.add(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("removeTarget", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (Zomrat.targetManager != null && !name.isEmpty()) {
                    Zomrat.targetManager.remove(name);
                }
                return LuaValue.NIL;
            }
        });

        table.set("i18n", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String key = LuaArgHelper.optString(args, 1, "");
                return LuaValue.valueOf(zomrat.clientother.util.text.I18n.get(key));
            }
        });

        table.set("translate", table.get("i18n"));

        table.set("isChinese", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                zomrat.clientother.module.modules.ClientTheme theme = zomrat.clientother.module.modules.ClientTheme.getInstance();
                return LuaValue.valueOf(theme != null && theme.languageMode != null && theme.languageMode.getValue() == 1);
            }
        });

        table.set("getLanguage", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                zomrat.clientother.module.modules.ClientTheme theme = zomrat.clientother.module.modules.ClientTheme.getInstance();
                return LuaValue.valueOf(theme != null && theme.languageMode != null && theme.languageMode.getValue() == 1 ? "zh_CN" : "en_US");
            }
        });

        // ---------------------------------------------------------
        // Client Core Managers Direct Access
        // ---------------------------------------------------------
        LuaTable managers = new LuaTable();

        // 1. Rotation Manager
        LuaTable rotMgr = new LuaTable();
        rotMgr.set("setRotation", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                float yaw = LuaArgHelper.optFloat(a, 1, 0);
                float pitch = LuaArgHelper.optFloat(a, 2, 0);
                int prio = LuaArgHelper.optInt(a, 3, 100);
                boolean force = LuaArgHelper.optBoolean(a, 4, false);
                if (Zomrat.rotationManager != null) {
                    Zomrat.rotationManager.setRotation(yaw, pitch, prio, force);
                }
                return LuaValue.NIL;
            }
        });
        managers.set("rotation", rotMgr);

        // 2. Blink Manager
        LuaTable blinkMgr = new LuaTable();
        blinkMgr.set("startBlink", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (Zomrat.blinkManager != null) {
                    Zomrat.blinkManager.setBlinkState(true, zomrat.clientmisc.enums.BlinkModules.BLINK);
                }
                return LuaValue.NIL;
            }
        });
        blinkMgr.set("releaseBlink", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (Zomrat.blinkManager != null) {
                    Zomrat.blinkManager.setBlinkState(false, zomrat.clientmisc.enums.BlinkModules.BLINK);
                }
                return LuaValue.NIL;
            }
        });
        blinkMgr.set("getBufferSize", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(Zomrat.blinkManager != null ? Zomrat.blinkManager.blinkedPackets.size() : 0);
            }
        });
        blinkMgr.set("isBlinking", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(Zomrat.blinkManager != null && Zomrat.blinkManager.blinking);
            }
        });
        managers.set("blink", blinkMgr);

        // 3. Friend Manager
        LuaTable friendMgr = new LuaTable();
        friendMgr.set("isFriend", table.get("isFriend"));
        friendMgr.set("add", table.get("addFriend"));
        friendMgr.set("remove", table.get("removeFriend"));
        managers.set("friend", friendMgr);

        // 4. Target Manager
        LuaTable targetMgr = new LuaTable();
        targetMgr.set("isTarget", table.get("isTarget"));
        targetMgr.set("add", table.get("addTarget"));
        targetMgr.set("remove", table.get("removeTarget"));
        managers.set("target", targetMgr);

        table.set("managers", managers);

        return table;
    }
}

