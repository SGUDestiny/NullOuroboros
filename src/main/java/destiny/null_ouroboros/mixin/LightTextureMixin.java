package destiny.null_ouroboros.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LightTexture.class, priority = -200)
public class LightTextureMixin {
    @Shadow
    @Final
    private DynamicTexture lightTexture;
    @Shadow
    @Final
    private NativeImage lightPixels;
    @Shadow
    private boolean updateLightTexture;

    @Unique
    private float nullOuroborosRedux$lastAmbient = Float.NaN;

    @Inject(method = "updateLightTexture(F)V", at = @At("HEAD"), cancellable = true)
    private void nullOuroborosRedux$updateLightTextureMixin(float partialTick, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;

        if (level == null || !VergeDimensionEffects.isVergeOfReality(level)) return;

        float ambientLight = level.dimensionType().ambientLight();

        //If no update needed, skip
        if (!this.updateLightTexture && ambientLight == nullOuroborosRedux$lastAmbient) {
            ci.cancel();
            return;
        }

        nullOuroborosRedux$lastAmbient = ambientLight;
        float surfaceBrightness = 0.5f;

        for (int skyLight = 0; skyLight < 16; skyLight++) {
            float skyContribution = surfaceBrightness * (skyLight / 15f);

            for (int blockLight = 0; blockLight < 16; blockLight++) {
                float blockContribution = nullOuroborosRedux$vanillaBlockBrightness(ambientLight, blockLight);
                float brightness = Mth.clamp(skyContribution + blockContribution, 0f, 1f);
                int value = (int) (brightness * 255f);

                lightPixels.setPixelRGBA(blockLight, skyLight, 0xFF000000 | (value << 16) | (value << 8) | value);
            }
        }

        lightTexture.upload();
        this.updateLightTexture = false;

        ci.cancel();
    }

    @Unique
    private static float nullOuroborosRedux$vanillaBlockBrightness(float ambientLight, int blockLight) {
        float lightDelta = blockLight / 15f;
        float lightCurve = lightDelta / (4f - 3f * lightDelta);

        return Mth.lerp(ambientLight, lightCurve, 1f);
    }
}
