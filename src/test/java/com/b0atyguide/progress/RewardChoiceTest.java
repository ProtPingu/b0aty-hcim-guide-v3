package com.b0atyguide.progress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

/** XP that is picked before the game calls the quest complete, on the guide as it ships. */
public class RewardChoiceTest
{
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

	private void pickedBeforeTheEnd(String quest, String reward, List<String> answers)
	{
		assertEquals(answers, step(quest).getAnswers());
		assertTrue(Tips.about(guide, step(quest)).contains(step(reward).getText()));
		assertTrue("nothing left to wait for after the quest", step(reward).isTip());
	}

	@Test
	public void touristTrapSaysAgilityWhileIrenaIsAsking()
	{
		pickedBeforeTheEnd("4f7473d6ab", "e4cb5d6ffb", Collections.singletonList("Agility."));
	}

	@Test
	public void shadowOfTheStormSaysRangedAndTheMenuItIsBehind()
	{
		pickedBeforeTheEnd("3d92fafbd3", "1c7db96d21", Arrays.asList("* Ranged *", "--- More ---"));
	}

	@Test
	public void daeroIsAskedForStrength()
	{
		assertTrue(step("3059a391b6").getAnswers().contains("Focus on increasing strength and stamina..."));
	}
}
