/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Splitter
 *  com.google.common.collect.Iterables
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.nbt;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.Stack;
import java.util.regex.Pattern;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class JsonToNBT {
    private static final Logger logger = LogManager.getLogger();
    private static final Pattern field_179273_b = Pattern.compile("\\[[-+\\d|,\\s]+\\]");

    public static NBTTagCompound getTagFromJson(String string) throws NBTException {
        if (!(string = string.trim()).startsWith("{")) {
            throw new NBTException("Invalid tag encountered, expected '{' as first char.");
        }
        if (JsonToNBT.func_150310_b(string) != 1) {
            throw new NBTException("Encountered multiple top tags, only one expected");
        }
        return (NBTTagCompound)JsonToNBT.func_150316_a("tag", string).parse();
    }

    static int func_150310_b(String string2) throws NBTException {
        String string2;
        int n = 0;
        boolean \u26032 = false;
        Stack<Character> \u26033 = new Stack<Character>();
        for (\u2603 = 0; \u2603 < string2.length(); ++\u2603) {
            char c = string2.charAt(\u2603);
            if (c == '\"') {
                if (JsonToNBT.func_179271_b(string2, \u2603)) {
                    if (\u26032) continue;
                    throw new NBTException("Illegal use of \\\": " + string2);
                }
                \u26032 = !\u26032;
                continue;
            }
            if (\u26032) continue;
            if (c == '{' || c == '[') {
                if (\u26033.isEmpty()) {
                    ++n;
                }
                \u26033.push(Character.valueOf(c));
                continue;
            }
            if (c == '}' && (\u26033.isEmpty() || ((Character)\u26033.pop()).charValue() != '{')) {
                throw new NBTException("Unbalanced curly brackets {}: " + string2);
            }
            if (c != ']' || !\u26033.isEmpty() && ((Character)\u26033.pop()).charValue() == '[') continue;
            throw new NBTException("Unbalanced square brackets []: " + string2);
        }
        if (\u26032) {
            throw new NBTException("Unbalanced quotation: " + string2);
        }
        if (!\u26033.isEmpty()) {
            throw new NBTException("Unbalanced brackets: " + string2);
        }
        if (n == 0 && !string2.isEmpty()) {
            n = 1;
        }
        return n;
    }

    static Any func_179272_a(String ... stringArray) throws NBTException {
        return JsonToNBT.func_150316_a(stringArray[0], stringArray[1]);
    }

    static Any func_150316_a(String string, String string22) throws NBTException {
        String string22;
        if ((string22 = string22.trim()).startsWith("{")) {
            string22 = string22.substring(1, string22.length() - 1);
            Compound compound = new Compound(string);
            while (string22.length() > 0) {
                char \u26032;
                String string3 = JsonToNBT.func_150314_a(string22, true);
                if (string3.length() > 0) {
                    \u26032 = '\u0000';
                    compound.field_150491_b.add(JsonToNBT.func_179270_a(string3, \u26032 != '\u0000'));
                }
                if (string22.length() < string3.length() + 1) break;
                \u26032 = string22.charAt(string3.length());
                if (\u26032 != ',' && \u26032 != '{' && \u26032 != '}' && \u26032 != '[' && \u26032 != ']') {
                    throw new NBTException("Unexpected token '" + \u26032 + "' at: " + string22.substring(string3.length()));
                }
                string22 = string22.substring(string3.length() + 1);
            }
            return compound;
        }
        if (string22.startsWith("[") && !field_179273_b.matcher(string22).matches()) {
            string22 = string22.substring(1, string22.length() - 1);
            List list = new List(string);
            while (string22.length() > 0) {
                char \u26033;
                String string4 = JsonToNBT.func_150314_a(string22, false);
                if (string4.length() > 0) {
                    \u26033 = '\u0001';
                    list.field_150492_b.add(JsonToNBT.func_179270_a(string4, \u26033 != '\u0000'));
                }
                if (string22.length() < string4.length() + 1) break;
                \u26033 = string22.charAt(string4.length());
                if (\u26033 != ',' && \u26033 != '{' && \u26033 != '}' && \u26033 != '[' && \u26033 != ']') {
                    throw new NBTException("Unexpected token '" + \u26033 + "' at: " + string22.substring(string4.length()));
                }
                string22 = string22.substring(string4.length() + 1);
            }
            return list;
        }
        return new Primitive(string, string22);
    }

    private static Any func_179270_a(String string, boolean bl) throws NBTException {
        String string2 = JsonToNBT.func_150313_b(string, bl);
        \u2603 = JsonToNBT.func_150311_c(string, bl);
        return JsonToNBT.func_179272_a(string2, \u2603);
    }

    private static String func_150314_a(String string, boolean bl) throws NBTException {
        int n = JsonToNBT.func_150312_a(string, ':');
        \u2603 = JsonToNBT.func_150312_a(string, ',');
        if (bl) {
            if (n == -1) {
                throw new NBTException("Unable to locate name/value separator for string: " + string);
            }
            if (\u2603 != -1 && \u2603 < n) {
                throw new NBTException("Name error at: " + string);
            }
        } else if (n == -1 || n > \u2603) {
            n = -1;
        }
        return JsonToNBT.func_179269_a(string, n);
    }

    private static String func_179269_a(String string2, int n) throws NBTException {
        String string2;
        Stack<Character> stack = new Stack<Character>();
        boolean \u26032 = false;
        boolean \u26033 = false;
        boolean \u26034 = false;
        int \u26035 = 0;
        for (int i = n + 1; i < string2.length(); ++i) {
            char c = string2.charAt(i);
            if (c == '\"') {
                if (JsonToNBT.func_179271_b(string2, i)) {
                    if (!\u26032) {
                        throw new NBTException("Illegal use of \\\": " + string2);
                    }
                } else {
                    boolean bl = \u26032 = !\u26032;
                    if (\u26032 && !\u26034) {
                        \u26033 = true;
                    }
                    if (!\u26032) {
                        \u26035 = i;
                    }
                }
            } else if (!\u26032) {
                if (c == '{' || c == '[') {
                    stack.push(Character.valueOf(c));
                } else {
                    if (c == '}' && (stack.isEmpty() || ((Character)stack.pop()).charValue() != '{')) {
                        throw new NBTException("Unbalanced curly brackets {}: " + string2);
                    }
                    if (c == ']' && (stack.isEmpty() || ((Character)stack.pop()).charValue() != '[')) {
                        throw new NBTException("Unbalanced square brackets []: " + string2);
                    }
                    if (c == ',' && stack.isEmpty()) {
                        return string2.substring(0, i);
                    }
                }
            }
            if (Character.isWhitespace(c)) continue;
            if (!\u26032 && \u26033 && \u26035 != i) {
                return string2.substring(0, \u26035 + 1);
            }
            \u26034 = true;
        }
        return string2.substring(0, i);
    }

    private static String func_150313_b(String string, boolean bl) throws NBTException {
        if (bl && ((string = string.trim()).startsWith("{") || string.startsWith("["))) {
            return "";
        }
        int n = JsonToNBT.func_150312_a(string, ':');
        if (n == -1) {
            if (bl) {
                return "";
            }
            throw new NBTException("Unable to locate name/value separator for string: " + string);
        }
        return string.substring(0, n).trim();
    }

    private static String func_150311_c(String string, boolean bl) throws NBTException {
        if (bl && ((string = string.trim()).startsWith("{") || string.startsWith("["))) {
            return string;
        }
        int n = JsonToNBT.func_150312_a(string, ':');
        if (n == -1) {
            if (bl) {
                return string;
            }
            throw new NBTException("Unable to locate name/value separator for string: " + string);
        }
        return string.substring(n + 1).trim();
    }

    private static int func_150312_a(String string, char c) {
        boolean bl = true;
        for (int i = 0; i < string.length(); ++i) {
            char c2 = string.charAt(i);
            if (c2 == '\"') {
                if (JsonToNBT.func_179271_b(string, i)) continue;
                bl = !bl;
                continue;
            }
            if (!bl) continue;
            if (c2 == c) {
                return i;
            }
            if (c2 != '{' && c2 != '[') continue;
            return -1;
        }
        return -1;
    }

    private static boolean func_179271_b(String string, int n) {
        return n > 0 && string.charAt(n - 1) == '\\' && !JsonToNBT.func_179271_b(string, n - 1);
    }

    static class Primitive
    extends Any {
        private static final Pattern DOUBLE = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[d|D]");
        private static final Pattern FLOAT = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[f|F]");
        private static final Pattern BYTE = Pattern.compile("[-+]?[0-9]+[b|B]");
        private static final Pattern LONG = Pattern.compile("[-+]?[0-9]+[l|L]");
        private static final Pattern SHORT = Pattern.compile("[-+]?[0-9]+[s|S]");
        private static final Pattern INTEGER = Pattern.compile("[-+]?[0-9]+");
        private static final Pattern DOUBLE_UNTYPED = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+");
        private static final Splitter SPLITTER = Splitter.on((char)',').omitEmptyStrings();
        protected String jsonValue;

        public Primitive(String string, String string2) {
            this.json = string;
            this.jsonValue = string2;
        }

        @Override
        public NBTBase parse() throws NBTException {
            try {
                if (DOUBLE.matcher(this.jsonValue).matches()) {
                    return new NBTTagDouble(Double.parseDouble(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
                }
                if (FLOAT.matcher(this.jsonValue).matches()) {
                    return new NBTTagFloat(Float.parseFloat(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
                }
                if (BYTE.matcher(this.jsonValue).matches()) {
                    return new NBTTagByte(Byte.parseByte(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
                }
                if (LONG.matcher(this.jsonValue).matches()) {
                    return new NBTTagLong(Long.parseLong(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
                }
                if (SHORT.matcher(this.jsonValue).matches()) {
                    return new NBTTagShort(Short.parseShort(this.jsonValue.substring(0, this.jsonValue.length() - 1)));
                }
                if (INTEGER.matcher(this.jsonValue).matches()) {
                    return new NBTTagInt(Integer.parseInt(this.jsonValue));
                }
                if (DOUBLE_UNTYPED.matcher(this.jsonValue).matches()) {
                    return new NBTTagDouble(Double.parseDouble(this.jsonValue));
                }
                if (this.jsonValue.equalsIgnoreCase("true") || this.jsonValue.equalsIgnoreCase("false")) {
                    return new NBTTagByte(Boolean.parseBoolean(this.jsonValue) ? (byte)1 : 0);
                }
            }
            catch (NumberFormatException numberFormatException) {
                this.jsonValue = this.jsonValue.replaceAll("\\\\\"", "\"");
                return new NBTTagString(this.jsonValue);
            }
            if (this.jsonValue.startsWith("[") && this.jsonValue.endsWith("]")) {
                String string = this.jsonValue.substring(1, this.jsonValue.length() - 1);
                String[] \u26032 = (String[])Iterables.toArray((Iterable)SPLITTER.split((CharSequence)string), String.class);
                try {
                    int[] nArray = new int[\u26032.length];
                    for (int i = 0; i < \u26032.length; ++i) {
                        nArray[i] = Integer.parseInt(\u26032[i].trim());
                    }
                    return new NBTTagIntArray(nArray);
                }
                catch (NumberFormatException numberFormatException) {
                    return new NBTTagString(this.jsonValue);
                }
            }
            if (this.jsonValue.startsWith("\"") && this.jsonValue.endsWith("\"")) {
                this.jsonValue = this.jsonValue.substring(1, this.jsonValue.length() - 1);
            }
            this.jsonValue = this.jsonValue.replaceAll("\\\\\"", "\"");
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < this.jsonValue.length(); ++i) {
                if (i < this.jsonValue.length() - 1 && this.jsonValue.charAt(i) == '\\' && this.jsonValue.charAt(i + 1) == '\\') {
                    stringBuilder.append('\\');
                    ++i;
                    continue;
                }
                stringBuilder.append(this.jsonValue.charAt(i));
            }
            return new NBTTagString(stringBuilder.toString());
        }
    }

    static class List
    extends Any {
        protected java.util.List<Any> field_150492_b = Lists.newArrayList();

        public List(String string) {
            this.json = string;
        }

        @Override
        public NBTBase parse() throws NBTException {
            NBTTagList nBTTagList = new NBTTagList();
            for (Any any : this.field_150492_b) {
                nBTTagList.appendTag(any.parse());
            }
            return nBTTagList;
        }
    }

    static class Compound
    extends Any {
        protected java.util.List<Any> field_150491_b = Lists.newArrayList();

        public Compound(String string) {
            this.json = string;
        }

        @Override
        public NBTBase parse() throws NBTException {
            NBTTagCompound nBTTagCompound = new NBTTagCompound();
            for (Any any : this.field_150491_b) {
                nBTTagCompound.setTag(any.json, any.parse());
            }
            return nBTTagCompound;
        }
    }

    static abstract class Any {
        protected String json;

        Any() {
        }

        public abstract NBTBase parse() throws NBTException;
    }
}

