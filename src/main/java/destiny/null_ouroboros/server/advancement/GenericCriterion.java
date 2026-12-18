package destiny.null_ouroboros.server.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;

import java.util.Optional;

public record GenericCriterion(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance {
    public static final Codec<GenericCriterion> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player")
                    .forGetter(GenericCriterion::player))
                    .apply(instance, GenericCriterion::new)
    );

    public boolean matches() {
        return true;
    }
}
