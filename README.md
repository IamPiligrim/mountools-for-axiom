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

- 🧵 **Minecraft** `1.21.9-1.21.11`
- ☕ **Java** `21`
- 🧩 **Fabric Loader** `0.19.3+` and **Fabric API** `0.141.4`
- 🪄 **Axiom** `5.4.2` *(recommended — the tools only appear when Axiom is present)*

---

## 🔨 Building

This project uses **Fabric Loom** (Gradle). ⚠️ There is **no Gradle wrapper** checked in, so use a system-installed Gradle:

```bash
gradle build       # compile and build the mod jar
gradle runClient   # launch a dev client with the mod (and Axiom) loaded
gradle runServer   # launch a dev server
gradle runDatagen  # run the Fabric data generator
gradle genSources  # decompile/attach Minecraft sources for IDE navigation
```

> 📦 **Before building**, provide the local Axiom jars — they are **not redistributed** with this repo (Axiom is closed-source, "All Rights Reserved"). See [`libs/README.md`](libs/README.md) for how to obtain and extract them (`libs/axiom-<version>.jar` and the nested `libs/axiomclientapi-<version>.jar`). Without them, `src/client` won't compile.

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
