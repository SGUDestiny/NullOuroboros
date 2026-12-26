package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.client.network.ClientBoundTeleportMomentumPacket;
import destiny.null_ouroboros.server.network.ServerboundMaskRLPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class PacketHandlerRegistry {
	@SubscribeEvent
	public static void registerPackets(final RegisterPayloadHandlersEvent event) {
		final PayloadRegistrar registrar = event.registrar("1");

		//Server
		registrar.playToServer(
				ServerboundMaskRLPacket.TYPE,
				ServerboundMaskRLPacket.STREAM_CODEC,
				ServerboundMaskRLPacket::handle
		);

		//Client
		registrar.playToClient(
				ClientBoundTeleportMomentumPacket.TYPE,
				ClientBoundTeleportMomentumPacket.STREAM_CODEC,
				ClientBoundTeleportMomentumPacket::handle
		);
	}
}
