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

/**
 * What one trip to the bank is for: what to take out, and what to put away.
 *
 * <p>Read off the guide text by hand. Anything the text leaves to the player,
 * "food" or "combat gear", is in {@link #getOpen()} rather than guessed at, and
 * nothing that could be meant by it is ever called unneeded.
 */
public final class BankPlan
{
	public static final String ALL = "all";
	public static final String EXCEPT = "except";
	public static final String ITEMS = "items";

	/** One thing to take out. */
	public static final class Take extends ItemRef
	{
		private boolean all;
		private boolean noted;
		private boolean optional;
		private boolean atLeast;
		private String why;

		/** Every one the bank has. */
		public boolean isAll() { return all; }

		public boolean isNoted() { return noted; }

		public boolean isOptional() { return optional; }

		/** "10+": the number is the fewest to take, not the most. */
		public boolean isAtLeast() { return atLeast; }

		/** What it is for, on an item the guide's own list leaves out; otherwise null. */
		public String getWhy() { return why; }

		/** Whether the guide gives a number at all; "Coins" does not mean one coin. */
		public boolean isCounted() { return hasCount(); }
	}

	private List<Take> take;
	private List<String> open;
	private List<List<String>> openKinds;
	private boolean loadout;
	private String deposit;
	private List<ItemRef> items;

	public List<Take> getTake() { return take == null ? Collections.emptyList() : take; }

	/** What the player has to choose, by the guide's own word for it. */
	public List<String> getOpen() { return open == null ? Collections.emptyList() : open; }

	/** For each of {@link #getOpen()}, the kinds of item it can mean; empty when nothing tells. */
	public List<List<String>> getOpenKinds()
	{
		return openKinds == null ? Collections.emptyList() : openKinds;
	}

	/** Whether every open entry is of a kind the game can tell apart. */
	public boolean isTellable()
	{
		return getOpenKinds().size() == getOpen().size()
			&& getOpenKinds().stream().noneMatch(List::isEmpty);
	}

	/** Whether the list is the whole inventory, so anything else can stay behind. */
	public boolean isLoadout() { return loadout; }

	/** {@link #ALL}, {@link #EXCEPT}, {@link #ITEMS}, or null when nothing is put away. */
	public String getDeposit() { return deposit; }

	/** The items to put away, or with {@link #EXCEPT} the ones to keep. */
	public List<ItemRef> getItems() { return items == null ? Collections.emptyList() : items; }

	public boolean isValid()
	{
		final boolean named = EXCEPT.equals(deposit) || ITEMS.equals(deposit);
		if (deposit != null && !named && !ALL.equals(deposit)) { return false; }
		if (named == getItems().isEmpty()) { return false; }
		// "Withdraw: Nothing" is a whole inventory too, an empty one.
		if (deposit == null && !loadout && getTake().isEmpty() && getOpen().isEmpty()) { return false; }
		return getTake().stream().allMatch(ItemRef::isResolved)
			&& getItems().stream().allMatch(ItemRef::isResolved);
	}
}
