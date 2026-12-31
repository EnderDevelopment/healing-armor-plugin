package com.example.healarmour;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ModCommands {
    private ModCommands() {
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("healarmour")
                        .executes(context -> healArmour(context.getSource().getPlayerOrException()))));
    }

    private static int healArmour(Player player) throws CommandSyntaxException {
        if (player.level().isClientSide()) {
            return Command.SINGLE_SUCCESS;
        }

        // Fully heal the player and repair all worn armour.
        player.setHealth(player.getMaxHealth());
        player.getFoodData().eat(20, 20.0F);
        player.clearFire();
        player.removeAllEffects();

        int repaired = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty() && stack.isDamageableItem()) {
                stack.setDamageValue(0);
                repaired++;
            }
        }
        ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
        if (!offHand.isEmpty() && offHand.isDamageableItem()) {
            offHand.setDamageValue(0);
            repaired++;
        }

        player.sendSystemMessage(Component.literal(
                "You have been fully healed and your armour repaired (" + repaired + " pieces)."));
        return Command.SINGLE_SUCCESS;
    }
}
