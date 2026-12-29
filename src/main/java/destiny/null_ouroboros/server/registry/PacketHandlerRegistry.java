package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.client.network.ClientBoundFractureMakerHeightmappingPacket;
import destiny.null_ouroboros.client.network.ClientBoundFractureMakerOpenScreenPacket;
import destiny.null_ouroboros.client.network.ClientBoundRemoveFractureHandlerPacket;
import destiny.null_ouroboros.client.network.ClientBoundTeleportMomentumPacket;
import destiny.null_ouroboros.server.network.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class PacketHandlerRegistry {
	@SubscribeEvent
	public static void registerPackets(final RegisterPayloadHandlersEvent event) {
		final PayloadRegistrar registrar = event.registrar("1");

		//Server
		registrar.playToServer(
				ServerBoundFractureMaskSyncPacket.TYPE,
				ServerBoundFractureMaskSyncPacket.STREAM_CODEC,
				ServerBoundFractureMaskSyncPacket::handle
		);
		registrar.playToServer(
				ServerBoundFractureMakerSetPacket.TYPE,
				ServerBoundFractureMakerSetPacket.STREAM_CODEC,
				ServerBoundFractureMakerSetPacket::handle
		);
		registrar.playToServer(
				ServerBoundFractureMakerHeightmappingPacket.TYPE,
				ServerBoundFractureMakerHeightmappingPacket.STREAM_CODEC,
				ServerBoundFractureMakerHeightmappingPacket::handle
		);
		registrar.playToServer(
				ServerBoundFractureCreatePacket.TYPE,
				ServerBoundFractureCreatePacket.STREAM_CODEC,
				ServerBoundFractureCreatePacket::handle
		);
		registrar.playToServer(
				ServerBoundFractureRemovePacket.TYPE,
				ServerBoundFractureRemovePacket.STREAM_CODEC,
				ServerBoundFractureRemovePacket::handle
		);

		//Client
		registrar.playToClient(
				ClientBoundTeleportMomentumPacket.TYPE,
				ClientBoundTeleportMomentumPacket.STREAM_CODEC,
				ClientBoundTeleportMomentumPacket::handle
		);
		registrar.playToClient(
				ClientBoundRemoveFractureHandlerPacket.TYPE,
				ClientBoundRemoveFractureHandlerPacket.STREAM_CODEC,
				ClientBoundRemoveFractureHandlerPacket::handle
		);
		registrar.playToClient(
				ClientBoundFractureMakerHeightmappingPacket.TYPE,
				ClientBoundFractureMakerHeightmappingPacket.STREAM_CODEC,
				ClientBoundFractureMakerHeightmappingPacket::handle
		);
		registrar.playToClient(
				ClientBoundFractureMakerOpenScreenPacket.TYPE,
				ClientBoundFractureMakerOpenScreenPacket.STREAM_CODEC,
				ClientBoundFractureMakerOpenScreenPacket::handle
		);
	}
}
