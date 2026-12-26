package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.util.ModUtil;
import destiny.null_ouroboros.server.util.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class DebugFractureMaker extends HorizontalDirectionalBlock {
    public DebugFractureMaker(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();

        return this.defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos fracturePos = pos.offset(0, 3, 0);
        CausalityFractureAttachment fractureAttachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

        if (player.isCrouching()) {
            if (CausalityFractureAttachment.hasFractureAt(level, fractureAttachment, fracturePos)) {
                CausalityFractureAttachment.removeFracture(level, fractureAttachment, fracturePos);

                player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.remove.success"), true);

                return InteractionResult.SUCCESS;
            } else {
                player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.remove.fail"), true);

                return InteractionResult.FAIL;
            }
        } else {
            if (CausalityFractureAttachment.hasFractureAt(level, fractureAttachment, fracturePos)) {
                player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.make.fail"), true);

                return InteractionResult.FAIL;
            } else {
                ResourceKey<Level> destinationKey = level.dimension() == SharedConstants.VERGE_DIMENSION ? Level.OVERWORLD : SharedConstants.VERGE_DIMENSION;
                ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, destinationKey);

                if (destinationLevel == null) return InteractionResult.FAIL;

                ChunkPos destinationChunk = new ChunkPos(fracturePos);

                destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, true);
                BlockPos heightmappedPos = destinationLevel.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, fracturePos);
                destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, false);

                heightmappedPos = heightmappedPos.offset(0, 2, 0);

                CausalityFractureAttachment.createFracture(fractureAttachment, fracturePos, level, heightmappedPos, destinationLevel,
                        state.getValue(FACING));

                player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.make.success"), true);

                return InteractionResult.SUCCESS;
            }
        }
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null;
    }
}
