# Control — Android Game Overlay

Reusable Android in-game overlay for game ports and recompilation launchers.

## Included
- Persistent **🎮**, **⚙️**, **⌨️** floating actions (show controls, settings, Android keyboard).
- FPS HUD with independently configurable metrics and saved position.
- In-game settings dialog: HUD, analog input, touch editor, exit.
- Touch overlay with configurable visibility, scale, opacity and hold/toggle behavior.
- Host adapter API; no dependency on Far Cry, DXVK, Vulkan or a particular engine.
- English and Russian strings.

## Project layout
```
android/
  settings.gradle.kts
  build.gradle.kts
  control/
    build.gradle.kts
    src/main/AndroidManifest.xml
    src/main/java/com/snap888/control/
      ControlHost.java
      ControlSettings.java
      ControlOverlay.java
      FpsHud.java
      TouchControlsView.java
    src/main/res/values/strings.xml
    src/main/res/values-ru/strings.xml
.github/workflows/android.yml
```

## Add to an Android launcher

1. Copy the `android/control` module into the target project.
2. Add `include(":control")` to `settings.gradle.kts`.
3. Add `implementation(project(":control"))` to the game app dependencies.
4. Put the game rendering view in a `FrameLayout`, then attach the overlay above it:

```java
FrameLayout gameRoot = findViewById(R.id.game_root);
ControlHost host = new MyGameControlHost(this);
ControlOverlay overlay = new ControlOverlay(this, host);
gameRoot.addView(overlay, new FrameLayout.LayoutParams(
    FrameLayout.LayoutParams.MATCH_PARENT,
    FrameLayout.LayoutParams.MATCH_PARENT));
overlay.setGameRunning(true);
```

The overlay does not own the game surface. The host owns game-specific input, metrics and shutdown.

## Host integration contract

Implement `ControlHost` in the game launcher:
- `getPerformanceSnapshot()`: provide FPS if the engine has a more accurate counter, renderer and driver labels, CPU/GPU load and temperatures when available.
- `sendButton(String action, boolean pressed)`: map virtual button actions to XInput/native game input.
- `sendAnalog(String stick, float x, float y)`: map normalized -1..1 stick axes.
- `pauseGame()` and `exitGame()`: safely pause and stop native execution.
- `getKeyboardAnchor()`: return a focused/editable view if the game has a text input bridge; otherwise the overlay uses the activity decor view.

Unsupported statistics should be `null` and are omitted, never fabricated.

## UI behavior

| Icon | Action |
|---|---|
| 🎮 | Toggle touch controls |
| ⚙️ | Open overlay settings |
| ⌨️ | Toggle Android soft keyboard |

These three actions remain available when the HUD or touch controls are hidden. Settings include HUD metric switches, analog sensitivity/deadzone, touch-control visibility, and exit.

## FPS HUD metrics
FPS, renderer, Vulkan driver, CPU/GPU load, CPU/GPU/battery temperature, battery level and current. Availability depends on Android permissions, kernel interfaces and the host renderer.

## Localization
Resource strings are in `values/strings.xml` and `values-ru/strings.xml`. Add every new key to every locale shipped by the host app. Russian is included as a first-class locale.

## Build

Requires JDK 17, Android SDK 35 and Gradle 8.9+.

```bash
cd android
gradle :control:assembleDebug
```

The CI workflow builds the Android library on pushes and pull requests.

## Source implementation reference
Extracted and generalized from:
https://github.com/Snap888/far-cry-2-android/tree/graphic_settings

This repository contains reusable overlay code and does not include game assets or proprietary game data.
