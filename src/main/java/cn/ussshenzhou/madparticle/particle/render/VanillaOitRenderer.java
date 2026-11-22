package cn.ussshenzhou.madparticle.particle.render;

import cn.ussshenzhou.madparticle.MadParticleConfig;
import cn.ussshenzhou.madparticle.particle.enums.TranslucentMethod;
import cn.ussshenzhou.t88.config.ConfigHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.PrepareRenderBuffersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * @author USS_Shenzhou
 */
public class VanillaOitRenderer {

    final NeoInstancedRenderManager manager;
    GpuBufferSlice dynamicUbo;

    public VanillaOitRenderer(NeoInstancedRenderManager manager) {
        this.manager = manager;
        NeoForge.EVENT_BUS.register(this);
    }

    boolean on() {
        return manager.amount != 0
                && ConfigHelper.getConfigRead(MadParticleConfig.class).translucentMethod == TranslucentMethod.VANILLA_OIT
                && Minecraft.getInstance().gameRenderer.useImprovedTransparency();
    }

    @SubscribeEvent
    public void prepare(PrepareRenderBuffersEvent event) {
        if (!on()) {
            return;
        }
        dynamicUbo = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(1, 1, 1, 1), new Vector3f(), new Matrix4f());
        RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        manager.prepareCameraUbo();
    }

    @SubscribeEvent
    public void render(RenderLevelStageEvent.OitTranslucent event) {
        if (!on()) {
            return;
        }
        var pass = event.getRenderPass();
        pass.setPipeline(RenderSystem.getCompiledPipeline(ModRenderPipelines.INSTANCED_VANILLA_OIT.getPipeline(event.getOitStage())));
        manager.prepareUniformSampler(pass, dynamicUbo);
        manager.tickVBO.getCurrent().bind(0, pass);
        var ebo = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        pass.setIndexBuffer(ebo.getBuffer(), ebo.type());
        pass.drawIndexed(6, manager.amount, 0, 0, 0);
    }
}
