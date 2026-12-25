# 0.4 - Pingu's B0aty HCIM Guide v3

Everything new and fixed since 0.3. The guide's own words are never edited.

Many of the new markers are checked against the game's data but have not all been played through yet. If a step ticks too early, does not tick or points to the wrong place, please [open an issue](https://github.com/ProtPingu/b0aty-hcim-guide-v3/issues).

## New look

- The sidebar has a whole new design. Each bank is a stretch of route with a stop for every step, and a penguin in a red hardcore helm marks where you are.
- The top of the sidebar shows your bank, your step in it and how far through the guide you are, with the penguin sliding along the bar. Click the bank's name to pick another bank.
- The step you are on opens up with two buttons: **Done**, and **Show the way**, which draws the path with Shortest Path.
- The list now stays with you as you go from step to step. If you have scrolled away to read ahead, it leaves you there.
- Each bank has a ring that fills up as you finish its steps. Click the ring to tick the whole bank.
- The step box over the game is much smaller. What you still need is orange in the step's own words instead of listed again under them, and it shows which step of the bank you are on. If you want it bigger, set "Step box size" to Large.
- The words on highlighted items have a dark tag behind them, so they are easier to read.
- New icon in the sidebar, in the bank and on the world map.

## Fixed

**The list in the bank**

- The button in the bank opened an empty "guide list" with none of the step's items. It now shows them.
- If nothing the step needs is in your bank, you keep seeing your whole bank, and the button tells you why.

**What to make**

- "What would you like to make?" now has the right thing outlined, like the arrow shafts at Bank 4. The same goes for the anvil and the gold and silver menus at a furnace.
- Where the guide says to blow glass into the best option, that is the best one for your Crafting level.
- Your knife and logs are highlighted for the arrow shafts too.

**Daddy's Home and other quests**

- "Talk to Old Man Yarlo, then destroy all the furniture" kept pointing at Yarlo after you had talked to him. It now moves on to the furniture, one piece at a time, and ticks when all seven pieces are gone.
- "Return to Old Man Yarlo" kept him highlighted while you were building his furniture. It now marks the piece to build next, and him only when all of it is done.
- The same fix for the curator's display case in The Golem and for Necrovarus' robes in Ghosts Ahoy.
- Newer objects in 49 quests were only known by the tile they stand on, or not at all, so some were never highlighted. They now have their own marks.

**Steps that showed nothing**

- About 100 steps had no highlight and no route at all. They now show where to go or what to click: monsters, people, diary tasks, things to pick up and things to use.
- "Teleport anywhere to bank" leads to the bank that is quickest to reach.
- In your house, the room or furniture to build is outlined in the building menus, and so is the space to build it in.
- "Do your Slayer task" outlines the monsters of the task you have and shows how many are left. This comes from RuneLite's own Slayer plugin, so keep that on.
- A few steps pointed at the wrong person or had lost the spot of the item to pick up.

**Steps in two parts**

- "Collect 11 Logs & make 10 into Planks" kept saying to take logs. Once you have 11 it leads you to the Sawmill operator, and the planks are outlined in the menu.
- The same for the bass to fish and then cook, and the supercompost to make and then store with the Tool Leprechaun.

**Varrock Museum quiz**

- In the museum basement the step box said "Quickest way: Walk-up Stairs" with Orlando Smith right in front of you. It no longer sends you back up.
- The step now leads you through the whole Natural History Quiz: Orlando first, with "Sure thing." marked, then each of the 14 plaques until it has its three answers, then back to Orlando for the reward.
- The right answer is outlined in the quiz window, whichever display you open. You can turn it off with "Ring what to click in a menu".

## Credits

- **Previn** and contributors, for the [original B0aty HCIM Guide v3 plugin](https://github.com/previns/b0aty-hcim-guide-v3) this one is built on.
- **Zoinkwiz** and contributors, for [Quest Helper](https://github.com/Zoinkwiz/quest-helper), which guides the quests.
- The **[OSRS Wiki](https://oldschool.runescape.wiki)** and its contributors, for [the guide](https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3) and much of the game information.

Notes for earlier versions are on the [releases page](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).
