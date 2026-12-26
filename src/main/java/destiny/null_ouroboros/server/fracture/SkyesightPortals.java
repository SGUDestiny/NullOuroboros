package destiny.null_ouroboros.server.fracture;

import com.skyeshade.skyesight.api.*;
import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.util.SharedConstants;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

public final class SkyesightPortals
{
	static final String MASK_PREFIX = "skyesight_mask";
	static final float PORTAL_SIZE = (FractureMask.CANVAS_HALF_SIZE_PADDED * 2f) / 16f;

	private SkyesightPortals()
	{
	}

	/** Shows a view while both portals of the link are in the world, and removes it otherwise. Call on the server thread. */
	public static void sync(MinecraftServer server, CausalityFracture fracture)
	{
		if(server == null || fracture == null)
			return;
		if(fracture.shouldRemove())
		{
			SkyesightPortalApi.remove(server, fracture.fractureId);
			return;
		}
		try
		{
			SkyesightPortalApi.register(server, PortalDefinition.builder(fracture.fractureId)
					.endpointA(endpoint(fracture, "alpha"))
					.endpointB(endpointVerge(fracture, "beta"))
					.apertures(mask(fracture), mask(fracture))
					.sides(PortalSidedness.BOTH)
					.entitySplicing(false)
					.build());
		}
		catch(IllegalArgumentException e)
		{
			SkyesightPortalApi.remove(server, fracture.fractureId);
		}
	}

	/** Skyesight keeps nothing between sessions, so every link is shown again when the server starts. */
	public static void syncAll(MinecraftServer server)
	{
		CausalityFractureAttachment attachment = server.overworld().getData(AttachmentRegistry.CAUSALITY_FRACTURE.get());
		for(CausalityFracture fracture : attachment.causalityFractures.values())
			if(fracture.fractureMask.textureLocation != null)
				sync(server, fracture);
	}

	private static PortalEndpoint endpoint(CausalityFracture fracture, String id)
	{
		return PortalEndpoint.of(id, Level.OVERWORLD, fracture.originPos.getCenter(),
				fracture.facing.getOpposite(), PORTAL_SIZE, PORTAL_SIZE);
	}

	private static PortalEndpoint endpointVerge(CausalityFracture fracture, String id)
	{
		return PortalEndpoint.of(id, SharedConstants.VERGE_DIMENSION, fracture.destinationPos.getCenter(),
				fracture.facing.getOpposite(), PORTAL_SIZE, PORTAL_SIZE);
	}

	private static PortalAperture mask(CausalityFracture fracture)
	{
		return PortalAperture.texture(fracture.fractureMask.textureLocation);
	}
}
