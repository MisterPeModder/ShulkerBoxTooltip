package com.misterpemodder.shulkerboxtooltip.impl.provider;

import com.misterpemodder.shulkerboxtooltip.ShulkerBoxTooltip;
import com.misterpemodder.shulkerboxtooltip.api.PreviewContext;
import com.misterpemodder.shulkerboxtooltip.api.PreviewType;
import com.misterpemodder.shulkerboxtooltip.api.ShulkerBoxTooltipApi;
import com.misterpemodder.shulkerboxtooltip.api.color.ColorKey;
import com.misterpemodder.shulkerboxtooltip.api.provider.BlockEntityPreviewProvider;
import com.misterpemodder.shulkerboxtooltip.api.provider.PreviewProvider;
import com.misterpemodder.shulkerboxtooltip.impl.config.Configuration.EnderChestSyncType;
import com.misterpemodder.shulkerboxtooltip.impl.hook.EnderChestScreenDetector;
import com.misterpemodder.shulkerboxtooltip.impl.network.message.C2SEnderChestUpdateRequest;
import com.misterpemodder.shulkerboxtooltip.impl.network.message.C2SMessages;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EnderChestPreviewProvider implements PreviewProvider {
  @Override
  public List<ItemStack> getInventory(PreviewContext context) {
    Player owner = context.owner();

    if (owner == null)
      return Collections.emptyList();

    // While the ender chest screen is open, the menu holds the live contents.
    // The cache is only updated on screen close, so use the open menu instead.
    List<ItemStack> openItems = this.getOpenEnderChestItems();

    if (openItems != null)
      return openItems;

    // Use server-synced inventory when available
    if (this.isServerIntegrationActive()) {
      PlayerEnderChestContainer inventory = owner.getEnderChestInventory();
      int size = inventory.getContainerSize();
      List<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);

      for (int i = 0; i < size; ++i)
        items.set(i, inventory.getItem(i).copy());
      return items;
    }

    // Fall back to the client-side cache
    return EnderChestCache.INSTANCE.getItems(owner.registryAccess());
  }

  @Override
  public int getInventoryMaxSize(PreviewContext context) {
    Player owner = context.owner();

    return owner == null ? 0 : owner.getEnderChestInventory().getContainerSize();
  }

  @Override
  public boolean shouldDisplay(PreviewContext context) {
    Player owner = context.owner();

    if (owner == null) {
      return false;
    }

    List<ItemStack> openItems = this.getOpenEnderChestItems();

    if (openItems != null)
      return !openItems.isEmpty();

    if (this.isServerIntegrationActive()) {
      return !owner.getEnderChestInventory().isEmpty();
    }
    return EnderChestCache.INSTANCE.hasCachedItems(owner.registryAccess());
  }

  @Override
  @Environment(EnvType.CLIENT)
  public ColorKey getWindowColorKey(PreviewContext context) {
    return ColorKey.ENDER_CHEST;
  }

  @Override
  public void onInventoryAccessStart(PreviewContext context) {
    if (this.isServerIntegrationActive()
        && ShulkerBoxTooltip.config.server.enderChestSyncType == EnderChestSyncType.PASSIVE
        // this method may be called when not in a world, so we need to check if we can send packets
        && Minecraft.getInstance().getConnection() != null) {
      C2SMessages.ENDER_CHEST_UPDATE_REQUEST.sendToServer(new C2SEnderChestUpdateRequest());
    }
  }

  @Override
  public List<Component> addTooltip(PreviewContext context) {
    if (this.isServerIntegrationActive() || EnderChestCache.INSTANCE.hasCachedInventory()
        || EnderChestScreenDetector.INSTANCE.getOpenEnderChestContainer() != null) {
      if (ShulkerBoxTooltipApi.getCurrentPreviewType(this.isFullPreviewAvailable(context)) == PreviewType.FULL)
        return Collections.emptyList();
      return BlockEntityPreviewProvider.getItemCountTooltip(new ArrayList<>(), this.getInventory(context));
    }
    Style style = Style.EMPTY.withColor(ChatFormatting.GRAY);
    return List.of(Component.translatable("container.shulkerbox.no_cache").setStyle(style));
  }

  /**
   * Returns the contents of the ender chest screen that is currently open, or {@code null} if no
   * ender chest screen is open.
   */
  @Nullable
  private List<ItemStack> getOpenEnderChestItems() {
    Container container = EnderChestScreenDetector.INSTANCE.getOpenEnderChestContainer();

    if (container == null)
      return null;

    int size = container.getContainerSize();
    List<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);

    for (int i = 0; i < size; ++i)
      items.set(i, container.getItem(i).copy());
    return items;
  }

  private boolean isServerIntegrationActive() {
    return ShulkerBoxTooltip.config.preview.serverIntegration && ShulkerBoxTooltip.config.server.clientIntegration
           && ShulkerBoxTooltip.config.server.enderChestSyncType != EnderChestSyncType.NONE;
  }
}
