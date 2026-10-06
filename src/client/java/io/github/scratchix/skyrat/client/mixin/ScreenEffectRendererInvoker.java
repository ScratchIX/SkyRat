package io.github.scratchix.skyrat.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ScreenEffectRenderer.class)
public interface ScreenEffectRendererInvoker {

    @Invoker("submitFire")
    void skyrat$submitFire(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            TextureAtlasSprite sprite
    );
}