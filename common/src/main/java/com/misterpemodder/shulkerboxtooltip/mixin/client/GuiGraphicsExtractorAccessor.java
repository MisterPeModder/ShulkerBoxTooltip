package com.misterpemodder.shulkerboxtooltip.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsExtractorAccessor {
  @Accessor
  void setDeferredTooltip(@Nullable Runnable deferredTooltip);
}
