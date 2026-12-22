package destiny.null_ouroboros.server.fracture;

import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.util.CoolerVec2;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class CausalityFracture {
    public static final int CANVAS_SIZE = 16 * 5;
    public static final int CANVAS_HALF_SIZE = CANVAS_SIZE / 2;
    public static final int OVERLAP_OFFSET = 4;
    public static final int MIN_SIDE_VERTICES = 2;
    public static final int MAX_SIDE_VERTICES = 4;
    public static final int MAX_VOLUME_HALF_WIDTH = 4;
    public static final int CENTER_VOLUME_HALF_WIDTH = 10;

    public static final String ORIGIN_POS = "origin_pos";
    public static final String FRACTURE_SKELETON = "fracture_skeleton";
    public static final String FRACTURE_VOLUME = "fracture_volume";

    public BlockPos originPos;
    public FractureSkeleton fractureSkeleton;
    public List<FractureTriangle> fractureVolume;

    public CausalityFracture(BlockPos originPos) {
        this.originPos = originPos;
    }

    public CausalityFracture(BlockPos originPos, FractureSkeleton fractureSkeleton, List<FractureTriangle> fractureVolume) {
        this.originPos = originPos;
        this.fractureSkeleton = fractureSkeleton;
        this.fractureVolume = fractureVolume;
    }

    public void tick(Level level) {
        if (!level.isClientSide()) {
            if (fractureSkeleton == null) {
                bakeFracture((ServerLevel) level);
            } else {
                tickFractureOffset();
            }

//            level.syncData(AttachmentRegistry.CAUSALITY_FRACTURE);
        }
    }

    public void tickFractureOffset() {
        FractureVertex originVertex = fractureSkeleton.originVertex;
        List<FractureVertex> leftVertices = fractureSkeleton.leftVertices;
        List<FractureVertex> rightVertices = fractureSkeleton.rightVertices;

        //Tick offsets of origin vertex
        originVertex.tickOffset();

        //Tick offsets of skeleton side vertices
        for (FractureVertex vertex : leftVertices) {
            vertex.tickOffset();
        }
        for (FractureVertex vertex : rightVertices) {
            vertex.tickOffset();
        }

        //Tick offsets for all volume vertices
        for(FractureTriangle triangle : fractureVolume) {
            FractureVertex vertex1 = triangle.vertex1;
            FractureVertex vertex2 = triangle.vertex2;
            FractureVertex vertex3 = triangle.vertex3;

            vertex1.tickOffset();
            vertex2.tickOffset();
            vertex3.tickOffset();
        }
    }

    public void bakeFracture(ServerLevel serverLevel) {
        Random seededRandom = new Random(serverLevel.getSeed());

        fractureSkeleton = bakeSkeleton(seededRandom);
        fractureVolume = bakeVolume();

        serverLevel.syncData(AttachmentRegistry.CAUSALITY_FRACTURE);
    }

    private FractureSkeleton bakeSkeleton(Random seededRandom) {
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

    private List<FractureTriangle> bakeVolume() {
        FractureVertex originVertex = fractureSkeleton.originVertex;
        List<FractureVertex> leftVertices = fractureSkeleton.leftVertices;
        List<FractureVertex> rightVertices = fractureSkeleton.rightVertices;

        //Construct an away vector for the center volume
        CoolerVec2 originVolumeAwayVec = MathUtil.altitudeVector(rightVertices.getFirst().originPos, originVertex.originPos,
                leftVertices.getFirst().originPos).normalize().scale(CENTER_VOLUME_HALF_WIDTH);

        //Compensate in case of an edge case, a lil imprecision won't hurt
        if (originVolumeAwayVec.x == 0 && originVolumeAwayVec.y == 0) {
            originVolumeAwayVec = MathUtil.altitudeVector(rightVertices.getFirst().originPos,
                            originVertex.originPos, leftVertices.getFirst().originPos.add(0, 1)).normalize().scale(CENTER_VOLUME_HALF_WIDTH);
        }

        //Finish constructing center volume vertices, sort them as upper/lower
        CoolerVec2 originVolumeVertex1 = new CoolerVec2(originVertex.x(), originVertex.y());
        originVolumeVertex1 = originVolumeVertex1.add(originVolumeAwayVec);
        CoolerVec2 originVolumeVertex2 = new CoolerVec2(originVertex.x(), originVertex.y());
        originVolumeVertex2 = originVolumeVertex2.add(originVolumeAwayVec.reverse());

        FractureVertex originVolumeVertexUpper;
        FractureVertex originVolumeVertexLower;
        if (originVolumeVertex1.y > originVertex.y()) {
            originVolumeVertexUpper = new FractureVertex(originVolumeVertex1);
            originVolumeVertexLower = new FractureVertex(originVolumeVertex2);
        } else {
            originVolumeVertexLower = new FractureVertex(originVolumeVertex2);
            originVolumeVertexUpper = new FractureVertex(originVolumeVertex1);
        }

        List<FractureTriangle> volumeTriangles = new ArrayList<>();

        //Construct volume triangles for both sides and return them
        List<FractureTriangle> leftVolumeTriangles = bakeVolumeSide(leftVertices, originVertex, originVolumeVertexUpper, originVolumeVertexLower);
        List<FractureTriangle> rightVolumeTriangles = bakeVolumeSide(rightVertices, originVertex, originVolumeVertexUpper, originVolumeVertexLower);

        volumeTriangles.addAll(leftVolumeTriangles);
        volumeTriangles.addAll(rightVolumeTriangles);

        return volumeTriangles;
    }

    //Constructing left volume vertices. Not the most efficient way to go about it
    private List<FractureTriangle> bakeVolumeSide(List<FractureVertex> sideVertices, FractureVertex originVertex, FractureVertex originVolumeVertexUpper,
                                                FractureVertex originVolumeVertexLower) {
        List<FractureTriangle> fractureTriangles = new ArrayList<>();

        for (int vertex = 0; vertex < sideVertices.size(); vertex++) {
            FractureVertex currentVertex = sideVertices.get(vertex);

            float volumeStep = (float) MAX_VOLUME_HALF_WIDTH / sideVertices.size();
            float volumeWidth = volumeStep * ((sideVertices.size() - 1) - vertex);

            FractureVertex previousVertex;
            FractureVertex previousVolumeVertexUpper;
            FractureVertex previousVolumeVertexLower;
            //If first side vertex, the previous upper and lower vertices are the origin ones
            if (vertex == 0) {
                previousVertex = originVertex;
                previousVolumeVertexUpper = originVolumeVertexUpper;
                previousVolumeVertexLower = originVolumeVertexLower;
            } else {
                //Otherwise reach further back in the list and get previous upper and lower vertices
                previousVertex = sideVertices.get(vertex - 1);

                FractureVertex previousPreviousVertex;
                if (vertex == 1) {
                    previousPreviousVertex = originVertex;
                } else {
                    previousPreviousVertex = sideVertices.get(vertex - 2);
                }

                Pair<FractureVertex, FractureVertex> previousVolumeVertices = getUpperLowerVolumePair(previousPreviousVertex, previousVertex, currentVertex,
                        volumeWidth);

                previousVolumeVertexUpper = previousVolumeVertices.getA();
                previousVolumeVertexLower = previousVolumeVertices.getB();
            }

            //If last in the list, it's a solitary triangle and not a quad, so skip the complicated part
            if (vertex == sideVertices.size() - 1) {
                FractureTriangle triangle = new FractureTriangle(currentVertex, previousVolumeVertexUpper, previousVolumeVertexLower);

                fractureTriangles.add(triangle);
            } else {
                //Otherwise construct a quad from two triangles that share a hypotenuse
                FractureVertex nextVertex = sideVertices.get(vertex + 1);
                Pair<FractureVertex, FractureVertex> currentVolumeVertices = getUpperLowerVolumePair(previousVertex, currentVertex, nextVertex, volumeWidth);

                FractureVertex currentVolumeVertexUpper = currentVolumeVertices.getA();
                FractureVertex currentVolumeVertexLower = currentVolumeVertices.getB();

                FractureTriangle triangle1 = new FractureTriangle(previousVolumeVertexUpper, previousVolumeVertexLower, currentVolumeVertexLower);
                FractureTriangle triangle2 = new FractureTriangle(previousVolumeVertexUpper, currentVolumeVertexUpper, currentVolumeVertexLower);

                fractureTriangles.add(triangle1);
                fractureTriangles.add(triangle2);
            }
        }

        return fractureTriangles;
    }

    private Pair<FractureVertex, FractureVertex> getUpperLowerVolumePair(FractureVertex previousVertex, FractureVertex currentVertex,
                                                                         FractureVertex nextVertex, float volumeWidth) {
        CoolerVec2 awayVec = MathUtil.altitudeVector(previousVertex.originPos, currentVertex.originPos, nextVertex.originPos).normalize()
                .scale(volumeWidth);

        CoolerVec2 volumeVertex1 = new CoolerVec2(currentVertex.x(), currentVertex.y());
        volumeVertex1 = volumeVertex1.add(awayVec);
        CoolerVec2 volumeVertex2 = new CoolerVec2(currentVertex.x(), currentVertex.y());
        volumeVertex2 = volumeVertex2.add(awayVec.reverse());

        FractureVertex volumeVertexUpper;
        FractureVertex volumeVertexLower;
        if (volumeVertex1.y < currentVertex.y()) {
            volumeVertexUpper = new FractureVertex(volumeVertex1);
            volumeVertexLower = new FractureVertex(volumeVertex2);
        } else {
            volumeVertexUpper = new FractureVertex(volumeVertex2);
            volumeVertexLower = new FractureVertex(volumeVertex1);
        }

        return new Pair<>(volumeVertexUpper, volumeVertexLower);
    }

    public static CompoundTag serialize(CausalityFracture fracture) {
        CompoundTag tag = new CompoundTag();

        tag.putLong(ORIGIN_POS, fracture.originPos.asLong());
        tag.put(FRACTURE_SKELETON, FractureSkeleton.serialize(fracture.fractureSkeleton));

        ListTag fractureVolumeTag = new ListTag();
        fracture.fractureVolume.forEach(vertex -> fractureVolumeTag.add(FractureTriangle.serialize(vertex)));
        tag.put(FRACTURE_VOLUME, fractureVolumeTag);

        return tag;
    }

    public static CausalityFracture deserialize(CompoundTag tag) {
        BlockPos originPos = BlockPos.of(tag.getLong(ORIGIN_POS));

        FractureSkeleton fractureSkeleton = FractureSkeleton.deserialize(tag.getCompound(FRACTURE_SKELETON));

        List<FractureTriangle> fractureVolume = new ArrayList<>();
        ListTag fractureVolumeTag = tag.getList(FRACTURE_VOLUME, ListTag.TAG_COMPOUND);
        for (Tag tag1 : fractureVolumeTag) {
            fractureVolume.add(FractureTriangle.deserialize((CompoundTag) tag1));
        }

        return new CausalityFracture(originPos, fractureSkeleton, fractureVolume);
    }
}
