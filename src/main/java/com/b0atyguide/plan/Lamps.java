package com.b0atyguide.plan;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.ItemRef;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Singleton;
import net.runelite.api.Skill;
import net.runelite.api.gameval.ItemID;

/**
 * Which skill the guide puts a lamp on, for the window that asks.
 *
 * <p>The intro says all lamps go to Herblore, and a few steps say otherwise. The game calls every
 * lamp "Antique lamp", so it is told by its id, from the click that opened the window. A window
 * nothing explains gets an answer only from the step the player is on.
 */
@Singleton
public final class Lamps
{
	/** The most ticks between rubbing it and being asked. */
	static final int ANSWER_TICKS = 5;

	private static final Pattern LAMP = Pattern.compile("\\blamps?\\b", Pattern.CASE_INSENSITIVE);
	private static final Pattern NAMED = Pattern.compile("\\blamps?\\b.*?\\bon (\\w+)", Pattern.CASE_INSENSITIVE);
	private static final Pattern ALWAYS = Pattern.compile("\\ball lamps go to (\\w+)", Pattern.CASE_INSENSITIVE);

	/** A lamp whose step does not carry its id, by the quest that hands it out. */
	private static final Map<Integer, String> FROM_QUEST = Map.of(ItemID.COWBOSS_REWARD_LAMP, "THE_IDES_OF_MILK");

	/** The skill and where the guide says so. */
	public static final class Advice
	{
		private final Skill skill;
		private final String why;

		private Advice(Skill skill, String why)
		{
			this.skill = skill;
			this.why = why;
		}

		public Skill getSkill() { return skill; }

		public String getWhy() { return why; }
	}

	private static final class Named
	{
		private final int at;
		private final Set<Integer> ids;
		private final Advice advice;

		private Named(int at, Set<Integer> ids, Advice advice)
		{
			this.at = at;
			this.ids = ids;
			this.advice = advice;
		}
	}

	private final Map<String, Integer> places = new HashMap<>();
	private final List<Named> named = new ArrayList<>();
	private Advice always;
	private int clicked = -1;
	private int clickedAt;
	private boolean open;
	private volatile Advice advice;

	public void setGuide(Guide guide)
	{
		places.clear();
		named.clear();
		always = null;
		clear();
		if (guide == null) { return; }
		for (String line : guide.getPreamble())
		{
			final Skill skill = skillIn(ALWAYS, line);
			if (skill != null) { always = new Advice(skill, "The guide puts all lamps on " + skill.getName()); }
		}
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				final int at = places.size();
				places.put(step.getId(), at);
				final Skill skill = skillIn(NAMED, step.getText());
				if (skill == null) { continue; }
				named.add(new Named(at, lampsOf(step),
					new Advice(skill, "The guide puts this lamp on " + skill.getName() + " (" + section.getDisplayLabel() + ")")));
			}
		}
	}

	private static Skill skillIn(Pattern pattern, String text)
	{
		final Matcher match = pattern.matcher(text == null ? "" : text);
		while (match.find())
		{
			for (Skill skill : Skill.values())
			{
				if (skill.getName().equalsIgnoreCase(match.group(1))) { return skill; }
			}
		}
		return null;
	}

	private static Set<Integer> lampsOf(Step step)
	{
		final Set<Integer> ids = new HashSet<>();
		if (step.getInventoryAction() != null) { ids.addAll(step.getInventoryAction().getHighlightIds()); }
		final List<ItemRef> gone = new ArrayList<>(step.getUsesUp());
		if (step.getDoneWhen() != null) { gone.addAll(step.getDoneWhen().getGone()); }
		if (step.getItemGoal() != null) { gone.addAll(step.getItemGoal().getGone()); }
		gone.forEach(item -> ids.addAll(item.getIds()));
		FROM_QUEST.forEach((id, quest) ->
		{
			if (quest.equals(step.getQuestPart())) { ids.add(id); }
		});
		return ids;
	}

	/** Something in the bag was clicked; the window may follow. */
	public void clicked(int itemId, int tick)
	{
		clicked = itemId;
		clickedAt = tick;
	}

	/** The window opened. Moving between screen layouts opens it again, with no click before it. */
	public void opened(Step current, int tick, IntFunction<String> nameOf)
	{
		final boolean explained = clicked >= 0 && tick - clickedAt <= ANSWER_TICKS;
		if (open && !explained) { return; }
		open = true;
		advice = explained ? of(clicked, nameOf.apply(clicked), current) : of(-1, null, current);
		clicked = -1;
	}

	public void clear()
	{
		clicked = -1;
		open = false;
		advice = null;
	}

	/** For the window that is open, or null when the guide does not say. */
	public Advice getAdvice() { return advice; }

	Advice of(int itemId, String name, Step current)
	{
		final int at = current == null ? -1 : places.getOrDefault(current.getId(), -1);
		Named found = null;
		for (Named one : named)
		{
			if (one.at == at && (itemId < 0 || one.ids.contains(itemId))) { return one.advice; }
			// The next step that uses it, or the last one that did.
			if (one.ids.contains(itemId) && (found == null || found.at < at)) { found = one; }
		}
		if (found != null) { return found.advice; }
		return name != null && LAMP.matcher(name).find() ? always : null;
	}
}
