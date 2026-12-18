package destiny.null_ouroboros.client.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DebugConfig {
    public static final String ID = "debug";

    public static ModConfigSpec.BooleanValue renderDebugFracturePreview;
    public static ModConfigSpec.IntValue causalityFractureSeed;

    public static void create(ModConfigSpec.Builder builder) {
        renderDebugFracturePreview = builder
                .translation("config.client.renderDebugFracturePreview")
                .define("renderDebugRiftPreview", false);
        causalityFractureSeed = builder
                .translation("config.client.causalityFractureSeed")
                .defineInRange("causalityFractureSeed", 1, 1, Integer.MAX_VALUE);
    }
}
