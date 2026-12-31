package destiny.null_ouroboros.server.block;

import destiny.null_ouroboros.server.registry.DeferredBlockSetType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class GenericPressurePlateBlock extends PressurePlateBlock {
    private final DeferredBlockSetType type;
    private final float pressVolume;
    private final float pressPitch;
    private final float releaseVolume;
    private final float releasePitch;
    private final int ticksToStayPressed;

    public GenericPressurePlateBlock(DeferredBlockSetType type, float pressVolume, float pressPitch, float releaseVolume, float releasePitch, int ticksToStayPressed,
                                     Properties properties) {
        super(new BlockSetType("empty"), properties);

        this.type = type;
        this.pressVolume = pressVolume;
        this.pressPitch = pressPitch;
        this.releaseVolume = releaseVolume;
        this.releasePitch = releasePitch;
        this.ticksToStayPressed = ticksToStayPressed;
    }

    @Override
    public @NotNull SoundType getSoundType(@NotNull BlockState state, @NotNull LevelReader level, @NotNull BlockPos pos, @Nullable Entity entity) {
        return type.soundType();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int i = this.getSignalForState(state);
        if (i > 0) {
            this.checkPressed(null, level, pos, state, i);
        }

    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide) {
            int i = this.getSignalForState(state);
            if (i == 0) {
                this.checkPressed(entity, level, pos, state, i);
            }
        }

    }

    private void checkPressed(@Nullable Entity entity, Level level, BlockPos pos, BlockState state, int currentSignal) {
        int i = this.getSignalStrength(level, pos);
        boolean isCurrentlyPressed = currentSignal > 0;
        boolean isPressed = i > 0;

        if (currentSignal != i) {
            BlockState blockstate = this.setSignalForState(state, i);
            level.setBlock(pos, blockstate, 2);
            this.updateNeighbours(level, pos);
            level.setBlocksDirty(pos, state, blockstate);
        }

        if (!isPressed && isCurrentlyPressed) {
            level.playSound(null, pos, this.type.pressurePlateRelease().get(), SoundSource.BLOCKS, releaseVolume, releasePitch);

            level.gameEvent(entity, GameEvent.BLOCK_DEACTIVATE, pos);
        } else if (isPressed && !isCurrentlyPressed) {
            level.playSound(null, pos, this.type.pressurePlatePress().get(), SoundSource.BLOCKS, pressVolume, pressPitch);

            level.gameEvent(entity, GameEvent.BLOCK_ACTIVATE, pos);
        }

        if (isPressed) {
            level.scheduleTick(new BlockPos(pos), this, this.getPressedTime());
        }
    }

    @Override
    protected int getPressedTime() {
        return this.ticksToStayPressed;
    }
}
