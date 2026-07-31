# Arcadium Java 客户端接入文档

为了践行“单一职责（一个 API 只做一件事）”的设计理念，服务端已深度优化：`/api/auth/login` 接口现在**只返回必要的 Token**。客户端拿到 Token 后，再通过对应的单字段接口获取其他需要的信息（如用户信息、积分、参数等）。

本文档采用 Java 11+ 原生的 `java.net.http.HttpClient` 和 Google 的 `Gson` 库进行演示。包含了客户端可能用到的**所有**细分接口。

---

## 1. 基础配置与准备工作

在您的 Java 客户端项目中引入 `Gson` 用于 JSON 解析：
```xml
<!-- Maven 依赖 -->
<dependency>
    <groupId>com.google.code.gson</groupId>
    <artifactId>gson</artifactId>
    <version>2.10.1</version>
</dependency>
```

```java
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ArcadiumAPI {
    private static final String BASE_URL = "http://127.0.0.1:3000"; // 替换为真实地址
    private static final HttpClient client = HttpClient.newHttpClient();
    private static String sessionToken = ""; // 登录后保存的 Token
    
    // 发送 GET 请求的公共方法 (携带 Token)
    private static String sendAuthGet(String endpoint) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Authorization", "Bearer " + sessionToken)
                .GET()
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }
}
```

---

## 2. 身份验证 (Authentication)

### 2.1 客户端登录
登录接口经过优化，现仅返回 `token` 凭证。登录成功后，将 Token 保存到 `sessionToken` 中供后续请求使用。

```java
public static boolean login(String username, String password, String hwid) {
    try {
        JsonObject json = new JsonObject();
        json.addProperty("username", username);
        json.addProperty("password", password);
        json.addProperty("hwid", hwid);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        JsonObject resObj = JsonParser.parseString(response.body()).getAsJsonObject();

        if (resObj.get("success").getAsBoolean()) {
            sessionToken = resObj.get("token").getAsString();
            System.out.println("登录成功！Token: " + sessionToken);
            return true;
        } else {
            System.err.println("登录失败: " + resObj.get("message").getAsString());
            return false;
        }
    } catch (Exception e) { return false; }
}
```

---

## 3. 用户信息细分获取 (User Info APIs)

客户端需要什么数据，就调用对应的细分接口。所有请求必须携带 `Authorization: Bearer <token>`。

### 3.1 细分接口列表
- 获取用户名：`GET /api/user/username`  (返回 `{"success":true, "username":"..."}`)
- 获取用户ID：`GET /api/user/id` (返回 `{"success":true, "id": 1}`)
- 获取用户权限：`GET /api/user/role` (返回 `{"success":true, "role":"User"}`)
- 获取用户积分：`GET /api/user/points` (返回 `{"success":true, "points": 100}`)
- 获取用户等级：`GET /api/user/level` (返回 `{"success":true, "level": 1}`)
- 获取游戏总时长：`GET /api/user/game_time` (返回 `{"success":true, "game_time": 0.5}`)
- 获取头像路径：`GET /api/user/avatar` (返回 `{"success":true, "avatar_path":"..."}`)
- 获取注册时间：`GET /api/user/created_at` (返回 `{"success":true, "created_at":"..."}`)
- 获取绑定邮箱：`GET /api/user/email` (返回 `{"success":true, "email":"..."}`)

### 3.2 Java 封装调用示例
这里封装了一个通用的方法，只需传入想获取的字段名即可。

```java
public static String getUserField(String field) {
    try {
        String responseBody = sendAuthGet("/api/user/" + field);
        JsonObject resObj = JsonParser.parseString(responseBody).getAsJsonObject();

        if (resObj.get("success").getAsBoolean()) {
            return resObj.get(field).getAsString();
        }
    } catch (Exception e) { e.printStackTrace(); }
    return null;
}

// 实际使用示例:
// String role = getUserField("role");
// String points = getUserField("points");
```

---

## 4. 客户端心跳保持 (Heartbeat)

保持在线状态，同时后台会自动累加您的游戏时长。建议在独立的线程中每 60 秒调用一次。

```java
public static void sendHeartbeat(String mcIgn) {
    try {
        JsonObject json = new JsonObject();
        json.addProperty("mc_ign", mcIgn); // 您在游戏内的ID (可选)

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/client/heartbeat"))
                .header("Authorization", "Bearer " + sessionToken)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();

        client.send(request, HttpResponse.BodyHandlers.discarding());
    } catch (Exception e) { e.printStackTrace(); }
}
```

