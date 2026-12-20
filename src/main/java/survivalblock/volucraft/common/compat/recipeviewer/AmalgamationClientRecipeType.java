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
package survivalblock.volucraft.common.compat.recipeviewer;

import cc.cassian.rrv.api.recipe.ReliableClientRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import survivalblock.volucraft.common.Volucraft;
import survivalblock.volucraft.common.block.AmalgamationTableBlock;
import survivalblock.volucraft.common.init.VolucraftItems;

public class AmalgamationClientRecipeType implements ReliableClientRecipeType {
    public static final AmalgamationClientRecipeType INSTANCE = new AmalgamationClientRecipeType();
    private static final Identifier ID = Volucraft.id("amalgamation");

    @Override
    public Component getDisplayName() {
        return AmalgamationTableBlock.CONTAINER_TITLE;
    }

    @Override
    public int getDisplayWidth() {
        return 150;
    }

    @Override
    public int getDisplayHeight() {
        return 141;
    }

    @Override
    public @Nullable Identifier getGuiTexture() {
        return null;
    }

    @Override
    public Identifier getId() {
        return ID;
    }

    @Override
    public ItemStack getIcon() {
        return VolucraftItems.AMALGAMATION_TABLE.getDefaultInstance();
    }
}