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
package com.b0atyguide.progress;

import com.b0atyguide.data.DoneWhen;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Step;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import javax.inject.Singleton;
import net.runelite.api.coords.WorldPoint;

/**
 * Watches the current step for what {@link DoneWhen} says will prove it.
 *
 * <p>Being somewhere, talking and killing happen and are over, so those are
 * remembered for as long as the step stays current. What is carried, worn and
 * known is asked again every time.
 */
@Singleton
public final class DoneProgress
{
	private Step watched;
	private boolean arrived;
	/** A conversation can shut between two of its pages while somebody acts something out. */
	private static final int SHUT_FOR = 3;

	private boolean spoke;
	private int shut;
	private boolean talked;
	private int kills;
	/** Experience when the step began, or -1 until it has been read. */
	private int experienceBefore = -1;
	/** Which of the things to use up have been seen in hand. */
	private final Set<ItemRef> hadToUse = new HashSet<>();

	public void clear()
	{
		watched = null;
		arrived = false;
		spoke = false;
		shut = 0;
		talked = false;
		kills = 0;
		experienceBefore = -1;
		hadToUse.clear();
	}

	/** Start afresh whenever the step changes; safe to call with the same one. */
	public void watch(Step step)
	{
		if (step != watched)
		{
			clear();
			watched = step;
		}
	}

	/** A line of dialogue, in the game's "Speaker|words". */
	public void heard(String line)
	{
		final DoneWhen done = rule();
		if (done == null || line == null)
		{
			return;
		}
		final int bar = line.indexOf('|');
		final String speaker = bar < 0 ? "" : line.substring(0, bar).trim();
		if (done.getTalk().stream().anyMatch(speaker::equalsIgnoreCase))
		{
			spoke = true;
			shut = 0;
		}
	}

	/** Somebody the player had hit has died. */
	public void killed(String name)
	{
		final DoneWhen done = rule();
		if (done != null && done.getKill() != null && name != null
			&& done.getKill().getNames().stream().anyMatch(name::equalsIgnoreCase))
		{
			kills++;
		}
	}

	/**
	 * @param talking whether a conversation is on screen: it counts once it is over
	 * @param carried worn included, notes counted as the item
	 */
	public boolean observe(WorldPoint here, boolean talking, boolean inHouse,
		Map<Integer, Integer> carried, Map<Integer, Integer> worn, ToIntFunction<String> experience,
		Predicate<DoneWhen.Var> reached)
	{
		final DoneWhen done = rule();
		if (done == null)
		{
			return false;
		}
		final DoneWhen.Holding other = done.getOrHolding();
		if (other != null && other.isIn(here) && holds(other.getHave(), carried)) { return true; }
		arrived |= done.isAt(here);
		shut = talking ? 0 : shut + 1;
		talked |= spoke && shut >= SHUT_FOR;
		for (ItemRef item : done.getGone())
		{
			if (HeldItems.heldCount(item, carried) >= item.getCount()) { hadToUse.add(item); }
		}
		final boolean enough = done.getXp() == null || learnt(done.getXp(), experience);
		// With something the game keeps to wait for as well, been there is not enough: "Ardougne and back,
		// twice" would end in the deep Wilderness, on the way to the second time.
		final boolean there = done.getVars().isEmpty() ? arrived : done.isAt(here);
		return (!done.hasPlace() || there)
			&& (done.getTalk().isEmpty() || talked)
			&& (done.getKill() == null || kills >= done.getKill().getCount())
			&& (!done.isHouse() || inHouse)
			&& holds(done.getHave(), carried)
			&& holds(done.getWear(), worn)
			&& done.getGone().stream().allMatch(item ->
				hadToUse.contains(item) && HeldItems.heldCount(item, carried) == 0)
			&& done.getVars().stream().allMatch(reached)
			&& enough;
	}

	private boolean learnt(DoneWhen.Xp wanted, ToIntFunction<String> experience)
	{
		final int now = experience.applyAsInt(wanted.getSkill());
		if (!wanted.isGained()) { return now >= wanted.getAmount(); }
		if (experienceBefore < 0) { experienceBefore = now; }
		return now - experienceBefore >= wanted.getAmount();
	}

	private DoneWhen rule()
	{
		return watched == null ? null : watched.getDoneWhen();
	}

	private static boolean holds(List<ItemRef> items, Map<Integer, Integer> held)
	{
		return items.stream().allMatch(item -> HeldItems.heldCount(item, held) >= item.getCount());
	}
}
