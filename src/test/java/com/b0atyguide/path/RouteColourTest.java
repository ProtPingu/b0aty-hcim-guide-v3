package com.b0atyguide.path;

import static org.junit.Assert.*;
import java.awt.Color;
import java.util.Collections;
import java.util.Map;
import net.runelite.client.events.PluginMessage;
import org.junit.Test;

/** Shortest Path's line in the guide's colour, without touching what the player saved there. */
public class RouteColourTest
{
	private static final Map<String, Color> OWN = Map.of("colourPath", Color.RED, "colourPathCalculating", Color.BLUE);
	private final RouteColour colour = new RouteColour();

	private static Map<?, ?> settings(PluginMessage message)
	{
		return (Map<?, ?>) message.getData().get("config");
	}

	@Test
	public void theLineIsColouredAndNoRouteIsAskedFor()
	{
		final PluginMessage message = colour.tick(Color.CYAN, OWN);
		assertEquals("shortestpath", message.getNamespace());
		assertEquals("path", message.getName());
		assertEquals(Map.of("colourPath", Color.CYAN, "colourPathCalculating", Color.CYAN,
			"colourBankPickupHighlight", Color.CYAN), settings(message));
		assertNull(message.getData().get("start"));
		assertNull(message.getData().get("target"));
		assertTrue("present, so its default is not used", message.getData().containsKey("target"));
		colour.onMessage(message);
		assertNull("once is enough", colour.tick(Color.CYAN, OWN));
	}

	@Test
	public void aClearDropsItSoItIsSentAgain()
	{
		colour.tick(Color.CYAN, OWN);
		colour.onMessage(new PluginMessage("shortestpath", "clear"));
		assertNotNull(colour.tick(Color.CYAN, OWN));
	}

	@Test
	public void whatAnotherPluginAskedForIsKept()
	{
		colour.tick(Color.CYAN, OWN);
		colour.onMessage(new PluginMessage("shortestpath", "path",
			Map.of("config", Map.of("avoidWilderness", false, "colourPath", Color.PINK))));
		final Map<?, ?> settings = settings(colour.tick(Color.CYAN, OWN));
		assertEquals(false, settings.get("avoidWilderness"));
		assertEquals(Color.PINK, settings.get("colourPath"));
	}

	@Test
	public void switchedOffItPutsThePlayersOwnBackOnce()
	{
		assertNull("never changed", colour.tick(null, OWN));
		colour.tick(Color.CYAN, OWN);
		assertEquals(OWN, settings(colour.tick(null, OWN)));
		assertNull(colour.tick(null, OWN));
		assertNull(new RouteColour().restore(Collections.emptyMap()));
	}
}
