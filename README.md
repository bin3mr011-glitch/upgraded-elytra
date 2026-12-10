# Upgraded Elytra (Fabric, Minecraft 1.21.4)

Requirements: JDK 21, Fabric API.

## Build
1. Install Gradle (or copy `gradlew`/`gradle/wrapper` from the Fabric example mod).
2. If you have no wrapper yet, run `gradle wrapper --gradle-version 8.12` in this folder.
3. Run `./gradlew build` (`gradlew.bat build` on Windows).
4. Take `build/libs/upgraded-elytra-1.0.0.jar` and put it in your `.minecraft/mods` folder
   together with Fabric API for 1.21.4.

## Use
- Craft the Elytra Upgrade Core:  F P F / P N P / F P F
  (F = firework rocket, P = phantom membrane, N = nether star).
- Wear your Elytra, right-click with the core in hand.
- Glide and hold Ctrl for unlimited rocket boosts. Rebind in Options > Controls.
