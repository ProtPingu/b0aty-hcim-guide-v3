# 0.1 - Pingu's B0aty HCIM Guide v3

The first version of Dev Pingu's own plugin, built on Previn's B0aty HCIM Guide v3
(1.3.4). Version numbers start again here and go up with every update. This is
everything that changed from Previn's plugin, including what first came out as
1.4.0. The guide's own words are never edited.

## New

**Quests without switching plugins**

- On a quest step, the guide opens that quest in Quest Helper by itself. Where the guide says to stop, it ticks the step, closes the quest and carries on. Quest Helper has to be installed and turned on. Setting: *Let Quest Helper guide quests*.
- Steps that finish a quest wait until the game says the quest is complete, and the step box says so. Steps that only do part of a quest say that too.
- Recipe for Disaster opens the right part for each guest.

**Agility courses**

- Draynor, Al Kharid, Varrock, Canifis, Seers and Pollnivneach rooftops: the next obstacle to click is marked, one after another.
- Gnome, Barbarian, Shayzien and Ape Atoll courses and the Agility Pyramid: every obstacle is marked. In the Brimhaven arena the floor spikes are.
- Setting: *Highlight agility courses*.

**Bank helper**

- Marks what to deposit, and how many of each item to take out. You make every click yourself.
- Rings the deposit inventory button when nothing you carry is needed.
- Opens the bank on just the step's items. A button at the top of the bank, like Quest Helper's, switches between only what you need and your whole bank. Needs RuneLite's Bank Tags plugin. Setting: *Button to show only what you need*.
- Says when you have everything and can close the bank.
- Nothing is marked for deposit when the guide leaves part of a list up to you, such as "combat gear".

**Setup steps, one part at a time**

- Shows where to drag coins and runes, the placeholder lock, the bank PIN settings and Count Check in the Lumbridge graveyard. The PIN keypad is never highlighted.

**Items**

- Items to use, drop, sell or wear are ringed in the inventory with a word on them. Hover over one to read the whole instruction.
- Things to pick up are outlined where they lie, on a table or on the ground, with an arrow and a label such as "Take Bones". The mark goes once you have enough.
- 33 steps such as "Kill a cow & take everything" mark what drops.

**Steps that tick themselves**

- 711 steps have a rule for when they are done: arriving, climbing stairs, talking, killing, making, filling or wearing something.
- 216 steps tick from what you carry: bought, sold, dropped, collected or deposited. Banking something does not count as selling or dropping it.
- Withdraw lists tick once you have everything and close the bank.
- About a hundred lines that only tell you something, such as "Max hit 8", tick themselves. The step box shows them under *Good to know* with the step they are about. Optional things are still yours to tick. Setting: *Auto-tick tips*.

**Look**

- Highlights are neon blue, like Quest Helper's, and one colour setting changes all of them.
- The route on the ground is a bright, glowing line that no longer fades out. Shortest Path's line is drawn in the same colour, also on quests, without changing its saved settings. Setting: *Colour Shortest Path's line too*.
- The step box widens for long text and moves off the chat, inventory and minimap.
- New name, with credits for Dev Pingu and Previn in the sidebar.

## Quests fixed

**Steps that waited too long.** These asked for one conversation or errand, but did not tick until much later in the quest. They now tick after the part they ask for:

- A Tail of Two Cats, At First Light, Below Ice Mountain, Black Knights' Fortress, Contact!, Death Plateau, Desert Treasure I, Dragon Slayer I, Eagles' Peak, Ghosts Ahoy, Grim Tales, Holy Grail, In Aid of the Myreque, Lunar Diplomacy, Meat and Greet, One Small Favour, Prince Ali Rescue, Ratcatchers, Romeo & Juliet, Shadows of Custodia, Shield of Arrav, Tale of the Righteous, Temple of the Eye, The Ascent of Arceuus, The Dig Site, The Final Dawn, The Forsaken Tower, The Golem, The Hand in the Sand, The Ides of Milk, The Lost Tribe, The Restless Ghost, Tribal Totem, Wanted! and Watchtower.

**Steps that never ticked, or let the quest run on.** "Start A Porcine of Interest" kept going after the quest had started, and sent you off to the Strange Hole. About 100 quest steps had a fault like it: they waited for a stage near the end of the quest, or for one the quest had already passed. They now tick when their own part is done:

