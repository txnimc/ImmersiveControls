# Immersive Controls

A controls screen with a keyboard that shows what every key does.

Options > Controls opens a screen with two pages:

- **Keybinds**: a drawn keyboard (100%, 75% or 60%) and mouse. The colors show which keys are free, used, shared or in
  conflict. Click a key, or press it, to see its actions and put others on it. Search finds an action by its name,
  category or key. Keys that are bound but not drawn stand beside the mouse.
- **Settings**: everything from the game's Controls and Mouse Settings screens.

The game's own keybinds and controls screens are one click away. On NeoForge and Forge keys can be combined with Ctrl,
Shift or Alt, and conflicts follow the loader's rules.

Client side only. Settings are in `config/immersivecontrols-client.toml`: the keyboard layout, and `replace` to keep the
game's own Controls screen. Requires [TxniLib](https://modrinth.com/mod/txnilib) (and Fabric API on Fabric).

Built from one source tree for Fabric, NeoForge and Forge across Minecraft versions with
[Stonecutter](https://stonecutter.kikugie.dev/). See
`dev/playtest/README.md` for the automated playtests.

| Minecraft | Loaders |
|---|---|
| 26.4.1 | Fabric, NeoForge |
| 26.1.2 | Fabric, NeoForge |
| 1.21.1 | Fabric, NeoForge |
| 1.20.1 | Fabric, Forge |

## Building

Needs JDK 25 for Gradle (other JDKs are downloaded as needed).

```
./gradlew dist          # all jars into dist/
./gradlew :26.4.1-fabric:runClient
```
