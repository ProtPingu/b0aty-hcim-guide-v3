package com.b0atyguide.path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collection;
import java.util.Collections;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.events.PluginMessage;
import org.junit.Test;

public class RouteWatchTest
{
	private static final WorldPoint URHNEY = new WorldPoint(3144, 3178, 0);
	private static final WorldPoint COFFIN = new WorldPoint(3249, 3192, 0);
	private static final WorldPoint PLAYER = new WorldPoint(3200, 3150, 0);
	private static final Collection<WorldPoint> NOWHERE = Collections.emptySet();

	private final RouteWatch watch = new RouteWatch();

	private void asksFor(WorldPoint at)
	{
		watch.onMessage(new PluginMessage("shortestpath", "path", Collections.singletonMap("target", at)));
	}

	private PluginMessage tick(Collection<WorldPoint> places)
	{
		final PluginMessage sent = watch.tick(true, true, true, places, PLAYER, 5, false);
		if (sent != null) { watch.onMessage(sent); }
		return sent;
	}

	@Test
	public void onlyOneLineLeadsToTheSamePerson()
	{
		asksFor(new WorldPoint(3147, 3175, 0));
		assertNull(tick(Collections.singleton(URHNEY)));
		assertTrue(watch.isCovering());
	}

	@Test
	public void withoutShortestPathTheGuideKeepsItsOwnLine()
	{
		asksFor(URHNEY);
		assertNull(watch.tick(false, true, true, Collections.singleton(URHNEY), PLAYER, 5, false));
		assertFalse(watch.isCovering());
	}

	@Test
	public void theGuidesLineReturnsWhereShortestPathStops()
	{
		asksFor(URHNEY);
		watch.tick(true, true, true, Collections.singleton(URHNEY), new WorldPoint(3146, 3177, 0), 5, false);
		assertFalse(watch.isCovering());
	}

	@Test
	public void aRouteToTheQuestsNextStopIsCleared()
	{
		asksFor(COFFIN);
		assertEquals("clear", tick(Collections.singleton(URHNEY)).getName());
		assertFalse(watch.isCovering());
	}

	@Test
	public void closingAQuestClearsAgainOnTheNextTickNotTheSameOne()
	{
		asksFor(COFFIN);
		watch.onMessage(ShortestPathBridge.clearMessage());
		watch.questClosed();
		assertNull("overtaken by the queued route", tick(NOWHERE));
		assertEquals("clear", tick(NOWHERE).getName());
		assertNull(tick(NOWHERE));
	}

	@Test
	public void aNewRouteIsNotWipedByTheOldQuestsClear()
	{
		watch.questClosed();
		tick(NOWHERE);
		asksFor(URHNEY);
		assertNull(tick(NOWHERE));
	}

	/** The roof of Varrock Castle: a ladder in one corner, the marked staircase in the other. */
	@Test
	public void onlyTheWayToTheMarkedStairsIsDrawnAndTheRouteComesBackAfter()
	{
		final WorldPoint prysin = new WorldPoint(3203, 3472, 0);
		final WorldPoint roof = new WorldPoint(3202, 3473, 2);
		final Collection<WorldPoint> places = Collections.singleton(prysin);
		asksFor(prysin);
		assertEquals("clear", stairs(places, roof, true).getName());
		assertFalse(watch.isCovering());
		stairs(places, roof, true);
		assertNull(stairs(places, roof, true));

		final WorldPoint below = new WorldPoint(3203, 3496, 0);
		assertNull("a floor takes a moment to load", stairs(places, below, false));
		assertNull(stairs(places, below, false));
		final PluginMessage again = stairs(places, below, false);
		assertEquals("path", again.getName());
		assertEquals(prysin, again.getData().get("target"));
		assertNull(stairs(places, below, false));
		assertTrue(watch.isCovering());
	}

	@Test
	public void aRouteSomebodyElseClearedDoesNotComeBack()
	{
		final Collection<WorldPoint> places = Collections.singleton(URHNEY);
		asksFor(URHNEY);
		stairs(places, PLAYER, true);
		stairs(places, PLAYER, true);
		watch.onMessage(ShortestPathBridge.clearMessage());
		for (int i = 0; i < 6; i++) { assertNull(stairs(places, PLAYER, false)); }
	}

	private PluginMessage stairs(Collection<WorldPoint> places, WorldPoint player, boolean toStairs)
	{
		final PluginMessage sent = watch.tick(true, true, true, places, player, 5, toStairs);
		if (sent != null) { watch.onMessage(sent); }
		return sent;
	}
}
