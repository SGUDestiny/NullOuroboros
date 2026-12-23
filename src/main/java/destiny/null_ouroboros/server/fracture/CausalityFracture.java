package destiny.null_ouroboros.server.fracture;

import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class CausalityFracture {
    public static final String ORIGIN_POS = "origin_pos";
    public static final String FRACTURE_MASK = "fracture_mask";

    public BlockPos originPos;
    public FractureMask fractureMask;

    public CausalityFracture(BlockPos originPos, FractureMask fractureMask) {
        this.originPos = originPos;
        this.fractureMask = fractureMask;
    }

    public void tick(Level level) {
        if (!level.isClientSide()) {
            fractureMask.tick(level);

            level.syncData(AttachmentRegistry.CAUSALITY_FRACTURE);
        }
    }

    public static CompoundTag serialize(CausalityFracture fracture) {
        CompoundTag tag = new CompoundTag();

        tag.putLong(ORIGIN_POS, fracture.originPos.asLong());
        tag.put(FRACTURE_MASK, FractureMask.serialize(fracture.fractureMask));

        return tag;
    }

    public static CausalityFracture deserialize(CompoundTag tag) {
        BlockPos originPos = BlockPos.of(tag.getLong(ORIGIN_POS));
        FractureMask fractureMask = FractureMask.deserialize(tag.getCompound(FRACTURE_MASK));

        return new CausalityFracture(originPos, fractureMask);
    }
}
