package com.b0atyguide.plan;

import com.b0atyguide.data.BankPlan;
import com.b0atyguide.data.Bring;
import com.b0atyguide.data.Completion;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.b0atyguide.data.Tag;
import com.b0atyguide.progress.HeldItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * Where in the guide each item is got, used and let go, so it can say which ones to hold on to.
 *
 * <p>An item is worth keeping when the next thing the guide does with it is use it. Where the guide
 * gets another one first, or says to drop it, it is not. A bracket after something to get, as in
 * "Take his bones [Demon Slayer]", keeps it until that quest is done, whatever else is got between.
 */
public final class ItemPlan
{
	private enum Kind { USE, GET, LOSE }

	private static final class Event
	{
		private final int at;
		private final Kind kind;
		private final ItemRef item;
		/** Taken out of the bank for it, rather than handed over by something the player just did. */
		private final boolean fromBank;

		private Event(int at, Kind kind, ItemRef item, boolean fromBank)
		{
			this.at = at;
			this.kind = kind;
			this.item = item;
			this.fromBank = fromBank;
		}
	}

	private static final class Reserved
	{
		private final int from;
		private final int until;
		private final ItemRef item;
		private final String quest;

		private Reserved(int from, int until, ItemRef item, String quest)
		{
			this.from = from;
			this.until = until;
			this.item = item;
			this.quest = quest;
		}
	}

	/** What an item is still wanted for. */
	public static final class Need
	{
		private final ItemRef item;
		private final String place;

		private Need(ItemRef item, String place)
		{
			this.item = item;
			this.place = place;
		}

		public ItemRef getItem() { return item; }

		/** "Bank 57", or the quest it is kept for. */
		public String getPlace() { return place; }

		/** "for Bank 57", or "3 for Bank 57". */
		public String getText() { return (item.getCount() > 1 ? item.getCount() + " " : "") + "for " + place; }

		/** Whether enough is left once this many are gone. */
		public boolean isSpare(Map<Integer, Integer> owned, int losing)
		{
			return HeldItems.heldCount(item, owned) - losing >= item.getCount();
		}
	}

	/** Coins come and go all the time. */
	private static final int COINS = 995;

	private final List<Step> steps = new ArrayList<>();
	private final List<Section> places = new ArrayList<>();
	private final Map<String, Integer> index = new HashMap<>();
	private final Map<Integer, List<Event>> events = new HashMap<>();
	private final Map<Integer, List<Reserved>> reserved = new HashMap<>();
	private final Map<Integer, List<Event>> bySteps = new HashMap<>();

