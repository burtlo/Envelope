package io.github.mortuusars.envelope.world.item.crafting;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStackTemplate;
import io.github.mortuusars.envelope.Envelope;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ComponentTransferringRecipe extends CustomRecipe {
    public static final int MAX_INGREDIENTS = 8;

    public static final MapCodec<ComponentTransferringRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
          CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(ComponentTransferringRecipe::category),
          Ingredient.CODEC.fieldOf("source").forGetter(ComponentTransferringRecipe::getSourceIngredient),
          Ingredient.CODEC.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(ComponentTransferringRecipe::getIngredients),
          ItemStackTemplate.CODEC.fieldOf("result").forGetter(ComponentTransferringRecipe::getResult)
    ).apply(i, ComponentTransferringRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ComponentTransferringRecipe> STREAM_CODEC = StreamCodec.composite(
          CraftingBookCategory.STREAM_CODEC, ComponentTransferringRecipe::category,
          Ingredient.CONTENTS_STREAM_CODEC, ComponentTransferringRecipe::getSourceIngredient,
          Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), ComponentTransferringRecipe::getIngredients,
          ItemStackTemplate.STREAM_CODEC, ComponentTransferringRecipe::getResult,
          ComponentTransferringRecipe::new
    );

    private final CraftingBookCategory category;
    private final Ingredient sourceIngredient;
    private final List<Ingredient> ingredients;
    private final ItemStackTemplate result;

    public ComponentTransferringRecipe(CraftingBookCategory category, Ingredient sourceIngredient, List<Ingredient> ingredients, ItemStackTemplate result) {
        this.category = category;
        this.sourceIngredient = sourceIngredient;
        this.ingredients = ingredients;
        this.result = result;
    }

    @Override
    public @NotNull CraftingBookCategory category() {
        return category;
    }

    @Override
    public @NotNull RecipeSerializer<ComponentTransferringRecipe> getSerializer() {
        return Envelope.RecipeSerializers.COMPONENT_TRANSFERRING.get();
    }

    public @NotNull Ingredient getSourceIngredient() {
        return sourceIngredient;
    }

    public @NotNull List<Ingredient> getIngredients() {
        return ingredients;
    }

    public @NotNull ItemStackTemplate getResult() {
        return result;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (getSourceIngredient().isEmpty() || ingredients.isEmpty())
            return false;

        List<Ingredient> unmatchedIngredients = new ArrayList<>(ingredients);
        unmatchedIngredients.addFirst(getSourceIngredient());

        int itemsInCraftingGrid = 0;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty())
                itemsInCraftingGrid++;

            if (itemsInCraftingGrid > ingredients.size() + 1)
                return false;

            if (!unmatchedIngredients.isEmpty()) {
                for (int j = 0; j < unmatchedIngredients.size(); j++) {
                    if (unmatchedIngredients.get(j).test(stack)) {
                        unmatchedIngredients.remove(j);
                        break;
                    }
                }
            }
        }

        return unmatchedIngredients.isEmpty() && itemsInCraftingGrid == ingredients.size() + 1;
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput input) {
        for (int index = 0; index < input.size(); index++) {
            ItemStack itemStack = input.getItem(index);

            if (getSourceIngredient().test(itemStack)) {
                return transferComponents(itemStack, result.create());
            }
        }

        return result.create();
    }

    public @NotNull ItemStack transferComponents(ItemStack transferIngredientStack, ItemStack recipeResultStack) {
        recipeResultStack.applyComponents(transferIngredientStack.getComponents());
        return recipeResultStack;
    }

}
