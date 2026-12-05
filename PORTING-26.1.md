# 26.1.2 Fabric Port — Working Log

Branch `26.1-fabric`, from upstream `main` (Create: Power Loader 2.0.5, NeoForge 1.21.1, Create 6). Goal: Power Loader
on **Fabric 26.1.2**, running on **Create Fly** (our fork at `../Create-Fly`, branch `26.1`), alongside the other ports.

Licence: MIT (Lysine), code and assets. Push or release only when the user asks.

This file tracks the port's state so work can resume across sessions. Update it as you go.

## Starting point

| | |
|---|---|
| Upstream | `github.com/hlysine/create_power_loader` (`upstream`); fork `alec-scott/create_power_loader` (`origin`), branch `26.1-fabric` |
| Base branch | `main` (NeoForge 1.21.1, Registrate, ~60 Java files, 1 mixin config with a plugin) |
| Fabric reference | upstream's old 1.20.1 Fabric branch used Porting Lib's chunk manager; it was used only for idioms |
| Create | Create Fly jar from `../Create-Fly/build/libs/create-fly-26.1.2-6.0.9-4.jar` (`create_fly_jar` in `gradle.properties`) |

Three ports at once, as for the other ports:
1. **NeoForge → Fabric** (Registrate dropped; direct registration).
2. **Minecraft 1.21.1 → 26.1.2.**
3. **Create → Create Fly** (`com.zurrtum.create`, client under `com.zurrtum.create.client.*`).

## Building and testing

```sh
export JAVA_HOME=<JDK 25>
./gradlew compileJava --console=plain
./gradlew build -x test --console=plain      # build/libs/create_power_loader-2.0.5+fabric-mc26.1.2.jar
./gradlew runGameTest --console=plain        # headless server game tests (src/gametest), ~15 s
```

Build Create Fly first (`sh ./gradlew build` in `../Create-Fly`). `porting-tools/` is copied from create-new-age;
`porting-tools/cpl-create-map.tsv` is the import map used for the Create → Create Fly rename.

### Game tests (`src/gametest`, mod id `create_power_loader_gametest`)

Fabric's game test runner uses vanilla's GameTestServer: no world save, no EULA file (Loom's `eula` option and
`acceptGameTestEula` are deliberately not used). Current results: **5/5 pass**.

| Test | Checks |
|---|---|
| `mixinsApplied` | `Train` implements `CPLTrain`, `GlobalStation` implements `CPLGlobalStation` |
| `dataLoaded` | both recipes and the recipe advancement load |
| `andesiteLoaderForcesChunks`, `brassLoaderForcesChunks` | creative motor (256 RPM) → loader owns its chunk in `ForcedChunksData` and the chunk has a `create_power_loader:chunk_loader` ticket; `ForcedChunksData` codec round-trips; motor removed → owner and ticket are gone after the grace period |
| (Fabric's own) | — |

A mutation check (motor at 0 RPM) makes both loader tests fail, so they do test the loader.

### Dedicated test server (2026-12-05, `Documents/railways-test-server`, full pack incl. Steam 'n' Rails)

Boots with no Power Loader errors. Andesite and brass loaders on 256 RPM creative motors keep their chunk loaded
after `/forceload remove`; after a server restart both chunks are loaded and the loaders active again (tickets
restored from `dimensions/<dim>/data/create_power_loader/forced_chunks.dat`); removing the motor or breaking the loader
releases the chunk and empties the save data. Test pitfall: `/data merge … {ScrollValue:n}` on a placed creative motor
does not change its running speed (no callback); use `setblock … {ScrollValue:n}`. Client checklist:
`../port-testing/power-loader.md`, test area `/function pt:cpl` in `port-tests-claude`.

## Decisions

- **Chunk tickets** (`content/ChunkTickets.java`): NeoForge's `TicketController` is replaced by a vanilla
  `TicketType` registered as `create_power_loader:chunk_loader` (no timeout; loading + simulation + keep dimension
  active; radius 2, as `/forceload`). Vanilla tickets have no owner and equal tickets on one chunk merge, so owners
  (loader `BlockPos`, or contraption/train/station `UUID`) are reference-counted. Owners persist in a `SavedData`
  (`data/create_power_loader_forced_chunks.dat` per level); on level load the tickets are re-added and on the first tick
  `ChunkLoadManager.validateTickets` runs, which matches NeoForge's validation callback.
- **Registration**: direct `Registry.register`, no Registrate. Block entity types use `FabricBlockEntityTypeBuilder`
  (`BlockEntitySupplier` is private in 26.1). The creative tab uses `FabricCreativeModeTab`. Upstream placed the tab after
  Create's palettes; that ordering is dropped.
- **Config**: Create Fly's catnip `ConfigBase`, file `config/create_power_loader/server.json`. Not synced to clients
  (the client only uses it for the goggle/tooltip speed requirement).
- **Mixins** retargeted to Create Fly's codec save paths: `Train` (`encode`/`decode` + `ValueOutput`/`ValueInput`
  write/read + `tick(Level)`), `GlobalStation` (codec, ValueIO and network buffer), `TrackEdgePoint`
  (`tick(MinecraftServer, TrackGraph, boolean)`, `removeFromAllGraphs(MinecraftServer)`), `GlobalRailwayManager`
  (`tick(ServerLevel)`, `removeTrain`). Extra data is stored under a `CPLData` key (`util/CPLDataCodec`). The mixin
  plugin (which only gated Sable) is gone.
