/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParseException
 *  com.google.gson.JsonParser
 *  org.apache.commons.io.FileUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.stats;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IJsonSerializable;
import net.minecraft.util.TupleIntJsonSerializable;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StatisticsFile
extends StatFileWriter {
    private static final Logger logger = LogManager.getLogger();
    private final MinecraftServer mcServer;
    private final File statsFile;
    private final Set<StatBase> field_150888_e = Sets.newHashSet();
    private int field_150885_f = -300;
    private boolean field_150886_g = false;

    public StatisticsFile(MinecraftServer minecraftServer, File file) {
        this.mcServer = minecraftServer;
        this.statsFile = file;
    }

    public void readStatFile() {
        if (this.statsFile.isFile()) {
            try {
                this.statsData.clear();
                this.statsData.putAll(this.parseJson(FileUtils.readFileToString((File)this.statsFile)));
            }
            catch (IOException iOException) {
                logger.error("Couldn't read statistics file " + this.statsFile, (Throwable)iOException);
            }
            catch (JsonParseException jsonParseException) {
                logger.error("Couldn't parse statistics file " + this.statsFile, (Throwable)jsonParseException);
            }
        }
    }

    public void saveStatFile() {
        try {
            FileUtils.writeStringToFile((File)this.statsFile, (String)StatisticsFile.dumpJson(this.statsData));
        }
        catch (IOException iOException) {
            logger.error("Couldn't save stats", (Throwable)iOException);
        }
    }

    @Override
    public void unlockAchievement(EntityPlayer entityPlayer, StatBase statBase, int n) {
        \u2603 = statBase.isAchievement() ? this.readStat(statBase) : 0;
        super.unlockAchievement(entityPlayer, statBase, n);
        this.field_150888_e.add(statBase);
        if (statBase.isAchievement() && \u2603 == 0 && n > 0) {
            this.field_150886_g = true;
            if (this.mcServer.isAnnouncingPlayerAchievements()) {
                this.mcServer.getConfigurationManager().sendChatMsg(new ChatComponentTranslation("chat.type.achievement", entityPlayer.getDisplayName(), statBase.createChatComponent()));
            }
        }
        if (statBase.isAchievement() && \u2603 > 0 && n == 0) {
            this.field_150886_g = true;
            if (this.mcServer.isAnnouncingPlayerAchievements()) {
                this.mcServer.getConfigurationManager().sendChatMsg(new ChatComponentTranslation("chat.type.achievement.taken", entityPlayer.getDisplayName(), statBase.createChatComponent()));
            }
        }
    }

    public Set<StatBase> func_150878_c() {
        HashSet hashSet = Sets.newHashSet(this.field_150888_e);
        this.field_150888_e.clear();
        this.field_150886_g = false;
        return hashSet;
    }

    public Map<StatBase, TupleIntJsonSerializable> parseJson(String string) {
        JsonElement jsonElement = new JsonParser().parse(string);
        if (!jsonElement.isJsonObject()) {
            return Maps.newHashMap();
        }
        JsonObject \u26032 = jsonElement.getAsJsonObject();
        HashMap \u26033 = Maps.newHashMap();
        for (Map.Entry entry2 : \u26032.entrySet()) {
            Map.Entry entry2;
            StatBase statBase = StatList.getOneShotStat((String)entry2.getKey());
            if (statBase != null) {
                TupleIntJsonSerializable tupleIntJsonSerializable = new TupleIntJsonSerializable();
                if (((JsonElement)entry2.getValue()).isJsonPrimitive() && ((JsonElement)entry2.getValue()).getAsJsonPrimitive().isNumber()) {
                    tupleIntJsonSerializable.setIntegerValue(((JsonElement)entry2.getValue()).getAsInt());
                } else if (((JsonElement)entry2.getValue()).isJsonObject()) {
                    JsonObject jsonObject = ((JsonElement)entry2.getValue()).getAsJsonObject();
                    if (jsonObject.has("value") && jsonObject.get("value").isJsonPrimitive() && jsonObject.get("value").getAsJsonPrimitive().isNumber()) {
                        tupleIntJsonSerializable.setIntegerValue(jsonObject.getAsJsonPrimitive("value").getAsInt());
                    }
                    if (jsonObject.has("progress") && statBase.func_150954_l() != null) {
                        try {
                            Constructor<? extends IJsonSerializable> constructor = statBase.func_150954_l().getConstructor(new Class[0]);
                            IJsonSerializable \u26034 = constructor.newInstance(new Object[0]);
                            \u26034.fromJson(jsonObject.get("progress"));
                            tupleIntJsonSerializable.setJsonSerializableValue(\u26034);
                        }
                        catch (Throwable throwable) {
                            logger.warn("Invalid statistic progress in " + this.statsFile, throwable);
                        }
                    }
                }
                \u26033.put(statBase, tupleIntJsonSerializable);
                continue;
            }
            logger.warn("Invalid statistic in " + this.statsFile + ": Don't know what " + (String)entry2.getKey() + " is");
        }
        return \u26033;
    }

    public static String dumpJson(Map<StatBase, TupleIntJsonSerializable> map) {
        JsonObject jsonObject = new JsonObject();
        for (Map.Entry<StatBase, TupleIntJsonSerializable> entry : map.entrySet()) {
            if (entry.getValue().getJsonSerializableValue() != null) {
                JsonObject jsonObject2 = new JsonObject();
                jsonObject2.addProperty("value", (Number)entry.getValue().getIntegerValue());
                try {
                    jsonObject2.add("progress", entry.getValue().getJsonSerializableValue().getSerializableElement());
                }
                catch (Throwable \u26032) {
                    logger.warn("Couldn't save statistic " + entry.getKey().getStatName() + ": error serializing progress", \u26032);
                }
                jsonObject.add(entry.getKey().statId, (JsonElement)jsonObject2);
                continue;
            }
            jsonObject.addProperty(entry.getKey().statId, (Number)entry.getValue().getIntegerValue());
        }
        return jsonObject.toString();
    }

    public void func_150877_d() {
        for (StatBase statBase : this.statsData.keySet()) {
            this.field_150888_e.add(statBase);
        }
    }

    public void func_150876_a(EntityPlayerMP entityPlayerMP2) {
        EntityPlayerMP entityPlayerMP2;
        int n = this.mcServer.getTickCounter();
        HashMap \u26032 = Maps.newHashMap();
        if (this.field_150886_g || n - this.field_150885_f > 300) {
            this.field_150885_f = n;
            for (StatBase statBase : this.func_150878_c()) {
                \u26032.put(statBase, this.readStat(statBase));
            }
        }
        entityPlayerMP2.playerNetServerHandler.sendPacket(new S37PacketStatistics(\u26032));
    }

    public void sendAchievements(EntityPlayerMP entityPlayerMP2) {
        EntityPlayerMP entityPlayerMP2;
        HashMap hashMap = Maps.newHashMap();
        for (Achievement achievement : AchievementList.achievementList) {
            if (!this.hasAchievementUnlocked(achievement)) continue;
            hashMap.put(achievement, this.readStat(achievement));
            this.field_150888_e.remove(achievement);
        }
        entityPlayerMP2.playerNetServerHandler.sendPacket(new S37PacketStatistics(hashMap));
    }

    public boolean func_150879_e() {
        return this.field_150886_g;
    }
}

