# To do: crash when the player dies (CurseForge report)

Status: not started. This branch only holds the report and a plan. Not reproduced yet, and not yet confirmed to be caused by
Matter Overdrive.

## Report
CurseForge comment by Drywall_Consumer, 2026-11-09: "i get a crash when i die". No reply yet.
Link: https://www.curseforge.com/minecraft/mc-mods/matter-overdrive-unofficial-port/comments

The comment contains only the "mixins in stack" part of the crash report. It has no exception, "Caused by", stack trace,
Minecraft version, loader or Matter Overdrive version. The listed mixins target `MinecraftServer` and
`IntegratedServer`, so the crash happened on the singleplayer server thread. None of them belongs to Matter Overdrive.
Mods named in the list: ModernFix, Lexiconfig, Texture Editor, Headshots, AllTheLeaks, Fabric API (lifecycle events,
resource loader), Lithoform, Strike After Swing (`strikeafterswing.forge120.mixins.json`), KubeJS, Citadel, Immersive
Optimization, Polymer, Lithostitched, Blueprint.
Fabric API mixins next to Forge/NeoForge mods (KubeJS, Citadel, Blueprint, AllTheLeaks) point to NeoForge with Sinytra
Connector. This is a guess, not confirmed.

## Next steps
1. Ask the reporter for the whole crash report (crash-reports/crash-*.txt, or latest.log) on mclo.gs, plus the Minecraft
   version, loader, Matter Overdrive file name, and whether they were an android when they died.
2. Our code that runs at death or respawn: `android/Android.java` `onRespawn` (energy recharge on respawn, `sync`),
   `quest/QuestEvents.java` `onDeath` (quest progress on `LivingDeathEvent`), plus whatever keeps android data across the
   player clone. Check these first against the stack once we have it.
3. Reproduce on the same version and loader: die as a normal player and as an android, by void, mob, lava and `/kill`,
   with keepInventory off and on. If they use Connector, also try with Connector and Fabric API.
4. Fix on `main`, then carry the fix to the version branches (`1.21.8`, `1.21.5`, `1.21.4`, `1.21.3`, `1.21.1`,
   `fabric-*`) as `CLAUDE.md` describes.
