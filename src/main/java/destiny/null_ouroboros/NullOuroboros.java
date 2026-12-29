package destiny.null_ouroboros;

import destiny.null_ouroboros.client.config.ClientConfig;
import destiny.null_ouroboros.client.render.block_entity.EntropicCascadeFacilitatorBlockEntityRenderer;
import destiny.null_ouroboros.client.render.block_entity.GenericFloatingBlockEntityRenderer;
import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import destiny.null_ouroboros.server.registry.*;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

import static net.neoforged.fml.loading.FMLEnvironment.dist;

@Mod(NullOuroboros.MODID)
public class NullOuroboros {
    public static final String MODID = "null_ouroboros";
    public static final Logger LOGGER = LogUtils.getLogger();

    public NullOuroboros(IEventBus modEventBus, ModContainer modContainer) {
        ItemRegistry.ITEMS.register(modEventBus);
        BlockRegistry.BLOCKS.register(modEventBus);
        CreativeTabRegistry.TABS.register(modEventBus);
        SoundRegistry.SOUNDS.register(modEventBus);
        EntityRegistry.ENTITIES.register(modEventBus);
        AdvancementTriggerRegistry.TRIGGERS.register(modEventBus);
        BlockEntityRegistry.BLOCK_ENTITIES.register(modEventBus);
        AttachmentRegistry.ATTACHMENT_TYPES.register(modEventBus);
        FeatureRegistry.FEATURES.register(modEventBus);

        modEventBus.addListener(PacketHandlerRegistry::registerPackets);

        ClientConfig.buildConfig();
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.CLIENT_CONFIG, MODID + "-client.toml");
        if(dist.isClient()) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(EntityRegistry.FALLING_DROPLIGHT.get(), FallingBlockRenderer::new);
            event.registerEntityRenderer(EntityRegistry.FALLING_ASH_PILE.get(), FallingBlockRenderer::new);

            event.registerBlockEntityRenderer(BlockEntityRegistry.GENERIC_FLOATING_BLOCK_ENTITY.get(),
                    context -> new GenericFloatingBlockEntityRenderer());
            event.registerBlockEntityRenderer(BlockEntityRegistry.ENTROPIC_CASCADE_FACILITATOR_BLOCK_ENTITY.get(),
                    context -> new EntropicCascadeFacilitatorBlockEntityRenderer());
        }

        @SubscribeEvent
        public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
            event.register(VergeDimensionEffects.VERGE_OF_REALITY_DIMENSION_EFFECTS, new VergeDimensionEffects());
        }
    }
}
