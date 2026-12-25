package com.b0atyguide.path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

/** The ground beyond the loaded scene. */
public class WalkMapTest
{
	private static WalkMap world;

	@BeforeClass
	public static void read() { world = WalkMap.load(); }

	private static void walk(String what, int steps, int atLeast, int atMost)
	{
		assertTrue(what + " is " + steps + " steps", steps >= atLeast && steps <= atMost);
	}

	/** It went west into the swamp: the river and the fence are in the way of the straight line. */
	@Test
	public void lumbridgeToShantayPassIsByTheTollGate()
	{
		final WalkMap.Distances to = world.to(3304, 3123);
		walk("from the castle", to.from(3222, 3218), 130, 260);
		assertTrue("the gate is nearer than the fence below it", to.from(3267, 3228) < to.from(3266, 3204));
		assertTrue("and than the castle", to.from(3267, 3228) < to.from(3222, 3218));
	}

	@Test
	public void theWildernessIsNotAWayRound()
	{
		assertEquals(-1, world.to(3213, 3424).from(3100, 3600));
		walk("from Edgeville into it", world.to(3100, 3600).from(3094, 3493), 100, 200);
	}

	/** Karamja: by the ship from Port Sarim. */
	@Test
	public void anIslandIsReachedByItsBoat()
	{
		final WalkMap.Distances to = world.to(2924, 3146);
		assertTrue(to.from(3029, 3217) > to.from(2956, 3146));
		assertTrue(to.from(3029, 3217) < to.from(3222, 3218));
		assertTrue(world.onTheWay(to, 3000, 3200, 64).stream().anyMatch(one -> one.object < 0));
	}

	/** A way that needs something is only for a place with no other. */
	@Test
	public void whatNeedsSomethingComesLast()
	{
		final WalkMap map = new WalkMap();
		map.open(100, 100, 120, 110);
		map.open(130, 100, 150, 110);
		map.join(120, 100, 130, 100, true);
		assertEquals(5 + 1 + 5, map.to(135, 100).from(115, 100));
		map.join(120, 110, 130, 110, false);
		assertEquals(10 + 1 + 10, map.to(135, 100).from(115, 100));
	}

	/** The wiki's pin is inside the pyramid: the line ended 88 squares away from it. */
	@Test
	public void aPlaceWalledInIsReachedByTheGroundBesideIt()
	{
		final WalkMap.Distances to = world.to(3365, 2842);
		walk("from Pollnivneach", to.from(3352, 3002), 150, 300);
		assertTrue(to.in(3350, 2850).beside(4, 3));
		walk("Lumbridge to an island", world.to(2840, 3374).from(3222, 3218), -1, -1);
	}

	/** Above ground there was no line to anything below it. */
	@Test
	public void aCellarIsReachedByItsTrapdoor()
	{
		final WalkMap.Distances sewers = world.to(3123, 9648);
		walk("Draynor sewers", sewers.from(3105, 3250), 10, 80);
		assertTrue(world.onTheWay(sewers, 3070, 3200, 104).stream().anyMatch(one -> one.toY > 6400));
		walk("the Nature Altar, on an upper floor", world.to(3442, 9741).from(3440, 3328), 5, 40);
		// A shop is never reached through a sewer.
		assertTrue(world.onTheWay(world.to(3213, 3424), 3070, 3200, 104).stream().noneMatch(one -> one.toY > 6400));
	}
}
