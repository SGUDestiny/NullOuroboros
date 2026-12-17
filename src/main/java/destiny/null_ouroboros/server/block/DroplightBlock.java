package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.entity.FallingDroplightEntity;
import destiny.null_ouroboros.server.registry.BlockRegistry;
import destiny.null_ouroboros.server.registry.SoundRegistry;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

import static destiny.null_ouroboros.server.block.BlackmetalTrussBlock.CONNECTION;

public class DroplightBlock extends FallingBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public static final VoxelShape UP = ModUtil.buildShape(
            Block.box(0, 11, 0, 16, 16, 16)
    );
    public static final VoxelShape DOWN = ModUtil.buildShape(
            Block.box(0, 0, 0, 16, 5, 16)
    );
    public static final VoxelShape NORTH = ModUtil.buildShape(
            Block.box(0, 0, 0, 16, 16, 5)
    );
    public static final VoxelShape SOUTH = ModUtil.buildShape(
            Block.box(0, 0, 11, 16, 16, 16)
    );
    public static final VoxelShape WEST = ModUtil.buildShape(
            Block.box(0, 0, 0, 5, 16, 16)
    );
    public static final VoxelShape EAST = ModUtil.buildShape(
            Block.box(11, 0, 0, 16, 16, 16)
    );

    public DroplightBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.UP).setValue(POWERED, false).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED, LIT);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos clickedPos = context.getClickedPos();
        Level level = context.getLevel();
        Direction direction = context.getClickedFace().getOpposite();
        BlockState clickedState = level.getBlockState(clickedPos.relative(direction));

        if (clickedState.is(BlockRegistry.BLACKMETAL_TRUSS) && clickedState.getValue(CONNECTION) != BlackmetalTrussBlock.Connection.LOWER_CORNER) {
            return this.defaultBlockState().setValue(FACING, Direction.UP).setValue(POWERED, false)
                    .setValue(LIT, false);
        }

        return this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite()).setValue(POWERED, false).setValue(LIT, false);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            checkAndFlip(state, (ServerLevel) level, pos);
            fallIfUnsupported(level, pos, state);
        }
    }

    public void checkAndFlip(BlockState state, ServerLevel level, BlockPos pos) {
        boolean hasPower = level.hasNeighborSignal(pos);
        boolean wasPowered = state.getValue(POWERED);

        //If was powered and no longer is, flip the lit state latch
        if (hasPower != wasPowered) {
            if (!wasPowered) {
                state = state.cycle(LIT);

                boolean lit = state.getValue(LIT);

                level.playSound(null, pos, lit ? SoundRegistry.DROPLIGHT_ON.get() : SoundRegistry.DROPLIGHT_OFF.get(), SoundSource.BLOCKS, 0.8f, 1f);
            }

            level.setBlock(pos, state.setValue(POWERED, hasPower), 3);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);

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

    public void tick(BlockState state, ServerLevel serverLevel, BlockPos pos, RandomSource randomSource) {
        //Empty override so FallingBlock's super doesn't interfere
    }

    public void fallIfUnsupported(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);

        int supports = 0;
        for (Direction dir : Direction.values()) {
            if (dir == facing.getOpposite()) continue;

            BlockPos relativePos = pos.relative(dir);
            BlockState relativeState = level.getBlockState(relativePos);
            if (canSupportCenter(level, relativePos, dir.getOpposite()) || relativeState.is(BlockRegistry.BLACKMETAL_TRUSS)) {
                supports++;
            }
        }

        if (supports == 0 && isFree(level.getBlockState(pos.below())) && pos.getY() >= level.getMinBuildHeight()) {
            FallingDroplightEntity fallingDroplight = new FallingDroplightEntity(level, pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f,
                    state.hasProperty(BlockStateProperties.WATERLOGGED) ? state.setValue(BlockStateProperties.WATERLOGGED, false) : state);

            level.addFreshEntity(fallingDroplight);

            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource randomSource) {
        //Empty override so no particles spawn if the block is unsupported from below, as that's what FallingBlock does by default
    }

    public static boolean isDroplight(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(BlockRegistry.DROPLIGHT) || level.getBlockState(pos).is(BlockRegistry.BROKEN_DROPLIGHT);
    }

    public static boolean isDroplight(BlockState state) {
        return state.is(BlockRegistry.DROPLIGHT) || state.is(BlockRegistry.BROKEN_DROPLIGHT);
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return null;
    }
}
