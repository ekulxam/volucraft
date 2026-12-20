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
package survivalblock.volucraft.client.render;

//? if >=26.4
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
//~ if >=26.3 'blaze3d.pipeline' -> 'renderpearl.api.pipeline' {
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
//~}
//? if >=26.4 {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?} else {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
*///?}
//~ if >=26.3 'blaze3d.platform' -> 'renderpearl.api.pipeline'
import com.mojang.renderpearl.api.pipeline.CompareOp;
//? if >=26.4
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
//? if >=26.2
import net.minecraft.client.renderer.BindGroupLayouts;
//? if <26.4 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
import net.minecraft.client.renderer.pipeline.RenderPipelines;
//?}
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import survivalblock.volucraft.common.Volucraft;

import java.util.function.BiFunction;
import java.util.function.Function;

public class CubeModel extends Model<CubeModel.State> {
    private static final RenderPipeline CUBE_OPAQUE;
    private static final RenderPipeline CUBE_TRANSLUCENT;
    private static final BiFunction<Identifier, Boolean, RenderType> CUBE;

    public CubeModel(ModelPart root, Function<Identifier, RenderType> renderTypeFunction) {
        super(root, renderTypeFunction);
    }

    public CubeModel(ModelPart root) {
        this(root, texture -> CUBE.apply(texture, false));
    }

    public static RenderType renderType(Identifier texture, boolean opaque) {
        return CUBE.apply(texture, opaque);
    }

    public static RenderType renderType(Identifier texture, int argb) {
        return renderType(texture, isOpaque(argb));
    }

    public static boolean isOpaque(int argb) {
        return (argb >>> 24 & 0xFF) == 255;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9F, 0.0F, -9F, 18.0F, 18.0F, 18.0F), PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    static {
        //? if >=26.4 {
        RenderPipeline.Snippet ENTITY_NO_LIGHTMAP_SNIPPET = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withVertexShader("core/entity")
                .withFragmentShader("core/entity")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexBinding(0, DefaultVertexFormat.ENTITY)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withDepthStencilState(DepthStencilState.DEFAULT)
                .buildSnippet();
        RenderPipeline.Snippet ENTITY_SNIPPET = RenderPipeline.builder(ENTITY_NO_LIGHTMAP_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.LIGHTING)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                .buildSnippet();
        //?}
        Function<Boolean, RenderPipeline> pipelines = opaque ->
                //? if <26.4 {
                /*RenderPipelines.register(
                        RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
                *///?} else {
                        RenderPipeline.builder(ENTITY_SNIPPET)
                //?}
                            .withLocation(Volucraft.id("pipeline/cube_" + (opaque ? "opaque" : "translucent")))
                            .withShaderDefine("ALPHA_CUTOUT", 0.1F)
                            .withShaderDefine("PER_FACE_LIGHTING")
                            //? if >=26.2 {
                            .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
                            //?} else {
                            /*.withSampler("Sampler1")
                            *///?}
                            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                            .withCull(false)
                            //~ if >=26.2 'LESS_THAN_OR_EQUAL' -> 'GREATER_THAN_OR_EQUAL'
                            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, opaque))
                            .build()
                //? if <26.4
                //)
                ;
        CUBE_OPAQUE = pipelines.apply(true);
        CUBE_TRANSLUCENT = pipelines.apply(false);

        CUBE = Util.memoize((texture, opaque) -> {
            //~ if >=26.4 'builder(opaque' -> 'builder(_ -> opaque'
            RenderSetup state = RenderSetup.builder(_ -> opaque ? CUBE_OPAQUE : CUBE_TRANSLUCENT)
                    .withTexture("Sampler0", texture)
                    .useOverlay()
                    .useLightmap()
                    .affectsCrumbling()
                    .sortOnUpload()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup();
            return RenderType.create("volucraft:cube", state);
        });
    }

    public static final class State {
        @SuppressWarnings("InstantiationOfUtilityClass")
        public static final State INSTANCE = new State();

        private State() {
        }
    }
}
