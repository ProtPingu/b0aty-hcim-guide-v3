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
		final PluginMessage sent = watch.tick(true, true, true, places, PLAYER, 5);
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
		assertNull(watch.tick(false, true, true, Collections.singleton(URHNEY), PLAYER, 5));
		assertFalse(watch.isCovering());
	}

	@Test
	public void theGuidesLineReturnsWhereShortestPathStops()
	{
		asksFor(URHNEY);
		watch.tick(true, true, true, Collections.singleton(URHNEY), new WorldPoint(3146, 3177, 0), 5);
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
}
