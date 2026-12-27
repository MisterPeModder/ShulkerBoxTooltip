package com.misterpemodder.shulkerboxtooltip.impl.tooltip;

import com.misterpemodder.shulkerboxtooltip.ShulkerBoxTooltip;
import com.misterpemodder.shulkerboxtooltip.api.PreviewContext;
import com.misterpemodder.shulkerboxtooltip.api.ShulkerBoxTooltipApi;
import com.misterpemodder.shulkerboxtooltip.api.provider.PreviewProvider;
import com.misterpemodder.shulkerboxtooltip.api.renderer.PreviewRenderer;
import com.misterpemodder.shulkerboxtooltip.impl.config.Configuration.PreviewPosition;
import com.misterpemodder.shulkerboxtooltip.impl.renderer.RenderContextImpl;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class PreviewClientTooltipComponent implements ClientTooltipComponent {
  private final PreviewTooltipComponent data;
  private final PreviewRenderer renderer;

  public PreviewClientTooltipComponent(PreviewTooltipComponent data) {
    this.data = data;
    PreviewRenderer renderer = data.provider().getRenderer();

    if (renderer == null)
      renderer = PreviewRenderer.getDefaultRendererInstance();
    this.renderer = renderer;
    PreviewProvider provider = data.provider();
    PreviewContext context = data.context();

    renderer.setPreview(context, provider);
    renderer.setPreviewType(ShulkerBoxTooltipApi.getCurrentPreviewType(provider.isFullPreviewAvailable(context)));
  }

  @Override
  public int getHeight(@NotNull Font font) {
    if (ShulkerBoxTooltip.config.preview.position == PreviewPosition.INSIDE)
      return this.renderer.getHeight() + 4;
    return 0;
  }

  @Override
  public int getWidth(@NotNull Font font) {
    if (ShulkerBoxTooltip.config.preview.position == PreviewPosition.INSIDE)
      return this.renderer.getWidth();
    return 0;
  }

  public PreviewTooltipComponent getData() {
    return this.data;
  }

  public static @Nullable PreviewTooltipComponent findPreviewData(List<ClientTooltipComponent> components) {
    for (var component : components) {
      if (component instanceof PreviewClientTooltipComponent previewClientComponent) {
        return previewClientComponent.getData();
      }
    }
    return null;
  }

  @Override
  public void extractImage(@NotNull Font font, int x, int y, int totalWidth, int totalHeight,
      @NotNull GuiGraphicsExtractor graphics) {
    int mouseX = graphics.mouseX();
    int mouseY = graphics.mouseY();
    int tooltipTopX = this.data.getTopX();
    int tooltipTopY = this.data.getTopY();

    PreviewPosition position = ShulkerBoxTooltip.config.preview.position;
    boolean autoPosition = position == PreviewPosition.OUTSIDE;
    int viewportHeight = this.renderer.getHeight();
    int screenHeight = graphics.guiHeight();
    int screenWidth = graphics.guiWidth();

    if (tooltipTopX == Integer.MIN_VALUE || tooltipTopY == Integer.MIN_VALUE)
      // Fall back to "inside" if the tooltip position was not captured
      position = PreviewPosition.INSIDE;

    if (position == PreviewPosition.OUTSIDE) {
      position = tooltipTopY + totalHeight + viewportHeight > screenHeight ?
          PreviewPosition.OUTSIDE_TOP :
          PreviewPosition.OUTSIDE_BOTTOM;
    }

    if (position == PreviewPosition.OUTSIDE_TOP) {
      x += this.renderer.getOutsideXOffset();
      y = tooltipTopY - viewportHeight - this.renderer.getOutsideYOffset();
    } else if (position == PreviewPosition.OUTSIDE_BOTTOM) {
      x += this.renderer.getOutsideXOffset();
      y = tooltipTopY + totalHeight + this.renderer.getOutsideYOffset();
    }

    if (position == PreviewPosition.OUTSIDE_TOP || position == PreviewPosition.OUTSIDE_BOTTOM) {
      if (y < 0 || y + viewportHeight > screenHeight) {
        boolean resolved = false;

        if (autoPosition) {
          int yOffset = this.renderer.getOutsideYOffset();
          int yFlipped = position == PreviewPosition.OUTSIDE_BOTTOM ?
              tooltipTopY - viewportHeight - yOffset :
              tooltipTopY + totalHeight + yOffset;

          if (yFlipped >= 0 && yFlipped + viewportHeight <= screenHeight) {
            y = yFlipped;
            resolved = true;
          }
        }

        if (!resolved) {
          int previewWidth = this.renderer.getWidth();
          final int sideGap = 24;
          boolean tooltipLeftOfCursor = tooltipTopX + totalWidth / 2 < mouseX;

          if (tooltipLeftOfCursor)
            x = Math.min(tooltipTopX + totalWidth + sideGap, screenWidth - previewWidth);
          else
            x = Math.max(tooltipTopX - previewWidth - sideGap, 0);

          y = tooltipTopY + (totalHeight - viewportHeight) / 2;
          y = Math.clamp(y, 0, screenHeight - viewportHeight);

          totalWidth = previewWidth;
          tooltipTopX = x;
          tooltipTopY = y;
        }
      }
    }

    var renderContext = new RenderContextImpl(x, y, totalWidth, viewportHeight, graphics, font, mouseX, mouseY,
        tooltipTopX, tooltipTopY);
    SlotTooltipLock.getInstance().updateRenderedArea(this.data, renderContext);
    this.renderer.draw(renderContext);
  }
}
