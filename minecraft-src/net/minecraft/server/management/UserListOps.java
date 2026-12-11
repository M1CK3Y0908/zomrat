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
import net.minecraft.server.management.UserListOpsEntry;

public class UserListOps
extends UserList<GameProfile, UserListOpsEntry> {
    public UserListOps(File file) {
        super(file);
    }

    @Override
    protected UserListEntry<GameProfile> createEntry(JsonObject jsonObject) {
        return new UserListOpsEntry(jsonObject);
    }

    @Override
    public String[] getKeys() {
        String[] stringArray = new String[this.getValues().size()];
        int \u26032 = 0;
        for (UserListOpsEntry userListOpsEntry : this.getValues().values()) {
            stringArray[\u26032++] = ((GameProfile)userListOpsEntry.getValue()).getName();
        }
        return stringArray;
    }

    public boolean bypassesPlayerLimit(GameProfile gameProfile) {
        UserListOpsEntry userListOpsEntry = (UserListOpsEntry)this.getEntry(gameProfile);
        if (userListOpsEntry != null) {
            return userListOpsEntry.bypassesPlayerLimit();
        }
        return false;
    }

    @Override
    protected String getObjectKey(GameProfile gameProfile) {
        return gameProfile.getId().toString();
    }

    public GameProfile getGameProfileFromName(String string) {
        for (UserListOpsEntry userListOpsEntry : this.getValues().values()) {
            if (!string.equalsIgnoreCase(((GameProfile)userListOpsEntry.getValue()).getName())) continue;
            return (GameProfile)userListOpsEntry.getValue();
        }
        return null;
    }

    @Override
    protected /* synthetic */ String getObjectKey(Object object) {
        return this.getObjectKey((GameProfile)object);
    }
}

