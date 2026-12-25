/*
 * Copyright (c) 2026, Previn <https://github.com/previns>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.b0atyguide.data;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import org.junit.Before;
import org.junit.Test;

public class QuizTest
{
	private static final WorldPoint BASEMENT = new WorldPoint(1759, 4957, 0);
	private final Map<Integer, Integer> varbits = new HashMap<>();
	private Step step;

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			step = new Gson().fromJson(reader, Guide.class).getSections().stream()
				.flatMap(section -> section.getSteps().stream())
				.filter(one -> "b721b17da2".equals(one.getId())).findFirst().get();
		}
	}

	private QuestHelperSteps.Instruction at(WorldPoint place)
	{
		return step.getJourney().now(place, Collections.emptyMap(), new QuestHelperSteps.Vars()
		{
			@Override
			public int varbit(int id) { return varbits.getOrDefault(id, 0); }

			@Override
			public int varplayer(int id) { return 0; }
		});
	}

	@Test
	public void theAnswerIsFoundWhateverTheOrderAndTheMarkup()
	{
		assertEquals(1, Quiz.right(step.getQuiz(), "How many eyes<br>does a lizard have?", List.of("Six.", "Three.", "Two.")));
		assertEquals("the question worded another way", 0,
			Quiz.right(step.getQuiz(), "What is the number of eyes?", List.of("<col=0>Three</col>", "Two", "Six")));
		assertEquals("something else entirely", -1, Quiz.right(step.getQuiz(), "Who?", List.of("Me", "You", "Us")));
	}

	@Test
	public void ledDownThenRoundAllFourteenAndBackToOrlando()
	{
		assertEquals(List.of(24428), at(new WorldPoint(3257, 3448, 0)).getIds());
		assertEquals("not back up the stairs", List.of(6001), at(BASEMENT).getIds());
		assertEquals(List.of("Sure thing."), at(BASEMENT).getDialogue());
		varbits.put(3671, 1);
		for (int left = 14; left > 0; left--)
		{
			final QuestHelperSteps.Instruction now = at(BASEMENT);
			assertEquals("object", now.getKind());
			final int before = varbits.size();
			for (int display = 3672; display <= 3685; display++)
			{
				if (varbits.containsKey(display)) { continue; }
				varbits.put(display, 2);
				assertEquals("two answers are not enough", now, at(BASEMENT));
				varbits.put(display, 3);
				if (at(BASEMENT) != now) { break; }
				varbits.remove(display);
			}
			assertEquals(before + 1, varbits.size());
		}
		assertEquals("Talk to Orlando Smith again for your reward.", at(BASEMENT).getText());
	}
}
