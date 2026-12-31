package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class CreativeTabRegistry {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NullOuroboros.MODID);

    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .icon(() -> ItemRegistry.BLACKMETAL_PANEL.get().getDefaultInstance())
            .title(Component.translatable("tab.null_ouroboros.main"))
            .displayItems((parameters, output) -> {
                //Other
                output.accept(ItemRegistry.IGNITION_KEY.get());

                //Resources
                output.accept(ItemRegistry.BLACKMETAL_PANEL.get());
                output.accept(ItemRegistry.METALLIC_HYDROGEN_CANISTER.get());

                //World
                output.accept(BlockRegistry.ASH_PILE.get());
                output.accept(BlockRegistry.ASH_BLOCK.get());
                output.accept(BlockRegistry.TRAMPLED_ASH.get());

                //Blackmetal misc
                output.accept(BlockRegistry.BLACKMETAL_TRUSS.get());
                output.accept(BlockRegistry.DROPLIGHT.get());
                output.accept(BlockRegistry.BROKEN_DROPLIGHT.get());
                output.accept(BlockRegistry.GENERIC_FLOATING_BLOCK.get());
                output.accept(BlockRegistry.INDUSTRIAL_BUTTON.get());
                output.accept(BlockRegistry.INDUSTRIAL_PRESSURE_PLATE.get());
                output.accept(BlockRegistry.INDUSTRIAL_LEVER.get());

                //Blackmetal plate
                output.accept(BlockRegistry.BLACKMETAL_PLATE.get());
                output.accept(BlockRegistry.BLACKMETAL_PLATE_STAIRS.get());
                output.accept(BlockRegistry.BLACKMETAL_PLATE_SLAB.get());
                output.accept(BlockRegistry.BLACKMETAL_PLATE_WALL.get());
                output.accept(BlockRegistry.BLACKMETAL_PLATE_BUTTON.get());
                output.accept(BlockRegistry.BLACKMETAL_PLATE_PRESSURE_PLATE.get());

                //Blackmetal tiles
                output.accept(BlockRegistry.BLACKMETAL_TILES.get());
                output.accept(BlockRegistry.BLACKMETAL_TILE_STAIRS.get());
                output.accept(BlockRegistry.BLACKMETAL_TILE_SLAB.get());
                output.accept(BlockRegistry.BLACKMETAL_TILE_WALL.get());
                output.accept(BlockRegistry.BLACKMETAL_TILE_BUTTON.get());
                output.accept(BlockRegistry.BLACKMETAL_TILE_PRESSURE_PLATE.get());

                //Blackmetal support
                output.accept(BlockRegistry.BLACKMETAL_SUPPORT.get());
                output.accept(BlockRegistry.BLACKMETAL_SUPPORT_STAIRS.get());
                output.accept(BlockRegistry.BLACKMETAL_SUPPORT_SLAB.get());
                output.accept(BlockRegistry.BLACKMETAL_SUPPORT_WALL.get());
                output.accept(BlockRegistry.BLACKMETAL_SUPPORT_BUTTON.get());
                output.accept(BlockRegistry.BLACKMETAL_SUPPORT_PRESSURE_PLATE.get());

                //Misc
                output.accept(BlockRegistry.NONEXISTENCE.get());

                //Debug
                output.accept(BlockRegistry.ENTROPIC_CASCADE_FACILITATOR.get());
                output.accept(BlockRegistry.DEBUG_FRACTURE_MAKER.get());
            })
            .build()
    );
}
