package cn.ussshenzhou.madparticle.particle.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.Optional;
import java.util.OptionalDouble;

/**
 * @author USS_Shenzhou
 */
public class SimpleRenderer {

    final NeoInstancedRenderManager manager;

    public SimpleRenderer(NeoInstancedRenderManager manager) {
        this.manager = manager;
    }

    void doRender(GpuTextureView color, GpuTextureView depth, RenderPipeline pipeline) {
        var encoder = RenderSystem.getDevice().createCommandEncoder();
        manager.prepareCameraUbo();
        var dynamicUbo = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f());

        var pass = encoder.createRenderPass(
                () -> "MadParticle SimpleRenderer",
                color,
                Optional.empty(),
                depth,
                OptionalDouble.empty());
        try (pass) {
            pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
            manager.prepareUniformSampler(pass, dynamicUbo);
            manager.tickVBO.getCurrent().bind(0, pass);
            var ebo = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
            pass.setIndexBuffer(ebo.getBuffer(6).slice(0, 6).buffer(), ebo.type());
            pass.drawIndexed(6, manager.amount, 0, 0, 0);
        }
    }
}
