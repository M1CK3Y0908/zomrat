/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.util.concurrent.ListenableFuture
 *  com.mojang.authlib.GameProfile
 *  com.mojang.util.UUIDTypeAdapter
 */
package net.minecraft.realms;

import com.google.common.util.concurrent.ListenableFuture;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.net.Proxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.Session;
import net.minecraft.world.WorldSettings;

public class Realms {
    public static boolean isTouchScreen() {
        return Minecraft.getMinecraft().gameSettings.touchscreen;
    }

    public static Proxy getProxy() {
        return Minecraft.getMinecraft().getProxy();
    }

    public static String sessionId() {
        Session session = Minecraft.getMinecraft().getSession();
        if (session == null) {
            return null;
        }
        return session.getSessionID();
    }

    public static String userName() {
        Session session = Minecraft.getMinecraft().getSession();
        if (session == null) {
            return null;
        }
        return session.getUsername();
    }

    public static long currentTimeMillis() {
        return Minecraft.getSystemTime();
    }

    public static String getSessionId() {
        return Minecraft.getMinecraft().getSession().getSessionID();
    }

    public static String getUUID() {
        return Minecraft.getMinecraft().getSession().getPlayerID();
    }

    public static String getName() {
        return Minecraft.getMinecraft().getSession().getUsername();
    }

    public static String uuidToName(String string) {
        return Minecraft.getMinecraft().getSessionService().fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString((String)string), null), false).getName();
    }

    public static void setScreen(RealmsScreen realmsScreen) {
        Minecraft.getMinecraft().displayGuiScreen(realmsScreen.getProxy());
    }

    public static String getGameDirectoryPath() {
        return Minecraft.getMinecraft().mcDataDir.getAbsolutePath();
    }

    public static int survivalId() {
        return WorldSettings.GameType.SURVIVAL.getID();
    }

    public static int creativeId() {
        return WorldSettings.GameType.CREATIVE.getID();
    }

    public static int adventureId() {
        return WorldSettings.GameType.ADVENTURE.getID();
    }

    public static int spectatorId() {
        return WorldSettings.GameType.SPECTATOR.getID();
    }

    public static void setConnectedToRealms(boolean bl) {
        Minecraft.getMinecraft().setConnectedToRealms(bl);
    }

    public static ListenableFuture<Object> downloadResourcePack(String string, String string2) {
        ListenableFuture<Object> listenableFuture = Minecraft.getMinecraft().getResourcePackRepository().downloadResourcePack(string, string2);
        return listenableFuture;
    }

    public static void clearResourcePack() {
        Minecraft.getMinecraft().getResourcePackRepository().clearResourcePack();
    }

    public static boolean getRealmsNotificationsEnabled() {
        return Minecraft.getMinecraft().gameSettings.getOptionOrdinalValue(GameSettings.Options.REALMS_NOTIFICATIONS);
    }

    public static boolean inTitleScreen() {
        return Minecraft.getMinecraft().currentScreen != null && Minecraft.getMinecraft().currentScreen instanceof GuiMainMenu;
    }
}

