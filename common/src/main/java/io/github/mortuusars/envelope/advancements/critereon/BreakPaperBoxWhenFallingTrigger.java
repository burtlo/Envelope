package io.github.mortuusars.envelope.advancements.critereon;

import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.core.Holder;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class BreakPaperBoxWhenFallingTrigger extends SimpleCriterionTrigger<BreakPaperBoxWhenFallingTrigger.TriggerInstance> {
    @Override
    public @NotNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player, double fallDistance) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(fallDistance));
    }

    public record TriggerInstance(Optional<Holder<LootItemCondition>> player,
                                  Optional<MinMaxBounds.Doubles> distance) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                    MinMaxBounds.Doubles.CODEC.optionalFieldOf("distance").forGetter(TriggerInstance::distance))
              .apply(instance, TriggerInstance::new));

        public boolean matches(double fallDistance) {
            return (this.distance.isEmpty() || this.distance.get().matches(fallDistance));
        }
    }
}
