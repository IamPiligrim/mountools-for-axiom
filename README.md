# ⛰️ Mountools for Axiom

A **Fabric** mod-addon for Minecraft that extends the [**Axiom**](https://modrinth.com/mod/axiom) world-editor mod (by *moulberry*) with a family of custom terrain-generation tools. Each tool plugs straight into Axiom's own tool menu and builds a different style of mountain, with per-tool settings you can tweak live through Axiom's ImGui options panel. 🏔️

---

## ✨ Features

- 🧰 **Native Axiom integration** — tools register into Axiom's tool menu and use its region/change pipeline, so previews, building, and undo all feel first-class.
- 🎛️ **Live, configurable settings** — radius, height, roughness, noise scale, seed, snow cap, and per-tool material choices, all exposed through ImGui sliders and combos.
- 🎨 **User-selectable block palettes** — every tool's blocks are picked from a curated list (`BlockChoices`), so you can restyle a mountain without leaving the panel. Defaults reproduce each tool's original look.
- 👁️ **Deterministic live preview** — noise is seeded, so what you see in the preview is exactly what gets built.
- 🪶 **Zero-dependency noise** — a small self-contained value-noise / fBm implementation (`NoiseUtil`) perturbs the height profiles, no external libraries needed.
- 🛡️ **Degrades gracefully** — if Axiom isn't installed the mod simply registers nothing and logs a warning; it never crashes your game. Axiom is `recommended`, not `required`.

---

## 🏔️ The Tools

| Tool | Style |
| --- | --- |
| 🌋 **Volcano** | A cone with a lava-filled crater |
| ⛰️ **Conical** | A smooth, rounded peak |
| 🪨 **Rocky Peak** | Terraced, jagged cliffs |
| 🏜️ **Mesa** | A flat-topped plateau with terracotta banding |
| 🫧 **Metaball** | A free-form 3D "drawing" tool — drop blended implicit-surface balls and sculpt volumes |

The first four are small subclasses of `AbstractMountainTool` that each define only their **height profile** and **block palette**. **Metaball** is a true 3D volume tool, so it implements Axiom's `CustomTool` directly instead of the height-map based abstract tool.

### 🖱️ Using Metaball

- **Right-click** — drop a blended metaball
- **Enter** — build the result into the world
- **Delete** — undo the last ball

---

## 🎮 Requirements

- 🧵 **Minecraft** `26.1` – `26.3` *(one jar covers 26.1.x, 26.2.x and 26.3.x)*
- ☕ **Java** `25`
- 🧩 **Fabric Loader** `0.20.1+` and a matching **Fabric API**
- 🪄 **Axiom** `6.x` *(recommended — the tools only appear when Axiom is present; use the Axiom build that matches your Minecraft version, tested with `6.1.5`)*

> ℹ️ Minecraft 26.x ships unobfuscated, so the code uses Mojang's own class names and there are no mappings to maintain.

---

## 🔨 Building

This project uses **Fabric Loom** (Gradle). ⚠️ There is **no Gradle wrapper jar** checked in, so use a system-installed **Gradle 9.8+** running on **JDK 25**:

```bash
gradle build       # compile and build the mod jar
gradle runClient   # launch a dev client with the mod (and Axiom) loaded
gradle runServer   # launch a dev server
gradle runDatagen  # run the Fabric data generator
gradle genSources  # decompile/attach Minecraft sources for IDE navigation
```

### 🪄 Providing Axiom

Axiom is closed-source ("All Rights Reserved"), so its jars are **not redistributed** with this repo (`libs/` is git-ignored). Before building, drop two files into `libs/`:

1. The Axiom jar built for your target Minecraft version, renamed to `libs/axiom-<version>.jar` (e.g. `libs/axiom-6.1.5.jar`). Axiom ships a separate build per Minecraft version.
2. The addon-api jar that Axiom nests inside itself, extracted as `libs/axiomclientapi-<api-version>.jar`:

```bash
unzip -p libs/axiom-6.1.5.jar META-INF/jars/axiomclientapi-unobf.jar > libs/axiomclientapi-1.0.91.jar
# the <api-version> is the "version" field of that nested jar's fabric.mod.json:
unzip -p libs/axiomclientapi-1.0.91.jar fabric.mod.json | grep '"version"'
```

Then make `axiom_version` / `axiom_clientapi_version` in `gradle.properties` match the file names. `gradle runClient` loads that jar as a mod (via `fabric.addMods`), so the dev client matches the Minecraft version you configured.

### 🧪 One jar, three Minecraft versions

The jar is built once and declares `minecraft: >=26.1 <26.4`. The dev environment targets one version (`minecraft_version` in `gradle.properties`, currently `26.3`), but you can compile or run against another to check compatibility. Axiom's client API is identical across its 26.1, 26.2 and 26.3 builds, and the compiled classes come out byte-for-byte the same. Example for 26.1.2 (with that Axiom build saved as `libs/axiom-6.1.5-mc26.1.jar`):

```bash
gradle runClient -Pminecraft_version=26.1.2 -Pfabric_version=0.155.4+26.1.2 \
       -Paxiom_version=6.1.5-mc26.1 -Paxiom_clientapi_version=1.0.38
```

Avoid referencing `Blocks` constants that differ between 26.1 and 26.2+ (e.g. the dyed terracotta blocks); use `BlockChoices.byId("red_terracotta")` instead, which resolves by registry id.

---

## 🧩 Adding a new mountain type

1. Subclass `AbstractMountainTool`.
2. Implement `name()`, `columnHeight(dx, dz, dist)`, and `blockForLayer(dx, dz, dy, columnHeight)`.
3. Add any type-specific settings + a `renderExtraOptions()` override.
4. Register the instance in `AxiomIntegration.registerMountainTools()`.

Keep the height model to a single value per `(dx, dz)` column (no overhangs) — that's what the shared preview/build/raycast machinery assumes. 🏗️

---

## 📄 License & attribution

Mountools for Axiom is an independent addon. **Axiom** itself is a separate, closed-source mod by *moulberry* and is **not** distributed with this project.
