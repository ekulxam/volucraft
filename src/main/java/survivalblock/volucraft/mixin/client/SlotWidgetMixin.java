package survivalblock.volucraft.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import survivalblock.volucraft.client.render.screen.AmalgamationScreen;
import survivalblock.volucraft.common.Volucraft;

@SuppressWarnings({"UnusedMixin", "unused"})
@Mixin(SlotWidget.class)
public class SlotWidgetMixin {
    @Shadow
    @Final
    private Slot slot;

    @Shadow
    @Final
    protected Minecraft minecraft;

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void noRenderCornerSlots(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (this.minecraft.gui.screen() instanceof AmalgamationScreen && this.slot.getSection() == Slot.Section.INPUT) {
            if (this.slot.index >= 1 && slot.index <= Volucraft.SLOTS) {
                ci.cancel();
            }
        }
    }
}
