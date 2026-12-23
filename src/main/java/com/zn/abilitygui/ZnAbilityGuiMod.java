package com.zn.abilitygui;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public class ZnAbilityGuiMod implements ModInitializer {
    @Override
    public void onInitialize() {
        UseItemCallback.EVENT.register((player, world, hand) -> openIfAbilityChest(player, hand));
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> openIfAbilityChest(player, hand));
    }

    private ActionResult openIfAbilityChest(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(Items.CHEST)) {
            return ActionResult.PASS;
        }
        String customName = stack.getName().getString();
        if (!customName.contains("Ability Selection") && !customName.contains("能力選択")) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity serverPlayer) {
            SimpleInventory inv = new SimpleInventory(27);
            ItemStack speedItem = new ItemStack(Items.FEATHER);
            speedItem.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, Text.literal("俊足 (zn_ab:speed)"));
            ItemStack clearItem = new ItemStack(Items.PAPER);
            clearItem.set(net.minecraft.component.DataComponentTypes.CUSTOM_NAME, Text.literal("解除 (zn_ab:none)"));
            inv.setStack(10, speedItem);
            inv.setStack(12, clearItem);

            serverPlayer.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, p) -> GenericContainerScreenHandler.createGeneric9x3(syncId, playerInventory, inv),
                Text.literal("Ability Selection")
            ));
        }
        return ActionResult.FAIL;
    }

    public static void applySpeed(ServerPlayerEntity player) {
        player.addCommandTag("ab_speed");
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 60, 1, false, false, true));
    }

    public static void clearAbilities(ServerPlayerEntity player) {
        player.removeCommandTag("ab_speed");
        player.removeStatusEffect(StatusEffects.SPEED);
    }
}
