package destiny.null_ouroboros.client.sound;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public class GenericPositionSound extends AbstractTickableSoundInstance {
    public final Vec3 pos;

    public GenericPositionSound(SoundEvent event, Vec3 pos, float volume, float pitch, boolean isLooping) {
        super(event, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
        this.pos = pos;
        this.volume = volume;
        this.pitch = pitch;
        this.looping = isLooping;
        this.delay = 0;
        this.relative = false;
        this.attenuation = Attenuation.LINEAR;
        this.x = pos.x();
        this.y = pos.y();
        this.z = pos.z();
    }

    @Override
    public void tick() {

    }

    public void stopSound() {
        this.stop();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }
}
