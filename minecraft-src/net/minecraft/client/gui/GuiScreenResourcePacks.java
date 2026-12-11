/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.lwjgl.Sys
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiResourcePackAvailable;
import net.minecraft.client.gui.GuiResourcePackSelected;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.client.resources.ResourcePackListEntryDefault;
import net.minecraft.client.resources.ResourcePackListEntryFound;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.Util;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.Sys;

public class GuiScreenResourcePacks
extends GuiScreen {
    private static final Logger logger = LogManager.getLogger();
    private final GuiScreen parentScreen;
    private List<ResourcePackListEntry> availableResourcePacks;
    private List<ResourcePackListEntry> selectedResourcePacks;
    private GuiResourcePackAvailable availableResourcePacksList;
    private GuiResourcePackSelected selectedResourcePacksList;
    private boolean changed = false;

    public GuiScreenResourcePacks(GuiScreen guiScreen) {
        this.parentScreen = guiScreen;
    }

    @Override
    public void initGui() {
        this.buttonList.add(new GuiOptionButton(2, this.width / 2 - 154, this.height - 48, I18n.format("resourcePack.openFolder", new Object[0])));
        this.buttonList.add(new GuiOptionButton(1, this.width / 2 + 4, this.height - 48, I18n.format("gui.done", new Object[0])));
        if (!this.changed) {
            this.availableResourcePacks = Lists.newArrayList();
            this.selectedResourcePacks = Lists.newArrayList();
            ResourcePackRepository resourcePackRepository = this.mc.getResourcePackRepository();
            resourcePackRepository.updateRepositoryEntriesAll();
            ArrayList \u26032 = Lists.newArrayList(resourcePackRepository.getRepositoryEntriesAll());
            \u26032.removeAll(resourcePackRepository.getRepositoryEntries());
            for (ResourcePackRepository.Entry \u26033 : \u26032) {
                this.availableResourcePacks.add(new ResourcePackListEntryFound(this, \u26033));
            }
            for (ResourcePackRepository.Entry \u26033 : Lists.reverse(resourcePackRepository.getRepositoryEntries())) {
                this.selectedResourcePacks.add(new ResourcePackListEntryFound(this, \u26033));
            }
            this.selectedResourcePacks.add(new ResourcePackListEntryDefault(this));
        }
        this.availableResourcePacksList = new GuiResourcePackAvailable(this.mc, 200, this.height, this.availableResourcePacks);
        this.availableResourcePacksList.setSlotXBoundsFromLeft(this.width / 2 - 4 - 200);
        this.availableResourcePacksList.registerScrollButtons(7, 8);
        this.selectedResourcePacksList = new GuiResourcePackSelected(this.mc, 200, this.height, this.selectedResourcePacks);
        this.selectedResourcePacksList.setSlotXBoundsFromLeft(this.width / 2 + 4);
        this.selectedResourcePacksList.registerScrollButtons(7, 8);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        this.selectedResourcePacksList.handleMouseInput();
        this.availableResourcePacksList.handleMouseInput();
    }

    public boolean hasResourcePackEntry(ResourcePackListEntry resourcePackListEntry) {
        return this.selectedResourcePacks.contains(resourcePackListEntry);
    }

    public List<ResourcePackListEntry> getListContaining(ResourcePackListEntry resourcePackListEntry) {
        if (this.hasResourcePackEntry(resourcePackListEntry)) {
            return this.selectedResourcePacks;
        }
        return this.availableResourcePacks;
    }

    public List<ResourcePackListEntry> getAvailableResourcePacks() {
        return this.availableResourcePacks;
    }

    public List<ResourcePackListEntry> getSelectedResourcePacks() {
        return this.selectedResourcePacks;
    }

    @Override
    protected void actionPerformed(GuiButton guiButton2) {
        if (!guiButton2.enabled) {
            return;
        }
        if (guiButton2.id == 2) {
            boolean bl;
            File file = this.mc.getResourcePackRepository().getDirResourcepacks();
            String \u26032 = file.getAbsolutePath();
            if (Util.getOSType() == Util.EnumOS.OSX) {
                try {
                    logger.info(\u26032);
                    Runtime.getRuntime().exec(new String[]{"/usr/bin/open", \u26032});
                    return;
                }
                catch (IOException iOException) {
                    logger.error("Couldn't open file", (Throwable)iOException);
                }
            } else if (Util.getOSType() == Util.EnumOS.WINDOWS) {
                String string = String.format("cmd.exe /C start \"Open file\" \"%s\"", \u26032);
                try {
                    Runtime.getRuntime().exec(string);
                    return;
                }
                catch (IOException \u26033) {
                    logger.error("Couldn't open file", (Throwable)\u26033);
                }
            }
            boolean bl2 = false;
            try {
                Class<?> clazz = Class.forName("java.awt.Desktop");
                Object \u26034 = clazz.getMethod("getDesktop", new Class[0]).invoke(null, new Object[0]);
                clazz.getMethod("browse", URI.class).invoke(\u26034, file.toURI());
            }
            catch (Throwable throwable) {
                logger.error("Couldn't open link", throwable);
                bl = true;
            }
            if (bl) {
                logger.info("Opening via system class!");
                Sys.openURL((String)("file://" + \u26032));
            }
        } else if (guiButton2.id == 1) {
            if (this.changed) {
                ArrayList arrayList = Lists.newArrayList();
                for (ResourcePackListEntry resourcePackListEntry : this.selectedResourcePacks) {
                    if (!(resourcePackListEntry instanceof ResourcePackListEntryFound)) continue;
                    arrayList.add(((ResourcePackListEntryFound)resourcePackListEntry).func_148318_i());
                }
                Collections.reverse(arrayList);
                this.mc.getResourcePackRepository().setRepositories(arrayList);
                this.mc.gameSettings.resourcePacks.clear();
                this.mc.gameSettings.incompatibleResourcePacks.clear();
                for (ResourcePackRepository.Entry entry : arrayList) {
                    this.mc.gameSettings.resourcePacks.add(entry.getResourcePackName());
                    if (entry.func_183027_f() == 1) continue;
                    this.mc.gameSettings.incompatibleResourcePacks.add(entry.getResourcePackName());
                }
                this.mc.gameSettings.saveOptions();
                this.mc.refreshResources();
            }
            this.mc.displayGuiScreen(this.parentScreen);
        }
    }

    @Override
    protected void mouseClicked(int n, int n2, int n3) {
        super.mouseClicked(n, n2, n3);
        this.availableResourcePacksList.mouseClicked(n, n2, n3);
        this.selectedResourcePacksList.mouseClicked(n, n2, n3);
    }

    @Override
    protected void mouseReleased(int n, int n2, int n3) {
        super.mouseReleased(n, n2, n3);
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.drawBackground(0);
        this.availableResourcePacksList.drawScreen(n, n2, f);
        this.selectedResourcePacksList.drawScreen(n, n2, f);
        this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.title", new Object[0]), this.width / 2, 16, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, I18n.format("resourcePack.folderInfo", new Object[0]), this.width / 2 - 77, this.height - 26, 0x808080);
        super.drawScreen(n, n2, f);
    }

    public void markChanged() {
        this.changed = true;
    }
}

