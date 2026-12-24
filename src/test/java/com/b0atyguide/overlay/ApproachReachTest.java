package com.b0atyguide.overlay;

import com.b0atyguide.data.Target;
import com.google.gson.Gson;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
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
		assertTrue(ApproachTracker.withinReach(at(3103, 9571), new WorldPoint(3104, 3162, 0), false));
	}

	@Test
	public void aDistantCaveNeedsARecordedEntrance()
	{
		// Blurite, from its trapdoor: too far off to guess, fine when recorded.
		final WorldPoint trapdoor = new WorldPoint(3008, 3150, 0);

		assertFalse(ApproachTracker.withinReach(at(3049, 9566), trapdoor, false));
		assertTrue(ApproachTracker.withinReach(at(3049, 9566), trapdoor, true));
	}

	@Test
	public void anotherCityIsStillOutOfReach()
	{
		assertFalse(ApproachTracker.withinReach(at(3103, 9571), new WorldPoint(2660, 3300, 0), true));
	}
}
