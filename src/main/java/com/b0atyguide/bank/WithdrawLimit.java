package com.b0atyguide.bank;

import com.b0atyguide.data.BankPlan;
import com.b0atyguide.data.Step;
import com.b0atyguide.progress.HeldItems;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntPredicate;

/**
 * How many of each item a bank list lets you take.
 *
 * <p>Often the guide gives no number: "Coins, Bones, Beer (3 Inventory Spaces)".
 * Three things in three spaces is one beer, so the spaces settle it. Without
 * them "Beer" most likely means one, which is worth asking about but not sure.
 * Coins and runes without a number are the player's to judge.
 */
public final class WithdrawLimit
{
	/** Withdraw-X: the amount is not known until it is typed. */
	static final int ANY = -1;

	private final BankPlan plan;
	private final Map<Integer, Integer> carried;
	private final IntPredicate stackable;
	private final boolean oneEach;

	/** @param stackable whether many of this item share one inventory space */
	public WithdrawLimit(Step step, Map<Integer, Integer> carried, IntPredicate stackable)
	{
		this.plan = step.getBankPlan();
		this.carried = carried;
		this.stackable = stackable;
		this.oneEach = step.getInventorySlots() != null && spaces() >= step.getInventorySlots();
	}

	/** The fewest spaces the list can fill, or none when part of it has no size. */
	private int spaces()
	{
		if (!plan.getOpen().isEmpty()) { return 0; }
		int spaces = 0;
		for (BankPlan.Take item : plan.getTake())
		{
			// Added to the guide's list by hand, so not in the guide's count.
			if (item.getWhy() != null) { continue; }
			if (item.isAll()) { return 0; }
			spaces += item.isCounted() && !item.isNoted() && !stacks(item) ? item.getCount() : 1;
		}
		return spaces;
	}

	private boolean stacks(BankPlan.Take item)
	{
		return stackable.test(item.getIds().get(0));
	}

	/** The one line of the list this item is on, or null for none or several. */
	private BankPlan.Take only(int itemId)
	{
		BankPlan.Take found = null;
		for (BankPlan.Take item : plan.getTake())
		{
			if (item.getIds().contains(itemId))
			{
				if (found != null) { return null; }
				found = item;
			}
		}
		return found;
	}

	/** How many in all, or null when the list sets no limit. */
	public Integer total(int itemId)
	{
		final BankPlan.Take item = only(itemId);
		if (item == null || item.isAll() || item.isAtLeast()) { return null; }
		if (item.isCounted()) { return item.getCount(); }
		return item.isNoted() || stacks(item) ? null : 1;
	}

	/** Whether the guide itself settles the number, rather than most likely meaning one. */
	public boolean isSure(int itemId)
	{
		final BankPlan.Take item = only(itemId);
		return total(itemId) != null && (item.isCounted() || oneEach);
	}

	public String name(int itemId)
	{
		final BankPlan.Take item = only(itemId);
		return item == null ? "" : item.getName();
	}

	/** How many more may be taken; only where {@link #total} is not null. */
	public int left(int itemId)
	{
		return Math.max(0, total(itemId) - HeldItems.heldCount(only(itemId), carried));
	}

	/** How many too many are carried, going by a number that is sure. */
	public int surplus(int itemId)
	{
		return isSure(itemId) ? Math.max(0, HeldItems.heldCount(only(itemId), carried) - total(itemId)) : 0;
	}

	/** Whether a click that asks for this many would leave the player with too many. */
	public boolean isTooMany(int itemId, int asked)
	{
		if (total(itemId) == null) { return false; }
		// Typing a number is the way to take fourteen, never the way to take one.
		return asked == ANY ? left(itemId) <= 1 : asked > left(itemId);
	}

	/**
	 * What a bank option takes out.
	 *
	 * @param room how many the inventory has space for
	 * @return {@link #ANY} when it asks, 0 when it is no withdrawal
	 */
	public static int asked(String option, int banked, int room)
	{
		final String words = option == null ? "" : option.toLowerCase(Locale.ROOT).replace(",", "").trim();
		if (!words.startsWith("withdraw-")) { return 0; }
		final String amount = words.substring("withdraw-".length());
		final int most = Math.min(banked, room);
		switch (amount)
		{
			case "x":
				return ANY;
			case "all":
				return most;
			case "all-but-1":
			case "all-but-one":
				return Math.min(Math.max(0, banked - 1), room);
			default:
				return amount.matches("[0-9]{1,9}") ? Math.min(Integer.parseInt(amount), most) : 0;
		}
	}
}
