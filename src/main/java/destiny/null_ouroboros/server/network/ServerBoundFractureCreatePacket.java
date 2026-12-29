package destiny.null_ouroboros.server.network;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.util.ModUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerBoundFractureCreatePacket(BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos, ResourceKey<Level> destinationLevel,
                                              float facing) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerBoundFractureCreatePacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "fracture_maker_create_fracture"));

    public static final StreamCodec<ByteBuf, ServerBoundFractureCreatePacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ServerBoundFractureCreatePacket::originPos,
            ResourceKey.streamCodec(Registries.DIMENSION), ServerBoundFractureCreatePacket::originLevel,
            BlockPos.STREAM_CODEC, ServerBoundFractureCreatePacket::destinationPos,
            ResourceKey.streamCodec(Registries.DIMENSION), ServerBoundFractureCreatePacket::destinationLevel,
            ByteBufCodecs.FLOAT, ServerBoundFractureCreatePacket::facing,
            ServerBoundFractureCreatePacket::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerBoundFractureCreatePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            Level level = player.level();

            ServerLevel serverLevel = ModUtil.getLevelOfKey(level, packet.originLevel);
            if (serverLevel == null) return;

            CausalityFractureAttachment.createFractureBoth(packet.originPos, serverLevel, packet.destinationLevel, packet.destinationPos, Direction.fromYRot(packet.facing));
        });
    }
}
