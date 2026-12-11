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
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.border.WorldBorder;

public class CommandWorldBorder
extends CommandBase {
    @Override
    public String getCommandName() {
        return "worldborder";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.worldborder.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray2) throws CommandException {
        String[] stringArray2;
        if (stringArray2.length < 1) {
            throw new WrongUsageException("commands.worldborder.usage", new Object[0]);
        }
        WorldBorder worldBorder = this.getWorldBorder();
        if (stringArray2[0].equals("set")) {
            if (stringArray2.length != 2 && stringArray2.length != 3) {
                throw new WrongUsageException("commands.worldborder.set.usage", new Object[0]);
            }
            double d = worldBorder.getTargetSize();
            \u2603 = CommandWorldBorder.parseDouble(stringArray2[1], 1.0, 6.0E7);
            long l = \u2603 = stringArray2.length > 2 ? CommandWorldBorder.parseLong(stringArray2[2], 0L, 9223372036854775L) * 1000L : 0L;
            if (\u2603 > 0L) {
                worldBorder.setTransition(d, \u2603, \u2603);
                if (d > \u2603) {
                    CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.setSlowly.shrink.success", String.format("%.1f", \u2603), String.format("%.1f", d), Long.toString(\u2603 / 1000L));
                } else {
                    CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.setSlowly.grow.success", String.format("%.1f", \u2603), String.format("%.1f", d), Long.toString(\u2603 / 1000L));
                }
            } else {
                worldBorder.setTransition(\u2603);
                CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.set.success", String.format("%.1f", \u2603), String.format("%.1f", d));
            }
        } else if (stringArray2[0].equals("add")) {
            if (stringArray2.length != 2 && stringArray2.length != 3) {
                throw new WrongUsageException("commands.worldborder.add.usage", new Object[0]);
            }
            double d = worldBorder.getDiameter();
            \u2603 = d + CommandWorldBorder.parseDouble(stringArray2[1], -d, 6.0E7 - d);
            long \u26032 = worldBorder.getTimeUntilTarget() + (stringArray2.length > 2 ? CommandWorldBorder.parseLong(stringArray2[2], 0L, 9223372036854775L) * 1000L : 0L);
            if (\u26032 > 0L) {
                worldBorder.setTransition(d, \u2603, \u26032);
                if (d > \u2603) {
                    CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.setSlowly.shrink.success", String.format("%.1f", \u2603), String.format("%.1f", d), Long.toString(\u26032 / 1000L));
                } else {
                    CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.setSlowly.grow.success", String.format("%.1f", \u2603), String.format("%.1f", d), Long.toString(\u26032 / 1000L));
                }
            } else {
                worldBorder.setTransition(\u2603);
                CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.set.success", String.format("%.1f", \u2603), String.format("%.1f", d));
            }
        } else if (stringArray2[0].equals("center")) {
            if (stringArray2.length != 3) {
                throw new WrongUsageException("commands.worldborder.center.usage", new Object[0]);
            }
            BlockPos \u26033 = iCommandSender.getPosition();
            \u2603 = CommandWorldBorder.parseDouble((double)\u26033.getX() + 0.5, stringArray2[1], true);
            \u2603 = CommandWorldBorder.parseDouble((double)\u26033.getZ() + 0.5, stringArray2[2], true);
            worldBorder.setCenter(\u2603, \u2603);
            CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.center.success", \u2603, \u2603);
        } else if (stringArray2[0].equals("damage")) {
            if (stringArray2.length < 2) {
                throw new WrongUsageException("commands.worldborder.damage.usage", new Object[0]);
            }
            if (stringArray2[1].equals("buffer")) {
                if (stringArray2.length != 3) {
                    throw new WrongUsageException("commands.worldborder.damage.buffer.usage", new Object[0]);
                }
                \u2603 = CommandWorldBorder.parseDouble(stringArray2[2], 0.0);
                \u2603 = worldBorder.getDamageBuffer();
                worldBorder.setDamageBuffer(\u2603);
                CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.damage.buffer.success", String.format("%.1f", \u2603), String.format("%.1f", \u2603));
            } else if (stringArray2[1].equals("amount")) {
                if (stringArray2.length != 3) {
                    throw new WrongUsageException("commands.worldborder.damage.amount.usage", new Object[0]);
                }
                \u2603 = CommandWorldBorder.parseDouble(stringArray2[2], 0.0);
                \u2603 = worldBorder.getDamageAmount();
                worldBorder.setDamageAmount(\u2603);
                CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.damage.amount.success", String.format("%.2f", \u2603), String.format("%.2f", \u2603));
            }
        } else if (stringArray2[0].equals("warning")) {
            if (stringArray2.length < 2) {
                throw new WrongUsageException("commands.worldborder.warning.usage", new Object[0]);
            }
            int \u26034 = CommandWorldBorder.parseInt(stringArray2[2], 0);
            if (stringArray2[1].equals("time")) {
                if (stringArray2.length != 3) {
                    throw new WrongUsageException("commands.worldborder.warning.time.usage", new Object[0]);
                }
                int n = worldBorder.getWarningTime();
                worldBorder.setWarningTime(\u26034);
                CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.warning.time.success", \u26034, n);
            } else if (stringArray2[1].equals("distance")) {
                if (stringArray2.length != 3) {
                    throw new WrongUsageException("commands.worldborder.warning.distance.usage", new Object[0]);
                }
                int n = worldBorder.getWarningDistance();
                worldBorder.setWarningDistance(\u26034);
                CommandWorldBorder.notifyOperators(iCommandSender, (ICommand)this, "commands.worldborder.warning.distance.success", \u26034, n);
            }
        } else if (stringArray2[0].equals("get")) {
            double d = worldBorder.getDiameter();
            iCommandSender.setCommandStat(CommandResultStats.Type.QUERY_RESULT, MathHelper.floor_double(d + 0.5));
            iCommandSender.addChatMessage(new ChatComponentTranslation("commands.worldborder.get.success", String.format("%.0f", d)));
        } else {
            throw new WrongUsageException("commands.worldborder.usage", new Object[0]);
        }
    }

    protected WorldBorder getWorldBorder() {
        return MinecraftServer.getServer().worldServers[0].getWorldBorder();
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandWorldBorder.getListOfStringsMatchingLastWord(stringArray, "set", "center", "damage", "warning", "add", "get");
        }
        if (stringArray.length == 2 && stringArray[0].equals("damage")) {
            return CommandWorldBorder.getListOfStringsMatchingLastWord(stringArray, "buffer", "amount");
        }
        if (stringArray.length >= 2 && stringArray.length <= 3 && stringArray[0].equals("center")) {
            return CommandWorldBorder.func_181043_b(stringArray, 1, blockPos);
        }
        if (stringArray.length == 2 && stringArray[0].equals("warning")) {
            return CommandWorldBorder.getListOfStringsMatchingLastWord(stringArray, "time", "distance");
        }
        return null;
    }
}

