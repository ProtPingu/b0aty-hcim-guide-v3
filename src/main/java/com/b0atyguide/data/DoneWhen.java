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
package com.b0atyguide.data;

import java.util.Collections;
import java.util.List;
import net.runelite.api.coords.WorldPoint;

/**
 * What the game shows once a step is done, read off the guide text by hand.
 *
 * <p>For steps no quest, diary or shopping list can vouch for: "go down the
 * stairs", "talk to Sanfew", "kill a chicken". Everything given has to happen
 * while the step is the current one.
 */
public final class DoneWhen
{
	/** Npcs to kill, any of the names counting. */
	public static final class Kill
	{
		private List<String> names;
		private int count;

		public List<String> getNames() { return names == null ? Collections.emptyList() : names; }

		public int getCount() { return Math.max(1, count); }
	}

	/** Experience to have in a skill. */
	public static final class Xp
	{
		private String skill;
		private int amount;
		/** Counted from where it stood when the step began, not from nought. */
		private boolean gained;

		public String getSkill() { return skill; }

		public boolean isGained() { return gained; }

		public int getAmount() { return amount; }
	}

	/** How far a quest's own progress value has to get. */
	public static final class Var
	{
		private String kind;
		private int id;
		private int value;
		/** One bit of the value instead of the whole of it, as the achievement diaries are kept. */
		private Integer bit;

		public boolean isVarbit() { return "varbit".equals(kind); }

		public int getId() { return id; }

		public boolean reached(int now) { return bit == null ? now >= value : (now >> bit & 1) == 1; }
	}

	/** Another proof, good on its own: being in this place with these things carried. */
	public static final class Holding
	{
		private List<Integer> zone;
		private List<ItemRef> have;

		public List<ItemRef> getHave() { return have == null ? Collections.emptyList() : have; }

		public boolean isIn(WorldPoint here)
		{
			return here != null && zone != null && zone.size() == 6
				&& zone.get(0) <= here.getX() && here.getX() <= zone.get(3)
				&& zone.get(1) <= here.getY() && here.getY() <= zone.get(4)
				&& zone.get(2) <= here.getPlane() && here.getPlane() <= zone.get(5);
		}
	}

	private Holding orHolding;

	public Holding getOrHolding() { return orHolding; }

	private List<List<Integer>> at;
	private List<String> talk;
	private Kill kill;
	private List<ItemRef> have;
	private List<ItemRef> wear;
	private List<ItemRef> gone;
	private Xp xp;
	private Var var;
	/** All of these, where one value does not tell the whole of it. */
	private List<Var> vars;
	private boolean house;

	public boolean hasPlace() { return at != null && !at.isEmpty(); }

	/** Where the step is over once the player stands there. */
	public List<WorldPoint> getPlaces()
	{
		final List<WorldPoint> places = new java.util.ArrayList<>();
		if (at != null) { at.forEach(place -> places.add(new WorldPoint(place.get(0), place.get(1), place.get(2)))); }
		return places;
	}

	/** Whether somebody standing here has arrived; each place carries its own reach. */
	public boolean isAt(WorldPoint here)
	{
		return here != null && hasPlace() && at.stream().anyMatch(p ->
			here.getPlane() == p.get(2)
				&& Math.max(Math.abs(here.getX() - p.get(0)), Math.abs(here.getY() - p.get(1))) <= p.get(3));
	}

	/** Anybody a finished conversation counts with. */
	public List<String> getTalk() { return talk == null ? Collections.emptyList() : talk; }

	public Kill getKill() { return kill; }

	/** Carried or worn. */
	public List<ItemRef> getHave() { return have == null ? Collections.emptyList() : have; }

	/** Worn, not only carried. */
	public List<ItemRef> getWear() { return wear == null ? Collections.emptyList() : wear; }

	/** Used up: carried at some point during the step, and no longer. */
	public List<ItemRef> getGone() { return gone == null ? Collections.emptyList() : gone; }

	/** Every value that has to be reached. */
	public List<Var> getVars()
	{
		if (var != null) { return Collections.singletonList(var); }
		return vars == null ? Collections.emptyList() : vars;
	}

	public Xp getXp() { return xp; }

	/** Inside the player's own house. */
	public boolean isHouse() { return house; }

	public boolean isValid()
	{
		if (!hasPlace() && getTalk().isEmpty() && kill == null && getHave().isEmpty()
			&& getWear().isEmpty() && getGone().isEmpty() && getVars().isEmpty() && xp == null && !house)
		{
			return false;
		}
		return (!hasPlace() || at.stream().allMatch(p -> p != null && p.size() == 4 && p.get(3) > 0))
			&& (kill == null || !kill.getNames().isEmpty())
			&& (xp == null || xp.skill != null && xp.amount > 0)
			&& getVars().stream().allMatch(v -> v.id >= 0 && (v.isVarbit() || "varplayer".equals(v.kind)))
			&& getGone().stream().allMatch(ItemRef::isResolved)
			&& getHave().stream().allMatch(ItemRef::isResolved)
			&& getWear().stream().allMatch(ItemRef::isResolved);
	}
}
