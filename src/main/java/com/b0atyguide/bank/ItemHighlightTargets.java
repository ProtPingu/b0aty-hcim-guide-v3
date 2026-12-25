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
package com.b0atyguide.bank;

import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.b0atyguide.data.Bring;
import com.b0atyguide.data.InventoryAction;
import com.b0atyguide.data.ItemRef;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The immutable guide data behind item rings, indexed once per selected step.
 *
 * <p>A WidgetItemOverlay is called for every visible slot on every frame. Walking
 * every requirement and its alternate item IDs for each slot multiplied the same
 * work by the bank's size and frame rate. Only the selected instruction/step can
 * change this membership; inventory quantities and config remain live decisions
 * in the overlay. Identity matters: two branches may share text and coordinates
 * but ask for different items.
 */
final class ItemHighlightTargets
{
	/** Ringed, with nothing said about what to do. Never null, so a ring can be told from none. */
	static final String NO_WORD = "";

	private QuestHelperSteps.Instruction instruction;
	private Step step;
	private final Map<Integer, String> quest = new HashMap<>();
	private final Map<Integer, String> used = new HashMap<>();
	private final Map<Integer, String> parted = new HashMap<>();

	/** The word for an item the quest is waiting on, {@link #NO_WORD}, or null when it is not one. */
	String questWord(QuestHelperSteps.Instruction selected, int itemId)
	{
		if (instruction != selected)
		{
			instruction = selected;
			quest.clear();
			if (selected != null)
			{
				// Scenery icons can represent rewards. Only resolved interaction
				// operands belong on inventory slots.
				put(quest, selected.getInventoryHighlightIds(), NO_WORD);
				for (Map.Entry<String, List<Integer>> label : selected.getInventoryLabels().entrySet())
				{
					for (Integer id : label.getValue()) { quest.replace(id, label.getKey()); }
				}
			}
		}
		// Zero is a real item ID, not an empty inventory slot.
		return quest.get(itemId);
	}

	/** The word for an item this step says to click, or null. */
	String useWord(Step selected, int itemId)
	{
		select(selected);
		return used.get(itemId);
	}

	/** "Drop" or "Sell", or null. Separate: a finished recipe stops ringing its inputs. */
	String partWord(Step selected, int itemId)
	{
		select(selected);
		return parted.get(itemId);
	}

	private void select(Step selected)
	{
		if (step == selected)
		{
			return;
		}
		step = selected;
		used.clear();
		parted.clear();
		if (selected == null)
		{
			return;
		}
		final InventoryAction action = selected.getInventoryAction();
		if (action != null)
		{
			put(used, action.getHighlightIds(), action.isRecipe() ? "Use"
				: action.getWord() != null ? action.getWord() : wordFor(selected.getText()));
			for (ItemRef item : selected.getWears())
			{
				for (Integer id : item.getIds()) { used.replace(id, "Wear"); }
			}
		}
		for (Bring item : selected.getBring())
		{
			if (item.isWear()) { put(used, item.getIds(), "Wear"); }
		}
		for (ItemRef item : selected.getPutOn()) { put(used, item.getIds(), "Wear"); }
		if (selected.getFairyRing() != null) { put(used, Fetch.STAVES, "Wear"); }
		for (ItemRef item : selected.getSells()) { put(parted, item.getIds(), "Sell"); }
		for (ItemRef item : selected.getDrops()) { put(parted, item.getIds(), "Drop"); }
	}

	/** What can be done to an item already in the bag, and the menu's word for it. */
	private static final Map<String, String> CLICKS = new HashMap<>();
	static
	{
		for (String verb : ("use read drink eat drop light open bury rub clean dig plant fill empty "
			+ "break combine string crush enchant charge check destroy dye").split(" "))
		{
			CLICKS.put(verb, Character.toUpperCase(verb.charAt(0)) + verb.substring(1));
		}
		for (String verb : "wear wield equip".split(" ")) { CLICKS.put(verb, "Wear"); }
		CLICKS.put("using", "Use");
	}

	/**
	 * The first thing the sentence says that can be done to an item in the bag.
	 *
	 * <p>Not simply its first word: "Take Leather Gloves on the table & wield"
	 * went on saying "Take" over gloves already taken. A sentence that names no
	 * such verb, "Make 4 regular Birdhouses", means the item is to be used.
	 */
	static String wordFor(String text)
	{
		for (String word : text.toLowerCase(java.util.Locale.ROOT).split("[^a-z]+"))
		{
			final String click = CLICKS.get(word);
			if (click != null) { return click; }
		}
		return "Use";
	}

	private static void put(Map<Integer, String> into, Collection<Integer> ids, String word)
	{
		for (Integer id : ids) { into.put(id, word); }
	}

	void clear()
	{
		instruction = null;
		step = null;
		quest.clear();
		used.clear();
		parted.clear();
	}
}
