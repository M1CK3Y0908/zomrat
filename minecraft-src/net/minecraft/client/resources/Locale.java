/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Splitter
 *  com.google.common.collect.Iterables
 *  com.google.common.collect.Maps
 *  org.apache.commons.io.Charsets
 *  org.apache.commons.io.IOUtils
 */
package net.minecraft.client.resources;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

public class Locale {
    private static final Splitter splitter = Splitter.on((char)'=').limit(2);
    private static final Pattern pattern = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    Map<String, String> properties = Maps.newHashMap();
    private boolean unicode;

    public synchronized void loadLocaleDataFiles(IResourceManager iResourceManager, List<String> list) {
        this.properties.clear();
        for (String string : list) {
            \u2603 = String.format("lang/%s.lang", string);
            for (String string2 : iResourceManager.getResourceDomains()) {
                try {
                    this.loadLocaleData(iResourceManager.getAllResources(new ResourceLocation(string2, \u2603)));
                }
                catch (IOException iOException) {}
            }
        }
        this.checkUnicode();
    }

    public boolean isUnicode() {
        return this.unicode;
    }

    private void checkUnicode() {
        this.unicode = false;
        int n = 0;
        \u2603 = 0;
        for (String string : this.properties.values()) {
            int n2 = string.length();
            \u2603 += n2;
            for (\u2603 = 0; \u2603 < n2; ++\u2603) {
                if (string.charAt(\u2603) < '\u0100') continue;
                ++n;
            }
        }
        float \u26032 = (float)n / (float)\u2603;
        this.unicode = (double)\u26032 > 0.1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void loadLocaleData(List<IResource> list) throws IOException {
        for (IResource iResource : list) {
            InputStream inputStream = iResource.getInputStream();
            try {
                this.loadLocaleData(inputStream);
            }
            finally {
                IOUtils.closeQuietly((InputStream)inputStream);
            }
        }
    }

    private void loadLocaleData(InputStream inputStream) throws IOException {
        for (String string : IOUtils.readLines((InputStream)inputStream, (Charset)Charsets.UTF_8)) {
            if (string.isEmpty() || string.charAt(0) == '#' || (\u2603 = (String[])Iterables.toArray((Iterable)splitter.split((CharSequence)string), String.class)) == null || \u2603.length != 2) continue;
            \u2603 = \u2603[0];
            \u2603 = pattern.matcher(\u2603[1]).replaceAll("%$1s");
            this.properties.put(\u2603, \u2603);
        }
    }

    private String translateKeyPrivate(String string) {
        \u2603 = this.properties.get(string);
        return \u2603 == null ? string : \u2603;
    }

    public String formatMessage(String string, Object[] objectArray) {
        String string2 = this.translateKeyPrivate(string);
        try {
            return String.format(string2, objectArray);
        }
        catch (IllegalFormatException \u26032) {
            return "Format error: " + string2;
        }
    }
}

