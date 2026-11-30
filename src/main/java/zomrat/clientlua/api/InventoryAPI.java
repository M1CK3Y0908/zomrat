package zomrat.clientlua.api;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

public class InventoryAPI {
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static LuaTable create() {
        LuaTable table = new LuaTable();

        table.set("getSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.inventory.currentItem : 0);
            }
        });

        table.set("setSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    mc.thePlayer.inventory.currentItem = LuaArgHelper.optInt(args, 1, 0);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getSize", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(mc.thePlayer != null ? mc.thePlayer.inventory.getSizeInventory() : 0);
            }
        });

        table.set("getChestSize", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.thePlayer.openContainer instanceof ContainerChest) {
                    ContainerChest chest = (ContainerChest) mc.thePlayer.openContainer;
                    return LuaValue.valueOf(chest.getLowerChestInventory().getSizeInventory());
                }
                return LuaValue.valueOf(-1);
            }
        });

        table.set("getChest", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.thePlayer.openContainer instanceof ContainerChest) {
                    ContainerChest chest = (ContainerChest) mc.thePlayer.openContainer;
                    return LuaValue.valueOf(chest.getLowerChestInventory().getDisplayName().getUnformattedText());
                }
                return LuaValue.valueOf("");
            }
        });

        table.set("getContainer", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.currentScreen instanceof GuiContainerCreative) {
                    CreativeTabs tab = CreativeTabs.creativeTabArray[((GuiContainerCreative) mc.currentScreen).getSelectedTabIndex()];
                    if (tab != null) return LuaValue.valueOf(I18n.format(tab.getTranslatedTabLabel()));
                } else if (mc.thePlayer != null && mc.thePlayer.openContainer != null) {
                    return LuaValue.valueOf(mc.thePlayer.openContainer.getClass().getSimpleName());
                }
                return LuaValue.valueOf("");
            }
        });

        table.set("getStackInSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    int slot = LuaArgHelper.optInt(args, 1, 0);
                    ItemStack stack = mc.thePlayer.inventory.getStackInSlot(slot);
                    if (stack != null) return ItemStackWrapper.wrap(stack);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getStackInChestSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.thePlayer.openContainer instanceof ContainerChest) {
                    int slot = LuaArgHelper.optInt(args, 1, 0);
                    ContainerChest chest = (ContainerChest) mc.thePlayer.openContainer;
                    ItemStack stack = chest.getLowerChestInventory().getStackInSlot(slot);
                    if (stack != null) return ItemStackWrapper.wrap(stack);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getStackInCraftingSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.thePlayer.openContainer instanceof ContainerWorkbench) {
                    int slot = LuaArgHelper.optInt(args, 1, 0);
                    InventoryCrafting craftMatrix = ((ContainerWorkbench) mc.thePlayer.openContainer).craftMatrix;
                    ItemStack stack = craftMatrix.getStackInSlot(slot);
                    if (stack != null) return ItemStackWrapper.wrap(stack);
                }
                return LuaValue.NIL;
            }
        });

        table.set("getCraftResult", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.thePlayer.openContainer instanceof ContainerWorkbench) {
                    IInventory craftResult = ((ContainerWorkbench) mc.thePlayer.openContainer).craftResult;
                    ItemStack stack = craftResult.getStackInSlot(0);
                    if (stack != null) return ItemStackWrapper.wrap(stack);
                }
                return LuaValue.NIL;
            }
        });

        table.set("click", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null && mc.playerController != null && mc.thePlayer.openContainer != null) {
                    int slot = LuaArgHelper.optInt(args, 1, 0);
                    int button = LuaArgHelper.optInt(args, 2, 0);
                    int mode = LuaArgHelper.optInt(args, 3, 0);
                    mc.playerController.windowClick(mc.thePlayer.openContainer.windowId, slot, button, mode, mc.thePlayer);
                }
                return LuaValue.NIL;
            }
        });

        table.set("open", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    mc.displayGuiScreen(new GuiInventory(mc.thePlayer));
                }
                return LuaValue.NIL;
            }
        });

        table.set("close", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                if (mc.thePlayer != null) {
                    mc.thePlayer.closeScreen();
                }
                return LuaValue.NIL;
            }
        });

        table.set("dropItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                boolean dropStack = LuaArgHelper.optBoolean(args, 1, false);
                if (mc.thePlayer != null) mc.thePlayer.dropOneItem(dropStack);
                return LuaValue.NIL;
            }
        });

        // Slot Spoofing (Server-Side Silent Slot Spoof)
        table.set("spoofSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                int slot = LuaArgHelper.optInt(args, 1, 0);
                zomrat.clientother.component.SlotSpoofComponent.setSpoofedSlot(slot);
                return LuaValue.NIL;
            }
        });

        table.set("setServerSlot", table.get("spoofSlot"));

        table.set("resetSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                zomrat.clientother.component.SlotSpoofComponent.resetSlot();
                return LuaValue.NIL;
            }
        });

        table.set("resetServerSlot", table.get("resetSlot"));

        table.set("getServerSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientother.component.SlotSpoofComponent.getServerSlot());
            }
        });

        table.set("getSpoofedSlot", table.get("getServerSlot"));

        table.set("isSlotSpoofed", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                return LuaValue.valueOf(zomrat.clientother.component.SlotSpoofComponent.isSpoofed());
            }
        });

        table.set("getServerStack", new VarArgFunction() {
            @Override public Varargs invoke(Varargs args) {
                ItemStack stack = zomrat.clientother.component.SlotSpoofComponent.getServerItemStack();
                if (stack != null) return ItemStackWrapper.wrap(stack);
                return LuaValue.NIL;
            }
        });

        // ---------------------------------------------------------
        // Smart Inventory Helpers & Auto-Armor/Weapon Matrix
        // ---------------------------------------------------------
        table.set("findBestWeapon", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer == null) return LuaValue.valueOf(-1);
                int bestSlot = -1;
                float maxDamage = -1.0f;
                for (int i = 0; i < 45; i++) {
                    ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                    if (stack != null && stack.getItem() instanceof net.minecraft.item.ItemSword) {
                        float dmg = ((net.minecraft.item.ItemSword) stack.getItem()).getDamageVsEntity()
                                + net.minecraft.enchantment.EnchantmentHelper.getModifierForCreature(stack, net.minecraft.entity.EnumCreatureAttribute.UNDEFINED);
                        if (dmg > maxDamage) {
                            maxDamage = dmg;
                            bestSlot = i;
                        }
                    }
                }
                return LuaValue.valueOf(bestSlot);
            }
        });

        table.set("findBestArmor", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer == null) return LuaValue.valueOf(-1);
                int armorType = LuaArgHelper.optInt(a, 1, 0); // 0: boots, 1: leggings, 2: chestplate, 3: helmet
                int bestSlot = -1;
                float maxProt = -1.0f;
                for (int i = 0; i < 45; i++) {
                    ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                    if (stack != null && stack.getItem() instanceof net.minecraft.item.ItemArmor) {
                        net.minecraft.item.ItemArmor armor = (net.minecraft.item.ItemArmor) stack.getItem();
                        if (armor.armorType == (3 - armorType)) {
                            float prot = (float) armor.damageReduceAmount + net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.enchantment.Enchantment.protection.effectId, stack) * 0.04f;
                            if (prot > maxProt) {
                                maxProt = prot;
                                bestSlot = i;
                            }
                        }
                    }
                }
                return LuaValue.valueOf(bestSlot);
            }
        });

        table.set("findItem", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer == null) return LuaValue.valueOf(-1);
                int targetId = LuaArgHelper.optInt(a, 1, -1);
                String targetName = LuaArgHelper.optString(a, 1, "").toLowerCase();
                for (int i = 0; i < 45; i++) {
                    ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                    if (stack != null) {
                        int id = net.minecraft.item.Item.getIdFromItem(stack.getItem());
                        if (targetId != -1 && id == targetId) return LuaValue.valueOf(i);
                        if (!targetName.isEmpty() && (stack.getDisplayName().toLowerCase().contains(targetName) || stack.getUnlocalizedName().toLowerCase().contains(targetName))) {
                            return LuaValue.valueOf(i);
                        }
                    }
                }
                return LuaValue.valueOf(-1);
            }
        });

        table.set("getItemCount", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer == null) return LuaValue.valueOf(0);
                int targetId = LuaArgHelper.optInt(a, 1, -1);
                String targetName = LuaArgHelper.optString(a, 1, "").toLowerCase();
                int count = 0;
                for (int i = 0; i < 45; i++) {
                    ItemStack stack = mc.thePlayer.inventoryContainer.getSlot(i).getStack();
                    if (stack != null) {
                        int id = net.minecraft.item.Item.getIdFromItem(stack.getItem());
                        if (targetId != -1 && id == targetId) count += stack.stackSize;
                        else if (!targetName.isEmpty() && (stack.getDisplayName().toLowerCase().contains(targetName) || stack.getUnlocalizedName().toLowerCase().contains(targetName))) {
                            count += stack.stackSize;
                        }
                    }
                }
                return LuaValue.valueOf(count);
            }
        });

        table.set("swap", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null && mc.playerController != null) {
                    int slot = LuaArgHelper.optInt(a, 1, 0);
                    int hotbarSlot = LuaArgHelper.optInt(a, 2, 0);
                    mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, slot, hotbarSlot, 2, mc.thePlayer);
                }
                return LuaValue.NIL;
            }
        });

        table.set("shiftClick", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null && mc.playerController != null) {
                    int slot = LuaArgHelper.optInt(a, 1, 0);
                    mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, slot, 0, 1, mc.thePlayer);
                }
                return LuaValue.NIL;
            }
        });

        table.set("dropSlot", new VarArgFunction() {
            @Override public Varargs invoke(Varargs a) {
                if (mc.thePlayer != null && mc.playerController != null) {
                    int slot = LuaArgHelper.optInt(a, 1, 0);
                    boolean all = LuaArgHelper.optBoolean(a, 2, true);
                    mc.playerController.windowClick(mc.thePlayer.inventoryContainer.windowId, slot, all ? 1 : 0, 4, mc.thePlayer);
                }
                return LuaValue.NIL;
            }
        });

        return table;
    }
}
