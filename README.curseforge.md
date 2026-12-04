# CrafOps-Compat

**Fixes and quality-of-life improvements for other mods, collected in one place.**

CrafOps-Compat is a companion mod that improves the mods you already play with. More modules are planned over time. The first one is for **[Emotecraft](https://www.curseforge.com/minecraft/mc-mods/emotecraft)**.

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
| **Emote view distance** | Choose how far away other players' emotes are shown. |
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

| Module | Mod needed | Version | Fabric | Forge | Why it is needed |
|---|---|---|:---:|:---:|---|
| Emotecraft | [Emotecraft](https://www.curseforge.com/minecraft/mc-mods/emotecraft) | 2.2.7 (tested with build 50) | Required | Required | The mod this module improves |
| Emotecraft | [playerAnimator](https://www.curseforge.com/minecraft/mc-mods/playeranimator) | 1.0.2 (tested with rc1) | Required | Required | Animation library used by Emotecraft |

> Emotecraft is the only module right now, so Emotecraft and playerAnimator are currently required to start the game with CrafOps-Compat.

### Client and Server

| What you want | Your client | The server |
|---|:---:|:---:|
| Emote folders, faster menu, wheel pages, view distance, settings | Required | Not needed |
| Sync Emote, visible only to you | Required | Not needed |
| Sync Emote, visible to everyone nearby | Required | Required |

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

These projects belong to their authors and are covered by their own licenses. They are not included in CrafOps-Compat.

© 2026 @PPekKunGzDev. All rights reserved. You may not copy, modify, re-upload, or redistribute this mod or its assets without written permission from the author.

CrafOps-Compat is an independent add-on. It is not affiliated with or endorsed by Mojang, Microsoft, or the authors of Emotecraft.
