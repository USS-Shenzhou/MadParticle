package cn.ussshenzhou.madparticle.particle.render;

import cn.ussshenzhou.madparticle.MadParticle;
import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.platform.*;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import java.util.Optional;

/**
 * @author USS_Shenzhou
 */
@EventBusSubscriber(Dist.CLIENT)
public class ModRenderPipelines {

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(INSTANCED_COMMON_DEPTH);
        event.registerPipeline(INSTANCED_COMMON_BLEND);
        event.registerPipeline(INSTANCED_OIT);
        event.registerPipeline(INSTANCED_OIT_POST);
        event.registerOitPipelineSet(INSTANCED_VANILLA_OIT);
    }

    public static final VertexFormat INSTANCED_VERTEX_FORMAT = VertexFormat.builder(1)
            .addAttribute("instanceXYZRoll", GpuFormat.RGBA32_FLOAT)
            .addAttribute("prevInstanceXYZRoll", GpuFormat.RGBA32_FLOAT)
            .addAttribute("instanceUV", GpuFormat.RGBA16_FLOAT)
            .addAttribute("instanceColor", GpuFormat.RGBA16_FLOAT)
            .addAttribute("sizeExtraLight", GpuFormat.RG16_FLOAT)
            .addAttribute("instanceUV2", GpuFormat.R32_UINT)
            .build();

    public static final BindGroupLayout CAMERA_CORRECTION = BindGroupLayout.builder().withUniform("CameraCorrection", UniformType.UNIFORM_BUFFER).build();

    public static final RenderPipeline.Snippet INSTANCED_SNIPPET = RenderPipeline.builder()
            .withVertexShader(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_particle"))

            .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
            .withBindGroupLayout(CAMERA_CORRECTION)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)

            .withVertexBinding(0, INSTANCED_VERTEX_FORMAT)

            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withPolygonMode(PolygonMode.FILL)
            .withCull(true)
            .buildSnippet();

    public static final RenderPipeline INSTANCED_COMMON_DEPTH = RenderPipeline.builder(INSTANCED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_common"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_particle_common"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true))
            .build();

    public static final RenderPipeline INSTANCED_COMMON_BLEND = RenderPipeline.builder(INSTANCED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_common_blend"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_particle_common"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    public static final RenderPipeline INSTANCED_OIT = RenderPipeline.builder(INSTANCED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_oit"))
            .withFragmentShader(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_particle_oit"))
            .withColorTargetState(0, new ColorTargetState(Optional.of(BlendFunction.ADDITIVE), GpuFormat.RGBA16_FLOAT, ColorTargetState.WRITE_ALL))
            .withColorTargetState(1, new ColorTargetState(Optional.of(new BlendFunction(BlendFactor.ZERO, BlendFactor.ONE_MINUS_SRC_COLOR)), GpuFormat.R16_UNORM, ColorTargetState.WRITE_ALL))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    public static final VertexFormat OIT_POST_VERTEX_FORMAT = VertexFormat.builder(0)
            .addAttribute("Position", GpuFormat.RG32_FLOAT)
            .addAttribute("UV0", GpuFormat.RG32_FLOAT)
            .build();

    public static final BindGroupLayout ACCUM = BindGroupLayout.builder().withUniform("accum", UniformType.COMBINED_IMAGE_SAMPLER).build();
    public static final BindGroupLayout REVEAL = BindGroupLayout.builder().withUniform("reveal", UniformType.COMBINED_IMAGE_SAMPLER).build();

    public static final RenderPipeline INSTANCED_OIT_POST = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_oit_post"))
            .withVertexShader(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_particle_oit_post"))

            .withVertexBinding(0, OIT_POST_VERTEX_FORMAT)

            .withFragmentShader(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_particle_oit_post"))
            .withBindGroupLayout(ACCUM)
            .withBindGroupLayout(REVEAL)
            .withColorTargetState(0, new ColorTargetState(Optional.of(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA)), GpuFormat.RGBA8_UNORM, ColorTargetState.WRITE_ALL))
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withPolygonMode(PolygonMode.FILL)
            .build();

    public static final OitPipelineSet INSTANCED_VANILLA_OIT = OitPipelineSet.builder(
                    Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced"),
                    RenderPipeline.builder(INSTANCED_SNIPPET)
                            .withFragmentShader(Identifier.fromNamespaceAndPath(MadParticle.MOD_ID, "instanced_particle_common"))
            ).build();
}
