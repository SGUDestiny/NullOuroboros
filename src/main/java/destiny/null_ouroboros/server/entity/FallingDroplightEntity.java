package destiny.null_ouroboros.server.entity;

import destiny.null_ouroboros.server.registry.AdvancementTriggerRegistry;
import destiny.null_ouroboros.server.registry.BlockRegistry;
import destiny.null_ouroboros.server.registry.SoundRegistry;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import static destiny.null_ouroboros.server.block.BrokenDroplightBlock.ACTIVE;
import static destiny.null_ouroboros.server.block.BrokenDroplightBlock.LYING;
import static destiny.null_ouroboros.server.block.DroplightBlock.*;

public class FallingDroplightEntity extends FallingBlockEntity {
    public FallingDroplightEntity(EntityType<? extends FallingBlockEntity> type, Level level) {
        super(type, level);
    }

    public FallingDroplightEntity(Level level, double x, double y, double z, BlockState state) {
        this(EntityType.FALLING_BLOCK, level);
        this.blockState = state;
        this.blocksBuilding = true;
        this.setPos(x, y, z);
        this.setDeltaMovement(Vec3.ZERO);
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.setStartPos(this.blockPosition());
    }

    @Override
    public void tick() {
        Level level = this.level();

        if (this.blockState.isAir()) {
            this.discard();
            return;
        }

        this.time++;

        if (!this.isNoGravity()) {
            Vec3 deltaMovement = this.getDeltaMovement();
            double yVel = deltaMovement.y;

            yVel = Math.max(yVel - 0.04f, -1);

            this.setDeltaMovement(0, yVel, 0);
        }

        this.move(MoverType.SELF, this.getDeltaMovement());

        if (!level.isClientSide()) {
            if (this.onGround()) {
                BlockState brokenState = BlockRegistry.BROKEN_DROPLIGHT.get().defaultBlockState().setValue(FACING, blockState.getValue(FACING))
                        .setValue(POWERED, blockState.getValue(POWERED)).setValue(LIT, blockState.getValue(LIT)).setValue(ACTIVE, blockState.getValue(LIT));

                if (brokenState.getValue(FACING) == Direction.UP) {
                    brokenState = brokenState.setValue(LYING, true);
                }

                level.setBlock(this.blockPosition(), brokenState, 3);

                AABB advancementBox = new AABB(blockPosition()).inflate(8);

                for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, advancementBox)) {
                    AdvancementTriggerRegistry.GENERIC_TRIGGER.get().trigger(player);
                }

                level.playSound(null, this.blockPosition(), SoundRegistry.DROPLIGHT_DROP.get(), SoundSource.BLOCKS, 1f, 1f);

                this.discard();
            }
        }
    }
}