---

## 5. 云端参数 (Cloud Configs)

专门供客户端保存与拉取作弊参数配置的 API 集合。

### 5.1 上传/更新参数
**URL:** `POST /api/client/configs/upload`
```java
public static boolean uploadConfig(String configName, String configContent) {
    try {
        JsonObject json = new JsonObject();
        json.addProperty("name", configName);
        json.addProperty("content", configContent); // 不能超过 100KB

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/client/configs/upload"))
                .header("Authorization", "Bearer " + sessionToken)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.toString()))
                .build();

        String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        return JsonParser.parseString(body).getAsJsonObject().get("success").getAsBoolean();
    } catch (Exception e) { return false; }
}
```

### 5.2 下载具体参数内容
**URL:** `GET /api/client/configs/download?name=参数名称`
```java
public static String downloadConfig(String configName) {
    try {
        String body = sendAuthGet("/api/client/configs/download?name=" + configName);
        JsonObject resObj = JsonParser.parseString(body).getAsJsonObject();
        
        if (resObj.get("success").getAsBoolean()) {
            return resObj.get("content").getAsString();
        }
    } catch (Exception e) { e.printStackTrace(); }
    return null;
}
```

### 5.3 获取云端参数总数量
**URL:** `GET /api/client/configs/count`
```java
public static int getConfigCount() {
    try {
        String body = sendAuthGet("/api/client/configs/count");
        JsonObject resObj = JsonParser.parseString(body).getAsJsonObject();
        if (resObj.get("success").getAsBoolean()) return resObj.get("count").getAsInt();
    } catch (Exception e) {}
    return 0;
}
```

### 5.4 获取所有参数名称列表 (供客户端菜单渲染)
**URL:** `GET /api/client/configs/names`
```java
public static java.util.List<String> getConfigNames() {
    java.util.List<String> names = new java.util.ArrayList<>();
    try {
        String body = sendAuthGet("/api/client/configs/names");
        JsonObject resObj = JsonParser.parseString(body).getAsJsonObject();
        if (resObj.get("success").getAsBoolean()) {
            resObj.getAsJsonArray("names").forEach(e -> names.add(e.getAsString()));
        }
    } catch (Exception e) {}
    return names;
}
```

### 5.5 获取参数的基础信息 (大小、上传时间等)
**URL:** `GET /api/client/configs/info?name=参数名称`
```java
public static JsonObject getConfigInfo(String configName) {
    try {
        String body = sendAuthGet("/api/client/configs/info?name=" + configName);
        JsonObject resObj = JsonParser.parseString(body).getAsJsonObject();
        if (resObj.get("success").getAsBoolean()) {
            return resObj.getAsJsonObject("info"); 
            // 包含: name, size, created_at
        }
    } catch (Exception e) {}
    return null;
}
```

### 5.6 单独获取某参数的上传时间
**URL:** `GET /api/client/configs/time?name=参数名称`
```java
public static String getConfigTime(String configName) {
    try {
        String body = sendAuthGet("/api/client/configs/time?name=" + configName);
        JsonObject resObj = JsonParser.parseString(body).getAsJsonObject();
        if (resObj.get("success").getAsBoolean()) {
            return resObj.get("time").getAsString();
        }
    } catch (Exception e) {}
    return null;
}
```

---

## 6. 公共接口 (Public APIs)
这类接口启动时可直接拉取，**不需要携带 Token**。

### 6.1 获取全局系统公告
**URL:** `GET /api/public/announcement`
```java
public static String getAnnouncement() {
    try {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/public/announcement"))
                .GET().build();
        String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        JsonObject res = JsonParser.parseString(body).getAsJsonObject();
        return res.get("success").getAsBoolean() ? res.get("announcement").getAsString() : "";
    } catch (Exception e) { return ""; }
}
```

### 6.2 获取当前服务器要求的客户端版本号
**URL:** `GET /api/public/version`
```java
public static String getRequiredVersion() {
    try {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/api/public/version"))
                .GET().build();
        String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
        JsonObject res = JsonParser.parseString(body).getAsJsonObject();
        return res.get("success").getAsBoolean() ? res.get("client_version").getAsString() : "";
    } catch (Exception e) { return ""; }
}
```
