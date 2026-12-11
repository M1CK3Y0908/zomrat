/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.mojang.authlib.GameProfile
 */
package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.server.management.UserListEntry;

public class UserListWhitelistEntry
extends UserListEntry<GameProfile> {
    public UserListWhitelistEntry(GameProfile gameProfile) {
        super(gameProfile);
    }

    public UserListWhitelistEntry(JsonObject jsonObject) {
        super(UserListWhitelistEntry.gameProfileFromJsonObject(jsonObject), jsonObject);
    }

    @Override
    protected void onSerialization(JsonObject jsonObject) {
        if (this.getValue() == null) {
            return;
        }
        jsonObject.addProperty("uuid", ((GameProfile)this.getValue()).getId() == null ? "" : ((GameProfile)this.getValue()).getId().toString());
        jsonObject.addProperty("name", ((GameProfile)this.getValue()).getName());
        super.onSerialization(jsonObject);
    }

    private static GameProfile gameProfileFromJsonObject(JsonObject jsonObject) {
        if (!jsonObject.has("uuid") || !jsonObject.has("name")) {
            return null;
        }
        String string = jsonObject.get("uuid").getAsString();
        try {
            UUID uUID = UUID.fromString(string);
        }
        catch (Throwable throwable) {
            return null;
        }
        return new GameProfile(uUID, jsonObject.get("name").getAsString());
    }
}

