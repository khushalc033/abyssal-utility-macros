# Abyssal

Client-side Fabric mod for **Minecraft 26.2** with five ClickGUI themes, `.` chat commands, a `/abyssal` client command, JSON profiles and 19 modules including the HUD. It is written independently and does not require Meteor.

## Requirements

| Item | Version |
| --- | --- |
| Minecraft | 26.2 |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.161.0+26.2 |
| Java | 25 or newer (built with `--release 25`) |

## Build and run

```bash
JAVA_HOME=/path/to/jdk-25-or-newer ./gradlew build     # build/libs/abyssalmacros-1.0.0.jar
JAVA_HOME=/path/to/jdk-25-or-newer ./gradlew runClient # development client with the mod loaded
JAVA_HOME=/path/to/jdk-25-or-newer ./gradlew test      # unit tests
```

On Windows use `gradlew.bat`. Put the main jar in `mods/` alongside Fabric API. Replace older Abyssal jars rather than loading two versions.

## Controls

- **Right Shift** opens the ClickGUI. Rebind it under *Options > Controls > Abyssal*.
- **Left-click** a module to toggle it. **Right-click** a module to expand or collapse its settings. **Middle-click** a module or keybind setting, then press a key to bind it. Backspace or Delete clears a bind. Esc cancels the capture.
- Click the star on a module to move it to **Favourites**. Click it again to put it back. Stars are saved per profile.
- Drag a window by its header. Click `+`/`-` on the header to collapse it. Search temporarily reveals collapsed matches. Use the mouse wheel for long lists. **Right-click the Abyssal logo** restores automatic window placement.
- The five colour swatches switch the whole UI between **Blue Ocean**, **Abyss**, **Pearl**, **Reef** and **Glacier**. Hover for the name.
- Numeric settings use a slider. Boolean settings toggle on click. Enum settings cycle on left-click (forward) and right-click (back). Item lists tick each entry. String settings open an inline editor (Enter saves, Esc cancels).
- **HUD** toggles the Active Modules HUD. Right-click the button when on to drag the preview, then press Esc. It is off for new and reset profiles; existing saved choices are respected.
- Right-click a module and choose **Reset settings** for the new defaults without changing the keybind, star or enabled state. Existing profiles retain saved delays.

## Inventory

Enable **Container Preview** and hold Shift over a shulker or other container item in an inventory screen to see the first 27 slots. Only contents already present on the item are available.

**Inventory Tweaks** adds Shift-left-drag across stacks on one side of a menu and Shift-scroll over a stack to quick-move it. Creative inventory is excluded. 

## Photo and farm controls

**Freecam** starts behind you at the configured Distance. Fly with WASD, jump and sneak, look around with the mouse, use F1 to hide the HUD and F2 to capture. Toggle off to return to your previous view.

- The camera stays within 16 blocks and cannot fly through non-air blocks or unloaded chunks. Flying around corners or through open passages is possible. Server rules still apply.
- Attack, mining and use are blocked while flying. Farming, automation and Auto-Eat pause; Auto-Mob Killer disarms. Player displacement, damage or a perspective change ends flight.

**Auto-Mob Killer** is for a fixed AFK farm. Select eligible types under **Farming > Auto-Mob Killer > Mobs**, then enable the module. Auto Turn faces nearby visible targets without walking, then waits for vanilla crosshair confirmation. Disable Auto Turn for manual aim. Example: `.set Auto-Mob Killer Mobs zombie,skeleton,husk`. Use `none` to clear the list.

- It needs five uninterrupted idle seconds by default. Movement, looking around, manual attack/use, damage, an open GUI, eating or another player within eight blocks restarts the delay. Auto-Eat runs first; farming waits again after the slot is restored.
- Only selected vanilla hostile mobs under the crosshair within normal reach (at most three blocks) qualify. Attacks require a clear path to the hit point and a full cooldown. Named, invisible and allied mobs are excluded. Piercing weapons are blocked; sword attacks pause if the sweep could hit an excluded living entity.
- **Travel Limit** counts total distance moved since enabling, including backtracking and knockback, not just distance from the start. Beyond eight blocks by default it switches off until manually enabled again. It also disarms on death, mounting, disconnect or changing worlds.
- Client checks only know about entities and positions the server has reported. Latency, plugins and custom weapons may change actual damage. Use only on servers that permit these features.

## Commands

