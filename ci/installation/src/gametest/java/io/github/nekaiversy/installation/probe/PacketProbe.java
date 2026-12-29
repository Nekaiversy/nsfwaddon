package io.github.nekaiversy.installation.probe;

import io.github.nekaiversy.installation.LandingProbe;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

@Mixin(net.minecraft.server.network.ServerCommonPacketListenerImpl.class)
abstract class PacketProbe {
    @SuppressWarnings({"unchecked","rawtypes"})
    @Inject(method="send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;)V",at=@At("HEAD"))
    private void installation$size(Packet<?> packet,io.netty.channel.ChannelFutureListener listener,CallbackInfo ci){
        if(!LandingProbe.measure || !(packet instanceof ClientboundCustomPayloadPacket p)
                || !(p.payload().getClass().getName().equals("io.github.nekaiversy.nsfwaddon.gore.GoreEvent"))
                || !((Object)this instanceof ServerGamePacketListenerImpl link))return;
        var buffer=new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(),link.player.registryAccess());
        try{
            StreamCodec codec=(StreamCodec)p.payload().getClass().getField("CODEC").get(null);
            codec.encode(buffer,p.payload());
            LandingProbe.bytes.addAndGet(buffer.readableBytes());
            LandingProbe.packets.incrementAndGet();
            if(!p.payload().equals(codec.decode(buffer)) || buffer.readableBytes()!=0)
                throw new AssertionError("Packet did not round trip");
        }catch(ReflectiveOperationException e){throw new AssertionError(e);}
        finally{buffer.release();}
    }
}
