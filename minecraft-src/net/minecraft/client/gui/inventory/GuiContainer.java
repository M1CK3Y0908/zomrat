/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Sets
 *  org.lwjgl.input.Keyboard
 */
package net.minecraft.client.gui.inventory;

import com.google.common.collect.Sets;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;

public abstract class GuiContainer
extends GuiScreen {
    protected static final ResourceLocation inventoryBackground = new ResourceLocation("textures/gui/container/inventory.png");
    protected int xSize = 176;
    protected int ySize = 166;
    public Container inventorySlots;
    protected int guiLeft;
    protected int guiTop;
    private Slot theSlot;
    private Slot clickedSlot;
    private boolean isRightMouseClick;
    private ItemStack draggedStack;
    private int touchUpX;
    private int touchUpY;
    private Slot returningStackDestSlot;
    private long returningStackTime;
    private ItemStack returningStack;
    private Slot currentDragTargetSlot;
    private long dragItemDropDelay;
    protected final Set<Slot> dragSplittingSlots = Sets.newHashSet();
    protected boolean dragSplitting;
    private int dragSplittingLimit;
    private int dragSplittingButton;
    private boolean ignoreMouseUp;
    private int dragSplittingRemnant;
    private long lastClickTime;
    private Slot lastClickSlot;
    private int lastClickButton;
    private boolean doubleClick;
    private ItemStack shiftClickedSlot;

    public GuiContainer(Container container) {
        this.inventorySlots = container;
        this.ignoreMouseUp = true;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.mc.thePlayer.openContainer = this.inventorySlots;
        this.guiLeft = (this.width - this.xSize) / 2;
        this.guiTop = (this.height - this.ySize) / 2;
    }

    @Override
    public void drawScreen(int n, int n2, float f) {
        int \u26033;
        int \u26032;
        Object object;
        this.drawDefaultBackground();
        int n3 = this.guiLeft;
        \u2603 = this.guiTop;
        this.drawGuiContainerBackgroundLayer(f, n, n2);
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        super.drawScreen(n, n2, f);
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.pushMatrix();
        GlStateManager.translate(n3, \u2603, 0.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.enableRescaleNormal();
        this.theSlot = null;
        \u2603 = 240;
        \u2603 = 240;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float)\u2603 / 1.0f, (float)\u2603 / 1.0f);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        for (\u2603 = 0; \u2603 < this.inventorySlots.inventorySlots.size(); ++\u2603) {
            object = this.inventorySlots.inventorySlots.get(\u2603);
            this.drawSlot((Slot)object);
            if (!this.isMouseOverSlot((Slot)object, n, n2) || !((Slot)object).canBeHovered()) continue;
            this.theSlot = object;
            GlStateManager.disableLighting();
            GlStateManager.disableDepth();
            \u26032 = ((Slot)object).xDisplayPosition;
            \u26033 = ((Slot)object).yDisplayPosition;
            GlStateManager.colorMask(true, true, true, false);
            this.drawGradientRect(\u26032, \u26033, \u26032 + 16, \u26033 + 16, -2130706433, -2130706433);
            GlStateManager.colorMask(true, true, true, true);
            GlStateManager.enableLighting();
            GlStateManager.enableDepth();
        }
        RenderHelper.disableStandardItemLighting();
        this.drawGuiContainerForegroundLayer(n, n2);
        RenderHelper.enableGUIStandardItemLighting();
        InventoryPlayer inventoryPlayer = this.mc.thePlayer.inventory;
        Object object2 = object = this.draggedStack == null ? inventoryPlayer.getItemStack() : this.draggedStack;
        if (object != null) {
            \u26032 = 8;
            \u26033 = this.draggedStack == null ? 8 : 16;
            String string = null;
            if (this.draggedStack != null && this.isRightMouseClick) {
                object = ((ItemStack)object).copy();
                ((ItemStack)object).stackSize = MathHelper.ceiling_float_int((float)((ItemStack)object).stackSize / 2.0f);
            } else if (this.dragSplitting && this.dragSplittingSlots.size() > 1) {
                object = ((ItemStack)object).copy();
                ((ItemStack)object).stackSize = this.dragSplittingRemnant;
                if (((ItemStack)object).stackSize == 0) {
                    string = "" + (Object)((Object)EnumChatFormatting.YELLOW) + "0";
                }
            }
            this.drawItemStack((ItemStack)object, n - n3 - \u26032, n2 - \u2603 - \u26033, string);
        }
        if (this.returningStack != null) {
            float f2 = (float)(Minecraft.getSystemTime() - this.returningStackTime) / 100.0f;
            if (f2 >= 1.0f) {
                f2 = 1.0f;
                this.returningStack = null;
            }
            \u26033 = this.returningStackDestSlot.xDisplayPosition - this.touchUpX;
            int \u26034 = this.returningStackDestSlot.yDisplayPosition - this.touchUpY;
            int \u26035 = this.touchUpX + (int)((float)\u26033 * f2);
            int \u26036 = this.touchUpY + (int)((float)\u26034 * f2);
            this.drawItemStack(this.returningStack, \u26035, \u26036, null);
        }
        GlStateManager.popMatrix();
        if (inventoryPlayer.getItemStack() == null && this.theSlot != null && this.theSlot.getHasStack()) {
            ItemStack \u26037 = this.theSlot.getStack();
            this.renderToolTip(\u26037, n, n2);
        }
        GlStateManager.enableLighting();
        GlStateManager.enableDepth();
        RenderHelper.enableStandardItemLighting();
    }

    private void drawItemStack(ItemStack itemStack, int n, int n2, String string) {
        GlStateManager.translate(0.0f, 0.0f, 32.0f);
        this.zLevel = 200.0f;
        this.itemRender.zLevel = 200.0f;
        this.itemRender.renderItemAndEffectIntoGUI(itemStack, n, n2);
        this.itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, itemStack, n, n2 - (this.draggedStack == null ? 0 : 8), string);
        this.zLevel = 0.0f;
        this.itemRender.zLevel = 0.0f;
    }

    protected void drawGuiContainerForegroundLayer(int n, int n2) {
    }

    protected abstract void drawGuiContainerBackgroundLayer(float var1, int var2, int var3);

    private void drawSlot(Slot slot) {
        int n = slot.xDisplayPosition;
        \u2603 = slot.yDisplayPosition;
        ItemStack \u26032 = slot.getStack();
        boolean \u26033 = false;
        boolean \u26034 = slot == this.clickedSlot && this.draggedStack != null && !this.isRightMouseClick;
        ItemStack \u26035 = this.mc.thePlayer.inventory.getItemStack();
        String \u26036 = null;
        if (slot == this.clickedSlot && this.draggedStack != null && this.isRightMouseClick && \u26032 != null) {
            \u26032 = \u26032.copy();
            \u26032.stackSize /= 2;
        } else if (this.dragSplitting && this.dragSplittingSlots.contains(slot) && \u26035 != null) {
            if (this.dragSplittingSlots.size() == 1) {
                return;
            }
            if (Container.canAddItemToSlot(slot, \u26035, true) && this.inventorySlots.canDragIntoSlot(slot)) {
                \u26032 = \u26035.copy();
                \u26033 = true;
                Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, \u26032, slot.getStack() == null ? 0 : slot.getStack().stackSize);
                if (\u26032.stackSize > \u26032.getMaxStackSize()) {
                    \u26036 = (Object)((Object)EnumChatFormatting.YELLOW) + "" + \u26032.getMaxStackSize();
                    \u26032.stackSize = \u26032.getMaxStackSize();
                }
                if (\u26032.stackSize > slot.getItemStackLimit(\u26032)) {
                    \u26036 = (Object)((Object)EnumChatFormatting.YELLOW) + "" + slot.getItemStackLimit(\u26032);
                    \u26032.stackSize = slot.getItemStackLimit(\u26032);
                }
            } else {
                this.dragSplittingSlots.remove(slot);
                this.updateDragSplitting();
            }
        }
        this.zLevel = 100.0f;
        this.itemRender.zLevel = 100.0f;
        if (\u26032 == null && (\u2603 = slot.getSlotTexture()) != null) {
            TextureAtlasSprite textureAtlasSprite = this.mc.getTextureMapBlocks().getAtlasSprite(\u2603);
            GlStateManager.disableLighting();
            this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
            this.drawTexturedModalRect(n, \u2603, textureAtlasSprite, 16, 16);
            GlStateManager.enableLighting();
            \u26034 = true;
        }
        if (!\u26034) {
            if (\u26033) {
                GuiContainer.drawRect(n, \u2603, n + 16, \u2603 + 16, -2130706433);
            }
            GlStateManager.enableDepth();
            this.itemRender.renderItemAndEffectIntoGUI(\u26032, n, \u2603);
            this.itemRender.renderItemOverlayIntoGUI(this.fontRendererObj, \u26032, n, \u2603, \u26036);
        }
        this.itemRender.zLevel = 0.0f;
        this.zLevel = 0.0f;
    }

    private void updateDragSplitting() {
        ItemStack itemStack = this.mc.thePlayer.inventory.getItemStack();
        if (itemStack == null || !this.dragSplitting) {
            return;
        }
        this.dragSplittingRemnant = itemStack.stackSize;
        for (Slot slot : this.dragSplittingSlots) {
            ItemStack itemStack2 = itemStack.copy();
            int \u26032 = slot.getStack() == null ? 0 : slot.getStack().stackSize;
            Container.computeStackSize(this.dragSplittingSlots, this.dragSplittingLimit, itemStack2, \u26032);
            if (itemStack2.stackSize > itemStack2.getMaxStackSize()) {
                itemStack2.stackSize = itemStack2.getMaxStackSize();
            }
            if (itemStack2.stackSize > slot.getItemStackLimit(itemStack2)) {
                itemStack2.stackSize = slot.getItemStackLimit(itemStack2);
            }
            this.dragSplittingRemnant -= itemStack2.stackSize - \u26032;
        }
    }

    private Slot getSlotAtPosition(int n, int n2) {
        for (\u2603 = 0; \u2603 < this.inventorySlots.inventorySlots.size(); ++\u2603) {
            Slot slot = this.inventorySlots.inventorySlots.get(\u2603);
            if (!this.isMouseOverSlot(slot, n, n2)) continue;
            return slot;
        }
        return null;
    }

    @Override
    protected void mouseClicked(int n, int n2, int n3) {
        super.mouseClicked(n, n2, n3);
        boolean bl = n3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100;
        Slot \u26032 = this.getSlotAtPosition(n, n2);
        long \u26033 = Minecraft.getSystemTime();
        this.doubleClick = this.lastClickSlot == \u26032 && \u26033 - this.lastClickTime < 250L && this.lastClickButton == n3;
        this.ignoreMouseUp = false;
        if (n3 == 0 || n3 == 1 || bl) {
            int n4 = this.guiLeft;
            \u2603 = this.guiTop;
            boolean \u26034 = n < n4 || n2 < \u2603 || n >= n4 + this.xSize || n2 >= \u2603 + this.ySize;
            \u2603 = -1;
            if (\u26032 != null) {
                \u2603 = \u26032.slotNumber;
            }
            if (\u26034) {
                \u2603 = -999;
            }
            if (this.mc.gameSettings.touchscreen && \u26034 && this.mc.thePlayer.inventory.getItemStack() == null) {
                this.mc.displayGuiScreen(null);
                return;
            }
            if (\u2603 != -1) {
                if (this.mc.gameSettings.touchscreen) {
                    if (\u26032 != null && \u26032.getHasStack()) {
                        this.clickedSlot = \u26032;
                        this.draggedStack = null;
                        this.isRightMouseClick = n3 == 1;
                    } else {
                        this.clickedSlot = null;
                    }
                } else if (!this.dragSplitting) {
                    if (this.mc.thePlayer.inventory.getItemStack() == null) {
                        if (n3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
                            this.handleMouseClick(\u26032, \u2603, n3, 3);
                        } else {
                            boolean bl2 = \u2603 != -999 && (Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
                            int \u26035 = 0;
                            if (bl2) {
                                this.shiftClickedSlot = \u26032 != null && \u26032.getHasStack() ? \u26032.getStack() : null;
                                \u26035 = 1;
                            } else if (\u2603 == -999) {
                                \u26035 = 4;
                            }
                            this.handleMouseClick(\u26032, \u2603, n3, \u26035);
                        }
                        this.ignoreMouseUp = true;
                    } else {
                        this.dragSplitting = true;
                        this.dragSplittingButton = n3;
                        this.dragSplittingSlots.clear();
                        if (n3 == 0) {
                            this.dragSplittingLimit = 0;
                        } else if (n3 == 1) {
                            this.dragSplittingLimit = 1;
                        } else if (n3 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
                            this.dragSplittingLimit = 2;
                        }
                    }
                }
            }
        }
        this.lastClickSlot = \u26032;
        this.lastClickTime = \u26033;
        this.lastClickButton = n3;
    }

    @Override
    protected void mouseClickMove(int n, int n2, int n3, long l) {
        Slot slot = this.getSlotAtPosition(n, n2);
        ItemStack \u26032 = this.mc.thePlayer.inventory.getItemStack();
        if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
            if (n3 == 0 || n3 == 1) {
                if (this.draggedStack == null) {
                    if (slot != this.clickedSlot && this.clickedSlot.getStack() != null) {
                        this.draggedStack = this.clickedSlot.getStack().copy();
                    }
                } else if (this.draggedStack.stackSize > 1 && slot != null && Container.canAddItemToSlot(slot, this.draggedStack, false)) {
                    long l2 = Minecraft.getSystemTime();
                    if (this.currentDragTargetSlot == slot) {
                        if (l2 - this.dragItemDropDelay > 500L) {
                            this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
                            this.handleMouseClick(slot, slot.slotNumber, 1, 0);
                            this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, 0, 0);
                            this.dragItemDropDelay = l2 + 750L;
                            --this.draggedStack.stackSize;
                        }
                    } else {
                        this.currentDragTargetSlot = slot;
                        this.dragItemDropDelay = l2;
                    }
                }
            }
        } else if (this.dragSplitting && slot != null && \u26032 != null && \u26032.stackSize > this.dragSplittingSlots.size() && Container.canAddItemToSlot(slot, \u26032, true) && slot.isItemValid(\u26032) && this.inventorySlots.canDragIntoSlot(slot)) {
            this.dragSplittingSlots.add(slot);
            this.updateDragSplitting();
        }
    }

    @Override
    protected void mouseReleased(int n, int n2, int n32) {
        Slot slot = this.getSlotAtPosition(n, n2);
        int \u26032 = this.guiLeft;
        int \u26033 = this.guiTop;
        boolean \u26034 = n < \u26032 || n2 < \u26033 || n >= \u26032 + this.xSize || n2 >= \u26033 + this.ySize;
        int \u26035 = -1;
        if (slot != null) {
            \u26035 = slot.slotNumber;
        }
        if (\u26034) {
            \u26035 = -999;
        }
        if (this.doubleClick && slot != null && n32 == 0 && this.inventorySlots.canMergeSlot(null, slot)) {
            if (GuiContainer.isShiftKeyDown()) {
                if (slot != null && slot.inventory != null && this.shiftClickedSlot != null) {
                    for (Slot slot2 : this.inventorySlots.inventorySlots) {
                        if (slot2 == null || !slot2.canTakeStack(this.mc.thePlayer) || !slot2.getHasStack() || slot2.inventory != slot.inventory || !Container.canAddItemToSlot(slot2, this.shiftClickedSlot, true)) continue;
                        this.handleMouseClick(slot2, slot2.slotNumber, n32, 1);
                    }
                }
            } else {
                this.handleMouseClick(slot, \u26035, n32, 6);
            }
            this.doubleClick = false;
            this.lastClickTime = 0L;
        } else {
            if (this.dragSplitting && this.dragSplittingButton != n32) {
                this.dragSplitting = false;
                this.dragSplittingSlots.clear();
                this.ignoreMouseUp = true;
                return;
            }
            if (this.ignoreMouseUp) {
                this.ignoreMouseUp = false;
                return;
            }
            if (this.clickedSlot != null && this.mc.gameSettings.touchscreen) {
                if (n32 == 0 || n32 == 1) {
                    if (this.draggedStack == null && slot != this.clickedSlot) {
                        this.draggedStack = this.clickedSlot.getStack();
                    }
                    boolean bl = Container.canAddItemToSlot(slot, this.draggedStack, false);
                    if (\u26035 != -1 && this.draggedStack != null && bl) {
                        this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, n32, 0);
                        this.handleMouseClick(slot, \u26035, 0, 0);
                        if (this.mc.thePlayer.inventory.getItemStack() != null) {
                            this.handleMouseClick(this.clickedSlot, this.clickedSlot.slotNumber, n32, 0);
                            this.touchUpX = n - \u26032;
                            this.touchUpY = n2 - \u26033;
                            this.returningStackDestSlot = this.clickedSlot;
                            this.returningStack = this.draggedStack;
                            this.returningStackTime = Minecraft.getSystemTime();
                        } else {
                            this.returningStack = null;
                        }
                    } else if (this.draggedStack != null) {
                        this.touchUpX = n - \u26032;
                        this.touchUpY = n2 - \u26033;
                        this.returningStackDestSlot = this.clickedSlot;
                        this.returningStack = this.draggedStack;
                        this.returningStackTime = Minecraft.getSystemTime();
                    }
                    this.draggedStack = null;
                    this.clickedSlot = null;
                }
            } else if (this.dragSplitting && !this.dragSplittingSlots.isEmpty()) {
                this.handleMouseClick(null, -999, Container.func_94534_d(0, this.dragSplittingLimit), 5);
                for (Slot slot3 : this.dragSplittingSlots) {
                    this.handleMouseClick(slot3, slot3.slotNumber, Container.func_94534_d(1, this.dragSplittingLimit), 5);
                }
                this.handleMouseClick(null, -999, Container.func_94534_d(2, this.dragSplittingLimit), 5);
            } else if (this.mc.thePlayer.inventory.getItemStack() != null) {
                int n32;
                if (n32 == this.mc.gameSettings.keyBindPickBlock.getKeyCode() + 100) {
                    this.handleMouseClick(slot, \u26035, n32, 3);
                } else {
                    boolean bl = \u2603 = \u26035 != -999 && (Keyboard.isKeyDown((int)42) || Keyboard.isKeyDown((int)54));
                    if (\u2603) {
                        this.shiftClickedSlot = slot != null && slot.getHasStack() ? slot.getStack() : null;
                    }
                    this.handleMouseClick(slot, \u26035, n32, \u2603 ? 1 : 0);
                }
            }
        }
        if (this.mc.thePlayer.inventory.getItemStack() == null) {
            this.lastClickTime = 0L;
        }
        this.dragSplitting = false;
    }

    private boolean isMouseOverSlot(Slot slot, int n, int n2) {
        return this.isPointInRegion(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, n, n2);
    }

    protected boolean isPointInRegion(int n, int n2, int n3, int n4, int n5, int n6) {
        \u2603 = this.guiLeft;
        \u2603 = this.guiTop;
        return (n5 -= \u2603) >= n - 1 && n5 < n + n3 + 1 && (n6 -= \u2603) >= n2 - 1 && n6 < n2 + n4 + 1;
    }

    protected void handleMouseClick(Slot slot, int n, int n2, int n3) {
        if (slot != null) {
            n = slot.slotNumber;
        }
        this.mc.playerController.windowClick(this.inventorySlots.windowId, n, n2, n3, this.mc.thePlayer);
    }

    @Override
    protected void keyTyped(char c, int n) {
        if (n == 1 || n == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
            this.mc.thePlayer.closeScreen();
        }
        this.checkHotbarKeys(n);
        if (this.theSlot != null && this.theSlot.getHasStack()) {
            if (n == this.mc.gameSettings.keyBindPickBlock.getKeyCode()) {
                this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, 0, 3);
            } else if (n == this.mc.gameSettings.keyBindDrop.getKeyCode()) {
                this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, GuiContainer.isCtrlKeyDown() ? 1 : 0, 4);
            }
        }
    }

    protected boolean checkHotbarKeys(int n) {
        if (this.mc.thePlayer.inventory.getItemStack() == null && this.theSlot != null) {
            for (\u2603 = 0; \u2603 < 9; ++\u2603) {
                if (n != this.mc.gameSettings.keyBindsHotbar[\u2603].getKeyCode()) continue;
                this.handleMouseClick(this.theSlot, this.theSlot.slotNumber, \u2603, 2);
                return true;
            }
        }
        return false;
    }

    @Override
    public void onGuiClosed() {
        if (this.mc.thePlayer == null) {
            return;
        }
        this.inventorySlots.onContainerClosed(this.mc.thePlayer);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (!this.mc.thePlayer.isEntityAlive() || this.mc.thePlayer.isDead) {
            this.mc.thePlayer.closeScreen();
        }
    }
}

