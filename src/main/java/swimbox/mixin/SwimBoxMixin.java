package swimbox.mixin;

import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityPose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class SwimBoxMixin {
    @Inject(
        method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void swimbox$render(LivingEntityRenderState state, MatrixStack matrices,
                                OrderedRenderCommandQueue queue, CameraRenderState camera,
                                CallbackInfo ci) {
        // Only visible players in the swimming pose (this includes crawling)
        if (!(state instanceof PlayerEntityRenderState)
                || !state.isInPose(EntityPose.SWIMMING)
                || state.invisible) {
            return;
        }

        float r = state.width / 2.0F;
        float h = state.height;

        queue.submitCustom(matrices, RenderLayers.debugFilledBox(), (entry, buffer) -> {
            // bottom, top
            quad(entry, buffer, -r,0,-r,  r,0,-r,  r,0,r,  -r,0,r);
            quad(entry, buffer, -r,h,-r,  -r,h,r,  r,h,r,  r,h,-r);
            // north, south
            quad(entry, buffer, -r,0,-r,  -r,h,-r,  r,h,-r,  r,0,-r);
            quad(entry, buffer, -r,0,r,  r,0,r,  r,h,r,  -r,h,r);
            // west, east
            quad(entry, buffer, -r,0,-r,  -r,0,r,  -r,h,r,  -r,h,-r);
            quad(entry, buffer, r,0,-r,  r,h,-r,  r,h,r,  r,0,r);
        });

        ci.cancel(); // hide the normal player model, armor and held items
    }

    private static void quad(MatrixStack.Entry entry, VertexConsumer buffer, float... p) {
        for (int i = 0; i < 12; i += 3) {
            buffer.vertex(entry, p[i], p[i + 1], p[i + 2]).color(255, 0, 0, 255);
        }
    }
}
