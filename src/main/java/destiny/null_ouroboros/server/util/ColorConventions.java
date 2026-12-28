package destiny.null_ouroboros.server.util;

import net.minecraft.util.FastColor;

import java.awt.*;

public class ColorConventions {
    //Values 0-1
    public static int packARGB(float alpha, float red, float green, float blue) {
        return FastColor.ARGB32.color((int) (alpha * 255), (int) (red * 255), (int) (green * 255), (int) (blue * 255));
    }

    //Values 0-1
    public static int packABGR(float alpha, float blue, float green, float red) {
        return FastColor.ABGR32.color((int) (alpha * 255), (int) (blue * 255), (int) (green * 255), (int) (red * 255));
    }

    //Values 0-1
    public static int HSBtoRGB(float hue, float saturation, float brightness) {
        return Color.HSBtoRGB(hue, saturation, brightness);
    }

    //Values 0-1
    public static int HSBtoARGB(float hue, float saturation, float brightness, float alpha) {
        int packedRGB = HSBtoRGB(hue, saturation, brightness);

        return ((int) (alpha * 255) & 0xFF) << 24 | (packedRGB & 0x00FFFFFF);
    }

    //Values 0-1
    public static int packRGBA(float red, float green, float blue, float alpha) {
        return ((int) (red * 255) & 0xFF) << 24
                | ((int) (green * 255) & 0xFF) << 16
                | ((int) (blue * 255) & 0xFF) << 8
                | ((int) (alpha * 255) & 0xFF);
    }
}
