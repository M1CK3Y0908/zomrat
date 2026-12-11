/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Lists
 *  com.google.common.collect.Maps
 *  com.google.common.collect.Sets
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.command;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.PlayerSelector;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandHandler
implements ICommandManager {
    private static final Logger logger = LogManager.getLogger();
    private final Map<String, ICommand> commandMap = Maps.newHashMap();
    private final Set<ICommand> commandSet = Sets.newHashSet();

    @Override
    public int executeCommand(ICommandSender iCommandSender2, String string) {
        ICommandSender iCommandSender2;
        if ((string = string.trim()).startsWith("/")) {
            string = string.substring(1);
        }
        String[] stringArray = string.split(" ");
        String \u26032 = stringArray[0];
        stringArray = CommandHandler.dropFirstString(stringArray);
        ICommand \u26033 = this.commandMap.get(\u26032);
        int \u26034 = this.getUsernameIndex(\u26033, stringArray);
        int \u26035 = 0;
        if (\u26033 == null) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.notFound", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender2.addChatMessage(chatComponentTranslation);
        } else if (\u26033.canCommandSenderUseCommand(iCommandSender2)) {
            if (\u26034 > -1) {
                List<Entity> list = PlayerSelector.matchEntities(iCommandSender2, stringArray[\u26034], Entity.class);
                String \u26036 = stringArray[\u26034];
                iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, list.size());
                for (Entity entity : list) {
                    stringArray[\u26034] = entity.getUniqueID().toString();
                    if (!this.tryExecute(iCommandSender2, stringArray, \u26033, string)) continue;
                    ++\u26035;
                }
                stringArray[\u26034] = \u26036;
            } else {
                iCommandSender2.setCommandStat(CommandResultStats.Type.AFFECTED_ENTITIES, 1);
                if (this.tryExecute(iCommandSender2, stringArray, \u26033, string)) {
                    ++\u26035;
                }
            }
        } else {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.permission", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender2.addChatMessage(chatComponentTranslation);
        }
        iCommandSender2.setCommandStat(CommandResultStats.Type.SUCCESS_COUNT, \u26035);
        return \u26035;
    }

    protected boolean tryExecute(ICommandSender iCommandSender, String[] stringArray, ICommand iCommand, String string) {
        try {
            iCommand.processCommand(iCommandSender, stringArray);
            return true;
        }
        catch (WrongUsageException wrongUsageException) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.usage", new ChatComponentTranslation(wrongUsageException.getMessage(), wrongUsageException.getErrorObjects()));
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
        }
        catch (CommandException commandException) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation(commandException.getMessage(), commandException.getErrorObjects());
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
        }
        catch (Throwable throwable) {
            ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("commands.generic.exception", new Object[0]);
            chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
            iCommandSender.addChatMessage(chatComponentTranslation);
            logger.warn("Couldn't process command: '" + string + "'");
        }
        return false;
    }

    public ICommand registerCommand(ICommand iCommand2) {
        ICommand iCommand2;
        this.commandMap.put(iCommand2.getCommandName(), iCommand2);
        this.commandSet.add(iCommand2);
        for (String string : iCommand2.getCommandAliases()) {
            ICommand iCommand3 = this.commandMap.get(string);
            if (iCommand3 != null && iCommand3.getCommandName().equals(string)) continue;
            this.commandMap.put(string, iCommand2);
        }
        return iCommand2;
    }

    private static String[] dropFirstString(String[] stringArray) {
        \u2603 = new String[stringArray.length - 1];
        System.arraycopy(stringArray, 1, \u2603, 0, stringArray.length - 1);
        return \u2603;
    }

    @Override
    public List<String> getTabCompletionOptions(ICommandSender iCommandSender, String string, BlockPos blockPos) {
        String[] stringArray = string.split(" ", -1);
        String \u26032 = stringArray[0];
        if (stringArray.length == 1) {
            ArrayList arrayList = Lists.newArrayList();
            for (Map.Entry<String, ICommand> entry : this.commandMap.entrySet()) {
                if (!CommandBase.doesStringStartWith(\u26032, entry.getKey()) || !entry.getValue().canCommandSenderUseCommand(iCommandSender)) continue;
                arrayList.add(entry.getKey());
            }
            return arrayList;
        }
        if (stringArray.length > 1 && (\u2603 = this.commandMap.get(\u26032)) != null && \u2603.canCommandSenderUseCommand(iCommandSender)) {
            return \u2603.addTabCompletionOptions(iCommandSender, CommandHandler.dropFirstString(stringArray), blockPos);
        }
        return null;
    }

    @Override
    public List<ICommand> getPossibleCommands(ICommandSender iCommandSender) {
        ArrayList arrayList = Lists.newArrayList();
        for (ICommand iCommand : this.commandSet) {
            if (!iCommand.canCommandSenderUseCommand(iCommandSender)) continue;
            arrayList.add(iCommand);
        }
        return arrayList;
    }

    @Override
    public Map<String, ICommand> getCommands() {
        return this.commandMap;
    }

    private int getUsernameIndex(ICommand iCommand, String[] stringArray) {
        if (iCommand == null) {
            return -1;
        }
        for (int i = 0; i < stringArray.length; ++i) {
            if (!iCommand.isUsernameIndex(stringArray, i) || !PlayerSelector.matchesMultiplePlayers(stringArray[i])) continue;
            return i;
        }
        return -1;
    }
}