Type `.` in chat, or use `/abyssal` with the same grammar. Module and setting names ignore case, spaces, hyphens and underscores, so `auto fish`, `Auto-Fish` and `autofish` all match. Multi-word names such as `Active Modules HUD` work too.

| Command | What it does |
| --- | --- |
| `.toggle <module>` | Enable or disable a module. |
| `.bind <module> <key\|none>` | Bind a key that toggles the module. Accepts `R`, `F6`, `right shift`, `key.keyboard.f`, or a GLFW code. |
| `.set <module> <setting> <value>` | Change a setting. Values are checked against the setting's range or options. |
| `.modules` | List every module, grouped by category. Enabled modules are green. |
| `.config <save\|load\|reset\|list> [profile]` | Manage profiles. `reset` writes defaults into the profile. |
| `.panic` | Disable every module at once. |
| `.help` | Show the command list. |

Feedback is printed in chat with an aqua `[Abyssal]` prefix. Errors are shown in red.

## Modules

| Module | Category | Settings (defaults) |
| --- | --- | --- |
| Auto-Fish | Farming | Detection Mode (Both / Bobber Motion / Splash Sound: Both), Reel Delay (2 ticks), Recast Delay (12), Human Jitter (2), Auto-Swap Rod (On), Min Rod Durability (5) |
| Auto-Replant | Farming | Supported Crops (all five seeds), Replant Delay (0), Auto-Switch Seeds (On), Only Mature Crops (On) |
| Auto-Bonemeal | Farming | Click Delay (2), Target Mode (Crops Only / Saplings Only / All Bonemealable), Auto-Switch Bonemeal (On) |
| Auto-Breed | Farming | Interact Delay (3), Max Range (3.0 blocks, 1 to 6), Require Crosshair (Off) |
| Auto-Mob Killer | Farming | Auto Turn (On), Idle Seconds (5, 2 to 60), Travel Limit (8, 5 to 10 blocks), Mobs (Zombie, Skeleton, Spider) |
| Auto-Clicker | Tools & Inventory | Button (Left / Right), Mode (Hold / Timed: Timed), Min CPS (8), Max CPS (12), Cooldown Sync (Off), Pause On GUI Open (On), Pause Key (None) |
| Auto-Tool | Tools & Inventory | Switch Back (On), Durability Guard (On), Min Durability (10), Enchantment Priority (None / Fortune / Silk Touch) |
| Auto-Refill | Tools & Inventory | Refill Threshold (8), Refill Delay (1), Refill Offhand (On), Match Data Components (On) |
| Inventory Tweaks | Tools & Inventory | Shift Drag and Shift Scroll (On) |
| Auto-Eat | Player & Safety | Hunger Threshold (16), Eat On Low Health (On), Health Threshold (10 HP), Prefer Offhand (On), Avoid Harmful Food (On) |
| Sprint | Player & Safety | Omnidirectional (Off), Keep Sprint While Eating (On) |
| Sneak | Player & Safety | Persist In GUIs (On), Disable On Fly / Dismount (On) |
| Auto-Reconnect | Player & Safety | Reconnect Delay (5 s), Max Retries (0 = infinite), Hide In Singleplayer (On) |
| Better Chat | Visuals & Chat | Timestamps (On), Mention Marker (On), Protect Coords (On), History Lines (300, 100 to 1000) |
| Container Preview | Visuals & Chat | Require Shift (On) |
| Freecam | Visuals & Chat | Distance (3, 1 to 4 blocks), Flight Speed (0.25 blocks/tick) |
| Fullbright | Visuals & Chat | Intensity % (100, 10 to 100) |
| Better TAB | Visuals & Chat | Colour Ping (On) |
| Active Modules HUD | Visuals & Chat | Scale (1.0), Show Keybinds (On), Show Title (On), Title ("Active Modules"). Off by default. |

Behaviour notes:

