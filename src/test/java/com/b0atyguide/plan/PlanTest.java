package com.b0atyguide.plan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.b0atyguide.progress.Progress;
import com.google.gson.Gson;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.Test;

/** What to keep, what is coming, where an account belongs, and how long it takes. */
public class PlanTest
{
	private static final int ROPE = 954;
	private static final int BONES = 526;
	private static final int KNIFE = 946;

	private static String item(String name, int id, int count)
	{
		return "{\"name\":\"" + name + "\",\"ids\":[" + id + "],\"count\":" + count + "}";
	}

	private static Guide guide(String... banks) throws Exception
	{
		final StringBuilder json = new StringBuilder("{\"schemaVersion\":" + bundled().getSchemaVersion() + ",\"sections\":[");
		int step = 0;
		for (int i = 0; i < banks.length; i++)
		{
			json.append(i == 0 ? "" : ",").append("{\"id\":\"s").append(i).append("\",\"slug\":\"s").append(i).append("\",\"ordinal\":").append(i)
				.append(",\"title\":\"Bank ").append(i + 1).append("\",\"bankNumber\":").append(i + 1).append(",\"steps\":[");
			for (String one : banks[i].split("\\|"))
			{
				json.append(json.charAt(json.length() - 1) == '[' ? "" : ",").append("{\"id\":\"a").append(step++)
					.append("\",\"text\":\"x\"").append(one.isEmpty() ? "" : ",").append(one).append('}');
			}
			json.append("]}");
		}
		return new GuideLoader(new Gson()).load(new ByteArrayInputStream(json.append("]}").toString().getBytes(StandardCharsets.UTF_8)));
	}

	private static Guide bundled;

	private static Guide bundled() throws Exception
	{
		if (bundled == null) { bundled = new GuideLoader(new Gson()).loadBundled(); }
		return bundled;
	}

	private static String take(String... items) { return "\"withdraw\":true,\"items\":[" + String.join(",", items) + "]"; }

	private static String get(String... items) { return "\"acquires\":true,\"items\":[" + String.join(",", items) + "]"; }

	private static List<String> said(ItemPlan plan, int from, int banks, Map<Integer, Integer> owned, int level)
	{
		return plan.coming(from, banks, owned, skill -> level).stream()
			.map(one -> one.getPlace() + ": " + one.getText()).collect(Collectors.toList());
	}

	@Test
	public void keepsWhatIsTakenOutLater() throws Exception
	{
		final ItemPlan plan = new ItemPlan(guide(get(item("Rope", ROPE, 1)), "", take(item("Rope", ROPE, 1))));
		assertEquals("Bank 3", plan.need(ROPE, 1).getPlace());
		assertNull("nothing uses it after that", plan.need(ROPE, 3));
		assertNull(plan.need(KNIFE, 0));
	}

	@Test
	public void letsGoOfWhatTheGuideGetsAgainOrSaysToDrop() throws Exception
	{
		final ItemPlan again = new ItemPlan(guide(get(item("Rope", ROPE, 1)), "", get(item("Rope", ROPE, 1)), take(item("Rope", ROPE, 1))));
		assertNull(again.need(ROPE, 1));
		final ItemPlan drop = new ItemPlan(guide("|\"drops\":[" + item("Rope", ROPE, 1) + "]", take(item("Rope", ROPE, 1))));
		assertNull("the next thing to do with it is drop it", drop.need(ROPE, 0));
		assertNull("the step itself says to drop it", drop.need(ROPE, 1));
	}

	@Test
	public void keepsWhatIsMarkedForAQuestUntilItIsDone() throws Exception
	{
		final ItemPlan plan = new ItemPlan(guide(
			get(item("Bones", BONES, 1)) + ",\"tags\":[{\"tag\":\"Demon Slayer\",\"quest\":\"Demon Slayer\",\"constant\":\"DEMON_SLAYER\"}]",
			get(item("Bones", BONES, 1)), "\"questFinish\":[\"DEMON_SLAYER\"]", ""));
		assertEquals("Demon Slayer", plan.need(BONES, 1).getPlace());
		assertEquals("Demon Slayer", plan.need(BONES, 2).getPlace());
		assertNull(plan.need(BONES, 3));
	}

