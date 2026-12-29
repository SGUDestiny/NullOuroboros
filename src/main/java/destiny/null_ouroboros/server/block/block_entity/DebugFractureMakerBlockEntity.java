package destiny.null_ouroboros.server.block.block_entity;

import destiny.null_ouroboros.server.registry.BlockEntityRegistry;
import destiny.null_ouroboros.server.util.ModUtil;
import destiny.null_ouroboros.server.util.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class DebugFractureMakerBlockEntity extends BlockEntity {
    public enum MakerMode implements StringRepresentable {
        CREATE("create"),
        REMOVE("remove");

        public final String name;

        MakerMode(String name) {
            this.name = name;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name;
        }
    }

    public static final String MAKER_MODE = "maker_mode";
    public static final String RELATIVE_POSITION = "relative_position";
    public static final String DESTINATION_LEVEL = "destination_level";
    public static final String DESTINATION_POSITION = "destination_position";

    public MakerMode makerMode = MakerMode.CREATE;
    public BlockPos relativePosition = BlockPos.ZERO.offset(0, 3, 0);
    public ResourceKey<Level> destinationLevel = SharedConstants.VERGE_DIMENSION;
    public BlockPos destinationPosition = getBlockPos();

    public DebugFractureMakerBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityRegistry.DEBUG_FRACTURE_MAKER_BLOCK_ENTITY.get(), pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DebugFractureMakerBlockEntity fractureMaker) {

    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);

        tag.putString(MAKER_MODE, makerMode.toString());
        tag.putLong(RELATIVE_POSITION, relativePosition.asLong());
        tag.putString(DESTINATION_LEVEL, destinationLevel.location().toString());
        tag.putLong(DESTINATION_POSITION, destinationPosition.asLong());
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);

        makerMode = MakerMode.valueOf(tag.getString(MAKER_MODE));
        relativePosition = BlockPos.of(tag.getLong(RELATIVE_POSITION));
        destinationLevel = ModUtil.levelKeyFromString(tag.getString(DESTINATION_LEVEL));
        destinationPosition = BlockPos.of(tag.getLong(DESTINATION_POSITION));
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public void markUpdated() {
        super.setChanged();
        if (level != null)
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
}
