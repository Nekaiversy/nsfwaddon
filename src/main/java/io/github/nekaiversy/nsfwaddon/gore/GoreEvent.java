package io.github.nekaiversy.nsfwaddon.gore;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

/** One-way world settings and one-shot visuals. Commands handle all mutations. */
public record GoreEvent(int kind, int subject, int value, int extra, double x, double y, double z)
        implements CustomPacketPayload {
    public static final int SYNC=0, OPEN=1, BREAK=2, TISSUE=3, FALL=4;
    public static final Type<GoreEvent> TYPE = new Type<>(Identifier.fromNamespaceAndPath("nsfwaddon","gore_v1"));
    public static final StreamCodec<RegistryFriendlyByteBuf,GoreEvent> CODEC=CustomPacketPayload.codec(
            (e,b)->{b.writeByte(e.kind);b.writeVarInt(e.subject);b.writeVarInt(e.value);b.writeVarInt(e.extra);
                b.writeDouble(e.x);b.writeDouble(e.y);b.writeDouble(e.z);},
            b->new GoreEvent(b.readUnsignedByte(),b.readVarInt(),b.readVarInt(),b.readVarInt(),
                    b.readDouble(),b.readDouble(),b.readDouble()));
    @Override public Type<GoreEvent> type() {return TYPE;}
    public void send(ServerPlayer p) {
        if(ServerPlayNetworking.canSend(p,TYPE)) ServerPlayNetworking.send(p,this);
    }
}