	@Test
	public void aSpareIsNotKept() throws Exception
	{
		final ItemPlan plan = new ItemPlan(guide("", take(item("Rope", ROPE, 2))));
		final ItemPlan.Need need = plan.need(ROPE, 0);
		assertTrue(need.isSpare(Collections.singletonMap(ROPE, 3), 1));
		assertFalse(need.isSpare(Collections.singletonMap(ROPE, 3), 2));
		assertEquals("2 for Bank 2", need.getText());
	}

	@Test
	public void listsWhatIsMissingOnceAndOnlyWhatShouldBeThere() throws Exception
	{
		final ItemPlan plan = new ItemPlan(guide(get(item("Rope", ROPE, 1)), "", take(item("Rope", ROPE, 2), item("Knife", KNIFE, 1)),
			take(item("Rope", ROPE, 2)), take(item("Rope", ROPE, 4))));
		// Nobody was told to get a knife, so its absence is not the player's doing.
		assertEquals(Collections.singletonList("Bank 3: 2 Rope"), said(plan, 1, 3, new HashMap<>(), 99));
		assertEquals(Collections.emptyList(), said(plan, 1, 2, Collections.singletonMap(ROPE, 2), 99));
		assertEquals("only as far as asked", Collections.emptyList(), said(plan, 1, 0, new HashMap<>(), 99));
		assertEquals("no guesses before the bank was seen", Collections.emptyList(), said(plan, 1, 3, null, 99));
	}

	@Test
	public void listsLevelsUnlessTheGuideTrainsThemFirst() throws Exception
	{
		final String level = "\"levels\":[{\"skill\":\"HERBLORE\",\"level\":30,\"boost\":true,\"quest\":\"A\"}]";
		assertEquals(Collections.singletonList("Bank 2: 30 Herblore for A. You are 24, and a boost is enough."),
			said(new ItemPlan(guide("", level)), 0, 5, null, 24));
		assertEquals(Collections.emptyList(), said(new ItemPlan(guide("", level)), 0, 5, null, 30));
		assertEquals(Collections.emptyList(), said(new ItemPlan(guide("",
			"\"completion\":{\"kind\":\"skill\",\"skill\":\"HERBLORE\",\"level\":31}|" + level)), 0, 5, null, 24));
	}

	@Test
	public void theRealGuideHasLevelsAndRiskySteps() throws Exception
	{
		int risky = 0;
		int levels = 0;
		for (Section section : bundled().getSections())
		{
			for (Step step : section.getSteps())
			{
				risky += step.isRisky() ? 1 : 0;
				levels += step.getLevels().size();
				for (Step.Level one : step.getLevels())
				{
					net.runelite.api.Skill.valueOf(one.getSkill());
					assertTrue(one.getQuest(), one.getLevel() > 1 && one.getLevel() < 100);
				}
			}
		}
		assertTrue(risky > 50);
		assertTrue(levels > 100);
	}

	/** An account that has done everything up to any bank is told that bank, or the few after it nothing can be told of. */
	@Test
	public void findsThePlaceOfAnAccountThatFollowedTheGuide() throws Exception
	{
		final List<Section> sections = bundled().getSections();
		for (int bank = 12; bank < sections.size(); bank += 9)
		{
			final Set<Step> done = new HashSet<>();
			for (Section section : sections.subList(0, bank)) { done.addAll(section.getSteps()); }
			final FindPlace.Place place = FindPlace.of(bundled(), done::contains);
			assertNotNull(place);
			assertTrue(done.containsAll(place.getBefore()));
			assertTrue(place.getSkipped().isEmpty());
			// Every step after the place it gives that the game could vouch for is not done.
			final Set<Step> after = new HashSet<>(done);
			after.removeAll(place.getBefore());
			assertTrue(after.stream().noneMatch(FindPlace::canTell));
		}
	}

