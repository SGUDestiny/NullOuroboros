package destiny.null_ouroboros.server.block.block_entity;

import destiny.null_ouroboros.server.registry.BlockEntityRegistry;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GenericFloatingBlockEntity extends BlockEntity implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public static final String ORIGINAL_BLOCK = "original_block";
    public static final String TRAILOFF_TICKER = "trailoff_ticker";
    public static final String SNAPBACK_TICKER = "snapback_ticker";
    public static final String IS_STEPPED_ON = "is_stepped_on";

    public static final float ROTATION_RATE_MIN = -1.5f;
    public static final float ROTATION_RATE_MAX = 1.5f;
    public static final int TRAILOFF_TICKER_START = 0;
    public static final int TRAILOFF_TICKER_END = 3 * 20;
    public static final int SNAPBACK_TICKER_START = 0;
    public static final int SNAPBACK_TICKER_END = 1 * 20;
    public static final int SNAPBACK_BOUNCE_DURATION = 8;

    public BlockState originalBlock;
    public float xRotationRate = 0;
    public float yRotationRate = 0;
    public float xRot = 0;
    public float yRot = 0;
    public float oldXRot = 0;
    public float oldYRot = 0;
    public int trailOffTicker = -1;
    public int snapbackTicker = -1;
    public float snapbackXRot = 0;
    public float snapbackYRot = 0;
    public float snapbackDesiredXRot = 0;
    public float snapbackDesiredYRot = 0;
    public boolean isSteppedOn = false;
    public float yBounce = 0;
    public float oldYBounce = 0;

    public GenericFloatingBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityRegistry.GENERIC_FLOATING_BLOCK_ENTITY.get(), pos, blockState);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GenericFloatingBlockEntity floater) {
        if (floater.xRotationRate == 0) {
            floater.xRotationRate = MathUtil.getBoundRandomFloatStatic(level, ROTATION_RATE_MIN, ROTATION_RATE_MAX);
            floater.yRotationRate = MathUtil.getBoundRandomFloatStatic(level, ROTATION_RATE_MIN, ROTATION_RATE_MAX);
        }

        AABB stepBox = new AABB(pos).move(0f, 0.1f, 0f);
        floater.isSteppedOn = !level.getEntitiesOfClass(Entity.class, stepBox).isEmpty();

        if (floater.isSteppedOn) {
            if (floater.trailOffTicker >= TRAILOFF_TICKER_START) {
                floater.trailOffTicker = TRAILOFF_TICKER_START - 1;
            }
            if (floater.snapbackTicker < SNAPBACK_TICKER_START) {
                floater.snapbackTicker = SNAPBACK_TICKER_START;
                floater.snapbackXRot = floater.xRot;
                floater.snapbackYRot = floater.yRot;
                floater.snapbackDesiredXRot = floater.xRot - Mth.wrapDegrees(floater.xRot);
                floater.snapbackDesiredYRot = floater.yRot - Mth.wrapDegrees(floater.yRot);
            }
        } else {
            if (floater.trailOffTicker < TRAILOFF_TICKER_START) {
                floater.trailOffTicker = TRAILOFF_TICKER_START;
            }
            if (floater.snapbackTicker >= SNAPBACK_TICKER_START) {
                floater.snapbackTicker = SNAPBACK_TICKER_START - 1;
            }
        }

        floater.oldXRot = floater.xRot;
        floater.oldYRot = floater.yRot;
        if (floater.xRot <= 0 && floater.oldXRot == 360) {
            floater.oldXRot = -1;
        }
        if (floater.xRot == 360 && floater.oldXRot == 0) {
            floater.oldXRot = 1;
        }
        if (floater.yRot == 0 && floater.oldYRot == 360) {
            floater.oldYRot = -1;
        }
        if (floater.yRot == 360 && floater.oldYRot == 0) {
            floater.oldYRot = 1;
        }

        if (floater.snapbackTicker < SNAPBACK_TICKER_START) {
            float delta = (float) floater.trailOffTicker / TRAILOFF_TICKER_END;
            float easeDelta = floater.easeInOutSine(delta);

            floater.xRot = floater.xRot + Mth.lerp(easeDelta, 0, floater.xRotationRate);
            floater.yRot = floater.yRot + Mth.lerp(easeDelta, 0, floater.yRotationRate);
        } else {
            float delta = (float) floater.snapbackTicker / SNAPBACK_TICKER_END;
            float easeDelta = floater.easeInOutSine(delta);

            floater.xRot = Mth.lerp(easeDelta, floater.snapbackXRot, floater.snapbackDesiredXRot);
            floater.yRot = Mth.lerp(easeDelta, floater.snapbackYRot, floater.snapbackDesiredYRot);
        }

        floater.oldYBounce = floater.yBounce;

        if (floater.snapbackTicker > SNAPBACK_TICKER_START && floater.snapbackTicker < SNAPBACK_BOUNCE_DURATION) {
            int halfDuration = SNAPBACK_BOUNCE_DURATION / 2;

            if (floater.snapbackTicker > halfDuration) {
                float delta = (float) (floater.snapbackTicker - halfDuration) / halfDuration;
                float easeDelta = floater.easeInOutSine(delta);

                floater.yBounce = Mth.lerp(easeDelta, -0.2f, 0f);
            } else {
                float delta = (float) floater.snapbackTicker / halfDuration;
                float easeDelta = floater.easeInOutSine(delta);

                floater.yBounce = Mth.lerp(easeDelta, 0f, -0.2f);
            }
        } else if (floater.yBounce != 0) {
            floater.yBounce = 0;
        }

        if (floater.trailOffTicker >= TRAILOFF_TICKER_START && floater.trailOffTicker < TRAILOFF_TICKER_END) {
            floater.trailOffTicker++;
        }
        if (floater.snapbackTicker >= SNAPBACK_TICKER_START && floater.snapbackTicker < SNAPBACK_TICKER_END) {
            floater.snapbackTicker++;
        }

        floater.markUpdated();
    }

    public float easeInOutSine(float delta) {
        return (float) (-(Math.cos(Math.PI * delta) - 1) / 2);
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);

        if (originalBlock != null) {
            tag.put(ORIGINAL_BLOCK, NbtUtils.writeBlockState(originalBlock));
        }

        tag.putInt(TRAILOFF_TICKER, trailOffTicker);
        tag.putInt(SNAPBACK_TICKER, snapbackTicker);
        tag.putBoolean(IS_STEPPED_ON, isSteppedOn);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);

        if (tag.get(ORIGINAL_BLOCK) != null) {
            originalBlock = NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), tag.getCompound(ORIGINAL_BLOCK));
        }

        trailOffTicker = tag.getInt(TRAILOFF_TICKER);
        snapbackTicker = tag.getInt(SNAPBACK_TICKER);
        isSteppedOn = tag.getBoolean(IS_STEPPED_ON);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public void markUpdated() {
        super.setChanged();
        if (level != null)
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        //No thoughts, head empty
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
