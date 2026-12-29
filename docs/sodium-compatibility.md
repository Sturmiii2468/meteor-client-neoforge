# Sodium compatibility — Minecraft 1.21.1 (NeoForge)

The optional chunk-rendering mixins in `mixin/sodium06` are shared by the following releases; the package name is retained for compatibility.

| Sodium version | Status at introduction of the version policy |
| --- | --- |
| Not installed | Existing NeoForge renderer |
| 0.6.13 | Existing adapter previously tested in-game |
| 0.8.13 | Source hooks checked; runtime validation required |
| 0.8.15 | Source hooks checked; runtime validation required |
| Other releases (including betas) | Adapter disabled; Xray and WallHack unavailable |

The adapter is selected using NeoForge's installed mod metadata, not the filename of the jar. No Sodium dependency is bundled or required.

## Upgrade procedure

Compare the candidate Sodium sources with the last supported release:

- `BlockRenderer.renderModel(BakedModel, BlockState, BlockPos, BlockPos)`
- `BlockOcclusionCache.shouldDrawSide(BlockState, BlockGetter, BlockPos, Direction)`
- `ChunkBuilderMeshingTask.execute`: the fluid-state emptiness check, fluid state local and first mutable block-position local.
- `AbstractBlockRenderContext.isFaceCulled`: ensure it continues to call the occlusion cache.

Source references: [0.6.13](https://github.com/CaffeineMC/sodium/tree/mc1.21.1-0.6.13), [0.8.13](https://github.com/CaffeineMC/sodium/tree/mc1.21.1-0.8.13), [0.8.15](https://github.com/CaffeineMC/sodium/tree/mc1.21.1-0.8.15).

Required injections report target mismatches rather than silently accepting missing hooks. Only add an exact release to SodiumCompatibility after checking its hooks; record runtime validation separately.

## Manual regression tests

Use separate client profiles with no Sodium and each supported Sodium release (only one Sodium jar at a time). Install the NeoForge and other dependency versions required by the chosen Sodium release. First test without shaders or other renderer add-ons.

1. Launch successfully and inspect latest.log for the adapter-selection message or mixin errors.
2. In a private test world, check Xray against solid blocks, liquids, and enclosed whitelisted blocks.
3. Toggle Xray off and confirm normal terrain returns. Repeat after reloading chunks.
4. Verify vanilla partial opacity without Sodium; with Sodium opacity remains forced to zero.
5. Exercise WallHack, Light Overlay and Block ESP for regressions.
6. With an unlisted Sodium release, confirm the compatibility warning and blocked Xray/WallHack activation rather than applying these chunk hooks.

Successful builds and source matching do not prove visual correctness. Do not mark new versions as runtime-tested until these tests pass.
