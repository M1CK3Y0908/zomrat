package zomrat.clientlua.property;

import zomrat.clientlua.api.LuaArgHelper;
import zomrat.clientother.property.Property;
import zomrat.clientother.property.properties.*;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class LuaPropertyAdapter {

    public static LuaTable wrap(Property<?> property) {
        LuaTable table = new LuaTable();
        table.set("name", LuaValue.valueOf(property.getName()));

        table.set("getName", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(property.getName());
            }
        });

        table.set("get", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                Object val = property.getValue();
                if (val instanceof Boolean) {
                    return LuaValue.valueOf((Boolean) val);
                } else if (val instanceof Integer) {
                    if (property instanceof ModeProperty) {
                        return LuaValue.valueOf(((ModeProperty) property).getModeString());
                    }
                    return LuaValue.valueOf((Integer) val);
                } else if (val instanceof Float) {
                    return LuaValue.valueOf((Float) val);
                } else if (val instanceof Double) {
                    return LuaValue.valueOf((Double) val);
                } else if (val instanceof float[]) {
                    float[] arr = (float[]) val;
                    LuaTable t = new LuaTable();
                    t.set("min", LuaValue.valueOf(arr[0]));
                    t.set("max", LuaValue.valueOf(arr[1]));
                    t.set(1, LuaValue.valueOf(arr[0]));
                    t.set(2, LuaValue.valueOf(arr[1]));
                    return t;
                }
                return LuaValue.NIL;
            }
        });

        table.set("set", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                LuaValue val = LuaArgHelper.getArg(args, 1);
                if (val != null && !val.isnil()) {
                    if (property instanceof BooleanProperty && val.isboolean()) {
                        ((BooleanProperty) property).setValue(val.toboolean());
                    } else if (property instanceof IntProperty && (val.isint() || val.isnumber())) {
                        ((IntProperty) property).setValue(val.toint());
                    } else if (property instanceof FloatProperty && val.isnumber()) {
                        ((FloatProperty) property).setValue((float) val.todouble());
                    } else if (property instanceof ModeProperty) {
                        if (val.isstring()) {
                            ((ModeProperty) property).parseString(val.tojstring());
                        } else if (val.isint()) {
                            ((ModeProperty) property).setValue(val.toint());
                        }
                    } else if (property instanceof ColorProperty && (val.isint() || val.isnumber())) {
                        ((ColorProperty) property).setValue(val.toint());
                    } else if (property instanceof TextProperty && val.isstring()) {
                        ((TextProperty) property).setValue(val.tojstring());
                    } else if (property instanceof BoundsProperty) {
                        if (val.istable()) {
                            float min = (float) LuaArgHelper.optDouble(val.get("min"), 1, val.get(1).optint(0));
                            float max = (float) LuaArgHelper.optDouble(val.get("max"), 1, val.get(2).optint(0));
                            ((BoundsProperty) property).setBounds(min, max);
                        } else if (LuaArgHelper.getArgCount(args) >= 2) {
                            float min = LuaArgHelper.optFloat(args, 1, 0);
                            float max = LuaArgHelper.optFloat(args, 2, 0);
                            ((BoundsProperty) property).setBounds(min, max);
                        }
                    }
                }
                return LuaValue.NIL;
            }
        });

        if (property instanceof BoundsProperty) {
            BoundsProperty bp = (BoundsProperty) property;
            table.set("getMin", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(bp.getMin()); } });
            table.set("getMax", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(bp.getMax()); } });
            table.set("getRandom", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { return LuaValue.valueOf(bp.getRandomValue()); } });
            table.set("setMin", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { bp.setMin(LuaArgHelper.optFloat(args, 1, bp.getMin())); return LuaValue.NIL; } });
            table.set("setMax", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { bp.setMax(LuaArgHelper.optFloat(args, 1, bp.getMax())); return LuaValue.NIL; } });
            table.set("setBounds", new VarArgFunction() { @Override public Varargs invoke(Varargs args) { bp.setBounds(LuaArgHelper.optFloat(args, 1, bp.getMin()), LuaArgHelper.optFloat(args, 2, bp.getMax())); return LuaValue.NIL; } });
        }

        if (property instanceof ModeProperty) {
            ModeProperty mp = (ModeProperty) property;
            table.set("getModes", new VarArgFunction() {
                @Override
                public Varargs invoke(Varargs args) {
                    LuaTable modesTable = new LuaTable();
                    String[] modes = mp.getModes();
                    for (int i = 0; i < modes.length; i++) {
                        modesTable.set(i + 1, LuaValue.valueOf(modes[i]));
                    }
                    return modesTable;
                }
            });
            table.set("next", new VarArgFunction() {
                @Override
                public Varargs invoke(Varargs args) {
                    mp.nextMode();
                    return LuaValue.valueOf(mp.getModeString());
                }
            });
            table.set("prev", new VarArgFunction() {
                @Override
                public Varargs invoke(Varargs args) {
                    mp.previousMode();
                    return LuaValue.valueOf(mp.getModeString());
                }
            });
        }

        return table;
    }
}

