/*
 * Copyright (c) 2026, Previn <https://github.com/previns>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.b0atyguide;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

/**
 * Everything the plugin draws or ticks can be turned off here.
 *
 * <p>Grouped by what the reader is deciding rather than by when it was added:
 * what appears on the overlay, what is outlined in the world, what leads you
 * to it, then the shared colour. Positions are explicit because options
 * sharing one render in an arbitrary order.
 *
 * <p>The two hidden keys at the bottom hold saved progress, not settings.
 */
@ConfigGroup(B0atyGuideConfig.GROUP)
public interface B0atyGuideConfig extends Config
{
	String GROUP = "b0atyguide";

	/** The default before it became Quest Helper's cyan; see replaceOldHighlightColour. */
	Color OLD_HIGHLIGHT_COLOR = new Color(0, 200, 83, 180);

	@ConfigSection(
		name = "Highlights",
		description = "What the plugin draws in the game world",
		position = 10
	)
	String highlightSection = "highlights";

	@ConfigSection(
		name = "Panel",
		description = "How the side panel behaves",
		position = 20
	)
	String panelSection = "panel";

	@ConfigItem(
		keyName = "highlightNpcs",
		name = "Highlight NPCs",
		description = "Outline the NPC the current step names, when it is on screen",
		section = highlightSection,
		position = 2
	)
	default boolean highlightNpcs()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightBanks",
		name = "Highlight banks on banking steps",
		description =
			"On a step that sends you to a bank, outline every booth, chest and banker in "
				+ "reach. The guide names the bank, not which booth to use.",
		section = highlightSection,
		position = 4
	)
	default boolean highlightBanks()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightObjects",
		name = "Highlight objects",
		description = "Outline the scenery the current step names, when it is on screen",
		section = highlightSection,
		position = 3
	)
	default boolean highlightObjects()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightUnconfirmed",
		name = "Highlight unconfirmed names",
		description =
			"Also highlight names the guide's wording implied but the wiki could not confirm. "
				+ "These are matched purely by name against what is on screen, so a wrong guess "
				+ "simply highlights nothing.",
		section = highlightSection,
		position = 10
	)
	default boolean highlightUnconfirmed()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightSpell",
		name = "Ring the spell to cast",
		description =
			"On a step like \"Teleport to Varrock\" or \"Home teleport to Lumbridge\", ring "
				+ "that spell in the spellbook, or for a minigame teleport the minigame in its menu. "
				+ "Only steps that plainly cast one -- a teletab "
				+ "or a jewellery teleport is an item, not a spell, and stays unmarked.",
		section = highlightSection,
		position = 5
	)
	default boolean highlightSpell()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightDialogue",
		name = "Ring the dialogue option to pick",
		description =
			"On a step that writes the answers as a sequence -- \"Talk to Father Aereck "
				+ "(3,1)\" -- colour the option that is due, in the highlight colour, so you "
				+ "do not have to count rows in the chat box.",
		section = highlightSection,
		position = 12
	)
	default boolean highlightDialogue()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showTargetArrow",
		name = "Arrow over the target",
		description = "Float an arrow above the current step's NPC or object, so it stands out in a crowd",
		section = highlightSection,
		position = 6
	)
	default boolean showTargetArrow()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPath",
		name = "Path to the target",
		description =
			"Draw a walkable route along the ground to the current step's target. The line "
				+ "follows the client's own collision data, so it goes through doorways rather "
				+ "than walls, and stops at the edge of the loaded area.",
		section = highlightSection,
		position = 7
	)
	default boolean showPath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "alwaysUseShortestPath",
		name = "Always use Shortest Path",
		description = "Automatically route to the selected guide step and update when its destination changes. "
			+ "Requires Shortest Path enabled and uses its existing routing settings.",
		section = highlightSection,
		position = 9
	)
	default boolean alwaysUseShortestPath()
	{
		return false;
	}

	@ConfigItem(
		keyName = "quickestRoute",
		name = "Quickest route",
		description =
			"When a teleport you have the runes or the item for, or a fairy ring you have unlocked, beats walking, "
				+ "name it in the step box, show the fairy ring code and let Shortest Path draw the way. "
				+ "Needs the Shortest Path plugin; its own settings decide which kinds of travel are used.",
		section = highlightSection,
		position = 12
	)
	default boolean quickestRoute()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightCourses",
		name = "Highlight agility courses",
		description =
			"On a step that is laps of an agility course, mark the obstacle to click next. "
				+ "Courses without a known order have all their obstacles marked.",
		section = highlightSection,
		position = 11
	)
	default boolean highlightCourses()
	{
		return true;
	}

	@ConfigItem(
		keyName = "colourShortestPath",
		name = "Colour Shortest Path's line too",
		description =
			"Draw the Shortest Path plugin's line in the highlight colour below, on quests as well. "
				+ "Its own settings are not changed.",
		section = highlightSection,
		position = 10
	)
	default boolean colourShortestPath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showMinimapPath",
		name = "Path on the minimap",
		description =
			"Draw the same route on the minimap, in the highlight colour. Needs Path to the target. "
				+ "Shortest Path has its own minimap setting for the long routes it draws.",
		section = highlightSection,
		position = 8
	)
	default boolean showMinimapPath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showMinimapArrow",
		name = "Arrow on the minimap",
		description =
			"Mark the current step's target on the minimap, in the highlight colour. Replaces "
				+ "the game's flashing yellow hint arrow, which cannot be recoloured.",
		section = highlightSection,
		position = 8
	)
	default boolean showMinimapArrow()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "highlightColor",
		name = "Highlight colour",
		description =
			"Colour of everything the guide marks: NPCs, objects, ground items, dialogue "
				+ "options, bank and shop items, arrows and the path. Click to pick your own.",
		section = highlightSection,
		position = 11
	)
	default Color highlightColor()
	{
		return Color.CYAN;
	}

	@ConfigItem(
		keyName = "runQuestHelper",
		name = "Let Quest Helper guide quests",
		description =
			"On a quest step, open that quest in Quest Helper by itself and close it where the "
				+ "guide moves on. Needs Quest Helper installed and turned on; without it the "
				+ "plugin shows its own copy of the quest steps.",
		section = highlightSection,
		position = 1
	)
	default boolean runQuestHelper()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showQuestSteps",
		name = "Show Quest Helper's next quest step",
		description =
			"On steps that name a quest, also show what Quest Helper says to do at your "
				+ "current progress. Dimmed and marked \"(varies)\" where Quest Helper would "
				+ "choose between branches, which this plugin does not evaluate.",
		section = highlightSection,
		position = 1
	)
	default boolean showQuestSteps()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showStepOverlay",
		name = "Show current step overlay",
		description = "Draw the current step over the game world, so the side panel can stay closed",
		section = highlightSection,
		position = 0
	)
	default boolean showStepOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "stepBoxSize",
		name = "Step box size",
		description = "How big the current step overlay is. Large has bigger text.",
		section = highlightSection,
		position = 0
	)
	default StepBoxSize stepBoxSize()
	{
		return StepBoxSize.SMALL;
	}

	@ConfigItem(
		keyName = "showWorldMapPoint",
		name = "Show world map marker",
		description = "Mark the current step's destination on the world map",
		section = highlightSection,
		position = 9
	)
	default boolean showWorldMapPoint()
	{
		return true;
	}

	@ConfigSection(
		name = "Bank",
		description = "What the plugin does at a bank",
		position = 15
	)
	String bankSection = "bank";

	@ConfigItem(
		keyName = "highlightWithdrawItems",
		name = "Ring items you still need",
		description =
			"In the bank and inventory, ring the items this bank's withdraw list asks for that "
				+ "you are not already carrying. Worn equipment counts as carried. Also rings "
				+ "what the current step says to use, drop or sell.",
		section = bankSection,
		position = 0
	)
	default boolean highlightWithdrawItems()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showTeleportItem",
		name = "Ring the item you travel with",
		description =
			"On a step like \"Ardy Cloak -> CKS\", ring the item in your inventory. A category "
				+ "carries every tier, so whichever cloak you own is the one that lights up.",
		section = bankSection,
		position = 1
	)
	default boolean showTeleportItem()
	{
		return true;
	}

	@ConfigItem(
		keyName = "describeHighlightedItems",
		name = "Say what to do with ringed items",
		description =
			"Write a word on an inventory item that is ringed, such as Use, Drop or Sell, and show "
				+ "the whole instruction when you hover over it.",
		section = bankSection,
		position = 5
	)
	default boolean describeHighlightedItems()
	{
		return true;
	}

	@ConfigItem(
		keyName = "remindAboutSetup",
		name = "Remind me to check the setup image",
		description =
			"Once per bank, a chat line pointing at that bank's setup screenshot. The "
				+ "withdraw list only says what to take out; the screenshot also shows what "
				+ "you should already be wearing, which the guide's wording does not.",
		section = bankSection,
		position = 4
	)
	default boolean remindAboutSetup()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightShopItems",
		name = "Ring what to buy in a shop",
		description =
			"With a shop open, ring the item the current step tells you to buy. Matched by "
				+ "item id, so a step whose items the plugin could not identify rings nothing "
				+ "rather than guessing at a name.",
		section = bankSection,
		position = 3
	)
	default boolean highlightShopItems()
	{
		return true;
	}

	@ConfigItem(
		keyName = "highlightInterfaces",
		name = "Ring what to click in a menu",
		description =
			"With a menu open, ring the part of it the step is about -- what to make, "
				+ "the right tool on the cannon, the slot in a shop, the skill for an XP lamp.",
		section = bankSection,
		position = 4
	)
	default boolean highlightInterfaces()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markDeposits",
		name = "Mark what to deposit",
		description =
			"At a bank or deposit box, mark what this step does not need, and ring the "
				+ "deposit inventory button when that is all of it. Nothing is marked when the "
				+ "guide leaves part of the list up to you. You make every click yourself.",
		section = bankSection,
		position = 6
	)
	default boolean markDeposits()
	{
		return true;
	}

	@ConfigItem(
		keyName = "limitWithdrawals",
		name = "Stop me taking too many",
		description =
			"In the bank, a click that takes out more of an item than this step's list asks for "
				+ "does nothing, and the chat says how many you need. Where the guide gives no "
				+ "number, click again to take more anyway. Items not on the list are never stopped.",
		section = bankSection,
		position = 9
	)
	default boolean limitWithdrawals()
	{
		return true;
	}

	@ConfigItem(
		keyName = "shiftClickAmount",
		name = "Shift-click the right amount",
		description =
			"Holding shift in a shop or the bank makes a click on an item this step needs use the "
				+ "biggest amount the game offers that is not too many. You make every click yourself.",
		section = bankSection,
		position = 10
	)
	default boolean shiftClickAmount()
	{
		return true;
	}

	@ConfigItem(
		keyName = "offerAmount",
		name = "Show the amount to type",
		description =
			"When the bank asks how many to withdraw, show the number this step still needs. "
				+ "You type it yourself.",
		section = bankSection,
		position = 11
	)
	default boolean offerAmount()
	{
		return true;
	}

	@ConfigItem(
		keyName = "filterBank",
		name = "Show only what you need",
		description =
			"Open the bank on this step's items. Click any bank tab to see the rest. Your own "
				+ "bank tags are not changed. Needs RuneLite's Bank Tags plugin switched on.",
		section = bankSection,
		position = 7
	)
	default boolean filterBank()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bankFilterButton",
		name = "Button to show only what you need",
		description =
			"Add a button at the top of the bank, beside Quest Helper's, that switches between "
				+ "this step's items and your whole bank. Needs RuneLite's Bank Tags plugin "
				+ "switched on.",
		section = bankSection,
		position = 8
	)
	default boolean bankFilterButton()
	{
		return true;
	}

	@ConfigItem(
		keyName = "registerBankTags",
		name = "Bank-number search",
		description =
			"Type \"bank150\", \"bank 150\", or \"bank #150\" in bank search to see the items that bank needs. "
				+ "Results come from the guide, so your own bank tags are untouched and nothing is "
				+ "left behind if you uninstall. Works with or without the Bank Tags plugin.",
		section = bankSection,
		position = 2
	)
	default boolean registerBankTags()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showSectionImages",
		name = "Show bank setup images",
		description =
			"Load the guide's bank setup screenshots from the wiki's image host. "
				+ "Turning this off means the plugin makes no image requests.",
		section = panelSection,
		position = 2
	)
	default boolean showSectionImages()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickQuests",
		name = "Auto-tick completed quests",
		description =
			"Tick steps tagged with a quest once the client reports that quest complete. "
				+ "Only quests the client can actually verify are ticked.",
		section = panelSection,
		position = 4
	)
	default boolean autoTickQuests()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showFeatures",
		name = "Show what the plugin can do",
		description =
			"A short list at the top of the panel covering the parts that are not "
				+ "discoverable -- searching a bank by number, and right-clicking a step.",
		section = panelSection,
		position = 0
	)
	default boolean showFeatures()
	{
		return true;
	}

	// Below 10 the step text stops being readable; above 22 a single step fills
	// the sidebar. The spinner is the only place a typed number reaches this.
	@Range(min = 10, max = 22)
	@ConfigItem(
		keyName = "fontSize",
		name = "Step text size",
		description = "Point size for step text in the side panel",
		section = panelSection,
		position = 1
	)
	default int fontSize()
	{
		return 14;
	}

	@ConfigItem(
		keyName = "autoTickArrival",
		name = "Auto-tick when you arrive",
		description =
			"Tick the step you are on once you reach where it sent you. Only steps that are "
				+ "nothing but travel -- \"head there and talk to someone\" still needs the talk.",
		section = panelSection,
		position = 9
	)
	default boolean autoTickArrival()
	{
		return true;
	}

	@ConfigItem(
		keyName = "offerPlugins",
		name = "Offer plugins the guide recommends",
		description =
			"On a step where the guide recommends a Plugin Hub plugin you do not have, ask once in the "
				+ "chatbox whether to install it. Nothing is installed unless you say yes.",
		section = panelSection,
		position = 30
	)
	default boolean offerPlugins()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickAcquired",
		name = "Auto-tick when you have the items",
		description =
			"Tick the step you are on once you are carrying everything it told you to get, and "
				+ "no longer carrying what it told you to sell, drop or bank. "
				+ "Only steps that plainly say to acquire something and whose items are all "
				+ "known, and only the step you are on -- never one further down the guide.",
		section = panelSection,
		position = 8
	)
	default boolean autoTickAcquired()
	{
		return true;
	}


	@ConfigItem(
		keyName = "autoTickTips",
		name = "Auto-tick tips",
		description =
			"Tick lines of the guide that only tell you something. The step box shows them with "
				+ "the step they are about. Optional things are still yours to tick.",
		section = panelSection,
		position = 18
	)
	default boolean autoTickTips()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickDone",
		name = "Auto-tick walking, talking and making",
		description =
			"Tick a step once you have gone where it says, talked to who it says, made or used "
				+ "what it says, or killed what it says.",
		section = panelSection,
		position = 17
	)
	default boolean autoTickDone()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickSetup",
		name = "Auto-tick finished setup steps",
		description =
			"Tick a step that sets something up -- bank slots, placeholders, a bank PIN, a "
				+ "spellbook -- once the game shows every part of it is done.",
		section = panelSection,
		position = 17
	)
	default boolean autoTickSetup()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickInventoryActions",
		name = "Auto-tick verified inventory recipes",
		description = "Complete a verified recipe only when its ingredients decrease and its product appears while this step is selected.",
		section = panelSection,
		position = 15
	)
	default boolean autoTickInventoryActions()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickSkills",
		name = "Auto-tick reached skill levels",
		description =
			"Tick a step that trains to a level once you reach it. Only steps whose target is "
				+ "a real level -- a boosted one is never reached, so those stay manual.",
		section = panelSection,
		position = 6
	)
	default boolean autoTickSkills()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickQuestProgress",
		name = "Auto-tick partial quest steps",
		description =
			"Tick a step that sends you into a quest once that quest moves forward. Only steps "
				+ "the guide tagged with a quest name, and only movement after you reach the "
				+ "step -- a quest you already finished ticks nothing.",
		section = panelSection,
		position = 7
	)
	default boolean autoTickQuestProgress()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoTickDiaries",
		name = "Auto-tick completed diary tasks",
		description =
			"Tick steps whose achievement-diary task the game reports complete. Only tasks "
				+ "with a known completion bit are ticked; the rest stay manual.",
		section = panelSection,
		position = 5
	)
	default boolean autoTickDiaries()
	{
		return true;
	}

	@ConfigItem(
		keyName = "collapseCompleted",
		name = "Collapse completed banks",
		description = "Fold a bank away once every step in it is ticked",
		section = panelSection,
		position = 3
	)
	default boolean collapseCompleted()
	{
		return true;
	}

	@ConfigItem(
		keyName = "keepWarnings",
		name = "Say which items to keep",
		description = "Point at an item the guide uses later to see where. Drop, sell and alchemy say it too.",
		section = highlightSection,
		position = 12
	)
	default boolean keepWarnings()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showLeftovers",
		name = "Mark what you no longer need",
		description = "Marks items in your bank that the guide and your quests are done with, and lists them in the sidebar.",
		section = highlightSection,
		position = 14
	)
	default boolean showLeftovers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "riskySteps",
		name = "Check your bag on risky steps",
		description = "On a step a hardcore can die on, the step box says if you have no food or no teleport on you.",
		section = highlightSection,
		position = 13
	)
	default boolean riskySteps()
	{
		return true;
	}

	@Range(min = 1, max = 10)
	@ConfigItem(
		keyName = "lookAheadBanks",
		name = "Banks to look ahead",
		description = "How many banks \"Coming up\" looks ahead for items and levels you do not have.",
		section = panelSection,
		position = 19
	)
	default int lookAheadBanks()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "showPace",
		name = "Show time per bank",
		description = "Time spent in this bank, and a rough guess at the time left once you have finished three.",
		section = panelSection,
		position = 20
	)
	default boolean showPace()
	{
		return true;
	}

	@ConfigItem(keyName = "progress", name = "", description = "", hidden = true)
	default String progress()
	{
		return "";
	}

	/**
	 * Steps the player ticked one at a time, as opposed to via "complete bank".
	 * Stored separately so un-completing a bank can keep them.
	 */
	@ConfigItem(keyName = "manualProgress", name = "", description = "", hidden = true)
	default String manualProgress()
	{
		return "";
	}
}
