package destiny.null_ouroboros.server.block;

import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
        BlockPos fracturePos = pos.offset(0, 3, 0);
        CausalityFractureAttachment fractureAttachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

        if (!CausalityFractureAttachment.hasFractureAt(fractureAttachment, fracturePos)) {
            CausalityFractureAttachment.createFracture(level, fractureAttachment, fracturePos);

            player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.make"), true);
        } else {
            CausalityFractureAttachment.removeFracture(fractureAttachment, fracturePos);

            player.displayClientMessage(Component.translatable("debug.debug_fracture_maker.remove"), true);
        }

        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
}
