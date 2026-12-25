package com.b0atyguide.progress;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import org.junit.Test;

/** Amy's contract is done when Amy hands one out, wherever the line is broken. */
public class SetupHeardTest
{
	@Test
	public void aContractTicksAndAChatDoesNot() throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		final Step amy = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> "208a36b884".equals(step.getId())).findFirst().get();
		final SetupProgress progress = new SetupProgress();
		progress.heard(amy, "Amy|Hey I'm Amy, how may I help you?");
		progress.heard(amy, "Amy|Pretty good, we've only opened up recently and already have 12 clients!");
		assertFalse(progress.isDone(amy, 0));
		progress.heard(amy, "Amy|Please could you go see Mariah in Hosidius for us? You can get<br>another job once you<br>have furnished her home.");
		assertTrue(progress.isDone(amy, 0));
	}
}
