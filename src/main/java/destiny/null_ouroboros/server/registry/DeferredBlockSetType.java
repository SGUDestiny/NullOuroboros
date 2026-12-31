package destiny.null_ouroboros.server.registry;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.neoforged.neoforge.common.util.DeferredSoundType;

import java.util.function.Supplier;

public record DeferredBlockSetType(String name, boolean canOpenByHand, boolean canOpenByWindCharge, boolean canButtonBeActivatedByArrows,
                                   BlockSetType.PressurePlateSensitivity pressurePlateSensitivity, DeferredSoundType soundType, Supplier<SoundEvent> doorOpen,
                                   Supplier<SoundEvent> doorClose, Supplier<SoundEvent> trapdoorOpen, Supplier<SoundEvent> trapdoorClose,
                                   Supplier<SoundEvent> pressurePlatePress, Supplier<SoundEvent> pressurePlateRelease, Supplier<SoundEvent> buttonPress,
                                   Supplier<SoundEvent> buttonRelease, Supplier<SoundEvent> leverPull, Supplier<SoundEvent> leverRelease) {
}
