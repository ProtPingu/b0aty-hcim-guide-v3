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
package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/** "What would you like to make?", asked by the game and answered by the step. */
public class MakeMenuTest
{
	private static final int ARROW_SHAFT = 52;
	private static final int JAVELIN_SHAFT = 19584;
	private static final int SHORTBOW_U = 50;
	private final Map<String, Step> steps = new HashMap<>();

	@Before
	public void load() throws Exception
	{
		try (Reader reader = new InputStreamReader(
			Guide.class.getResourceAsStream("/com/b0atyguide/guide.json"), StandardCharsets.UTF_8))
		{
			new Gson().fromJson(reader, Guide.class).getSections()
				.forEach(section -> section.getSteps().forEach(step -> steps.put(step.getId(), step)));
		}
	}

	private MakeMenu.Wanted wanted(String step, Map<Integer, Integer> carried, int crafting)
	{
		return MakeMenu.wanted(steps.get(step), carried, crafting);
	}

	@Test
	public void theLogsAtTheLumberYardBecomeArrowShafts()
	{
		final MakeMenu.Wanted wanted = wanted("acc8776385", Map.of(ARROW_SHAFT, 1500), 1);
		assertTrue(wanted.has(ARROW_SHAFT));
		assertFalse(wanted.has(JAVELIN_SHAFT) || wanted.has(SHORTBOW_U));
		assertTrue("the knife and the logs", steps.get("acc8776385").getInventoryAction().getHighlightIds()
			.containsAll(Arrays.asList(946, 1511)));
	}

	@Test
	public void aMenuThatOnlyHasNamesIsReadByThem()
	{
		final MakeMenu.Wanted wanted = wanted("acc8776385", Map.of(), 1);
		assertEquals(0, wanted.only(Arrays.asList("15 arrow shafts", "Javelin shafts", "Shortbow", "Longbow", null)));
		assertEquals("two that fit is not an answer", -1, wanted.only(Arrays.asList("Arrow shaft", "15 arrow shafts")));
		assertEquals(-1, wanted.only(Arrays.asList("", "Longbow")));
	}

	@Test
	public void whatIsMadeAlreadyIsLeftOut()
	{
		// 2 yellow and 3 blue dyes.
		final MakeMenu.Wanted wanted = wanted("e995f76e2d", Map.of(1765, 2, 1767, 1), 1);
		assertFalse(wanted.has(1765));
		assertTrue(wanted.has(1767));
	}

	@Test
	public void glassIsBlownIntoTheBestForTheLevel()
	{
		final int[][] bestAt = {{1, 1919}, {32, 4525}, {33, 229}, {45, 6667}, {46, 567}, {48, 567}, {49, 4542}, {86, 4542}, {87, 10980}};
		for (int[] best : bestAt)
		{
			final MakeMenu.Wanted wanted = wanted("6c8d1e3bf9", Map.of(), best[0]);
			assertTrue("level " + best[0], wanted.has(best[1]) && wanted.has(1775));
			for (int[] other : bestAt)
			{
				assertTrue("level " + best[0], other[1] == best[1] || !wanted.has(other[1]));
			}
		}
	}

	@Test
	public void aStepThatMakesNothingMarksNothing()
	{
		assertTrue(MakeMenu.wanted(null, Map.of(), 99).isEmpty());
		assertTrue(wanted("08e4afe002", Map.of(), 99).isEmpty());
	}
}
