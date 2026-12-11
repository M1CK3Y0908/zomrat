/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Sets
 *  org.apache.commons.io.filefilter.DirectoryFileFilter
 */
package net.minecraft.client.resources;

import com.google.common.collect.Sets;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.resources.AbstractResourcePack;
import org.apache.commons.io.filefilter.DirectoryFileFilter;

public class FolderResourcePack
extends AbstractResourcePack {
    public FolderResourcePack(File file) {
        super(file);
    }

    @Override
    protected InputStream getInputStreamByName(String string) throws IOException {
        return new BufferedInputStream(new FileInputStream(new File(this.resourcePackFile, string)));
    }

    @Override
    protected boolean hasResourceName(String string) {
        return new File(this.resourcePackFile, string).isFile();
    }

    @Override
    public Set<String> getResourceDomains() {
        HashSet hashSet = Sets.newHashSet();
        File \u26032 = new File(this.resourcePackFile, "assets/");
        if (\u26032.isDirectory()) {
            for (File file : \u26032.listFiles((FileFilter)DirectoryFileFilter.DIRECTORY)) {
                String string = FolderResourcePack.getRelativeName(\u26032, file);
                if (!string.equals(string.toLowerCase())) {
                    this.logNameNotLowercase(string);
                    continue;
                }
                hashSet.add(string.substring(0, string.length() - 1));
            }
        }
        return hashSet;
    }
}

