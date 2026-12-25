package com.b0atyguide.plan;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.progress.Progress;
import java.util.LinkedHashMap;
import java.util.Map;

/** How long the player has spent on each bank, and what that says about the rest. In game ticks. */
public final class PlayTime
{
	private static final double SECONDS = 0.6;
	/** One bank says nothing about two hundred. */
	static final int BANKS_TO_JUDGE_BY = 3;

	private final Map<String, Integer> ticks = new LinkedHashMap<>();
	private boolean dirty;

	public void load(String stored)
	{
		ticks.clear();
		ticks.putAll(Counts.read(stored));
		dirty = false;
	}

	public String save()
	{
		dirty = false;
		return Counts.write(ticks);
	}

	public boolean isDirty() { return dirty; }

	public void tick(Section section)
	{
		if (section == null) { return; }
		ticks.merge(section.getId(), 1, Integer::sum);
		dirty = true;
	}

	/** The short line in the panel, and the whole of it for the tooltip. Empty before anything is counted. */
	public String[] say(Guide guide, Progress progress, Section now)
	{
		final Integer here = now == null ? null : ticks.get(now.getId());
		if (here == null) { return new String[]{"", ""}; }
		int banks = 0;
		long spent = 0;
		int steps = 0;
		int left = 0;
		for (Section section : guide.getSections())
		{
			final int size = section.getSteps().size();
			left += size - progress.completedIn(section);
			final Integer ticked = ticks.get(section.getId());
			if (section == now || ticked == null || !progress.isSectionComplete(section)) { continue; }
			banks++;
			spent += ticked;
			steps += size;
		}
		final String bank = time(here) + " in this bank";
		if (banks < BANKS_TO_JUDGE_BY || steps == 0)
		{
			return new String[]{bank, "A guess at the time left comes after " + BANKS_TO_JUDGE_BY + " finished banks"};
		}
		final String rest = time(Math.round((double) spent / steps * left));
		return new String[]{bank + ", about " + rest + " left",
			"Your " + banks + " timed banks took about " + time(spent / banks) + " each. A rough guess, by the steps left."};
	}

	static String time(long ticks)
	{
		final long minutes = Math.round(ticks * SECONDS / 60);
		if (minutes < 60) { return minutes + "m"; }
		return minutes < 600 ? minutes / 60 + "h " + minutes % 60 + "m" : Math.round(minutes / 60.0) + "h";
	}
}
