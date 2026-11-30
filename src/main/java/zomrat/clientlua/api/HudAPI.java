package zomrat.clientlua.api;

import zomrat.clientlua.LuaScript;
import zomrat.clientother.util.text.TextSanitizer;
import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HudAPI {

    public static class HudIndicator {
        private final String id;
        private final Object content; // String or LuaFunction
        private final int color;
        private final LuaScript script;
        private final String ownerScript;

        public HudIndicator(String id, Object content, int color, LuaScript script) {
            this.id = id;
            this.content = content;
            this.color = color;
            this.script = script;
            this.ownerScript = script != null ? script.getName() : "Unknown";
        }

        public String getId() { return id; }
        public int getColor() { return color; }
        public LuaScript getScript() { return script; }
        public String getOwnerScript() { return ownerScript; }

        public String getText() {
            if (script != null && !script.isEnabled()) return "";
            try {
                if (content instanceof String) {
                    return TextSanitizer.clean((String) content);
                } else if (content instanceof LuaFunction) {
                    LuaValue res = ((LuaFunction) content).call();
                    if (res != null && !res.isnil()) {
                        return TextSanitizer.clean(res.tojstring());
                    }
                }
            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
            return "";
        }
    }

    public static class CustomHudElement {
        private final String name;
        private final LuaFunction renderCallback;
        private int x;
        private int y;
        private int width;
        private int height;
        private final LuaScript script;
        private final String ownerScript;

        public CustomHudElement(String name, LuaFunction renderCallback, int x, int y, int width, int height, LuaScript script) {
            this.name = name;
            this.renderCallback = renderCallback;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.script = script;
            this.ownerScript = script != null ? script.getName() : "Unknown";
        }

        public String getName() { return name; }
        public LuaFunction getRenderCallback() { return renderCallback; }
        public int getX() { return x; }
        public void setX(int x) { this.x = x; }
        public int getY() { return y; }
        public void setY(int y) { this.y = y; }
        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public LuaScript getScript() { return script; }
        public String getOwnerScript() { return ownerScript; }

        public void render(boolean isEditMode) {
            if (script != null && !script.isEnabled()) return;
            if (renderCallback != null) {
                try {
                    renderCallback.call(LuaValue.valueOf(x), LuaValue.valueOf(y), LuaValue.valueOf(isEditMode));
                } catch (Exception ignored) {}
            }
        }
    }

    private static final List<HudIndicator> indicators = new CopyOnWriteArrayList<>();
    private static final List<CustomHudElement> customElements = new CopyOnWriteArrayList<>();

    public static List<HudIndicator> getIndicators() {
        return indicators;
    }

    public static List<CustomHudElement> getCustomElements() {
        return customElements;
    }

    public static void clearAll() {
        indicators.clear();
        customElements.clear();
    }

    public static void removeAllForScript(LuaScript script) {
        if (script == null) return;
        indicators.removeIf(ind -> ind.getScript() == script || (ind.getOwnerScript() != null && (ind.getOwnerScript().equalsIgnoreCase(script.getName()) || (script.getFile() != null && ind.getOwnerScript().equalsIgnoreCase(script.getFile().getName())))));
        customElements.removeIf(elem -> elem.getScript() == script || (elem.getOwnerScript() != null && (elem.getOwnerScript().equalsIgnoreCase(script.getName()) || (script.getFile() != null && elem.getOwnerScript().equalsIgnoreCase(script.getFile().getName())))));
    }

    public static void removeAllForScript(String scriptName) {
        if (scriptName == null) return;
        indicators.removeIf(ind -> ind.getOwnerScript() != null && ind.getOwnerScript().equalsIgnoreCase(scriptName));
        customElements.removeIf(elem -> elem.getOwnerScript() != null && elem.getOwnerScript().equalsIgnoreCase(scriptName));
    }

    public static LuaTable create(LuaScript script) {
        LuaTable table = new LuaTable();

        // One-line indicator: hud:addIndicator(text) or hud:addIndicator(id, text/func, color)
        table.set("addIndicator", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count == 1) {
                    LuaValue val = LuaArgHelper.getArg(args, 1);
                    String id = "ind_" + System.currentTimeMillis() + "_" + Math.random();
                    if (val.isstring()) {
                        indicators.add(new HudIndicator(id, val.tojstring(), -1, script));
                    } else if (val.isfunction()) {
                        indicators.add(new HudIndicator(id, (LuaFunction) val, -1, script));
                    }
                } else if (count >= 2) {
                    String id = LuaArgHelper.optString(args, 1, "ind_" + System.currentTimeMillis());
                    LuaValue val = LuaArgHelper.getArg(args, 2);
                    int color = count >= 3 ? LuaArgHelper.optInt(args, 3, -1) : -1;

                    // Replace if id already exists
                    indicators.removeIf(ind -> ind.getId().equalsIgnoreCase(id));

                    if (val.isstring()) {
                        indicators.add(new HudIndicator(id, val.tojstring(), color, script));
                    } else if (val.isfunction()) {
                        indicators.add(new HudIndicator(id, (LuaFunction) val, color, script));
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("removeIndicator", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String id = LuaArgHelper.optString(args, 1, "");
                if (!id.isEmpty()) {
                    indicators.removeIf(ind -> ind.getId().equalsIgnoreCase(id));
                }
                return LuaValue.NIL;
            }
        });

        table.set("registerElement", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 2) {
                    String name = LuaArgHelper.optString(args, 1, "Element");
                    LuaValue cbVal = LuaArgHelper.getArg(args, 2);
                    if (cbVal.isfunction()) {
                        LuaFunction callback = (LuaFunction) cbVal;
                        int defX = LuaArgHelper.optInt(args, 3, 100);
                        int defY = LuaArgHelper.optInt(args, 4, 100);
                        int width = LuaArgHelper.optInt(args, 5, 120);
                        int height = LuaArgHelper.optInt(args, 6, 40);

                        customElements.removeIf(e -> e.getName().equalsIgnoreCase(name));
                        customElements.add(new CustomHudElement(name, callback, defX, defY, width, height, script));
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("unregisterElement", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                String name = LuaArgHelper.optString(args, 1, "");
                if (!name.isEmpty()) {
                    customElements.removeIf(e -> e.getName().equalsIgnoreCase(name));
                }
                return LuaValue.NIL;
            }
        });

        table.set("registerIndicator", table.get("addIndicator"));

        table.set("getWatermark", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.Zomrat.name + " " + zomrat.Zomrat.version);
            }
        });

        table.set("isHudEnabled", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (zomrat.Zomrat.moduleManager != null) {
                    zomrat.clientother.module.Module hudMod = zomrat.Zomrat.moduleManager.getModule("HUD");
                    return LuaValue.valueOf(hudMod != null && hudMod.isEnabled());
                }
                return LuaValue.FALSE;
            }
        });

        table.set("setHudEnabled", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (zomrat.Zomrat.moduleManager != null) {
                    zomrat.clientother.module.Module hudMod = zomrat.Zomrat.moduleManager.getModule("HUD");
                    if (hudMod != null) {
                        hudMod.setEnabled(LuaArgHelper.optBoolean(args, 1, true));
                    }
                }
                return LuaValue.NIL;
            }
        });

        table.set("getArrayList", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                LuaTable list = new LuaTable();
                if (zomrat.Zomrat.moduleManager != null) {
                    int idx = 1;
                    for (zomrat.clientother.module.Module mod : zomrat.Zomrat.moduleManager.modules.values()) {
                        if (mod.isEnabled() && !mod.isHidden()) {
                            LuaTable entry = new LuaTable();
                            entry.set("name", LuaValue.valueOf(mod.getName()));
                            list.set(idx++, entry);
                        }
                    }
                }
                return list;
            }
        });

        return table;
    }
}

