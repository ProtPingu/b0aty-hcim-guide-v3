package com.b0atyguide.plan;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntFunction;

/**
 * What to have on you before a step a hardcore can die on: something to eat and a way out.
 *
 * <p>Only the bag is looked at. What the enemy does is the guide's to say, and RuneLite does not
 * take plugins that help with that.
 */
public final class BagCheck
{
	/** What there is to know about an item: its name, and what a right click offers. */
	public static final class Look
	{
		private final String name;
		private final List<String> actions;

		public Look(String name, String... actions)
		{
			this.name = name == null ? "" : name.toLowerCase(Locale.ROOT);
			this.actions = Arrays.asList(actions);
		}

		boolean isFood()
		{
			return has("Eat") || name.equals("jug of wine");
		}

		boolean isTeleport()
		{
			// Lamps are rubbed as well, and go nowhere.
			return name.endsWith(" teleport") || name.equals("law rune") || name.equals("ectophial") || name.equals("chronicle")
				|| has("Rub") && !name.contains("lamp")
				|| actions.stream().anyMatch(action -> action != null && action.toLowerCase(Locale.ROOT).contains("teleport"));
		}

		boolean offers(String option) { return has(option); }

		private boolean has(String wanted) { return actions.stream().anyMatch(wanted::equalsIgnoreCase); }
	}

	private final String text;
	private final boolean lacking;

	private BagCheck(String text, boolean lacking)
	{
		this.text = text;
		this.lacking = lacking;
	}

	public String getText() { return text; }

	/** Whether something is not there. */
	public boolean isLacking() { return lacking; }

	public static BagCheck of(Map<Integer, Integer> carried, IntFunction<Look> look)
	{
		int food = 0;
		boolean teleport = false;
		for (Map.Entry<Integer, Integer> held : carried.entrySet())
		{
			final Look item = look.apply(held.getKey());
			if (item == null) { continue; }
			if (item.isFood()) { food += Math.max(1, held.getValue()); }
			teleport |= item.isTeleport();
		}
		if (food == 0) { return new BagCheck(teleport ? "You have no food on you." : "You have no food or teleport on you.", true); }
		if (!teleport) { return new BagCheck("You have " + food + " food, but no teleport on you.", true); }
		return new BagCheck("You have " + food + " food and a teleport.", false);
	}
}
