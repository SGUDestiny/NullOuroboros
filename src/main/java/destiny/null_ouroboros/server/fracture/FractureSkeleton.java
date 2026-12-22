package destiny.null_ouroboros.server.fracture;

import destiny.null_ouroboros.server.util.CoolerVec2;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.List;

public class FractureSkeleton {
    public static final String ORIGIN_VERTEX = "origin_vertex";
    public static final String LEFT_VERTICES = "left_vertices";
    public static final String RIGHT_VERTICES = "right_vertices";

    FractureVertex originVertex;
    List<FractureVertex> leftVertices;
    List<FractureVertex> rightVertices;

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

        tag.put(PREVIOUS_OFFSET_CURSOR, CoolerVec2.serialize(previousOffsetCursor));
        tag.put(OLD_OFFSET_CURSOR, CoolerVec2.serialize(oldOffsetCursor));
        tag.put(OFFSET_CURSOR, CoolerVec2.serialize(offsetCursor));
        tag.put(OFFSET_TARGET, CoolerVec2.serialize(offsetTarget));
        tag.putInt(OFFSET_TICKER, offsetTicker);
        tag.putInt(OFFSET_TICKER_TARGET, offsetTickerTarget);

        return tag;
    }

    public static FractureVertex deserialize(CompoundTag tag) {
        CoolerVec2 originPos = CoolerVec2.deserialize(tag, ORIGIN_POS);
        CoolerVec2 previousOffsetCursor = CoolerVec2.deserialize(tag, PREVIOUS_OFFSET_CURSOR);
        CoolerVec2 oldOffsetCursor = CoolerVec2.deserialize(tag, OLD_OFFSET_CURSOR);
        CoolerVec2 offsetCursor = CoolerVec2.deserialize(tag, OFFSET_CURSOR);
        CoolerVec2 offsetTarget = CoolerVec2.deserialize(tag, OFFSET_TARGET);
        int offsetTicker = tag.getInt(OFFSET_TICKER);
        int offsetTickerTarget = tag.getInt(OFFSET_TICKER_TARGET);

        return new FractureVertex(originPos, previousOffsetCursor, oldOffsetCursor, offsetCursor, offsetTarget, offsetTicker, offsetTickerTarget);
    }
}
