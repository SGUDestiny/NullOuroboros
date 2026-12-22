package destiny.null_ouroboros.client.render.block_entity;

import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.block.block_entity.EntropicCascadeFacilitatorBlockEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class EntropicCascadeFacilitatorBlockEntityRenderer extends GeoBlockRenderer<EntropicCascadeFacilitatorBlockEntity> {
    public EntropicCascadeFacilitatorBlockEntityRenderer() {
        super(new DefaultedBlockGeoModel<>(ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "entropic_cascade_facilitator")));
    }

    @Override
    public AABB getRenderBoundingBox(EntropicCascadeFacilitatorBlockEntity blockEntity) {
        return super.getRenderBoundingBox(blockEntity).inflate(7);
    }
}
