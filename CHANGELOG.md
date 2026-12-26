# 1.0

The whole guide has now been tested from start to finish. Below is everything changed and fixed since 0.7: first what is new since 0.8, then what came with 0.8. The guide's own words are never edited.

## Newest feature

- **Not needed any more.** Items you can clear out of your bank now say "Done" on them, and pointing at one says why, such as "Rune Mysteries is done". A link in the sidebar lists them all, quest items first, and searching your bank for "not needed" shows only them. An item is listed only when every quest it is for is finished, no later step, quest or diary task wants it, and it is not a tool, a teleport, a supply or worth much. When in doubt it says nothing. Open your bank once so the plugin knows what is in it. You can switch it off in the settings. Its tests pass, but it has not been tried in the game yet, so look twice before you drop or sell something.

## Latest fixes

- **Quest Helper opens on 26 more steps.** It stayed shut on conversations the guide writes without the quest in brackets, such as Bone Voyage, Watchtower and Ratcatchers, on the end of Recipe for Disaster, and on Mudfoot, The Birds and the Wasps, Pandemonium and His Faithful Servants.
- **Starting Recipe for Disaster (Bank 45).** It ticked as soon as you had spoken to the Cook. It now waits until you have used the ashes on the fruit blast, handed the items over and been in the dining room, which the later parts need.
- **Recipe for Disaster, every part.** Steps for Skrach, Sir Amik Varze, the goblins and Awowogei used the instructions of the quest's opening, so many said to talk to the Cook. Each now follows its own part. "Inspect the Goblin & Pirate" and "Inspect Awowogei & Sir Amik Varze" show both guests, and the last steps of Banks 172 to 174 show who to feed.
- **Things to search first.** Snake weed and ardrigal (Bank 38) lead to the vine and the palm you search, and tick once you have them. The lobster in Ghosts Ahoy (Bank 97) leads to the chest it comes out of.
- **Steps that marked an item instead of a place.** The Face in Ratcatchers and the lava eel spot (Bank 121), the golden cannonball (Bank 112), the willow sapling (Bank 122) and the onion and cabbage patches (Bank 107).
- **Mudfoot's Big Adventure and The Birds and the Wasps (Banks 26 and 36).** Both now show each part of the quest in turn. Finishing the wasps quest used to mark ordinary birds.
- **"Not needed any more" and Recipe for Disaster.** It judged every item by the quest's first part, so it could have called the sweetcorn or gnome spice spare too early.
- **Golrie's key (Bank 19).** "Collect Glarial's Pebble" pointed straight at Golrie, who is behind a locked gate. It now takes you down the ladder, to the crate with the key, to the gate and then to Golrie.
- **Dragon Slayer's map parts (Banks 81 and 105B).** The Dwarven Mine step stopped at the magic door and waited for the wrong item, so it could never tick. It now shows what to use on the door and then the chest. Melzar's Maze no longer sends you back to the mine, and it comes before Wormbrain, as in the guide.
- **Quests remember your bank.** Some quest steps look for an item in your bank, and forgot it as soon as you closed it.
- **Clock Tower (Bank 17).** The guide lists it as optional, so the plugin showed no way and never ticked it. It now takes you through the whole quest: all four cogs, the bucket of water for the hot one and the right stairs or ladder each time. It reminds you to keep a rat poison for Ratcatchers, and ticks itself once the quest is complete. To skip it, press Done in the sidebar. Started the quest already? Open Clock Tower in your quest list once, so the plugin knows which cogs are in place. The quest stages were tried on the test copy of the game, and all four cogs were recognised on a real account.
- **Rat poison under the Clock Tower.** The line led to a ladder north of the tower that does not go to the poison. It now leads to the ladder inside the tower.
- **The step box stays where you put it.** Longer text made it grow right and down, over your character, and near an edge or a panel it was pushed towards the middle. It now grows away from the middle: up when it is above your character, down when it is below, and inwards from a side it is next to.

## Six new features

