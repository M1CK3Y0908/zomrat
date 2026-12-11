/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.client.resources;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

public abstract class ResourcePackListEntry
implements GuiListExtended.IGuiListEntry {
    private static final ResourceLocation RESOURCE_PACKS_TEXTURE = new ResourceLocation("textures/gui/resource_packs.png");
    private static final IChatComponent field_183020_d = new ChatComponentTranslation("resourcePack.incompatible", new Object[0]);
    private static final IChatComponent field_183021_e = new ChatComponentTranslation("resourcePack.incompatible.old", new Object[0]);
    private static final IChatComponent field_183022_f = new ChatComponentTranslation("resourcePack.incompatible.new", new Object[0]);
    protected final Minecraft mc;
    protected final GuiScreenResourcePacks resourcePacksGUI;

    public ResourcePackListEntry(GuiScreenResourcePacks guiScreenResourcePacks) {
        this.resourcePacksGUI = guiScreenResourcePacks;
        this.mc = Minecraft.getMinecraft();
    }

    @Override
    public void drawEntry(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean bl) {
        int n8 = this.func_183019_a();
        if (n8 != 1) {
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            Gui.drawRect(n2 - 1, n3 - 1, n2 + n4 - 9, n3 + n5 + 1, -8978432);
        }
        this.func_148313_c();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0f, 0.0f, 32, 32, 32.0f, 32.0f);
        String \u26032 = this.func_148312_b();
        String \u26033 = this.func_148311_a();
        if ((this.mc.gameSettings.touchscreen || bl) && this.func_148310_d()) {
            this.mc.getTextureManager().bindTexture(RESOURCE_PACKS_TEXTURE);
            Gui.drawRect(n2, n3, n2 + 32, n3 + 32, -1601138544);
            GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
            \u2603 = n6 - n2;
            \u2603 = n7 - n3;
            if (n8 < 1) {
                \u26032 = field_183020_d.getFormattedText();
                \u26033 = field_183021_e.getFormattedText();
            } else if (n8 > 1) {
                \u26032 = field_183020_d.getFormattedText();
                \u26033 = field_183022_f.getFormattedText();
            }
            if (this.func_148309_e()) {
                if (\u2603 < 32) {
                    Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0f, 32.0f, 32, 32, 256.0f, 256.0f);
                } else {
                    Gui.drawModalRectWithCustomSizedTexture(n2, n3, 0.0f, 0.0f, 32, 32, 256.0f, 256.0f);
                }
            } else {
                if (this.func_148308_f()) {
                    if (\u2603 < 16) {
                        Gui.drawModalRectWithCustomSizedTexture(n2, n3, 32.0f, 32.0f, 32, 32, 256.0f, 256.0f);
                    } else {
                        Gui.drawModalRectWithCustomSizedTexture(n2, n3, 32.0f, 0.0f, 32, 32, 256.0f, 256.0f);
                    }
                }
                if (this.func_148314_g()) {
                    if (\u2603 < 32 && \u2603 > 16 && \u2603 < 16) {
                        Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0f, 32.0f, 32, 32, 256.0f, 256.0f);
                    } else {
                        Gui.drawModalRectWithCustomSizedTexture(n2, n3, 96.0f, 0.0f, 32, 32, 256.0f, 256.0f);
                    }
                }
                if (this.func_148307_h()) {
                    if (\u2603 < 32 && \u2603 > 16 && \u2603 > 16) {
                        Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0f, 32.0f, 32, 32, 256.0f, 256.0f);
                    } else {
                        Gui.drawModalRectWithCustomSizedTexture(n2, n3, 64.0f, 0.0f, 32, 32, 256.0f, 256.0f);
                    }
                }
            }
        }
        if ((\u2603 = this.mc.fontRendererObj.getStringWidth(\u26032)) > 157) {
            \u26032 = this.mc.fontRendererObj.trimStringToWidth(\u26032, 157 - this.mc.fontRendererObj.getStringWidth("...")) + "...";
        }
        this.mc.fontRendererObj.drawStringWithShadow(\u26032, n2 + 32 + 2, n3 + 1, 0xFFFFFF);
        List<String> \u26034 = this.mc.fontRendererObj.listFormattedStringToWidth(\u26033, 157);
        for (\u2603 = 0; \u2603 < 2 && \u2603 < \u26034.size(); ++\u2603) {
            this.mc.fontRendererObj.drawStringWithShadow(\u26034.get(\u2603), n2 + 32 + 2, n3 + 12 + 10 * \u2603, 0x808080);
        }
    }

    protected abstract int func_183019_a();

    protected abstract String func_148311_a();

    protected abstract String func_148312_b();

    protected abstract void func_148313_c();

    protected boolean func_148310_d() {
        return true;
    }

    protected boolean func_148309_e() {
        return !this.resourcePacksGUI.hasResourcePackEntry(this);
    }

    protected boolean func_148308_f() {
        return this.resourcePacksGUI.hasResourcePackEntry(this);
    }

    protected boolean func_148314_g() {
        List<ResourcePackListEntry> list = this.resourcePacksGUI.getListContaining(this);
        int \u26032 = list.indexOf(this);
        return \u26032 > 0 && list.get(\u26032 - 1).func_148310_d();
    }

    protected boolean func_148307_h() {
        List<ResourcePackListEntry> list = this.resourcePacksGUI.getListContaining(this);
        int \u26032 = list.indexOf(this);
        return \u26032 >= 0 && \u26032 < list.size() - 1 && list.get(\u26032 + 1).func_148310_d();
    }

    @Override
    public boolean mousePressed(int n, int n2, int n3, int n4, int n52, int n6) {
        if (this.func_148310_d() && n52 <= 32) {
            int n52;
            if (this.func_148309_e()) {
                this.resourcePacksGUI.markChanged();
                \u2603 = this.func_183019_a();
                if (\u2603 != 1) {
                    String string = I18n.format("resourcePack.incompatible.confirm.title", new Object[0]);
                    \u2603 = I18n.format("resourcePack.incompatible.confirm." + (\u2603 > 1 ? "new" : "old"), new Object[0]);
                    this.mc.displayGuiScreen(new GuiYesNo(new GuiYesNoCallback(){

                        @Override
                        public void confirmClicked(boolean bl, int n) {
                            List<ResourcePackListEntry> list = ResourcePackListEntry.this.resourcePacksGUI.getListContaining(ResourcePackListEntry.this);
                            ResourcePackListEntry.this.mc.displayGuiScreen(ResourcePackListEntry.this.resourcePacksGUI);
                            if (bl) {
                                list.remove(ResourcePackListEntry.this);
                                ResourcePackListEntry.this.resourcePacksGUI.getSelectedResourcePacks().add(0, ResourcePackListEntry.this);
                            }
                        }
                    }, string, \u2603, 0));
                } else {
                    this.resourcePacksGUI.getListContaining(this).remove(this);
                    this.resourcePacksGUI.getSelectedResourcePacks().add(0, this);
                }
                return true;
            }
            if (n52 < 16 && this.func_148308_f()) {
                this.resourcePacksGUI.getListContaining(this).remove(this);
                this.resourcePacksGUI.getAvailableResourcePacks().add(0, this);
                this.resourcePacksGUI.markChanged();
                return true;
            }
            if (n52 > 16 && n6 < 16 && this.func_148314_g()) {
                List<ResourcePackListEntry> list = this.resourcePacksGUI.getListContaining(this);
                int \u26032 = list.indexOf(this);
                list.remove(this);
                list.add(\u26032 - 1, this);
                this.resourcePacksGUI.markChanged();
                return true;
            }
            if (n52 > 16 && n6 > 16 && this.func_148307_h()) {
                \u2603 = this.resourcePacksGUI.getListContaining(this);
                int \u26033 = \u2603.indexOf(this);
                \u2603.remove(this);
                \u2603.add(\u26033 + 1, this);
                this.resourcePacksGUI.markChanged();
                return true;
            }
        }
        return false;
    }

    @Override
    public void setSelected(int n, int n2, int n3) {
    }

    @Override
    public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
    }
}

