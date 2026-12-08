package com.misterpemodder.shulkerboxtooltip.mixin.client.fabric;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.misterpemodder.shulkerboxtooltip.impl.hook.ContainerScreenDrawTooltip;
import com.misterpemodder.shulkerboxtooltip.impl.hook.ContainerScreenLockTooltip;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Optional;

@Mixin(AbstractContainerScreen.class)
@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public abstract class AbstractContainerScreenMixin implements ContainerScreenDrawTooltip {
//  @Shadow
//  protected abstract @Nullable SlotWidget getHoveredSlot();
//
//  @WrapOperation(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;Z)V"), method = "extractTooltip(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V")
//  private void lockTooltipPosition(GuiGraphicsExtractor graphics, Font font, List<Component> text,
//      Optional<TooltipComponent> data, int x, int y, Identifier backgroundTexture, boolean extraSpaceAfterFirstLine,
//      Operation<Void> original) {
//    var hoveredSlot = this.getHoveredSlot();
//    ItemStack stack = hoveredSlot == null ? null : hoveredSlot.slot().getItem();
//    var self = (ContainerScreenLockTooltip) this;
//    self.shulkerboxtooltip$lockTooltipPosition(graphics, font, text, data, stack, x, y, backgroundTexture, extraSpaceAfterFirstLine, original);
//  }

  @Override
  public void shulkerboxtooltip$renderTooltip(@Nonnull GuiGraphicsExtractor graphics, Font font, List<Component> text,
      Optional<TooltipComponent> image, ItemStack stack, int x, int y, Identifier backgroundTexture, boolean extraSpaceAfterFirstLine,
      Operation<Void> original) {
    original.call(graphics, font, text, image, x, y, backgroundTexture, extraSpaceAfterFirstLine);
  }
}
