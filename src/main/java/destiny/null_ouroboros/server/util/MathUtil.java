package destiny.null_ouroboros.server.util;

import net.minecraft.world.level.Level;

public class MathUtil {
    public static float easeInQuad(float delta) {
        return delta * delta;
    }

    public static float easeInSine(float delta) {
        return (float) (1 - Math.cos((delta * Math.PI) / 2));
    }

    public static float easeOutSine(float delta) {
        return (float) Math.sin((delta * Math.PI) / 2);
    }

    public static float easeInOutSine(float delta) {
        return (float) (-(Math.cos(Math.PI * delta) - 1) / 2);
    }

    public static float getBoundRandomFloatStatic(Level level, float origin, float limit) {
        return origin + (limit - origin) * level.getRandom().nextFloat();
    }

    public static CoolerVec2 altitudeVector(CoolerVec2 a, CoolerVec2 b, CoolerVec2 c) {
        double acX = c.x - a.x;
        double acY = c.y - a.y;
        double abX = b.x - a.x;
        double abY = b.y - a.y;

        double acLengthSquared = acX * acX + acY * acY;

        if (acLengthSquared == 0) {
            return new CoolerVec2(0, 0);
        }

        double t = (abX * acX + abY * acY) / acLengthSquared;
        double heightX = a.x + t * acX;
        double heightY = a.y + t * acY;

        return new CoolerVec2(heightX - b.x, heightY - b.y);
    }

    public static boolean isInRectangle(CoolerVec2 point, CoolerVec2 vertex1, CoolerVec2 vertex2, CoolerVec2 vertex3, CoolerVec2 vertex4) {
        return isInTriangle2d(point, vertex1, vertex2, vertex3)
                || isInTriangle2d(point, vertex3, vertex4, vertex1)
                || isInTriangle2d(point, vertex4, vertex1, vertex2);
    }

    public static boolean isInTriangle2d(CoolerVec2 point, CoolerVec2 vertex1, CoolerVec2 vertex2, CoolerVec2 vertex3) {
        float ab = getCross2d(point, vertex1, vertex2);
        float bc = getCross2d(point, vertex2, vertex3);
        float ca = getCross2d(point, vertex3, vertex1);

        boolean isNegative = (ab < 0) || (bc < 0) || (ca < 0);
        boolean isPositive = (ab > 0) || (bc > 0) || (ca > 0);

        return !(isNegative && isPositive);
    }

    public static float getCross2d(CoolerVec2 point, CoolerVec2 vertex1, CoolerVec2 vertex2) {
        return (vertex2.x - vertex1.x) * (point.y - vertex1.y) - (vertex2.y - vertex1.y) * (point.x - vertex1.x);
    }
}
