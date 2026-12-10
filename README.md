# DUPE Button (Fabric, Minecraft 26.3)

Adds a **DUPE** button under the survival inventory screen. It doubles every stack in the 2x2 crafting grid
(1 -> 2, 2 -> 4, 16 -> 32, 32 -> 64). Normal crafting is untouched.

## STATUS: NOT COMPILED, NOT TESTED
This source was written without access to a Minecraft/Gradle environment. No `.jar` is included and nothing
here has been run in singleplayer or multiplayer. Treat every "should work" below as unverified.

## Behaviour (my interpretation of the spec)
- Each non-empty grid stack is grown up to its max stack size; the remainder goes into the player's inventory.
  Unstackable items (tools, armor) therefore get a second copy in the inventory.
- All-or-nothing: if the overflow doesn't fit, everything is rolled back and an action-bar message is shown.
- Button is greyed out when the grid is empty, on a 300 ms cooldown after a click, or when the server lacks the mod.
- Creative inventory screen is not supported (different screen class).

## Build
Requirements: JDK 25, Gradle 9.6.0 (or the wrapper), internet access.
1. Generate the wrapper once: `gradle wrapper --gradle-version 9.6.0`
   (or generate a project at https://fabricmc.net/develop/template and copy this `src/` into it).
2. Set `fabric_api_version` in `gradle.properties` to the newest `+26.3` build.
3. `./gradlew build`  ->  `build/libs/dupemod-1.0.0.jar`

## Install
- Singleplayer: Fabric Loader 0.19.5+ for 26.3, Fabric API, Java 25, put the jar in `mods/`.
- Dedicated server: same jar + Fabric API in the server's `mods/`.
- **The mod must be on the server AND on each client that wants the button.** Vanilla clients can join a
  modded server but have no button. A client with the mod on a server without it sees a disabled button.

## Multiplayer design
The client sends an empty packet. The server re-reads the player's own crafting grid and inventory, checks the
player is alive, not a spectator, and has their inventory menu open, then applies the change atomically and syncs
via `broadcastChanges()`. There is no per-player permission check: anyone with the button can dupe, so install it
only on servers where that is intended.
