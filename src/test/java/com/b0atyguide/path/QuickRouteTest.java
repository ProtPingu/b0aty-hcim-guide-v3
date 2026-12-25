package com.b0atyguide.path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.events.PluginMessage;
import org.junit.Test;

/** Answers are the ones Shortest Path's docs/Cross-plugin-communication.md describes. */
public class QuickRouteTest
{
	private static final WorldPoint LUMBRIDGE = new WorldPoint(3222, 3218, 0);
	private static final WorldPoint CANIFIS = new WorldPoint(3493, 3474, 0);
	private static final WorldPoint ZANARIS_RING = new WorldPoint(2412, 4434, 0);
	private static final WorldPoint CKS = new WorldPoint(3447, 3470, 0);
	private final QuickRoute route = new QuickRoute();
	private WorldPoint shown;

	private PluginMessage tick(WorldPoint goal, WorldPoint player)
	{
		final PluginMessage message = route.tick(true, Set.of(goal), shown, true, player, "");
		if (message != null)
		{
			route.onMessage(message);
			if ("clear".equals(message.getName())) { shown = null; }
			if ("path".equals(message.getName())) { shown = (WorldPoint) message.getData().get("target"); }
		}
		return message;
	}

	private static Map<String, Object> hop(WorldPoint from, WorldPoint to, String object, String info)
	{
		final Map<String, Object> hop = new HashMap<>();
		hop.put("origin", from);
		hop.put("destination", to);
		hop.put("objectInfo", object);
		hop.put("displayInfo", info);
		return hop;
	}

	private void answer(PluginMessage question, WorldPoint goal, List<Map<String, Object>> hops)
	{
		final Map<String, Object> data = new HashMap<>();
		data.put("id", question.getData().get("id"));
		data.put("reached", true);
		data.put("target", goal);
		data.put("transports", hops);
		data.put("reason", "TARGET_REACHED");
		route.onMessage(new PluginMessage("shortestpath", "result", data));
	}

	@Test
	public void theSpellAndTheRingAreNamedAndTheRouteShown()
	{
		final PluginMessage question = tick(CANIFIS, LUMBRIDGE);
		assertEquals("query", question.getName());
		assertEquals(Set.of(CANIFIS), question.getData().get("target"));
		answer(question, CANIFIS, List.of(
			hop(LUMBRIDGE, new WorldPoint(2606, 3221, 0), null, "Ardougne cloak: Monastery"),
			hop(new WorldPoint(2610, 3222, 0), new WorldPoint(2610, 3223, 0), "Open Door 1535", null),
			hop(new WorldPoint(2658, 3230, 0), CKS, "Configure Fairy ring 29495", "C K S")));
		assertEquals(List.of("Ardougne cloak: Monastery", "Fairy ring: C K S"), route.getLegs());
		assertEquals("C K S", route.ringFor(null));
		final PluginMessage show = tick(CANIFIS, LUMBRIDGE);
		assertEquals("path", show.getName());
		assertTrue(route.isLeading());
		assertNull("once", tick(CANIFIS, LUMBRIDGE));
	}

	@Test
	public void afterTheTeleportItIsAskedAgain()
	{
		theSpellAndTheRingAreNamedAndTheRouteShown();
		final PluginMessage question = tick(CANIFIS, new WorldPoint(2606, 3221, 0));
		assertEquals("query", question.getName());
		answer(question, CANIFIS, List.of(hop(new WorldPoint(2658, 3230, 0), CKS, "Configure Fairy ring 29495", "C K S")));
		assertEquals(List.of("Fairy ring: C K S"), route.getLegs());
		assertNull("the same route is up already", tick(CANIFIS, new WorldPoint(2606, 3221, 0)));
		assertNull("and near the end there is nothing left to say", tick(CANIFIS, CKS.dx(20)));
		assertTrue(route.getLegs().isEmpty());
	}

