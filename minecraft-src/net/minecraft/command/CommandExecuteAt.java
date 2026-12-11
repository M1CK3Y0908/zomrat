/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class CommandExecuteAt
extends CommandBase {
    @Override
    public String getCommandName() {
        return "execute";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.execute.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        if (stringArray.length < 5) {
            throw new WrongUsageException("commands.execute.usage", new Object[0]);
        }
        final Entity entity = CommandExecuteAt.getEntity(iCommandSender, stringArray[0], Entity.class);
        final double \u26032 = CommandExecuteAt.parseDouble(entity.posX, stringArray[1], false);
        final double \u26033 = CommandExecuteAt.parseDouble(entity.posY, stringArray[2], false);
        final double \u26034 = CommandExecuteAt.parseDouble(entity.posZ, stringArray[3], false);
        final BlockPos \u26035 = new BlockPos(\u26032, \u26033, \u26034);
        int \u26036 = 4;
        if ("detect".equals(stringArray[4]) && stringArray.length > 10) {
            Object object = entity.getEntityWorld();
            double \u26037 = CommandExecuteAt.parseDouble(\u26032, stringArray[5], false);
            double \u26038 = CommandExecuteAt.parseDouble(\u26033, stringArray[6], false);
            double \u26039 = CommandExecuteAt.parseDouble(\u26034, stringArray[7], false);
            Block \u260310 = CommandExecuteAt.getBlockByText(iCommandSender, stringArray[8]);
            int \u260311 = CommandExecuteAt.parseInt(stringArray[9], -1, 15);
            BlockPos \u260312 = new BlockPos(\u26037, \u26038, \u26039);
            IBlockState \u260313 = ((World)object).getBlockState(\u260312);
            if (\u260313.getBlock() != \u260310 || \u260311 >= 0 && \u260313.getBlock().getMetaFromState(\u260313) != \u260311) {
                throw new CommandException("commands.execute.failed", "detect", entity.getName());
            }
            \u26036 = 10;
        }
        object = CommandExecuteAt.buildString(stringArray, \u26036);
        final ICommandSender iCommandSender2 = iCommandSender;
        \u2603 = new ICommandSender(){

            @Override
            public String getName() {
                return entity.getName();
            }

            @Override
            public IChatComponent getDisplayName() {
                return entity.getDisplayName();
            }

            @Override
            public void addChatMessage(IChatComponent iChatComponent) {
                iCommandSender2.addChatMessage(iChatComponent);
            }

            @Override
            public boolean canCommandSenderUseCommand(int n, String string) {
                return iCommandSender2.canCommandSenderUseCommand(n, string);
            }

            @Override
            public BlockPos getPosition() {
                return \u26035;
            }

            @Override
            public Vec3 getPositionVector() {
                return new Vec3(\u26032, \u26033, \u26034);
            }

            @Override
            public World getEntityWorld() {
                return entity.worldObj;
            }

            @Override
            public Entity getCommandSenderEntity() {
                return entity;
            }

            @Override
            public boolean sendCommandFeedback() {
                MinecraftServer minecraftServer = MinecraftServer.getServer();
                return minecraftServer == null || minecraftServer.worldServers[0].getGameRules().getBoolean("commandBlockOutput");
            }

            @Override
            public void setCommandStat(CommandResultStats.Type type, int n) {
                entity.setCommandStat(type, n);
            }
        };
        ICommandManager \u260314 = MinecraftServer.getServer().getCommandManager();
        try {
            int n = \u260314.executeCommand(\u2603, (String)object);
            if (n < 1) {
                throw new CommandException("commands.execute.allInvocationsFailed", object);
            }
        }
        catch (Throwable throwable) {
            throw new CommandException("commands.execute.failed", object, entity.getName());
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandExecuteAt.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        if (stringArray.length > 1 && stringArray.length <= 4) {
            return CommandExecuteAt.func_175771_a(stringArray, 1, blockPos);
        }
        if (stringArray.length > 5 && stringArray.length <= 8 && "detect".equals(stringArray[4])) {
            return CommandExecuteAt.func_175771_a(stringArray, 5, blockPos);
        }
        if (stringArray.length == 9 && "detect".equals(stringArray[4])) {
            return CommandExecuteAt.getListOfStringsMatchingLastWord(stringArray, Block.blockRegistry.getKeys());
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

