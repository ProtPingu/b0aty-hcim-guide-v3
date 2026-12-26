package com.b0atyguide.plan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.runelite.api.Skill;
import org.junit.Before;
import org.junit.Test;

public class LampsTest
{
	private static final String LAMP = "Antique lamp";
	private static final int EASY_DIARY = 13145;
	private static final int MUDFOOT = 34751;
	private static final int IDES_OF_MILK = 33117;
	private static final int GENIE = 2528;

	private final Lamps lamps = new Lamps();
	private Guide guide;

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			guide = new Gson().fromJson(reader, Guide.class);
		}
		lamps.setGuide(guide);
	}

	private Step step(String id)
	{
		return guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(one -> id.equals(one.getId())).findFirst().get();
	}

	private Step firstOf(String bank)
	{
		return guide.getSections().stream().filter(one -> bank.equals(one.getDisplayLabel())).findFirst().get().getSteps().get(0);
	}

	private Skill on(int lamp, Step at)
	{
		return lamps.of(lamp, LAMP, at).getSkill();
	}

	/** Whatever the step says is what every lamp of that step gets while it is the current one. */
	@Test
	public void everyStepThatNamesASkillGetsIt()
	{
		final Pattern named = Pattern.compile("(?i)\\blamps?\\b.*?\\bon (prayer|farming|herblore)\\b");
		int found = 0;
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				final Matcher match = named.matcher(step.getText());
				if (!match.find()) { continue; }
				found++;
				assertTrue(step.getText(), match.group(1).equalsIgnoreCase(lamps.of(-1, null, step).getSkill().getName()));
				if (step.getInventoryAction() == null) { continue; }
				for (int id : step.getInventoryAction().getHighlightIds())
				{
					assertTrue(step.getText(), match.group(1).equalsIgnoreCase(on(id, step).getName()));
				}
			}
		}
		assertTrue("lamp steps: " + found, found >= 20);
	}

	@Test
	public void theLampThatGoesElsewhereIsKnownAwayFromItsStep()
	{
		assertEquals("early", Skill.PRAYER, on(MUDFOOT, firstOf("Bank 5")));
		assertEquals("late", Skill.PRAYER, on(MUDFOOT, firstOf("Bank 90")));
		assertEquals(Skill.PRAYER, on(IDES_OF_MILK, firstOf("Bank 81")));
		assertEquals("kept from Bank 56 to 60", Skill.FARMING, on(EASY_DIARY, step("f7c6ba292f")));
		assertEquals("the next ones", Skill.HERBLORE, on(EASY_DIARY, firstOf("Bank 118")));
		assertEquals("The guide puts this lamp on Farming (Bank 60)", lamps.of(EASY_DIARY, LAMP, step("f7c6ba292f")).getWhy());
	}

	@Test
	public void anyOtherLampFollowsTheIntro()
	{
		assertEquals(Skill.HERBLORE, lamps.of(GENIE, "Lamp", firstOf("Bank 70")).getSkill());
		assertEquals("another lamp while Farming is the step", Skill.HERBLORE, on(GENIE, step("72399c1e0a")));
		assertEquals("The guide puts all lamps on Herblore", lamps.of(99999, LAMP, null).getWhy());
	}

	@Test
	public void whatTheGuideDoesNotNameIsLeftToThePlayer()
	{
		assertNull("not a lamp", lamps.of(13513, "Book of arcane knowledge", step("72399c1e0a")));
		assertNull("nothing explains the window", lamps.of(-1, null, firstOf("Bank 70")));
	}

	@Test
	public void theClickJustBeforeExplainsTheWindow()
	{
		final Step at = firstOf("Bank 70");
		lamps.clicked(MUDFOOT, 100);
		lamps.opened(at, 101, id -> LAMP);
		assertEquals(Skill.PRAYER, lamps.getAdvice().getSkill());
		lamps.opened(at, 160, id -> LAMP);
		assertEquals("another screen layout", Skill.PRAYER, lamps.getAdvice().getSkill());
		lamps.clear();
		assertNull(lamps.getAdvice());

		lamps.clicked(MUDFOOT, 200);
		lamps.opened(at, 201 + Lamps.ANSWER_TICKS, id -> LAMP);
		assertNull("too long ago", lamps.getAdvice());
		lamps.clear();

		lamps.clicked(13513, 300);
		lamps.opened(step("72399c1e0a"), 301, id -> "Book");
		lamps.opened(step("72399c1e0a"), 340, id -> "Book");
		assertNull("a book stays a book in another layout", lamps.getAdvice());

		lamps.setGuide(null);
		lamps.clicked(MUDFOOT, 400);
		lamps.opened(null, 401, id -> LAMP);
		assertNull(lamps.getAdvice());
		lamps.setGuide(guide);
		assertNotNull(lamps.of(MUDFOOT, LAMP, null));
	}
}
