package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.entity.FallingAshPileEntity;
import destiny.null_ouroboros.server.entity.FallingDroplightEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EntityRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, NullOuroboros.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<FallingDroplightEntity>> FALLING_DROPLIGHT = ENTITIES.register("falling_droplight",
            () -> EntityType.Builder.<FallingDroplightEntity>of(FallingDroplightEntity::new, MobCategory.MISC)
                    .sized(1f, 0.5f)
                    .build(ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "falling_ash_pile").toString()));
    public static final DeferredHolder<EntityType<?>, EntityType<FallingAshPileEntity>> FALLING_ASH_PILE = ENTITIES.register("falling_ash_pile",
            () -> EntityType.Builder.<FallingAshPileEntity>of(FallingAshPileEntity::new, MobCategory.MISC)
                    .sized(1f, 0.5f)
                    .build(ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "falling_ash_pile").toString()));
}
