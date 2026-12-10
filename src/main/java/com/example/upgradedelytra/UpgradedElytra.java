package com.example.upgradedelytra;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class UpgradedElytra implements ModInitializer {
    public static final String MOD_ID = "upgradedelytra";
    public static final String UPGRADED_KEY = "upgraded_elytra";

    /** Minimum ticks between boosts (a real rocket is stronger, so this keeps it feeling similar). */
    private static final int COOLDOWN_TICKS = 4;
    private static final Map<UUID, Integer> LAST_BOOST = new ConcurrentHashMap<>();

    public static Item UPGRADE_CORE;

    public static boolean isUpgraded(ItemStack stack) {
        if (!stack.isOf(Items.ELYTRA)) return false;
        NbtComponent data = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT);
        return data.copyNbt().contains(UPGRADED_KEY);
    }

    @Override
    public void onInitialize() {
        Identifier coreId = Identifier.of(MOD_ID, "elytra_upgrade_core");
        UPGRADE_CORE = Registry.register(Registries.ITEM, coreId,
                new UpgradeCoreItem(new Item.Settings()
                        .registryKey(RegistryKey.of(RegistryKeys.ITEM, coreId))
                        .maxCount(16)));

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS)
                .register(entries -> entries.add(UPGRADE_CORE));

        PayloadTypeRegistry.playC2S().register(BoostPayload.ID, BoostPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(BoostPayload.ID, (payload, context) ->
                context.server().execute(() -> boost(context.player())));
    }

    private static void boost(ServerPlayerEntity player) {
        if (!player.isGliding()) return;
        if (!isUpgraded(player.getEquippedStack(EquipmentSlot.CHEST))) return;

        int now = player.age;
        Integer last = LAST_BOOST.get(player.getUuid());
        if (last != null && now - last < COOLDOWN_TICKS && now >= last) return;
        LAST_BOOST.put(player.getUuid(), now);

        // Same maths vanilla uses for a firework rocket boost.
        Vec3d look = player.getRotationVector();
        Vec3d vel = player.getVelocity();
        player.setVelocity(vel.add(
                look.x * 0.1 + (look.x * 1.5 - vel.x) * 0.5,
                look.y * 0.1 + (look.y * 1.5 - vel.y) * 0.5,
                look.z * 0.1 + (look.z * 1.5 - vel.z) * 0.5));
        player.networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(player));

        ServerWorld world = player.getServerWorld();
        world.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 0.6f, 1.0f);
        Vec3d back = player.getPos().subtract(look.multiply(0.6));
        world.spawnParticles(ParticleTypes.FIREWORK, back.x, back.y + 0.5, back.z,
                6, 0.1, 0.1, 0.1, 0.05);
    }
}
