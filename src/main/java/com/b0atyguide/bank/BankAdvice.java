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

import com.b0atyguide.data.BankPlan;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.progress.HeldItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What one bank plan says about each item, given what is carried and banked.
 *
 * <p>Only ever advice: it says what to click and the player clicks it. All ids
 * here are the plain item, with notes and placeholders already turned into it.
 */
public final class BankAdvice
{
	/** The game's own word on what an item is. */
	public interface ItemKinds
	{
		boolean isAny(int itemId, List<String> kinds);
	}

	private final BankPlan plan;
	private final Set<Integer> inventory;
	private final Map<Integer, Integer> carried;
	private final Map<Integer, Integer> banked;
	private final Set<Integer> keep;
	private final ItemKinds kinds;
	private WithdrawLimit limit;

	/**
	 * @param inventory what could be deposited, so nothing that is worn
	 * @param carried how many of each, worn included
	 * @param banked how many of each the bank holds, or null before it has been opened
	 * @param keep items something else on this trip needs
	 * @param kinds tells food from runes from gear
	 */
	public BankAdvice(BankPlan plan, Set<Integer> inventory, Map<Integer, Integer> carried,
		Map<Integer, Integer> banked, Set<Integer> keep, ItemKinds kinds)
	{
		this.plan = plan;
		this.inventory = inventory;
		this.carried = carried;
		this.banked = banked;
		this.keep = keep;
		this.kinds = kinds;
	}

	/** With this, "Take 1" where the guide's list settles that it is one. */
	public BankAdvice within(WithdrawLimit set)
	{
		limit = set;
		return this;
	}

	/** Whether the plan leaves no doubt that this item stays behind. */
	public boolean isDeposit(int itemId)
	{
		if (!inventory.contains(itemId) || lists(plan.getTake(), itemId))
		{
			return false;
		}
		if (BankPlan.ALL.equals(plan.getDeposit()))
		{
			return true;
		}
		if (BankPlan.ITEMS.equals(plan.getDeposit()) && lists(plan.getItems(), itemId))
		{
			return over(itemId) > 0;
		}
		if (!plan.isTellable() || isChoice(itemId) || keep.contains(itemId))
		{
			return false;
		}
		return BankPlan.EXCEPT.equals(plan.getDeposit())
			? !lists(plan.getItems(), itemId) : plan.isLoadout();
	}

	/** How many of an item to put away are carried beyond what the guide says to keep. */
	private int over(int itemId)
	{
		return plan.getItems().stream().filter(item -> item.getIds().contains(itemId))
			.mapToInt(item -> HeldItems.heldCount(item, carried) - item.getKeep()).max().orElse(0);
	}

	/** "Deposit", or "Bank 7" where some of it stays in the bag: "Deposit 7" is wider than a slot. */
	public String depositWord(int itemId)
	{
		return BankPlan.ITEMS.equals(plan.getDeposit()) && plan.getItems().stream()
			.anyMatch(item -> item.getKeep() > 0 && item.getIds().contains(itemId)) ? "Bank " + over(itemId) : "Deposit";
	}

	/** Whether this could be the food, the runes or the gear the guide leaves to the player. */
	public boolean isChoice(int itemId)
	{
		return plan.getOpenKinds().stream().anyMatch(kind -> kinds.isAny(itemId, kind));
	}

	/** At least something carried for each thing the guide leaves to the player. */
	public boolean isChosen()
	{
		return plan.isTellable() && plan.getOpenKinds().stream()
			.allMatch(kind -> carried.keySet().stream().anyMatch(id -> kinds.isAny(id, kind)));
	}

	/** Whether the one button that empties the inventory does exactly the right thing. */
	public boolean isDepositInventory()
	{
		return !inventory.isEmpty() && inventory.stream().allMatch(this::isDeposit);
	}

	public boolean hasDeposits()
	{
		return inventory.stream().anyMatch(this::isDeposit);
	}

	/** "Take 10", "Take all", or null when this item is not wanted or there is enough of it. */
	public String takeWord(int itemId)
	{
		for (BankPlan.Take item : plan.getTake())
		{
			if (item.getIds().contains(itemId) && !satisfied(item))
			{
				return item.isAll() ? "Take all"
					: limit != null && limit.isSure(itemId) ? "Take " + limit.left(itemId)
					: item.isCounted() ? "Take " + (item.getCount() - held(item))
					: "Take";
			}
		}
		return null;
	}

	/** The same in full, for the tooltip. */
	public String takeDescription(int itemId)
	{
		for (BankPlan.Take item : plan.getTake())
		{
			if (item.getIds().contains(itemId) && !satisfied(item))
			{
				return "Withdraw " + describe(item) + (item.isNoted() ? " as notes" : "")
					+ (item.isOptional() ? " (optional)" : "");
			}
		}
		return "";
	}

	/** What is still to be taken out, "10 x Jug of wine". */
	public List<String> getOutstanding()
	{
		return new ArrayList<>(getStillNeeded().values());
	}

	/** The same by the item's own name, in the order of the list. */
	public Map<String, String> getStillNeeded()
	{
		final Map<String, String> names = new LinkedHashMap<>();
		for (BankPlan.Take item : plan.getTake())
		{
			if (!item.isOptional() && !satisfied(item)) { names.merge(item.getName(), describe(item), (a, b) -> a + ", " + b); }
		}
		return names;
	}

	/** Whether some of it has been taken out, so that the guide's number is not what is left. */
	public boolean isStarted(String name)
	{
		return plan.getTake().stream().anyMatch(item -> item.getName().equals(name) && item.isCounted()
			&& HeldItems.heldCount(item, carried) > 0);
	}

	public List<String> getOpen()
	{
		return Collections.unmodifiableList(plan.getOpen());
	}

	/** Everything on the list is carried. Says nothing about {@link #getOpen()}. */
	public boolean isStocked()
	{
		return (!plan.getTake().isEmpty() || plan.isLoadout()) && getOutstanding().isEmpty();
	}

	/** Whether the list has nothing exact to take out: only things to put away, or only what is the player's choice. */
	public boolean isNothingToTake() { return plan.getTake().isEmpty() && !plan.isLoadout(); }

	private String describe(BankPlan.Take item)
	{
		final String name = item.isAll() ? "all " + item.getName()
			: item.isCounted()
			? (item.getCount() - held(item)) + " x " + item.getName()
			: item.getName();
		return item.getWhy() == null ? name : name + ", " + item.getWhy();
	}

	/**
	 * How many of these are carried. Notes count as the item, so of "14 lockpicks and 36 noted lockpicks" the
	 * first 14 are the first line's and only the rest is the second's.
	 */
	private int held(BankPlan.Take item)
	{
		int held = HeldItems.heldCount(item, carried);
		for (BankPlan.Take other : plan.getTake())
		{
			if (other == item) { break; }
			if (item.isCounted() && other.isCounted() && item.isNoted() != other.isNoted()
				&& !Collections.disjoint(item.getIds(), other.getIds())) { held -= other.getCount(); }
		}
		return Math.max(0, held);
	}

	private boolean satisfied(BankPlan.Take item)
	{
		final int held = held(item);
		// "All" is done when there are none left to take, which needs the bank to
		// have been seen.
		return item.isAll() ? held > 0 && banked != null && HeldItems.heldCount(item, banked) == 0
			: held >= item.getCount();
	}

	private static boolean lists(List<? extends ItemRef> items, int itemId)
	{
		return items.stream().anyMatch(item -> item.getIds().contains(itemId));
	}
}
