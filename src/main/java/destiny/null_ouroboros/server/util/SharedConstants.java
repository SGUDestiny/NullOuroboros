package destiny.null_ouroboros.server.util;

import destiny.null_ouroboros.NullOuroboros;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class SharedConstants {
    public static final ResourceKey<Level> VERGE_DIMENSION = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "verge_of_reality"));

    public SharedConstants() {

    }
}
