package com.b0atyguide.progress;

import com.b0atyguide.data.DoneWhen;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import javax.inject.Singleton;

/**
 * How many of each thing have been bought since this bank of the guide began.
 *
 * <p>"Buy 200 mind runes" means two hundred more. Somebody who walks in with
 * two hundred still has them to buy, so for a number of things only what is
 * bought counts, not what is carried. A single tool is different: one spade
 * is one spade, and whoever has it needs no other.
 */
@Singleton
public final class BuyProgress
{
	/** Where the guide counts what you end up with, or what you make of it, instead of what you buy. */
	private static final Pattern IN_ALL = Pattern.compile("\\btotal\\b|\\bhaven.t\\b|\\bextra\\b|\\bmore\\b|\\bsmelt\\b",
		Pattern.CASE_INSENSITIVE);

	private String section = "";
	private Step watched;
	private final Map<Integer, Integer> bought = new TreeMap<>();
	/** Dropped or used away from a shop, so picking it up again is not getting more. */
	private final Map<Integer, Integer> lost = new HashMap<>();
	/** What was carried last tick, or null when there is nothing to compare with. */
	private Map<Integer, Integer> before;
	private boolean bankWasOpen;
	private boolean shopWasOpen;
	private boolean dirty;

	/** Whether this many have to be bought, whatever is carried already. */
	public static boolean isFresh(Step step, ItemRef item)
	{
		return step != null && step.isBuying() && item.getCount() > 1 && item.isResolved()
			&& !IN_ALL.matcher(step.getText()).find();
	}

	/** Everything the step wants bought, however it is written down. */
	private static List<ItemRef> wanted(Step step)
	{
		final List<ItemRef> all = new ArrayList<>(step.getItems());
		if (step.getItemGoal() != null) { all.addAll(step.getItemGoal().getHave()); }
		final DoneWhen rule = step.getDoneWhen();
		if (rule != null)
		{
			all.addAll(rule.getHave());
			all.addAll(rule.getOwned());
		}
		return all;
	}

	/**
	 * Once a tick, while logged in.
	 *
	 * @param held what is carried and worn, out of its notes
	 */
	public void observe(Section now, Step step, Map<Integer, Integer> held, boolean shopOpen, boolean bankOpen)
	{
		follow(now, step);
		final Map<Integer, Integer> all = HeldItems.opened(held);
		final Map<Integer, Integer> last = before;
		before = all;
		// Both close as fast as they open, so the tick after still counts.
		final boolean banking = bankOpen || bankWasOpen;
		final boolean shopping = shopOpen || shopWasOpen;
		bankWasOpen = bankOpen;
		shopWasOpen = shopOpen;
		if (last == null || banking) { return; }

		final Set<Integer> mine = new HashSet<>();
		if (step != null && step.isBuying()) { wanted(step).forEach(item -> mine.addAll(item.getIds())); }
		final Set<Integer> ids = new HashSet<>(all.keySet());
		ids.addAll(last.keySet());
		for (int id : ids)
		{
			final int change = all.getOrDefault(id, 0) - last.getOrDefault(id, 0);
			if (change == 0) { continue; }
			if (shopping) { add(id, change); }
			else if (change < 0) { lost.merge(id, -change, Integer::sum); }
			else
			{
				final int back = Math.min(change, lost.getOrDefault(id, 0));
				lost.merge(id, -back, Integer::sum);
				// Some sell by talking, with no shop to see. Then only the step's own things count.
				if (mine.contains(id)) { add(id, change - back); }
			}
		}
	}

	private void follow(Section now, Step step)
	{
		final String id = now == null ? "" : now.getId();
		if (!section.equals(id))
		{
			section = id;
			dirty |= !bought.isEmpty();
			bought.clear();
			lost.clear();
		}
		else if (watched != null && step != null && now != null && step.getOrdinal() > watched.getOrdinal())
		{
			// What one step bought is spent, so the next to ask for the same starts from nothing.
			for (Step done : now.getSteps())
			{
				if (done.isBuying() && done.getOrdinal() >= watched.getOrdinal() && done.getOrdinal() < step.getOrdinal())
				{
					final Set<Integer> seen = new HashSet<>();
					for (ItemRef item : wanted(done))
					{
						if (Collections.disjoint(seen, item.getIds())) { spend(item); }
						seen.addAll(item.getIds());
					}
				}
			}
		}
		watched = step;
	}

