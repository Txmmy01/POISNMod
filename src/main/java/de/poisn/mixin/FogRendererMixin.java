package de.poisn.mixin;

import de.poisn.PoisnModules;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void poisn$clearLiquidFog(Camera camera, int renderDistanceInChunks,
                                      DeltaTracker deltaTracker, float darkenWorldAmount,
                                      ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        FogData fog = cir.getReturnValue();
        if (fog == null || camera.getFluidInCamera() == null) return;

        String fluid = camera.getFluidInCamera().toString();
        boolean clear = ("WATER".equals(fluid) && PoisnModules.isClearWater())
                || ("LAVA".equals(fluid) && PoisnModules.isClearLava());
        if (clear) {
            fog.environmentalStart = 0.0F;
            fog.environmentalEnd = renderDistanceInChunks * 16.0F;
        }
    }
}
