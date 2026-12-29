package meteordevelopment.meteorclient.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.Xray;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.chunk.BlockBufferAllocatorStorage;
import net.minecraft.client.render.chunk.SectionBuilder;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import java.util.Map;

@Mixin(SectionBuilder.class)
public abstract class SectionBuilderMixin {
    // Change the destination buffer only. The original model layer must still
    // be passed to getQuads so multipart and modded models retain their geometry.
    @WrapOperation(method = {"compile", "build"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/SectionCompiler;getOrBeginLayer(Ljava/util/Map;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/BufferBuilder;", ordinal = 1, remap = false),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/render/chunk/SectionBuilder;beginBufferBuilding(Ljava/util/Map;Lnet/minecraft/client/render/chunk/BlockBufferAllocatorStorage;Lnet/minecraft/client/render/RenderLayer;)Lnet/minecraft/client/render/BufferBuilder;", ordinal = 1, remap = false)
    }, remap = false, require = 0)
    private BufferBuilder meteor$translucentBlockBuffer(SectionBuilder instance, Map<RenderLayer, BufferBuilder> buffers, BlockBufferAllocatorStorage storage, RenderLayer layer, Operation<BufferBuilder> original, @Local BlockState state, @Local(ordinal = 2) BlockPos pos) {
        return original.call(instance, buffers, storage, meteor$opacityLayer(state, pos, layer));
    }

    @WrapOperation(method = {"compile", "build"}, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/SectionCompiler;getOrBeginLayer(Ljava/util/Map;Lnet/minecraft/client/renderer/SectionBufferBuilderPack;Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/BufferBuilder;", ordinal = 0, remap = false),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/render/chunk/SectionBuilder;beginBufferBuilding(Ljava/util/Map;Lnet/minecraft/client/render/chunk/BlockBufferAllocatorStorage;Lnet/minecraft/client/render/RenderLayer;)Lnet/minecraft/client/render/BufferBuilder;", ordinal = 0, remap = false)
    }, remap = false, require = 0)
    private BufferBuilder meteor$translucentFluidBuffer(SectionBuilder instance, Map<RenderLayer, BufferBuilder> buffers, BlockBufferAllocatorStorage storage, RenderLayer layer, Operation<BufferBuilder> original, @Local BlockState state, @Local(ordinal = 2) BlockPos pos) {
        return original.call(instance, buffers, storage, meteor$opacityLayer(state.getFluidState().getBlockState(), pos, layer));
    }

    private static RenderLayer meteor$opacityLayer(BlockState state, BlockPos pos, RenderLayer layer) {
        if (Modules.get() == null) return layer;
        int alpha = Xray.getAlpha(state, pos);
        return alpha > 0 && alpha < 255 ? RenderLayer.getTranslucent() : layer;
    }
}
