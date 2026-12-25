package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Completion;
import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;

/** The two passes the plugin makes, over the shipped guide. */
public class AutoTickTest
{
	private static final String DRAYNOR = "0f6d8ccd8b";
	private final Progress progress = new Progress(Collections.emptySet(), Collections.emptySet());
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

	private boolean draynorTicks(int varp, int level)
	{
		for (String kind : new String[]{Completion.KIND_SKILL, Completion.KIND_DIARY})
		{
			AutoTick.completions(guide, progress, id -> id == 1194 ? varp : 0, name -> "AGILITY".equals(name) ? level : 1, kind);
		}
		return progress.isComplete(DRAYNOR);
	}

	@Test
	public void draynorNeedsTheLevelAndTheLap()
	{
		assertFalse("the lap alone", draynorTicks(1 << 1, 4));
		assertFalse("the level alone", draynorTicks(0, 5));
		assertTrue(draynorTicks(1 << 1, 5));
	}

	@Test
	public void everyCompletionIsLookedAtByOneOfThem()
	{
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				final Completion completion = step.getCompletion();
				assertTrue(step.getText(), completion == null || completion.hasKind(Completion.KIND_SKILL)
					|| completion.hasKind(Completion.KIND_DIARY));
			}
		}
	}
}
