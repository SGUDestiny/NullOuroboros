package destiny.null_ouroboros.server.fracture;

import com.mojang.blaze3d.platform.NativeImage;
import destiny.null_ouroboros.server.registry.AttachmentRegistry;
import destiny.null_ouroboros.server.util.MathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class CausalityFracture {
    public static final int APPEAR_TICKER_START = 0;
    public static final int APPEAR_TICKER_RECESS_START = 7;
    public static final int APPEAR_TICKER_END = 20;
    public static final float APPEAR_SCALE_PEAK = 1.5f;
    public static final float APPEAR_AMPLITUDE_PEAK = 5f;

    public static final String ORIGIN_POS = "origin_pos";
    public static final String FRACTURE_MASK = "fracture_mask";
    public static final String APPEAR_TICKER = "appear_ticker";
    public static final String FACING = "facing";

    public BlockPos originPos;
    public FractureMask fractureMask;
    public int appearTicker;
    public Direction facing;

    public CausalityFracture(BlockPos originPos, FractureMask fractureMask, Direction facing) {
        this.originPos = originPos;
        this.fractureMask = fractureMask;
        this.appearTicker = APPEAR_TICKER_START;
        this.facing = facing;
    }

    public CausalityFracture(BlockPos originPos, FractureMask fractureMask, int appearTicker, Direction facing) {
        this.originPos = originPos;
        this.fractureMask = fractureMask;
        this.appearTicker = appearTicker;
        this.facing = facing;
    }

    public void tick(Level level) {
        if (!level.isClientSide()) {
            fractureMask.tick();
            tickAppearAnimation();

            level.syncData(AttachmentRegistry.CAUSALITY_FRACTURE);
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

    public void unregisterMask() {
        NativeImage image = fractureMask.nativeImage;
        DynamicTexture texture = fractureMask.dynamicTexture;
        ResourceLocation location = fractureMask.textureLocation;

        if (image != null) {
            image.close();
        }
        if (texture != null) {
            texture.close();
        }
        if (location != null) {
            Minecraft.getInstance().getTextureManager().release(location);
        }
    }

    public static CompoundTag serialize(CausalityFracture fracture) {
        CompoundTag tag = new CompoundTag();

        tag.putLong(ORIGIN_POS, fracture.originPos.asLong());
        tag.put(FRACTURE_MASK, FractureMask.serialize(fracture.fractureMask));
        tag.putInt(APPEAR_TICKER, fracture.appearTicker);
        tag.putFloat(FACING, fracture.facing.toYRot());

        return tag;
    }

    public static CausalityFracture deserialize(CompoundTag tag) {
        BlockPos originPos = BlockPos.of(tag.getLong(ORIGIN_POS));
        FractureMask fractureMask = FractureMask.deserialize(tag.getCompound(FRACTURE_MASK));
        int appearTicker = tag.getInt(APPEAR_TICKER);
        Direction facing = Direction.fromYRot(tag.getFloat(FACING));

        return new CausalityFracture(originPos, fractureMask, appearTicker, facing);
    }
}
