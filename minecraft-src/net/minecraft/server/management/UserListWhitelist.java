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
import java.io.File;
import net.minecraft.server.management.UserList;
import net.minecraft.server.management.UserListEntry;
import net.minecraft.server.management.UserListWhitelistEntry;

public class UserListWhitelist
extends UserList<GameProfile, UserListWhitelistEntry> {
    public UserListWhitelist(File file) {
        super(file);
    }

    @Override
    protected UserListEntry<GameProfile> createEntry(JsonObject jsonObject) {
        return new UserListWhitelistEntry(jsonObject);
    }

    @Override
    public String[] getKeys() {
        String[] stringArray = new String[this.getValues().size()];
        int \u26032 = 0;
        for (UserListWhitelistEntry userListWhitelistEntry : this.getValues().values()) {
            stringArray[\u26032++] = ((GameProfile)userListWhitelistEntry.getValue()).getName();
        }
        return stringArray;
    }

    @Override
    protected String getObjectKey(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }

    public GameProfile getBannedProfile(String string) {
        for (UserListWhitelistEntry userListWhitelistEntry : this.getValues().values()) {
            if (!string.equalsIgnoreCase(((GameProfile)userListWhitelistEntry.getValue()).getName())) continue;
            return (GameProfile)userListWhitelistEntry.getValue();
        }
        return null;
    }

    @Override
    protected /* synthetic */ String getObjectKey(Object object) {
        return this.getObjectKey((GameProfile)object);
    }
}

