package destiny.null_ouroboros.server.registry;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.properties.BlockSetType;

public class BlockSetTypeRegistry {
    public static final DeferredBlockSetType BLACKMETAL = new DeferredBlockSetType("blackmetal", false, false,
            true, BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundTypeRegistry.BLACKMETAL, () -> SoundEvents.IRON_DOOR_OPEN,
            () -> SoundEvents.IRON_DOOR_CLOSE, () -> SoundEvents.IRON_TRAPDOOR_OPEN, () -> SoundEvents.IRON_TRAPDOOR_CLOSE,
            () -> SoundEvents.STONE_PRESSURE_PLATE_CLICK_ON, () -> SoundEvents.STONE_PRESSURE_PLATE_CLICK_OFF, () -> SoundEvents.STONE_BUTTON_CLICK_ON,
            () -> SoundEvents.STONE_BUTTON_CLICK_OFF, () -> SoundEvents.LEVER_CLICK, () -> SoundEvents.LEVER_CLICK);

    public static final DeferredBlockSetType INDUSTRIAL = new DeferredBlockSetType("industrial", false, false,
            true, BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundTypeRegistry.BLACKMETAL, SoundRegistry.EMPTY, SoundRegistry.EMPTY,
            SoundRegistry.EMPTY, SoundRegistry.EMPTY, SoundRegistry.INDUSTRIAL_PRESSURE_PLATE_PRESS, SoundRegistry.INDUSTRIAL_PRESSURE_PLATE_RELEASE,
            SoundRegistry.INDUSTRIAL_BUTTON_PRESS, SoundRegistry.INDUSTRIAL_BUTTON_RELEASE, SoundRegistry.INDUSTRIAL_LEVER_PULL, SoundRegistry.INDUSTRIAL_LEVER_RELEASE);
}
