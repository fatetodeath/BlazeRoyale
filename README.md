# BlazeRoyale 1.2.0 - ez deobf

SKIDSolutions release. Deobfuscated, renamed, and rebuilt into a project that actually compiles.

## credits

- **bynbang** - the deobf this builds on, and for being cool with this getting added to it. go look at their deobfs, they're clean.
- **potato** - prompted the whole thing and kept it moving. no potato, no deobf.
- **DeepSeek** - did the renaming and wrote the transformers. semantic class/package names, ASM passes for the indy nonsense, and hand-fixed the ~200 decompiler artifacts (dangling lambdas, dropped `this$0` fields, raw collection casts, missing accessors).
- **SKIDSolutions** - where it ships from.

## what you get

- `mvn -B package` -> `target/BlazeRoyale-1.2.0.jar`, drop-in replacement for the original jar.
- 376 source files. `lol.blazez.royale` left alone, `plugin.yml` main class unchanged, all 11 resources packed (yaml configs, mapart palettes, the 4.8 MB pack).
- zero `invokedynamic` bootstrap junk, no folded guard residue, no `[Il]{6,}` identifier soup - it reads like normal Bukkit code.
- integrity check gone; only the changes that were needed to make it compile were made.

## build

JDK 22 + Maven 3.9+. Every dep is `provided` (paper-api 1.21.9, worldedit, placeholderapi, netty, lombok, commons-lang), so the server supplies them at runtime.

```
mvn -B package
```

## layout

- `src/main/java/lol/blazez/royale` - entry point and the bundled command framework (original names).
- `src/main/java/lol/blazezroyale` - everything else, one package per subsystem (`game`, `match`, `party`, `cosmetic`, `npc`, `world`, `server`, `menu`, `mapart`, `animation`, `van`).
- `src/main/resources` - `plugin.yml`, configs, map-art palettes, resource pack.

Auto-generated member names (`m12`, `var3`, ...) are left as the decompiler produced them. Behaviour matches the original bytecode.

Reverse-engineering working copy. not the upstream project.
