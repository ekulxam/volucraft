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
package survivalblock.volucraft.client;

import com.google.common.reflect.Reflection;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import survivalblock.volucraft.client.compat.config.VolucraftClientConfig;
import survivalblock.volucraft.client.render.CubeModel;
import survivalblock.volucraft.client.render.CubeOfSlotsRenderer;
import survivalblock.volucraft.client.render.screen.AmalgamationScreen;
import survivalblock.volucraft.client.render.screen.GameCubeScreen;
import survivalblock.volucraft.common.Volucraft;
import survivalblock.volucraft.common.init.VolucraftMenuTypes;
import survivalblock.volucraft.common.menu.AmalgamationMenu;
import survivalblock.volucraft.common.networking.CancelMultimatchS2CPayload;
import survivalblock.volucraft.common.networking.MultimatchS2CPayload;

import java.util.Objects;

public class VolucraftClient implements ClientModInitializer {
    public static final ModelLayerLocation CUBE = new ModelLayerLocation(Volucraft.id("cube"), "main");

    @SuppressWarnings("PointlessBooleanExpression")
    public static boolean debugSlotSelector = false && FabricLoader.getInstance().isDevelopmentEnvironment();

    @Override
    public void onInitializeClient() {
        VolucraftClientConfig.init();
        ModelLayerRegistry.registerModelLayer(CUBE, CubeModel::createBodyLayer);
        PictureInPictureRendererRegistry.register(CubeOfSlotsRenderer::new);

        Reflection.initialize(CubeModel.class);

        //? if <=26.4 {
        /*// compiler got mad at me
        //noinspection RedundantTypeArguments
        MenuScreens.<AmalgamationMenu, AmalgamationScreen>register(
                VolucraftMenuTypes.AMALGAMATING,
                (menu, inventory, title) ->
                        inventory.player.getRandom().nextFloat() < 0.1F
                                ? new GameCubeScreen(menu, inventory, title)
                                : new AmalgamationScreen(menu, inventory, title)
        );
        *///?} else {
        //noinspection NullableProblems
        Registry.register(
                (WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN,
                Objects.requireNonNull(BuiltInRegistries.MENU.getKey(VolucraftMenuTypes.AMALGAMATING)),
                new MenuScreens.ScreenConstructor<AmalgamationMenu, AmalgamationScreen>() {
                    @Override
                    public AmalgamationScreen create(AmalgamationMenu menu, Inventory inventory, Component title) {
                        return inventory.player.getRandom().nextFloat() < 0.1F
                                        ? new GameCubeScreen(menu, inventory, title)
                                        : new AmalgamationScreen(menu, inventory, title);
                    }
                }
        );
        //?}

        //~ if >=26.2 'client().screen' -> 'client().gui.screen()' {
        ClientPlayNetworking.registerGlobalReceiver(CancelMultimatchS2CPayload.ID, (_, context) -> {
            //noinspection resource
            if (!(context.player().containerMenu instanceof AmalgamationMenu) || !(context.client().gui.screen() instanceof AmalgamationScreen screen)) {
                return;
            }
            screen.clearMatches();
        });

        ClientPlayNetworking.registerGlobalReceiver(MultimatchS2CPayload.ID, (payload, context) -> {
            //noinspection resource
            if (!(context.player().containerMenu instanceof AmalgamationMenu) || !(context.client().gui.screen() instanceof AmalgamationScreen screen)) {
                return;
            }
            screen.addToMatches(payload.castMatches());
        });
        //~}
    }
}
