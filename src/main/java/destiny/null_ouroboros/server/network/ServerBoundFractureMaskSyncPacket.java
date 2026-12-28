package destiny.null_ouroboros.server.network;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ServerBoundFractureMaskSyncPacket(BlockPos pos, ResourceLocation location) implements CustomPacketPayload {
	public static final Type<ServerBoundFractureMaskSyncPacket> TYPE = new Type<>(
			ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "fracture_mask_sync"));

	public static final StreamCodec<ByteBuf, ServerBoundFractureMaskSyncPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, ServerBoundFractureMaskSyncPacket::pos,
			ResourceLocation.STREAM_CODEC, ServerBoundFractureMaskSyncPacket::location,
			ServerBoundFractureMaskSyncPacket::new
	);

	@Override
	public Type<ServerBoundFractureMaskSyncPacket> type() {
		return TYPE;
	}

	public static void handle(ServerBoundFractureMaskSyncPacket packet, IPayloadContext ctx)
	{
		ctx.enqueueWork(() ->
			{
				ServerPlayer player = (ServerPlayer) ctx.player();
				Level level = player.level();

				CausalityFracture fracture = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE).causalityFractures.get(packet.pos);
				if(fracture != null)
					fracture.fractureMask.textureLocation = packet.location;
			});
	}
}
