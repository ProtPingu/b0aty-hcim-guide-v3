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
		/** For what counts down, or has one right setting among several. */
		private Integer below;

		public boolean isVarbit() { return "varbit".equals(kind); }

		public int getId() { return id; }

		public boolean reached(int now)
		{
			if (bit != null) { return (now >> bit & 1) == 1; }
			return now >= value && (below == null || now < below);
		}
	}

	/** A click that is the step: "Ring the bell", "Pet the dog". */
	public static final class Did
	{
		private List<String> option;
		private List<String> on;
		private int count;

		public int getCount() { return Math.max(1, count); }

		/** The menu's own words; "Use" names both the item and what it is used on. */
		public boolean matches(String clicked, String target)
		{
			if (clicked == null || target == null || option != null && option.stream().noneMatch(clicked::equalsIgnoreCase)
				|| option == null && ("Examine".equals(clicked) || "Walk here".equals(clicked) || "Cancel".equals(clicked)))
			{
				return false;
			}
			if (on == null) { return true; }
			final int used = target.lastIndexOf("->");
			final String last = target.substring(used < 0 ? 0 : used + 2)
				.replaceAll("\\(level-\\d+\\)", "").trim();
			return on.stream().anyMatch(last::equalsIgnoreCase);
		}

		private boolean isValid() { return (option != null && !option.isEmpty()) || (on != null && !on.isEmpty()); }
	}

	/** A room of the player's house, known by what stands in it and by which side of the portal it is. */
	public static final class Room
	{
		private List<Integer> ids;
		private List<Integer> side;

		public List<Integer> getIds() { return ids == null ? Collections.emptyList() : ids; }

		/** Rooms east and north of the portal's own, or null where it may be anywhere. */
		public List<Integer> getSide() { return side; }
	}

	/** So many levels above the player's own, from food or a potion. */
	public static final class Boost
	{
		private String skill;
		private int by;

		public String getSkill() { return skill; }

		public int getBy() { return by; }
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

	/** Things only needed by whoever has not got so far in a skill: an Adamant axe "if below 41 Woodcutting". */
	public static final class Until
	{
		private Xp xp;
		private List<ItemRef> have;

		public Xp getXp() { return xp; }

		public List<ItemRef> getHave() { return have == null ? Collections.emptyList() : have; }

		private boolean isValid()
		{
			return xp != null && xp.skill != null && xp.amount > 0 && !xp.gained
				&& !getHave().isEmpty() && getHave().stream().allMatch(ItemRef::isResolved);
		}
	}

	private Until haveUntil;

	public Until getHaveUntil() { return haveUntil; }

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
	/** Any one of these, where the step lets the player choose. */
	private List<Var> anyVars;
	/** Any one of these ways will do, on top of whatever else is asked for. */
	private List<DoneWhen> either;
	/** Several skills at once. */
	private List<Xp> xps;
	/** Carried and banked together; the bank has to have been seen. */
	private List<ItemRef> owned;
	/** None carried and none in the bank: "all Gold Ore". */
	private List<ItemRef> noneLeft;
	/** Nothing but these in the bag. */
	private List<ItemRef> only;
	private Did did;
	private Room room;
	private Boost boost;
	/** Places to have been in and to have gone from. */
	private List<List<Integer>> left;
	/** No free slot in the bag. */
	private boolean full;
	/** Judged once the shop is closed, where how many to buy is the player's to say. */
	private boolean shut;
	private boolean house;
	/** The bank is open: all that "Bank anywhere" asks. */
	private boolean bank;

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
		return hasPlace() && within(at, here);
	}

	private static boolean within(List<List<Integer>> places, WorldPoint here)
	{
		return here != null && places.stream().anyMatch(p ->
			here.getPlane() == p.get(2)
				&& Math.max(Math.abs(here.getX() - p.get(0)), Math.abs(here.getY() - p.get(1))) <= p.get(3));
	}

	public boolean hasToLeave() { return left != null; }

	public boolean isInLeft(WorldPoint here) { return left != null && within(left, here); }

	public List<ItemRef> getOwned() { return owned == null ? Collections.emptyList() : owned; }

	public List<ItemRef> getNoneLeft() { return noneLeft == null ? Collections.emptyList() : noneLeft; }

	public List<ItemRef> getOnly() { return only == null ? Collections.emptyList() : only; }

	public Did getDid() { return did; }

	public Room getRoom() { return room; }

	public Boost getBoost() { return boost; }

	public boolean isFull() { return full; }

	public boolean isShut() { return shut; }

	public List<DoneWhen> getEither() { return either == null ? Collections.emptyList() : either; }

	public List<Var> getAnyVars() { return anyVars == null ? Collections.emptyList() : anyVars; }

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

	public List<Xp> getXps()
	{
		if (xp != null) { return Collections.singletonList(xp); }
		return xps == null ? Collections.emptyList() : xps;
	}

	/** Inside the player's own house. */
	public boolean isHouse() { return house; }

	public boolean isBank() { return bank; }

	public boolean isValid()
	{
		if (!hasPlace() && getTalk().isEmpty() && kill == null && getHave().isEmpty()
			&& getWear().isEmpty() && getGone().isEmpty() && getVars().isEmpty() && getXps().isEmpty() && !house
			&& getOwned().isEmpty() && getNoneLeft().isEmpty() && getOnly().isEmpty() && did == null && room == null
			&& haveUntil == null && boost == null && left == null && !full && !bank && getAnyVars().isEmpty() && getEither().isEmpty())
		{
			return false;
		}
		return (!hasPlace() || at.stream().allMatch(p -> p != null && p.size() == 4 && p.get(3) > 0))
			&& (kill == null || !kill.getNames().isEmpty())
			&& getEither().stream().allMatch(way -> way != null && way.isValid())
			&& getXps().stream().allMatch(x -> x.skill != null && x.amount > 0)
			&& (did == null || did.isValid())
			&& (haveUntil == null || haveUntil.isValid())
			&& (room == null || !room.getIds().isEmpty() && (room.side == null || room.side.size() == 2))
			&& (boost == null || boost.skill != null && boost.by > 0)
			&& (left == null || !left.isEmpty() && left.stream().allMatch(p -> p != null && p.size() == 4 && p.get(3) > 0))
			&& java.util.stream.Stream.concat(getVars().stream(), getAnyVars().stream()).allMatch(v -> v.id >= 0 && (v.isVarbit() || "varplayer".equals(v.kind)))
			&& getOwned().stream().allMatch(ItemRef::isResolved)
			&& getNoneLeft().stream().allMatch(ItemRef::isResolved)
			&& getOnly().stream().allMatch(ItemRef::isResolved)
			&& getGone().stream().allMatch(ItemRef::isResolved)
			&& getHave().stream().allMatch(ItemRef::isResolved)
			&& getWear().stream().allMatch(ItemRef::isResolved);
	}
}
