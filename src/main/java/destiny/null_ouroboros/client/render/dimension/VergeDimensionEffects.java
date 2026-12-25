package destiny.null_ouroboros.client.render.dimension;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import destiny.null_ouroboros.NullOuroboros;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public class VergeDimensionEffects extends DimensionSpecialEffects {
    public static final ResourceKey<Level> VERGE_DIMENSION = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "verge_of_reality"));

    public static final ResourceLocation VERGE_OF_REALITY_DIMENSION_EFFECTS = ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "verge_of_reality");
    public static VergeDimensionEffects instance;

    private final ResourceLocation fractureTexture = ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID,
            "textures/environment/genesis_fracture.png");
    private final ResourceLocation fractureMiddleTexture = ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID,
            "textures/environment/genesis_fracture_middle.png");

    private static final int SKY_RADIUS = 256;
    private static final int SKY_CELLS = 64;
    private static final int HALO_RADIUS = (int) (SKY_RADIUS / 2.2f);
    private static final int FRACTURE_DISTANCE = (int) (SKY_RADIUS / 2f);
    private static final int FRACTURE_SIZE = 100;
    private static final Vec3 FRACTURE_DIRECTION = new Vec3(0.8, 0.7, 1);

    private VertexBuffer skySphere = new VertexBuffer(VertexBuffer.Usage.STATIC);
    private VertexBuffer horizonHalo = new VertexBuffer(VertexBuffer.Usage.STATIC);
    private VertexBuffer fracture = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);

    public VergeDimensionEffects() {
        super(Float.NaN, false, SkyType.NONE, false, false);
        this.skySphere = createSkySphere(SKY_RADIUS, SKY_CELLS, SKY_CELLS);
        this.horizonHalo = createHorizonHalo(HALO_RADIUS, SKY_CELLS);

        instance = this;
    }

    private VertexBuffer createSkySphere(float radius, int horizontalCells, int verticalCells) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        for (int verticalCell = 0; verticalCell < verticalCells; verticalCell++) {
            float currentVerticalAngle = (float) (Math.PI * verticalCell / verticalCells);
            float nextVerticalAngle = (float) (Math.PI * (verticalCell + 1) / verticalCells);

            for (int horizontalCell = 0; horizontalCell < horizontalCells; horizontalCell++) {
                float currentHorizontalAngle = (float) (2 * Math.PI * horizontalCell / horizontalCells);
                float nextHorizontalAngle = (float) (2 * Math.PI * (horizontalCell + 1) / horizontalCells);

                buffer.addVertex(radius * Mth.sin(currentVerticalAngle) * Mth.cos(currentHorizontalAngle),
                                radius * Mth.cos(currentVerticalAngle),
                                (float) (radius * Mth.sin(currentVerticalAngle) * Math.sin(currentHorizontalAngle)))
                        .setColor(255, 0, 0, 255);

                buffer.addVertex(radius * Mth.sin(currentVerticalAngle) * Mth.cos(nextHorizontalAngle),
                                radius * Mth.cos(currentVerticalAngle),
                                (float) (radius * Mth.sin(currentVerticalAngle) * Math.sin(nextHorizontalAngle)))
                        .setColor(255, 0, 0, 255);

                buffer.addVertex(radius * Mth.sin(nextVerticalAngle) * Mth.cos(nextHorizontalAngle),
                                radius * Mth.cos(nextVerticalAngle),
                                (float) (radius * Mth.sin(nextVerticalAngle) * Math.sin(nextHorizontalAngle)))
                        .setColor(255, 0, 0, 255);

                buffer.addVertex(radius * Mth.sin(nextVerticalAngle) * Mth.cos(currentHorizontalAngle),
                                radius * Mth.cos(nextVerticalAngle),
                                (float) (radius * Mth.sin(nextVerticalAngle) * Math.sin(currentHorizontalAngle)))
                        .setColor(255, 0, 0, 255);
            }
        }

        MeshData meshData = buffer.buildOrThrow();
        VertexBuffer vertexBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);

        vertexBuffer.bind();
        vertexBuffer.upload(meshData);
        VertexBuffer.unbind();

        return vertexBuffer;
    }

    private VertexBuffer createHorizonHalo(float radius, int segments) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        for (int horizontalCell = 0; horizontalCell < segments; horizontalCell++) {
            float currentHorizontalAngle = (float) (2 * Math.PI * horizontalCell / segments);
            float nextHorizontalAngle = (float) (2 * Math.PI * (horizontalCell + 1) / segments);

            float x1 = Mth.cos(currentHorizontalAngle) * radius;
            float z1 = Mth.sin(currentHorizontalAngle) * radius;
            float x2 = Mth.cos(nextHorizontalAngle) * radius;
            float z2 = Mth.sin(nextHorizontalAngle) * radius;

            buffer.addVertex(x1, radius / 4, z1).setColor(0, 255, 0, 255);
            buffer.addVertex(x2, radius / 4, z2).setColor(0, 255, 0, 255);

            buffer.addVertex(x2, 0, z2).setColor(0, 255, 0, 255);
            buffer.addVertex(x1, 0, z1).setColor(0, 255, 0, 255);

            //buffer.addVertex(x1, -radius / 4, z1).setColor(0, 0, 0, 255);
            //buffer.addVertex(x2, -radius / 4, z2).setColor(0, 0, 0, 255);
        }

        MeshData meshData = buffer.buildOrThrow();
        VertexBuffer vertexBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);

        vertexBuffer.bind();
        vertexBuffer.upload(meshData);
        VertexBuffer.unbind();

        return vertexBuffer;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelViewMatrix, Camera camera, Matrix4f projectionMatrix,
                             boolean isFoggy, Runnable setupFog) {
        setupFog.run();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        RenderSystem.depthFunc(GL11.GL_ALWAYS);

        RenderSystem.setShaderColor(1, 1, 1, 1);

        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        RenderSystem.setShaderFogStart(1000000);
        RenderSystem.setShaderFogEnd(1000000);

        this.skySphere.bind();
        this.skySphere.drawWithShader(modelViewMatrix, projectionMatrix, RenderSystem.getShader());
        VertexBuffer.unbind();

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        addTexturedSpriteQuad(builder, FRACTURE_DIRECTION, FRACTURE_DISTANCE, FRACTURE_SIZE, 0, 1f, 1f, 1f, 1f);
        MeshData meshData = builder.buildOrThrow();

        fracture.bind();
        fracture.upload(meshData);
        fracture.drawWithShader(modelViewMatrix, projectionMatrix, RenderSystem.getShader());
        VertexBuffer.unbind();

        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderFogStart(0);
        RenderSystem.setShaderFogEnd(1);
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();

        return true;
    }

    public void renderDynamicOverlay(ClientLevel level, float partialTick, PoseStack pose, Camera camera, Matrix4f projectionMatrix) {
        pose.pushPose();

        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, fractureTexture);

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        addTexturedSpriteQuad(builder, FRACTURE_DIRECTION, FRACTURE_DISTANCE, FRACTURE_SIZE, 0, 1f, 1f, 1f, 1f);
        MeshData meshData = builder.buildOrThrow();

        fracture.bind();
        fracture.upload(meshData);
        fracture.drawWithShader(pose.last().pose(), projectionMatrix, RenderSystem.getShader());
        VertexBuffer.unbind();

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();

        pose.popPose();
    }

    private void addTexturedSpriteQuad(BufferBuilder builder, Vec3 direction, float distance, float size, float rotation, float r, float g, float b, float a) {
        Basis basis = getBasis(direction, rotation);
        Vec3 center = direction.scale(distance);
        Vec3 right = basis.right.scale(size);
        Vec3 up = basis.up.scale(size);
        Vec3 topLeft = center.subtract(right).add(up);
        Vec3 bottomLeft = center.subtract(right).subtract(up);
        Vec3 bottomRight = center.add(right).subtract(up);
        Vec3 topRight = center.add(right).add(up);

        builder.addVertex((float) topLeft.x, (float) topLeft.y, (float) topLeft.z).setColor(r, g, b, a).setUv(0, 0);
        builder.addVertex((float) bottomLeft.x, (float) bottomLeft.y, (float) bottomLeft.z).setColor(r, g, b, a).setUv(0, 1);
        builder.addVertex((float) bottomRight.x, (float) bottomRight.y, (float) bottomRight.z).setColor(r, g, b, a).setUv(1, 1);
        builder.addVertex((float) topRight.x, (float) topRight.y, (float) topRight.z).setColor(r, g, b, a).setUv(1, 0);
    }

    private Basis getBasis(Vec3 direction, float rotation) {
        Vec3 norm = direction.normalize();
        Vec3 ref = Math.abs(norm.y) > 0.98 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = ref.cross(norm).normalize();
        Vec3 up = norm.cross(right).normalize();

        if (rotation != 0) {
            double cos = Math.cos(rotation);
            double sin = Math.sin(rotation);
            Vec3 rotRight = right.scale(cos).add(up.scale(sin));
            Vec3 rotUp = up.scale(cos).subtract(right.scale(sin));
            return new Basis(rotRight, rotUp);
        }

        return new Basis(right, up);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return fogColor;
    }

    @Override
    public boolean isFoggyAt(int i, int i1) {
        return false;
    }

    @Override
    public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, double camX, double camY, double camZ,
                                Matrix4f modelViewMatrix, Matrix4f projectionMatrix) {
        return true;
    }

    @Override
    public boolean renderSnowAndRain(ClientLevel level, int ticks, float partialTick, LightTexture lightTexture, double camX, double camY, double camZ) {
        return true;
    }

    @Override
    public @Nullable float[] getSunriseColor(float timeOfDay, float partialTicks) {
        return super.getSunriseColor(timeOfDay, partialTicks);
    }

    @Override
    public boolean tickRain(ClientLevel level, int ticks, Camera camera) {
        return false;
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partialTicks, float skyDarken, float blockLightRedFlicker, float skyLight, int pixelX, int pixelY, Vector3f colors) {
        super.adjustLightmapColors(level, partialTicks, skyDarken, blockLightRedFlicker, skyLight, pixelX, pixelY, colors);
    }

    public static boolean isVergeOfReality(Level level) {
        return level.dimension().location().getPath().contains("verge_of_reality");
    }

    private record Basis(Vec3 right, Vec3 up) {}
}
