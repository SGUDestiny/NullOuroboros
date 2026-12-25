package destiny.null_ouroboros.server.fracture;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

public class FractureSkeleton {
    public static final String ORIGIN_VERTEX = "origin_vertex";
    public static final String LEFT_VERTICES = "left_vertices";
    public static final String RIGHT_VERTICES = "right_vertices";

    public FractureVertex originVertex;
    public List<FractureVertex> leftVertices;
    public List<FractureVertex> rightVertices;

    public FractureSkeleton(FractureVertex originVertex, List<FractureVertex> leftVertices, List<FractureVertex> rightVertices) {
        this.originVertex = originVertex;
        this.leftVertices = leftVertices;
        this.rightVertices = rightVertices;
    }

    public static CompoundTag serialize(FractureSkeleton skeleton) {
        CompoundTag tag = new CompoundTag();

        tag.put(ORIGIN_VERTEX, FractureVertex.serialize(skeleton.originVertex));

        ListTag leftVerticesTag = new ListTag();
        skeleton.leftVertices.forEach(vertex -> leftVerticesTag.add(FractureVertex.serialize(vertex)));
        tag.put(LEFT_VERTICES, leftVerticesTag);

        ListTag rightVerticesTag = new ListTag();
        skeleton.rightVertices.forEach(vertex -> rightVerticesTag.add(FractureVertex.serialize(vertex)));
        tag.put(RIGHT_VERTICES, rightVerticesTag);

        return tag;
    }

    public static FractureSkeleton deserialize(CompoundTag tag) {
        FractureVertex originVertex = FractureVertex.deserialize(tag.getCompound(ORIGIN_VERTEX));

        List<FractureVertex> leftVertices = new ArrayList<>();
        ListTag leftVerticesTag = tag.getList(LEFT_VERTICES, ListTag.TAG_COMPOUND);
        for (Tag tag1 : leftVerticesTag) {
            leftVertices.add(FractureVertex.deserialize((CompoundTag) tag1));
        }

        List<FractureVertex> rightVertices = new ArrayList<>();
        ListTag rightVerticesTag = tag.getList(RIGHT_VERTICES, ListTag.TAG_COMPOUND);
        for (Tag tag1 : rightVerticesTag) {
            rightVertices.add(FractureVertex.deserialize((CompoundTag) tag1));
        }

        return new FractureSkeleton(originVertex, leftVertices, rightVertices);
    }
}
