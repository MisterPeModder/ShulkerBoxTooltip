package com.misterpemodder.shulkerboxtooltip.impl.config.gui.entry;

import com.misterpemodder.shulkerboxtooltip.impl.config.gui.ConfigCategoryTab;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Environment(EnvType.CLIENT)
public final class CategoryTitleConfigEntry extends ConfigEntry {
  private final FocusableTextWidget widget;

  public CategoryTitleConfigEntry(ConfigCategoryTab<?> tab, Component label) {
    super();
    this.widget = FocusableTextWidget.builder(label, tab.getMinecraft().font).alwaysShowBorder(false).backgroundFill(
        FocusableTextWidget.BackgroundFill.ON_FOCUS).build();
  }

  @NotNull
  @Override
  public List<? extends NarratableEntry> narratables() {
    return List.of(this.widget);
  }

  @Override
  public void extractContent(GuiGraphicsExtractor guiGraphics, boolean hovered) {
    this.widget.setPosition(this.getContentXMiddle(), this.getContentY() + 5);
    this.widget.extractRenderState(guiGraphics);
  }

  @NotNull
  @Override
  public List<? extends GuiEventListener> children() {
    return List.of();
  }
}
