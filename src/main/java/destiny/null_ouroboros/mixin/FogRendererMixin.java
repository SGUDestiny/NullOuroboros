package destiny.null_ouroboros.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Shadow
    private static float fogRed;
    @Shadow
    private static float fogGreen;
    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void nullOuroborosRedux$setupColorMixin(Camera activeRenderInfo, float partialTicks, ClientLevel level, int renderDistanceChunks,
                                                           float bossColorModifier, CallbackInfo ci) {
        if (!VergeDimensionEffects.isVergeOfReality(level)) return;

        fogRed = 1f;
        fogBlue = 0f;
        fogGreen = 0f;

        RenderSystem.clearColor(fogRed, fogBlue, fogGreen, 0f);
    }
}
