package com.misterpemodder.shulkerboxtooltip.mixin.client.neoforge;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.misterpemodder.shulkerboxtooltip.impl.tooltip.PreviewClientTooltipComponent;
import com.misterpemodder.shulkerboxtooltip.impl.tooltip.PreviewTooltipComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.joml.Vector2ic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin {
  // NeoForge specific: The platform injects an extra ItemStack argument from vanilla, making it incompatible with the Fabric Mixin
  @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;positionTooltip(IIIIII)Lorg/joml/Vector2ic;"), method = "tooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/Identifier;ILnet/minecraft/world/item/ItemStack;)V")
  private Vector2ic captureAndModifyTooltipPosition(ClientTooltipPositioner positioner, int guiWidth, int guiHeight,
      int x, int y, int totalWidth, int totalHeight, Operation<Vector2ic> original,
      @Local(argsOnly = true) List<ClientTooltipComponent> lines) {
    PreviewTooltipComponent previewComponent = PreviewClientTooltipComponent.findPreviewData(lines);

    if (previewComponent != null && previewComponent.isLocked()) {
      ScreenRectangle lockRect = previewComponent.getKeyboardLockRect();

      if (lockRect != null) {
        positioner = new BelowOrAboveWidgetTooltipPositioner(lockRect);
      } else {
        x = previewComponent.getMouseLockX();
        y = previewComponent.getMouseLockY();
      }
    }
    Vector2ic result = original.call(positioner, guiWidth, guiHeight, x, y, totalWidth, totalHeight);

    if (previewComponent != null) {
      previewComponent.setTopX(result.x());
      previewComponent.setTopY(result.y());
    }
    return result;
  }
}
