/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command.server;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;

public class CommandSetDefaultSpawnpoint
extends CommandBase {
    @Override
    public String getCommandName() {
        return "setworldspawn";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.setworldspawn.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray2) throws CommandException {
        ICommandSender iCommandSender2;
        String[] stringArray2;
        BlockPos blockPos;
        if (stringArray2.length == 0) {
            blockPos = CommandSetDefaultSpawnpoint.getCommandSenderAsPlayer(iCommandSender2).getPosition();
        } else if (stringArray2.length == 3 && iCommandSender2.getEntityWorld() != null) {
            blockPos = CommandSetDefaultSpawnpoint.parseBlockPos(iCommandSender2, stringArray2, 0, true);
        } else {
            throw new WrongUsageException("commands.setworldspawn.usage", new Object[0]);
        }
        iCommandSender2.getEntityWorld().setSpawnPoint(blockPos);
        MinecraftServer.getServer().getConfigurationManager().sendPacketToAllPlayers(new S05PacketSpawnPosition(blockPos));
        CommandSetDefaultSpawnpoint.notifyOperators(iCommandSender2, (ICommand)this, "commands.setworldspawn.success", blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length > 0 && stringArray.length <= 3) {
            return CommandSetDefaultSpawnpoint.func_175771_a(stringArray, 0, blockPos);
        }
        return null;
    }
}

