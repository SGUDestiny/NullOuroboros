package destiny.null_ouroboros.server.attachment;

import com.skyeshade.skyesight.api.SkyesightPortalApi;
import destiny.null_ouroboros.client.network.ClientBoundRemoveFractureHandlerPacket;
import destiny.null_ouroboros.server.event.CommonEvents;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.fracture.FractureMask;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.registry.SoundRegistry;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;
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

            if (!level.isClientSide()) {
                ChunkPos ownChunk = new ChunkPos(fracture.originPos);
                CommonEvents.CHUNK_LOAD_CONTROLLER.forceChunk((ServerLevel) level, fracture.originPos, ownChunk.x, ownChunk.z, true, true);
            }

            fracture.tick(level);
        }

        if (!level.isClientSide()) {
            level.syncData(AttachmentRegistry.CAUSALITY_FRACTURE);
        }
    }

    public static void createFracture(BlockPos originPos, Level originLevel, ResourceKey<Level> destinationLevelKey, Direction facing) {
        if (!originLevel.isClientSide()) {
            ServerLevel destinationLevel = ModUtil.getLevelOfKey(originLevel, destinationLevelKey);

            if (destinationLevel == null) return;

            ChunkPos destinationChunk = new ChunkPos(originPos);

            destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, true);
            BlockPos destinationPos = destinationLevel.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, originPos);
            destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, false);

            destinationPos = destinationPos.offset(0, 2, 0);

            CausalityFractureAttachment fractureAttachment = originLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            fractureAttachment.causalityFractures.put(originPos, new CausalityFracture(UUID.randomUUID(), originPos, originLevel.dimension(),
                    destinationPos, destinationLevel.dimension(), FractureMask.bakeFracture((ServerLevel) originLevel), false, facing,
                    false));

            CausalityFractureAttachment destinationAttachment = destinationLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

            destinationAttachment.causalityFractures.put(destinationPos, new CausalityFracture(UUID.randomUUID(), destinationPos,
                    destinationLevel.dimension(), originPos, originLevel.dimension(), fractureAttachment.causalityFractures.get(originPos).fractureMask,
                    false, facing, true));

            originLevel.playSound(null, originPos, SoundRegistry.CAUSALITY_FRACTURE_OPEN.get(), SoundSource.AMBIENT, 0.8f, 1f);
            destinationLevel.playSound(null, destinationPos, SoundRegistry.CAUSALITY_FRACTURE_OPEN.get(), SoundSource.AMBIENT, 0.8f, 1f);
        }
    }

    public static void createFractureBoth(BlockPos originPos, Level originLevel, ResourceKey<Level> destinationLevelKey, BlockPos destinationPos, Direction facing) {
        if (!originLevel.isClientSide()) {
            ServerLevel destinationLevel = ModUtil.getLevelOfKey(originLevel, destinationLevelKey);

            if (destinationLevel == null) return;

            CausalityFractureAttachment fractureAttachment = originLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            fractureAttachment.causalityFractures.put(originPos, new CausalityFracture(UUID.randomUUID(), originPos, originLevel.dimension(),
                    destinationPos, destinationLevel.dimension(), FractureMask.bakeFracture((ServerLevel) originLevel), false, facing,
                    false));

            CausalityFractureAttachment destinationAttachment = destinationLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

            destinationAttachment.causalityFractures.put(destinationPos, new CausalityFracture(UUID.randomUUID(), destinationPos,
                    destinationLevel.dimension(), originPos, originLevel.dimension(), fractureAttachment.causalityFractures.get(originPos).fractureMask,
                    false, facing, true));

            originLevel.playSound(null, originPos, SoundRegistry.CAUSALITY_FRACTURE_OPEN.get(), SoundSource.AMBIENT, 0.8f, 1f);
            destinationLevel.playSound(null, destinationPos, SoundRegistry.CAUSALITY_FRACTURE_OPEN.get(), SoundSource.AMBIENT, 0.8f, 1f);
        }
    }

    public static void createFractureImmediately(BlockPos originPos, Level originLevel, BlockPos destinationPos,
                                      Level destinationLevel, Direction facing) {
        if (!originLevel.isClientSide()) {
            CausalityFractureAttachment fractureAttachment = originLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            fractureAttachment.causalityFractures.put(originPos, new CausalityFracture(UUID.randomUUID(), originPos, originLevel.dimension(),
                    destinationPos, destinationLevel.dimension(), FractureMask.bakeFracture((ServerLevel) originLevel), true, facing,
                    false));

            CausalityFractureAttachment destinationAttachment = destinationLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

            destinationAttachment.causalityFractures.put(destinationPos, new CausalityFracture(UUID.randomUUID(), destinationPos,
                    destinationLevel.dimension(), originPos, originLevel.dimension(), fractureAttachment.causalityFractures.get(originPos).fractureMask,
                    true, facing, true));
        }
    }

    public static void removeFracture(Level level, BlockPos originPos) {
        if (!level.isClientSide()) {
            CausalityFractureAttachment fractureAttachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            CausalityFracture fracture = fractureAttachment.causalityFractures.get(originPos);

            if (fracture == null) return;

            fracture.disappearTicker = CausalityFracture.DISAPPEAR_TICKER_START;

            ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, fracture.destinationLevel);
            if (destinationLevel == null) return;

            CausalityFractureAttachment destinationAttachment = destinationLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            CausalityFracture destinationFracture = destinationAttachment.causalityFractures.get(fracture.destinationPos);

            if (destinationFracture == null) return;

            destinationFracture.disappearTicker = CausalityFracture.DISAPPEAR_TICKER_START;

            level.playSound(null, originPos, SoundRegistry.CAUSALITY_FRACTURE_CLOSE.get(), SoundSource.AMBIENT, 0.8f, 1f);
            destinationLevel.playSound(null, fracture.destinationPos, SoundRegistry.CAUSALITY_FRACTURE_CLOSE.get(), SoundSource.AMBIENT,
                    0.8f, 1f);
        }
    }

    public static void removeFractureImmediately(Level level, BlockPos originPos) {
        if (!level.isClientSide()) {
            CausalityFractureAttachment fractureAttachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            CausalityFracture fracture = fractureAttachment.causalityFractures.get(originPos);

            if (fracture == null) return;

            fracture.onRemove(level);
            fractureAttachment.causalityFractures.remove(originPos);

            ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, fracture.destinationLevel);
            if (destinationLevel == null) return;

            CausalityFractureAttachment destinationAttachment = destinationLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
            CausalityFracture destinationFracture = destinationAttachment.causalityFractures.get(fracture.destinationPos);

            if (destinationFracture == null) return;

            destinationFracture.onRemove(destinationLevel);
            destinationAttachment.causalityFractures.remove(fracture.destinationPos);

            if (level.getServer() != null) {
                SkyesightPortalApi.remove(level.getServer(), fracture.fractureId);
                SkyesightPortalApi.remove(destinationLevel.getServer(), destinationFracture.fractureId);
            }

            PacketDistributor.sendToAllPlayers(new ClientBoundRemoveFractureHandlerPacket(fracture.originPos, fracture.originLevel,
                    fracture.destinationPos, fracture.destinationLevel));
        }
    }

    public static boolean hasFractureAt(Level level, BlockPos originPos) {
        CausalityFractureAttachment attachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

        return attachment.causalityFractures.get(originPos) != null;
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