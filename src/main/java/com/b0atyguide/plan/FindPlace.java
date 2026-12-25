package com.b0atyguide.plan;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

/**
 * Works out how far along the guide an account is, from what the game keeps: quests, diaries, levels.
 *
 * <p>Nobody has done exactly the first so many steps. The best place is the one with the most done
 * before it and the least done after it, so one early quest does not send the player eighty banks on
 * and one skipped quest does not hold them back.
 */
public final class FindPlace
{
	/** Fewer than this and a fresh account would be told it is somewhere. */
	static final int ENOUGH = 5;
	private static final int QUEST = 3;

	/** Where an account belongs, and what it left behind on the way. */
	public static final class Place
	{
		private final Section section;
		private final List<Step> before;
		private final List<Step> skipped;
		private final int done;

		private Place(Section section, List<Step> before, List<Step> skipped, int done)
		{
			this.section = section;
			this.before = before;
			this.skipped = skipped;
			this.done = done;
		}

		public Section getSection() { return section; }

		/** Every step before it, whether done or not. */
		public List<Step> getBefore() { return Collections.unmodifiableList(before); }

		/** The ones among them the game says are not done. */
		public List<Step> getSkipped() { return Collections.unmodifiableList(skipped); }

		/** How many quests, tasks and levels say so. */
		public int getDone() { return done; }
	}

	private FindPlace() { }

	/** Whether the game keeps something that says if this step is done. */
	public static boolean canTell(Step step)
	{
		return !step.getQuestFinish().isEmpty() && !step.isQuestFinishManual()
			|| step.getCompletion() != null && !step.isAcquires() && !step.isCompletionManual();
	}

	/** @param isDone asked only of steps {@link #canTell} says yes to; null when too little is done to say */
	public static Place of(Guide guide, Predicate<Step> isDone)
	{
		final List<Step> steps = new ArrayList<>();
		final List<Section> sections = new ArrayList<>();
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				steps.add(step);
				sections.add(section);
			}
		}
		final List<Step> skippedSoFar = new ArrayList<>();
		int score = 0;
		int best = 0;
		int cut = -1;
		int doneSoFar = 0;
		int doneAtCut = 0;
		int skippedAtCut = 0;
		for (int i = 0; i < steps.size(); i++)
		{
			final Step step = steps.get(i);
			if (!canTell(step)) { continue; }
			final int weight = step.getQuestFinish().isEmpty() ? 1 : QUEST;
			if (!isDone.test(step))
			{
				score -= weight;
				skippedSoFar.add(step);
				continue;
			}
			score += weight;
			doneSoFar++;
			if (score > best)
			{
				best = score;
				cut = i;
				doneAtCut = doneSoFar;
				skippedAtCut = skippedSoFar.size();
			}
		}
		if (cut < 0 || doneAtCut < ENOUGH) { return null; }
		final List<Step> skipped = new ArrayList<>(skippedSoFar.subList(0, skippedAtCut));
		final List<Step> before = new ArrayList<>(steps.subList(0, cut + 1));
		return new Place(sections.get(Math.min(cut + 1, steps.size() - 1)), before, skipped, doneAtCut);
	}
}
