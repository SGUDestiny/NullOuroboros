package destiny.null_ouroboros.server.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import static destiny.null_ouroboros.server.block.AshPileBlock.LAYER;
import static destiny.null_ouroboros.server.block.AshPileBlock.MAX_LAYERS;

public class FallingAshPileEntity extends FallingBlockEntity {
    public FallingAshPileEntity(EntityType<? extends FallingBlockEntity> type, Level level) {
        super(type, level);
    }

    public FallingAshPileEntity(Level level, double x, double y, double z, BlockState state) {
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
                BlockState blockState = level.getBlockState(this.blockPosition());

                //If on ground and block below is a pile too, attempt to merge them
                if (blockState.is(this.blockState.getBlock())) {
                    int layer = blockState.getValue(LAYER);
                    int ownLayer = this.blockState.getValue(LAYER);
                    int remainingLayer = Math.clamp(ownLayer + layer - MAX_LAYERS, 0, MAX_LAYERS);

                    //If cumulative layers are over max layers, place remaining layers on top
                    if (layer + ownLayer > MAX_LAYERS) {
                        BlockPos abovePos = this.blockPosition().above();
                        level.setBlock(abovePos, this.blockState.setValue(LAYER, remainingLayer), 3);
                    }

                    System.out.println("Setting layers: " + (ownLayer + layer - remainingLayer));
                    level.setBlock(this.blockPosition(), this.blockState.setValue(LAYER, ownLayer + layer - remainingLayer), 3);
                } else {
                    if (level.getBlockState(this.blockPosition()).isAir()) {
                        level.setBlock(this.blockPosition(), this.blockState, 3);
                    }
                }

                this.discard();
            }
        }
    }
}
