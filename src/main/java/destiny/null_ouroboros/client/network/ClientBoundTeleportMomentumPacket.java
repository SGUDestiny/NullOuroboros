package destiny.null_ouroboros.client.network;

import destiny.null_ouroboros.NullOuroboros;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.joml.Vector3f;

public record ClientBoundTeleportMomentumPacket(Vector3f speed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientBoundTeleportMomentumPacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "teleport_momentum"));

    public static final StreamCodec<ByteBuf, ClientBoundTeleportMomentumPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VECTOR3F, ClientBoundTeleportMomentumPacket::speed,
            ClientBoundTeleportMomentumPacket::new
    );

    @Override
    public CustomPacketPayload.Type<ClientBoundTeleportMomentumPacket> type() {
        return TYPE;
    }

    public static void handle(ClientBoundTeleportMomentumPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientPacketHandler.handleTeleportMomentumPacket(packet.speed));
    }
}
