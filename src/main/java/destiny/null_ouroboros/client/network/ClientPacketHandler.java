package destiny.null_ouroboros.client.network;

import destiny.null_ouroboros.client.event.ClientEvents;
import destiny.null_ouroboros.client.render.fracture.FractureToRemove;
import destiny.null_ouroboros.server.fracture.FractureLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;

public class ClientPacketHandler {
    public static void handleTeleportMomentumPacket(Vector3f speed) {
        Player player = Minecraft.getInstance().player;

        if (player != null) {
            player.setDeltaMovement(new Vec3(speed));
        }
    }

    public static void handleRemoveFractureHandler(BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos,
                                                   ResourceKey<Level> destinationLevel) {
        FractureToRemove fractureToRemove = new FractureToRemove(new FractureLocation(originPos, originLevel), 0);
        FractureToRemove fractureToRemove1 = new FractureToRemove(new FractureLocation(destinationPos, destinationLevel), 0);

        ClientEvents.fractureHoldersToRemove.add(fractureToRemove);
        ClientEvents.fractureHoldersToRemove.add(fractureToRemove1);

        LOGGER.info("Added fracture to remove {} and {}", fractureToRemove, fractureToRemove1);
    }
}