	@Test
	public void oneOddQuestDoesNotMoveThePlace() throws Exception
	{
		final Set<Step> done = new HashSet<>();
		Step late = null;
		Step skipped = null;
		int bank = 0;
		for (Section section : bundled().getSections())
		{
			bank++;
			for (Step step : section.getSteps())
			{
				final boolean quest = !step.getQuestFinish().isEmpty();
				if (bank <= 60) { done.add(step); }
				if (bank == 20 || skipped == null && bank > 20 && bank < 60) { skipped = quest ? step : skipped; }
				if (bank == 150 && quest) { late = step; }
			}
		}
		final FindPlace.Place plain = FindPlace.of(bundled(), done::contains);
		done.add(late);
		done.remove(skipped);
		final FindPlace.Place odd = FindPlace.of(bundled(), done::contains);
		assertEquals(plain.getSection(), odd.getSection());
		assertEquals(Collections.singletonList(skipped), odd.getSkipped());
		assertTrue(odd.getBefore().contains(skipped));
	}

	@Test
	public void aFreshAccountHasNoPlace() throws Exception
	{
		assertNull(FindPlace.of(bundled(), step -> false));
	}

	@Test
	public void ticksAndTakesBackOnlyItsOwn()
	{
		final Progress progress = new Progress();
		progress.setComplete("a", true);
		final Set<String> added = progress.completeAll(Arrays.asList("a", "b", "c"));
		assertEquals(new HashSet<>(Arrays.asList("b", "c")), added);
		assertFalse("not the player's own tick", progress.isManual("b"));
		progress.setComplete("c", true);
		progress.takeBack(added);
		assertEquals(new HashSet<>(Arrays.asList("a", "c")), progress.completedIds());
	}

	@Test
	public void timesBanksAndGuessesOnlyAfterThree() throws Exception
	{
		final Guide guide = guide("", "", "", "", "");
		final List<Section> banks = guide.getSections();
		final Progress progress = new Progress();
		PlayTime time = new PlayTime();
		assertEquals("", time.say(guide, progress, banks.get(0))[0]);
		for (int i = 0; i < 3; i++)
		{
			assertFalse(time.say(guide, progress, banks.get(i))[0].contains("left"));
			for (int tick = 0; tick < 3000; tick++) { time.tick(banks.get(i)); }
			progress.setSectionComplete(banks.get(i), true);
		}
		time.tick(banks.get(3));
		final String saved = time.save();
		assertFalse(time.isDirty());
		time = new PlayTime();
		time.load(saved + ",broken:x,");
		assertEquals("0m in this bank, about 1h 0m left", time.say(guide, progress, banks.get(3))[0]);
	}

	@Test
	public void knowsFoodAndTeleports()
	{
		final Map<Integer, BagCheck.Look> items = new HashMap<>();
		items.put(1, new BagCheck.Look("Lobster", "Eat", null, null, null, "Drop"));
		items.put(2, new BagCheck.Look("Varrock teleport", "Break", null, null, null, "Drop"));
		items.put(3, new BagCheck.Look("Amulet of glory(4)", null, "Wear", null, "Rub", "Drop"));
		items.put(4, new BagCheck.Look("Antique lamp", "Rub", null, null, null, "Destroy"));
		assertEquals("You have no food or teleport on you.", BagCheck.of(Collections.singletonMap(4, 1), items::get).getText());
		final Map<Integer, Integer> held = new HashMap<>();
		held.put(1, 5);
		assertEquals("You have 5 food, but no teleport on you.", BagCheck.of(held, items::get).getText());
		assertTrue(BagCheck.of(held, items::get).isLacking());
		held.put(3, 1);
		assertFalse(BagCheck.of(held, items::get).isLacking());
		assertFalse(BagCheck.of(Collections.singletonMap(2, 1), items::get).getText().contains("teleport on"));
	}

	@Test
	public void knowsWhatAnOptionGetsRidOf()
	{
		assertEquals(30, Planner.losing("Drop", 30));
		assertEquals(5, Planner.losing("Sell 5", 30));
		assertEquals(0, Planner.losing("Use", 30));
		assertEquals(0, Planner.losing("Eat", 1));
		assertEquals("Rope", Planner.withoutNote("Rope (keep for Bank 57)"));
		assertEquals("Rope", Planner.withoutNote("Rope (keep 2 for Bank 57)"));
		assertEquals("Rope", Planner.withoutNote("Rope"));
	}
}
