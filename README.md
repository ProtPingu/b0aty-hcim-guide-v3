# Pingu's B0aty HCIM Guide v3

Follows [B0aty's HCIM Guide V3][guide] in game. The plugin is a checklist
first: every bank and step in the sidebar, with the step you are on
highlighted in the world.

This is Dev Pingu's version of [Previn's B0aty HCIM Guide v3][original]. It adds
quests run through Quest Helper, a bank helper, and hundreds more steps that
tick themselves. **[Read the patch notes](CHANGELOG.md)** for everything that
changed.

[original]: https://github.com/previns/b0aty-hcim-guide-v3
[guide]: https://oldschool.runescape.wiki/w/Guide:B0aty_HCIM_Guide_V3

![The step list](docs/panel.png)

*Every bank and step, with the setup image for the bank you are on.*

## Using it

The guide icon appears in the RuneLite sidebar. Steps are ticked by clicking
them, and the bank you are on stays in view as you go. The current step's NPC
or object is outlined in the world with an arrow above it, a route drawn to
it, and markers on the minimap and world map.

![Targets highlighted in the world](docs/highlights.png)

*Every match highlighted, not just the nearest one.*

![A route drawn to the target](docs/path.png)

*A walkable route to the current step.*

One feature worth knowing about: you can search your bank for the bank number
you are on. Typing `bank150` or `bank 150` in the bank search shows all the
items that bank needs, as if they had been tagged. `bank #150` also works,
and this search works with or without the Bank Tags plugin.

![Searching a bank number in game](docs/bank-search.png)

*Searching a bank number in game.*

![Searching the step list](docs/search.png)

*Searching every step in the guide.*

Many steps tick themselves off once the game shows they are done: a finished
quest, a diary task, a skill reaching its target, arriving somewhere, talking
to someone, or carrying what the step asked for. Steps the game cannot prove,
such as advice, are ticked by hand.

On quest steps the guide opens the quest in **Quest Helper** and closes it where
the guide moves on. Keep Quest Helper installed and turned on for this. Without
it, the plugin shows its own copy of the quest steps.

Pure travel steps can also tick when you reach their resolved destination,
including plain teleports and home teleports. Toggle **Auto-tick when you
arrive** in settings. Steps that include another task keep their own completion
requirements.

Inventory rings mark the items a step uses, not what it makes. Recipes like
soft clay tick once the ingredients are combined.

For routes beyond the loaded scene, enable the **Shortest Path** plugin and
click **Route with Shortest Path** in the guide sidebar. It routes to the
selected step when a single destination is known, using your Shortest Path
settings. Turn on **Always use Shortest Path** to reroute whenever the selected
step changes.


The panel shows the date of the wiki revision the guide was built from, so
you can tell how current it is. Updates ship with a new plugin version.

## Running it

This version is not on the Plugin Hub. To run it from source you need a JDK, 11
or newer:

```
./gradlew run
```

On Windows, use `.\gradlew.bat run`. This starts a RuneLite development client
with the plugin loaded.

`guide.json` is built in [b0aty-guide-data](https://github.com/ProtPingu/b0aty-guide-data).

## Credits

- **[B0aty](https://twitch.tv/b0aty)**, whose guide this plugin follows.
- **Dev Pingu**, developer of this version.
- **Previn**, wiki guide and original plugin developer.
- The **[OSRS Wiki](https://oldschool.runescape.wiki)** for hosting the guide.
- **[Quest Helper](https://github.com/Zoinkwiz/quest-helper)** by Zoinkwiz,
  whose work this plugin draws on.
- RuneLite's **Bank Tags** plugin, for virtual tag integration.
