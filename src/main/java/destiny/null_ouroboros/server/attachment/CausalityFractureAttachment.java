package destiny.null_ouroboros.server.attachment;

import com.skyeshade.skyesight.api.SkyesightPortalApi;
import destiny.null_ouroboros.client.event.CausalityFractureRenderer;
import destiny.null_ouroboros.client.event.ClientEvents;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.fracture.FractureMask;
import destiny.null_ouroboros.server.network.ServerboundMaskRLPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;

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
        }
    }

    public static void createFracture(Level level, CausalityFractureAttachment fractureAttachment, BlockPos originPos, Direction facing) {
        if (level.isClientSide()) {
            CausalityFractureRenderer fractureRenderer = new CausalityFractureRenderer();
            ClientEvents.fractureRenderers.put(originPos, fractureRenderer);

            LOGGER.info("Putting a new fracture renderer: {}, {}", originPos, fractureRenderer);
            LOGGER.info("Fracture renderers: {}", ClientEvents.fractureRenderers);
        } else {
            fractureAttachment.causalityFractures.put(originPos, new CausalityFracture(originPos, FractureMask.bakeFracture((ServerLevel) level), facing));
        }
    }

    public static void removeFracture(Level level, CausalityFractureAttachment fractureAttachment, BlockPos originPos) {
        CausalityFracture fracture = fractureAttachment.causalityFractures.get(originPos);

        if (fracture == null) return;

        fractureAttachment.causalityFractures.remove(originPos);
        if (level.isClientSide()) {
            CausalityFractureRenderer fractureRenderer = ClientEvents.fractureRenderers.get(originPos);

            if (fractureRenderer != null) {
                fractureRenderer.unregisterMask();
                LOGGER.info("Removing fracture renderer: {}", originPos);

                ClientEvents.fractureRenderers.remove(originPos);
            } else {
                LOGGER.info("Fracture renderer {} not present!!!", originPos);
            }
        }

        if(!level.isClientSide() && level.getServer() != null)
            SkyesightPortalApi.remove(level.getServer(), fracture.fractureId);
    }

    public static boolean hasFractureAt(Level level, CausalityFractureAttachment fractureAttachment, BlockPos originPos) {
        if (level.isClientSide()) {
            return ClientEvents.fractureRenderers.get(originPos) != null;
        } else {
            return fractureAttachment.causalityFractures.get(originPos) != null;
        }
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