- **Starting a quest:** A Porcine of Interest, Animal Magnetism, Dragon Slayer I, Enakhra's Lament, Fairytale II - Cure a Queen, Fishing Contest, Getting Ahead, Hazeel Cult, Holy Grail, Icthlarin's Little Helper, Lost City, Monkey Madness I, Mourning's End Part II, My Arm's Big Adventure, Shadow of the Storm, Spirits of the Elid, The Eyes of Glouphrie, The Fremennik Trials, The Garden of Death, The Tourist Trap and Troll Stronghold.
- **Parts of a quest:** At First Light, Below Ice Mountain, Between a Rock..., Bone Voyage, Children of the Sun, Client of Kourend, Creature of Fenkenstrain, Daddy's Home, Demon Slayer, Desert Treasure I, Dragon Slayer I, Eagles' Peak, Elemental Workshop II, Fairytale I - Growing Pains, Garden of Tranquillity, Gertrude's Cat, Ghosts Ahoy, Heroes' Quest, Making History, Merlin's Crystal, Mourning's End Part I, Observatory Quest, Pirate's Treasure, Plague City, Priest in Peril, Ratcatchers, Scrambled!, Shadows of Custodia, Shilo Village, Temple of Ikov, The Depths of Despair, The Final Dawn, The Forsaken Tower, The Golem, The Grand Tree, The Hand in the Sand, The Ides of Milk, The Knight's Sword, Vale Totems and Watchtower.

**Steps mistaken for the end of a quest**

- Vampyre Slayer: talking to Dr Harlow is done once you have the stake.
- Alfred Grimhand's Barcrawl: talking to the bartender in the Jolly Boar Inn is one stop, not the whole crawl.
- Recipe for Disaster: killing the Evil Chicken is only part of Sir Amik Varze's section.

**Wrong or missing places and highlights**

- Druidic Ritual: "Kill a giant rat" leads to the rats near Lumbridge.
- The Restless Ghost: the right coffin is highlighted. Father Urhney and the coffin now follow the quest.
- Scorpion Catcher: two steps lead to the Kharid Scorpions, not to ordinary scorpions.
- Merlin's Crystal and Watchtower: the bats are the giant bats near where the guide has you. The bucket of wax step highlights the beehives.
- Garden of Tranquillity: the plant pots, the Edgeville well, the White Tree, the grapevines and both statues.
- Roving Elves: Islwyn is the one in Isafdar.
- Holy Grail and Desert Treasure I: the High Priest on Entrana. Contact!: the High Priest in Sophanem.
- Recipe for Disaster: the rotten tomatoes, the hopper for the cornflour and the chicken shrine.
- Mourning's End Part I and II: the rotten apple, the cow, the cooked meat, the cheese, the flax, the baby blue dragon and the archery target.
- Monkey Madness I and The Grand Tree: the teak and mahogany trees, the monkey and the gold rocks.
- Shilo Village: Hajedy for the cart, and the landing lights.
- Between a Rock...: Dondakan the Dwarf, and the crucible.
- Also one step each in Animal Magnetism, At First Light, Bear Your Soul, Below Ice Mountain, Demon Slayer, Doric's Quest, Dragon Slayer I, Enlightened Journey, Family Crest, King's Ransom, Monk's Friend, Mudfoot's Big Adventure, One Small Favour, Ratcatchers, Temple of Ikov, Temple of the Eye, The Eyes of Glouphrie, The Knight's Sword, Underground Pass and Wanted!

<details>
<summary><b>Quests that now wait for "quest complete" before moving on (160, with miniquests and Recipe for Disaster parts)</b></summary>

