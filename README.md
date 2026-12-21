[![Client](https://img.shields.io/badge/Client-blue?logo=data:image/svg+xml;base64,PHN2ZyB2aWV3Qm94PSIwIDAgMTYgMTYiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHBhdGggZmlsbD0ibm9uZSIgc3Ryb2tlPSJ3aGl0ZSIgc3Ryb2tlLXdpZHRoPSIxIiBzdHJva2UtbGluZWNhcD0icm91bmQiIHN0cm9rZS1saW5lam9pbj0icm91bmQiIGQ9Ik0yLjUgMmExLjUgMS41IDAgMCAwIC0xLjUgMS41djVhMS41IDEuNSAwIDAgMCAxLjUgMS41aDExYTEuNSAxLjUgMCAwIDAgMS41IC0xLjV2LTVhMS41IDEuNSAwIDAgMCAtMS41IC0xLjV6TTggMTB2NE01IDE0aDYiLz48L3N2Zz4=)]()
[![Fabric](https://img.shields.io/badge/Fabric-DBD0D4?logo=data:image/svg+xml;base64,PHN2ZyB2aWV3Qm94PSIwIDAgMTQgMTQiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHBhdGggZmlsbD0ibm9uZSIgc3Ryb2tlPSIjMDAwIiBzdHJva2Utd2lkdGg9Ii44IiBkPSJNNy44NSAzYy0uODUgLjUgLTIuMDUgMS4yIC0zLjg1IDNsLTIgMmMtMSAxIC0xIDIgMCAzbDEuNSAxLjVjMSAxIDIgMSAzIDBsMiAtMmMyIC0yIDMuNSAtMi41IDQuNSAtMy41YS43NSAuNzUgMCAxIDAgLTEuNSAtMS41YS43NSAuNzUgMCAxIDAgMS41IDEuNW0wIC0xLjVsLTQuNSAtNC41YS43NSAuNzUgMCAxIDAgLTEuNSAxLjVsNC41IDQuNSIvPjwvc3ZnPg==)](https://fabricmc.net)
[![26.4](https://img.shields.io/badge/26.1%E2%80%AF–%E2%80%AF26.4.1-34AA2F)](https://github.com/thefrostypixel/Pie-Chart-Controls/releases/latest)
<br>
[![GitHub](https://img.shields.io/github/downloads/thefrostypixel/Pie-Chart-Controls/total?logo=github&logoColor=white&label=GitHub&labelColor=0A241B&color=0A241B)](https://github.com/thefrostypixel/Pie-Chart-Controls)
[![CurseForge](https://img.shields.io/curseforge/dt/1857986?logo=curseforge&logoColor=white&label=CurseForge&labelColor=EB622B&color=EB622B)](https://curseforge.com/minecraft/mc-mods/pie-chart-controls)
<!--[![Modrinth](https://img.shields.io/modrinth/dt/aj9QB7xl?logo=modrinth&logoColor=white&label=Modrinth&labelColor=00AF5C&color=00AF5C)](https://modrinth.com/mod/pie-chart-controls)-->

Control the profiler pie chart without conflicting with hotbar slots.

## Features
### Activation mode
When keys control the pie chart or perform their normal actions.
- Simultaneous: Use keys for both at the same time.
- Hold: Hold a selectable key to control the pie chart, use the keys normally otherwise.
- Toggle: Press a selectable key to toggle controlling the pie chart, use the keys normally otherwise.

### Control scheme
How the pie chart is controlled and with which keys.
- Vanilla: Press 0 to go back and 1 to 9 to go to those sub-categories.
- Hotkeys: Press a selectable key to go back and the hotkeys for slots 1 to 9 to go to those sub-categories.
- Custom: Press selectable keys to go back and to sub-categories.
- Navigate: Press selectable keys to go back, to highlight the sub-category above or below the highlighted one, and to go to the highlighted sub-category.

### Visual guides
- Display the activation key above the keys for the sub-categories.
- Darken the keys when control is inactive.
- Display navigation keys next to the current category and sub-categories.

### Category handling
- Prevent navigating into empty categories.

## Mods and libraries
### Required
- [Fabric API](https://modrinth.com/mod/fabric-api)

### Included
- [Frosty Lib](https://github.com/thefrostypixel/Frosty-Lib)

### Recommended
- [Mod Menu](https://modrinth.com/mod/modmenu)

## Building
### `./build`
Build for all supported versions. Places mod-jars in `out/`.

### `./run [<version>]`
Build and start a client running the given Minecraft version, or to the default version if none is provided.

### `./ver [<version>]`
Switches to the given Minecraft version, or to the default version if none is provided. The default version should be selected when commiting to git.

### `./fetch`
Pull the latest built version of Frosty Lib if it is placed in the same folder as Pie Chart Controls.
