package destiny.null_ouroboros.server.fracture;

import net.minecraft.nbt.CompoundTag;

public class FractureTriangle {
    public static final String VERTEX_1 = "vertex_1";
    public static final String VERTEX_2 = "vertex_2";
    public static final String VERTEX_3 = "vertex_3";

    public FractureVertex vertex1;
    public FractureVertex vertex2;
    public FractureVertex vertex3;

    public FractureTriangle(FractureVertex vertex1, FractureVertex vertex2, FractureVertex vertex3) {
        this.vertex1 = vertex1;
        this.vertex2 = vertex2;
        this.vertex3 = vertex3;
    }

    public static CompoundTag serialize(FractureTriangle triangle) {
        CompoundTag tag = new CompoundTag();

        tag.put(VERTEX_1, FractureVertex.serialize(triangle.vertex1));
        tag.put(VERTEX_2, FractureVertex.serialize(triangle.vertex2));
        tag.put(VERTEX_3, FractureVertex.serialize(triangle.vertex3));

        return tag;
    }

    public static FractureTriangle deserialize(CompoundTag tag) {
        FractureVertex vertex1 = FractureVertex.deserialize(tag.getCompound(VERTEX_1));
        FractureVertex vertex2 = FractureVertex.deserialize(tag.getCompound(VERTEX_2));
        FractureVertex vertex3 = FractureVertex.deserialize(tag.getCompound(VERTEX_3));

        return new FractureTriangle(vertex1, vertex2, vertex3);
    }
}
