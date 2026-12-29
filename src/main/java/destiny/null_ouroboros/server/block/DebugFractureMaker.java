package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.client.render.screen.DebugFractureMakerScreen;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.block.block_entity.DebugFractureMakerBlockEntity;
import destiny.null_ouroboros.server.registry.BlockEntityRegistry;
import destiny.null_ouroboros.server.util.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import static net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING;

public class DebugFractureMaker extends BaseEntityBlock {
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
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    protected InteractionResult useWithoutIte(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos fracturePos = pos.offset(0, 3, 0);

        if (player.isCrouching()) {
            if (CausalityFractureAttachment.hasFractureAt(level, fracturePos)) {
                CausalityFractureAttachment.removeFracture(level, fracturePos);

                player.displayClientMessage(Component.translatable("message.debug_fracture_maker.remove.success"), true);

                return InteractionResult.SUCCESS;
            } else {
                player.displayClientMessage(Component.translatable("message.debug_fracture_maker.remove.fail"), true);

                return InteractionResult.FAIL;
            }
        } else {
            if (CausalityFractureAttachment.hasFractureAt(level, fracturePos)) {
                player.displayClientMessage(Component.translatable("message.debug_fracture_maker.make.fail"), true);

                return InteractionResult.FAIL;
            } else {
                ResourceKey<Level> destinationKey = level.dimension() == SharedConstants.VERGE_DIMENSION ? Level.OVERWORLD : SharedConstants.VERGE_DIMENSION;

                CausalityFractureAttachment.createFracture(fracturePos, level, destinationKey, state.getValue(FACING));

                player.displayClientMessage(Component.translatable("message.debug_fracture_maker.make.success"), true);

                return InteractionResult.SUCCESS;
            }
        }

    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide() && level.getBlockEntity(pos) instanceof DebugFractureMakerBlockEntity fractureMaker && player.canUseGameMasterBlocks()) {
            Minecraft.getInstance().setScreen(new DebugFractureMakerScreen(fractureMaker));
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, BlockEntityRegistry.DEBUG_FRACTURE_MAKER_BLOCK_ENTITY.get(), DebugFractureMakerBlockEntity::tick);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new DebugFractureMakerBlockEntity(blockPos, blockState);
    }
}
