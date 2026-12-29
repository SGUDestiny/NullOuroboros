package destiny.null_ouroboros.server.network;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.block.block_entity.DebugFractureMakerBlockEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerBoundFractureMakerSetPacket(BlockPos makerPos, String makerMode, BlockPos relativePosition, ResourceKey<Level> destinationLevel,
                                                BlockPos destinationPosition) implements CustomPacketPayload {
    public static final Type<ServerBoundFractureMakerSetPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "fracture_maker_set"));

    public static final StreamCodec<ByteBuf, ServerBoundFractureMakerSetPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ServerBoundFractureMakerSetPacket::makerPos,
            ByteBufCodecs.STRING_UTF8, ServerBoundFractureMakerSetPacket::makerMode,
            BlockPos.STREAM_CODEC, ServerBoundFractureMakerSetPacket::relativePosition,
            ResourceKey.streamCodec(Registries.DIMENSION), ServerBoundFractureMakerSetPacket::destinationLevel,
            BlockPos.STREAM_CODEC, ServerBoundFractureMakerSetPacket::destinationPosition,
            ServerBoundFractureMakerSetPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerBoundFractureMakerSetPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            Level level = player.level();

            if (!(level.getBlockEntity(packet.makerPos) instanceof DebugFractureMakerBlockEntity fractureMaker)) return;

            fractureMaker.makerMode = DebugFractureMakerBlockEntity.MakerMode.valueOf(packet.makerMode);
            fractureMaker.relativePosition = packet.relativePosition;
            fractureMaker.destinationLevel = packet.destinationLevel;
            fractureMaker.destinationPosition = packet.destinationPosition;

            fractureMaker.markUpdated();
        });
    }
}
