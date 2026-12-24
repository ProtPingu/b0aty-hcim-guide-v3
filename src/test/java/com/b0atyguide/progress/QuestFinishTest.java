package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.Quest;
import org.junit.Test;

/** A step that finishes a quest is over when the game says the quest is. */
public class QuestFinishTest
{
	private static Step step(String json) { return new Gson().fromJson(json, Step.class); }

	private static boolean done(Step step, String... finished)
	{
		final Set<String> quests = new HashSet<>(Arrays.asList(finished));
		return QuestProgress.finishedByQuests(step, quests::contains);
	}

	@Test
	public void everyQuestNamedHasToBeComplete()
	{
		final Step step = step("{\"questFinish\":[\"RUM_DEAL\",\"CABIN_FEVER\"]}");
		assertFalse(done(step));
		assertFalse(done(step, "RUM_DEAL"));
		assertTrue(done(step, "RUM_DEAL", "CABIN_FEVER"));
	}

	@Test
	public void aStepThatAsksForMoreIsNotEndedByTheQuestAlone()
	{
		assertFalse(done(step("{\"questFinish\":[\"RUM_DEAL\"],\"questFinishManual\":true}"), "RUM_DEAL"));
		assertFalse(done(step("{\"questFinish\":[\"RUM_DEAL\"],"
			+ "\"itemGoal\":{\"have\":[{\"name\":\"Egg\",\"ids\":[1944]}]}}"), "RUM_DEAL"));
		assertFalse("not a finishing step", done(step("{}"), "RUM_DEAL"));
	}

	/** Quest progress alone, however far, never ends the guide's last step for a quest. */
	@Test
	public void progressAloneNeverFinishesAQuest() throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		int checked = 0;
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				for (String quest : step.getQuestFinish()) { Quest.valueOf(quest); }
				if (step.getQuestPart() != null) { Quest.valueOf(step.getQuestPart()); }
				if (step.getQuestFinish().isEmpty() || !QuestProgress.isEligible(guide, step)) { continue; }
				final QuestProgress progress = new QuestProgress();
				progress.watch(guide, step, id -> 0, id -> 0);
				assertFalse(step.getText(), progress.hasAdvanced(guide, step, id -> 9999, id -> 9999,
					9999, Collections.emptyMap()));
				assertFalse(step.getText(), QuestProgress.canCompleteFromQuestState(step));
				checked++;
			}
		}
		assertTrue("checked " + checked, checked > 140);
	}
}
