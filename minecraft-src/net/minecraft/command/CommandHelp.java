/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandNotFoundException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.event.ClickEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;

public class CommandHelp
extends CommandBase {
    @Override
    public String getCommandName() {
        return "help";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.help.usage";
    }

    @Override
    public List<String> getCommandAliases() {
        return Arrays.asList("?");
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        List<ICommand> list = this.getSortedPossibleCommands(iCommandSender);
        int \u26032 = 7;
        int \u26033 = (list.size() - 1) / 7;
        int \u26034 = 0;
        try {
            \u26034 = stringArray.length == 0 ? 0 : CommandHelp.parseInt(stringArray[0], 1, \u26033 + 1) - 1;
        }
        catch (NumberInvalidException \u26035) {
            Map<String, ICommand> map = this.getCommands();
            ICommand \u26036 = map.get(stringArray[0]);
            if (\u26036 != null) {
                throw new WrongUsageException(\u26036.getCommandUsage(iCommandSender), new Object[0]);
            }
            if (MathHelper.parseIntWithDefault(stringArray[0], -1) != -1) {
                throw \u26035;
            }
            throw new CommandNotFoundException();
        }
        int n = Math.min((\u26034 + 1) * 7, list.size());
        ChatComponentTranslation \u26037 = new ChatComponentTranslation("commands.help.header", \u26034 + 1, \u26033 + 1);
        \u26037.getChatStyle().setColor(EnumChatFormatting.DARK_GREEN);
        iCommandSender.addChatMessage(\u26037);
        for (\u2603 = \u26034 * 7; \u2603 < n; ++\u2603) {
            ICommand iCommand = list.get(\u2603);
            ChatComponentTranslation \u26038 = new ChatComponentTranslation(iCommand.getCommandUsage(iCommandSender), new Object[0]);
            \u26038.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/" + iCommand.getCommandName() + " "));
            iCommandSender.addChatMessage(\u26038);
        }
        if (\u26034 == 0 && iCommandSender instanceof EntityPlayer) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.help.footer", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.GREEN);
            iCommandSender.addChatMessage(chatComponentTranslation);
        }
    }

    protected List<ICommand> getSortedPossibleCommands(ICommandSender iCommandSender) {
        List<ICommand> list = MinecraftServer.getServer().getCommandManager().getPossibleCommands(iCommandSender);
        Collections.sort(list);
        return list;
    }

    protected Map<String, ICommand> getCommands() {
        return MinecraftServer.getServer().getCommandManager().getCommands();
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            Set<String> set = this.getCommands().keySet();
            return CommandHelp.getListOfStringsMatchingLastWord(stringArray, set.toArray(new String[set.size()]));
        }
        return null;
    }
}

