/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang3.StringUtils
 */
package net.minecraft.client.resources.model;

import net.minecraft.util.ResourceLocation;
import org.apache.commons.lang3.StringUtils;

public class ModelResourceLocation
extends ResourceLocation {
    private final String variant;

    protected ModelResourceLocation(int n, String ... stringArray) {
        super(0, stringArray[0], stringArray[1]);
        this.variant = StringUtils.isEmpty((CharSequence)stringArray[2]) ? "normal" : stringArray[2].toLowerCase();
    }

    public ModelResourceLocation(String string) {
        this(0, ModelResourceLocation.parsePathString(string));
    }

    public ModelResourceLocation(ResourceLocation resourceLocation, String string) {
        this(resourceLocation.toString(), string);
    }

    public ModelResourceLocation(String string, String string2) {
        this(0, ModelResourceLocation.parsePathString(string + '#' + (string2 == null ? "normal" : string2)));
    }

    protected static String[] parsePathString(String string) {
        String[] stringArray = new String[]{null, string, null};
        int \u26032 = string.indexOf(35);
        String \u26033 = string;
        if (\u26032 >= 0) {
            stringArray[2] = string.substring(\u26032 + 1, string.length());
            if (\u26032 > 1) {
                \u26033 = string.substring(0, \u26032);
            }
        }
        System.arraycopy(ResourceLocation.splitObjectName(\u26033), 0, stringArray, 0, 2);
        return stringArray;
    }

    public String getVariant() {
        return this.variant;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object instanceof ModelResourceLocation && super.equals(object)) {
            ModelResourceLocation modelResourceLocation = (ModelResourceLocation)object;
            return this.variant.equals(modelResourceLocation.variant);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + this.variant.hashCode();
    }

    @Override
    public String toString() {
        return super.toString() + '#' + this.variant;
    }
}

