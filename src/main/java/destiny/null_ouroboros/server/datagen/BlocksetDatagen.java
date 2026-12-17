package destiny.null_ouroboros.server.datagen;

import destiny.null_ouroboros.NullOuroboros;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.io.IOException;
import java.nio.file.Path;

@EventBusSubscriber(modid = NullOuroboros.MODID)
public class BlocksetDatagen {
    public BlocksetDatagen() {
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event) {
        Path packOutput = event.getGenerator().getPackOutput().getOutputFolder();
        Path mainResources = packOutput.resolve("../../main/resources").normalize();

        try {
            if (event.includeClient()) {
                BlocksetClientProvider.run(mainResources);
            }
            if (event.includeServer()) {
                BlocksetServerProvider.run(mainResources);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}