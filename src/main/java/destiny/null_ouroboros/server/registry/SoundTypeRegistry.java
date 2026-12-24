package destiny.null_ouroboros.server.registry;

import net.neoforged.neoforge.common.util.DeferredSoundType;

public class SoundTypeRegistry {
    public static final DeferredSoundType ASH = new DeferredSoundType(1f, 1.25f,
            SoundRegistry.ASH_BREAK,
            SoundRegistry.ASH_STEP,
            SoundRegistry.ASH_PLACE,
            SoundRegistry.ASH_HIT,
            SoundRegistry.ASH_LAND
    );
    public static final DeferredSoundType BLACKMETAL = new DeferredSoundType(1f, 1.25f,
            SoundRegistry.BLACKMETAL_BREAK,
            SoundRegistry.BLACKMETAL_STEP,
            SoundRegistry.BLACKMETAL_PLACE,
            SoundRegistry.BLACKMETAL_HIT,
            SoundRegistry.BLACKMETAL_LAND
    );
}