	@Test
	public void aWalkIsLeftToTheGuidesOwnLine()
	{
		answer(tick(CANIFIS, LUMBRIDGE), CANIFIS,
			List.of(hop(LUMBRIDGE, LUMBRIDGE.dx(1), "Open Door 1535", null)));
		assertNull(tick(CANIFIS, LUMBRIDGE));
		assertFalse(route.isLeading());
	}

	@Test
	public void theNextStepTakesTheRouteAway()
	{
		theSpellAndTheRingAreNamedAndTheRouteShown();
		assertEquals("clear", tick(new WorldPoint(3000, 3000, 0), LUMBRIDGE).getName());
		assertEquals("query", tick(new WorldPoint(3000, 3000, 0), LUMBRIDGE).getName());
	}

	@Test
	public void aRouteThePlayerAskedForStays()
	{
		shown = new WorldPoint(2000, 3500, 0);
		answer(tick(CANIFIS, LUMBRIDGE), CANIFIS, List.of(hop(LUMBRIDGE, CKS, "Configure Fairy ring 29495", "C K S")));
		assertNull(tick(CANIFIS, LUMBRIDGE));
	}

	@Test
	public void aCancelledQuestionIsAskedAgainButNotForEver()
	{
		int asked = 0;
		for (int i = 0; i < 20; i++)
		{
			final PluginMessage question = tick(CANIFIS, LUMBRIDGE);
			if (question == null) { continue; }
			asked++;
			final Map<String, Object> data = new HashMap<>();
			data.put("id", question.getData().get("id"));
			data.put("reason", "CANCELLED");
			route.onMessage(new PluginMessage("shortestpath", "result", data));
		}
		assertEquals(3, asked);
	}

	@Test
	public void withoutShortestPathNothingIsAsked()
	{
		assertNull(route.tick(false, Set.of(CANIFIS), null, true, LUMBRIDGE, ""));
	}

	@Test
	public void eachKindOfHopIsNamedForWhatToClick()
	{
		assertEquals("Varrock Teleport", QuickRoute.describe("", "Varrock Teleport", LUMBRIDGE, CANIFIS));
		assertEquals("Fairy ring: B K S", QuickRoute.describe("Configure Fairy ring 29495", "ZANARIS", LUMBRIDGE, ZANARIS_RING));
		assertEquals("Spirit tree (1: Tree Gnome Village)", QuickRoute.describe("Travel Spirit tree 26261",
			"1: Tree Gnome Village", new WorldPoint(3184, 3509, 0), new WorldPoint(2543, 3169, 0)));
		assertEquals("Port Sarim Customs officer", QuickRoute.describe("Port Sarim Customs officer 14985",
			"Port Sarim", new WorldPoint(2956, 3146, 0), new WorldPoint(3029, 3217, 0)));
		assertNull("down a ladder", QuickRoute.describe("Climb-down Ladder 9727", "",
			new WorldPoint(3112, 3126, 0), new WorldPoint(3112, 9526, 0)));
	}

	@Test
	public void aStepThatSaysHowToTravelKeepsItsWay()
	{
		assertFalse(QuickRoute.mayChoose(step("Head West & take the Lady of the Waves to Port Khazard", null)));
		assertFalse(QuickRoute.mayChoose(step("Take boat back to Port Sarim", null)));
		assertTrue(QuickRoute.mayChoose(step("Talk to Father Aereck", null)));
		assertTrue(QuickRoute.mayChoose(step("Teleport Anywhere to bank", null)));
		final Step ring = step("Ardy Cloak -> CKS", "CKS");
		assertTrue(QuickRoute.mayChoose(ring));
		assertEquals("C K S", route.ringFor(ring));
	}

	private static Step step(String text, String ring)
	{
		final Map<String, Object> step = new HashMap<>(Collections.singletonMap("text", text));
		if (ring != null) { step.put("fairyRing", ring); }
		final Step read = new Gson().fromJson(new Gson().toJson(step), Step.class);
		assertNotNull(read);
		return read;
	}
}
