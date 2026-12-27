package de.nicohanke.emptyshulkerpreview.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix3x2f;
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
        boolean empty = contents == null || contents.stream().noneMatch(item -> !item.isEmpty());

        if (isShulker && empty) {
            var pose = graphics.pose();
            pose.pushMatrix();
            pose.translate(x + 8.0F, y + 8.0F);
            pose.scale(new Matrix3x2f().scaling(0.5F));
            pose.translate(-(x + 8.0F), -(y + 8.0F));
            graphics.renderItem(stack, x, y);
            pose.popMatrix();
        } else {
            graphics.renderItem(stack, x, y);
        }
    }
}
