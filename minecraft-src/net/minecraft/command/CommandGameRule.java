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
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.GameRules;

public class CommandGameRule
extends CommandBase {
    @Override
    public String getCommandName() {
        return "gamerule";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.gamerule.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        GameRules gameRules = this.getGameRules();
        String \u26032 = stringArray.length > 0 ? stringArray[0] : "";
        String \u26033 = stringArray.length > 1 ? CommandGameRule.buildString(stringArray, 1) : "";
        switch (stringArray.length) {
            case 1: {
                if (gameRules.hasRule(\u26032)) {
                    String string = gameRules.getString(\u26032);
                    iCommandSender2.addChatMessage(new ChatComponentText(\u26032).appendText(" = ").appendText(string));
                    iCommandSender2.setCommandStat(CommandResultStats.Type.QUERY_RESULT, gameRules.getInt(\u26032));
                    break;
                }
                throw new CommandException("commands.gamerule.norule", \u26032);
            }
            case 0: {
                ICommandSender iCommandSender2;
                iCommandSender2.addChatMessage(new ChatComponentText(CommandGameRule.joinNiceString(gameRules.getRules())));
                break;
            }
            default: {
                if (gameRules.areSameType(\u26032, GameRules.ValueType.BOOLEAN_VALUE) && !"true".equals(\u26033) && !"false".equals(\u26033)) {
                    throw new CommandException("commands.generic.boolean.invalid", \u26033);
                }
                gameRules.setOrCreateGameRule(\u26032, \u26033);
                CommandGameRule.func_175773_a(gameRules, \u26032);
                CommandGameRule.notifyOperators(iCommandSender2, (ICommand)this, "commands.gamerule.success", new Object[0]);
            }
        }
    }

    public static void func_175773_a(GameRules gameRules, String string) {
        if ("reducedDebugInfo".equals(string)) {
            byte by = gameRules.getBoolean(string) ? (byte)22 : 23;
            for (EntityPlayerMP entityPlayerMP : MinecraftServer.getServer().getConfigurationManager().getPlayerList()) {
                entityPlayerMP.playerNetServerHandler.sendPacket(new S19PacketEntityStatus(entityPlayerMP, by));
            }
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandGameRule.getListOfStringsMatchingLastWord(stringArray, this.getGameRules().getRules());
        }
        if (stringArray.length == 2 && (\u2603 = this.getGameRules()).areSameType(stringArray[0], GameRules.ValueType.BOOLEAN_VALUE)) {
            return CommandGameRule.getListOfStringsMatchingLastWord(stringArray, "true", "false");
        }
        return null;
    }

    private GameRules getGameRules() {
        return MinecraftServer.getServer().worldServerForDimension(0).getGameRules();
    }
}

