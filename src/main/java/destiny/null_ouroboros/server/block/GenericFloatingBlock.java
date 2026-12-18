package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.block.block_entity.GenericFloatingBlockEntity;
import destiny.null_ouroboros.server.registry.BlockEntityRegistry;
import destiny.null_ouroboros.server.registry.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GenericFloatingBlock extends BaseEntityBlock {
    public GenericFloatingBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, @NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos,
                                                       @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (!(stack.getItem() instanceof BlockItem blockItem)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

        if (level.getBlockEntity(pos) instanceof GenericFloatingBlockEntity genericFloatingBlock && genericFloatingBlock.originalBlock == null) {
            Block block = blockItem.getBlock();

            if (!(block instanceof BaseEntityBlock)) {
                genericFloatingBlock.originalBlock = block.defaultBlockState();
                genericFloatingBlock.trailOffTicker = GenericFloatingBlockEntity.TRAILOFF_TICKER_START;
                genericFloatingBlock.markUpdated();

                if (!player.isCreative()) {
                    stack.shrink(1);
                }

                level.playSound(null, pos, block.getSoundType(block.defaultBlockState(), level, pos, null).getPlaceSound(),
                        SoundSource.BLOCKS, 1f, 1f);
                level.playSound(null, pos, SoundRegistry.GENERIC_FLOATING_BLOCK_CAMOUFLAGE.get(), SoundSource.BLOCKS, 1f, 1f);

                return ItemInteractionResult.SUCCESS;
            }
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected @NotNull VoxelShape getShape(@NotNull BlockState state, BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
        if (level.getBlockEntity(pos) instanceof GenericFloatingBlockEntity genericFloatingBlock) {
            BlockState originalBlock = genericFloatingBlock.originalBlock;

            if (originalBlock != null) {
                return originalBlock.getShape(level, pos, context);
            }
        }

        return Shapes.block();
    }

    @Override
    protected @NotNull VoxelShape getCollisionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos,
                                                    @NotNull CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    public boolean hasDynamicShape() {
        return true;
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        if (level.getBlockEntity(pos) instanceof GenericFloatingBlockEntity genericFloatingBlock) {
            BlockState originalBlock = genericFloatingBlock.originalBlock;

            if (originalBlock != null) {
                return originalBlock.getSoundType(level, pos, entity);
            }
        }

        return super.getSoundType(state, level, pos, entity);
    }

    @Override
    public @NotNull BlockState playerWillDestroy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, Player player) {
        if (!level.isClientSide() && !player.isCreative()) {
            if (level.getBlockEntity(pos) instanceof GenericFloatingBlockEntity genericFloatingBlock && genericFloatingBlock.originalBlock != null) {
                popResource(level, pos, genericFloatingBlock.originalBlock.getBlock().asItem().getDefaultInstance());
            }
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
        if (level.getBlockEntity(pos) instanceof GenericFloatingBlockEntity genericFloatingBlock && genericFloatingBlock.originalBlock != null) {
            super.spawnDestroyParticles(level, player, pos, genericFloatingBlock.originalBlock);
        }

        super.spawnDestroyParticles(level, player, pos, state);
    }

    @Override
    protected @NotNull MapCodec<? extends BaseEntityBlock> codec() {
        return null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, BlockEntityRegistry.GENERIC_FLOATING_BLOCK_ENTITY.get(), GenericFloatingBlockEntity::tick);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new GenericFloatingBlockEntity(blockPos, blockState);
    }
}
