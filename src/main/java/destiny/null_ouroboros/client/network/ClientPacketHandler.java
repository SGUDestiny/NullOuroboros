package destiny.null_ouroboros.client.network;

import destiny.null_ouroboros.client.event.ClientEvents;
import destiny.null_ouroboros.client.render.fracture.CausalityFractureHolder;
import destiny.null_ouroboros.client.render.fracture.FractureToRemove;
import destiny.null_ouroboros.client.render.screen.DebugFractureMakerScreen;
import destiny.null_ouroboros.server.block.block_entity.DebugFractureMakerBlockEntity;
import destiny.null_ouroboros.server.fracture.FractureLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ClientPacketHandler {
    public static void handleFractureMakerOpenScreen(BlockPos makerPos) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        if (!(level.getBlockEntity(makerPos) instanceof DebugFractureMakerBlockEntity fractureMaker)) return;

        Minecraft.getInstance().setScreen(new DebugFractureMakerScreen(fractureMaker));
    }

    public static void handleFractureMakerHeightmapping(BlockPos heightmappedPosition) {
        LocalPlayer player = Minecraft.getInstance().player;

        if (player == null) return;

        if (!(Minecraft.getInstance().screen instanceof DebugFractureMakerScreen debugFractureMakerScreen)) return;

        debugFractureMakerScreen.setHeightmappedPosition(heightmappedPosition);
    }

    public static void handleTeleportMomentumPacket(Vector3f speed) {
        Player player = Minecraft.getInstance().player;

        if (player != null) {
            player.setDeltaMovement(new Vec3(speed));
        }
    }

    public static void handleRemoveFractureHandler(BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos,
                                                   ResourceKey<Level> destinationLevel) {
        FractureLocation fractureLocation = new FractureLocation(originPos, originLevel);
        FractureLocation fractureLocation1 = new FractureLocation(destinationPos, destinationLevel);

        CausalityFractureHolder holder = ClientEvents.fractureHolders.get(fractureLocation);
        if (holder == null) return;

        holder.unregisterHolder();
        ClientEvents.fractureHolders.remove(fractureLocation);

        CausalityFractureHolder holder1 = ClientEvents.fractureHolders.get(fractureLocation1);
        if (holder1 == null) return;

        holder1.unregisterHolder();
        ClientEvents.fractureHolders.remove(fractureLocation1);
    }
}
