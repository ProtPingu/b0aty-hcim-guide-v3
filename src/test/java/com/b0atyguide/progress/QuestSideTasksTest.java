package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.List;
import java.util.Map;
import org.junit.Test;

/** The extra rotten apple and pigeon cages are taken while Biohazard is being done, not after it. */
public class QuestSideTasksTest
{
	private static final String BIOHAZARD = "dea73557d9";
	private static final String APPLE = "3d1d43b1f3";
	private static final String CAGES = "4b7f2becde";
	private static final int ROTTEN_APPLE = 1984;
	private static final int FULL_CAGE = 424;
	private static final int EMPTY_CAGE = 425;

	private final Section bank;
	private final Guide guide;

	public QuestSideTasksTest() throws Exception
	{
		guide = new GuideLoader(new Gson()).loadBundled();
		bank = guide.getSections().stream()
			.filter(section -> section.getSteps().stream().anyMatch(step -> APPLE.equals(step.getId())))
			.findFirst().get();
	}

	private Step step(String id)
	{
		return bank.getSteps().stream().filter(step -> id.equals(step.getId())).findFirst().get();
	}

	private static boolean done(Step task, int questValue, int apples)
	{
		return QuestSideTasks.isDone(task, questValue, Map.of(ROTTEN_APPLE, apples));
	}

	@Test
	public void bothAreShownWithBiohazardUntilTheyAreTaken()
	{
		final Step apple = step(APPLE);
		final Step cages = step(CAGES);
		assertEquals(List.of(apple, cages), QuestSideTasks.visible(step(BIOHAZARD), bank.getSteps(), 5, id -> false));
		assertEquals(List.of(cages), QuestSideTasks.visible(step(BIOHAZARD), bank.getSteps(), 5, APPLE::equals));
		assertTrue(QuestSideTasks.isWatched(apple));
		assertTrue(QuestSideTasks.isWatched(cages));
	}

	private Step anywhere(String id)
	{
		return guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> id.equals(step.getId())).findFirst().get();
	}

	/** The warlord's bones are listed a bank after the quest they are taken in; by then it is too late. */
	@Test
	public void anErrandCanBeListedInTheNextBank()
	{
		final Step village = anywhere("b6c827eb64");
		final Step bones = anywhere("27011adecc");
		assertEquals(List.of(bones), guide.errandsDuring(village));
		assertTrue(guide.errandsDuring(bones).isEmpty());
		assertTrue(guide.errandsDuring(null).isEmpty());
		assertEquals(List.of(), QuestSideTasks.visible(village, guide.errandsDuring(village), 6, id -> false));
		assertEquals(List.of(bones), QuestSideTasks.visible(village, guide.errandsDuring(village), 7, id -> false));
	}

	@Test
	public void twoQuestsInOneStepComeOneAfterTheOther()
	{
		final Step both = anywhere("2875cdccf2");
		both.followQuest(quest -> false);
		assertEquals("rumdeal", both.getQuestHelper());
		both.followQuest("RUM_DEAL"::equals);
		assertEquals("cabinfever", both.getQuestHelper());
		both.followQuest(quest -> true);
		assertEquals("stays on the last", "cabinfever", both.getQuestHelper());
	}

	@Test
	public void theAppleForTheCauldronIsNotTheExtraOne()
	{
		final Step apple = step(APPLE);
		assertFalse(done(apple, 5, 0));
		assertFalse("that one goes in the cauldron", done(apple, 5, 1));
		assertTrue(done(apple, 5, 2));
		assertFalse("the cauldron had it", done(apple, 6, 0));
		assertTrue("the cauldron is behind them", done(apple, 6, 1));
	}

	@Test
	public void theCageForTheWatchtowerIsNotOneOfTheFive()
	{
		final Step cages = step(CAGES);
		assertFalse("one of these is opened", QuestSideTasks.isDone(cages, 3, Map.of(FULL_CAGE, 5)));
		assertTrue(QuestSideTasks.isDone(cages, 3, Map.of(FULL_CAGE, 6)));
		assertFalse("an empty cage is no use", QuestSideTasks.isDone(cages, 4, Map.of(FULL_CAGE, 4, EMPTY_CAGE, 1)));
		assertTrue(QuestSideTasks.isDone(cages, 4, Map.of(FULL_CAGE, 5)));
	}

	@Test
	public void anErrandThatDoesNotSayWhatTheQuestUsesIsLeftToThePlayer()
	{
		final Step bones = new Gson().fromJson("{\"id\":\"b\",\"questSideTaskOf\":\"a\",\"itemGoal\":"
			+ "{\"have\":[{\"name\":\"Bones\",\"ids\":[526]}]}}", Step.class);
		assertFalse(QuestSideTasks.isWatched(bones));
		assertFalse(QuestSideTasks.isDone(bones, 5, Map.of(526, 9)));
	}
}
