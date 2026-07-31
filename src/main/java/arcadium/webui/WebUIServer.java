package arcadium.webui;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import arcadium.Arcadium;
import arcadium.module.Module;
import arcadium.property.Property;
import arcadium.property.properties.BooleanProperty;
import arcadium.property.properties.FloatProperty;
import arcadium.property.properties.IntProperty;
import arcadium.property.properties.ModeProperty;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.Scanner;

public class WebUIServer {
    private HttpServer server;

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(1337), 0);
            
            // API Routes
            server.createContext("/api/modules", new ModulesHandler());
            server.createContext("/api/toggle", new ToggleHandler());
            server.createContext("/api/setting", new SettingHandler());
            
            // Static File Routes
            server.createContext("/", new StaticHandler());
            
            server.setExecutor(null);
            server.start();
            System.out.println("Web UI Server started on http://localhost:1337");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
    
    private void sendCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    class ModulesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCorsHeaders(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            JsonArray modulesArray = new JsonArray();
            for (Module m : Arcadium.moduleManager.modules.values()) {
                JsonObject modJson = new JsonObject();
                modJson.addProperty("name", m.getName());
                modJson.addProperty("enabled", m.isEnabled());
                
                // Add properties
                JsonArray propsArray = new JsonArray();
                for (Property<?> p : Arcadium.propertyManager.getPropertiesFromModule(m)) {
                    JsonObject propJson = new JsonObject();
                    propJson.addProperty("name", p.getName());
                    
                    if (p instanceof BooleanProperty) {
                        propJson.addProperty("type", "boolean");
                        propJson.addProperty("value", ((BooleanProperty) p).getValue());
                    } else if (p instanceof FloatProperty) {
                        FloatProperty fp = (FloatProperty) p;
                        propJson.addProperty("type", "float");
                        propJson.addProperty("value", fp.getValue());
                        propJson.addProperty("min", fp.getMinimum());
                        propJson.addProperty("max", fp.getMaximum());
                    } else if (p instanceof IntProperty) {
                        IntProperty ip = (IntProperty) p;
                        propJson.addProperty("type", "int");
                        propJson.addProperty("value", ip.getValue());
                        propJson.addProperty("min", ip.getMinimum());
                        propJson.addProperty("max", ip.getMaximum());
                    } else if (p instanceof ModeProperty) {
                        ModeProperty mp = (ModeProperty) p;
                        propJson.addProperty("type", "mode");
                        propJson.addProperty("value", mp.getValue());
                        JsonArray modesJson = new JsonArray();
                        for (String mode : mp.getModes()) {
                            modesJson.add(new com.google.gson.JsonPrimitive(mode));
                        }
                        propJson.add("modes", modesJson);
                    }
                    propsArray.add(propJson);
                }
                modJson.add("properties", propsArray);
                
                // Very simple categorization based on package or name (as a fallback)
                String category = "Misc";
                String n = m.getName();
                if (n.contains("Aura") || n.contains("Bot") || n.contains("Reach") || n.contains("Hit") || n.contains("Clicker")) category = "Combat";
                else if (n.contains("Speed") || n.contains("Fly") || n.contains("Jump") || n.contains("Slow")) category = "Movement";
                else if (n.contains("ESP") || n.contains("Chams") || n.contains("HUD") || n.contains("Gui") || n.contains("Radar") || n.contains("Bright") || n.contains("Tracer")) category = "Render";
                else if (n.contains("Revive") || n.contains("Clip") || n.contains("Anti")) category = "Player";
                modJson.addProperty("category", category);
                
                modulesArray.add(modJson);
            }

            String response = modulesArray.toString();
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }

    class ToggleHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCorsHeaders(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())) {
                Scanner scanner = new Scanner(exchange.getRequestBody()).useDelimiter("\\A");
                String body = scanner.hasNext() ? scanner.next() : "";
                // body should be module name
                String modName = body.trim();
                
                // Must be executed on main thread if it modifies GL state, but toggle might be fine.
                // To be safe, we submit it to Minecraft's scheduled tasks if possible, but 1.8.9 doesn't have addScheduledTask in the same way.
                // Toggling modules is generally safe asynchronously unless they do GL allocation.
                for (Module m : Arcadium.moduleManager.modules.values()) {
                    if (m.getName().equalsIgnoreCase(modName)) {
                        Minecraft.getMinecraft().addScheduledTask(() -> m.toggle());
                        break;
                    }
                }
                
                String response = "{\"status\":\"ok\"}";
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    class SettingHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCorsHeaders(exchange);
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())) {
                Scanner scanner = new Scanner(exchange.getRequestBody()).useDelimiter("\\A");
                String body = scanner.hasNext() ? scanner.next() : "";
                
                // Format: ModuleName|PropertyName|Value
                String[] parts = body.split("\\|");
                if (parts.length == 3) {
                    String modName = parts[0];
                    String propName = parts[1];
                    String valueStr = parts[2];

                    for (Module m : Arcadium.moduleManager.modules.values()) {
                        if (m.getName().equalsIgnoreCase(modName)) {
                            for (Property<?> p : Arcadium.propertyManager.getPropertiesFromModule(m)) {
                                if (p.getName().equalsIgnoreCase(propName)) {
                                    if (p instanceof BooleanProperty) {
                                        ((BooleanProperty) p).setValue(Boolean.parseBoolean(valueStr));
                                    } else if (p instanceof FloatProperty) {
                                        ((FloatProperty) p).setValue(Float.parseFloat(valueStr));
                                    } else if (p instanceof IntProperty) {
                                        ((IntProperty) p).setValue(Integer.parseInt(valueStr));
                                    } else if (p instanceof ModeProperty) {
                                        ((ModeProperty) p).setValue(Integer.parseInt(valueStr));
                                    }
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
                
                String response = "{\"status\":\"ok\"}";
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/") || path.isEmpty()) {
                path = "/index.html";
            }
            
            // Read from assets
            String resourcePath = "assets/arcadium/webui" + path;
            InputStream is = WebUIServer.class.getClassLoader().getResourceAsStream(resourcePath);
            
            if (is == null) {
                // Return 404
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            // Determine content type
            String contentType = "text/plain";
            if (path.endsWith(".html")) contentType = "text/html";
            else if (path.endsWith(".css")) contentType = "text/css";
            else if (path.endsWith(".js")) contentType = "application/javascript";

            exchange.getResponseHeaders().add("Content-Type", contentType);
            exchange.sendResponseHeaders(200, 0); // 0 = chunked or unknown length, but since we use write loop we can just read fully
            
            OutputStream os = exchange.getResponseBody();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = is.read(buffer)) != -1) {
                os.write(buffer, 0, count);
            }
            os.close();
            is.close();
        }
    }
}
