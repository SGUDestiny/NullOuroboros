package destiny.null_ouroboros.server.block;

import destiny.null_ouroboros.server.registry.DeferredBlockSetType;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class GenericLeverBlock extends LeverBlock {
    public final DeferredBlockSetType type;
    public final float pullVolume;
    public final float pullPitch;
    public final float releaseVolume;
    public final float releasePitch;

    public GenericLeverBlock(DeferredBlockSetType type, float pullVolume, float pullPitch, float releaseVolume, float releasePitch, Properties properties) {
        super(properties);
        this.type = type;
        this.pullVolume = pullVolume;
        this.pullPitch = pullPitch;
        this.releaseVolume = releaseVolume;
        this.releasePitch = releasePitch;
    }

    @Override
    public @NotNull SoundType getSoundType(@NotNull BlockState state, @NotNull LevelReader level, @NotNull BlockPos pos, @Nullable Entity entity) {
        return type.soundType();
    }

    @Override
    public void pull(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @Nullable Player player) {
        state = state.cycle(POWERED);

        level.setBlock(pos, state, 3);

        this.updateNeighbours(state, level, pos);
        this.playLeverSound(player, level, pos, state);

        level.gameEvent(player, state.getValue(POWERED) ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
    }

    private void playLeverSound(@Nullable Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        Supplier<SoundEvent> sound = state.getValue(POWERED) ? type.leverPull() : type.leverRelease();
        float volume = state.getValue(POWERED) ? this.pullVolume : this.releaseVolume;
        float pitch = state.getValue(POWERED) ? this.pullPitch : this.releasePitch;

        level.playSound(player, pos, sound.get(), SoundSource.BLOCKS, volume, pitch);
    }

    private void updateNeighbours(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
    }
}
