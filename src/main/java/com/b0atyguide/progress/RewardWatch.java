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

import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Step;
import java.util.Map;
import javax.inject.Singleton;

/**
 * Keeps a step open until the reward it hands out has been used.
 *
 * <p>"Complete Falador Easy Diary [Lamp on Herblore]" was ticked by the diary
 * itself, the moment the lamp was handed over, and took the lamp's highlight
 * with it. Only the current step waits: one finished ahead of the guide has
 * nothing left to show.
 */
@Singleton
public final class RewardWatch
{
	/** The game says a diary is claimed a moment before the lamp is in the bag. */
	static final int GRACE = 5;

	private Step waiting;
	private int since;
	/** Let go, and not to be given a second grace by the look that follows. */
	private Step released;

	/** Asked of a step the game says is done: whether its reward is still to be used. */
	public boolean holdsBack(Step step, Step current, Map<Integer, Integer> carried, int tick)
	{
		if (step != current || step.getUsesUp().isEmpty()) { return false; }
		if (step == released) { return holdsAny(step, carried); }
		if (waiting != step)
		{
			waiting = step;
			since = tick;
		}
		if (stillToUse(carried, tick)) { return true; }
		released = step;
		waiting = null;
		return false;
	}

	/** Whether a step that was held back should now be looked at again. Says so once. */
	public boolean isOver(Map<Integer, Integer> carried, int tick)
	{
		if (waiting == null || stillToUse(carried, tick)) { return false; }
		released = waiting;
		waiting = null;
		return true;
	}

	public boolean isWaiting() { return waiting != null; }

	public void clear()
	{
		waiting = null;
		released = null;
	}

	private boolean stillToUse(Map<Integer, Integer> carried, int tick)
	{
		return tick - since < GRACE || holdsAny(waiting, carried);
	}

	private static boolean holdsAny(Step step, Map<Integer, Integer> carried)
	{
		for (ItemRef item : step.getUsesUp())
		{
			if (HeldItems.heldCount(item, carried) > 0) { return true; }
		}
		return false;
	}
}
