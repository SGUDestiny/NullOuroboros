package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.block.block_entity.DebugFractureMakerBlockEntity;
import destiny.null_ouroboros.server.block.block_entity.EntropicCascadeFacilitatorBlockEntity;
import destiny.null_ouroboros.server.block.block_entity.GenericFloatingBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class BlockEntityRegistry {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, NullOuroboros.MODID);

    public static final Supplier<BlockEntityType<GenericFloatingBlockEntity>> GENERIC_FLOATING_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("generic_floating_block_entity", () -> BlockEntityType.Builder.of(GenericFloatingBlockEntity::new,
                                    BlockRegistry.GENERIC_FLOATING_BLOCK.get()).build(null));
    public static final Supplier<BlockEntityType<EntropicCascadeFacilitatorBlockEntity>> ENTROPIC_CASCADE_FACILITATOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("entropic_cascade_facilitator_block_entity", () -> BlockEntityType.Builder.of(EntropicCascadeFacilitatorBlockEntity::new,
                    BlockRegistry.ENTROPIC_CASCADE_FACILITATOR.get()).build(null));
    public static final Supplier<BlockEntityType<DebugFractureMakerBlockEntity>> DEBUG_FRACTURE_MAKER_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("debug_fracture_maker_block_entity", () -> BlockEntityType.Builder.of(DebugFractureMakerBlockEntity::new,
                    BlockRegistry.DEBUG_FRACTURE_MAKER.get()).build(null));
}
