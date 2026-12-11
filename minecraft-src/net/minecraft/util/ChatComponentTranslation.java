/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Iterators
 *  com.google.common.collect.Lists
 */
package net.minecraft.util;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.util.ChatComponentStyle;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslationFormatException;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;

public class ChatComponentTranslation
extends ChatComponentStyle {
    private final String key;
    private final Object[] formatArgs;
    private final Object syncLock = new Object();
    private long lastTranslationUpdateTimeInMilliseconds = -1L;
    List<IChatComponent> children = Lists.newArrayList();
    public static final Pattern stringVariablePattern = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    public ChatComponentTranslation(String string, Object ... objectArray) {
        this.key = string;
        this.formatArgs = objectArray;
        for (Object object : objectArray) {
            if (!(object instanceof IChatComponent)) continue;
            ((IChatComponent)object).getChatStyle().setParentStyle(this.getChatStyle());
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    synchronized void ensureInitialized() {
        Object object = this.syncLock;
        synchronized (object) {
            long l = StatCollector.getLastTranslationUpdateTimeInMilliseconds();
            if (l == this.lastTranslationUpdateTimeInMilliseconds) {
                return;
            }
            this.lastTranslationUpdateTimeInMilliseconds = l;
            this.children.clear();
        }
        try {
            this.initializeFromFormat(StatCollector.translateToLocal(this.key));
        }
        catch (ChatComponentTranslationFormatException chatComponentTranslationFormatException) {
            this.children.clear();
            try {
                this.initializeFromFormat(StatCollector.translateToFallback(this.key));
            }
            catch (ChatComponentTranslationFormatException chatComponentTranslationFormatException2) {
                throw chatComponentTranslationFormatException;
            }
        }
    }

    protected void initializeFromFormat(String string) {
        boolean bl = false;
        Matcher \u26032 = stringVariablePattern.matcher(string);
        int \u26033 = 0;
        int \u26034 = 0;
        try {
            while (\u26032.find(\u26034)) {
                Object object;
                int n = \u26032.start();
                \u2603 = \u26032.end();
                if (n > \u26034) {
                    object = new ChatComponentText(String.format(string.substring(\u26034, n), new Object[0]));
                    ((ChatComponentStyle)object).getChatStyle().setParentStyle(this.getChatStyle());
                    this.children.add((IChatComponent)object);
                }
                object = \u26032.group(2);
                String \u26035 = string.substring(n, \u2603);
                if ("%".equals(object) && "%%".equals(\u26035)) {
                    \u2603 = new ChatComponentText("%");
                    ((ChatComponentStyle)\u2603).getChatStyle().setParentStyle(this.getChatStyle());
                    this.children.add((IChatComponent)\u2603);
                } else if ("s".equals(object)) {
                    \u2603 = \u26032.group(1);
                    int n2 = \u2603 = \u2603 != null ? Integer.parseInt((String)\u2603) - 1 : \u26033++;
                    if (\u2603 < this.formatArgs.length) {
                        this.children.add(this.getFormatArgumentAsComponent(\u2603));
                    }
                } else {
                    throw new ChatComponentTranslationFormatException(this, "Unsupported format: '" + \u26035 + "'");
                }
                \u26034 = \u2603;
            }
            if (\u26034 < string.length()) {
                ChatComponentText \u26036 = new ChatComponentText(String.format(string.substring(\u26034), new Object[0]));
                \u26036.getChatStyle().setParentStyle(this.getChatStyle());
                this.children.add(\u26036);
            }
        }
        catch (IllegalFormatException illegalFormatException) {
            throw new ChatComponentTranslationFormatException(this, (Throwable)illegalFormatException);
        }
    }

    private IChatComponent getFormatArgumentAsComponent(int n) {
        IChatComponent \u26032;
        if (n >= this.formatArgs.length) {
            throw new ChatComponentTranslationFormatException(this, n);
        }
        Object object = this.formatArgs[n];
        if (object instanceof IChatComponent) {
            \u26032 = (IChatComponent)object;
        } else {
            \u26032 = new ChatComponentText(object == null ? "null" : object.toString());
            \u26032.getChatStyle().setParentStyle(this.getChatStyle());
        }
        return \u26032;
    }

    @Override
    public IChatComponent setChatStyle(ChatStyle chatStyle) {
        super.setChatStyle(chatStyle);
        for (Object object : this.formatArgs) {
            if (!(object instanceof IChatComponent)) continue;
            ((IChatComponent)object).getChatStyle().setParentStyle(this.getChatStyle());
        }
        if (this.lastTranslationUpdateTimeInMilliseconds > -1L) {
            for (IChatComponent iChatComponent : this.children) {
                iChatComponent.getChatStyle().setParentStyle(chatStyle);
            }
        }
        return this;
    }

    @Override
    public Iterator<IChatComponent> iterator() {
        this.ensureInitialized();
        return Iterators.concat(ChatComponentTranslation.createDeepCopyIterator(this.children), ChatComponentTranslation.createDeepCopyIterator(this.siblings));
    }

    @Override
    public String getUnformattedTextForChat() {
        this.ensureInitialized();
        StringBuilder stringBuilder = new StringBuilder();
        for (IChatComponent iChatComponent : this.children) {
            stringBuilder.append(iChatComponent.getUnformattedTextForChat());
        }
        return stringBuilder.toString();
    }

    @Override
    public ChatComponentTranslation createCopy() {
        Object[] objectArray = new Object[this.formatArgs.length];
        for (int i = 0; i < this.formatArgs.length; ++i) {
            objectArray[i] = this.formatArgs[i] instanceof IChatComponent ? ((IChatComponent)this.formatArgs[i]).createCopy() : this.formatArgs[i];
        }
        ChatComponentTranslation \u26032 = new ChatComponentTranslation(this.key, objectArray);
        \u26032.setChatStyle(this.getChatStyle().createShallowCopy());
        for (IChatComponent iChatComponent : this.getSiblings()) {
            \u26032.appendSibling(iChatComponent.createCopy());
        }
        return \u26032;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object instanceof ChatComponentTranslation) {
            ChatComponentTranslation chatComponentTranslation = (ChatComponentTranslation)object;
            return Arrays.equals(this.formatArgs, chatComponentTranslation.formatArgs) && this.key.equals(chatComponentTranslation.key) && super.equals(object);
        }
        return false;
    }

    @Override
    public int hashCode() {
        int n = super.hashCode();
        n = 31 * n + this.key.hashCode();
        n = 31 * n + Arrays.hashCode(this.formatArgs);
        return n;
    }

    @Override
    public String toString() {
        return "TranslatableComponent{key='" + this.key + '\'' + ", args=" + Arrays.toString(this.formatArgs) + ", siblings=" + this.siblings + ", style=" + this.getChatStyle() + '}';
    }

    public String getKey() {
        return this.key;
    }

    public Object[] getFormatArgs() {
        return this.formatArgs;
    }

    @Override
    public /* synthetic */ IChatComponent createCopy() {
        return this.createCopy();
    }
}

