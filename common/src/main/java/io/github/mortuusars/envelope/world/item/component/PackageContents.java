package io.github.mortuusars.envelope.world.item.component;

import java.util.stream.Stream;
import java.util.stream.IntStream;
import java.util.Optional;
import java.util.Iterator;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.util.ExtraCodecs;
import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import io.github.mortuusars.envelope.Envelope;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PackageContents implements RecipeInput, TooltipComponent {
    public static final int SLOTS = 6;

    public static final Codec<PackageContents> CODEC = ExtraCodecs.optionalEmptyMap(ItemStackTemplate.CODEC).listOf(0, SLOTS)
            .xmap(PackageContents::fromTemplates, PackageContents::getTemplatesTrimmed);
    public static final StreamCodec<RegistryFriendlyByteBuf, PackageContents> STREAM_CODEC = ItemStackTemplate.STREAM_CODEC
            .apply(ByteBufCodecs::optional)
            .<List<Optional<ItemStackTemplate>>>apply(ByteBufCodecs.list(SLOTS))
            .map(PackageContents::fromTemplates, PackageContents::getTemplatesTrimmed);

    public static final PackageContents EMPTY = new PackageContents(Collections.emptyList());

    /**
     * Contents are kept as templates, because this component can be parsed from data (loot tables, recipes)
     * before items have their components, when an ItemStack cannot be created yet.
     */
    private final List<Optional<ItemStackTemplate>> templates;
    private @Nullable List<ItemStack> items;

    private PackageContents(Stream<Optional<ItemStackTemplate>> templates) {
        List<Optional<ItemStackTemplate>> slots = new ArrayList<>(Collections.nCopies(SLOTS, Optional.empty()));
        Iterator<Optional<ItemStackTemplate>> iterator = templates.limit(SLOTS).iterator();
        for (int i = 0; iterator.hasNext(); i++) {
            slots.set(i, iterator.next());
        }
        this.templates = List.copyOf(slots);
    }

    public PackageContents(List<ItemStack> items) {
        this(items.stream().map(PackageContents::toTemplate));
    }

    public PackageContents(Container container) {
        this(IntStream.range(0, container.getContainerSize()).mapToObj(container::getItem).map(PackageContents::toTemplate));
    }

    private static PackageContents fromTemplates(List<Optional<ItemStackTemplate>> templates) {
        return new PackageContents(templates.stream());
    }

    private static Optional<ItemStackTemplate> toTemplate(ItemStack stack) {
        return stack.isEmpty() ? Optional.empty() : Optional.of(ItemStackTemplate.fromNonEmptyStack(stack));
    }

    private List<Optional<ItemStackTemplate>> getTemplatesTrimmed() {
        int size = templates.size();
        while (size > 0 && templates.get(size - 1).isEmpty()) {
            size--;
        }
        return templates.subList(0, size);
    }

    public static PackageContents of(ItemStack stack) {
        return stack.getOrDefault(Envelope.DataComponents.PACKAGE_CONTENTS, EMPTY);
    }

    // --

    public boolean isEmpty() {
        return templates.stream().allMatch(Optional::isEmpty);
    }

    public int size() {
        return templates.size();
    }

    /**
     * Items should not be modified. Use {@link PackageContents#copyItems()} if modification is needed.
     */
    public List<ItemStack> getItems() {
        if (items == null) {
            items = templates.stream().map(template -> template.map(ItemStackTemplate::create).orElse(ItemStack.EMPTY)).toList();
        }
        return items;
    }

    /**
     * Items without trailing empty stacks.
     * <br>
     * Items should not be modified. Use {@link PackageContents#copyItems()} if modification is needed.
     */
    public List<ItemStack> getItemsTrimmed() {
        List<ItemStack> list = new ArrayList<>(getItems());
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!list.get(i).isEmpty()) {
                break;
            }
            list.remove(i);
        }
        return list;
    }

    /**
     * Item should not be modified. Copy the stack if modification is needed.
     */
    public @NotNull ItemStack getItem(int index) {
        return index < size() ? getItems().get(index) : ItemStack.EMPTY;
    }

    /**
     * Returned item can be modified safely.
     */
    public @NotNull ItemStack copyItem(int index) {
        return getItem(index).copy();
    }

    /**
     * Returned items can be modified safely.
     */
    public List<ItemStack> copyItems() {
        return Lists.transform(getItems(), ItemStack::copy);
    }

    // --

    public boolean equals(Object another) {
        return this == another ||
              (another instanceof PackageContents packageContents
                    && templates.equals(packageContents.templates));
    }

    public int hashCode() {
        return templates.hashCode();
    }

    public String toString() {
        return "PackageContents" + templates;
    }

    // --

    public static boolean canHold(ItemStack stack) {
        return stack.getItem().canFitInsideContainerItems() && !stack.is(Envelope.Tags.Items.CANNOT_BE_PACKAGED);
    }
}
