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
 * What the inventory looks like once a step is done, read by a person.
 *
 * <p>For the steps no rule can judge from their wording: "Sell the dagger. Buy a
 * spade" is done when one is carried and the other is not. Every part has to hold.
 */
public final class ItemGoal
{
	private List<ItemRef> have;
	private List<ItemRef> gone;
	private boolean deposit;
	private boolean empty;
	private boolean afterBank;

	/** Carried, each in the number asked for. */
	public List<ItemRef> getHave() { return have == null ? Collections.emptyList() : have; }

	/** Carried no longer, or no more than {@link ItemRef#getKeep()} of it: sold, dropped or banked. */
	public List<ItemRef> getGone() { return gone == null ? Collections.emptyList() : gone; }

	/** Whether banking the {@link #getGone()} items is the point, rather than something else. */
	public boolean isDeposit() { return deposit; }

	/** "Deposit all": the inventory emptied at a bank. */
	public boolean isEmpty() { return empty; }

	/** Judged only with the bank closed, when the player has finished taking things out. */
	public boolean isAfterBank() { return afterBank; }

	/** A goal that asks for nothing, or for an item nobody identified, would tick at once or never. */
	public boolean isValid()
	{
		if (getHave().isEmpty() && getGone().isEmpty() && !empty) { return false; }
		if (deposit && getGone().isEmpty()) { return false; }
		return getHave().stream().allMatch(ItemRef::isResolved)
			&& getGone().stream().allMatch(ItemRef::isResolved);
	}
}
