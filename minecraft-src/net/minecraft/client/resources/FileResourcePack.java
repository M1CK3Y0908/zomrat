/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Splitter
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Sets
 */
package net.minecraft.client.resources;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.ResourcePackFileNotFoundException;

public class FileResourcePack
extends AbstractResourcePack
implements Closeable {
    public static final Splitter entryNameSplitter = Splitter.on((char)'/').omitEmptyStrings().limit(3);
    private ZipFile resourcePackZipFile;

    public FileResourcePack(File file) {
        super(file);
    }

    private ZipFile getResourcePackZipFile() throws IOException {
        if (this.resourcePackZipFile == null) {
            this.resourcePackZipFile = new ZipFile(this.resourcePackFile);
        }
        return this.resourcePackZipFile;
    }

    @Override
    protected InputStream getInputStreamByName(String string) throws IOException {
        ZipFile zipFile = this.getResourcePackZipFile();
        ZipEntry \u26032 = zipFile.getEntry(string);
        if (\u26032 == null) {
            throw new ResourcePackFileNotFoundException(this.resourcePackFile, string);
        }
        return zipFile.getInputStream(\u26032);
    }

    @Override
    public boolean hasResourceName(String string) {
        try {
            return this.getResourcePackZipFile().getEntry(string) != null;
        }
        catch (IOException iOException) {
            return false;
        }
    }

    @Override
    public Set<String> getResourceDomains() {
        try {
            ZipFile zipFile = this.getResourcePackZipFile();
        }
        catch (IOException iOException) {
            return Collections.emptySet();
        }
        Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
        HashSet \u26032 = Sets.newHashSet();
        while (enumeration.hasMoreElements()) {
            ZipEntry zipEntry = enumeration.nextElement();
            String \u26033 = zipEntry.getName();
            if (!\u26033.startsWith("assets/") || (\u2603 = Lists.newArrayList((Iterable)entryNameSplitter.split((CharSequence)\u26033))).size() <= 1) continue;
            String \u26034 = (String)\u2603.get(1);
            if (!\u26034.equals(\u26034.toLowerCase())) {
                this.logNameNotLowercase(\u26034);
                continue;
            }
            \u26032.add(\u26034);
        }
        return \u26032;
    }

    protected void finalize() throws Throwable {
        this.close();
        super.finalize();
    }

    @Override
    public void close() throws IOException {
        if (this.resourcePackZipFile != null) {
            this.resourcePackZipFile.close();
            this.resourcePackZipFile = null;
        }
    }
}

