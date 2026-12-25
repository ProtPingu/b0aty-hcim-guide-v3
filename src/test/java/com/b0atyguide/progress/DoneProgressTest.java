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
package com.b0atyguide.progress;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class DoneProgressTest
{
	private static final Map<Integer, Integer> NOTHING = Collections.emptyMap();
	private final DoneProgress progress = new DoneProgress();
	private int quest;
	private int xp = 100;

	private void step(String rule)
	{
		progress.watch(new Gson().fromJson("{\"id\":\"x\",\"doneWhen\":" + rule + "}", Step.class));
	}

	private boolean see(WorldPoint at, boolean talking, Map<Integer, Integer> held)
	{
		return progress.observe(at, talking, false, held, NOTHING, s -> xp, v -> v.reached(quest));
	}

	/** The lever four times: Ardougne is passed once on the way, with the diary task still to come. */
	@Test
	public void theWildernessOnTheWayBackIsNotTheEndOfIt()
	{
		final WorldPoint ardougne = new WorldPoint(2562, 3311, 0);
		step("{\"at\":[[2561,3311,0,8]],\"var\":{\"kind\":\"varplayer\",\"id\":1196,\"bit\":9}}");
		quest = 1 << 8;
		assertFalse("there for the first time", see(ardougne, false, NOTHING));
		quest = 1 << 9 | 1;
		assertFalse("pulled back out", see(new WorldPoint(3154, 3924, 0), false, NOTHING));
		assertTrue("and home", see(ardougne, false, NOTHING));
	}

	@Test
	public void twoLogsLitIsWhatTheyAddedNotWhatWasThere()
	{
		step("{\"xp\":{\"skill\":\"FIREMAKING\",\"amount\":80,\"gained\":true}}");
		assertFalse(see(null, false, NOTHING));
		xp = 140;
		assertFalse("one", see(null, false, NOTHING));
		xp = 180;
		assertTrue("two", see(null, false, NOTHING));
	}

	@Test
	public void everyoneNamedHasToBeSeenTo()
	{
		step("{\"vars\":[{\"kind\":\"varplayer\",\"id\":7,\"bit\":0},{\"kind\":\"varplayer\",\"id\":7,\"bit\":2}]}");
		quest = 1;
		assertFalse(see(null, false, NOTHING));
		quest = 5;
		assertTrue(see(null, false, NOTHING));
	}

	@Test
	public void downTheStairsIsTheGroundFloorAndNotTheTop()
	{
		step("{\"at\":[[3208,3210,0,20]]}");
		assertFalse(see(new WorldPoint(3205, 3209, 2), false, NOTHING));
		assertFalse(see(new WorldPoint(3205, 3209, 1), false, NOTHING));
		assertTrue(see(new WorldPoint(3215, 3199, 0), false, NOTHING));
	}

	@Test
	public void aConversationCountsOnceItIsOver()
	{
		step("{\"talk\":[\"Sanfew\"]}");
		progress.heard("Kaqemeex|Hello.");
		for (int i = 0; i < 5; i++) { assertFalse(see(null, false, NOTHING)); }
		progress.heard("Sanfew|What can I do for you?");
		assertFalse(see(null, true, NOTHING));
		assertFalse("a gap between two pages", see(null, false, NOTHING));
		assertFalse(see(null, true, NOTHING));
		assertFalse(see(null, false, NOTHING));
		assertFalse(see(null, false, NOTHING));
		assertTrue(see(null, false, NOTHING));
	}

	@Test
	public void bothTheJugAndTheBowlHaveToBeFull()
	{
		step("{\"have\":[{\"name\":\"Jug of water\",\"ids\":[1937]},{\"name\":\"Bowl of water\",\"ids\":[1921]}]}");
		assertFalse(see(null, false, Map.of(1937, 1, 1923, 1)));
		assertTrue(see(null, false, Map.of(1937, 1, 1921, 1)));
	}

	@Test
	public void usedUpMeansItWasThereFirst()
	{
		step("{\"gone\":[{\"name\":\"Lamp\",\"ids\":[2528]}]}");
		assertFalse(see(null, false, NOTHING));
		assertFalse(see(null, false, Map.of(2528, 1)));
		assertTrue(see(null, false, NOTHING));
	}

	@Test
	public void killsQuestProgressAndANewStep()
	{
		step("{\"kill\":{\"names\":[\"Chicken\"],\"count\":2},\"var\":{\"kind\":\"varbit\",\"id\":5,\"value\":3}}");
		progress.killed("Cow");
		progress.killed("Chicken");
		assertFalse(see(null, false, NOTHING));
		progress.killed("Chicken");
		assertFalse(see(null, false, NOTHING));
		quest = 3;
		assertTrue(see(null, false, NOTHING));
		step("{\"kill\":{\"names\":[\"Chicken\"]}}");
		assertFalse("the last step's kills are not this one's", see(null, false, NOTHING));
	}
}
