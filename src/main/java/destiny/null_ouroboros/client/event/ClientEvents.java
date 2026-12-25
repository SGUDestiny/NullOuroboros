package destiny.null_ouroboros.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;
import static org.lwjgl.opengl.GL32C.GL_DEPTH_CLAMP;

@EventBusSubscriber(modid = NullOuroboros.MODID, value = Dist.CLIENT)
public class ClientEvents {
    public static final int RENDERER_REMOVE_AFTER = 1;

    public static Map<ResourceKey<Level>, CausalityFractureHolder> fractureHolders = new HashMap<>();
    public static Map<ResourceKey<Level>, Integer> fractureHoldersToRemove = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) return;

        //Initialize renderers once
        CausalityFractureAttachment attachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
        if (fractureHolders.isEmpty() && !attachment.causalityFractures.isEmpty()) {
            for (Map.Entry<BlockPos, CausalityFracture> entry : attachment.causalityFractures.entrySet()) {
                BlockPos originPos = entry.getKey();
                ResourceKey<Level> originLevel = entry.getValue().originLevel;

                CausalityFractureHolder renderer = new CausalityFractureHolder(originPos, originLevel);
                ClientEvents.fractureHolders.put(originLevel, renderer);
            }
        }

        LOGGER.info("Current fracture holders: {}", fractureHolders);

        RenderLevelStageEvent.Stage stage = event.getStage();
        Camera camera = event.getCamera();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        PoseStack pose = event.getPoseStack();

        if (stage.equals(RenderLevelStageEvent.Stage.AFTER_SKY)) {
            if (VergeDimensionEffects.isVergeOfReality(level)) {
                VergeDimensionEffects vergeDimensionEffects = VergeDimensionEffects.instance;

                GL11.glEnable(GL_DEPTH_CLAMP);

                if (vergeDimensionEffects != null) {
                    //vergeDimensionEffects.renderDynamicOverlay(level, partialTick, pose, camera, event.getProjectionMatrix());
                }

                GL11.glDisable(GL_DEPTH_CLAMP);
            }
        }

        if (stage.equals(RenderLevelStageEvent.Stage.AFTER_ENTITIES)) {
            for (Map.Entry<BlockPos, CausalityFracture> entry : attachment.causalityFractures.entrySet()) {
                CausalityFracture fracture = entry.getValue();
                ResourceKey<Level> originLevel = fracture.originLevel;

                CausalityFractureHolder fractureRenderer = fractureHolders.get(originLevel);
                if (fractureRenderer != null) {
                    fractureRenderer.renderFracture(pose, camera, fracture);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        for (Map.Entry<ResourceKey<Level>, Integer> entry : fractureHoldersToRemove.entrySet()) {
            int ticker = entry.getValue();

            if (ticker < RENDERER_REMOVE_AFTER) continue;

            ResourceKey<Level> originLevel = entry.getKey();
            CausalityFractureHolder fractureRenderer = fractureHolders.get(originLevel);

            if (fractureRenderer != null) {
                fractureRenderer.unregisterRenderer();

                fractureHolders.remove(originLevel);
            }

            fractureHoldersToRemove.remove(originLevel);
        }
    }

    @SubscribeEvent
    public static void onClientPlayerLogOut(ClientPlayerNetworkEvent.LoggingOut event) {
        //Reset the list to avoid clashes when world hopping
        fractureHolders = new HashMap<>();
    }
}