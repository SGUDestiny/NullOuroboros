package destiny.null_ouroboros.client.sound;

import destiny.null_ouroboros.client.render.fracture.CausalityFractureHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public class CausalityFractureAmbienceSound extends AbstractTickableSoundInstance {
    public final CausalityFractureHolder fractureHolder;
    public final BlockPos pos;
    public final ResourceKey<Level> level;

    public CausalityFractureAmbienceSound(CausalityFractureHolder fractureHolder, SoundEvent event, BlockPos pos, ResourceKey<Level> level, float volume, float pitch, boolean isLooping) {
        super(event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.fractureHolder = fractureHolder;
        this.pos = pos;
        this.level = level;
        this.volume = volume;
        this.pitch = pitch;
        this.looping = isLooping;
        this.delay = 0;
        this.relative = false;
        this.attenuation = Attenuation.LINEAR;
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
    }

    @Override
    public void tick() {
        ClientLevel clientLevel = Minecraft.getInstance().level;

        if (clientLevel == null || clientLevel.dimension() != level) {
            stopSound();
            return;
        }

        if (fractureHolder == null || clientLevel.dimension() != fractureHolder.originLevel) {
            stopSound();
            return;
        }

        if (!clientLevel.isLoaded(pos)) {
            stopSound();
        }
    }

    public void stopSound() {
        this.stop();
        this.fractureHolder.originAmbience = null;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