	private void spend(ItemRef item)
	{
		int left = item.getCount();
		for (Integer id : item.getIds())
		{
			final int some = Math.min(left, bought.getOrDefault(id, 0));
			if (some > 0) { add(id, -some); }
			left -= some;
		}
	}

	private void add(int id, int change)
	{
		final int old = bought.getOrDefault(id, 0);
		final int now = (int) Math.max(0, Math.min(Integer.MAX_VALUE, (long) old + change));
		if (now == old) { return; }
		if (now == 0) { bought.remove(id); }
		else { bought.put(id, now); }
		dirty = true;
	}

	/** Nothing to compare the next look with: logged out, or hopping. */
	public void pause()
	{
		before = null;
	}

	/**
	 * What is held, as this step counts it: for a number of things to buy, only what was bought.
	 *
	 * @param inBank whether this is the bank, which holds nothing bought here that was not counted already
	 */
	public Map<Integer, Integer> counted(Step step, Map<Integer, Integer> held, boolean inBank)
	{
		if (step == null || !step.isBuying()) { return held; }
		final Map<Integer, Integer> all = HeldItems.opened(held);
		for (ItemRef item : wanted(step))
		{
			if (!isFresh(step, item)) { continue; }
			final int number = HeldItems.heldCount(item, bought);
			item.getIds().forEach(all::remove);
			if (!inBank && number > 0) { all.put(item.getIds().get(0), number); }
		}
		// "150 total" of what does not stack is never in the bag at once: what was banked on the way counts as well.
		if (step.getItemGoal() != null && !inBank)
		{
			for (ItemRef item : step.getItemGoal().getHave())
			{
				final int number = HeldItems.heldCount(item, bought);
				if (!item.isResolved() || item.getCount() < 2 || isFresh(step, item)
					|| number <= HeldItems.heldCount(item, all)) { continue; }
				item.getIds().forEach(all::remove);
				all.put(item.getIds().get(0), number);
			}
		}
		return all;
	}

	/** What is still to buy although some is carried: worth saying, as the bag looks finished. */
	public List<String> stillToBuy(Step step, Map<Integer, Integer> held)
	{
		final List<String> names = new ArrayList<>();
		if (step == null || !step.isBuying()) { return names; }
		final Map<Integer, Integer> all = HeldItems.opened(held);
		for (ItemRef item : step.getItems())
		{
			final int left = item.getCount() - HeldItems.heldCount(item, bought);
			if (isFresh(step, item) && left > 0 && HeldItems.heldCount(item, all) > 0)
			{
				names.add(left + " x " + item.getName());
			}
		}
		return names;
	}

	/** Kept with the account's progress, so that a restart half way does not ask for all of it again. */
	public String save()
	{
		dirty = false;
		final StringBuilder all = new StringBuilder(section).append('|');
		bought.forEach((id, count) -> all.append(id).append(':').append(count).append(','));
		return all.toString();
	}

	public boolean isDirty()
	{
		return dirty;
	}

	public void load(String stored)
	{
		section = "";
		watched = null;
		bought.clear();
		lost.clear();
		pause();
		dirty = false;
		final int bar = stored == null ? -1 : stored.lastIndexOf('|');
		if (bar < 0) { return; }
		section = stored.substring(0, bar);
		for (String one : stored.substring(bar + 1).split(","))
		{
			if (one.matches("[0-9]{1,9}:[0-9]{1,9}"))
			{
				bought.put(Integer.valueOf(one.substring(0, one.indexOf(':'))),
					Integer.valueOf(one.substring(one.indexOf(':') + 1)));
			}
		}
	}
}
