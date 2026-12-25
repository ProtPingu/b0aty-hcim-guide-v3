package com.b0atyguide.progress;

import static org.junit.Assert.*;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.Map;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

/** A lamp the step hands out keeps it open; a ship's dock closes it. */
public class RewardWatchTest
{
	private static final Map<Integer, Integer> LAMP = Collections.singletonMap(13145, 1);
	private static final Map<Integer, Integer> NOTHING = Collections.emptyMap();

	private final RewardWatch watch = new RewardWatch();
	private final Step step = step("{'usesUp':[{'name':'Antique lamp','ids':[13145]}]}");

	private static Step step(String json)
	{
		return new Gson().fromJson(json.replace('\'', '"'), Step.class);
	}

	@Test
	public void waitsForTheLampThenForItToBeUsed()
	{
		assertTrue("claimed, lamp not handed over yet", watch.holdsBack(step, step, NOTHING, 100));
		assertFalse(watch.isOver(LAMP, 101));
		assertFalse("still in the bag", watch.isOver(LAMP, 500));
		assertTrue("used", watch.isOver(NOTHING, 501));
		assertFalse("and the look that follows ticks it", watch.holdsBack(step, step, NOTHING, 501));
		assertFalse("asked for once, not every tick", watch.isOver(NOTHING, 502));
	}

	@Test
	public void aLampUsedLongAgoIsOnlyWaitedForBriefly()
	{
		assertTrue(watch.holdsBack(step, step, NOTHING, 100));
		assertFalse(watch.isOver(NOTHING, 100 + RewardWatch.GRACE - 1));
		assertTrue(watch.isOver(NOTHING, 100 + RewardWatch.GRACE));
		assertFalse(watch.holdsBack(step, step, NOTHING, 100 + RewardWatch.GRACE));
	}

	@Test
	public void onlyTheCurrentStepWaits()
	{
		assertFalse(watch.holdsBack(step, step("{}"), LAMP, 100));
		final Step plain = step("{}");
		assertFalse(watch.holdsBack(plain, plain, LAMP, 100));
		assertFalse(watch.isWaiting());
	}

	@Test
	public void anyLandingIsAnArrival()
	{
		final Step travel = step("{'arrivesAt':[1628,3673,0],'arrivesAlso':[[1641,3673,0]]}");
		assertTrue(AutoTick.arrived(travel, new WorldPoint(1628, 3680, 0), 10));
		assertTrue(AutoTick.arrived(travel, new WorldPoint(1645, 3673, 0), 10));
		assertFalse("another floor", AutoTick.arrived(travel, new WorldPoint(1641, 3673, 1), 10));
		assertFalse(AutoTick.arrived(travel, new WorldPoint(1700, 3673, 0), 10));
		assertFalse(AutoTick.arrived(step("{}"), new WorldPoint(1641, 3673, 0), 10));
	}
}
