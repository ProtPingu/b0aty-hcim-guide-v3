package com.b0atyguide.progress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import org.junit.BeforeClass;
import org.junit.Test;

/** "Walk back to Falador after you get the sword": Thurgo first, then Falador. */
public class QuestLeadTest
{
	private static final int THURGO = 4733;
	private static final int PORTRAIT = 666;
	private static final int SWORD = 667;
	private static final int ORE = 668;
	private static final int GRAIN = 1947;
	private static final int ROBE = 3267;
	private static final int GOUTWEED = 3261;

	private static Guide guide;

	@BeforeClass
	public static void load() throws Exception
	{
		guide = new GuideLoader(new Gson()).loadBundled();
	}

	private static Step step(String id)
	{
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				if (step.getId().equals(id)) { return step; }
			}
		}
		throw new AssertionError(id);
	}

	private static boolean leads(String id, int value, Map<Integer, Integer> held)
	{
		return QuestProgress.questLeads(guide, step(id), var -> value, var -> value, held);
	}

	private static Map<Integer, Integer> held(int... idsAndCounts)
	{
		final Map<Integer, Integer> held = new HashMap<>();
		for (int i = 0; i < idsAndCounts.length; i += 2) { held.put(idsAndCounts[i], idsAndCounts[i + 1]); }
		return held;
	}

	private static QuestHelperSteps.Instruction thurgo(int value, Map<Integer, Integer> held)
	{
		return guide.getQuestHelpers().get(step("83cf754325").getQuestContext()).at(value)
			.now(new WorldPoint(3001, 3146, 0), held, new QuestHelperSteps.Vars()
			{
				@Override
				public int varbit(int id) { return 0; }

				@Override
				public int varplayer(int id) { return value; }
			});
	}

	@Test
	public void thurgoIsAskedAboutThePortrait()
	{
		final QuestHelperSteps.Instruction now = thurgo(5, held(PORTRAIT, 1, ORE, 2));
		assertTrue(leads("83cf754325", 5, held(PORTRAIT, 1, ORE, 2)));
		assertTrue(now.isNpc() && now.getIds().contains(THURGO));
		assertEquals(Collections.singletonList("About that sword..."), now.getDialogue());
	}

	@Test
	public void thenForTheSword()
	{
		final QuestHelperSteps.Instruction now = thurgo(6, held(ORE, 2));
		assertTrue(leads("83cf754325", 6, held(ORE, 2)));
		assertTrue(now.isNpc() && now.getIds().contains(THURGO));
		assertEquals(Collections.singletonList("Can you make that replacement sword now?"), now.getDialogue());
	}

	@Test
	public void withTheSwordItIsFalador()
	{
		assertFalse(leads("83cf754325", 6, held(SWORD, 1)));
	}

	@Test
	public void aStageEndsItToo()
	{
		assertTrue(leads("b8b84c5ed6", 8, held()));
		assertFalse(leads("b8b84c5ed6", 9, held()));
		// The step's own quest is the barcrawl; it is Priest in Peril that is read.
		assertTrue(leads("70db9ae3de", 2, held()));
		assertFalse(leads("70db9ae3de", 3, held()));
	}

	@Test
	public void tegidComesAfterTheGrain()
	{
		assertFalse(leads("f5fba91320", 60, held(GRAIN, 9)));
		assertTrue(leads("f5fba91320", 60, held(GRAIN, 10)));
		assertFalse(leads("f5fba91320", 60, held(GRAIN, 10, ROBE, 1)));
	}

	/** Before the first goutweed the way to the crate, after it the crate for the other two. */
	@Test
	public void itOutranksTheStepsOwnThing()
	{
		final Step crate = step("9618390073");
		assertTrue(leads("9618390073", 90, held()));
		assertFalse(leads("9618390073", 90, held(GOUTWEED, 1)));
		final QuestHelperSteps.Instruction quest = thurgo(5, held(PORTRAIT, 1));
		assertSame(quest, crate.navigationInstruction(quest));
		assertNull(crate.navigationInstruction(null));
	}

	@Test
	public void aStepWithoutOneIsLedThroughout()
	{
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				if (step.getQuestContext() != null && step.getQuestLead() == null)
				{
					assertTrue(QuestProgress.questLeads(guide, step, var -> 0, var -> 0, held()));
					return;
				}
			}
		}
		throw new AssertionError("no carried quest in the guide");
	}
}
