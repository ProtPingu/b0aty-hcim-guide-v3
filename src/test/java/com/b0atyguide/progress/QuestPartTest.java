package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import net.runelite.api.coords.WorldPoint;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/** A step that only starts a quest is over once the quest has started. */
public class QuestPartTest
{
	private static final int PORCINE = 10582;
	private Guide guide;
	private Step noticeBoard;

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			guide = new Gson().fromJson(reader, Guide.class);
		}
		noticeBoard = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> "6c98804f8c".equals(step.getId())).findFirst().get();
	}

	private boolean done(int opened, int now)
	{
		final QuestProgress progress = new QuestProgress();
		progress.watch(guide, noticeBoard, id -> id == PORCINE ? opened : 0, id -> 0);
		return progress.hasAdvanced(guide, noticeBoard, id -> id == PORCINE ? now : 0, id -> 0);
	}

	@Test
	public void theNoticeBoardIsDoneOnceTheQuestStarts()
	{
		assertFalse(done(0, 0));
		assertTrue(done(0, 5));
	}

	@Test
	public void itIsAlsoDoneWhenTheQuestWasStartedBefore()
	{
		assertTrue("logged back in with the quest under way", done(10, 10));
	}

	@Test
	public void questHelperStopsWhereTheStepDoes()
	{
		assertFalse(QuestProgress.explicitGoalSatisfied(guide, noticeBoard, id -> 0, id -> 0, Map.of()));
		assertTrue(QuestProgress.explicitGoalSatisfied(guide, noticeBoard,
			id -> id == PORCINE ? 5 : 0, id -> 0, Map.of()));
	}

	/** Bank 4: Old Man Yarlo first, then his furniture, and only then the next step. */
	@Test
	public void yarloIsFollowedByHisFurniture()
	{
		final int status = 10570;
		final int[] pieces = {10563, 10564, 10565, 10566, 10567, 10568, 10569};
		final Step yarlo = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> "711ae4d841".equals(step.getId())).findFirst().get();
		final Map<Integer, Integer> game = new HashMap<>();
		final QuestHelperSteps.Vars vars = new QuestHelperSteps.Vars()
		{
			@Override
			public int varbit(int id) { return game.getOrDefault(id, 0); }

			@Override
			public int varplayer(int id) { return 0; }
		};
		final WorldPoint house = new WorldPoint(3241, 3395, 0);
		final QuestProgress progress = new QuestProgress();

		game.put(status, 1);
		progress.watch(guide, yarlo, vars::varbit, vars::varplayer);
		assertTrue(guide.questHelperFor(yarlo).at(1).now(house, Map.of(), vars).isNpc());

		game.put(status, 2);
		for (int left = pieces.length; left > 0; left--)
		{
			final QuestHelperSteps.Instruction now = guide.questHelperFor(yarlo).at(2).now(house, Map.of(), vars);
			assertTrue(left + " left: " + now.getText(), now.isObject() && !now.getIds().isEmpty());
			assertFalse(progress.hasAdvanced(guide, yarlo, vars::varbit, vars::varplayer));
			game.put(pieces[left - 1], 2);
		}
		assertTrue(progress.hasAdvanced(guide, yarlo, vars::varbit, vars::varplayer));
	}

	/** Back with the planks: the furniture is what to click, and he only when it is all built. */
	@Test
	public void yarloIsLeftAloneWhileHisFurnitureIsBuilt()
	{
		final int[] pieces = {10563, 10564, 10565, 10566, 10567, 10568, 10569};
		final Step yarlo = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> "20b58298e1".equals(step.getId())).findFirst().get();
		final Map<Integer, Integer> game = new HashMap<>();
		final QuestHelperSteps.Vars vars = new QuestHelperSteps.Vars()
		{
			@Override
			public int varbit(int id) { return game.getOrDefault(id, 2); }

			@Override
			public int varplayer(int id) { return 0; }
		};
		final WorldPoint house = new WorldPoint(3241, 3395, 0);
		for (int piece : pieces)
		{
			final QuestHelperSteps.Instruction now = yarlo.navigationInstruction(
				guide.questHelperFor(yarlo).at(5).now(house, Map.of(24939, 3), vars));
			assertTrue(now.getText(), now.isObject() && !now.getIds().isEmpty());
			game.put(piece, 3);
		}
		assertTrue(yarlo.navigationInstruction(
			guide.questHelperFor(yarlo).at(5).now(house, Map.of(), vars)).isNpc());
	}

	/** Bank 113: "Go back to Sir Amik" turns only on the floor of the castle, so talking to Tiffy is over. */
	@Test
	public void tiffyIsDoneOnceTheQuestSendsYouBack()
	{
		final QuestHelperSteps.Vars vars = new QuestHelperSteps.Vars()
		{
			@Override
			public int varbit(int id) { return 0; }

			@Override
			public int varplayer(int id) { return 0; }
		};
		final QuestHelperSteps.Instruction back = guide.getQuestHelpers().get("wanted").at(5);
		assertNull(back.confirmedPanel(new WorldPoint(2997, 3374, 0), Map.of(), vars));
		assertEquals(Integer.valueOf(3), back.plainPanel(new WorldPoint(2997, 3374, 0), Map.of(), vars));
		assertEquals(Integer.valueOf(3), back.plainPanel(new WorldPoint(2960, 3337, 2), Map.of(), vars));
		// What is in the bag is not as sure.
		assertNull(guide.getQuestHelpers().get("wanted").at(7).plainPanel(new WorldPoint(2997, 3374, 0), Map.of(), vars));
	}
}
