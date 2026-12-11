/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonParseException
 *  org.apache.commons.lang3.exception.ExceptionUtils
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 */
package net.minecraft.command;

import com.google.gson.JsonParseException;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.SyntaxErrorException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentProcessor;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CommandTitle
extends CommandBase {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public String getCommandName() {
        return "title";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.title.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray2) throws CommandException {
        ICommandSender iCommandSender2;
        if (stringArray2.length < 2) {
            throw new WrongUsageException("commands.title.usage", new Object[0]);
        }
        if (stringArray2.length < 3) {
            if ("title".equals(stringArray2[1]) || "subtitle".equals(stringArray2[1])) {
                throw new WrongUsageException("commands.title.usage.title", new Object[0]);
            }
            if ("times".equals(stringArray2[1])) {
                throw new WrongUsageException("commands.title.usage.times", new Object[0]);
            }
        }
        EntityPlayerMP entityPlayerMP = CommandTitle.getPlayer(iCommandSender2, stringArray2[0]);
        S45PacketTitle.Type \u26032 = S45PacketTitle.Type.byName(stringArray2[1]);
        if (\u26032 == S45PacketTitle.Type.CLEAR || \u26032 == S45PacketTitle.Type.RESET) {
            if (stringArray2.length != 2) {
                throw new WrongUsageException("commands.title.usage", new Object[0]);
            }
            S45PacketTitle s45PacketTitle = new S45PacketTitle(\u26032, null);
            entityPlayerMP.playerNetServerHandler.sendPacket(s45PacketTitle);
            CommandTitle.notifyOperators(iCommandSender2, (ICommand)this, "commands.title.success", new Object[0]);
            return;
        }
        if (\u26032 == S45PacketTitle.Type.TIMES) {
            String[] stringArray2;
            if (stringArray2.length != 5) {
                throw new WrongUsageException("commands.title.usage", new Object[0]);
            }
            int \u26033 = CommandTitle.parseInt(stringArray2[2]);
            int \u26034 = CommandTitle.parseInt(stringArray2[3]);
            int \u26035 = CommandTitle.parseInt(stringArray2[4]);
            S45PacketTitle \u26036 = new S45PacketTitle(\u26033, \u26034, \u26035);
            entityPlayerMP.playerNetServerHandler.sendPacket(\u26036);
            CommandTitle.notifyOperators(iCommandSender2, (ICommand)this, "commands.title.success", new Object[0]);
            return;
        }
        if (stringArray2.length < 3) {
            throw new WrongUsageException("commands.title.usage", new Object[0]);
        }
        String string = CommandTitle.buildString(stringArray2, 2);
        try {
            IChatComponent iChatComponent = IChatComponent.Serializer.jsonToComponent(string);
        }
        catch (JsonParseException jsonParseException) {
            Throwable throwable = ExceptionUtils.getRootCause((Throwable)jsonParseException);
            throw new SyntaxErrorException("commands.tellraw.jsonException", throwable == null ? "" : throwable.getMessage());
        }
        S45PacketTitle \u26037 = new S45PacketTitle(\u26032, ChatComponentProcessor.processComponent(iCommandSender2, iChatComponent, entityPlayerMP));
        entityPlayerMP.playerNetServerHandler.sendPacket(\u26037);
        CommandTitle.notifyOperators(iCommandSender2, (ICommand)this, "commands.title.success", new Object[0]);
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandTitle.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        if (stringArray.length == 2) {
            return CommandTitle.getListOfStringsMatchingLastWord(stringArray, S45PacketTitle.Type.getNames());
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

