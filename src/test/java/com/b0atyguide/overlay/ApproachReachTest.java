package com.b0atyguide.overlay;

import com.b0atyguide.data.Target;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.Collections;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ApproachReachTest
{
	private static Target at(int x, int y)
	{
		return new Gson().fromJson("{\"points\":[[" + x + "," + y + ",0]]}", Target.class);
	}

	@Test
	public void aBasementUnderThePlayerIsWithinReach()
	{
		// Sedridor, from the ground floor of the Wizards' Tower.
		assertTrue(ApproachTracker.withinReach(at(3103, 9571).getPoints(), new WorldPoint(3104, 3162, 0), false));
	}

	@Test
	public void aDistantCaveNeedsARecordedEntrance()
	{
		// Blurite, from its trapdoor: too far off to guess, fine when recorded.
		final WorldPoint trapdoor = new WorldPoint(3008, 3150, 0);

		assertFalse(ApproachTracker.withinReach(at(3049, 9566).getPoints(), trapdoor, false));
		assertTrue(ApproachTracker.withinReach(at(3049, 9566).getPoints(), trapdoor, true));
	}

	@Test
	public void anotherCityIsStillOutOfReach()
	{
		assertFalse(ApproachTracker.withinReach(at(3103, 9571).getPoints(), new WorldPoint(2660, 3300, 0), true));
	}

	/** "Go up the ladder. Loot the lit candle": the candle's own place says which floor. */
	@Test
	public void lootUpstairsNeedsTheLadder() throws Exception
	{
		final Step step = new GuideLoader(new Gson()).loadBundled().getSections().stream()
			.flatMap(section -> section.getSteps().stream())
			.filter(one -> "81e3343b7f".equals(one.getId())).findFirst().get();
		final WorldPoint shop = new WorldPoint(3205, 3398, 0);
		assertEquals(Arrays.asList(3208, 3395, 1), ApproachTracker.nearest(step.getPlaces(), shop));
		assertTrue(ApproachTracker.withinReach(step.getPlaces(), shop, true));
		assertEquals("the shop's own ladder", Arrays.asList(3205, 3395, 0), step.getApproach().getPoint());
	}

	/** One staircase over three floors is recorded where it starts. */
	@Test
	public void theSameStairsAreFoundOnTheFloorsBetween()
	{
		final java.util.List<Integer> roof = Arrays.asList(3202, 3497, 2);
		final java.util.List<Integer> prysin = Arrays.asList(3203, 3472, 0);
		assertEquals(2, ApproachTracker.floorOf(roof, new WorldPoint(3202, 3473, 2), prysin));
		assertEquals(1, ApproachTracker.floorOf(roof, new WorldPoint(3203, 3496, 1), prysin));
		assertEquals("above it is another way down", 2,
			ApproachTracker.floorOf(roof, new WorldPoint(3222, 3471, 3), prysin));
		assertEquals("a cellar is not a floor between", 0, ApproachTracker.floorOf(
			Arrays.asList(3008, 3150, 0), new WorldPoint(3010, 9550, 0), Arrays.asList(3049, 9566, 0)));
	}

	@Test
	public void oneOnThisFloorComesFirst()
	{
		final WorldPoint here = new WorldPoint(3205, 3398, 0);
		assertEquals(Arrays.asList(3206, 3398, 0), ApproachTracker.nearest(
			Arrays.asList(Arrays.asList(3206, 3398, 1), Arrays.asList(3206, 3398, 0)), here));
		assertNull(ApproachTracker.nearest(Collections.emptyList(), here));
	}
}
