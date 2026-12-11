/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.Iterators
 *  com.google.common.collect.Lists
 *  com.mojang.authlib.Agent
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.ProfileLookupCallback
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.server.management;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PreYggdrasilConverter {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final File OLD_IPBAN_FILE = new File("banned-ips.txt");
    public static final File OLD_PLAYERBAN_FILE = new File("banned-players.txt");
    public static final File OLD_OPS_FILE = new File("ops.txt");
    public static final File OLD_WHITELIST_FILE = new File("white-list.txt");

    private static void lookupNames(MinecraftServer minecraftServer, Collection<String> collection, ProfileLookupCallback profileLookupCallback) {
        String[] stringArray = (String[])Iterators.toArray((Iterator)Iterators.filter(collection.iterator(), (Predicate)new Predicate<String>(){

            public boolean apply(String string) {
                return !StringUtils.isNullOrEmpty(string);
            }

            public /* synthetic */ boolean apply(Object object) {
                return this.apply((String)object);
            }
        }), String.class);
        if (minecraftServer.isServerInOnlineMode()) {
            minecraftServer.getGameProfileRepository().findProfilesByNames(stringArray, Agent.MINECRAFT, profileLookupCallback);
        } else {
            for (String string : stringArray) {
                UUID uUID = EntityPlayer.getUUID(new GameProfile(null, string));
                GameProfile \u26032 = new GameProfile(uUID, string);
                profileLookupCallback.onProfileLookupSucceeded(\u26032);
            }
        }
    }

    public static String getStringUUIDFromName(String string) {
        if (StringUtils.isNullOrEmpty(string) || string.length() > 16) {
            return string;
        }
        final MinecraftServer minecraftServer = MinecraftServer.getServer();
        GameProfile \u26032 = minecraftServer.getPlayerProfileCache().getGameProfileForUsername(string);
        if (\u26032 != null && \u26032.getId() != null) {
            return \u26032.getId().toString();
        }
        if (minecraftServer.isSinglePlayer() || !minecraftServer.isServerInOnlineMode()) {
            return EntityPlayer.getUUID(new GameProfile(null, string)).toString();
        }
        final ArrayList \u26033 = Lists.newArrayList();
        ProfileLookupCallback \u26034 = new ProfileLookupCallback(){

            public void onProfileLookupSucceeded(GameProfile gameProfile) {
                minecraftServer.getPlayerProfileCache().addEntry(gameProfile);
                \u26033.add(gameProfile);
            }

            public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                LOGGER.warn("Could not lookup user whitelist entry for " + gameProfile.getName(), (Throwable)exception);
            }
        };
        PreYggdrasilConverter.lookupNames(minecraftServer, Lists.newArrayList((Object[])new String[]{string}), \u26034);
        if (\u26033.size() > 0 && ((GameProfile)\u26033.get(0)).getId() != null) {
            return ((GameProfile)\u26033.get(0)).getId().toString();
        }
        return "";
    }
}

