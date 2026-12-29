package destiny.null_ouroboros.server.network;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.util.ModUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ServerBoundFractureRemovePacket(BlockPos originPos, ResourceKey<Level> originLevel) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerBoundFractureRemovePacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "fracture_maker_remove_fracture"));

    public static final StreamCodec<ByteBuf, ServerBoundFractureRemovePacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, ServerBoundFractureRemovePacket::originPos,
            ResourceKey.streamCodec(Registries.DIMENSION), ServerBoundFractureRemovePacket::originLevel,
            ServerBoundFractureRemovePacket::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerBoundFractureRemovePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            Level level = player.level();

            ServerLevel serverLevel = ModUtil.getLevelOfKey(level, packet.originLevel);
            if (serverLevel == null) return;

            CausalityFractureAttachment.removeFracture(serverLevel, packet.originPos);
        });
    }
}