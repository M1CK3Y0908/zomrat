package arcadium.clientlua.api;

import org.luaj.vm2.LuaFunction;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HttpAPI {
    private static final ExecutorService HTTP_EXECUTOR = Executors.newFixedThreadPool(4);

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        // http:get(url, callback) or http:get(url, headers, callback)
        table.set("get", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 1) {
                    String urlStr = LuaArgHelper.optString(args, 1, "");
                    LuaFunction callback = null;
                    LuaTable headers = null;

                    if (count >= 2) {
                        LuaValue a2 = LuaArgHelper.getArg(args, 2);
                        if (a2.isfunction()) {
                            callback = (LuaFunction) a2;
                        } else if (a2.istable() && count >= 3) {
                            headers = (LuaTable) a2;
                            LuaValue a3 = LuaArgHelper.getArg(args, 3);
                            if (a3.isfunction()) callback = (LuaFunction) a3;
                        }
                    }

                    final LuaFunction finalCallback = callback;
                    final LuaTable finalHeaders = headers;

                    HTTP_EXECUTOR.submit(() -> {
                        try {
                            URL url = new URL(urlStr);
                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                            conn.setRequestMethod("GET");
                            conn.setConnectTimeout(8000);
                            conn.setReadTimeout(8000);
                            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Arcadium/1.0");

                            if (finalHeaders != null) {
                                for (LuaValue k : finalHeaders.keys()) {
                                    conn.setRequestProperty(k.tojstring(), finalHeaders.get(k).tojstring());
                                }
                            }

                            int code = conn.getResponseCode();
                            BufferedReader br = new BufferedReader(new InputStreamReader(
                                    code >= 400 ? conn.getErrorStream() : conn.getInputStream(),
                                    StandardCharsets.UTF_8
                            ));
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = br.readLine()) != null) {
                                sb.append(line).append("\n");
                            }
                            br.close();

                            if (finalCallback != null) {
                                finalCallback.call(LuaValue.valueOf(code), LuaValue.valueOf(sb.toString().trim()), LuaValue.NIL);
                            }
                        } catch (Exception e) {
                            if (finalCallback != null) {
                                finalCallback.call(LuaValue.valueOf(-1), LuaValue.NIL, LuaValue.valueOf(e.getMessage()));
                            }
                        }
                    });
                }
                return LuaValue.NIL;
            }
        });

        // http:post(url, body, callback) or http:post(url, body, headers, callback)
        table.set("post", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int count = LuaArgHelper.getArgCount(args);
                if (count >= 2) {
                    String urlStr = LuaArgHelper.optString(args, 1, "");
                    String bodyStr = LuaArgHelper.optString(args, 2, "");
                    LuaFunction callback = null;
                    LuaTable headers = null;

                    if (count >= 3) {
                        LuaValue a3 = LuaArgHelper.getArg(args, 3);
                        if (a3.isfunction()) {
                            callback = (LuaFunction) a3;
                        } else if (a3.istable() && count >= 4) {
                            headers = (LuaTable) a3;
                            LuaValue a4 = LuaArgHelper.getArg(args, 4);
                            if (a4.isfunction()) callback = (LuaFunction) a4;
                        }
                    }

                    final LuaFunction finalCallback = callback;
                    final LuaTable finalHeaders = headers;

                    HTTP_EXECUTOR.submit(() -> {
                        try {
                            URL url = new URL(urlStr);
                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                            conn.setRequestMethod("POST");
                            conn.setDoOutput(true);
                            conn.setConnectTimeout(8000);
                            conn.setReadTimeout(8000);
                            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Arcadium/1.0");
                            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

                            if (finalHeaders != null) {
                                for (LuaValue k : finalHeaders.keys()) {
                                    conn.setRequestProperty(k.tojstring(), finalHeaders.get(k).tojstring());
                                }
                            }

                            byte[] bytes = bodyStr.getBytes(StandardCharsets.UTF_8);
                            OutputStream os = conn.getOutputStream();
                            os.write(bytes);
                            os.flush();
                            os.close();

                            int code = conn.getResponseCode();
                            BufferedReader br = new BufferedReader(new InputStreamReader(
                                    code >= 400 ? conn.getErrorStream() : conn.getInputStream(),
                                    StandardCharsets.UTF_8
                            ));
                            StringBuilder sb = new StringBuilder();
                            String line;
                            while ((line = br.readLine()) != null) {
                                sb.append(line).append("\n");
                            }
                            br.close();

                            if (finalCallback != null) {
                                finalCallback.call(LuaValue.valueOf(code), LuaValue.valueOf(sb.toString().trim()), LuaValue.NIL);
                            }
                        } catch (Exception e) {
                            if (finalCallback != null) {
                                finalCallback.call(LuaValue.valueOf(-1), LuaValue.NIL, LuaValue.valueOf(e.getMessage()));
                            }
                        }
                    });
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}

