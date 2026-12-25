# 0.7 - Pingu's B0aty HCIM Guide v3

Everything changed and fixed since 0.6. The guide's own words are never edited.

If you use 0.6, please update: this version takes out two things that may not fit the rules for RuneScape plugins.

Many of the markers and ticks are checked against the game's data but have not all been played through yet. If a step ticks too early, does not tick or points to the wrong place, please [open an issue](https://github.com/ProtPingu/b0aty-hcim-guide-v3/issues).

## Removed, and why

Two things added in 0.6 came too close to what Jagex and RuneLite do not allow, so they are gone. This came up when the plugin was checked against their published rules.

- **Witch's House safe spots.** The shed fight no longer marks where to stand. The experiment is still highlighted.
  - *Why:* [Jagex's rules for third-party clients](https://secure.runescape.com/m=news/third-party-client-guidelines?oldschool=1) do not allow a plugin to show by itself where to stand in a boss fight. Those rules are written about bigger bosses than this one, but marking each move as the experiment walked was too close to that.
- **Tiles marked during a fight.** Tiles that Quest Helper marks are hidden again while the enemy is highlighted, as they were before 0.6.
  - *Why:* the same rule. Showing them in the middle of a fight was added for the safe spots.
- **Filling in the amount for you.** When the bank asks how many, the number you need is still shown, but you type it yourself.
  - *Why:* [RuneLite](https://github.com/runelite/runelite/wiki/Rejected-or-Rolled-Back-Features) counts a plugin that puts text in the chatbox as autotyping, even if you clicked to make it happen.

## Fixed

- **Somebody upstairs.** "Talk with Sanfew upstairs" (Bank 10) marked nothing until you were within 25 tiles of his stairs. The stairs are now marked as soon as they load.
- 37 steps like it, such as Duke Horacio, Juliet, Merlin and the Grand Tree shops, now mark the stairs that really lead there. Some could point at another building's ladder before.
- **Quest Helper opening too early.** It opened Plague City while you were still being sent to Heckel Funch for the dwellberries, milk and chocolate dust. It now opens once you have them and the guide moves on to the quest.
- The same goes for 19 more steps that only buy, gather or make supplies for a quest, such as the 13 molten glass for Observatory Quest and the bronze wire for Shilo Village. Those now mark the furnace, anvil, person or items you need instead.

## Credits

- **Previn** and contributors, for the [original B0aty HCIM Guide v3 plugin](https://github.com/previns/b0aty-hcim-guide-v3) this one is built on.
- **Zoinkwiz** and contributors, for [Quest Helper](https://github.com/Zoinkwiz/quest-helper), which guides the quests.
- The **[OSRS Wiki](https://oldschool.runescape.wiki)** and its contributors, for [the guide](https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3) and much of the game information.

Notes for earlier versions are on the [releases page](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).
