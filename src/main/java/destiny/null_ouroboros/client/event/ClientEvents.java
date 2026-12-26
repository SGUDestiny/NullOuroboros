package destiny.null_ouroboros.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import destiny.null_ouroboros.NullOuroboros;
import destiny.null_ouroboros.client.render.dimension.VergeDimensionEffects;
import destiny.null_ouroboros.client.render.fracture.CausalityFractureHolder;
import destiny.null_ouroboros.client.render.fracture.FractureToRemove;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.fracture.CausalityFracture;
import destiny.null_ouroboros.server.fracture.FractureLocation;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.lwjgl.opengl.GL11;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static destiny.null_ouroboros.NullOuroboros.LOGGER;
import static org.lwjgl.opengl.GL32C.GL_DEPTH_CLAMP;

@EventBusSubscriber(modid = NullOuroboros.MODID, value = Dist.CLIENT)
public class ClientEvents {
    public static final int RENDERER_REMOVE_AFTER = 1;

    public static Map<FractureLocation, CausalityFractureHolder> fractureHolders = new ConcurrentHashMap<>();
    public static List<FractureToRemove> fractureHoldersToRemove = new ArrayList<>();
    public static Map<FractureLocation, CausalityFractureHolder> fractureHoldersToRender = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;

        if (level == null) return;

        RenderLevelStageEvent.Stage stage = event.getStage();
        Camera camera = event.getCamera();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        PoseStack pose = event.getPoseStack();

        if (stage.equals(RenderLevelStageEvent.Stage.AFTER_SKY)) {
            if (VergeDimensionEffects.isVergeOfReality(level)) {
                VergeDimensionEffects vergeDimensionEffects = VergeDimensionEffects.instance;

                GL11.glEnable(GL_DEPTH_CLAMP);

                if (vergeDimensionEffects != null) {
                    //vergeDimensionEffects.renderDynamicOverlay(level, partialTick, pose, camera, event.getProjectionMatrix());
                }

                GL11.glDisable(GL_DEPTH_CLAMP);
            }
        }

        if (stage.equals(RenderLevelStageEvent.Stage.AFTER_ENTITIES)) {
            CausalityFractureAttachment attachment = level.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

            for (Map.Entry<BlockPos, CausalityFracture> entry : attachment.causalityFractures.entrySet()) {
                CausalityFracture fracture = entry.getValue();
                BlockPos originPos = fracture.originPos;
                ResourceKey<Level> originLevel = fracture.originLevel;

                if (level.dimension() != originLevel) continue;
                if ((level.dimension() == fracture.originLevel && !level.isLoaded(fracture.originPos))
                        || level.dimension() == fracture.destinationLevel && !level.isLoaded(fracture.destinationPos)) continue;

                CausalityFractureHolder fractureRenderer = fractureHoldersToRender.get(new FractureLocation(originPos, originLevel));
                if (fractureRenderer != null) {
                    fractureRenderer.renderFracture(pose, camera, fracture);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        ClientLevel clientLevel = Minecraft.getInstance().level;

        if (clientLevel == null) return;

        LocalPlayer localPlayer = Minecraft.getInstance().player;

        if (localPlayer == null) return;

        Vec3 pos = localPlayer.position();
        CausalityFractureAttachment attachment = clientLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);

        //Add new holders for newly made fractures
        for (Map.Entry<BlockPos, CausalityFracture> entry : attachment.causalityFractures.entrySet()) {
            CausalityFracture fracture = entry.getValue();

            BlockPos originPos = fracture.originPos;
            ResourceKey<Level> originLevel = fracture.originLevel;

            BlockPos destinationPos = fracture.destinationPos;
            ResourceKey<Level> destinationLevel = fracture.destinationLevel;

            FractureLocation location = new FractureLocation(originPos, originLevel);

            if (!fractureHolders.containsKey(location)) {
                fractureHolders.put(new FractureLocation(originPos, originLevel), new CausalityFractureHolder(originPos, originLevel, destinationPos,
                        destinationLevel));
            }
        }

        //Sniff for holders to be removed after the fracture is gone
        for (Map.Entry<FractureLocation, CausalityFractureHolder> entry : fractureHolders.entrySet()) {
            FractureLocation location = entry.getKey();

            boolean shouldBeRemoved = !attachment.causalityFractures.containsKey(location.originPos());

            for (Map.Entry<BlockPos, CausalityFracture> entry1 : attachment.causalityFractures.entrySet()) {
                CausalityFracture fracture = entry1.getValue();

                BlockPos destinationPos = fracture.destinationPos;
                ResourceKey<Level> destinationLevel = fracture.destinationLevel;

                //TODO - This doesn't work because there is no fracture pointing back to the other one, so it stops being rendered
                if (location.originPos() == destinationPos && location.originLevel() == destinationLevel) {
                    shouldBeRemoved = false;

                    break;
                }
            }

            if (shouldBeRemoved) {
                fractureHoldersToRemove.add(new FractureToRemove(location, 0));
            }
        }

        //Create a new list of which exact holders should be rendered this tick
        fractureHoldersToRender = fractureHolders;
        for (Map.Entry<FractureLocation, CausalityFractureHolder> entry : fractureHoldersToRender.entrySet()) {
            CausalityFractureHolder fractureHolder = entry.getValue();

            FractureLocation location = entry.getKey();
            BlockPos originPos = location.originPos();
            ResourceKey<Level> originLevel = location.originLevel();

            BlockPos destinationPos = fractureHolder.originPos;
            ResourceKey<Level> destinationLevel = fractureHolder.destinationLevel;

            if ((clientLevel.dimension() == originLevel && !clientLevel.isLoaded(originPos))
                    || (clientLevel.dimension() == destinationLevel && !clientLevel.isLoaded(destinationPos))) {
                fractureHolder.onStopBeingRendered();
                fractureHoldersToRender.remove(location);
            }
        }

        List<FractureToRemove> toRemove = new ArrayList<>();

        //Remove holders to be removed, otherwise keep ticking the removal ticker
        for (FractureToRemove fractureToRemove : fractureHoldersToRemove) {
            FractureLocation location = fractureToRemove.location;
            int ticker = fractureToRemove.ticker;

            if (ticker < RENDERER_REMOVE_AFTER) {
                fractureToRemove.ticker++;
                continue;
            }

            CausalityFractureHolder fractureHolder = fractureHolders.get(location);

            if (fractureHolder != null) {
                fractureHolder.unregisterHolder();

                fractureHolders.remove(location);
            }

            toRemove.add(fractureToRemove);
        }

        //Super cringe I know
        for (FractureToRemove holderToRemove : toRemove) {
            fractureHoldersToRemove.remove(holderToRemove);
        }
    }

    @SubscribeEvent
    public static void onClientPlayerLogOut(ClientPlayerNetworkEvent.LoggingOut event) {
        //Reset the list to avoid bugs when world hopping
        fractureHolders = new HashMap<>();
        fractureHoldersToRemove = new ArrayList<>();
        fractureHoldersToRender = new ConcurrentHashMap<>();
    }
}