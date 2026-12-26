package destiny.null_ouroboros.client.network;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ClientPacketHandler {
    public static void handleTeleportMomentumPacket(Vector3f speed) {
        Player player = Minecraft.getInstance().player;

        if (player != null) {
            player.setDeltaMovement(new Vec3(speed));
        }
    }
}
