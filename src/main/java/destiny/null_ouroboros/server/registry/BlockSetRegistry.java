package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.server.datagen.blocksets.BricksBlockSet;
import destiny.null_ouroboros.server.datagen.blocksets.StoneBlockSet;
import destiny.null_ouroboros.server.datagen.blocksets.WoodBlockSet;

import java.util.List;

public class BlockSetRegistry {
    public static final List<StoneBlockSet> STONE_BLOCKSETS = List.of(
            new StoneBlockSet(
                    "blackmetal_plate",
                    "blackmetal_plate",
                    "blackmetal/plate",
                    "blackmetal_panel",
                    2,
                    false,
                    false,
                    false,
                    ""
            ),
            new StoneBlockSet(
                    "blackmetal_tile",
                    "blackmetal_tiles",
                    "blackmetal/tiles",
                    "blackmetal_panel",
                    2,
                    false,
                    false,
                    false,
                    "s"
            ),
            new StoneBlockSet(
                    "blackmetal_support",
                    "blackmetal_support",
                    "blackmetal/support",
                    "blackmetal_panel",
                    2,
                    false,
                    false,
                    false,
                    ""
            )
    );

    public static final List<BricksBlockSet> BRICKS_BLOCKSETS = List.of();

    public static final List<WoodBlockSet> WOOD_BLOCKSETS = List.of();
}
