package destiny.null_ouroboros.server.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.NotNull;

public class CoolerVec2 extends Vec2 {
    public static final CoolerVec2 ZERO = new CoolerVec2(0.0F, 0.0F);

    public static final String X = "x";
    public static final String Y = "y";

    public CoolerVec2(float x, float y) {
        super(x, y);
    }

    public CoolerVec2(double x, double y) {
        super((float) x, (float) y);
    }

    public CoolerVec2(Vec2 vec2) {
        super(vec2.x, vec2.y);
    }

    public CoolerVec2 add(float x, float y) {
        return new CoolerVec2(this.x + x, this.y + y);
    }

    public @NotNull CoolerVec2 add(Vec2 other) {
        return new CoolerVec2(this.x + other.x, this.y + other.y);
    }

    public CoolerVec2 add(CoolerVec2 other) {
        return new CoolerVec2(this.x + other.x, this.y + other.y);
    }

    public CoolerVec2 subtract(CoolerVec2 vec) {
        return this.subtract(vec.x, vec.y);
    }

    public CoolerVec2 subtract(float x, float y) {
        return this.add(-x, -y);
    }

    public CoolerVec2 vectorTo(CoolerVec2 vec) {
        return new CoolerVec2(vec.x - this.x, vec.y - this.y);
    }

    public CoolerVec2 vectorAway(CoolerVec2 vec) {
        return new CoolerVec2(vec.x + this.x, vec.y + this.y);
    }

    public @NotNull CoolerVec2 scale(float factor) {
        return new CoolerVec2(this.x * factor, this.y * factor);
    }

    public @NotNull CoolerVec2 scaleClamped(float factor, float min, float max) {
        float x;
        if (this.x >= 0) {
            x = Math.clamp(this.x * factor, min, max);
        } else {
            x = Math.clamp(this.x * factor, -max, -min);
        }

        float y;
        if (this.y >= 0) {
            y = Math.clamp(this.y * factor, min, max);
        } else {
            y = Math.clamp(this.y * factor, -max, -min);
        }

        return new CoolerVec2(x, y);
    }

    public double distanceTo(CoolerVec2 vec) {
        double d0 = vec.x - this.x;
        double d1 = vec.y - this.y;
        return Math.sqrt(d0 * d0 + d1 * d1);
    }

    public CoolerVec2 lerp(CoolerVec2 to, double delta) {
        return new CoolerVec2(Mth.lerp(delta, this.x, to.x), Mth.lerp(delta, this.y, to.y));
    }

    public CoolerVec2 cross(CoolerVec2 vec) {
        return new CoolerVec2(this.x * vec.y - this.y * vec.x, this.y * vec.x - this.x * vec.y);
    }

    public CoolerVec2 reverse() {
        return this.scale(-1.0F);
    }

    public CoolerVec2 normalize() {
        float f = Mth.sqrt(this.x * this.x + this.y * this.y);
        return f < 1.0E-4F ? ZERO : new CoolerVec2(this.x / f, this.y / f);
    }

    public static CompoundTag serialize(CoolerVec2 vec2) {
        CompoundTag tag = new CompoundTag();

        if (vec2 != null) {
            tag.putFloat(X, vec2.x);
            tag.putFloat(Y, vec2.y);
        }

        return tag;
    }

    public static CoolerVec2 deserialize(CompoundTag tag) {
        float x = tag.getFloat(X);
        float y = tag.getFloat(Y);

        return new CoolerVec2(x, y);
    }
}
