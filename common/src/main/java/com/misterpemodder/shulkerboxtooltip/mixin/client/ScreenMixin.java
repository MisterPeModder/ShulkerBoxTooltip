package com.misterpemodder.shulkerboxtooltip.mixin.client;

import com.misterpemodder.shulkerboxtooltip.impl.hook.EnderChestScreenDetector;
import com.misterpemodder.shulkerboxtooltip.impl.tooltip.SlotTooltipLock;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class ScreenMixin {

  @Inject(at = @At("HEAD"), method = "onClose()V")
  private void onScreenClosed(CallbackInfo ci) {
    EnderChestScreenDetector.INSTANCE.onScreenClose((Screen) (Object) this);
  }

  @Inject(at = @At("HEAD"), method = {"init(II)V", "removed()V"})
  private void clearSlotTooltipLock(CallbackInfo ci) {
    SlotTooltipLock.getInstance().reset();
  }

}
