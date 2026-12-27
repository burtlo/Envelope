package io.github.mortuusars.envelope.client.render;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.block.PackageBlockEntity;
import io.github.mortuusars.envelope.world.item.SealedItem;
import io.github.mortuusars.envelope.world.item.component.seal.Seal;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Colors the seal on a placed sealed package. Tint animations are not possible here: blocks calculate tint only once.
 */
public class SealBlockTintSource implements BlockTintSource {
    @Override
    public int color(@NotNull BlockState state) {
        return SealedItem.Client.OVERLAY_DEFAULT_RED_COLOR;
    }

    @Override
    public int colorInWorld(@NotNull BlockState state, @NotNull BlockAndTintGetter level, @NotNull BlockPos pos) {
        if (getBlockEntity(level, pos) instanceof PackageBlockEntity blockEntity) {
            @Nullable Seal seal = blockEntity.getPackage().get(Envelope.DataComponents.SEAL);
            if (seal != null) {
                return seal.material().value().modelTintColor();
            }
        }
        return color(state);
    }

    /**
     * Distant Horizons asks for colors through a level that throws when a block entity is requested.
     */
    private static @Nullable BlockEntity getBlockEntity(BlockAndTintGetter level, BlockPos pos) {
        try {
            return level.getBlockEntity(pos);
        } catch (UnsupportedOperationException e) {
            return null;
        }
    }
}
