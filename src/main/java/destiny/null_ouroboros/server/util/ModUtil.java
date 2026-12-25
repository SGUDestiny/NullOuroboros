package destiny.null_ouroboros.server.util;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.stream.Stream;

public class ModUtil {
    public static VoxelShape buildShape(VoxelShape... from) {
        return Stream.of(from).reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR)).get();
    }

    public static ResourceKey<Level> levelKeyFromString(String dimensionString) {
        String[] split = dimensionString.split(":");

        if (split.length > 1) {
            return ResourceKey.create(ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("minecraft", "dimension")),
                    ResourceLocation.fromNamespaceAndPath(split[0], split[1]));
        }

        return null;
    }
}
