package com.b0atyguide.overlay;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.QuestHelperSteps;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileItem;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemSpawned;
import org.junit.Before;
import org.junit.Test;

/** The giant rat's drops: "collect the Bones + Raw Rat Meat". */
public class GroundItemTrackerTest
{
	private static final int BONES = 526;
	private static final int RAW_RAT_MEAT = 2134;

	private final List<TileItem> floor = new ArrayList<>();
	private Tile tile;
	private GroundItemTracker tracker;

	/** An api object that answers only the given calls. */
	@SuppressWarnings("unchecked")
	private static <T> T fake(Class<T> type, Map<String, Object> answers)
	{
		return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (self, method, args) ->
		{
			switch (method.getName())
			{
				case "equals": return self == args[0];
				case "hashCode": return System.identityHashCode(self);
				default: return answers.get(method.getName());
			}
		});
	}

	private static TileItem item(int id, int owner)
	{
		return fake(TileItem.class, Map.of("getId", id, "getQuantity", 1, "getOwnership", owner));
	}

	@Before
	public void setUp() throws Exception
	{
		tile = fake(Tile.class, Map.of("getGroundItems", floor));
		final Tile[][][] tiles = {{{null, tile}, null}};
		final Scene scene = fake(Scene.class, Map.of("getTiles", tiles));
		final WorldView view = fake(WorldView.class, Map.of("getScene", scene, "getPlane", 0));
		tracker = new GroundItemTracker(fake(Client.class, Map.of("getTopLevelWorldView", view)));
		tracker.setStep(step("9b78ddbf34"));
	}

	private static Step step(String id) throws Exception
	{
		final Guide guide = new GuideLoader(new Gson()).loadBundled();
		for (Section section : guide.getSections())
		{
			for (Step step : section.getSteps())
			{
				if (id.equals(step.getId())) { return step; }
			}
		}
		throw new AssertionError("no step " + id + "");
	}

	private void drop(TileItem item)
	{
		floor.add(item);
		tracker.onItemSpawned(new ItemSpawned(tile, item));
	}

	private List<Integer> marked()
	{
		return tracker.getPiles().isEmpty() ? Collections.emptyList()
			: new ArrayList<>(tracker.getPiles().get(0).getItems().keySet());
	}

	/** Bank 4: eleven logs, then the sawmill. The logs go quiet and the operator is next. */
	@Test
	public void enoughLogsLeadsToTheSawmill() throws Exception
	{
		final int logs = 1511;
		final Step planks = step("5cfa279c9b");
		final WorldPoint yard = new WorldPoint(3302, 3503, 0);
		drop(item(logs, TileItem.OWNERSHIP_SELF));
		for (int carried : new int[]{0, 10})
		{
			final Map<Integer, Integer> held = Collections.singletonMap(logs, carried);
			tracker.setStep(planks, planks.getJourney().now(yard, held, null));
			tracker.onTick(held);
			assertEquals(carried + " logs", Collections.singletonList(logs), marked());
		}
		for (Map<Integer, Integer> held : Arrays.asList(Map.of(logs, 11), Map.of(logs, 1, 960, 10)))
		{
			final QuestHelperSteps.Instruction now = planks.getJourney().now(yard, held, null);
			tracker.setStep(planks, now);
			tracker.onTick(held);
			assertTrue("enough logs carried", marked().isEmpty());
			assertEquals("the operator", Collections.singletonList(3101), now.getIds());
			assertEquals(now, planks.navigationInstruction(now));
		}
	}

	@Test
	public void bothDropsAreMarked()
	{
		drop(item(BONES, TileItem.OWNERSHIP_SELF));
		drop(item(RAW_RAT_MEAT, TileItem.OWNERSHIP_SELF));
		assertEquals(Arrays.asList(BONES, RAW_RAT_MEAT), marked());
	}

	@Test
	public void aDropWhoseEventWasMissedIsFoundOnTheNextTick()
	{
		floor.add(item(BONES, TileItem.OWNERSHIP_SELF));
		tracker.onTick(Collections.emptyMap());
		assertEquals(Collections.singletonList(BONES), marked());
	}

	@Test
	public void whatIsAlreadyCarriedStopsBeingMarked()
	{
		drop(item(BONES, TileItem.OWNERSHIP_SELF));
		drop(item(RAW_RAT_MEAT, TileItem.OWNERSHIP_SELF));
		tracker.onTick(Collections.singletonMap(BONES, 1));
		assertEquals(Collections.singletonList(RAW_RAT_MEAT), marked());
	}

	@Test
	public void pickingItUpClearsItEvenBeforeTheTileDoes()
	{
		final TileItem bones = item(BONES, TileItem.OWNERSHIP_SELF);
		drop(bones);
		tracker.onItemDespawned(new ItemDespawned(tile, bones));
		assertTrue(marked().isEmpty());
	}

	@Test
	public void otherItemsAndOtherPlayersDropsAreLeftAlone()
	{
		drop(item(1511, TileItem.OWNERSHIP_SELF));
		drop(item(BONES, TileItem.OWNERSHIP_OTHER));
		assertTrue(marked().isEmpty());
	}

	@Test
	public void glovesAreMarkedUntilTakenAndThenAreToBeWorn() throws Exception
	{
		final Step gloves = step("9980900ea7");
		tracker.setStep(gloves);
		drop(item(1059, TileItem.OWNERSHIP_NONE));
		assertEquals(Collections.singletonList(1059), marked());
		assertNull(CurrentStepOverlay.toWear(gloves, Collections.emptyMap()));
		tracker.onTick(Collections.singletonMap(1059, 1));
		assertTrue(marked().isEmpty());
		assertEquals("Leather gloves", CurrentStepOverlay.toWear(gloves, Collections.singletonMap(1059, 1)));
	}

	@Test
	public void takeEverythingMarksWhatACowDrops() throws Exception
	{
		tracker.setStep(step("2e6f3bc7bc"));
		drop(item(1739, TileItem.OWNERSHIP_SELF));
		assertEquals(Collections.singletonList(1739), marked());
	}

	/** One rotten apple is for the cauldron, so the next is still marked with that one in the bag. */
	@Test
	public void theExtraAppleStaysMarkedWhileTheQuestRuns() throws Exception
	{
		final int apple = 1984;
		tracker.setStep(step("dea73557d9"));
		drop(item(apple, TileItem.OWNERSHIP_NONE));
		assertTrue(marked().isEmpty());
		tracker.setAlongside(Collections.singleton(apple));
		tracker.onTick(Collections.singletonMap(apple, 1));
		assertEquals(Collections.singletonList(apple), marked());
		tracker.setStep(step("dea73557d9"));
		assertEquals("the quest moved on", Collections.singletonList(apple), marked());
		tracker.setAlongside(Collections.emptySet());
		assertTrue(marked().isEmpty());
	}

	@Test
	public void theLabelSaysWhatToTake()
	{
		assertEquals("Take Bones", HighlightOverlay.pickUp("Bones", 1));
		assertEquals("Take Logs x3", HighlightOverlay.pickUp("Logs", 3));
	}
}
