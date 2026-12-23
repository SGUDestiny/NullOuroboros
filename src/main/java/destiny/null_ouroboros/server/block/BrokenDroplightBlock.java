package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.registry.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class BrokenDroplightBlock extends DroplightBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    public static final BooleanProperty LYING = BooleanProperty.create("lying");

    private static final int FLICKER_CHECK_DELAY_MIN = 20;
    private static final int FLICKER_CHECK_DELAY_MAX = 60;
    private static final float FLICKER_CHANCE = 0.5F;
    private static final int FLICKER_OFF_TICKS_MIN = 5;
    private static final int FLICKER_OFF_TICKS_MAX = 10;

    public BrokenDroplightBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.UP).setValue(POWERED, false).setValue(ACTIVE, false)
                .setValue(LIT, false).setValue(LYING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, ACTIVE, LIT, LYING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite()).setValue(POWERED, false).setValue(ACTIVE, false)
                .setValue(LIT, false).setValue(LYING, false);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            CausalityFractureAttachment fractureAttachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            CausalityFractureAttachment.createFracture((ServerLevel) level, fractureAttachment, pos.above().above());
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    public void checkAndFlip(BlockState state, ServerLevel level, BlockPos pos) {
        boolean hasPower = level.hasNeighborSignal(pos);
        boolean wasPowered = state.getValue(POWERED);

        //If was powered and no longer is, flip the lit state latch
        if (hasPower != wasPowered) {
            if (!wasPowered) {
                boolean active = state.getValue(ACTIVE);

                if (active) {
                    state = state.setValue(LIT, false);
                    state = state.setValue(ACTIVE, false);

                    level.playSound(null, pos, SoundRegistry.DROPLIGHT_OFF.get(), SoundSource.BLOCKS, 0.8f, 1f);
                } else {
                    state = state.setValue(LIT, true);
                    state = state.setValue(ACTIVE, true);

                    level.playSound(null, pos, SoundRegistry.DROPLIGHT_ON.get(), SoundSource.BLOCKS, 0.8f, 1f);
                }
            }

            level.setBlock(pos, state.setValue(POWERED, hasPower), 3);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource randomSource) {
        super.tick(state, serverLevel, pos, randomSource);

        if (!state.getValue(ACTIVE)) return;

        boolean lit = state.getValue(LIT);
        if (lit) {
            if (randomSource.nextFloat() < FLICKER_CHANCE) {
                serverLevel.setBlock(pos, state.setValue(LIT, false), 3);

                serverLevel.playSound(null, pos, SoundRegistry.DROPLIGHT_FLICKER.get(), SoundSource.BLOCKS, 0.25f, 1f);

                serverLevel.scheduleTick(pos, this, randomSource.nextInt(FLICKER_OFF_TICKS_MIN, FLICKER_OFF_TICKS_MAX));
            } else {
                serverLevel.scheduleTick(pos, this, randomSource.nextInt(FLICKER_CHECK_DELAY_MIN, FLICKER_CHECK_DELAY_MAX));
            }
        } else {
            serverLevel.setBlock(pos, state.setValue(LIT, true), 3);

            serverLevel.scheduleTick(pos, this, randomSource.nextInt(FLICKER_CHECK_DELAY_MIN, FLICKER_CHECK_DELAY_MAX));
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 0);
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean lying = state.getValue(LYING);

        if (facing == Direction.UP && lying) {
            return DOWN;
        }

        switch (facing) {
            case UP -> {
                return UP;
            }
            case DOWN -> {
                return DOWN;
            }
            case NORTH -> {
                return NORTH;
            }
            case SOUTH -> {
                return SOUTH;
            }
            case WEST -> {
                return WEST;
            }
            case EAST -> {
                return EAST;
            }
        }

        return UP;
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return null;
    }
}
