# Pingu's B0aty HCIM Guide v3

A RuneLite plugin that walks you through [B0aty's HCIM Guide V3][guide] in game.
It shows you where to go, who to talk to and what to click, one step at a time,
in the style of Quest Helper.

This is Dev Pingu's version of [Previn's B0aty HCIM Guide v3][original].
**[What is new in this version](CHANGELOG.md)** and [every version so far](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).

> **98% of the guide was tested for 1.0**, by an automatic character on a local test copy of
> the game. About 150 steps have changed since. Around 35 of those were tried again there, the
> rest were checked against game data only. On a real account it has been played up to Bank 11. On a hardcore, check
> where an arrow leads before you follow it.

[original]: https://github.com/previns/b0aty-hcim-guide-v3
[guide]: https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3

![A route drawn to the target, with the step box and the sidebar](docs/path.webp)

*The current step, its target and a route to it. You can change the highlight
colour.*

<!-- stats: counted from guide.json, refresh with each version -->
## How far along it is

| | This version (1.1) | Original (1.3.4) |
| --- | --- | --- |
| Quests with step-by-step guidance | **166** | 158 |
| Quest instructions with something marked | **6,087** of 6,095 (99.9%) | 5,124 of 5,223 (98%) |
| Guide steps with something to follow | **2,663** of 2,663 (100%) | 2,115 of 2,792 (75%) |
| Guide steps that can tick themselves | **2,650** of 2,663 (99.5%) | 1,318 of 2,792 (47%) |
| Achievement diary tasks guided | **217** | 217 |
| Bank trips with a list of what to take or put away | **298** | 229 |
| Agility courses marked | **12** | 0 |
| Played on a real account so far | Up to Bank 11 | Not stated |
| Steps tested, in the full 1.0 | 2,889 of 2,939 (98%) | Not stated |

