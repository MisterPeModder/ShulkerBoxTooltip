package com.misterpemodder.shulkerboxtooltip.impl.tooltip;

import com.misterpemodder.shulkerboxtooltip.ShulkerBoxTooltipClient;
import com.misterpemodder.shulkerboxtooltip.api.PreviewContext;
import com.misterpemodder.shulkerboxtooltip.api.ShulkerBoxTooltipApi;
import com.misterpemodder.shulkerboxtooltip.api.renderer.RenderContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jspecify.annotations.Nullable;

/**
 * Implements tooltip locking logic
 */
@Environment(EnvType.CLIENT)
public final class SlotTooltipLock {
  private static final SlotTooltipLock INSTANCE = new SlotTooltipLock();

  private @Nullable SlotWidget lockedWidget = null;
  private @Nullable PreviewTooltipComponent lockedComponent = null;
  private int mouseLockX = Integer.MIN_VALUE;
  private int mouseLockY = Integer.MIN_VALUE;
  private @Nullable ScreenRectangle lockArea = null;
  private @Nullable ScreenRectangle renderedArea = null;

  private SlotTooltipLock() {
  }

  public static SlotTooltipLock getInstance() {
    return INSTANCE;
  }

  public boolean isLockedBy(SlotWidget widget) {
    return this.lockedWidget == widget;
  }

  public boolean update(SlotWidget widget, @Nullable Tooltip tooltip, int mouseX, int mouseY) {
    if (!ShulkerBoxTooltipClient.isLockPreviewKeyPressed()) {
      this.reset();
      return true;
    }

    PreviewTooltipComponent component = getPreviewComponent(tooltip);

    if (this.lockedWidget == null && component != null) {
      // when locking is requested and no slot is currently locked.
      this.lockedWidget = widget;
      this.mouseLockX = mouseX;
      this.mouseLockY = mouseY;
    }

    if (this.lockedWidget == null)
      return true;
    if (this.lockedWidget != widget)
      return false;

    PreviewContext context = PreviewContext.builder(widget.slot().getItem()).withOwner(
        ShulkerBoxTooltipClient.client == null ? null : ShulkerBoxTooltipClient.client.player).build();

    if (!ShulkerBoxTooltipApi.isPreviewAvailable(context)) {
      this.reset();
      return true;
    }

    if (component != null) {
      if (Minecraft.getInstance().getLastInputType().isKeyboard())
        this.lockArea = widget.getRectangle();
      if (this.lockArea != null)
        // Always use KB coords once set to avoid the tooltip snapping to wherever the mouse is when alternating input methods
        component.lockToKeyboardRect(widget.getRectangle());
      else
        component.lockToMouse(this.mouseLockX, this.mouseLockY);
      this.lockedComponent = component;
    }
    return true;
  }

  public void reset() {
    PreviewTooltipComponent component = this.lockedComponent;

    if (component != null) {
      component.unlock();
      this.lockedComponent = null;
    }
    this.lockedWidget = null;
    this.mouseLockX = Integer.MIN_VALUE;
    this.mouseLockY = Integer.MIN_VALUE;
    this.lockArea = null;
    this.renderedArea = null;
  }


  public void updateRenderedArea(PreviewTooltipComponent component, RenderContext context) {
    if (component == this.lockedComponent)
      this.renderedArea = new ScreenRectangle(context.x(), context.y(), context.viewportWidth(),
          context.viewportHeight());
  }

  public boolean isPosInsideLockedPreview(double x, double y) {
    return this.lockedWidget != null && this.renderedArea != null //
           && x >= this.renderedArea.left() && x < this.renderedArea.right() //
           && y >= this.renderedArea.top() && y < this.renderedArea.bottom();
  }

  private static @Nullable PreviewTooltipComponent getPreviewComponent(@Nullable Tooltip tooltip) {
    if (tooltip != null && tooltip.component().orElse(null) instanceof PreviewTooltipComponent component)
      return component;
    return null;
  }
}
