package io.github.mortuusars.envelope.client.gui.screen;

import org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.ArrayList;
import io.github.mortuusars.envelope.client.gui.widget.ScreenSlotWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import io.github.mortuusars.envelope.world.inventory.AbstractInHandContainerMenu;
import io.github.mortuusars.envelope.world.inventory.slot.DisabledSlot;
import io.github.mortuusars.envelope.world.inventory.slot.PickupOnlySlot;
import io.github.mortuusars.envelope.world.inventory.slot.PreviewSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.client.gui.GuiPipeline;

public class AbstractInHandContainerScreen<T extends AbstractInHandContainerMenu> extends AbstractContainerScreen<T> implements ScreenSlotWidget.Hooks {
    private final Identifier texture;

    public AbstractInHandContainerScreen(T menu, Inventory playerInventory, Component title, Identifier texture, int imageWidth, int imageHeight) {
        super(menu, playerInventory, title, imageWidth, imageHeight);
        this.texture = texture;
    }

    @Override
    protected void init() {
        super.init();
        inventoryLabelY = imageHeight - 94;
    }

    public int getLeftPos() {
        return leftPos;
    }

    public int getTopPos() {
        return topPos;
    }

    @Override
    protected void updateSlotWidgets() {
        List<SlotWidget> widgets = new ArrayList<>();
        for (Slot slot : getMenu().slots) {
            widgets.add(new ScreenSlotWidget(slot, minecraft, imageWidth, leftPos, topPos, this));
        }
        setSlotWidgets(widgets);
    }

    protected @Nullable Slot getSlotUnderMouse() {
        @Nullable SlotWidget widget = getHoveredSlot();
        return widget != null ? widget.slot() : null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        updateButtons();
        super.extractRenderState(guiGraphics);
    }

    protected void updateButtons() {

    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        super.extractBackground(guiGraphics);
        renderBg(guiGraphics, guiGraphics.partialTicks(), guiGraphics.mouseX(), guiGraphics.mouseY());
    }

    protected void renderBg(GuiGraphicsExtractor guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(GuiPipeline.TEXTURED, texture, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    public void renderOverSlot(GuiGraphicsExtractor guiGraphics, Slot slot, boolean isHovered) {
        if (slot instanceof PreviewSlot) {
            guiGraphics.pose().pushMatrix();
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, PreviewSlot.OVERLAY_SPRITE, slot.x - 1, slot.y - 1, 18, 18);
            guiGraphics.pose().popMatrix();
        } else if (shouldRenderDisabledOverlayOver(slot)) {
            guiGraphics.pose().pushMatrix();
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, DisabledSlot.OVERLAY_SPRITE, slot.x - 1, slot.y - 1, 18, 18);
            guiGraphics.pose().popMatrix();
        }
    }

    protected boolean shouldRenderDisabledOverlayOver(Slot slot) {
        return slot instanceof DisabledSlot
              || slot instanceof PickupOnlySlot && !slot.hasItem()
              || (!slot.hasItem() && !slot.mayPickup(getMenu().getPlayer()));
    }
}
