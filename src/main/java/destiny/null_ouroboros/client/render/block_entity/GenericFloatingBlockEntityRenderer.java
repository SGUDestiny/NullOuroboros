package destiny.null_ouroboros.client.render.block_entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.server.block.block_entity.GenericFloatingBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class GenericFloatingBlockEntityRenderer extends GeoBlockRenderer<GenericFloatingBlockEntity> {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "textures/block/generic_floating_block.png");

    public GenericFloatingBlockEntityRenderer() {
        super(new DefaultedBlockGeoModel<>(ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "generic_floating_block")));
    }

    @Override
    public void actuallyRender(PoseStack poseStack, GenericFloatingBlockEntity animatable, BakedGeoModel model, @Nullable RenderType renderType,
                               MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight,
                               int packedOverlay, int colour) {
        if (buffer == null) return;

        Level level = animatable.getLevel();

        if (level == null) {
            return;
        }

        BlockState originalBlock = animatable.originalBlock;

        if (originalBlock == null) {
            super.actuallyRender(poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
            return;
        }

        BakedModel blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(originalBlock);
        ModelData modelData = level.getModelData(animatable.getBlockPos());

        RenderType renderType1 = RenderType.translucent();

        float lerpedXRot = Mth.lerp(partialTick, animatable.oldXRot, animatable.xRot);
        float lerpedYRot = Mth.lerp(partialTick, animatable.oldYRot, animatable.yRot);

        poseStack.pushPose();

        poseStack.translate(0, Mth.lerp(partialTick, animatable.oldYBounce, animatable.yBounce), 0f);

        poseStack.translate(-0.5f, 0f, -0.5f);

        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(Axis.XP.rotationDegrees(lerpedXRot));
        poseStack.mulPose(Axis.YP.rotationDegrees(lerpedYRot));
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        Minecraft.getInstance().getBlockRenderer().getModelRenderer().tesselateWithAO(level, blockModel, originalBlock, animatable.getBlockPos(),
                poseStack, bufferSource.getBuffer(renderType1), false, level.getRandom(), 123, packedOverlay, modelData, renderType1);

        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(GenericFloatingBlockEntity animatable) {
        return TEXTURE;
    }

/*    @Override
    public @Nullable RenderType getRenderType(GenericFloatingBlockEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource,
                                              float partialTick) {
        ResourceLocation blockTexture = getTextureLocationFromBlockState(animatable);

        return RenderType.entityTranslucentCull(blockTexture == null ? TEXTURE : blockTexture);
    }

    public ResourceLocation getTextureLocationFromBlockState(GenericFloatingBlockEntity animatable) {
        Level level = animatable.getLevel();

        if (level == null) {
            return null;
        }

        BlockState originalBlock = animatable.originalBlock;

        if (originalBlock == null) {
            return null;
        }

        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(originalBlock);
        ModelData modelData = level.getModelData(animatable.getBlockPos());
        TextureAtlasSprite sprite = model.getParticleIcon(modelData);

        ResourceLocation texture = sprite.contents().name();

        return ResourceLocation.fromNamespaceAndPath(texture.getNamespace(), "textures/" + texture.getPath() + ".png");
    }*/
}
