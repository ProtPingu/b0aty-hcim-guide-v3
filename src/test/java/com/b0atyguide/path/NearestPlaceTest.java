package com.b0atyguide.path;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.runelite.api.coords.WorldPoint;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** Which of several places the line goes to, and fairy rings among them. */
public class NearestPlaceTest
{
	private static Guide guide;

	@BeforeClass
	public static void read() throws Exception
	{
		guide = new GuideLoader(new Gson()).loadBundled();
	}

	private static Step step(String id)
	{
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps()) { if (id.equals(step.getId())) { return step; } }
		}
		throw new AssertionError(id);
	}

	@Test
	public void theNearestOfThemAndNotTheFirst()
	{
		final WorldPoint me = new WorldPoint(3200, 3200, 0);
		final WorldPoint far = new WorldPoint(3220, 3200, 0);
		final WorldPoint near = new WorldPoint(3205, 3200, 0);
		final List<WorldPoint> both = Arrays.asList(far, near);
		assertSame(near, PathTracker.nearest(both, Function.identity(), me, null));
		// Two that are about as near do not have the line swing from one to the other.
		final WorldPoint asNear = new WorldPoint(3208, 3200, 0);
		assertSame(asNear, PathTracker.nearest(Arrays.asList(near, asNear), Function.identity(), me, asNear));
		assertSame(near, PathTracker.nearest(both, Function.identity(), me, far));
	}

	@Test
	public void aCloakIsUsedBeforeTheRingIsLedTo()
	{
		final Step step = step("ff44455429");
		assertEquals("Ardy Cloak -> CKS", step.getText());
		assertNull("in Varrock there is only the cloak", step.getRingFrom(new WorldPoint(3185, 3436, 0)));
		assertNull("Edgeville's own ring is not what it says", step.getRingFrom(new WorldPoint(3120, 3496, 0)));
		final WorldPoint monastery = new WorldPoint(2606, 3221, 0);
		// The nearest is in the zoo, in with the unicorns.
		final WorldPoint zoo = step.getRingFrom(monastery).nearestOrigin(monastery);
		assertEquals(new WorldPoint(2635, 3266, 0), zoo);
		assertTrue(WalkMap.load().to(zoo.getX(), zoo.getY()).fencedOff(2606, 3221));
		step.shutRing(zoo);
		final WorldPoint next = step.getRingFrom(monastery).nearestOrigin(monastery);
		assertEquals(new WorldPoint(2658, 3230, 0), next);
		assertFalse(WalkMap.load().to(next.getX(), next.getY()).fencedOff(2606, 3221));
		assertNull("there already", step.getRingFrom(new WorldPoint(3446, 3472, 0)));
	}

	/** The spirits' valley is below ground, where the line had nowhere to go. */
	@Test
	public void aRingToTheTreeSpirits()
	{
		final Step step = step("107952d5e5");
		final WorldPoint here = new WorldPoint(2690, 3250, 0);
		final Step.Travel ring = step.getRingFrom(here);
		assertEquals(new WorldPoint(2700, 3247, 0), ring.nearestOrigin(here));
		assertTrue(ring.atArrival(new WorldPoint(3041, 4532, 0)));
		assertNull(step.getRingFrom(new WorldPoint(3041, 4540, 0)));
	}

	@Test
	public void noStepLeadsToTheRingItComesOutOf()
	{
		int led = 0;
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				if (!step.isByRing()) { continue; }
				led++;
				assertNotNull(step.getFairyRing());
				for (List<Integer> from : step.getRingFromAnywhere().getOrigins())
				{
					assertTrue(step.getText(), !step.getRingFromAnywhere().getDestination().equals(from));
				}
			}
		}
		assertTrue("only " + led, led >= 60);
	}

	@Test
	public void placesInTheGuidesOrder()
	{
		final Step rings = step("0522f98c2b");
		assertEquals(new WorldPoint(2635, 3266, 0), rings.getStop());
		rings.setStopsDone(1);
		assertEquals(new WorldPoint(2700, 3247, 0), rings.getStop());
		rings.setStopsDone(2);
		assertEquals("done, and still somewhere", new WorldPoint(2700, 3247, 0), rings.getStop());
		rings.setStopsDone(0);
		final Step trees = step("5aa6d21d85");
		assertEquals(new WorldPoint(3676, 3871, 0), trees.getStop());
		trees.setStopsDone(1);
		assertEquals(new WorldPoint(3764, 3879, 1), trees.getStop());
		trees.setStopsDone(0);
		final Set<String> ordered = new HashSet<>();
		guide.getSections().forEach(section -> section.getSteps().stream()
			.filter(step -> !step.getStops().isEmpty()).forEach(step -> ordered.add(step.getId())));
		assertEquals(new HashSet<>(Arrays.asList("0522f98c2b", "5aa6d21d85", "632142c9dd", "3a3d97ba26", "ab30bd2684", "cf754c2010")), ordered);
	}

	/** From under ground, a shop under the same ground is near; how far off it looks from above says nothing. */
	@Test
	public void theShopInTheSameCaveIsTheNearest()
	{
		final WorldPoint keldagrim = new WorldPoint(2828, 10198, 0);
		final WorldPoint above = WaysOut.surface(keldagrim, null);
		assertEquals(new WorldPoint(2849, 10185, 0), PathTracker.nearestSeller(step("8d869697b8"), keldagrim, above));
		assertEquals(new WorldPoint(1936, 4966, 0), PathTracker.nearestSeller(step("b9046f774f"), keldagrim, above));
	}

	/** The stairs to House on the Hill, and the rope swing back from the moss giants. */
	@Test
	public void waysUpAndOver()
	{
		final WorldPoint stairs = WaysOut.wayUp(new WorldPoint(3764, 3879, 1));
		assertEquals(new WorldPoint(3753, 3869, 0), stairs);
		final WalkMap map = WalkMap.load();
		assertTrue("by the rowboat and the ladder", map.to(stairs.getX(), stairs.getY()).from(3676, 3871) > 0);
		assertTrue(map.to(2731, 3224).from(2700, 3207) > 0);
		assertTrue(map.to(2700, 3207).from(2715, 3209) > 0);
	}

	/** Behind the wall of the Dwarven Mine, the clay ten squares off is the longer walk. */
	@Test
	public void theNearestIsTheShortestWalk()
	{
		final WorldPoint me = new WorldPoint(3040, 9820, 0);
		final WorldPoint overTheWall = new WorldPoint(3030, 9810, 0);
		final WorldPoint downTheHall = new WorldPoint(3053, 9818, 0);
		final WorldPoint shut = new WorldPoint(3041, 9822, 0);
		final java.util.function.ToIntFunction<WorldPoint> steps = at -> at.distanceTo2D(shut) <= 3 ? -1
			: at.getX() < 3036 ? at.distanceTo2D(me) + 27 : at.distanceTo2D(me);
		final java.util.List<WorldPoint> all = Arrays.asList(overTheWall, shut, downTheHall);
		assertSame(overTheWall, PathTracker.nearest(all.subList(0, 1), Function.identity(), at -> PathTracker.walkTo(me, at, steps), null));
		assertSame(downTheHall, PathTracker.nearest(all, Function.identity(), at -> PathTracker.walkTo(me, at, steps), null));
		assertSame("the only one", shut, PathTracker.nearest(all.subList(1, 2), Function.identity(), at -> PathTracker.walkTo(me, at, steps), null));
	}

	/** The cellar of Lumbridge Castle is next to the H.A.M. cave with rock between; nobody walks to Puro-Puro. */
	@Test
	public void theCellarNextDoorIsReachedFromOutside()
	{
		final WalkMap map = WalkMap.load();
		final WaysOut.Way trapdoor = new WaysOut.Way(new WorldPoint(3149, 9652, 0), new WorldPoint(3165, 3251, 0), "Climb-up", 1);
		final WalkMap.Distances chest = map.to(3219, 9623);
		assertTrue("no walking there underground", chest.from(3149, 9652) < 0);
		assertTrue(PathTracker.roundByOutside(chest, trapdoor));
		final WaysOut.Way ladder = new WaysOut.Way(new WorldPoint(2677, 9804, 0), new WorldPoint(2677, 3404, 0), "Climb-up", 1);
		assertFalse(PathTracker.roundByOutside(map.to(2592, 4322), ladder));
		assertFalse("not known yet", PathTracker.roundByOutside(null, ladder));
	}

	/** Nothing leads into Pyramid Plunder but its doors, and the diary task knows those. */
	@Test
	public void aDiaryTaskKnowsTheWayDown()
	{
		final Step sarcophagus = step("dd5fbf1c0a");
		final QuestHelperSteps.Instruction door = guide.getDiaryTasks().get("1198:9");
		assertTrue(sarcophagus.isDiaryRoute());
		assertNull("until the map says there is no walking there", sarcophagus.navigationInstruction(door));
		sarcophagus.setByDiary(true);
		assertSame(door, sarcophagus.navigationInstruction(door));
		sarcophagus.setByDiary(false);
		assertTrue("the boat, the cave, the horrors", step("92d1975ebc").isDiaryRoute());
		assertFalse("above ground", step("b85c439583").isDiaryRoute());
	}

	/** The step points at the crypt doors, and it is over when the four brothers are dead. */
	@Test
	public void whoHasToDieIsMarkedToo()
	{
		assertEquals(4, step("47373a5494").getToKill().size());
		assertTrue("the dragons are the target already", step("a3af60e381").getToKill().isEmpty());
	}

	/** "Go back to fishing platform and fish a Shrimp": the diary task knows where that is. */
	@Test
	public void aDiaryTaskLeadsWhereTheStepNamesOnlyAnItem()
	{
		final QuestHelperSteps.Instruction shrimp = guide.getDiaryTasks().get("1196:19");
		assertSame(shrimp, step("6363852a0c").navigationInstruction(shrimp));
		final QuestHelperSteps.Instruction salamander = guide.getDiaryTasks().get("1198:14");
		assertTrue("done in passing during a quest", step("a7cb4f4611").isDiaryErrand());
		assertSame(salamander, step("a7cb4f4611").navigationInstruction(salamander));
		// On a quest the quest may be somewhere else altogether.
		assertNull(step("830b71b018").navigationInstruction(shrimp));
	}
}