	public ItemPlan(Guide guide)
	{
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				index.put(step.getId(), steps.size());
				steps.add(step);
				places.add(section);
			}
		}
		final Map<String, Integer> ends = new HashMap<>();
		for (int i = 0; i < steps.size(); i++)
		{
			for (String quest : steps.get(i).getQuestFinish()) { ends.put(quest, i); }
		}
		for (int i = 0; i < steps.size(); i++) { read(i, steps.get(i), ends); }
	}

	private void read(int at, Step step, Map<String, Integer> ends)
	{
		add(at, Kind.LOSE, step.getDrops(), false);
		add(at, Kind.LOSE, step.getSells(), false);
		final BankPlan bank = step.getBankPlan();
		if (step.isWithdraw())
		{
			if (bank == null || bank.getTake().isEmpty()) { add(at, Kind.USE, step.getItems(), true); }
			else
			{
				for (BankPlan.Take take : bank.getTake())
				{
					if (!take.isOptional()) { add(at, Kind.USE, Collections.singletonList(take), true); }
				}
			}
			return;
		}
		for (Bring bring : step.getBring()) { add(at, Kind.USE, Collections.singletonList(bring), true); }
		add(at, Kind.USE, step.getUsesUp(), false);
		if (step.getItemGoal() != null)
		{
			if (!step.getItemGoal().isDeposit()) { add(at, Kind.USE, step.getItemGoal().getGone(), false); }
			got(at, step, step.getItemGoal().getHave(), ends);
		}
		if (step.getDoneWhen() != null)
		{
			add(at, Kind.USE, step.getDoneWhen().getGone(), false);
			got(at, step, step.getDoneWhen().getHave(), ends);
			got(at, step, step.getDoneWhen().getOwned(), ends);
		}
		if (step.isAcquires() || step.isCollects() || step.isBuying()) { got(at, step, step.getItems(), ends); }
		got(at, step, step.getPickUps(), ends);
		got(at, step, step.getMakes(), ends);
		if (step.getInventoryAction() != null && step.getInventoryAction().getProduced() != null)
		{
			got(at, step, Collections.singletonList(step.getInventoryAction().getProduced()), ends);
		}
	}

	private void got(int at, Step step, List<? extends ItemRef> items, Map<String, Integer> ends)
	{
		add(at, Kind.GET, items, false);
		for (Tag tag : step.getTags())
		{
			final Integer end = tag.getConstant() == null ? null : ends.get(tag.getConstant());
			if (end == null || end <= at) { continue; }
			for (ItemRef item : items)
			{
				for (Integer id : item.getIds())
				{
					if (id == COINS) { continue; }
					reserved.computeIfAbsent(id, k -> new ArrayList<>())
						.add(new Reserved(at, end, item, tag.getQuest() == null ? tag.getTag() : tag.getQuest()));
				}
			}
		}
	}

	private void add(int at, Kind kind, List<? extends ItemRef> items, boolean fromBank)
	{
		for (ItemRef item : items)
		{
			if (!item.isResolved() || item.getIds().contains(COINS)) { continue; }
			final Event event = new Event(at, kind, item, fromBank);
			bySteps.computeIfAbsent(at, k -> new ArrayList<>()).add(event);
			for (Integer id : item.getIds()) { events.computeIfAbsent(id, k -> new ArrayList<>()).add(event); }
		}
	}

	/** Every item the guide has something to do with. */
	public Set<Integer> ids() { return Collections.unmodifiableSet(events.keySet()); }

	/** Where a step is in the whole guide, or -1. */
	public int at(Step step)
	{
		final Integer at = step == null ? null : index.get(step.getId());
		return at == null ? -1 : at;
	}

	/** What this item is still wanted for from this step on, or null. */
	public Need need(int itemId, int from)
	{
		final List<Event> known = events.getOrDefault(itemId, Collections.emptyList());
		for (Event event : known)
		{
			// The step being done is allowed to use it up, sell it or drop it.
			if (event.at == from && !event.fromBank && event.kind != Kind.GET) { return null; }
		}
		for (Reserved one : reserved.getOrDefault(itemId, Collections.emptyList()))
		{
			if (one.from < from && one.until >= from && !letGo(known, one, from)) { return new Need(one.item, one.quest); }
		}
		for (Event event : known)
		{
			if (event.at < from || event.at == from && event.kind == Kind.GET) { continue; }
			return event.kind == Kind.USE ? new Need(event.item, places.get(event.at).getDisplayLabel()) : null;
		}
		return null;
	}

	/** Whether the guide has said to drop or sell it since it was put aside. */
	private static boolean letGo(List<Event> known, Reserved one, int now)
	{
		return known.stream().anyMatch(event -> event.kind == Kind.LOSE && event.at > one.from && event.at <= now);
	}

	/** Something a coming bank wants that the player does not have. */
	public static final class Coming
	{
		private final String place;
		private final String text;

		Coming(String place, String text)
		{
			this.place = place;
			this.text = text;
		}

		public String getPlace() { return place; }

		public String getText() { return text; }

		@Override
		public boolean equals(Object other)
		{
			return other instanceof Coming && ((Coming) other).place.equals(place) && ((Coming) other).text.equals(text);
		}

		@Override
		public int hashCode() { return 31 * place.hashCode() + text.hashCode(); }
	}

	/**
	 * What the coming banks want that the player does not have, in the guide's order.
	 *
	 * <p>An item only when the player should have it by now: the guide has dealt with it before, and
	 * does not get another one on the way there. A level only when the guide does not train it first.
	 *
	 * @param banks how many banks ahead to look
	 * @param owned bank, bag and worn together, notes counted as the item; null while the bank is unknown
	 */
	public List<Coming> coming(int from, int banks, Map<Integer, Integer> owned, ToIntFunction<String> level)
	{
		final List<Coming> found = new ArrayList<>();
		final Set<List<Integer>> said = new HashSet<>();
		final Map<String, Integer> trained = new HashMap<>();
		final int end = end(from, banks);
		for (int at = Math.max(0, from); at < end; at++)
		{
			final String place = places.get(at).getDisplayLabel();
			for (Event event : owned == null || at == from ? Collections.<Event>emptyList()
				: bySteps.getOrDefault(at, Collections.emptyList()))
			{
				if (event.kind != Kind.USE || !event.fromBank || HeldItems.heldCount(event.item, owned) >= event.item.getCount()
					|| !shouldHave(event, from) || !said.add(event.item.getIds()))
				{
					continue;
				}
				found.add(new Coming(place, (event.item.getCount() > 1 ? event.item.getCount() + " " : "") + event.item.getName()));
			}
			for (Step.Level wanted : steps.get(at).getLevels())
			{
				final int now = level.applyAsInt(wanted.getSkill());
				if (Math.max(now, trained.getOrDefault(wanted.getSkill(), 0)) >= wanted.getLevel()) { continue; }
				// Said once: a later quest is only news when it asks for more.
				trained.put(wanted.getSkill(), wanted.getLevel());
				found.add(new Coming(place, wanted.getLevel() + " " + skill(wanted.getSkill()) + " for " + wanted.getQuest()
					+ ". You are " + now + (wanted.isBoost() ? ", and a boost is enough." : ".")));
			}
			final Completion goal = steps.get(at).getCompletion();
			if (goal != null && goal.getSkill() != null) { trained.merge(goal.getSkill(), goal.getLevel(), Math::max); }
		}
		return found;
	}

	private static String skill(String constant)
	{
		return constant.charAt(0) + constant.substring(1).toLowerCase(Locale.ROOT);
	}

	private boolean shouldHave(Event use, int from)
	{
		boolean before = false;
		for (Integer id : use.item.getIds())
		{
			for (Event event : events.get(id))
			{
				if (event.at < from) { before |= event.kind != Kind.LOSE; }
				else if (event.at <= use.at && event.kind == Kind.GET) { return false; }
			}
		}
		return before;
	}

	/** The first step after this many banks from here. */
	private int end(int from, int banks)
	{
		int left = banks;
		String label = from < 0 || from >= steps.size() ? null : places.get(from).getDisplayLabel();
		for (int at = Math.max(0, from); at < steps.size(); at++)
		{
			// A bank carried on under the same number is still that bank.
			final String here = places.get(at).getDisplayLabel();
			if (here.equals(label)) { continue; }
			label = here;
			if (--left < 0) { return at; }
		}
		return steps.size();
	}
}
