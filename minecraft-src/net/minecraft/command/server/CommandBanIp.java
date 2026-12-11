/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.IPBanEntry;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;

public class CommandBanIp
extends CommandBase {
    public static final Pattern field_147211_a = Pattern.compile("^([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])\\.([01]?\\d\\d?|2[0-4]\\d|25[0-5])$");

    @Override
    public String getCommandName() {
        return "ban-ip";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender iCommandSender) {
        return MinecraftServer.getServer().getConfigurationManager().getBannedIPs().isLanServer() && super.canCommandSenderUseCommand(iCommandSender);
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.banip.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 1 || stringArray[0].length() <= 1) {
            throw new WrongUsageException("commands.banip.usage", new Object[0]);
        }
        IChatComponent iChatComponent = stringArray.length >= 2 ? CommandBanIp.getChatComponentFromNthArg(iCommandSender, stringArray, 1) : null;
        Matcher \u26032 = field_147211_a.matcher(stringArray[0]);
        if (\u26032.matches()) {
            this.func_147210_a(iCommandSender, stringArray[0], iChatComponent == null ? null : iChatComponent.getUnformattedText());
        } else {
            EntityPlayerMP entityPlayerMP = MinecraftServer.getServer().getConfigurationManager().getPlayerByUsername(stringArray[0]);
            if (entityPlayerMP == null) {
                throw new PlayerNotFoundException("commands.banip.invalid", new Object[0]);
            }
            this.func_147210_a(iCommandSender, entityPlayerMP.getPlayerIP(), iChatComponent == null ? null : iChatComponent.getUnformattedText());
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandBanIp.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        return null;
    }

    protected void func_147210_a(ICommandSender iCommandSender2, String string, String string2) {
        ICommandSender iCommandSender2;
        IPBanEntry iPBanEntry = new IPBanEntry(string, null, iCommandSender2.getName(), null, string2);
        MinecraftServer.getServer().getConfigurationManager().getBannedIPs().addEntry(iPBanEntry);
        List<EntityPlayerMP> \u26032 = MinecraftServer.getServer().getConfigurationManager().getPlayersMatchingAddress(string);
        Object[] \u26033 = new String[\u26032.size()];
        int \u26034 = 0;
        for (EntityPlayerMP entityPlayerMP : \u26032) {
            entityPlayerMP.playerNetServerHandler.kickPlayerFromServer("You have been IP banned.");
            \u26033[\u26034++] = entityPlayerMP.getName();
        }
        if (\u26032.isEmpty()) {
            CommandBanIp.notifyOperators(iCommandSender2, (ICommand)this, "commands.banip.success", string);
        } else {
            CommandBanIp.notifyOperators(iCommandSender2, (ICommand)this, "commands.banip.success.players", string, CommandBanIp.joinNiceString(\u26033));
        }
    }
}

