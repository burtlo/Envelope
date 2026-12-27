package io.github.mortuusars.envelope.client.gui.screen;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.envelope.world.inventory.PaybackTagMenu;
import io.github.mortuusars.envelope.world.inventory.slot.GhostSlot;
import io.github.mortuusars.envelope.world.item.component.PaybackDuration;
import io.github.mortuusars.envelope.world.item.component.PaybackRequest;
import io.github.mortuusars.mortaar.client.gui.Sprites;
import io.github.mortuusars.envelope.client.gui.widget.CycleButton;
import io.github.mortuusars.mortaar.util.GameTime;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public class PaybackTagScreen extends AbstractInHandContainerScreen<PaybackTagMenu> {
    public static final Identifier TEXTURE = Envelope.resource("textures/gui/payback_tag.png");

    public static final WidgetSprites CONFIRM_BUTTON_SPRITES = Sprites.threeStates(Envelope.resource("payback/confirm"));

    protected CycleButton<PaybackDuration> durationButton;
    protected ImageButton confirmButton;

    public PaybackTagScreen(PaybackTagMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE, 186, 161);
    }

    @Override
    protected void init() {
        super.init();
        inventoryLabelX = 12;

        titleLabelX = (imageWidth / 2) - (font.width(getTitle()) / 2);

        durationButton = addRenderableWidget(createDurationButton());

        confirmButton = new ImageButton(leftPos + 133, topPos + 31, 19, 19,
              CONFIRM_BUTTON_SPRITES,
              button -> confirm(),
              Component.translatable("gui.envelope.confirm"));
        confirmButton.setTooltip(Tooltip.create(Component.translatable("gui.envelope.confirm")));
        addRenderableWidget(confirmButton);
    }

    protected CycleButton<PaybackDuration> createDurationButton() {
        Map<PaybackDuration, WidgetSprites> durationSprites = Map.of(
              PaybackDuration.SHORT, Sprites.threeStates(Envelope.resource("payback/duration_short")),
              PaybackDuration.MEDIUM, Sprites.threeStates(Envelope.resource("payback/duration_medium")),
              PaybackDuration.LONG, Sprites.threeStates(Envelope.resource("payback/duration_long"))
        );

        Map<PaybackDuration, Tooltip> durationTooltips = Map.of(
              PaybackDuration.SHORT, Tooltip.create(Component.translatable("gui.envelope.payback_tag.duration_short")
                    .append(CommonComponents.NEW_LINE)
                    .append(GameTime.format(PaybackDuration.SHORT.getTicks(), false).withStyle(ChatFormatting.GRAY))),
              PaybackDuration.MEDIUM, Tooltip.create(Component.translatable("gui.envelope.payback_tag.duration_medium")
                    .append(CommonComponents.NEW_LINE)
                    .append(GameTime.format(PaybackDuration.MEDIUM.getTicks(), false).withStyle(ChatFormatting.GRAY))),
              PaybackDuration.LONG, Tooltip.create(Component.translatable("gui.envelope.payback_tag.duration_long")
                    .append(CommonComponents.NEW_LINE)
                    .append(GameTime.format(PaybackDuration.LONG.getTicks(), false).withStyle(ChatFormatting.GRAY)))
        );

        return new CycleButton<>(leftPos + 34, topPos + 32, 27, 16,
              Arrays.stream(PaybackDuration.values()).toList(), getMenu().getPaybackDuration(), durationSprites)
              .setTooltips(durationTooltips)
              .setLooping(true)
              .setClickSound(SoundEvents.UI_BUTTON_CLICK)
              .onCycle(this::changeDuration);
    }

    protected void changeDuration(PaybackDuration duration) {
        getMenu().clickMenuButton(getMenu().getPlayer(), PaybackTagMenu.DURATION_BUTTON_ID + duration.ordinal());
        Minecrft.gameMode().handleInventoryButtonClick(getMenu().containerId, PaybackTagMenu.DURATION_BUTTON_ID + duration.ordinal());
    }

    protected void confirm() {
        getMenu().clickMenuButton(getMenu().getPlayer(), PaybackTagMenu.CONFIRM_BUTTON_ID);
        Minecrft.gameMode().handleInventoryButtonClick(getMenu().containerId, PaybackTagMenu.CONFIRM_BUTTON_ID);
        onClose();
    }

    @Override
    protected void containerTick() {
        PaybackDuration duration = getMenu().getPaybackDuration();
        if (durationButton.getCurrentValue() != duration) {
            durationButton.setCurrentValue(duration);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        super.extractRenderState(guiGraphics);
        renderTargetPreview(guiGraphics, mouseX, mouseY);
    }

    protected void renderTargetPreview(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        ItemStack target = getMenu().getTargetPreview();
        if (target.isEmpty()) {
            return;
        }

        float scale = 2f;
        int size = (int) (16 * scale);

        int x = leftPos - size - 4;
        int y = topPos + 38 - size / 2;

        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(x + (float) size / 2, y + (float) size / 2);
        guiGraphics.pose().scale(scale, scale);
        guiGraphics.pose().translate(-8, -8);
        guiGraphics.item(target, 0, 0);
        guiGraphics.pose().popMatrix();

        if (isHovering(x - leftPos, y - topPos, size, size, mouseX, mouseY)) {
            guiGraphics.setTooltipForNextFrame(font, target, mouseX, mouseY);
        }
    }

    // -- Input


    @Override
    public boolean mouseReleased(MouseButtonEvent event) { // 1.21.11: MouseButtonEvent
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        lastQuickMoved = ItemStack.EMPTY; // Prevents fast shift-clicking moving more items that needed
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            return true;
        }

        if (getSlotUnderMouse() instanceof GhostSlot) {
            boolean decreasing = scrollY < 0;
            boolean fast = Minecraft.getInstance().hasShiftDown();
            changeRequestedItemCount(decreasing, fast);
            return true;
        }

        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) { // 1.21.11: KeyEvent instead of raw ints
        int keyCode = event.key();
        if (super.keyPressed(event)) {
            return true;
        }

        if (getSlotUnderMouse() instanceof GhostSlot) {
            if (keyCode == InputConstants.KEY_ADD || keyCode == InputConstants.KEY_EQUALS) {
                changeRequestedItemCount(false, Minecraft.getInstance().hasShiftDown());
                return true;
            }

            if (keyCode == 333 /*KEY_SUBTRACT*/ || keyCode == InputConstants.KEY_MINUS) {
                changeRequestedItemCount(true, Minecraft.getInstance().hasShiftDown());
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean renderSlotTooltip(GuiGraphicsExtractor guiGraphics, SlotWidget widget) {
        if (!(widget.slot() instanceof GhostSlot slot) || !slot.hasItem() || !widget.isHovered() || !getMenu().getCarried().isEmpty()) {
            return false;
        }

        // Prevents tooltip overlapping the slot, to not obstruct the item count
        int x = Math.max(guiGraphics.mouseX(), leftPos + slot.x + 11);
        ItemStack stack = slot.getItem();
        guiGraphics.setTooltipForNextFrame(font, getSlotTooltip(slot, stack), stack.getTooltipImage(), x, guiGraphics.mouseY());
        return true;
    }

    @Override
    public List<Component> getSlotTooltip(Slot slot, ItemStack stack) {
        List<Component> components = super.getSlotTooltip(slot, stack);
        if (slot instanceof GhostSlot) {
            components.add(Component.translatable("gui.envelope.payback_tag.tooltip.scroll"));
        }
        return components;
    }

    protected void changeRequestedItemCount(boolean decreasing, boolean fast) {
        if (!(getSlotUnderMouse() instanceof GhostSlot hoveredSlot)) {
            return;
        }

        int startId = decreasing ? PaybackTagMenu.DECREASE_COUNT_START_BUTTON_ID : PaybackTagMenu.INCREASE_COUNT_START_BUTTON_ID;
        int id = startId + hoveredSlot.index + (fast ? PaybackRequest.SLOTS : 0);
        getMenu().clickMenuButton(getMenu().getPlayer(), id);
        Minecrft.gameMode().handleInventoryButtonClick(getMenu().containerId, id);
    }

    @Override
    protected boolean shouldRenderDisabledOverlayOver(Slot slot) {
        if (slot instanceof GhostSlot) {
            return false;
        }
        return super.shouldRenderDisabledOverlayOver(slot);
    }
}
