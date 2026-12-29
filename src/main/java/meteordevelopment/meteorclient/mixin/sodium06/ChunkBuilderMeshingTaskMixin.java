package meteordevelopment.meteorclient.mixin.sodium06;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.Xray;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// Sodium meshes fluids separately from block models. Only override the
// meshing task's fluid-empty check; leave the actual world state untouched.
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.tasks.ChunkBuilderMeshingTask", remap = false)
public abstract class ChunkBuilderMeshingTaskMixin {
    @ModifyExpressionValue(method = "execute", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;isEmpty()Z", remap = false),
        @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;isEmpty()Z", remap = false)
    }, require = 1, remap = false)
    private boolean meteor$skipHiddenFluids(boolean empty, @Local FluidState fluidState,
                                            @Local(ordinal = 0) BlockPos.Mutable blockPos) {
        if (empty || Modules.get() == null) return empty;
        // Use the fluid's block state, matching Meteor's vanilla FluidRendererMixin.
        return Xray.getAlpha(fluidState.getBlockState(), blockPos) == 0;
    }
}
