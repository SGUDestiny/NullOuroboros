package destiny.null_ouroboros.server.network;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.client.network.ClientBoundFractureMakerHeightmappingPacket;
import destiny.null_ouroboros.client.network.ClientBoundRemoveFractureHandlerPacket;
import destiny.null_ouroboros.server.block.block_entity.DebugFractureMakerBlockEntity;
import destiny.null_ouroboros.server.event.CommonEvents;
import destiny.null_ouroboros.server.util.ModUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record ServerBoundFractureMakerHeightmappingPacket(String requestingPlayerUuid, BlockPos destinationPosition, ResourceKey<Level> destinationLevel) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ServerBoundFractureMakerHeightmappingPacket> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "fracture_maker_heightmapping"));

    public static final StreamCodec<ByteBuf, ServerBoundFractureMakerHeightmappingPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ServerBoundFractureMakerHeightmappingPacket::requestingPlayerUuid,
            BlockPos.STREAM_CODEC, ServerBoundFractureMakerHeightmappingPacket::destinationPosition,
            ResourceKey.streamCodec(Registries.DIMENSION), ServerBoundFractureMakerHeightmappingPacket::destinationLevel,
            ServerBoundFractureMakerHeightmappingPacket::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerBoundFractureMakerHeightmappingPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            Level level = player.level();

            ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, packet.destinationLevel);
            if (destinationLevel == null) return;

            ChunkPos destinationChunk = new ChunkPos(packet.destinationPosition);

            destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, true);
            BlockPos heightmappedPosition = destinationLevel.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, packet.destinationPosition);
            destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, false);

            heightmappedPosition = heightmappedPosition.offset(0, 2, 0);

            if (level.getServer() == null) return;

            ServerPlayer requestingPlayer = level.getServer().getPlayerList().getPlayer(UUID.fromString(packet.requestingPlayerUuid));
            if (requestingPlayer == null) return;

            PacketDistributor.sendToPlayer(requestingPlayer, new ClientBoundFractureMakerHeightmappingPacket(heightmappedPosition));
        });
    }
}
