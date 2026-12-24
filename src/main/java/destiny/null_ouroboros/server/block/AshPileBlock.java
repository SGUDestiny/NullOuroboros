package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AshPileBlock extends FallingBlock {
    public static final int MAX_LAYERS = 8;
    public static final int IMPASSABLE_LAYER = 5;

    public static final IntegerProperty LAYER = IntegerProperty.create("layer", 1, MAX_LAYERS);

    public static final VoxelShape LAYER_1 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 2, 16));
    public static final VoxelShape LAYER_2 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 4, 16));
    public static final VoxelShape LAYER_3 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 6, 16));
    public static final VoxelShape LAYER_4 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 8, 16));
    public static final VoxelShape LAYER_5 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 10, 16));
    public static final VoxelShape LAYER_6 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 12, 16));
    public static final VoxelShape LAYER_7 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 14, 16));
    public static final VoxelShape LAYER_8 = ModUtil.buildShape(Block.box(0, 0, 0, 16, 16, 16));

    public AshPileBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LAYER, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYER);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int layer = state.getValue(LAYER);

        return switch (layer) {
            case 1 -> LAYER_1;
            case 2 -> LAYER_2;
            case 3 -> LAYER_3;
            case 4 -> LAYER_4;
            case 5 -> LAYER_5;
            case 6 -> LAYER_6;
            case 7 -> LAYER_7;
            case 8 -> LAYER_8;
            default -> super.getShape(state, level, pos, context);
        };
    }

    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext useContext) {
        int layer = state.getValue(LAYER);

        //If item in hand is ash pile and the block is under max layers, if replacing the block and direction is up, return true
        if (useContext.getItemInHand().is(this.asItem()) && layer < MAX_LAYERS) {
            return useContext.replacingClickedOnBlock() && useContext.getClickedFace() == Direction.UP;
        } else {
            //Otherwise, any block can replace as long as the block is under max players
            return layer < MAX_LAYERS;
        }
    }

    //No being swept away by water
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return switch (pathComputationType) {
            case LAND -> state.getValue(LAYER) < IMPASSABLE_LAYER;
            case WATER, AIR -> false;
        };
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        int layer = state.getValue(LAYER);

        return layer == MAX_LAYERS ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        int layer = state.getValue(LAYER);

        return layer == MAX_LAYERS;
    }

    @Override
    protected boolean isCollisionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        int layer = state.getValue(LAYER);

        return layer == MAX_LAYERS;
    }

    @Override
    protected boolean isOcclusionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
        int layer = state.getValue(LAYER);

        return layer == MAX_LAYERS;
    }

    @Override
    protected MapCodec<? extends FallingBlock> codec() {
        return null;
    }
}
