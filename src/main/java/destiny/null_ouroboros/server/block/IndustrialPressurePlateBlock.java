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

public class IndustrialPressurePlateBlock extends GenericPressurePlateBlock{
    public static final VoxelShape SHAPE_OFF = ModUtil.buildShape(
            Block.box(2, 2, 2, 14, 4, 14),
            Block.box(1, 0, 1, 15, 2, 15)
    );
    public static final VoxelShape SHAPE_ON = ModUtil.buildShape(
            Block.box(2, 1, 2, 14, 3, 14),
            Block.box(1, 0, 1, 15, 2, 15)
    );

    public IndustrialPressurePlateBlock(DeferredBlockSetType type, float pressVolume, float pressPitch, float releaseVolume, float releasePitch,
                                        int ticksToStayPressed, Properties properties) {
        super(type, pressVolume, pressPitch, releaseVolume, releasePitch, ticksToStayPressed, properties);
    }

    @Override
    public @NotNull VoxelShape getShape(BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
        return pState.getValue(POWERED) ? SHAPE_ON : SHAPE_OFF;
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(@NotNull BlockState state, @NotNull BlockGetter getter, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        //Always using the on shape so the plate can be triggered at all
        return SHAPE_ON;
    }
}
