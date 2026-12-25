# 0.8

Everything changed and fixed since 0.7. The guide's own words are never edited.

## How much is tested

**33% of the guide: 981 of 2,939 steps.** An automatic test character did those steps one by one on a local test copy of the game, mostly from Bank 12 to Bank 56. It checked the line, the highlights, the shops, the bank and whether each step ticks. The other 67% is checked against the game's data but not played yet.

The test copy is a bit older than the live game, so a few steps, such as those of the newest quests, could not be tested there. If a step ticks too early, does not tick or points to the wrong place, please [open an issue](https://github.com/ProtPingu/b0aty-hcim-guide-v3/issues).

## Changed

- **"Head to Al Kharid" now leads to who you need there.** When a step only names a town and the next one is somebody to talk to, a quest to start or something to use there, the line goes straight to them and they are marked, here Chancellor Hassan (Bank 12). 25 steps do this. The step still ticks when you reach the town.
- **The extra rotten apple** for Mourning's End Part I (Bank 11) now comes up with "Start Biohazard until you get the samples", under "Along the way". It used to come up only after the samples, when you had already left West Ardougne.
- The apples in the mourners' yard stay marked until you have the extra one, and its step then ticks by itself. The apple the quest puts in the cauldron does not count: before that you need two, after it one.
- **The 5 extra pigeon cages** for One Small Favour (Bank 11) do the same. They are marked behind Jerico's house while you do Biohazard, until you have 6 full ones, or 5 once the quest's own cage has been opened. The empty cage it leaves is not marked and does not count.

## Fixed

- **Lines to a town that ended in the wrong place.** "Head to Al Kharid" (Bank 12) led to a spot 22 squares from where the step ticks, so it stayed open. The line to a town now ends where the step does.
- **Lines that ended at a fence or a wall.** From Lumbridge, the line to Shantay Pass (Bank 13) ran to the fence beside the toll gate, or off to the west. The plugin now knows which ground joins up all over the map, so a line to somewhere far off goes to the gate, door or path that really leads there.
- **Lines that sent you back and forth.** East of Varrock, heading for the Quetzin (Bank 29), the line pointed north, then turned back to a gate in the south once the next piece of map loaded, over and over. It now goes to the gate from the start.
- **Lines to a place that is walled in.** "Run towards the Agility Pyramid" (Bank 34) stopped 88 squares short, as the spot it leads to is inside the pyramid. The line now goes to the nearest ground beside such a place. It does the same for the Sorcerer's Tower and for Wormbrain in his cell.
- **No line to places below ground.** "Kill a Zombie in Draynor Sewers", "Start Nature Spirit by talking to Drezel" (Bank 43) and about 150 other steps had no line until you were down there. The line now leads to the ladder, trapdoor, manhole or cave that goes there and marks it, also while the lid is still shut.
- **The wrong stairs.** Beside the Varrock manhole, "Talk to Grimesquit" (Bank 114) marked the stairs in the museum, only because they were the nearest ones. The nearest stairs are now a last resort.
- **People the guide has no spot for.** "Talk to Zamorak Mage for Scrying Orb" (Bank 39B) had no line and no mark. It now takes the spot from the quest.
- **The wrong altar.** "Pray at Nature Altar" (Bank 44) marked an altar in the desert, as that one is called Altar as well. Somebody or something of the same name far from where the step is no longer counts.
- **Things on the way that are not doors are marked too**: a broken bridge to jump, rocks to climb, a big gate to enter, a wall to push. The line used to stop in front of them without saying why.
- **Lines over the sea** now end at the boat, such as Captain Barnaby in Ardougne for Brimhaven, and not at the nearest bit of shore.
- **Barcrawl steps that led to the wrong pub.** "Complete the Barcrawl at Port Sarim" led to the Blue Moon Inn in Varrock, and the Dragon Inn step (Bank 21) marked nobody. Each of these steps now marks its own bartender and what to say.
- **The wrong Shipyard (Bank 25).** "Buy 15 Pineapples at the Shipyard" led to a Shipyard out at sea. It now leads to the dock on Karamja, where the steps before and after it are.
- **Names cut short.** "Catch Gourmet implings" looked for the Gourmet in Dorgesh-Kaan and "use it on Lumbridge guide" for the town. Those steps, Soda ash and Limestone bricks now look for the whole name.
- **Items that were not marked.** 38 more steps now mark what to use in the bag, such as "Use Knife on Banana", "use Rope on Eagle", the scorpion cage, logs to burn, seeds to plant and a spade to dig with. Three more mark what to pick up from the ground.
- **Things to buy that the shop did not mark**: uncut rubies (Bank 7), the stew and the desert headpiece (Bank 33), the seeds from Olivia (Bank 47) and iron ore (Bank 181).
- **Quest steps that never ticked.** Catching the last scorpion (Bank 121) now ticks once all three are in the cage. "Check Chaos Altar for incantation" and "Continue Underground Pass" now tell you to tick them yourself, as the game gives no sign.
- **Steps that ticked too late.** "Talk to Regath" (Bank 28) waited until you had also talked to Horace, who comes after him. "Kill a bat & take the bones" (Bank 31) waited for the wax as well. Both now tick when they are done.
- **Teleport spells that were not marked.** "Teleport to POH -> AJP" showed the fairy ring code but not the house spell. That step and nine more, such as "Teleport to Ardy->Rimmington Boat", now mark the spell.
- **"Looking for" things that do not exist.** "Drop Poisoned Sheep feed" (Bank 18) said to look for "Poisoned Sheep". 71 steps had a line like that, and it is gone.
- **Chests marked as doors.** "Take Jug of Water" (Bank 12) marked a closed chest in the palace kitchen as the way in. Chests, drawers, wardrobes and cupboards are no longer doors, and lines no longer go through them.
- Ten steps such as "All Settings -> Disable level-up" and "Rapier -> TOA" were read as ways to travel. They no longer are.
- **What to say to each person.** "Give Chancy the Honey, Da Vinci Ethenea & Hops Sulhpuric Broline" (Bank 12) marked all three men but not the option to pick. It now marks the right vial for whoever you are talking to.
- The same goes for other steps that send you to somebody in the middle of a quest without naming the quest, such as Sanfew, Thurgo, Necrovarus and the Old Man with the toy ship. If more than one option could be right, none is marked.
- **Teleport items that were not marked.** "Teleport to Falador with Teletab" (Bank 12) did not mark the tablet. It does now, and so do 47 more steps, such as the games necklace for Burthorpe, the ring of dueling for Emir's Arena and Castle Wars, Rada's blessing, the necklace of passage and the Book of the Dead.
- 18 more steps, such as "Teleport to Ardy", now mark the spell in the spellbook.
- **Steps that skipped ahead of the quest.** "Walk back to Falador after you get the sword" (Bank 12) pointed at Falador while you still had to talk to Thurgo. It now shows Thurgo and what to say to him until you have the sword, and then Falador.
- Seven more steps had the same problem and now follow the quest first: the orb in Client of Kourend (Bank 29), the Temple Guardian in Priest in Peril (Bank 43), finding Percival in Holy Grail (Bank 76), the mansion in Ratcatchers (Bank 114), Pete's candlestick in Heroes' Quest (Bank 122), and Tegid and the goutweed in Eadgar's Ruse (Bank 135).

## Credits

- **Previn** and contributors, for the [original B0aty HCIM Guide v3 plugin](https://github.com/previns/b0aty-hcim-guide-v3) this one is built on.
- **Zoinkwiz** and contributors, for [Quest Helper](https://github.com/Zoinkwiz/quest-helper), which guides the quests.
- The **[OSRS Wiki](https://oldschool.runescape.wiki)** and its contributors, for [the guide](https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3) and much of the game information.

Notes for earlier versions are on the [releases page](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).
