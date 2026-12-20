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
package survivalblock.volucraft.common.init;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
//? if >=26.2
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.StatFormatter;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
//? if <26.4 {
/*import net.minecraft.world.level.block.SoundType;
*///?} else {
import net.minecraft.world.level.block.sounds.BlockSoundSets;
//?}
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import survivalblock.atmosphere.registrar.BlockRegistrant;
import survivalblock.volucraft.common.Volucraft;
import survivalblock.volucraft.common.block.AmalgamationTableBlock;

public final class VolucraftBlocks {
    private VolucraftBlocks() {
    }

    private static final BlockRegistrant REGISTRANT = new BlockRegistrant(Volucraft.MOD_ID);

    public static final Block AMALGAMATION_TABLE = REGISTRANT.register(
            //~ if >=26.2 '"amalgamation_table"' -> 'Ids.AMALGAMATION_TABLE'
            Ids.AMALGAMATION_TABLE,
            AmalgamationTableBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .strength(10F, 10F)
                    //~ if >=26.4 'SoundType' -> 'BlockSoundSets'
                    .sound(BlockSoundSets.IRON)
    );

    public static final Identifier INTERACT_WITH_AMALGAMATION_TABLE_STAT = Volucraft.makeCustomStat("interact_with_amalgamation_table", StatFormatter.DEFAULT);

    public static void init() {
        //noinspection CodeBlock2Expr
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(output -> {
                    output.insertAfter(Blocks.CRAFTING_TABLE, AMALGAMATION_TABLE);
                });
    }

    //? if >=26.2 {
    public static class Ids {
        public static final BlockItemId AMALGAMATION_TABLE = REGISTRANT.createId("amalgamation_table");
    }
    //?}
}
