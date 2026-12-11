package com.example.dupemod.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Client -> server request. Carries no data: the server reads its own copy of the inventory. */
public record DupePayload() implements CustomPacketPayload {
    public static final DupePayload INSTANCE = new DupePayload();

    public static final CustomPacketPayload.Type<DupePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("dupemod", "dupe"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DupePayload> CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
