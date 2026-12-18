package destiny.null_ouroboros.server.advancement;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public class GenericTrigger extends SimpleCriterionTrigger<GenericCriterion> {
    @Override
    public @NotNull Codec<GenericCriterion> codec() {
        return GenericCriterion.CODEC;
    }

    public void trigger(ServerPlayer player) {
        trigger(player, GenericCriterion::matches);
    }
}
