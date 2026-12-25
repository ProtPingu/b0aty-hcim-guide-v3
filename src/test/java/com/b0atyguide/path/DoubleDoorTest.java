package com.b0atyguide.path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.awt.Point;
import java.util.List;
import net.runelite.api.CollisionDataFlag;
import org.junit.Test;

/** Doors in a row, two walls wide, as the Stronghold of Security has them. */
public class DoubleDoorTest
{
	private static final int SIZE = PathFinder.SCENE;

	@Test
	public void theOtherHalfIsAlongTheWall()
	{
		final Point at = new Point(10, 10);
		assertEquals("faces west", List.of(new Point(10, 9), new Point(10, 11)), PathTracker.besideDoor(at, 1));
		assertEquals("faces north", List.of(new Point(9, 10), new Point(11, 10)), PathTracker.besideDoor(at, 2));
		assertEquals("at the scene's edge", List.of(new Point(0, 1)), PathTracker.besideDoor(new Point(0, 0), 4));
	}

	/** A corridor with a pair of double doors: each is the next door in turn, then none is. */
	@Test
	public void eachDoorOfAPairIsNamedInTurn()
	{
		final int[][] flags = new int[SIZE][SIZE];
		final int[][] doors = new int[SIZE][SIZE];
		for (int[] column : flags) { java.util.Arrays.fill(column, CollisionDataFlag.BLOCK_MOVEMENT_FULL); }
		for (int y = 10; y <= 30; y++) { flags[20][y] = 0; flags[21][y] = 0; }
		for (int y : new int[]{15, 18})
		{
			for (int x : new int[]{20, 21})
			{
				flags[x][y] |= CollisionDataFlag.BLOCK_MOVEMENT_NORTH;
				flags[x][y + 1] |= CollisionDataFlag.BLOCK_MOVEMENT_SOUTH;
				doors[x][y] = CollisionDataFlag.BLOCK_MOVEMENT_NORTH;
			}
		}
		final PathTarget chest = PathTarget.object(20, 30, 20, 30);
		assertEquals(15, PathFinder.routeTo(flags, doors, doors, null, 20, 10, chest).getEntrance().y);
		assertEquals(18, PathFinder.routeTo(flags, doors, doors, null, 20, 16, chest).getEntrance().y);
		assertNull(PathFinder.routeTo(flags, doors, doors, null, 20, 19, chest).getEntrance());
	}

	/** The chest in Al Kharid palace's kitchen opens, and is still no way in. */
	@Test
	public void aChestIsNoDoor()
	{
		for (String name : new String[]{"Closed chest", "Chest", "Drawers", "Wardrobe", "Cupboard"})
		{
			assertTrue(name, PathTracker.isStorage(name));
		}
		for (String name : new String[]{"Large door", "Gate", "Door", "Web", "Chest room door", null})
		{
			assertFalse(String.valueOf(name), PathTracker.isStorage(name));
		}
	}

	/** Upstairs in the Grand Tree: nothing between this building and the next but air. */
	@Test
	public void thereIsNoWalkingOnAir()
	{
		final int[][] flags = new int[3][3];
		final net.runelite.api.Tile[][] tiles = new net.runelite.api.Tile[3][3];
		tiles[1][1] = (net.runelite.api.Tile) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(),
			new Class<?>[]{net.runelite.api.Tile.class}, (self, method, args) -> null);
		final int[][] solid = PathTracker.withoutAir(flags, tiles);
		assertEquals(0, solid[1][1]);
		assertTrue((solid[0][1] & CollisionDataFlag.BLOCK_MOVEMENT_FULL) != 0);
		assertEquals("the game's own flags stay as they are", 0, flags[0][1]);
	}

	/** The elves' tripwires lie across open ground: the first one on the line, but not the one just stepped over. */
	@Test
	public void aWireOnTheLineIsTheNextThing()
	{
		final java.util.List<Point> line = java.util.Arrays.asList(new Point(5, 5), new Point(4, 5), new Point(3, 5), new Point(2, 5));
		assertEquals(new Point(3, 5), PathTracker.firstOn(line, at -> at.x <= 3));
		assertEquals(null, PathTracker.firstOn(line, at -> at.x == 5));
		assertEquals(null, PathTracker.firstOn(java.util.Collections.emptyList(), at -> true));
	}
}
