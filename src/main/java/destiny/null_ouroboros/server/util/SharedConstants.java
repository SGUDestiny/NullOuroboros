package destiny.null_ouroboros.server.util;

import com.mojang.datafixers.util.Function10;
import com.mojang.datafixers.util.Function12;
import destiny.null_ouroboros.NullOuroboros;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

public class SharedConstants {
    public static final ResourceKey<Level> VERGE_DIMENSION = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath(NullOuroboros.MODID, "verge_of_reality"));

    public static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> StreamCodec<B, C> composite10(final StreamCodec<? super B, T1> codec1,
                                                                                                          final Function<C, T1> getter1,
                                                                                                          final StreamCodec<? super B, T2> codec2,
                                                                                                          final Function<C, T2> getter2,
                                                                                                          final StreamCodec<? super B, T3> codec3,
                                                                                                          final Function<C, T3> getter3,
                                                                                                          final StreamCodec<? super B, T4> codec4,
                                                                                                          final Function<C, T4> getter4,
                                                                                                          final StreamCodec<? super B, T5> codec5,
                                                                                                          final Function<C, T5> getter5,
                                                                                                          final StreamCodec<? super B, T6> codec6,
                                                                                                          final Function<C, T6> getter6,
                                                                                                          final StreamCodec<? super B, T7> codec7,
                                                                                                          final Function<C, T7> getter7,
                                                                                                          final StreamCodec<? super B, T8> codec8,
                                                                                                          final Function<C, T8> getter8,
                                                                                                          final StreamCodec<? super B, T9> codec9,
                                                                                                          final Function<C, T9> getter9,
                                                                                                          final StreamCodec<? super B, T10> codec10,
                                                                                                          final Function<C, T10> getter10,
                                                                                                          final Function10<T1, T2, T3, T4, T5, T6, T7, T8,
                                                                                                                                                                                                                            T9, T10, C> factory) {
        return new StreamCodec<>() {
            public @NotNull C decode(@NotNull B decoderB) {
                T1 t1 = codec1.decode(decoderB);
                T2 t2 = codec2.decode(decoderB);
                T3 t3 = codec3.decode(decoderB);
                T4 t4 = codec4.decode(decoderB);
                T5 t5 = codec5.decode(decoderB);
                T6 t6 = codec6.decode(decoderB);
                T7 t7 = codec7.decode(decoderB);
                T8 t8 = codec8.decode(decoderB);
                T9 t9 = codec9.decode(decoderB);
                T10 t10 = codec10.decode(decoderB);

                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10);
            }

            public void encode(@NotNull B encodeB, @NotNull C encoderC) {
                codec1.encode(encodeB, getter1.apply(encoderC));
                codec2.encode(encodeB, getter2.apply(encoderC));
                codec3.encode(encodeB, getter3.apply(encoderC));
                codec4.encode(encodeB, getter4.apply(encoderC));
                codec5.encode(encodeB, getter5.apply(encoderC));
                codec6.encode(encodeB, getter6.apply(encoderC));
                codec7.encode(encodeB, getter7.apply(encoderC));
                codec8.encode(encodeB, getter8.apply(encoderC));
                codec9.encode(encodeB, getter9.apply(encoderC));
                codec10.encode(encodeB, getter10.apply(encoderC));
            }
        };
    }

    public static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, T11, T12> StreamCodec<B, C> composite12(final StreamCodec<? super B, T1> codec1,
                                                                                                        final Function<C, T1> getter1,
                                                                                                        final StreamCodec<? super B, T2> codec2,
                                                                                                        final Function<C, T2> getter2,
                                                                                                        final StreamCodec<? super B, T3> codec3,
                                                                                                        final Function<C, T3> getter3,
                                                                                                        final StreamCodec<? super B, T4> codec4,
                                                                                                        final Function<C, T4> getter4,
                                                                                                        final StreamCodec<? super B, T5> codec5,
                                                                                                        final Function<C, T5> getter5,
                                                                                                        final StreamCodec<? super B, T6> codec6,
                                                                                                        final Function<C, T6> getter6,
                                                                                                        final StreamCodec<? super B, T7> codec7,
                                                                                                        final Function<C, T7> getter7,
                                                                                                        final StreamCodec<? super B, T8> codec8,
                                                                                                        final Function<C, T8> getter8,
                                                                                                        final StreamCodec<? super B, T9> codec9,
                                                                                                        final Function<C, T9> getter9,
                                                                                                        final StreamCodec<? super B, T10> codec10,
                                                                                                        final Function<C, T10> getter10,
                                                                                                        final StreamCodec<? super B, T11> codec11,
                                                                                                        final Function<C, T11> getter11,
                                                                                                        final StreamCodec<? super B, T12> codec12,
                                                                                                        final Function<C, T12> getter12,
                                                                                                        final Function12<T1, T2, T3, T4, T5, T6, T7, T8,
                                                                                                                T9, T10, T11, T12, C> factory) {
        return new StreamCodec<>() {
            public @NotNull C decode(@NotNull B decoderB) {
                T1 t1 = codec1.decode(decoderB);
                T2 t2 = codec2.decode(decoderB);
                T3 t3 = codec3.decode(decoderB);
                T4 t4 = codec4.decode(decoderB);
                T5 t5 = codec5.decode(decoderB);
                T6 t6 = codec6.decode(decoderB);
                T7 t7 = codec7.decode(decoderB);
                T8 t8 = codec8.decode(decoderB);
                T9 t9 = codec9.decode(decoderB);
                T10 t10 = codec10.decode(decoderB);
                T11 t11 = codec11.decode(decoderB);
                T12 t12 = codec12.decode(decoderB);

                return factory.apply(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12);
            }

            public void encode(@NotNull B encodeB, @NotNull C encoderC) {
                codec1.encode(encodeB, getter1.apply(encoderC));
                codec2.encode(encodeB, getter2.apply(encoderC));
                codec3.encode(encodeB, getter3.apply(encoderC));
                codec4.encode(encodeB, getter4.apply(encoderC));
                codec5.encode(encodeB, getter5.apply(encoderC));
                codec6.encode(encodeB, getter6.apply(encoderC));
                codec7.encode(encodeB, getter7.apply(encoderC));
                codec8.encode(encodeB, getter8.apply(encoderC));
                codec9.encode(encodeB, getter9.apply(encoderC));
                codec10.encode(encodeB, getter10.apply(encoderC));
                codec11.encode(encodeB, getter11.apply(encoderC));
                codec12.encode(encodeB, getter12.apply(encoderC));
            }
        };
    }

    public SharedConstants() {

    }
}
