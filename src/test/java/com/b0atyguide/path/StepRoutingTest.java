package com.b0atyguide.path;

import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class StepRoutingTest
{
	private static final String SEWER_KEY = "{'target':{'kind':'object','ids':[17431],'points':[[3225,9897,0]]},"
		+ "'approach':{'ids':[882],'point':[3237,3458,0]}}";

	private static Step step(String json)
	{
		return new Gson().fromJson(json.replace('\'', '"'), Step.class);
	}

	@Test
	public void routesToTheNearestGroundItem()
	{
		final Step step = step("{'spawns':[{'name':'Logs','ids':[1511],"
			+ "'points':[[3105,3159,0],[2958,3205,0]]}]}");

		assertEquals(new WorldPoint(2958, 3205, 0),
			PathTracker.nearestSpawn(step, new WorldPoint(2950, 3210, 0)));
	}

	@Test
	public void aStepWithNoGroundItemsHasNoSpawnRoute()
	{
		assertNull(PathTracker.nearestSpawn(step("{}"), new WorldPoint(3200, 3200, 0)));
	}

	@Test
	public void routesToTheEntranceOnlyFromAboveGround()
	{
		final Step step = step(SEWER_KEY);

		assertEquals(new WorldPoint(3237, 3458, 0),
			PathTracker.recordedEntrance(step, new WorldPoint(3210, 3424, 0)));
		assertNull(PathTracker.recordedEntrance(step, new WorldPoint(3237, 9858, 0)));
	}
}
