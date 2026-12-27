package io.github.mortuusars.envelope.util;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

/**
 * A registry element that is either resolved, or known only by its key.<br>
 * Vanilla dropped its own version in 26.x. It is kept here because seal stamps are used where registries are not at hand,
 * and because items saved by earlier versions use the same format.
 */
public record EitherHolder<T>(Either<Holder<T>, ResourceKey<T>> contents) {
    public EitherHolder(Holder<T> holder) {
        this(Either.left(holder));
    }

    public EitherHolder(ResourceKey<T> key) {
        this(Either.right(key));
    }

    public Optional<Holder<T>> unwrap(HolderLookup.Provider registries) {
        return contents.map(Optional::of, key -> registries.get(key).map(holder -> holder));
    }

    public Optional<ResourceKey<T>> key() {
        return contents.map(Holder::unwrapKey, Optional::of);
    }

    public static <T> Codec<EitherHolder<T>> codec(ResourceKey<Registry<T>> registry, Codec<Holder<T>> codec) {
        return Codec.either(codec, ResourceKey.codec(registry)).xmap(EitherHolder::new, EitherHolder::contents);
    }

    public static <T> StreamCodec<RegistryFriendlyByteBuf, EitherHolder<T>> streamCodec(
          ResourceKey<Registry<T>> registry, StreamCodec<RegistryFriendlyByteBuf, Holder<T>> codec) {
        return ByteBufCodecs.either(codec, ResourceKey.streamCodec(registry)).map(EitherHolder::new, EitherHolder::contents);
    }
}
