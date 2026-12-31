package destiny.null_ouroboros.server.block;

import destiny.null_ouroboros.server.registry.DeferredBlockSetType;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class GenericButtonBlock extends ButtonBlock {
    private final DeferredBlockSetType type;
    private final float pressVolume;
    private final float pressPitch;
    private final float releaseVolume;
    private final float releasePitch;
    private final int ticksToStayPressed;

    public GenericButtonBlock(DeferredBlockSetType type, float pressVolume, float pressPitch, float releaseVolume, float releasePitch, int ticksToStayPressed,
                              Properties properties) {
        super(new BlockSetType("empty"), ticksToStayPressed, properties);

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
    protected void playSound(@Nullable Player player, LevelAccessor level, @NotNull BlockPos pos, boolean isPressed) {
        level.playSound(isPressed ? player : null, pos, this.getSound(isPressed), SoundSource.BLOCKS, this.getVolume(isPressed), this.getPitch(isPressed));
    }

    @Override
    protected @NotNull SoundEvent getSound(boolean isOn) {
        return isOn ? this.type.buttonPress().get() : this.type.buttonRelease().get();
    }

    private float getVolume(boolean isOn) {
        return isOn ? this.pressVolume : this.releaseVolume;
    }

    private float getPitch(boolean isOn) {
        return isOn ? this.pressPitch : this.releasePitch;
    }

    @Override
    protected void checkPressed(BlockState state, @NotNull Level level, @NotNull BlockPos pos) {
        AbstractArrow abstractArrow = this.type.canButtonBeActivatedByArrows() ? level.getEntitiesOfClass(AbstractArrow.class,
                state.getShape(level, pos).bounds().move(pos)).stream().findFirst().orElse(null) : null;

        boolean isHitByArrow = abstractArrow != null;
        boolean isPowered = state.getValue(POWERED);

        if (isHitByArrow != isPowered) {
            level.setBlock(pos, state.setValue(POWERED, isHitByArrow), 3);

            this.updateNeighbours(state, level, pos);
            this.playSound(null, level, pos, isHitByArrow);

            level.gameEvent(abstractArrow, isHitByArrow ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos);
        }

        if (isHitByArrow) {
            level.scheduleTick(new BlockPos(pos), this, this.ticksToStayPressed);
        }
    }

    private void updateNeighbours(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);

        level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
    }
}
