/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util;

import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StringUtils;

public class ChatComponentScore
extends ChatComponentStyle {
    private final String name;
    private final String objective;
    private String value = "";

    public ChatComponentScore(String string, String string2) {
        this.name = string;
        this.objective = string2;
    }

    public String getName() {
        return this.name;
    }

    public String getObjective() {
        return this.objective;
    }

    public void setValue(String string) {
        this.value = string;
    }

    @Override
    public String getUnformattedTextForChat() {
        MinecraftServer minecraftServer = MinecraftServer.getServer();
        if (minecraftServer != null && minecraftServer.isAnvilFileSet() && StringUtils.isNullOrEmpty(this.value)) {
            Scoreboard scoreboard = minecraftServer.worldServerForDimension(0).getScoreboard();
            if (scoreboard.entityHasObjective(this.name, \u2603 = scoreboard.getObjective(this.objective))) {
                Score score = scoreboard.getValueFromObjective(this.name, \u2603);
                this.setValue(String.format("%d", score.getScorePoints()));
            } else {
                this.value = "";
            }
        }
        return this.value;
    }

    @Override
    public ChatComponentScore createCopy() {
        ChatComponentScore chatComponentScore = new ChatComponentScore(this.name, this.objective);
        chatComponentScore.setValue(this.value);
        chatComponentScore.setChatStyle(this.getChatStyle().createShallowCopy());
        for (IChatComponent iChatComponent : this.getSiblings()) {
            chatComponentScore.appendSibling(iChatComponent.createCopy());
        }
        return chatComponentScore;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object instanceof ChatComponentScore) {
            ChatComponentScore chatComponentScore = (ChatComponentScore)object;
            return this.name.equals(chatComponentScore.name) && this.objective.equals(chatComponentScore.objective) && super.equals(object);
        }
        return false;
    }

    @Override
    public String toString() {
        return "ScoreComponent{name='" + this.name + '\'' + "objective='" + this.objective + '\'' + ", siblings=" + this.siblings + ", style=" + this.getChatStyle() + '}';
    }

    @Override
    public /* synthetic */ IChatComponent createCopy() {
        return this.createCopy();
    }
}

