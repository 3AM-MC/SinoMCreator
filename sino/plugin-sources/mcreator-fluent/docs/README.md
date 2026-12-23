# MCreator Fluent

MCreator Fluent restyles MCreator with the Microsoft Fluent Design language.
It ships two themes, **Fluent Light** and **Fluent Dark**, with rounded controls,
crisp surfaces, soft mica-style backgrounds, redrawn line and card icons,
matching code editor palettes and Blockly styling.

## Supported versions

- MCreator 2026.1, 2026.2, and 2026.3
- Java 25 for building from source

## Build

From the project root, run one of the following commands:

```bash
./gradlew clean build
```

```powershell
.\gradlew.bat clean build
```

The plugin archive is written to `build/libs/mcreator_fluent-2026.zip`.

## Install

1. Open MCreator and install the generated ZIP through its plugin manager, or
   place the ZIP in the MCreator `plugins` directory.
2. Restart MCreator if requested.
3. Open Preferences, go to Themes, and select **Fluent Light** or **Fluent Dark**.

The theme has no configurable options. It makes no network requests at runtime.
The Gradle wrapper downloads the Gradle distribution from the official public
URL when a local distribution is not already cached.

## Backgrounds and translucency

The theme includes simulated mica backgrounds. MCreator picks one of the
backgrounds at startup when Preferences > Background > Background source is set
to `All` (the default) or `Current theme`. Swing surfaces use solid Fluent colors
for stable repainting, and MCreator's automatic overlay keeps the artwork
subtle. This is a visual approximation: the Swing interface does not blur the
desktop or window content behind it.

## Translucent Procedure canvas

The Procedure editor only lets the UI background show through when MCreator's
built-in preference is enabled. Open Preferences > Blockly and enable
**Enable translucent background**, then reopen the Procedure editor. Keep the
background source set to `All` or `Current theme` so a background image is
active. This preference is off by default in MCreator and is not a theme option.

## Credits and license

Created by LitQA and LinLing. Visual styling is inspired by the Microsoft
Fluent Design language.

Licensed under the Creative Commons Attribution-NonCommercial 4.0 International
License. See the `LICENSE` file in the plugin archive for the license notice.
