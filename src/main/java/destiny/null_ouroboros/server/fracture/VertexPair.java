package destiny.null_ouroboros.server.fracture;

import net.minecraft.nbt.CompoundTag;

public class VertexPair {
    public static final String UPPER_VERTEX = "upper_vertex";
    public static final String LOWER_VERTEX = "lower_vertex";

    public FractureVertex upperVertex;
    public FractureVertex lowerVertex;

    public VertexPair(FractureVertex upperVertex, FractureVertex lowerVertex) {
        this.upperVertex = upperVertex;
        this.lowerVertex = lowerVertex;
    }

    public static CompoundTag serialize(VertexPair pair) {
        CompoundTag tag = new CompoundTag();

        tag.put(UPPER_VERTEX, FractureVertex.serialize(pair.upperVertex));
        tag.put(LOWER_VERTEX, FractureVertex.serialize(pair.lowerVertex));

        return tag;
    }

    public static VertexPair deserialize(CompoundTag tag) {
        FractureVertex upperVertex = FractureVertex.deserialize(tag.getCompound(UPPER_VERTEX));
        FractureVertex lowerVertex = FractureVertex.deserialize(tag.getCompound(LOWER_VERTEX));

        return new VertexPair(upperVertex, lowerVertex);
    }
}