Both are counted the same way, from the data inside each plugin. Quests include miniquests
and the parts of Recipe for Disaster. Tips, notes and optional steps are left out. The
step totals differ because this version uses a newer copy of the guide and sorts out more
of those tips. Quest lines that are only a cutscene or a wait are left out too, since there is
nothing to mark. The steps were tested on a test copy of the game that has no quests of its
own: quest stages were given, not earned. So [tell me](https://github.com/ProtPingu/b0aty-hcim-guide-v3/issues) if something is off.

This version is built on [Previn's original][original], so much of it is Previn's work. The
quest instructions in both come from [Quest Helper](https://github.com/Zoinkwiz/quest-helper).

<details>
<summary><b>All 166 quests</b></summary>

Alfred Grimhand's Barcrawl, Animal Magnetism, The Ascent of Arceuus, At First Light, Bear Your Soul, Below Ice Mountain, Between a Rock..., Big Chompy Bird Hunting, Biohazard, Black Knights' Fortress, Bone Voyage, Cabin Fever, Children of the Sun, Client of Kourend, Clock Tower, Contact!, Cook's Assistant, Creature of Fenkenstrain, Daddy's Home, Death Plateau, Death on the Isle, Defender of Varrock, Demon Slayer, The Depths of Despair, Desert Treasure I, The Dig Site, Doric's Quest, Dragon Slayer I, Dream Mentor, Druidic Ritual, Dwarf Cannon, Eadgar's Ruse, Eagles' Peak, Elemental Workshop I, Elemental Workshop II, Enakhra's Lament, Enlightened Journey, Enter the Abyss, Ernest the Chicken, Ethically Acquired Antiquities, The Eyes of Glouphrie, Fairytale I - Growing Pains, Fairytale II - Cure a Queen, Family Crest, The Feud, Fight Arena, The Final Dawn, Fishing Contest, The Forsaken Tower, The Fremennik Trials, The Garden of Death, Garden of Tranquillity, Gertrude's Cat, Getting Ahead, Ghosts Ahoy, The Giant Dwarf, Goblin Diplomacy, The Golem, The Grand Tree, The Great Brain Robbery, Grim Tales, The Hand in the Sand, Haunted Mine, Hazeel Cult, The Heart of Darkness, Heroes' Quest, Holy Grail, Horror from the Deep, Icthlarin's Little Helper, The Ides of Milk, Imp Catcher, In Aid of the Myreque, In Search of the Myreque, Jungle Potion, King's Ransom, A Kingdom Divided, The Knight's Sword, Lair of Tarn Razorlor, Legends' Quest, Lost City, The Lost Tribe, Lunar Diplomacy, Making History, Meat and Greet, Merlin's Crystal, Monk's Friend, Monkey Madness I, Monkey Madness II, Mourning's End Part I, Mourning's End Part II, Murder Mystery, My Arm's Big Adventure, Nature Spirit, Observatory Quest, Olaf's Quest, One Small Favour, Pandemonium, The Path of Glouphrie, Perilous Moons, Pirate's Treasure, Plague City, A Porcine of Interest, Priest in Peril, Prince Ali Rescue, The Queen of Thieves, Ratcatchers, Recipe for Disaster - Another Cook's Quest, Recipe for Disaster - Culinaromancer, Recipe for Disaster - Evil Dave, Recipe for Disaster - King Awowogei, Recipe for Disaster - Lumbridge Guide, Recipe for Disaster - Mountain Dwarf, Recipe for Disaster - Pirate Pete, Recipe for Disaster - Sir Amik Varze, Recipe for Disaster - Skrach Uglogwee, Recipe for Disaster - Wartface & Bentnoze, Recruitment Drive, Regicide, The Restless Ghost, The Ribbiting Tale of a Lily Pad Labour Dispute, Romeo & Juliet, Roving Elves, Royal Trouble, Rum Deal, Rune Mysteries, Scorpion Catcher, Scrambled!, Sea Slug, Shades of Mort'ton, Shadow of the Storm, Shadows of Custodia, Sheep Herder, Sheep Shearer, Shield of Arrav, Shilo Village, Skippy and the Mogres, Sleeping Giants, Song of the Elves, A Soul's Bane, Spirits of the Elid, Tai Bwo Wannai Trio, A Tail of Two Cats, Tale of the Righteous, Tears of Guthix, Temple of Ikov, Temple of the Eye, Throne of Miscellania, The Tourist Trap, Tower of Life, Tree Gnome Village, Tribal Totem, Troll Stronghold, Twilight's Promise, Underground Pass, Vale Totems, Vampyre Slayer, Wanted!, Watchtower, Waterfall Quest, What Lies Below, While Guthix Sleeps, Witch's House, Witch's Potion, The Writing's on the Wall, X Marks the Spot, Zogre Flesh Eaters.

</details>
<!-- /stats -->

## What it does

**Shows you where to go**
- Highlights the NPC, object or item for the current step, with an arrow, a
  route on the ground and the minimap, and minimap and world map markers.
- Highlights the dialogue option to pick.
- Outlines the skill the guide puts an XP lamp on.
- Points out the ladder or stairs when you need to leave a basement, dungeon or
  upper floor.

**Runs your quests**
- Opens the right quest in Quest Helper when the guide reaches it, closes it
  where the guide says to stop, then carries on with the next step.

**Lights up agility courses**
- Marks the next obstacle on the rooftop courses, and every obstacle on the
  others the guide uses.

**Helps at the bank**
- Marks what to deposit, what to take out and how many.
- Has a button that switches between only what you need and your whole bank.
- Stops a click that takes out more of an item than the step needs.
- Tells you which of it to wear, and when you have everything.
- Search `bank150` in your bank to see everything bank 150 needs.

**Tells you what to do with your items**
- Labels inventory items **Use**, **Drop**, **Sell** or **Wear**. Hover over one
  for the full instruction.
- Outlines items to pick up, on the ground or on a table.

**Helps you plan**
- Says which items to keep, and for which bank or quest, before you drop, sell or alch them.
- Lists the items and levels the next banks want that you do not have.
- Finds your place in the guide if you join half way.
- Checks for food and a teleport on 82 risky steps. It does not know how hard the fight is.
- Marks what you can clear out of your bank: items no later step, quest or diary task needs.
- Shows your time per bank, and a rough guess at the time left.
- Copies a bug report for you to paste.

**Ticks steps off for you**
- Steps tick themselves once the game shows they are done. Optional ones are
  yours to tick.

It never clicks, moves or banks for you. You do everything yourself.

## Install

It is not on the Plugin Hub, so for now you run it from source.

1. Install **Java JDK 21**, for example from [Adoptium](https://adoptium.net).
   Versions 11 to 23 work.
2. On this page, click **Code > Download ZIP** and unzip it.
3. Open a terminal in the unzipped folder and run:

   Windows:
   ```
   .\gradlew.bat run
   ```
   Mac or Linux:
   ```
   ./gradlew run
   ```

RuneLite opens with the plugin loaded. The first start takes longer because it
downloads what it needs.

**Using a Jagex account?** In the RuneLite window that opens, click the Jagex
auth icon in the sidebar, choose **Add Jagex Account** and log in. Then pick your
character and press **Play Now**. RuneLite explains this [on its wiki][jagex].

[jagex]: https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts

**Plugins to turn on**

| Plugin | What it is for |
| --- | --- |
| Quest Helper (Plugin Hub) | Guiding you through quests. Without it, the plugin shows its own copy of the quest steps. |
| Bank Tags (built in) | Opening the bank on just the items you need |
| Shortest Path (Plugin Hub, optional) | Routes across the whole map, and the quickest teleport or fairy ring to use |

## Using it

Click the guide icon in the RuneLite sidebar. You will see every bank and step,
with the one you are on highlighted.

<img src="docs/panel.png" alt="The step list in the sidebar" width="235">

- **Already started the guide?** Click the bank's name at the top of the sidebar and pick yours.
- **Tick a step yourself** by clicking it.
- **Long trips:** click **Show the way** on the step you are on, or turn on **Always use
  Shortest Path** in the settings.

Handy settings:

<img src="docs/settings.png" alt="The plugin's settings in RuneLite" width="235">

| Setting | What it does |
| --- | --- |
| Highlight colour | Changes the colour of every highlight |
| Let Quest Helper guide quests | Opens and closes quests for you |
| Mark what to deposit | Marks items a bank step does not need |
| Show only what you need | Opens the bank on just the step's items |
| Stop me taking too many | Ignores a click that takes more of an item than the step needs |
| Button to show only what you need | Adds the button at the top of the bank |
| Highlight agility courses | Marks the obstacles on agility steps |
| Quickest route | Names the teleport or fairy ring code to use when it beats walking (needs Shortest Path) |
| Colour Shortest Path's line too | Draws its route in your highlight colour |
| Auto-tick tips | Ticks lines that only tell you something |
| Say what to do with ringed items | Shows the Use, Drop, Sell and Wear labels |

## Found a bug?

[Open an issue][issues] with:
- the bank number and the step's text
- what happened, and what you expected
- a screenshot, if you can

Wrong arrows, steps that tick too early or not at all, and quests that open or
close at the wrong time are the most useful reports.

[issues]: https://github.com/ProtPingu/b0aty-hcim-guide-v3/issues

## Known limits

- About 200 steps have no exact location yet, mostly later in the guide.
- A few quest steps have to be ticked by hand.

## Credits

- **[B0aty](https://twitch.tv/b0aty)**, whose guide this plugin follows.
- **Dev Pingu**, developer of this version.
- **Previn**, wiki guide and original plugin developer.
- The **[OSRS Wiki](https://oldschool.runescape.wiki)** for hosting the guide.
- **[Quest Helper](https://github.com/Zoinkwiz/quest-helper)** by Zoinkwiz and
  **[Shortest Path](https://github.com/Skretzo/shortest-path)** by Skretzo,
  whose work this plugin draws on.
- RuneLite's **Bank Tags** plugin, for virtual tag integration.

The code is under the [BSD 2-Clause license](LICENSE). The guide text is under
CC BY-NC-SA; see [NOTICE.md](NOTICE.md). The guide data is built in
[b0aty-guide-data](https://github.com/ProtPingu/b0aty-guide-data).