- **Know what to keep.** Point at an item in your bag and it says where the guide uses it, such as "Keep for Bank 79" or "Keep for Demon Slayer". Drop, Destroy, Sell and alchemy say it too, before you click. It stays quiet when you have a spare, or when the guide gets you another one first. Nothing is blocked.
- **Coming up.** A link under the search box lists what the next 5 banks want that you do not have: items, and levels for quests, such as "30 Herblore for this quest. You are 24." You can set it from 1 to 10 banks. Open your bank once, so the plugin knows what is in it. The levels come from the wiki.
- **Find my place.** For joining half way. It works out your bank from your quests, diaries and levels, and shows what you missed on the way. Nothing is ticked until you say so, and there is an Undo.
- **Risky steps.** On 82 steps a hardcore can die on, the step box says whether you have food and a teleport on you. It only looks at your bag and what you wear. It does not know how hard your fight will be, so no warning does not mean safe.
- **Copy a report.** Under the step you are on. It copies the step, where you stand and what the plugin is looking for, ready to paste into a bug report. Your name is not in it, and nothing is sent.
- **Time per bank.** How long you have been in this bank, and a rough guess at the time left once you have finished three. All of it counts while you are logged in.

Keeping, risky steps and time can be switched off in the settings.

The six were tried on the test copy of the game and not on a real account yet. The parts that read quests there used quests that were given to the character.

## How much is tested

**98% of the guide: 2,889 of 2,939 steps.** In 0.8 it was 33%. An automatic test character did the steps one by one, from the first to the last, on a local test copy of the game. It checked the line, the highlights, the shops, the bank and whether each step ticks.

- 2,615 steps ticked by themselves when they were done.
- 256 are tips and notes, which have nothing to do.
- 18 are yours to tick. The game gives no sign for them, or the list has something only you can judge, such as "tick manipulation items".
- 50 could not be tested, as the test copy is older than the live game or lacks something. What they are is at the bottom.

