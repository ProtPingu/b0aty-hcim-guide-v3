# 1.1

Changes since 1.0. The guide's own words are never edited.

How this was checked: all the automated tests pass, and around 35 of the changed steps were walked in the test copy
of the game. The rest were checked against game data only, and none of it has been played on a real account yet. The
newest quests are not in the test copy.

## New

- **The skill for an XP lamp.** When a lamp asks which skill to put it on, the one the guide wants is outlined, and pointing at it says where the guide says so. That is Herblore for nearly every lamp, as the guide's introduction asks, Prayer for the lamps from Mudfoot's Big Adventure and The Ides of Milk, and Farming for the Ardougne diary lamp at Bank 60. If the lamp cannot go on that skill, or the guide does not say, nothing is outlined. You still pick and confirm it yourself. It goes with "Ring what to click in a menu" in the settings. It has not been tried in the game yet, so read the skill before you confirm. The idea comes from the Stepwise plugin.

## Fixes

- **Every step of the route read again.** Each was checked for three things: does it tick, does it mark
  something, and does it say where to go. About 150 were wrong in some way and are fixed. The main ones:
  - **Steps that never ticked, or ticked at the wrong time.** Birdhouses tick once they are placed *and*
    seeded. The five Rogue pieces, Barrows and Moons gear count from your bank as well. The Mudfoot outlaws,
    the Jogre and the Death Wing go by the game's own record instead of the kill.
  - **Steps that marked nothing, or the wrong thing.** Now marked: the furnace for the lightning conductor, the
    garden patches and statues of Garden of Tranquility, the Mogre fishing spots, the fountain in Varrock,
    the right estate agent, Tempoross's boat, and Servius in Cam Torum rather than the one far away.
  - **Steps that did not say where the item is.** The magic whistles, the coal tar barrels, the buckets of
    sand, the raw karambwanji, and shopping trips with more than one shop are led to one thing at a time.
  - **Help that stopped too early.** Lost City, One Small Favour, The Final Dawn and Ethically Acquired
    Antiquities went quiet with the step still open. The help now stays until it ticks.
- **Things to take during a quest are shown during it.** The bones in Tree Gnome Village and The Feud, the
  gold ore in Between a Rock, and nine errands of Legends' Quest used to come up only after the quest was over. They now stand under the quest's own step.
- **Every quest compared with Quest Helper 4.19.0.** The built-in instructions are up to date with it and know
  about 2,300 more situations, so they follow what you have done more closely.
- **Two quests in one step.** "Complete Ernest the Chicken & Vampyre Slayer" and "Rum Deal & Cabin Fever"
  follow the first until it is finished, then the second.
- **Optional steps no longer hold you up in the count.** The Barrows portal, and black armour for those who
  sided with the Phoenix Gang.

## Credits

- **Previn** and contributors, for the [original B0aty HCIM Guide v3 plugin](https://github.com/previns/b0aty-hcim-guide-v3) this one is built on.
- **Zoinkwiz** and contributors, for [Quest Helper](https://github.com/Zoinkwiz/quest-helper), which guides the quests.
- The **[OSRS Wiki](https://oldschool.runescape.wiki)** and its contributors, for [the guide](https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3) and much of the game information.

Notes for earlier versions are on the [releases page](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).
