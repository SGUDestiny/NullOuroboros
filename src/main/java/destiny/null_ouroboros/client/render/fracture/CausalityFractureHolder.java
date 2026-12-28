package destiny.null_ouroboros.client.render.fracture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import destiny.null_ouroboros.client.config.DebugConfig;
import destiny.null_ouroboros.client.sound.CausalityFractureAmbienceSound;
import destiny.null_ouroboros.server.fracture.*;
import destiny.null_ouroboros.server.network.ServerBoundFractureMaskSyncPacket;
import destiny.null_ouroboros.server.registry.SoundRegistry;
import destiny.null_ouroboros.server.util.ColorConventions;
import destiny.null_ouroboros.server.util.CoolerVec2;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

import static destiny.null_ouroboros.server.fracture.FractureMask.*;
import static destiny.null_ouroboros.server.fracture.FractureMask.CANVAS_HALF_SIZE_PADDED;

@OnlyIn(Dist.CLIENT)
public class CausalityFractureHolder {
    public static final String CAUSALITY_FRACTURE_MASK_ID = "causality_fracture_mask";

    public static final int WHITE_COLOR_RGBA = ColorConventions.packRGBA(1, 1, 1, 1);
    public static final int RED_COLOR_RGBA = ColorConventions.packRGBA(1, 0, 0, 1);
    public static final int GREEN_COLOR_RGBA = ColorConventions.packRGBA(0, 1, 0, 1);
    public static final int TRANSPARENT_COLOR_RGBA = ColorConventions.packRGBA(0, 0, 0, 0);

    public NativeImage nativeImage;
    public DynamicTexture dynamicTexture;
    public ResourceLocation textureLocation;

    public CausalityFractureAmbienceSound originAmbience = null;

    public BlockPos originPos;
    public ResourceKey<Level> originLevel;

    public CausalityFractureHolder(BlockPos originPos, ResourceKey<Level> originLevel) {
        this.originPos = originPos;
        this.originLevel = originLevel;

        this.nativeImage = new NativeImage(NativeImage.Format.RGBA, CANVAS_SIZE + (CANVAS_PADDING * 2), CANVAS_SIZE + (CANVAS_PADDING * 2),
                true);
        this.dynamicTexture = new DynamicTexture(nativeImage);
        this.textureLocation = Minecraft.getInstance().getTextureManager().register(CAUSALITY_FRACTURE_MASK_ID, dynamicTexture);
    }

    public void updateProceduralMask(FractureMask mask) {
        nativeImage.fillRect(0, 0, CANVAS_HALF_SIZE_PADDED * 2, CANVAS_HALF_SIZE_PADDED * 2, TRANSPARENT_COLOR_RGBA);

        FractureSkeleton fractureSkeleton = mask.fractureSkeleton;
        List<VertexTriangle> volumeTriangles = mask.volumeTriangles;
        float canvasScale = mask.canvasScale;

        for (VertexTriangle triangle : volumeTriangles) {
            CoolerVec2 vertex1 = triangle.vertex1.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
            CoolerVec2 vertex2 = triangle.vertex2.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
            CoolerVec2 vertex3 = triangle.vertex3.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);

            vertex1 = vertex1.scale(canvasScale);
            vertex2 = vertex2.scale(canvasScale);
            vertex3 = vertex3.scale(canvasScale);

            for (int x = -CANVAS_HALF_SIZE_PADDED; x < CANVAS_HALF_SIZE_PADDED; x++) {
                for (int y = -CANVAS_HALF_SIZE_PADDED; y < CANVAS_HALF_SIZE_PADDED; y++) {
                    CoolerVec2 currentPixel = new CoolerVec2(x, y);

                    //Offset the current pixel by half a grid in both directions and check all four corners
                    if (MathUtil.isInTriangle2d(currentPixel.add(0.5f, 0.5f), vertex1, vertex2, vertex3)) {
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR_RGBA);
                    }
                    if (MathUtil.isInTriangle2d(currentPixel.add(-0.5f, 0.5f), vertex1, vertex2, vertex3)) {
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR_RGBA);
                    }
                    if (MathUtil.isInTriangle2d(currentPixel.add(0.5f, -0.5f), vertex1, vertex2, vertex3)) {
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR_RGBA);
                    }
                    if (MathUtil.isInTriangle2d(currentPixel.add(-0.5f, -0.5f), vertex1, vertex2, vertex3)) {
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR_RGBA);
                    }
                }
            }

            if (DebugConfig.renderDebugFracturePoints.get()) {
                nativeImage.setPixelRGBA((int) (vertex1.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - vertex1.y - 1), GREEN_COLOR_RGBA);
                nativeImage.setPixelRGBA((int) (vertex2.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - vertex2.y - 1), GREEN_COLOR_RGBA);
                nativeImage.setPixelRGBA((int) (vertex3.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - vertex3.y - 1), GREEN_COLOR_RGBA);
            }
        }

        if (DebugConfig.renderDebugFracturePoints.get()) {
            CoolerVec2 originVertex = fractureSkeleton.originVertex.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
            List<FractureVertex> leftVertices = fractureSkeleton.leftVertices;
            List<FractureVertex> rightVertices = fractureSkeleton.rightVertices;

            nativeImage.setPixelRGBA((int) (originVertex.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - originVertex.y - 1), RED_COLOR_RGBA);

            for (FractureVertex vertex : leftVertices) {
                CoolerVec2 truePos = vertex.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
                truePos = truePos.scale(canvasScale);

                nativeImage.setPixelRGBA((int) (truePos.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - truePos.y - 1), RED_COLOR_RGBA);
            }

            for (FractureVertex vertex : rightVertices) {
                CoolerVec2 truePos = vertex.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
                truePos = truePos.scale(canvasScale);

                nativeImage.setPixelRGBA((int) (truePos.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - truePos.y - 1), RED_COLOR_RGBA);
            }
        }

        dynamicTexture.upload();
    }

    public void renderFracture(PoseStack pose, Camera camera, CausalityFracture fracture) {
        BlockPos pos = fracture.originPos;
        FractureMask mask = fracture.fractureMask;

        //For some reason the entire canvas turns white if too small
        //if (mask.canvasScale < 0.1f) return;
        if (mask.textureLocation == null) {
            mask.textureLocation = textureLocation;

            PacketDistributor.sendToServer(new ServerBoundFractureMaskSyncPacket(fracture.originPos, textureLocation));
        }

        updateProceduralMask(mask);
        playFractureAmbience();
        //Stuff from here and below can be used as an overlay for it or whatever, don't touch stuff above though. Important if you like it to stay animated.
    }

    public void playFractureAmbience() {
        if (originAmbience == null) {
            originAmbience = new CausalityFractureAmbienceSound(this, SoundRegistry.CAUSALITY_FRACTURE_AMBIENCE.get(), originPos, originLevel,
                    0.25f, 1f, true);

            Minecraft.getInstance().getSoundManager().queueTickingSound(originAmbience);
        }
    }

    public void onStopBeingRendered() {
        if (originAmbience != null) {
            originAmbience.stopSound();
        }

        originAmbience = null;
    }

    public void unregisterHolder() {
        if (nativeImage != null) {
            nativeImage.close();
        }
        if (dynamicTexture != null) {
            dynamicTexture.close();
        }
        if (textureLocation != null) {
            Minecraft.getInstance().getTextureManager().release(textureLocation);
        }
        if (originAmbience != null) {
            originAmbience.stopSound();
        }
    }
}
