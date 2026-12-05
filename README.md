# BlazeRoyale (reconstructed source)

Decompiled and reconstructed Java source for the `BlazeRoyale-1.2.0` Bukkit/Paper plugin, rebuilt into a
compilable Maven project.

## Build

Requires JDK 22 and Maven 3.9+. Dependencies (Paper API 1.21.9, WorldEdit, PlaceholderAPI, Netty,
Lombok, commons-lang) are resolved from Maven Central / PaperMC / EngineHub / PlaceholderAPI repos,
all scoped `provided` because the server supplies them at runtime.

```
mvn -B package
```

Output: `target/BlazeRoyale-1.2.0.jar` (drop-in replacement for the original plugin jar).

## Layout

- `src/main/java/lol/blazez/royale` - the plugin entry point and the bundled command framework (original names).
- `src/main/java/lol/blazezroyale` - the rest of the plugin, one package per subsystem
  (`game`, `match`, `party`, `cosmetic`, `npc`, `world`, `server`, `menu`, `mapart`, `animation`, `van`, ...).
- `src/main/resources` - `plugin.yml`, YAML configs, map-art palette JSON and the bundled resource pack.

## Notes

- Packaging (`lol.blazez.royale`) and the `plugin.yml` main class are unchanged, so the artifact is a
  binary-compatible replacement.
- Auto-generated member names (`m12`, `var3`, ...) are left as produced by the decompiler; they are not
  semantic but the behaviour matches the original bytecode.
- This tree is a reverse-engineering working copy, not the upstream project.
