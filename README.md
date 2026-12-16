# CobblemonProgression

**Progressive Pokémon generation unlocking and natural spawn level control for Cobblemon.**

CobblemonProgression is a lightweight Fabric server-side mod designed to add generation-based progression to Cobblemon servers.

Start your adventure with only Generation 1 Pokémon available in the wild. As players progress through their adventure, server administrators can unlock new generations, gradually expanding the Pokémon available in the world.

The mod is designed to work alongside existing modpacks such as Cobbleverse, without replacing their spawn pools or modifying trainer teams.

## Features

### Generation progression

- Start with Generation 1 (Kanto) unlocked.
- Unlock additional Pokémon generations as your server progresses.
- Pokémon from locked generations cannot spawn naturally.
- Progression is controlled by server administrators through commands.

### Natural spawn level cap

- Set a maximum level for naturally spawned Pokémon.
- Change or disable the level cap at any time.
- The level restriction applies only to natural wild spawns.

### Designed for modded servers

- Designed to preserve existing Cobblemon spawn pools.
- Does not intentionally modify trainer teams, gym leaders, Elite Four teams or other custom trainer Pokémon.
- Pokémon spawned through commands are not affected by the natural spawn restrictions.
- Progression settings are saved in the world, so they persist after restarting the server.

## Commands

All commands require operator permissions.

| Command | Description |
| --- | --- |
| `/cobbleprogress status` | Displays the current progression and level cap. |
| `/cobbleprogress unlock <region>` | Unlocks a region/generation. |
| `/cobbleprogress levelcap <level>` | Sets the maximum level for natural spawns. |
| `/cobbleprogress levelcap off` | Disables the natural spawn level cap. |
| `/cobbleprogress reset` | Resets the generation progression. |

### Examples

Unlock Johto:

```text
/cobbleprogress unlock johto
```

Set the maximum natural spawn level to 25:

```text
/cobbleprogress levelcap 25
```

Disable the level cap:

```text
/cobbleprogress levelcap off
```

Check the current server progression:

```text
/cobbleprogress status
```

## Compatibility

- Minecraft: 1.21.1
- Mod loader: Fabric
- Cobblemon: 1.8.4
- Java: 21
- Server-side mod

The mod requires Fabric Loader, Fabric API and Cobblemon.

## Configuration and saved data

Progression settings are stored in `cobbleprogress.json` in the world directory.

The progression and level cap are managed through in-game commands. No manual configuration file editing is required.

## Important notes

This mod is intended to restrict natural Pokémon spawning. It is not designed to restrict Pokémon used by trainers, gym leaders, Elite Four members or other custom NPC teams.

Always test compatibility with your specific modpack and its custom spawning systems.

---

**Project goal:** Make Cobblemon servers feel like a traditional Pokémon adventure, where new generations become available as players complete their journey.

For the original Spanish project notes, see [README_ES.txt](README_ES.txt).
