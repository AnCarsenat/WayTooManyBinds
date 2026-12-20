<p align="center">
  <img src="https://raw.githubusercontent.com/AnCarsenat/WayTooManyBinds/master/icon.png" alt="Way Too Many Binds" width="360">
</p>

<h1 align="center">Way Too Many Binds</h1>

<p align="center">
  Search your keybinds by name and press them from a search box,<br>
  instead of hunting through the controls menu.
</p>

<p align="center">
  <img alt="Minecraft 1.21.11, 26.1.x, 26.2, 26.3 and 26.4.x" src="https://img.shields.io/badge/Minecraft-1.21.11%20%7C%2026.1.x%20%7C%2026.2%20%7C%2026.3%20%7C%2026.4.x-5B8731?style=flat-square">
  <img alt="Fabric" src="https://img.shields.io/badge/Mod%20loader-Fabric-C1A87D?style=flat-square">
  <img alt="Client only" src="https://img.shields.io/badge/Environment-Client%20only-4A6C9B?style=flat-square">
  <img alt="GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-6E5494?style=flat-square">
</p>

---

<p align="center">
  <img src="https://cdn.modrinth.com/data/f5klI0gV/images/5f1281683d53e1c21f13ca0a13d3418b2cd042cb.png" alt="The keybind search screen" width="720">
</p>

---

Once you have enough mods installed, the controls menu turns into a scroll
marathon and every convenient key is already taken. This mod gives you one key
that opens a search box: type part of a keybind's name, press Enter, and it
fires the bind for you.

Handy for anything you use too rarely to justify a key of its own.

## Usage

| Keybind | Default | What it does |
| --- | --- | --- |
| Search Keybinds | `Enter` | Opens the search screen |
| Reload Config | unbound | Re-reads the config file without restarting |

Inside the search screen:

| Input | Action |
| --- | --- |
| Type | Filter the list |
| `Up` / `Down`, scroll wheel | Move the selection |
| `Tab` | Move down one entry |
| `Enter`, or click an entry | Press the selected bind and close |
| `Escape` | Close without pressing anything |

The search matches a bind's name and category, and their translation keys too,
so `key.inventory` finds the same entry as `Open/Close Inventory`. Each word you
type can match a different field, so `inventory movement` narrows to inventory
binds in the Movement category.

### MaLiLib mods

When [MaLiLib](https://modrinth.com/mod/malilib) is installed, the search also
lists the hotkeys of the mods built on it, such as MiniHUD, Litematica and
Tweakeroo, including the ones that open their config menus. These hotkeys are
not vanilla keybinds, so they never show up in the controls menu. They work
even when no key is assigned. MaLiLib is optional; without it only vanilla
keybinds are listed.

Their category is drawn in blue. They run the hotkey's action directly rather
than pressing a key, so a hotkey meant to be held (like zoom) only fires once.
Type `malilib` to list only these, or combine it with other words:
`malilib zoom`.

Two toggles sit in the top-left corner of the screen:

| Button | What it does |
| --- | --- |
| `ID` | Shows the raw bind and category ids beneath each entry |
| `↑` | Also draws entries that scrolled off above the search box |

## Configuration

Both toggles are saved to `config/waytoomanybinds/config.json`.

| Key | Default | Effect |
| --- | --- | --- |
| `showBindIDs` | `false` | Show raw ids beneath each entry |
| `drawUndeflowSuggestions` | `false` | Draw entries above the search box |

The misspelling in the second key is part of the file format, so leave it
written as it is here.

## Supported versions

| Minecraft | Java | Notes |
| --- | --- | --- |
| 26.4 – 26.4.1 | 25 | Screens render without mouse and delta parameters; the mouse position comes from the extractor. One jar covers both patches |
| 26.3 | 25 | Input runs on SDL instead of GLFW; key codes come from `InputConstants` |
| 26.2 | 25 | Screens are opened through `Minecraft.gui` instead of `Minecraft` |
| 26.1 – 26.1.2 | 25 | Minecraft ships unobfuscated, so Loom does not remap the mod. One jar covers every 26.1 patch |
| 1.21.11 | 21 | Built against Mojang mappings and remapped to intermediary |

Client-side only, so nothing is needed on the server. Requires Fabric API.

## Building

The project uses [Stonecutter](https://stonecutter.kikugie.dev/) to target
several Minecraft versions from a single source tree. Version-specific code is
selected with `//?` comments, and each target has its own properties in
`versions/<version>/gradle.properties`.

```sh
./gradlew buildAll          # build every supported version
./gradlew ":26.4:build"     # build a single version
```

Each version writes its jar to `versions/<version>/build/libs/`. There is no jar
in the repository root — the root project is only the Stonecutter controller.

To switch which version the IDE resolves against, edit the
`stonecutter.active(...)` call in `stonecutter.gradle`, or run the generated
`stonecutterSwitchTo<version>` task.

### Adding a version

1. Add it to `versions(...)` in `settings.gradle`.
2. Create `versions/<version>/gradle.properties` with `minecraft_version`,
   `fabric_version` and `java_version`.
3. Add it to the `minecraft` matrix in `.github/workflows/build.yml` and
   `.github/workflows/publish.yml`.

## Credits

Based on [TooManyBinds](https://modrinth.com/mod/toomanybinds) by
[Ryhon0](https://github.com/Ryhon0), licensed GPL-3.0.

Ryhon0 dropped the project and archived it (same on github), that's why I updated it to newer versions. I needed it. Others may need it too so I shared it.

Not associated with NebelNidas and dzwdz's
[too-many-binds](https://github.com/ReviversMC/too-many-binds). The upstream mod
this one is based on was given permission to use the name "Too Many Binds"; this
one goes by "Way Too Many Binds". If you want support for Minecraft versions
older than 1.20, use that mod instead.
