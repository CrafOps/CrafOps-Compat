# CrafOps-Compat

**Fixes and quality-of-life improvements for other mods, collected in one place.**

CrafOps-Compat is a companion mod that improves the mods you already play with. Each module turns on only when the mod it supports is installed, so you only need the mods you actually use. More modules are planned over time.

---

## Emotecraft Module

Emotecraft: emote folders, sync, a faster menu and in-game settings.

### Features

| Feature | What it does |
|---|---|
| **Emote folders** | Organize custom emotes into subfolders and browse them in the *All Emotes* list. |
| **Faster emote menu** | Files that have not changed are kept in memory, so large emote collections reopen much faster. |
| **Sync Emote** | Join a nearby player's emote from the same point in the animation. |
| **More wheel pages** | Set the emote wheel to anywhere from 1 to 50 pages, without restarting the game. |
| **Emote view distance** | Emotes of players beyond your chosen distance are hidden, and show again when they come back in range. |
| **In-game settings** | Click the CrafOps icon on the emote wheel to change every option. |

---

### Sync Emote

Open the emote wheel next to a player who is emoting, then press **Sync Emote**.

The mod picks the right mode automatically:

| Where you play | Mode | Who sees you in sync |
|---|---|---|
| Singleplayer or LAN host with the mod | Server | Everyone nearby |
| Server with the mod installed | Server | Everyone nearby |
| Server without the mod | Client only | Only you |

> LAN guests and server players need CrafOps-Compat and Emotecraft installed to use server mode.

---

### Emote Folders

Put your emotes inside the `emotes` folder of your game directory. Subfolders can be up to three levels deep.

```text
emotes/
├── wave.json
├── Dances/
│   ├── disco.json
│   ├── disco.png      (optional icon)
│   └── disco.nbs      (optional song)
└── Reactions/
    └── Happy/
        └── cheer.json
```

An icon or song is picked up when it has the same file name as the emote.

---

### Settings

Open the emote wheel and click the **CrafOps icon**. Settings are saved to `config/crafops_compat.json`.

| Setting | Description | Default | Range |
|---|---|:---:|:---:|
| Emote Folders | Load emotes from subfolders | On | On / Off |
| Wheel Pages | Number of pages on the emote wheel | 10 | 1-50 |
| List Page Size | Emotes added per scroll step in the list | 20 | 1-200 |
| Sync Distance | Maximum distance to sync with a player, in blocks | 10 | 1-256 |
| Visible Distance | Maximum distance to see other players' emotes, in blocks | 32 | 1-128 |
| Debug options | Extra log output for troubleshooting | Off | On / Off |

> If you lower the number of wheel pages, emotes assigned to the removed pages may be lost after a restart.


## Figura Module

Figura: players who join later see your avatar toggles.

### The problem

Figura sends a ping only once. A player who joins after you toggled something on your action wheel sees the default look.

### Features

| Feature | What it does |
|---|---|
| **Ping memory** | Remembers the latest arguments of each of your `sync_` pings. |
| **Resend on join** | When a new player joins, your pings are sent again once, about 5 seconds later. |
| **Gentle on rate limits** | Pings are sent one per second, and the wait is capped at 15 seconds when many players join. |
| **Owner only** | Only the avatar owner needs CrafOps-Compat. Viewers just use Figura. No server or backend changes. |

---

### Use it in your avatar

Start the ping name with `sync_` and send the value you want, not a "flip" command, because players who already have it receive it again.

```lua
local armorVisible = true

function pings.sync_armor(visible)
    armorVisible = visible
    vanilla_model.ARMOR:setVisible(visible)
end

if host:isHost() then
    local page = action_wheel:newPage()
    action_wheel:setPage(page)
    page:newAction()
        :title("Armor: hidden"):toggleTitle("Armor: shown")
        :item("minecraft:iron_chestplate")
        :toggled(armorVisible)
        :onToggle(function(state) pings.sync_armor(state) end)
end
```

Pings with other names are left alone.

---

### Good to know

- Your avatar must be uploaded to the Figura backend, the same as for any ping.
- A new viewer who has not finished loading your avatar when the ping arrives will miss it.
- Players already on the server who simply walk into range do not trigger a resend.
- Memory is cleared when you reload or change your avatar, or leave the server.

---

### Settings

In `config/crafops_compat.json`:

| Setting | Description | Default |
|---|---|:---:|
| `figura.resyncPings` | Resend `sync_` pings when a player joins | `true` |
| `debug.figuraSync` | Write remembered and resent pings to the log | `false` |


---

## Requirements

### Core

Needed no matter which module you use.

| Requirement | Fabric | Forge |
|---|:---:|:---:|
| Minecraft | 1.20.1 | 1.20.1 |
| Java | 17 | 17 |
| Mod loader | Fabric Loader 0.20.1 or newer | Forge 47 or newer |
| [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) | Required | Not needed |

### By Module

Install the mods of the modules you want. All of them are optional.

| Module | Mod needed | Version | Fabric | Forge | Why it is needed |
|---|---|---|:---:|:---:|---|
| Emotecraft | [Emotecraft](https://www.curseforge.com/minecraft/mc-mods/emotecraft) | 2.2.7 (tested with build 50) | Required | Required | The mod this module improves |
| Emotecraft | [playerAnimator](https://www.curseforge.com/minecraft/mc-mods/playeranimator) | 1.0.2 (tested with rc1) | Required | Required | Animation library used by Emotecraft |
| Figura | [Figura](https://www.curseforge.com/minecraft/mc-mods/figura) | 0.1.6 | Required | Required | The mod this module improves |

### Client and Server

| What you want | Your client | The server |
|---|:---:|:---:|
| Emote folders, faster menu, wheel pages, view distance, settings | Required | Not needed |
| Sync Emote, visible only to you | Required | Not needed |
| Sync Emote, visible to everyone nearby | Required | Required |
| Figura ping resend | Required (avatar owner) | Not needed |

"Required" means CrafOps-Compat together with every mod listed for the module. A server that runs the mod uses its own `config/crafops_compat.json` to decide the maximum sync distance.

NeoForge support is planned together with Minecraft 1.21.1.

---

## Installation

1. Install Fabric or Forge for Minecraft 1.20.1.
2. Add the core requirements for your loader to the `mods` folder.
3. Add the mods listed for each module you want to use.
4. Add the CrafOps-Compat file that matches your loader.
5. Start the game.

---

## Credits & License

| | |
|---|---|
| **Author** | @PPekKunGzDev |
| **Website** | [ppekkungz.in.th](https://ppekkungz.in.th) |
| **License** | All Rights Reserved |

### Third-Party Credits

| Project | Author | Used for |
|---|---|---|
| [Emotecraft](https://www.curseforge.com/minecraft/mc-mods/emotecraft) | KosmX | The mod improved by the Emotecraft module. Subfolder loading follows the way Emotecraft loads its own emote files. |
| [playerAnimator](https://www.curseforge.com/minecraft/mc-mods/playeranimator) | KosmX | Animation library used by Emotecraft |
| [Figura](https://www.curseforge.com/minecraft/mc-mods/figura) | FiguraMC | The mod improved by the Figura module |

These projects belong to their authors and are covered by their own licenses. They are not included in CrafOps-Compat.

© 2026 @PPekKunGzDev. All rights reserved. You may not copy, modify, re-upload, or redistribute this mod or its assets without written permission from the author.

CrafOps-Compat is an independent add-on. It is not affiliated with or endorsed by Mojang, Microsoft, or the authors of Emotecraft and Figura.
