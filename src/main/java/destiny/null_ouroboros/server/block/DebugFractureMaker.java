package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;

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

        LOGGER.info("---Block use start---");
        LOGGER.info("Client: {}", level.isClientSide());

        if (CausalityFractureAttachment.hasFractureAtSided(level, fractureAttachment, fracturePos)) {
            LOGGER.info("Has fracture, removing");
            CausalityFractureAttachment.removeFracture(level, fractureAttachment, fracturePos);

            player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.remove"), true);
        } else {
            LOGGER.info("Doesn't have fracture, making");
            CausalityFractureAttachment.createFracture(level, fractureAttachment, fracturePos, state.getValue(FACING));

            player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.make"), true);
        }

        LOGGER.info("---Block use end---");

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return null;
    }
}
