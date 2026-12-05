# Cohesion

**Liquid glass for Jetpack Compose: draw any shape as glass over the content behind it.**

[![CI](https://github.com/zainbits/cohesion/actions/workflows/ci.yml/badge.svg)](https://github.com/zainbits/cohesion/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.zainbits/cohesion)](https://central.sonatype.com/artifact/io.github.zainbits/cohesion)
![API 33+](https://img.shields.io/badge/API-33%2B-brightgreen)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

<p align="center">
  <img src="docs/cohesion-glass-clear.gif" width="720" alt="Fully clear glass: text and tiles bend at the edges of a liquid nav bar as they scroll behind it">
  <br><sub>The <a href="https://github.com/zainbits/meniscus">Meniscus</a> nav bar drawn with Cohesion, fully clear</sub>
</p>

Cohesion is an engine, not a set of finished components. You describe an outline, and it draws that outline as glass: the content behind it blurred and tinted, bent at the edge like light through a lens, with a lit rim. It is the glass behind [Meniscus](https://github.com/zainbits/meniscus) 0.2.0 and the glass surfaces in Krewd's Android app.

## What it does

- **Glass for any shape.** A shape is a signed distance function written in AGSL. Rounded rectangles come built in; Meniscus uses the same pass for pills joined by liquid necks.
- **Optics, not a blur filter.** The lens at the edge follows Snell's law, the rim reflects by Schlick's approximation of Fresnel reflectance, and the highlight is Blinn-Phong from a ring of light. All of it follows from one surface curve, so the bend, the rim and the shading agree.
- **One look on one slider.** `clarity` goes from fully clear (no blur, a light veil and the bent edge) to fully tinted, for light and dark themes and an optional theme colour.
- **Fits the phone's state.** With `ProvideGlass`, glass turns into a plain tinted shape in battery saver or when the phone is hot, and gets more tint and a stronger outline when the phone's high-contrast settings are on.
- **Cheap when content scrolls.** The content behind is recorded once; when it scrolls, the render thread refreshes the glass with no work on the UI thread.
- **Liquid merging and elastic pull.** Up to 8 rounded rectangles in one pass flow together when they come close. `glassPullGesture` lets a finger stretch a glass piece; it springs back with the speed of the release.

## Install

```kotlin
// build.gradle.kts
dependencies {
    implementation("io.github.zainbits:cohesion:0.1.0")
}
```

Requires `minSdk 33` (Android 13, the first version with `RuntimeShader`) and Jetpack Compose.

## Use

Record the content once with `glassSource`, set the look with `ProvideGlass`, and draw glass with a `GlassPass`:

```kotlin
@Composable
fun Screen(content: @Composable () -> Unit) {
    val backdrop = rememberGlassBackdrop()

    ProvideGlass(clarity = 0.35f, dark = isSystemInDarkTheme()) {   // 0 = clear, 1 = fully tinted
        Box(Modifier.fillMaxSize()) {
            // What the glass shows through. Glass surfaces stay outside it.
            Box(Modifier.fillMaxSize().glassSource(backdrop)) {
                content()
            }
            GlassCard(backdrop, Modifier.align(Alignment.BottomCenter).padding(24.dp).size(280.dp, 120.dp))
        }
    }
}

@Composable
fun GlassCard(backdrop: GlassBackdrop, modifier: Modifier = Modifier) {
    val graphics = LocalGraphicsContext.current
    val style = LocalGlassStyle.current
    val mode = LocalGlassMode.current
    val scene = remember { RoundRectScene() }
    val pass = remember(scene) { GlassPass(scene) }
    DisposableEffect(pass, graphics) {
        pass.attach(graphics)
        onDispose { pass.detach(graphics) }
    }
    var offset by remember { mutableStateOf(Offset.Unspecified) }

    Box(
        modifier
            .onGloballyPositioned { offset = backdrop.positionOf(it) ?: Offset.Unspecified }
            .drawBehind {
                scene.clear(bandPx = 16.dp.toPx(), mergePx = 0f)
                scene.add(0f, 0f, size.width, size.height, radius = 28.dp.toPx())
                scene.commit()
                with(pass) { draw(graphics, backdrop, offset, style, mode) }
            },
    )
}
```

Add more rectangles to the same scene and pass a `mergePx` above 0 to let them flow into each other.

### Your own shape

Subclass `GlassScene`. Its `agsl` declares the shape's uniforms and defines

```glsl
float3 scene(float2 p)   // (signed distance, normal.x, normal.y); p in the element's pixels
```

with the distance negative inside and the normal pointing outward. `applyUniforms` writes the uniforms; bump `version` when they change, so the pass rebuilds its effect only then. `CohesionAgsl` has a rounded rectangle and a smooth union to build from. Optional `sceneAccent` tints part of the shape (a selected tab), and `sceneLift` lifts the piece under a finger.

## API at a glance

| | |
| --- | --- |
| `rememberGlassBackdrop`, `Modifier.glassSource` | Record the content glass shows. `glassSource(upper, under = lower)` stacks glass on glass. |
| `GlassPass` | Draws one `GlassScene` as glass, or flat with `drawSolid`. |
| `GlassScene`, `RoundRectScene`, `CohesionAgsl` | The outline: your own AGSL, or up to 8 rounded rectangles. |
| `ProvideGlass`, `GlassStyle.forClarity`, `GlassStyle`, `GlassMode` | The look: one slider or every value; Full, NoBlur or Solid. |
| `rememberAdaptiveGlassMode`, `rememberGlassThrottled`, `rememberGlassContrast` | Battery saver, heat and contrast, used by `ProvideGlass`. |
| `glassPullGesture`, `glassPullContent`, `GlassPullSpec` | Elastic pull, with tap and long press. `glassPullExempt` and `glassPullNoTap` mark controls inside the glass. |

While below 1.0 the API can change between minor versions. `CohesionDebug` holds tuning counters and switches for development; do not rely on it.

## Working on Cohesion with an app

To change the engine and an app together, build Cohesion from a checkout next to the app with a Gradle composite build, in the app's `settings.gradle.kts`:

```kotlin
includeBuild("../cohesion") {
    dependencySubstitution { substitute(module("io.github.zainbits:cohesion")).using(project(":cohesion")) }
}
```

Releases are described in [RELEASING.md](RELEASING.md).

## License

```
Copyright 2026 Zain Shaikh

Licensed under the Apache License, Version 2.0
```

See [LICENSE](LICENSE).
