package de.nicohanke.emptyshulkerpreview.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.misterpemodder.shulkerboxtooltip.impl.renderer.BasePreviewRenderer")
public abstract class BasePreviewRendererMixin {
    @Redirect(
        method = "drawItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;II)V"
        )
    )
    private void emptyShulkerPreview$scaleEmptyShulker(GuiGraphics graphics, ItemStack stack, int x, int y) {
        boolean isShulker = stack.getItem() instanceof BlockItem blockItem
            && blockItem.getBlock() instanceof ShulkerBoxBlock;
        var contents = stack.get(DataComponents.CONTAINER);

        if (isShulker && (contents == null || contents.isEmpty())) {
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(x + 8.0, y + 8.0, 0.0);
            pose.scale(0.5F, 0.5F, 1.0F);
            pose.translate(-(x + 8.0), -(y + 8.0), 0.0);
            graphics.renderItem(stack, x, y);
            pose.popPose();
        } else {
            graphics.renderItem(stack, x, y);
        }
    }
}
