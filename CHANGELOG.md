# 0.2 - Pingu's B0aty HCIM Guide v3

Everything new and fixed since 0.1. The guide's own words are never edited.

## New

**Minigame teleports**

- On a step such as "use the Soul Wars minigame teleport", the spell is ringed in your spellbook and the minigame is ringed in the Minigames menu. If you have to scroll to it, the scroll bar is ringed. The Grouping tab is marked the same way. 28 steps have this. Setting: *Ring the spell to cast*.

**Trips with more than one part**

- Soul Wars in Bank 2: once you land, the portal back is marked, "Edgeville" is highlighted when it asks where to go, and the step ticks when you come out there. The next step then leads you to the Stronghold of Security.
- The same for the other steps that go through that portal, and for the portals in Ferox Enclave on the Last Man Standing steps.

**Stronghold of Security**

- Leads you down floor by floor: the reward, then the ladder, on all three floors. The step ticks once you have taken the reward on floor 3.
- The next step marks each vine and ladder on the way back up and out.
- The right answer is highlighted at every door, for all 33 questions.
- The step box names the next door to open.
- The two lines about floor 3 (spiders, Catablepon) are shown with that step instead of after it, and your wine is ringed with "Drink".
- "Take the shortcuts through Stronghold of security to the 4th floor" marks the portal and the ladder on each floor.

**The route on the minimap**

- The neon line on the ground is now drawn on the minimap too. Setting: *Path on the minimap*.

**Only take what you need**

- In the bank, a click that takes out more of an item than the step needs does nothing, and the chat says how many you need. In Bank 3 that is one beer, so Withdraw-5 is stopped. Setting: *Stop me taking too many*.
- Where the guide gives no number and the inventory spaces don't settle it, the first click is stopped and a second one goes through.
- Never stopped: coins and runes without a number, "all" of something, food and gear the guide leaves up to you, and items that are not on the step's list.
- If you type a number with Withdraw-X and end up with too many, the extra is marked "Put back" with how many.

**Things to fetch from the bank first**

- If you reach a step without an item it needs, the step box says "First, get from your bank".
- On any quest step, items the quest needs now and that are in your bank are ringed there. The guide's bank button shows them too, instead of saying you don't need anything.

## Fixed

**Doors, vines and ladders**

- The next door to open on your way was only a thin box round one half of it, and easy to miss. Both halves are now outlined and filled in, with an arrow over them. This goes for every shut door or gate on a route.
- In the Stronghold, the step box used to point back at the ladder out while you were still on your way down.

**Overlapping text in the sidebar**

- When the next bank opened by itself, a step's second line could be drawn on top of the grey line under it. Every line now has its own room, at any text size and sidebar width.
- Steps with a video or image link now show their grey line as well.

**Travel steps tick when you land**

- "Travel to Port Piscarilius via Veos" waited for the middle of town, but the ship docks well south of it, so the step stayed open and the route led you on. It now ticks at the dock, and Veos is marked at Port Sarim.
- The same fix for other places where a ship, carpet, quetzal, balloon or teleport drops you away from the middle, such as Kourend Castle, Varlamore, Barbarian Assault, Prifddinas, the Ruins of Uzer and Lunar Isle.
- The Soul Wars step kept pointing at the middle of the island and never moved on.
- "Teleport to Ardy" waited in West Ardougne. It now ticks where the spell lands.
- "Take the Carpet to Pollnivneach" marked the rug merchants in Nardah and Sophanem. It now marks the one at Shantay Pass.
- "Use a games necklace to Games Room or Minigame Teleport" now ticks when you get there.

**The ghostspeak amulet**

- Bank 2 had you bank the amulet and never said to take it out again before the Restless Ghost's coffin. The bank list now includes it, and says what it is for. Bank 97 left it out before Necrovarus in the same way and is fixed too.
- It was not ringed to put on. Once it is in your bag, it is now ringed with "Wear".
- "Talk to Father Urhney ... Wield this" ticked as soon as he handed you the amulet. It now waits until you are wearing it. The plague outfit at the start of Sheep Herder had the same fault.

**Items to click in your inventory**

- The lamp is ringed on "Destroy the lamp", and Yes is ringed in the game's "are you sure" box. Yes is only ever marked for an item the step tells you to destroy or drop.
- 38 more steps ring the item they are about: lamps, quest items to use, armour to wear, books to read, glass to blow and more. "Drop this sword" rings whichever sword you were given.
- Steps such as "Complete Falador Easy Diary [Lamp on Herblore]" ticked as soon as you were handed the lamp. They now wait until you have used it.

## Known limits

- The automated tests pass, but most of the guide has not been played through with this version. The Stronghold's doors and way out are new and have only been checked against the game's own map, and the stop on taking too many has not been tried in a real bank yet. On a hardcore, check where an arrow leads before you follow it.

Notes for earlier versions are on the [releases page](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).
