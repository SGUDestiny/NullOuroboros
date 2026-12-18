package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class BlackmetalTrussBlock extends HorizontalDirectionalBlock {
    public enum Connection implements StringRepresentable {
        LOWER_CORNER("lower_corner"),
        SIDE("side"),
        UPPER_CORNER("upper_corner"),
        CEILING("ceiling");

        public final String name;

        Connection(String name) {
            this.name = name;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name;
        }
    }

    public static final EnumProperty<Connection> CONNECTION = EnumProperty.create("connection", Connection.class);

    public static final VoxelShape LOWER_CORNER_NORTH = ModUtil.buildShape(
            Block.box(5, 0, 9, 11, 12, 11),
            Block.box(5, 10, 11, 11, 16, 13),
            Block.box(6, 0, 11, 10, 10, 16),
            Block.box(6, 10, 13, 10, 16, 16)
    );
    public static final VoxelShape LOWER_CORNER_SOUTH = ModUtil.buildShape(
            Block.box(5, 0, 5, 11, 12, 7),
            Block.box(5, 10, 3, 11, 16, 5),
            Block.box(6, 0, 0, 10, 10, 5),
            Block.box(6, 10, 0, 10, 16, 3)
    );
    public static final VoxelShape LOWER_CORNER_WEST = ModUtil.buildShape(
            Block.box(9, 0, 5, 11, 12, 11),
            Block.box(11, 10, 5, 13, 16, 11),
            Block.box(11, 0, 6, 16, 10, 10),
            Block.box(13, 10, 6, 16, 16, 10)
    );
    public static final VoxelShape LOWER_CORNER_EAST = ModUtil.buildShape(
            Block.box(5, 0, 5, 7, 12, 11),
            Block.box(3, 10, 5, 5, 16, 11),
            Block.box(0, 0, 6, 5, 10, 10),
            Block.box(0, 10, 6, 3, 16, 10)
    );

    public static final VoxelShape SIDE_NORTH = ModUtil.buildShape(
            Block.box(5, 0, 11, 11, 16, 13),
            Block.box(6, 0, 13, 10, 16, 16)
    );
    public static final VoxelShape SIDE_SOUTH = ModUtil.buildShape(
            Block.box(5, 0, 3, 11, 16, 5),
            Block.box(6, 0, 0, 10, 16, 3)
    );
    public static final VoxelShape SIDE_WEST = ModUtil.buildShape(
            Block.box(11, 0, 5, 13, 16, 11),
            Block.box(13, 0, 6, 16, 16, 10)
    );
    public static final VoxelShape SIDE_EAST = ModUtil.buildShape(
            Block.box(3, 0, 5, 5, 16, 11),
            Block.box(0, 0, 6, 3, 16, 10)
    );

    public static final VoxelShape UPPER_CORNER_NORTH = ModUtil.buildShape(
            Block.box(5, 11, 0, 11, 13, 13),
            Block.box(5, 0, 11, 11, 11, 13),
            Block.box(8, 0, 0, 8, 11, 11),
            Block.box(6, 0, 13, 10, 16, 16),
            Block.box(6, 13, 0, 10, 16, 13)
    );
    public static final VoxelShape UPPER_CORNER_SOUTH = ModUtil.buildShape(
            Block.box(5, 11, 3, 11, 13, 16),
            Block.box(5, 0, 3, 11, 11, 5),
            Block.box(8, 0, 5, 8, 11, 16),
            Block.box(6, 0, 0, 10, 16, 3),
            Block.box(6, 13, 3, 10, 16, 16)
    );
    public static final VoxelShape UPPER_CORNER_WEST = ModUtil.buildShape(
            Block.box(0, 11, 5, 13, 13, 11),
            Block.box(11, 0, 5, 13, 11, 11),
            Block.box(0, 0, 8, 11, 11, 8),
            Block.box(13, 0, 6, 16, 16, 10),
            Block.box(0, 13, 6, 13, 16, 10)
    );
    public static final VoxelShape UPPER_CORNER_EAST = ModUtil.buildShape(
            Block.box(3, 11, 5, 16, 13, 11),
            Block.box(3, 0, 5, 5, 11, 11),
            Block.box(5, 0, 8, 16, 11, 8),
            Block.box(0, 0, 6, 3, 16, 10),
            Block.box(3, 13, 6, 16, 16, 10)
    );

    public static final VoxelShape CEILING_NORTH_SOUTH = ModUtil.buildShape(
            Block.box(5, 11, 0, 11, 13, 16),
            Block.box(6, 13, 0, 10, 16, 16)
    );
    public static final VoxelShape CEILING_WEST_EAST = ModUtil.buildShape(
            Block.box(0, 11, 5, 16, 13, 11),
            Block.box(0, 13, 6, 16, 16, 10)
    );

    public BlackmetalTrussBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(CONNECTION, Connection.LOWER_CORNER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, CONNECTION);
    }

    @Override
    public @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter getter, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        Connection connection = state.getValue(CONNECTION);
        Direction facing = state.getValue(FACING);

        if (connection == Connection.LOWER_CORNER) {
            switch (facing) {
                case NORTH -> {
                    return LOWER_CORNER_NORTH;
                }
                case SOUTH -> {
                    return LOWER_CORNER_SOUTH;
                }
                case WEST -> {
                    return LOWER_CORNER_WEST;
                }
                case EAST -> {
                    return LOWER_CORNER_EAST;
                }
            }
        }
        if (connection == Connection.SIDE) {
            switch (facing) {
                case NORTH -> {
                    return SIDE_NORTH;
                }
                case SOUTH -> {
                    return SIDE_SOUTH;
                }
                case WEST -> {
                    return SIDE_WEST;
                }
                case EAST -> {
                    return SIDE_EAST;
                }
            }
        }
        if (connection == Connection.UPPER_CORNER) {
            switch (facing) {
                case NORTH -> {
                    return UPPER_CORNER_NORTH;
                }
                case SOUTH -> {
                    return UPPER_CORNER_SOUTH;
                }
                case WEST -> {
                    return UPPER_CORNER_WEST;
                }
                case EAST -> {
                    return UPPER_CORNER_EAST;
                }
            }
        }
        if (connection == Connection.CEILING) {
            switch (facing) {
                case NORTH, SOUTH -> {
                    return CEILING_NORTH_SOUTH;
                }
                case WEST, EAST -> {
                    return CEILING_WEST_EAST;
                }
            }
        }

        return Shapes.block();
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext placeContext) {
        Level level = placeContext.getLevel();
        BlockPos clickedPos = placeContext.getClickedPos();
        Direction clickedFacing = placeContext.getHorizontalDirection().getOpposite();

        //Scan for neighboring trusses in all directions
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = clickedPos.relative(dir);
            BlockState neighborState = level.getBlockState(neighborPos);

            if (neighborState.is(this)) {
                Direction neighborFacing = neighborState.getValue(FACING);

                //If new block has a supporting block above, and support or droplight in front extrapolated from neighbor, and the front block isn't a truss,
                //the new block should be mirrored because it is a corner, otherwise no mirroring
                if (canSupportCenter(level, clickedPos.above(), Direction.DOWN)
                        && (canSupportCenter(level, clickedPos.relative(neighborFacing), neighborFacing.getOpposite())
                        || DroplightBlock.isDroplight(level, clickedPos.relative(neighborFacing)))
                        && !level.getBlockState(clickedPos.relative(neighborFacing)).is(this)) {
                    clickedFacing = neighborFacing.getOpposite();
                } else {
                    clickedFacing = neighborFacing;
                }

                break;
            }
        }

        return getConnectionState(clickedFacing, this.defaultBlockState(), level, clickedPos);
    }

    @Override
    public void neighborChanged(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Block neighborBlock, @NotNull BlockPos neighborPos,
                                boolean movedByPiston) {
        if (!level.isClientSide) {
            BlockState newState = getConnectionState(state.getValue(FACING), state, level, pos);

            if (newState != state) {
                level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
            }
        }

        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
    }

    public BlockState getConnectionState(Direction facing, BlockState state, Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        BlockState above = level.getBlockState(pos.above());
        BlockState front = level.getBlockState(pos.relative(facing));
        BlockState behind = level.getBlockState(pos.relative(facing.getOpposite()));

        Connection connection;
        //If truss below, no truss above, AND above block can support or front can support or front is a truss or front is a droplight,
        //the block is an upper corner
        if (below.is(this) && !above.is(this) && (Block.canSupportCenter(level, pos.above(), Direction.DOWN)
                || Block.canSupportCenter(level, pos.relative(facing), facing.getOpposite()) || front.is(this) || DroplightBlock.isDroplight(front))) {
            connection = Connection.UPPER_CORNER;
            //If no truss below and below can support, the block is a lower corner
        } else if (!below.is(this) && Block.canSupportCenter(level, pos.below(), Direction.UP)) {
            connection = Connection.LOWER_CORNER;
            //If truss below and above, the block is a side
        } else if (below.is(this) || above.is(this)) {
            connection = Connection.SIDE;
            //If truss in front or behind, the block is a ceiling
        } else if (front.is(this) || behind.is(this)) {
            connection = Connection.CEILING;
            //Otherwise fallback to side
        } else {
            connection = Connection.SIDE;
        }

        return state.setValue(FACING, facing).setValue(CONNECTION, connection);
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null;
    }
}
