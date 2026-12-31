package destiny.null_ouroboros.server.block;

import destiny.null_ouroboros.server.registry.DeferredBlockSetType;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class IndustrialLeverBlock extends GenericLeverBlock{
    public static final VoxelShape DOWN_AABB_X = ModUtil.buildShape(
            Block.box(3, 11, 5, 13, 16, 11)
    );
    public static final VoxelShape DOWN_AABB_Z = ModUtil.buildShape(
            Block.box(5, 11, 3, 11, 16, 13)
    );
    public static final VoxelShape UP_AABB_X = ModUtil.buildShape(
            Block.box(3, 0, 5, 13, 5, 11)
    );
    public static final VoxelShape UP_AABB_Z = ModUtil.buildShape(
            Block.box(5, 0, 3, 11, 5, 13)
    );
    public static final VoxelShape NORTH_AABB = ModUtil.buildShape(
            Block.box(5, 3, 11, 11, 13, 16)
    );
    public static final VoxelShape SOUTH_AABB = ModUtil.buildShape(
            Block.box(5, 3, 0, 11, 13, 5)
    );
    public static final VoxelShape WEST_AABB = ModUtil.buildShape(
            Block.box(11, 3, 5, 16, 13, 11)
    );
    public static final VoxelShape EAST_AABB = ModUtil.buildShape(
            Block.box(0, 3, 5, 5, 13, 11)
    );

    public IndustrialLeverBlock(DeferredBlockSetType type, float pullVolume, float pullPitch, float releaseVolume, float releasePitch, Properties properties) {
        super(type, pullVolume, pullPitch, releaseVolume, releasePitch, properties);
    }

    public @NotNull VoxelShape getShape(BlockState state, @NotNull BlockGetter getter, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        switch (state.getValue(FACE)) {
            case FLOOR:
                switch (state.getValue(FACING).getAxis()) {
                    case X:
                        return UP_AABB_X;
                    case Z:
                    default:
                        return UP_AABB_Z;
                }
            case WALL:
                switch (state.getValue(FACING)) {
                    case EAST:
                        return EAST_AABB;
                    case WEST:
                        return WEST_AABB;
                    case SOUTH:
                        return SOUTH_AABB;
                    case NORTH:
                    default:
                        return NORTH_AABB;
                }
            case CEILING:
            default:
                switch (state.getValue(FACING).getAxis()) {
                    case X:
                        return DOWN_AABB_X;
                    case Z:
                    default:
                        return DOWN_AABB_Z;
                }
        }
    }
}
