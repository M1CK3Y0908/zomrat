package zomrat.clientlua.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class StorageAPI {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final File dataFile;
    private JsonObject jsonObject = new JsonObject();

    public StorageAPI(File dataDir, String scriptName) {
        if (!dataDir.exists()) dataDir.mkdirs();
        this.dataFile = new File(dataDir, scriptName + ".json");
        load();
    }

    public synchronized void load() {
        if (dataFile.exists()) {
            try (InputStreamReader reader = new InputStreamReader(new FileInputStream(dataFile), StandardCharsets.UTF_8)) {
                jsonObject = new JsonParser().parse(reader).getAsJsonObject();
            } catch (Exception e) {
                jsonObject = new JsonObject();
            }
        } else {
            jsonObject = new JsonObject();
        }
    }

    public synchronized void save() {
        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(dataFile), StandardCharsets.UTF_8)) {
            GSON.toJson(jsonObject, writer);
        } catch (Exception ignored) {}
    }

    public LuaTable createTable() {
        LuaTable table = new LuaTable();

        table.set("set", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 1) {
                    String k = LuaArgHelper.optString(args, 1, "");
                    LuaValue value = count >= 2 ? LuaArgHelper.getArg(args, 2) : LuaValue.NIL;

                    synchronized (StorageAPI.this) {
                        if (value == null || value.isnil()) {
                            jsonObject.remove(k);
                        } else if (value.isboolean()) {
                            jsonObject.addProperty(k, value.toboolean());
                        } else if (value.isint()) {
                            jsonObject.addProperty(k, value.toint());
                        } else if (value.isnumber()) {
                            jsonObject.addProperty(k, value.todouble());
                        } else if (value.isstring()) {
                            jsonObject.addProperty(k, value.tojstring());
                        }
                    }
                    StorageAPI.this.save();
                }
                return LuaValue.NIL;
            }
        });

        table.set("get", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 1) {
                    String k = LuaArgHelper.optString(args, 1, "");
                    LuaValue defaultVal = count >= 2 ? LuaArgHelper.getArg(args, 2) : LuaValue.NIL;

                    synchronized (StorageAPI.this) {
                        if (jsonObject.has(k)) {
                            com.google.gson.JsonElement el = jsonObject.get(k);
                            if (el.isJsonPrimitive()) {
                                com.google.gson.JsonPrimitive prim = el.getAsJsonPrimitive();
                                if (prim.isBoolean()) return LuaValue.valueOf(prim.getAsBoolean());
                                if (prim.isNumber()) return LuaValue.valueOf(prim.getAsDouble());
                                if (prim.isString()) return LuaValue.valueOf(prim.getAsString());
                            }
                        }
                    }
                    return defaultVal;
                }
                return LuaValue.NIL;
            }
        });

        table.set("save", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                StorageAPI.this.save();
                return LuaValue.NIL;
            }
        });

        table.set("reload", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                StorageAPI.this.load();
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

