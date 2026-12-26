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
import com.google.common.collect.ImmutableMap;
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

	/** "If below 41 Woodcutting, also get an Adamant Axe". */
	@Test
	public void theAdamantAxeIsOnlyForWhoeverCannotUseTheRuneOne()
	{
		step("{\"have\":[{\"name\":\"Mithril axe\",\"ids\":[1355]},{\"name\":\"Rune axe\",\"ids\":[1359]}],"
			+ "\"haveUntil\":{\"xp\":{\"skill\":\"WOODCUTTING\",\"amount\":41171},\"have\":[{\"name\":\"Adamant axe\",\"ids\":[1357]}]}}");
		final Map<Integer, Integer> two = ImmutableMap.of(1355, 1, 1359, 1);
		xp = 41170;
		assertFalse("level 40, no Adamant axe", see(null, false, two));
		assertTrue("level 40, all three", see(null, false, ImmutableMap.of(1355, 1, 1359, 1, 1357, 1)));
		xp = 41171;
		assertTrue("level 41, two are enough", see(null, false, two));
		assertFalse("but not one", see(null, false, ImmutableMap.of(1355, 1)));
	}

	/** "Take the carpet": there, or the quest already past it. Either will do, and neither alone is needed. */
	@Test
	public void anyOneOfTheWaysWillDo()
	{
		step("{\"either\":[{\"at\":[[3350,3001,0,10]]},{\"var\":{\"kind\":\"varbit\",\"id\":334,\"value\":2}}]}");
		assertFalse("neither", see(new WorldPoint(3311, 3109, 0), false, NOTHING));
		assertTrue("there", see(new WorldPoint(3349, 3003, 0), false, NOTHING));
		step("{\"either\":[{\"at\":[[3350,3001,0,10]]},{\"var\":{\"kind\":\"varbit\",\"id\":334,\"value\":2}}]}");
		quest = 2;
		assertTrue("past it", see(new WorldPoint(3311, 3109, 0), false, NOTHING));
	}

	/** Made all the herblore there is to make, or reached the level first. */
	@Test
	public void theLevelOrNothingLeftToUse()
	{
		final String rule = "{\"either\":[{\"xp\":{\"skill\":\"HERBLORE\",\"amount\":737627}},"
			+ "{\"noneLeft\":[{\"name\":\"Herbs\",\"ids\":[249]}]}]}";
		step(rule);
		around.banked = ImmutableMap.of(249, 5);
		assertFalse("herbs in the bank", look(null));
		xp = 737627;
		assertTrue("the level", look(null));
		xp = 100;
		step(rule);
		assertFalse("herbs in the bank still", look(null));
		around.banked = NOTHING;
		assertTrue("none left", look(null));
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

	/** The bag, the bank and the rest, as the plugin would report them. */
	private static class Seen extends DoneProgress.Around
	{
		private Map<Integer, Integer> banked;
		private Map<Integer, Integer> bag = NOTHING;
		private int free = 28;
		private boolean shop;
		private boolean bank;
		private int boost;

		@Override
		public Map<Integer, Integer> banked() { return banked; }

		@Override
		public Map<Integer, Integer> bag() { return bag; }

		@Override
		public int freeSlots() { return free; }

		@Override
		public boolean shopping() { return shop; }
		public boolean banking() { return bank; }

		@Override
		public int boosted(String skill) { return boost; }
	}

	private final Seen around = new Seen();

	private boolean look(WorldPoint at)
	{
		return progress.observe(at, false, false, around.bag, NOTHING, s -> xp, v -> v.reached(quest), around);
	}

	@Test
	public void theBankSevenShoppingTicksWithTheBankCounted()
	{
		step("{\"owned\":[{\"name\":\"Steel pickaxe\",\"ids\":[1269]},{\"name\":\"Jug of wine\",\"ids\":[1993],\"count\":150},"
			+ "{\"name\":\"Wizard's mind bomb\",\"ids\":[1907],\"count\":20},{\"name\":\"Stew\",\"ids\":[2003],\"count\":20}]}");
		around.bag = ImmutableMap.of(1269, 1, 1993, 27);
		assertFalse("the bank not seen yet", look(null));
		around.banked = ImmutableMap.of(1269, 1, 1993, 122, 1907, 20, 2003, 20);
		around.bag = ImmutableMap.of(1993, 27);
		assertFalse("one wine short", look(null));
		around.bag = ImmutableMap.of(1993, 28);
		assertTrue("122 banked and 28 carried", look(null));
	}

	@Test
	public void enoughInTheHandNeedsNoBank()
	{
		step("{\"owned\":[{\"name\":\"Lockpick\",\"ids\":[1523],\"count\":25}]}");
		around.bag = ImmutableMap.of(1523, 25);
		assertTrue(look(null));
	}

	@Test
	public void allOfItGoneMeansOutOfTheBankToo()
	{
		step("{\"noneLeft\":[{\"name\":\"Gold ore\",\"ids\":[444]}]}");
		assertFalse("nobody has looked", look(null));
		around.banked = ImmutableMap.of(444, 3);
		assertFalse(look(null));
		around.banked = NOTHING;
		assertTrue(look(null));
	}

	@Test
	public void onlyWhatIsToBeKeptIsLeft()
	{
		step("{\"only\":[{\"name\":\"Coins\",\"ids\":[995]},{\"name\":\"Onion\",\"ids\":[1957]}]}");
		assertFalse("before the bag has been read", look(null));
		around.bag = ImmutableMap.of(995, 10, 1957, 1, 314, 5);
		assertFalse(look(null));
		around.bag = ImmutableMap.of(995, 10);
		assertTrue(look(null));
	}

	@Test
	public void aClickCountsOnceThePlayerStandsBesideIt()
	{
		final WorldPoint bell = new WorldPoint(3200, 3200, 0);
		final WorldPoint far = new WorldPoint(3215, 3200, 0);
		final WorldPoint beside = new WorldPoint(3201, 3200, 0);
		step("{\"did\":{\"option\":[\"Ring\"],\"on\":[\"Bell\"]}}");
		progress.clicked("Examine", "Bell", bell);
		for (int i = 0; i < 5; i++) { assertFalse(look(beside)); }
		progress.clicked("Ring", "Bell", bell);
		assertFalse(look(new WorldPoint(3205, 3200, 0)));
		assertFalse(look(beside));
		assertFalse(look(beside));
		assertTrue(look(beside));

		step("{\"did\":{\"option\":[\"Ring\"],\"on\":[\"Bell\"]}}");
		progress.clicked("Ring", "Bell", bell);
		progress.clicked("Walk here", "", null);
		for (int i = 0; i < 5; i++) { assertFalse("changed their mind", look(beside)); }
		progress.clicked("Ring", "Bell", bell);
		for (int i = 0; i < 5; i++) { assertFalse("never got there", look(far)); }
	}

	@Test
	public void anItemUsedOnSomethingIsKnownByWhatItWasUsedOn()
	{
		step("{\"did\":{\"option\":[\"Use\"],\"on\":[\"Tiles\"]}}");
		progress.clicked("Use", "Lockpick", null);
		assertFalse(look(null));
		progress.clicked("Use", "Lockpick -> Tiles (level-4)", null);
		assertTrue(look(null));
	}

	@Test
	public void threeBonesAreThreeDrops()
	{
		step("{\"did\":{\"option\":[\"Drop\"],\"on\":[\"Bones\"],\"count\":3}}");
		progress.clicked("Drop", "Bones", null);
		progress.clicked("Drop", "Bones", null);
		assertFalse(look(null));
		progress.clicked("Drop", "Bones", null);
		assertTrue(look(null));
	}

	@Test
	public void leavingNeedsHavingBeen()
	{
		step("{\"left\":[[3166,2909,0,45]]}");
		assertFalse(look(new WorldPoint(3300, 3120, 0)));
		assertFalse(look(new WorldPoint(3166, 2900, 0)));
		assertTrue(look(new WorldPoint(3300, 3120, 0)));
	}

	@Test
	public void aFullBagAClosedShopAndABoost()
	{
		step("{\"full\":true,\"shut\":true,\"boost\":{\"skill\":\"CRAFTING\",\"by\":5}}");
		around.free = 1;
		around.boost = 5;
		assertFalse(look(null));
		around.free = 0;
		around.shop = true;
		assertFalse(look(null));
		around.shop = false;
		assertTrue(look(null));
	}

	@Test
	public void bankAnywhereIsOverOnceTheBankIsOpen()
	{
		step("{\"bank\":true}");
		assertFalse(look(null));
		around.bank = true;
		assertTrue(look(null));
	}

	@Test
	public void whatCountsDownHasToStayBelow()
	{
		step("{\"var\":{\"kind\":\"varplayer\",\"id\":394,\"value\":0,\"below\":1}}");
		quest = 12;
		assertFalse(look(null));
		quest = 0;
		assertTrue(look(null));
	}
}
