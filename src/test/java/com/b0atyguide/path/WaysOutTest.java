package com.b0atyguide.path;

import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.List;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class WaysOutTest
{
	private static final WorldPoint TOWER_BASEMENT = new WorldPoint(3107, 9568, 0);
	private static final WorldPoint DRAYNOR = new WorldPoint(3096, 3238, 0);

	private static Step step(String text)
	{
		return new Gson().fromJson("{\"text\":\"" + text + "\"}", Step.class);
	}

	/** As if the whole floor were open. */
	private static WaysOut.Way nearest(WorldPoint here, boolean toWilderness)
	{
		return WaysOut.choose(here, here::distanceTo2D, toWilderness);
	}

	@Test
	public void theWizardsTowerBasementIsLeftByItsLadder()
	{
		assertTrue(WaysOut.leaving(TOWER_BASEMENT, DRAYNOR));

		final WaysOut.Way way = nearest(TOWER_BASEMENT, false);

		assertEquals("Climb-up Ladder", way.getAction());
		assertEquals(2148, way.getId());
		assertEquals(new WorldPoint(3105, 3162, 0), way.getTo());
	}

	@Test
	public void theEssenceMineIsLeftByTheNearestPortal()
	{
		final WorldPoint mine = new WorldPoint(2911, 4832, 0);
		final WorldPoint corner = new WorldPoint(2930, 4850, 0);

		assertTrue(WaysOut.leaving(mine, DRAYNOR));
		assertEquals("Use Portal", nearest(mine, false).getAction());
		assertEquals(new WorldPoint(2931, 4853, 0), nearest(corner, false).getFrom());
		// Still mining there, there is nothing to leave.
		assertFalse(WaysOut.leaving(mine, corner));
	}

	@Test
	public void theForesterInDraynorIsNearerThanTheOneInPrifddinas()
	{
		final List<List<Integer>> foresters = Arrays.asList(Arrays.asList(3303, 6125, 0),
			Arrays.asList(2728, 3478, 0), Arrays.asList(3096, 3238, 0));
		final WorldPoint surface =
			WaysOut.surface(TOWER_BASEMENT, nearest(TOWER_BASEMENT, false));

		assertEquals(DRAYNOR, PathTracker.nearestOf(foresters, TOWER_BASEMENT, surface));
	}

	@Test
	public void anUpperFloorIsLeftDownwards()
	{
		final WorldPoint bank = new WorldPoint(3208, 3220, 2);

		assertTrue(WaysOut.leaving(bank, DRAYNOR));
		assertEquals("Climb-down Staircase", nearest(bank, false).getAction());
		// Another room on the same floor is a walk, not a way out.
		assertFalse(WaysOut.leaving(bank, new WorldPoint(3210, 3212, 2)));
	}

	@Test
	public void outdoorsThereIsNothingToLeave()
	{
		assertFalse(WaysOut.leaving(new WorldPoint(3105, 3162, 0), DRAYNOR));
		assertFalse(WaysOut.leaving(new WorldPoint(3270, 6080, 0), DRAYNOR));
	}

	@Test
	public void aLadderThatCannotBeReachedIsNotChosen()
	{
		final WorldPoint only = new WorldPoint(3104, 9576, 0);

		final WaysOut.Way way = WaysOut.choose(TOWER_BASEMENT,
			at -> at.equals(only) ? 30 : -1, false);

		assertEquals(only, way.getFrom());
		// Upstairs with no stairs in reach, the building next door is no answer.
		assertNull(WaysOut.choose(new WorldPoint(3208, 3220, 2), at -> -1, false));
	}

	@Test
	public void noWayOutComesUpInTheWildernessUnlessTheStepIsThere()
	{
		final WorldPoint edgevilleDungeon = new WorldPoint(3088, 9971, 0);

		assertTrue(WaysOut.wilderness(nearest(edgevilleDungeon, true).getTo()));
		final WaysOut.Way way = nearest(edgevilleDungeon, false);
		assertNotNull(way);
		assertFalse(WaysOut.wilderness(way.getTo()));
	}

	@Test
	public void everyWayOutStartsOffTheGround()
	{
		assertTrue(WaysOut.all().size() > 1000);
		for (WaysOut.Way way : WaysOut.all())
		{
			assertFalse(way.getAction(), WaysOut.outside(way.getFrom()));
		}
	}

	@Test
	public void teleportingNeedsNoLadder()
	{
		assertTrue(WaysOut.teleports(step("Teleport to Falador with Teletab")));
		assertTrue(WaysOut.teleports(step("Ardy Cloak -> CIR")));
		assertFalse(WaysOut.teleports(step("Head north to Draynor & talk to Friendly Forester")));
	}

	@Test
	public void doorsAreWalkedThroughOnTheWayOut()
	{
		final int[][] flags = new int[104][104];
		final int[][] doors = new int[104][104];
		// A wall between x=10 and x=11 the whole way up, with a door at y=20.
		for (int y = 0; y < 104; y++)
		{
			flags[10][y] = net.runelite.api.CollisionDataFlag.BLOCK_MOVEMENT_EAST;
			flags[11][y] = net.runelite.api.CollisionDataFlag.BLOCK_MOVEMENT_WEST;
		}
		doors[10][20] = net.runelite.api.CollisionDataFlag.BLOCK_MOVEMENT_EAST;

		assertEquals(-1, PathFinder.costAt(PathFinder.flood(flags, null, 5, 20), 15, 20));
		assertEquals(10, PathFinder.costAt(PathFinder.flood(flags, doors, 5, 20), 15, 20));
	}

	/** Up the west stairs of the church in Arceuus: on to the stairs into the courtyard, not back down the same. */
	@Test
	public void theWayOutIsTheOneThatLeadsThere()
	{
		final WorldPoint upstairs = new WorldPoint(1685, 3785, 1);
		final WalkMap.Distances courtyard = WalkMap.load().to(1699, 3794);
		assertTrue("the way in is over the upper floor", courtyard.from(1677, 3785) > 0);
		final WaysOut.Way way = WaysOut.choose(upstairs, upstairs::distanceTo2D,
			at -> WaysOut.outside(at) ? courtyard.from(at.getX(), at.getY()) : 0, false);
		assertEquals(1695, way.getTo().getX());
	}

	/** Beside Lord Daquarius in Taverley Dungeon: the ladder by the entrance, too far off to be loaded. */
	@Test
	public void theWayOutOfABigCaveIsByTheWalk()
	{
		final WorldPoint daquarius = new WorldPoint(2894, 9681, 0);
		final java.util.List<WaysOut.Way> ways = WaysOut.outOfCave(daquarius, false);
		final java.util.List<WorldPoint> feet = new java.util.ArrayList<>();
		ways.forEach(way -> feet.add(way.getFrom()));
		final int which = WalkMap.load().toNearest(feet).nearest(2894, 9681);
		assertTrue(which >= 0);
		assertTrue(ways.get(which).getFrom().toString(), ways.get(which).getFrom().distanceTo2D(new WorldPoint(2884, 9797, 0)) <= 3);
	}
}
