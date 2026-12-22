package destiny.null_ouroboros.server.registry;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

public class AttachmentRegistry {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NullOuroboros.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CausalityFractureAttachment>> CAUSALITY_FRACTURE =
            ATTACHMENT_TYPES.register("causality_fracture",
                    () -> AttachmentType.builder(CausalityFractureAttachment::new)
                            .serialize(new IAttachmentSerializer<CompoundTag, CausalityFractureAttachment>() {
                                @Override
                                public CausalityFractureAttachment read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                                    CausalityFractureAttachment causalityFracture = new CausalityFractureAttachment();
                                    causalityFracture.deserializeNBT(provider, tag);

                                    return causalityFracture;
                                }

                                @Override
                                public @Nullable CompoundTag write(CausalityFractureAttachment attachment, HolderLookup.Provider provider) {
                                    return attachment.serializeNBT(provider);
                                }
                            })
                            .sync(CausalityFractureAttachment.STREAM_CODEC)
                            .build()
            );
}
