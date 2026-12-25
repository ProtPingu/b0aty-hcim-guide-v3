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
package com.b0atyguide.overlay;

import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Make;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.b0atyguide.progress.HeldItems;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * What to pick in "What would you like to make?", at an anvil or at a furnace.
 *
 * <p>Mostly the thing the step is over with -- 2,100 arrow shafts -- and
 * otherwise what the guide's data says it makes on the way.
 */
final class MakeMenu
{
	/** Items by id, and the names to go by where the menu does not say which item it shows. */
	static final class Wanted
	{
		private final Set<Integer> ids = new HashSet<>();
		private final Set<String> names = new HashSet<>();

		boolean isEmpty() { return ids.isEmpty(); }

		boolean has(int itemId) { return ids.contains(itemId); }

		private void add(String name, List<Integer> itemIds)
		{
			ids.addAll(itemIds);
			if (name != null) { names.add(name); }
		}

		/** The only line that names something wanted, or -1. */
		int only(List<String> lines)
		{
			int found = -1;
			for (int i = 0; i < lines.size(); i++)
			{
				final String line = lines.get(i);
				if (line == null || names.stream().noneMatch(name -> names(line, name))) { continue; }
				if (found >= 0) { return -1; }
				found = i;
			}
			return found;
		}

		private static boolean names(String line, String name)
		{
			return Pattern.compile("(?<![\\p{L}])" + Pattern.quote(name) + "s?(?![\\p{L}]| ?\\()",
				Pattern.CASE_INSENSITIVE).matcher(line).find();
		}
	}

	private MakeMenu()
	{
	}

	/** @param crafting the player's Crafting level as it is now, boosts and all */
	static Wanted wanted(Step step, Map<Integer, Integer> carried, int crafting)
	{
		final Wanted wanted = new Wanted();
		if (step == null) { return wanted; }
		final int best = step.getMakes().stream().mapToInt(Make::getLevel)
			.filter(level -> level <= crafting).max().orElse(0);
		for (Make make : step.getMakes())
		{
			if (make.getLevel() == 0 || make.getLevel() == best) { wanted.add(make.getName(), make.getIds()); }
		}
		if (step.getItemGoal() != null) { stillShort(wanted, step.getItemGoal().getHave(), carried); }
		if (step.getDoneWhen() != null) { stillShort(wanted, step.getDoneWhen().getHave(), carried); }
		if (step.getInventoryAction() != null && step.getInventoryAction().getProduced() != null)
		{
			final ItemRef produced = step.getInventoryAction().getProduced();
			wanted.add(produced.getName(), produced.getIds());
		}
		for (QuestHelperSteps.Need need : step.getQuestStopItems()) { wanted.add(need.getName(), need.getIds()); }
		return wanted;
	}

	/** Two dyes made and three to go: only the ones to go. */
	private static void stillShort(Wanted wanted, List<ItemRef> items, Map<Integer, Integer> carried)
	{
		for (ItemRef item : items)
		{
			if (HeldItems.heldCount(item, carried) < item.getCount()) { wanted.add(item.getName(), item.getIds()); }
		}
	}
}
