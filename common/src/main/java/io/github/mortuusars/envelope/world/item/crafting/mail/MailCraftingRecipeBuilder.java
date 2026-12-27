package io.github.mortuusars.envelope.world.item.crafting.mail;

import org.jetbrains.annotations.Nullable;
import java.util.Objects;
import net.minecraft.world.item.ItemStackTemplate;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;

public class MailCraftingRecipeBuilder extends MailRecipeBuilder {
    private final NonNullList<Ingredient> ingredients = NonNullList.create();
    private @Nullable ItemStackTemplate result;
    private float experience;

    public MailCraftingRecipeBuilder(ServiceAddress address) {
        super(address);
    }

    @Override
    public ItemStackTemplate getResult() {
        return Objects.requireNonNull(result, "Recipe result is not set.");
    }

    public MailCraftingRecipeBuilder forResult(ItemStackTemplate result) {
        this.result = result;
        return this;
    }

    public MailCraftingRecipeBuilder forResult(ItemLike item, int count) {
        this.result = new ItemStackTemplate(item.asItem(), count);
        return this;
    }

    public MailCraftingRecipeBuilder forResult(ItemLike item) {
        this.result = new ItemStackTemplate(item.asItem(), 1);
        return this;
    }

    public MailCraftingRecipeBuilder requires(Ingredient ingredient) {
        ingredients.add(ingredient);
        return this;
    }

    public MailCraftingRecipeBuilder requires(Ingredient ingredient, int quantity) {
        for (int i = 0; i < quantity; i++) {
            ingredients.add(ingredient);
        }
        return this;
    }

    public MailCraftingRecipeBuilder experience(float experience) {
        this.experience = experience;
        return this;
    }

    public void save(RecipeOutput output, Identifier id) {
        MailCraftingRecipe recipe = new MailCraftingRecipe(getAddress(), ingredients, getResult(), experience);
        output.accept(ResourceKey.create(Registries.RECIPE, id), recipe, null); // 1.21.11: recipes are keyed by ResourceKey
    }
}