A Kingdom Divided, A Porcine of Interest, A Soul's Bane, A Tail of Two Cats, Alfred Grimhand's Barcrawl, Animal Magnetism, At First Light, Bear Your Soul, Below Ice Mountain, Between a Rock..., Big Chompy Bird Hunting, Biohazard, Black Knights' Fortress, Bone Voyage, Cabin Fever, Children of the Sun, Client of Kourend, Contact!, Cook's Assistant, Creature of Fenkenstrain, Daddy's Home, Death Plateau, Death on the Isle, Defender of Varrock, Demon Slayer, Desert Treasure I, Doric's Quest, Dragon Slayer I, Dream Mentor, Druidic Ritual, Dwarf Cannon, Eadgar's Ruse, Eagles' Peak, Elemental Workshop I, Elemental Workshop II, Enakhra's Lament, Enlightened Journey, Enter the Abyss, Ernest the Chicken, Ethically Acquired Antiquities, Fairytale I - Growing Pains, Family Crest, Fight Arena, Fishing Contest, Garden of Tranquillity, Gertrude's Cat, Getting Ahead, Ghosts Ahoy, Goblin Diplomacy, Grim Tales, Haunted Mine, Hazeel Cult, Heroes' Quest, His Faithful Servants, Holy Grail, Horror from the Deep, Icthlarin's Little Helper, In Aid of the Myreque, In Search of the Myreque, Jungle Potion, King's Ransom, Lair of Tarn Razorlor, Legends' Quest, Lost City, Lunar Diplomacy, Making History, Meat and Greet, Merlin's Crystal, Monk's Friend, Monkey Madness I, Monkey Madness II, Mourning's End Part I, Mourning's End Part II, Mudfoot's Big Adventure, Murder Mystery, My Arm's Big Adventure, Nature Spirit, Observatory Quest, One Small Favour, Pandemonium, Pirate's Treasure, Plague City, Priest in Peril, Prince Ali Rescue, Ratcatchers, Recipe for Disaster, Recipe for Disaster - Evil Dave, Recipe for Disaster - Lumbridge Guide, Recipe for Disaster - Mountain Dwarf, Recipe for Disaster - Pirate Pete, Recipe for Disaster - Sir Amik Varze, Recipe for Disaster - Skrach Uglogwee, Recipe for Disaster - Wartface & Bentnoze, Recruitment Drive, Regicide, Romeo & Juliet, Roving Elves, Royal Trouble, Rum Deal, Rune Mysteries, Scorpion Catcher, Scrambled!, Sea Slug, Shades of Mort'ton, Shadow of the Storm, Shadows of Custodia, Sheep Herder, Sheep Shearer, Shield of Arrav, Shilo Village, Skippy and the Mogres, Sleeping Giants, Song of the Elves, Spirits of the Elid, Tai Bwo Wannai Trio, Tale of the Righteous, Tears of Guthix, Temple of Ikov, Temple of the Eye, The Ascent of Arceuus, The Birds and the Wasps, The Depths of Despair, The Dig Site, The Eyes of Glouphrie, The Feud, The Final Dawn, The Forsaken Tower, The Fremennik Trials, The Garden of Death, The Golem, The Grand Tree, The Hand in the Sand, The Heart of Darkness, The Ides of Milk, The Knight's Sword, The Lost Tribe, The Path of Glouphrie, The Queen of Thieves, The Restless Ghost, The Ribbiting Tale of a Lily Pad Labour Dispute, The Tourist Trap, The Writing's on the Wall, Throne of Miscellania, Tower of Life, Tree Gnome Village, Tribal Totem, Troll Stronghold, Twilight's Promise, Underground Pass, Vale Totems, Vampyre Slayer, Wanted!, Watchtower, Waterfall Quest, What Lies Below, While Guthix Sleeps, Witch's House, Witch's Potion, X Marks the Spot, Zogre Flesh Eaters.

</details>

## Other fixes

- **Guide updated** to the wiki revision of 19 December 2026.
- **Nowhere to go:** more than 1,380 steps now have a place to lead you to, up from 1,109.
- **Wrong places:** about 35 steps went to the wrong place, one of them deep in the Wilderness. "Kill a giant rat" led to Darkmeyer.
- **Cut-off names:** about 25 steps had only part of a name, so nothing was highlighted.
- **Dialogue not highlighted:** it now matches when the game's punctuation differs, as with Father Aereck, and no longer loses its place in long conversations. Hans's playtime option is highlighted too.
- **Draynor agility:** "Train Draynor Agility to 5 Agility" ticks once you have the level and the diary lap. It was never checked before.
- **Shops:** the Forestry kit is highlighted in the Friendly Forester's shop, and so is the Buy button once it is picked. The same goes for other reward shops, and for about a dozen "go there and buy it" steps that highlighted nothing in an ordinary shop.
- **Garlic:** "Collect 4x Garlic" highlights the cupboard upstairs, not just the staircase.
- **Things to use:** Seth's shelves, the beehives, the Rellekka well, the Hemenster chest, the railing over the Salve and three bank chests are highlighted.
- **Basements and dungeons:** the way down was never pointed out. It is now, and the route leads to the entrance when it is known.
- **Leaving a basement, dungeon or upper floor:** when the next step is somewhere else, the ladder or stairs that lead outside are highlighted, with a route to them. Exits into the Wilderness are avoided unless the step is there.
- **Items on the ground:** the route leads to the nearest one, and only when it is near where the guide already has you.
- **Two route lines at once:** only one is drawn when Shortest Path is already going to the same place.
- **A quest's route staying behind** after the guide had moved on.
- **Gloves already in the bag still said "Take".** They now say "Wear".

## Known limits

- About 200 steps that send you somewhere still have no exact spot, mostly later in the guide. Some, such as "Teleport anywhere", do not need one.
- A few quest steps, and steps the game cannot prove, still have to be ticked by hand.
- The automated tests pass, but most of the guide has not been played through with this version. On a hardcore, check where an arrow leads before you follow it.