- **Auto-Fish** reels in on a bobber velocity dip (`y <= -0.2` while in water), on the `entity.fishing_bobber.splash` sound within 1.5 blocks of the bobber, or on either, depending on Detection Mode. It ignores the first 20 ticks after a cast. If no usable rod is available it stays enabled and waits for one.
- **Auto-Clicker**: *Hold* keeps the chosen button pressed. *Timed* sends clicks at a random rate between Min and Max CPS. Automated left clicks are limited to blocks. Cooldown Sync waits for attack charge or the item-use delay. The clicker pauses during Auto-Eat and while Auto-Mob Killer is armed.
- **Better Chat** adds local time and a gold `@` beside messages containing your name. Protect Coords blocks likely XYZ triples or labelled X/Z pairs in ordinary outgoing chat. It is a heuristic, not a privacy guarantee; it may also block ordinary numbers. It does not inspect slash commands, private-message commands, signs or books. History is in memory only.
- **Better TAB** appends the latency reported by the server in milliseconds, or `--` when unknown. It does not probe other players.
- **Fullbright** brightens the client lightmap without editing gamma or adding potion effects. It pauses under Darkness or Blindness. Shaders may override it, and some servers prohibit it.
- **Auto-Eat** holds the use key while it eats, then restores the hotbar slot it switched from. It prefers foods whose nutrition is closest to the missing hunger. Foods with harmful effects, and chorus fruit, are skipped when *Avoid Harmful Food* is on.
- **Auto-Replant** plants on farmland or soul sand, preferring seeds already in either hand. If it needs another hotbar slot, it restores the original slot in the same tick. *Only Mature Crops* skips crops that were not fully grown.
- **Auto-Tool** picks the hotbar tool with the highest destroy speed for the block you are mining, and prefers correct tools for the block's drops. Tools at or below *Min Durability* are never picked when *Durability Guard* is on. *Switch Back* restores your original slot when you stop mining.
- **Sneak** holds crouch until you toggle the module off. It also unlocks, and disables itself, if you start flying or get on a vehicle.
- **Auto-Reconnect** arms a countdown on the disconnect screen and rejoins the last multiplayer server. `Max Retries` counts attempts since your last successful join. Vanilla reach is about 3 blocks, so Auto-Breed's `Max Range` above that will not always land.

## Configuration files

Everything is stored in `config/abyssalmacros/`:

- `<profile>.json` holds each module's enabled state, favourite star, bind and settings. `default.json` is created on first save.
- `gui-state.json` holds the active profile, theme, window positions, collapsed windows and HUD position. The new layout arranges older windows automatically on first use.

The active profile loads on startup. Freecam and Auto-Mob Killer always load **off**, even when saved while running. Other modules remember their enabled state.

## Verification status

Verified in a development client:

- The mod loads on Minecraft 26.2 with no mixin errors. The mixins for `LocalPlayer`, `MultiPlayerGameMode`, `Minecraft`, and `SoundEngine` all apply.
- A singleplayer world and a local multiplayer server both load. The HUD and the ClickGUI render. Module toggling, expanding settings, enum cycling, and middle-click keybind capture all work through the GUI's own input handlers. Window dragging, collapsing, and slider dragging were not exercised.
- The chat commands ran in-game, including their error paths. Profile save, list, load, and reset work. Only `.help` was not run.
- Auto-Reconnect works end to end. It counted down, retried after a forced server shutdown, and rejoined the server once it came back.
- In temporary 26.2 worlds, Freecam flew, stopped at an obstacle and reversed without moving the player. Chat showed timestamps, the TAB display name included latency, the HUD started off, and the ClickGUI changed theme, moved a starred module and scrolled the mob list.
- Verified nether wart replant with the hoe reselected, Auto-Fish waiting without a rod, automatic turning and attacking a husk, a shulker preview with five diamonds, Shift-drag transfers.
- The selected theme and star survived a restart. An excluded husk stayed unharmed. After selection, attacks paused while Auto-Eat consumed bread, resumed after the idle delay and stopped after nine blocks of travel. A separate run confirmed the macro works through a farm opening with only the mob's feet exposed.
- Unit tests cover settings, camera bounds and obstruction, idle and travel limits, and coordinate matching.

Not verified in play, so please test these yourself:

- Auto-Fish bite detection and the rod swap. These need a real fishing session.
- Shift-scroll, sustained running harvests, Auto-Bonemeal, Auto-Breed, Auto-Refill and Auto-Tool acting on real crops, animals and inventories.
- Live multiplayer player-proximity and sweep safeguards, server-specific TAB layouts, shader compatibility and custom weapon behaviour.
- Omnidirectional Sprint while moving backwards or sideways.

## Notes

- This is a client-side mod. Automation can be detected and punished on servers that forbid it, so check a server's rules first.
- Module binds are keyboard-only. The ClickGUI key is a normal Minecraft keybind.
- The license field is `All-Rights-Reserved`, matching the other mods in this workspace.
