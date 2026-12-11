/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Charsets
 *  com.google.common.collect.Iterators
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.io.Files
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonDeserializationContext
 *  com.google.gson.JsonDeserializer
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonSerializationContext
 *  com.google.gson.JsonSerializer
 *  com.mojang.authlib.Agent
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.ProfileLookupCallback
 *  org.apache.commons.io.IOUtils
 */
package net.minecraft.server.management;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.IOUtils;

public class PlayerProfileCache {
    public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private final Map<String, ProfileEntry> usernameToProfileEntryMap = Maps.newHashMap();
    private final Map<UUID, ProfileEntry> uuidToProfileEntryMap = Maps.newHashMap();
    private final LinkedList<GameProfile> gameProfiles = Lists.newLinkedList();
    private final MinecraftServer mcServer;
    protected final Gson gson;
    private final File usercacheFile;
    private static final ParameterizedType TYPE = new ParameterizedType(){

        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{ProfileEntry.class};
        }

        @Override
        public Type getRawType() {
            return List.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    };

    public PlayerProfileCache(MinecraftServer minecraftServer, File file) {
        this.mcServer = minecraftServer;
        this.usercacheFile = file;
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeHierarchyAdapter(ProfileEntry.class, (Object)new Serializer());
        this.gson = gsonBuilder.create();
        this.load();
    }

    private static GameProfile getGameProfile(MinecraftServer minecraftServer, String string) {
        final GameProfile[] gameProfileArray = new GameProfile[1];
        ProfileLookupCallback \u26032 = new ProfileLookupCallback(){

            public void onProfileLookupSucceeded(GameProfile gameProfile) {
                gameProfileArray[0] = gameProfile;
            }

            public void onProfileLookupFailed(GameProfile gameProfile, Exception exception) {
                gameProfileArray[0] = null;
            }
        };
        minecraftServer.getGameProfileRepository().findProfilesByNames(new String[]{string}, Agent.MINECRAFT, \u26032);
        if (!minecraftServer.isServerInOnlineMode() && gameProfileArray[0] == null) {
            UUID uUID = EntityPlayer.getUUID(new GameProfile(null, string));
            GameProfile \u26033 = new GameProfile(uUID, string);
            \u26032.onProfileLookupSucceeded(\u26033);
        }
        return gameProfileArray[0];
    }

    public void addEntry(GameProfile gameProfile) {
        this.addEntry(gameProfile, null);
    }

    private void addEntry(GameProfile gameProfile, Date \u260322) {
        Date \u260322;
        UUID uUID = gameProfile.getId();
        if (\u260322 == null) {
            Object object = Calendar.getInstance();
            ((Calendar)object).setTime(new Date());
            ((Calendar)object).add(2, 1);
            \u260322 = ((Calendar)object).getTime();
        }
        object = gameProfile.getName().toLowerCase(Locale.ROOT);
        ProfileEntry profileEntry = new ProfileEntry(gameProfile, \u260322);
        if (this.uuidToProfileEntryMap.containsKey(uUID)) {
            \u2603 = this.uuidToProfileEntryMap.get(uUID);
            this.usernameToProfileEntryMap.remove(\u2603.getGameProfile().getName().toLowerCase(Locale.ROOT));
            this.gameProfiles.remove(gameProfile);
        }
        this.usernameToProfileEntryMap.put(gameProfile.getName().toLowerCase(Locale.ROOT), profileEntry);
        this.uuidToProfileEntryMap.put(uUID, profileEntry);
        this.gameProfiles.addFirst(gameProfile);
        this.save();
    }

    public GameProfile getGameProfileForUsername(String string) {
        string2 = string.toLowerCase(Locale.ROOT);
        ProfileEntry profileEntry = this.usernameToProfileEntryMap.get(string2);
        if (profileEntry != null && new Date().getTime() >= profileEntry.expirationDate.getTime()) {
            this.uuidToProfileEntryMap.remove(profileEntry.getGameProfile().getId());
            this.usernameToProfileEntryMap.remove(profileEntry.getGameProfile().getName().toLowerCase(Locale.ROOT));
            this.gameProfiles.remove(profileEntry.getGameProfile());
            profileEntry = null;
        }
        if (profileEntry != null) {
            GameProfile gameProfile = profileEntry.getGameProfile();
            this.gameProfiles.remove(gameProfile);
            this.gameProfiles.addFirst(gameProfile);
        } else {
            String string2;
            GameProfile \u26032 = PlayerProfileCache.getGameProfile(this.mcServer, string2);
            if (\u26032 != null) {
                this.addEntry(\u26032);
                profileEntry = this.usernameToProfileEntryMap.get(string2);
            }
        }
        this.save();
        return profileEntry == null ? null : profileEntry.getGameProfile();
    }

    public String[] getUsernames() {
        ArrayList arrayList = Lists.newArrayList(this.usernameToProfileEntryMap.keySet());
        return arrayList.toArray(new String[arrayList.size()]);
    }

    public GameProfile getProfileByUUID(UUID uUID) {
        ProfileEntry profileEntry = this.uuidToProfileEntryMap.get(uUID);
        return profileEntry == null ? null : profileEntry.getGameProfile();
    }

