# Pingu's B0aty HCIM Guide v3

A RuneLite plugin that walks you through [B0aty's HCIM Guide V3][guide] in game.
It shows you where to go, who to talk to and what to click, one step at a time,
in the style of Quest Helper.

This is Dev Pingu's version of [Previn's B0aty HCIM Guide v3][original].
**[What is new in this version](CHANGELOG.md)** and [every version so far](https://github.com/ProtPingu/b0aty-hcim-guide-v3/releases).

> **This is a beta.** Most of the guide has not been played through with this
> version yet. On a hardcore, check where an arrow leads before you follow it.

[original]: https://github.com/previns/b0aty-hcim-guide-v3
[guide]: https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3

![A route drawn to the target, with the step box and the sidebar](docs/path.webp)

*The current step, its target and a route to it. The pictures show the new look
coming in the next version. You can change the highlight colour.*

## What it does

**Shows you where to go**
- Highlights the NPC, object or item for the current step, with an arrow, a
  route on the ground and the minimap, and minimap and world map markers.
- Highlights the dialogue option to pick.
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
- Tells you when you have everything.
- Search `bank150` in your bank to see everything bank 150 needs.

**Tells you what to do with your items**
- Labels inventory items **Use**, **Drop**, **Sell** or **Wear**. Hover over one
  for the full instruction.
- Outlines items to pick up, on the ground or on a table.

**Ticks steps off for you**
- Hundreds of steps tick themselves once the game shows they are done. Steps
  the game cannot prove are ticked by hand.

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

- **Already started the guide?** Use **Jump to bank** at the top of the sidebar.
- **Tick a step yourself** by clicking it.
- **Long trips:** click **Route with Shortest Path**, or turn on **Always use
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
