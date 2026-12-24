package destiny.null_ouroboros.server.fracture;

import com.mojang.blaze3d.platform.NativeImage;
import destiny.null_ouroboros.client.config.DebugConfig;
import destiny.null_ouroboros.server.util.CoolerVec2;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FastColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FractureMask {
    //Server
    public static final int CANVAS_SIZE = 16 * 5;
    public static final int CANVAS_HALF_SIZE = CANVAS_SIZE / 2;
    public static final int CANVAS_PADDING = CANVAS_HALF_SIZE / 2;
    public static final int CANVAS_HALF_SIZE_PADDED = CANVAS_HALF_SIZE + CANVAS_PADDING;
    public static final int OVERLAP_OFFSET = 4;
    public static final int MIN_SIDE_VERTICES = 2;
    public static final int MAX_SIDE_VERTICES = 4;
    public static final int MAX_VOLUME_HALF_WIDTH = 16;

    public static final String FRACTURE_SKELETON = "fracture_skeleton";
    public static final String ORIGIN_VOLUME = "origin_volume";
    public static final String LEFT_SIDE_VOLUME = "left_side_volume";
    public static final String RIGHT_SIDE_VOLUME = "right_side_volume";
    public static final String VOLUME_TRIANGLES = "volume_triangles";
    public static final String OLD_CANVAS_SCALE = "old_canvas_scale";
    public static final String CANVAS_SCALE = "canvas_scale";
    public static final String OLD_VOLUME_OFFSET_AMPLITUDE = "old_volume_offset_amplitude";
    public static final String VOLUME_OFFSET_AMPLITUDE = "volume_offset_amplitude";

    public FractureSkeleton fractureSkeleton;
    public VertexPair originVolume;
    public List<VertexPair> leftSideVolume;
    public List<VertexPair> rightSideVolume;
    public List<VertexTriangle> volumeTriangles;

    public float oldCanvasScale;
    public float canvasScale;
    public float oldVolumeOffsetAmplitude;
    public float volumeOffsetAmplitude;

    //Client
    public static final String CAUSALITY_FRACTURE_MASK_ID = "causality_fracture_mask";

    public static final int WHITE_COLOR = FastColor.ARGB32.color(255, 255, 255, 255);
    public static final int RED_COLOR = FastColor.ARGB32.color(255, 0, 0, 255);
    public static final int GREEN_COLOR = FastColor.ARGB32.color(255, 0, 255, 0);
    public static final int TRANSPARENT_COLOR = FastColor.ARGB32.color(0, 0, 0, 0);

    public NativeImage nativeImage;
    public DynamicTexture dynamicTexture;
    public ResourceLocation textureLocation;

    public FractureMask(FractureSkeleton fractureSkeleton, VertexPair originVolume, List<VertexPair> leftSideVolume, List<VertexPair> rightSideVolume,
                        List<VertexTriangle> volumeTriangles, float oldCanvasScale, float canvasScale, float oldVolumeOffsetAmplitude,
                        float volumeOffsetAmplitude) {
        this.fractureSkeleton = fractureSkeleton;
        this.originVolume = originVolume;
        this.leftSideVolume = leftSideVolume;
        this.rightSideVolume = rightSideVolume;
        this.volumeTriangles = volumeTriangles;
        this.oldCanvasScale = oldCanvasScale;
        this.canvasScale = canvasScale;
        this.oldVolumeOffsetAmplitude = oldVolumeOffsetAmplitude;
        this.volumeOffsetAmplitude = volumeOffsetAmplitude;

        this.nativeImage = new NativeImage(NativeImage.Format.RGBA, CANVAS_SIZE + (CANVAS_PADDING * 2), CANVAS_SIZE + (CANVAS_PADDING * 2),
                true);
        this.dynamicTexture = new DynamicTexture(nativeImage);
        this.textureLocation = Minecraft.getInstance().getTextureManager().register(CAUSALITY_FRACTURE_MASK_ID, dynamicTexture);
    }

    public void tick() {
        this.oldCanvasScale = canvasScale;
        this.oldVolumeOffsetAmplitude = volumeOffsetAmplitude;

        tickVolumeOffsets(volumeOffsetAmplitude);

        this.volumeTriangles = updateVolumeTriangles(originVolume, leftSideVolume, fractureSkeleton.leftVertices.getLast(), rightSideVolume,
                fractureSkeleton.rightVertices.getLast());
    }

    public void updateProceduralMask() {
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
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR);
                    }
                    if (MathUtil.isInTriangle2d(currentPixel.add(-0.5f, 0.5f), vertex1, vertex2, vertex3)) {
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR);
                    }
                    if (MathUtil.isInTriangle2d(currentPixel.add(0.5f, -0.5f), vertex1, vertex2, vertex3)) {
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR);
                    }
                    if (MathUtil.isInTriangle2d(currentPixel.add(-0.5f, -0.5f), vertex1, vertex2, vertex3)) {
                        nativeImage.setPixelRGBA(x + CANVAS_HALF_SIZE_PADDED, CANVAS_HALF_SIZE_PADDED - y - 1, WHITE_COLOR);
                    }
                }
            }

            if (DebugConfig.renderDebugFracturePoints.get()) {
                nativeImage.setPixelRGBA((int) (vertex1.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - vertex1.y - 1), GREEN_COLOR);
                nativeImage.setPixelRGBA((int) (vertex2.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - vertex2.y - 1), GREEN_COLOR);
                nativeImage.setPixelRGBA((int) (vertex3.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - vertex3.y - 1), GREEN_COLOR);
            }
        }

        if (DebugConfig.renderDebugFracturePoints.get()) {
            CoolerVec2 originVertex = fractureSkeleton.originVertex.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
            List<FractureVertex> leftVertices = fractureSkeleton.leftVertices;
            List<FractureVertex> rightVertices = fractureSkeleton.rightVertices;

            nativeImage.setPixelRGBA((int) (originVertex.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - originVertex.y - 1), RED_COLOR);

            for (FractureVertex vertex : leftVertices) {
                CoolerVec2 truePos = vertex.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
                truePos = truePos.scale(canvasScale);

                nativeImage.setPixelRGBA((int) (truePos.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - truePos.y - 1), RED_COLOR);
            }

            for (FractureVertex vertex : rightVertices) {
                CoolerVec2 truePos = vertex.getTrueClampedPos(CANVAS_HALF_SIZE_PADDED);
                truePos = truePos.scale(canvasScale);

                nativeImage.setPixelRGBA((int) (truePos.x + CANVAS_HALF_SIZE_PADDED), (int) (CANVAS_HALF_SIZE_PADDED - truePos.y - 1), RED_COLOR);
            }
        }

        dynamicTexture.upload();
    }

    public void tickVolumeOffsets(float offsetAmplitude) {
        FractureVertex originVertex = fractureSkeleton.originVertex;
        List<FractureVertex> leftVertices = fractureSkeleton.leftVertices;
        List<FractureVertex> rightVertices = fractureSkeleton.rightVertices;

        //Tick offsets of origin vertex
        originVertex.tickOffset(offsetAmplitude);

        //Tick offsets of skeleton side vertices
        for (FractureVertex vertex : leftVertices) {
            vertex.tickOffset(offsetAmplitude);
        }
        for (FractureVertex vertex : rightVertices) {
            vertex.tickOffset(offsetAmplitude);
        }

        //Tick offsets of origin volume
        FractureVertex originVolumeUpper = originVolume.upperVertex;
        originVolumeUpper.tickOffset(offsetAmplitude);

        FractureVertex originVolumeLower = originVolume.lowerVertex;
        originVolumeLower.tickOffset(offsetAmplitude);

        //Tick offsets of left side's volume
        for (VertexPair pair : leftSideVolume) {
            pair.upperVertex.tickOffset(offsetAmplitude);
            pair.lowerVertex.tickOffset(offsetAmplitude);
        }

        //Tick offsets of right side's volume
        for (VertexPair pair : rightSideVolume) {
            pair.upperVertex.tickOffset(offsetAmplitude);
            pair.lowerVertex.tickOffset(offsetAmplitude);
        }
    }

    public static List<VertexTriangle> updateVolumeTriangles(VertexPair originVolume, List<VertexPair> leftVolume, FractureVertex lastLeftVertex,
                                                             List<VertexPair> rightVolume, FractureVertex lastRightVertex) {
        List<VertexTriangle> volumeTriangles = new ArrayList<>();

        List<VertexTriangle> leftTriangles = createTrianglesOfSide(originVolume, leftVolume, lastLeftVertex);
        List<VertexTriangle> rightTriangles = createTrianglesOfSide(originVolume, rightVolume, lastRightVertex);

        volumeTriangles.addAll(leftTriangles);
        volumeTriangles.addAll(rightTriangles);

        return volumeTriangles;
    }

    public static List<VertexTriangle> createTrianglesOfSide(VertexPair originVolume, List<VertexPair> sideVolume, FractureVertex lastVertex) {
        List<VertexTriangle> sideTriangles = new ArrayList<>();

        for (int vertex = 0; vertex < sideVolume.size() + 1; vertex++) {
            FractureVertex previousUpperVertex;
            FractureVertex previousLowerVertex;

            //If first vertex in side, then previous vertices are the origin volume
            if (vertex == 0) {
                previousUpperVertex = originVolume.upperVertex;
                previousLowerVertex = originVolume.lowerVertex;
            } else {
                //Otherwise reach back into the list for the previous pair of volume vertices
                VertexPair previousPair = sideVolume.get(vertex - 1);

                previousUpperVertex = previousPair.upperVertex;
                previousLowerVertex = previousPair.lowerVertex;
            }

            //If last vertex, then construct a triangle using last vertex directly
            if (vertex == sideVolume.size()) {
                VertexTriangle triangle = new VertexTriangle(previousUpperVertex, previousLowerVertex, lastVertex);

                sideTriangles.add(triangle);
            } else {
                //Otherwise, construct a quad out of two triangles that share a hypotenuse
                VertexPair currentPair = sideVolume.get(vertex);

                FractureVertex currentUpperVolume = currentPair.upperVertex;
                FractureVertex currentLowerVolume = currentPair.lowerVertex;

                //Right lower triangle
                VertexTriangle triangle1 = new VertexTriangle(previousUpperVertex, previousLowerVertex, currentLowerVolume);
                //Left upper triangle
                VertexTriangle triangle2 = new VertexTriangle(previousUpperVertex, currentUpperVolume, currentLowerVolume);

                sideTriangles.add(triangle1);
                sideTriangles.add(triangle2);
            }
        }

        return sideTriangles;
    }

    public static FractureMask bakeFracture(ServerLevel serverLevel) {
        Random seededRandom = new Random(serverLevel.getSeed());

        FractureSkeleton fractureSkeleton = FractureMask.bakeSkeleton(seededRandom);

        VertexPair originVolume = FractureMask.getUpperLowerVolumePair(fractureSkeleton.leftVertices.getFirst(),
                fractureSkeleton.originVertex, fractureSkeleton.rightVertices.getFirst(), MAX_VOLUME_HALF_WIDTH);

        List<VertexPair> leftFractureVolume = FractureMask.bakeSideVolume(fractureSkeleton.originVertex,
                fractureSkeleton.leftVertices);
        List<VertexPair> rightFractureVolume = FractureMask.bakeSideVolume(fractureSkeleton.originVertex,
                fractureSkeleton.rightVertices);

        List<VertexTriangle> volumeTriangles = updateVolumeTriangles(originVolume, leftFractureVolume, fractureSkeleton.leftVertices.getLast(),
                rightFractureVolume, fractureSkeleton.rightVertices.getLast());

        return new FractureMask(fractureSkeleton, originVolume, leftFractureVolume, rightFractureVolume, volumeTriangles, 1, 1, 1, 1);
    }

    public static FractureSkeleton bakeSkeleton(Random seededRandom) {
        FractureVertex originVertex = new FractureVertex(new CoolerVec2(0, 0));

        boolean isLeftSideGoingUp = seededRandom.nextBoolean();

        int leftVertexCount = seededRandom.nextInt(MIN_SIDE_VERTICES, MAX_SIDE_VERTICES);
        //Per-vertex boundary so each are placed within their own distanced zones with no overlap
        int leftBoundaryStep = CANVAS_HALF_SIZE / leftVertexCount;

        //Create left side vertices
        List<FractureVertex> leftVertices = new ArrayList<>();
        for (int vertex = 0; vertex < leftVertexCount; vertex++) {
            int x;
            int y;

            //If vertex is 0, then the area it can be placed in is a rectangle
            if (vertex == 0) {
                x = seededRandom.nextInt(OVERLAP_OFFSET, leftBoundaryStep * (vertex + 1));
                y = seededRandom.nextInt(OVERLAP_OFFSET, leftBoundaryStep * (vertex + 1));
            } else {
                //Otherwise, it is an L shape separated into two rectangles for math simplicity
                boolean isUpperRectangle = seededRandom.nextBoolean();

                if (isUpperRectangle) {
                    x = seededRandom.nextInt(OVERLAP_OFFSET, leftBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt((vertex * leftBoundaryStep) + OVERLAP_OFFSET, leftBoundaryStep * (vertex + 1));
                } else {
                    x = seededRandom.nextInt((vertex * leftBoundaryStep) + OVERLAP_OFFSET, leftBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt(OVERLAP_OFFSET, leftBoundaryStep * (vertex + 1));
                }
            }

            //Making X negative so vertices are placed on the left side of the canvas
            x = x * -1;

            //If left side isn't the one going up, invert Y so the left side goes down
            if (!isLeftSideGoingUp) {
                y = y * -1;
            }

            FractureVertex fractureVertex = new FractureVertex(new CoolerVec2(x, y));
            leftVertices.add(fractureVertex);
        }

        int rightVertexCount = seededRandom.nextInt(MIN_SIDE_VERTICES, MAX_SIDE_VERTICES);
        //Per-vertex boundary so each are placed within their own distanced zones with no overlap
        int rightBoundaryStep = CANVAS_HALF_SIZE / rightVertexCount;

        //Create right side vertices
        List<FractureVertex> rightVertices = new ArrayList<>();
        for (int vertex = 0; vertex < rightVertexCount; vertex++) {
            int x;
            int y;

            //If vertex is 0, then the area it can be placed in is a rectangle
            if (vertex == 0) {
                x = seededRandom.nextInt(OVERLAP_OFFSET, rightBoundaryStep * (vertex + 1));
                y = seededRandom.nextInt(OVERLAP_OFFSET, rightBoundaryStep * (vertex + 1));
            } else {
                //Otherwise, it is an L shape separated into two rectangles for math simplicity
                boolean isUpperRectangle = seededRandom.nextBoolean();

                if (isUpperRectangle) {
                    x = seededRandom.nextInt(OVERLAP_OFFSET, rightBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt((vertex * rightBoundaryStep) + OVERLAP_OFFSET, rightBoundaryStep * (vertex + 1));
                } else {
                    x = seededRandom.nextInt((vertex * rightBoundaryStep) + OVERLAP_OFFSET, rightBoundaryStep * (vertex + 1));
                    y = seededRandom.nextInt(OVERLAP_OFFSET, rightBoundaryStep * (vertex + 1));
                }
            }

            //If left side is the one going up, invert Y so the right side goes down
            if (isLeftSideGoingUp) {
                y = y * -1;
            }

            FractureVertex fractureVertex = new FractureVertex(new CoolerVec2(x, y));
            rightVertices.add(fractureVertex);
        }

        return new FractureSkeleton(originVertex, leftVertices, rightVertices);
    }

    public static List<VertexPair> bakeSideVolume(FractureVertex originVertex, List<FractureVertex> sideVertices) {
        List<VertexPair> sideVolume = new ArrayList<>();

        //size() - 1 so the edge vertex is skipped as it has no volume of its own
        for (int vertex = 0; vertex < sideVertices.size() - 1; vertex++) {
            FractureVertex currentVertex = sideVertices.get(vertex);
            FractureVertex nextVertex = sideVertices.get(vertex + 1);

            //Volume step, the further the vertex is from the center the narrower is its volume
            float volumeStep = (float) MAX_VOLUME_HALF_WIDTH / sideVertices.size();
            float volumeWidth = volumeStep * ((sideVertices.size() - 1) - vertex);

            //If first vertex, then the previous vertex is the origin vertex, which is not in the list
            VertexPair upperLowerVolumePair;
            if (vertex == 0) {
                upperLowerVolumePair = getUpperLowerVolumePair(originVertex, currentVertex, nextVertex, volumeWidth);
            } else {
                //Otherwise get previous vertex from the list
                FractureVertex previousVertex = sideVertices.get(vertex - 1);
                upperLowerVolumePair = getUpperLowerVolumePair(previousVertex, currentVertex, nextVertex, volumeWidth);
            }

            sideVolume.add(upperLowerVolumePair);
        }

        return sideVolume;
    }

    public static VertexPair getUpperLowerVolumePair(FractureVertex previousVertex, FractureVertex currentVertex,
                                                                               FractureVertex nextVertex, float volumeWidth) {
        //Construct an away vector for the center volume
        CoolerVec2 awayVec = MathUtil.altitudeVector(previousVertex.getTruePos(), currentVertex.getTruePos(),
                nextVertex.getTruePos()).normalize().scale(volumeWidth);

        //Compensate in case of an edge case, a lil imprecision won't hurt
        if (awayVec.x == 0 && awayVec.y == 0) {
            awayVec = MathUtil.altitudeVector(previousVertex.getTruePos(),
                    currentVertex.getTruePos(), nextVertex.getTruePos().add(0, 1)).normalize().scale(volumeWidth);
        }

        //Extrapolate volume positions
        CoolerVec2 volumeVertex1 = new CoolerVec2(currentVertex.x(), currentVertex.y());
        volumeVertex1 = volumeVertex1.add(awayVec);
        CoolerVec2 volumeVertex2 = new CoolerVec2(currentVertex.x(), currentVertex.y());
        volumeVertex2 = volumeVertex2.add(awayVec.reverse());

        //Sort volume positions into upper and lower
        FractureVertex volumeVertexUpper;
        FractureVertex volumeVertexLower;
        if (volumeVertex1.y < currentVertex.y()) {
            volumeVertexUpper = new FractureVertex(volumeVertex1);
            volumeVertexLower = new FractureVertex(volumeVertex2);
        } else {
            volumeVertexUpper = new FractureVertex(volumeVertex2);
            volumeVertexLower = new FractureVertex(volumeVertex1);
        }

        return new VertexPair(volumeVertexUpper, volumeVertexLower);
    }

    public static CompoundTag serialize(FractureMask mask) {
        CompoundTag tag = new CompoundTag();

        tag.put(FRACTURE_SKELETON, FractureSkeleton.serialize(mask.fractureSkeleton));
        tag.put(ORIGIN_VOLUME, VertexPair.serialize(mask.originVolume));
        tag.put(ORIGIN_VOLUME, VertexPair.serialize(mask.originVolume));

        ListTag leftSideVolumeTag = new ListTag();
        mask.leftSideVolume.forEach(vertex -> leftSideVolumeTag.add(VertexPair.serialize(vertex)));
        tag.put(LEFT_SIDE_VOLUME, leftSideVolumeTag);

        ListTag rightSideVolumeTag = new ListTag();
        mask.rightSideVolume.forEach(vertex -> rightSideVolumeTag.add(VertexPair.serialize(vertex)));
        tag.put(RIGHT_SIDE_VOLUME, rightSideVolumeTag);

        ListTag volumeTrianglesTag = new ListTag();
        mask.volumeTriangles.forEach(vertex -> volumeTrianglesTag.add(VertexTriangle.serialize(vertex)));
        tag.put(VOLUME_TRIANGLES, volumeTrianglesTag);

        tag.putFloat(OLD_CANVAS_SCALE, mask.oldCanvasScale);
        tag.putFloat(CANVAS_SCALE, mask.canvasScale);
        tag.putFloat(OLD_VOLUME_OFFSET_AMPLITUDE, mask.oldVolumeOffsetAmplitude);
        tag.putFloat(VOLUME_OFFSET_AMPLITUDE, mask.volumeOffsetAmplitude);

        return tag;
    }

    public static FractureMask deserialize(CompoundTag tag) {
        FractureSkeleton fractureSkeleton = FractureSkeleton.deserialize(tag.getCompound(FRACTURE_SKELETON));
        VertexPair originVolume = VertexPair.deserialize(tag.getCompound(ORIGIN_VOLUME));

        List<VertexPair> leftSideVolume = new ArrayList<>();
        ListTag leftSideVolumeTag = tag.getList(LEFT_SIDE_VOLUME, ListTag.TAG_COMPOUND);
        for (Tag tag1 : leftSideVolumeTag) {
            leftSideVolume.add(VertexPair.deserialize((CompoundTag) tag1));
        }

        List<VertexPair> rightSideVolume = new ArrayList<>();
        ListTag rightSideVolumeTag = tag.getList(RIGHT_SIDE_VOLUME, ListTag.TAG_COMPOUND);
        for (Tag tag1 : rightSideVolumeTag) {
            rightSideVolume.add(VertexPair.deserialize((CompoundTag) tag1));
        }

        List<VertexTriangle> volumeTriangles = new ArrayList<>();
        ListTag volumeTrianglesTag = tag.getList(VOLUME_TRIANGLES, ListTag.TAG_COMPOUND);
        for (Tag tag1 : volumeTrianglesTag) {
            volumeTriangles.add(VertexTriangle.deserialize((CompoundTag) tag1));
        }

        float oldCanvasScale = tag.getFloat(OLD_CANVAS_SCALE);
        float canvasScale = tag.getFloat(CANVAS_SCALE);
        float oldVolumeOffsetAmplitude = tag.getFloat(OLD_VOLUME_OFFSET_AMPLITUDE);
        float volumeOffsetAmplitude = tag.getFloat(VOLUME_OFFSET_AMPLITUDE);

        return new FractureMask(fractureSkeleton, originVolume, leftSideVolume, rightSideVolume, volumeTriangles, oldCanvasScale, canvasScale,
                oldVolumeOffsetAmplitude, volumeOffsetAmplitude);
    }
}
