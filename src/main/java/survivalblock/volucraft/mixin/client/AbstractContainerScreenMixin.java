/*
 * Copyright (c) 2026-present ekulxam
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package survivalblock.volucraft.mixin.client;

//? if <26.4
//import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
//? if <26.4
//import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
//? if <26.4 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
//?}
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
//? if <26.4 {
/*import org.jspecify.annotations.Nullable;
*///?} else {
import org.objectweb.asm.Opcodes;
//?}
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//? if <26.4 {
/*import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import survivalblock.volucraft.client.render.screen.AmalgamationScreen;
import survivalblock.volucraft.common.Volucraft;

//? if >=26.4 {
import java.util.List;
import java.util.stream.Collectors;
//?}

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    @Shadow
    @Final
    protected AbstractContainerMenu menu;

    //? if >=26.4 {
    @Shadow
    @Final
    private List<SlotGroup> slotGroups;

    @Inject(method = "getHoveredSlot", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;slotGroups:Ljava/util/List;", shift = At.Shift.BEFORE, opcode = Opcodes.GETFIELD), cancellable = true)
    private void get3DSlotInstead(CallbackInfoReturnable<SlotWidget> cir, @Local(name = "mouseX") double x, @Local(name = "mouseY") double y) {
        if (!((AbstractContainerScreen) (Object) this instanceof AmalgamationScreen amal)) {
            return;
        }
        int maybe3D = amal.getHovered3DSlot(x, y, AmalgamationScreen.PICTURE_IN_PICTURE_SCALE, amal.rotation(), null);
        if (maybe3D >= 0) {
            int index = maybe3D + 1;
            Slot target = this.menu.getSlot(index);
            for (SlotGroup slotGroup : this.slotGroups) {
                for (SlotWidget slotWidget : slotGroup.children()) {
                    if (slotWidget.slot() == target) {
                        cir.setReturnValue(slotWidget);
                        return;
                    }
                }
            }
            Volucraft.LOGGER.warn(
                    "Unable to find SlotWidget with slot index {} in screen {}! Available indices: {}",
                    index,
                    amal,
                    this.slotGroups.stream()
                            .collect(
                                    Collectors.toMap(
                                            SlotGroup::getMessage,
                                            b -> b.children()
                                                    .stream()
                                                    .map(SlotWidget::slot)
                                                    .mapToInt(slot -> slot.index)
                                                    .toArray()
                                    )
                            ).toString()
            );
        }
    }
    //?} else {
    /*@Shadow
    @Nullable
    protected Slot hoveredSlot;

    @ModifyExpressionValue(method = "extractSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"), slice = @Slice(to = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;isActive()Z")))
    private boolean noRender(boolean original, @Local(argsOnly = true, name = "slot") Slot slot, @Cancellable CallbackInfo ci) {
        if ((AbstractContainerScreen) (Object) this instanceof AmalgamationScreen) {
            if (slot.index >= 1 && slot.index <= Volucraft.SLOTS) {
                ci.cancel();
            }
        }
        return original;
    }

    @Inject(method = {"extractSlotHighlightBack", "extractSlotHighlightFront"}, at = @At("HEAD"), cancellable = true)
    private void noRender2DHightlightIfAmal(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!((AbstractContainerScreen) (Object) this instanceof AmalgamationScreen)) {
            return;
        }
        if (this.hoveredSlot == null) {
            return;
        }
        if (this.hoveredSlot.index >= 1 && this.hoveredSlot.index <= Volucraft.SLOTS) {
            ci.cancel();
        }
    }

    @Inject(method = "getHoveredSlot", at = @At("HEAD"), cancellable = true)
    private void get3DSlotInstead(double x, double y, CallbackInfoReturnable<Slot> cir) {
        if (!((AbstractContainerScreen) (Object) this instanceof AmalgamationScreen amal)) {
            return;
        }
        int maybe3D = amal.getHovered3DSlot(x, y, AmalgamationScreen.PICTURE_IN_PICTURE_SCALE, amal.rotation(), null);
        if (maybe3D >= 0) {
            cir.setReturnValue(this.menu.getSlot(maybe3D + 1));
        }
    }
    *///?}

    @ModifyReturnValue(method = "getHoveredSlot", at = @At("RETURN"))
    //~ if >=26.4 'Slot ' -> 'SlotWidget '
    private SlotWidget noReturning3DSlotOtherwise(SlotWidget original) {
        if (!((AbstractContainerScreen) (Object) this instanceof AmalgamationScreen)) {
            return original;
        }
        if (original == null) {
            return null;
        }
        //? if >=26.4
        Slot slot = original.slot();
        //~ if >=26.4 'original.index' -> 'slot.index'
        return slot.index > 0 && slot.index <= Volucraft.SLOTS ? null : original;
    }

    /*
    @Inject(method = "extractSlot", at = @At(value = "RETURN"))
    private void addIndex(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (slot.isActive()) {
            Minecraft minecraft = Minecraft.getInstance();
            Font font = minecraft.font;
            String index = String.valueOf(slot.index);
            graphics.text(font, index, slot.x + 8 - (font.width(index) / 2), slot.y + 8 - (font.lineHeight / 2), 0xFFFFFF00);
        }
    }
    */
}
