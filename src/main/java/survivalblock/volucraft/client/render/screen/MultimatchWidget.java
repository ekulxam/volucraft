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
package survivalblock.volucraft.client.render.screen;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if >=26.4
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
//? if <26.4
//import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import survivalblock.volucraft.common.networking.SelectFromMultimatchC2SPayload;
import survivalblock.volucraft.common.recipe.AmalgamationRecipe;

/**
 * @see survivalblock.volucraft.mixin.client.multimatch.AbstractSelectionListMixin
 */
public class MultimatchWidget extends AbstractSelectionList<MultimatchWidget.AssembledEntry> {
    public MultimatchWidget(Minecraft minecraft, int width, int height, int y, int defaultEntryHeight) {
        super(minecraft, width, height, y, defaultEntryHeight);
    }

    public MultimatchWidget withX(int x) {
        this.setX(x);
        return this;
    }

    @Override
    public int getRowWidth() {
        return this.width;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {

    }

    @Override
    protected int scrollBarX() {
        return super.scrollBarX() - 8;
    }

    @Override
    public int addEntry(final AssembledEntry entry) {
        boolean wasActive = this.active;
        boolean wasVisible = this.visible;
        int result = super.addEntry(entry);
        this.active = wasActive;
        this.visible = wasVisible;
        return result;
    }

    @Override
    public void clearEntries() {
        super.clearEntries();
    }

    public static class AssembledEntry extends AbstractSelectionList.Entry<AssembledEntry> {
        public static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");
        public static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/slot_highlight_back");
        private final RecipeHolder<AmalgamationRecipe> reference;
        private final ItemStack assembled;

        public AssembledEntry(RecipeHolder<AmalgamationRecipe> reference, ItemStack assembled) {
            this.reference = reference;
            this.assembled = assembled;
            this.setWidth(18);
        }

        @Override
        //? if >=26.4 {
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
        //?} else {
        /*public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        *///?}
            int x = this.getX();
            int y = this.getY();
            //~ if >=26.4 'RenderPipelines.GUI_TEXTURED' -> 'GuiPipeline.TEXTURED' {
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT, x, y, 18, 18);
            graphics.fakeItem(
                    this.assembled,
                    x + 1,
                    y + 1
            );
            if (hovered) {
                graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, x - 3, y - 3, 24, 24);
            }
            //~}
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            ClientPlayNetworking.send(new SelectFromMultimatchC2SPayload(this.reference));
            return true;
        }
    }
}