- **Brass loading range**: `ServerScrollOptionBehaviour` on the BE; the value box is the client-side
  `client/LoadingRangeScrollBehaviour` (hidden when attached to a station).
- **Rendering**: renderers rewritten to Create Fly's extract/submit (`SuperByteBufferRenderState`). Contraption
  rendering uses `MovementRenderBehaviour` render state; there is no Flywheel actor visual, so the core is always drawn
  through the render state.
- **Commands**: NeoForge `EnumArgument` → `StringArgumentType.word()` with suggestions.
- **Resources**: recipes rewritten to 26.1 format (string ingredients, `create:mechanical_crafting`). The advancement
  moved to `advancement/` (the 1.21.1 `advancements/` folder was never loaded upstream). Item model definitions added
  under `src/generated/resources/assets/create_power_loader/items/`. Datagen (`CPLDatagen`, `CPLRecipes`) is not
  ported; the committed generated resources are used.
- **JEI**: the two mystery conversions (empty → filled loader) via Create Fly's `JeiClientPlugin.MYSTERY_CONVERSION`.

## TODO / known gaps

- [ ] **Sable compat** is stubbed (`compat/SableCompat` is the identity). Sable Companion has no Fabric 26.1 build.
- [ ] **In-game client testing** (not possible headless). See the checklist below.
- [ ] Config sync to clients (only matters if server and client configs differ).
- [ ] Flywheel actor visual for loaders on contraptions (performance only).
- [ ] Re-port datagen if resources need regenerating.

## Client test checklist (for the user)

1. Creative tab "Create: Power Loader" shows all four items; names, tooltips (hold Shift) and ponder (W) work.
2. Craft the empty andesite loader (shaped) and the empty brass loader (mechanical crafter).
3. Use an empty loader item on a ghast to capture it and get the filled loader (`EmptyChunkLoaderBlockItem`; JEI
   shows the mystery conversion).
4. Place andesite and brass loaders on a motor: the core spins and glows when the speed is met; goggles show the
   requirement. `/powerloader list` (and its click/hover links) lists them.
5. Brass loader: scroll the range value box (1x1/3x3/5x5) and check the speed requirement doubles.
6. Leave the area and come back / relog: the chunks stay loaded (watch a hopper or farm), and the loader still owns
   them after a server restart.
7. Contraption: brass loader on a mechanical bearing/minecart contraption: renders and keeps chunks loaded while moving.
8. Train: brass loader on a train and attached to a station: train and station loading, `/powerloader list` shows them.
9. Break a loader: its chunks are released (`/forceload query` does not show ours; F3 + debug if needed).
