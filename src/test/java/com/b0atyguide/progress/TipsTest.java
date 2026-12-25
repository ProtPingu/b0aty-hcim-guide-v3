package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/** Lines with nothing to do tick themselves and are read with the step they are about. */
public class TipsTest
{
	private final Guide guide = new Gson().fromJson(("{'sections':[{'id':'s','steps':["
		+ "{'id':'a','text':'Kill it'},{'id':'b','text':'Max hit 8','tip':'above'},"
		+ "{'id':'c','text':'Goes without saying','tip':'hidden'},{'id':'d','text':'Mind the bridge','tip':'both'}]},"
		+ "{'id':'t','steps':[{'id':'e','text':'Bring food','tip':'below'},{'id':'f','text':'Cross'},"
		+ "{'id':'g','text':'Bank'}]}]}").replace('\'', '"'), Guide.class);

	private Step step(String id)
	{
		return guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> id.equals(step.getId())).findFirst().get();
	}

	@Test
	public void eachIsShownWithTheStepItIsAbout()
	{
		assertEquals(List.of("Max hit 8", "Mind the bridge"), Tips.about(guide, step("a")));
		assertEquals(List.of("Mind the bridge", "Bring food"), Tips.about(guide, step("f")));
		assertTrue(Tips.about(guide, step("g")).isEmpty());
		assertTrue(Tips.about(guide, null).isEmpty());
	}

	@Test
	public void theyTickOnlyOnceTheGuideHasComeToThem()
	{
		final Progress progress = new Progress(Collections.emptySet(), Collections.emptySet());
		assertFalse(Tips.tick(progress, guide));
		progress.setComplete("a", true);
		assertTrue(Tips.tick(progress, guide));
		assertEquals("f", progress.firstIncompleteStep(guide).getId());
		assertFalse("the steps are the player's", Tips.tick(progress, guide));
	}
}
