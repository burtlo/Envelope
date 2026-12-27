package io.github.mortuusars.envelope.world.item.crafting;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.item.SealStampItem;
import io.github.mortuusars.envelope.world.item.component.seal.SealMaterial;
import net.minecraft.resources.ResourceKey;
import io.github.mortuusars.envelope.util.EitherHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class SealStampDyeingRecipe extends CustomRecipe {
    public static final SealStampDyeingRecipe INSTANCE = new SealStampDyeingRecipe();

    public boolean matches(CraftingInput input, Level level) {
        @Nullable SealStampItem stamp = null;
        ItemStack stampStack = ItemStack.EMPTY;
        @Nullable DyeColor dye = null;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.getItem() instanceof SealStampItem sealStampItem) {
                if (stamp != null) {
                    return false;
                }

                stamp = sealStampItem;
                stampStack = stack;
            } else if (stack.get(DataComponents.DYE) instanceof DyeColor stackDye) {
                if (dye != null || !SealMaterial.WAX_COLORS.containsKey(stackDye)) {
                    return false;
                }

                dye = stackDye;
            }
        }

        return stamp != null && dye != null
              && stamp.canDyeWith(stampStack, dye);
    }

    public @NotNull ItemStack assemble(CraftingInput input) {
        @Nullable SealStampItem stamp = null;
        ItemStack stampStack = ItemStack.EMPTY;
        @Nullable DyeColor dye = null;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.getItem() instanceof SealStampItem sealStampItem) {
                if (stamp != null) {
                    return ItemStack.EMPTY;
                }

                stamp = sealStampItem;
                stampStack = stack;
            } else if (stack.get(DataComponents.DYE) instanceof DyeColor stackDye) {
                if (dye != null || !SealMaterial.WAX_COLORS.containsKey(stackDye)) {
                    return ItemStack.EMPTY;
                }

                dye = stackDye;
            }
        }

        if (stamp == null || dye == null || !stamp.canDyeWith(stampStack, dye)) {
            return ItemStack.EMPTY;
        }

        @Nullable ResourceKey<SealMaterial> dyedMaterialKey = SealMaterial.fromDyeColor(dye);
        @Nullable Supplier<SealStampItem> dyedStamp = Envelope.Items.DYED_SEAL_STAMPS.get(dye);
        if (dyedMaterialKey == null || dyedStamp == null) {
            return ItemStack.EMPTY;
        }

        ItemStack result = stampStack.transmuteCopy(dyedStamp.get());
        result.set(Envelope.DataComponents.SEAL_STAMP_MATERIAL, new EitherHolder<>(dyedMaterialKey));
        return result;
    }

    @Override
    public @NotNull RecipeSerializer<SealStampDyeingRecipe> getSerializer() {
        return Envelope.RecipeSerializers.SEAL_STAMP_DYEING.get();
    }
}
