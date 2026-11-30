package zomrat.clientlua.api;

import zomrat.Zomrat;
import zomrat.clientvisual.font.UFontRenderer;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class FontAPI {

    public static LuaTable wrapFont(UFontRenderer font) {
        if (font == null) return new LuaTable();
        LuaTable table = new LuaTable();

        table.set("drawString", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                String text = LuaArgHelper.optString(a, 1, "");
                float x = LuaArgHelper.optFloat(a, 2, 0);
                float y = LuaArgHelper.optFloat(a, 3, 0);
                int color = LuaArgHelper.optInt(a, 4, -1);
                boolean shadow = LuaArgHelper.optBoolean(a, 5, false);
                int res = font.drawString(text, x, y, color, shadow);
                return LuaValue.valueOf(res);
            }
        });

        table.set("drawStringWithShadow", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                String text = LuaArgHelper.optString(a, 1, "");
                float x = LuaArgHelper.optFloat(a, 2, 0);
                float y = LuaArgHelper.optFloat(a, 3, 0);
                int color = LuaArgHelper.optInt(a, 4, -1);
                int res = font.drawStringWithShadow(text, x, y, color);
                return LuaValue.valueOf(res);
            }
        });

        table.set("drawCenteredString", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                String text = LuaArgHelper.optString(a, 1, "");
                float x = LuaArgHelper.optFloat(a, 2, 0);
                float y = LuaArgHelper.optFloat(a, 3, 0);
                int color = LuaArgHelper.optInt(a, 4, -1);
                font.drawCenteredString(text, x, y, color);
                return LuaValue.NIL;
            }
        });

        table.set("getStringWidth", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                String text = LuaArgHelper.optString(a, 1, "");
                return LuaValue.valueOf(font.getStringWidth(text));
            }
        });

        table.set("getHeight", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                return LuaValue.valueOf(font.getHeight());
            }
        });

        return table;
    }

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("get", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int size = LuaArgHelper.optInt(a, 1, 18);
                if (Zomrat.fontManager != null) {
                    UFontRenderer f = Zomrat.fontManager.getFont(size);
                    return wrapFont(f);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getFont", table.get("get"));

        table.set("getIconFont", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                int size = LuaArgHelper.optInt(a, 1, 18);
                if (Zomrat.fontManager != null) {
                    UFontRenderer f = Zomrat.fontManager.getIconFont(size);
                    return wrapFont(f);
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}
