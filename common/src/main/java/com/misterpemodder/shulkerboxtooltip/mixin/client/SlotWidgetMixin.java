package com.misterpemodder.shulkerboxtooltip.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misterpemodder.shulkerboxtooltip.ShulkerBoxTooltipClient;
import com.misterpemodder.shulkerboxtooltip.impl.tooltip.SlotTooltipLock;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget {
  private SlotWidgetMixin(int x, int y, int width, int height, Component message) {
    super(x, y, width, height, message);
  }

  @WrapMethod(method = "extractTooltipForNextRenderPass(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
  private void enableLockingHintsForSlotTooltip(GuiGraphicsExtractor graphics, Operation<Void> original) {
    boolean previous = ShulkerBoxTooltipClient.isLockKeyHintsEnabled();
    ShulkerBoxTooltipClient.setLockKeyHintsEnabled(true);
    try {
      original.call(graphics);
    } finally {
      ShulkerBoxTooltipClient.setLockKeyHintsEnabled(previous);
    }
  }

  @Override
  public boolean isHovered() {
    return super.isHovered() || SlotTooltipLock.getInstance().isLockedBy((SlotWidget) (Object) this);
  }

  @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/AbstractWidget;extractTooltipForNextRenderPass(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"), method = "extractTooltipForNextRenderPass(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
  private void lockTooltipPosition(SlotWidget instance, GuiGraphicsExtractor graphics, Operation<Void> original) {
    Tooltip tooltip = ((AbstractWidgetTooltipAccessor) this).getTooltip().get();

    SlotTooltipLock lock = SlotTooltipLock.getInstance();

    if (lock.update(instance, tooltip, graphics.mouseX(), graphics.mouseY())) {
      // Only the first tooltip submitted during a frame is kept, so widgets drawn before this slot
      // (e.g. creative tabs) would otherwise take precedence over the locked preview.
      boolean lockedByThis = lock.isLockedBy(instance);
      if (lockedByThis)
        ((GuiGraphicsExtractorAccessor) graphics).setDeferredTooltip(null);
      if (lockedByThis) {
        lock.setRenderingLockedTooltip(true);
        try {
          original.call(instance, graphics);
        } finally {
          lock.setRenderingLockedTooltip(false);
        }
      } else {
        original.call(instance, graphics);
      }
    }
  }
}
