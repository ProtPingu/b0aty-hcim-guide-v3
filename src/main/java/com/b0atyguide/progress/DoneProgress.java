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
	/** What a few rules ask for besides; empty answers where nothing is known. */
	public static class Around
	{
		/** The bank as last seen, or null when it has not been opened yet. */
		public Map<Integer, Integer> banked() { return null; }

		/** The bag alone, without what is worn. */
		public Map<Integer, Integer> bag() { return java.util.Collections.emptyMap(); }

		public int freeSlots() { return 28; }

		/** What is held as the step counts it, where some of it is to be bought. */
		public Map<Integer, Integer> bought(Step step, Map<Integer, Integer> held, boolean inBank)
		{
			return step.isBuying() ? HeldItems.opened(held) : held;
		}

		public boolean shopping() { return false; }

		/** Whether the bank is on screen; a deposit box is not enough, as nothing can be taken out there. */
		public boolean banking() { return false; }

		public boolean sees(DoneWhen.Room room) { return false; }

		/** Levels above the player's own. */
		public int boosted(String skill) { return 0; }
	}

	private static final Around NOTHING = new Around();
	/** How close to a thing somebody stops who has clicked it; the biggest are five tiles across. */
	private static final int BESIDE = 6;
	/** Ticks before standing still means having got there, not having yet to set off. */
	private static final int SETTLED = 2;

	private int done;
	private WorldPoint clickedAt;
	private WorldPoint stoodAt;
	private int still;
	private boolean wasThere;

	private Step watched;
	private boolean arrived;
	/** A conversation can shut between two of its pages while somebody acts something out. */
	private static final int SHUT_FOR = 3;

	private boolean spoke;
	private int shut;
	private boolean talked;
	private int kills;
	/** Experience in each skill when the step began. */
	private final Map<String, Integer> experienceBefore = new java.util.HashMap<>();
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
		experienceBefore.clear();
		hadToUse.clear();
		done = 0;
		clickedAt = null;
		stoodAt = null;
		still = 0;
		wasThere = false;
	}

	/**
	 * A choice from a menu.
	 *
	 * @param where what was clicked in the world, reached first; null for an item or a button
	 */
	public void clicked(String option, String target, WorldPoint where)
	{
		final DoneWhen rule = rule();
		if (rule == null || rule.getDid() == null) { return; }
		if (!rule.getDid().matches(option, target))
		{
			if (where != null || "Walk here".equals(option)) { clickedAt = null; }
			return;
		}
		if (where == null) { done++; return; }
		clickedAt = where;
		still = 0;
	}

	/** A click on something in the world counts once the player has stopped beside it. */
	private void settle(WorldPoint here)
	{
		still = here != null && here.equals(stoodAt) ? still + 1 : 0;
		stoodAt = here;
		if (clickedAt == null || here == null || still < SETTLED) { return; }
		if (Math.max(Math.abs(here.getX() - clickedAt.getX()), Math.abs(here.getY() - clickedAt.getY())) <= BESIDE)
		{
			done++;
		}
		clickedAt = null;
	}

	/** How many of the clicks the step asks for have been made. */
	public int getDone() { return done; }

	/** Another world is the same player: the places of this step that were used stay used. */
	public void hopped()
	{
		final Step step = watched;
		final int clicks = done;
		clear();
		watched = step;
		done = clicks;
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
		return observe(here, talking, inHouse, carried, worn, experience, reached, NOTHING);
	}

	public boolean observe(WorldPoint here, boolean talking, boolean inHouse,
		Map<Integer, Integer> carried, Map<Integer, Integer> worn, ToIntFunction<String> experience,
		Predicate<DoneWhen.Var> reached, Around around)
	{
		settle(here);
		final DoneWhen done = rule();
		if (done == null)
		{
			return false;
		}
		final DoneWhen.Holding other = done.getOrHolding();
		if (other != null && other.isIn(here) && holds(other.getHave(), carried)) { return true; }
		arrived |= done.isAt(here);
		wasThere |= done.isInLeft(here);
		shut = talking ? 0 : shut + 1;
		talked |= spoke && shut >= SHUT_FOR;
		for (ItemRef item : done.getGone())
		{
			if (HeldItems.heldCount(item, carried) >= item.getCount()) { hadToUse.add(item); }
		}
		boolean enough = true;
		// Every one of them, not up to the first that falls short: each notes where it began.
		for (DoneWhen.Xp wanted : done.getXps()) { enough &= learnt(wanted, experience); }
		// With something the game keeps to wait for as well, been there is not enough: "Ardougne and back,
		// twice" would end in the deep Wilderness, on the way to the second time.
		final boolean there = done.getVars().isEmpty() ? arrived : done.isAt(here);
		return (!done.hasPlace() || there)
			&& (done.getTalk().isEmpty() || talked)
			&& (done.getKill() == null || kills >= done.getKill().getCount())
			&& (!done.isHouse() || inHouse)
			&& holds(done.getHave(), around.bought(watched, carried, false))
			&& (done.getHaveUntil() == null || learnt(done.getHaveUntil().getXp(), experience)
				|| holds(done.getHaveUntil().getHave(), carried))
			&& holds(done.getWear(), worn)
			&& done.getGone().stream().allMatch(item ->
				hadToUse.contains(item) && HeldItems.heldCount(item, carried) == 0)
			&& done.getVars().stream().allMatch(reached)
			&& (done.getAnyVars().isEmpty() || done.getAnyVars().stream().anyMatch(reached))
			&& enough
			&& (done.getEither().isEmpty() || done.getEither().stream().anyMatch(way ->
				shows(way, here, carried, experience, reached, around)))
			&& besides(done, here, carried, around);
	}

	/** One of several ways to be done, by what can be read off the game at any moment. */
	private boolean shows(DoneWhen way, WorldPoint here, Map<Integer, Integer> carried, ToIntFunction<String> experience,
		Predicate<DoneWhen.Var> reached, Around around)
	{
		return (!way.hasPlace() || way.isAt(here))
			&& holds(way.getHave(), carried)
			&& way.getXps().stream().allMatch(wanted -> learnt(wanted, experience))
			&& way.getVars().stream().allMatch(reached)
			&& besides(way, here, carried, around);
	}

	private boolean besides(DoneWhen rule, WorldPoint here, Map<Integer, Integer> carried, Around around)
	{
		if (rule.getDid() != null && done < rule.getDid().getCount()
			|| rule.hasToLeave() && (!wasThere || here == null || rule.isInLeft(here))
			|| rule.isFull() && around.freeSlots() > 0
			|| rule.isShut() && around.shopping()
			|| rule.isBank() && !around.banking()
			|| rule.getRoom() != null && !around.sees(rule.getRoom())
			|| rule.getBoost() != null && around.boosted(rule.getBoost().getSkill()) < rule.getBoost().getBy())
		{
			return false;
		}
		if (!rule.getOnly().isEmpty())
		{
			final Set<Integer> kept = new HashSet<>();
			rule.getOnly().forEach(item -> kept.addAll(item.getIds()));
			if (around.bag().isEmpty() || !kept.containsAll(around.bag().keySet())) { return false; }
		}
		if (rule.getOwned().isEmpty() && rule.getNoneLeft().isEmpty()) { return true; }
		final Map<Integer, Integer> banked = around.banked();
		if (!rule.getNoneLeft().isEmpty() && (banked == null || rule.getNoneLeft().stream().anyMatch(item ->
			HeldItems.heldCount(item, carried) + HeldItems.heldCount(item, banked) > 0)))
		{
			return false;
		}
		// Enough in the hand needs no bank to prove it.
		final Map<Integer, Integer> hand = around.bought(watched, carried, false);
		final Map<Integer, Integer> kept = banked == null ? null : around.bought(watched, banked, true);
		return rule.getOwned().stream().allMatch(item -> HeldItems.heldCount(item, hand)
			+ (kept == null ? 0 : HeldItems.heldCount(item, kept)) >= item.getCount());
	}

	private boolean learnt(DoneWhen.Xp wanted, ToIntFunction<String> experience)
	{
		final int now = experience.applyAsInt(wanted.getSkill());
		if (!wanted.isGained()) { return now >= wanted.getAmount(); }
		return now - experienceBefore.computeIfAbsent(wanted.getSkill(), skill -> now) >= wanted.getAmount();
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
