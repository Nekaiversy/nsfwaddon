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
    public static final int SYNC=0, OPEN=1, BREAK=2, TISSUE=3, FALL=4, AGE=5;
    public static final Type<GoreEvent> TYPE = new Type<>(Identifier.fromNamespaceAndPath("nsfwaddon","gore_v2"));
    public static final StreamCodec<RegistryFriendlyByteBuf,GoreEvent> CODEC=CustomPacketPayload.codec(
            (e,b)->{b.writeByte(e.kind);b.writeVarInt(e.subject);b.writeVarInt(e.value);b.writeVarInt(e.extra);
                if(e.kind==BREAK){b.writeDouble(e.x);b.writeDouble(e.y);b.writeDouble(e.z);}
                else if(e.kind==FALL && e.value!=0){b.writeFloat((float)e.x);b.writeFloat((float)e.y);b.writeFloat((float)e.z);}},
            b->{
                int kind=b.readUnsignedByte(),subject=b.readVarInt(),value=b.readVarInt(),extra=b.readVarInt();
                if(kind==BREAK)return new GoreEvent(kind,subject,value,extra,b.readDouble(),b.readDouble(),b.readDouble());
                if(kind==FALL && value!=0)return new GoreEvent(kind,subject,value,extra,b.readFloat(),b.readFloat(),b.readFloat());
                return new GoreEvent(kind,subject,value,extra,0,0,0);
            });
    @Override public Type<GoreEvent> type() {return TYPE;}
    public void send(ServerPlayer p) {
        if(ServerPlayNetworking.canSend(p,TYPE)) ServerPlayNetworking.send(p,this);
    }
}
