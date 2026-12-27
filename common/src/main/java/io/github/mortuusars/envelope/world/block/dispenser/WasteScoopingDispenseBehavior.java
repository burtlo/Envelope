package io.github.mortuusars.envelope.world.block.dispenser;

import com.mojang.serialization.MapCodec;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.block.PigeonholeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class WasteScoopingDispenseBehavior implements DispenseBehavior {
    public static final WasteScoopingDispenseBehavior INSTANCE = new WasteScoopingDispenseBehavior();
    public static final MapCodec<WasteScoopingDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private WasteScoopingDispenseBehavior() {
    }

    @Override
    public @NotNull DispenseResult execute(BlockSource source, ItemStack item) {
        BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
        return tryScoopWaste(source.level(), pos, item) ? DispenseResult.success(item) : DispenseResult.failure();
    }

    private boolean tryScoopWaste(ServerLevel level, BlockPos pos, ItemStack item) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof PigeonholeBlock block && block.canScoopWaste(state)) {
            block.dropWasteItems(level, pos, state, item, null);
            block.clearWaste(level, pos, state);
            item.hurtAndBreak(1, level, null, i -> {});
            level.playSound(null, pos, Envelope.SoundEvents.PIGEONHOLE_SCOOP.get(), SoundSource.BLOCKS,
                  1.0F, level.getRandom().nextFloat() * 0.1f + 0.95f);
            return true;
        }
        return false;
    }

    @Override
    public @NotNull MapCodec<WasteScoopingDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
