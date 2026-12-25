package com.b0atyguide.bank;

import java.util.List;
import java.util.Locale;
import java.util.function.ToIntFunction;

/**
 * Which of the game's own amounts a shift-click should use.
 *
 * <p>The game offers a few fixed amounts and sells no others, so this picks the
 * biggest that does not go over. The player makes every click.
 */
public final class ShiftAmount
{
	/** With more clicks than this to go, typing the number once is quicker. */
	private static final int CLICKS = 4;

	private ShiftAmount()
	{
	}

	/**
	 * @param left how many are still needed
	 * @param asked what an option takes: 0 for something else, {@link WithdrawLimit#ANY} when it asks
	 * @return the place in the list, or -1 to leave the click as it is
	 */
	public static int pick(List<String> options, int left, ToIntFunction<String> asked)
	{
		int best = -1;
		int most = 0;
		int typed = -1;
		for (int i = 0; i < options.size(); i++)
		{
			final int amount = asked.applyAsInt(options.get(i));
			if (amount == WithdrawLimit.ANY) { typed = i; }
			else if (amount > most && amount <= left)
			{
				best = i;
				most = amount;
			}
		}
		return typed >= 0 && left > 1 && (most == 0 || left > (long) most * CLICKS) ? typed : best;
	}

	/** How many a shop's option buys, or 0 when it is not for buying. */
	public static int bought(String option)
	{
		final String words = option == null ? "" : option.toLowerCase(Locale.ROOT).trim();
		return words.matches("buy[ -][0-9]{1,6}") ? Integer.parseInt(words.substring(4)) : 0;
	}
}
