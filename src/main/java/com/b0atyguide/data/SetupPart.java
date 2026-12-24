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
 * One part of a step that sets something up: a bank slot, a toggle, a PIN, a
 * person to see. Done in the order the step lists them.
 */
public final class SetupPart
{
	private String say;
	private List<ItemRef> order;
	private List<ItemRef> row;
	private int within;
	private int varbit;
	private int value;
	private boolean pin;
	private boolean atBank;
	private int click;
	private Target npc;
	private List<String> dialogue;
	private List<String> said;

	/** What to do, for the step box. */
	public String getSay() { return say == null ? "" : say; }

	/** Items that belong in the first bank slots, in this order. */
	public List<ItemRef> getOrder() { return order == null ? Collections.emptyList() : order; }

	/** Items that belong anywhere in the first {@link #getWithin()} slots. */
	public List<ItemRef> getRow() { return row == null ? Collections.emptyList() : row; }

	public int getWithin() { return within; }

	/** The game setting that shows this is done, or 0. */
	public int getVarbit() { return varbit; }

	public int getValue() { return value; }

	/** A bank PIN, which only the PIN settings screen tells us about. */
	public boolean isPin() { return pin; }

	public boolean isAtBank() { return atBank; }

	/** The component to ring, or 0. */
	public int getClick() { return click; }

	/** Who to talk to, or null. */
	public Target getNpc() { return npc; }

	/** The dialogue options to pick, in the game's words. */
	public List<String> getDialogue() { return dialogue == null ? Collections.emptyList() : dialogue; }

	/** Words that person says only once this is done. */
	public List<String> getSaid() { return said == null ? Collections.emptyList() : said; }

	public boolean isValid()
	{
		final int kinds = (getOrder().isEmpty() ? 0 : 1) + (getRow().isEmpty() ? 0 : 1)
			+ (varbit > 0 ? 1 : 0) + (pin ? 1 : 0) + (npc == null ? 0 : 1);
		return kinds == 1 && !getSay().isEmpty()
			&& (npc == null || !getSaid().isEmpty())
			&& (getRow().isEmpty() || within >= getRow().size())
			&& getOrder().stream().allMatch(ItemRef::isResolved)
			&& getRow().stream().allMatch(ItemRef::isResolved);
	}
}
