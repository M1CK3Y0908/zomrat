/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.command;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.NumberInvalidException;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;

public class CommandEffect
extends CommandBase {
    @Override
    public String getCommandName() {
        return "effect";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getCommandUsage(ICommandSender iCommandSender) {
        return "commands.effect.usage";
    }

    @Override
    public void processCommand(ICommandSender iCommandSender, String[] stringArray) throws CommandException {
        int \u26032;
        if (stringArray.length < 2) {
            throw new WrongUsageException("commands.effect.usage", new Object[0]);
        }
        EntityLivingBase entityLivingBase = CommandEffect.getEntity(iCommandSender, stringArray[0], EntityLivingBase.class);
        if (stringArray[1].equals("clear")) {
            if (entityLivingBase.getActivePotionEffects().isEmpty()) {
                throw new CommandException("commands.effect.failure.notActive.all", entityLivingBase.getName());
            }
            entityLivingBase.clearActivePotions();
            CommandEffect.notifyOperators(iCommandSender, (ICommand)this, "commands.effect.success.removed.all", entityLivingBase.getName());
            return;
        }
        try {
            \u26032 = CommandEffect.parseInt(stringArray[1], 1);
        }
        catch (NumberInvalidException numberInvalidException) {
            Potion potion = Potion.getPotionFromResourceLocation(stringArray[1]);
            if (potion == null) {
                throw numberInvalidException;
            }
            \u26032 = potion.id;
        }
        int n = 600;
        \u2603 = 30;
        \u2603 = 0;
        if (\u26032 < 0 || \u26032 >= Potion.potionTypes.length || Potion.potionTypes[\u26032] == null) {
            throw new NumberInvalidException("commands.effect.notFound", \u26032);
        }
        Potion \u26033 = Potion.potionTypes[\u26032];
        if (stringArray.length >= 3) {
            \u2603 = CommandEffect.parseInt(stringArray[2], 0, 1000000);
            n = \u26033.isInstant() ? \u2603 : \u2603 * 20;
        } else if (\u26033.isInstant()) {
            n = 1;
        }
        if (stringArray.length >= 4) {
            \u2603 = CommandEffect.parseInt(stringArray[3], 0, 255);
        }
        boolean \u26034 = true;
        if (stringArray.length >= 5 && "true".equalsIgnoreCase(stringArray[4])) {
            \u26034 = false;
        }
        if (\u2603 > 0) {
            PotionEffect potionEffect = new PotionEffect(\u26032, n, \u2603, false, \u26034);
            entityLivingBase.addPotionEffect(potionEffect);
            CommandEffect.notifyOperators(iCommandSender, (ICommand)this, "commands.effect.success", new ChatComponentTranslation(potionEffect.getEffectName(), new Object[0]), \u26032, \u2603, entityLivingBase.getName(), \u2603);
            return;
        }
        if (!entityLivingBase.isPotionActive(\u26032)) {
            throw new CommandException("commands.effect.failure.notActive", new ChatComponentTranslation(\u26033.getName(), new Object[0]), entityLivingBase.getName());
        }
        entityLivingBase.removePotionEffect(\u26032);
        CommandEffect.notifyOperators(iCommandSender, (ICommand)this, "commands.effect.success.removed", new ChatComponentTranslation(\u26033.getName(), new Object[0]), entityLivingBase.getName());
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender iCommandSender, String[] stringArray, BlockPos blockPos) {
        if (stringArray.length == 1) {
            return CommandEffect.getListOfStringsMatchingLastWord(stringArray, this.getAllUsernames());
        }
        if (stringArray.length == 2) {
            return CommandEffect.getListOfStringsMatchingLastWord(stringArray, Potion.getPotionLocations());
        }
        if (stringArray.length == 5) {
            return CommandEffect.getListOfStringsMatchingLastWord(stringArray, "true", "false");
        }
        return null;
    }

    protected String[] getAllUsernames() {
        return MinecraftServer.getServer().getAllUsernames();
    }

    @Override
    public boolean isUsernameIndex(String[] stringArray, int n) {
        return n == 0;
    }
}

