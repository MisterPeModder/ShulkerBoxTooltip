package com.misterpemodder.shulkerboxtooltip.impl.tooltip;

import com.misterpemodder.shulkerboxtooltip.api.PreviewContext;
import com.misterpemodder.shulkerboxtooltip.api.provider.PreviewProvider;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;

public final class PreviewTooltipComponent implements TooltipComponent {
  private final PreviewProvider provider;
  private final PreviewContext context;
  private int topX = Integer.MIN_VALUE;
  private int topY = Integer.MIN_VALUE;
  private int mouseLockX = Integer.MIN_VALUE;
  private int mouseLockY = Integer.MIN_VALUE;
  private @Nullable ScreenRectangle keyboardLockRect = null;

  public PreviewTooltipComponent(PreviewProvider provider, PreviewContext context) {
    this.provider = provider;
    this.context = context;
  }

  public PreviewProvider provider() {
    return this.provider;
  }

  public PreviewContext context() {
    return this.context;
  }

  public void setTopX(int topX) {
    this.topX = topX;
  }

  public int getTopX() {
    return this.topX;
  }

  public void setTopY(int topY) {
    this.topY = topY;
  }

  public int getTopY() {
    return this.topY;
  }

  public int getMouseLockX() {
    return this.mouseLockX;
  }

  public int getMouseLockY() {
    return this.mouseLockY;
  }

  public @Nullable ScreenRectangle getKeyboardLockRect() {
    return this.keyboardLockRect;
  }

  public void lockToMouse(int mouseX, int mouseY) {
    this.mouseLockX = mouseX;
    this.mouseLockY = mouseY;
    this.keyboardLockRect = null;
  }

  public void lockToKeyboardRect(ScreenRectangle area) {
    this.mouseLockX = Integer.MIN_VALUE;
    this.mouseLockY = Integer.MIN_VALUE;
    this.keyboardLockRect = area;
  }

  public void unlock() {
    this.mouseLockX = Integer.MIN_VALUE;
    this.mouseLockY = Integer.MIN_VALUE;
    this.keyboardLockRect = null;
  }

  public boolean isLocked() {
    return this.mouseLockX != Integer.MIN_VALUE || this.keyboardLockRect != null;
  }
}
