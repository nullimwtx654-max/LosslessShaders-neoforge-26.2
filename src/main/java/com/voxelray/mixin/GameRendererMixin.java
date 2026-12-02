package com.voxelray.mixin;

import com.voxelray.render.VoxelRayRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks directly into Minecraft 26.2's GameRenderer.renderLevel() right before
 * renderItemInHand(...) so Lossless Shaders runs after the world finishes rendering
 * into mainRenderTarget and before the first-person hand / HUD.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @Inject(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/GameRenderer;renderItemInHand"
            )
    )
    private void voxelray$afterWorldBeforeHand(CallbackInfo ci) {
        VoxelRayRenderer.onRenderLevelAfterWorld((GameRenderer) (Object) this);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void voxelray$onGameRendererClose(CallbackInfo ci) {
        VoxelRayRenderer.shutdownGlResources();
    }
}
