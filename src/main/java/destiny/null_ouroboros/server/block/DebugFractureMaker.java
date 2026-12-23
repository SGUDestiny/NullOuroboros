package destiny.null_ouroboros.server.block;

import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class DebugFractureMaker extends Block {
    public DebugFractureMaker(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockPos fracturePos = pos.above().above();
            CausalityFractureAttachment fractureAttachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

            if (!CausalityFractureAttachment.hasFractureAt(fractureAttachment, fracturePos)) {
                CausalityFractureAttachment.createFracture((ServerLevel) level, fractureAttachment, fracturePos);
            } else {
                CausalityFractureAttachment.removeFracture(fractureAttachment, fracturePos);
            }
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}
