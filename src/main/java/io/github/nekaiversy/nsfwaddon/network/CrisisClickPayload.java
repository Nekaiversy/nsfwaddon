package io.github.nekaiversy.nsfwaddon.network;

import io.github.nekaiversy.nsfwaddon.NsfwAddon;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** A single press on the local player's crisis screen. */
public record CrisisClickPayload(int step) implements CustomPacketPayload {
    public static final Type<CrisisClickPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(NsfwAddon.MOD_ID, "crisis_click"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CrisisClickPayload> CODEC =
            CustomPacketPayload.codec((p,b) -> b.writeByte(p.step), b -> new CrisisClickPayload(b.readUnsignedByte()));

    @Override public Type<CrisisClickPayload> type() { return TYPE; }
}
