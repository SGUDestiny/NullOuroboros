package destiny.null_ouroboros.client.event;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.client.config.DebugConfig;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.fracture.FractureMask;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.util.CoolerVec2;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;
import static destiny.null_ouroboros.server.fracture.FractureMask.CANVAS_HALF_SIZE;

@EventBusSubscriber(modid = NullOuroboros.MODID, value = Dist.CLIENT)
public class ClientEvents {
    public static NativeImage nativeImage;
    public static DynamicTexture dynamicTexture;
    public static ResourceLocation textureLocation;
    public static int lastFractureSeed;
    public static int fractureSeed = 0;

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

                mask.updateProceduralMask();

                pose.pushPose();
                pose.translate(-camera.getPosition().x + pos.getX() + 0.5f, -camera.getPosition().y + pos.getY() + 0.5f,
                        -camera.getPosition().z + pos.getZ() + 0.5f);

                MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
                VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucent(texture));
                Matrix4f matrix = pose.last().pose();

                //Left lower
                consumer.addVertex(matrix, -(CANVAS_HALF_SIZE / 16f), -(CANVAS_HALF_SIZE / 16f), 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(0f, 1f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                //Right lower
                consumer.addVertex(matrix, CANVAS_HALF_SIZE / 16f, -(CANVAS_HALF_SIZE / 16f), 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(1f, 1f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                //Right upper
                consumer.addVertex(matrix, CANVAS_HALF_SIZE / 16f, CANVAS_HALF_SIZE / 16f, 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(1f, 0f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                //Left upper
                consumer.addVertex(matrix, -(CANVAS_HALF_SIZE / 16f), CANVAS_HALF_SIZE / 16f, 0)
                        .setColor(255, 255, 255, 255)
                        .setUv(0f, 0f)
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(LightTexture.FULL_BRIGHT)
                        .setNormal(pose.last(), 0, 0, 1);

                pose.popPose();

                buffer.endBatch();
            }
        }

/*        RenderLevelStageEvent.Stage stage = event.getStage();
        Camera camera = event.getCamera();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        PoseStack pose = event.getPoseStack();

        if (stage == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            int canvasWidth = 48;
            int canvasHeight = 48;

            NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, canvasWidth, canvasHeight, true);

            for (int x = 0; x < canvasWidth; x++) {
                for (int y = 0; y < canvasHeight; y++) {
                    nativeImage.setPixelRGBA(x, y, FastColor.ARGB32.color(255, 255, 255, 255));
                }
            }

            DynamicTexture dynamicTexture = new DynamicTexture(nativeImage);
            dynamicTexture.upload();

            ResourceLocation textureLocation = Minecraft.getInstance().getTextureManager().register("fracture_mask_test", dynamicTexture);
        }*/
    }

    @SubscribeEvent
    public static void onRenderOverlay1(RenderGuiLayerEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) return;

        if (!DebugConfig.renderDebugFracturePreview.get()) return;

        GuiGraphics graphics = event.getGuiGraphics();

        lastFractureSeed = fractureSeed;
        fractureSeed = DebugConfig.causalityFractureSeed.get();

        Random seededRandom = new Random(fractureSeed);

        int canvasSize = 16 * 5;
        int canvasHalfSize = canvasSize / 2;
        int overlapOffset = 4;
        int minSideVertices = 2;
        int maxSideVertices = 4;
        float maxVolumeHalfWidth = 10;
        boolean isLeftSideGoingUp = seededRandom.nextBoolean();

        CoolerVec2 originVertex = new CoolerVec2(0, 0);

        int leftVertexCount = seededRandom.nextInt(minSideVertices, maxSideVertices);
        int leftBoundaryStep = canvasHalfSize / leftVertexCount;

        List<CoolerVec2> leftVertices = new ArrayList<>();
        for (int vertex = 0; vertex < leftVertexCount; vertex++) {
            int x;
            int y;

            if (vertex == 0) {
                x = seededRandom.nextInt(overlapOffset, leftBoundaryStep * (vertex + 1));
                y = seededRandom.nextInt(overlapOffset, leftBoundaryStep * (vertex + 1));
            } else {
                boolean isUpperRectangle = seededRandom.nextBoolean();

                if (isUpperRectangle) {
                    x = seededRandom.nextInt(overlapOffset, leftBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt((vertex * leftBoundaryStep) + overlapOffset, leftBoundaryStep * (vertex + 1));
                } else {
                    x = seededRandom.nextInt((vertex * leftBoundaryStep) + overlapOffset, leftBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt(overlapOffset, leftBoundaryStep * (vertex + 1));
                }
            }

            x = x * -1;

            if (!isLeftSideGoingUp) {
                y = y * -1;
            }

            leftVertices.add(new CoolerVec2(x, y));
        }

        float leftVolumeStep = maxVolumeHalfWidth / leftVertexCount;

        List<CoolerVec2> leftUpperVolumeVertices = new ArrayList<>();
        List<CoolerVec2> leftLowerVolumeVertices = new ArrayList<>();
        for (int vertex = 0; vertex < leftVertices.size() - 1; vertex++) {
            CoolerVec2 currentVertex = leftVertices.get(vertex);
            CoolerVec2 previousVertex;

            if (vertex == 0) {
                previousVertex = originVertex;
            } else {
                previousVertex = leftVertices.get(vertex - 1);
            }

            CoolerVec2 nextVertex = leftVertices.get(vertex + 1);

            float leftVolumeWidth = leftVolumeStep * ((leftVertices.size() - 1) - vertex);
            CoolerVec2 awayVec = MathUtil.altitudeVector(previousVertex, currentVertex, nextVertex).normalize().scale(leftVolumeWidth);

            CoolerVec2 volumeVertex1 = new CoolerVec2(currentVertex.x, currentVertex.y);
            volumeVertex1 = volumeVertex1.add(awayVec);
            CoolerVec2 volumeVertex2 = new CoolerVec2(currentVertex.x, currentVertex.y);
            volumeVertex2 = volumeVertex2.add(awayVec.reverse());

            if (volumeVertex1.y < currentVertex.y) {
                leftUpperVolumeVertices.add(volumeVertex1);
                leftLowerVolumeVertices.add(volumeVertex2);
            } else {
                leftUpperVolumeVertices.add(volumeVertex2);
                leftLowerVolumeVertices.add(volumeVertex1);
            }
        }

        int rightVertexCount = seededRandom.nextInt(minSideVertices, maxSideVertices);
        int rightBoundaryStep = canvasHalfSize / rightVertexCount;

        List<CoolerVec2> rightVertices = new ArrayList<>();
        for (int vertex = 0; vertex < rightVertexCount; vertex++) {
            int x;
            int y;

            if (vertex == 0) {
                x = seededRandom.nextInt(overlapOffset, rightBoundaryStep * (vertex + 1));
                y = seededRandom.nextInt(overlapOffset, rightBoundaryStep * (vertex + 1));
            } else {
                boolean isUpperRectangle = seededRandom.nextBoolean();

                if (isUpperRectangle) {
                    x = seededRandom.nextInt(overlapOffset, rightBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt((vertex * rightBoundaryStep) + overlapOffset, rightBoundaryStep * (vertex + 1));
                } else {
                    x = seededRandom.nextInt((vertex * rightBoundaryStep) + overlapOffset, rightBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt(overlapOffset, rightBoundaryStep * (vertex + 1));
                }
            }

            if (isLeftSideGoingUp) {
                y = y * -1;
            }

            rightVertices.add(new CoolerVec2(x, y));
        }

        float rightVolumeStep = maxVolumeHalfWidth / rightVertexCount;

        List<CoolerVec2> rightUpperVolumeVertices = new ArrayList<>();
        List<CoolerVec2> rightLowerVolumeVertices = new ArrayList<>();
        for (int vertex = 0; vertex < rightVertices.size() - 1; vertex++) {
            CoolerVec2 currentVertex = rightVertices.get(vertex);
            CoolerVec2 previousVertex;

            if (vertex == 0) {
                previousVertex = originVertex;
            } else {
                previousVertex = rightVertices.get(vertex - 1);
            }

            CoolerVec2 nextVertex = rightVertices.get(vertex + 1);

            float rightVolumeWidth = rightVolumeStep * ((rightVertices.size() - 1) - vertex);
            CoolerVec2 awayVec = MathUtil.altitudeVector(previousVertex, currentVertex, nextVertex).normalize().scale(rightVolumeWidth);

            CoolerVec2 volumeVertex1 = new CoolerVec2(currentVertex.x, currentVertex.y);
            volumeVertex1 = volumeVertex1.add(awayVec);
            CoolerVec2 volumeVertex2 = new CoolerVec2(currentVertex.x, currentVertex.y);
            volumeVertex2 = volumeVertex2.add(awayVec.reverse());

            if (volumeVertex1.y < currentVertex.y) {
                rightUpperVolumeVertices.add(volumeVertex1);
                rightLowerVolumeVertices.add(volumeVertex2);
            } else {
                rightUpperVolumeVertices.add(volumeVertex2);
                rightLowerVolumeVertices.add(volumeVertex1);
            }
        }

        CoolerVec2 awayVec = MathUtil.altitudeVector(rightVertices.getFirst(), originVertex, leftVertices.getFirst()).normalize().scale(10);

        //Compensate in case of an edge case, a lil imprecision won't hurt
        if (awayVec.x == 0 && awayVec.y == 0) {
            awayVec = MathUtil.altitudeVector(rightVertices.getFirst(), originVertex, leftVertices.getFirst().add(0, 1)).normalize()
                    .scale(maxVolumeHalfWidth);
        }

        CoolerVec2 originVolumeVertex1 = new CoolerVec2(originVertex.x, originVertex.y);
        originVolumeVertex1 = originVolumeVertex1.add(awayVec);
        CoolerVec2 originVolumeVertex2 = new CoolerVec2(originVertex.x, originVertex.y);
        originVolumeVertex2 = originVolumeVertex2.add(awayVec.reverse());

        if (nativeImage == null) {
            nativeImage = new NativeImage(NativeImage.Format.RGBA, canvasSize, canvasSize, true);
            LOGGER.info("Initialized fracture nativeImage with seed {}", fractureSeed);
        } else if (lastFractureSeed != fractureSeed) {
            nativeImage.close();
            nativeImage = new NativeImage(NativeImage.Format.RGBA, canvasSize, canvasSize, true);
            LOGGER.info("Updated fracture nativeImage with new seed {}", fractureSeed);
        }

        int whiteColor = FastColor.ARGB32.color(255, 255, 255, 255);
        int redColor = FastColor.ARGB32.color(255, 0, 0, 255);
        int greenColor = FastColor.ARGB32.color(255, 0, 255, 0);

        for (int i = -1; i < leftUpperVolumeVertices.size(); i++) {
            CoolerVec2 currentVertexUpper;
            CoolerVec2 currentVertexLower;

            if (i == -1) {
                if (originVolumeVertex1.y > originVertex.y) {
                    currentVertexUpper = originVolumeVertex1;
                    currentVertexLower = originVolumeVertex2;
                } else {
                    currentVertexUpper = originVolumeVertex2;
                    currentVertexLower = originVolumeVertex1;
                }
            } else {
                currentVertexUpper = leftUpperVolumeVertices.get(i);
                currentVertexLower = leftLowerVolumeVertices.get(i);
            }

            for (int x = -canvasHalfSize; x < canvasHalfSize; x++) {
                for (int y = -canvasHalfSize; y < canvasHalfSize; y++) {
                    CoolerVec2 currentPos = new CoolerVec2(x, y);

                    if (i == leftUpperVolumeVertices.size() - 1) {
                        CoolerVec2 lastVertex = leftVertices.getLast();

                        if (MathUtil.isInTriangle2d(currentPos, currentVertexUpper, currentVertexLower, lastVertex)) {
                            nativeImage.setPixelRGBA(x + canvasHalfSize, canvasHalfSize - y - 1, whiteColor);
                        }
                    } else {
                        CoolerVec2 nextVertexUpper = leftUpperVolumeVertices.get(i + 1);
                        CoolerVec2 nextVertexLower = leftLowerVolumeVertices.get(i + 1);

                        if (MathUtil.isInRectangle(currentPos, currentVertexUpper, currentVertexLower, nextVertexUpper, nextVertexLower)) {
                            nativeImage.setPixelRGBA(x + canvasHalfSize, canvasHalfSize - y - 1, whiteColor);
                        }
                    }
                }
            }
        }

        for (int i = -1; i < rightUpperVolumeVertices.size(); i++) {
            CoolerVec2 currentVertexUpper;
            CoolerVec2 currentVertexLower;

            if (i == -1) {
                if (originVolumeVertex1.y > originVertex.y) {
                    currentVertexUpper = originVolumeVertex1;
                    currentVertexLower = originVolumeVertex2;
                } else {
                    currentVertexUpper = originVolumeVertex2;
                    currentVertexLower = originVolumeVertex1;
                }
            } else {
                currentVertexUpper = rightUpperVolumeVertices.get(i);
                currentVertexLower = rightLowerVolumeVertices.get(i);
            }

            for (int x = -canvasHalfSize; x < canvasHalfSize - 1; x++) {
                for (int y = -canvasHalfSize; y < canvasHalfSize - 1; y++) {
                    CoolerVec2 currentPos = new CoolerVec2(x, y);

                    if (i == rightUpperVolumeVertices.size() - 1) {
                        CoolerVec2 rightVertex = rightVertices.getLast();

                        if (MathUtil.isInTriangle2d(currentPos, currentVertexUpper, currentVertexLower, rightVertex)) {
                            nativeImage.setPixelRGBA(x + canvasHalfSize, canvasHalfSize - y - 1, whiteColor);
                        }
                    } else {
                        CoolerVec2 nextVertexUpper = rightUpperVolumeVertices.get(i + 1);
                        CoolerVec2 nextVertexLower = rightLowerVolumeVertices.get(i + 1);

                        if (MathUtil.isInRectangle(currentPos, currentVertexUpper, currentVertexLower, nextVertexUpper, nextVertexLower)) {
                            nativeImage.setPixelRGBA(x + canvasHalfSize, canvasHalfSize - y - 1, whiteColor);
                        }
                    }
                }
            }
        }

/*        nativeImage.setPixelRGBA((int) (originVertex.x + canvasHalfSize), (int) (canvasHalfSize - originVertex.y), greenColor);

        nativeImage.setPixelRGBA((int) (originVolumeVertex1.x + canvasHalfSize), (int) (canvasHalfSize - originVolumeVertex1.y), redColor);
        nativeImage.setPixelRGBA((int) (originVolumeVertex2.x + canvasHalfSize), (int) (canvasHalfSize - originVolumeVertex2.y), redColor);

        for (int i = 0; i < leftVertices.size(); i++) {
            CoolerVec2 vertex = leftVertices.get(i);
            nativeImage.setPixelRGBA((int) (vertex.x + canvasHalfSize), (int) (canvasHalfSize - vertex.y), i == leftVertices.size() - 1 ? redColor : greenColor);
        }
        for (int i = 0; i < rightVertices.size(); i++) {
            CoolerVec2 vertex = rightVertices.get(i);
            nativeImage.setPixelRGBA((int) (vertex.x + canvasHalfSize), (int) (canvasHalfSize - vertex.y), i == leftVertices.size() - 1 ? redColor : greenColor);
        }

        for (CoolerVec2 vertex : leftUpperVolumeVertices) {
            nativeImage.setPixelRGBA((int) (vertex.x + canvasHalfSize), (int) (canvasHalfSize - vertex.y), redColor);
        }
        for (CoolerVec2 vertex : leftLowerVolumeVertices) {
            nativeImage.setPixelRGBA((int) (vertex.x + canvasHalfSize), (int) (canvasHalfSize - vertex.y), redColor);
        }

        for (CoolerVec2 vertex : rightUpperVolumeVertices) {
            nativeImage.setPixelRGBA((int) (vertex.x + canvasHalfSize), (int) (canvasHalfSize - vertex.y), redColor);
        }
        for (CoolerVec2 vertex : rightLowerVolumeVertices) {
            nativeImage.setPixelRGBA((int) (vertex.x + canvasHalfSize), (int) (canvasHalfSize - vertex.y), redColor);
        }*/

        if (dynamicTexture == null) {
            dynamicTexture = new DynamicTexture(nativeImage);
            dynamicTexture.upload();
            LOGGER.info("Initialized fracture dynamicTexture");

            if (textureLocation == null) {
                textureLocation = Minecraft.getInstance().getTextureManager().register("fracture_mask_test", dynamicTexture);
                LOGGER.info("Initialized fracture textureLocation");
            }
        } else if (lastFractureSeed != fractureSeed) {
            dynamicTexture.close();
            dynamicTexture = new DynamicTexture(nativeImage);
            dynamicTexture.upload();
            LOGGER.info("Updated fracture dynamicTexture");

            textureLocation = Minecraft.getInstance().getTextureManager().register("fracture_mask_test", dynamicTexture);
            LOGGER.info("Updated fracture textureLocation");
        }

        graphics.blit(textureLocation, 0, 0, 0, 0, canvasSize * 2, canvasSize * 2, canvasSize * 2, canvasSize * 2);
    }
}