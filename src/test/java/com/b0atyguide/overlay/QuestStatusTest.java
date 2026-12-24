package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class QuestStatusTest
{
	private static final Step STEP = new Gson().fromJson("{}", Step.class);

	@Test
	public void theBoxSaysWhatIsLeft()
	{
		assertEquals("Complete the quest: Rum Deal. The guide waits here until it is done.",
			CurrentStepOverlay.questStatus(STEP, Collections.singletonList("Rum Deal"), null));
		assertEquals("Complete the quests: Rum Deal and Cabin Fever. The guide waits here until they are done.",
			CurrentStepOverlay.questStatus(STEP, Arrays.asList("Rum Deal", "Cabin Fever"), null));
		assertEquals("Part of Waterfall Quest. The guide carries on by itself where this step stops.",
			CurrentStepOverlay.questStatus(STEP, Collections.emptyList(), "Waterfall Quest"));
		assertEquals("", CurrentStepOverlay.questStatus(STEP, Collections.emptyList(), null));
	}

	@Test
	public void hansIsAskedHowLongYouHaveBeenHere() throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		assertEquals(Collections.singletonList("Can you tell me how long I've been here?"),
			guide.getDiaryTasks().get("1194:5").getDialogue());
	}
}
