package destiny.null_ouroboros.server.event;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.fracture.SkyesightPortals;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;

@EventBusSubscriber(modid = NullOuroboros.MODID)
public class CommonEvents {
    public static final ResourceLocation CHUNK_LOAD_CONTROLLER_ID = ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "chunk_load_controller");
    public static final TicketController CHUNK_LOAD_CONTROLLER = new TicketController(CHUNK_LOAD_CONTROLLER_ID);

    @SubscribeEvent
    public static void onRegisterTicketControllers(RegisterTicketControllersEvent event) {
        event.register(CHUNK_LOAD_CONTROLLER);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Pre event) {
        Level level = event.getLevel();

        CausalityFractureAttachment causalityFracture = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
        causalityFracture.tick(level);
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();

        if(player instanceof ServerPlayer) {
            Level level = player.level();

            level.syncData(AttachmentRegistry.CAUSALITY_FRACTURE);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        ServerPlayer serverPlayer = (ServerPlayer) event.getEntity();
        MinecraftServer server = serverPlayer.getServer();

        if (server == null) return;

        SkyesightPortals.syncAll(serverPlayer.getServer());
    }

    @SubscribeEvent
    public static void serverStarted(ServerStartedEvent event)
    {
        SkyesightPortals.syncAll(event.getServer());
    }
}
