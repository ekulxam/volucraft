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
//? if >=26.3 {
package survivalblock.volucraft.mixin.extrude;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.StrictJsonParser;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import survivalblock.volucraft.common.Volucraft;
import survivalblock.volucraft.common.init.VolucraftRegistries;
import survivalblock.volucraft.common.recipe.AmalgamationRecipe;
import survivalblock.volucraft.common.recipe.extrude.ExtrudedRecipes;
import survivalblock.volucraft.common.recipe.extrude.ExtrusionFormula;

import java.io.IOException;
import java.io.Reader;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@SuppressWarnings({"UnusedMixin", "unused"})
@Mixin(ResourceManagerRegistryLoadTask.class)
public abstract class ResourceManagerRegistryLoadTaskMixin<T> extends RegistryLoadTask<T> {
    @Shadow
    @Final
    private ResourceManager resourceManager;
    @Unique
    private static final RegistrationInfo volucraft$MYSTERY = new RegistrationInfo(Optional.empty(), Lifecycle.experimental());

    protected ResourceManagerRegistryLoadTaskMixin() {
        super(null, null, null);
    }

    @ModifyExpressionValue(method = "lambda$load$1", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/thread/ParallelMapTransform;schedule(Ljava/util/Map;Ljava/util/function/BiFunction;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture;"))
    private CompletableFuture<Map<Identifier, RegistryLoadTask.PendingRegistration<T>>> graftAdditional(CompletableFuture<Map<Identifier, RegistryLoadTask.PendingRegistration<T>>> original, @Local(name = "ops") RegistryOps<JsonElement> ops) {
        if (!this.registryKey().equals(Registries.RECIPE)) {
            return original;
        }
        return original.thenCompose(recipes ->
                CompletableFuture.supplyAsync(() -> {
                    Map<RecipeSerializer<?>, ExtrusionFormula.Extruder<?, ?>> result = new HashMap<>();
                    SortedMap<Identifier, Identifier> extruders = new TreeMap<>();
                    volucraft$scanDirectory(this.resourceManager, ExtrusionFormula.FORMULA_LISTER, ops, Identifier.CODEC, extruders);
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
                        result.put(serializer, extruder);
                    });
                    return result;
                }
        ).thenApplyAsync(extruders -> {
            Map<Identifier, PendingRegistration<T>> additions = new HashMap<>();
            BiMap<ResourceKey<Recipe<?>>, ResourceKey<Recipe<?>>> translated = HashBiMap.create();
            for (Map.Entry<Identifier, PendingRegistration<T>> entry : recipes.entrySet()) {
                PendingRegistration<T> pending = entry.getValue();
                Optional<T> maybe = pending.value().left();
                if (maybe.isEmpty()) {
                    continue;
                }
                if (!(maybe.get() instanceof CraftingRecipe recipe)) {
                    continue;
                }

                //noinspection rawtypes
                ExtrusionFormula.Extruder extruder = extruders.get(recipe.getSerializer());
                if (extruder == null) {
                    continue; // not translatable
                }

                //noinspection unchecked
                AmalgamationRecipe amal = extruder.create(recipe);

                if (amal != null) {
                    amal.setTranslatedFrom2D(true);
                    Identifier id = extruder.translate(entry.getKey());
                    ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, extruder.translate(pending.key().identifier()));
                    additions.put(id, (PendingRegistration) makePseudoHolder(key, amal));
                    translated.put((ResourceKey<Recipe<?>>) pending.key(), key);
                }
            }

            recipes.putAll(additions);
            synchronized (((RegistryLoadTaskAccessor<T>) this).volucraft$getRegistryWriteLock()) {
                if (((RegistryLoadTaskAccessor<T>) this).volucraft$getRegistry() instanceof ExtrudedRecipes.RegistryHacking whatIsThis) {
                    whatIsThis.volucraft$setRecipePairs(translated);
                }
            }
            return recipes;
        }));
    }

    @Unique
    private static <T> RegistryLoadTask.PendingRegistration<T> makePseudoHolder(ResourceKey<T> key, T value) {
        Either<T, Exception> noErrors = Either.left(value);
        return new RegistryLoadTask.PendingRegistration<>(key, noErrors, volucraft$MYSTERY);
    }

    @Unique
    private static <T> void volucraft$scanDirectory(
            final ResourceManager manager, final FileToIdConverter lister, final DynamicOps<JsonElement> ops, final Codec<T> codec, final Map<Identifier, T> result
    ) {
        for (Map.Entry<Identifier, Resource> entry : lister.listMatchingResources(manager).entrySet()) {
            Identifier location = entry.getKey();
            Identifier id = lister.fileToId(location);

            try {
                Reader reader = entry.getValue().openAsReader();

                try {
                    codec.parse(ops, StrictJsonParser.parse(reader)).ifSuccess(parsed -> {
                        if (result.putIfAbsent(id, parsed) != null) {
                            throw new IllegalStateException("Duplicate data file ignored with ID " + id);
                        }
                    }).ifError(error -> Volucraft.LOGGER.error("Couldn't parse data file '{}' from '{}': {}", id, location, error));
                } catch (Throwable var13) {
                    if (reader != null) {
                        try {
                            reader.close();
                        } catch (Throwable var12) {
                            var13.addSuppressed(var12);
                        }
                    }

                    throw var13;
                }

                if (reader != null) {
                    reader.close();
                }
            } catch (JsonParseException | IllegalArgumentException | IOException e) {
                Volucraft.LOGGER.error("Couldn't parse data file '{}' from '{}'", id, location, e);
            }
        }
    }
}
//?}