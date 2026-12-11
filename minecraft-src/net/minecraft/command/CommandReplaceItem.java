/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Maps
 */
package net.minecraft.command;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3i;
import net.minecraft.world.World;

public class CommandReplaceItem
extends CommandBase {
    private static final Map<String, Integer> SHORTCUTS;

    @Override
    public String getCommandName() {
        return "replaceitem";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.replaceitem.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray2) throws CommandException {
        Item item;
        int \u26032;
        String[] stringArray2;
        boolean bl;
        if (stringArray2.length < 1) {
            throw new WrongUsageException("commands.replaceitem.usage", new Object[0]);
        }
        if (stringArray2[0].equals("entity")) {
            bl = false;
        } else if (stringArray2[0].equals("block")) {
            bl = true;
        } else {
            throw new WrongUsageException("commands.replaceitem.usage", new Object[0]);
        }
        if (bl) {
            if (stringArray2.length < 6) {
                throw new WrongUsageException("commands.replaceitem.block.usage", new Object[0]);
            }
            \u26032 = 4;
        } else {
            if (stringArray2.length < 4) {
                throw new WrongUsageException("commands.replaceitem.entity.usage", new Object[0]);
            }
            \u26032 = 2;
        }
        int n = this.getSlotForShortcut(stringArray2[\u26032++]);
        try {
            item = CommandReplaceItem.getItemByText(iCommandSender, stringArray2[\u26032]);
        }
        catch (NumberInvalidException numberInvalidException) {
            if (Block.getBlockFromName(stringArray2[\u26032]) == Blocks.air) {
                item = null;
            }
            throw numberInvalidException;
        }
        int \u26033 = stringArray2.length > ++\u26032 ? CommandReplaceItem.parseInt(stringArray2[\u26032++], 1, 64) : 1;
        int \u26034 = stringArray2.length > \u26032 ? CommandReplaceItem.parseInt(stringArray2[\u26032++]) : 0;
        ItemStack \u26035 = new ItemStack(item, \u26033, \u26034);
        if (stringArray2.length > \u26032) {
            Object object = CommandReplaceItem.getChatComponentFromNthArg(iCommandSender, stringArray2, \u26032).getUnformattedText();
            try {
                \u26035.setTagCompound(JsonToNBT.getTagFromJson((String)object));
            }
            catch (NBTException \u26036) {
                throw new CommandException("commands.replaceitem.tagError", \u26036.getMessage());
            }
        }
        if (\u26035.getItem() == null) {
            \u26035 = null;
        }
        if (bl) {
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 0);
            object = CommandReplaceItem.parseBlockPos(iCommandSender, stringArray2, 1, false);
            World \u26037 = iCommandSender.getEntityWorld();
            TileEntity \u26038 = \u26037.getTileEntity((BlockPos)object);
            if (\u26038 == null || !(\u26038 instanceof IInventory)) {
                throw new CommandException("commands.replaceitem.noContainer", ((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ());
            }
            IInventory \u26039 = (IInventory)((Object)\u26038);
            if (n >= 0 && n < \u26039.getSizeInventory()) {
                \u26039.setInventorySlotContents(n, \u26035);
            }
        } else {
            object = CommandReplaceItem.getEntity(iCommandSender, stringArray2[1]);
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 0);
            if (object instanceof EntityPlayer) {
                ((EntityPlayer)object).inventoryContainer.detectAndSendChanges();
            }
            if (!((Entity)object).replaceItemInInventory(n, \u26035)) {
                throw new CommandException("commands.replaceitem.failed", n, \u26033, \u26035 == null ? "Air" : \u26035.getChatComponent());
            }
            if (object instanceof EntityPlayer) {
                ((EntityPlayer)object).inventoryContainer.detectAndSendChanges();
            }
        }
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, \u26033);
        CommandReplaceItem.notifyOperators(iCommandSender, (ICommand)this, "commands.replaceitem.success", n, \u26033, \u26035 == null ? "Air" : \u26035.getChatComponent());
    }

    private int getSlotForShortcut(String string) throws CommandException {
        if (!SHORTCUTS.containsKey(string)) {
            throw new CommandException("commands.generic.parameter.invalid", string);
        }
        return SHORTCUTS.get(string);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandReplaceItem.getListOfStringsMatchingLastWord(stringArray, "entity", "block");
        }
        if (stringArray.length == 2 && stringArray[0].equals("entity")) {
            return CommandReplaceItem.getListOfStringsMatchingLastWord(stringArray, this.getUsernames());
        }
        if (stringArray.length >= 2 && stringArray.length <= 4 && stringArray[0].equals("block")) {
            return CommandReplaceItem.func_175771_a(stringArray, 1, blockPos);
        }
        if (stringArray.length == 3 && stringArray[0].equals("entity") || stringArray.length == 5 && stringArray[0].equals("block")) {
            return CommandReplaceItem.getListOfStringsMatchingLastWord(stringArray, SHORTCUTS.keySet());
        }
        if (stringArray.length == 4 && stringArray[0].equals("entity") || stringArray.length == 6 && stringArray[0].equals("block")) {
            return CommandReplaceItem.getListOfStringsMatchingLastWord(stringArray, Item.itemRegistry.getKeys());
        }
        return null;
    }

    protected String[] getUsernames() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return stringArray.length > 0 && stringArray[0].equals("entity") && n == 1;
    }

    static {
        int n;
        SHORTCUTS = Maps.newHashMap();
        for (n = 0; n < 54; ++n) {
            SHORTCUTS.put("slot.container." + n, n);
        }
        for (n = 0; n < 9; ++n) {
            SHORTCUTS.put("slot.hotbar." + n, n);
        }
        for (n = 0; n < 27; ++n) {
            SHORTCUTS.put("slot.inventory." + n, 9 + n);
        }
        for (n = 0; n < 27; ++n) {
            SHORTCUTS.put("slot.enderchest." + n, 200 + n);
        }
        for (n = 0; n < 8; ++n) {
            SHORTCUTS.put("slot.villager." + n, 300 + n);
        }
        for (n = 0; n < 15; ++n) {
            SHORTCUTS.put("slot.horse." + n, 500 + n);
        }
        SHORTCUTS.put("slot.weapon", 99);
        SHORTCUTS.put("slot.armor.head", 103);
        SHORTCUTS.put("slot.armor.chest", 102);
        SHORTCUTS.put("slot.armor.legs", 101);
        SHORTCUTS.put("slot.armor.feet", 100);
        SHORTCUTS.put("slot.horse.saddle", 400);
        SHORTCUTS.put("slot.horse.armor", 401);
        SHORTCUTS.put("slot.horse.chest", 499);
    }
}

