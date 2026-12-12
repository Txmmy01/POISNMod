package de.poisn.mixin;

import de.poisn.NoPumpkinOverlayModule;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public abstract class NoPumpkinOverlayMixin {
    @Inject(method = "submitBlockSprite", at = @At("HEAD"), cancellable = true)
    private static void poisn$hidePumpkinOverlay(TextureAtlasSprite sprite, PoseStack poseStack,
                                                  SubmitNodeCollector submitNodeCollector, int color,
                                                  CallbackInfo ci) {
        if (NoPumpkinOverlayModule.isEnabled()
                && "minecraft:misc/pumpkinblur".equals(
                ((SpriteContentsAccessor) (Object) sprite.contents()).poisn$getId().toString())) {
            ci.cancel();
        }
    }
}
