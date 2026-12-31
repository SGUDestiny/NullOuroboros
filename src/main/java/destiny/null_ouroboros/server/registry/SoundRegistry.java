package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class SoundRegistry {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, NullOuroboros.MODID);

    public static final Supplier<SoundEvent> EMPTY = () -> SoundEvents.EMPTY;

    public static final Supplier<SoundEvent> DROPLIGHT_ON = registerSoundEvent("droplight_on");
    public static final Supplier<SoundEvent> DROPLIGHT_OFF = registerSoundEvent("droplight_off");
    public static final Supplier<SoundEvent> DROPLIGHT_DROP = registerSoundEvent("droplight_drop");
    public static final Supplier<SoundEvent> DROPLIGHT_FLICKER = registerSoundEvent("droplight_flicker");
    public static final Supplier<SoundEvent> GENERIC_FLOATING_BLOCK_CAMOUFLAGE = registerSoundEvent("generic_floating_block_camouflage");
    public static final Supplier<SoundEvent> ASH_STEP = registerSoundEvent("ash_step");
    public static final Supplier<SoundEvent> ASH_LAND = registerSoundEvent("ash_land");
    public static final Supplier<SoundEvent> ASH_HIT = registerSoundEvent("ash_hit");
    public static final Supplier<SoundEvent> ASH_PLACE = registerSoundEvent("ash_place");
    public static final Supplier<SoundEvent> ASH_BREAK = registerSoundEvent("ash_break");
    public static final Supplier<SoundEvent> BLACKMETAL_STEP = registerSoundEvent("blackmetal_step");
    public static final Supplier<SoundEvent> BLACKMETAL_LAND = registerSoundEvent("blackmetal_land");
    public static final Supplier<SoundEvent> BLACKMETAL_HIT = registerSoundEvent("blackmetal_hit");
    public static final Supplier<SoundEvent> BLACKMETAL_PLACE = registerSoundEvent("blackmetal_place");
    public static final Supplier<SoundEvent> BLACKMETAL_BREAK = registerSoundEvent("blackmetal_break");
    public static final Supplier<SoundEvent> CAUSALITY_FRACTURE_AMBIENCE = registerSoundEvent("causality_fracture_ambience");
    public static final Supplier<SoundEvent> CAUSALITY_FRACTURE_PASS = registerSoundEvent("causality_fracture_pass");
    public static final Supplier<SoundEvent> CAUSALITY_FRACTURE_OPEN = registerSoundEvent("causality_fracture_open");
    public static final Supplier<SoundEvent> CAUSALITY_FRACTURE_CLOSE = registerSoundEvent("causality_fracture_close");
    public static final Supplier<SoundEvent> CAUSALITY_FRACTURE_INTERFERENCE = registerSoundEvent("causality_fracture_interference");
    public static final Supplier<SoundEvent> CAUSALITY_FRACTURE_COLLAPSE = registerSoundEvent("causality_fracture_collapse");
    public static final Supplier<SoundEvent> CAUSALITY_FRACTURE_STABILIZE = registerSoundEvent("causality_fracture_stabilize");
    public static final Supplier<SoundEvent> INDUSTRIAL_BUTTON_PRESS = registerSoundEvent("industrial_button_press");
    public static final Supplier<SoundEvent> INDUSTRIAL_BUTTON_RELEASE = registerSoundEvent("industrial_button_release");
    public static final Supplier<SoundEvent> INDUSTRIAL_LEVER_PULL = registerSoundEvent("industrial_lever_pull");
    public static final Supplier<SoundEvent> INDUSTRIAL_LEVER_RELEASE = registerSoundEvent("industrial_lever_release");
    public static final Supplier<SoundEvent> INDUSTRIAL_PRESSURE_PLATE_PRESS = registerSoundEvent("industrial_pressure_plate_press");
    public static final Supplier<SoundEvent> INDUSTRIAL_PRESSURE_PLATE_RELEASE = registerSoundEvent("industrial_pressure_plate_release");

    private static DeferredHolder<SoundEvent, SoundEvent> registerSoundEvent(String sound) {
        return SOUNDS.register(sound, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, sound)));
    }
}