    private ProfileEntry getByUUID(UUID uUID) {
        ProfileEntry profileEntry = this.uuidToProfileEntryMap.get(uUID);
        if (profileEntry != null) {
            GameProfile gameProfile = profileEntry.getGameProfile();
            this.gameProfiles.remove(gameProfile);
            this.gameProfiles.addFirst(gameProfile);
        }
        return profileEntry;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    public void load() {
        BufferedReader bufferedReader = null;
        try {
            bufferedReader = Files.newReader((File)this.usercacheFile, (Charset)Charsets.UTF_8);
            List list = (List)this.gson.fromJson((Reader)bufferedReader, (Type)TYPE);
            this.usernameToProfileEntryMap.clear();
            this.uuidToProfileEntryMap.clear();
            this.gameProfiles.clear();
            for (ProfileEntry profileEntry : Lists.reverse((List)list)) {
                if (profileEntry == null) continue;
                this.addEntry(profileEntry.getGameProfile(), profileEntry.getExpirationDate());
            }
        }
        catch (FileNotFoundException fileNotFoundException) {
            IOUtils.closeQuietly((Reader)bufferedReader);
        }
        catch (JsonParseException jsonParseException) {
            IOUtils.closeQuietly((Reader)bufferedReader);
            {
                catch (Throwable throwable) {
                    IOUtils.closeQuietly(bufferedReader);
                    throw throwable;
                }
            }
        }
        IOUtils.closeQuietly((Reader)bufferedReader);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     */
    public void save() {
        String string = this.gson.toJson(this.getEntriesWithLimit(1000));
        BufferedWriter \u26032 = null;
        try {
            \u26032 = Files.newWriter((File)this.usercacheFile, (Charset)Charsets.UTF_8);
            \u26032.write(string);
        }
        catch (FileNotFoundException \u26033) {
            IOUtils.closeQuietly((Writer)\u26032);
            return;
        }
        catch (IOException \u26034) {
            IOUtils.closeQuietly((Writer)\u26032);
            return;
            {
                catch (Throwable throwable) {
                    IOUtils.closeQuietly(\u26032);
                    throw throwable;
                }
            }
        }
        IOUtils.closeQuietly((Writer)\u26032);
    }

    private List<ProfileEntry> getEntriesWithLimit(int n) {
        ArrayList arrayList = Lists.newArrayList();
        \u2603 = Lists.newArrayList((Iterator)Iterators.limit(this.gameProfiles.iterator(), (int)n));
        for (GameProfile gameProfile : \u2603) {
            ProfileEntry profileEntry = this.getByUUID(gameProfile.getId());
            if (profileEntry == null) continue;
            arrayList.add(profileEntry);
        }
        return arrayList;
    }

    class ProfileEntry {
        private final GameProfile gameProfile;
        private final Date expirationDate;

        private ProfileEntry(GameProfile gameProfile, Date date) {
            this.gameProfile = gameProfile;
            this.expirationDate = date;
        }

        public GameProfile getGameProfile() {
            return this.gameProfile;
        }

        public Date getExpirationDate() {
            return this.expirationDate;
        }
    }

    class Serializer
    implements JsonDeserializer<ProfileEntry>,
    JsonSerializer<ProfileEntry> {
        private Serializer() {
        }

        public JsonElement serialize(ProfileEntry profileEntry, Type type, JsonSerializationContext jsonSerializationContext) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("name", profileEntry.getGameProfile().getName());
            UUID \u26032 = profileEntry.getGameProfile().getId();
            jsonObject.addProperty("uuid", \u26032 == null ? "" : \u26032.toString());
            jsonObject.addProperty("expiresOn", dateFormat.format(profileEntry.getExpirationDate()));
            return jsonObject;
        }

        public ProfileEntry deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (jsonElement.isJsonObject()) {
                JsonObject jsonObject = jsonElement.getAsJsonObject();
                JsonElement \u26032 = jsonObject.get("name");
                JsonElement \u26033 = jsonObject.get("uuid");
                JsonElement \u26034 = jsonObject.get("expiresOn");
                if (\u26032 == null || \u26033 == null) {
                    return null;
                }
                String \u26035 = \u26033.getAsString();
                String \u26036 = \u26032.getAsString();
                Date \u26037 = null;
                if (\u26034 != null) {
                    try {
                        \u26037 = dateFormat.parse(\u26034.getAsString());
                    }
                    catch (ParseException parseException) {
                        \u26037 = null;
                    }
                }
                if (\u26036 == null || \u26035 == null) {
                    return null;
                }
                try {
                    UUID uUID = UUID.fromString(\u26035);
                }
                catch (Throwable throwable) {
                    return null;
                }
                ProfileEntry profileEntry = new ProfileEntry(new GameProfile(uUID, \u26036), \u26037);
                return profileEntry;
            }
            return null;
        }

        public /* synthetic */ JsonElement serialize(Object object, Type type, JsonSerializationContext jsonSerializationContext) {
            return this.serialize((ProfileEntry)object, type, jsonSerializationContext);
        }

        public /* synthetic */ Object deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            return this.deserialize(jsonElement, type, jsonDeserializationContext);
        }
    }
}

