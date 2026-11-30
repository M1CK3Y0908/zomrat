package zomrat.clientvisual.ui.accountmanager;

import com.google.gson.*;
import zomrat.clientvisual.ui.accountmanager.auth.Account;
import zomrat.clientvisual.ui.accountmanager.utils.Nan0EventRegister;
import zomrat.clientvisual.ui.accountmanager.utils.SSLUtils;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;

import javax.net.ssl.SSLContext;
import java.io.*;
import java.util.ArrayList;
import java.util.Optional;

/*
 * This file is derived from https://github.com/ksyzov/AccountManager.
 * Originally licensed under the GNU LGPL.
 *
 * This modified version is licensed under the GNU GPL v3.
 */
public class AccountManager {
    private static final File accDir = new File("C:\\arc.yuzaki.xyz\\Acc");
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static final ArrayList<Account> accounts = new ArrayList<>();

    public static void init() {
        SSLContext ignored = SSLUtils.getSSLContext();
        Nan0EventRegister.register(MinecraftForge.EVENT_BUS,new Events());

        if (!accDir.exists()) {
            accDir.mkdirs();
        }
    }

    public static void load() {
        accounts.clear();
        if (!accDir.exists()) return;
        
        File[] files = accDir.listFiles((dir, name) -> name.endsWith(".arc"));
        if (files == null) return;
        
        for (File f : files) {
            try {
                JsonElement json = new JsonParser().parse(new BufferedReader(new FileReader(f)));
                if (json instanceof JsonObject) {
                    JsonObject jsonObject = json.getAsJsonObject();
                    accounts.add(new Account(
                            Optional.ofNullable(jsonObject.get("refreshToken")).map(JsonElement::getAsString).orElse(""),
                            Optional.ofNullable(jsonObject.get("accessToken")).map(JsonElement::getAsString).orElse(""),
                            Optional.ofNullable(jsonObject.get("username")).map(JsonElement::getAsString).orElse(""),
                            Optional.ofNullable(jsonObject.get("uuid")).map(JsonElement::getAsString).orElse("Offline"),
                            Optional.ofNullable(jsonObject.get("unban")).map(JsonElement::getAsLong).orElse(0L),
                            Optional.ofNullable(jsonObject.get("clientId")).map(JsonElement::getAsString).orElse(""),
                            Optional.ofNullable(jsonObject.get("scope")).map(JsonElement::getAsString).orElse("")
                    ));
                }
            } catch (Exception e) {
                System.err.println("Failed to load account file: " + f.getName());
            }
        }
    }

    public static void save() {
        if (!accDir.exists()) {
            accDir.mkdirs();
        }
        
        // Remove existing files to clear deleted accounts
        File[] files = accDir.listFiles((dir, name) -> name.endsWith(".arc"));
        if (files != null) {
            for (File f : files) {
                f.delete();
            }
        }
        
        for (Account account : accounts) {
            try {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("refreshToken", account.getRefreshToken());
                jsonObject.addProperty("accessToken", account.getAccessToken());
                jsonObject.addProperty("username", account.getUsername());
                jsonObject.addProperty("uuid", account.getUuid());
                jsonObject.addProperty("unban", account.getUnban());
                jsonObject.addProperty("clientId", account.getClientId());
                jsonObject.addProperty("scope", account.getScope());
                
                String fileName = account.getUsername() + "_" + account.getUuid() + ".arc";
                File accountFile = new File(accDir, fileName);
                
                PrintWriter printWriter = new PrintWriter(new FileWriter(accountFile));
                printWriter.println(gson.toJson(jsonObject));
                printWriter.close();
            } catch (IOException e) {
                System.err.println("Couldn't save account file for: " + account.getUsername());
            }
        }
    }
}
