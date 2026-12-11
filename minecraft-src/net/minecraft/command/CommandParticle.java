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
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class CommandParticle
extends CommandBase {
    @Override
    public String getCommandName() {
        return "particle";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.particle.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray2) throws CommandException {
        World world;
        if (stringArray2.length < 8) {
            throw new WrongUsageException("commands.particle.usage", new Object[0]);
        }
        boolean \u26033 = false;
        EnumParticleTypes \u26032 = null;
        for (EnumParticleTypes enumParticleTypes : EnumParticleTypes.values()) {
            if (enumParticleTypes.hasArguments()) {
                if (!stringArray2[0].startsWith(enumParticleTypes.getParticleName())) continue;
                \u26033 = true;
                \u26032 = enumParticleTypes;
                break;
            }
            if (!stringArray2[0].equals(enumParticleTypes.getParticleName())) continue;
            \u26033 = true;
            \u26032 = enumParticleTypes;
            break;
        }
        if (!\u26033) {
            throw new CommandException("commands.particle.notFound", stringArray2[0]);
        }
        String string = stringArray2[0];
        Vec3 \u26034 = iCommandSender.getPositionVector();
        double \u26035 = (float)CommandParticle.parseDouble(\u26034.xCoord, stringArray2[1], true);
        double \u26036 = (float)CommandParticle.parseDouble(\u26034.yCoord, stringArray2[2], true);
        double \u26037 = (float)CommandParticle.parseDouble(\u26034.zCoord, stringArray2[3], true);
        double \u26038 = (float)CommandParticle.parseDouble(stringArray2[4]);
        double \u26039 = (float)CommandParticle.parseDouble(stringArray2[5]);
        double \u260310 = (float)CommandParticle.parseDouble(stringArray2[6]);
        double \u260311 = (float)CommandParticle.parseDouble(stringArray2[7]);
        int \u260312 = 0;
        if (stringArray2.length > 8) {
            \u260312 = CommandParticle.parseInt(stringArray2[8], 0);
        }
        boolean \u260313 = false;
        if (stringArray2.length > 9 && "force".equals(stringArray2[9])) {
            \u260313 = true;
        }
        if ((world = iCommandSender.getEntityWorld()) instanceof WorldServer) {
            WorldServer worldServer = (WorldServer)world;
            int[] \u260314 = new int[\u26032.getArgumentCount()];
            if (\u26032.hasArguments()) {
                String[] stringArray3 = stringArray2[0].split("_", 3);
                for (int i = 1; i < stringArray3.length; ++i) {
                    try {
                        \u260314[i - 1] = Integer.parseInt(stringArray3[i]);
                        continue;
                    }
                    catch (NumberFormatException numberFormatException) {
                        throw new CommandException("commands.particle.notFound", stringArray2[0]);
                    }
                }
            }
            worldServer.spawnParticle(\u26032, \u260313, \u26035, \u26036, \u26037, \u260312, \u26038, \u26039, \u260310, \u260311, \u260314);
            CommandParticle.notifyOperators(iCommandSender, (ICommand)this, "commands.particle.success", string, Math.max(\u260312, 1));
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandParticle.getListOfStringsMatchingLastWord(stringArray, EnumParticleTypes.getParticleNames());
        }
        if (stringArray.length > 1 && stringArray.length <= 4) {
            return CommandParticle.func_175771_a(stringArray, 1, blockPos);
        }
        if (stringArray.length == 10) {
            return CommandParticle.getListOfStringsMatchingLastWord(stringArray, "normal", "force");
        }
        return null;
    }
}

