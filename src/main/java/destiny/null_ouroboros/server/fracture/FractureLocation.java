package destiny.null_ouroboros.server.fracture;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record FractureLocation(BlockPos originPos, ResourceKey<Level> originLevel) {
}
