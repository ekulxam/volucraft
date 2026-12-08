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
package survivalblock.volucraft.mixin.extrude;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.*;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import survivalblock.volucraft.common.Volucraft;
import survivalblock.volucraft.common.init.VolucraftRegistries;
import survivalblock.volucraft.common.recipe.AmalgamationRecipe;
import survivalblock.volucraft.common.recipe.extrude.ExtrudedRecipes;
import survivalblock.volucraft.common.recipe.extrude.ExtrusionFormula;

import java.io.IOException;
import java.io.Reader;
import java.util.*;

@Mixin(RecipeManager.class)
public class RecipeManagerMixin implements ExtrudedRecipes {
    @Unique
    private final BiMap<ResourceKey<Recipe<?>>, ResourceKey<Recipe<?>>> volucraft$recipePairs = HashBiMap.create();
    @Unique
    private static final FileToIdConverter volucraft$FORMULA_LISTER = FileToIdConverter.json(ExtrusionFormula.DIRECTORY);
    @Unique
    private final Map<RecipeSerializer<?>, ExtrusionFormula.Extruder<?, ?>> volucraft$extruders = new HashMap<>();

    @Override
    public BiMap<ResourceKey<Recipe<?>>, ResourceKey<Recipe<?>>> volucraft$getRecipePairs() {
        return this.volucraft$recipePairs;
    }

    //? if <26.3 {
    /*@Shadow
    @Final
    private HolderLookup.Provider registries;

    @Inject(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;", at = @At("HEAD"))
    private void resetRecipePairs(ResourceManager manager, ProfilerFiller profiler, CallbackInfoReturnable<RecipeMap> cir) {
        this.volucraft$recipePairs.clear();
        this.volucraft$extruders.clear();
        SortedMap<Identifier, Identifier> extruders = new TreeMap<>();
        SimpleJsonResourceReloadListener.scanDirectory(manager, volucraft$FORMULA_LISTER, this.registries.createSerializationContext(JsonOps.INSTANCE), Identifier.CODEC, extruders);
        extruders.forEach((id, extruderId) -> {
            ExtrusionFormula.Extruder<?, ?> extruder = VolucraftRegistries.EXTRUDER.getValue(extruderId);
            if (extruder == null) {
                Volucraft.LOGGER.error("No extruder with id {} for serializer {} was found!", extruderId, id);
                return;
            }
            Identifier serializerId = extruder.translateSerializer(id);
            RecipeSerializer<?> serializer = BuiltInRegistries.RECIPE_SERIALIZER.getValue(serializerId);
            if (serializer == null) {
                Volucraft.LOGGER.error("No recipe serializer with id {} was found!", serializerId);
                return;
            }
            this.volucraft$extruders.put(serializer, extruder);
        });
    }

    @SuppressWarnings("DiscouragedShift")
    @Inject(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;", at = @At(value = "INVOKE", target = "Ljava/util/SortedMap;size()I", shift = At.Shift.BEFORE))
    private void translateBasic2DRecipes(ResourceManager manager, ProfilerFiller profiler, CallbackInfoReturnable<RecipeMap> cir, @Local(name = "recipes") SortedMap<Identifier, Recipe<?>> recipes, @Share(value = "translated", namespace = "volucraft")LocalRef<Map<CraftingRecipe, AmalgamationRecipe>> localRef) {
        Map<Identifier, AmalgamationRecipe> additions = new HashMap<>();
        Map<CraftingRecipe, AmalgamationRecipe> translated = new HashMap<>();
        for (Map.Entry<Identifier, Recipe<?>> entry : recipes.entrySet()) {
            if (!(entry.getValue() instanceof CraftingRecipe recipe)) {
                continue;
            }

            //noinspection rawtypes
            ExtrusionFormula.Extruder extruder = this.volucraft$extruders.get(recipe.getSerializer());
            if (extruder == null) {
                continue; // not translatable
            }

            //noinspection unchecked
            AmalgamationRecipe amal = extruder.create(recipe);

            if (amal != null) {
                amal.setTranslatedFrom2D(true);
                additions.put(extruder.translate(entry.getKey()), amal);
                translated.put(recipe, amal);
            }
        }

        localRef.set(translated);
        recipes.putAll(additions);
    }

    @Inject(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;", at = @At("RETURN"))
    private void addToBiMap(ResourceManager manager, ProfilerFiller profiler, CallbackInfoReturnable<RecipeMap> cir, @Local(name = "recipeHolders") List<RecipeHolder<?>> recipeHolders, @Share(value = "translated", namespace = "volucraft")LocalRef<Map<CraftingRecipe, AmalgamationRecipe>> localRef) {
        Map<CraftingRecipe, AmalgamationRecipe> translated = localRef.get();
        Map<Recipe<?>, ResourceKey<Recipe<?>>> ids = new HashMap<>();

        for (RecipeHolder<?> recipeHolder : recipeHolders) {
            var recipe = recipeHolder.value();
            if (recipe instanceof CraftingRecipe || recipe instanceof AmalgamationRecipe) {
                ids.put(recipe, recipeHolder.id());
            }
        }

        for (Map.Entry<CraftingRecipe, AmalgamationRecipe> entry : translated.entrySet()) {
            ResourceKey<Recipe<?>> crafting = ids.get(entry.getKey());
            if (crafting == null) {
                continue;
            }

            ResourceKey<Recipe<?>> amalgamation = ids.get(entry.getValue());
            if (amalgamation == null) {
                continue;
            }

            this.volucraft$recipePairs.put(crafting, amalgamation);
        }
    }
    *///?} else {
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderLookup$Provider;lookupOrThrow(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/HolderLookup$RegistryLookup;", shift = At.Shift.AFTER))
    private void buildRecipePairs(HolderLookup.Provider registries, CallbackInfo ci) {
        this.volucraft$recipePairs.clear();
        this.volucraft$extruders.clear();
        SortedMap<Identifier, Identifier> extruders = new TreeMap<>();
        scanDirectory(a, volucraft$FORMULA_LISTER, registries.createSerializationContext(JsonOps.INSTANCE), Identifier.CODEC, extruders);
        extruders.forEach((id, extruderId) -> {
            ExtrusionFormula.Extruder<?, ?> extruder = VolucraftRegistries.EXTRUDER.getValue(extruderId);
            if (extruder == null) {
                Volucraft.LOGGER.error("No extruder with id {} for serializer {} was found!", extruderId, id);
                return;
            }
            Identifier serializerId = extruder.translateSerializer(id);
            RecipeSerializer<?> serializer = BuiltInRegistries.RECIPE_SERIALIZER.getValue(serializerId);
            if (serializer == null) {
                Volucraft.LOGGER.error("No recipe serializer with id {} was found!", serializerId);
                return;
            }
            this.volucraft$extruders.put(serializer, extruder);
        });
    }
    //?}
}
