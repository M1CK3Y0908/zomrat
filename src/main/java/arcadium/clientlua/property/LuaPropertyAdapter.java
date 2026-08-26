package arcadium.clientlua.property;

import arcadium.clientlua.api.LuaArgHelper;
import arcadium.clientother.property.Property;
import arcadium.clientother.property.properties.*;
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
                } else if (val instanceof String) {
                    return LuaValue.valueOf((String) val);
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
                    }
                }
                return LuaValue.NIL;
            }
        });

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

