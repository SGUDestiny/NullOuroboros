package destiny.null_ouroboros.server.fracture;

import destiny.null_ouroboros.client.network.ClientBoundTeleportMomentumPacket;
import destiny.null_ouroboros.server.attachment.CausalityFractureAttachment;
import destiny.null_ouroboros.server.event.CommonEvents;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.registry.SoundRegistry;
import destiny.null_ouroboros.server.util.MathUtil;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;

public class CausalityFracture {
    public static final int APPEAR_TICKER_START = 0;
    public static final int APPEAR_TICKER_RECESS_START = 7;
    public static final int APPEAR_TICKER_END = 20;
    public static final float APPEAR_SCALE_PEAK = 1.5f;
    public static final float APPEAR_AMPLITUDE_PEAK = 5f;

    public static final int TELEPORT_DELAY = 20;

    public static final String FRACTURE_ID = "fracture_id";
    public static final String ORIGIN_POS = "origin_pos";
    public static final String ORIGIN_LEVEL = "origin_level";
    public static final String DESTINATION_POS = "destination_pos";
    public static final String DESTINATION_LEVEL = "destination_level";
    public static final String FRACTURE_MASK = "fracture_mask";
    public static final String APPEAR_TICKER = "appear_ticker";
    public static final String FACING = "facing";
    public static final String DEPENDS_ON_DESTINATION_FRACTURE = "depends_on_destination_fracture";
    public static final String TELEPORTED_ENTITIES = "teleported_entities";
    public static final String KEY = "key";
    public static final String VALUE = "value";

    public UUID fractureId = UUID.randomUUID();
    public BlockPos originPos;
    public ResourceKey<Level> originLevel;
    public BlockPos destinationPos;
    public ResourceKey<Level> destinationLevel;
    public FractureMask fractureMask;
    public int appearTicker;
    public Direction facing;
    public boolean dependsOnDestinationFracture;
    public Map<UUID, Integer> teleportedEntities;

    //Constructor for outside creation
    public CausalityFracture(BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos, ResourceKey<Level> destinationLevel,
                             FractureMask fractureMask, Direction facing, boolean dependsOnDestinationFracture) {
        this.originPos = originPos;
        this.originLevel = originLevel;
        this.destinationPos = destinationPos;
        this.destinationLevel = destinationLevel;
        this.fractureMask = fractureMask;
        this.appearTicker = APPEAR_TICKER_START;
        this.facing = facing;
        this.dependsOnDestinationFracture = dependsOnDestinationFracture;
        this.teleportedEntities = new HashMap<>();
    }

    //Full constructor for serialization
    public CausalityFracture(UUID fractureId, BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos,
                             ResourceKey<Level> destinationLevel,FractureMask fractureMask, int appearTicker, Direction facing,
                             boolean dependsOnDestinationFracture, Map<UUID, Integer> teleportedEntities) {
        this.fractureId = fractureId;
        this.originPos = originPos;
        this.originLevel = originLevel;
        this.destinationPos = destinationPos;
        this.destinationLevel = destinationLevel;
        this.fractureMask = fractureMask;
        this.appearTicker = appearTicker;
        this.facing = facing;
        this.dependsOnDestinationFracture = dependsOnDestinationFracture;
        this.teleportedEntities = teleportedEntities;
    }