**What this does not say.** The test copy has the map, the people and the items, but not the quests themselves. Quest stages, levels and most items were given to the character, not earned. On a real account the guide has been played up to Bank 11. On a hardcore, still check where an arrow leads before you follow it. The test game also ran out of memory and closed once near the end of the testing. The cause is not known, nor whether the plugin had a part in it. If a step ticks too early, does not tick or points to the wrong place, please [open an issue](https://github.com/ProtPingu/b0aty-hcim-guide-v3/issues).

## New and fixed since 0.8

- **No line to a fairy ring.** "Fairy Ring -> BKR" and 64 steps like it showed the code but not where to use it. The line now goes to the nearest ring you can walk to and marks it.
- **The ring nobody can walk to.** Near Ardougne the nearest ring stands in the zoo's unicorn pen. That one is now skipped and the line goes to the next nearest.
- **Teleports on something you wear.** "Ardy Cloak -> CKS" did not mark the cloak while it was on your back. The worn slot is now marked.
- **Lines to the wrong one of several.** With several rocks, spots or people of the same kind, the line could lead to one far away. It now goes to the nearest one you can get to, and does not swing back and forth between two.
- **Steps with more than one place.** "BIS, AIR" (Bank 51), the two birdhouses, the two seaweed patches and the mushtrees (Bank 63) led to one place only. The line now goes on to the next once the first is done.
- **Shops the guide names.** "From the Stonemason Shop", "from Blast Furnace", "from Hickton's" and 6 more steps led to whichever shop was nearest. They now lead to the one that is named.
- **No line to a shop from below ground.** In Keldagrim the shops were measured from above ground, so "Buy 10 Limestone bricks" and "Buy 40 Coal from Blast Furnace" (Bank 64) had no line. They do now, also from one cave to the next.
- **The wrong floor.** Martin Thwait and Grace in the Rogues' Den (Bank 71), Sigmund (Bank 89) and others were looked for on a floor that does not exist, so the line sent you up or down a ladder. They are put right, and so are the Warrens shopkeeper (Bank 29) and Mori.
- **Rope swings and long bridges.** The way back off the moss giants' island, the rope bridges by Neitiznot and 90 more crossings were missing, so the line stopped in front of them.
- **Lines that led out of a cave you should stay in**, or to an exit with no way to it, as in the cave of the Dramen tree. The line now stays inside when that is where you need to be.
- **A line into a cliff.** Below House on the Hill on Fossil Island (Bank 63) the line ran straight at the rock face, and a ladder in the closed cellar was given as the way up. The line now goes from the camp over the walkway with the two ladders to the stairs west of the house, and marks them.
- **A quest's own items.** "Complete the quest (Use page on Kharedst's Memoirs)" marked the book but nothing else the quest needs. Both are now marked, as in The Forsaken Tower and Tale of the Righteous.
- **"Trade" steps in a shop.** "Trade Oronwen 2x Red, Yellow, Blue, Green dye" did not mark the dyes in the shop.
- **"Using it on".** "Trade cat in for 200 Death Runes by using it on a Civilian" (Bank 56) did not mark the cat.
- **The wrong item in five bank lists** (Banks 63, 119, 122, 134 and 208), such as barley instead of barley seed.
- **Diary steps with no place in them.** "Go back to fishing platform and fish a Shrimp" had no line. The diary task it is for knows the spot, and the line now goes there.
- **"Ardy Cloak -> CLS Fairy Ring to get to Hazelmere"** (Bank 151) did not show its code.
- **Osman's answer, and 19 more like it.** "Talk to Osman" (Bank 12) marked Osman but none of his options. It now marks "No. I think I know everything I need to.", in Prince Ali Rescue as well. 19 other "talk to" steps had the same gap, such as Bob, Captain Cain, Zahur, Safta Doc and Brother Tranquility. The answers come from the wiki's transcripts and have not all been seen in the game yet. My testing missed these, because the people on the test copy do not have the real game's conversations.
- **"Bank 7 Bronze Bars [keep 3 for Tourist Trap] & 10 Ropes" (Bank 13) never ticked**, and only the ropes were marked. The bars now say "Bank 7", or however many are left, and the step ticks once 3 bars and no ropes are left in your bag.
- **"Buy Desert Robes & wear them" (Bank 13) lost its marks too early.** The shirt, robe and boots counted as one item, so with any one of them in your bag the shop stopped marking the other two. Each is now marked until you have it, and the step ticks once all three are worn.
- **Doses and charges read as something to say.** "Waterskin (4)" or "Duelling Rings (8)" showed as "chat 4" and "chat 8". Fixed in 20 steps.
- **More answers in quests.** 69 quest stages in 16 quests now mark what to say, such as in The Lost Tribe, Wanted!, Shadow of the Storm, Ratcatchers and At First Light. Only answers that are clear from the wiki's transcripts are marked. They have not been seen in the game yet.
- **The line to the charter ship crew.** "Buy 100 Soda ash + 100 Buckets of sand" (Bank 16) led to Port Sarim instead of the crew at Port Khazard. It now leads to the nearest dock, also in Banks 22, 25, 56, 69 and 76.
- **"Buy Full Inventory of Balls of wool" (Bank 17) lost its mark after the first one.** The shop now says how many still fit, until your bag is full. The same goes for the wool in Bank 11, the sardines (Bank 29) and the Garden Pies (Bank 73).
- **Drinks and food you buy by talking.** The bartender in the Dragon Inn (Bank 14) had none of his options marked. He does now, and so do the ones in Banks 33, 90, 110, 148 and 152. The answers come from the wiki.
- **Plague robes to drop (Bank 18)** were not marked while you still wore them. They now say "Off" in your worn equipment, then "Drop" in your bag.
- **The 139 planks (Bank 18)** had no line. It now leads to where they lie, north of the Barbarian Outpost agility course.
- **"Cut the orange and lemon into slices" (Bank 20)** marked all of them, but the Fruit Blast after it needs one of each whole. The mark now goes once one is cut.
- **The reward for The Tourist Trap (Bank 13).** Irena asks which skill to train before the quest counts as complete, but nothing was marked and "Use Rewards on Agility" only came up afterwards. Agility is now marked both times she asks, the note shows while you are still on the quest, and it ticks itself once the quest is complete.
- **The same for Shadow of the Storm (Bank 88).** Ranged is now marked, and so is "More", the menu it is behind.
- **Daero's training after Monkey Madness (Bank 150)** now has strength and stamina marked. The answers in all three come from the wiki.
- **Answers that take two lines.** 32 answers in 6 quests, such as Martin the Master Gardener's, were not marked in the chat because the game splits them over two lines.
- **"150 total" of something that does not stack.** "Buy 150 Steel Warhammers & Battleaxes" (Bank 85) and "Buy and smelt 150+ Silver Bars" wanted all 150 in the bag at once, so they never ticked. What you banked on the way now counts.
- **Bank lists that turned down a better version.** 37 lists did not count an item the bank view did, such as a dragon axe, a trimmed glory, the other raw karambwanji or Rada's blessing 2, so the step stayed open. They do now.
- **The line ended short of where the step does.** "Teleport to Ardougne & head to Underground Pass" (Bank 156) led to the middle of Ardougne, and "Enter the Temple of Ikov" (Bank 91) to solid rock. 49 steps now end where they tick off.
- **The nearest rock, tree or person is now the shortest walk.** The plugin went by straight distance, so the line could lead 37 steps round a wall with another clay rock 17 steps away, and change its mind on the way.
- **Diary tasks done during a quest.** "Catch Orange Salamander while passing" (Bank 101) showed the next quest step and no line. 11 such steps now lead to the diary task.
- **The way into a dungeon for a diary task.** Pyramid Plunder's sarcophagus (Bank 102) and the Haunted Mine's mithril (Bank 200) had no line or mark from outside. The line now goes to the door, then the next one, then the thing itself.
- **Two caves side by side.** From the H.A.M. cave the line to the Culinaromancer's Chest ran into rock. It now leads out by the trapdoor and round.
- **"Mine Clay for Book Page 3"** (Bank 95) marked no rocks.
- **The line started a few squares behind you** after a run, until you moved again.
- **A small stutter** in caves and upstairs when a step had nothing to draw.
- **The wrong exit marked for a moment** on starting a step in a cave.
- **Who has to be killed is marked too.** Where a step names a place but waits for a kill, such as the four melee Barrows brothers (Bank 104), only the place was marked. Whoever has to die now gets an outline and an arrow as well.
- **Shortcuts the line did not know.** It now takes stepping stones, rocks, vines and other Agility shortcuts, but only where no other way leads on. In the route check 50 walks that used to break off now go all the way, and none that worked got worse.
- **The nearest bank is the shortest walk.** 246 steps lead to the nearest bank, and "nearest" was a straight line on the map: from Mort'ton it picked Shantay Pass (861 steps) over Varrock East (601). It now goes by the walk itself, and does not change its mind on the way.
- **The same for people, items and shops with more than one place.** The line goes to the one that is the shortest walk, not to one behind a wall.
- **Four talk steps never ticked** (Khorvak, Dondakan, the Snake Charmer and Servius): the game calls them by a longer name than the guide does.
- **"Head South"** (Bank 112) led to a bird in the north, in a fenced-off corner.
- **Quest steps that stayed open a stage too long.** "Talk to Sir Tiffy Cashien" (Wanted!, Bank 113) only ticked after you had also been back to Sir Amik. A quest stage that varies only by where you stand now counts as reached.
- **Places you only reach over an upper floor.** The courtyard of the Arceuus church (Bear your Soul, Bank 118) has no door: you go up the stairs, across and down again. The line stopped at the wall; it now goes to the stairs, and upstairs on to the ones that lead down into the courtyard, not back the way you came.
- **Out of big caves.** Beside Lord Daquarius in Taverley Dungeon there was no line out, because the exit nearest in a straight line is behind rock. The line now goes to the one that is really the nearest to walk to.
- **The right boat.** Six "take the boat" steps led to the wrong dock: from Miscellania to Rellekka they pointed at Weiss, from Pest Control and Land's End to Port Sarim at Karamja, and "Take boat to Mos Le'Harmless" marked nobody. Each now goes to the boat that really lands where the step ends.
- **Ships to and from Entrana** are known to the route map (15 walks that broke off now go all the way).
- **Rocks that need climbing boots** count as a way, so there is a line from Tenzing over Death Plateau to the Troll Stronghold.
- **The shortest of several shortcuts.** Where a place is only reached by something that needs a level, quest or item, the first such way found was used even if another was much shorter: from Tenzing the line went round by Rellekka (890 steps instead of about 150).
- **Grew's island** (Watchtower): the line goes to the branch for the rope swing and marks it, and to the other one on the way back.
- **Lumbridge Easy Diary** (Bank 148) led to Falador; Hatius Cosaintus stands in Lumbridge.
- **Upstairs** the line no longer walks out of a building over thin air to the stairs of the next one.
- **Elf tripwires.** In Tirannwn the line ran straight over a tripwire without a word. The wire is now marked as the next thing to click.
- **Another gate or trapdoor of the same name.** "Head south to H.A.M. Hideout" could mark the trapdoor of Lumbridge Castle, and "All Obor" a gate two rooms on. Where the guide knows the exact thing, one of the same name further off is no longer marked.
- **Cam Torum, the Moons of Peril caves and other caves the game keeps on an upper floor** were cut off on the route map. 12 walks inside them that broke off now go all the way, and there is a line to them from outside.
- **Guardians of the Rift** had no way in on the route map; the line now goes to the portal in the Wizards' Tower basement.
- **Obor's and Bryophyta's Combat Achievements** led nowhere; they now lead to the gate of each lair.
- **"Make 10 Stamina, 10 Super Restore and 10 Prayer Potions"** (Bank 191) never ticked: 30 potions do not fit in a bag. The ones in the bank now count too.
- **"Bank anywhere"** and "Teleport anywhere and bank" never ticked, as there is no list to take out. These 15 steps now tick once the bank is open.
- **Trips only to put things away, or only for things you choose yourself**, never ticked, such as "Bank all but axe and coins" and "Withdraw: Combat Gear, Food & Potions". They now tick once it is put away, or once you have taken something of each and walked off. On Entrana the deposit box counts, as there is no bank.
- **"All pies" and "All Ectotokens"** (Banks 44 and 98) were asked for again as soon as the bank was shut, so those lists never ticked.
- **"14x Lockpick, 36x Noted Lockpick"** (Bank 167) was happy with the 36 alone. It now wants all 50.
- **An axe you may not need.** "Teleport to BKQ and kill Tree Spirits" (Bank 51) waited for the Adamant axe as well, though the guide only wants it below 41 Woodcutting. From 41 on, the Mithril and Rune axes are now enough.
- **The bank at the top of Lumbridge Castle.** For "Bank anywhere" and every other step that takes the nearest bank, the line ran to the spot below it, and once you were upstairs it led off to Shantay Pass. It now marks the stairs, floor by floor, and then the bank.
- **A number that was too high.** The page of 0.8 said 2,679 of 2,681 steps can tick themselves. It counted some bank trips that could not. With the fixes above it is now 2,662; the other 19 say what to do, and you tick them.

