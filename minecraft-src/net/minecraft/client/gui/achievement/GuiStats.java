/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.lwjgl.input.Mouse
 */
package net.minecraft.client.gui.achievement;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityList;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatCrafting;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

public class GuiStats
extends GuiScreen
implements IProgressMeter {
    protected GuiScreen parentScreen;
    protected String screenTitle = "Select world";
    private StatsGeneral generalStats;
    private StatsItem itemStats;
    private StatsBlock blockStats;
    private StatsMobsList mobStats;
    private StatFileWriter field_146546_t;
    private GuiSlot displaySlot;
    private boolean doesGuiPauseGame = true;

    public GuiStats(GuiScreen guiScreen, StatFileWriter statFileWriter) {
        this.parentScreen = guiScreen;
        this.field_146546_t = statFileWriter;
    }

    @Override
    public void initGui() {
        this.screenTitle = I18n.format("gui.stats", new Object[0]);
        this.doesGuiPauseGame = true;
        this.mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        if (this.displaySlot != null) {
            this.displaySlot.handleMouseInput();
        }
    }

    public void func_175366_f() {
        this.generalStats = new StatsGeneral(this.mc);
        this.generalStats.registerScrollButtons(1, 1);
        this.itemStats = new StatsItem(this.mc);
        this.itemStats.registerScrollButtons(1, 1);
        this.blockStats = new StatsBlock(this.mc);
        this.blockStats.registerScrollButtons(1, 1);
        this.mobStats = new StatsMobsList(this.mc);
        this.mobStats.registerScrollButtons(1, 1);
    }

    public void createButtons() {
        this.buttonList.add(new GuiButton(0, this.width / 2 + 4, this.height - 28, 150, 20, I18n.format("gui.done", new Object[0])));
        this.buttonList.add(new GuiButton(1, this.width / 2 - 160, this.height - 52, 80, 20, I18n.format("stat.generalButton", new Object[0])));
        GuiButton guiButton = new GuiButton(2, this.width / 2 - 80, this.height - 52, 80, 20, I18n.format("stat.blocksButton", new Object[0]));
        this.buttonList.add(guiButton);
        \u2603 = new GuiButton(3, this.width / 2, this.height - 52, 80, 20, I18n.format("stat.itemsButton", new Object[0]));
        this.buttonList.add(\u2603);
        \u2603 = new GuiButton(4, this.width / 2 + 80, this.height - 52, 80, 20, I18n.format("stat.mobsButton", new Object[0]));
        this.buttonList.add(\u2603);
        if (this.blockStats.getSize() == 0) {
            guiButton.enabled = false;
        }
        if (this.itemStats.getSize() == 0) {
            \u2603.enabled = false;
        }
        if (this.mobStats.getSize() == 0) {
            \u2603.enabled = false;
        }
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (!guiButton.enabled) {
            return;
        }
        if (guiButton.id == 0) {
            this.mc.displayGuiScreen(this.parentScreen);
        } else if (guiButton.id == 1) {
            this.displaySlot = this.generalStats;
        } else if (guiButton.id == 3) {
            this.displaySlot = this.itemStats;
        } else if (guiButton.id == 2) {
            this.displaySlot = this.blockStats;
        } else if (guiButton.id == 4) {
            this.displaySlot = this.mobStats;
        } else {
            this.displaySlot.actionPerformed(guiButton);
        }
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        if (this.doesGuiPauseGame) {
            this.drawDefaultBackground();
            this.drawCenteredString(this.fontRendererObj, I18n.format("multiplayer.downloadingStats", new Object[0]), this.width / 2, this.height / 2, 0xFFFFFF);
            this.drawCenteredString(this.fontRendererObj, lanSearchStates[(int)(Minecraft.getSystemTime() / 150L % (long)lanSearchStates.length)], this.width / 2, this.height / 2 + this.fontRendererObj.FONT_HEIGHT * 2, 0xFFFFFF);
        } else {
            this.displaySlot.drawScreen(n, n2, f);
            this.drawCenteredString(this.fontRendererObj, this.screenTitle, this.width / 2, 20, 0xFFFFFF);
            super.drawScreen(n, n2, f);
        }
    }

    @Override
    public void doneLoading() {
        if (this.doesGuiPauseGame) {
            this.func_175366_f();
            this.createButtons();
            this.displaySlot = this.generalStats;
            this.doesGuiPauseGame = false;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return !this.doesGuiPauseGame;
    }

    private void drawStatsScreen(int n, int n2, Item item) {
        this.drawButtonBackground(n + 1, n2 + 1);
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        this.itemRender.renderItemIntoGUI(new ItemStack(item, 1, 0), n + 2, n2 + 2);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
    }

    private void drawButtonBackground(int n, int n2) {
        this.drawSprite(n, n2, 0, 0);
    }

    private void drawSprite(int n, int n2, int n3, int n4) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(statIcons);
        float f = 0.0078125f;
        \u2603 = 0.0078125f;
        int \u26032 = 18;
        int \u26033 = 18;
        Tessellator \u26034 = Tessellator.getInstance();
        WorldRenderer \u26035 = \u26034.getWorldRenderer();
        \u26035.begin(7, DefaultVertexFormats.POSITION_TEX);
        \u26035.pos(n + 0, n2 + 18, this.zLevel).tex((float)(n3 + 0) * 0.0078125f, (float)(n4 + 18) * 0.0078125f).endVertex();
        \u26035.pos(n + 18, n2 + 18, this.zLevel).tex((float)(n3 + 18) * 0.0078125f, (float)(n4 + 18) * 0.0078125f).endVertex();
        \u26035.pos(n + 18, n2 + 0, this.zLevel).tex((float)(n3 + 18) * 0.0078125f, (float)(n4 + 0) * 0.0078125f).endVertex();
        \u26035.pos(n + 0, n2 + 0, this.zLevel).tex((float)(n3 + 0) * 0.0078125f, (float)(n4 + 0) * 0.0078125f).endVertex();
        \u26034.draw();
    }

    class StatsMobsList
    extends GuiSlot {
        private final List<EntityList.EntityEggInfo> field_148222_l;

        public StatsMobsList(Minecraft minecraft) {
            super(minecraft, GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, ((GuiStats)GuiStats.this).fontRendererObj.FONT_HEIGHT * 4);
            this.field_148222_l = Lists.newArrayList();
            this.setShowSelectionBox(false);
            for (EntityList.EntityEggInfo entityEggInfo : EntityList.entityEggs.values()) {
                if (GuiStats.this.field_146546_t.readStat(entityEggInfo.field_151512_d) <= 0 && GuiStats.this.field_146546_t.readStat(entityEggInfo.field_151513_e) <= 0) continue;
                this.field_148222_l.add(entityEggInfo);
            }
        }

        @Override
        protected int getSize() {
            return this.field_148222_l.size();
        }

        @Override
        protected void elementClicked(int n, boolean bl, int n2, int n3) {
        }

        @Override
        protected boolean isSelected(int n) {
            return false;
        }

        @Override
        protected int getContentHeight() {
            return this.getSize() * ((GuiStats)GuiStats.this).fontRendererObj.FONT_HEIGHT * 4;
        }

        @Override
        protected void drawBackground() {
            GuiStats.this.drawDefaultBackground();
        }

        @Override
        protected void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            EntityList.EntityEggInfo entityEggInfo = this.field_148222_l.get(n);
            String \u26032 = I18n.format("entity." + EntityList.getStringFromID(entityEggInfo.spawnedID) + ".name", new Object[0]);
            int \u26033 = GuiStats.this.field_146546_t.readStat(entityEggInfo.field_151512_d);
            int \u26034 = GuiStats.this.field_146546_t.readStat(entityEggInfo.field_151513_e);
            String \u26035 = I18n.format("stat.entityKills", \u26033, \u26032);
            String \u26036 = I18n.format("stat.entityKilledBy", \u26032, \u26034);
            if (\u26033 == 0) {
                \u26035 = I18n.format("stat.entityKills.none", \u26032);
            }
            if (\u26034 == 0) {
                \u26036 = I18n.format("stat.entityKilledBy.none", \u26032);
            }
            GuiStats.this.drawString(GuiStats.this.fontRendererObj, \u26032, n2 + 2 - 10, n3 + 1, 0xFFFFFF);
            GuiStats.this.drawString(GuiStats.this.fontRendererObj, \u26035, n2 + 2, n3 + 1 + ((GuiStats)GuiStats.this).fontRendererObj.FONT_HEIGHT, \u26033 == 0 ? 0x606060 : 0x909090);
            GuiStats.this.drawString(GuiStats.this.fontRendererObj, \u26036, n2 + 2, n3 + 1 + ((GuiStats)GuiStats.this).fontRendererObj.FONT_HEIGHT * 2, \u26034 == 0 ? 0x606060 : 0x909090);
        }
    }

    class StatsBlock
    extends Stats {
        public StatsBlock(Minecraft minecraft) {
            super(minecraft);
            this.statsHolder = Lists.newArrayList();
            for (StatCrafting statCrafting : StatList.objectMineStats) {
                boolean bl = false;
                int \u26032 = Item.getIdFromItem(statCrafting.func_150959_a());
                if (GuiStats.this.field_146546_t.readStat(statCrafting) > 0) {
                    bl = true;
                } else if (StatList.objectUseStats[\u26032] != null && GuiStats.this.field_146546_t.readStat(StatList.objectUseStats[\u26032]) > 0) {
                    bl = true;
                } else if (StatList.objectCraftStats[\u26032] != null && GuiStats.this.field_146546_t.readStat(StatList.objectCraftStats[\u26032]) > 0) {
                    bl = true;
                }
                if (!bl) continue;
                this.statsHolder.add(statCrafting);
            }
            this.statSorter = new Comparator<StatCrafting>(){

                @Override
                public int compare(StatCrafting statCrafting, StatCrafting statCrafting2) {
                    int n = Item.getIdFromItem(statCrafting.func_150959_a());
                    \u2603 = Item.getIdFromItem(statCrafting2.func_150959_a());
                    StatBase \u26032 = null;
                    StatBase \u26033 = null;
                    if (StatsBlock.this.field_148217_o == 2) {
                        \u26032 = StatList.mineBlockStatArray[n];
                        \u26033 = StatList.mineBlockStatArray[\u2603];
                    } else if (StatsBlock.this.field_148217_o == 0) {
                        \u26032 = StatList.objectCraftStats[n];
                        \u26033 = StatList.objectCraftStats[\u2603];
                    } else if (StatsBlock.this.field_148217_o == 1) {
                        \u26032 = StatList.objectUseStats[n];
                        \u26033 = StatList.objectUseStats[\u2603];
                    }
                    if (\u26032 != null || \u26033 != null) {
                        if (\u26032 == null) {
                            return 1;
                        }
                        if (\u26033 == null) {
                            return -1;
                        }
                        \u2603 = GuiStats.this.field_146546_t.readStat(\u26032);
                        if (\u2603 != (\u2603 = GuiStats.this.field_146546_t.readStat(\u26033))) {
                            return (\u2603 - \u2603) * StatsBlock.this.field_148215_p;
                        }
                    }
                    return n - \u2603;
                }

                @Override
                public /* synthetic */ int compare(Object object, Object object2) {
                    return this.compare((StatCrafting)object, (StatCrafting)object2);
                }
            };
        }

        @Override
        protected void drawListHeader(int n, int n2, Tessellator tessellator) {
            super.drawListHeader(n, n2, tessellator);
            if (this.field_148218_l == 0) {
                GuiStats.this.drawSprite(n + 115 - 18 + 1, n2 + 1 + 1, 18, 18);
            } else {
                GuiStats.this.drawSprite(n + 115 - 18, n2 + 1, 18, 18);
            }
            if (this.field_148218_l == 1) {
                GuiStats.this.drawSprite(n + 165 - 18 + 1, n2 + 1 + 1, 36, 18);
            } else {
                GuiStats.this.drawSprite(n + 165 - 18, n2 + 1, 36, 18);
            }
            if (this.field_148218_l == 2) {
                GuiStats.this.drawSprite(n + 215 - 18 + 1, n2 + 1 + 1, 54, 18);
            } else {
                GuiStats.this.drawSprite(n + 215 - 18, n2 + 1, 54, 18);
            }
        }

        @Override
        protected void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            StatCrafting statCrafting = this.func_148211_c(n);
            Item \u26032 = statCrafting.func_150959_a();
            GuiStats.this.drawStatsScreen(n2 + 40, n3, \u26032);
            int \u26033 = Item.getIdFromItem(\u26032);
            this.func_148209_a(StatList.objectCraftStats[\u26033], n2 + 115, n3, n % 2 == 0);
            this.func_148209_a(StatList.objectUseStats[\u26033], n2 + 165, n3, n % 2 == 0);
            this.func_148209_a(statCrafting, n2 + 215, n3, n % 2 == 0);
        }

        @Override
        protected String func_148210_b(int n) {
            if (n == 0) {
                return "stat.crafted";
            }
            if (n == 1) {
                return "stat.used";
            }
            return "stat.mined";
        }
    }

    class StatsItem
    extends Stats {
        public StatsItem(Minecraft minecraft) {
            super(minecraft);
            this.statsHolder = Lists.newArrayList();
            for (StatCrafting statCrafting : StatList.itemStats) {
                boolean bl = false;
                int \u26032 = Item.getIdFromItem(statCrafting.func_150959_a());
                if (GuiStats.this.field_146546_t.readStat(statCrafting) > 0) {
                    bl = true;
                } else if (StatList.objectBreakStats[\u26032] != null && GuiStats.this.field_146546_t.readStat(StatList.objectBreakStats[\u26032]) > 0) {
                    bl = true;
                } else if (StatList.objectCraftStats[\u26032] != null && GuiStats.this.field_146546_t.readStat(StatList.objectCraftStats[\u26032]) > 0) {
                    bl = true;
                }
                if (!bl) continue;
                this.statsHolder.add(statCrafting);
            }
            this.statSorter = new Comparator<StatCrafting>(){

                @Override
                public int compare(StatCrafting statCrafting, StatCrafting statCrafting2) {
                    int n = Item.getIdFromItem(statCrafting.func_150959_a());
                    \u2603 = Item.getIdFromItem(statCrafting2.func_150959_a());
                    StatBase \u26032 = null;
                    StatBase \u26033 = null;
                    if (StatsItem.this.field_148217_o == 0) {
                        \u26032 = StatList.objectBreakStats[n];
                        \u26033 = StatList.objectBreakStats[\u2603];
                    } else if (StatsItem.this.field_148217_o == 1) {
                        \u26032 = StatList.objectCraftStats[n];
                        \u26033 = StatList.objectCraftStats[\u2603];
                    } else if (StatsItem.this.field_148217_o == 2) {
                        \u26032 = StatList.objectUseStats[n];
                        \u26033 = StatList.objectUseStats[\u2603];
                    }
                    if (\u26032 != null || \u26033 != null) {
                        if (\u26032 == null) {
                            return 1;
                        }
                        if (\u26033 == null) {
                            return -1;
                        }
                        \u2603 = GuiStats.this.field_146546_t.readStat(\u26032);
                        if (\u2603 != (\u2603 = GuiStats.this.field_146546_t.readStat(\u26033))) {
                            return (\u2603 - \u2603) * StatsItem.this.field_148215_p;
                        }
                    }
                    return n - \u2603;
                }

                @Override
                public /* synthetic */ int compare(Object object, Object object2) {
                    return this.compare((StatCrafting)object, (StatCrafting)object2);
                }
            };
        }

        @Override
        protected void drawListHeader(int n, int n2, Tessellator tessellator) {
            super.drawListHeader(n, n2, tessellator);
            if (this.field_148218_l == 0) {
                GuiStats.this.drawSprite(n + 115 - 18 + 1, n2 + 1 + 1, 72, 18);
            } else {
                GuiStats.this.drawSprite(n + 115 - 18, n2 + 1, 72, 18);
            }
            if (this.field_148218_l == 1) {
                GuiStats.this.drawSprite(n + 165 - 18 + 1, n2 + 1 + 1, 18, 18);
            } else {
                GuiStats.this.drawSprite(n + 165 - 18, n2 + 1, 18, 18);
            }
            if (this.field_148218_l == 2) {
                GuiStats.this.drawSprite(n + 215 - 18 + 1, n2 + 1 + 1, 36, 18);
            } else {
                GuiStats.this.drawSprite(n + 215 - 18, n2 + 1, 36, 18);
            }
        }

        @Override
        protected void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            StatCrafting statCrafting = this.func_148211_c(n);
            Item \u26032 = statCrafting.func_150959_a();
            GuiStats.this.drawStatsScreen(n2 + 40, n3, \u26032);
            int \u26033 = Item.getIdFromItem(\u26032);
            this.func_148209_a(StatList.objectBreakStats[\u26033], n2 + 115, n3, n % 2 == 0);
            this.func_148209_a(StatList.objectCraftStats[\u26033], n2 + 165, n3, n % 2 == 0);
            this.func_148209_a(statCrafting, n2 + 215, n3, n % 2 == 0);
        }

        @Override
        protected String func_148210_b(int n) {
            if (n == 1) {
                return "stat.crafted";
            }
            if (n == 2) {
                return "stat.used";
            }
            return "stat.depleted";
        }
    }

    abstract class Stats
    extends GuiSlot {
        protected int field_148218_l;
        protected List<StatCrafting> statsHolder;
        protected Comparator<StatCrafting> statSorter;
        protected int field_148217_o;
        protected int field_148215_p;

        protected Stats(Minecraft minecraft) {
            super(minecraft, GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, 20);
            this.field_148218_l = -1;
            this.field_148217_o = -1;
            this.setShowSelectionBox(false);
            this.setHasListHeader(true, 20);
        }

        @Override
        protected void elementClicked(int n, boolean bl, int n2, int n3) {
        }

        @Override
        protected boolean isSelected(int n) {
            return false;
        }

        @Override
        protected void drawBackground() {
            GuiStats.this.drawDefaultBackground();
        }

        @Override
        protected void drawListHeader(int n, int n2, Tessellator tessellator) {
            if (!Mouse.isButtonDown((int)0)) {
                this.field_148218_l = -1;
            }
            if (this.field_148218_l == 0) {
                GuiStats.this.drawSprite(n + 115 - 18, n2 + 1, 0, 0);
            } else {
                GuiStats.this.drawSprite(n + 115 - 18, n2 + 1, 0, 18);
            }
            if (this.field_148218_l == 1) {
                GuiStats.this.drawSprite(n + 165 - 18, n2 + 1, 0, 0);
            } else {
                GuiStats.this.drawSprite(n + 165 - 18, n2 + 1, 0, 18);
            }
            if (this.field_148218_l == 2) {
                GuiStats.this.drawSprite(n + 215 - 18, n2 + 1, 0, 0);
            } else {
                GuiStats.this.drawSprite(n + 215 - 18, n2 + 1, 0, 18);
            }
            if (this.field_148217_o != -1) {
                int n3 = 79;
                \u2603 = 18;
                if (this.field_148217_o == 1) {
                    n3 = 129;
                } else if (this.field_148217_o == 2) {
                    n3 = 179;
                }
                if (this.field_148215_p == 1) {
                    \u2603 = 36;
                }
                GuiStats.this.drawSprite(n + n3, n2 + 1, \u2603, 0);
            }
        }

        @Override
        protected void func_148132_a(int n, int n2) {
            this.field_148218_l = -1;
            if (n >= 79 && n < 115) {
                this.field_148218_l = 0;
            } else if (n >= 129 && n < 165) {
                this.field_148218_l = 1;
            } else if (n >= 179 && n < 215) {
                this.field_148218_l = 2;
            }
            if (this.field_148218_l >= 0) {
                this.func_148212_h(this.field_148218_l);
                this.mc.getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation("gui.button.press"), 1.0f));
            }
        }

        @Override
        protected final int getSize() {
            return this.statsHolder.size();
        }

        protected final StatCrafting func_148211_c(int n) {
            return this.statsHolder.get(n);
        }

        protected abstract String func_148210_b(int var1);

        protected void func_148209_a(StatBase statBase, int n, int n2, boolean bl) {
            if (statBase != null) {
                String string = statBase.format(GuiStats.this.field_146546_t.readStat(statBase));
                GuiStats.this.drawString(GuiStats.this.fontRendererObj, string, n - GuiStats.this.fontRendererObj.getStringWidth(string), n2 + 5, bl ? 0xFFFFFF : 0x909090);
            } else {
                String string = "-";
                GuiStats.this.drawString(GuiStats.this.fontRendererObj, string, n - GuiStats.this.fontRendererObj.getStringWidth(string), n2 + 5, bl ? 0xFFFFFF : 0x909090);
            }
        }

        @Override
        protected void func_148142_b(int n, int n2) {
            if (n2 < this.top || n2 > this.bottom) {
                return;
            }
            \u2603 = this.getSlotIndexFromScreenCoords(n, n2);
            \u2603 = this.width / 2 - 92 - 16;
            if (\u2603 >= 0) {
                if (n < \u2603 + 40 || n > \u2603 + 40 + 20) {
                    return;
                }
                StatCrafting statCrafting = this.func_148211_c(\u2603);
                this.func_148213_a(statCrafting, n, n2);
            } else {
                String string = "";
                if (n >= \u2603 + 115 - 18 && n <= \u2603 + 115) {
                    string = this.func_148210_b(0);
                } else if (n >= \u2603 + 165 - 18 && n <= \u2603 + 165) {
                    string = this.func_148210_b(1);
                } else if (n >= \u2603 + 215 - 18 && n <= \u2603 + 215) {
                    string = this.func_148210_b(2);
                } else {
                    return;
                }
                string = ("" + I18n.format(string, new Object[0])).trim();
                if (string.length() > 0) {
                    int n3 = n + 12;
                    \u2603 = n2 - 12;
                    \u2603 = GuiStats.this.fontRendererObj.getStringWidth(string);
                    GuiStats.this.drawGradientRect(n3 - 3, \u2603 - 3, n3 + \u2603 + 3, \u2603 + 8 + 3, -1073741824, -1073741824);
                    GuiStats.this.fontRendererObj.drawStringWithShadow(string, n3, \u2603, -1);
                }
            }
        }

        protected void func_148213_a(StatCrafting statCrafting, int n, int n2) {
            if (statCrafting == null) {
                return;
            }
            Item item = statCrafting.func_150959_a();
            ItemStack \u26032 = new ItemStack(item);
            String \u26033 = \u26032.getUnlocalizedName();
            String \u26034 = ("" + I18n.format(\u26033 + ".name", new Object[0])).trim();
            if (\u26034.length() > 0) {
                int n3 = n + 12;
                \u2603 = n2 - 12;
                \u2603 = GuiStats.this.fontRendererObj.getStringWidth(\u26034);
                GuiStats.this.drawGradientRect(n3 - 3, \u2603 - 3, n3 + \u2603 + 3, \u2603 + 8 + 3, -1073741824, -1073741824);
                GuiStats.this.fontRendererObj.drawStringWithShadow(\u26034, n3, \u2603, -1);
            }
        }

        protected void func_148212_h(int n) {
            if (n != this.field_148217_o) {
                this.field_148217_o = n;
                this.field_148215_p = -1;
            } else if (this.field_148215_p == -1) {
                this.field_148215_p = 1;
            } else {
                this.field_148217_o = -1;
                this.field_148215_p = 0;
            }
            Collections.sort(this.statsHolder, this.statSorter);
        }
    }

    class StatsGeneral
    extends GuiSlot {
        public StatsGeneral(Minecraft minecraft) {
            super(minecraft, GuiStats.this.width, GuiStats.this.height, 32, GuiStats.this.height - 64, 10);
            this.setShowSelectionBox(false);
        }

        @Override
        protected int getSize() {
            return StatList.generalStats.size();
        }

        @Override
        protected void elementClicked(int n, boolean bl, int n2, int n3) {
        }

        @Override
        protected boolean isSelected(int n) {
            return false;
        }

        @Override
        protected int getContentHeight() {
            return this.getSize() * 10;
        }

        @Override
        protected void drawBackground() {
            GuiStats.this.drawDefaultBackground();
        }

        @Override
        protected void drawSlot(int n, int n2, int n3, int n4, int n5, int n6) {
            StatBase statBase = StatList.generalStats.get(n);
            GuiStats.this.drawString(GuiStats.this.fontRendererObj, statBase.getStatName().getUnformattedText(), n2 + 2, n3 + 1, n % 2 == 0 ? 0xFFFFFF : 0x909090);
            String \u26032 = statBase.format(GuiStats.this.field_146546_t.readStat(statBase));
            GuiStats.this.drawString(GuiStats.this.fontRendererObj, \u26032, n2 + 2 + 213 - GuiStats.this.fontRendererObj.getStringWidth(\u26032), n3 + 1, n % 2 == 0 ? 0xFFFFFF : 0x909090);
        }
    }
}

