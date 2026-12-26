package destiny.null_ouroboros.server.attachment;

import com.skyeshade.skyesight.api.SkyesightPortalApi;
import destiny.null_ouroboros.client.event.ClientEvents;
import destiny.null_ouroboros.server.event.CommonEvents;
import destiny.null_ouroboros.server.fracture.FractureLocation;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.fracture.FractureMask;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.IAttachmentHolder;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CausalityFractureAttachment {
    public static final StreamCodec<RegistryFriendlyByteBuf, CausalityFractureAttachment> STREAM_CODEC = StreamCodec.of(
            (buf, attachment) -> buf.writeNbt(serializeNBT(attachment, buf.registryAccess())),
            (buf) -> {
                CompoundTag tag = buf.readNbt();

                CausalityFractureAttachment attachment;
                if(tag != null) {
                    attachment = CausalityFractureAttachment.deserializeNBT(buf.registryAccess(), tag);
                } else {
                    attachment = new CausalityFractureAttachment(new ConcurrentHashMap<>());
                }

                return attachment;
            }
    );

    public static final String CAUSALITY_FRACTURES = "causality_fractures";

    public Map<BlockPos, CausalityFracture> causalityFractures = new ConcurrentHashMap<>();

    public CausalityFractureAttachment(IAttachmentHolder iAttachmentHolder) {

    }

    public CausalityFractureAttachment(Map<BlockPos, CausalityFracture> causalityFractures) {
        this.causalityFractures = causalityFractures;
    }

    public void tick(Level level) {
        for (Map.Entry<BlockPos, CausalityFracture> causalityFractureEntry : causalityFractures.entrySet()) {
            CausalityFracture fracture = causalityFractureEntry.getValue();

            fracture.tick(level);

            if (!level.isClientSide()) {
                ServerLevel ownLevel = ModUtil.getLevelOfKey(level, fracture.originLevel);

                if (ownLevel == null) return;

                ChunkPos ownChunk = new ChunkPos(fracture.originPos);
                if (CommonEvents.CHUNK_LOAD_CONTROLLER.forceChunk(ownLevel, fracture.originPos, ownChunk.x, ownChunk.z, true, true)) {
                    CommonEvents.CHUNK_LOAD_CONTROLLER.forceChunk(ownLevel, fracture.originPos, ownChunk.x, ownChunk.z, true, true);
                }

                ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, fracture.destinationLevel);

                if (destinationLevel == null) return;

                ChunkPos destinationChunk = new ChunkPos(fracture.destinationPos);
                if (CommonEvents.CHUNK_LOAD_CONTROLLER.forceChunk(destinationLevel, fracture.destinationPos, destinationChunk.x, destinationChunk.z, true, true)) {
                    CommonEvents.CHUNK_LOAD_CONTROLLER.forceChunk(destinationLevel, fracture.destinationPos, destinationChunk.x, destinationChunk.z, true, true);

                    System.out.println("Chunk loaded a rift");
                }
            }
        }

        if (!level.isClientSide()) {
            level.syncData(AttachmentRegistry.CAUSALITY_FRACTURE);
        }
    }

    public static void createFracture(CausalityFractureAttachment fractureAttachment, BlockPos originPos, Level originLevel, BlockPos destinationPos,
                                      Level destinationLevel, Direction facing) {
        if (!originLevel.isClientSide()) {
            fractureAttachment.causalityFractures.put(originPos, new CausalityFracture(originPos, originLevel.dimension(), destinationPos,
                    destinationLevel.dimension(), FractureMask.bakeFracture((ServerLevel) originLevel), facing));
        }
    }

    public static void removeFracture(Level level, CausalityFractureAttachment fractureAttachment, BlockPos originPos) {
        CausalityFracture fracture = fractureAttachment.causalityFractures.get(originPos);

        if (fracture == null) return;

        if (!level.isClientSide()) {
            fracture.onRemove(level);

            fractureAttachment.causalityFractures.remove(originPos);
        }

        if(!level.isClientSide() && level.getServer() != null)
            SkyesightPortalApi.remove(level.getServer(), fracture.fractureId);
    }

    public static boolean hasFractureAt(Level level, CausalityFractureAttachment fractureAttachment, BlockPos originPos) {
        return fractureAttachment.causalityFractures.get(originPos) != null;
    }

    public static CompoundTag serializeNBT(CausalityFractureAttachment attachment, HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();

        ListTag causalityFracturesTag = new ListTag();
        attachment.causalityFractures.forEach((blockPos, fracture) -> causalityFracturesTag.add(CausalityFracture.serialize(fracture)));
        tag.put(CAUSALITY_FRACTURES, causalityFracturesTag);

        return tag;
    }

    public static CausalityFractureAttachment deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        Map<BlockPos, CausalityFracture> causalityFractures = new ConcurrentHashMap<>();
        ListTag causalityFracturesTag = tag.getList(CAUSALITY_FRACTURES, ListTag.TAG_COMPOUND);

        for (Tag tag1 : causalityFracturesTag) {
            CausalityFracture fracture = CausalityFracture.deserialize((CompoundTag) tag1);

            causalityFractures.put(fracture.originPos, fracture);
        }

        return new CausalityFractureAttachment(causalityFractures);
    }
}