package destiny.null_ouroboros.server.fracture;

import destiny.null_ouroboros.server.util.CoolerVec2;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

import java.util.Random;

public class FractureVertex {
    public static final int MIN_OFFSET_TICKER = 20;
    public static final int MAX_OFFSET_TICKER = 60;
    public static final int MIN_OFFSET_PIXELS = -2;
    public static final int MAX_OFFSET_PIXELS = 2;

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

    public FractureVertex(CoolerVec2 originPos, CoolerVec2 previousOffsetCursor, CoolerVec2 oldOffsetCursor, CoolerVec2 offsetCursor,
                          CoolerVec2 offsetTarget, int offsetTicker, int offsetTickerTarget) {
        this.originPos = originPos;
        this.previousOffsetCursor = previousOffsetCursor;
        this.oldOffsetCursor = oldOffsetCursor;
        this.offsetCursor = offsetCursor;
        this.offsetTarget = offsetTarget;
        this.offsetTicker = offsetTicker;
        this.offsetTickerTarget = offsetTickerTarget;
    }

    public void tickOffset(float offsetAmplitude) {
        oldOffsetCursor = offsetCursor;

        if (offsetTarget == null) {
            Random random = new Random();

            if (random.nextFloat() > 0.2f) return;

            offsetTicker = 0;
            offsetTickerTarget = random.nextInt(MIN_OFFSET_TICKER, MAX_OFFSET_TICKER);

            previousOffsetCursor = offsetCursor == null ? CoolerVec2.ZERO : offsetCursor;
            offsetTarget = new CoolerVec2(random.nextInt(MIN_OFFSET_PIXELS, MAX_OFFSET_PIXELS), random.nextInt(MIN_OFFSET_PIXELS, MAX_OFFSET_PIXELS));

            return;
        }

        CoolerVec2 scaledOffsetTarget = new CoolerVec2(offsetTarget.x, offsetTarget.y).scale(offsetAmplitude);

        float delta = (float) offsetTicker / offsetTickerTarget;
        float easedDelta = MathUtil.easeInOutSine(delta);
        easedDelta = Math.clamp(easedDelta, 0f, 1f);

        offsetCursor = previousOffsetCursor.lerp(scaledOffsetTarget, easedDelta);

        if (offsetTicker < offsetTickerTarget) {
            offsetTicker = (int) (offsetTicker + offsetAmplitude * 2);
        } else {
            offsetTarget = null;
        }
    }

    public CoolerVec2 getTruePos() {
        return new CoolerVec2(getTrueX(), getTrueY());
    }

    public CoolerVec2 getTrueClampedPos(int canvasHalfSize) {
        return new CoolerVec2(getTrueClampedX(canvasHalfSize), getTrueClampedY(canvasHalfSize));
    }

    public CoolerVec2 getTrueLerpedPos(float partialTick) {
        float x = Mth.lerp(partialTick, getTrueOldX(), getTrueX());
        float y = Mth.lerp(partialTick, getTrueOldY(), getTrueY());

        return new CoolerVec2(x, y);
    }

    public float getTrueX() {
        if (offsetCursor == null) return originPos.x;

        return originPos.x + offsetCursor.x;
    }

    public float getTrueY() {
        if (offsetCursor == null) return originPos.y;

        return originPos.y + offsetCursor.y;
    }

    public float getTrueClampedX(int canvasHalfSize) {
        if (offsetCursor == null) return Math.clamp(originPos.x, -canvasHalfSize + 1, canvasHalfSize - 1);

        return Math.clamp(originPos.x + offsetCursor.x, -canvasHalfSize + 1, canvasHalfSize - 1);
    }

    public float getTrueClampedY(int canvasHalfSize) {
        if (offsetCursor == null) return Math.clamp(originPos.y, -canvasHalfSize + 1, canvasHalfSize - 1);

        return Math.clamp(originPos.y + offsetCursor.y, -canvasHalfSize + 1, canvasHalfSize - 1);
    }

    public float getTrueOldX() {
        if (oldOffsetCursor == null) return originPos.x;

        return originPos.x + oldOffsetCursor.x;
    }

    public float getTrueOldY() {
        if (oldOffsetCursor == null) return originPos.y;

        return originPos.y + oldOffsetCursor.y;
    }

    public float x() {
        return originPos.x;
    }

    public float y() {
        return originPos.y;
    }

    public FractureVertex canvasOverflowClamp(int canvasHalfSize) {

        CoolerVec2 originPos = new CoolerVec2(Math.clamp(this.originPos.x, -canvasHalfSize - 1, canvasHalfSize - 1),
                Math.clamp(this.originPos.y, -canvasHalfSize - 1, canvasHalfSize - 1));

        return new FractureVertex(originPos, previousOffsetCursor, oldOffsetCursor, offsetCursor, offsetTarget, offsetTicker, offsetTickerTarget);
    }

    public static CompoundTag serialize(FractureVertex vertex) {
        CompoundTag tag = new CompoundTag();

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
        CoolerVec2 previousOffsetCursor = CoolerVec2.deserialize(tag.getCompound(PREVIOUS_OFFSET_CURSOR));
        CoolerVec2 oldOffsetCursor = CoolerVec2.deserialize(tag.getCompound(OLD_OFFSET_CURSOR));
        CoolerVec2 offsetCursor = CoolerVec2.deserialize(tag.getCompound(OFFSET_CURSOR));
        CoolerVec2 offsetTarget = CoolerVec2.deserialize(tag.getCompound(OFFSET_TARGET));
        int offsetTicker = tag.getInt(OFFSET_TICKER);
        int offsetTickerTarget = tag.getInt(OFFSET_TICKER_TARGET);

        return new FractureVertex(originPos, previousOffsetCursor, oldOffsetCursor, offsetCursor, offsetTarget, offsetTicker, offsetTickerTarget);
    }
}
