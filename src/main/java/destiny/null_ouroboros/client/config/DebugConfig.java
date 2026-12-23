package destiny.null_ouroboros.client.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DebugConfig {
    public static final String ID = "debug";

    public static ModConfigSpec.BooleanValue renderDebugFracturePoints;

    public static void create(ModConfigSpec.Builder builder) {
        renderDebugFracturePoints = builder
                .translation("config.client.renderDebugFracturePoints")
                .define("renderDebugFracturePoints", false);
    }
}
