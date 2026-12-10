package com.example.upgradedelytra;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class UpgradeCoreItem extends Item {
    public UpgradeCoreItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity player, Hand hand) {
        ItemStack core = player.getStackInHand(hand);
        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);

        if (!chest.isOf(Items.ELYTRA)) {
            if (!world.isClient) {
                player.sendMessage(Text.literal("Wear an Elytra to apply the upgrade."), true);
            }
            return ActionResult.FAIL;
        }
        if (UpgradedElytra.isUpgraded(chest)) {
            if (!world.isClient) {
                player.sendMessage(Text.literal("This Elytra is already upgraded."), true);
            }
            return ActionResult.FAIL;
        }

        if (!world.isClient) {
            chest.apply(DataComponentTypes.CUSTOM_DATA,
                    net.minecraft.component.type.NbtComponent.DEFAULT,
                    c -> c.apply(nbt -> nbt.putBoolean(UpgradedElytra.UPGRADED_KEY, true)));
            chest.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
            chest.set(DataComponentTypes.CUSTOM_NAME,
                    Text.literal("Upgraded Elytra")
                            .setStyle(Style.EMPTY.withColor(Formatting.AQUA).withItalic(false)));
            world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_BEACON_ACTIVATE,
                    SoundCategory.PLAYERS, 1.0f, 1.5f);
            core.decrementUnlessCreative(1, player);
            player.sendMessage(Text.literal("Elytra upgraded! Hold Ctrl while gliding to boost."), true);
        }
        return ActionResult.SUCCESS;
    }
}
