package com.misterpemodder.shulkerboxtooltip.fabric;

import com.misterpemodder.shulkerboxtooltip.ShulkerBoxTooltipClient;
import com.misterpemodder.shulkerboxtooltip.impl.tooltip.PreviewClientTooltipComponent;
import com.misterpemodder.shulkerboxtooltip.impl.tooltip.PreviewTooltipComponent;
import com.misterpemodder.shulkerboxtooltip.impl.tooltip.SlotTooltipLock;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

@Environment(EnvType.CLIENT)
public final class ShulkerBoxTooltipClientImpl extends ShulkerBoxTooltipClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    ShulkerBoxTooltipClient.init();

    // PreviewTooltipData -> PreviewTooltipComponent conversion
    ClientTooltipComponentCallback.EVENT.register(data -> {
      if (data instanceof PreviewTooltipComponent previewData)
        return new PreviewClientTooltipComponent(previewData);
      return null;
    });

    // #267: Prevent mouse events when inside a locked preview
    ScreenEvents.BEFORE_INIT.register(
        (Minecraft _, Screen screen, int _, int _) -> ScreenMouseEvents.allowMouseClick(screen)
            .register(this::cancelMouseClickInsideLockedPreview));
  }

  private boolean cancelMouseClickInsideLockedPreview(Screen screen, MouseButtonEvent event) {
    return !SlotTooltipLock.getInstance().isPosInsideLockedPreview(event.x(), event.y());
  }
}
