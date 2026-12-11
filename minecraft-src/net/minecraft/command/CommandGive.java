/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandGive
extends CommandBase {
    @Override
    public String getCommandName() {
        return "give";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.give.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 2) {
            throw new WrongUsageException("commands.give.usage", new Object[0]);
        }
        EntityPlayerMP entityPlayerMP = CommandGive.getPlayer(iCommandSender, stringArray[0]);
        Item \u26032 = CommandGive.getItemByText(iCommandSender, stringArray[1]);
        int \u26033 = stringArray.length >= 3 ? CommandGive.parseInt(stringArray[2], 1, 64) : 1;
        int \u26034 = stringArray.length >= 4 ? CommandGive.parseInt(stringArray[3]) : 0;
        ItemStack \u26035 = new ItemStack(\u26032, \u26033, \u26034);
        if (stringArray.length >= 5) {
            String string = CommandGive.getChatComponentFromNthArg(iCommandSender, stringArray, 4).getUnformattedText();
            try {
                \u26035.setTagCompound(JsonToNBT.getTagFromJson(string));
            }
            catch (NBTException \u26036) {
                throw new CommandException("commands.give.tagError", \u26036.getMessage());
            }
        }
        if (\u2603 = entityPlayerMP.inventory.addItemStackToInventory(\u26035)) {
            entityPlayerMP.worldObj.playSoundAtEntity(entityPlayerMP, "random.pop", 0.2f, ((entityPlayerMP.getRNG().nextFloat() - entityPlayerMP.getRNG().nextFloat()) * 0.7f + 1.0f) * 2.0f);
            entityPlayerMP.inventoryContainer.detectAndSendChanges();
        }
        if (!\u2603 || \u26035.stackSize > 0) {
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, \u26033 - \u26035.stackSize);
            EntityItem \u26037 = entityPlayerMP.dropPlayerItemWithRandomChoice(\u26035, false);
            if (\u26037 != null) {
                \u26037.setNoPickupDelay();
                \u26037.setOwner(entityPlayerMP.getName());
            }
        } else {
            \u26035.stackSize = 1;
            iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, \u26033);
            EntityItem \u26038 = entityPlayerMP.dropPlayerItemWithRandomChoice(\u26035, false);
            if (\u26038 != null) {
                \u26038.func_174870_v();
            }
        }
        CommandGive.notifyOperators(iCommandSender, (ICommand)this, "commands.give.success", \u26035.getChatComponent(), \u26033, entityPlayerMP.getName());
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandGive.getListOfStringsMatchingLastWord(stringArray, this.getPlayers());
        }
        if (stringArray.length == 2) {
            return CommandGive.getListOfStringsMatchingLastWord(stringArray, Item.itemRegistry.getKeys());
        }
        return null;
    }

    protected String[] getPlayers() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

