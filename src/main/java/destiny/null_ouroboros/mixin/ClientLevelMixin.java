package destiny.null_ouroboros.mixin;

import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void nullOuroborosRedux$getSkyColorMixin(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        ClientLevel clientLevel = (ClientLevel)(Object) this;

        if (VergeDimensionEffects.isVergeOfReality(clientLevel)) {
            cir.setReturnValue(new Vec3(1f, 0f, 0f));
        }
    }
}
