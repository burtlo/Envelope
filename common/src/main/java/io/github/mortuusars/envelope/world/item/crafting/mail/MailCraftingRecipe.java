package io.github.mortuusars.envelope.world.item.crafting.mail;

import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.List;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.NotNull;

public class MailCraftingRecipe implements MailRecipe {
    public static final MapCodec<MailCraftingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
          ServiceAddress.DEFINITION_CODEC.fieldOf("address").forGetter(MailCraftingRecipe::getAddress),
          INGREDIENTS_CODEC.forGetter(MailCraftingRecipe::getIngredients),
          ItemStackTemplate.CODEC.fieldOf("result").forGetter(MailCraftingRecipe::getResult),
          Codec.FLOAT.optionalFieldOf("experience", 0.0f).forGetter(MailCraftingRecipe::getExperience)
    ).apply(i, MailCraftingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MailCraftingRecipe> STREAM_CODEC = StreamCodec.composite(
          ServiceAddress.STREAM_CODEC, MailCraftingRecipe::getAddress,
          INGREDIENTS_STREAM_CODEC, MailCraftingRecipe::getIngredients,
          ItemStackTemplate.STREAM_CODEC, MailCraftingRecipe::getResult,
          ByteBufCodecs.FLOAT, MailCraftingRecipe::getExperience,
          MailCraftingRecipe::new
    );

    private final ServiceAddress address;
    private final List<Ingredient> ingredients;
    private final ItemStackTemplate result;
    private final float experience;

    public MailCraftingRecipe(ServiceAddress address, List<Ingredient> ingredients, ItemStackTemplate result, float experience) {
        this.address = address;
        this.ingredients = ingredients;
        this.result = result;
        this.experience = experience;
    }

    @Override
    public ServiceAddress getAddress() {
        return address;
    }

    @Override
    public @NotNull List<Ingredient> getIngredients() {
        return ingredients;
    }

    public ItemStackTemplate getResult() {
        return result;
    }

    @Override
    public float getExperience() {
        return experience;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.Provider registries) {
        return result.create();
    }

    @Override
    public @NotNull RecipeSerializer<MailCraftingRecipe> getSerializer() {
        return Envelope.RecipeSerializers.MAIL_CRAFTING.get();
    }

    @Override
    public String toString() {
        return getClass().getName() + "{" +
              "address=" + address +
              ", ingredients=" + ingredients +
              ", result=" + result +
              (experience > 0 ? ", experience=" + experience : "") +
              '}';
    }
}
