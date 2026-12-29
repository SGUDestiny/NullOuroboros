package destiny.null_ouroboros.client.network;

import destiny.null_ouroboros.NullOuroboros;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientBoundFractureMakerHeightmappingPacket(BlockPos heightmappedPosition) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientBoundFractureMakerHeightmappingPacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "fracture_maker_heightmapping_client"));

    public static final StreamCodec<ByteBuf, ClientBoundFractureMakerHeightmappingPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ClientBoundFractureMakerHeightmappingPacket::heightmappedPosition,
            ClientBoundFractureMakerHeightmappingPacket::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClientBoundFractureMakerHeightmappingPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientPacketHandler.handleFractureMakerHeightmapping(packet.heightmappedPosition));
    }
}
