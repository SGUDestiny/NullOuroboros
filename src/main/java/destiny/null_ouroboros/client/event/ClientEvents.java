package destiny.null_ouroboros.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.network.ServerboundMaskRLPacket;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;
import static org.lwjgl.opengl.GL32C.GL_DEPTH_CLAMP;

@EventBusSubscriber(modid = NullOuroboros.MODID, value = Dist.CLIENT)
public class ClientEvents {
    public static Map<BlockPos, CausalityFractureRenderer> fractureRenderers = new HashMap<>();

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) return;

        //Initialize renderers once
        CausalityFractureAttachment attachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
        if (fractureRenderers.isEmpty() && !attachment.causalityFractures.isEmpty()) {
            for (Map.Entry<BlockPos, CausalityFracture> entry : attachment.causalityFractures.entrySet()) {
                BlockPos originPos = entry.getKey();

                CausalityFractureRenderer renderer = new CausalityFractureRenderer();
                ClientEvents.fractureRenderers.put(originPos, renderer);
            }
        }

        RenderLevelStageEvent.Stage stage = event.getStage();
        Camera camera = event.getCamera();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        PoseStack pose = event.getPoseStack();

        if (stage.equals(RenderLevelStageEvent.Stage.AFTER_SKY)) {
            if (VergeDimensionEffects.isVergeOfReality(level)) {
                VergeDimensionEffects vergeDimensionEffects = VergeDimensionEffects.instance;

                GL11.glEnable(GL_DEPTH_CLAMP);

                if (vergeDimensionEffects != null) {
                    vergeDimensionEffects.renderDynamicOverlay(level, partialTick, pose, camera, event.getProjectionMatrix());
                }

                GL11.glDisable(GL_DEPTH_CLAMP);
            }
        }

        if (stage.equals(RenderLevelStageEvent.Stage.AFTER_ENTITIES)) {
            for (Map.Entry<BlockPos, CausalityFracture> entry : attachment.causalityFractures.entrySet()) {
                BlockPos originPos = entry.getKey();
                CausalityFracture fracture = entry.getValue();

                CausalityFractureRenderer fractureRenderer = fractureRenderers.get(originPos);
                if (fractureRenderer != null) {
                    fractureRenderer.renderFracture(pose, camera, fracture);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientPlayerLogIn(ClientPlayerNetworkEvent.LoggingIn event) {
        //Reset the list to avoid clashes when world hopping
        fractureRenderers = new HashMap<>();
    }
}