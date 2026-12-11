/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 */
package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiOptionButton;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.settings.GameSettings;

public class GuiOptionsRowList
extends GuiListExtended {
    private final List<Row> field_148184_k = Lists.newArrayList();

    public GuiOptionsRowList(Minecraft minecraft, int n, int n2, int n3, int n4, int n5, GameSettings.Options ... optionsArray) {
        super(minecraft, n, n2, n3, n4, n5);
        this.field_148163_i = false;
        for (int i = 0; i < optionsArray.length; i += 2) {
            GameSettings.Options options = optionsArray[i];
            \u2603 = i < optionsArray.length - 1 ? optionsArray[i + 1] : null;
            GuiButton \u26032 = this.func_148182_a(minecraft, n / 2 - 155, 0, options);
            GuiButton \u26033 = this.func_148182_a(minecraft, n / 2 - 155 + 160, 0, \u2603);
            this.field_148184_k.add(new Row(\u26032, \u26033));
        }
    }

    private GuiButton func_148182_a(Minecraft minecraft, int n, int n2, GameSettings.Options options) {
        if (options == null) {
            return null;
        }
        int n3 = options.returnEnumOrdinal();
        return options.getEnumFloat() ? new GuiOptionSlider(n3, n, n2, options) : new GuiOptionButton(n3, n, n2, options, minecraft.gameSettings.getKeyBinding(options));
    }

    @Override
    public Row getListEntry(int n) {
        return this.field_148184_k.get(n);
    }

    @Override
    protected int getSize() {
        return this.field_148184_k.size();
    }

    @Override
    public int getListWidth() {
        return 400;
    }

    @Override
    protected int getScrollBarX() {
        return super.getScrollBarX() + 32;
    }

    @Override
    public /* synthetic */ GuiListExtended.IGuiListEntry getListEntry(int n) {
        return this.getListEntry(n);
    }

    public static class Row
    implements GuiListExtended.IGuiListEntry {
        private final Minecraft field_148325_a = Minecraft.getMinecraft();
        private final GuiButton field_148323_b;
        private final GuiButton field_148324_c;

        public Row(GuiButton guiButton, GuiButton guiButton2) {
            this.field_148323_b = guiButton;
            this.field_148324_c = guiButton2;
        }

        @Override
        public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean bl) {
            if (this.field_148323_b != null) {
                this.field_148323_b.yPosition = n3;
                this.field_148323_b.drawButton(this.field_148325_a, n6, n7);
            }
            if (this.field_148324_c != null) {
                this.field_148324_c.yPosition = n3;
                this.field_148324_c.drawButton(this.field_148325_a, n6, n7);
            }
        }

        @Override
        public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
            if (this.field_148323_b.mousePressed(this.field_148325_a, n2, n3)) {
                if (this.field_148323_b instanceof GuiOptionButton) {
                    this.field_148325_a.gameSettings.setOptionValue(((GuiOptionButton)this.field_148323_b).returnEnumOptions(), 1);
                    this.field_148323_b.displayString = this.field_148325_a.gameSettings.getKeyBinding(GameSettings.Options.getEnumOptions(this.field_148323_b.id));
                }
                return true;
            }
            if (this.field_148324_c != null && this.field_148324_c.mousePressed(this.field_148325_a, n2, n3)) {
                if (this.field_148324_c instanceof GuiOptionButton) {
                    this.field_148325_a.gameSettings.setOptionValue(((GuiOptionButton)this.field_148324_c).returnEnumOptions(), 1);
                    this.field_148324_c.displayString = this.field_148325_a.gameSettings.getKeyBinding(GameSettings.Options.getEnumOptions(this.field_148324_c.id));
                }
                return true;
            }
            return false;
        }

        @Override
        public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
            if (this.field_148323_b != null) {
                this.field_148323_b.mouseReleased(n2, n3);
            }
            if (this.field_148324_c != null) {
                this.field_148324_c.mouseReleased(n2, n3);
            }
        }

        @Override
        public void setSelected(int n, int n2, int n3) {
        }
    }
}

