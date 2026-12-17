package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.server.datagen.blocksets.BricksBlockset;
import destiny.null_ouroboros.server.datagen.blocksets.StoneBlockset;
import destiny.null_ouroboros.server.datagen.blocksets.WoodBlockset;

import java.util.List;

public class BlocksetRegistry {
    public static final List<StoneBlockset> STONE_BLOCKSETS = List.of(
            new StoneBlockset(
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
            new StoneBlockset(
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
            new StoneBlockset(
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

    public static final List<BricksBlockset> BRICKS_BLOCKSETS = List.of();

    public static final List<WoodBlockset> WOOD_BLOCKSETS = List.of();
}
