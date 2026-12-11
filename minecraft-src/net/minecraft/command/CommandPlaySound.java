/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class CommandPlaySound
extends CommandBase {
    @Override
    public String getCommandName() {
        return "playsound";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.playsound.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender2, String[] stringArray) throws CommandException {
        ICommandSender iCommandSender2;
        if (stringArray.length < 2) {
            throw new WrongUsageException(this.getCommandUsage(iCommandSender2), new Object[0]);
        }
        int n = 0;
        String \u26032 = stringArray[n++];
        EntityPlayerMP \u26033 = CommandPlaySound.getPlayer(iCommandSender2, stringArray[n++]);
        Vec3 \u26034 = iCommandSender2.getPositionVector();
        double \u26035 = \u26034.xCoord;
        if (stringArray.length > n) {
            \u26035 = CommandPlaySound.parseDouble(\u26035, stringArray[n++], true);
        }
        double \u26036 = \u26034.yCoord;
        if (stringArray.length > n) {
            \u26036 = CommandPlaySound.parseDouble(\u26036, stringArray[n++], 0, 0, false);
        }
        double \u26037 = \u26034.zCoord;
        if (stringArray.length > n) {
            \u26037 = CommandPlaySound.parseDouble(\u26037, stringArray[n++], true);
        }
        double \u26038 = 1.0;
        if (stringArray.length > n) {
            \u26038 = CommandPlaySound.parseDouble(stringArray[n++], 0.0, 3.4028234663852886E38);
        }
        double \u26039 = 1.0;
        if (stringArray.length > n) {
            \u26039 = CommandPlaySound.parseDouble(stringArray[n++], 0.0, 2.0);
        }
        double \u260310 = 0.0;
        if (stringArray.length > n) {
            \u260310 = CommandPlaySound.parseDouble(stringArray[n], 0.0, 1.0);
        }
        double \u260311 = \u26038 > 1.0 ? \u26038 * 16.0 : 16.0;
        double \u260312 = \u26033.getDistance(\u26035, \u26036, \u26037);
        if (\u260312 > \u260311) {
            if (\u260310 <= 0.0) {
                throw new CommandException("commands.playsound.playerTooFar", \u26033.getName());
            }
            double d = \u26035 - \u26033.posX;
            \u2603 = \u26036 - \u26033.posY;
            \u2603 = \u26037 - \u26033.posZ;
            \u2603 = Math.sqrt(d * d + \u2603 * \u2603 + \u2603 * \u2603);
            if (\u2603 > 0.0) {
                \u26035 = \u26033.posX + d / \u2603 * 2.0;
                \u26036 = \u26033.posY + \u2603 / \u2603 * 2.0;
                \u26037 = \u26033.posZ + \u2603 / \u2603 * 2.0;
            }
            \u26038 = \u260310;
        }
        \u26033.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(\u26032, \u26035, \u26036, \u26037, (float)\u26038, (float)\u26039));
        CommandPlaySound.notifyOperators(iCommandSender2, (ICommand)this, "commands.playsound.success", \u26032, \u26033.getName());
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 2) {
            return CommandPlaySound.getListOfStringsMatchingLastWord(stringArray, MinecraftServer.getServer().getAllUsernames());
        }
        if (stringArray.length > 2 && stringArray.length <= 5) {
            return CommandPlaySound.func_175771_a(stringArray, 2, blockPos);
        }
        return null;
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 1;
    }
}

