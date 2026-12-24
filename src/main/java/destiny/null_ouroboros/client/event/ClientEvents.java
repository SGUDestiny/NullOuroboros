package destiny.null_ouroboros.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.client.render.RenderTypeRegistry;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.fracture.FractureMask;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.Map;

import static destiny.null_ouroboros.server.fracture.FractureMask.*;

@EventBusSubscriber(modid = NullOuroboros.MODID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) return;

        RenderLevelStageEvent.Stage stage = event.getStage();

        if(stage.equals(RenderLevelStageEvent.Stage.AFTER_ENTITIES)) {
            Camera camera = event.getCamera();
            float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
            PoseStack pose = event.getPoseStack();

            CausalityFractureAttachment attachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            for(Map.Entry<BlockPos, CausalityFracture> entry : attachment.causalityFractures.entrySet()) {
                BlockPos pos = entry.getKey();
                CausalityFracture fracture = entry.getValue();
                FractureMask mask = fracture.fractureMask;
                ResourceLocation texture = mask.textureLocation;

                //For some reason the entire canvas turns white if too small
                if (mask.canvasScale < 0.1f) return;

                mask.updateProceduralMask();

                pose.pushPose();

                pose.translate(-camera.getPosition().x + pos.getX() + 0.5f, -camera.getPosition().y + pos.getY() + 0.5f,
                        -camera.getPosition().z + pos.getZ() + 0.5f);

                pose.mulPose(Axis.YN.rotationDegrees(fracture.facing.toYRot()));

                MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
                VertexConsumer consumer = buffer.getBuffer(RenderTypeRegistry.getEmissiveNoCullRenderType(texture));
                Matrix4f matrix = pose.last().pose();

                //Left lower
                consumer.addVertex(matrix, -(CANVAS_HALF_SIZE_PADDED / 16f), -(CANVAS_HALF_SIZE_PADDED / 16f), 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(0f, 1f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                //Right lower
                consumer.addVertex(matrix, CANVAS_HALF_SIZE_PADDED / 16f, -(CANVAS_HALF_SIZE_PADDED / 16f), 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(1f, 1f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                //Right upper
                consumer.addVertex(matrix, CANVAS_HALF_SIZE_PADDED / 16f, CANVAS_HALF_SIZE_PADDED / 16f, 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(1f, 0f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                //Left upper
                consumer.addVertex(matrix, -(CANVAS_HALF_SIZE_PADDED / 16f), CANVAS_HALF_SIZE_PADDED / 16f, 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(0f, 0f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                pose.popPose();

                buffer.endBatch();
            }
        }
    }
}