package destiny.null_ouroboros.client.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DebugConfig {
    public static final String ID = "debug";

    public static ModConfigSpec.BooleanValue renderDebugRiftPreview;

    public static void create(ModConfigSpec.Builder builder) {
        renderDebugRiftPreview = builder
                .translation("config.client.renderDebugRiftPreview")
                .define("renderDebugRiftPreview", false);
    }
}
