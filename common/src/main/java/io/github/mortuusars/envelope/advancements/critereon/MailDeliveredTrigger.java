package io.github.mortuusars.envelope.advancements.critereon;

import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.advancements.predicate.DeliveryPredicate;
import io.github.mortuusars.envelope.world.mail.delivery.Delivery;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class MailDeliveredTrigger extends SimpleCriterionTrigger<MailDeliveredTrigger.TriggerInstance> {
    @Override
    public @NotNull Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public void trigger(ServerPlayer player,
                        Delivery delivery) {
        this.trigger(player, triggerInstance ->
              triggerInstance.matches(player, delivery));
    }

    public record TriggerInstance(Optional<Holder<LootItemCondition>> player,
                                  Optional<DeliveryPredicate> delivery) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    LootItemCondition.CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                    DeliveryPredicate.CODEC.optionalFieldOf("delivery").forGetter(TriggerInstance::delivery))
              .apply(instance, TriggerInstance::new));

        public boolean matches(ServerPlayer player,
                               Delivery delivery) {
            return (this.delivery.isEmpty() || this.delivery.get().matches(player.level(), delivery));
        }
    }
}