## Changed in 0.8

- **"Head to Al Kharid" now leads to who you need there.** When a step only names a town and the next one is somebody to talk to, a quest to start or something to use there, the line goes straight to them and they are marked, here Chancellor Hassan (Bank 12). 25 steps do this. The step still ticks when you reach the town.
- **The extra rotten apple** for Mourning's End Part I (Bank 11) now comes up with "Start Biohazard until you get the samples", under "Along the way". It used to come up only after the samples, when you had already left West Ardougne.
- The apples in the mourners' yard stay marked until you have the extra one, and its step then ticks by itself. The apple the quest puts in the cauldron does not count: before that you need two, after it one.
- **The 5 extra pigeon cages** for One Small Favour (Bank 11) do the same. They are marked behind Jerico's house while you do Biohazard, until you have 6 full ones, or 5 once the quest's own cage has been opened. The empty cage it leaves is not marked and does not count.

## Fixed in 0.8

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

## Not tested

The test copy does not have these, so they are only checked against the game's data:

- The Ides of Milk and Brutus, Mudfoot's Big Adventure, The Birds and the Wasps, The Writing's on the Wall and The Pandemonium.
- Finishing Shield of Arrav, Elemental Workshop I, Creature of Fenkenstrain, Below Ice Mountain, His Faithful Servants and some stages of Recipe for Disaster.
- Some tasks of the Lumbridge, Desert, Kourend and Western Provinces diaries.
- The tunnels under Barrows, the sand pit on Entrana, the Bee box, and the teleport to Prifddinas.
- The bank PIN and Count Check parts of the first bank setup step.
- The menu of minigame teleports and the menu to build furniture in your house.

A few steps have no line or mark, because the guide does not say exactly where or what, such as "Use Remaining Herbs to 76+ Herblore".

## Credits

- **Previn** and contributors, for the [original B0aty HCIM Guide v3 plugin](https://github.com/previns/b0aty-hcim-guide-v3) this one is built on.
- **Zoinkwiz** and contributors, for [Quest Helper](https://github.com/Zoinkwiz/quest-helper), which guides the quests.
- The **[OSRS Wiki](https://oldschool.runescape.wiki)** and its contributors, for [the guide](https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3) and much of the game information.

Notes for earlier versions are on the [releases page](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).