    public void tick(Level level) {
        if (!level.isClientSide()) {
            tickAppearAnimation();
            tickTeleportation(level);

            if (!dependsOnDestinationFracture) {
                fractureMask.tick();
            } else {
                ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, this.destinationLevel);

                if (destinationLevel == null) return;

                CausalityFractureAttachment destinationFractureAttachment = destinationLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
                CausalityFracture destinationFracture = destinationFractureAttachment.causalityFractures.get(destinationPos);

                if (destinationFracture == null) return;

                this.fractureMask = destinationFracture.fractureMask;
            }

            if(fractureMask.textureLocation != null)
                SkyesightPortals.sync(level.getServer(), this);
        }
    }

    public void tickTeleportation(Level level) {
        AABB teleportBox = new AABB(originPos);
        teleportBox = teleportBox.deflate(0.9).setMaxY(teleportBox.maxY + 2).setMinY(teleportBox.minY - 2);
        if (this.facing.getAxis() == Direction.Axis.X) {
            teleportBox = teleportBox.setMaxZ(teleportBox.maxZ + 2).setMinZ(teleportBox.minZ - 2);
            teleportBox = teleportBox.setMaxX(originPos.getCenter().x).setMinX(originPos.getCenter().x);
        } else if (this.facing.getAxis() == Direction.Axis.Z) {
            teleportBox = teleportBox.setMaxX(teleportBox.maxX + 2).setMinX(teleportBox.minX - 2);
            teleportBox = teleportBox.setMaxZ(originPos.getCenter().z).setMinX(originPos.getCenter().z);
        }

        List<UUID> toRemove = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : teleportedEntities.entrySet()) {
            UUID uuid = entry.getKey();
            int ticker = entry.getValue();

            if (ticker >= TELEPORT_DELAY) {
                boolean contains = false;

                for (Entity entity : level.getEntitiesOfClass(Entity.class, teleportBox)) {
                    if (entity.getUUID() == uuid) {
                        contains = true;
                        break;
                    }
                }

                if (!contains) {
                    toRemove.add(uuid);
                }
            } else {
                entry.setValue(ticker + 1);
            }
        }

        for (UUID uuid : toRemove) {
            teleportedEntities.remove(uuid);
        }

        ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, this.destinationLevel);

        if (destinationLevel == null) return;

        CausalityFractureAttachment destinationAttachment = destinationLevel.getData(AttachmentRegistry.CAUSALITY_FRACTURE);
        CausalityFracture destinationFracture = destinationAttachment.causalityFractures.get(this.destinationPos);

        if (destinationFracture == null) return;

        for (Entity entity : level.getEntitiesOfClass(Entity.class, teleportBox)) {
            if (!teleportedEntities.containsKey(entity.getUUID()) && !destinationFracture.teleportedEntities.containsKey(entity.getUUID())) {
                teleportedEntities.put(entity.getUUID(), 0);
                destinationFracture.teleportedEntities.put(entity.getUUID(), 0);

                Vec3 entrancePos = this.originPos.getCenter();
                Vec3 playerPos = entity.position();

                Vec3 offset = playerPos.subtract(entrancePos);
                Vec3 finalPos = this.destinationPos.getCenter().add(offset);

                entity.changeDimension(new DimensionTransition(destinationLevel, finalPos, entity.getDeltaMovement().reverse(),
                        entity.getYRot() + 180, entity.getXRot(), false, DimensionTransition.DO_NOTHING));

                level.playSound(null, originPos, SoundRegistry.CAUSALITY_FRACTURE_PASS.get(), SoundSource.AMBIENT, 0.4f ,1f);
                destinationLevel.playSound(null, destinationPos, SoundRegistry.CAUSALITY_FRACTURE_PASS.get(), SoundSource.AMBIENT,
                        0.4f ,1f);
            }
        }
    }

    public void tickAppearAnimation() {
        if (appearTicker > APPEAR_TICKER_RECESS_START) {
            float delta = (float) (appearTicker - APPEAR_TICKER_RECESS_START) / (APPEAR_TICKER_END - APPEAR_TICKER_RECESS_START);
            delta = MathUtil.easeOutSine(delta);
            delta = Math.clamp(delta, 0f, 1f);

            fractureMask.canvasScale = Mth.lerp(delta, APPEAR_SCALE_PEAK, 1f);
            fractureMask.volumeOffsetAmplitude = Mth.lerp(delta, APPEAR_AMPLITUDE_PEAK, 1f);
        } else if (appearTicker >= APPEAR_TICKER_START) {
            float delta = (float) appearTicker / APPEAR_TICKER_RECESS_START;
            delta = MathUtil.easeInQuad(delta);
            delta = Math.clamp(delta, 0f, 1f);

            fractureMask.canvasScale = Mth.lerp(delta, 0f, APPEAR_SCALE_PEAK);
            fractureMask.volumeOffsetAmplitude = Mth.lerp(delta, 0f, APPEAR_AMPLITUDE_PEAK);
        } else {
            fractureMask.canvasScale = 1f;
            fractureMask.volumeOffsetAmplitude = 1f;
        }

        if (appearTicker >= APPEAR_TICKER_START) {
            appearTicker++;
        }
        if (appearTicker > APPEAR_TICKER_END) {
            appearTicker = APPEAR_TICKER_START - 1;
        }
    }

	public boolean shouldRemove()
	{
		//TODO some condition to remove the skyesight portal idk
		return false;
	}

    public void onRemove(Level level) {
        ServerLevel ownLevel = ModUtil.getLevelOfKey(level, originLevel);

        if (ownLevel == null) return;

        ChunkPos ownChunk = new ChunkPos(originPos);
        CommonEvents.CHUNK_LOAD_CONTROLLER.forceChunk(ownLevel, originPos, ownChunk.x, ownChunk.z, false, true);
    }

    public static CompoundTag serialize(CausalityFracture fracture) {
        CompoundTag tag = new CompoundTag();

        tag.putUUID(FRACTURE_ID, fracture.fractureId);
        tag.putLong(ORIGIN_POS, fracture.originPos.asLong());
        tag.putString(ORIGIN_LEVEL, fracture.originLevel.location().toString());
        tag.putLong(DESTINATION_POS, fracture.destinationPos.asLong());
        tag.putString(DESTINATION_LEVEL, fracture.destinationLevel.location().toString());
        tag.put(FRACTURE_MASK, FractureMask.serialize(fracture.fractureMask));
        tag.putInt(APPEAR_TICKER, fracture.appearTicker);
        tag.putFloat(FACING, fracture.facing.toYRot());
        tag.putBoolean(DEPENDS_ON_DESTINATION_FRACTURE, fracture.dependsOnDestinationFracture);

        ListTag teleportedEntitiesList = new ListTag();
        fracture.teleportedEntities.forEach((uuid, integer) -> {
            CompoundTag entryTag = new CompoundTag();

            entryTag.putUUID(KEY, uuid);
            entryTag.putInt(VALUE, integer);

            teleportedEntitiesList.add(entryTag);
        });
        tag.put(TELEPORTED_ENTITIES, teleportedEntitiesList);

        return tag;
    }

    public static CausalityFracture deserialize(CompoundTag tag) {
        UUID fractureId = tag.getUUID(FRACTURE_ID);
        BlockPos originPos = BlockPos.of(tag.getLong(ORIGIN_POS));
        ResourceKey<Level> originLevel = ModUtil.levelKeyFromString(tag.getString(ORIGIN_LEVEL));
        BlockPos destinationPos = BlockPos.of(tag.getLong(DESTINATION_POS));
        ResourceKey<Level> destinationLevel = ModUtil.levelKeyFromString(tag.getString(DESTINATION_LEVEL));
        FractureMask fractureMask = FractureMask.deserialize(tag.getCompound(FRACTURE_MASK));
        int appearTicker = tag.getInt(APPEAR_TICKER);
        Direction facing = Direction.fromYRot(tag.getFloat(FACING));
        boolean dependsOnDestinationFracture = tag.getBoolean(DEPENDS_ON_DESTINATION_FRACTURE);

        Map<UUID, Integer> teleportedEntities = new HashMap<>();
        ListTag teleportedEntitiesTag = tag.getList(TELEPORTED_ENTITIES, ListTag.TAG_COMPOUND);
        for (int i = 0; i < teleportedEntitiesTag.size(); i++) {
            CompoundTag entryTag = teleportedEntitiesTag.getCompound(i);

            UUID key = entryTag.getUUID(KEY);
            int ticker = entryTag.getInt(VALUE);

            teleportedEntities.put(key, ticker);
        }

        return new CausalityFracture(fractureId, originPos, originLevel, destinationPos, destinationLevel, fractureMask, appearTicker, facing,
                dependsOnDestinationFracture, teleportedEntities);
    }
}
