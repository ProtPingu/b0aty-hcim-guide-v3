package com.b0atyguide.path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.Point;
import java.util.List;
import net.runelite.api.CollisionDataFlag;
import org.junit.Test;

/** Lines towards somewhere that is not loaded yet. */
public class WayOutOfSceneTest
{
	private static final List<int[]> NONE = List.of();
	private static final int SIZE = PathFinder.SCENE;
	private static final int SHUT = CollisionDataFlag.BLOCK_MOVEMENT_FULL;

	/** A scene as the game loads it, with its outer tiles blocked. */
	private static int[][] scene()
	{
		final int[][] flags = new int[SIZE][SIZE];
		for (int x = 0; x < SIZE; x++)
		{
			for (int y = 0; y < SIZE; y++) { if (PathFinder.beyond(x, y)) { flags[x][y] = SHUT; } }
		}
		return flags;
	}

	/** A fence from top to bottom at x = 60, one square thick on both sides of the edge. */
	private static void fence(int[][] flags)
	{
		for (int y = 0; y < SIZE; y++)
		{
			flags[60][y] |= CollisionDataFlag.BLOCK_MOVEMENT_EAST;
			flags[61][y] |= CollisionDataFlag.BLOCK_MOVEMENT_WEST;
		}
	}

	private static PathFinder.Remaining to(int x, int y)
	{
		return (atX, atY) -> Math.max(Math.abs(x - atX), Math.abs(y - atY));
	}

	/** Lumbridge to the palace in Al Kharid: the line ended at the fence, beside the toll gate. */
	@Test
	public void theLineGoesToTheGateAndNotTheFence()
	{
		final int[][] flags = scene();
		fence(flags);
		final int[][] doors = new int[SIZE][SIZE];
		doors[60][70] = CollisionDataFlag.BLOCK_MOVEMENT_EAST;
		final PathFinder.Route route = PathFinder.routeBeyond(flags, doors, null, NONE, 40, 50, to(110, 20));
		assertEquals(new Point(60, 70), route.getEntrance());
		final List<Point> path = route.getPath();
		assertEquals(new Point(60, 70), path.get(path.size() - 1));
	}

	/** A building where the straight line leaves the scene: go round it. */
	@Test
	public void aBuildingAtTheEdgeIsGoneRound()
	{
		final int[][] flags = scene();
		for (int x = 80; x < SIZE; x++) { for (int y = 40; y <= 60; y++) { flags[x][y] = SHUT; } }
		final PathFinder.Route route = PathFinder.routeBeyond(flags, null, null, NONE, 40, 50, to(150, 50));
		assertNull(route.getEntrance());
		final Point end = route.getPath().get(route.getPath().size() - 1);
		assertTrue(end.toString(), end.x >= PathFinder.LAST_OPEN - 2 && (end.y < 40 || end.y > 60));
	}

	/** The map has a gate where the game has only fence: no turning back for the long way round. */
	@Test
	public void whereTheWayIsShutTheLineStopsThere()
	{
		final int[][] flags = scene();
		fence(flags);
		final PathFinder.Route route = PathFinder.choose(flags, null, null, null, NONE, 40, 50, null, (x, y) -> x > 60
			? Math.max(Math.abs(150 - x), Math.abs(50 - y)) : Math.max(60 - x, Math.abs(70 - y)) + 90);
		assertEquals(new Point(60, 70), route.getPath().get(route.getPath().size() - 1));
	}

	/** A broken bridge is jumped: the line goes to it and says so. */
	@Test
	public void theLineStopsAtSomethingToJump()
	{
		final int[][] flags = scene();
		fence(flags);
		final PathFinder.Route route = PathFinder.routeBeyond(flags, null, null, List.of(new int[]{60, 30, 62, 30}),
			40, 50, to(150, 50));
		assertEquals(PathFinder.ACROSS, route.getDecision());
		assertEquals(new Point(60, 30), route.getEntrance());
		assertEquals(new Point(60, 30), route.getPath().get(route.getPath().size() - 1));
	}

	/** Brimhaven from Ardougne: to the captain, not to the nearest bit of shore. */
	@Test
	public void theLineStopsAtTheBoat()
	{
		final int[][] flags = scene();
		for (int x = 70; x < SIZE; x++) { for (int y = 0; y < SIZE; y++) { flags[x][y] = SHUT; } }
		final PathFinder.Route route = PathFinder.routeBeyond(flags, null, null, List.of(new int[]{69, 90, 160, 50}),
			40, 50, (x, y) -> Math.max(Math.abs(69 - x), Math.abs(90 - y)) + 5);
		assertEquals(PathFinder.ACROSS, route.getDecision());
		assertEquals(new Point(69, 90), route.getPath().get(route.getPath().size() - 1));
	}

	/** Varrock's east side: the map has a gap in the fence, the game only a gate further back. */
	@Test
	public void anEdgeWhoseWayOnComesBackIsNoWayOut()
	{
		final int[][] flags = scene();
		fence(flags);
		final int[][] doors = new int[SIZE][SIZE];
		doors[60][10] = CollisionDataFlag.BLOCK_MOVEMENT_EAST;
		// Everything this side of the fence goes through a gap at 60, 80 that is not there.
		final PathFinder.Remaining gap = (x, y) -> x > 60 ? Math.max(Math.abs(150 - x), Math.abs(80 - y))
			: Math.max(60 - x, Math.abs(80 - y)) + 90;
		final PathFinder.Route route = PathFinder.routeBeyond(flags, doors, null, NONE, 58, 60, gap);
		assertEquals(new Point(60, 10), route.getEntrance());
	}
}
