# purified-mc

minecraft client with an external rust terminal control center. targets minecraft 1.21.4 and 26.3 only.

## run

```sh
cargo run --release -- 1.21.4
```

or:

```sh
cargo run --release -- 26.3
```

rebuild and install the matching fabric mod first. the terminal connects to the running game through a local file bridge in ~/.purified-mc/<version>/. one game instance per version is supported. the root gradle project targets 1.21.4 (java 21); v26 targets 26.3 (java 25). both builds require cargo.

## controls

- up/down: select module
- enter: toggle selected module
- /: search (clear the search text with backspace)
- :: command entry
- q or escape: quit

commands (type : first, then the command and enter):

- `esp on` / `esp off`: toggle the existing entity and block esp group
- `save NAME` / `load NAME`: save or restore enabled modules for this version
- `bind k 74`: bind the terminal key k to module 74 (use the displayed number)
- `unbind k`: remove a terminal keybind
- `version 26.3` or `version 1.21.4`: switch bridge
- `search TEXT`: filter modules
- `help`: show command help

keybinds apply while the terminal is focused, not globally. profiles and binds are stored separately for each version. the esp group toggles modules 10–24; individual controls remain available.

## new modules

- fly: enables flight only when the game grants flight abilities
- double jump: one extra local jump while airborne; server may reject movement
- auto break: continues mining the targeted block through the game interaction manager

the existing modules remain in place. server rules and permissions may restrict behavior. this branch is experimental and has not been compiled or tested in a running game.
