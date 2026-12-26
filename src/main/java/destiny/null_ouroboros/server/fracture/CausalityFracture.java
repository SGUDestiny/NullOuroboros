package destiny.null_ouroboros.server.fracture;

import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.util.MathUtil;
import destiny.null_ouroboros.server.util.ModUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.UUID;

public class CausalityFracture {
    public static final int APPEAR_TICKER_START = 0;
    public static final int APPEAR_TICKER_RECESS_START = 7;
    public static final int APPEAR_TICKER_END = 20;
    public static final float APPEAR_SCALE_PEAK = 1.5f;
    public static final float APPEAR_AMPLITUDE_PEAK = 5f;

    public static final String FRACTURE_ID = "fracture_id";
    public static final String ORIGIN_POS = "origin_pos";
    public static final String ORIGIN_LEVEL = "origin_level";
    public static final String DESTINATION_POS = "destination_pos";
    public static final String DESTINATION_LEVEL = "destination_level";
    public static final String FRACTURE_MASK = "fracture_mask";
    public static final String APPEAR_TICKER = "appear_ticker";
    public static final String FACING = "facing";

    public UUID fractureId = UUID.randomUUID();
    public BlockPos originPos;
    public ResourceKey<Level> originLevel;
    public BlockPos destinationPos;
    public ResourceKey<Level> destinationLevel;
    public FractureMask fractureMask;
    public int appearTicker;
    public Direction facing;

    public CausalityFracture(BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos, ResourceKey<Level> destinationLevel,
                             FractureMask fractureMask, Direction facing) {
        this.originPos = originPos;
        this.originLevel = originLevel;
        this.destinationPos = destinationPos;
        this.destinationLevel = destinationLevel;
        this.fractureMask = fractureMask;
        this.appearTicker = APPEAR_TICKER_START;
        this.facing = facing;
    }

    public CausalityFracture(UUID fractureId, BlockPos originPos, ResourceKey<Level> originLevel, BlockPos destinationPos,
                             ResourceKey<Level> destinationLevel,FractureMask fractureMask, int appearTicker, Direction facing) {
        this.fractureId = fractureId;
        this.originPos = originPos;
        this.originLevel = originLevel;
        this.destinationPos = destinationPos;
        this.destinationLevel = destinationLevel;
        this.fractureMask = fractureMask;
        this.appearTicker = appearTicker;
        this.facing = facing;
    }

    public void tick(Level level) {
        if (!level.isClientSide()) {
            fractureMask.tick();
            tickAppearAnimation();

            if(fractureMask.textureLocation != null)
                SkyesightPortals.sync(level.getServer(), this);
        } else {
            ServerLevel ownLevel = ModUtil.getLevelOfKey(level, originLevel);

            if (ownLevel == null) return;

            ChunkPos ownChunk = new ChunkPos(originPos);
            if (!ownLevel.getForcedChunks().contains(ownChunk.toLong())) {
                ownLevel.setChunkForced(ownChunk.x, ownChunk.z, true);
            }

            ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, this.destinationLevel);

            if (destinationLevel == null) return;

            ChunkPos destinationChunk = new ChunkPos(destinationPos);
            if (!destinationLevel.getForcedChunks().contains(destinationChunk.toLong())) {
                destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, true);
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
        ownLevel.setChunkForced(ownChunk.x, ownChunk.z, false);

        ServerLevel destinationLevel = ModUtil.getLevelOfKey(level, this.destinationLevel);

        if (destinationLevel == null) return;

        ChunkPos destinationChunk = new ChunkPos(destinationPos);
        destinationLevel.setChunkForced(destinationChunk.x, destinationChunk.z, false);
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

        return tag;
    }

    public static CausalityFracture deserialize(CompoundTag tag) {
        UUID fractureId = tag.getUUID(FRACTURE_ID);
        BlockPos originPos = BlockPos.of(tag.getLong(ORIGIN_POS));
        ResourceKey<Level> originLevel = ModUtil.levelKeyFromString(tag.getString(ORIGIN_LEVEL));
        BlockPos destinationPos = BlockPos.of(tag.getLong(ORIGIN_POS));
        ResourceKey<Level> destinationLevel = ModUtil.levelKeyFromString(tag.getString(ORIGIN_LEVEL));
        FractureMask fractureMask = FractureMask.deserialize(tag.getCompound(FRACTURE_MASK));
        int appearTicker = tag.getInt(APPEAR_TICKER);
        Direction facing = Direction.fromYRot(tag.getFloat(FACING));

        return new CausalityFracture(fractureId, originPos, originLevel, destinationPos, destinationLevel, fractureMask, appearTicker, facing);
    }
}
