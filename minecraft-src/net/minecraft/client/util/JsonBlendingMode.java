/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  org.lwjgl.opengl.GL14
 */
package net.minecraft.client.util;

import com.google.gson.JsonObject;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.JsonUtils;
import org.lwjgl.opengl.GL14;

public class JsonBlendingMode {
    private static JsonBlendingMode field_148118_a = null;
    private final int field_148116_b;
    private final int field_148117_c;
    private final int field_148114_d;
    private final int field_148115_e;
    private final int field_148112_f;
    private final boolean field_148113_g;
    private final boolean field_148119_h;

    private JsonBlendingMode(boolean bl, boolean bl2, int n, int n2, int n3, int n4, int n5) {
        this.field_148113_g = bl;
        this.field_148116_b = n;
        this.field_148114_d = n2;
        this.field_148117_c = n3;
        this.field_148115_e = n4;
        this.field_148119_h = bl2;
        this.field_148112_f = n5;
    }

    public JsonBlendingMode() {
        this(false, true, 1, 0, 1, 0, 32774);
    }

    public JsonBlendingMode(int n, int n2, int n3) {
        this(false, false, n, n2, n, n2, n3);
    }

    public JsonBlendingMode(int n, int n2, int n3, int n4, int n5) {
        this(true, false, n, n2, n3, n4, n5);
    }

    public void func_148109_a() {
        if (this.equals(field_148118_a)) {
            return;
        }
        if (field_148118_a == null || this.field_148119_h != field_148118_a.func_148111_b()) {
            field_148118_a = this;
            if (this.field_148119_h) {
                GlStateManager.disableBlend();
                return;
            }
            GlStateManager.enableBlend();
        }
        GL14.glBlendEquation((int)this.field_148112_f);
        if (this.field_148113_g) {
            GlStateManager.tryBlendFuncSeparate(this.field_148116_b, this.field_148114_d, this.field_148117_c, this.field_148115_e);
        } else {
            GlStateManager.blendFunc(this.field_148116_b, this.field_148114_d);
        }
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof JsonBlendingMode)) {
            return false;
        }
        JsonBlendingMode jsonBlendingMode = (JsonBlendingMode)object;
        if (this.field_148112_f != jsonBlendingMode.field_148112_f) {
            return false;
        }
        if (this.field_148115_e != jsonBlendingMode.field_148115_e) {
            return false;
        }
        if (this.field_148114_d != jsonBlendingMode.field_148114_d) {
            return false;
        }
        if (this.field_148119_h != jsonBlendingMode.field_148119_h) {
            return false;
        }
        if (this.field_148113_g != jsonBlendingMode.field_148113_g) {
            return false;
        }
        if (this.field_148117_c != jsonBlendingMode.field_148117_c) {
            return false;
        }
        return this.field_148116_b == jsonBlendingMode.field_148116_b;
    }

    public int hashCode() {
        int n = this.field_148116_b;
        n = 31 * n + this.field_148117_c;
        n = 31 * n + this.field_148114_d;
        n = 31 * n + this.field_148115_e;
        n = 31 * n + this.field_148112_f;
        n = 31 * n + (this.field_148113_g ? 1 : 0);
        n = 31 * n + (this.field_148119_h ? 1 : 0);
        return n;
    }

    public boolean func_148111_b() {
        return this.field_148119_h;
    }

    public static JsonBlendingMode func_148110_a(JsonObject jsonObject) {
        if (jsonObject == null) {
            return new JsonBlendingMode();
        }
        int n = 32774;
        \u2603 = 1;
        \u2603 = 0;
        \u2603 = 1;
        \u2603 = 0;
        boolean \u26032 = true;
        boolean \u26033 = false;
        if (JsonUtils.isString(jsonObject, "func") && (n = JsonBlendingMode.func_148108_a(jsonObject.get("func").getAsString())) != 32774) {
            \u26032 = false;
        }
        if (JsonUtils.isString(jsonObject, "srcrgb") && (\u2603 = JsonBlendingMode.func_148107_b(jsonObject.get("srcrgb").getAsString())) != 1) {
            \u26032 = false;
        }
        if (JsonUtils.isString(jsonObject, "dstrgb") && (\u2603 = JsonBlendingMode.func_148107_b(jsonObject.get("dstrgb").getAsString())) != 0) {
            \u26032 = false;
        }
        if (JsonUtils.isString(jsonObject, "srcalpha")) {
            \u2603 = JsonBlendingMode.func_148107_b(jsonObject.get("srcalpha").getAsString());
            if (\u2603 != 1) {
                \u26032 = false;
            }
            \u26033 = true;
        }
        if (JsonUtils.isString(jsonObject, "dstalpha")) {
            \u2603 = JsonBlendingMode.func_148107_b(jsonObject.get("dstalpha").getAsString());
            if (\u2603 != 0) {
                \u26032 = false;
            }
            \u26033 = true;
        }
        if (\u26032) {
            return new JsonBlendingMode();
        }
        if (\u26033) {
            return new JsonBlendingMode(\u2603, \u2603, \u2603, \u2603, n);
        }
        return new JsonBlendingMode(\u2603, \u2603, n);
    }

    private static int func_148108_a(String string) {
        \u2603 = string.trim().toLowerCase();
        if (\u2603.equals("add")) {
            return 32774;
        }
        if (\u2603.equals("subtract")) {
            return 32778;
        }
        if (\u2603.equals("reversesubtract")) {
            return 32779;
        }
        if (\u2603.equals("reverse_subtract")) {
            return 32779;
        }
        if (\u2603.equals("min")) {
            return 32775;
        }
        if (\u2603.equals("max")) {
            return 32776;
        }
        return 32774;
    }

    private static int func_148107_b(String string) {
        \u2603 = string.trim().toLowerCase();
        \u2603 = \u2603.replaceAll("_", "");
        \u2603 = \u2603.replaceAll("one", "1");
        \u2603 = \u2603.replaceAll("zero", "0");
        if ((\u2603 = \u2603.replaceAll("minus", "-")).equals("0")) {
            return 0;
        }
        if (\u2603.equals("1")) {
            return 1;
        }
        if (\u2603.equals("srccolor")) {
            return 768;
        }
        if (\u2603.equals("1-srccolor")) {
            return 769;
        }
        if (\u2603.equals("dstcolor")) {
            return 774;
        }
        if (\u2603.equals("1-dstcolor")) {
            return 775;
        }
        if (\u2603.equals("srcalpha")) {
            return 770;
        }
        if (\u2603.equals("1-srcalpha")) {
            return 771;
        }
        if (\u2603.equals("dstalpha")) {
            return 772;
        }
        if (\u2603.equals("1-dstalpha")) {
            return 773;
        }
        return -1;
    }
}

