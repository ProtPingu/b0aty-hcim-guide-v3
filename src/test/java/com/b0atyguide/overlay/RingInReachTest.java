package com.b0atyguide.overlay;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import org.junit.Test;

/** A fairy ring that comes into reach while the step is already on. */
public class RingInReachTest
{
	private static final WorldPoint CANIFIS_RING = new WorldPoint(3447, 3470, 0);

	private static Step step(String id) throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps()) { if (id.equals(step.getId())) { return step; } }
		}
		throw new AssertionError(id);
	}

	/** Read at a bank, where no ring is near; then the cloak lands beside one. */
	@Test
	public void itIsLedToOnceTheCloakHasBeenUsed() throws Exception
	{
		final SceneTracker tracker = new SceneTracker();
		tracker.setStep(step("ff44455429"), "Bank");
		tracker.updateTravel(new WorldPoint(3185, 3440, 0));
		assertNull(tracker.getActiveTravel());
		tracker.updateTravel(new WorldPoint(2606, 3221, 0));
		assertNotNull("the ring by the monastery", tracker.getActiveTravel());
	}

	/** The ring by Canifis is nearer to where BKR comes out than most rings are to anything. */
	@Test
	public void itStaysLedToUpToTheRingItselfAndNotOnceThrough() throws Exception
	{
		final SceneTracker tracker = new SceneTracker();
		tracker.setStep(step("48df2a313f"), "Bank");
		final WorldPoint inTown = new WorldPoint(3490, 3470, 0);
		tracker.updateTravel(inTown);
		assertNotNull("in Canifis, nearer to the way out than to the ring", tracker.getActiveTravel());
		for (int y : new int[]{3480, 3473, 3471, 3470})
		{
			final WorldPoint at = new WorldPoint(3448, y, 0);
			tracker.updateTravel(at);
			assertNotNull("at " + at, tracker.getActiveTravel());
			assertEquals(CANIFIS_RING, tracker.getActiveTravel().nearestOrigin(at));
		}
		tracker.updateTravel(new WorldPoint(3469, 3432, 0));
		assertNull("through the ring", tracker.getActiveTravel());
		tracker.updateTravel(new WorldPoint(3499, 3378, 0));
		assertNull("and on to the boat, not back", tracker.getActiveTravel());
	}
}
