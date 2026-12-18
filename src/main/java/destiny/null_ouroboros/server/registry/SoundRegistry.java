package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class SoundRegistry {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, NullOuroboros.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> DROPLIGHT_ON = registerSoundEvent("droplight_on");
    public static final DeferredHolder<SoundEvent, SoundEvent> DROPLIGHT_OFF = registerSoundEvent("droplight_off");
    public static final DeferredHolder<SoundEvent, SoundEvent> DROPLIGHT_DROP = registerSoundEvent("droplight_drop");
    public static final DeferredHolder<SoundEvent, SoundEvent> DROPLIGHT_FLICKER = registerSoundEvent("droplight_flicker");
    public static final DeferredHolder<SoundEvent, SoundEvent> GENERIC_FLOATING_BLOCK_CAMOUFLAGE = registerSoundEvent("generic_floating_block_camouflage");

    private static DeferredHolder<SoundEvent, SoundEvent> registerSoundEvent(String sound) {
        return SOUNDS.register(sound, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, sound)));
    }
}
