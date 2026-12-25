package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/** A step that only starts a quest is over once the quest has started. */
public class QuestPartTest
{
	private static final int PORCINE = 10582;
	private Guide guide;
	private Step noticeBoard;

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			guide = new Gson().fromJson(reader, Guide.class);
		}
		noticeBoard = guide.getSections().stream().flatMap(section -> section.getSteps().stream())
			.filter(step -> "6c98804f8c".equals(step.getId())).findFirst().get();
	}

	private boolean done(int opened, int now)
	{
		final QuestProgress progress = new QuestProgress();
		progress.watch(guide, noticeBoard, id -> id == PORCINE ? opened : 0, id -> 0);
		return progress.hasAdvanced(guide, noticeBoard, id -> id == PORCINE ? now : 0, id -> 0);
	}

	@Test
	public void theNoticeBoardIsDoneOnceTheQuestStarts()
	{
		assertFalse(done(0, 0));
		assertTrue(done(0, 5));
	}

	@Test
	public void itIsAlsoDoneWhenTheQuestWasStartedBefore()
	{
		assertTrue("logged back in with the quest under way", done(10, 10));
	}

	@Test
	public void questHelperStopsWhereTheStepDoes()
	{
		assertFalse(QuestProgress.explicitGoalSatisfied(guide, noticeBoard, id -> 0, id -> 0, Map.of()));
		assertTrue(QuestProgress.explicitGoalSatisfied(guide, noticeBoard,
			id -> id == PORCINE ? 5 : 0, id -> 0, Map.of()));
	}
}
