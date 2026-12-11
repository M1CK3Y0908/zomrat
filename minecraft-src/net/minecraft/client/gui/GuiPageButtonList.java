/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Objects
 *  com.google.common.base.Predicate
 *  com.google.common.base.Predicates
 *  com.google.common.collect.Lists
 */
package net.minecraft.client.gui;

import com.google.common.base.Objects;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiListButton;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlider;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.IntHashMap;

public class GuiPageButtonList
extends GuiListExtended {
    private final List<GuiEntry> field_178074_u = Lists.newArrayList();
    private final IntHashMap<Gui> field_178073_v = new IntHashMap();
    private final List<GuiTextField> field_178072_w = Lists.newArrayList();
    private final GuiListEntry[][] field_178078_x;
    private int field_178077_y;
    private GuiResponder field_178076_z;
    private Gui field_178075_A;

    public GuiPageButtonList(Minecraft minecraft, int n, int n2, int n3, int n4, int n5, GuiResponder guiResponder, GuiListEntry[] ... guiListEntryArray) {
        super(minecraft, n, n2, n3, n4, n5);
        this.field_178076_z = guiResponder;
        this.field_178078_x = guiListEntryArray;
        this.field_148163_i = false;
        this.func_178069_s();
        this.func_178055_t();
    }

    private void func_178069_s() {
        for (GuiListEntry[] guiListEntryArray : this.field_178078_x) {
            for (int i = 0; i < guiListEntryArray.length; i += 2) {
                GuiListEntry guiListEntry = guiListEntryArray[i];
                \u2603 = i < guiListEntryArray.length - 1 ? guiListEntryArray[i + 1] : null;
                Gui \u26032 = this.func_178058_a(guiListEntry, 0, \u2603 == null);
                Gui \u26033 = this.func_178058_a(\u2603, 160, guiListEntry == null);
                GuiEntry \u26034 = new GuiEntry(\u26032, \u26033);
                this.field_178074_u.add(\u26034);
                if (guiListEntry != null && \u26032 != null) {
                    this.field_178073_v.addKey(guiListEntry.func_178935_b(), \u26032);
                    if (\u26032 instanceof GuiTextField) {
                        this.field_178072_w.add((GuiTextField)\u26032);
                    }
                }
                if (\u2603 == null || \u26033 == null) continue;
                this.field_178073_v.addKey(\u2603.func_178935_b(), \u26033);
                if (!(\u26033 instanceof GuiTextField)) continue;
                this.field_178072_w.add((GuiTextField)\u26033);
            }
        }
    }

    private void func_178055_t() {
        this.field_178074_u.clear();
        for (int i = 0; i < this.field_178078_x[this.field_178077_y].length; i += 2) {
            GuiListEntry guiListEntry = this.field_178078_x[this.field_178077_y][i];
            \u2603 = i < this.field_178078_x[this.field_178077_y].length - 1 ? this.field_178078_x[this.field_178077_y][i + 1] : null;
            Gui \u26032 = this.field_178073_v.lookup(guiListEntry.func_178935_b());
            Gui \u26033 = \u2603 != null ? this.field_178073_v.lookup(\u2603.func_178935_b()) : null;
            GuiEntry \u26034 = new GuiEntry(\u26032, \u26033);
            this.field_178074_u.add(\u26034);
        }
    }

    public void func_181156_c(int n) {
        if (n == this.field_178077_y) {
            return;
        }
        \u2603 = this.field_178077_y;
        this.field_178077_y = n;
        this.func_178055_t();
        this.func_178060_e(\u2603, n);
        this.amountScrolled = 0.0f;
    }

    public int func_178059_e() {
        return this.field_178077_y;
    }

    public int func_178057_f() {
        return this.field_178078_x.length;
    }

    public Gui func_178056_g() {
        return this.field_178075_A;
    }

    public void func_178071_h() {
        if (this.field_178077_y > 0) {
            this.func_181156_c(this.field_178077_y - 1);
        }
    }

    public void func_178064_i() {
        if (this.field_178077_y < this.field_178078_x.length - 1) {
            this.func_181156_c(this.field_178077_y + 1);
        }
    }

    public Gui func_178061_c(int n) {
        return this.field_178073_v.lookup(n);
    }

    private void func_178060_e(int n, int n22) {
        int n22;
        for (GuiListEntry \u26032 : this.field_178078_x[n]) {
            if (\u26032 == null) continue;
            this.func_178066_a(this.field_178073_v.lookup(\u26032.func_178935_b()), false);
        }
        for (GuiListEntry \u26032 : this.field_178078_x[n22]) {
            if (\u26032 == null) continue;
            this.func_178066_a(this.field_178073_v.lookup(\u26032.func_178935_b()), true);
        }
    }

    private void func_178066_a(Gui gui, boolean bl) {
        if (gui instanceof GuiButton) {
            ((GuiButton)gui).visible = bl;
        } else if (gui instanceof GuiTextField) {
            ((GuiTextField)gui).setVisible(bl);
        } else if (gui instanceof GuiLabel) {
            ((GuiLabel)gui).visible = bl;
        }
    }

    private Gui func_178058_a(GuiListEntry guiListEntry, int n, boolean bl) {
        if (guiListEntry instanceof GuiSlideEntry) {
            return this.func_178067_a(this.width / 2 - 155 + n, 0, (GuiSlideEntry)guiListEntry);
        }
        if (guiListEntry instanceof GuiButtonEntry) {
            return this.func_178065_a(this.width / 2 - 155 + n, 0, (GuiButtonEntry)guiListEntry);
        }
        if (guiListEntry instanceof EditBoxEntry) {
            return this.func_178068_a(this.width / 2 - 155 + n, 0, (EditBoxEntry)guiListEntry);
        }
        if (guiListEntry instanceof GuiLabelEntry) {
            return this.func_178063_a(this.width / 2 - 155 + n, 0, (GuiLabelEntry)guiListEntry, bl);
        }
        return null;
    }

    public void func_181155_a(boolean bl) {
        for (GuiEntry guiEntry : this.field_178074_u) {
            if (guiEntry.field_178029_b instanceof GuiButton) {
                ((GuiButton)((GuiEntry)guiEntry).field_178029_b).enabled = bl;
            }
            if (!(guiEntry.field_178030_c instanceof GuiButton)) continue;
            ((GuiButton)((GuiEntry)guiEntry).field_178030_c).enabled = bl;
        }
    }

    @Override
    public boolean mouseClicked(int n, int n2, int n3) {
        boolean bl = super.mouseClicked(n, n2, n3);
        int \u26032 = this.getSlotIndexFromScreenCoords(n, n2);
        if (\u26032 >= 0) {
            GuiEntry guiEntry = this.getListEntry(\u26032);
            if (this.field_178075_A != guiEntry.field_178028_d && this.field_178075_A != null && this.field_178075_A instanceof GuiTextField) {
                ((GuiTextField)this.field_178075_A).setFocused(false);
            }
            this.field_178075_A = guiEntry.field_178028_d;
        }
        return bl;
    }

    private GuiSlider func_178067_a(int n, int n2, GuiSlideEntry guiSlideEntry) {
        GuiSlider guiSlider = new GuiSlider(this.field_178076_z, guiSlideEntry.func_178935_b(), n, n2, guiSlideEntry.func_178936_c(), guiSlideEntry.func_178943_e(), guiSlideEntry.func_178944_f(), guiSlideEntry.func_178942_g(), guiSlideEntry.func_178945_a());
        guiSlider.visible = guiSlideEntry.func_178934_d();
        return guiSlider;
    }

    private GuiListButton func_178065_a(int n, int n2, GuiButtonEntry guiButtonEntry) {
        GuiListButton guiListButton = new GuiListButton(this.field_178076_z, guiButtonEntry.func_178935_b(), n, n2, guiButtonEntry.func_178936_c(), guiButtonEntry.func_178940_a());
        guiListButton.visible = guiButtonEntry.func_178934_d();
        return guiListButton;
    }

    private GuiTextField func_178068_a(int n, int n2, EditBoxEntry editBoxEntry) {
        GuiTextField guiTextField = new GuiTextField(editBoxEntry.func_178935_b(), this.mc.fontRendererObj, n, n2, 150, 20);
        guiTextField.setText(editBoxEntry.func_178936_c());
        guiTextField.func_175207_a(this.field_178076_z);
        guiTextField.setVisible(editBoxEntry.func_178934_d());
        guiTextField.setValidator(editBoxEntry.func_178950_a());
        return guiTextField;
    }

    private GuiLabel func_178063_a(int n, int n2, GuiLabelEntry guiLabelEntry, boolean bl) {
        GuiLabel guiLabel = bl ? new GuiLabel(this.mc.fontRendererObj, guiLabelEntry.func_178935_b(), n, n2, this.width - n * 2, 20, -1) : new GuiLabel(this.mc.fontRendererObj, guiLabelEntry.func_178935_b(), n, n2, 150, 20, -1);
        guiLabel.visible = guiLabelEntry.func_178934_d();
        guiLabel.func_175202_a(guiLabelEntry.func_178936_c());
        guiLabel.setCentered();
        return guiLabel;
    }

    public void func_178062_a(char c, int n) {
        if (!(this.field_178075_A instanceof GuiTextField)) {
            return;
        }
        GuiTextField \u26035 = (GuiTextField)this.field_178075_A;
        if (GuiScreen.isKeyComboCtrlV(n)) {
            String string = GuiScreen.getClipboardString();
            String[] \u26032 = string.split(";");
            int \u26033 = \u2603 = this.field_178072_w.indexOf(this.field_178075_A);
            for (String string2 : \u26032) {
                this.field_178072_w.get(\u26033).setText(string2);
                \u26033 = \u26033 == this.field_178072_w.size() - 1 ? 0 : ++\u26033;
                if (\u26033 == \u2603) break;
            }
            return;
        }
        if (n == 15) {
            \u26035.setFocused(false);
            int \u26034 = this.field_178072_w.indexOf(this.field_178075_A);
            \u26034 = GuiScreen.isShiftKeyDown() ? (\u26034 == 0 ? this.field_178072_w.size() - 1 : --\u26034) : (\u26034 == this.field_178072_w.size() - 1 ? 0 : ++\u26034);
            this.field_178075_A = this.field_178072_w.get(\u26034);
            \u26035 = (GuiTextField)this.field_178075_A;
            \u26035.setFocused(true);
            int \u26036 = \u26035.yPosition + this.slotHeight;
            int \u26037 = \u26035.yPosition;
            if (\u26036 > this.bottom) {
                this.amountScrolled += (float)(\u26036 - this.bottom);
            } else if (\u26037 < this.top) {
                this.amountScrolled = \u26037;
            }
        } else {
            \u26035.textboxKeyTyped(c, n);
        }
    }

    @Override
    public GuiEntry getListEntry(int n) {
        return this.field_178074_u.get(n);
    }

    @Override
    public int getSize() {
        return this.field_178074_u.size();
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

    public static interface GuiResponder {
        public void func_175321_a(int var1, boolean var2);

        public void onTick(int var1, float var2);

        public void func_175319_a(int var1, String var2);
    }

    public static class GuiLabelEntry
    extends GuiListEntry {
        public GuiLabelEntry(int n, String string, boolean bl) {
            super(n, string, bl);
        }
    }

    public static class EditBoxEntry
    extends GuiListEntry {
        private final Predicate<String> field_178951_a;

        public EditBoxEntry(int n, String string, boolean bl, Predicate<String> predicate) {
            super(n, string, bl);
            this.field_178951_a = (Predicate)Objects.firstNonNull(predicate, (Object)Predicates.alwaysTrue());
        }

        public Predicate<String> func_178950_a() {
            return this.field_178951_a;
        }
    }

    public static class GuiButtonEntry
    extends GuiListEntry {
        private final boolean field_178941_a;

        public GuiButtonEntry(int n, String string, boolean bl, boolean bl2) {
            super(n, string, bl);
            this.field_178941_a = bl2;
        }

        public boolean func_178940_a() {
            return this.field_178941_a;
        }
    }

    public static class GuiSlideEntry
    extends GuiListEntry {
        private final GuiSlider.FormatHelper field_178949_a;
        private final float field_178947_b;
        private final float field_178948_c;
        private final float field_178946_d;

        public GuiSlideEntry(int n, String string, boolean bl, GuiSlider.FormatHelper formatHelper, float f, float f2, float f3) {
            super(n, string, bl);
            this.field_178949_a = formatHelper;
            this.field_178947_b = f;
            this.field_178948_c = f2;
            this.field_178946_d = f3;
        }

        public GuiSlider.FormatHelper func_178945_a() {
            return this.field_178949_a;
        }

        public float func_178943_e() {
            return this.field_178947_b;
        }

        public float func_178944_f() {
            return this.field_178948_c;
        }

        public float func_178942_g() {
            return this.field_178946_d;
        }
    }

    public static class GuiListEntry {
        private final int field_178939_a;
        private final String field_178937_b;
        private final boolean field_178938_c;

        public GuiListEntry(int n, String string, boolean bl) {
            this.field_178939_a = n;
            this.field_178937_b = string;
            this.field_178938_c = bl;
        }

        public int func_178935_b() {
            return this.field_178939_a;
        }

        public String func_178936_c() {
            return this.field_178937_b;
        }

        public boolean func_178934_d() {
            return this.field_178938_c;
        }
    }

    public static class GuiEntry
    implements GuiListExtended.IGuiListEntry {
        private final Minecraft field_178031_a = Minecraft.getMinecraft();
        private final Gui field_178029_b;
        private final Gui field_178030_c;
        private Gui field_178028_d;

        public GuiEntry(Gui gui, Gui gui2) {
            this.field_178029_b = gui;
            this.field_178030_c = gui2;
        }

        public Gui func_178022_a() {
            return this.field_178029_b;
        }

        public Gui func_178021_b() {
            return this.field_178030_c;
        }

        @Override
        public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean bl) {
            this.func_178017_a(this.field_178029_b, n3, n6, n7, false);
            this.func_178017_a(this.field_178030_c, n3, n6, n7, false);
        }

        private void func_178017_a(Gui gui, int n, int n2, int n3, boolean bl) {
            if (gui == null) {
                return;
            }
            if (gui instanceof GuiButton) {
                this.func_178024_a((GuiButton)gui, n, n2, n3, bl);
            } else if (gui instanceof GuiTextField) {
                this.func_178027_a((GuiTextField)gui, n, bl);
            } else if (gui instanceof GuiLabel) {
                this.func_178025_a((GuiLabel)gui, n, n2, n3, bl);
            }
        }

        private void func_178024_a(GuiButton guiButton, int n, int n2, int n3, boolean bl) {
            guiButton.yPosition = n;
            if (!bl) {
                guiButton.drawButton(this.field_178031_a, n2, n3);
            }
        }

        private void func_178027_a(GuiTextField guiTextField, int n, boolean bl) {
            guiTextField.yPosition = n;
            if (!bl) {
                guiTextField.drawTextBox();
            }
        }

        private void func_178025_a(GuiLabel guiLabel, int n, int n2, int n3, boolean bl) {
            guiLabel.field_146174_h = n;
            if (!bl) {
                guiLabel.drawLabel(this.field_178031_a, n2, n3);
            }
        }

        @Override
        public void setSelected(int n, int n2, int n3) {
            this.func_178017_a(this.field_178029_b, n3, 0, 0, true);
            this.func_178017_a(this.field_178030_c, n3, 0, 0, true);
        }

        @Override
        public boolean mousePressed(int n, int n2, int n3, int n4, int n5, int n6) {
            boolean bl = this.func_178026_a(this.field_178029_b, n2, n3, n4);
            \u2603 = this.func_178026_a(this.field_178030_c, n2, n3, n4);
            return bl || \u2603;
        }

        private boolean func_178026_a(Gui gui, int n, int n2, int n3) {
            if (gui == null) {
                return false;
            }
            if (gui instanceof GuiButton) {
                return this.func_178023_a((GuiButton)gui, n, n2, n3);
            }
            if (gui instanceof GuiTextField) {
                this.func_178018_a((GuiTextField)gui, n, n2, n3);
            }
            return false;
        }

        private boolean func_178023_a(GuiButton guiButton, int n, int n2, int n3) {
            boolean bl = guiButton.mousePressed(this.field_178031_a, n, n2);
            if (bl) {
                this.field_178028_d = guiButton;
            }
            return bl;
        }

        private void func_178018_a(GuiTextField guiTextField, int n, int n2, int n3) {
            guiTextField.mouseClicked(n, n2, n3);
            if (guiTextField.isFocused()) {
                this.field_178028_d = guiTextField;
            }
        }

        @Override
        public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
            this.func_178016_b(this.field_178029_b, n2, n3, n4);
            this.func_178016_b(this.field_178030_c, n2, n3, n4);
        }

        private void func_178016_b(Gui gui, int n, int n2, int n3) {
            if (gui == null) {
                return;
            }
            if (gui instanceof GuiButton) {
                this.func_178019_b((GuiButton)gui, n, n2, n3);
            }
        }

        private void func_178019_b(GuiButton guiButton, int n, int n2, int n3) {
            guiButton.mouseReleased(n, n2);
        }
    }
}

