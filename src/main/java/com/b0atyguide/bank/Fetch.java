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

import com.b0atyguide.data.Bring;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.b0atyguide.progress.HeldItems;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Something the step cannot be done without that is not on the player.
 *
 * <p>The guide has you bank the ghostspeak amulet and, one bank later, talk to
 * the ghost: nothing in between says to take it out again.
 */
public final class Fetch
{
	/** Dramen and Lunar. */
	static final List<Integer> STAVES = Collections.unmodifiableList(java.util.Arrays.asList(772, 9084));

	private final String name;
	private final List<Integer> ids;
	private final int count;

	private Fetch(String name, List<Integer> ids, int count)
	{
		this.name = name;
		this.ids = ids;
		this.count = count;
	}

	public List<Integer> getIds() { return ids; }

	/** "2 x Bucket of milk". */
	public String getName() { return count > 1 ? count + " x " + name : name; }

	/** For the bank slot. */
	String getWord() { return count > 1 ? "Take " + count : "Take"; }

	/**
	 * What the quest asks for is only listed where the bank is known to hold it:
	 * much of it is found along the way.
	 *
	 * @param quest what the quest needs in hand right now, or null
	 * @param carried how many of each, worn included
	 * @param banked how many of each the bank holds, or null before it has been opened
	 */
	static List<Fetch> of(Step step, QuestHelperSteps.Instruction quest, Map<Integer, Integer> carried,
		Map<Integer, Integer> banked)
	{
		final List<Fetch> wanted = new ArrayList<>();
		for (Bring item : step.getBring())
		{
			if (HeldItems.heldCount(item, carried) < 1) { wanted.add(new Fetch(item.getName(), item.getIds(), 1)); }
		}
		if (quest == null || banked == null) { return wanted; }
		for (QuestHelperSteps.Need need : quest.getItems())
		{
			final int missing = need.getCount() - total(need.getIds(), carried);
			final boolean listed = step.getBring().stream().map(ItemRef::getIds)
				.anyMatch(ids -> !Collections.disjoint(ids, need.getIds()))
				|| wanted.stream().anyMatch(other -> !Collections.disjoint(other.ids, need.getIds()));
			if (missing > 0 && !listed && total(need.getIds(), banked) > 0)
			{
				wanted.add(new Fetch(need.getName(), need.getIds(), missing));
			}
		}
		return wanted;
	}

	private static int total(Collection<Integer> ids, Map<Integer, Integer> held)
	{
		long sum = 0;
		for (Integer id : ids) { sum += held.getOrDefault(id, 0); }
		return (int) Math.min(Integer.MAX_VALUE, sum);
	}

	/** What is in the bag and has to be on: "Ghostspeak amulet", or null. */
	static String toPutOn(Step step, Map<Integer, Integer> inventory, Map<Integer, Integer> worn)
	{
		final List<String> names = new ArrayList<>();
		for (Bring item : step.getBring())
		{
			if (item.isWear() && HeldItems.heldCount(item, worn) < 1 && HeldItems.heldCount(item, inventory) > 0)
			{
				names.add(item.getName());
			}
		}
		for (ItemRef item : step.getPutOn())
		{
			if (HeldItems.heldCount(item, worn) < 1 && HeldItems.heldCount(item, inventory) > 0) { names.add(item.getName()); }
		}
		// The ring only listens to somebody wielding the staff. Without it in the bag there is nothing to say:
		// it may be banked, or not needed any more.
		if (step.getFairyRing() != null && STAVES.stream().anyMatch(inventory::containsKey)
			&& STAVES.stream().noneMatch(worn::containsKey))
		{
			names.add("Dramen staff");
		}
		return names.isEmpty() ? null : String.join(", ", names);
	}
}
