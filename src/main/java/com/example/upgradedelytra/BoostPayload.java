package com.example.upgradedelytra;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Sent from client to server every tick the boost key is held while gliding. */
public record BoostPayload() implements CustomPayload {
    public static final CustomPayload.Id<BoostPayload> ID =
            new CustomPayload.Id<>(Identifier.of(UpgradedElytra.MOD_ID, "boost"));
    public static final PacketCodec<RegistryByteBuf, BoostPayload> CODEC =
            PacketCodec.unit(new BoostPayload());

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
