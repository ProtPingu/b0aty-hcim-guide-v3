package com.b0atyguide.progress;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

/** Clock Tower (Bank 17), played through on the bundled guide. */
public class ClockTowerTest
{
	private static final int RED = 23, BLUE = 22, BLACK = 21, WHITE = 20, POISON = 24, BUCKET = 1925, WATER = 1929, JUG = 1937;
	private static final WorldPoint GROUND = new WorldPoint(2568, 3242, 0), FIRST = new WorldPoint(2570, 3241, 1),
		TOP = new WorldPoint(2568, 3241, 2), CELLAR = new WorldPoint(2567, 9642, 0), TUNNEL = new WorldPoint(2620, 9661, 0),
		CELL = new WorldPoint(2573, 9632, 0), OUTSIDE = new WorldPoint(2572, 3236, 0);
	private static final String FITS = "The cog fits perfectly.";

	private static Guide guide;
	private QuestHelperSteps quest;
	private QuestObservations seen;
	private final Map<Integer, Integer> bag = new HashMap<>();
	private final Set<String> journal = new HashSet<>();
	private int value;
	private boolean lever;

	@Before
	public void start() throws Exception
	{
		if (guide == null) { guide = new GuideLoader(new Gson()).loadBundled(); }
		quest = guide.getQuestHelpers().get("clocktower");
		seen = new QuestObservations();
		seen.load(Collections.emptyMap());
		seen.bind("clocktower", quest);
	}

	private QuestHelperSteps.Instruction at(WorldPoint at)
	{
		final QuestHelperSteps.Vars vars = new QuestHelperSteps.Vars()
		{
			@Override public int varbit(int id) { return 0; }
			@Override public int varplayer(int id) { return value; }
			@Override public String strongest() { return "melee"; }
			@Override public boolean here(String kind, List<Integer> ids, List<List<Integer>> zone) { return lever; }
			@Override public boolean interfaceOpen(int id) { return false; }
			@Override public boolean widgetShows(QuestHelperSteps.Shown shown)
			{
				return shown.getText().stream().anyMatch(words -> journal.stream().anyMatch(line -> line.contains(words)));
			}
			@Override public boolean remembered(String key, String said, boolean kept) { return seen.remembered(key, said, kept); }
			@Override public boolean dialogSeen(QuestHelperSteps.Dialog dialog) { return seen.dialogSeen(dialog); }
			@Override public int banked(int id) { return 0; }
		};
		seen.observe(at, bag, vars);
		return quest.at(value).now(at, bag, vars);
	}

	private void says(String words, WorldPoint at)
	{
		final String said = at(at).getText();
		assertTrue("wanted '" + words + "' but got '" + said + "'", said.contains(words));
	}

	private void place(int cog, WorldPoint at)
	{
		bag.remove(cog);
		value++;
		seen.message(FITS, at);
	}

	@Test
	public void itIsAStepToDoAndEndsWithTheQuest()
	{
		for (Section section : guide.getSections())
		for (Step step : section.getSteps())
		{
			if (!"3a0df1af7e".equals(step.getId())) { continue; }
			assertFalse(step.isAdvice());
			assertTrue(step.isQuestStep());
			assertEquals(Collections.singletonList("CLOCK_TOWER"), step.getQuestFinish());
			return;
		}
		throw new AssertionError("the step is gone");
	}

	@Test
	public void theWholeQuest()
	{
		says("Talk to Brother Kojo", GROUND);
		value = 1;
		says("Climb down the ladder in the Clock Tower", GROUND);
		says("pick up the red cog", CELLAR);
		bag.put(RED, 1);
		says("Climb up out of the cellar", CELLAR);
		says("red spindle", GROUND);
		place(RED, GROUND);
		says("Take the bucket", GROUND);
		bag.put(BUCKET, 1);
		says("Fill the bucket", OUTSIDE);
		bag.remove(BUCKET);
		bag.put(WATER, 1);
		says("ladder near Brother Cedric", OUTSIDE);
		says("push the wall", TUNNEL);
		says("Pick up the blue cog", CELL);
		bag.put(BLUE, 1);
		says("Climb up out of the cell", CELL);
		says("Climb up the stairs in the Clock Tower", OUTSIDE);
		// The message for the red cog was heard on another floor.
		says("blue spindle", FIRST);
		place(BLUE, FIRST);
		says("Climb down the stairs", FIRST);
		says("black cog", CELLAR);
		bag.remove(WATER);
		bag.put(BLACK, 1);
		says("black spindle", CELLAR);
		place(BLACK, CELLAR);
		bag.put(POISON, 1);
		says("one to keep for Ratcatchers", CELLAR);
		bag.put(POISON, 2);
		says("Pull the marked lever", CELLAR);
		lever = true;
		says("food trough", CELLAR);
		bag.put(POISON, 1);
		seen.message("The rats swarm towards the poisoned food...", CELLAR);
		says("pick up the white cog", CELLAR);
		bag.put(WHITE, 1);
		says("ladder beside the white cog", CELLAR);
		says("Climb up the stairs in the Clock Tower", OUTSIDE);
		says("to the top floor", FIRST);
		says("white spindle", TOP);
		place(WHITE, TOP);
		says("Climb down the stairs", TOP);
		says("Talk to Brother Kojo", GROUND);
	}

	@Test
	public void theCogInTheBagComesFirstWhateverTheOrder()
	{
		value = 1;
		bag.put(WHITE, 1);
		says("white spindle", TOP);
		place(WHITE, TOP);
		says("for the red cog", FIRST);
	}

	@Test
	public void aJugOfWaterWillDo()
	{
		value = 1;
		bag.put(RED, 1);
		says("red spindle", GROUND);
		place(RED, GROUND);
		bag.put(JUG, 1);
		says("ladder near Brother Cedric", GROUND);
	}

	@Test
	public void startedWithoutThePluginTheJournalTells()
	{
		value = 3;
		says("Open Clock Tower in your quest list", GROUND);
		journal.add("Clock Tower");
		journal.add("<str>I have successfully placed the Red Cog on its spindle");
		journal.add("<str>I have successfully placed the Black Cog on its spindle");
		at(GROUND);
		journal.clear();
		says("for the blue cog", CELLAR);
		says("ladder near Brother Cedric", GROUND);
	}

	@Test
	public void lookedAtOnceTheJournalIsNotAskedForAgain()
	{
		value = 4;
		journal.add("Clock Tower");
		at(GROUND);
		journal.clear();
		says("for the red cog", GROUND);
	}
}
