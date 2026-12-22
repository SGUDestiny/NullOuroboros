package destiny.null_ouroboros.server.attachment;

import destiny.null_ouroboros.server.fracture.CausalityFracture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;

public class CausalityFractureAttachment {
    public static final StreamCodec<RegistryFriendlyByteBuf, CausalityFractureAttachment> STREAM_CODEC = StreamCodec.of(
            (buf, attach) -> buf.writeNbt(attach.serializeNBT(buf.registryAccess())),
            (buf) -> {
                CausalityFractureAttachment attachment = new CausalityFractureAttachment();
                CompoundTag tag = buf.readNbt();

                if(tag != null) {
                    attachment.deserializeNBT(buf.registryAccess(), tag);
                }

                return attachment;
            }
    );

    public Map<BlockPos, CausalityFracture> causalityFractures = new ConcurrentHashMap<>();

    public void tick(Level level) {
        if (level.isClientSide()) {
            LOGGER.info("Ticking from CLIENT");
        } else {
            LOGGER.info("Ticking from SERVER");
        }
    }

    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();

        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {

    }

}
