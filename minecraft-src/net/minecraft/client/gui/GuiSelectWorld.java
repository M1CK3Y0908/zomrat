/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.commons.lang3.StringUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.client.gui;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiErrorScreen;
import net.minecraft.client.gui.GuiRenameWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveFormatComparator;
import net.minecraft.world.storage.WorldInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiSelectWorld
extends GuiScreen
implements GuiYesNoCallback {
    private static final Logger logger = LogManager.getLogger();
    private final DateFormat field_146633_h = new SimpleDateFormat();
    protected GuiScreen parentScreen;
    protected String screenTitle = "Select world";
    private boolean field_146634_i;
    private int selectedIndex;
    private java.util.List<SaveFormatComparator> field_146639_s;
    private List availableWorlds;
    private String field_146637_u;
    private String field_146636_v;
    private String[] field_146635_w = new String[4];
    private boolean confirmingDelete;
    private GuiButton deleteButton;
    private GuiButton selectButton;
    private GuiButton renameButton;
    private GuiButton recreateButton;

    public GuiSelectWorld(GuiScreen guiScreen) {
        this.parentScreen = guiScreen;
    }

    @Override
    public void initGui() {
        this.screenTitle = I18n.format("selectWorld.title", new Object[0]);
        try {
            this.loadLevelList();
        }
        catch (AnvilConverterException anvilConverterException) {
            logger.error("Couldn't load level list", (Throwable)anvilConverterException);
            this.mc.displayGuiScreen(new GuiErrorScreen("Unable to load worlds", anvilConverterException.getMessage()));
            return;
        }
        this.field_146637_u = I18n.format("selectWorld.world", new Object[0]);
        this.field_146636_v = I18n.format("selectWorld.conversion", new Object[0]);
        this.field_146635_w[WorldSettings.GameType.SURVIVAL.getID()] = I18n.format("gameMode.survival", new Object[0]);
        this.field_146635_w[WorldSettings.GameType.CREATIVE.getID()] = I18n.format("gameMode.creative", new Object[0]);
        this.field_146635_w[WorldSettings.GameType.ADVENTURE.getID()] = I18n.format("gameMode.adventure", new Object[0]);
        this.field_146635_w[WorldSettings.GameType.SPECTATOR.getID()] = I18n.format("gameMode.spectator", new Object[0]);
        this.availableWorlds = new List(this.mc);
        this.availableWorlds.registerScrollButtons(4, 5);
        this.addWorldSelectionButtons();
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        this.availableWorlds.handleMouseInput();
    }

    private void loadLevelList() throws AnvilConverterException {
        ISaveFormat iSaveFormat = this.mc.getSaveLoader();
        this.field_146639_s = iSaveFormat.getSaveList();
        Collections.sort(this.field_146639_s);
        this.selectedIndex = -1;
    }

    protected String func_146621_a(int n) {
        return this.field_146639_s.get(n).getFileName();
    }

    protected String func_146614_d(int n) {
        String string = this.field_146639_s.get(n).getDisplayName();
        if (StringUtils.isEmpty((CharSequence)string)) {
            string = I18n.format("selectWorld.world", new Object[0]) + " " + (n + 1);
        }
        return string;
    }

    public void addWorldSelectionButtons() {
        this.selectButton = new GuiButton(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.format("selectWorld.select", new Object[0]));
        this.buttonList.add(this.selectButton);
        this.buttonList.add(new GuiButton(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.format("selectWorld.create", new Object[0])));
        this.renameButton = new GuiButton(6, this.width / 2 - 154, this.height - 28, 72, 20, I18n.format("selectWorld.rename", new Object[0]));
        this.buttonList.add(this.renameButton);
        this.deleteButton = new GuiButton(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.format("selectWorld.delete", new Object[0]));
        this.buttonList.add(this.deleteButton);
        this.recreateButton = new GuiButton(7, this.width / 2 + 4, this.height - 28, 72, 20, I18n.format("selectWorld.recreate", new Object[0]));
        this.buttonList.add(this.recreateButton);
        this.buttonList.add(new GuiButton(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.format("gui.cancel", new Object[0])));
        this.selectButton.enabled = false;
        this.deleteButton.enabled = false;
        this.renameButton.enabled = false;
        this.recreateButton.enabled = false;
    }

    @Override
    protected void actionPerformed(GuiButton guiButton2) {
        GuiButton guiButton2;
        if (!guiButton2.enabled) {
            return;
        }
        if (guiButton2.id == 2) {
            String string = this.func_146614_d(this.selectedIndex);
            if (string != null) {
                this.confirmingDelete = true;
                GuiYesNo guiYesNo = GuiSelectWorld.makeDeleteWorldYesNo(this, string, this.selectedIndex);
                this.mc.displayGuiScreen(guiYesNo);
            }
        } else if (guiButton2.id == 1) {
            this.func_146615_e(this.selectedIndex);
        } else if (guiButton2.id == 3) {
            this.mc.displayGuiScreen(new GuiCreateWorld(this));
        } else if (guiButton2.id == 6) {
            this.mc.displayGuiScreen(new GuiRenameWorld(this, this.func_146621_a(this.selectedIndex)));
        } else if (guiButton2.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
        } else if (guiButton2.id == 7) {
            GuiCreateWorld guiCreateWorld = new GuiCreateWorld(this);
            ISaveHandler \u26032 = this.mc.getSaveLoader().getSaveLoader(this.func_146621_a(this.selectedIndex), false);
            WorldInfo \u26033 = \u26032.loadWorldInfo();
            \u26032.flush();
            guiCreateWorld.recreateFromExistingWorld(\u26033);
            this.mc.displayGuiScreen(guiCreateWorld);
        } else {
            this.availableWorlds.actionPerformed(guiButton2);
        }
    }

    public void func_146615_e(int n) {
        this.mc.displayGuiScreen(null);
        if (this.field_146634_i) {
            return;
        }
        this.field_146634_i = true;
        String string = this.func_146621_a(n);
        if (string == null) {
            string = "World" + n;
        }
        if ((\u2603 = this.func_146614_d(n)) == null) {
            \u2603 = "World" + n;
        }
        if (this.mc.getSaveLoader().canLoadWorld(string)) {
            this.mc.launchIntegratedServer(string, \u2603, null);
        }
    }

    @Override
    public void confirmClicked(boolean bl, int n) {
        if (this.confirmingDelete) {
            this.confirmingDelete = false;
            if (bl) {
                ISaveFormat iSaveFormat = this.mc.getSaveLoader();
                iSaveFormat.flushCache();
                iSaveFormat.deleteWorldDirectory(this.func_146621_a(n));
                try {
                    this.loadLevelList();
                }
                catch (AnvilConverterException \u26032) {
                    logger.error("Couldn't load level list", (Throwable)\u26032);
                }
            }
            this.mc.displayGuiScreen(this);
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        this.availableWorlds.drawScreen(n, n2, f);
        this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 20, 0xFFFFFF);
        super.drawScreen(n, n2, f);
    }

    public static GuiYesNo makeDeleteWorldYesNo(GuiYesNoCallback guiYesNoCallback, String string, int n) {
        String string2 = I18n.format("selectWorld.deleteQuestion", new Object[0]);
        \u2603 = "'" + string + "' " + I18n.format("selectWorld.deleteWarning", new Object[0]);
        \u2603 = I18n.format("selectWorld.deleteButton", new Object[0]);
        \u2603 = I18n.format("gui.cancel", new Object[0]);
        GuiYesNo \u26032 = new GuiYesNo(guiYesNoCallback, string2, \u2603, \u2603, \u2603, n);
        return \u26032;
    }

    class List
    extends GuiSlot {
        public List(Minecraft minecraft) {
            super(minecraft, GuiSelectWorld.this.width, GuiSelectWorld.this.height, 32, GuiSelectWorld.this.height - 64, 36);
        }

        @Override
        protected int getSize() {
            return GuiSelectWorld.this.field_146639_s.size();
        }

        @Override
        protected void elementClicked(int n, boolean bl, int n2, int n3) {
            GuiSelectWorld.this.selectedIndex = n;
            ((GuiSelectWorld)GuiSelectWorld.this).selectButton.enabled = \u2603 = GuiSelectWorld.this.selectedIndex >= 0 && GuiSelectWorld.this.selectedIndex < this.getSize();
            ((GuiSelectWorld)GuiSelectWorld.this).deleteButton.enabled = \u2603;
            ((GuiSelectWorld)GuiSelectWorld.this).renameButton.enabled = \u2603;
            ((GuiSelectWorld)GuiSelectWorld.this).recreateButton.enabled = \u2603;
            if (bl && \u2603) {
                GuiSelectWorld.this.func_146615_e(n);
            }
        }

        @Override
        protected boolean isSelected(int n) {
            return n == GuiSelectWorld.this.selectedIndex;
        }

        @Override
        protected int getContentHeight() {
            return GuiSelectWorld.this.field_146639_s.size() * 36;
        }

        @Override
        protected void drawBackground() {
            GuiSelectWorld.this.drawDefaultBackground();
        }

        @Override
        protected void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            SaveFormatComparator saveFormatComparator = (SaveFormatComparator)GuiSelectWorld.this.field_146639_s.get(n);
            String \u26032 = saveFormatComparator.getDisplayName();
            if (StringUtils.isEmpty((CharSequence)\u26032)) {
                \u26032 = GuiSelectWorld.this.field_146637_u + " " + (n + 1);
            }
            String \u26033 = saveFormatComparator.getFileName();
            \u26033 = \u26033 + " (" + GuiSelectWorld.this.field_146633_h.format(new Date(saveFormatComparator.getLastTimePlayed()));
            \u26033 = \u26033 + ")";
            String \u26034 = "";
            if (saveFormatComparator.requiresConversion()) {
                \u26034 = GuiSelectWorld.this.field_146636_v + " " + \u26034;
            } else {
                \u26034 = GuiSelectWorld.this.field_146635_w[saveFormatComparator.getEnumGameType().getID()];
                if (saveFormatComparator.isHardcoreModeEnabled()) {
                    \u26034 = (Object)((Object)EnumChatFormatting.DARK_RED) + I18n.format("gameMode.hardcore", new Object[0]) + (Object)((Object)EnumChatFormatting.RESET);
                }
                if (saveFormatComparator.getCheatsEnabled()) {
                    \u26034 = \u26034 + ", " + I18n.format("selectWorld.cheats", new Object[0]);
                }
            }
            GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, \u26032, n2 + 2, n3 + 1, 0xFFFFFF);
            GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, \u26033, n2 + 2, n3 + 12, 0x808080);
            GuiSelectWorld.this.drawString(GuiSelectWorld.this.fontRendererObj, \u26034, n2 + 2, n3 + 12 + 10, 0x808080);
        }
    }
}

