package com.b0atyguide.overlay;

import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class OptionalQuestTest
{
	@Test
	public void anOptionalQuestSaysHowToSkipIt() throws Exception
	{
		for (Section section : new GuideLoader(new Gson()).loadBundled().getSections())
		for (Step step : section.getSteps())
		{
			if (!"3a0df1af7e".equals(step.getId())) { continue; }
			assertEquals("Optional quest: Clock Tower. Press Done in the sidebar to skip it.",
				CurrentStepOverlay.questStatus(step, Collections.singletonList("Clock Tower"), null));
			return;
		}
		throw new AssertionError("the step is gone");
	}
}
