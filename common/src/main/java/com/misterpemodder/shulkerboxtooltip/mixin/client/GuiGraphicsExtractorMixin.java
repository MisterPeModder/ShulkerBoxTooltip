package com.misterpemodder.shulkerboxtooltip.mixin.client;

import com.misterpemodder.shulkerboxtooltip.impl.tooltip.SlotTooltipLock;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Optional;

@Mixin(GuiGraphicsExtractor.class)
public class GuiGraphicsExtractorMixin {
  @Inject(at = @At("HEAD"), method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IIZLnet/minecraft/resources/Identifier;)V", cancellable = true, require = 0)
  private void suppressTooltipWhilePreviewLocked(Font font, List<? extends Component> lines, Optional<?> visualTooltipComponent, int x, int y, boolean override, net.minecraft.resources.Identifier style, CallbackInfo ci) {
    SlotTooltipLock lock = SlotTooltipLock.getInstance();
    if (lock.isActive() && !lock.isRenderingLockedTooltip())
      ci.cancel();
  }

  @Inject(at = @At("HEAD"), method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;II)V", cancellable = true, require = 0)
  private void suppressTooltipWhilePreviewLocked2(Font font, List<? extends Component> lines, Optional<?> visualTooltipComponent, int x, int y, CallbackInfo ci) {
    SlotTooltipLock lock = SlotTooltipLock.getInstance();
    if (lock.isActive() && !lock.isRenderingLockedTooltip())
      ci.cancel();
  }
}
