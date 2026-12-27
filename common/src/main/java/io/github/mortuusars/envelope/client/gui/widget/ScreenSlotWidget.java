package io.github.mortuusars.envelope.client.gui.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Slot that lets its screen draw under and over the item, and change the tooltip.
 * Drawing hooks use the slot coordinates ({@link Slot#x}, {@link Slot#y}), relative to the corner of the screen image.
 */
public class ScreenSlotWidget extends SlotWidget {
    private final Hooks hooks;

    public ScreenSlotWidget(Slot slot, Minecraft minecraft, int containerWidth, int leftPos, int topPos, Hooks hooks) {
        super(slot, minecraft, containerWidth, leftPos, topPos, new SlotWidget.TooltipProvider() {
            @Override
            public @NotNull Tooltip forFilledSlot(@NotNull Slot slot, @NotNull ItemStack contents) {
                return Tooltip.createForItem(hooks.getSlotTooltip(slot, contents), contents);
            }

            @Override
            public @Nullable Tooltip forEmptySlot(@NotNull Slot slot) {
                return hooks.getEmptySlotTooltip(slot);
            }
        });
        this.hooks = hooks;
    }

    @Override
    protected void extractWidgetRenderState(@NotNull GuiGraphicsExtractor guiGraphics) {
        if (!slot().isActive()) {
            return;
        }

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(getX() + 1 - slot().x, getY() + 1 - slot().y);
        hooks.renderUnderSlot(guiGraphics, slot());
        guiGraphics.pose().popMatrix();

        super.extractWidgetRenderState(guiGraphics);
    }

    @Override
    protected void extractSlotHighlight(@NotNull GuiGraphicsExtractor guiGraphics, @NotNull Identifier highlightSprite) {
        if (highlightSprite.equals(SLOT_HIGHLIGHT_FRONT_SPRITE)) {
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(getX() + 1 - slot().x, getY() + 1 - slot().y);
            hooks.renderOverSlot(guiGraphics, slot(), isHovered());
            guiGraphics.pose().popMatrix();
        }

        super.extractSlotHighlight(guiGraphics, highlightSprite);
    }

    @Override
    protected void extractTooltipForNextRenderPass(@NotNull GuiGraphicsExtractor guiGraphics) {
        if (!hooks.renderSlotTooltip(guiGraphics, this)) {
            super.extractTooltipForNextRenderPass(guiGraphics);
        }
    }

    public interface Hooks {
        default void renderUnderSlot(GuiGraphicsExtractor guiGraphics, Slot slot) {
        }

        default void renderOverSlot(GuiGraphicsExtractor guiGraphics, Slot slot, boolean isHovered) {
        }

        /**
         * @return true if the screen has handled the tooltip, and the regular one should not be shown.
         */
        default boolean renderSlotTooltip(GuiGraphicsExtractor guiGraphics, SlotWidget widget) {
            return false;
        }

        default List<Component> getSlotTooltip(Slot slot, ItemStack stack) {
            return new ArrayList<>(Screen.getTooltipFromItem(Minecraft.getInstance(), stack));
        }

        default @Nullable Tooltip getEmptySlotTooltip(Slot slot) {
            return null;
        }
    }
}
