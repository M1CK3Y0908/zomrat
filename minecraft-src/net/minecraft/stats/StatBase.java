/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.stats;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import net.minecraft.event.HoverEvent;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.stats.IStatType;
import net.minecraft.stats.ObjectiveStat;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IJsonSerializable;

public class StatBase {
    public final String statId;
    private final IChatComponent statName;
    public boolean isIndependent;
    private final IStatType type;
    private final IScoreObjectiveCriteria objectiveCriteria;
    private Class<? extends IJsonSerializable> field_150956_d;
    private static NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.US);
    public static IStatType simpleStatType = new IStatType(){

        @Override
        public String format(int n) {
            return numberFormat.format(n);
        }
    };
    private static DecimalFormat decimalFormat = new DecimalFormat("########0.00");
    public static IStatType timeStatType = new IStatType(){

        @Override
        public String format(int n) {
            double d = (double)n / 20.0;
            \u2603 = d / 60.0;
            \u2603 = \u2603 / 60.0;
            \u2603 = \u2603 / 24.0;
            \u2603 = \u2603 / 365.0;
            if (\u2603 > 0.5) {
                return decimalFormat.format(\u2603) + " y";
            }
            if (\u2603 > 0.5) {
                return decimalFormat.format(\u2603) + " d";
            }
            if (\u2603 > 0.5) {
                return decimalFormat.format(\u2603) + " h";
            }
            if (\u2603 > 0.5) {
                return decimalFormat.format(\u2603) + " m";
            }
            return d + " s";
        }
    };
    public static IStatType distanceStatType = new IStatType(){

        @Override
        public String format(int n) {
            double d = (double)n / 100.0;
            \u2603 = d / 1000.0;
            if (\u2603 > 0.5) {
                return decimalFormat.format(\u2603) + " km";
            }
            if (d > 0.5) {
                return decimalFormat.format(d) + " m";
            }
            return n + " cm";
        }
    };
    public static IStatType field_111202_k = new IStatType(){

        @Override
        public String format(int n) {
            return decimalFormat.format((double)n * 0.1);
        }
    };

    public StatBase(String string, IChatComponent iChatComponent, IStatType iStatType) {
        this.statId = string;
        this.statName = iChatComponent;
        this.type = iStatType;
        this.objectiveCriteria = new ObjectiveStat(this);
        IScoreObjectiveCriteria.INSTANCES.put(this.objectiveCriteria.getName(), this.objectiveCriteria);
    }

    public StatBase(String string, IChatComponent iChatComponent) {
        this(string, iChatComponent, simpleStatType);
    }

    public StatBase initIndependentStat() {
        this.isIndependent = true;
        return this;
    }

    public StatBase registerStat() {
        if (StatList.oneShotStats.containsKey(this.statId)) {
            throw new RuntimeException("Duplicate stat id: \"" + StatList.oneShotStats.get((Object)this.statId).statName + "\" and \"" + this.statName + "\" at id " + this.statId);
        }
        StatList.allStats.add(this);
        StatList.oneShotStats.put(this.statId, this);
        return this;
    }

    public boolean isAchievement() {
        return false;
    }

    public String format(int n) {
        return this.type.format(n);
    }

    public IChatComponent getStatName() {
        IChatComponent iChatComponent = this.statName.createCopy();
        iChatComponent.getChatStyle().setColor(EnumChatFormatting.GRAY);
        iChatComponent.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ACHIEVEMENT, new ChatComponentText(this.statId)));
        return iChatComponent;
    }

    public IChatComponent createChatComponent() {
        IChatComponent iChatComponent = this.getStatName();
        \u2603 = new ChatComponentText("[").appendSibling(iChatComponent).appendText("]");
        \u2603.setChatStyle(iChatComponent.getChatStyle());
        return \u2603;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object == null || this.getClass() != object.getClass()) {
            return false;
        }
        StatBase statBase = (StatBase)object;
        return this.statId.equals(statBase.statId);
    }

    public int hashCode() {
        return this.statId.hashCode();
    }

    public String toString() {
        return "Stat{id=" + this.statId + ", nameId=" + this.statName + ", awardLocallyOnly=" + this.isIndependent + ", formatter=" + this.type + ", objectiveCriteria=" + this.objectiveCriteria + '}';
    }

    public IScoreObjectiveCriteria getCriteria() {
        return this.objectiveCriteria;
    }

    public Class<? extends IJsonSerializable> func_150954_l() {
        return this.field_150956_d;
    }

    public StatBase func_150953_b(Class<? extends IJsonSerializable> clazz) {
        this.field_150956_d = clazz;
        return this;
    }
}

