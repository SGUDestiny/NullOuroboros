package destiny.null_ouroboros.server.block;

import com.mojang.serialization.MapCodec;
import destiny.null_ouroboros.server.block.block_entity.EntropicCascadeFacilitatorBlockEntity;
import destiny.null_ouroboros.server.registry.BlockEntityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class EntropicCascadeFacilitatorBlock extends BaseEntityBlock {
    public EntropicCascadeFacilitatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, BlockEntityRegistry.ENTROPIC_CASCADE_FACILITATOR_BLOCK_ENTITY.get(),
                EntropicCascadeFacilitatorBlockEntity::tick);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new EntropicCascadeFacilitatorBlockEntity(blockPos, blockState);
    }
}
