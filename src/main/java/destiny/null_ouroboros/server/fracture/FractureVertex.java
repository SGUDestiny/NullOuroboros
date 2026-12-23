package destiny.null_ouroboros.server.fracture;

import destiny.null_ouroboros.server.util.CoolerVec2;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.nbt.CompoundTag;

import java.util.Random;

public class FractureVertex {
    public static final int MIN_OFFSET_TICKER = 20;
    public static final int MAX_OFFSET_TICKER = 60;
    public static final int MIN_OFFSET_PIXELS = -3;
    public static final int MAX_OFFSET_PIXELS = 3;

    public static final String ORIGIN_POS = "origin_pos";
    public static final String PREVIOUS_OFFSET_CURSOR = "previous_offset_cursor";
    public static final String OLD_OFFSET_CURSOR = "old_offset_cursor";
    public static final String OFFSET_CURSOR = "offset_cursor";
    public static final String OFFSET_TARGET = "offset_target";
    public static final String OFFSET_TICKER = "offset_ticker";
    public static final String OFFSET_TICKER_TARGET = "offset_ticker_target";

    public final CoolerVec2 originPos;
    private CoolerVec2 previousOffsetCursor;
    public CoolerVec2 oldOffsetCursor;
    private CoolerVec2 offsetCursor;
    private CoolerVec2 offsetTarget;
    private int offsetTicker;
    private int offsetTickerTarget;

    public FractureVertex(CoolerVec2 originPos) {
        this.originPos = originPos;
    }

    public FractureVertex(CoolerVec2 originPos, CoolerVec2 previousOffsetCursor, CoolerVec2 oldOffsetCursor, CoolerVec2 offsetCursor, CoolerVec2 offsetTarget, int offsetTicker,
                          int offsetTickerTarget) {
        this.originPos = originPos;
        this.previousOffsetCursor = previousOffsetCursor;
        this.oldOffsetCursor = oldOffsetCursor;
        this.offsetCursor = offsetCursor;
        this.offsetTarget = offsetTarget;
        this.offsetTicker = offsetTicker;
        this.offsetTickerTarget = offsetTickerTarget;
    }

    public void tickOffset() {
        if (offsetTarget == null) {
            Random random = new Random();

            if (random.nextFloat() > 0.2f) return;

            offsetTicker = 0;
            offsetTickerTarget = random.nextInt(MIN_OFFSET_TICKER, MAX_OFFSET_TICKER);

            previousOffsetCursor = offsetCursor == null ? CoolerVec2.ZERO : offsetCursor;
            offsetCursor = CoolerVec2.ZERO;
            offsetTarget = new CoolerVec2(random.nextInt(MIN_OFFSET_PIXELS, MAX_OFFSET_PIXELS), random.nextInt(MIN_OFFSET_PIXELS, MAX_OFFSET_PIXELS));

            return;
        }

        oldOffsetCursor = offsetCursor;

        float delta = (float) offsetTicker / offsetTickerTarget;
        float easedDelta = MathUtil.easeInOutSine(delta);
        offsetCursor = previousOffsetCursor.lerp(offsetTarget, easedDelta);

        if (offsetTicker < offsetTickerTarget) {
            offsetTicker++;
        } else {
            offsetTarget = null;
        }
    }

    public CoolerVec2 getTruePos() {
        return new CoolerVec2(getTrueX(), getTrueY());
    }

    public float getTrueX() {
        return originPos.x + offsetCursor.x;
    }

    public float getTrueY() {
        return originPos.y + offsetCursor.y;
    }

    public float x() {
        return originPos.x;
    }

    public float y() {
        return originPos.y;
    }

    public static CompoundTag serialize(FractureVertex vertex) {
        CompoundTag tag = new CompoundTag();

        System.out.println("Vertex is serializing originPos, X: " + vertex.originPos.x + ", Y: " + vertex.originPos.y);

        tag.put(ORIGIN_POS, CoolerVec2.serialize(vertex.originPos));
        tag.put(PREVIOUS_OFFSET_CURSOR, CoolerVec2.serialize(vertex.previousOffsetCursor));
        tag.put(OLD_OFFSET_CURSOR, CoolerVec2.serialize(vertex.oldOffsetCursor));
        tag.put(OFFSET_CURSOR, CoolerVec2.serialize(vertex.offsetCursor));
        tag.put(OFFSET_TARGET, CoolerVec2.serialize(vertex.offsetTarget));
        tag.putInt(OFFSET_TICKER, vertex.offsetTicker);
        tag.putInt(OFFSET_TICKER_TARGET, vertex.offsetTickerTarget);

        return tag;
    }

    public static FractureVertex deserialize(CompoundTag tag) {
        CoolerVec2 originPos = CoolerVec2.deserialize(tag.getCompound(ORIGIN_POS));

        System.out.println("Vertex is deserialized originPos, X: " + originPos.x + ", Y: " + originPos.y);

        CoolerVec2 previousOffsetCursor = CoolerVec2.deserialize(tag.getCompound(PREVIOUS_OFFSET_CURSOR));
        CoolerVec2 oldOffsetCursor = CoolerVec2.deserialize(tag.getCompound(OLD_OFFSET_CURSOR));
        CoolerVec2 offsetCursor = CoolerVec2.deserialize(tag.getCompound(OFFSET_CURSOR));
        CoolerVec2 offsetTarget = CoolerVec2.deserialize(tag.getCompound(OFFSET_TARGET));
        int offsetTicker = tag.getInt(OFFSET_TICKER);
        int offsetTickerTarget = tag.getInt(OFFSET_TICKER_TARGET);

        return new FractureVertex(originPos, previousOffsetCursor, oldOffsetCursor, offsetCursor, offsetTarget, offsetTicker, offsetTickerTarget);
    }
}
