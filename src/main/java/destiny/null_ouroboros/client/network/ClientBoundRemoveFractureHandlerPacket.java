package destiny.null_ouroboros.client.network;

import destiny.null_ouroboros.NullOuroboros;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientBoundRemoveFractureHandlerPacket(BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos,
                                                     ResourceKey<Level> destinationLevel) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientBoundRemoveFractureHandlerPacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "remove_fracture_handler"));

    public static final StreamCodec<ByteBuf, ClientBoundRemoveFractureHandlerPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ClientBoundRemoveFractureHandlerPacket::originPos,
            ResourceKey.streamCodec(Registries.DIMENSION), ClientBoundRemoveFractureHandlerPacket::originLevel,
            BlockPos.STREAM_CODEC, ClientBoundRemoveFractureHandlerPacket::destinationPos,
            ResourceKey.streamCodec(Registries.DIMENSION), ClientBoundRemoveFractureHandlerPacket::destinationLevel,
            ClientBoundRemoveFractureHandlerPacket::new
    );

    @Override
    public CustomPacketPayload.Type<ClientBoundRemoveFractureHandlerPacket> type() {
        return TYPE;
    }

    public static void handle(ClientBoundRemoveFractureHandlerPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientPacketHandler.handleRemoveFractureHandler(packet.originPos, packet.originLevel, packet.destinationPos,
                packet.destinationLevel));
    }
}
