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

import com.b0atyguide.data.ItemGoal;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Step;
import java.util.List;
import java.util.Map;
import javax.inject.Singleton;

/**
 * Whether what the player carries proves the current step done.
 *
 * <p>Holding things is proof by itself. Not holding them is not: a player who
 * never had the bucket has not dropped it. So a step that only asks for
 * something to go has to have been seen carrying it first, and a trip to the
 * bank does not pass for a sale.
 */
@Singleton
public final class ItemGoalProgress
{
	private Step watched;
	private boolean carriedIt;
	private boolean hadAnything;
	private boolean bankWasOpen;

	public void clear()
	{
		watched = null;
		carriedIt = false;
		hadAnything = false;
		bankWasOpen = false;
	}

	/**
	 * @param held item id to how many are carried, worn included, notes counted as the item
	 * @param nothingCarried whether the inventory itself, not what is worn, is empty
	 * @param bankOpen a bank or a deposit box
	 */
	public boolean observe(Step step, Map<Integer, Integer> held, boolean nothingCarried, boolean bankOpen)
	{
		return observe(step, held, held, nothingCarried, bankOpen);
	}

	/** @param got what counts towards what the step should leave the player with */
	public boolean observe(Step step, Map<Integer, Integer> held, Map<Integer, Integer> got,
		boolean nothingCarried, boolean bankOpen)
	{
		if (step != watched)
		{
			clear();
			watched = step;
		}
		final ItemGoal goal = step == null ? null : step.getItemGoal();
		if (goal == null || held == null)
		{
			return false;
		}

		// A deposit box closes as fast as it opens, so the tick after still counts.
		final boolean atBank = bankOpen || bankWasOpen;
		bankWasOpen = bankOpen;
		final boolean carrying = holdsAny(goal.getGone(), held);

		if (bankOpen && !goal.isDeposit() && !goal.getGone().isEmpty())
		{
			// Whatever leaves the inventory now is being banked, not sold.
			carriedIt = false;
			return false;
		}
		carriedIt |= carrying;
		hadAnything |= !nothingCarried;

		if (goal.isAfterBank() && bankOpen || carrying)
		{
			return false;
		}
		if (!goal.getGone().isEmpty() && goal.getHave().isEmpty() && !carriedIt)
		{
			return false;
		}
		if (goal.isEmpty() && !(nothingCarried && hadAnything && atBank))
		{
			return false;
		}
		for (ItemRef item : goal.getHave())
		{
			if (HeldItems.heldCount(item, got) < item.getCount()) { return false; }
		}
		return true;
	}

	private static boolean holdsAny(List<ItemRef> items, Map<Integer, Integer> held)
	{
		for (ItemRef item : items)
		{
			if (HeldItems.heldCount(item, held) > item.getKeep()) { return true; }
		}
		return false;
	}
}