Everything below is from Previn's original plugin.

# 1.3.4 - Quest routes, diary completion and automatic navigation

- Draw Quest Helper's own routes, such as the safe tunnel route in The Lost Tribe, instead of cutting through them.
- Point to the exact chest or object Quest Helper means when it matches the step, not a nearer one with the same name.
- Stop drawing a route for quest steps done from the inventory.
- Prefer a short walk around over opening a door, and stop treating open doors as closed.
- Resolve shorthand armour lists such as "Studded Body & Chaps" and "Green D'hide Chaps & Vambs".
- Tick steps that finish or hand in a whole diary tier, including two-tier hand-ins like Desert Easy & Medium.
- Add an optional Always use Shortest Path setting that reroutes when the selected step changes.

# 1.3.3 - Quest guidance and stutter fix

- Fix the stutter when scenery loads, worst near the Wilderness Ditch, where an unreachable destination searched the whole scene about a hundred times a tick.
- Follow Quest Helper through steps that depend on what you have already seen or said, which covers Murder Mystery's investigation.
- Stop pinning "Complete <quest>" steps to an NPC or item that shares the quest's name, so Restless Ghost moves on from the ghost.
- Highlight the inventory item a quest step uses, such as the skull for the coffin.
- Highlight both ingredients of an inventory recipe like soft clay, and finish the step once they are combined.
- Follow Elemental Workshop I, The Garden of Death, Alfred Grimhand's Barcrawl, The Path of Glouphrie and three Recipe for Disaster subquests.

# 1.3.2 - Restore bank-number search

- Handle guide bank searches directly so they work without Bank Tags and are not overridden by an active tag tab.
- Accept compact, spaced, and hash-prefixed bank numbers, regardless of letter case.
- Preserve ordinary item searches, unrelated tags, and bank layout slots.

# 1.3.1 - Performance and travel completion

- Batch variable-driven completion checks once per game tick and preserve the route cache when scenery transforms have not changed.
- Resolve travel completion after destination and transport data, correcting the Grand Tree floor and adding plain teleport and home-teleport steps.
- Keep compound, conditional, quest and diary instructions out of proximity completion.
- Add a sidebar action to request the selected destination from the optional Shortest Path plugin.

# 1.3.0 — Quest puzzles and routing

- Show Quest Helper's puzzle answers instead of its "turn on solutions" message: chest codes, door passwords, the stone order on Death Plateau, which guards to mark in Children of the Sun.
- Solve combination locks on screen, marking each dial's arrow with the number of clicks and the Confirm button once they are all set.
- Highlight quest scenery that Quest Helper locates by tile rather than by id, which covers about a quarter of its object steps.
- Draw the line to the nearest of several possible places — a deposit box, a statue, a captain — instead of waiting for one to come into view.
- Follow Ribbiting Tale of a Lily Pad Dispute, and stop showing one puzzle's instructions on a different puzzle.
- Board the right ship for crossings the step does not name a boat for, such as Entrana and Brimhaven, and stop answering island teleports with a dock.
- Send "Head to Varlamore" to Regulus Cento outside Varrock.

# 1.2.0 — Bug fixes

- Keep guide progress separate for each RuneScape account; import existing shared progress once into the first account logged in.
- Fix progress saves stopping during a session and unwanted sidebar jumps.
- Improve quest dialogue, item and shop highlights, including Tribal Totem's combination lock.
- Show mid-quest errands alongside Quest Helper without interrupting its guidance.
- Correct travel boarding points, charter directions and departure-specific captains.
- Improve quest-branch coverage and keep navigation in sync with the current guide step.

# 1.1.0 — Bug fixes

## Following quests

- Quest steps now highlight what Quest Helper highlights: the NPC to talk to,
  the object to search, the raft to board, the rope to use.
- Quest interfaces are guided too, so screens like the Dwarf Cannon repair
  show you which part to click.
- "Start <quest>" steps tick when you start the quest, instead of waiting for
  something much later in it — and they still tick if you had already started.
- Steps that run "until you have X" now stop on the item itself, so the guide
  hands back exactly where it says it does.
- Training, gathering and diary steps no longer tick themselves because an
  unrelated quest happened to move.

## Getting there

- Better routing through closed doors, gates and fences, with the way in
  highlighted rather than a path that stops at a wall.

## Around the interface

- Bank withdrawals, shop stock and ground items are highlighted again.
- Shopkeepers and quest NPCs are marked, not just named in the step text.

## Under the hood

- The plugin repeats far less work each frame and each tick, which should help
  on lower-end machines.
