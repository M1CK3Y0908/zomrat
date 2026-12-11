/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.commons.lang3.Validate
 */
package net.minecraft.util;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;

public class ResourceLocation {
    protected final String resourceDomain;
    protected final String resourcePath;

    protected ResourceLocation(int n, String ... stringArray) {
        this.resourceDomain = StringUtils.isEmpty((CharSequence)stringArray[0]) ? "minecraft" : stringArray[0].toLowerCase();
        this.resourcePath = stringArray[1];
        Validate.notNull((Object)this.resourcePath);
    }

    public ResourceLocation(String string) {
        this(0, ResourceLocation.splitObjectName(string));
    }

    public ResourceLocation(String string, String string2) {
        this(0, string, string2);
    }

    protected static String[] splitObjectName(String string) {
        String[] stringArray = new String[]{null, string};
        int \u26032 = string.indexOf(58);
        if (\u26032 >= 0) {
            stringArray[1] = string.substring(\u26032 + 1, string.length());
            if (\u26032 > 1) {
                stringArray[0] = string.substring(0, \u26032);
            }
        }
        return stringArray;
    }

    public String getResourcePath() {
        return this.resourcePath;
    }

    public String getResourceDomain() {
        return this.resourceDomain;
    }

    public String toString() {
        return this.resourceDomain + ':' + this.resourcePath;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (object instanceof ResourceLocation) {
            ResourceLocation resourceLocation = (ResourceLocation)object;
            return this.resourceDomain.equals(resourceLocation.resourceDomain) && this.resourcePath.equals(resourceLocation.resourcePath);
        }
        return false;
    }

    public int hashCode() {
        return 31 * this.resourceDomain.hashCode() + this.resourcePath.hashCode();
    }
}

