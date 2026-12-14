# LiquidSilicon

iOS 26–style Liquid Glass for Compose Multiplatform (Android, iOS, desktop).

## Install

Published on Maven Central. In a Compose Multiplatform module (Android + iOS):

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.omkardharmesh:liquidsilicon:0.2.2")
        }
    }
}
```

Android-only projects can add the same coordinate to `dependencies { }`. Gradle picks the right variant per target
(Android, `iosArm64`, `iosSimulatorArm64`, desktop JVM). Requires `mavenCentral()` in your repositories.

Everything lives in the `io.github.omkardharmesh.liquidsilicon` package.

## Quick start

Wrap the screen in `GlassScreen`. Whatever you put in `background` is what the glass sees through.
Anything in the content block can be glass — no other setup.

```kotlin
GlassScreen(
    background = { Feed() }                 // scrolling content, video (TextureView), images…
) {
    GlassButton(onClick = { refresh() }, modifier = Modifier.align(Alignment.TopEnd).height(48.dp)) {
        GlassText("Refresh")
    }

    GlassTabBar(
        items = listOf(
            GlassTabItem("Home", Icons.Default.Home),
            GlassTabItem("Media", Icons.Default.PlayArrow),
            GlassTabItem("Profile", Icons.Default.Person)
        ),
        selectedIndex = tab,
        onTabSelected = { tab = it },
        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
    )
}
```

## Building blocks

| Want | Use |
|---|---|
| Glass on any composable | `Modifier.glass(shape, style, interactive)` |
| Glass box with content | `GlassSurface { … }` |
| Button | `GlassButton(onClick) { … }`, `GlassIconButton(onClick, icon, "desc")`, or `Modifier.glassButton(onClick)` |
| iOS tab bar with lens | `GlassTabBar(items, selectedIndex, onTabSelected)` |
| Shapes that melt together | `GlassContainer(spacing = 16.dp) { Box(Modifier.glass(GlassShape.Circle)) }` |
| Text / icons that stay readable | `GlassText`, `GlassIcon` (auto black/white from what's behind) |

Shapes: `GlassShape.Capsule` (default), `Circle`, `Card`, `RoundedRect(radius)`.
Styles: `GlassStyle.Regular` (default), `Clear`, `Bar`, `Regular.tint(color)`, or `copy(blurRadius = …)`.

Inside `GlassContainer`, `Modifier.glass(...)` and `Modifier.glassButton(...)` register the shape with the container
instead of drawing on their own, so neighbours closer than `spacing` merge.

## Using modifiers

Wrap each screen in `GlassScreen` once. Everything inside it can then be plain modifiers on your own composables;
they pick up the background and tilt light automatically.

```kotlin
GlassScreen(background = { Feed() }) {
    val state = rememberGlassState()
    Box(
        Modifier.height(52.dp).glassButton(onClick = { addToList() }, state = state),
        contentAlignment = Alignment.Center
    ) {
        Text("My List", color = state.contentColor)   // adaptive black/white
    }
}
```

- Text colour: `GlassText` / `GlassIcon` only adapt automatically inside the composables (`GlassSurface`,
  `GlassButton`, `GlassContainer`). With modifiers, pass a `rememberGlassState()` and use `state.contentColor`.
- `Modifier.glassButton` = glass + press animation + `clickable` with the Button role. On components that already
  handle clicks (e.g. Material `Button`), use `Modifier.glass(interactive = true)` instead.
- Material `Card` / `Surface` / `Button` paint their own background over the glass. Give them
  `containerColor = Color.Transparent`, no elevation (`ElevatedCard` / `ElevatedButton` draw a shadow by default),
  and a glass shape that matches theirs, e.g. `GlassShape.RoundedRect(12.dp)` for a 12 dp card.
- Modifier order sets the glass bounds: `Modifier.padding(8.dp).glass()` is inset by the padding,
  `Modifier.glass().padding(8.dp)` covers it.

## Rules

1. Glass must be inside `GlassScreen`'s content (or pass `backdrop =` explicitly). Outside, it draws a plain
   frosted fill instead of crashing.
2. Content drawn by a `SurfaceView` (ExoPlayer's default `PlayerView`) is invisible to glass. Use
   `surface_type="texture_view"` if glass sits over video.
3. Judge performance on release builds; debug Compose is several times slower.

## Advanced

`rememberLayerBackdrop()` + `Modifier.layerBackdrop(backdrop)` + `backdrop = backdrop` on any glass API lets you
capture something other than the screen background. `rememberGlassState()` exposes `isPressed`,
`pressProgress` and `luminance`. `LocalGlassLight` controls the highlight direction (`GlassScreen` enables
device tilt by default; pass `tiltLight = false` to disable).

## Rendering per platform

| Platform | Result |
|---|---|
| Android 13+ (API 33), iOS, desktop | Full: refraction, dispersion, blur, specular, shadow, merging |
| Android 12 (API 31–32) | Blurred + saturated backdrop clipped to shape, gradient rim, no refraction |
| Android 10–11 (API 29–30) | Translucent adaptive fill + gradient rim |
| Android 7–9 (API 24–28) | Translucent fill + gradient rim; `layerBackdrop` does not capture, so no adaptive tint |

## Demo app

Four tabs, all sharing one floating `GlassTabBar` (press and drag it to lift the selection into a lens):

- Home: a showcase. Glass styles, shapes, buttons (composable and modifier), shapes merging in a `GlassContainer`,
  adaptive text on a custom backdrop, and glass in a Dialog and a Material3 bottom sheet, over a background that
  scrolls at half speed so content moves under the glass.
- Media: vertical pager of artwork with a glass Featured / Recent switch, a glass caption card, and an action column
  in a `GlassContainer`. Tapping Share makes new buttons melt out of it.
- Lab: a draggable lens over text, a grid or a live scene, with live sliders for blur, bend, edge, prism,
  vibrance and tint, plus style and shape presets.
- About: device, renderer tier and FPS, a tilt-light switch, feature cards, and glass in a Dialog and a Material3
  bottom sheet.

## Performance

### Results

Device: moto g85 (Snapdragon 695), R8 release build.

Scrolling the earlier single-screen sample at 60 Hz:

| | median frame | p90 | janky |
|---|---|---|---|
| sample without glass | 9 ms | 11 ms | 0.6% |
| sample with all glass | 12–13 ms | 14 ms | 1.3% |

Four-tab demo, scrolling or swiping at 120 Hz (measured before the Home and Media tabs were redesigned; not yet
re-measured for those two):

| Tab | fps @ 120 Hz | What's on screen |
|---|---|---|
| Lab | 119 | draggable lens with live style sliders |
| About | 86 | five large glass cards over an animated background (heaviest) |

Every tab held 58–60 fps at 60 Hz.

### Measuring

- `scripts/bench.sh [label]` launches the demo on a connected device (`ANDROID_SERIAL`), resets `dumpsys gfxinfo`,
  runs 6 up/down swipe cycles, then reports frame count plus p50/p90 GPU time (`GpuCompleted − IssueDrawCommandsStart`)
  and total frame time (`FrameCompleted − IntendedVsync`). Swipe coordinates assume a 1080-px-wide screen.
- The demo's Lab and About tabs show a live FPS badge (green ≥ 55 fps); About also shows the active renderer tier.
- Always measure R8 release builds (`isMinifyEnabled` + `isShrinkResources`); debug Compose is several times slower.

### Optimisations

Blur and backdrop
- One shared blur per backdrop: every glass element with the same blur radius and scale reuses a single blurred copy
  of the background instead of blurring its own region.
- Reduced-resolution blur: the backdrop is blurred at 1/2, 1/3 or 1/4 resolution depending on blur radius (quarter
  resolution touches ~1/16 of the pixels), then scaled back up. Override with `GlassStyle.resolutionScale`.
- The shared blur is re-recorded only when the source changes size or content; on Android 10+ it holds a reference to
  the source layer instead of re-recording every frame.
- Blur is skipped entirely below 1.5 dp (e.g. the tab-bar lens).
- Offscreen layers are sized to the shapes' bounds plus the blur margin, and clipped, so nothing is shaded outside
  the glass.

Shaders
- Shader programs compile once per process; if compilation fails, all glass switches to the fallback renderer
  instead of retrying.
- The RenderEffect is cached: uniforms are compared against the previous frame and nothing is re-uploaded or rebuilt
  when they're unchanged. BlurEffect and the saturation ColorFilter are cached too.
- A dedicated single-shape shader avoids the multi-shape loops for standalone glass.
- Per-pixel early-outs: pixels outside the shape return immediately; interior pixels skip normals, refraction and
  dispersion (one texture read); dispersion's extra two reads only run where displacement is visible; round
  corners avoid `pow`.

Merging and shadows
- `GlassContainer` draws up to 8 shapes in one layer, one backdrop record and one shader pass, merging them with an
  SDF smooth-min instead of drawing each child separately.
- Shadows are a single SDF-shaded rect (no bitmap blur), and the area under the shape's opaque interior is clipped
  out so it's never shaded. Shadow is skipped when the style has none or alpha is 0.

Compose
- All glass is built on `Modifier.Node`; press, drag, light direction and positions are read in the draw phase, so
  changes only redraw, never recompose or re-layout.
- Redraws on movement only happen when the window position actually changes.
- Idle fast paths: non-interactive or untouched glass skips transform maths and the content transform; the resting
  tab-bar pill is a plain shape until it's dragged.
- Draw-time buffers (uniform arrays, last-frame snapshots, paths, transforms, corner data) are preallocated and reused;
  graphics layers are created on attach and released on detach.

Adaptive colour and tilt light
- Background luminance comes from a 16-px-wide thumbnail sampled every 500 ms, and only while some glass uses
  adaptive colour. Each glass then averages just its own region of that map.
- Luminance changes under 0.06 are ignored and the 0.5 threshold has hysteresis, so text doesn't flicker between
  black and white.
- Tilt light reads the sensor at UI rate (Android) / 50 Hz (iOS), low-pass filters it and only updates the light
  direction when it moves more than ~2°.

Device tiering
- Android 13+ (and iOS/desktop) get the full shader; Android 12 gets a blur + clip fallback; Android 7–11 get a flat
  translucent fill. See "Rendering per platform".

## Build

```bash
./gradlew :liquidsilicon:publishToMavenLocal
./gradlew :androidApp:installRelease        # demo
./gradlew :sample:run                       # desktop demo
./gradlew :sample:desktopTest               # renders PNGs to sample/build/screenshots
```

## Signing

`:androidApp` release builds are signed from `keystore.properties` in the repo root (gitignored), falling back
to `liquidsilicon.signing.*` Gradle properties, then to the debug key:

```
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

## Publishing

Releases go to Maven Central via [gradle-maven-publish-plugin](https://github.com/vanniktech/gradle-maven-publish-plugin).
Must run on macOS (iOS klibs). Set in `~/.gradle/gradle.properties`:

```
mavenCentralUsername=<Central Portal user-token username>
mavenCentralPassword=<Central Portal user-token password>

# Sign with local gpg (prompts for the passphrase via pinentry)
signing.gnupg.keyName=<key id>
```

For CI, use `ORG_GRADLE_PROJECT_signingInMemoryKey` (+ `...KeyPassword`) env vars instead of `signing.gnupg.*`.

Bump `VERSION_NAME` in `gradle.properties`, then:

```bash
./gradlew :liquidsilicon:publishAndReleaseToMavenCentral
```

Artifacts appear on Maven Central 10–30 minutes after validation. Released versions cannot be deleted or overwritten.
