/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.Xray;
import meteordevelopment.meteorclient.systems.modules.render.BreakIndicators;
import meteordevelopment.meteorclient.systems.modules.render.NoRender;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRenderManager.class)
public abstract class BlockRenderManagerMixin {
    // NeoForge adds a ModelData/RenderType overload that bypasses the vanilla model hooks.
    @Inject(method = "renderBatched", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void meteor$skipHiddenNeoForgeBlocks(CallbackInfo info, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos) {
        if (Modules.get() != null && Xray.getAlpha(state, pos) == 0) info.cancel();
    }

    // Apply alpha at the dispatcher, before either NeoForge lighting pipeline emits vertices.
    @ModifyVariable(method = "renderBatched", at = @At("HEAD"), argsOnly = true, remap = false, require = 0)
    private VertexConsumer meteor$applyNeoForgeAlpha(VertexConsumer original, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos) {
        if (Modules.get() == null) return original;
        int alpha = Xray.getAlpha(state, pos);
        if (alpha <= 0 || alpha >= 255) return original;

        return new VertexConsumerWrapper(original) {
            @Override
            public VertexConsumer color(int red, int green, int blue, int originalAlpha) {
                parent.color(red, green, blue, Math.min(originalAlpha, alpha));
                return this;
            }
        };
    }

    @Inject(method = "renderDamage", at = @At("HEAD"), cancellable = true)
    private void renderDamage(BlockState state, BlockPos pos, BlockRenderView world, MatrixStack matrix, VertexConsumer vertexConsumer, CallbackInfo info) {
        if (Modules.get().isActive(BreakIndicators.class) || Modules.get().get(NoRender.class).noBlockBreakOverlay()) info.cancel();
    }
}
