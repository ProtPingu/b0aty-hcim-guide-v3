package com.b0atyguide.progress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import org.junit.Before;
import org.junit.Test;

/** The shipped steps that are several journeys in one, followed from place to place. */
public class JourneyTest
{
	private static final List<Integer> EDGEVILLE_PORTAL = List.of(40476);
	private static final List<Integer> STRONGHOLD = List.of(20790);
	private static final int FLAP = 2309;
	private static final int SLAP_HEAD = 2310;
	private Guide guide;

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			guide = new Gson().fromJson(reader, Guide.class);
		}
	}

	private QuestHelperSteps.Instruction at(String id, int x, int y, Integer... claimed)
	{
		final List<Integer> set = List.of(claimed);
		final QuestHelperSteps.Vars vars = new QuestHelperSteps.Vars()
		{
			@Override
			public int varbit(int varbit) { return set.contains(varbit) ? 1 : 0; }

			@Override
			public int varplayer(int varplayer) { return 0; }
		};
		final Step step = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(one -> id.equals(one.getId())).findFirst().get();
		final QuestHelperSteps.Instruction now =
			step.getJourney().now(new WorldPoint(x, y, 0), Collections.emptyMap(), vars);
		assertEquals("the guide's own target must not win over it", now, step.navigationInstruction(now));
		return now;
	}

	@Test
	public void soulWarsLeadsOnToThePortalAndThenTheStronghold()
	{
		final String step = "fc8df693ad";
		assertTrue(at(step, 3222, 3218).getText().contains("Soul Wars"));
		assertEquals("out on the island", EDGEVILLE_PORTAL, at(step, 2206, 2900).getIds());
		assertEquals("in the lobby", EDGEVILLE_PORTAL, at(step, 2210, 2857).getIds());
		assertEquals("in its copy", EDGEVILLE_PORTAL, at(step, 2018, 5929).getIds());
		assertEquals(List.of(2013, 5930, 0), at(step, 2018, 5929).getPoint());
		assertEquals("through the portal", STRONGHOLD, at(step, 3081, 3475).getIds());
		assertTrue(at(step, 3081, 3475).getText().startsWith("Walk"));
	}

	@Test
	public void everyStepThroughThatPortalMarksIt()
	{
		for (String step : List.of("fc8df693ad", "2e2c15b67c", "2a2c65a9f6", "c27e9a6541", "49efb2111d", "e094f34d34"))
		{
			assertEquals(step, EDGEVILLE_PORTAL, at(step, 2210, 2857).getIds());
			assertEquals(step, EDGEVILLE_PORTAL, at(step, 2018, 5929).getIds());
			assertEquals(step, List.of("Edgeville."), at(step, 2210, 2857).getDialogue());
			assertEquals(step, List.of("Edgeville."), at(step, 2018, 5929).getDialogue());
		}
	}

	@Test
	public void theStrongholdLeadsDownFloorByFloor()
	{
		final String step = "5405a57b1e";
		assertEquals("outside", STRONGHOLD, at(step, 3081, 3430).getIds());
		assertEquals("floor 1, just arrived", List.of(20656), at(step, 1859, 5243).getIds());
		assertEquals("floor 1, reward taken", List.of(20785), at(step, 1907, 5221, FLAP).getIds());
		assertEquals("back at its start", List.of(20786), at(step, 1859, 5243, FLAP).getIds());
		assertEquals("floor 2", List.of(19000), at(step, 2042, 5245, FLAP).getIds());
		assertEquals("floor 2, reward taken", List.of(19004), at(step, 2021, 5217, FLAP, SLAP_HEAD).getIds());
		assertEquals("floor 3", List.of(23709), at(step, 2123, 5252, FLAP, SLAP_HEAD).getIds());
	}

	@Test
	public void tenThousandCoinsOnFloorThreeIsAlsoDone()
	{
		final Step step = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(one -> "5405a57b1e".equals(one.getId())).findFirst().get();
		assertTrue("the reward's own flag", done(step, 1907, 5222, 0, true));
		assertTrue(done(step, 2144, 5279, 10232, false));
		assertFalse("floor 3, before its reward", done(step, 2123, 5252, 5232, false));
		assertFalse("rich, but still outside", done(step, 3081, 3430, 50000, false));
	}

	private static boolean done(Step step, int x, int y, int coins, boolean claimed)
	{
		final DoneProgress progress = new DoneProgress();
		progress.watch(step);
		return progress.observe(new WorldPoint(x, y, 0), false, false, Collections.singletonMap(995, coins),
			Collections.emptyMap(), skill -> 0, var -> claimed && var.getId() == 2311);
	}

	@Test
	public void theWayOutGoesUpFromEveryFloor()
	{
		final String step = "b2738b149e";
		assertEquals("by the reward", List.of(23703), at(step, 2144, 5279).getIds());
		assertEquals("floor 3's start", List.of(23705), at(step, 2123, 5252).getIds());
		assertEquals("floor 2", List.of(19003), at(step, 2042, 5245).getIds());
		assertEquals("floor 1", List.of(20784), at(step, 1859, 5243).getIds());
	}

	@Test
	public void theDoorsHaveTheirAnswersOnEveryFloor()
	{
		for (int[] spot : new int[][]{{1870, 5230}, {2010, 5240}, {2150, 5265}})
		{
			final List<String> answers = at("5405a57b1e", spot[0], spot[1]).getDialogue();
			assertTrue(answers.contains("Nobody."));
			assertTrue(answers.contains("The birthday of a famous person or event."));
			assertEquals(answers, at("b2738b149e", spot[0], spot[1]).getDialogue());
		}
	}

	@Test
	public void feroxEnclaveHasTheTwoOtherPortals()
	{
		assertEquals(List.of(26645), at("f3aaafeb65", 3150, 3635).getIds());
		assertEquals("inside it", List.of(26646), at("3fff52c3f6", 3327, 4752).getIds());
		assertEquals(List.of(30386), at("3fff52c3f6", 3128, 3628).getIds());
		assertEquals(List.of(30386), at("1c519868ba", 3150, 3635).getIds());
	}

	private QuestHelperSteps.Instruction buckets(int plane, int drained, java.util.Map<Integer, Integer> held)
	{
		final Step step = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(one -> "40dc307ca8".equals(one.getId())).findFirst().get();
		return step.getJourney().now(new WorldPoint(3222, 3494, plane), held, new QuestHelperSteps.Vars()
		{
			@Override
			public int varbit(int varbit) { return varbit == 2568 ? drained : 0; }

			@Override
			public int varplayer(int varplayer) { return 0; }
		});
	}

	/** Both full and nothing said what for: one of them is for the drain. */
	@Test
	public void theBucketsAreFilledPouredAndFilledAgain()
	{
		final java.util.Map<Integer, Integer> none = Collections.emptyMap();
		assertEquals("up for the buckets", List.of(11789), buckets(0, 0, none).getIds());
		assertEquals("Take both buckets.", buckets(1, 0, java.util.Map.of(1925, 1)).getText());
		assertEquals("and down", List.of(11793), buckets(1, 0, java.util.Map.of(1925, 2)).getIds());
		assertEquals("the sink", List.of(7422), buckets(0, 0, java.util.Map.of(1925, 2)).getIds());
		assertEquals("one full", List.of(17424, 17423), buckets(0, 0, java.util.Map.of(1925, 1, 1929, 1)).getIds());
		assertEquals("both full", List.of(17424, 17423), buckets(0, 0, java.util.Map.of(1929, 2)).getIds());
		assertEquals(List.of(1929), buckets(0, 0, java.util.Map.of(1929, 2)).getInventoryLabels().get("Use"));
		assertEquals("and again", List.of(7422), buckets(0, 1, java.util.Map.of(1925, 2)).getIds());
	}
}
