package com.b0atyguide.overlay;

import com.b0atyguide.data.Guide;
import com.b0atyguide.data.GuideLoader;
import com.b0atyguide.data.Section;
import com.b0atyguide.data.Step;
import com.google.gson.Gson;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.ObjectComposition;
import net.runelite.api.Player;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.TileObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

/** "Talk with Sanfew upstairs." in a scene with his shop in it: his stairs from below, then him. */
public class UpstairsTest
{
	private static final int SCENE = 104;

	private WorldPoint player;
	private int baseX;
	private int baseY;
	private final List<GameObject> scenery = new ArrayList<>();
	private final List<NPC> people = new ArrayList<>();
	private final Map<Integer, ObjectComposition> definitions = new HashMap<>();
	private Client client;
	private WorldView view;

	@Test
	public void hisStairsAreMarkedFromAnywhereInTheScene() throws Exception
	{
		for (int[] at : new int[][]{{2898, 3426}, {2895, 3428}, {2911, 3440}, {2925, 3446}, {2925, 3460}, {2870, 3400}})
		{
			stand(at[0], at[1], 0);
			final TileObject stairs = marked().getApproach();
			assertNotNull("nothing marked from " + player, stairs);
			assertEquals("from " + player, 16671, stairs.getId());
		}
	}

	/** With no way up recorded, and a ladder of another house nearer to the player. */
	@Test
	public void theStairsNearestThePersonWinWhenNoneAreRecorded() throws Exception
	{
		for (int[] at : new int[][]{{2898, 3426}, {2912, 3440}, {2925, 3460}, {2870, 3400}})
		{
			stand(at[0], at[1], 0);
			thing(17026, "Ladder", "Climb-up", new WorldPoint(2915, 3441, 0));
			show(0);
			final Step step = step("9455408cda");
			set(step, "approach", null);
			final TileObject stairs = marked(step).getApproach();
			assertNotNull("nothing marked from " + player, stairs);
			assertEquals("from " + player, 16671, stairs.getId());
		}
	}

	@Test
	public void heIsMarkedUpstairs() throws Exception
	{
		stand(2899, 3426, 1);
		final ApproachTracker approach = marked();
		assertEquals(1, tracker.getNpcs().size());
		assertTrue(tracker.isTracking());
		assertNull(approach.getApproach());
	}

	private SceneTracker tracker;

	private ApproachTracker marked() throws Exception
	{
		return marked(step("9455408cda"));
	}

	private ApproachTracker marked(Step step) throws Exception
	{
		tracker = new SceneTracker();
		set(tracker, "client", client);
		tracker.setStep(step, "Bank 10", null);
		tracker.update();
		final ApproachTracker approach = new ApproachTracker();
		set(approach, "client", client);
		set(approach, "tracker", tracker);
		approach.update();
		return approach;
	}

	/** His shop, seen from there. */
	private void stand(int x, int y, int plane)
	{
		player = new WorldPoint(x, y, plane);
		baseX = (x >> 3 << 3) - 48;
		baseY = (y >> 3 << 3) - 48;
		scenery.clear();
		people.clear();
		definitions.clear();
		if (plane == 0)
		{
			thing(16671, "Staircase", "Climb-up", new WorldPoint(2899, 3429, 0));
			thing(1535, "Door", "Open", new WorldPoint(2893, 3421, 0));
		}
		else
		{
			thing(16673, "Staircase", "Climb-down", new WorldPoint(2898, 3428, 1));
			final NPCComposition sanfew = fake(NPCComposition.class, "getId", 5044, "getName", "Sanfew");
			people.add(fake(NPC.class, "getId", 5044, "getName", "Sanfew", "getTransformedComposition", sanfew,
				"getWorldLocation", new WorldPoint(2897, 3427, 1), "getLocalLocation", local(2897, 3427)));
		}
		show(plane);
	}

	private void show(int plane)
	{
		final Tile[][][] tiles = new Tile[4][SCENE][SCENE];
		tiles[plane][0][0] = fake(Tile.class, "getGameObjects", scenery.toArray(new GameObject[0]));
		final Scene scene = fake(Scene.class, "getTiles", tiles);
		final IndexedObjectSet<?> npcs = fake(IndexedObjectSet.class, "iterator", (InvocationHandler) (p, m, a) -> people.iterator());
		view = fake(WorldView.class, "getScene", scene, "getPlane", plane, "getBaseX", baseX, "getBaseY", baseY,
			"getSizeX", SCENE, "getSizeY", SCENE, "getId", -1, "npcs", npcs, "isTopLevel", true,
			"contains", (InvocationHandler) (p, m, a) -> true);
		final Player me = fake(Player.class, "getWorldLocation", player, "getLocalLocation", local(player.getX(), player.getY()));
		client = fake(Client.class, "getTopLevelWorldView", view, "getGameState", GameState.LOGGED_IN,
			"getLocalPlayer", me, "getPlane", plane,
			"getWorldView", (InvocationHandler) (p, m, a) -> view,
			"getNpcDefinition", (InvocationHandler) (p, m, a) -> fake(NPCComposition.class, "getName", "Sanfew"),
			"getObjectDefinition", (InvocationHandler) (p, m, a) -> definitions.get(a[0]));
	}

	private LocalPoint local(int x, int y)
	{
		return new LocalPoint((x - baseX) * 128 + 64, (y - baseY) * 128 + 64, -1);
	}

	private void thing(int id, String name, String action, WorldPoint at)
	{
		scenery.add(fake(GameObject.class, "getId", id, "getWorldLocation", at, "sizeX", 1, "sizeY", 1));
		definitions.put(id, fake(ObjectComposition.class, "getId", id, "getName", name, "getActions", new String[]{action}));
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
		throw new AssertionError(id);
	}

	private static void set(Object on, String field, Object value) throws Exception
	{
		final Field it = on.getClass().getDeclaredField(field);
		it.setAccessible(true);
		it.set(on, value);
	}

	/** An interface that answers what it is told to, and nothing or zero for the rest. */
	@SuppressWarnings("unchecked")
	private static <T> T fake(Class<T> type, Object... answers)
	{
		final Map<String, Object> known = new HashMap<>();
		for (int i = 0; i < answers.length; i += 2) { known.put((String) answers[i], answers[i + 1]); }
		return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) ->
		{
			final String name = method.getName();
			if (known.get(name) instanceof InvocationHandler)
			{
				return ((InvocationHandler) known.get(name)).invoke(proxy, method, args);
			}
			if (known.containsKey(name)) { return known.get(name); }
			if ("equals".equals(name)) { return proxy == args[0]; }
			if ("hashCode".equals(name)) { return System.identityHashCode(proxy); }
			if ("toString".equals(name)) { return type.getSimpleName(); }
			final Class<?> back = method.getReturnType();
			return back == boolean.class ? (Object) false : back == int.class ? (Object) 0
				: back == long.class ? (Object) 0L : back == double.class ? (Object) 0d : back == float.class ? (Object) 0f : null;
		});
	}
}
