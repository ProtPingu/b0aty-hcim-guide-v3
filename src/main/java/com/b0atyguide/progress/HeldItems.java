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
import java.util.HashMap;
import java.util.Map;

/**
 * Whether the player is holding what a step told them to get.
 *
 * <p>Pure: it takes a count of what is carried rather than reading the client,
 * so the rule can be tested without a game. The reading is the caller's job,
 * and has to happen on the client thread.
 */
public final class HeldItems
{
	/** Shop packs and what is inside, from the wiki: a hundred of it in every one. */
	private static final Map<Integer, Integer> PACKS = packs();
	private static final int IN_A_PACK = 100;

	private HeldItems()
	{
	}

	private static Map<Integer, Integer> packs()
	{
		final Map<Integer, Integer> packs = new HashMap<>();
		packs.put(11877, 229); // Vial
		packs.put(11879, 227); // Vial of water
		packs.put(11881, 314); // Feather
		packs.put(11883, 313); // Fishing bait
		packs.put(11885, 11874); // Broad arrowheads
		packs.put(11887, 11876); // Unfinished broad bolts
		packs.put(12009, 1761); // Soft clay
		packs.put(12641, 12640); // Amylase crystal
		packs.put(12728, 556); // Air rune
		packs.put(12730, 555); // Water rune
		packs.put(12732, 557); // Earth rune
		packs.put(12734, 554); // Fire rune
		packs.put(12736, 558); // Mind rune
		packs.put(12738, 562); // Chaos rune
		packs.put(12740, 10006); // Bird snare
		packs.put(12742, 10008); // Box trap
		packs.put(12744, 10025); // Magic box
		packs.put(12857, 3422); // Olive oil(4)
		packs.put(12859, 221); // Eye of newt
		packs.put(13193, 8882); // Bone bolts
		packs.put(13250, 5354); // Filled plant pot
		packs.put(13252, 5418); // Empty sack
		packs.put(13254, 5376); // Basket
		packs.put(13432, 13431); // Sandworms
		packs.put(19704, 6032); // Compost
		packs.put(20742, 1935); // Jug
		packs.put(22660, 1925); // Bucket
		return packs;
	}

	/**
	 * The same things with every shop pack counted as what is in it.
	 *
	 * <p>Two unopened packs of mind runes are the two hundred the guide asks to
	 * buy, and counting them as none sent the player back to buy more. The pack
	 * stays in the count too, for a step that asks for the pack itself.
	 */
	public static Map<Integer, Integer> opened(Map<Integer, Integer> held)
	{
		final Map<Integer, Integer> all = new HashMap<>(held);
		for (Map.Entry<Integer, Integer> one : held.entrySet())
		{
			final Integer inside = PACKS.get(one.getKey());
			if (inside != null && one.getValue() != null && one.getValue() > 0)
			{
				all.merge(inside, (int) Math.min(Integer.MAX_VALUE, (long) one.getValue() * IN_A_PACK),
					(a, b) -> (int) Math.min(Integer.MAX_VALUE, (long) a + b));
			}
		}
		return all;
	}

	/**
	 * Whether every item the step asks for is held, in the numbers it asks for.
	 *
	 * <p>A requirement is met by <em>any one</em> of its ids, and their counts
	 * add up: "Pickaxe" carries every tier, so three bronze and two iron is
	 * five pickaxes. That matches how the withdraw list already reads.
	 *
	 * <p>Answers false for a step with nothing to hold, so an empty list can
	 * never tick anything.
	 *
	 * @param held item id to how many are carried, inventory and worn together
	 */
	public static boolean satisfied(Step step, Map<Integer, Integer> held)
	{
		if (step == null || !step.isAcquires() || step.isAdvice() || step.isQuestStep()
			|| held == null || step.getItems().isEmpty())
		{
			return false;
		}

		for (ItemRef item : step.getItems())
		{
			if (item.getIds().isEmpty())
			{
				// Unknown ids cannot be checked, and guessing here would tick a
				// step the player has not done.
				return false;
			}

			if (heldCount(item, held) < item.getCount())
			{
				return false;
			}
		}
		return true;
	}

	/**
	 * How many of this requirement the player holds.
	 *
	 * <p>A requirement is met by any of its ids <em>together</em>: "Pickaxe"
	 * carries every tier, so three bronze and two iron is five pickaxes.
	 *
	 * <p>Counted, not merely present. The bank used to ask only whether an id
	 * appeared at all, so a step wanting 454 arrow shafts stopped asking the
	 * moment the player had one.
	 */
	public static int heldCount(ItemRef item, Map<Integer, Integer> held)
	{
		long carried = 0;
		for (Integer id : item.getIds())
		{
			final Integer some = held.get(id);
			if (some != null)
			{
				carried += Math.max(0, some);
			}
		}
		// Several alternative item stacks can exceed a signed int together.
		// Saturate the display count rather than wrapping into "missing".
		return (int) Math.min(Integer.MAX_VALUE, carried);
	}
}
