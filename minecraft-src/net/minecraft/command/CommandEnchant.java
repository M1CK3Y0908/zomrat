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
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandEnchant
extends CommandBase {
    @Override
    public String getCommandName() {
        return "enchant";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.enchant.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        Object \u26033;
        int \u26032;
        if (stringArray.length < 2) {
            throw new WrongUsageException("commands.enchant.usage", new Object[0]);
        }
        EntityPlayerMP entityPlayerMP = CommandEnchant.getPlayer(iCommandSender, stringArray[0]);
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 0);
        try {
            \u26032 = CommandEnchant.parseInt(stringArray[1], 0);
        }
        catch (NumberInvalidException numberInvalidException) {
            \u26033 = Enchantment.getEnchantmentByLocation(stringArray[1]);
            if (\u26033 == null) {
                throw numberInvalidException;
            }
            \u26032 = ((Enchantment)\u26033).effectId;
        }
        int n = 1;
        \u26033 = entityPlayerMP.getCurrentEquippedItem();
        if (\u26033 == null) {
            throw new CommandException("commands.enchant.noItem", new Object[0]);
        }
        Enchantment \u26034 = Enchantment.getEnchantmentById(\u26032);
        if (\u26034 == null) {
            throw new NumberInvalidException("commands.enchant.notFound", \u26032);
        }
        if (!\u26034.canApply((ItemStack)\u26033)) {
            throw new CommandException("commands.enchant.cantEnchant", new Object[0]);
        }
        if (stringArray.length >= 3) {
            n = CommandEnchant.parseInt(stringArray[2], \u26034.getMinLevel(), \u26034.getMaxLevel());
        }
        if (((ItemStack)\u26033).hasTagCompound() && (\u2603 = ((ItemStack)\u26033).getEnchantmentTagList()) != null) {
            for (\u2603 = 0; \u2603 < \u2603.tagCount(); ++\u2603) {
                short s = \u2603.getCompoundTagAt(\u2603).getShort("id");
                if (Enchantment.getEnchantmentById(s) == null || (\u2603 = Enchantment.getEnchantmentById(s)).canApplyTogether(\u26034)) continue;
                throw new CommandException("commands.enchant.cantCombine", \u26034.getTranslatedName(n), \u2603.getTranslatedName(\u2603.getCompoundTagAt(\u2603).getShort("lvl")));
            }
        }
        ((ItemStack)\u26033).addEnchantment(\u26034, n);
        CommandEnchant.notifyOperators(iCommandSender, (ICommand)this, "commands.enchant.success", new Object[0]);
        iCommandSender.setCommandStat(CommandResultStats.Type.AFFECTED_ITEMS, 1);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandEnchant.getListOfStringsMatchingLastWord(stringArray, this.getListOfPlayers());
        }
        if (stringArray.length == 2) {
            return CommandEnchant.getListOfStringsMatchingLastWord(stringArray, Enchantment.func_181077_c());
        }
        return null;
    }

    protected String[] getListOfPlayers() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

