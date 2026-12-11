/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  org.lwjgl.input.Keyboard
 *  org.lwjgl.input.Mouse
 */
package net.minecraft.client.gui.inventory;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.gui.inventory.CreativeCrafting;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class GuiContainerCreative
extends InventoryEffectRenderer {
    private static final ResourceLocation creativeInventoryTabs = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
    private static InventoryBasic field_147060_v = new InventoryBasic("tmp", true, 45);
    private static int selectedTabIndex = CreativeTabs.tabBlock.getTabIndex();
    private float currentScroll;
    private boolean isScrolling;
    private boolean wasClicking;
    private GuiTextField searchField;
    private List<Slot> field_147063_B;
    private Slot field_147064_C;
    private boolean field_147057_D;
    private CreativeCrafting field_147059_E;

    public GuiContainerCreative(EntityPlayer entityPlayer) {
        super(new ContainerCreative(entityPlayer));
        entityPlayer.openContainer = this.inventorySlots;
        this.allowUserInput = true;
        this.ySize = 136;
        this.xSize = 195;
    }

    @Override
    public void updateScreen() {
        if (!this.mc.playerController.isInCreativeMode()) {
            this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
        }
        this.updateActivePotionEffects();
    }

    @Override
    protected void handleMouseClick(Slot slot2, int n, int n22, int n32) {
        this.field_147057_D = true;
        boolean bl = n32 == 1;
        int n4 = n32 = n == -999 && n32 == 0 ? 4 : n32;
        if (slot2 != null || selectedTabIndex == CreativeTabs.tabInventory.getTabIndex() || n32 == 5) {
            int n32;
            Slot slot2;
            if (slot2 == this.field_147064_C && bl) {
                for (int i = 0; i < this.mc.thePlayer.inventoryContainer.getInventory().size(); ++i) {
                    this.mc.playerController.sendSlotPacket(null, i);
                }
            } else if (selectedTabIndex == CreativeTabs.tabInventory.getTabIndex()) {
                if (slot2 == this.field_147064_C) {
                    this.mc.thePlayer.inventory.setItemStack(null);
                } else if (n32 == 4 && slot2 != null && slot2.getHasStack()) {
                    ItemStack itemStack = slot2.decrStackSize(n22 == 0 ? 1 : slot2.getStack().getMaxStackSize());
                    this.mc.thePlayer.dropPlayerItemWithRandomChoice(itemStack, true);
                    this.mc.playerController.sendPacketDropItem(itemStack);
                } else if (n32 == 4 && this.mc.thePlayer.inventory.getItemStack() != null) {
                    this.mc.thePlayer.dropPlayerItemWithRandomChoice(this.mc.thePlayer.inventory.getItemStack(), true);
                    this.mc.playerController.sendPacketDropItem(this.mc.thePlayer.inventory.getItemStack());
                    this.mc.thePlayer.inventory.setItemStack(null);
                } else {
                    this.mc.thePlayer.inventoryContainer.slotClick(slot2 == null ? n : ((CreativeSlot)((CreativeSlot)slot2)).slot.slotNumber, n22, n32, this.mc.thePlayer);
                    this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
                }
            } else if (n32 != 5 && slot2.inventory == field_147060_v) {
                InventoryPlayer inventoryPlayer = this.mc.thePlayer.inventory;
                ItemStack \u26032 = inventoryPlayer.getItemStack();
                ItemStack \u26033 = slot2.getStack();
                if (n32 == 2) {
                    if (\u26033 != null && n22 >= 0 && n22 < 9) {
                        ItemStack itemStack = \u26033.copy();
                        itemStack.stackSize = itemStack.getMaxStackSize();
                        this.mc.thePlayer.inventory.setInventorySlotContents(n22, itemStack);
                        this.mc.thePlayer.inventoryContainer.detectAndSendChanges();
                    }
                    return;
                }
                if (n32 == 3) {
                    if (inventoryPlayer.getItemStack() == null && slot2.getHasStack()) {
                        ItemStack itemStack = slot2.getStack().copy();
                        itemStack.stackSize = itemStack.getMaxStackSize();
                        inventoryPlayer.setItemStack(itemStack);
                    }
                    return;
                }
                if (n32 == 4) {
                    if (\u26033 != null) {
                        ItemStack itemStack = \u26033.copy();
                        itemStack.stackSize = n22 == 0 ? 1 : itemStack.getMaxStackSize();
                        this.mc.thePlayer.dropPlayerItemWithRandomChoice(itemStack, true);
                        this.mc.playerController.sendPacketDropItem(itemStack);
                    }
                    return;
                }
                if (\u26032 != null && \u26033 != null && \u26032.isItemEqual(\u26033)) {
                    int n22;
                    if (n22 == 0) {
                        if (bl) {
                            \u26032.stackSize = \u26032.getMaxStackSize();
                        } else if (\u26032.stackSize < \u26032.getMaxStackSize()) {
                            ++\u26032.stackSize;
                        }
                    } else if (\u26032.stackSize <= 1) {
                        inventoryPlayer.setItemStack(null);
                    } else {
                        --\u26032.stackSize;
                    }
                } else if (\u26033 == null || \u26032 != null) {
                    inventoryPlayer.setItemStack(null);
                } else {
                    inventoryPlayer.setItemStack(ItemStack.copyItemStack(\u26033));
                    \u26032 = inventoryPlayer.getItemStack();
                    if (bl) {
                        \u26032.stackSize = \u26032.getMaxStackSize();
                    }
                }
            } else {
                this.inventorySlots.slotClick(slot2 == null ? n : slot2.slotNumber, n22, n32, this.mc.thePlayer);
                if (Container.getDragEvent(n22) == 2) {
                    for (int i = 0; i < 9; ++i) {
                        this.mc.playerController.sendSlotPacket(this.inventorySlots.getSlot(45 + i).getStack(), 36 + i);
                    }
                } else if (slot2 != null) {
                    ItemStack itemStack = this.inventorySlots.getSlot(slot2.slotNumber).getStack();
                    this.mc.playerController.sendSlotPacket(itemStack, slot2.slotNumber - this.inventorySlots.inventorySlots.size() + 9 + 36);
                }
            }
        } else {
            InventoryPlayer inventoryPlayer = this.mc.thePlayer.inventory;
            if (inventoryPlayer.getItemStack() != null) {
                if (n22 == 0) {
                    this.mc.thePlayer.dropPlayerItemWithRandomChoice(inventoryPlayer.getItemStack(), true);
                    this.mc.playerController.sendPacketDropItem(inventoryPlayer.getItemStack());
                    inventoryPlayer.setItemStack(null);
                }
                if (n22 == 1) {
                    ItemStack itemStack = inventoryPlayer.getItemStack().splitStack(1);
                    this.mc.thePlayer.dropPlayerItemWithRandomChoice(itemStack, true);
                    this.mc.playerController.sendPacketDropItem(itemStack);
                    if (inventoryPlayer.getItemStack().stackSize == 0) {
                        inventoryPlayer.setItemStack(null);
                    }
                }
            }
        }
    }

    @Override
    protected void updateActivePotionEffects() {
        int n = this.guiLeft;
        super.updateActivePotionEffects();
        if (this.searchField != null && this.guiLeft != n) {
            this.searchField.xPosition = this.guiLeft + 82;
        }
    }

    @Override
    public void initGui() {
        if (this.mc.playerController.isInCreativeMode()) {
            super.initGui();
            this.buttonList.clear();
            Keyboard.enableRepeatEvents((boolean)true);
            this.searchField = new GuiTextField(0, this.fontRendererObj, this.guiLeft + 82, this.guiTop + 6, 89, this.fontRendererObj.FONT_HEIGHT);
            this.searchField.setMaxStringLength(15);
            this.searchField.setEnableBackgroundDrawing(false);
            this.searchField.setVisible(false);
            this.searchField.setTextColor(0xFFFFFF);
            int n = selectedTabIndex;
            selectedTabIndex = -1;
            this.setCurrentCreativeTab(CreativeTabs.creativeTabArray[n]);
            this.field_147059_E = new CreativeCrafting(this.mc);
            this.mc.thePlayer.inventoryContainer.onCraftGuiOpened(this.field_147059_E);
        } else {
            this.mc.displayGuiScreen(new GuiInventory(this.mc.thePlayer));
        }
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        if (this.mc.thePlayer != null && this.mc.thePlayer.inventory != null) {
            this.mc.thePlayer.inventoryContainer.removeCraftingFromCrafters(this.field_147059_E);
        }
        Keyboard.enableRepeatEvents((boolean)false);
    }

    @Override
    protected void keyTyped(char c, int n) {
        if (selectedTabIndex != CreativeTabs.tabAllSearch.getTabIndex()) {
            if (GameSettings.isKeyDown(this.mc.gameSettings.keyBindChat)) {
                this.setCurrentCreativeTab(CreativeTabs.tabAllSearch);
            } else {
                super.keyTyped(c, n);
            }
            return;
        }
        if (this.field_147057_D) {
            this.field_147057_D = false;
            this.searchField.setText("");
        }
        if (this.checkHotbarKeys(n)) {
            return;
        }
        if (this.searchField.textboxKeyTyped(c, n)) {
            this.updateCreativeSearch();
        } else {
            super.keyTyped(c, n);
        }
    }

    private void updateCreativeSearch() {
        ContainerCreative containerCreative = (ContainerCreative)this.inventorySlots;
        containerCreative.itemList.clear();
        for (Item item : Item.itemRegistry) {
            if (item == null || item.getCreativeTab() == null) continue;
            item.getSubItems(item, null, containerCreative.itemList);
        }
        for (Enchantment enchantment : Enchantment.enchantmentsBookList) {
            if (enchantment == null || enchantment.type == null) continue;
            Items.enchanted_book.getAll(enchantment, containerCreative.itemList);
        }
        Iterator<ItemStack> \u26032 = containerCreative.itemList.iterator();
        String \u26033 = this.searchField.getText().toLowerCase();
        while (\u26032.hasNext()) {
            ItemStack itemStack = (ItemStack)\u26032.next();
            boolean \u26034 = false;
            for (String string : itemStack.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips)) {
                if (!EnumChatFormatting.getTextWithoutFormattingCodes(string).toLowerCase().contains(\u26033)) continue;
                \u26034 = true;
                break;
            }
            if (\u26034) continue;
            \u26032.remove();
        }
        this.currentScroll = 0.0f;
        containerCreative.scrollTo(0.0f);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int n, int n2) {
        CreativeTabs creativeTabs = CreativeTabs.creativeTabArray[selectedTabIndex];
        if (creativeTabs.drawInForegroundOfTab()) {
            GlStateManager.disableBlend();
            this.fontRendererObj.drawString(I18n.format(creativeTabs.getTranslatedTabLabel(), new Object[0]), 8, 6, 0x404040);
        }
    }

    @Override
    protected void mouseClicked(int n4, int n2, int n3) {
        int n4;
        if (n3 == 0) {
            \u2603 = n4 - this.guiLeft;
            \u2603 = n2 - this.guiTop;
            for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
                if (!this.func_147049_a(creativeTabs, \u2603, \u2603)) continue;
                return;
            }
        }
        super.mouseClicked(n4, n2, n3);
    }

    @Override
    protected void mouseReleased(int n4, int n2, int n3) {
        int n4;
        if (n3 == 0) {
            \u2603 = n4 - this.guiLeft;
            \u2603 = n2 - this.guiTop;
            for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
                if (!this.func_147049_a(creativeTabs, \u2603, \u2603)) continue;
                this.setCurrentCreativeTab(creativeTabs);
                return;
            }
        }
        super.mouseReleased(n4, n2, n3);
    }

    private boolean needsScrollBars() {
        return selectedTabIndex != CreativeTabs.tabInventory.getTabIndex() && CreativeTabs.creativeTabArray[selectedTabIndex].shouldHidePlayerInventory() && ((ContainerCreative)this.inventorySlots).func_148328_e();
    }

    private void setCurrentCreativeTab(CreativeTabs creativeTabs) {
        int n = selectedTabIndex;
        selectedTabIndex = creativeTabs.getTabIndex();
        ContainerCreative \u26032 = (ContainerCreative)this.inventorySlots;
        this.dragSplittingSlots.clear();
        \u26032.itemList.clear();
        creativeTabs.displayAllReleventItems(\u26032.itemList);
        if (creativeTabs == CreativeTabs.tabInventory) {
            Container container = this.mc.thePlayer.inventoryContainer;
            if (this.field_147063_B == null) {
                this.field_147063_B = \u26032.inventorySlots;
            }
            \u26032.inventorySlots = Lists.newArrayList();
            for (int i = 0; i < container.inventorySlots.size(); ++i) {
                CreativeSlot creativeSlot = new CreativeSlot(container.inventorySlots.get(i), i);
                \u26032.inventorySlots.add(creativeSlot);
                if (i >= 5 && i < 9) {
                    int n2 = i - 5;
                    \u2603 = n2 / 2;
                    \u2603 = n2 % 2;
                    creativeSlot.xDisplayPosition = 9 + \u2603 * 54;
                    creativeSlot.yDisplayPosition = 6 + \u2603 * 27;
                    continue;
                }
                if (i >= 0 && i < 5) {
                    creativeSlot.yDisplayPosition = -2000;
                    creativeSlot.xDisplayPosition = -2000;
                    continue;
                }
                if (i >= container.inventorySlots.size()) continue;
                n2 = i - 9;
                \u2603 = n2 % 9;
                \u2603 = n2 / 9;
                creativeSlot.xDisplayPosition = 9 + \u2603 * 18;
                creativeSlot.yDisplayPosition = i >= 36 ? 112 : 54 + \u2603 * 18;
            }
            this.field_147064_C = new Slot(field_147060_v, 0, 173, 112);
            \u26032.inventorySlots.add(this.field_147064_C);
        } else if (n == CreativeTabs.tabInventory.getTabIndex()) {
            \u26032.inventorySlots = this.field_147063_B;
            this.field_147063_B = null;
        }
        if (this.searchField != null) {
            if (creativeTabs == CreativeTabs.tabAllSearch) {
                this.searchField.setVisible(true);
                this.searchField.setCanLoseFocus(false);
                this.searchField.setFocused(true);
                this.searchField.setText("");
                this.updateCreativeSearch();
            } else {
                this.searchField.setVisible(false);
                this.searchField.setCanLoseFocus(true);
                this.searchField.setFocused(false);
            }
        }
        this.currentScroll = 0.0f;
        \u26032.scrollTo(0.0f);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int n = Mouse.getEventDWheel();
        if (n != 0 && this.needsScrollBars()) {
            \u2603 = ((ContainerCreative)this.inventorySlots).itemList.size() / 9 - 5;
            if (n > 0) {
                n = 1;
            }
            if (n < 0) {
                n = -1;
            }
            this.currentScroll = (float)((double)this.currentScroll - (double)n / (double)\u2603);
            this.currentScroll = MathHelper.clamp_float(this.currentScroll, 0.0f, 1.0f);
            ((ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
        }
    }

    @Override
    public void drawScreen(int n3, int n2, float f) {
        int n3;
        boolean bl = Mouse.isButtonDown((int)0);
        int \u26032 = this.guiLeft;
        int \u26033 = this.guiTop;
        int \u26034 = \u26032 + 175;
        int \u26035 = \u26033 + 18;
        int \u26036 = \u26034 + 14;
        int \u26037 = \u26035 + 112;
        if (!this.wasClicking && bl && n3 >= \u26034 && n2 >= \u26035 && n3 < \u26036 && n2 < \u26037) {
            this.isScrolling = this.needsScrollBars();
        }
        if (!bl) {
            this.isScrolling = false;
        }
        this.wasClicking = bl;
        if (this.isScrolling) {
            this.currentScroll = ((float)(n2 - \u26035) - 7.5f) / ((float)(\u26037 - \u26035) - 15.0f);
            this.currentScroll = MathHelper.clamp_float(this.currentScroll, 0.0f, 1.0f);
            ((ContainerCreative)this.inventorySlots).scrollTo(this.currentScroll);
        }
        super.drawScreen(n3, n2, f);
        for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
            if (this.renderCreativeInventoryHoveringText(creativeTabs, n3, n2)) break;
        }
        if (this.field_147064_C != null && selectedTabIndex == CreativeTabs.tabInventory.getTabIndex() && this.isPointInRegion(this.field_147064_C.xDisplayPosition, this.field_147064_C.yDisplayPosition, 16, 16, n3, n2)) {
            this.drawCreativeTabHoveringText(I18n.format("inventory.binSlot", new Object[0]), n3, n2);
        }
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableLighting();
    }

    @Override
    protected void renderToolTip(ItemStack itemStack2, int n, int n2) {
        if (selectedTabIndex == CreativeTabs.tabAllSearch.getTabIndex()) {
            List<String> list = itemStack2.getTooltip(this.mc.thePlayer, this.mc.gameSettings.advancedItemTooltips);
            CreativeTabs \u26032 = itemStack2.getItem().getCreativeTab();
            if (\u26032 == null && itemStack2.getItem() == Items.enchanted_book && (\u2603 = EnchantmentHelper.getEnchantments(itemStack2)).size() == 1) {
                Enchantment enchantment = Enchantment.getEnchantmentById(\u2603.keySet().iterator().next());
                for (CreativeTabs creativeTabs : CreativeTabs.creativeTabArray) {
                    if (!creativeTabs.hasRelevantEnchantmentType(enchantment.type)) continue;
                    \u26032 = creativeTabs;
                    break;
                }
            }
            if (\u26032 != null) {
                list.add(1, "" + (Object)((Object)EnumChatFormatting.BOLD) + (Object)((Object)EnumChatFormatting.BLUE) + I18n.format(\u26032.getTranslatedTabLabel(), new Object[0]));
            }
            for (int i = 0; i < list.size(); ++i) {
                if (i == 0) {
                    list.set(i, (Object)((Object)itemStack2.getRarity().rarityColor) + list.get(i));
                    continue;
                }
                list.set(i, (Object)((Object)EnumChatFormatting.GRAY) + list.get(i));
            }
            this.drawHoveringText(list, n, n2);
        } else {
            ItemStack itemStack2;
            super.renderToolTip(itemStack2, n, n2);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float f, int n, int n2) {
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        RenderHelper.enableGUIStandardItemLighting();
        CreativeTabs creativeTabs = CreativeTabs.creativeTabArray[selectedTabIndex];
        for (CreativeTabs creativeTabs2 : CreativeTabs.creativeTabArray) {
            this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
            if (creativeTabs2.getTabIndex() == selectedTabIndex) continue;
            this.func_147051_a(creativeTabs2);
        }
        this.mc.getTextureManager().bindTexture(new ResourceLocation("textures/gui/container/creative_inventory/tab_" + creativeTabs.getBackgroundImageName()));
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        this.searchField.drawTextBox();
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        int \u26032 = this.guiLeft + 175;
        int \u26033 = this.guiTop + 18;
        int \u26034 = \u26033 + 112;
        this.mc.getTextureManager().bindTexture(creativeInventoryTabs);
        if (creativeTabs.shouldHidePlayerInventory()) {
            this.drawTexturedModalRect(\u26032, \u26033 + (int)((float)(\u26034 - \u26033 - 17) * this.currentScroll), 232 + (this.needsScrollBars() ? 0 : 12), 0, 12, 15);
        }
        this.func_147051_a(creativeTabs);
        if (creativeTabs == CreativeTabs.tabInventory) {
            GuiInventory.drawEntityOnScreen(this.guiLeft + 43, this.guiTop + 45, 20, this.guiLeft + 43 - n, this.guiTop + 45 - 30 - n2, this.mc.thePlayer);
        }
    }

    protected boolean func_147049_a(CreativeTabs creativeTabs, int n, int n2) {
        \u2603 = creativeTabs.getTabColumn();
        \u2603 = 28 * \u2603;
        \u2603 = 0;
        if (\u2603 == 5) {
            \u2603 = this.xSize - 28 + 2;
        } else if (\u2603 > 0) {
            \u2603 += \u2603;
        }
        \u2603 = creativeTabs.isTabInFirstRow() ? (\u2603 -= 32) : (\u2603 += this.ySize);
        return n >= \u2603 && n <= \u2603 + 28 && n2 >= \u2603 && n2 <= \u2603 + 32;
    }

    protected boolean renderCreativeInventoryHoveringText(CreativeTabs creativeTabs, int n, int n2) {
        \u2603 = creativeTabs.getTabColumn();
        \u2603 = 28 * \u2603;
        \u2603 = 0;
        if (\u2603 == 5) {
            \u2603 = this.xSize - 28 + 2;
        } else if (\u2603 > 0) {
            \u2603 += \u2603;
        }
        \u2603 = creativeTabs.isTabInFirstRow() ? (\u2603 -= 32) : (\u2603 += this.ySize);
        if (this.isPointInRegion(\u2603 + 3, \u2603 + 3, 23, 27, n, n2)) {
            this.drawCreativeTabHoveringText(I18n.format(creativeTabs.getTranslatedTabLabel(), new Object[0]), n, n2);
            return true;
        }
        return false;
    }

    protected void func_147051_a(CreativeTabs creativeTabs) {
        boolean bl = creativeTabs.getTabIndex() == selectedTabIndex;
        \u2603 = creativeTabs.isTabInFirstRow();
        int \u26032 = creativeTabs.getTabColumn();
        int \u26033 = \u26032 * 28;
        int \u26034 = 0;
        int \u26035 = this.guiLeft + 28 * \u26032;
        int \u26036 = this.guiTop;
        int \u26037 = 32;
        if (bl) {
            \u26034 += 32;
        }
        if (\u26032 == 5) {
            \u26035 = this.guiLeft + this.xSize - 28;
        } else if (\u26032 > 0) {
            \u26035 += \u26032;
        }
        if (\u2603) {
            \u26036 -= 28;
        } else {
            \u26034 += 64;
            \u26036 += this.ySize - 4;
        }
        GlStateManager.disableLighting();
        this.drawTexturedModalRect(\u26035, \u26036, \u26033, \u26034, 28, \u26037);
        this.zLevel = 100.0f;
        this.itemRender.zLevel = 100.0f;
        int n = \u2603 ? 1 : -1;
        GlStateManager.enableLighting();
        GlStateManager.enableRescaleNormal();
        ItemStack \u26038 = creativeTabs.getIconItemStack();
        this.itemRender.renderItemAndEffectIntoGUI(\u26038, \u26035 += 6, \u26036 += 8 + n);
        this.itemRender.renderItemOverlays(this.fontRendererObj, \u26038, \u26035, \u26036);
        GlStateManager.disableLighting();
        this.itemRender.zLevel = 0.0f;
        this.zLevel = 0.0f;
    }

    @Override
    protected void actionPerformed(GuiButton guiButton) {
        if (guiButton.id == 0) {
            this.mc.displayGuiScreen(new GuiAchievements(this, this.mc.thePlayer.getStatFileWriter()));
        }
        if (guiButton.id == 1) {
            this.mc.displayGuiScreen(new GuiStats(this, this.mc.thePlayer.getStatFileWriter()));
        }
    }

    public int getSelectedTabIndex() {
        return selectedTabIndex;
    }

    class CreativeSlot
    extends Slot {
        private final Slot slot;

        public CreativeSlot(Slot slot, int n) {
            super(slot.inventory, n, 0, 0);
            this.slot = slot;
        }

        @Override
        public void onPickupFromSlot(EntityPlayer entityPlayer, ItemStack itemStack) {
            this.slot.onPickupFromSlot(entityPlayer, itemStack);
        }

        @Override
        public boolean isItemValid(ItemStack itemStack) {
            return this.slot.isItemValid(itemStack);
        }

        @Override
        public ItemStack getStack() {
            return this.slot.getStack();
        }

        @Override
        public boolean getHasStack() {
            return this.slot.getHasStack();
        }

        @Override
        public void putStack(ItemStack itemStack) {
            this.slot.putStack(itemStack);
        }

        @Override
        public void onSlotChanged() {
            this.slot.onSlotChanged();
        }

        @Override
        public int getSlotStackLimit() {
            return this.slot.getSlotStackLimit();
        }

        @Override
        public int getItemStackLimit(ItemStack itemStack) {
            return this.slot.getItemStackLimit(itemStack);
        }

        @Override
        public String getSlotTexture() {
            return this.slot.getSlotTexture();
        }

        @Override
        public ItemStack decrStackSize(int n) {
            return this.slot.decrStackSize(n);
        }

        @Override
        public boolean isHere(IInventory iInventory, int n) {
            return this.slot.isHere(iInventory, n);
        }
    }

    static class ContainerCreative
    extends Container {
        public List<ItemStack> itemList = Lists.newArrayList();

        public ContainerCreative(EntityPlayer entityPlayer) {
            int n;
            InventoryPlayer inventoryPlayer = entityPlayer.inventory;
            for (n = 0; n < 5; ++n) {
                for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                    this.addSlotToContainer(new Slot(field_147060_v, n * 9 + \u2603, 9 + \u2603 * 18, 18 + n * 18));
                }
            }
            for (n = 0; n < 9; ++n) {
                this.addSlotToContainer(new Slot(inventoryPlayer, n, 9 + n * 18, 112));
            }
            this.scrollTo(0.0f);
        }

        @Override
        public boolean canInteractWith(EntityPlayer entityPlayer) {
            return true;
        }

        public void scrollTo(float f) {
            int n = (this.itemList.size() + 9 - 1) / 9 - 5;
            \u2603 = (int)((double)(f * (float)n) + 0.5);
            if (\u2603 < 0) {
                \u2603 = 0;
            }
            for (\u2603 = 0; \u2603 < 5; ++\u2603) {
                for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                    \u2603 = \u2603 + (\u2603 + \u2603) * 9;
                    if (\u2603 >= 0 && \u2603 < this.itemList.size()) {
                        field_147060_v.setInventorySlotContents(\u2603 + \u2603 * 9, this.itemList.get(\u2603));
                        continue;
                    }
                    field_147060_v.setInventorySlotContents(\u2603 + \u2603 * 9, null);
                }
            }
        }

        public boolean func_148328_e() {
            return this.itemList.size() > 45;
        }

        @Override
        protected void retrySlotClick(int n, int n2, boolean bl, EntityPlayer entityPlayer) {
        }

        @Override
        public ItemStack transferStackInSlot(EntityPlayer entityPlayer, int n) {
            if (n >= this.inventorySlots.size() - 9 && n < this.inventorySlots.size() && (\u2603 = (Slot)this.inventorySlots.get(n)) != null && \u2603.getHasStack()) {
                \u2603.putStack(null);
            }
            return null;
        }

        @Override
        public boolean canMergeSlot(ItemStack itemStack, Slot slot) {
            return slot.yDisplayPosition > 90;
        }

        @Override
        public boolean canDragIntoSlot(Slot slot) {
            return slot.inventory instanceof InventoryPlayer || slot.yDisplayPosition > 90 && slot.xDisplayPosition <= 162;
        }
    }
}

