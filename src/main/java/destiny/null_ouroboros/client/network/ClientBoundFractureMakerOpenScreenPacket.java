package destiny.null_ouroboros.client.network;

import destiny.null_ouroboros.NullOuroboros;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientBoundFractureMakerOpenScreenPacket(BlockPos makerPos) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientBoundFractureMakerOpenScreenPacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "fracture_maker_open_screen"));

    public static final StreamCodec<ByteBuf, ClientBoundFractureMakerOpenScreenPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ClientBoundFractureMakerOpenScreenPacket::makerPos,
            ClientBoundFractureMakerOpenScreenPacket::new
    );

    @Override
    public CustomPacketPayload.Type<ClientBoundFractureMakerOpenScreenPacket> type() {
        return TYPE;
    }

    public static void handle(ClientBoundFractureMakerOpenScreenPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientPacketHandler.handleFractureMakerOpenScreen(packet.makerPos));
    }
}
