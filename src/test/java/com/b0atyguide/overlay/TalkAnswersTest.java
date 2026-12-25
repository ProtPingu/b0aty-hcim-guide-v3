package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** "Talk to ..." steps whose person asks something: the menus are from the wiki transcripts. */
public class TalkAnswersTest
{
	private static final List<String> OSMAN = Arrays.asList("Select an Option",
		"Do you know why they've taken the Prince?", "Where abouts in Draynor is Leela?",
		"No. I think I know everything I need to.");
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

	private Step step(String id)
	{
		return guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(one -> id.equals(one.getId())).findFirst().get();
	}

	private static String picked(List<String> menu, List<String> answers)
	{
		return PersonAnswers.only(menu, new HashSet<>(answers));
	}

	@Test
	public void osmanAtBank12()
	{
		assertEquals(OSMAN.get(3), picked(OSMAN, step("45ca4136f7").getAnswers()));
		assertEquals("I'll get going.", picked(Arrays.asList("Select an Option",
			"Do you know why they've taken the Prince?", "Where abouts in Draynor is Leela?", "I'll get going."),
			step("45ca4136f7").getAnswers()));
	}

	@Test
	public void osmanWhileOnTheQuest()
	{
		assertEquals(OSMAN.get(3), picked(OSMAN, guide.getQuestHelpers().get("princealirescue").at(10).getDialogue()));
	}

	@Test
	public void everyMendedStepHasItsAnswer()
	{
		for (String id : Arrays.asList("f46e24b9c3", "e3eead8e86", "aaa3cbda2a", "aec9ac1774", "1db812fffe", "29625e03a2",
			"febea15e01", "c2657570f4", "ea7b3db486", "2288d02b9b", "5a531ffc59", "77f1b0c817", "31b65edb5d", "02783d4a46",
			"e2d114c240", "551e628138", "5a4c17e374", "ec62128b60", "170a284a67"))
		{
			assertFalse(id, step(id).getAnswers().isEmpty());
		}
		assertEquals("One Asgarnian Ale, please.", picked(Arrays.asList("One Asgarnian Ale, please.",
			"I'll try the Mind Bomb.", "Can I have a Dwarven Stout?"), step("c2657570f4").getAnswers()));
	}
}
