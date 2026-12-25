package destiny.null_ouroboros.server.network;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;


public record ServerboundMaskRLPacket(BlockPos pos, ResourceLocation rl) implements CustomPacketPayload
{
	public static final Type<ServerboundMaskRLPacket> TYPE = new Type<>(
			ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "c2s_update_mask_rl"));

	public static final StreamCodec<ByteBuf, ServerboundMaskRLPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, ServerboundMaskRLPacket::pos,
			ResourceLocation.STREAM_CODEC, ServerboundMaskRLPacket::rl,
			ServerboundMaskRLPacket::new
	);

	@Override
	public Type<ServerboundMaskRLPacket> type()
	{
		return TYPE;
	}

	public static void handle(ServerboundMaskRLPacket packet, IPayloadContext ctx)
	{
		ctx.enqueueWork(() ->
			{
				ServerPlayer player = (ServerPlayer) ctx.player();
				Level level = player.level();

				CausalityFracture fracture = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE).causalityFractures.get(packet.pos);
				if(fracture != null)
					fracture.fractureMask.textureLocation = packet.rl;
			});
	}
}
