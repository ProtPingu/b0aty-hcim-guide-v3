package com.b0atyguide.path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import net.runelite.api.coords.WorldPoint;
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
		walk("Lumbridge to Entrana, by the monks' boat", world.to(2840, 3374).from(3222, 3218), 200, 400);
		walk("Lumbridge to an island", world.to(3800, 2840).from(3222, 3218), -1, -1);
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

	/** By a straight line Shantay Pass is the nearest bank to Mort'ton; by the walk Varrock's is, by far. */
	@Test
	public void theNearestOfSeveralIsTheShortestWalk()
	{
		final List<WorldPoint> banks = List.of(new WorldPoint(3308, 3120, 0), new WorldPoint(3253, 3420, 0),
			new WorldPoint(3269, 3167, 0), new WorldPoint(3185, 3441, 0));
		final WalkMap.Distances any = world.toNearest(banks);
		assertEquals(1, any.nearest(3490, 3262));
		assertEquals(0, any.nearest(3305, 3123));
		for (int[] from : new int[][]{{3490, 3262}, {3222, 3218}, {3293, 3180}, {3164, 3470}, {3420, 3318}})
		{
			int best = -1;
			int least = Integer.MAX_VALUE;
			for (int i = 0; i < banks.size(); i++)
			{
				final int steps = world.to(banks.get(i).getX(), banks.get(i).getY()).from(from[0], from[1]);
				if (steps >= 0 && steps < least) { least = steps; best = i; }
			}
			assertEquals(from[0] + "," + from[1], best, any.nearest(from[0], from[1]));
			assertEquals(least, any.from(from[0], from[1]), 5);
		}
	}

	@Test
	public void noneOfSeveralWhereNoWalkLeads()
	{
		final WalkMap map = new WalkMap();
		map.open(100, 100, 120, 110);
		map.open(130, 100, 150, 110);
		final WalkMap.Distances any = map.toNearest(List.of(new WorldPoint(100, 100, 0), new WorldPoint(120, 100, 0)));
		assertEquals(0, any.nearest(105, 100));
		assertEquals(1, any.nearest(115, 100));
		assertEquals(-1, any.nearest(140, 105));
	}

	/** From Tenzing to the Troll Stronghold it went round by Rellekka: the first way in that was found took all the ground. */
	@Test
	public void ofTheWaysThatNeedSomethingTheShortestIsTaken()
	{
		walk("Tenzing to Eadgar's cell", world.to(2832, 10082).from(2820, 3555), 100, 300);
		final WalkMap map = new WalkMap();
		map.open(100, 100, 110, 110);
		map.open(200, 100, 300, 100);
		map.join(300, 100, 110, 100, true);
		map.join(200, 100, 100, 110, true);
		assertEquals("by the near one, though the other is found first", 10 + 1, map.to(110, 100).from(200, 100));
	}

	/** The rat poison under the Clock Tower had the ladder to a closed-off corner beside it. */
	@Test
	public void everyRecordedWayDownLeadsToWhatTheStepIsFor() throws Exception
	{
		final List<String> wrong = new java.util.ArrayList<>();
		int checked = 0;
		for (com.b0atyguide.data.Section section : new com.b0atyguide.data.GuideLoader(new com.google.gson.Gson()).loadBundled().getSections())
		for (com.b0atyguide.data.Step step : section.getSteps())
		{
			if (step.getApproach() == null || step.getApproach().getPoint() == null) { continue; }
			final List<Integer> in = step.getApproach().getPoint();
			for (List<Integer> place : step.getPlaces())
			{
				if (in.get(2) > 0 || in.get(1) >= 6400 || place.get(1) < 6400) { continue; }
				// The Temple of Ikov: the ladder is right, and the boots are down a second staircase, behind a web.
				if ("7461d7e5c1".equals(step.getId())) { continue; }
				final WalkMap.Distances to = world.to(place.get(0), place.get(1));
				checked++;
				if (world.onTheWay(to, in.get(0) - 2, in.get(1) - 2, 5).stream().noneMatch(one -> one.toY >= 6400))
				{
					wrong.add(step.getId() + " " + step.getText());
				}
			}
		}
		assertTrue("checked " + checked, checked >= 5);
		assertEquals(java.util.Collections.emptyList(), wrong);
	}
}
