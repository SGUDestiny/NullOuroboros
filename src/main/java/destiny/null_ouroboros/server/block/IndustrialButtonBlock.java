package destiny.null_ouroboros.server.block;

import destiny.null_ouroboros.server.registry.DeferredBlockSetType;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class IndustrialButtonBlock extends GenericButtonBlock {
    public static final VoxelShape CEILING_AABB = ModUtil.buildShape(
            Block.box(3, 13, 3, 13, 16, 13),
            Block.box(4, 11, 4, 12, 13, 12)
    );
    public static final VoxelShape FLOOR_AABB = ModUtil.buildShape(
            Block.box(3, 0, 3, 13, 3, 13),
            Block.box(4, 3, 4, 12, 5, 12)
    );
    public static final VoxelShape NORTH_AABB = ModUtil.buildShape(
            Block.box(3, 3, 13, 13, 13, 16),
            Block.box(4, 4, 11, 12, 12, 13)
    );
    public static final VoxelShape SOUTH_AABB = ModUtil.buildShape(
            Block.box(3, 3, 0, 13, 13, 3),
            Block.box(4, 4, 3, 12, 12, 5)
    );
    public static final VoxelShape WEST_AABB = ModUtil.buildShape(
            Block.box(13, 3, 3, 16, 13, 13),
            Block.box(11, 4, 4, 13, 12, 12)
    );
    public static final VoxelShape EAST_AABB = ModUtil.buildShape(
            Block.box(0, 3, 3, 3, 13, 13),
            Block.box(3, 4, 4, 5, 12, 12)
    );
    public static final VoxelShape PRESSED_CEILING_AABB = ModUtil.buildShape(
            Block.box(3, 13, 3, 13, 16, 13),
            Block.box(4, 12, 4, 12, 14, 12)
    );
    public static final VoxelShape PRESSED_FLOOR_AABB = ModUtil.buildShape(
            Block.box(3, 0, 3, 13, 3, 13),
            Block.box(4, 2, 4, 12, 4, 12)
    );
    public static final VoxelShape PRESSED_NORTH_AABB = ModUtil.buildShape(
            Block.box(3, 3, 13, 13, 13, 16),
            Block.box(4, 4, 12, 12, 12, 14)
    );
    public static final VoxelShape PRESSED_SOUTH_AABB = ModUtil.buildShape(
            Block.box(3, 3, 0, 13, 13, 3),
            Block.box(4, 4, 2, 12, 12, 4)
    );
    public static final VoxelShape PRESSED_WEST_AABB = ModUtil.buildShape(
            Block.box(13, 3, 3, 16, 13, 13),
            Block.box(12, 4, 4, 14, 12, 12)
    );
    public static final VoxelShape PRESSED_EAST_AABB = ModUtil.buildShape(
            Block.box(0, 3, 3, 3, 13, 13),
            Block.box(2, 4, 4, 4, 12, 12)
    );

    public IndustrialButtonBlock(DeferredBlockSetType type, float pressVolume, float pressPitch, float releaseVolume, float releasePitch,
                                 int ticksToStayPressed, Properties properties) {
        super(type, pressVolume, pressPitch, releaseVolume, releasePitch, ticksToStayPressed, properties);
    }

    public @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter getter, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean powered = state.getValue(POWERED);
        switch (state.getValue(FACE)) {
            case FLOOR:
                if (facing.getAxis() == Direction.Axis.X) {
                    return powered ? PRESSED_FLOOR_AABB : FLOOR_AABB;
                }

                return powered ? PRESSED_FLOOR_AABB : FLOOR_AABB;
            case WALL:
                VoxelShape shape;
                switch (facing) {
                    case EAST:
                        shape = powered ? PRESSED_EAST_AABB : EAST_AABB;
                        break;
                    case WEST:
                        shape = powered ? PRESSED_WEST_AABB : WEST_AABB;
                        break;
                    case SOUTH:
                        shape = powered ? PRESSED_SOUTH_AABB : SOUTH_AABB;
                        break;
                    case NORTH:
                    case UP:
                    case DOWN:
                        shape = powered ? PRESSED_NORTH_AABB : NORTH_AABB;
                        break;
                    default:
                        throw new IncompatibleClassChangeError();
                }

                return shape;
            case CEILING:
            default:
                return powered ? PRESSED_CEILING_AABB : CEILING_AABB;
        }
    }
}
