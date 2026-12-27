package io.github.mortuusars.envelope.world.inventory;

import io.github.mortuusars.mortaar.Registrar;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.InteractionHand;

/**
 * Tells the client which hand holds the item that the menu was opened from.
 */
public record HandMenuData(InteractionHand hand) implements Registrar.MenuData<HandMenuData> {
    public static final StreamCodec<RegistryFriendlyByteBuf, HandMenuData> STREAM_CODEC = StreamCodec.composite(
          InteractionHand.STREAM_CODEC, HandMenuData::hand,
          HandMenuData::new
    );

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, HandMenuData> streamCodec() {
        return STREAM_CODEC;
    }
}
